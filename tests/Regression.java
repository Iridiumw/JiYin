package cn.jiyin.player;
import org.json.*;
import java.util.*;
import java.nio.file.*;
class Regression {
 public static void main(String[]args)throws Exception{
  JSONArray artists=Catalog.artists("王力宏");
  System.out.println(artists.get(0));
  long uid=artists.getJSONObject(0).getLong("id");
  Set<Long> ids=new HashSet<>();int off=0;
  for(int page=0;page<12;page++){
   JSONObject r=Catalog.songs("",uid,off);
   if(page==0)Files.writeString(Paths.get("out/songs.json"),r.toString());
   JSONArray rows=r.getJSONArray("songs");int num=ids.size();
   for(int k=0;k<rows.length();k++){
    JSONObject v=rows.getJSONObject(k);ids.add(v.getLong("id"));
    if(v.optString("title").equals("我们的歌")&&page==0){
     System.out.println(v);
     try{String s=Music.lyric(v);System.out.println("Net LRC chars "+s.length()+" timestamps "+s.split("\\[\\d+:").length);}catch(Exception e){System.out.println("no lyric");}
    }
   }
   System.out.println("page "+page+" unique "+ids.size()+" total "+r.optInt("total"));
   if(!r.optBoolean("more")||num==ids.size())break;off=r.getInt("next");
  }
  JSONArray lyrics=Music.lyrics("酷狗","王力宏 - 我们的歌",248);
  System.out.println("KG "+lyrics.length());
  for(int i=0;i<Math.min(2,lyrics.length());i++){
   JSONObject v=lyrics.getJSONObject(i);
   String s=Music.lyric(v);
   System.out.println(v.optString("artist")+" "+v.optString("title")+" "+v.optInt("sec")+" chars "+s.length()+" timestamps "+s.split("\\[\\d+:").length);
  }
 }
}
