package cn.jiyin.player;
import org.json.*;
/** Live probe for the 1.3 source picker: candidates, rates and timings for canonical and direct-BV songs. */
public class SourcesProbe{
 static void show(String label,JSONObject c)throws Exception{
  long t0=System.currentTimeMillis();
  JSONObject r=Catalog.sources(c,true);
  JSONArray a=r.getJSONArray("candidates");
  System.out.println("== "+label+" | q="+r.optString("query")+" | "+a.length()+" candidates | "+(System.currentTimeMillis()-t0)+"ms");
  for(int i=0;i<a.length();i++){
   JSONObject x=a.getJSONObject(i);
   System.out.println("  "+(i+1)+". "+x.optString("bv")+" p"+x.optInt("p")+" "+x.optInt("rate")+"k score="+x.optInt("score")+(x.optBoolean("current")?" [current]":"")+" cid="+x.optLong("cid")+" | "+x.optString("title")+" / "+x.optString("author")+" "+x.optInt("sec")+"s");
  }
 }
 public static void main(String[] args)throws Exception{
  JSONObject c=Catalog.explore("晴天 周杰伦",0,0,"kugou","songs").getJSONArray("songs").getJSONObject(0);
  JSONObject t=Catalog.audio(c);
  show("晴天 默认 "+t.optString("bv"),t);
  JSONObject again=Catalog.sources(t,false);
  System.out.println("cached seconds="+(System.currentTimeMillis()%100000)+" same="+again.optString("current"));
  JSONObject c2=Catalog.explore("我们的歌 王力宏",0,0,"kugou","songs").getJSONArray("songs").getJSONObject(0);
  JSONObject t2=Catalog.audio(c2);
  show("我们的歌 默认 "+t2.optString("bv"),t2);
  JSONObject raw=new JSONObject().put("bv","BV1qJ411t7ef").put("p",1).put("title","我们的歌 - 王力宏").put("author","索尼音乐中国").put("mid","486906719").put("sec",271).put("raw",true);
  show("直开索尼投稿",raw);
  System.out.println("guessQuery: "+Catalog.guessQuery("【Hi-Res无损】买辣椒也用券《起风了》")+" | "+Catalog.guessQuery("周杰伦——《晴天》")+" | "+Catalog.guessQuery("晴天-周杰伦"));
  System.out.println("catalogStyle canon="+Catalog.catalogStyle(t)+" raw="+Catalog.catalogStyle(raw));
 }
}
