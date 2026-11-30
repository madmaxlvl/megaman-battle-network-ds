package com.battlenetworkds.player;
import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.WindowManager;
public final class PeerActivity extends Activity {
    MainActivity owner;
    @Override public void onCreate(Bundle b){super.onCreate(b);owner=MainActivity.instance;if(owner==null){finish();return;}getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);owner.attachPeer(this);}
    @Override protected void onResume(){super.onResume();if(owner!=null)owner.peerVisibility(true);}
    @Override protected void onStop(){super.onStop();if(owner!=null)owner.peerVisibility(false);}
    @Override protected void onDestroy(){if(owner!=null)owner.detachPeer(this);super.onDestroy();}
    @Override public boolean dispatchKeyEvent(KeyEvent e){return owner!=null&&owner.dispatchKeyEvent(e)||super.dispatchKeyEvent(e);}
    @Override public boolean dispatchGenericMotionEvent(MotionEvent e){return owner!=null&&owner.dispatchGenericMotionEvent(e)||super.dispatchGenericMotionEvent(e);}
}
