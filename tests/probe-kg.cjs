const enc=encodeURIComponent;
const urls=[
 ['kg singer m',`https://m.kugou.com/plist/singer/songs?json=true&singerid=3520&page=1&pagesize=10`],
 ['kg singer mobile',`https://mobiles.kugou.com/api/v3/singer/songs?singername=${enc('周杰伦')}&page=1&pagesize=10&sorttype=1`],
 ['kg singer www',`https://www.kugou.com/yy/singer/home/3520.html`],
 ['kg mobile search',`https://m.kugou.com/app/i/search?keyword=${enc('周杰伦')}`],
 ['kg complex',`https://complexsearch.kugou.com/v2/search/song?callback=&keyword=${enc('周杰伦')}&page=1&pagesize=10&bitrate=0&isfuzzy=0&inputtype=0&platform=WebFilter&userid=0&clientver=2000&iscorrection=1&privilege_filter=0&filter=10&srcappid=2919&clienttime=0&mid=0&uuid=0&dfid=0&signature=0`],
 ['kg artists search',`https://songsearch.kugou.com/song_search_v2?format=json&keyword=${enc('周杰伦')}&page=1&pagesize=30&userid=-1&clientver=&platform=WebFilter&filter=2&iscorrection=1&privilege_filter=0`],
 ['qq smartbox',`https://c.y.qq.com/splcloud/fcgi-bin/smartbox_new.fcg?format=json&inCharset=utf8&outCharset=utf-8&key=${enc('周杰伦')}`],
 ['qq songinfo',`https://u.y.qq.com/cgi-bin/musicu.fcg?format=json&data=${enc(JSON.stringify({comm:{ct:24,cv:0},req:{method:'get_song_info',module:'music.trackInfo.UniformRuleCtrl',param:{songmid:['0039MnYb0qxYhV'],songid:[97773],types:[0]}}}))}`]
];
(async()=>{for(const [name,u] of urls){const ac=new AbortController();const tm=setTimeout(()=>ac.abort(),13000);try{const r=await fetch(u,{signal:ac.signal,headers:{'User-Agent':'Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/132.0.0.0 Mobile Safari/537.36','Referer':'https://m.kugou.com/'}});const t=await r.text();console.log('\n### '+name+' '+r.status+' len='+t.length+' '+t.slice(0,name.includes('smartbox')?2300:520));}catch(e){console.log('\n### '+name+' ERR '+e.message)}finally{clearTimeout(tm)}}})()
