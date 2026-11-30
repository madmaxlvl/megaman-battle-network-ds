package com.battlenetworkds.player;
import java.util.*;
/** Locally decoded, revision-gated BN6 data. No cartridge assets bundled. */
final class ChipCatalog {
 static final class Chip {
  final int id,kind,number,element,power,mb,rarity; final boolean dynamic; final String name; final int[] codes;
  Chip(int i,int k,int n,int e,int p,int m,int r,boolean d,String s,int[] c){id=i;kind=k;number=n;element=e;power=p;mb=m;rarity=r;dynamic=d;name=s;codes=c;}
  String codesText(){StringBuilder b=new StringBuilder();for(int c:codes){if(b.length()>0)b.append(' ');b.append(letter(c));}return b.toString();}
 }
 static final class Recipe {final int result,count,kind;final int[] ingredients;Recipe(int r,int n,int k,int[] a){result=r;count=n;kind=k;ingredients=a;}}
 final Chip[] chips=new Chip[411];final ArrayList<Recipe> recipes=new ArrayList<>();final int[][] icons=new int[411][],art=new int[411][];
 static int u8(byte[] b,int o){return b[o]&255;}static int u16(byte[] b,int o){return CartridgePackage.u16(b,o);}
 static int ptr(byte[] b,int o){int p=CartridgePackage.u32(b,o)-0x08000000;if(p<0||p>=b.length)throw new IllegalArgumentException("Invalid ROM pointer");return p;}
 static String letter(int c){return c==26?"*":c>=0&&c<26?String.valueOf((char)('A'+c)):"?";}
 static String name(byte[] b,int base,int limit,int i){int pos=base+u16(b,base+i*2);if(pos<base||pos>=limit)throw new IllegalArgumentException("Name pointer outside archive");StringBuilder s=new StringBuilder();for(int j=0;j<24&&pos<limit;j++,pos++){int v=u8(b,pos);if(v==0xe6)break;if(v==0)s.append(' ');else if(v>=1&&v<=10)s.append((char)('0'+v-1));else if(v>=11&&v<=36)s.append((char)('A'+v-11));else if(v>=38&&v<=63)s.append((char)('a'+v-38));else if(v==0x9e)s.append('+');else s.append('?');}return s.toString().trim();}
 static ChipCatalog read(byte[] b)throws Exception {String code=new String(b,0xac,4,java.nio.charset.StandardCharsets.US_ASCII);if(!code.equals("BR5E")&&!code.equals("BR6E"))return null;if(!CartridgePackage.sha(b).equals(CartridgePackage.known.get(code)))return null;return decode(b);}
 private static ChipCatalog decode(byte[] b){ChipCatalog out=new ChipCatalog();int a=ptr(b,0x27d2c),z=ptr(b,0x27d30),end=ptr(b,0x27d50);if(a>=z||z>=end)throw new IllegalArgumentException("Unexpected name archives");for(int id=1;id<411;id++){int p=0x21da8+id*44;String n=name(b,id<256?a:z,id<256?z:end,id&255);int k=u8(b,p+7),number=u8(b,p+21),flags=u8(b,p+9);if(n.isEmpty()||k>4||(flags&0x40)==0||number==0)continue;int[] codes=new int[4];int len=0;for(int j=0;j<4;j++){int c=u8(b,p+j);if(c<=26)codes[len++]=c;}out.chips[id]=new Chip(id,k,number,u8(b,p+6),u16(b,p+26),u8(b,p+8),u8(b,p+5),(flags&0x80)!=0,n,Arrays.copyOf(codes,len));int iconPal=u8(b,0xae)=='5'?0x72aed0:0x72cf94;out.icons[id]=ChipArt.decode(b,ChipArt.offset(b,p+32),iconPal,2,2,true);int ap=ChipArt.offset(b,p+36),pal=ChipArt.offset(b,p+40);if(ap!=pal)out.art[id]=ChipArt.decode(b,ap,pal,7,6,false);}int p=0x2ba60;for(int i=0;i<43;i++){int n=u8(b,p),kind=u8(b,p+1),result=u16(b,p+2);if((n!=3&&n!=4)||(kind!=0&&kind!=4)||result<320||result>349)throw new IllegalArgumentException("Unexpected PA record");int[] ids=new int[kind==0?1:n];for(int j=0;j<ids.length;j++){ids[j]=u16(b,p+4+j*2);if(ids[j]<=0||ids[j]>=411)throw new IllegalArgumentException("Invalid PA chip");}out.recipes.add(new Recipe(result,n,kind,ids));p+=4+2*ids.length;}if(p!=0x2bb98||out.chips[1]==null||!out.chips[1].name.equals("Cannon"))throw new IllegalArgumentException("Unexpected catalog structure");return out;}
 String title(int id){return id>0&&id<chips.length&&chips[id]!=null?chips[id].name:"Chip #"+id;}
 String packed(int value){return value<0?"—":title(value&511)+" "+letter(value>>>9);}
 List<Chip> list(int kind){ArrayList<Chip> a=new ArrayList<>();for(Chip c:chips)if(c!=null&&(kind<0||c.kind==kind))a.add(c);a.sort(Comparator.comparingInt((Chip c)->c.kind).thenComparingInt(c->c.number));return a;}
 String recipe(Recipe r){StringBuilder b=new StringBuilder();for(int id:r.ingredients){if(b.length()>0)b.append(" + ");b.append(title(id));}if(r.kind==0)b.append(" × ").append(r.count).append(" (consecutive codes)");else b.append(" (same code)");return b.toString();}
 static int collected(int[] d,int id){if(d==null||d.length<143||id<0||id>=512||d[79+id/8]<0)return -1;return (d[79+id/8]&(0x80>>(id%8)))!=0?1:0;}
}
