package com.battlenetworkds.player;
import java.io.*;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.zip.*;
final class Rom {
    static final int MAX=32*1024*1024;
    final File file; final String title,code,hash; final int revision;
    Rom(File file,byte[] b)throws Exception{
        if(b.length<192||b.length>MAX||(b[0xb2]&255)!=0x96)throw new IOException("Invalid GBA ROM header");
        int checksum=0; for(int i=0xa0;i<=0xbc;i++)checksum-=b[i]&255;
        if(((checksum-0x19)&255)!=(b[0xbd]&255))throw new IOException("Invalid GBA header checksum");
        this.file=file;title=new String(b,0xa0,12,java.nio.charset.StandardCharsets.US_ASCII).replaceAll("[^ -~]","").trim();
        code=new String(b,0xac,4,java.nio.charset.StandardCharsets.US_ASCII);revision=b[0xbc]&255;
        byte[] digest=MessageDigest.getInstance("SHA-256").digest(b);StringBuilder s=new StringBuilder();for(byte x:digest)s.append(String.format(Locale.ROOT,"%02x",x&255));hash=s.toString();
    }
    static byte[] read(InputStream in,int max)throws IOException{try(InputStream input=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[65536];int n;while((n=input.read(buf))!=-1){if(out.size()+n>max)throw new IOException("File exceeds size limit");out.write(buf,0,n);}return out.toByteArray();}}
    static byte[] readRom(InputStream raw)throws IOException{try(BufferedInputStream in=new BufferedInputStream(raw)){in.mark(4);int a=in.read(),b=in.read();in.reset();if(a!=0x50||b!=0x4b)return read(in,MAX);try(ZipInputStream zip=new ZipInputStream(in)){ZipEntry e;byte[] result=null;while((e=zip.getNextEntry())!=null){if(!e.isDirectory()&&e.getName().toLowerCase(Locale.ROOT).endsWith(".gba")){if(result!=null)throw new IOException("ZIP must contain exactly one GBA ROM");ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[65536];int n;while((n=zip.read(buf))!=-1){if(out.size()+n>MAX)throw new IOException("ROM too large");out.write(buf,0,n);}result=out.toByteArray();}zip.closeEntry();}if(result==null)throw new IOException("No .gba file in ZIP");return result;}}}
    static void write(File f,byte[] b)throws IOException{android.util.AtomicFile a=new android.util.AtomicFile(f);FileOutputStream stream=a.startWrite();try{stream.write(b);a.finishWrite(stream);}catch(IOException|RuntimeException e){a.failWrite(stream);throw e;}}
}
