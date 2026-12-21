package cn.jiyin.player;

import org.json.*;
import java.io.*;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

/** Metadata catalogue (Kugou primary, NetEase fallback) + careful matching to public Bilibili uploads. No audio is fetched from catalogue providers. */
final class Catalog {
 static final String NET=Music.NET;
 static final String KGSEARCH="https://songsearch.kugou.com/";
 static final int PAGE=100,SEARCH_CAP=300;
 static final Set<String> OFFICIAL=new HashSet<>(Arrays.asList(
  "486906719","669334488","402585256","2046693818","304580067","1503606217","1736485735","361412587","37791459","1745584728","58722507","584662589","1481703298","3461568148802156","1074051227","3493085782739496","3493118492018776",
  "3404595","1889545341","3546929849961165","648956087","488800287","647208864","1842080828","36081646","399918500","55775966","3670216","3546694058773380","429132321","488072687","576089507","1000060040","607217518"));
 static final Pattern LIVE=Pattern.compile("(?i)(live|现场|演唱会|巡演|音乐会|unplugged|不插电|音乐节|舞台|演出|安可|晚会|歌友会|晚会版)");
 static final Pattern INST=Pattern.compile("(?i)(伴奏|纯音乐|instrumental|karaoke|消音|无人声|去人声|演奏|钢琴版|吉他版|二胡|古筝|八音盒|铃声|哼唱|inst\\.|乐器版|和声伴奏|鼓谱|琴谱|指弹|吉他谱|solo谱)");
 static final Pattern MIX=Pattern.compile("(?i)(\\bdj\\b|dj版|remix|\\bmix\\b|混音|舞曲|电音|加速版|减速版|降调|升调|speed\\s*up|nightcore|sped up|slowed|0\\.\\d+x|\\d\\.\\d+x)");
 static final Pattern COVER=Pattern.compile("(?i)(翻唱|翻自|\\bcover\\b|原唱\\s*[:：]?\\s*\\S|粤语女声|国语女声|粤语男声)");
 static final Pattern BAD=Pattern.compile("(?i)(合集|串烧|盘点|混剪|教学|教程|简谱|吉他谱|钢琴谱|鼓谱|琴谱|指弹|reaction|解说|听写|猜歌|挑战|电台|播客|直播回放|录音棚大声听|豪装录音棚)");
 static final Pattern GOOD=Pattern.compile("(?i)(官方|official|高音质|无损|完整版|纯享|动态歌词|lyrics?|audio|\\bMV\\b|4K|1080P|Hi-res|Hires)");
 static final LinkedHashMap<String,Object[]> cache=new LinkedHashMap<String,Object[]>(){
  protected boolean removeEldestEntry(Map.Entry<String,Object[]> e){return size()>24;}
 };
 static final LinkedHashMap<String,JSONObject> audioCache=new LinkedHashMap<String,JSONObject>(){
  protected boolean removeEldestEntry(Map.Entry<String,JSONObject> e){return size()>160;}
 };
 static final long TTL=150000L;
 static synchronized Object cached(String key){
  Object[] row=cache.get(key);if(row==null)return null;
  if(System.currentTimeMillis()-(Long)row[1]>TTL){cache.remove(key);return null;}
  return row[0];
 }
 static synchronized void remember(String key,Object value){cache.put(key,new Object[]{value,System.currentTimeMillis()});}

 static JSONObject fetch(String path)throws Exception{
  JSONObject data=new JSONObject(Music.get(NET+"api/"+path,NET));
  if(data.optInt("code")!=200)throw new IOException("曲目目录暂时不可用");
  return data;
 }
 static String norm(String s){
  if(s==null)return "";
  return Normalizer.normalize(s, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replaceAll("[\\p{P}\\p{S}\\s]+","");
 }
 static String join(JSONArray a,String key){
  if(a==null)return "";StringBuilder b=new StringBuilder();
  for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;String s=o.optString(key);if(s.isEmpty())continue;if(b.length()>0)b.append(" / ");b.append(s);}
  return b.toString();
 }
 static String https(String s){return s==null?"":s.startsWith("//")?"https:"+s:s.replaceFirst("^http:","https:");}

 static String base(String title){
  String s=title==null?"":title.trim();
  String a=s.replaceAll("\\s*[（(\\[【][^)）\\]】]*[)）\\]】]\\s*"," ").trim();
  a=a.replaceAll("(?i)\\s*[-–—]\\s*(live|现场|伴奏|dj|remix|翻唱|cover|纯音乐|版|inst).*$","").trim();
  return a.isEmpty()?s:a;
 }
 static String versionOf(String title,String album){
  String s=(title==null?"":title)+" "+(album==null?"":album);
  if(INST.matcher(s).find())return "instrumental";
  if(MIX.matcher(s).find())return "remix";
  if(COVER.matcher(title==null?"":title).find())return "cover";
  if(LIVE.matcher(s).find())return "live";
  return "original";
 }
 static String label(String v){
  return "live".equals(v)?"现场":"cover".equals(v)?"翻唱":"instrumental".equals(v)?"伴奏":"remix".equals(v)?"改编":"原唱";
 }
 static JSONObject song(JSONObject v)throws Exception{
  JSONArray ar=v.optJSONArray("ar");if(ar==null)ar=v.optJSONArray("artists");
  if(ar==null||ar.length()==0)return null;
  JSONObject al=v.optJSONObject("al");if(al==null)al=v.optJSONObject("album");if(al==null)al=new JSONObject();
  long id=v.optLong("id");String title=v.optString("name","未命名"),artist=join(ar,"name"),album=al.optString("name","");
  long dt=v.optLong("dt",v.optLong("duration",0));if(dt>0&&dt<100000)dt*=1000;
  String pic=https(al.optString("picUrl",al.optString("pic","")));
  String b=base(title),ver=versionOf(title,album);
  JSONObject origin=v.optJSONObject("originSongSimpleData");String on="",oa="",osid="";
  if(origin!=null){
   on=origin.optString("name","");oa=join(origin.optJSONArray("artists"),"name");
   JSONObject om=origin.optJSONObject("albumMeta");long oid=origin.optLong("songId",0);
   if(oid>0&&oid!=id){ver="cover";osid=""+oid;}
   if(om!=null&&on.isEmpty())on=om.optString("name","");
  }
  if(("cover".equals(ver)||"live".equals(ver)||"remix".equals(ver))&&on.isEmpty()){on=b;}
  if(on.isEmpty())on=b;
  if(oa.isEmpty())oa=artist;
  JSONArray names=new JSONArray();for(int i=0;i<ar.length();i++)names.put(ar.optJSONObject(i).optString("name"));
  JSONArray alias=v.optJSONArray("alia");if(alias==null)alias=v.optJSONArray("alias");
  return new JSONObject().put("canonical",true).put("catalog","netease").put("nid",id).put("id",id).put("title",title).put("base",b)
   .put("artist",artist).put("artists",names).put("aid",ar.optJSONObject(0).optLong("id")).put("album",album)
   .put("pic",pic).put("sec",(int)Math.round(dt/1000.0)).put("dt",dt).put("pop",v.optDouble("pop",0))
   .put("version",ver).put("verLabel",label(ver)).put("originName",on).put("originArtist",oa).put("originId",osid)
   .put("work",norm(on)+"|"+norm(oa)).put("aliases",alias==null?new JSONArray():alias);
 }
 static JSONArray artists(String q)throws Exception{
  JSONObject data=fetch("search/get?s="+Music.enc(q)+"&type=100&limit=15&offset=0").getJSONObject("result");
  JSONArray a=data.optJSONArray("artists"),out=new JSONArray();
  for(int i=0;a!=null&&i<a.length();i++){
   JSONObject v=a.getJSONObject(i);
   out.put(new JSONObject().put("id",v.getLong("id")).put("name",v.getString("name")).put("total",v.optInt("musicSize"))
    .put("alias",v.optJSONArray("alias")==null?new JSONArray():v.optJSONArray("alias")).put("pic",https(v.optString("img1v1Url",v.optString("picUrl","")))));
  }
  return out;
 }
 static JSONArray cloud(String q,int offset)throws Exception{
  JSONObject data=fetch("cloudsearch/pc?s="+Music.enc(q)+"&type=1&limit="+PAGE+"&offset="+offset);
  JSONObject r=data.optJSONObject("result");JSONArray arr=r==null?null:r.optJSONArray("songs"),out=new JSONArray();
  for(int i=0;arr!=null&&i<arr.length();i++){
   JSONObject s=song(arr.getJSONObject(i));if(s!=null)out.put(s);
  }
  return out;
 }
 static JSONObject kugouSong(JSONObject v)throws Exception{
  long id=v.optLong("ID",0);if(id<=0)return null;
  String title=v.optString("SongName","").trim();if(title.isEmpty())title=v.optString("OriSongName","").trim();
  if(title.isEmpty())return null;
  String artist=v.optString("SingerName","").trim();JSONArray singers=v.optJSONArray("Singers"),names=new JSONArray();
  for(int i=0;singers!=null&&i<singers.length();i++){
   JSONObject s=singers.optJSONObject(i);if(s!=null){String n=s.optString("name","").trim();if(!n.isEmpty())names.put(n);}
  }
  if(names.length()==0&&!artist.isEmpty()){
   for(String n:artist.split("\\s*(?:、|/|&|;|；)\\s*")){n=n.trim();if(!n.isEmpty())names.put(n);}
  }
  if(names.length()==0&&!artist.isEmpty())names.put(artist);
  if(names.length()>0){StringBuilder b=new StringBuilder();for(int i=0;i<names.length();i++){if(i>0)b.append(" / ");b.append(names.optString(i));}artist=b.toString();}
  String album=v.optString("AlbumName","").trim();
  String pic=https(v.optString("Image",""));if(!pic.isEmpty())pic=pic.replace("{size}","400");
  int sec=v.optInt("Duration",v.optInt("HQDuration",0));if(sec>3000)sec=(int)Math.round(sec/1000.0);
  String b=base(title),ver=versionOf(title,album);
  return new JSONObject().put("canonical",true).put("catalog","kugou").put("nid",id).put("id",id).put("title",title).put("base",b)
   .put("artist",artist).put("artists",names).put("aid",0).put("album",album).put("pic",pic).put("sec",sec).put("dt",sec*1000L)
   .put("pop",0).put("version",ver).put("verLabel",label(ver)).put("originName",b).put("originArtist",artist).put("originId","")
   .put("work",norm(b)+"|"+norm(artist)).put("aliases",new JSONArray());
 }
 static JSONObject kugouSearch(String q,int offset)throws Exception{
  int page=Math.max(0,offset)/PAGE+1;
  String url=KGSEARCH+"song_search_v2?format=json&keyword="+Music.enc(q)+"&page="+page+"&pagesize="+PAGE
   +"&userid=-1&clientver=&platform=WebFilter&filter=2&iscorrection=1&privilege_filter=0";
  JSONObject data=new JSONObject(Music.get(url,"https://www.kugou.com/"));
  if(data.optInt("status",0)!=1)throw new IOException("酷狗曲库暂时不可用");
  JSONObject d=data.optJSONObject("data");JSONArray lists=d==null?null:d.optJSONArray("lists"),out=new JSONArray();
  for(int i=0;lists!=null&&i<lists.length();i++){
   JSONObject v=lists.optJSONObject(i);if(v==null)continue;
   JSONObject s=kugouSong(v);if(s!=null)out.put(s);
  }
  int total=d==null?0:d.optInt("total",0),fetched=lists==null?0:lists.length(),next=Math.max(0,offset)+fetched;
  sort(out,q);dedupe(out);
  return new JSONObject().put("kind","songs").put("songs",out).put("total",total).put("next",next)
   .put("more",fetched>0&&next<total).put("query",q).put("catalog","kugou");
 }
 static int rank(JSONObject s,String q){
  String qn=norm(q),bn=norm(s.optString("base")),tn=norm(s.optString("title")),an=norm(s.optString("artist")),oa=norm(s.optString("originArtist"));
  int n=0;
  if(!bn.isEmpty()&&(qn.equals(bn)||qn.contains(bn)))n+=120;else if(!tn.isEmpty()&&(qn.contains(tn)||tn.contains(qn)&&qn.length()>=2))n+=80;
  else if(!bn.isEmpty()&&bn.contains(qn)&&qn.length()>=2)n+=45;
  String first=an;int cut=first.indexOf(" / ");if(cut>0)first=first.substring(0,cut);
  if(!first.isEmpty()&&qn.contains(first))n+=40;else if(!an.isEmpty()&&qn.contains(an))n+=25;
  if(!oa.isEmpty()&&!oa.equals(an)&&qn.contains(oa))n+=20;
  String v=s.optString("version");
  if("original".equals(v))n+=18;else if("live".equals(v))n+=6;else if("cover".equals(v))n-=9;else n-=10;
  n+=(int)Math.min(16,s.optDouble("pop",0)/6.5);
  return n;
 }
 static void sort(JSONArray arr,final String q)throws Exception{
  ArrayList<JSONObject> a=new ArrayList<>();for(int i=0;i<arr.length();i++)a.add(arr.getJSONObject(i));
  Collections.sort(a,new Comparator<JSONObject>(){
   public int compare(JSONObject x,JSONObject y){
    int d=rank(y,q)-rank(x,q);if(d!=0)return d;
    boolean xo="original".equals(x.optString("version")),yo="original".equals(y.optString("version"));
    if(xo!=yo)return xo?-1:1;
    d=Double.compare(y.optDouble("pop",0),x.optDouble("pop",0));if(d!=0)return d;
    return Long.compare(x.optLong("nid"),y.optLong("nid"));
   }
  });
  for(int i=0;i<a.size();i++)try{arr.put(i,a.get(i));}catch(Exception ignored){}
 }
 static JSONObject artistPage(long id,int offset,JSONObject info)throws Exception{
  JSONObject data=fetch("v1/artist/songs?id="+id+"&limit="+PAGE+"&offset="+offset+"&order=hot");
  JSONArray arr=data.optJSONArray("songs"),out=new JSONArray();
  for(int i=0;arr!=null&&i<arr.length();i++){JSONObject s=song(arr.getJSONObject(i));if(s!=null)out.put(s);}
  int total=data.optInt("total",offset+out.length());
  JSONObject a=info==null?new JSONObject().put("id",id):info;
  return new JSONObject().put("kind","artist").put("artist",a).put("songs",out).put("total",total)
   .put("next",offset+out.length()).put("more",out.length()>0&&data.optBoolean("more",offset+out.length()<total)).put("query","").put("catalog","netease");
 }
 static JSONObject explore(String q,long artistId,int offset)throws Exception{
  return explore(q,artistId,offset,"kugou","all");
 }
 static JSONObject explore(String q,long artistId,int offset,String catalog)throws Exception{
  return explore(q,artistId,offset,catalog,"all");
 }
 /** Search scope: "all" returns both matching artists and songs for the same keyword; "songs" and "artist" restrict it. */
 static JSONObject explore(String q,long artistId,int offset,String catalog,String mode)throws Exception{
  q=q==null?"":q.trim();
  boolean artistMode="artist".equals(mode);
  if("all".equals(mode)&&artistId<=0){
   if(q.isEmpty())throw new IOException("请输入关键词");
   if(offset>0){
    /* "综合" only paginates songs; the artist block is shown once on the first page. */
    JSONObject moreSongs=explore(q,0,offset,catalog,"songs");
    return new JSONObject().put("kind","all").put("query",q).put("catalog","kugou")
     .put("artists",new JSONArray()).put("songs",moreSongs.optJSONArray("songs"))
     .put("total",moreSongs.optInt("total",0)).put("next",moreSongs.optInt("next",offset))
     .put("more",moreSongs.optBoolean("more",false))
     .put("songsCatalog",moreSongs.optString("catalog","kugou"));
   }
   String key="all:"+norm(q);Object hit=cached(key);if(hit!=null)return (JSONObject)hit;
   JSONObject result=new JSONObject().put("kind","all").put("query",q).put("catalog","kugou");
   JSONObject songs=null,people=null;Exception songError=null,artistError=null;
   try{songs=explore(q,0,0,catalog,"songs");}catch(Exception e){songError=e;}
   try{people=explore(q,0,0,catalog,"artist");}catch(Exception e){artistError=e;}
   if(songs==null&&people==null)throw songError!=null?songError:artistError;
   JSONArray peopleOut=new JSONArray();if(people!=null){
    JSONArray a=people.optJSONArray("artists");
    for(int i=0;a!=null&&i<a.length()&&i<6;i++)peopleOut.put(a.getJSONObject(i));
    result.put("artistTotal",people.optInt("total",peopleOut.length())).put("artistsCatalog",people.optString("catalog","kugou")).put("artistsFallback",people.optBoolean("fallback",false));
   }
   JSONArray songOut=new JSONArray();if(songs!=null){JSONArray a=songs.optJSONArray("songs");for(int i=0;a!=null&&i<a.length();i++)songOut.put(a.getJSONObject(i));}
   result.put("artists",peopleOut).put("songs",songOut)
    .put("songTotal",songs==null?0:songs.optInt("total",songOut.length())).put("total",songOut.length())
    .put("next",songs==null?0:songs.optInt("next",songOut.length())).put("more",songs!=null&&songs.optBoolean("more",false))
    .put("songsCatalog",songs==null?"":songs.optString("catalog","kugou")).put("songsFallback",songs!=null&&songs.optBoolean("fallback",false))
    .put("artistError",artistError==null?"":String.valueOf(artistError.getMessage())).put("songError",songError==null?"":String.valueOf(songError.getMessage()));
   remember(key,result);return result;
  }
  if(artistMode){
   if(artistId>0){
    if("kugou".equals(catalog))return kugouArtistPage(artistId,q,offset);
    String key="artist:"+artistId+":"+offset;Object hit=cached(key);if(hit!=null)return (JSONObject)hit;
    JSONObject r=artistPage(artistId,offset,null);remember(key,r);return r;
   }
   if(q.isEmpty())throw new IOException("请输入歌手名");
   String key="kgartists:"+norm(q);Object hit=cached(key);if(hit!=null)return (JSONObject)hit;
   try{
    JSONObject r=kugouArtists(q);
    if(r.optJSONArray("artists").length()>0){remember(key,r);return r;}
    JSONObject fb=neteaseArtists(q);fb.put("fallback",true);remember(key,fb);return fb;
   }catch(Exception e){
    try{JSONObject fb=neteaseArtists(q);fb.put("fallback",true);remember(key,fb);return fb;}catch(Exception ignored){}
    throw e;
   }
  }
  if(q.isEmpty())throw new IOException("请输入歌名");
  if("kugou".equals(catalog)){
   String key="kg:"+norm(q)+":"+offset;Object hit=cached(key);if(hit!=null)return (JSONObject)hit;
   try{
    JSONObject r=kugouSearch(q,offset);
    if(offset==0&&r.optJSONArray("songs").length()==0){
     try{JSONObject fb=neteaseSongs(q,0);fb.put("fallback",true);remember(key,fb);return fb;}catch(Exception ignored){}
    }
    remember(key,r);return r;
   }catch(Exception e){
    if(offset==0){
     try{JSONObject fb=neteaseSongs(q,0);fb.put("fallback",true);remember(key,fb);return fb;}catch(Exception ignored){}
    }
    throw e;
   }
  }
  return neteaseSongs(q,offset);
 }
 static JSONArray kgRaw(String q,int page)throws Exception{
  String url=KGSEARCH+"song_search_v2?format=json&keyword="+Music.enc(q)+"&page="+page+"&pagesize="+PAGE
   +"&userid=-1&clientver=&platform=WebFilter&filter=2&iscorrection=1&privilege_filter=0";
  JSONObject data=new JSONObject(Music.get(url,"https://www.kugou.com/"));
  if(data.optInt("status",0)!=1)throw new IOException("酷狗曲库暂时不可用");
  JSONObject d=data.optJSONObject("data");JSONArray lists=d==null?null:d.optJSONArray("lists");
  return lists==null?new JSONArray():lists;
 }
 static JSONObject kugouArtists(String q)throws Exception{
  LinkedHashMap<Long,JSONObject> found=new LinkedHashMap<>();
  for(int page=1;page<=2;page++){
   JSONArray lists=kgRaw(q,page);if(lists.length()==0)break;
   for(int i=0;i<lists.length();i++){
    JSONObject v=lists.optJSONObject(i);if(v==null)continue;
    JSONArray singers=v.optJSONArray("Singers"),ids=v.optJSONArray("SingerId");
    String pic=https(v.optString("Image",""));if(!pic.isEmpty())pic=pic.replace("{size}","400");
    if(singers!=null&&singers.length()>0){
     for(int k=0;k<singers.length();k++){
      JSONObject a=singers.optJSONObject(k);if(a==null)continue;
      long id=a.optLong("id",0);String name=a.optString("name","").trim();
      if(id<=0||name.isEmpty())continue;
      JSONObject old=found.get(id);
      if(old==null){old=new JSONObject().put("id",id).put("name",name).put("pic",pic).put("count",0).put("catalog","kugou");found.put(id,old);}
      old.put("count",old.optInt("count",0)+1);
     }
    }else if(ids!=null){
     String name=v.optString("SingerName","").trim();if(name.isEmpty())continue;
     for(int k=0;k<ids.length();k++){
      long id=ids.optLong(k,0);if(id<=0)continue;
      JSONObject old=found.get(id);
      if(old==null){old=new JSONObject().put("id",id).put("name",name).put("pic",pic).put("count",0).put("catalog","kugou");found.put(id,old);}
      old.put("count",old.optInt("count",0)+1);
     }
    }
   }
   if(lists.length()<PAGE)break;
  }
  final String qn=norm(q);ArrayList<JSONObject> list=new ArrayList<>(found.values());
  Collections.sort(list,new Comparator<JSONObject>(){
   public int compare(JSONObject a,JSONObject b){
    String an=norm(a.optString("name")),bn=norm(b.optString("name"));
    int ax=an.equals(qn)?0:an.contains(qn)?1:2,bx=bn.equals(qn)?0:bn.contains(qn)?1:2;
    if(ax!=bx)return ax-bx;
    int d=Integer.compare(b.optInt("count",0),a.optInt("count",0));if(d!=0)return d;
    return Long.compare(a.optLong("id",0),b.optLong("id",0));
   }
  });
  JSONArray out=new JSONArray();for(JSONObject a:list)out.put(a);
  return new JSONObject().put("kind","artists").put("artists",out).put("total",out.length()).put("next",0)
   .put("more",false).put("query",q).put("catalog","kugou");
 }
 static boolean isKugouSinger(JSONObject v,long id,String name){
  JSONArray singers=v.optJSONArray("Singers");
  for(int k=0;singers!=null&&k<singers.length();k++){
   JSONObject a=singers.optJSONObject(k);if(a!=null&&a.optLong("id",0)==id)return true;
  }
  JSONArray ids=v.optJSONArray("SingerId");
  for(int k=0;ids!=null&&k<ids.length();k++)if(ids.optLong(k,0)==id)return true;
  return !name.isEmpty()&&norm(v.optString("SingerName","")).equals(norm(name));
 }
 static JSONObject kugouArtistPage(long id,String name,int offset)throws Exception{
  if(id<=0)throw new IOException("歌手不存在");
  String key="kgartistpage:"+id+":"+offset;Object hit=cached(key);if(hit!=null)return (JSONObject)hit;
  if(name.isEmpty())name="";
  int start=Math.max(0,offset),page=start/PAGE+1;
  JSONObject data;
  try{data=kgArtistSongs(id,name,page);}
  catch(Exception direct){
   /* Fallback for networks that cannot reach the direct singer endpoint: keep
      the original song-search scan, with an explicit end-of-catalogue flag. */
   ArrayList<JSONObject> matched=new ArrayList<>();int total=0;boolean end=false;
   for(int p=1;p<=8;p++){
    JSONArray lists=kgRaw(name,p);if(lists.length()==0){end=true;break;}
    for(int i=0;i<lists.length();i++){JSONObject v=lists.optJSONObject(i);if(v==null)continue;
     if(isKugouSinger(v,id,name)){JSONObject s=kugouSong(v);if(s!=null)matched.add(s);}}
    if(lists.length()<PAGE){end=true;break;}
   }
   JSONArray all=new JSONArray();for(JSONObject s:matched)all.put(s);dedupe(all);
   JSONArray out=new JSONArray();for(int i=start;i<all.length()&&out.length()<PAGE;i++)out.put(all.getJSONObject(i));
   total=all.length();
   JSONObject artist=new JSONObject().put("id",id).put("name",name).put("catalog","kugou");
   JSONObject r=new JSONObject().put("kind","artist").put("artist",artist).put("songs",out).put("total",total)
    .put("next",start+out.length()).put("more",!end&&out.length()>0&&start+out.length()<total).put("query",name).put("catalog","kugou").put("fallbackScan",true);
   remember(key,r);return r;
  }
  JSONArray info=data.optJSONArray("info"),out=new JSONArray();if(info==null)info=new JSONArray();
  for(int i=0;i<info.length();i++){
   JSONObject v=info.optJSONObject(i);if(v==null)continue;JSONObject s=kugouArtistSong(v,id,name);if(s!=null)out.put(s);
  }
  JSONObject d=data.optJSONObject("data");int total=d==null?out.length():d.optInt("total",out.length());
  JSONObject artist=new JSONObject().put("id",id).put("name",name).put("catalog","kugou");
  JSONObject r=new JSONObject().put("kind","artist").put("artist",artist).put("songs",out).put("total",total)
   .put("next",start+info.length()).put("more",info.length()>0&&start+info.length()<total).put("query",name).put("catalog","kugou");
  remember(key,r);return r;
 }
 static JSONObject kgArtistSongs(long id,String name,int page)throws Exception{
  String url="https://mobilecdn.kugou.com/api/v3/singer/song?format=json&singerid="+id+"&page="+page+"&pagesize="+PAGE;
  JSONObject data=new JSONObject(Music.get(url,"https://www.kugou.com/"));
  if(data.optInt("status",0)!=1)throw new IOException("酷狗歌手作品暂时不可用");
  JSONObject d=data.optJSONObject("data");if(d==null||d.optJSONArray("info")==null)throw new IOException("酷狗歌手作品暂时不可用");
  return data;
 }
 /** Direct singer catalogue uses singular lowercase keys (filename, album_name, album_audio_id). */
 static JSONObject kugouArtistSong(JSONObject v,long artistId,String artistName)throws Exception{
  long id=v.optLong("album_audio_id",v.optLong("audio_id",0));if(id<=0)return null;
  String filename=v.optString("filename","").trim(),title="",artist="";
  if(!filename.isEmpty()){
   int cut=filename.indexOf(" - ");if(cut>0){artist=filename.substring(0,cut).trim();title=filename.substring(cut+3).trim();}
   else title=filename;
  }
  if(title.isEmpty())title=v.optString("songname",v.optString("song_name","")).trim();
  if(title.isEmpty())title=v.optString("ori_audio_name","").trim();
  if(title.isEmpty())return null;
  if(artist.isEmpty())artist=v.optString("singername",v.optString("singer_name",artistName)).trim();
  JSONArray names=new JSONArray();
  for(String n:artist.split("\\s*(?:、|/|&|;|；|,|，)\\s*")){n=n.trim();if(!n.isEmpty())names.put(n);}
  if(names.length()==0&&!artistName.isEmpty()){artist=artistName;names.put(artistName);}
  String album=v.optString("album_name","").trim();
  String pic=https(v.optString("imgurl",v.optString("img","")));
  int sec=v.optInt("duration",0);if(sec>3000)sec=(int)Math.round(sec/1000.0);
  String b=base(title),ver=versionOf(title,album);
  return new JSONObject().put("canonical",true).put("catalog","kugou").put("nid",id).put("id",id).put("title",title).put("base",b)
   .put("artist",artist).put("artists",names).put("aid",artistId).put("album",album).put("pic",pic).put("sec",sec).put("dt",sec*1000L)
   .put("pop",0).put("version",ver).put("verLabel",label(ver)).put("originName",b).put("originArtist",artist).put("originId","")
   .put("work",norm(b)+"|"+norm(artist)).put("aliases",new JSONArray());
 }
 static JSONObject neteaseArtists(String q)throws Exception{
  JSONArray ar=artists(q),out=new JSONArray();
  for(int i=0;i<ar.length();i++){JSONObject a=ar.getJSONObject(i);out.put(new JSONObject(a.toString()).put("count",a.optInt("total",0)).put("catalog","netease"));}
  return new JSONObject().put("kind","artists").put("artists",out).put("total",out.length()).put("next",0)
   .put("more",false).put("query",q).put("catalog","netease");
 }
 static JSONObject neteaseSongs(String q,int offset)throws Exception{
  if(q.isEmpty())throw new IOException("请输入歌名");
  String key="songs:"+norm(q)+":"+offset;Object hit=cached(key);if(hit!=null)return (JSONObject)hit;
  int start=Math.max(0,offset),end=start+SEARCH_CAP,total=0,raw=0;JSONArray all=new JSONArray();
  for(int off=start;off<end;off+=PAGE){
   JSONArray page=cloud(q,off);raw+=page.length();if(off==start){
    JSONObject first=fetch("cloudsearch/pc?s="+Music.enc(q)+"&type=1&limit=1&offset=0").optJSONObject("result");
    total=first==null?page.length():first.optInt("songCount",page.length());
   }
   for(int i=0;i<page.length();i++)all.put(page.get(i));
   if(page.length()<PAGE||off+PAGE>=total)break;
  }
  sort(all,q);dedupe(all);
  JSONObject r=new JSONObject().put("kind","songs").put("songs",all).put("total",total).put("next",start+raw)
   .put("more",all.length()>0&&raw>0&&start+raw<total).put("query",q).put("catalog","netease");
  remember(key,r);return r;
 }

 /** Score a public Bilibili upload against the canonical recording. */
 static int audioScore(JSONObject c,JSONObject b){
  String bn=norm(c.optString("base",c.optString("title"))),tn=norm(b.optString("title"));
  String first=c.optString("artist","");int cut=first.indexOf(" / ");if(cut>0)first=first.substring(0,cut);
  String fn=norm(first),an=norm(c.optString("artist")),bnRaw=norm(b.optString("author"));
  if(bn.isEmpty()||!tn.contains(bn))return -100;
  int s=55;
  if(!fn.isEmpty()&&tn.contains(fn))s+=30;else if(!an.isEmpty()&&tn.contains(an))s+=18;
  if(!fn.isEmpty()&&!bnRaw.isEmpty()&&(bnRaw.contains(fn)||fn.contains(bnRaw)&&fn.length()>=2))s+=24;
  int gap=Math.abs(b.optInt("sec")-c.optInt("sec"));
  if(gap<=3)s+=32;else if(gap<=7)s+=27;else if(gap<=15)s+=16;else if(gap<=30)s+=3;else if(gap>45)s-=25;
  String ver=c.optString("version","original");
  if(!"instrumental".equals(ver)&&INST.matcher(b.optString("title")).find())s-=70;
  if(!"remix".equals(ver)&&MIX.matcher(b.optString("title")).find())s-=45;
  if(!"live".equals(ver)&&LIVE.matcher(b.optString("title")).find())s-=34;
  if(!"cover".equals(ver)&&COVER.matcher(b.optString("title")).find())s-=48;
  if("live".equals(ver)&&LIVE.matcher(b.optString("title")).find())s+=12;
  if("instrumental".equals(ver)&&INST.matcher(b.optString("title")).find())s+=20;
  if("remix".equals(ver)&&MIX.matcher(b.optString("title")).find())s+=16;
  if(BAD.matcher(b.optString("title")).find())s-=80;
  if(GOOD.matcher(b.optString("title")).find())s+=8;
  if(OFFICIAL.contains(b.optString("mid")))s+=18;
  if("official".equals(b.optString("origin")))s+=24;
  return s;
 }
 static void dedupe(JSONArray arr){
  LinkedHashMap<String,JSONObject> keep=new LinkedHashMap<>();
  for(int i=0;i<arr.length();i++){
   JSONObject s=arr.optJSONObject(i);if(s==null)continue;
   String key=norm(s.optString("title"))+"|"+norm(s.optString("artist"))+"|"+s.optString("version")+"|"+(s.optInt("sec")/3);
   JSONObject old=keep.get(key);
   if(old==null||s.optDouble("pop",0)>old.optDouble("pop",0)||old.optString("album").isEmpty()&&!s.optString("album").isEmpty())keep.put(key,s);
  }
  while(arr.length()>0)arr.remove(arr.length()-1);
  for(JSONObject s:keep.values())arr.put(s);
 }
 static JSONObject artist(long id)throws Exception{
  if(id<=0)throw new IOException("歌手不存在");
  String key="artistInfo:"+id;Object hit=cached(key);if(hit!=null)return (JSONObject)hit;
  JSONObject data=fetch("artist/detail?id="+id).optJSONObject("data");
  JSONObject a=data==null?new JSONObject():data.optJSONObject("artist");if(a==null)throw new IOException("歌手信息暂不可用");
  JSONObject out=new JSONObject().put("id",id).put("name",a.optString("name")).put("pic",https(a.optString("cover",a.optString("avatar",""))))
   .put("alias",a.optJSONArray("alias")==null?new JSONArray():a.optJSONArray("alias")).put("brief",a.optString("briefDesc",""));
  remember(key,out);return out;
 }
 static JSONObject detail(JSONArray ids)throws Exception{
  JSONArray out=new JSONArray();if(ids==null||ids.length()==0)return new JSONObject().put("songs",out);
  StringBuilder b=new StringBuilder();
  for(int i=0;i<Math.min(ids.length(),30);i++){if(b.length()>0)b.append(',');b.append(ids.optLong(i));}
  JSONObject data=fetch("v3/song/detail?c="+Music.enc("["+b+"]"));
  JSONArray arr=data.optJSONArray("songs");
  for(int i=0;arr!=null&&i<arr.length();i++){
   JSONObject v=arr.getJSONObject(i);v.put("dt",v.optLong("dt",v.optLong("duration",0)));JSONObject x=song(v);if(x!=null)out.put(x);
  }
  return new JSONObject().put("songs",out);
 }
 static String audioKey(JSONObject c){return ("kugou".equals(c.optString("catalog"))?"kg:":"ne:")+c.optLong("nid");}
 static JSONObject audio(JSONObject canonical)throws Exception{
  long nid=canonical.optLong("nid");if(nid<=0)return canonical;
  String ck=audioKey(canonical);
  synchronized(audioCache){JSONObject hit=audioCache.get(ck);if(hit!=null)return new JSONObject(hit.toString());}
  String title=canonical.optString("title"),b=canonical.optString("base",base(title)),artist=canonical.optString("artist","");
  int cut=artist.indexOf(" / ");if(cut>0)artist=artist.substring(0,cut);
  String ver=canonical.optString("version","original");
  String q=(("live".equals(ver)||"remix".equals(ver)||"instrumental".equals(ver))?title:b)+" "+artist;
  JSONArray videos=Music.search(q.trim(),1);
  JSONObject best=null;int top=-999;
  for(int i=0;i<videos.length();i++){
   JSONObject v=videos.optJSONObject(i);if(v==null)continue;
   int sc=audioScore(canonical,v);if(sc>top){top=sc;best=v;}
  }
  if(best==null||top<70)throw new IOException("B站暂未找到匹配音源，请换源");
  JSONObject t=new JSONObject(canonical.toString());
  t.put("bv",best.optString("bv")).put("p",best.optInt("p",1)).put("author",best.optString("author")).put("mid",best.optString("mid"))
   .put("biliTitle",best.optString("title")).put("biliSec",best.optInt("sec")).put("biliPic",best.optString("pic"))
   .put("matchScore",top).put("resolved",true);
  // Canonical title, cover and duration stay intact; only the playable public upload is added.
  synchronized(audioCache){audioCache.put(ck,t);}
  return t;
 }

 /** Stable id for remembering which public upload the listener chose. */
 static String sourceKey(JSONObject c){
  if(c==null)return "";
  long nid=c.optLong("nid",0);
  if(nid>0)return ("kugou".equals(c.optString("catalog"))?"kg:":"ne:")+nid;
  return c.optString("bv","")+"#"+c.optInt("p",1);
 }
 static String bvKey(JSONObject b){return b.optString("bv","")+"#"+b.optInt("p",1);}

 /** Rough "title + artist" guess from a raw upload title, mirroring the lyric query helper in the UI. */
 static String guessQuery(String title){
  String s=(title==null?"":title).replaceAll("(?i)【.*?】|\\[.*?\\]|（.*?）|\\(.*?\\)|official music video|官方|无损音质|超清|完整版|中英字幕|歌词版|高清|MV|4K|1080P"," ")
   .replaceAll("\\s+"," ").trim();
  Matcher m=Pattern.compile("[《「『](.+?)[》」』]").matcher(s);
  if(m.find()){
   String a=s.substring(0,m.start()).replaceAll("[-—｜|]","").trim();
   String b=s.substring(m.end()).replaceFirst("^[-–—｜|\\s]+","").split("[-–—｜|，]")[0].trim();
   String artist=(!a.isEmpty()&&a.length()<=14)?a:(b.length()<=13?b:"");
   return (m.group(1)+" "+artist).trim();
  }
  String[] dash=s.split("\\s*[-–—｜|]\\s*");
  if(dash.length==2)return (dash[1].trim()+" "+dash[0].trim()).trim();
  String out=s.isEmpty()?(title==null?"":title):s;
  return out.length()>48?out.substring(0,48):out;
 }
 static boolean catalogStyle(JSONObject c){
  return c.optBoolean("canonical",false)||c.optLong("nid",0)>0
   ||(!c.optString("base","").isEmpty()&&!c.optString("artist","").isEmpty());
 }
 /** Score a Bilibili search result against a free-text query (used for uploads opened directly by BV). */
 static int directScore(String q,int sec,JSONObject b){
  String tn=norm(b.optString("title"));if(tn.isEmpty())return -100;
  String[] words=q.trim().split("\\s+");int hits=0,total=0;
  for(String w:words){String wn=norm(w);if(wn.isEmpty())continue;total++;if(tn.contains(wn))hits++;}
  if(hits==0||total==0)return -100;
  int s=38+(hits==total?34:hits*9);
  int gap=Math.abs(b.optInt("sec")-sec);
  if(gap<=3)s+=32;else if(gap<=7)s+=27;else if(gap<=15)s+=16;else if(gap<=30)s+=3;else if(gap>45)s-=25;
  if(INST.matcher(b.optString("title")).find())s-=70;
  if(MIX.matcher(b.optString("title")).find())s-=45;
  if(LIVE.matcher(b.optString("title")).find())s-=34;
  if(COVER.matcher(b.optString("title")).find())s-=48;
  if(BAD.matcher(b.optString("title")).find())s-=80;
  if(GOOD.matcher(b.optString("title")).find())s+=8;
  if(OFFICIAL.contains(b.optString("mid")))s+=18;
  return s;
 }

 /** All public uploads that plausibly match the same recording, with the highest AAC rate each one offers.
  *  Runs the playurl probes on a few daemon threads; results are cached for a short time. */
 static JSONObject sources(JSONObject c,boolean refresh)throws Exception{return sources(c,refresh,"");}
 static JSONObject sources(JSONObject c,boolean refresh,String qHint)throws Exception{
  if(c==null||c.optString("bv","").isEmpty())throw new IOException("当前歌曲还没有匹配到 B 站音源");
  boolean catalog=catalogStyle(c);
  String title=c.optString("title"),base=c.optString("base",base(title)),artist=c.optString("artist","");
  int cut=artist.indexOf(" / ");if(cut>0)artist=artist.substring(0,cut);
  String ver=c.optString("version","original");
  String q=(qHint==null?"":qHint).trim();
  String defaultQ=catalog?((("live".equals(ver)||"remix".equals(ver)||"instrumental".equals(ver))?title:base)+" "+artist).trim():guessQuery(title);
  /* A BV / share link typed into the source search box is a request to locate that exact upload,
     not a keyword to feed into the song search. Keep it as a direct reference and still search related uploads. */
  String refBv=null;int refP=1;boolean reference=false;
  Matcher bvRef=Pattern.compile("(?i)(?<![A-Za-z0-9])BV([A-Za-z0-9]{10})(?![A-Za-z0-9])").matcher(q);
  if(bvRef.find()){
   reference=true;refBv="BV"+bvRef.group(1);
   Matcher partRef=Pattern.compile("[?&]p=(\\d{1,5})").matcher(q);if(partRef.find())refP=Integer.parseInt(partRef.group(1));
  }else if(q.matches("(?is).*(?:b23\\.tv|bili2233\\.cn)/[A-Za-z0-9]+.*")){
   reference=true;
   try{
    JSONArray ref=Music.search(q,1);
    if(ref.length()>0){JSONObject r=ref.getJSONObject(0);refBv=r.optString("bv");refP=r.optInt("p",1);}
   }catch(Exception e){throw new IOException("无法解析这个 B 站短链接，请打开后复制 BV 号");}
   if(refBv==null||refBv.isEmpty())throw new IOException("无法解析这个 B 站短链接，请打开后复制 BV 号");
  }
  if(reference||q.isEmpty())q=defaultQ;
  String cacheKey="src:"+sourceKey(c)+":"+c.optString("version","original")+":"+c.optString("base",c.optString("title"))+":"+c.optInt("sec")+":"+norm(q)+(reference?":ref:"+refBv+"#"+refP:"");
  if(!refresh){
   Object hit=cached(cacheKey);
   if(hit!=null){
    /* Candidate audio URLs are cached, but which upload is in use may have changed since. */
    JSONObject cachedRes=new JSONObject(((JSONObject)hit).toString());
    String curKey=bvKey(c);
    JSONArray arr=cachedRes.optJSONArray("candidates");
    for(int i=0;arr!=null&&i<arr.length();i++){
     JSONObject x=arr.optJSONObject(i);
     if(x!=null)x.put("current",(x.optString("bv")+"#"+x.optInt("p",1)).equals(curKey));
    }
    return cachedRes.put("current",c.optString("bv")).put("currentP",c.optInt("p",1))
     .put("defaultBv",c.optString("defaultBv","")).put("defaultP",c.optInt("defaultP",0))
     .put("chosen",c.optBoolean("chosen",false)).put("at",System.currentTimeMillis());
   }
  }
  int seconds=c.optInt("sec",0);
  ArrayList<JSONObject> found=new ArrayList<>();
  java.util.LinkedHashSet<String> seen=new java.util.LinkedHashSet<>();
  String currentBv=bvKey(c);seen.add(currentBv);
  JSONObject first=new JSONObject().put("bv",c.optString("bv")).put("p",c.optInt("p",1)).put("title",c.optString("biliTitle",c.optString("title")))
   .put("author",c.optString("author","")).put("mid",c.optString("mid","")).put("sec",c.optInt("biliSec",c.optInt("sec"))).put("pic",c.optString("biliPic",c.optString("pic","")))
   .put("current",true);
  found.add(first);
  JSONObject refInfo=null;
  if(reference){
   String refKey=refBv+"#"+refP;
   if(refKey.equals(currentBv)){
    first.put("reference",true);
    refInfo=new JSONObject().put("bv",refBv).put("p",refP).put("title",first.optString("title")).put("author",first.optString("author",""))
     .put("sec",first.optInt("sec")).put("available",true).put("current",true);
   }else{
    try{
     JSONArray refPages=Music.pages(refBv,refP);
     JSONObject pg=refPages.getJSONObject(0);
     JSONObject refCand=new JSONObject(pg.toString()).put("score",100).put("reference",true);
     if(!seen.contains(bvKey(refCand))){seen.add(bvKey(refCand));found.add(refCand);}
     refInfo=new JSONObject().put("bv",refBv).put("p",pg.optInt("p",refP)).put("title",pg.optString("title"))
      .put("author",pg.optString("author","")).put("sec",pg.optInt("sec"));
    }catch(Exception e){
     String msg=String.valueOf(e.getMessage());
     if(msg.contains("限制"))refInfo=new JSONObject().put("bv",refBv).put("p",refP).put("error","B 站暂时限制请求，稍后重试");
     else if(msg.contains("分 P"))refInfo=new JSONObject().put("bv",refBv).put("p",refP).put("error","没有找到这个 BV 投稿，请确认 BV 号完整且视频仍公开");
     else refInfo=new JSONObject().put("bv",refBv).put("p",refP).put("error","暂时无法读取这个投稿，请稍后重试");
    }
   }
  }
  final JSONObject refState=refInfo;
  for(int page=1;page<=2;page++){
   JSONArray videos;
   try{videos=Music.search(q,page);}catch(Exception e){if(page==1)throw e;break;}
   if(videos.length()==0)break;
   for(int i=0;i<videos.length()&&found.size()<18;i++){
    JSONObject v=videos.optJSONObject(i);if(v==null)continue;
    if(seen.contains(bvKey(v)))continue;
    int sc=catalog?audioScore(c,v):directScore(q,seconds,v);if(sc<70)continue;
    seen.add(bvKey(v));
    JSONObject cand=new JSONObject(v.toString()).put("score",sc);
    found.add(cand);
   }
  }
  final JSONObject[] slots=new JSONObject[found.size()];
  for(int i=0;i<found.size();i++)slots[i]=found.get(i);
  java.util.concurrent.ExecutorService ex=java.util.concurrent.Executors.newFixedThreadPool(3);
  java.util.List<java.util.concurrent.Future<?>> jobs=new ArrayList<>();
  for(int i=0;i<slots.length;i++){
   final int slot=i;
   jobs.add(ex.submit(()->{
    JSONObject cand=slots[slot];
    try{
     JSONObject probe=new JSONObject(cand.toString()).put("cid",(cand.optBoolean("current")||cand.optBoolean("reference"))?cand.optLong("cid"):0);
     ArrayList<Music.Stream> streams=Music.streams(probe);
     cand.put("rate",streams.get(0).rate).put("available",true).put("cid",probe.optLong("cid",0));
    }catch(Exception e){
     try{
      String reason=String.valueOf(e.getMessage());
      cand.put("rate",0).put("available",false).put("reason",reason);
      if(cand.optBoolean("reference")&&refState!=null){
       if(reason.contains("试看"))refState.put("error","这个投稿仅提供试看，无法播放完整音轨");
       else if(reason.contains("暂无可用公开音轨"))refState.put("error","这个投稿没有可用的公开音轨（可能是纯画面、图文或受限视频）");
       else if(reason.contains("限制"))refState.put("error","B 站暂时限制请求，稍后重试");
       else refState.put("error","无法从这个投稿获取公开音轨，可能已下架、受限或不是音乐投稿");
      }
     }catch(Exception ignored){}
    }
   }));
  }
  for(java.util.concurrent.Future<?> f:jobs)try{f.get();}catch(Exception ignored){}
  ex.shutdownNow();
  ArrayList<JSONObject> good=new ArrayList<>();
   for(JSONObject cand:slots){
    if(cand.optBoolean("current")){cand.put("available",true);good.add(cand);continue;}
    if(cand.optBoolean("available"))good.add(cand);
   }
   if(refInfo!=null&&refInfo.has("error"))refInfo.remove("rate");
   Collections.sort(good,new Comparator<JSONObject>(){
    public int compare(JSONObject a,JSONObject b){
     boolean ar=a.optBoolean("reference"),br=b.optBoolean("reference");
     if(ar!=br)return ar?-1:1;
     int d=Integer.compare(b.optInt("rate",0),a.optInt("rate",0));if(d!=0)return d;
    d=Integer.compare(b.optInt("score",0),a.optInt("score",0));if(d!=0)return d;
    boolean ac=a.optBoolean("current"),bc=b.optBoolean("current");
    if(ac!=bc)return ac?-1:1;
    return a.optString("bv").compareTo(b.optString("bv"));
   }
  });
  JSONArray out=new JSONArray();
  for(int i=0;i<good.size();i++){
   JSONObject x=good.get(i);
    out.put(new JSONObject().put("bv",x.optString("bv")).put("p",x.optInt("p",1)).put("cid",x.optLong("cid",0))
     .put("title",x.optString("title")).put("author",x.optString("author","")).put("mid",x.optString("mid",""))
     .put("sec",x.optInt("sec")).put("pic",x.optString("pic","")).put("rate",x.optInt("rate",0))
     .put("score",x.optInt("score",0)).put("current",x.optBoolean("current")).put("reference",x.optBoolean("reference")));
   }
  JSONObject result=new JSONObject().put("candidates",out).put("query",q.trim())
   .put("current",c.optString("bv")).put("currentP",c.optInt("p",1))
   .put("defaultBv",c.optString("defaultBv","")).put("defaultP",c.optInt("defaultP",0))
   .put("chosen",c.optBoolean("chosen",false)).put("at",System.currentTimeMillis());
  if(refInfo!=null)result.put("reference",refInfo);
  remember(cacheKey,result);
  return result;
 }
}
