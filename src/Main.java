package cn.jiyin.player;

import android.app.*;
import android.content.*;
import android.os.*;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.util.concurrent.*;
import org.json.*;

public class Main extends Activity {
 WebView ui;
 String shared;
 boolean loaded,visible;
 final ExecutorService pool=Executors.newFixedThreadPool(5);
 final Handler handler=new Handler(Looper.getMainLooper());
 final Runnable tick=new Runnable(){public void run(){
  if(!visible)return;
  if(loaded)try{emit("update("+(Player.live==null?"null":Player.live.state().toString())+")");}catch(Exception ignored){}
  handler.postDelayed(this,240);
 }};
 static String explain(Exception e){
  if(e instanceof java.net.SocketTimeoutException)return "连接超时，请稍后重试";
  if(e instanceof IOException&&e.getMessage()!=null&&e.getMessage().matches("^[\\u4e00-\\u9fffB].{0,50}"))return e.getMessage();
  return "暂时无法获取数据，请检查网络或稍后重试";
 }
 void emit(String js){if(ui!=null)ui.evaluateJavascript(js,null);}
 void reply(int id,Object data,String error){
  String payload="reply("+id+","+JSONObject.quote(error)+","+(data instanceof String?JSONObject.quote((String)data):String.valueOf(data))+")";
  handler.post(()->emit(payload));
 }
 @Override public void onCreate(Bundle saved){
  super.onCreate(saved);
  FrameLayout root=new FrameLayout(this);
  root.setBackgroundColor(0xfff7f4ff);
  ui=new WebView(this);
  root.addView(ui,new FrameLayout.LayoutParams(-1,-1));setContentView(root);
  if(getIntent()!=null&&getIntent().getBooleanExtra("debugWeb",false))WebView.setWebContentsDebuggingEnabled(true);
  if(Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,w)->{
    android.graphics.Insets pad=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(pad.left,pad.top,pad.right,pad.bottom);return WindowInsets.CONSUMED;});
   root.requestApplyInsets();
  }
  ui.setBackgroundColor(0xfff7f4ff);
  WebSettings s=ui.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
  s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setTextZoom(100);
  ui.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    Uri uri=r.getUrl();String host=uri.getHost(),path=uri.getPath();
    if("https".equals(uri.getScheme())&&host!=null){
      if((host.endsWith(".hdslb.com")||host.endsWith(".music.126.net")||host.endsWith(".kugou.com"))&&!r.isForMainFrame())return null;
     if("jiyin.invalid".equals(host)&&path!=null&&path.matches("/[a-z0-9]+\\.(css|html|js|svg)")){
      String type=path.endsWith(".css")?"text/css":path.endsWith(".js")?"application/javascript":path.endsWith(".svg")?"image/svg+xml":"text/html";
      try{return new WebResourceResponse(type,"UTF-8",getAssets().open(path.substring(1)));}catch(IOException ignored){}
     }
    }
    return new WebResourceResponse("text/plain","UTF-8",null);
   }
   public void onPageFinished(WebView v,String url){loaded=true;dispatch();}
  });
  ui.addJavascriptInterface(new Bridge(),"Native");
  receive(getIntent());ui.loadUrl("https://jiyin.invalid/index.html");
 }
 void receive(Intent i){
  if(Intent.ACTION_SEND.equals(i.getAction())){
   String str=i.getStringExtra(Intent.EXTRA_TEXT);
   if(str!=null&&(str.contains("BV")||str.contains("b23.tv/")))shared=str.substring(0,Math.min(str.length(),2000));
   else Toast.makeText(this,"请分享 B 站视频链接",Toast.LENGTH_SHORT).show();
   i.removeExtra(Intent.EXTRA_TEXT);i.setAction(Intent.ACTION_MAIN);dispatch();
  }
 }
 void dispatch(){if(loaded&&shared!=null){emit("receive("+JSONObject.quote(shared)+")");shared=null;}}
 protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);receive(i);}
 protected void onResume(){super.onResume();visible=true;handler.removeCallbacks(tick);handler.post(tick);}
 protected void onPause(){visible=false;handler.removeCallbacks(tick);super.onPause();}
 public void onBackPressed(){if(!loaded)moveTaskToBack(true);else ui.evaluateJavascript("back()",v->{if(!"true".equals(v))moveTaskToBack(true);});}
 protected void onDestroy(){pool.shutdownNow();ui.removeJavascriptInterface("Native");ui.destroy();ui=null;super.onDestroy();}
 class Bridge{
  @JavascriptInterface public void request(int id,String action,String json){
   if(json.length()>4000)return;
   pool.submit(()->{
    try{
     JSONObject p=new JSONObject(json);String q=p.optString("q").trim();
     Object result;
     switch(action){
      case "search":result=Music.search(q,p.optInt("page",1));break;
      case "pages":result=Music.pages(q,1);break;
      case "artists":result=Catalog.artists(q);break;
      case "catalog":result=Catalog.explore(q,p.optLong("artist"),p.optInt("offset"),p.optString("catalog","kugou"),p.optString("mode","all"));break;
      case "detail":result=Catalog.detail(p.optJSONArray("ids"));break;
      case "artist":result=Catalog.artist(p.optLong("id"));break;
      case "lyrics":result=Music.lyrics(p.optString("src"),q,p.optInt("sec"));break;
      case "lyricMatch":result=Lyrics.find(p.optJSONObject("track"));break;
      case "lyricManual":result=Lyrics.manual(q,p.optInt("sec"));break;
      case "text":result=Music.lyric(p);break;
      case "sources":{
       JSONObject t=p.optJSONObject("track");
       if(t==null)throw new IOException("当前歌曲信息不完整");
       if(t.optString("bv","").isEmpty()&&Catalog.catalogStyle(t))t=Catalog.audio(t);
       result=Catalog.sources(t,p.optBoolean("refresh",false),p.optString("q",""));
       break;}
      default:throw new IOException();
     }
     reply(id,result,"");
    }catch(Exception e){reply(id,null,explain(e));}
   });
  }
  @JavascriptInterface public void start(String songs,int n){
   if(songs.length()>2000000)return;
   handler.post(()->{
    getSharedPreferences("state",0).edit().putString("queue",songs).apply();
    try{
     startForegroundService(new Intent(Main.this,Player.class).setAction("load").putExtra("index",n));
     if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!getSharedPreferences("state",0).getBoolean("asked",false)){
      getSharedPreferences("state",0).edit().putBoolean("asked",true).apply();
      requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
     }
    }catch(Exception e){emit("toast('无法启动后台播放，请检查电池设置')");}
   });
  }
  @JavascriptInterface public String queue(){return getSharedPreferences("state",0).getString("queue","[]");}
  @JavascriptInterface public void edit(String action,int at,String json,int revision){
   if(json.length()>10000)return;
   handler.post(()->{
    Player p=Player.live;if(p==null)return;
    try{
     int before=p.order.revision;
     p.edit(action,at,json,revision);
     emit("update("+(Player.live==null?"null":p.state().toString())+")");
     if(before==p.order.revision)emit("toast('队列已变化或已包含此曲')");
     else if(action.equals("insert")||action.equals("pin"))emit("toast('已设为下一首')");
     else if(action.equals("append"))emit("toast('已加入队尾')");
    }catch(Exception ignored){emit("toast('编辑队列失败')");}
   });
  }
  @JavascriptInterface public void cmd(String action,int n){handler.post(()->{if(Player.live!=null)Player.live.command(action,n);});}
  /** Switch the current song to another public upload, or restore the automatic default. */
  @JavascriptInterface public void source(String json){
   if(json.length()>20000)return;
   handler.post(()->{
    try{
     Player p=Player.live;if(p==null)throw new IOException("播放器未运行");
     p.chooseSource(new JSONObject(json));
     emit("toast('正在切换音源…')");
    }catch(Exception e){emit("toast("+JSONObject.quote(explain(e))+")");}
   });
  }
  @JavascriptInterface public void open(String value){
   String url;
   if(value.matches("BV[A-Za-z0-9]{10}\\?p=\\d+"))url=Music.HOME+"video/"+value;
   else if(value.matches("\\d{1,18}"))url="https://space.bilibili.com/"+value;
   else if(value.startsWith("search:"))url="https://search.bilibili.com/all?keyword="+Uri.encode(value.substring(7));
   else return;
   handler.post(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){emit("toast('没有可打开链接的应用')");}});
  }
 }
}
