package cn.jiyin.player;
import org.json.*;
import java.nio.file.*;
class Probe {
 public static void main(String[]args)throws Exception{
 String singer="王力宏",q="我们的歌 王力宏";
 for(String src:new String[]{"网易云","酷狗","LRCLIB"})try{
 JSONArray a=Music.lyrics(src,q);
 for(int i=0;i<a.length();i++){
 JSONObject t=a.getJSONObject(i);System.out.println(src+" "+t.getString("title")+" "+t.getString("artist")+" "+t.getInt("sec")+" "+t.getLong("id"));
 if(i<2)try{String l=Music.lyric(t);System.out.println("chars "+l.length()+" lines "+l.split("\\n").length);}catch(Exception ignore){}
 }
 }catch(Exception e){System.out.println(e.getMessage());}
 for(String s:new String[]{q,singer,"我们的歌","周杰伦","晴天"}){
 try{JSONArray rows=Music.search(s,1);Files.writeString(Paths.get("out/b"+s+".json"),rows.toString());}catch(Exception ignored){}
 for(int type:new int[]{100,1}){
 try{JSONObject data=new JSONObject(Music.get(Music.NET+"api/search/get?s="+Music.enc(s)+"&type="+type+"&limit=30&offset=0",Music.NET)).getJSONObject("result");
 Files.writeString(Paths.get("out/m"+s+type+".json"),data.toString());
 System.out.println(s+" "+type+" "+data.optInt(type==100?"artistCount":"songCount"));
 }catch(Exception e){System.out.println(e.getMessage());}
 }}
 }
}
