package cn.jiyin.player;

import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.os.*;
import java.io.*;
import java.util.*;
import org.json.*;

public class Player extends Service {
 static Player live;
 static final String CH="music";
 final Order order=new Order();
 final Handler h=new Handler(Looper.getMainLooper());
 final AudioAttributes attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
 MediaPlayer mp;
 MediaSession session;
 AudioManager am;
 AudioFocusRequest focus;
 boolean hasFocus,interrupted,playing,loading,want,ready;
 int generation,duration,resumeAt,attempt,rate;
 
 JSONObject current;
 ArrayList<Music.Stream> urls;
 String error="";
 /** Which public upload the listener picked for a canonical song (or a BV they opened directly). */
 JSONObject overrides(){
  try{return new JSONObject(getSharedPreferences("state",0).getString("sources","{}"));}
  catch(Exception e){return new JSONObject();}
 }
 synchronized void putOverride(String sk,JSONObject candidate){
  try{JSONObject m=overrides();m.put(sk,candidate);getSharedPreferences("state",0).edit().putString("sources",m.toString()).apply();}
  catch(Exception ignored){}
 }
 synchronized void removeOverride(String sk){
  try{JSONObject m=overrides();m.remove(sk);getSharedPreferences("state",0).edit().putString("sources",m.toString()).apply();}
  catch(Exception ignored){}
 }
 JSONObject overrideFor(String sk){JSONObject o=overrides().optJSONObject(sk);return o;}
 static JSONObject applyCandidate(JSONObject item,JSONObject cand)throws Exception{
  JSONObject out=new JSONObject(item.toString());
  out.put("bv",cand.optString("bv")).put("p",Math.max(1,cand.optInt("p",1))).put("cid",cand.optLong("cid",0))
   .put("author",cand.optString("author","")).put("mid",cand.optString("mid",""))
   .put("biliTitle",cand.optString("title","")).put("biliSec",cand.optInt("sec",0)).put("biliPic",cand.optString("pic",""))
   .put("matchScore",cand.optInt("score",0)).put("resolved",true).put("chosen",true);
  if(!Catalog.catalogStyle(out))out.put("raw",true);
  return out;
 }
 /** Resolve the effective upload: a saved choice wins, otherwise the normal automatic match. */
 JSONObject resolveSource(JSONObject item)throws Exception{
  JSONObject src=new JSONObject(item.toString());
  if(Catalog.catalogStyle(src)){
   String sk=Catalog.sourceKey(src);
   JSONObject ov=sk.isEmpty()?null:overrideFor(sk);
   if(ov!=null){
    if(src.optString("defaultBv","").isEmpty()){
     try{JSONObject d=Catalog.audio(new JSONObject(src.toString()));src.put("defaultBv",d.optString("bv")).put("defaultP",d.optInt("p",1));}
     catch(Exception ignored){}
    }
    src=applyCandidate(src,ov);
    return src;
   }
   if(src.optString("bv","").isEmpty())src=Catalog.audio(src);
   src.put("defaultBv",src.optString("bv")).put("defaultP",src.optInt("p",1)).put("chosen",false);
   return src;
  }
  /* A video opened directly by BV: keep the original upload around so a swap can be undone. */
  String sk=src.optString("srcKey","");
  if(sk.isEmpty())sk=Catalog.sourceKey(src);
  JSONObject origin=src.optJSONObject("origin");
  if(origin==null){origin=new JSONObject(src.toString());origin.remove("origin");}
  origin.remove("chosen");origin.remove("defaultBv");origin.remove("defaultP");
  JSONObject base=new JSONObject(origin.toString());base.put("srcKey",sk);
  JSONObject ov=sk.isEmpty()?null:overrideFor(sk);
  JSONObject out=ov!=null?applyCandidate(base,ov):base;
  out.put("origin",new JSONObject(origin.toString())).put("srcKey",sk);
  out.put("defaultBv",origin.optString("bv")).put("defaultP",origin.optInt("p",1));
  if(ov==null)out.put("chosen",false);
  return out;
 }
 /** Switch to another public upload, or restore the automatic default when candidate.restore is true. */
 public synchronized void chooseSource(JSONObject cand)throws Exception{
  if(current==null)throw new IOException("当前没有正在播放的歌曲");
  boolean canonical=Catalog.catalogStyle(current);
  String sk=canonical?Catalog.sourceKey(current):current.optString("srcKey","");
  if(sk.isEmpty())throw new IOException("无法识别当前歌曲");
  boolean restore=cand.optBoolean("restore",false);
  if(restore)removeOverride(sk);
  else{
   String bv=cand.optString("bv","");
   if(!bv.matches("BV[A-Za-z0-9]{10}"))throw new IOException("音源地址不正确");
   putOverride(sk,new JSONObject().put("bv",bv).put("p",Math.max(1,cand.optInt("p",1))).put("cid",cand.optLong("cid",0))
    .put("title",cand.optString("title","")).put("author",cand.optString("author","")).put("mid",cand.optString("mid",""))
    .put("sec",cand.optInt("sec",0)).put("pic",cand.optString("pic","")).put("rate",cand.optInt("rate",0)).put("score",cand.optInt("score",0)));
  }
  int at=position();boolean auto=want||!error.isEmpty();
  JSONObject item=new JSONObject(current.toString());
  if(restore&&canonical){
   for(String f:new String[]{"bv","p","cid","biliTitle","biliSec","biliPic","matchScore","resolved","chosen","defaultBv","defaultP","author","mid","raw"})item.remove(f);
  }
  try{order.list.put(order.index,item);}catch(Exception ignored){}
  current=item;save();
  load(at,auto);
 }
 final BroadcastReceiver unplug=new BroadcastReceiver(){public void onReceive(Context c,Intent i){pause();}};
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){
  super.onCreate();live=this;
  getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CH,"音乐播放",NotificationManager.IMPORTANCE_LOW));
  am=getSystemService(AudioManager.class);
  focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attrs).setOnAudioFocusChangeListener(change->{
   if(change==AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK){if(mp!=null&&ready)mp.setVolume(.22f,.22f);}
   else if(change==AudioManager.AUDIOFOCUS_GAIN){if(mp!=null&&ready)mp.setVolume(1f,1f);if(interrupted){interrupted=false;play();}}
   else if(change==AudioManager.AUDIOFOCUS_LOSS_TRANSIENT){boolean was=want;pauseInternal();interrupted=was;}
   else if(change==AudioManager.AUDIOFOCUS_LOSS){pause();}
  },h).build();
  session=new MediaSession(this,"JiYin");
  session.setCallback(new MediaSession.Callback(){
   public void onPlay(){play();}
   public void onPause(){pause();}
   public void onSkipToNext(){step(1);}
   public void onSkipToPrevious(){step(-1);}
   public void onSeekTo(long v){seek((int)v);}
   public void onStop(){shutdown();}
  });
  session.setSessionActivity(openApp());session.setActive(true);
  IntentFilter f=new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
  if(Build.VERSION.SDK_INT>=33)registerReceiver(unplug,f,RECEIVER_EXPORTED);else registerReceiver(unplug,f);
  order.mode=getSharedPreferences("state",0).getInt("mode",0);
 }
 public int onStartCommand(Intent i,int flags,int id){
  if(i==null){shutdown();return START_NOT_STICKY;}
  String cmd=i.getAction();
  if("load".equals(cmd)){
   try{
    order.list=new JSONArray(getSharedPreferences("state",0).getString("queue","[]"));
    order.select(i.getIntExtra("index",0));
    if(order.list.optJSONObject(order.index)==null)throw new Exception();
    load();
   }catch(Exception e){shutdown();}
  }else if(current==null)shutdown();else command(cmd,0);
  return START_NOT_STICKY;
 }
 void command(String cmd,int n){
  switch(cmd){
   case "toggle":if(want)pause();else play();break;
   case "prev":step(-1);break;
   case "next":step(1);break;
   case "seek":seek(n);break;
   case "index":if(order.list.optJSONObject(n)!=null){order.select(n);load();}break;
   case "mode":order.set(n);getSharedPreferences("state",0).edit().putInt("mode",order.mode).apply();publish();break;
   case "stop":shutdown();break;
  }
 }
 void step(int delta){
  int n=order.next(false,delta);if(n>=0){order.index=n;load();}
 }
 void edit(String action,int at,String json,int revision)throws Exception{
  if(revision>=0&&order.revision!=revision)return;
  boolean removed=order.edit(action,at,json.isEmpty()?null:new JSONObject(json));
  save();
  if(order.list.length()==0){shutdown();return;}
  if(removed){boolean keep=want;load();if(!keep)pause();}
 }
 void load(){
  load(0,true);
 }
 void load(int at,boolean autoplay){
  clear();int token=++generation;
  current=order.list.optJSONObject(order.index);
  rate=duration=attempt=0;resumeAt=Math.max(0,at);error="";want=autoplay;loading=true;interrupted=false;
  save();publish();
  final Order resolvedOrder=order;final int resolvedIndex=order.index;
  String raw=current.toString();
  new Thread(()->{
   try{
    JSONObject item=new JSONObject(raw);
    item=resolveSource(item);
    final JSONObject resolvedItem=item;final ArrayList<Music.Stream> result=Music.streams(resolvedItem);final int resolvedToken=token;
    h.post(()->{if(resolvedToken!=generation)return;
     current=resolvedItem;try{resolvedOrder.list.put(resolvedIndex,resolvedItem);}catch(Exception ignored){}
     urls=result;save();attemptStream();});
   }catch(Exception e){h.post(()->{if(token==generation)fail(Main.explain(e));});}
  },"resolve").start();
 }
 void save(){getSharedPreferences("state",0).edit().putInt("index",order.index).putString("queue",order.list.toString()).apply();}
 void attemptStream(){
  clear();
  if(attempt>=Math.min(5,urls.size())){fail("音频连接失败，请重试或更换版本");return;}
  Music.Stream stream=urls.get(attempt++);rate=stream.rate;
  loading=true;publish();
  MediaPlayer player=new MediaPlayer();mp=player;
  player.setAudioAttributes(attrs);
  player.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
  player.setOnPreparedListener(p->{
   if(mp!=p)return;
   ready=true;loading=false;
   duration=Math.max(0,p.getDuration());if(resumeAt>0)p.seekTo(resumeAt);
   if(want)play();else publish();
  });
  player.setOnErrorListener((p,what,extra)->{if(mp==p){if(ready)resumeAt=position();h.post(()->{if(mp==p)attemptStream();});}return true;});
  player.setOnCompletionListener(p->{if(mp!=p||!ready||!playing)return;
   int next=order.next(true,1);
   if(next<0){pause();p.seekTo(0);return;}
   if(next==order.index){p.seekTo(0);p.start();publish();}
   else{order.index=next;load();}
  });
  player.setOnSeekCompleteListener(p->{if(mp==p)publish();});
  Map<String,String> headers=new HashMap<>();headers.put("Referer",Music.HOME+"video/"+current.optString("bv")+"/");headers.put("User-Agent",Music.UA);
  try{
   player.setDataSource(this,android.net.Uri.parse(stream.url),headers);
   player.prepareAsync();
   h.postDelayed(()->{if(mp==player&&!ready)attemptStream();},14500);
  }catch(Exception e){h.post(()->{if(mp==player)attemptStream();});}
 }
 void clear(){
  MediaPlayer old=mp;mp=null;
  ready=playing=false;
  if(old!=null){old.setOnErrorListener(null);old.setOnCompletionListener(null);old.release();}
 }
 void fail(String e){clear();error=e;want=loading=false;releaseFocus();publish();}
 void play(){
  if(!error.isEmpty()){load();return;}
  want=true;interrupted=false;
  if(!ready){publish();return;}
  if(!hasFocus)hasFocus=am.requestAudioFocus(focus)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
  if(!hasFocus){fail("未获得音频焦点，请结束通话后重试");return;}
  try{mp.setVolume(1f,1f);mp.start();playing=true;publish();}catch(Exception ex){fail("播放失败，请重试");}
 }
 void releaseFocus(){if(hasFocus)am.abandonAudioFocusRequest(focus);hasFocus=false;}
 void pause(){interrupted=false;pauseInternal();releaseFocus();}
 void pauseInternal(){want=false;if(playing&&ready){try{mp.pause();}catch(Exception ignored){}}playing=false;publish();}
 void seek(int pos){if(ready)mp.seekTo(Math.max(0,Math.min(pos,duration)),MediaPlayer.SEEK_CLOSEST_SYNC);}
 int position(){try{return ready?mp.getCurrentPosition():0;}catch(Exception ex){return 0;}}
 JSONObject state()throws Exception{
  return new JSONObject().put("track",current).put("index",order.index).put("revision",order.revision).put("priority",order.priority).put("playing",playing).put("want",want).put("loading",loading).put("pos",position()).put("dur",duration).put("mode",order.mode).put("error",error).put("rate",rate).put("attempt",attempt)
   .put("chosen",current==null?false:current.optBoolean("chosen",false)).put("defaultBv",current==null?"":current.optString("defaultBv","")).put("defaultP",current==null?1:current.optInt("defaultP",1));
 }
 PendingIntent openApp(){return PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);}
 Notification.Action action(int icon,String label,String cmd){
  return new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,icon),label,PendingIntent.getService(this,0,new Intent(this,Player.class).setAction(cmd),PendingIntent.FLAG_IMMUTABLE)).build();
 }
 void publish(){
  if(current==null||live!=this)return;
  String name=current.optString("title"),artist=current.optString("artist",current.optString("author"));
  session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,name).putString(MediaMetadata.METADATA_KEY_ARTIST,artist).putLong(MediaMetadata.METADATA_KEY_DURATION,duration).build());
  int s=playing?PlaybackState.STATE_PLAYING:loading?PlaybackState.STATE_BUFFERING:PlaybackState.STATE_PAUSED;
  session.setPlaybackState(new PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SKIP_TO_PREVIOUS|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SEEK_TO|PlaybackState.ACTION_STOP).setState(s,position(),playing?1f:0f).build());
  Notification note=new Notification.Builder(this,CH).setSmallIcon(R.drawable.note).setContentTitle(name).setContentText(error.isEmpty()?artist:error).setContentIntent(openApp()).setOngoing(playing).setShowWhen(false)
   .addAction(action(android.R.drawable.ic_media_previous,"上一首","prev"))
   .addAction(action(want?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,want?"暂停":"播放","toggle"))
   .addAction(action(android.R.drawable.ic_media_next,"下一首","next"))
   .addAction(action(android.R.drawable.ic_menu_close_clear_cancel,"结束","stop"))
   .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1,2)).build();
  startForeground(8,note);
 }
 void shutdown(){generation++;clear();releaseFocus();live=null;session.setActive(false);stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
 public void onTaskRemoved(Intent i){if(!want)shutdown();}
 public void onDestroy(){generation++;if(live==this)live=null;clear();releaseFocus();unregisterReceiver(unplug);session.release();h.removeCallbacksAndMessages(null);super.onDestroy();}
}
