package cn.jiyin.player;
import org.json.*;
public class CatalogV2Check{
 public static void main(String[] args)throws Exception{
  for(String q:new String[]{"周杰伦","晴天 周杰伦","我们的歌 王力宏","勘ぐれい ZUTOMAYO","以后别做朋友 周兴哲"}){
   JSONObject r=Catalog.explore(q,0,0,"kugou");JSONArray a=r.getJSONArray("songs");
   System.out.println("QUERY "+q+" catalog="+r.optString("catalog")+" kind="+r.optString("kind")+" total="+r.optInt("total")+" got="+a.length());
   for(int i=0;i<Math.min(6,a.length());i++){JSONObject s=a.getJSONObject(i);System.out.println(" "+s.optString("title")+" | "+s.optString("artist")+" | "+s.optString("album")+" | "+s.optInt("sec")+"s | "+s.optString("version")+" | "+s.optString("catalog")+":"+s.optLong("nid")+" pic="+s.optString("pic"));}
   if(q.equals("周杰伦")){
    JSONObject p=Catalog.explore(q,0,100,"kugou");System.out.println("PAGE2 got="+p.getJSONArray("songs").length()+" next="+p.getInt("next")+" more="+p.getBoolean("more"));
    for(int i=0;i<Math.min(5,p.getJSONArray("songs").length());i++)System.out.println(" "+p.getJSONArray("songs").getJSONObject(i).optString("title")+" | "+p.getJSONArray("songs").getJSONObject(i).optString("artist"));
    for(int i=0;i<Math.min(5,a.length());i++){
     JSONObject s=a.getJSONObject(i);if(!s.optString("artist").equals("周杰伦"))continue;
     try{JSONObject m=Catalog.audio(s);System.out.println("AUDIO "+s.getString("title")+" => "+m.optString("bv")+" "+m.optString("biliTitle")+" / "+m.optString("author")+" score="+m.optInt("matchScore"));}catch(Exception e){System.out.println("AUDIO "+s.getString("title")+" ERR "+e);}
    }
   }
   if(q.startsWith("晴天")){
    JSONObject first=a.getJSONObject(0);JSONObject m=Lyrics.find(first);System.out.println("LYRICS 晴天 "+m.optInt("checked")+" "+(m.has("best")?m.getJSONObject("best").optString("src")+" "+m.getJSONObject("best").optString("title")+" chars="+m.getJSONObject("best").getString("text").length():"NONE"));
    JSONObject k=Catalog.audio(first);System.out.println("AUDIO 晴天 => "+k.optString("bv")+" "+k.optString("biliTitle")+" / "+k.optString("author")+" score="+k.optInt("matchScore"));
   }
  }
 }
}
