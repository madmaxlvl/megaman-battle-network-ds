#!/usr/bin/env python3
"""Private local generation. No network, uploads, or source repository writes."""
import argparse, hashlib, importlib.util, json, os, pathlib, subprocess, sys, tempfile
ROOT=pathlib.Path(__file__).resolve().parents[1]
sp=importlib.util.spec_from_file_location('profiles',ROOT/'scripts/native-profiles.py'); m=importlib.util.module_from_spec(sp); sp.loader.exec_module(m)

def discover(directory, codes):
    found={}
    for f in sorted(directory.iterdir()):
        if not f.is_file() or f.suffix.lower() not in ('.gba','.zip'):continue
        try: b=m.read_rom(f); code,p=m.inspect(b)
        except (OSError,ValueError,UnicodeError, __import__('zipfile').BadZipFile):continue
        if code in codes and code not in found:found[code]=f
    return found

def run(compiler,romdir,work,codes):
    compiler=compiler.resolve();romdir=romdir.resolve();work=work.resolve()
    if not compiler.is_file() or not os.access(compiler,os.X_OK):raise ValueError('Compiler is not executable')
    if work==ROOT or ROOT in work.parents:raise ValueError('Private output must be outside source repository')
    work.mkdir(mode=0o700,parents=True,exist_ok=True)
    report={'stage':'private-code-generation-only','games':{}}
    found=discover(romdir,codes)
    for code in codes:
        rec={'status':'missing'};report['games'][code]=rec
        if code not in found:continue
        b=m.read_rom(found[code]);verified,p=m.inspect(b)
        assert verified==code
        dest=pathlib.Path(tempfile.mkdtemp(prefix=code+'-',dir=work));rec['status']='profile-verified'
        (dest/'cartridge.gba').write_bytes(b);(dest/'game.toml').write_text(m.config(code,p));(dest/'identity.json').write_text(json.dumps({'code':code,'sha1':p['sha1']}))
        gen=dest/'generated';log=dest/'codegen.log'
        try:
            with log.open('w') as out:subprocess.run([str(compiler),'--rom',str(dest/'cartridge.gba'),'--config',str(dest/'game.toml'),'--out',str(gen),'--max-functions','20000'],stdout=out,stderr=subprocess.STDOUT,check=True,timeout=3600,cwd=dest)
            files=[gen/'recompiled.h',gen/'dispatch_table.cpp',*gen.glob('recompiled_*.cpp')]
            if len(files)<3 or any(not f.is_file() or not f.stat().st_size for f in files):raise ValueError('missing generated output')
            rec.update(status='generated-not-executed',shards=len(files)-2)
        except subprocess.CalledProcessError as e:rec.update(status='codegen-failed',exit_code=e.returncode)
        except subprocess.TimeoutExpired:rec['status']='codegen-timeout'
        except (ValueError,OSError):rec['status']='invalid-output'
        print(code,rec['status'],flush=True)
    # Only codes, stage outcomes and counts. Never report paths or code content.
    result=work/'summary.json';temp=work/'summary.tmp';temp.write_text(json.dumps(report,indent=2)+'\n');temp.replace(result)
    return report

def main():
    ap=argparse.ArgumentParser();ap.add_argument('compiler',type=pathlib.Path);ap.add_argument('roms',type=pathlib.Path);ap.add_argument('output',type=pathlib.Path);ap.add_argument('--all',action='store_true');a=ap.parse_args();os.umask(0o077)
    codes=list(m.PROFILES) if a.all else ['BR6E','BR5E'];report=run(a.compiler,a.roms,a.output,codes);print(json.dumps(report,indent=2));return 0 if all(v['status']=='generated-not-executed' for v in report['games'].values()) else 1
if __name__=='__main__':sys.exit(main())
