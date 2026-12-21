package cn.jiyin.player;
import org.json.*;
class PageCheck {
 public static void main(String[] args)throws Exception{
  Music.init();
  for(String bv:new String[]{"BV12J411s7SP","BV13k4y1177i","BV1zt4y1i7gx","BV1364y1f7ry"}){
   try{
    String ref=Music.HOME+"video/"+bv+"/";
    JSONObject a=new JSONObject(Music.get(Music.API+"player/pagelist?bvid="+bv+"&jsonp=jsonp",ref));
    System.out.println(bv+" "+a.optInt("code")+" "+a.optString("message"));
    if(a.optInt("code")==0){
     JSONObject first=a.getJSONArray("data").getJSONObject(0);
     System.out.println(first.optString("part")+" "+first.getLong("cid"));
     System.out.println("audio count "+Music.streams(new JSONObject().put("bv",bv).put("cid",first.getLong("cid"))).size());
    }
   }catch(Exception e){System.out.println(e.getMessage());}
  }
 }
}
