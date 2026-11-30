package com.battlenetworkds.player;
/** Touch-to-original-game input. Does not edit chip data or bypass selection rules. */
final class CustomInput {
 static final int UP=4,DOWN=5,LEFT=6,RIGHT=7,A=8;
 static boolean ready(int[] d){return d!=null&&d.length>=150&&d[0]==2&&d[9]==0x78&&d[17]==4&&d[143]>=1&&d[143]<=10&&d[16]>=0&&d[16]<=6&&d[15]>=0&&d[15]<=11;}
 static boolean valid(int[] d,int target){return ready(d)&&(target==10||(target>=0&&target<d[143]&&d[49+target]>=0));}
 // Two rows of five slots and OK at right. Re-evaluate actual cursor after every step.
 static int direction(int cursor,int target,int hand){
  if(cursor==target)return A;if(cursor==11)return -1;
  if(cursor==10)return LEFT;if(cursor<0||cursor>=hand)return -1;
  if(target==10)return RIGHT;
  int row=cursor/5,col=cursor%5,tr=target/5,tc=target%5;
  if(row!=tr){if(tr==0)return UP;if(col+5<hand)return DOWN;return LEFT;}
  return col<tc?RIGHT:LEFT;
 }
 private int target=-1,budget=0,wait=0,last=-1,stalled=0;
 void clear(){target=-1;budget=wait=stalled=0;last=-1;}
 boolean request(int[] d,int slot){clear();if(!valid(d,slot))return false;target=slot;budget=90;return true;}
 int tick(int[] d,int physical){if(target<0)return 0;if(physical!=0||!valid(d,target)||--budget<=0){clear();return 0;}if(wait>0){wait--;return 0;}
  int cursor=d[15];if(cursor==last){if(++stalled>=2){clear();return 0;}}else stalled=0;
  int key=direction(cursor,target,d[143]);if(key<0){clear();return 0;}if(key==A){clear();return 1<<A;}last=cursor;wait=5;return 1<<key;
 }
}
