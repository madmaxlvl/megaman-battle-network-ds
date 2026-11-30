package com.battlenetworkds.player;
import java.nio.file.*;
public class ChipCatalogTest {
 public static void main(String[] args)throws Exception {
  if(ChipCatalog.collected(null,1)!=-1)throw new AssertionError();int[] d=new int[143];java.util.Arrays.fill(d,-1);d[79]=0x40;if(ChipCatalog.collected(d,1)!=1||ChipCatalog.collected(d,2)!=0||ChipCatalog.collected(d,8)!=-1)throw new AssertionError();
  for(String arg:args){byte[] b=Files.readAllBytes(Path.of(arg));ChipCatalog c=ChipCatalog.read(b);if(c==null)continue;if(!c.title(1).equals("Cannon")||c.chips[1].power!=40||c.recipes.size()!=43||c.recipes.get(0).result!=339||c.list(0).size()<190)throw new AssertionError("Bad catalog");System.out.println("Catalog entries: "+c.list(-1).size()+" / PA recipes: "+c.recipes.size()+" / "+c.recipe(c.recipes.get(0)));b[b.length-1]^=1;if(ChipCatalog.read(b)!=null)throw new AssertionError("Changed ROM accepted");}
  System.out.println("Chip catalog tests passed");
 }
}
