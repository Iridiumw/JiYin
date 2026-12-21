package cn.jiyin.player;
import org.json.*;
/** Live smoke test for the mixed search: same keyword yields both artists and songs, and songs paginate. */
public class AllCheck{
 public static void main(String[] args)throws Exception{
  for(String q:new String[]{"周杰伦","东风破","我们的歌 王力宏","Taylor Swift","zzzzqqqxxxyyy不存在"}){
   long t=System.currentTimeMillis();JSONObject r=Catalog.explore(q,0,0,"kugou","all");
   JSONArray a=r.optJSONArray("artists"),s=r.optJSONArray("songs");
   System.out.println("ALL "+q+" kind="+r.optString("kind")+" artists="+(a==null?0:a.length())+"/"+r.optInt("artistTotal")
    +" songs="+(s==null?0:s.length())+"/"+r.optInt("songTotal")+" next="+r.optInt("next")+" more="+r.optBoolean("more")+" ms="+(System.currentTimeMillis()-t)
    +" artistError="+r.optString("artistError")+" songError="+r.optString("songError"));
   for(int i=0;a!=null&&i<Math.min(3,a.length());i++)System.out.println("  ARTIST "+a.getJSONObject(i).optString("name")+" #"+a.getJSONObject(i).optLong("id"));
   for(int i=0;s!=null&&i<Math.min(3,s.length());i++)System.out.println("  SONG "+s.getJSONObject(i).optString("title")+" | "+s.getJSONObject(i).optString("artist"));
   if("周杰伦".equals(q)&&r.optBoolean("more")){
    JSONObject n=Catalog.explore(q,0,r.optInt("next"),"kugou","all");
    JSONArray ns=n.optJSONArray("songs");
    System.out.println("  PAGE2 kind="+n.optString("kind")+" artists="+n.optJSONArray("artists").length()+" songs="+ns.length()+" next="+n.optInt("next")+" more="+n.optBoolean("more")+" first="+(ns.length()>0?ns.getJSONObject(0).optString("title"):""));
   }
  }
 }
}
