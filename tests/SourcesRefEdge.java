package cn.jiyin.player;
import org.json.*;
/** Edge cases for typed BV locator: invalid id, missing upload, multi-part p parameter. */
public class SourcesRefEdge{
 static void show(String label,JSONObject r){
  JSONArray a=r.optJSONArray("candidates");
  JSONObject ref=r.optJSONObject("reference");
  System.out.println("== "+label+" | candidates="+(a==null?0:a.length())+" | reference="+(ref==null?"none":ref.toString()));
  for(int i=0;i<Math.min(2,a==null?0:a.length());i++){JSONObject x=a.getJSONObject(i);System.out.println("   "+(i+1)+". "+x.optString("bv")+"#"+x.optInt("p")+" rate="+x.optInt("rate")+" ref="+x.optBoolean("reference")+" | "+x.optString("title")+" / "+x.optString("author")+" "+x.optInt("sec")+"s");}
 }
 public static void main(String[] args)throws Exception{
  JSONObject c=Catalog.explore("我们的歌 王力宏",0,0,"kugou","songs").getJSONArray("songs").getJSONObject(0);
  JSONObject t=Catalog.audio(c);
  for(String q:new String[]{"BV1xx411c7m9","BV1xx411c7mX","https://www.bilibili.com/video/BV1JCs6eAE74?p=2","BV1JCs6eAE74 p=2","https://b23.tv/zzzzzzzz"})show(q,Catalog.sources(t,false,q));
  // invalid short link should surface an error rather than silently falling back
  try{show("invalid-short-should-throw",Catalog.sources(t,false,"https://b23.tv/zzzzzzzz"));}catch(Exception e){System.out.println("invalid short threw: "+e.getMessage());}
 }
}
