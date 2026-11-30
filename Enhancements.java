package com.battlenetworkds.player;
/** Input-only assist. Do not synthesize B on dialogs, transitions or menus. */
final class Enhancements {
 static int alwaysRun(int[] state,int input,boolean enabled){
  if(!enabled||state==null||state.length<12||state[0]!=0||state[1]!=4||state[2]!=4||state[11]!=0)return input;
  int directions=(1<<4)|(1<<5)|(1<<6)|(1<<7);
  // Don't combine with action/menu input; the user stays in control.
  if((input&directions)==0||(input&~(directions|1))!=0)return input;
  return input|1;
 }
}
