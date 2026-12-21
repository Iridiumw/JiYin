package cn.jiyin.player;
import java.util.*;
import java.net.*;
import java.io.*;
import org.json.*;
class Check {
 public static void main(String[] args) throws Exception{
  JSONArray rows=Music.search("周兴哲 以后别做朋友",1);
  System.out.println("Search hits: "+rows.length());
  for(String bv:new String[]{"BV12J411s7SP","BV1364y1f7ry","BV1s34y1K79R","BV1R6sk6GEKT"}){
   try{
    JSONObject t;
    try {t=Music.search(bv,1).getJSONObject(0);}
    catch(Exception fail){if(!bv.equals("BV12J411s7SP"))throw fail;
     System.out.println("Featured CID");t=new JSONObject().put("bv",bv).put("title","以后别做朋友").put("cid",137496279);}
    System.out.println("cid "+t.getLong("cid"));
    ArrayList<Music.Stream> list=Music.streams(t);
    System.out.println(t.getString("title")+" "+list.size());
    for(Music.Stream s:list){
     try{
      HttpURLConnection c=(HttpURLConnection)new URL(s.url).openConnection();
      c.setRequestProperty("User-Agent",Music.UA);c.setRequestProperty("Referer",Music.HOME+"video/"+bv+"/");c.setRequestProperty("Range","bytes=0-4095");
      c.setReadTimeout(8000);c.setConnectTimeout(5000);
      System.out.println(c.getResponseCode()+" "+c.getContentType()+" "+s.rate);
      try(InputStream in=c.getInputStream()){byte[] b=in.readNBytes(4096);String str=new String(b,"ISO-8859-1");if(str.contains("ftyp")&&str.contains("mp4a")){System.out.println("AAC confirmed");break;}}
     } catch(Exception e){System.out.println(e.getClass());}
    }
   }catch(Exception e){e.printStackTrace();}
  }
  for(String src:new String[]{"网易云","酷狗","LRCLIB"}){
   try{JSONArray items=Music.lyrics(src,"以后别做朋友 周兴哲");System.out.println(src+" "+items.length());
   if(items.length()==0)items=Music.lyrics(src,"Yellow Coldplay");
   for(int i=0;i<Math.min(2,items.length());i++){JSONObject v=items.getJSONObject(i);System.out.println(v.optString("title")+" "+v.optString("artist")+" "+v.optInt("sec"));if(i==0)System.out.println("lyric chars: "+Music.lyric(v).length());}}
   catch(Exception e){System.out.println(e.getClass()+" "+e.getStackTrace()[0]);}
  }
 }
}
