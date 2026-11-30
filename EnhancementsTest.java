package com.battlenetworkds.player;
public class EnhancementsTest {
 static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){int[] d=new int[150];d[1]=4;d[2]=4;int right=1<<7;
 eq(Enhancements.alwaysRun(d,right,true),right|1);eq(Enhancements.alwaysRun(d,right,false),right);
 eq(Enhancements.alwaysRun(d,0,true),0);eq(Enhancements.alwaysRun(d,right|8,true),right|8);d[11]=1;eq(Enhancements.alwaysRun(d,right,true),right);d[11]=0;d[2]=12;eq(Enhancements.alwaysRun(d,right,true),right);d[2]=4;d[0]=1;eq(Enhancements.alwaysRun(d,right,true),right);eq(Enhancements.alwaysRun(null,right,true),right);System.out.println("Always-run input fixtures passed");}
}
