package com.battlenetworkds.player;
import java.nio.file.*;
public class CartridgePackageTest {
 public static void main(String[] args)throws Exception {
  byte[] b=new byte[192];byte[] c="BR6E".getBytes();System.arraycopy(c,0,b,0xac,4);b[0xb2]=(byte)0x96;int sum=-25;for(int i=0xa0;i<=0xbc;i++)sum-=b[i]&255;b[0xbd]=(byte)sum;
  CartridgePackage.Data d=CartridgePackage.inspect(b);
  if(d.verified||d.tiles!=null||!d.manifest.contains("nativeExecutable=false"))throw new AssertionError("Unknown ROM did not fail closed");
  b[0xbd]++;try{CartridgePackage.inspect(b);throw new AssertionError("Bad checksum accepted");}catch(java.io.IOException expected){}
  for(String arg:args){d=CartridgePackage.inspect(Files.readAllBytes(Path.of(arg)));if(!d.verified)throw new AssertionError("Unexpected hash "+d.code);if(d.code.equals("BR5E")||d.code.equals("BR6E")){if(d.tiles.length!=2880||d.maps.length!=288)throw new AssertionError("Assets");}System.out.println(d.code+" verified; "+(d.tiles==null?"metadata":"PET assets"));}
  System.out.println("Cartridge package tests passed");
 }
}
