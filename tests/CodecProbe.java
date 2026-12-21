package cn.jiyin.player;
import org.json.*;
/** Live probe: what audio codecs/rates does a typical playurl response expose without login? */
public class CodecProbe{
 public static void main(String[] args)throws Exception{
  for(String bv:new String[]{"BV1RCCTzMEcP","BV1BZbSzZEGT"}){
   JSONObject v=Music.partList(bv).getJSONObject(0);long cid=v.getLong("cid");
   JSONObject d=Music.bili("player/playurl?bvid="+bv+"&cid="+cid+"&fnval=16&fnver=0&fourk=1&qn=64",Music.HOME+"video/"+bv+"/");
   System.out.println(bv+" cid="+cid+" preview="+d.optInt("is_preview"));
   JSONObject dash=d.optJSONObject("dash");JSONArray aud=dash==null?null:dash.optJSONArray("audio");
   for(int i=0;aud!=null&&i<aud.length();i++){JSONObject a=aud.getJSONObject(i);System.out.println("  "+a.optString("codecs")+" id="+a.optInt("id")+" bw="+a.optInt("bandwidth")+" mime="+a.optString("mimeType")+" base="+a.optString("baseUrl",a.optString("base_url")).replaceAll("[?].*",""));}
  }
 }
}
