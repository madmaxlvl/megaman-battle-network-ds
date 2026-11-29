package com.battlenetworkds.player;
import android.content.Context;
import android.graphics.*;
import android.view.View;
final class GameView extends View {
    private final Session session;private final Bitmap bitmap=Bitmap.createBitmap(240,160,Bitmap.Config.ARGB_8888);private final Paint paint=new Paint();private final Rect dst=new Rect();
    GameView(Context c,Session s){super(c);session=s;paint.setFilterBitmap(false);setBackgroundColor(0xff030b18);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);if(!session.active){paint.setColor(0xff7ee8ff);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(Math.min(getWidth()/18f,getHeight()/10f));c.drawText("PET  /  STANDBY",getWidth()/2f,getHeight()/2f,paint);return;}synchronized(session.shared){bitmap.setPixels(session.shared,0,240,0,0,240,160);}float scale=Math.min(getWidth()/240f,getHeight()/160f);if(scale>=1)scale=(float)Math.floor(scale);int w=Math.round(240*scale),h=Math.round(160*scale);dst.set((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);c.drawBitmap(bitmap,null,dst,paint);}
}
