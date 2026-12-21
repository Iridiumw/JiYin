package cn.jiyin.player;
import org.json.*;
/** Probe: BV typed into the source search box must locate that exact upload. */
public class SourcesRefProbe{
 static void show(String label,JSONObject r)throws Exception{
  JSONArray a=r.getJSONArray("candidates");
  System.out.println("== "+label+" | q="+r.optString("query")+" | current="+r.optString("current")+"#"+r.optInt("currentP")+" | chosen="+r.optBoolean("chosen")+" | candidates="+a.length());
  JSONObject ref=r.optJSONObject("reference");
  System.out.println("  reference="+(ref==null?"(none)":ref.toString().substring(0,Math.min(220,ref.toString().length()))));
  for(int i=0;i<Math.min(4,a.length());i++){
   JSONObject x=a.getJSONObject(i);
   System.out.println("  "+(i+1)+". "+x.optString("bv")+"#"+x.optInt("p")+" "+x.optInt("rate")+"k ref="+x.optBoolean("reference")+" cur="+x.optBoolean("current")+" | "+x.optString("title")+" / "+x.optString("author")+" "+x.optInt("sec")+"s");
  }
 }
 public static void main(String[] args)throws Exception{
  JSONObject c=Catalog.explore("我们的歌 王力宏",0,0,"kugou","songs").getJSONArray("songs").getJSONObject(0);
  JSONObject t=Catalog.audio(c);
  System.out.println("canonical current="+t.optString("bv"));
  // another real upload of the same song (from previous 1.3 testing)
  show("BV other upload typed",Catalog.sources(t,false,"BV1JCs6eAE74"));
  // a second, different BV (the 224k one seen before)
  show("BV another upload typed",Catalog.sources(t,false,"BV1xjx6eyEye"));
  // same as current upload -> marked as located + current
  show("BV current typed",Catalog.sources(t,false,t.optString("bv")));
  // URL form with extra tracking params
  show("BV url with params",Catalog.sources(t,false,"https://www.bilibili.com/video/BV1JCs6eAE74/?spm_id_from=333.999&vd_source=abc"));
  // a non-existent / invalid BV
  show("BV bogus typed",Catalog.sources(t,false,"BV1xx411c7mD"));
  // short link (known working in earlier probe)
  show("short link typed",Catalog.sources(t,false,"https://b23.tv/BV1RCCTzMEcP"));
  // normal keyword still works
  show("keyword typed",Catalog.sources(t,false,"我们的歌 王力宏"));
  // cache hit path with reference
  show("BV other again (cached)",Catalog.sources(t,false,"BV1JCs6eAE74"));
 }
}
