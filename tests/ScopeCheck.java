package cn.jiyin.player;
import org.json.*;
public class ScopeCheck{
 public static void main(String[] args)throws Exception{
  for(String q:new String[]{"东风破","周杰伦","王力宏","Taylor Swift"}){
   long t=System.currentTimeMillis();JSONObject r=Catalog.explore(q,0,0,"kugou","artist");
   System.out.println("ARTISTS "+q+" kind="+r.optString("kind")+" total="+r.optInt("total")+" ms="+(System.currentTimeMillis()-t));
   JSONArray a=r.getJSONArray("artists");for(int i=0;i<Math.min(a.length(),6);i++){JSONObject v=a.getJSONObject(i);System.out.println("  "+v.optString("name")+" id="+v.optLong("id")+" count="+v.optInt("count")+" pic="+v.optString("pic"));}
   if(a.length()>0){
    JSONObject v=a.getJSONObject(0);long u=System.currentTimeMillis();JSONObject p=Catalog.explore(v.optString("name"),v.optLong("id"),0,"kugou","artist");
    System.out.println("  WORKS "+v.optString("name")+" kind="+p.optString("kind")+" total="+p.optInt("total")+" got="+p.optJSONArray("songs").length()+" more="+p.optBoolean("more")+" next="+p.optInt("next")+" ms="+(System.currentTimeMillis()-u));
    for(int i=0;i<Math.min(3,p.optJSONArray("songs").length());i++){JSONObject s=p.getJSONArray("songs").getJSONObject(i);System.out.println("    "+s.optString("title")+" | "+s.optString("artist")+" | "+s.optString("sec"));}
   }
  }
  JSONObject r=Catalog.explore("东风破",0,0,"kugou","songs");
  System.out.println("SONGS 东风破 kind="+r.optString("kind")+" total="+r.optInt("total")+" got="+r.optJSONArray("songs").length());
  for(int i=0;i<Math.min(5,r.getJSONArray("songs").length());i++){JSONObject s=r.getJSONArray("songs").getJSONObject(i);System.out.println("  "+s.optString("title")+" | "+s.optString("artist")+" | "+s.optString("nid"));}
 }
}
