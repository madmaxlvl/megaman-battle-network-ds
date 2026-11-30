package com.battlenetworkds.player;
import android.app.*;
import android.content.*;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.view.Display;
public final class LauncherActivity extends Activity {
    @Override protected void onCreate(Bundle b){super.onCreate(b);Intent i=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);Display top=DisplayRoles.top((DisplayManager)getSystemService(DISPLAY_SERVICE));try{if(top==null)startActivity(i);else startActivity(i,ActivityOptions.makeBasic().setLaunchDisplayId(top.getDisplayId()).toBundle());}catch(RuntimeException e){startActivity(i);}finish();}
}
