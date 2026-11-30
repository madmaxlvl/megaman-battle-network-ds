package com.battlenetworkds.player;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.view.Display;
import java.util.*;
final class DisplayRoles {
    static ArrayList<Display> screens(DisplayManager dm){ArrayList<Display> out=new ArrayList<>();for(Display d:dm.getDisplays())if(d.isValid()&&(d.getFlags()&Display.FLAG_PRIVATE)==0)out.add(d);return out;}
    static long area(Display d){Point p=new Point();d.getRealSize(p);return (long)p.x*p.y;}
    static Display top(DisplayManager dm){ArrayList<Display> ds=screens(dm);ds.sort((a,b)->{int n=Long.compare(area(b),area(a));return n!=0?n:Integer.compare(a.getDisplayId(),b.getDisplayId());});return ds.isEmpty()?null:ds.get(0);}
    static String describe(DisplayManager dm){StringBuilder s=new StringBuilder();for(Display d:dm.getDisplays()){Point p=new Point();d.getRealSize(p);s.append("\n#").append(d.getDisplayId()).append(" ").append(d.getName()).append(" ").append(p.x).append("x").append(p.y).append(" state=").append(d.getState()).append(" flags=0x").append(Integer.toHexString(d.getFlags()));}return s.toString();}
}
