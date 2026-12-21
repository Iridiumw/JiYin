'use strict'
const $=id=>document.getElementById(id)
const paths={
 note:'M9 17V6l11-3v12M9 17a3.5 3.5 0 1 1-7 0 3.5 3.5 0 1 1 7 0M20 15a3.5 3.5 0 1 1-7 0 3.5 3.5 0 1 1 7 0M9 10l11-3',
 info:'M12 8h.01M12 11v5M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0',
 search:'M18 10.5a7.5 7.5 0 1 1-15 0 7.5 7.5 0 1 1 15 0M16 16l5 5',
 arrow:'M4 12h16M14 6l6 6-6 6',down:'M5 9l7 7 7-7',x:'M6 6l12 12M6 18 18 6',
 play:'M7 4 20 12 7 20Z',pause:'M6 4h4v16H6zM15 4h4v16h-4z',
 next:'M5 5 16 12 5 19ZM18 5h1v14h-1Z',prev:'M19 5 8 12 19 19ZM5 5h1v14H5Z',
 more:'M5 12h.1M12 12h.1M19 12h.1',
 heart:'M12 21C9 18 2 14 2 8.5A5.5 5.5 0 0 1 12 5.5 5.5 5.5 0 0 1 22 8.5C22 14 15 18 12 21Z',
 list:'M3 5h18M3 12h10M3 19h10M17 10l5 4-5 4z',
 loop:'M17 2l4 4-4 4M21 6H7a4 4 0 0 0-4 4M7 22l-4-4 4-4M3 18h14a4 4 0 0 0 4-4',
 one:'M17 2l4 4-4 4M21 6H7a4 4 0 0 0-4 4M7 22l-4-4 4-4M3 18h14a4 4 0 0 0 4-4M10 11l2-2v6',
 shuffle:'M3 6h3q2 0 4 3l4 6q2 3 4 3h3l-3-3m3 3-3 3M3 18h3q2 0 4-3m4-6q2-3 4-3h3l-3-3m3 3-3 3',
 home:'M12 2a10 10 0 1 0 .01 0M16 8l-2.5 5.5L8 16l2.5-5.5Z',
 radio:'M3 8v8M7.5 5v14M12 2v20M16.5 6v12M21 9v6',
 mine:'M4 4v16M9 4v16M14 4l6 16',
 link:'M14 4h6v6M20 4l-9 9M10 4H6a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-4',
 stop:'M5 5H19V19H5Z',pen:'M4 20l4-1L20 7l-3-3L5 16Z',plus:'M12 5v14M5 12h14',
 check:'M5 12l4 4L19 6',refresh:'M20 12a8 8 0 1 1-2.3-5.7M20 4v5h-5'
}
function icon(n,fill=false){
 return '<svg viewBox="0 0 24 24" fill="'+(fill||['play','next','prev','pause'].includes(n)?'currentColor':'none')+'" stroke="currentColor" stroke-width="'+(n==='more'?3.4:1.8)+'" stroke-linecap="round" stroke-linejoin="round"><path d="'+paths[n]+'"/></svg>'
}
document.querySelectorAll('[data-i]').forEach(e=>e.innerHTML=icon(e.dataset.i))
const esc=s=>String(s??'').replace(/[&<>"']/g,a=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[a]))
const time=sec=>Math.floor((sec||0)/60)+':'+String(Math.floor((sec||0)%60)).padStart(2,'0')
const get=(k,d=[])=>{try{return JSON.parse(localStorage.getItem(k))??d}catch{return d}}
function store(k,v){try{localStorage.setItem(k,JSON.stringify(v))}catch{toast('本地存储空间不足')}}
let timer,serial=0,requests=new Map()
function toast(t){$('toast').textContent=t;$('toast').hidden=false;clearTimeout(timer);timer=setTimeout(()=>$('toast').hidden=true,2300)}
function request(a,p){return new Promise((ok,no)=>{requests.set(++serial,{ok,no});Native.request(serial,a,JSON.stringify(p))})}
function reply(i,err,data){let obj=requests.get(i);requests.delete(i);if(obj)err?obj.no(err):obj.ok(data)}

/* ---------- track helpers ---------- */
const key=t=>t?(t.nid?(t.catalog==='kugou'?'k':'n')+t.nid:(t.srcKey||((t.bv||'')+'#'+(t.p||1)))):''
const liked=t=>get('likes').some(x=>key(x)===key(t))
const heart=t=>icon('heart',liked(t))
const title=t=>t.title||'未命名音轨'
const artistName=t=>t.artist||t.author||'未知歌手'
const author=t=>t.artist||t.author||'未知歌手'
const isKnown=t=>t.mid&&known.has(String(t.mid))
const VLAB={original:'原唱',live:'现场',instrumental:'伴奏',remix:'改编',cover:'翻唱'}
const MODES=['列表循环','单曲循环','随机播放','顺序播放']
const MODEICON=['loop','one','shuffle','arrow']
function sub(t){
 if(t.artist)return t.artist+(t.album?' · '+t.album:'')+' · '+time(t.sec)
 return (t.parts>1?'P'+t.p+' · ':'')+(t.author||'')+' · '+time(t.sec)
}
function thumb(t,large=false){
 t=t||{}
 let src=''
 if(/^https:\/\/[\w-]+\.hdslb\.com\/[\w/.-]+$/.test(t.pic||''))src=t.pic+(large?'':'@160w_160h_1c.webp')
 else if(/^https:\/\/[\w-]+\.music\.126\.net\/[\w/.-]+$/.test(t.pic||''))src=t.pic+(large?'?param=400y400':'?param=160y160')
 else if(/^https:\/\/[\w-]+\.kugou\.com\/[\w/.-]+$/.test(t.pic||''))src=t.pic
 return '<div class="thumb">'+icon('note')+(src?'<img alt="" referrerpolicy="no-referrer" loading="lazy" src="'+esc(src)+'">':'')+'</div>'
}
document.addEventListener('error',e=>{if(e.target.tagName==='IMG')e.target.remove()},true)

/* ---------- state ---------- */
let tab=0,lib=0,selection=0,rows=[],query='',kind='songs',catalog='kugou',artist=null,results=[],shown=[],total=0,next=0,more=false,page=1,busy=false,token=0,filter='all',errText='',openPl='',menuTrack=null,menuCtx=null,state=null,track=null,chapter=[],panel='',seekDrag=false,lyricsOn=false,pending=false,scope='all',artistsFound=[],artistPicked=false,artistOrigin='artists',artistTotal=0,artistErr='',songErr=''
const tabs=['发现','歌单','我的']
const isLink=q=>/BV[a-z0-9]{10}|b23\.tv\//i.test(q)

/* ---------- markup helpers ---------- */
function row(t,i,type='row',itemType=''){
 const badge=(t.version&&t.version!=='original')?'<em class="ver">'+esc(t.verLabel||VLAB[t.version]||t.version)+'</em>':''
 const add=type==='part'?'':'<button class="icon addq" aria-label="仅将这首歌加入播放队列" title="仅加入播放队列" data-a="queueone" data-type="'+(itemType||type)+'" data-n="'+i+'">'+icon('plus')+'</button>'
 return '<div class="row '+(key(track)===key(t)?'current':'')+'" data-a="'+type+'" data-n="'+i+'">'+thumb(t)+'<div class="flex"><b class="ellipsis">'+badge+esc(title(t))+'</b><small class="ellipsis">'+esc(sub(t))+'</small></div>'+add+'<button class="icon" aria-label="歌曲选项" data-a="item" data-type="'+(itemType||type)+'" data-n="'+i+'">'+icon('more')+'</button></div>'
}
function listing(list,type='row',itemType=''){return list.map((s,i)=>row(s,i,type,itemType)).join('')}
function section(label,extra=''){return '<div class="section"><strong>'+esc(label)+'</strong>'+extra+'</div>'}
function tabBar(items,active,cmd){return '<div class="tabs">'+items.map((a,i)=>'<button data-a="'+cmd+'" data-n="'+i+'" class="'+(active===i?'on':'')+'">'+esc(a)+'</button>').join('')+'</div>'}
function playAll(){return '<button data-a="all">'+icon('play')+'播放全部</button>'}
function opt(a,ic,label,extra=''){return '<button class="option" data-a="'+a+'" '+extra+'>'+icon(ic)+esc(label)+'</button>'}

/* ---------- render ---------- */
function render(){
 $('nav').innerHTML=tabs.map((a,i)=>'<button class="'+(tab===i&&!query?'on':'')+'" data-a="tab" data-n="'+i+'">'+icon(['home','list','mine'][i])+a+'</button>').join('')
 document.querySelectorAll('.searchmodes button').forEach(b=>b.classList.toggle('on',b.dataset.v===scope))
 $('q').placeholder=scope==='artist'?'输入歌手名，例如：周杰伦':scope==='all'?'输入关键词，例如：晴天 周杰伦':'输入歌名，例如：东风破'
 if(query)renderSearch()
 else if(tab===0)renderDiscover()
 else if(tab===1){openPl?renderPlaylist():renderPlaylists()}
 else renderMine()
}
function renderDiscover(){
 rows=[]
 const v=$('view')
  v.innerHTML='<div class="hero"><small>JIYIN &nbsp; / &nbsp; VOL. 1.4</small><h1>把歌留在耳边</h1><span>从 B 站取声，与歌词重逢</span><button data-a="featuredall">'+icon('play')+'开始听</button></div>'+
  section('灵感搜索','<small>点一位歌手，翻翻全集</small>')+'<div class="moods">'+moods.map(m=>'<button class="mood" data-a="mood" data-q="'+esc(m)+'">'+esc(m)+'</button>').join('')+'</div>'+
  section('今夜精选','<button data-a="featuredall">'+icon('play')+'播放全部</button>')+listing(featured,'featured')+
  '<div id="recentbox"></div>'+
  section('音源档案','<button data-a="directory">'+sources.length+' 个账号 '+icon('arrow')+'</button>')+
  '<div class="archive"><b>从 B 站取声，从曲库取谱</b><p>默认「综合」搜索：同一个关键词，同时列出相关歌手与歌曲，不会只展示其中一项。也可以只看歌曲或只看歌手。目录优先用酷狗音乐的歌手、专辑、版本与时长，查不到时回退网易云；音频始终来自 B 站公开投稿。歌词候选来自网易云、酷狗与 LRCLIB，按歌名、歌手、时长和版本逐项核对。</p></div>'
 drawRecent()
}
function drawRecent(){
 if(!$('recentbox'))return
 let list=get('recent').slice(0,3)
 $('recentbox').innerHTML=section('最近播放','<button data-a="recent">查看全部 '+icon('arrow')+'</button>')+
  (list.length?listing(list,'history'):'<p class="quiet">听过的歌会留在这里。从上面的灵感开始，或者搜索一首喜欢的歌。</p>')
}
function renderSearch(){
 rows=shown=[];const v=$('view');let h=''
 if(kind==='direct'){
  rows=results
  v.innerHTML=section('视频分 P','<button data-a="cancel">收起 '+icon('x')+'</button>')+listing(results,'row')+
   (busy?'<div class="empty">正在查找视频…</div>':(results.length?'':'<div class="empty">没有找到相关视频<br>可粘贴 BV 号或视频链接</div>'))+
   (!busy&&more?'<button class="chip center" data-a="load">加载下一页</button>':'')+
   '<button class="center chip" data-a="bsearch">在 B 站查找 '+icon('link')+'</button>'
  return
 }
 if(kind==='artists'){
  const list=artistsFound
  h=section('歌手搜索','<button data-a="cancel">收起 '+icon('x')+'</button>')+'<p class="sourceline">'+(catalog==='kugou'?'目录：酷狗音乐元数据（无结果时回退网易云）':'目录：网易云音乐元数据（备用）')+' · 点歌手查看作品</p>'
  if(list.length){
   h+='<p class="countline artisthint">找到 '+total+' 位歌手，点一位查看作品</p><div class="artistgrid">'+artistCards(list)+'</div>'
  } else h+='<div class="empty">'+(busy?'正在查找歌手…':(errText?esc(errText):'暂未找到这位歌手<br>可以换一种写法，或切换到「歌名 / 歌曲」搜索作品'))+'</div>'
  v.innerHTML=h;return
 }
 if(kind==='all'){
  h=section('综合搜索','<button data-a="cancel">收起 '+icon('x')+'</button>')+'<p class="sourceline">同一个关键词，同时查找歌手与歌曲 · 点歌手看全部作品，点歌曲从 B 站匹配音源</p>'
  if(busy&&!results.length&&!artistsFound.length){v.innerHTML=h+'<div class="empty">正在同时查找歌手与歌曲…</div>';return}
  if(artistsFound.length){
   h+='<div class="section"><strong>相关歌手</strong><small>'+(artistTotal>artistsFound.length?'共 '+artistTotal+' 位':'点歌手查看全部作品')+'</small></div>'
   h+='<div class="artistgrid artiststrip">'+artistCards(artistsFound)+'</div>'
   if(artistTotal>artistsFound.length)h+='<button class="chip center artistmore" data-a="allartists">查看全部 '+artistTotal+' 位歌手 '+icon('arrow')+'</button>'
  }else if(artistErr&&!busy)h+='<p class="quiet">歌手信息暂时未取到，下面仍可浏览相关歌曲。</p>'
  const counts={};results.forEach(t=>{const k=t.version||'original';counts[k]=(counts[k]||0)+1})
  h+='<div class="section"><strong>相关歌曲</strong>'+(total?'<small>共 '+total+' 首</small>':'')+'</div>'
  if(results.length){
   h+='<div class="tabs vfilter">'+['all',...Object.keys(VLAB).filter(k=>counts[k])].map(k=>'<button data-a="filter" data-v="'+k+'" class="'+(filter===k?'on':'')+'">'+(k==='all'?'全部':VLAB[k])+' '+(k==='all'?results.length:counts[k])+'</button>').join('')+'</div>'
  }
  shown=filter==='all'?results:results.filter(t=>(t.version||'original')===filter)
  rows=shown
  if(shown.length>1)h+='<div class="listtools"><span>点歌只播这一首，不连带添加相邻歌曲</span><button class="chip" data-a="all">'+icon('play')+'播放全部 '+shown.length+' 首</button></div>'
  h+=listing(shown,'row')
  if(!shown.length){
   if(busy)h+='<div class="empty">正在翻找曲库…</div>'
   else if(songErr)h+='<div class="empty">歌曲目录暂时不可用<br>'+esc(songErr)+'</div>'
   else if(filter!=='all')h+='<div class="empty">这一页没有「'+VLAB[filter]+'」版本，可加载更多看看</div>'
   else if(artistsFound.length)h+='<p class="quiet">没有找到相关歌曲。可以点上面的歌手查看全部作品，或换个关键词。</p>'
   else h+='<div class="empty">暂未找到相关歌手或歌曲<br>可以换一种写法，或切换到「歌手」「歌曲」单独查找</div>'
  }else h+='<p class="countline">已显示 '+shown.length+' / '+(total||results.length)+' 首'+(more?' · 还有更多':'')+'</p>'
  if(more)h+='<button class="chip center" data-a="load" '+(busy?'disabled':'')+'>'+(busy?'正在加载…':'加载更多歌曲')+'</button>'
  v.innerHTML=h;return
 }
 if(kind==='artist'&&artist){
  h='<button class="backline" data-a="backartists">'+icon('prev')+'返回歌手列表</button>'+'<div class="artisthead"><div class="artistav">'+(artist.pic?'<img alt="" referrerpolicy="no-referrer" src="'+esc(artist.pic)+'">':'')+icon('mine')+'</div><div class="flex"><small>歌手 · '+(catalog==='kugou'?'酷狗音乐目录':'网易云目录')+'</small><h2>'+esc(artist.name)+'</h2><span>已加载 '+results.length+' 首'+(more?' · 还有更多':'')+'</span></div></div>'
  h+='<form id="within">'+icon('search')+'<input id="term" type="search" maxlength="60" placeholder="在 '+esc(artist.name)+' 的作品里找歌" autocomplete="off"><button class="chip">找歌</button></form>'
 } else {
  h=section('歌曲搜索','<button data-a="cancel">收起 '+icon('x')+'</button>')+'<p class="sourceline">'+(catalog==='kugou'?'目录：酷狗音乐元数据（无结果时回退网易云）':'目录：网易云音乐元数据（备用）')+' · 只搜歌曲，不会把歌名当成歌手 · 播放时从 B 站匹配音源</p>'
 }
 const counts={};results.forEach(t=>{const k=t.version||'original';counts[k]=(counts[k]||0)+1})
 if(results.length){
  h+='<div class="tabs vfilter">'+['all',...Object.keys(VLAB).filter(k=>counts[k])].map(k=>'<button data-a="filter" data-v="'+k+'" class="'+(filter===k?'on':'')+'">'+(k==='all'?'全部':VLAB[k])+' '+(k==='all'?results.length:counts[k])+'</button>').join('')+'</div>'
 }
 shown=filter==='all'?results:results.filter(t=>(t.version||'original')===filter)
 rows=shown
 if(shown.length>1)h+='<div class="listtools"><span>点歌只播这一首，不连带添加相邻歌曲</span><button class="chip" data-a="all">'+icon('play')+'播放全部 '+shown.length+' 首</button></div>'
 h+=listing(shown,'row')
 if(!shown.length)h+='<div class="empty">'+(busy?'正在翻找曲库…':(errText?esc(errText):(filter!=='all'?'这一页没有「'+VLAB[filter]+'」版本，可加载更多看看':'暂未找到这首歌<br>试试「歌手 歌名」，或确认歌手名写法')))+'</div>'
 else h+='<p class="countline">已显示 '+shown.length+' / '+(total||results.length)+' 首'+(more?' · 还有更多':'')+'</p>'
 if(more)h+='<button class="chip center" data-a="load" '+(busy?'disabled':'')+'>'+(busy?'正在加载…':'加载更多')+'</button>'
 v.innerHTML=h
  if(kind==='artist'&&artist&&$('within'))$('within').onsubmit=e=>{e.preventDefault();let w=$('term').value.trim();if(!w)return;search(artist.name+' '+w)}
}
function artistCards(list){
 return list.map((a,i)=>'<button class="artistcard" data-a="artist" data-n="'+i+'"><div class="artistav">'+(a.pic?'<img alt="" referrerpolicy="no-referrer" loading="lazy" src="'+esc(a.pic)+'">':'')+icon('mine')+'</div><b class="ellipsis">'+esc(a.name)+'</b><small>'+(a.count?'相关歌曲 '+a.count+' 首':'查看歌手作品')+'</small>'+icon('arrow')+'</button>').join('')
}
function playlists(){return get('playlists',[])}
function savePls(p){store('playlists',p)}
function renderPlaylists(){
 rows=[];const v=$('view'),list=playlists()
 v.innerHTML=section('我的歌单','<button data-a="newpl" data-add="0">'+icon('plus')+'新建歌单</button>')+
  (list.length?list.map(p=>{
   const art=p.songs.find(s=>s.pic)||p.songs[0]||{}
   return '<button class="plcard" data-a="openpl" data-id="'+esc(p.id)+'">'+thumb(art)+'<div class="flex"><b class="ellipsis">'+esc(p.name)+'</b><small>'+p.songs.length+' 首 · 保存在本机</small></div>'+icon('arrow')+'</button>'
  }).join(''):'<div class="empty">还没有歌单<br>把喜欢的声音按心情收在一起<button class="chip center" data-a="newpl" data-add="0">'+icon('plus')+'新建第一个歌单</button></div>')
}
function renderPlaylist(){
 const v=$('view'),pl=playlists().find(p=>p.id===openPl)
 if(!pl){openPl='';return renderPlaylists()}
 rows=pl.songs
 v.innerHTML='<button class="backline" data-a="closepl">'+icon('prev')+'全部歌单</button>'+
  '<div class="plhead">'+thumb(pl.songs.find(s=>s.pic)||pl.songs[0]||{},true)+'<div class="flex"><small>歌单 · '+pl.songs.length+' 首</small><h2 class="ellipsis">'+esc(pl.name)+'</h2><div class="placts">'+(pl.songs.length?'<button class="chip on" data-a="all">'+icon('play')+'播放</button>':'')+'<button class="chip" data-a="plrename">重命名</button><button class="chip" data-a="pldel">删除</button></div></div></div>'+
  (pl.songs.length?listing(pl.songs,'row','pl'):'<div class="empty">这个歌单还是空的<br>在任意歌曲的「···」里选择「加入歌单」</div>')
}
function renderMine(){
 const v=$('view');let list
 if(lib===0)list=get('likes');else if(lib===1)list=get('recent');else{try{list=JSON.parse(Native.queue())}catch{list=[]}}
 rows=list
 v.innerHTML=section('我的音乐',list.length?playAll():'')+tabBar(['我喜欢 · '+get('likes').length,'最近播放','上次队列'],lib,'lib')+
  (list.length?listing(list,lib===1?'history':'row'):'<div class="empty">'+['点歌曲右侧的 ···，把喜欢的歌收藏到这里','听过的歌曲会出现在这里','播放歌曲后会保留上次队列'][lib]+'</div>')+
  (lib===1&&list.length?'<button class="chip center" data-a="clear">清空最近播放</button>':'')
}

/* ---------- navigation & search ---------- */
function home(n){token++;query='';kind='songs';catalog='kugou';artist=null;artistOrigin='artists';results=[];shown=[];busy=false;errText='';songErr='';artistErr='';artistTotal=0;filter='all';openPl='';artistsFound=[];artistPicked=false;$('q').value='';tab=n;render();$('main').scrollTop=0}
async function fetchPage(append){
 if(kind==='direct'){if(!append)page=1;else page++;return {direct:await request('search',{q:query,page})}}
 if(kind==='artists')return request('catalog',{q:query,offset:0,catalog:'kugou',mode:'artist'})
 if(kind==='artist'&&artist)return request('catalog',{q:artist.name,artist:artist.id,offset:append?next:0,catalog})
 return request('catalog',{q:query,offset:append?next:0,catalog,mode:kind==='all'?'all':'songs'})
}
async function search(q,append=false){
 q=(q||'').trim();if(!q){home(tab);return}
 if(!append){
  query=q;kind=isLink(q)?'direct':scope==='artist'?'artists':scope==='all'?'all':'songs';artist=null;artistPicked=false;artistsFound=[];results=[];shown=[];total=0;next=0;more=false;page=1;filter='all';errText='';songErr='';artistErr='';artistTotal=0;openPl='';busy=true
  $('q').value=q;$('q').blur();$('main').scrollTop=0;render()
 }
 const id=token=append?token:token+1;busy=true;if(append)render()
 try{
  const d=await fetchPage(append)
  if(id!==token)return
  if(d.direct){
   const arr=d.direct||[]
   if(append){const seen=new Set(results.map(key));const add=arr.filter(t=>!seen.has(key(t)));results.push(...add);more=add.length>0;if(!add.length)toast('没有更多结果')}
   else results=arr
  }else{
   const songs=d.songs||[]
   if(!append&&d.kind==='artists'){kind='artists';artistsFound=d.artists||[];total=artistsFound.length;more=false;catalog=d.catalog==='netease'?'netease':'kugou'}
   else if(d.kind==='all'){
    if(!append){
     kind='all';artist=null;artistsFound=d.artists||[];artistTotal=d.artistTotal||artistsFound.length;artistErr=d.artistError||'';songErr=d.songError||''
     catalog=d.songsCatalog||d.catalog||'kugou';results=songs;total=d.songTotal||d.total||songs.length
    }else{const seen=new Set(results.map(key));results.push(...songs.filter(t=>!seen.has(key(t))));if(d.songError)songErr=d.songError}
    next=d.next||results.length;more=!!d.more
   }
   else{
    if(!append){kind=d.kind==='artist'?'artist':'songs';artist=d.kind==='artist'?d.artist:null;catalog=d.catalog==='netease'?'netease':'kugou';results=songs}
    else{const seen=new Set(results.map(key));results.push(...songs.filter(t=>!seen.has(key(t))))}
    total=d.total||0;next=d.next||results.length;more=!!d.more
   }
  }
 }catch(e){if(id!==token)return;if(append)toast(e);else if(kind==='all'){songErr=String(e||'搜索失败');artistErr=songErr}else errText=String(e||'搜索失败')}
 if(id!==token)return
 busy=false;render()
}
$('find').onsubmit=e=>{e.preventDefault();search($('q').value)}
$('q').onsearch=()=>{if(!$('q').value)home(tab)}
async function openArtist(n){
 const a=artistsFound[n];if(!a)return
  const id=token=token+1;artistOrigin=kind==='all'?'all':'artists';artist=a;artistPicked=true;catalog=a.catalog==='netease'?'netease':'kugou';kind='artist';results=[];shown=[];total=0;next=0;more=false;filter='all';errText='';busy=true;render();$('main').scrollTop=0
  try{const d=await fetchPage(false);if(id!==token)return;artist=d.artist||a;catalog=d.catalog==='netease'?'netease':'kugou';results=d.songs||[];total=d.total||results.length;next=d.next||results.length;more=!!d.more}catch(e){if(id!==token)return;errText=String(e||'歌手作品暂时不可用')}
 if(id!==token)return;busy=false;render()
}
function receive(q){closeSheet();$('full').hidden=true;search(q)}
function showSheet(id,name,html){
 panel=id;$('sheetname').textContent=name;$('sheet').innerHTML=html;$('dim').hidden=false;$('sheet').scrollTop=0
}
function closeSheet(){panel='';$('dim').hidden=true}

/* ---------- like / playlists / queue sheets ---------- */
function menu(t,ctx){
 menuTrack=t;menuCtx=ctx||null
 let h='<div class="menutrack"><b>'+esc(title(t))+'</b><small>'+esc(sub(t))+'</small></div>'
 h+=opt('fav','heart',liked(t)?'取消喜欢':'加入我喜欢')
 if(track&&key(t)!==key(track))h+=opt('insert','next','下一首播放')
 if(track&&key(t)!==key(track))h+=opt('appendq','list','只加这首到队列末尾')
 h+=opt('addpl','plus','加入歌单')
 if(menuCtx&&menuCtx.pl)h+=opt('rmpl','x','从歌单移除','data-n="'+menuCtx.n+'"')
  if(track&&key(t)===key(track))h+=opt('source','radio','更换音源 · 查看码率与候选')
  h+=opt('external','link',t.bv?'在 B 站打开原视频':'在 B 站找这首歌')
 if(t.bv)h+=opt('parts','list','查看分 P / 选集')
 if(track&&key(t)===key(track))h+=opt('match','pen','更换或粘贴歌词')+opt('stop','stop','停止播放并关闭通知')
 showSheet('menu','歌曲选项',h)
}
function changeLike(t){
 let list=get('likes'),v=liked(t);store('likes',v?list.filter(x=>key(x)!==key(t)):[t,...list])
 toast(v?'已取消喜欢':'已加入我喜欢');if(track)drawLike();if(tab===2&&!query&&!panel)render()
}
function drawLike(){$('heart').innerHTML=heart(track);$('heart').classList.toggle('liked',liked(track))}
function queueSheet(){
 try{chapter=JSON.parse(Native.queue())}catch{chapter=[]}
 showSheet('queue','播放队列 · '+chapter.length,chapter.map((s,i)=>'<div class="row '+(key(track)===key(s)?'current':'')+'">'+'<button class="qjump" data-a="jump" data-n="'+i+'">'+thumb(s)+'<div class="flex"><b class="ellipsis">'+esc(title(s))+'</b><small class="ellipsis">'+esc(author(s))+' · '+time(s.sec)+'</small></div></button><button class="icon" data-a="qmenu" data-n="'+i+'" aria-label="队列选项">'+icon('more')+'</button></div>').join('')+'<p class="sheetnote">点歌名立即切换。点「···」可下一首播放、上移、下移或移出队列。</p>')
 $('sheet').querySelector('.current')?.scrollIntoView({block:'center'})
}
function queueMenu(i){
 const t=chapter[i];if(!t)return
 menuTrack=t
 let h='<div class="menutrack"><b>'+esc(title(t))+'</b><small>'+esc(sub(t))+'</small></div>'
 h+=opt('qact','next','下一首播放','data-n="'+i+'" data-x="pin"')
 h+=opt('qact','arrow','上移一位','data-n="'+i+'" data-x="up"')
 h+=opt('qact','down','下移一位','data-n="'+i+'" data-x="down"')
 h+=opt('qact','x','从队列移除','data-n="'+i+'" data-x="remove"')
 h+=opt('addpl','plus','加入歌单')
 h+=opt('backq','list','返回队列')
 showSheet('qmenu','队列选项',h)
}
function newPlaylistSheet(add){
 showSheet('newpl','新建歌单','<form id="plform">'+icon('note')+'<input id="plname" maxlength="24" placeholder="给歌单起个名字" autocomplete="off"><button class="chip">创建</button></form><p class="sheetnote">'+(add&&menuTrack?'创建后会把「'+esc(title(menuTrack))+'」放进去。':'歌单保存在这台手机上。')+'</p>')
 $('plname').focus()
 $('plform').onsubmit=e=>{
  e.preventDefault();const name=$('plname').value.trim()
  if(!name){toast('请输入歌单名称');return}
  const list=playlists();if(list.some(p=>p.name===name)){toast('已有同名歌单');return}
  const pl={id:Date.now().toString(36)+Math.random().toString(36).slice(2,6),name,songs:[],at:Date.now()}
  if(add&&menuTrack)pl.songs.push(menuTrack)
  list.unshift(pl);savePls(list);closeSheet()
  if(add&&menuTrack){toast('已加入「'+name+'」');menuTrack=null}
  else if(tab===1&&!query)render()
 }
}

/* ---------- player ---------- */
function start(list,i){
 if(!list[i])return
 closeSheet();pending=true;state=null;track=null;lyricsOn=false;matched=null;looking=false;candidates=[];lines=[];term='';lyricToken++;setPage(false);showLyrics(null);$('full').hidden=false
 sourceData=null;sourceLoading=false;sourceError='';sourceToken++;sourcePending=false;drawSource(null)
 $('name').textContent=title(list[i]);$('by').textContent=author(list[i]);$('cover').innerHTML=thumb(list[i],true);$('hint').textContent='正在连接 B 站…'
 $('toggle').innerHTML=icon('pause');$('mini').hidden=true;$('provider').textContent='匹配歌词';$('duration').textContent=time(list[i].sec)
 Native.start(JSON.stringify(list),i)
 setTimeout(()=>{if(pending){pending=false;$('hint').textContent='启动失败，请返回重试'}},7000)
}
function addOne(t){
 if(!t)return
 if(!state||!track){start([t],0);return}
 if(key(t)===key(track)){toast('这首歌正在播放');return}
 Native.edit('insert',0,JSON.stringify(t),state.revision)
}
function command(a,n=0){Native.cmd(a,Math.round(n))}
function queueOne(t){
 if(!t)return
 if(!state||!track){start([t],0);return}
 if(key(t)===key(track)){toast('这首歌正在播放');return}
 Native.edit('append',0,JSON.stringify(t),state.revision)
}
function setPage(show){
 lyricsOn=show;$('words').hidden=!show;$('cover').hidden=show
 document.querySelectorAll('.switch button').forEach((b,i)=>b.classList.toggle('on',show===!!i))
 if(show){active=-2;scrollUntil=0;sync()}
}
function update(s){
 if(!s||!s.track){if(pending)return;if(track){track=state=null;$('full').hidden=$('mini').hidden=true;closeSheet();lyricToken++;matched=null;lines=[]}return}
 pending=false
 const t=s.track,changed=!track||key(track)!==key(t)||track.title!==t.title
 let old=state;state=s;track=t
 const switched=!!old&&!!old.track&&(old.track.bv!==t.bv||old.track.p!==t.p)
 if(changed){
  if(panel==='match'||panel==='paste'||panel==='source')closeSheet()
  lyricToken++;matched=null;looking=false;candidates=[];term='';showLyrics(null)
  $('name').textContent=title(t);$('by').textContent=author(t);$('cover').innerHTML=thumb(t,true);drawLike()
  $('mini').hidden=false;$('mini').innerHTML=thumb(t)+'<div class="flex" data-a="expand"><b class="ellipsis">'+esc(title(t))+'</b><small class="ellipsis" id="miniby"></small></div><button class="go icon" data-a="toggle" id="minitoggle" aria-label="播放或暂停"></button><button class="icon" data-a="queue" aria-label="播放队列">'+icon('list')+'</button>'
  if(panel==='queue')queueSheet()
  if(!query&&tab!==1)render()
 }
 if(s.playing&&(changed||!old?.playing)){
  store('recent',[t,...get('recent').filter(x=>key(x)!==key(t))].slice(0,120));drawRecent()
  if(changed||!matched&&!looking)beginMatch(t)
 }
 if(panel==='queue'&&old&&old.revision!==s.revision)queueSheet()
 if(changed||switched||s.want!==old?.want||s.loading!==old?.loading||s.error!==old?.error||s.mode!==old?.mode||s.rate!==old?.rate){
   $('toggle').innerHTML=$('minitoggle').innerHTML=icon(s.want?'pause':'play')
   $('miniby').textContent=s.error||(s.loading?'正在连接…':author(t))
   $('mode').innerHTML=icon(MODEICON[s.mode]||'loop')
   $('by').textContent=author(t)+(s.rate?' · AAC '+s.rate+' kbps':'')
 }
 if(changed||switched||s.rate!==old?.rate||s.loading!==old?.loading||s.chosen!==old?.chosen)drawSource(s)
 if(sourcePending&&!s.loading&&key(t)===sourceSongKey&&((t.bv||'')+'#'+(t.p||1))!==sourceFrom){
  sourcePending=false
  if(s.error)toast(s.error);else if(s.rate)toast('已切换音源 · AAC '+s.rate+' kbps')
 }
 if(!seekDrag){
  $('seek').max=s.dur||100;$('seek').value=Math.min(s.pos||0,s.dur||100);progress()
 }
 $('duration').textContent=time(s.dur/1000||t.sec);sync()
}
function progress(){
 $('seek').style.setProperty('--percent',100*$('seek').value/$('seek').max+'%')
 $('pos').textContent=time($('seek').value/1000)
}
$('seek').oninput=()=>{seekDrag=true;progress()}
$('seek').onchange=()=>{command('seek',+$('seek').value);seekDrag=false;scrollUntil=0;active=-2}
$('seek').onpointercancel=()=>seekDrag=false

/* ---------- audio sources ---------- */
let sourceData=null,sourceLoading=false,sourceError='',sourceQuery='',sourceToken=0,sourcePending=false,sourceFrom='',sourceSongKey=''
function drawSource(s){
 const b=$('source');if(!b)return
 if(!s){b.innerHTML=icon('radio')+'<span>音源</span>';b.classList.remove('on');b.title='查看可选音源';return}
 const label=s.loading&&!s.rate?'匹配中':(s.rate?'AAC '+s.rate+'k':'音源')
 b.innerHTML=icon('radio')+'<span>'+label+'</span>'
 b.classList.toggle('on',!!s.chosen)
 b.title='查看可选音源与码率'
}
function sourceQueryFor(t){
 if(t.base)return (t.base+' '+((t.artist||'').split(' / ')[0]||'')).trim()
 return guess(t)
}
function sourceSheet(){
 if(!track)return
 sourceData=null;sourceLoading=true;sourceError='';sourceQuery=sourceQueryFor(track)
 showSheet('source','选择音源','<form id="srcform">'+icon('search')+'<input id="srcq" type="search" maxlength="400" placeholder="歌名 歌手，或 BV 号" value="'+esc(sourceQuery)+'"><button class="icon" aria-label="查找音源">'+icon('arrow')+'</button></form>'+
  '<p class="sheetnote">音频只来自 B 站公开投稿。下方是能取到音轨的候选与平台实际提供的 AAC 码率；投稿标题里的「无损」「Hi-Res」只是上传者文案，并非真无损。不同投稿的剪辑、版本和音质可能不同，请按标题、投稿者与时长选用。</p><div id="srclist"></div>')
 $('srcform').onsubmit=e=>{e.preventDefault();const q=$('srcq').value.trim();if(!q){toast('请输入歌名和歌手');return}$('srcq').blur();sourceQuery=q;sourceData=null;sourceLoading=true;sourceError='';drawSourceSheet();loadSources(true,q)}
 drawSourceSheet();loadSources(false)
}
function drawSourceSheet(){
 const box=$('srclist');if(!box)return
 if(sourceLoading){box.innerHTML='<div class="empty">正在比对 B 站公开投稿…<br><small>逐个确认是否有可用音轨</small></div>';return}
 if(sourceError){box.innerHTML='<div class="empty">'+esc(sourceError)+'<button class="chip center" data-a="srcagain">重试</button></div>';return}
 const list=(sourceData&&sourceData.candidates)||[]
 const cur=sourceData?(sourceData.current+'#'+sourceData.currentP):''
 const def=sourceData&&sourceData.defaultBv?(sourceData.defaultBv+'#'+sourceData.defaultP):''
 const ref=sourceData&&sourceData.reference
 let h=''
 if(sourceData&&sourceData.query)h+='<p class="sourceline">检索词：'+esc(sourceData.query)+' · 找到 '+list.length+' 个可用音源</p>'
 if(ref){
  if(ref.error)h+='<div class="refbox err">'+icon('info')+'<div class="flex"><b>无法使用 '+esc(ref.bv)+'</b><small>'+esc(ref.error)+'</small></div></div>'
  else if(ref.bv===sourceData.current&&ref.p===sourceData.currentP)h+='<div class="refbox">'+icon('check')+'<div class="flex"><b>已定位 '+esc(ref.bv)+'</b><small>正在使用这个投稿</small></div></div>'
  else h+='<div class="refbox">'+icon('radio')+'<div class="flex"><b>已定位 '+esc(ref.bv)+'</b><small>'+esc(ref.title||'')+' · '+esc(ref.author||'')+' · '+time(ref.sec)+'</small></div></div>'
 }
 if(!list.length){box.innerHTML=h+'<div class="empty">没有找到可用的公开音源<br>试试换一个检索词，或只保留歌名与歌手</div>';return}
 list.forEach((c,i)=>{
  const isCur=(c.bv+'#'+c.p)===cur
  const isDef=def&&(c.bv+'#'+c.p)===def&&def!==cur
  h+='<button class="option srcrow'+(isCur?' iscur':'')+'" data-a="usesrc" data-n="'+i+'">'
  h+='<span class="ratepill">'+icon('radio')+'<b>'+(c.rate||'?')+'</b><small>kbps</small></span>'
  h+='<span class="flex"><b class="srctitle">'+(c.reference?'<em class="refbadge">指定 BV</em> ':'')+esc(c.title)+'</b><small class="ellipsis">'+(c.reference?esc(c.bv)+' · ':'')+esc(c.author||'未知投稿者')+' · '+time(c.sec)+(isCur?' · 正在使用':isDef?' · 自动首选':'')+'</small></span>'
  h+=isCur?'<span class="usetag on">'+icon('check')+'</span>':'<span class="usetag">使用</span>'
  h+='</button>'
 })
 if(sourceData.chosen)h+='<button class="chip center" data-a="restoresrc">'+icon('loop')+'恢复自动匹配的音源</button>'
 box.innerHTML=h
}
async function loadSources(refresh,q){
 const t=track;if(!t)return
 const id=++sourceToken;sourceLoading=true;sourceError=''
 if(refresh&&q!==undefined)sourceQuery=(q||'').trim()
 if(panel==='source')drawSourceSheet()
 try{
  const payload={track:t,refresh:!!refresh}
  if(sourceQuery)payload.q=sourceQuery
  const r=await request('sources',payload)
  if(id!==sourceToken)return
  sourceData=r;sourceLoading=false
  if(panel==='source')drawSourceSheet()
 }catch(e){if(id!==sourceToken)return;sourceLoading=false;sourceError=String(e||'查询失败');if(panel==='source')drawSourceSheet()}
}

/* ---------- lyrics ---------- */
let lyricToken=0,candidates=[],lines=[],active=-2,scrollUntil=0,offset=0,matched=null,looking=false,term=''
const folded=s=>String(s).toLowerCase().replace(/[\s\p{P}\p{S}]/gu,'')
function guess(t){
 if(t.artist)return t.title+' '+t.artist
 if(t.keywords&&t.keywords.trim().split(/\s+/).length>=2&&t.keywords.split(/\s+/).every(w=>folded(t.title).includes(folded(w))))return t.keywords
 let s=t.title.replace(/【.*?】|\[.*?\]|（.*?）|\(.*?\)|official music video|官方|无损音质|超清|完整版|中英字幕|歌词版|高清|MV|4K|1080P/gi,' ').replace(/\s+/g,' ').trim()
 let m=s.match(/[《「『](.+?)[》」』]/),dash=s.split(/\s*[-–—｜|]\s*/).filter(a=>a.trim())
 if(m){
  let a=s.slice(0,m.index).replace(/[-—｜|]/g,'').trim(),b=s.slice(m.index+m[0].length).replace(/^[-–—｜|\s]+/,'').split(/[-–—｜|，]/)[0].trim()
  let artist=a&&a.length<=14?a:b.length<=13?b:''
  return (m[1]+' '+artist).trim()
 }
 return (dash.length===2?dash.reverse().join(' '):s||t.title).slice(0,48)
}
function defaultQuery(t){
 if(t.base)return (t.base+' '+((t.artist||'').split(' / ')[0]||'')).trim()
 return guess(t)
}
function parseLrc(text){
 let timed=[],plain=[],add=Number(text.match(/\[offset:\s*(-?\d+)\]/i)?.[1]||0)
 for(let s of String(text).trim().split(/\r?\n/).slice(0,3000)){
  let timestamps=[...s.matchAll(/\[(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?\]/g)]
  let line=s.replace(/\[\d{1,3}:\d{1,2}(?:[.:]\d{1,3})?\]|<\d+:\d+\.?\d*>|\[(?:ar|al|ti|by|offset|re|ve|length|id|kuwo|tool):.*?\]/gi,'').trim()
  if(!line)continue
  plain.push({text:line,at:-1})
  for(let [,m,sec,ms] of timestamps)timed.push({text:line,at:Math.max(0,60000*Number(m)+1000*Number(sec)+Number((ms||'').padEnd(3,'0'))-add)})
 }
 return timed.length?timed.sort((a,b)=>a.at-b.at):plain
}
function showLyrics(item){
 matched=item;lines=item?parseLrc(item.text):[];active=-2;scrollUntil=0
 offset=track?get('delay:'+key(track),0):0;showOffset()
 $('lines').className=lines[0]?.at>=0?'sync':''
 $('lines').innerHTML=lines.length?lines.map((l,i)=>'<button data-a="line" data-n="'+i+'">'+esc(l.text)+'</button>').join(''):'<div class="empty">'+(looking?'正在匹配歌词…':'暂未匹配到歌词')+'<button class="chip center" data-a="match">搜索或粘贴歌词</button></div>'
 $('lines').scrollTop=0
 $('provider').textContent=(item?item.src+' · 换词':looking?'正在匹配…':'匹配歌词')
 sync()
}
function showOffset(){$('offset').textContent=(offset>0?'+':'')+(offset/1000).toFixed(1)+'s · 归零'}
function sync(){
 if(!state)return
 let ms=state.pos-offset,n=-1
 if(lines.length&&lines[0].at>=0)for(let i=0;i<lines.length&&lines[i].at<=ms;i++)n=i
 $('hint').textContent=state.error||(state.loading?'正在连接音轨'+(state.attempt>1?' · 备用线路 '+(state.attempt-1):'')+'…':lyricsOn?(matched?matched.title+' · '+matched.src:'点击下方按钮更换歌词'):(lines[n]?.text||(looking?'正在匹配歌词…':(lines.length?'点击查看歌词':'点击匹配歌词'))))
 if(!lyricsOn||n===active||Date.now()<scrollUntil||$('full').hidden)return
 let box=$('lines');box.querySelector('.active')?.classList.remove('active');active=n
 if(n>=0){let el=box.children[n];el.classList.add('active');box.scrollTo({top:el.offsetTop-box.offsetTop-box.clientHeight/2+el.offsetHeight/2,behavior:'smooth'})}
}
$('lines').ontouchstart=()=>{scrollUntil=Date.now()+3500;active=-2}
function saveMatch(item){
 const list=get('chosen',{});list[key(track)]=item
 const keys=Object.keys(list);while(keys.length>80)delete list[keys.shift()]
 store('chosen',list);showLyrics(item)
}
async function beginMatch(t,override=''){
 let id=++lyricToken;term=override||defaultQuery(t);candidates=[]
 let saved=get('chosen',{})[key(t)]
 if(saved&&!override){looking=false;showLyrics(saved);return}
 looking=true;if(!override&&!matched)showLyrics(null);else refreshOptions()
 try{
  let res
  if(override)res=await request('lyricManual',{q:override,sec:t.sec||0})
  else if(t.base)res=await request('lyricMatch',{track:{title:t.title,base:t.base||'',artist:t.artist||'',album:t.album||'',sec:t.sec||0,version:t.version||'original',originName:t.originName||'',originArtist:t.originArtist||''}})
  else res=await request('lyricManual',{q:term,sec:t.sec||0})

  if(id!==lyricToken)return
  candidates=res.candidates||[];looking=false;refreshOptions()
  if(!override&&res.best){saveMatch(res.best);return}
  if(!override&&!t.base&&candidates.length){
   for(let i=0;i<Math.min(2,candidates.length);i++)try{
    let text=await request('text',candidates[i]);if(id!==lyricToken)return
    if(parseLrc(text).length){saveMatch({...candidates[i],text});refreshOptions();return}
   }catch(ignored){}
   if(id!==lyricToken)return
  }
  if(!matched)showLyrics(null)
 }catch(e){if(id!==lyricToken)return;looking=false;toast(e);if(!matched)showLyrics(null);refreshOptions()}
}
function refreshOptions(){
 if(panel!=='match')return
 $('options').innerHTML=looking?'<div class="empty">正在查询网易云、酷狗与 LRCLIB…</div>':candidates.length?candidates.map((v,i)=>'<button class="option" data-a="choose" data-n="'+i+'"><span class="badge">'+esc(v.src)+'</span><div class="flex"><b class="ellipsis" style="display:block">'+esc(v.title)+'</b><small class="ellipsis">'+esc(v.artist)+' · '+time(v.sec)+(v.score!==undefined?' · 匹配 '+v.score+' 分':'')+(v.plain?' · 纯文本':'')+'</small></div></button>').join(''):'<p class="sheetnote">没有找到候选歌词。可以只输入歌名和歌手，或粘贴 LRC / 纯文本。</p>'
}
function matchSheet(){
 if(!track)return
 showSheet('match','匹配歌词','<form id="lyricform">'+icon('search')+'<input type="search" id="lyricq" placeholder="歌名 歌手" maxlength="100" value="'+esc(term||defaultQuery(track))+'"><button class="icon">'+icon('arrow')+'</button></form><div class="tabs"><button data-a="paste">粘贴歌词</button><button data-a="auto">恢复自动匹配</button></div><p class="sheetnote">自动匹配会按歌名、歌手、时长与版本核对；结果不准时可手动搜索更合适的版本。</p><div id="options"></div>')
 refreshOptions()
 $('lyricform').onsubmit=e=>{e.preventDefault();let q=$('lyricq').value.trim();if(q){$('lyricq').blur();beginMatch(track,q)}}
 if(!looking&&!candidates.length)beginMatch(track,term||defaultQuery(track))
}
async function choose(i){
 let v=candidates[i],id=++lyricToken
 toast('正在获取歌词…')
 try{
  let text=await request('text',v)
  if(id!==lyricToken)return
  if(!parseLrc(text).length)throw Error()
  saveMatch({...v,text});closeSheet();setPage(true);toast('已记住该版本')
 }catch{toast('该版本暂无可用歌词，请换一个')}
}
function back(){
 if(panel){closeSheet();return true}
 if(!$('full').hidden){$('full').hidden=true;return true}
 if(query){home(tab);return true}
 if(openPl){openPl='';render();return true}
 if(tab){home(0);return true}
 return false
}
$('dim').addEventListener('click',e=>{if(e.target===$('dim'))closeSheet()})
$('mini').addEventListener('click',e=>{if(!e.target.closest('button')){$('full').hidden=false;setPage(lyricsOn)}})

/* ---------- actions ---------- */
document.addEventListener('click',async e=>{
 const el=e.target.closest('[data-a]');if(!el)return
 const a=el.dataset.a,n=Number(el.dataset.n||0)
 switch(a){
 case 'tab':home(n);break
 case 'cancel':home(tab);break
 case 'recent':lib=1;home(2);break
 case 'lib':lib=n;render();break
 case 'clear':store('recent',[]);render();break
 case 'mood':search(el.dataset.q);break
  case 'scope':{
   const v=['all','songs','artist'].includes(el.dataset.v)?el.dataset.v:'all';if(scope===v)break;scope=v;render()
   if(query&&kind!=='direct')search(query)
   break}
 case 'load':if(!busy&&more)search(query,true);break
 case 'filter':filter=el.dataset.v||'all';render();break
 case 'featuredall':start(featured,0);break
 case 'featured':start(featured,n);break
 case 'all':start(rows,0);break
 case 'row':if(rows[n])start([rows[n]],0);break
 case 'queueone':{
  const type=el.dataset.type||'row'
  const list=type==='history'?get('recent'):type==='featured'?featured:type==='part'?chapter:rows
  queueOne(list[n]);break}
  case 'artist':openArtist(n);break
  case 'backartists':
   if(artistOrigin==='all'&&scope==='all'&&query){
    kind='all';artist=null;artistPicked=false;shown=[];filter='all';errText='';busy=false;render();$('main').scrollTop=0;break
   }
   kind='artists';artist=null;artistPicked=false;results=[];shown=[];busy=false;render();$('main').scrollTop=0;break
  case 'allartists':scope='artist';search(query);break
 case 'history':start(get('recent'),n);break
 case 'bsearch':Native.open('search:'+query);break
 case 'space':Native.open(el.dataset.n);break
 case 'directory':{
  let h='<p class="sheetnote">这些是核对过的唱片公司、音乐人与音乐社区账号，用来补充音源线索。搜歌默认在整个曲库里按歌手与歌名匹配，不限于此名单。</p>'
  groups.forEach(([g,list])=>{h+='<div class="groupname">'+esc(g)+'</div>'+list.map(([name,id])=>'<div class="source"><span class="avatar">'+esc(name[0])+'</span><div class="flex"><b>'+esc(name)+'</b><small>'+id+'</small></div><button class="chip" data-a="space" data-n="'+id+'">主页 '+icon('link')+'</button></div>').join('')})
  showSheet('directory','B 站音源档案',h);break}
 case 'item':{
  const type=el.dataset.type
  if(type==='jump'||type==='queue'){queueMenu(n);break}
  const list=type==='history'?get('recent'):type==='featured'?featured:rows
  menu(list[n],type==='pl'?{pl:openPl,n}:null);break}
 case 'more':if(track)menu(track);break
 case 'external':if(menuTrack)Native.open(menuTrack.bv?menuTrack.bv+'?p='+(menuTrack.p||1):'search:'+title(menuTrack)+' '+artistName(menuTrack));closeSheet();break
 case 'fav':changeLike(menuTrack);closeSheet();break
 case 'insert':if(!state||!menuTrack){toast('先播放一首歌再调整队列');break}Native.edit('insert',0,JSON.stringify(menuTrack),state.revision);closeSheet();break
 case 'appendq':if(!state||!menuTrack){toast('先播放一首歌再调整队列');break}Native.edit('append',0,JSON.stringify(menuTrack),state.revision);closeSheet();break
 case 'parts':{
  let t=menuTrack
  if(!t||!t.bv){toast('先播放这首歌，匹配到音源后再查看分 P');break}
  showSheet('parts','视频选集','<p class="sheetnote">正在查找分 P…</p>')
  try{let p=await request('pages',{q:t.bv});if(panel!=='parts'||t!==menuTrack)return
   p.forEach(x=>{if(x.mid==='0'){x.mid=t.mid;x.author=t.author;x.pic=t.pic}})
   chapter=p;showSheet('parts','视频选集 · '+p.length,p.map((x,i)=>row(x,i,'part')).join(''))
  }catch(err){if(panel==='parts'){closeSheet();toast(err)}}
  break}
 case 'part':start(chapter,n);break
 case 'queue':queueSheet();break
 case 'jump':command('index',n);closeSheet();break
 case 'qmenu':queueMenu(n);break
 case 'backq':queueSheet();break
 case 'qact':{
  if(!state){toast('播放器未运行');break}
  const x=el.dataset.x
  if(x==='pin'&&key(chapter[n])===key(track)){toast('这就是正在播放的歌');break}
  Native.edit(x,n,'',state.revision);queueSheet();break}
 case 'newpl':newPlaylistSheet(el.dataset.add==='1');break
 case 'openpl':openPl=el.dataset.id;render();$('main').scrollTop=0;break
 case 'closepl':openPl='';render();break
 case 'plrename':{
  const pl=playlists().find(p=>p.id===openPl);if(!pl)break
  showSheet('rename','重命名歌单','<form id="renform">'+icon('pen')+'<input id="renname" maxlength="24" value="'+esc(pl.name)+'" autocomplete="off"><button class="chip">保存</button></form>')
  $('renname').focus()
  $('renform').onsubmit=ev=>{ev.preventDefault();const name=$('renname').value.trim();if(!name){toast('请输入歌单名称');return}
   const list=playlists();if(list.some(p=>p.id!==openPl&&p.name===name)){toast('已有同名歌单');return}
   const p=list.find(p=>p.id===openPl);if(p)p.name=name;savePls(list);closeSheet();render();toast('已重命名')}
  break}
 case 'pldel':{
  const pl=playlists().find(p=>p.id===openPl);if(!pl)break
  showSheet('pldel','删除歌单','<div class="menutrack"><b>'+esc(pl.name)+'</b><small>'+pl.songs.length+' 首 · 删除后不可恢复</small></div>'+opt('pldelyes','x','删除这个歌单'))
  break}
 case 'pldelyes':{const id=openPl;savePls(playlists().filter(p=>p.id!==id));openPl='';closeSheet();render();toast('歌单已删除');break}
 case 'rmpl':{
  const list=playlists(),pl=list.find(p=>p.id===openPl);if(!pl)break
  pl.songs.splice(n,1);savePls(list);menuCtx=null;closeSheet();render();toast('已从歌单移除');break}
 case 'addpl':{
  if(!menuTrack)break
  const list=playlists()
  let h='<div class="menutrack"><b>'+esc(title(menuTrack))+'</b><small>'+esc(sub(menuTrack))+'</small></div>'
  h+=list.map((p,i)=>'<button class="option" data-a="addto" data-n="'+i+'">'+icon('note')+'<span class="flex"><b style="display:block">'+esc(p.name)+'</b><small>'+p.songs.length+' 首</small></span></button>').join('')
  h+=opt('newpl','plus','新建歌单','data-add="1"')
  showSheet('addpl','加入歌单',h);break}
 case 'addto':{
  if(!menuTrack)break
  const list=playlists(),p=list[n];if(!p)break
  if(p.songs.some(x=>key(x)===key(menuTrack))){toast('「'+p.name+'」已有这首歌');break}
  p.songs.push(menuTrack);savePls(list);toast('已加入「'+p.name+'」');closeSheet();break}
 case 'stop':case 'toggle':case 'next':case 'prev':command(a);break
 case 'source':sourceSheet();break
 case 'srcagain':sourceData=null;sourceLoading=true;sourceError='';drawSourceSheet();loadSources(true,sourceQuery);break
 case 'usesrc':{
  const c=sourceData&&sourceData.candidates[n];if(!c)break
  if(!state){toast('播放器未运行');break}
  if((c.bv+'#'+c.p)===sourceData.current+'#'+sourceData.currentP){toast('正在使用这个音源');break}
  sourcePending=true;sourceFrom=(track.bv||'')+'#'+(track.p||1);sourceSongKey=key(track)
  closeSheet();Native.source(JSON.stringify(c));break}
 case 'restoresrc':{
  if(!state){toast('播放器未运行');break}
  sourcePending=true;sourceFrom=(track.bv||'')+'#'+(track.p||1);sourceSongKey=key(track)
  closeSheet();Native.source(JSON.stringify({restore:true}));break}
 case 'mode':{
  const m=((state?state.mode:0)+1)%4;command('mode',m);toast(MODES[m]);break}
 case 'down':$('full').hidden=true;break
 case 'like':if(track)changeLike(track);break
 case 'words':setPage(true);break
 case 'art':setPage(false);break
 case 'line':if(lines[n]&&lines[n].at>=0){command('seek',lines[n].at+offset);scrollUntil=0;active=-2}break
 case 'early':case 'late':case 'reset':offset=a==='reset'?0:offset+(a==='early'?-500:500);store('delay:'+key(track),offset);showOffset();sync();break
 case 'match':matchSheet();break
 case 'auto':{let v=get('chosen',{});delete v[key(track)];store('chosen',v);matched=null;candidates=[];term='';closeSheet();beginMatch(track);break}
 case 'choose':choose(n);break
 case 'paste':showSheet('paste','粘贴歌词','<p class="sheetnote">支持 [00:12.34] 格式的 LRC 或纯文本。纯文本不会自动滚动。</p><textarea id="custom" placeholder="在这里粘贴歌词…" maxlength="40000"></textarea><button class="center chip" data-a="save">保存到这首歌</button>');break
 case 'save':{let text=$('custom').value.trim();if(!parseLrc(text).length){toast('请先粘贴歌词');break}lyricToken++;looking=false;saveMatch({title:track.title,src:'本地',text});closeSheet();setPage(true);toast('已保存本地歌词');break}
 case 'close':closeSheet();break
   case 'info':showSheet('info','关于霁音','<b>霁音 1.4 · 私人音乐播放器</b><p>搜索框下方有「综合」「歌曲」「歌手」三种范围。默认「综合」：同一个关键词会同时列出相关歌手与歌曲，不会只展示其中一项；点歌手可看全部作品，或切到「歌手」「歌曲」单独查找。粘贴 BV 号或视频链接时仍直接显示该投稿的分 P。</p><p>歌曲目录优先来自酷狗音乐元数据（含歌手、专辑、版本与时长），无结果时回退网易云；播放时再到 B 站检索匹配的公开投稿取音轨。</p><p>点一首歌只播放这一首，不再把列表中的相邻歌曲一起放进队列。列表上方的「播放全部」才会将当前列表设为队列；点歌曲右侧的「＋」可将这首歌单独加入队列末尾，点「···」可选择下一首播放或加入歌单。</p><p>播放页进度条上方的「AAC · 音源」按钮可以换源：它会搜索 B 站公开投稿，逐个确认是否有可用音轨，列出投稿标题、上传者、时长与平台实际提供的 AAC 码率，点一下即可切换，也能恢复自动匹配的音源。你手动选过的音源会记在这台手机上；换源不会改变当前播放进度。投稿标题里的「无损 / Hi-Res」只是上传者文案，实际音质以平台返回的 AAC 码率为准。换源面板的搜索框还可以直接粘贴 BV 号、带 BV 号的视频链接或 b23.tv 短链接：播放器会优先定位这个投稿并标为「指定 BV」，同时仍列出其他可换的音源；这个投稿不能播放时会在顶部说明原因。</p><p>歌词会按歌名、歌手、时长与版本（原唱/现场/伴奏/改编/翻唱）从网易云、酷狗和 LRCLIB 中核对；匹配不准时点进度条下的歌词按钮，可手动搜索、粘贴 LRC 或调整时间偏移。</p><p>「原唱/现场/伴奏」等标签来自目录的版本信息。厂牌与音乐人账号只是已核对的线索，不代表授权或音质承诺；部分视频可能因地区、权限或接口变化无法播放。曲库与音源来自第三方公开接口，不保证长期可用。</p><p>歌单、喜欢、最近播放、队列、手选歌词与校时都保存在本机，无需登录，没有自建服务器。搜索请求会发送给酷狗音乐、网易云音乐与 B 站，歌词查询会发送给对应歌词服务。</p>');break
 }
})
render()
