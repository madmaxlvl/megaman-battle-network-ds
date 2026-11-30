package com.battlenetworkds.player;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
/** ROM-derived installation data. This does not compile or execute cartridge code. */
final class CartridgePackage {
    static final Map<String,String> known=new HashMap<>();
    static {
        known.put("A3XE","8c6767788f99dc9e2af0c9d75513b227c7c42d6d452d6165c8e08850af78e273");
        known.put("A6BE","a161aa80e9ee7e07e85bda5d1c93ad3d1415e35aee88380fe117997ebaf6c1c2");
        known.put("AE2E","61a8324c5179f0f8f6b0078aaa1237ea7ac0b3c5a8370c5ba8136c513a22cf2d");
        known.put("AREE","87bc7257f2f9ed0acc9f4874177e474e3d339d1e23a0b621d2d8edd73c1a09ed");
        known.put("B4BE","63ea187c792f4bfcd077f92c3a509fa09ed422993aee9480c39dfdf6a561c5c1");
        known.put("B4WE","b04adfca9cae47fc9241e70c88e49b16ee9e75d796ab4ee90940401a6c1d5514");
        known.put("BR5E","572e113eeb53bb29cd9ff8acb9db265cfd48c5e509c8d0e6420b58e71e442cf2");
        known.put("BR6E","a37c1028adb72082b51e142321fa437967bc54b6f46730a53f6581ad455ad670");
        known.put("BRBE","b35f5890f54784c9d90a896dc5ac4831d43acc9f94e8c42816742fcfa6b41a7b");
        known.put("BRKE","d4b7aefc3918c9f801c84cfd1322c2cdbb9d13c2e3271b3c3f8f9927480f2633");
    }
    static String sha(byte[] data)throws Exception {StringBuilder out=new StringBuilder(); for(byte x:MessageDigest.getInstance("SHA-256").digest(data))out.append(String.format(Locale.ROOT,"%02x",x&255));return out.toString();}
    static int u16(byte[] b,int p){return (b[p]&255)|((b[p+1]&255)<<8);}
    static int u32(byte[] b,int p){return u16(b,p)|(u16(b,p+2)<<16);}
    static final class Data {
        final String code,hash,manifest; final byte[] tiles,maps; final boolean verified;
        Data(String c,String h,String m,byte[] t,byte[] l,boolean v){code=c;hash=h;manifest=m;tiles=t;maps=l;verified=v;}
    }
    static Data inspect(byte[] b)throws Exception {
        if(b.length<192||b.length>32*1024*1024||(b[0xb2]&255)!=0x96)throw new IOException("Invalid cartridge header");
        int check=-25;for(int i=0xa0;i<=0xbc;i++)check-=b[i]&255;
        if((check&255)!=(b[0xbd]&255))throw new IOException("Invalid header checksum");
        String code=new String(b,0xac,4,StandardCharsets.US_ASCII),hash=sha(b);
        boolean verified=hash.equals(known.get(code));byte[] tiles=null,maps=null;
        if(verified&&(code.equals("BR5E")||code.equals("BR6E"))){
            int t=code.equals("BR5E")?0x6c8058:0x6ca10c, p=code.equals("BR5E")?0x121394:0x11f5b8;
            if(t+2880>b.length||p+32>b.length)throw new IOException("PET data truncated");
            tiles=Arrays.copyOfRange(b,t,t+2880); maps=new byte[288];
            for(int n=0;n<8;n++){int off=u32(b,p+n*4)-0x08000000;if(off<0||off>b.length-36)throw new IOException("Invalid PET tile map");for(int k=0;k<18;k++){int idx=u16(b,off+k*2)&1023;if(idx<0x29a||idx>=0x29a+90)throw new IOException("Invalid PET tile index");}System.arraycopy(b,off,maps,n*36,36);}
        }
        String safeCode=code.matches("[A-Z0-9]{4}")?code:"UNKNOWN";
        String manifest="schema=1\ncode="+safeCode+"\nsha256="+hash+"\nsize="+b.length+"\nrevision="+(b[0xbc]&255)+"\nverified="+verified+"\nruntime=mgba\nnativeExecutable=false\nassetStatus="+(tiles!=null?"pet-labels-extracted":"metadata-only")+"\n";
        if(tiles!=null)manifest+="tiles.sha256="+sha(tiles)+"\nmaps.sha256="+sha(maps)+"\n";
        return new Data(code,hash,manifest,tiles,maps,verified);
    }
}
