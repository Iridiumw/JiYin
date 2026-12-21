const {chromium}=require('C:/Users/ROG/.dsh/dsh-browser/node_modules/.pnpm/node_modules/playwright-core')
const fs=require('fs'),assert=require('node:assert/strict')
const songs=[
 {canonical:true,nid:1001,title:'我们的歌',base:'我们的歌',artist:'王力宏',artists:['王力宏'],album:'改变自己',sec:248,version:'original',verLabel:'原唱',pic:'https://p1.music.126.net/a.jpg',pop:90},
 {canonical:true,nid:1002,title:'我们的歌 (Live)',base:'我们的歌',artist:'王力宏',artists:['王力宏'],album:'演唱会',sec:253,version:'live',verLabel:'现场',pic:'https://p1.music.126.net/b.jpg',pop:70},
 {canonical:true,nid:1003,title:'我们的歌 (伴奏)',base:'我们的歌',artist:'王力宏',artists:['王力宏'],album:'',sec:248,version:'instrumental',verLabel:'伴奏',pic:'',pop:30}
]
const lrc='[00:00.00] 作词 : 王力宏/陈信延\n[00:16.10]已经听了一百遍\n[00:19.54]怎么听都不会倦\n[00:22.90]从白天唱到黑夜\n[00:26.18]你一直在身边\n[00:29.85]如果世界太危险\n[00:33.00]只有音乐最安全\n'
;(async()=>{
 const b=await chromium.launch({executablePath:'C:/Program Files/Google/Chrome/Application/chrome.exe',headless:true})
 try{
 const page=await b.newPage({viewport:{width:393,height:810},deviceScaleFactor:1,isMobile:true,hasTouch:true})
 const errors=[],calls=[]
 page.setDefaultTimeout(5000)
 page.on('pageerror',e=>{errors.push(e.message);console.error(e)})
 await page.route('https://jiyin.invalid/**',r=>r.fulfill({path:'assets/'+new URL(r.request().url()).pathname.split('/').pop()}))
 await page.route('https://*.hdslb.com/**',r=>r.abort())
 await page.route('https://*.music.126.net/**',r=>r.abort())
 await page.addInitScript(({songs})=>{
  let queue=[]
  window.Native={
   queue:()=>JSON.stringify(queue),open(v){window.__opened=v},
   start:(json,i)=>{queue=JSON.parse(json);setTimeout(()=>window.update({track:queue[i],pos:17200,dur:queue[i].sec*1000,playing:true,want:true,loading:false,mode:0,rate:192,index:i,revision:0}),40)},
   edit:(a,at,json,rev)=>{window.__edits=(window.__edits||[]).concat([[a,at,json,rev]])},
   request:(id,a,p)=>{
    p=JSON.parse(p);let data
    if(a==='catalog'){
     const people=[{id:6452,name:'王力宏',pic:'https://p1.music.126.net/w.jpg',count:2,catalog:'kugou'},{id:19722642,name:'东风破',count:11,catalog:'kugou'},{id:19722643,name:'周杰伦',count:2,catalog:'kugou'}]
     if(p.artist)data={kind:'artist',artist:{id:p.artist,name:'王力宏',pic:'https://p1.music.126.net/w.jpg'},songs:p.offset?songs.slice(1):songs.slice(0,2),total:3,next:p.offset?3:2,more:!p.offset,query:'',catalog:'kugou'}
     else if(p.mode==='all')data=p.offset?{kind:'all',artists:[],songs:songs.slice(2),total:3,next:3,more:false}:{kind:'all',artists:p.q==='王力宏'?people:[],artistTotal:p.q==='王力宏'?5:0,songs:p.q==='王力宏'?songs.slice(0,2):songs,total:3,songTotal:3,next:p.q==='王力宏'?2:3,more:p.q==='王力宏',songsCatalog:'kugou',catalog:'kugou',artistError:'',songError:''}
     else if(p.mode==='artist')data={kind:'artists',artists:people,total:5,next:0,more:false,query:p.q,catalog:'kugou'}
     else data={kind:'songs',songs,total:3,next:3,more:false,query:p.q,catalog:'kugou'}
    } else if(a==='lyricMatch')data={candidates:[{src:'网易云',title:'我们的歌',artist:'王力宏',sec:248,id:1,score:199}],best:{src:'网易云',title:'我们的歌',artist:'王力宏',sec:248,id:1,score:199,text:'[00:00.00] 作词 : 王力宏/陈信延\n[00:16.10]已经听了一百遍\n[00:19.54]怎么听都不会倦\n[00:22.90]从白天唱到黑夜\n[00:26.18]你一直在身边\n[00:29.85]如果世界太危险\n[00:33.00]只有音乐最安全\n'}}
    else if(a==='text')data='[00:01.00]手动歌词\n[00:03.00]第二行'
    else if(a==='sources'){const bv=(p.q||'').match(/BV[A-Za-z0-9]{10}/)?.[0];data={query:bv?'我们的歌 王力宏':(p.q||'我们的歌 王力宏'),current:p.track.chosen?'BV1JCs6eAE74':'BV1RCCTzMEcP',currentP:1,defaultBv:'BV1RCCTzMEcP',defaultP:1,chosen:!!p.track.chosen,candidates:[{bv:'BV1RCCTzMEcP',p:1,cid:1,title:'【Hi-Res无损】我们的歌 王力宏',author:'Mostrange_',mid:'1',sec:248,pic:'',rate:223,score:100,current:p.track.chosen?false:true},{bv:'BV1JCs6eAE74',p:1,cid:2,title:'【4K修复】我们的歌 MV',author:'唯一8090',mid:'2',sec:272,pic:'',rate:225,score:90,current:!!p.track.chosen,reference:bv==='BV1JCs6eAE74'},{bv:'BV1xjx6eyEye',p:1,cid:3,title:'【无损Hi-Res】我们的歌',author:'上岸音乐馆',mid:'3',sec:249,pic:'',rate:224,score:88}]};if(bv){data.candidates.forEach(x=>x.reference=x.bv===bv)};if(bv==='BV1JCs6eAE74'){data.reference={bv,p:1,title:'【4K修复】我们的歌 MV',author:'唯一8090',sec:272};data.candidates.sort((a,b)=>(b.reference?1:0)-(a.reference?1:0))}if(bv==='BV1xx411c7mD'){data.reference={bv,p:1,error:'没有找到这个 BV 投稿，请确认 BV 号完整且视频仍公开'}}}
    else if(a==='search')data=[]
    else data=[]
    window.__calls=(window.__calls||[]).concat([[a,p]])
    setTimeout(()=>window.reply(id,'',data),20)
   },
   cmd:(a,n)=>{window.__cmds=(window.__cmds||[]).concat([[a,n]])},
   source:(json)=>{window.__sources=(window.__sources||[]).concat([JSON.parse(json)])}
  }
 },{songs})
 await page.goto('https://jiyin.invalid/index.html',{waitUntil:'domcontentloaded'})
 const click=async a=>page.locator('[data-a="'+a+'"]:visible').first().click()
 const snap=async n=>{await page.waitForTimeout(300);await page.screenshot({path:'out/'+n+'.png'})}
 await page.waitForTimeout(200);await snap('home')
 assert.equal(await page.locator('.hero h1').innerText(),'把歌留在耳边')
 assert.equal(await page.locator('.moods .mood').count(),9)
 // search catalogue
 await page.fill('#q','我们的歌 王力宏');await page.locator('#find button').click()
 await page.waitForSelector('#view .row');await snap('search')
 assert.equal(await page.locator('#view .row').count(),3)
 await page.locator('[data-a="filter"][data-v="live"]').click()
 assert.equal(await page.locator('#view .row').count(),1)
 assert.match(await page.locator('#view .row b').innerText(),/现场/)
 await page.locator('[data-a="filter"][data-v="all"]').click()
 // 综合: the same keyword shows both artists and songs
 await page.fill('#q','王力宏');await page.locator('#find button').click()
 await page.waitForSelector('#view .artiststrip .artistcard');await snap('all')
 assert.equal(await page.locator('#view .artiststrip .artistcard').count(),3)
 assert.equal(await page.locator('#view .row').count(),2)
 assert.equal(await page.locator('.searchmodes button.on').innerText(),'综合')
 const first=await page.evaluate(()=>window.__calls.at(-1))
 assert.equal(first[1].mode,'all');assert.equal(first[1].q,'王力宏')
 // 综合 paging only adds songs, the artist strip stays put
 await click('load');await page.waitForTimeout(120)
 assert.equal(await page.locator('#view .row').count(),3)
 assert.equal(await page.locator('#view .artiststrip .artistcard').count(),3)
 // artist page with lazy loading, then back to the mixed results
 await page.locator('#view .artiststrip .artistcard').first().click()
 await page.waitForSelector('.artisthead');await snap('artist')
 assert.equal(await page.locator('#view .row').count(),2)
 await click('load');await page.waitForTimeout(150)
 assert.equal(await page.locator('#view .row').count(),3)
 await click('backartists');await page.waitForSelector('.artiststrip')
 assert.equal(await page.locator('#view .row').count(),3)
 // “查看全部” switches to the artist-only scope
 await click('allartists');await page.waitForSelector('.artistgrid .artistcard')
 assert.equal(await page.locator('.searchmodes button.on').innerText(),'歌手')
 assert.equal(await page.evaluate(()=>window.__calls.at(-1)[1].mode),'artist')
 // explicit song-only scope does not send mode all
 await page.locator('.searchmodes button[data-v="songs"]').click();await page.waitForSelector('#view .row')
 assert.equal(await page.locator('.searchmodes button.on').innerText(),'歌曲')
 assert.equal(await page.evaluate(()=>window.__calls.at(-1)[1].mode),'songs')
 assert.equal(await page.locator('#view .artiststrip').count(),0)
 // back to 综合 for the remaining checks
 await page.locator('.searchmodes button[data-v="all"]').click();await page.waitForSelector('.artiststrip')
 // play original
 await page.locator('[data-a="row"]').first().click()
 await page.waitForFunction(()=>!document.getElementById('full').hidden)
 await page.waitForTimeout(250)
 assert.equal(await page.locator('#name').innerText(),'我们的歌')
 // lyrics auto matched and active line at 17.2s
 await click('words');await page.waitForTimeout(250);await snap('lyrics')
 assert.equal(await page.locator('#lines .active').innerText(),'已经听了一百遍')
 assert.match(await page.locator('#provider').innerText(),/网易云/)
 await click('late');assert.match(await page.locator('#offset').innerText(),/0.5/)
 await click('reset')
 // queue sheet and edit
 await page.locator('#full [data-a=queue]').click();await page.waitForSelector('[data-a=qmenu]');await snap('queue')
 await page.locator('[data-a=qmenu]').nth(0).click();await page.locator('[data-a=qact][data-x=remove]').click()
 assert.equal(await page.evaluate(()=>window.__edits[0][0]),'remove')
 // mode cycles to single loop
 await page.locator('#dim').click({position:{x:200,y:40}})
 await page.locator('#full [data-a=mode]').click()
 assert.deepEqual(await page.evaluate(()=>window.__cmds.at(-1)),['mode',1])
 await click('down')
 // source picker: list candidates, choose one, then restore the automatic source
 await page.locator('#mini').click()
 await page.waitForFunction(()=>!document.getElementById('full').hidden)
 await page.locator('#full [data-a=source]').click()
 await page.waitForSelector('#srclist .srcrow')
 assert.equal(await page.locator('#srclist .srcrow').count(),3)
 assert.equal(await page.locator('#srclist .srcrow').nth(0).locator('.ratepill b').innerText(),'223')
 assert.match(await page.locator('#srclist .srcrow').nth(0).innerText(),/正在使用/)
 await snap('source-sheet')
 // typing a BV locates that exact upload, marks it and still lists other sources
 await page.fill('#srcq','BV1JCs6eAE74'); await page.locator('#srcform button').click()
 await page.waitForSelector('#srclist .refbadge')
 const bvCall=await page.evaluate(()=>window.__calls.at(-1))
 assert.equal(bvCall[0],'sources'); assert.equal(bvCall[1].q,'BV1JCs6eAE74'); assert.equal(bvCall[1].refresh,true)
 assert.match(await page.locator('#srclist .refbox').innerText(),/已定位 BV1JCs6eAE74/)
 assert.equal(await page.locator('#srclist .refbadge').count(),1)
 assert.match(await page.locator('#srclist .srcrow').nth(0).innerText(),/指定 BV/)
 assert.match(await page.locator('#srclist .srcrow').nth(0).innerText(),/BV1JCs6eAE74/)
 assert.equal(await page.locator('#srclist .srcrow').count(),3)
 await snap('source-bv-located')
 // a BV that cannot be found explains why and leaves the other candidates usable
 await page.fill('#srcq','BV1xx411c7mD'); await page.locator('#srcform button').click()
 await page.waitForSelector('#srclist .refbox.err')
 assert.match(await page.locator('#srclist .refbox').innerText(),/无法使用 BV1xx411c7mD/)
 assert.match(await page.locator('#srclist .refbox').innerText(),/没有找到这个 BV 投稿/)
 assert.equal(await page.locator('#srclist .refbadge').count(),0)
 assert.equal(await page.locator('#srclist .srcrow').count(),3)
 await snap('source-bv-missing')
 // back to a keyword search before choosing a candidate
 await page.fill('#srcq','我们的歌 王力宏'); await page.locator('#srcform button').click()
 await page.waitForFunction(()=>!document.querySelector('#srclist .refbox'))
 await page.waitForSelector('#srclist .srcrow')
 assert.equal(await page.locator('#srclist .refbadge').count(),0)
 assert.equal(await page.locator('#srclist .srcrow').count(),3)
 await page.locator('#srclist .srcrow').nth(1).click()
 assert.deepEqual(await page.evaluate(()=>window.__sources.at(-1).bv),'BV1JCs6eAE74')
 assert.equal(await page.locator('#sheet').isVisible(),false)
 // native reports the switched upload: badge, author line and toast follow it
 await page.evaluate(()=>window.update({...state,track:{...state.track,bv:'BV1JCs6eAE74',p:1,rate:225,chosen:true},rate:225,chosen:true,loading:false,playing:true,pos:18000,dur:272000}))
 assert.match(await page.locator('#by').innerText(),/AAC 225 kbps/)
 assert.match(await page.locator('#source').innerText(),/225k/)
 assert.match(await page.locator('#toast').innerText(),/已切换音源/)
 await snap('source-switched')
 await page.locator('#full [data-a=source]').click()
 await page.waitForSelector('#srclist [data-a=restoresrc]')
 await page.locator('#srclist [data-a=restoresrc]').click()
 assert.deepEqual(await page.evaluate(()=>window.__sources.at(-1)),{restore:true})
 await page.evaluate(()=>window.update({...state,track:{...state.track,bv:'BV1RCCTzMEcP',p:1,rate:192,chosen:false},rate:192,chosen:false,loading:false,playing:true,pos:19000,dur:248000}))
 assert.match(await page.locator('#source').innerText(),/192k/)
 assert.equal(await page.locator('#source').evaluate(e=>e.classList.contains('on')),false)
 await click('down')
 // menu -> add to new playlist
 await page.locator('[data-a="row"]').first().locator('[data-a=item]').click()
 await click('addpl');await click('newpl')
 await page.fill('#plname','通勤紫调');await page.locator('#plform button').click()
 await page.waitForTimeout(100)
 assert.match(await page.locator('#toast').innerText(),/通勤紫调/)
 await page.locator('nav button').nth(1).click();await snap('playlists')
 assert.equal(await page.locator('.plcard').count(),1)
 await click('openpl');await snap('playlist')
 assert.equal(await page.locator('#view .row').count(),1)
 // persisted in localStorage
 const stored=await page.evaluate(()=>JSON.parse(localStorage.getItem('playlists')))
 assert.equal(stored[0].songs[0].nid,1001)
 // direct BV link still works
 await page.fill('#q','BV1RCCTzMEcP');await page.locator('#find button').click()
 await page.waitForTimeout(150)
 assert.equal(await page.locator('#q').inputValue(),'BV1RCCTzMEcP')
 // no horizontal overflow at small viewport
 await page.setViewportSize({width:360,height:652});await page.waitForTimeout(150)
 assert.equal(await page.evaluate(()=>document.documentElement.scrollWidth<=window.innerWidth),true)
 await snap('small')
 assert.deepEqual(errors,[]);console.log('UI passed;',await page.evaluate(()=>window.__calls.length),'requests')
 }finally{await b.close()}
})().catch(e=>{console.error(e);process.exitCode=1})
