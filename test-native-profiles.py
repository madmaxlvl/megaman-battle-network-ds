#!/usr/bin/env python3
import importlib.util, pathlib, sys, tempfile, tomllib
s=importlib.util.spec_from_file_location('profiles',pathlib.Path(__file__).with_name('native-profiles.py'));m=importlib.util.module_from_spec(s);s.loader.exec_module(m)
assert len(m.PROFILES)==10
for code,p in m.PROFILES.items():
    t=tomllib.loads(m.config(code,p));assert t['program']['entry_pc']==m.BASE;assert t['data_range'][0]['end']==p['reset_target'];assert t['identity']['sha1']==p['sha1'];assert p['reset_target'] in (m.BASE+0xc0,m.BASE+0xd0)
for code in ('BR5E','BR6E'):
    p=m.PROFILES[code]; t=tomllib.loads(m.config(code,p)); seeds=t['extra_func']; assert len(seeds)==(19 if code=='BR5E' else 18)
    assert {x['addr'] for x in seeds}=={x&~1 for x in p['subsystems']['targets'] if x}
    assert all(x['mode']=='thumb' for x in seeds)
    assert t['data_range'][1]['end']==0x080003a0
    print(code,len(seeds),'verified subsystem discovery roots')
for path in sys.argv[1:]:
    b=m.read_rom(pathlib.Path(path));code,p=m.inspect(b);assert code in m.PROFILES
    bad=bytearray(b);bad[-1]^=1
    try: m.inspect(bad)
    except ValueError: pass
    else: raise AssertionError('Modified cartridge accepted')
    print(code,'exact ROM and altered-ROM rejection passed')
print('10 discovery config structures passed')
