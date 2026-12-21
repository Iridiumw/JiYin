package cn.jiyin.player;
import org.json.*;
public class CatalogDebug{
 public static void main(String[] args)throws Exception{
  for(String q:new String[]{"我们的歌 王力宏","晴天 周杰伦","周兴哲","以后别做朋友 周兴哲"}){
   long t=System.currentTimeMillis();JSONObject r=Catalog.explore(q,0,0);
   System.out.println("Q="+q+" kind="+r.optString("kind")+" total="+r.optInt("total")+" got="+r.optJSONArray("songs").length()+" ms="+(System.currentTimeMillis()-t));
   JSONArray a=r.optJSONArray("songs");for(int i=0;i<Math.min(8,a.length());i++){JSONObject s=a.getJSONObject(i);System.out.println("  "+s.optString("title")+" | "+s.optString("artist")+" | "+s.optString("album")+" | "+s.optString("sec")+"s | "+s.optString("version")+" | "+s.optString("nid"));}
   if(r.has("artist"))System.out.println("ARTIST="+r.getJSONObject("artist"));
  }
  JSONArray raw=Music.search("我们的歌 王力宏",1);System.out.println("RAW="+raw.length());for(int i=0;i<raw.length();i++){JSONObject v=raw.getJSONObject(i);System.out.println(" BILI "+v.optString("bv")+" "+v.optString("author")+" "+v.optInt("sec")+" "+v.optString("title"));}
  JSONObject r=Catalog.explore("我们的歌 王力宏",0,0);JSONArray a=r.getJSONArray("songs");JSONObject target=null;
  for(int i=0;i<a.length();i++)if(a.getJSONObject(i).optLong("nid")==25642952)target=a.getJSONObject(i);
  if(target!=null){JSONObject m=Catalog.audio(target);System.out.println("AUDIO 25642952 => "+m.optString("bv")+" "+m.optString("biliTitle")+" / "+m.optString("author")+" sec="+m.optInt("biliSec")+" score="+m.optInt("matchScore"));}
 }
}
