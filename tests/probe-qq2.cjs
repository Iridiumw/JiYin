const enc=encodeURIComponent;
const q='周杰伦';
const envelope={music_search:{module:'music.search.SearchCgiService',method:'DoSearchForQQMusicDesktop',param:{search_type:0,query:q,page_num:1,num_per_page:10}}};
const mobile={music_search:{module:'music.search.SearchCgiService',method:'DoSearchForQQMusicMobile',param:{search_type:0,query:q,page_num:1,num_per_page:10}}};
const singer={music_singer:{module:'music.web_singer_info_svr.WebSingerInfoServer',method:'get_singer_detail_info',param:{singermid:'0025NhlN2yWrP4',sort:5,sin:0,num:30}}};
const reqs=[
 ['qq envelope',`https://u.y.qq.com/cgi-bin/musicu.fcg?format=json&data=${enc(JSON.stringify(envelope))}`],
 ['qq mobile env',`https://u.y.qq.com/cgi-bin/musicu.fcg?format=json&data=${enc(JSON.stringify(mobile))}`],
 ['qq singer env',`https://u.y.qq.com/cgi-bin/musicu.fcg?format=json&data=${enc(JSON.stringify(singer))}`],
 ['kg q 晴天',`https://songsearch.kugou.com/song_search_v2?format=json&keyword=${enc('晴天 周杰伦')}&page=1&pagesize=5&userid=-1&clientver=&platform=WebFilter&filter=2&iscorrection=1&privilege_filter=0`],
 ['kg artist q page 2',`https://songsearch.kugou.com/song_search_v2?format=json&keyword=${enc(q)}&page=2&pagesize=5&userid=-1&clientver=&platform=WebFilter&filter=2&iscorrection=1&privilege_filter=0`],
 ['kg page size 100',`https://songsearch.kugou.com/song_search_v2?format=json&keyword=${enc(q)}&page=1&pagesize=100&userid=-1&clientver=&platform=WebFilter&filter=2&iscorrection=1&privilege_filter=0`],
 ['kg album filter',`https://songsearch.kugou.com/song_search_v2?format=json&keyword=${enc('晴天 周杰伦')}&page=1&pagesize=5&userid=-1&clientver=&platform=WebFilter&filter=2&iscorrection=1&privilege_filter=0&album_id=966846`],
];
(async()=>{for(const [name,u] of reqs){const ac=new AbortController();const tm=setTimeout(()=>ac.abort(),15000);try{const r=await fetch(u,{signal:ac.signal,headers:{'User-Agent':'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/132.0.0.0 Safari/537.36','Referer':'https://y.qq.com/'}});const t=await r.text();console.log('\n### '+name+' '+r.status+' len='+t.length);if(name.startsWith('qq')){const j=JSON.parse(t);console.log(JSON.stringify(j).slice(0,2600));}else{const j=JSON.parse(t);console.log('status',j.status,'total',j.data?.total,'got',j.data?.lists?.length);for(const s of (j.data?.lists||[]).slice(0,5))console.log(JSON.stringify({name:s.SongName,artist:s.SingerName,album:s.AlbumName,id:s.ID,dur:s.Duration,hash:s.FileHash,img:s.Image,other:s.OtherName,fn:s.FileName}));}}catch(e){console.log('\n### '+name+' ERR '+e.message)}finally{clearTimeout(tm)}}})()
