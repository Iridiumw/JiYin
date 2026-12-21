let lyricToken=0,candidates=[],lines=[],active=-2,scrollUntil=0,offset=0,matched=null,looking=false,term='',chooser=0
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
function score(item){
 let q=folded(term),name=folded(item.title),artist=folded(item.artist),gap=Math.abs((track.sec||state.dur/1000)-item.sec)
 return (name&&q.includes(name)?65:name.includes(q)?34:0)+(artist&&q.includes(artist)?23:0)+(gap<5?28:gap<12?17:gap<25?7:gap>60?-45:-8)-(item.plain?18:0)+(item.src==='网易云'?3:0)
}
function parseLrc(text){
 let timed=[],plain=[],add=Number(text.match(/\[offset:\s*(-?\d+)\]/i)?.[1]||0)
 for(let s of text.trim().split(/\r?\n/).slice(0,3000)){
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
 offset=get('delay:'+key(track),0);showOffset()
 $('lines').className=lines[0]?.at>=0?'sync':''
 $('lines').innerHTML=lines.length?lines.map((l,i)=>'<button data-a="line" data-n="'+i+'">'+esc(l.text)+'</button>').join(''):'<div class="empty">'+(looking?'正在匹配歌词…':'暂未匹配到歌词')+'<button data-a="match">搜索或粘贴歌词</button></div>'
 $('lines').scrollTop=0
 $('provider').textContent=(item?item.src+' · 换词':looking?'正在匹配…':'匹配歌词')
 sync()
}
function showOffset(){$('offset').textContent=(offset>0?'+':'')+(offset/1000).toFixed(1)+'s · 归零'}
function sync(){
 if(!state)return
 let ms=state.pos-offset,n=-1
 if(lines.length&&lines[0].at>=0)for(let i=0;i<lines.length&&lines[i].at<=ms;i++)n=i
 $('hint').textContent=state.error||(state.loading?'正在连接音轨'+(state.attempt>1?' · 备用线路 '+(state.attempt-1):'')+'…':lyricsOn?(matched?matched.title+' · '+matched.src:'点击下方按钮更换歌词'):lines[n]?.text||(looking?'正在匹配歌词…':lines.length?'点击查看歌词':'点击匹配歌词'))
 if(!lyricsOn||n===active||Date.now()<scrollUntil||$('full').hidden)return
 let box=$('lines');box.querySelector('.active')?.classList.remove('active');active=n
 if(n>=0){let el=box.children[n];el.classList.add('active');box.scrollTo({top:el.offsetTop-box.offsetTop-box.clientHeight/2+el.offsetHeight/2,behavior:'smooth'})}
}
$('lines').ontouchstart=()=>{scrollUntil=Date.now()+3500;active=-2}
function saveMatch(item){
 const list=get('chosen',{});list[key(track)]=item
 while(Object.keys(list).length>80)delete list[Object.keys(list)[0]]
 store('chosen',list);showLyrics(item)
}
async function beginMatch(t,override=''){
 let id=++lyricToken;term=override||guess(t);candidates=[]
 let saved=get('chosen',{})[key(t)]
 if(saved&&!override){looking=false;showLyrics(saved);return}
 looking=true;if(!override&&!matched)showLyrics(null)
 refreshOptions()
 let found=await Promise.all(['网易云','酷狗','LRCLIB'].map(src=>request('lyrics',{src,q:term}).catch(()=>[])))
 if(id!==lyricToken)return
 candidates=found.flat().sort((a,b)=>score(b)-score(a));looking=false;refreshOptions()
 if(override||saved||matched){if(!matched)showLyrics(null);return}
 for(let v of candidates.filter(c=>score(c)>=60).slice(0,3)){
  try{
   let text=await request('text',v);if(id!==lyricToken)return
   if(text.trim().length<12||/纯音乐，请欣赏|暂无歌词|纯音乐，请您欣赏/.test(text))continue
   showLyrics({...v,text});return
  }catch{}
 }
 if(id===lyricToken)showLyrics(null)
}
function refreshOptions(){
 if(panel!=='match')return
 $('options').innerHTML=looking?'<div class="empty">正在查询三个歌词源…</div>':candidates.length?candidates.map((v,i)=>'<button class="option" data-a="choose" data-n="'+i+'"><span class="badge">'+esc(v.src)+'</span><div class="flex"><b class="ellipsis" style="display:block">'+esc(v.title)+'</b><small class="ellipsis">'+esc(v.artist)+' · '+time(v.sec)+(v.plain?' · 纯文本':'')+'</small></div></button>').join(''):'<p>试试只输入歌名，或粘贴 LRC / 纯文本。</p>'
}
function matchSheet(){
 if(!track)return
 showSheet('match','匹配歌词','<form id="lyricform">'+icon('search')+'<input type="search" id="lyricq" placeholder="歌名 歌手" maxlength="100" value="'+esc(term||guess(track))+'"><button class="icon">'+icon('arrow')+'</button></form><div class="tabs"><button data-a="paste">粘贴歌词</button><button data-a="auto">恢复自动匹配</button></div><div id="options"></div>')
 refreshOptions()
 $('lyricform').onsubmit=e=>{e.preventDefault();let q=$('lyricq').value.trim();if(q){$('lyricq').blur();beginMatch(track,q)}}
 if(!looking&&!candidates.length)beginMatch(track,term||guess(track))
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
 if(query||tab){home(query?tab:0);return true}
 return false
}
$('dim').addEventListener('click',e=>{if(e.target===$('dim'))closeSheet()})
$('mini').addEventListener('click',e=>{if(!e.target.closest('button')){$('full').hidden=false;setPage(lyricsOn)}})
document.addEventListener('click',async e=>{
 const el=e.target.closest('[data-a]');if(!el)return
 const a=el.dataset.a,n=Number(el.dataset.n||0)
 switch(a){
 case 'tab':home(n);break
 case 'cancel':home(tab);break
 case 'recent':lib=1;home(2);break
 case 'lib':lib=n;render();break
 case 'group':selection=n;render();break
 case 'clear':store('recent',[]);render();break
 case 'source':{let [label,id]=groups[selection][1][n];search(label,false,id);break}
 case 'space':Native.open(el.dataset.n);break
 case 'bsearch':Native.open('search:'+query);break
 case 'load':if(!busy){page++;search(query,true,focusMid)}break
 case 'filter':filter=n;render();break
 case 'all':start(rows,0);break
 case 'row':start(rows,n);break
 case 'history':start(get('recent'),n);break
 case 'item':menu((el.dataset.type==='history'?get('recent'):['jump','part'].includes(el.dataset.type)?chapter:rows)[n]);break
 case 'more':if(track)menu(track);break
 case 'external':Native.open(menuTrack.bv+'?p='+menuTrack.p);closeSheet();break
 case 'fav':changeLike(menuTrack);closeSheet();break
 case 'insert':Native.insert(JSON.stringify(menuTrack));closeSheet();break
 case 'parts':{
  let t=menuTrack;showSheet('parts','视频选集','<p>正在查找分 P…</p>')
  try{let p=await request('pages',{q:t.bv});if(panel!=='parts'||t!==menuTrack)return
   p.forEach(x=>{if(x.mid==='0'){x.mid=t.mid;x.author=t.author;x.pic=t.pic}})
   chapter=p;showSheet('parts','视频选集 · '+p.length,p.map((x,i)=>row(x,i,'part')).join(''))
  }catch(err){if(panel==='parts'){closeSheet();toast(err)}}
  break}
 case 'part':start(chapter,n);break
 case 'jump':command('index',n);closeSheet();break
 case 'queue':queueSheet();break
 case 'stop':case 'toggle':case 'next':case 'prev':command(a);break
 case 'mode':if(state){toast(['单曲循环','随机播放','列表循环'][state.mode]);command(a)}break
 case 'down':$('full').hidden=true;break
 case 'like':if(track)changeLike(track);break
 case 'words':setPage(true);break
 case 'art':setPage(false);break
 case 'line':if(lines[n].at>=0){command('seek',lines[n].at+offset);scrollUntil=0;active=-2}break
 case 'early':case 'late':case 'reset':offset=a==='reset'?0:offset+(a==='early'?-500:500);store('delay:'+key(track),offset);showOffset();sync();break
 case 'match':matchSheet();break
 case 'auto':{let v=get('chosen',{});delete v[key(track)];store('chosen',v);closeSheet();matched=null;beginMatch(track);break}
 case 'choose':choose(n);break
 case 'paste':showSheet('paste','粘贴歌词','<textarea id="custom" placeholder="支持 [00:12.34] 格式的 LRC 或纯文本" maxlength="40000"></textarea><button class="center chip" data-a="save">保存到这首歌</button>');break
 case 'save':{let text=$('custom').value.trim();if(!parseLrc(text).length){toast('请先粘贴歌词');break}lyricToken++;looking=false;saveMatch({title:track.title,src:'本地',text});closeSheet();setPage(true);break}
 case 'close':closeSheet();break
 case 'info':showSheet('info','关于霁音','<b>霁音 1.0 · 私人音乐播放器</b><p>搜索歌名或粘贴 B 站 BV 号、视频链接、b23.tv 短链接。点歌曲右侧的 ··· 可选择分 P 或打开原视频。</p><p>「收录」表示投稿账号 UID 在音源目录中，不代表特定音质或版权状态。音频直接来自 B 站公开音轨，部分视频可能因地区、权限或接口变化无法播放。</p><p>播放时用曲名信息查询网易云、酷狗及 LRCLIB。点进度条下的按钮可换词。歌词时间不合适时，可提前、延后或点数值归零。</p><p>收藏、最近播放、队列、手选歌词和校时保存在本机。搜索内容发给 B 站，歌词查询发给相应歌词服务。无需登录，没有自建服务器。</p>');break
 }
})
render()
