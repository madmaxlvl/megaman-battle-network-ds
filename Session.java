package com.battlenetworkds.player;
import android.content.Context;
import android.media.*;
import android.os.*;
import java.io.*;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
final class Session {
    interface Listener {void status(String text);void frame();}
    final Context context;final HandlerThread thread=new HandlerThread("GBA emulator");final Handler worker,ui=new Handler(Looper.getMainLooper());final Listener listener;
    final AtomicInteger keys=new AtomicInteger(); final int[] pixels=new int[240*160];final int[] shared=new int[240*160];final int[] topShared=new int[240*160];final short[] pcm=new short[16384];
    volatile boolean active=false,paused=false,suspended=false;volatile int speed=1,menuKind=0;volatile boolean manualMenu=false;volatile int[] petData=null;volatile ChipCatalog catalog=null;volatile android.graphics.Bitmap[] petLabels=null;private int pendingOpen=-1,pendingFrames=0;private int tapTarget=-1,tapWait=0,tapBudget=0;private int pulseMask=0,pulseFrames=0;volatile Rom current;volatile String lastStatus="READY";private AudioTrack audio;private long next,lastSave;private long frameNs=16742706;private byte[] previousSave;private boolean disposed=false;
    Session(Context c,Listener l){context=c.getApplicationContext();listener=l;thread.start();worker=new Handler(thread.getLooper());}
    private void status(String s){lastStatus=s;ui.post(()->listener.status(s));}
    private File saveDir(){File f=new File(context.getFilesDir(),"saves/"+current.hash);f.mkdirs();return f;}
    private File saveFile(){return new File(saveDir(),"battery.sav");}
    private File stateFile(){return new File(saveDir(),"slot1.state");}
    private void backup(File f)throws IOException{if(!f.exists())return;for(int i=3;i>=2;i--){File older=new File(f.getParentFile(),f.getName()+".bak"+(i-1));if(older.exists())Rom.write(new File(f.getParentFile(),f.getName()+".bak"+i),Rom.read(new FileInputStream(older),Rom.MAX));}Rom.write(new File(f.getParentFile(),f.getName()+".bak1"),Rom.read(new FileInputStream(f),Rom.MAX));}
    void start(Rom rom){worker.post(()->{stopInternal();try{byte[] b=Rom.read(new FileInputStream(rom.file),Rom.MAX);current=rom;petLabels=GameProfile.labels(rom,b);catalog=null;try{catalog=ChipCatalog.read(b);}catch(Exception ex){android.util.Log.w("PET","Chip data unavailable",ex);}speed=1;pendingOpen=-1;menuKind=0;manualMenu=false;petData=null;tapTarget=-1;pulseMask=0;pulseFrames=0;String error=Core.open(new File(context.getApplicationInfo().nativeLibraryDir,"libmgba_core.so").getAbsolutePath(),context.getFilesDir().getAbsolutePath(),rom.file.getAbsolutePath(),b);if(error!=null)throw new IOException(error);if(saveFile().exists()){byte[] s=Rom.read(new FileInputStream(saveFile()),Rom.MAX);if(!Core.restore(s,false))throw new IOException("Battery save incompatible; original preserved");previousSave=s;}else previousSave=null;frameNs=(long)(1e9/Math.max(1,Core.fps()));try{int rate=Core.rate();int min=AudioTrack.getMinBufferSize(rate,AudioFormat.CHANNEL_OUT_STEREO,AudioFormat.ENCODING_PCM_16BIT);audio=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build()).setBufferSizeInBytes(Math.max(32768,min*4)).setTransferMode(AudioTrack.MODE_STREAM).build();if(audio.getState()!=AudioTrack.STATE_INITIALIZED)throw new IllegalStateException("Audio initialization failed");audio.play();}catch(Exception e){releaseAudio();status("Audio unavailable: "+e.getMessage());}active=true;paused=false;keys.set(0);lastSave=SystemClock.elapsedRealtime();next=System.nanoTime();status("RUNNING • "+rom.title);worker.post(tick);}catch(Exception|LinkageError e){active=false;try{Core.close();}catch(Throwable ignored){}current=null;releaseAudio();status("Launch failed: "+e.getMessage());}});}
    private final Runnable tick=new Runnable(){public void run(){if(!active||disposed)return;if(paused||suspended){next=System.nanoTime();worker.postDelayed(this,40);return;}try{int s=speed;for(int i=0;i<s;i++){
    int input=keys.get();
    if(input!=0){pendingOpen=-1;tapTarget=-1;}
    if(pendingOpen>=0){int[] d=petData;if(--pendingFrames<=0){pendingOpen=-1;}else if(d!=null&&d[0]==1&&d[1]==4&&d[2]==0x18&&d[5]==4&&d[7]==0){tapTarget=pendingOpen;tapBudget=90;tapWait=0;pendingOpen=-1;}}
    if(pulseFrames>0){input|=pulseMask;pulseFrames--;}
    if(tapTarget>=0){int[] d=petData;if(d==null||d[0]!=1||d[1]!=4||d[2]!=0x18||d[5]!=4||d[6]<0||d[6]>8||--tapBudget<=0){tapTarget=-1;}else if(d[7]==0){if(tapWait>0){tapWait--;}else if(d[6]==tapTarget){input|=1<<8;tapTarget=-1;}else{input|=1<<(d[6]<tapTarget?5:4);tapWait=5;}}}
    Core.frame(input,pixels);
    if(GameProfile.adapter(current)){petData=Core.petSnapshot();if(petData!=null)menuKind=petData[0];}else menuKind=0;
    if(audio!=null){int n=Core.sound(pcm);if(n>0)audio.write(pcm,0,n,AudioTrack.WRITE_NON_BLOCKING);}
    if(menuKind==0&&!manualMenu)synchronized(topShared){System.arraycopy(pixels,0,topShared,0,pixels.length);}
 }synchronized(shared){System.arraycopy(pixels,0,shared,0,pixels.length);}ui.removeCallbacks(notifyFrame);ui.post(notifyFrame);long now=SystemClock.elapsedRealtime();if(now-lastSave>=15000){try{flush();}catch(Exception e){status("Save error: "+e.getMessage());}lastSave=now;}next+=frameNs;long delay=next-System.nanoTime();if(delay< -frameNs*3){next=System.nanoTime();delay=0;}worker.postDelayed(this,Math.max(0,delay/1000000));}catch(Exception|LinkageError e){status("Emulation error: "+e.getMessage());stopInternal();}}};
    private void emitFrame(){listener.frame();}
    private final Runnable notifyFrame=this::emitFrame;
    private void flush()throws IOException{if(!active||current==null)return;byte[] b=Core.save(false);if(b!=null&&!Arrays.equals(previousSave,b)){File f=saveFile();backup(f);Rom.write(f,b);previousSave=b;}}
    void saveNow(){worker.post(()->{try{if(!active)throw new IOException("No running ROM");flush();status("Battery save flushed • use in-game Save first");}catch(Exception e){status("Save failed: "+e.getMessage());}});}
    void state(boolean load){worker.post(()->{try{if(!active)throw new IOException("No running ROM");File f=stateFile();if(load){if(!f.exists())throw new IOException("Slot 1 is empty");flush();if(!Core.restore(Rom.read(new FileInputStream(f),Rom.MAX),true))throw new IOException("State incompatible");if(audio!=null){audio.pause();audio.flush();audio.play();}}else{byte[] b=Core.save(true);if(b==null)throw new IOException("Core could not serialize");Rom.write(f,b);}status(load?"State loaded":"State saved");}catch(Exception e){status("State error: "+e.getMessage());}});}
    void importSave(byte[] b){worker.post(()->{try{if(!active)throw new IOException("No running ROM");flush();File f=saveFile();backup(f);if(!Core.restore(b,false))throw new IOException("Save size incompatible");byte[] actual=Core.save(false);if(actual==null)throw new IOException("Core returned no save");Rom.write(f,actual);previousSave=actual;Rom r=current;status("Save imported; restarting game");start(r);}catch(Exception e){status("Import failed: "+e.getMessage());}});}
    void exportSave(android.net.Uri uri){worker.post(()->{try{if(!active)throw new IOException("No running ROM");flush();byte[] b=Core.save(false);if(b==null)throw new IOException("No battery save");try(OutputStream o=context.getContentResolver().openOutputStream(uri,"wt")){if(o==null)throw new IOException("Cannot open destination");o.write(b);}status("Battery save exported");}catch(Exception e){status("Export failed: "+e.getMessage());}});}
    void setPaused(boolean p){paused=p;keys.set(0);worker.post(()->{if(audio!=null){audio.pause();audio.flush();if(!paused&&!suspended)audio.play();}if(p)try{flush();}catch(Exception e){status("Save error: "+e.getMessage());}});}
    void suspend(boolean p){suspended=p;keys.set(0);worker.post(()->{if(audio!=null){audio.pause();audio.flush();if(!paused&&!suspended)audio.play();}if(p)try{flush();}catch(Exception e){status("Save error: "+e.getMessage());}});}
    private void applyAudioSpeed(int s){if(audio!=null)audio.setPlaybackParams(new PlaybackParams().setAudioFallbackMode(PlaybackParams.AUDIO_FALLBACK_MODE_FAIL).setSpeed(s).setPitch(1.0f));}
    void setSpeed(int s){worker.post(()->{int old=speed;try{if(audio!=null){audio.pause();audio.flush();applyAudioSpeed(s);if(!paused&&!suspended)audio.play();else audio.pause();}speed=s;status("SPEED "+s+"× • ORIGINAL AUDIO PITCH");}catch(Exception e){try{applyAudioSpeed(old);if(audio!=null&&!paused&&!suspended)audio.play();}catch(Exception ignored){}status("Speed "+s+"× not supported by audio engine • kept "+old+"×");}});}
    void openPetEntry(int row){worker.post(()->{int[] d=petData;if(!active||paused||suspended||!GameProfile.adapter(current)||d==null||d[1]!=4||d[2]!=4||d[11]!=0){status("Open PET entries during free exploration");return;}pendingOpen=row;pendingFrames=180;pulseMask=1<<3;pulseFrames=2;});}
    void tapPet(int row){worker.post(()->{int[] d=petData;if(GameProfile.adapter(current)&&d!=null&&d[0]==1&&d[1]==4&&d[2]==0x18&&d[5]==4&&d[7]==0&&row>=0&&row<8){tapTarget=row;tapWait=0;tapBudget=90;}});}
    void pulse(int id){worker.post(()->{pulseMask=1<<id;pulseFrames=2;});}
    boolean routed(){return manualMenu||menuKind!=0;}

    void stop(){worker.post(()->{stopInternal();status("READY • select a ROM");});}
    private void releaseAudio(){if(audio!=null){try{audio.release();}catch(Exception ignored){}audio=null;}}
    private void stopInternal(){worker.removeCallbacks(tick);try{flush();}catch(Exception e){status("Save error: "+e.getMessage());}if(active)try{Core.close();}catch(Throwable ignored){}active=false;current=null;menuKind=0;manualMenu=false;petData=null;petLabels=null;catalog=null;pendingOpen=-1;tapTarget=-1;pulseFrames=0;releaseAudio();previousSave=null;keys.set(0);}
    void dispose(){worker.post(()->{disposed=true;stopInternal();thread.quitSafely();});}
}
