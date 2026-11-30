package com.battlenetworkds.player;
import android.content.Context;
import android.graphics.*;
import android.view.*;
final class GameView extends View {
    private final Session session;private final boolean top;private final Bitmap bitmap=Bitmap.createBitmap(240,160,Bitmap.Config.ARGB_8888);private final Paint paint=new Paint();private final Rect dst=new Rect();
    GameView(Context c,Session s){this(c,s,false);}
    GameView(Context c,Session s,boolean top){super(c);session=s;this.top=top;paint.setFilterBitmap(false);setBackgroundColor(0xff030b18);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);if(!session.active){paint.setColor(0xff7ee8ff);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(Math.min(getWidth()/18f,getHeight()/10f));c.drawText("PET  /  STANDBY",getWidth()/2f,getHeight()/2f,paint);return;}int[] frame=top&&session.routed()?session.topShared:session.shared;synchronized(frame){bitmap.setPixels(frame,0,240,0,0,240,160);}float scale=Math.min(getWidth()/240f,getHeight()/160f);int w=Math.round(240*scale),h=Math.round(160*scale);dst.set((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);c.drawBitmap(bitmap,null,dst,paint);}
    @Override public boolean onTouchEvent(MotionEvent e){if(top||!session.active||!session.routed())return false;if(e.getActionMasked()==MotionEvent.ACTION_DOWN)return true;if(e.getActionMasked()==MotionEvent.ACTION_UP){if(dst.contains((int)e.getX(),(int)e.getY())){float x=(e.getX()-dst.left)*240/dst.width(),y=(e.getY()-dst.top)*160/dst.height();if(x>=0&&x<150&&y>=32&&y<160)session.tapPet((int)((y-32)/16));}performClick();return true;}return true;}
    @Override public boolean performClick(){return super.performClick();}
}
