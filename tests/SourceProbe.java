package cn.jiyin.player;
import org.json.*;
import java.util.ArrayList;
/** Live probe: how many distinct Bilibili uploads match a catalogue track and what audio rates do they expose? */
public class SourceProbe{
 public static void main(String[] args)throws Exception{
  for(String q:new String[]{"晴天 周杰伦","我们的歌 王力宏","起风了 买辣椒也用券"}){
   JSONObject r=Catalog.explore(q,0,0,"kugou","songs");
   JSONArray songs=r.optJSONArray("songs");JSONObject c=null;
   for(int i=0;songs!=null&&i<songs.length();i++){
    JSONObject s=songs.getJSONObject(i);
    if(q.startsWith(s.optString("base",""))&&"original".equals(s.optString("version"))){c=s;break;}
   }
   if(c==null){System.out.println("NO CANONICAL "+q);continue;}
   System.out.println("CANON "+c.optString("title")+" / "+c.optString("artist")+" / "+c.optInt("sec")+"s / "+c.optString("version"));
   JSONObject t=Catalog.audio(c);
   System.out.println(" DEFAULT "+t.optString("bv")+" p"+t.optInt("p")+" "+t.optString("biliTitle")+" / "+t.optString("author")+" score="+t.optInt("matchScore"));
   String artist=c.optString("artist","");int cut=artist.indexOf(" / ");if(cut>0)artist=artist.substring(0,cut);
   String query=c.optString("base")+" "+artist;
   long start=System.currentTimeMillis();int shown=0;
   for(int page=1;page<=2;page++){
    JSONArray videos=Music.search(query.trim(),page);
    System.out.println(" page "+page+" results="+videos.length()+" ms="+(System.currentTimeMillis()-start));
    for(int i=0;i<videos.length()&&shown<10;i++){
     JSONObject v=videos.getJSONObject(i);int sc=Catalog.audioScore(c,v);
     if(sc<60)continue;shown++;
     long t0=System.currentTimeMillis();String quality="?";
     try{ArrayList<Music.Stream> u=Music.streams(new JSONObject(v.toString()));quality=u.get(0).rate+"k x"+u.size();}
     catch(Exception e){quality="ERR "+e.getMessage();}
     System.out.println("  ["+sc+"] "+v.optString("bv")+" p"+v.optInt("p")+" "+v.optString("title")+" / "+v.optString("author")+" "+v.optInt("sec")+"s => "+quality+" ("+(System.currentTimeMillis()-t0)+"ms)");
    }
   }
   System.out.println("TOTAL ms="+(System.currentTimeMillis()-start));
  }
 }
}
