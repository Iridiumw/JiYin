const q='周杰伦';
const urls=[
 ['KG search',`https://songsearch.kugou.com/song_search_v2?format=json&keyword=${encodeURIComponent(q)}&page=1&pagesize=5&userid=-1&clientver=&platform=WebFilter&filter=2&iscorrection=1&privilege_filter=0`],
 ['KG artist songs',`https://mobilecdn.kugou.com/api/v3/singer/songs?singername=${encodeURIComponent(q)}&page=1&pagesize=5&sorttype=1`],
 ['KG artist songs id',`https://mobilecdn.kugou.com/api/v3/singer/songs?singerid=3520&page=1&pagesize=5&sorttype=1`],
 ['KG singer info',`https://mobilecdn.kugou.com/api/v3/singer/info?singerid=3520`],
 ['QQ smartbox',`https://c.y.qq.com/splcloud/fcgi-bin/smartbox_new.fcg?format=json&inCharset=utf8&outCharset=utf-8&key=${encodeURIComponent(q)}`],
 ['QQ old search',`https://c.y.qq.com/soso/fcgi-bin/search_for_qq_cp?format=json&w=${encodeURIComponent(q)}&p=1&n=5`],
 ['QQ singer track',`https://c.y.qq.com/v8/fcg-bin/fcg_v8_singer_track_cp.fcg?g_tk=5381&uin=0&format=json&inCharset=utf-8&outCharset=utf-8&notice=0&platform=h5page&needNewCode=1&order=listen&begin=0&num=5&songstatus=1&singermid=0025NhlN2yWrP4`],
 ['QQ u search',`https://u.y.qq.com/cgi-bin/musicu.fcg?format=json&data=${encodeURIComponent(JSON.stringify({comm:{ct:24,cv:0},req:{method:'DoSearchForQQMusicDesktop',module:'music.search.SearchCgiService',param:{grp:1,num_per_page:5,page_num:1,query:q,search_type:0}}}))}`]
];
(async()=>{for(const [name,u] of urls){const ac=new AbortController();const tm=setTimeout(()=>ac.abort(),15000);try{const r=await fetch(u,{signal:ac.signal,headers:{'User-Agent':'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/132.0.0.0 Safari/537.36','Referer':'https://y.qq.com/'}});const t=await r.text();console.log('\n### '+name+' '+r.status+' len='+t.length+' '+t.slice(0,380));if(name==='KG search'&&r.ok){try{const d=JSON.parse(t);const s=d.data.lists[0];console.log('IMAGE',JSON.stringify(s.Image),'SINGERS',JSON.stringify(s.Singers),'OTHER',s.OtherName,'ALBUM',s.AlbumName,'HASH',s.FileHash,'DUR',s.Duration);}catch(e){}}}catch(e){console.log('\n### '+name+' ERR '+e.message)}finally{clearTimeout(tm)}}})()
