package com.battlenetworkds.player;
final class Core {
    static { System.loadLibrary("petbridge"); }
    static native String open(String library,String directory,String path,byte[] rom);
    static native void close();
    static native double fps();
    static native int rate();
    static native void frame(int keys,int[] pixels,int gaugeMultiplier);
    static native int[] petSnapshot();
    static native int sound(short[] pcm);
    static native byte[] save(boolean state);
    static native boolean restore(byte[] data,boolean state);
}
