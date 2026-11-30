#!/usr/bin/env python3
"""Generate exact-revision AOT discovery configs locally; no ROM data in output."""
import argparse, hashlib, json, pathlib, re, struct, zipfile, tomllib
ROOT=pathlib.Path(__file__).resolve().parents[1]
PROFILES=json.loads((ROOT/'native/profiles.json').read_text())
BASE=0x08000000

def read_rom(path):
    if path.suffix.lower()=='.zip':
        with zipfile.ZipFile(path) as z:
            entries=[x for x in z.infolist() if not x.is_dir() and x.filename.lower().endswith('.gba')]
            if len(entries)!=1 or not 192<=entries[0].file_size<=32*1024*1024: raise ValueError('Expected exactly one valid GBA file')
            return z.read(entries[0])
    if not 192<=path.stat().st_size<=32*1024*1024: raise ValueError('ROM size outside GBA bounds')
    return path.read_bytes()

def inspect(b):
    if not 192<=len(b)<=32*1024*1024 or b[0xb2]!=0x96 or ((-25-sum(b[0xa0:0xbd]))&255)!=b[0xbd]: raise ValueError('Invalid cartridge header')
    code=b[0xac:0xb0].decode('ascii'); p=PROFILES.get(code)
    if not p or hashlib.sha256(b).hexdigest()!=p['sha256'] or hashlib.sha1(b).hexdigest()!=p['sha1'] or len(b)!=p['size']: raise ValueError('Unmapped ROM revision; use compatibility runtime')
    word=struct.unpack_from('<I',b)[0]
    if word>>24!=0xea: raise ValueError('Not an unconditional ARM reset branch')
    off=word&0xffffff; off=off-(1<<24) if off&(1<<23) else off
    dest=BASE+8+off*4
    if not BASE+192<=dest<BASE+len(b) or dest!=p['reset_target']: raise ValueError('Reset branch differs from reviewed profile')
    if 'subsystems' in p:
        t=p['subsystems']; addr=struct.unpack_from('<I',b,t['pointer']-BASE)[0]
        if addr!=t['table'] or list(struct.unpack_from('<21I',b,addr-BASE))!=t['targets']: raise ValueError('Subsystem dispatch table differs')
    return code,p

def config(code,p):
    # Start at the actual cartridge reset vector. Exclude header and padding,
    # not executable startup instructions. No speculative callback seeds.
    result=f'''# Discovery-only: no campaign compatibility claimed.\n[program]\nname = "{code}"\nid = "{code.lower()}"\nload_address = 0x{BASE:08x}\nsize = 0x{p['size']:x}\nentry_pc = 0x{BASE:08x}\nspeculative_literal_harvest = false\nstatic_resume_all = true\n\n[identity]\nsha1 = "{p['sha1']}"\n\n[[data_range]]\nstart = 0x{BASE+4:08x}\nend = 0x{p['reset_target']:08x}\nnote = "Cartridge header and reset padding"\n'''
    if 'subsystems' in p:
        t=p['subsystems']; names={0:'title',1:'game_state',2:'jack_in',4:'logo',9:'request_bbs',10:'submenu',11:'shop',13:'chip_trader',17:'request_bbs_control',18:'email'}
        result+=f'\n[[data_range]]\nstart = 0x{t["table"]:08x}\nend = 0x{t["table"]+4*len(t["targets"]):08x}\nnote = "Verified BN6 main subsystem pointer table"\n'
        for i,addr in enumerate(t['targets']):
            if addr:
                result+=f'\n[[extra_func]]\naddr = 0x{addr&~1:08x}\nmode = "thumb"\nname = "bn6_main_{i:02x}_{names.get(i,"handler")}"\nnote = "Exact revision main subsystem slot {i}"\n'
    return result

def main():
    ap=argparse.ArgumentParser();ap.add_argument('rom',type=pathlib.Path);ap.add_argument('--output',type=pathlib.Path,required=True);a=ap.parse_args()
    b=read_rom(a.rom);code,p=inspect(b);a.output.mkdir(parents=True,exist_ok=True)
    t=config(code,p);tomllib.loads(t)
    (a.output/'game.toml').write_text(t);(a.output/'cartridge.gba').write_bytes(b)
    (a.output/'identity.json').write_text(json.dumps({'code':code,**p,'native_executable':False,'status':'discovery configuration only'},indent=2)+'\n')
    print(code, 'verified; private discovery inputs prepared')
if __name__=='__main__':main()
