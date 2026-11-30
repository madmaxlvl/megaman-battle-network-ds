package com.battlenetworkds.player;
import java.util.Arrays;
public class CustomInputTest {
 static void ck(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){int[] d=new int[150];Arrays.fill(d,-1);d[0]=2;d[9]=0x78;d[17]=4;d[143]=7;d[16]=0;d[15]=0;for(int i=0;i<7;i++)d[49+i]=1;CustomInput c=new CustomInput();ck(c.request(d,1));ck(c.tick(d,0)==(1<<CustomInput.RIGHT));d[15]=1;for(int i=0;i<5;i++)ck(c.tick(d,0)==0);ck(c.tick(d,0)==(1<<CustomInput.A));ck(c.tick(d,0)==0);ck(!c.request(d,9));ck(c.request(d,10));ck(c.tick(d,1)==0);ck(c.tick(d,0)==0);ck(c.request(d,6));d[17]=0x54;ck(c.tick(d,0)==0);d[17]=4;d[15]=4;ck(CustomInput.direction(4,6,7)==CustomInput.LEFT);ck(CustomInput.direction(1,6,7)==CustomInput.DOWN);ck(c.request(d,10));ck(c.tick(d,0)==(1<<CustomInput.RIGHT));for(int i=0;i<20;i++)ck(c.tick(d,0)!=(1<<CustomInput.A));System.out.println("Custom Screen input safety tests passed (not live gameplay)");}
}
