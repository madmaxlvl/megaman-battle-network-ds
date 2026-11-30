package com.battlenetworkds.player;
import java.nio.file.*;
public class ChipCatalogTest {
 public static void main(String[] args)throws Exception {
  byte[] tile=new byte[64];tile[0]=0x21;tile[34]=31;tile[37]=0x7c;int[] px=ChipArt.decode(tile,0,32,1,1,true);if(px[0]!=0xffff0000||px[1]!=0xff0000ff||px[2]!=0||ChipArt.decode(tile,33,32,1,1,true)!=null)throw new AssertionError("Tile decoder");if(ChipCatalog.collected(null,1)!=-1)throw new AssertionError();int[] d=new int[143];java.util.Arrays.fill(d,-1);d[79]=0x40;if(ChipCatalog.collected(d,1)!=1||ChipCatalog.collected(d,2)!=0||ChipCatalog.collected(d,8)!=-1)throw new AssertionError();
  for(String arg:args){byte[] b=Files.readAllBytes(Path.of(arg));ChipCatalog c=ChipCatalog.read(b);if(c==null)continue;if(!c.title(1).equals("Cannon")||c.chips[1].power!=40||c.recipes.size()!=43||c.recipes.get(0).result!=339||c.list(0).size()<190)throw new AssertionError("Bad catalog");if(c.icons[1]==null||c.icons[1].length!=256||c.art[1]==null||c.art[1].length!=2688||java.util.Arrays.stream(c.art[1]).distinct().count()<3)throw new AssertionError("Bad chip artwork");System.out.println("Catalog entries: "+c.list(-1).size()+" / PA recipes: "+c.recipes.size()+" / "+c.recipe(c.recipes.get(0)));b[b.length-1]^=1;if(ChipCatalog.read(b)!=null)throw new AssertionError("Changed ROM accepted");}
  System.out.println("Chip catalog tests passed");
 }
}
