#!/usr/bin/env python3
"""Private real-game boot smoke. Never uploads logs, BIOS, ROM, code or frames."""
import hashlib,json,os,pathlib,re,struct,subprocess,sys

def validate(log,frame,coverage,frames):
    matches=re.findall(r'final_pc=0x[0-9a-fA-F]+[^\n]*\bppu_frames=(\d+)',log)
    if not matches or int(matches[-1])<frames:raise ValueError('Runtime did not reach requested frame count')
    b=frame.read_bytes()
    if len(b)<54 or b[:2]!=b'BM':raise ValueError('Missing valid BMP framebuffer')
    off=struct.unpack_from('<I',b,10)[0];w,h=struct.unpack_from('<ii',b,18);bits=struct.unpack_from('<H',b,28)[0]
    if (w,abs(h))!=(240,160) or bits not in (24,32) or off<54 or off+((w*(bits//8)+3)//4*4)*abs(h)>len(b):raise ValueError('Unexpected framebuffer dimensions or encoding')
    # A nonuniform buffer proves rendering activity, not correct gameplay.
    stride=((w*(bits//8)+3)//4)*4; sample={b[off+y*stride+x*(bits//8):off+y*stride+x*(bits//8)+3] for y in range(abs(h)) for x in range(w)}
    if len(sample)<2:raise ValueError('Framebuffer is uniform; boot unverified')
    data=json.loads(coverage.read_text());
    if not isinstance(data,dict) or not data:raise ValueError('Missing coverage diagnostic')
    return {'frames':int(matches[-1]),'frame_sha256':hashlib.sha256(b).hexdigest(),'distinct_rgb':len(sample),'coverage':data,'status':'boot-smoke-only-not-campaign-validated'}

def boot(host,rom,bios,work,frames=600):
    host,rom,bios,work=(p.resolve() for p in (host,rom,bios,work));work.mkdir(mode=0o700,parents=True,exist_ok=False)
    env=os.environ.copy();cov=work/'coverage.json';bmp=work/'frame.bmp';env['GBARECOMP_COVERAGE_JSON']=str(cov);env['GBARECOMP_MISS_FRAG']=str(work/'misses.toml.frag')
    sha=hashlib.sha1(bios.read_bytes()).hexdigest();cmd=[str(host),'--no-window','--rom',str(rom),'--bios',str(bios),'--bios-sha1',sha,'--frames',str(frames),'--dump-bmp',str(bmp),'--save-path',str(work/'test.sav')]
    log=work/'boot.log'
    with log.open('w') as f:subprocess.run(cmd,cwd=work,env=env,stdout=f,stderr=subprocess.STDOUT,check=True,timeout=1200)
    result=validate(log.read_text(errors='replace'),bmp,cov,frames);(work/'boot-report.json').write_text(json.dumps(result,indent=2)+'\n');return result

if __name__=='__main__':
    if len(sys.argv)!=5:raise SystemExit('Usage: private-boot.py HOST ROM BIOS NEW_PRIVATE_BOOT_DIRECTORY')
    os.umask(0o077);print(json.dumps(boot(*map(pathlib.Path,sys.argv[1:])),indent=2))
