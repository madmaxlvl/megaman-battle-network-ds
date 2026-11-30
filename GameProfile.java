package com.battlenetworkds.player;
import java.util.*;
import android.graphics.Bitmap;
final class GameProfile {
    static final String GREGAR="572e113eeb53bb29cd9ff8acb9db265cfd48c5e509c8d0e6420b58e71e442cf2";
    static final String FALZAR="a37c1028adb72082b51e142321fa437967bc54b6f46730a53f6581ad455ad670";
    static final Map<String,String> titles=new HashMap<>();
    static {String[][] list={{"AREE","Battle Network"},{"AE2E","Battle Network 2"},{"A6BE","Battle Network 3 White"},{"A3XE","Battle Network 3 Blue"},{"B4BE","Battle Network 4 Blue Moon"},{"B4WE","Battle Network 4 Red Sun"},{"BRKE","Battle Network 5 Team Colonel"},{"BRBE","Battle Network 5 Team ProtoMan"},{"BR5E","Battle Network 6 Gregar"},{"BR6E","Battle Network 6 Falzar"}};for(String[] x:list)titles.put(x[0],x[1]);}
    static String name(Rom r){return r==null?"PERSONAL TERMINAL":titles.getOrDefault(r.code,r.title);}
    static boolean adapter(Rom r){return r!=null&&(GREGAR.equals(r.hash)||FALZAR.equals(r.hash));}
    static int accent(Rom r){if(r==null)return 0xff39d8ec;switch(r.code){case "BR5E":case "B4WE":return 0xffffb65b;case "BR6E":case "B4BE":return 0xff6ed6ff;case "A6BE":return 0xffddefff;case "BRKE":return 0xffa5e49c;default:return 0xff65ddf0;}}
    // GBA 4bpp PET label tiles; only decode the exact supported hashes.
    static Bitmap[] labels(Rom r,byte[] b){if(!adapter(r))return null;int tiles=GREGAR.equals(r.hash)?0x6c8058:0x6ca10c,table=GREGAR.equals(r.hash)?0x121394:0x11f5b8;Bitmap[] out=new Bitmap[8];
        int[] palette={0x00000000,0xff37617e,0xff14334b,0xff0a1c29,0xff537d92,0xffdffaff,0xffdffaff,0xffdffaff,0xffdffaff,0xffdffaff,0xffdffaff,0xffdffaff,0xffdffaff,0xffa6e7f3,0xff74adc1,0xfff8ffff};
        for(int i=0;i<8;i++){int map=u32(b,table+i*4)-0x08000000;if(map<0||map>b.length-36)return null;int[] pix=new int[72*16];for(int k=0;k<18;k++){int entry=u16(b,map+k*2),tile=(entry&1023)-0x29a;if(tile<0||tile>=90)return null;for(int y=0;y<8;y++)for(int x=0;x<8;x++){int xx=(entry&0x400)!=0?7-x:x,yy=(entry&0x800)!=0?7-y:y;int v=b[tiles+tile*32+yy*4+xx/2]&255;pix[(k/9*8+y)*72+k%9*8+x]=palette[(v>>((xx&1)*4))&15];}}out[i]=Bitmap.createBitmap(pix,72,16,Bitmap.Config.ARGB_8888);}return out;
    }
    static int u16(byte[] b,int x){return (b[x]&255)|((b[x+1]&255)<<8);}static int u32(byte[] b,int x){return u16(b,x)|(u16(b,x+2)<<16);}
}
