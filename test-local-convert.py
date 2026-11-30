import importlib.util,pathlib,tempfile,os,json,sys
p=pathlib.Path(__file__).with_name('local-convert.py');s=importlib.util.spec_from_file_location('convert',p);m=importlib.util.module_from_spec(s);s.loader.exec_module(m)
with tempfile.TemporaryDirectory() as d:
 root=pathlib.Path(d);roms=root/'roms';roms.mkdir();(roms/'bad.gba').write_bytes(b'bad');tool=root/'compiler';tool.write_text('#!/bin/sh\nexit 0\n');tool.chmod(0o700)
 r=m.run(tool,roms,root/'out',['BR6E','BR5E']);assert r['games']['BR6E']['status']=='missing';assert str(root) not in (root/'out/summary.json').read_text()
 try:m.run(tool,roms,m.ROOT/'private-test-output',['BR6E']);raise AssertionError('accepted repository output')
 except ValueError:pass
 # With supplied actual ROMs, test the private pipeline using a fake compiler.
 # This is orchestration only; never call its output native code.
 if len(sys.argv)>1:
  romdir=pathlib.Path(sys.argv[1]);tool.write_text('''#!/usr/bin/env python3
import sys,pathlib
p=pathlib.Path(sys.argv[sys.argv.index('--out')+1]);p.mkdir();[(p/n).write_text('// test fixture, not generated game code\\n') for n in ('recompiled.h','dispatch_table.cpp','recompiled_000.cpp')]
''');r=m.run(tool,romdir,root/'fixture-output',list(m.m.PROFILES));assert all(v['status']=='generated-not-executed' for v in r['games'].values());assert str(root) not in json.dumps(r);print('Ten real ROMs accepted by local orchestration fixture (fake compiler, no real codegen)')
print('Local conversion privacy and orchestration fixtures passed')
