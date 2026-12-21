const q='周杰伦';
const methods=[
 ['desktop', 'music.search.SearchCgiService','DoSearchForQQMusicDesktop',{grp:1,num_per_page:10,page_num:1,query:q,search_type:0}],
 ['mobile', 'music.search.SearchCgiService','DoSearchForQQMusicMobile',{grp:1,num_per_page:10,page_num:1,query:q,search_type:0}],
 ['desktop2','music.search.SearchCgiService','DoSearchForQQMusicDesktop',{grp:1,num_per_page:10,page_num:1,query:q,search_type:0,remoteplace:'txt.yqq.center'}],
 ['smart', 'music.smartboxCgi.SmartBoxCgi','GetSmartBoxResult',{search_type:0,query:q,searchid:'0'}],
 ['singer', 'music.web_singer_info_svr.WebSingerInfoServer','get_singer_detail_info',{singermid:'0025NhlN2yWrP4',sort:5,sin:0,num:10}],
 ['singer2', 'music.web_singer_info_svr.WebSingerInfoServer','get_singer_detail_info',{singermid:'0025NhlN2yWrP4',sort:5,sin:0,number:10}],
];
(async()=>{for(const [label,module,method,param] of methods){const data={comm:{ct:24,cv:0},req:{method,module,param}};const u='https://u.y.qq.com/cgi-bin/musicu.fcg?format=json&data='+encodeURIComponent(JSON.stringify(data));const ac=new AbortController();const tm=setTimeout(()=>ac.abort(),12000);try{const r=await fetch(u,{signal:ac.signal,headers:{'User-Agent':'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/132.0.0.0 Safari/537.36','Referer':'https://y.qq.com/'}});const t=await r.text();console.log('\n### '+label+' '+r.status+' len='+t.length+' '+t.slice(0,1700));}catch(e){console.log('\n### '+label+' ERR '+e.message)}finally{clearTimeout(tm)}}})()
