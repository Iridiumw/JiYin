package cn.jiyin.player;
import java.util.*;
import org.json.*;
class SearchCheck {
 public static void main(String[] args)throws Exception{
  for(String q:new String[]{"周兴哲 以后别做朋友","周杰伦 晴天","环球音乐中国","BV1fx411N7bU?p=12"}){
   try{
    JSONArray a=Music.search(q,1);
    System.out.println(q+" hits "+a.length());
    for(int j=0;j<Math.min(a.length(),2);j++){
     JSONObject t=a.getJSONObject(j);System.out.print(t.getString("bv")+" P"+t.getInt("p")+" "+t.getString("author")+" ");
     try{System.out.println("streams "+Music.streams(t).size()+" "+t.optInt("sec")+"s");}
     catch(Exception e){System.out.println(e.getMessage());}
    }
   }catch(Exception e){System.out.println(e.getMessage());}
  }
 }
}
