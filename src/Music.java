package cn.jiyin.player;

import java.net.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import org.json.*;
import static java.nio.charset.StandardCharsets.UTF_8;

final class Music {
 static final String UA="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36";
 static final String HOME="https://www.bilibili.com/", API="https://api.bilibili.com/x/";
 static final String NET="https://music.163.com/", KG="https://lyrics.kugou.com/";
 static CookieManager cookies=new CookieManager(null,CookiePolicy.ACCEPT_ORIGINAL_SERVER);
 static String enc(String s)throws Exception{return URLEncoder.encode(s,"UTF-8").replace("+","%20");}
 static String get(String url,String ref)throws Exception{
  URL u=new URL(url);
  String host=u.getHost();
  if(!"https".equals(u.getProtocol())||host==null)throw new IOException("仅支持安全连接");
  boolean allowed=host.endsWith(".bilibili.com")||host.equals("bilibili.com")||host.endsWith(".bilivideo.com")||host.endsWith(".bilivideo.cn")||host.endsWith(".bilivideo.net")||host.endsWith(".akamaized.net")
   ||host.equals("b23.tv")||host.equals("music.163.com")||host.equals("lrclib.net")||host.equals("lyrics.kugou.com")||host.equals("songsearch.kugou.com")||host.equals("www.kugou.com");
  if(!allowed)throw new IOException("不支持的资源地址");
  HttpURLConnection c=(HttpURLConnection)u.openConnection();
  c.setConnectTimeout(6500);c.setReadTimeout(9500);
  c.setRequestProperty("User-Agent",host.equals("lrclib.net")?"JiYin/1.1 Android personal player":UA);
  if(ref!=null)c.setRequestProperty("Referer",ref);
  boolean bili=u.getHost().endsWith(".bilibili.com");
  if(bili)for(Map.Entry<String,List<String>> e:cookies.get(u.toURI(),Collections.emptyMap()).entrySet())
   for(String v:e.getValue())c.addRequestProperty(e.getKey(),v);
  try{
   int code=c.getResponseCode();
   if(bili)cookies.put(u.toURI(),c.getHeaderFields());
   if(code!=200)throw new IOException("网络请求失败 · HTTP "+code);
   try(InputStream s=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
    byte[] buf=new byte[8192];int n;
    while((n=s.read(buf))!=-1){if(out.size()+n>3500000)throw new IOException("响应过大");out.write(buf,0,n);}
    return out.toString("UTF-8");
   }
  }finally{c.disconnect();}
 }
 static boolean initialized;
 static synchronized void init(){
  if(!initialized)try{get(HOME,HOME);initialized=true;}catch(Exception ignored){}
 }
 static synchronized void resetSession(){cookies=new CookieManager(null,CookiePolicy.ACCEPT_ORIGINAL_SERVER);initialized=false;}
 static JSONObject bili(String path,String ref)throws Exception{
  Exception last=null;
  for(int attempt=0;attempt<2;attempt++){
   try{
    init();
    JSONObject o=new JSONObject(get(API+path,ref));
    int code=o.getInt("code");
    if(code==0)return o.getJSONObject("data");
    last=new IOException(code==-352||code==-412?"B 站暂时限制请求，稍后再试":"B 站暂不可用 · "+code);
    if(code!=-352&&code!=-412)throw last;
   }catch(IOException e){
    last=e;
    String msg=String.valueOf(e.getMessage());
    if(!msg.contains("412")&&!msg.contains("352")&&!msg.contains("限制"))throw e;
   }
   if(attempt==0)resetSession();
  }
  throw last;
 }
 static String clean(String s){return s.replaceAll("<[^>]*>","").replace("&amp;","&").replace("&quot;","\"").replace("&#39;","'").trim();}
 static String pic(String s){return s.startsWith("//")?"https:"+s:s.replaceFirst("^http:","https:");}
 static int seconds(String s){int v=0;try{for(String a:s.split(":"))v=v*60+Integer.parseInt(a);}catch(Exception e){return 0;}return v;}
 static JSONObject song(String bv,int p,String name,String author,long mid,int duration,String pic)throws Exception{
  return new JSONObject().put("bv",bv).put("p",p).put("title",clean(name)).put("author",clean(author)).put("mid",""+mid).put("sec",duration).put("pic",pic(pic));
 }
 static JSONArray search(String q,int page)throws Exception{
  Matcher m=Pattern.compile("(?i)\\bBV([a-z0-9]{10})(?![a-z0-9])").matcher(q);
  if(m.find()){
   Matcher part=Pattern.compile("[?&]p=(\\d{1,5})").matcher(q);int p=part.find()?Integer.parseInt(part.group(1)):1;
   return pages("BV"+m.group(1),p);
  }
  Matcher shortLink=Pattern.compile("(?i)(?:https?://)?((?:b23\\.tv|bili2233\\.cn)/[A-Za-z0-9]+)").matcher(q);
  if(shortLink.find()){
   String target="https://"+shortLink.group(1);
   HttpURLConnection c=(HttpURLConnection)new URL(target).openConnection();
   c.setInstanceFollowRedirects(false);c.setRequestProperty("User-Agent",UA);c.setReadTimeout(8000);c.setConnectTimeout(6000);
   String dest;
   try{c.getResponseCode();dest=c.getHeaderField("Location");}finally{c.disconnect();}
   if(dest!=null){
    URL redirected=new URL(new URL(target),dest);
    if("https".equals(redirected.getProtocol())&&("bilibili.com".equals(redirected.getHost())||redirected.getHost().endsWith(".bilibili.com"))&&redirected.getPath().startsWith("/video/BV"))return search(dest,1);
   }
   throw new IOException("短链接未找到视频，请复制 BV 号");
  }
  JSONObject data=bili("web-interface/search/type?search_type=video&keyword="+enc(q)+"&page="+page,HOME);
  JSONArray items=data.optJSONArray("result"),out=new JSONArray();
  for(int i=0;items!=null&&i<items.length();i++){
   JSONObject a=items.getJSONObject(i);String id=a.optString("bvid");
   if(!id.matches("BV[A-Za-z0-9]{10}"))continue;
   out.put(song(id,1,a.optString("title"),a.optString("author"),a.optLong("mid"),seconds(a.optString("duration")),a.optString("pic")));
  }
  return out;
 }
 static JSONObject view(String bv)throws Exception{
  if(!bv.matches("BV[A-Za-z0-9]{10}"))throw new IOException("BV 号不正确");
  try{return bili("web-interface/view?bvid="+bv,HOME+"video/"+bv+"/");}
  catch(IOException e){
   if(!String.valueOf(e.getMessage()).endsWith("-404"))throw e;
   JSONArray pages=partList(bv);
   return new JSONObject().put("pages",pages).put("pic","").put("title",pages.getJSONObject(0).optString("part",bv))
    .put("owner",new JSONObject().put("name","哔哩哔哩").put("mid",0));
  }
 }
 static JSONArray partList(String bv)throws Exception{
  if(!bv.matches("BV[A-Za-z0-9]{10}"))throw new IOException("BV 号不正确");
  init();
  JSONObject result=new JSONObject(get(API+"player/pagelist?bvid="+bv+"&jsonp=jsonp",HOME+"video/"+bv+"/"));
  JSONArray list=result.optJSONArray("data");
  if(result.optInt("code")!=0||list==null||list.length()==0)throw new IOException("B 站暂无可用分 P");
  return list;
 }
 static JSONArray pages(String bv,int first)throws Exception{
  JSONObject v=view(bv),o=v.getJSONObject("owner");JSONArray arr=v.getJSONArray("pages"),out=new JSONArray();
  if(first>arr.length()||first<1)first=1;
  for(int n=0;n<arr.length();n++){
   int i=(first-1+n)%arr.length();JSONObject a=arr.getJSONObject(i);
   out.put(song(bv,i+1,arr.length()==1?v.getString("title"):a.getString("part"),o.getString("name"),o.getLong("mid"),a.optInt("duration"),v.getString("pic")).put("cid",a.getLong("cid")).put("parts",arr.length()));
  }
  return out;
 }
 static class Stream{
  String url;int rate;
  Stream(String u,int r){url=u;rate=r;}
 }
 static ArrayList<Stream> streams(JSONObject track)throws Exception{
  String bv=track.getString("bv");int p=track.optInt("p",1);
  long cid=track.optLong("cid");
  if(cid<=0){
   JSONArray parts;
   try{parts=partList(bv);}
   catch(Exception e){parts=view(bv).getJSONArray("pages");}
   JSONObject a=parts.getJSONObject(p-1);cid=a.getLong("cid");
    track.put("cid",cid).put("parts",parts.length());
    if(track.optBoolean("raw")||track.optBoolean("canonical"))track.put("biliSec",a.optInt("duration"));
    else{
     track.put("sec",a.optInt("duration"));
     if(parts.length()>1)track.put("title",clean(a.getString("part")));
    }
  }
  String ref=HOME+"video/"+bv+"/";
  JSONObject d=bili("player/playurl?bvid="+bv+"&cid="+cid+"&fnval=16&fnver=0&fourk=1&qn=64",ref);
  if(d.optInt("is_preview")!=0)throw new IOException("此版本仅提供试看，请在 B 站查看");
  JSONArray aud=d.has("dash")&&!d.isNull("dash")?d.getJSONObject("dash").optJSONArray("audio"):null;
  ArrayList<Stream> list=new ArrayList<>();
  for(int i=0;aud!=null&&i<aud.length();i++){
   JSONObject a=aud.getJSONObject(i);
   if(!a.optString("codecs","mp4a").startsWith("mp4a"))continue;
   JSONArray urls=a.optJSONArray("backupUrl");if(urls==null)urls=a.optJSONArray("backup_url");
   for(int k=-1;k<(urls==null?0:urls.length());k++){
    String s=pic(k==-1?a.optString("baseUrl",a.optString("base_url")):urls.optString(k));
    if(!s.startsWith("https://"))continue;
    String h=new URL(s).getHost();
    if(h.endsWith(".bilivideo.com")||h.endsWith(".bilivideo.cn")||h.endsWith(".akamaized.net")||h.endsWith(".bilivideo.net"))
     list.add(new Stream(s,a.optInt("bandwidth")/1000));
   }
  }
  list.sort(Comparator.comparingInt((Stream a)->(a.url.contains(".mcdn.")?10000:0)-a.rate));
  if(list.isEmpty())throw new IOException("此视频暂无可用公开音轨，请换个版本");
  return list;
 }
 static JSONArray lyrics(String src,String q)throws Exception{return lyrics(src,q,0);}
 static JSONArray lyrics(String src,String q,int sec)throws Exception{
  JSONArray out=new JSONArray();String key=enc(q);
  if(src.equals("网易云")){
   JSONObject data=new JSONObject(get(NET+"api/search/get?s="+key+"&type=1&limit=100&offset=0",NET));
   JSONArray a=data.optJSONObject("result")==null?null:data.getJSONObject("result").optJSONArray("songs");
   for(int i=0;a!=null&&i<a.length();i++){
    JSONObject v=a.getJSONObject(i);JSONArray artists=v.optJSONArray("artists");if(artists==null)artists=v.optJSONArray("ar");
    if(artists==null||artists.length()==0)continue;String names="";
    for(int j=0;j<artists.length();j++)names+=(j==0?"":" / ")+artists.getJSONObject(j).optString("name");
    JSONObject album=v.optJSONObject("album");if(album==null)album=v.optJSONObject("al");
    out.put(candidate(src,v.optString("name"),names,Math.round(v.optLong("duration",v.optLong("dt",0))/1000.0f)).put("id",v.getLong("id")).put("album",album==null?"":album.optString("name")));
   }
  }else if(src.equals("酷狗")){
   JSONArray a=new JSONObject(get(KG+"search?ver=1&man=yes&client=pc&keyword="+key+(sec>0?"&duration="+(1000L*sec):""),"https://www.kugou.com/")).optJSONArray("candidates");
   for(int i=0;a!=null&&i<Math.min(35,a.length());i++){
    JSONObject v=a.getJSONObject(i);
    out.put(candidate(src,v.optString("song"),v.optString("singer"),v.optInt("duration")/1000).put("id",v.getLong("id")).put("key",v.getString("accesskey")));
   }
  }else{
   JSONArray a=new JSONArray(get("https://lrclib.net/api/search?q="+key,null));
   for(int i=0;i<Math.min(10,a.length());i++){
    JSONObject v=a.getJSONObject(i);if(v.isNull("syncedLyrics")&&v.isNull("plainLyrics"))continue;
    out.put(candidate(src,v.optString("trackName"),v.optString("artistName"),v.optInt("duration")).put("id",v.getLong("id")).put("plain",v.isNull("syncedLyrics")));
   }
  }
  return out;
 }
 static JSONObject candidate(String src,String t,String a,int s)throws Exception{return new JSONObject().put("src",src).put("title",t).put("artist",a).put("sec",s);}
 static String lyric(JSONObject v)throws Exception{
  String src=v.getString("src"),s;long id=v.getLong("id");
  if(src.equals("网易云")){
   JSONObject data=new JSONObject(get(NET+"api/song/lyric?id="+id+"&lv=-1&tv=-1",NET));
   s=data.optJSONObject("lrc")==null?"":data.getJSONObject("lrc").optString("lyric","");
  }
  else if(src.equals("酷狗")){
   JSONObject data=new JSONObject(get(KG+"download?ver=1&client=pc&id="+id+"&accesskey="+enc(v.getString("key"))+"&fmt=lrc&charset=utf8","https://www.kugou.com/"));
   s=new String(Base64.getMimeDecoder().decode(data.getString("content")),UTF_8);
  }else{
   JSONObject l=new JSONObject(get("https://lrclib.net/api/get/"+id,null));
   s=l.isNull("syncedLyrics")?l.optString("plainLyrics",""):l.getString("syncedLyrics");
  }
  if(s.trim().isEmpty()||s.length()>180000)throw new IOException("未找到歌词");
  return s;
 }
}
