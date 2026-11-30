package com.battlenetworkds.player;
import java.io.*;import java.util.*;
class RomPatchTest {
 static void eq(byte[] a,byte[] b){if(!Arrays.equals(a,b))throw new AssertionError();}
 static void le(ByteArrayOutputStream b,int x){for(int i=0;i<4;i++)b.write(x>>>(8*i)&255);}
 static byte[] finish(ByteArrayOutputStream b,byte[] s,byte[] t){le(b,RomPatch.crc(s,s.length));le(b,RomPatch.crc(t,t.length));byte[] p=b.toByteArray();le(b,RomPatch.crc(p,p.length));return b.toByteArray();}
 public static void main(String[] a)throws Exception{byte[] s={1,2,3},t={1,9,3};byte[] ips={'P','A','T','C','H',0,0,1,0,1,9,'E','O','F'};eq(t,RomPatch.apply(s,ips));ByteArrayOutputStream b=new ByteArrayOutputStream();b.write(new byte[]{'U','P','S','1',(byte)0x83,(byte)0x83,(byte)0x81,11,0});byte[] ups=finish(b,s,t);eq(t,RomPatch.apply(s,ups));b.reset();b.write(new byte[]{'B','P','S','1',(byte)0x83,(byte)0x83,(byte)0x80,(byte)0x80,(byte)0x81,9,(byte)0x80});byte[] bps=finish(b,s,t);eq(t,RomPatch.apply(s,bps));eq(s,new byte[]{1,2,3});bps[5]^=1;try{RomPatch.apply(s,bps);throw new AssertionError();}catch(IOException expected){}try{RomPatch.apply(s,Arrays.copyOf(ips,10));throw new AssertionError();}catch(IOException expected){}System.out.println("IPS/UPS/BPS patch fixtures passed");}
}
