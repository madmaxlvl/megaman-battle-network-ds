package com.battlenetworkds.player;
/** Exact BN6 4bpp tile decode. RGB555 palette, row-major 8x8 tiles. */
final class ChipArt {
 static int[] decode(byte[] b,int tiles,int palette,int columns,int rows,boolean transparent){
  if(columns<1||columns>7||rows<1||rows>6||tiles<0||palette<0||tiles>b.length-columns*rows*32||palette>b.length-32)return null;
  int[] colors=new int[16];for(int i=0;i<16;i++){int v=CartridgePackage.u16(b,palette+2*i);colors[i]=(i==0&&transparent?0:0xff000000|((v&31)*255/31<<16)|(((v>>>5)&31)*255/31<<8)|((v>>>10&31)*255/31));}
  int[] pixels=new int[columns*8*rows*8];for(int ty=0;ty<rows;ty++)for(int tx=0;tx<columns;tx++)for(int y=0;y<8;y++)for(int x=0;x<8;x++){int v=b[tiles+(ty*columns+tx)*32+y*4+x/2]&255;pixels[(ty*8+y)*columns*8+tx*8+x]=colors[(v>>>(4*(x&1)))&15];}return pixels;
 }
 static int offset(byte[] b,int at){long v=Integer.toUnsignedLong(CartridgePackage.u32(b,at));return v>=0x08000000L&&v<0x08000000L+b.length?(int)(v-0x08000000L):-1;}
}
