package com.battlenetworkds.player;
import java.io.*;
import java.nio.charset.StandardCharsets;
import android.content.Context;
final class GameInstaller {
    static String install(Context context,byte[] bytes)throws Exception {
        CartridgePackage.Data d=CartridgePackage.inspect(bytes);
        File dir=new File(context.getFilesDir(),"installed/"+d.hash);
        if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create game package");
        // Manifest is the commit marker, published only after all local assets are written.
        File manifest=new File(dir,"manifest.properties");
        if(d.tiles!=null){Rom.write(new File(dir,"pet-tiles.4bpp"),d.tiles);Rom.write(new File(dir,"pet-maps.bin"),d.maps);}
        Rom.write(manifest,d.manifest.getBytes(StandardCharsets.UTF_8));
        return d.verified?(d.tiles!=null?"PET ASSETS READY":"PROFILE READY"):"COMPATIBILITY MODE";
    }
    static String status(Context c,Rom r){if(r==null)return "NO CARTRIDGE";File f=new File(c.getFilesDir(),"installed/"+r.hash+"/manifest.properties");if(!f.isFile())return "NOT PREPARED";return r.hash.equals(CartridgePackage.known.get(r.code))?"PACKAGE READY · mGBA":"COMPATIBILITY · mGBA";}
}
