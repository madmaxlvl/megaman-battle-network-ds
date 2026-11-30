import importlib.util,pathlib,struct,tempfile,json
p=pathlib.Path(__file__).with_name('private-boot.py');s=importlib.util.spec_from_file_location('boot',p);m=importlib.util.module_from_spec(s);s.loader.exec_module(m)
with tempfile.TemporaryDirectory() as d:
 r=pathlib.Path(d); f=r/'frame.bmp'; c=r/'coverage.json'; c.write_text('{"fixture":true}');w,h=240,160; b=bytearray(54+w*h*3);b[:2]=b'BM';struct.pack_into('<I',b,2,len(b));struct.pack_into('<I',b,10,54);struct.pack_into('<IiiHH',b,14,40,w,h,1,24);b[55]=255;f.write_bytes(b)
 assert m.validate('final_pc=0x08000000 ppu_frames=600 frames_presented=0',f,c,600)['frames']==600
 for log in ('no final pc','final_pc=0x08000000 ppu_frames=599'):
  try:m.validate(log,f,c,600);raise AssertionError('accepted incomplete boot')
  except ValueError:pass
 b[55]=0;f.write_bytes(b)
 try:m.validate('final_pc=0x08000000 ppu_frames=600',f,c,600);raise AssertionError('accepted blank framebuffer')
 except ValueError:pass
 print('Private boot report validation fixtures passed (no actual game executed)')
