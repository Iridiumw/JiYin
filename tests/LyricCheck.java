package cn.jiyin.player;
import org.json.*;
public class LyricCheck{
 public static void main(String[] args)throws Exception{
  JSONArray r=Catalog.explore("我们的歌 王力宏",0,0).getJSONArray("songs");
  for(int i=0;i<4;i++){
   JSONObject s=r.getJSONObject(i);long t=System.currentTimeMillis();
   JSONObject m=Lyrics.find(s);
   System.out.println("TRACK "+s.optString("title")+" | "+s.optString("artist")+" | "+s.optInt("sec")+"s | "+s.optString("version"));
   JSONArray c=m.optJSONArray("candidates");for(int k=0;k<Math.min(5,c.length());k++){JSONObject x=c.getJSONObject(k);System.out.println("  C "+x.optInt("score")+" "+x.optString("src")+" "+x.optString("title")+" / "+x.optString("artist")+" "+x.optInt("sec")+"s");}
   if(m.has("best")){JSONObject b=m.getJSONObject("best");String txt=b.getString("text");System.out.println("  BEST "+b.optString("src")+" "+b.optString("title")+" / "+b.optString("artist")+" "+b.optInt("sec")+"s chars="+txt.length()+"\n  "+txt.replace("\n"," | ").substring(0,Math.min(180,txt.length())));}
   System.out.println("  ms="+(System.currentTimeMillis()-t));
  }
  JSONObject s=Catalog.explore("晴天 周杰伦",0,0).getJSONArray("songs").getJSONObject(0);JSONObject m=Lyrics.find(s);System.out.println("晴天 => "+(m.has("best")?m.getJSONObject("best").optString("src")+" "+m.getJSONObject("best").optString("artist"):"NONE")+" checked "+m.optInt("checked"));
  JSONObject s2=Catalog.explore("以后别做朋友 周兴哲",0,0).getJSONArray("songs").getJSONObject(0);JSONObject m2=Lyrics.find(s2);System.out.println("以后别做朋友 => "+(m2.has("best")?m2.getJSONObject("best").optString("src")+" "+m2.getJSONObject("best").optString("artist"):"NONE")+" checked "+m2.optInt("checked"));
 }
}
