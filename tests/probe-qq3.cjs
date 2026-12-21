const q='周杰伦';
const params={ct:24,qqmusic_ver:1298,new_json:1,remoteplace:'txt.yqq.song',t:0,aggr:1,cr:1,catZhida:1,lossless:0,flag_qc:0,p:1,n:10,w:q,g_tk:5381,loginUin:0,hostUin:0,format:'json',inCharset:'utf8',outCharset:'utf-8',notice:0,platform:'yqq.json',needNewCode:0};
const urls=[
 ['client_search_cp',`https://c.y.qq.com/soso/fcgi-bin/client_search_cp?${new URLSearchParams(params)}`],
 ['c6',`https://c6.y.qq.com/soso/fcgi-bin/client_search_cp?${new URLSearchParams(params)}`],
 ['smartbox',`https://c.y.qq.com/splcloud/fcgi-bin/smartbox_new.fcg?format=json&inCharset=utf8&outCharset=utf-8&key=${encodeURIComponent(q)}`],
 ['qq album info',`https://c.y.qq.com/v8/fcg-bin/fcg_v8_album_info_cp.fcg?albummid=0024bjiL2aocxT&g_tk=5381&format=json&inCharset=utf-8&outCharset=utf-8&notice=0&platform=h5page&needNewCode=1`],
 ['qq top albums',`https://c.y.qq.com/v8/fcg-bin/fcg_v8_singer_album_cp.fcg?singer_mid=0025NhlN2yWrP4&begin=0&num=10&format=json&inCharset=utf-8&outCharset=utf-8&notice=0&platform=h5page&needNewCode=1`],
 ['qq musicu search type 7',`https://u.y.qq.com/cgi-bin/musicu.fcg?format=json&data=${encodeURIComponent(JSON.stringify({comm:{ct:24,cv:0},music_search:{module:'music.search.SearchCgiService',method:'DoSearchForQQMusicDesktop',param:{search_type:0,query:q,page_num:1,num_per_page:10}}}))}`],
];
(async()=>{for(const [name,u] of urls){const ac=new AbortController();const tm=setTimeout(()=>ac.abort(),13000);try{const r=await fetch(u,{signal:ac.signal,headers:{'User-Agent':'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/132.0.0.0 Safari/537.36','Referer':'https://y.qq.com/'}});const t=await r.text();console.log('\n### '+name+' '+r.status+' len='+t.length+' '+t.slice(0,600));}catch(e){console.log('\n### '+name+' ERR '+e.message)}finally{clearTimeout(tm)}}})()
