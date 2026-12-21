package cn.jiyin.player;

import org.json.*;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/** Strict, metadata-aware lyric matching. Catalogue is only used for search metadata; lyric text comes from the chosen lyric provider. */
final class Lyrics {
 static String first(String artists){
  if(artists==null)return "";
  String s=artists.trim();int cut=s.indexOf(" / ");if(cut>0)s=s.substring(0,cut);
  cut=s.indexOf("、");if(cut>0)s=s.substring(0,cut);return s.trim();
 }
 static boolean has(Pattern p,String... parts){for(String s:parts)if(s!=null&&p.matcher(s).find())return true;return false;}
 static boolean isInstrumental(String title){
  return title!=null&&Pattern.compile("纯音乐|请欣赏").matcher(title).find();
 }
 static int score(JSONObject c,JSONObject t,String base,String artist){
  String ct=c.optString("title"),ca=c.optString("artist"),album=c.optString("album","");
  String cb=Catalog.base(ct);
  if(Catalog.norm(cb).isEmpty()||Catalog.norm(base).isEmpty())return -999;
  boolean titleExact=Catalog.norm(cb).equals(Catalog.norm(base));
  boolean titleIn=Catalog.norm(ct).contains(Catalog.norm(base))||Catalog.norm(base).contains(Catalog.norm(cb));
  boolean covered=Catalog.COVER.matcher(ct).find()&&Catalog.COVER.matcher(album).find();
  boolean originMatch=Catalog.norm(t.optString("originName","")).equals(Catalog.norm(base))&&Catalog.norm(t.optString("originArtist","")).equals(Catalog.norm(artist));
  if(!titleExact&&!titleIn&&!(covered&&originMatch))return -999;
  int s=titleExact?100:covered&&originMatch?72:55;
  String af=Catalog.norm(artist);boolean artistMatch=false;
  for(String token:ca.split("\\s*/\\s*|、|&|;|；")){String n=Catalog.norm(token);if(!af.isEmpty()&&n.equals(af)){artistMatch=true;break;}}
  if(artistMatch||covered)s+=55;else if(!af.isEmpty())s-=55;else s+=8;
  int sec=c.optInt("sec"),dur=t.optInt("sec");int gap=dur>0&&sec>0?Math.abs(dur-sec):999;
  if(sec<=0)s-=12;
  else if(gap<=1)s+=40;else if(gap<=4)s+=32;else if(gap<=8)s+=20;else if(gap<=15)s+=8;else if(gap<=25)s-=10;else if(gap<=40)s-=35;else s-=80;
  String ver=t.optString("version","original");
  boolean live=has(Catalog.LIVE,ct,album),inst=has(Catalog.INST,ct,album),mix=has(Catalog.MIX,ct,album),cover=has(Catalog.COVER,ct,album);
  if("instrumental".equals(ver)){if(inst)s+=35;else s-=80;}
  else if(inst)s-=120;
  if("remix".equals(ver)){if(mix)s+=30;else s-=70;}
  else if(mix)s-=100;
  if("live".equals(ver)){if(live)s+=30;else s-=60;}
  else if(live)s-=85;
  if("cover".equals(ver)){if(cover)s+=20;}
  else if(cover&&!covered)s-=55;
  String albumT=t.optString("album","");
  if(!albumT.isEmpty()&&Catalog.norm(albumT).equals(Catalog.norm(album)))s+=4;
  return s;
 }
 static long maxTimestamp(String text){
  long max=0;Matcher m=Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?\\]").matcher(text);
  while(m.find()){
   long ms=Long.parseLong(m.group(1))*60000+Long.parseLong(m.group(2))*1000;
   if(m.group(3)!=null)ms+=Long.parseLong((m.group(3)+"000").substring(0,3));
   if(ms>max)max=ms;
  }
  return max;
 }
 static boolean validText(String text,int sec){
  if(text==null)return false;
  String t=text.trim();if(t.length()<16||t.length()>180000)return false;
  if(Pattern.compile("纯音乐[，,].{0,8}欣赏|暂无歌词|没有找到歌词|未找到歌词|此歌曲为没有填词的纯音乐").matcher(t).find())return false;
  long max=maxTimestamp(t);int timestamps=text.split("\\[\\d{1,3}:").length-1;
  if(timestamps<3)return false;
  if(sec>30){
   if(max>0&&max>(sec+45)*1000L)return false;
   if(max>0&&max<sec*220L)return false;
  }
  return true;
 }
 static JSONArray fetchCandidates(String src,String q,int sec){
  try{return Music.lyrics(src,q,sec);}catch(Exception e){return new JSONArray();}
 }
 static JSONObject find(JSONObject track)throws Exception{
  String title=track.optString("title",""),base=track.optString("base","");
  if(base.isEmpty())base=Catalog.base(title);
  String artist=track.optString("artist","");
  if(artist.isEmpty())artist=first(track.optString("author",""));
  String first=first(artist);
  String q=(base+" "+first).trim();if(q.isEmpty())throw new IOException("缺少歌名");
  int sec=track.optInt("sec",0);
  ExecutorService pool=Executors.newFixedThreadPool(3);
  List<Future<JSONArray>> fs=new ArrayList<>();
  final String query=q;final int dur=sec;
  for(final String src:new String[]{"网易云","酷狗","LRCLIB"})fs.add(pool.submit(()->fetchCandidates(src,query,dur)));
  JSONArray all=new JSONArray();
  for(Future<JSONArray> f:fs)try{JSONArray a=f.get(16,TimeUnit.SECONDS);for(int i=0;a!=null&&i<a.length();i++)all.put(a.get(i));}catch(Exception ignored){}
  pool.shutdownNow();
  return rank(all,track,base,artist);
 }
 static JSONObject manual(String q,int sec)throws Exception{
  q=q==null?"":q.trim();if(q.isEmpty())throw new IOException("请输入歌名或歌手");
  ExecutorService pool=Executors.newFixedThreadPool(3);
  List<Future<JSONArray>> fs=new ArrayList<>();
  final String manualQuery=q;final int manualSec=sec;
  for(final String src:new String[]{"网易云","酷狗","LRCLIB"})fs.add(pool.submit(()->fetchCandidates(src,manualQuery,manualSec)));
  JSONArray all=new JSONArray();
  for(Future<JSONArray> f:fs)try{JSONArray a=f.get(16,TimeUnit.SECONDS);for(int i=0;a!=null&&i<a.length();i++)all.put(a.get(i));}catch(Exception ignored){}
  pool.shutdownNow();
  ArrayList<JSONObject> arr=new ArrayList<>();for(int i=0;i<all.length();i++)arr.add(all.getJSONObject(i));
  final int dur=sec;final String qn=Catalog.norm(q);
  Collections.sort(arr,new Comparator<JSONObject>(){
   public int compare(JSONObject a,JSONObject b){
    int sa=manualScore(a,qn,dur),sb=manualScore(b,qn,dur);if(sa!=sb)return sb-sa;
    return Integer.compare(Math.abs(a.optInt("sec")-dur),Math.abs(b.optInt("sec")-dur));
   }
  });
  JSONArray out=new JSONArray();for(int i=0;i<Math.min(30,arr.size());i++)out.put(arr.get(i));
  return new JSONObject().put("candidates",out);
 }
 static int manualScore(JSONObject c,String qn,int dur){
  String t=Catalog.norm(c.optString("title")),a=Catalog.norm(c.optString("artist")),b=Catalog.norm(Catalog.base(c.optString("title")));
  int s=qn.contains(b)||qn.contains(t)&&!t.isEmpty()?50:t.contains(qn)&&!t.isEmpty()?30:0;
  if(!a.isEmpty()&&qn.contains(a))s+=25;
  if(!b.isEmpty()&&qn.contains(b)&&!qn.contains(a))s+=20;
  int gap=Math.abs(c.optInt("sec")-dur);if(dur>0){if(gap<=3)s+=25;else if(gap<=10)s+=12;else if(gap>60)s-=15;}
  if(c.optBoolean("plain"))s-=8;
  return s;
 }
 static JSONObject rank(JSONArray all,JSONObject track,String base,String artist)throws Exception{
  ArrayList<JSONObject> arr=new ArrayList<>();
  for(int i=0;i<all.length();i++){
   JSONObject c=all.optJSONObject(i);if(c==null)continue;
   int sc=score(c,track,base,artist);if(sc<40)continue;
   try{c.put("score",sc);}catch(Exception ignored){}
   arr.add(c);
  }
  Collections.sort(arr,new Comparator<JSONObject>(){public int compare(JSONObject a,JSONObject b){return Integer.compare(b.optInt("score"),a.optInt("score"));}});
  JSONArray candidates=new JSONArray();for(int i=0;i<Math.min(24,arr.size());i++)candidates.put(arr.get(i));
  JSONObject best=null;int tried=0;
  for(JSONObject c:arr){
   if(c.optInt("score")<120||tried>=4)break;
   tried++;
   try{
    String text=Music.lyric(c);
    if(!validText(text,track.optInt("sec",0)))continue;
    best=new JSONObject(c.toString()).put("text",text);break;
   }catch(Exception ignored){}
  }
  JSONObject out=new JSONObject().put("candidates",candidates).put("checked",tried);
  if(best!=null)out.put("best",best);
  return out;
 }
}
