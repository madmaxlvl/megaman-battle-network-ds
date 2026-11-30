package com.battlenetworkds.player;
import android.content.Context;
import android.graphics.*;
import android.view.*;
/** Bottom-screen PET chip panel, not a resized GBA framebuffer. */
final class CustomScreenView extends View {
 final Session session;final Paint p=new Paint();final RectF[] slots=new RectF[10];final RectF ok=new RectF(267,63,318,146);final Bitmap[] icons=new Bitmap[411],cards=new Bitmap[411];ChipCatalog cached;float scale=1,ox,oy;
 CustomScreenView(Context c,Session s){super(c);session=s;p.setFilterBitmap(false);for(int i=0;i<10;i++)slots[i]=new RectF(8+(i%5)*51,33+(i/5)*58,55+(i%5)*51,86+(i/5)*58);setContentDescription("Battle Chip Custom Screen");}
 void text(Canvas c,String t,float x,float y,float sz,int color){p.setColor(color);p.setTextSize(sz);p.setTypeface(Typeface.MONOSPACE);p.setTextAlign(Paint.Align.LEFT);p.setStyle(Paint.Style.FILL);c.drawText(t,x,y,p);}
 void panel(Canvas c,RectF box,int fill,int edge){p.setColor(fill);p.setStyle(Paint.Style.FILL);c.drawRect(box,p);p.setColor(edge);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);c.drawRect(box,p);p.setStyle(Paint.Style.FILL);}
 Bitmap image(ChipCatalog cat,int id,boolean card){if(id<=0||id>=411)return null;if(cat!=cached){java.util.Arrays.fill(icons,null);java.util.Arrays.fill(cards,null);cached=cat;}Bitmap[] cache=card?cards:icons;int[] pixels=(card?cat.art:cat.icons)[id];if(cache[id]==null&&pixels!=null)cache[id]=Bitmap.createBitmap(pixels,card?56:16,card?48:16,Bitmap.Config.ARGB_8888);return cache[id];}
 @Override protected void onDraw(Canvas c){super.onDraw(c);int[] d=session.petData;ChipCatalog cat=session.catalog;c.drawColor(0xff06182b);if(cat==null||!CustomInput.ready(d))return;scale=Math.min(getWidth()/326f,getHeight()/202f);ox=(getWidth()-326*scale)/2;oy=(getHeight()-202*scale)/2;c.save();c.translate(ox,oy);c.scale(scale,scale);int accent=GameProfile.accent(session.current);panel(c,new RectF(3,3,323,199),0xff102e49,accent);text(c,"CUSTOM  /  CHIPS",10,22,13,accent);text(c,"PICK "+d[16]+" / 6",205,22,10,0xffe9faff);
 for(int i=0;i<10;i++){RectF r=slots[i];int v=i<d[143]?d[49+i]:-1;int order=0;for(int k=0;k<d[16];k++)if(d[144+k]==i)order=k+1;panel(c,r,v<0?0xff081b2a:order>0?0xff285c44:0xff183e60,d[15]==i?0xffffdc71:order>0?0xff79eeae:0xff559cc2);if(v<0)continue;int id=v&511;Bitmap bmp=image(cat,id,false);if(bmp!=null)c.drawBitmap(bmp,null,new RectF(r.left+4,r.top+3,r.left+36,r.top+35),p);text(c,ChipCatalog.letter(v>>>9),r.right-10,r.top+15,10,0xfff6faff);String n=cat.title(id);text(c,n.length()>8?n.substring(0,8):n,r.left+2,r.bottom-4,8,0xffe9faff);if(order>0)text(c,""+order,r.left+3,r.top+12,10,0xffffdc71);}
 panel(c,ok,0xff25506d,d[15]==10?0xffffdc71:accent);text(c,"OK",ok.left+12,ok.centerY()+4,16,0xffefffff);
 int v=d[15]<d[143]?d[49+d[15]]:-1;if(v>=0){int id=v&511;Bitmap card=image(cat,id,true);if(card!=null)c.drawBitmap(card,null,new RectF(8,148,64,196),p);ChipCatalog.Chip chip=id<cat.chips.length?cat.chips[id]:null;text(c,cat.packed(v),72,164,12,0xffe9faff);if(chip!=null)text(c,"POWER "+(chip.dynamic?"VAR":chip.power)+"   MB "+chip.mb,72,179,10,accent);}
 text(c,"Tap chip to select / deselect",72,193,9,0xffb3d8e9);c.restore();}
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN)return true;if(e.getActionMasked()!=MotionEvent.ACTION_UP)return true;if(scale<=0)return true;float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;for(int i=0;i<slots.length;i++)if(slots[i].contains(x,y)){session.tapChip(i);performClick();return true;}if(ok.contains(x,y)){session.tapChip(10);performClick();}return true;}
 @Override public boolean performClick(){return super.performClick();}
}
