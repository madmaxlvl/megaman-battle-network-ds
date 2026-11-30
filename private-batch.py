#!/usr/bin/env python3
"""Private local AOT batch: exact ROM identity, generate and optionally desktop-link.
Does not upload any user files. Never claims a successful game boot from codegen.
"""
import pathlib, sys, importlib.util, json, subprocess, os, tempfile
from importlib.machinery import SourceFileLoader
romdir,work,root,up=map(pathlib.Path,sys.argv[1:]); spec=importlib.util.spec_from_file_location('profiles',root/'scripts/native-profiles.py');m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
report={code:{'status':'missing'} for code in m.PROFILES}
for path in sorted(romdir.iterdir()):
 if path.suffix.lower() not in ('.gba','.zip') or not path.is_file():continue
 try:b=m.read_rom(path);code,p=m.inspect(b)
 except (OSError,ValueError,UnicodeError) as e: print('Skipped unsupported input:',path.name,str(e));continue
 if report[code]['status']!='missing':continue
 dest=pathlib.Path(tempfile.mkdtemp(prefix=code+'-',dir=work)); rec=report[code]={'status':'profile-verified','directory':str(dest),'sha1':p['sha1']}
 (dest/'cartridge.gba').write_bytes(b);(dest/'game.toml').write_text(m.config(code,p));(dest/'identity.json').write_text(json.dumps({'code':code,'sha1':p['sha1']}))
 cmd=[str(work/'compiler/gba_recompile'),'--rom',str(dest/'cartridge.gba'),'--config',str(dest/'game.toml'),'--out',str(dest/'generated'),'--max-functions',os.environ.get('BN_MAX_FUNCTIONS','20000')]
 try:
  with (dest/'codegen.log').open('w') as log: subprocess.run(cmd,stdout=log,stderr=subprocess.STDOUT,check=True,timeout=3600)
  gen=dest/'generated'
  if not (gen/'dispatch_table.cpp').stat().st_size or not (gen/'recompiled.h').stat().st_size or not list(gen.glob('recompiled_*.cpp')):raise RuntimeError('Incomplete code generation')
  rec['status']='generated-not-executed'
  if os.environ.get('BN_LINK_GAME')=='1':
   with (dest/'link.log').open('w') as log:subprocess.run(['bash',str(root/'scripts/build-native-host.sh'),str(up),str(dest/'host'),str(gen),str(dest/'cartridge.gba'),'game'],stdout=log,stderr=subprocess.STDOUT,check=True,timeout=7200)
   rec['status']='desktop-linked-not-executed'
   if os.environ.get('BN_BOOT_GAME')=='1':
    spec2=importlib.util.spec_from_loader('private_boot',SourceFileLoader('private_boot',str(root/'scripts/private-boot.py')));boot=importlib.util.module_from_spec(spec2);spec2.loader.exec_module(boot)
    rec['boot']=boot.boot(dest/'host/bn_native_host',dest/'cartridge.gba',pathlib.Path(os.environ['BN_PRIVATE_BIOS']),dest/'boot');rec['status']='boot-smoke-only-not-campaign-validated'
 except (OSError,ValueError,RuntimeError,subprocess.SubprocessError) as e:rec['status']='failed';rec['error']=str(e)
 finally:
  (work/'private-report.json').write_text(json.dumps(report,indent=2)+'\n');print(code,rec['status'],flush=True)
(work/'private-report.json').write_text(json.dumps(report,indent=2)+'\n')
if any(x['status'] not in (('boot-smoke-only-not-campaign-validated',) if os.environ.get('BN_BOOT_GAME')=='1' else ('generated-not-executed','desktop-linked-not-executed')) for x in report.values()):sys.exit(1)
