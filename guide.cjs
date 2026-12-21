const fs=require('fs'),vm=require('vm'),crypto=require('crypto')
const groups=vm.runInNewContext(fs.readFileSync('assets/data.js','utf8')+';groups')
const thumb=name=>'data:image/png;base64,'+fs.readFileSync('out/'+name+'.png').toString('base64')
const apk=fs.readFileSync('JiYin-1.4.apk'),sha=crypto.createHash('sha256').update(apk).digest('hex')
const html=`<!doctype html>
<html lang="zh-CN"><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>霁音 1.4 · 安装与使用</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#f6f4ff;color:#33274d;font:16px/1.85 "Microsoft YaHei",system-ui,sans-serif}
main{max-width:880px;margin:auto;padding:22px 14px 64px}
article,header{background:white;border-radius:24px;padding:clamp(20px,4vw,42px);margin-bottom:18px}
header{background:linear-gradient(115deg,#6037b6,#8061d4);color:white}
h1{font-size:34px;letter-spacing:2px;margin:10px 0}
h2{font-size:22px;margin:0 0 16px;color:#513698}
h3{font-size:17px;margin:22px 0 4px}
p{margin:6px 0 12px}li{margin:12px 0}ol{padding-left:1.4em}
a{color:#6542b6;text-decoration:underline;text-underline-offset:4px}
header a{color:white;margin-right:18px}
aside{display:grid;grid-template-columns:repeat(auto-fit,minmax(138px,1fr));gap:14px;margin:22px auto 10px;align-items:start}
figure{margin:0}figure img{display:block;width:100%;border-radius:16px;box-shadow:0 4px 20px #533e9826}figcaption{font-size:12px;text-align:center;color:#77689b;margin-top:6px}
small,code{display:block;font-size:13px;overflow-wrap:anywhere;color:#70628a}
section{display:grid;grid-template-columns:repeat(auto-fill,minmax(160px,1fr));gap:8px}
section a{font-size:14px;padding:10px;background:#f6f3ff;border-radius:13px;text-decoration:none;overflow-wrap:anywhere}
strong{color:#653ab9}header strong{color:white}
table{width:100%;border-collapse:collapse;font-size:14px;margin:12px 0}th,td{text-align:left;padding:9px 8px;border-bottom:1px solid #ece7f8;vertical-align:top}th{color:#5b419c;white-space:nowrap}
.note{background:#f7f3ff;border-left:3px solid #9d7fe8;border-radius:8px;padding:12px 16px;font-size:14px;color:#5b4b80}
footer{text-align:center;font-size:12px;color:#8676a8;padding:12px}
@media(max-width:420px){h1{font-size:30px}article,header{padding:22px 18px}table{font-size:13px}th,td{padding:8px 5px}}
@media print{body{background:white}header{background:white;color:#412477}header a{color:inherit}header strong{color:#412477}article{padding:12px}aside{grid-template-columns:repeat(3,1fr)}figure img{box-shadow:none}h2,h3{break-after:avoid}li,aside,figure,tr{break-inside:avoid}}
</style>
<main><header>JIYIN &nbsp; / &nbsp; ANDROID &nbsp; 1.4
<h1>霁音 · 使用说明</h1><p>为 vivo X300s · OriginOS 6 准备的个人音乐播放器</p>
<a href="#install">安装</a><a href="#listen">找歌</a><a href="#switch">换源</a><a href="#lrc">歌词</a><a href="#help">排障</a><a href="#source">音源档案</a></header>
<article id="install"><h2>01　安装到手机</h2>
<ol><li>把 <strong>JiYin-1.4.apk</strong> 通过 USB 文件传输或聊天工具发到手机，保存到「下载」文件夹。使用说明可单独复制到手机，用浏览器打开。若手机上装过 1.3 或更早的版本，直接安装即可覆盖升级，歌单、收藏与已选的音源会保留（需使用同一签名，勿先卸载旧版）。</li>
<li>用手机自带的「文件管理」点开 APK，确认名称为「霁音」再安装。若提示当前来源无权安装，可在设置搜索「安装未知应用」，只为此次打开文件的应用临时授权，安装完成后关闭。无需关闭系统安全扫描。<a href="https://kefu.vivo.com.cn/robot/imgmsgData/7ef4d0ad04cb4909afbc039573246f87/index_1.html">vivo 安装帮助</a></li>
<li>联网打开「霁音」，点「开始听」。首次播放可能询问通知权限，建议允许，方便查看播放状态。无需输入账号密码，也不申请通讯录、位置或麦克风权限。</li></ol>
<p>安装包使用个人签名，未上架应用商店。<a href="https://www.vivo.com.cn/vivo/param/x300s">vivo X300s 的 OriginOS 6 基于 Android 16</a>。不同系统补丁的菜单名称可能略有不同。</p>
<table><tr><th>应用名</th><td>霁音</td><th>包名</th><td>cn.jiyin.player</td></tr><tr><th>版本</th><td>1.4.0（versionCode 5）</td><th>系统要求</th><td>Android 9+，目标 Android 15</td></tr><tr><th>安装包大小</th><td>${apk.length.toLocaleString('en-US')} 字节</td><th>权限</th><td>网络、通知、前台媒体播放、唤醒锁</td></tr></table>
<small>安装包 SHA-256</small><code>${sha}</code></article>
<article id="listen"><h2>02　从一首歌开始</h2>
<aside><figure><img src="${thumb('v13-home')}" alt="霁音 1.3 发现页实机截图"><figcaption>发现 · 今夜精选与 34 个音源账号</figcaption></figure><figure><img src="${thumb('v13-final-cover')}" alt="霁音 1.3 封面播放页实机截图"><figcaption>播放 · 封面、进度与已选音源码率</figcaption></figure><figure><img src="${thumb('v13-final-lyrics')}" alt="霁音 1.3 逐行歌词页实机截图"><figcaption>歌词 · 逐行高亮与换源后的音源徽标</figcaption></figure></aside>
<small>以上为 Android 16 模拟器运行 1.3.0 的真实截图，展示当日真实网络结果；歌曲、码率与歌词随平台数据变化。</small>
<h3>一个关键词，同时找歌手与歌曲</h3><p>搜索框下默认选「综合」：输入「周杰伦」，页面上方列出相关歌手，下方同时列出歌曲；输入「周杰伦 晴天」或「王力宏 我们的歌」也适用。点歌手卡片进入他的作品列表，返回仍保留刚才的综合结果；点「查看全部」切到「歌手」单独范围，也可以直接点「歌曲」只看歌曲。切到「歌曲」时只查歌曲目录，不会把歌名当成歌手。</p><p>目录优先用酷狗音乐元数据（歌手、专辑、版本与时长），查不到时回退网易云；点歌曲后播放器再按标题、歌手、时长和版本从 B 站公开投稿中匹配 AAC 音轨。可按「原唱 / 现场 / 伴奏 / 改编 / 翻唱」筛选，长列表点「加载更多歌曲」继续（综合页只追加歌曲，上方歌手卡片保留）。目录尽量覆盖华语、欧美、日语等；找不到 B 站对应投稿时会提示，可换版本或稍后重试。</p>
<h3>直接播放 B 站投稿</h3><p>在搜索框粘贴完整视频地址、BV 号或 b23.tv / bili2233.cn 短链接，会列出该视频的分 P。歌曲菜单里「查看分 P / 选集」可切换同一投稿的其他分段。普通关键词搜的是音乐目录（优先酷狗、回退网易云），不是 B 站视频库。</p>
<h3 id="switch">换源：挑一个更合适的 B 站投稿</h3><p>同一首歌在 B 站常有许多投稿，码率、剪辑和音质各不相同。播放页进度条上方点「AAC · 音源」按钮（显示当前码率，如「AAC 223k」），播放器会再搜一遍 B 站公开投稿，逐个确认有没有可用音轨，然后列出候选：左侧是平台实际提供的 AAC 码率，中间是投稿标题、上传者与时长，右侧点「使用」即可切换。换源会保持当前播放进度，正在播放的这首会继续，队列里其他歌曲不受影响。</p>
<figure style="max-width:300px;margin:14px auto"><img src="${thumb('v13-final-source-sheet')}" alt="霁音 1.3 选择音源面板实机截图"><figcaption>选择音源 · 候选按码率从高到低排列，当前使用的会标出</figcaption></figure>
<aside><figure><img src="${thumb('source-bv-located')}" alt="霁音 1.4 换源面板定位 BV 的界面测试截图"><figcaption>指定 BV · 顶部显示已定位，投稿标为「指定 BV」</figcaption></figure></aside>
<small>这张指定 BV 的截图来自界面自动化测试（模拟数据，非手机实拍）；1.4 的 BV 定位另经桌面真网络探测验证，详见文末验证范围。</small>
<ol><li><strong>按什么选：</strong>码率高不一定听感最好。优先看标题、上传者和时长是否对得上你想要的版本；同样码率下，投稿者是唱片公司或音乐人官方账号通常更可靠。带「Live / 伴奏 / 翻唱」的投稿只在你要那种版本时选。</li>
<li><strong>换个搜索词：</strong>面板顶部的搜索框可以改成「歌名 歌手」或只留歌名再查；不要带「无损」「4K」等宣传词，它们会干扰匹配。</li>
<li><strong>指定一个投稿（1.4 修复）：</strong>在换源面板的搜索框直接粘贴 BV 号（如 BV1JCs6eAE74）、带 BV 号的视频链接，或 b23.tv / bili2233.cn 短链接后搜索。播放器会读取这个投稿并把它排在最前、标为「指定 BV」，顶部显示「已定位」及标题、上传者、时长；其他可换音源仍然保留。若这个投稿无法读取或取不到音轨，顶部会用红字说明原因，其他候选照常可选。要回到按歌名搜，清空搜索框或改填「歌名 歌手」即可。1.3 及更早版本在这里只会把 BV 当关键词重搜，可能定位不到，请更新后使用。</li>
<li><strong>恢复自动：</strong>手动选过的音源会记在这台手机上，之后播放同一首歌会自动使用它；想回到自动匹配的结果，再打开面板点底部「恢复自动匹配的音源」。</li>
<li><strong>关于音质：</strong>投稿标题里的「无损」「Hi-Res」只是上传者文案。B 站网页/App 能取到的音轨实际是 AAC（常见 128–320 kbps 左右，因投稿和地区而异），播放器按接口返回的码率如实显示，并没有把 AAC 转成无损；如果某个投稿需要登录、付费或受地区限制，会从候选里排除或播放失败。</li>
<li><strong>限制：</strong>候选只来自 B 站公开检索，可能漏掉不在搜索结果里的投稿；同一首歌的其它投稿若已下架或取不到音轨，需要稍后再试。搜索词过窄时结果会少，可删掉部分关键词重查。</li></ol>
<h3>B 站音源档案</h3><p>发现页底部点「音源档案」查看核对过的 34 个账号：索尼音乐中国、环球音乐中国、华纳音乐、滚石、相信音乐、华研国际、太合音乐、杰威尔、摩登天空、avex、SMTOWN、JYPnation 等唱片公司，以及周深、邓紫棋、陈奕迅等歌手账号。它们用于核对来源和优先匹配，搜歌不限于这份名单；音源仍是 B 站公开视频，不等同于官方授权下载。</p>
<h3>队列、收藏和后台</h3><p>点一首歌只播放这一首，不会把相邻歌曲一起加入队列。列表上方的「播放全部」才会把当前列表设为队列；点歌曲右侧的「＋」把这首歌单独追加到队列末尾。歌曲「···」菜单可加入我喜欢、加入本地歌单、下一首播放、打开 B 站原视频、查看分 P、更换或粘贴歌词。播放页左下角依次切换列表循环、单曲循环、随机播放和顺序播放，右下角查看队列。「我的」里可看我喜欢、最近播放和上次队列。</p>
<p>点播放页左上角向下箭头收起。回到桌面后可从系统媒体面板暂停、继续、切歌。要彻底结束播放，在播放页点「···」选择「停止播放并关闭通知」。</p></article>
<article id="lrc"><h2>03　让歌词跟上音乐</h2>
<p>播放时自动按歌名、歌手、时长和版本匹配网易云音乐、酷狗音乐与 <a href="https://lrclib.net/docs">LRCLIB</a> 的歌词；时间戳歌词逐行高亮，点某行可跳到对应位置。纯文本歌词不会自动滚动。QQ 音乐的候选接口在测试时返回 HTTP 500，本版未启用。</p>
<ol><li>播放页顶部点「歌词」进入歌词视图；点「封面」回到封面。歌词跟随时长自动滚动，手动滑动后短暂停止跟随。</li>
<li>识别不准时，点进度条下的「换词」或「匹配歌词」，删去 MV 标题里的宣传语，输入「歌名 歌手」，再选时长与版本更合适的候选。也可点「粘贴歌词」保存 LRC 或纯文本。</li>
<li>歌词比人声早出现时，点「延后 0.5s」；出现太晚时点「提前 0.5s」；点中间数值归零。现场版有对白或变速时，建议换一个歌词版本。</li></ol>
<p>自动结果、手动选择和校时偏移按曲目保存在本机；点「恢复自动匹配」可清除当前歌曲的手选歌词，重新自动匹配。B 站直搜投稿会按 BV 号与分 P 保存。已收藏歌曲无需重新搜。</p></article>
<article id="help"><h2>04　遇到问题</h2>
<h3>没有声音、一直缓冲或提示音轨失败</h3><p>确认已联网，点播放键重试或换一个投稿版本；播放器会自动尝试 B 站备用音频地址。会员、登录、地区限制、下架内容或非公开投稿不保证可用。如果首页搜索也失败，可能是 B 站或曲库接口暂时限流、改版，稍后重试；平台改接口时可能需要更新应用。</p>
<h3>息屏后中断</h3><p>在设置中搜索「后台耗电管理」，检查「霁音」是否被限制。仅在确有中断时尝试允许后台高耗电，这会增加耗电。参见 <a href="https://bbs.vivo.com.cn/newbbs/thread/39045074?show_title=1">vivo 社区的电池设置示例</a>。不要在播放中强制停止应用。</p>
<h3>数据与网络</h3><p>仅在线串流，不提供离线下载、账号同步或广告。音频取自 B 站公开视频的 AAC 音轨，码率按平台返回值显示；曲库元数据请求优先发往酷狗音乐，未命中时回退网易云音乐；歌词检索会发往网易云、酷狗与 LRCLIB，封面请求发往对应内容分发服务。歌词等关键词会随搜索请求发给上述服务。</p><p>收藏、歌单、最近播放（最多 120 首）、手选歌词（最多 80 份）和校时保存在本机；清除应用数据或卸载会删除它们。以后升级请使用同一签名的安装包。</p>
<p class="note"><strong>验证范围：</strong>1.3.0 已在 Android 16（API 36）模拟器验证安装与覆盖升级、真实联网搜索、B 站音源匹配与播放进度、换源（候选列表、切换后码率与进度保持、重启后记住手选音源、恢复自动匹配、直接打开投稿时的换源与还原）、后台媒体会话、自动与手动歌词、歌单及收藏。1.4.0 修复了换源面板的 BV 定位：已通过桌面真网络探测（输入其他投稿的 BV、带跟踪参数的视频链接、当前投稿的 BV 与短链均能定位并保留其他候选；无效 BV 与解析不了的短链给出提示）和界面自动化测试（定位成功与失败提示、恢复关键词检索）；1.4.0 未重新在模拟器或真机上逐项回归。未在 vivo X300s 真机逐项验证；模拟器未启用扬声器，因此没有做听感、音质或不同机型兼容性评价。请仅将公开可播放的内容用于个人聆听，遵守平台条款与当地法律。</p></article>
<article id="source"><h2>05　B 站音源档案 · 34 个账号</h2><p>点击名称可打开对应的 B 站主页核对。名单用于匹配时优先排序，全站检索仍可找到其他投稿者；收录不等于每条投稿都可用，也不证明投稿已获完整授权。</p>
${groups.map(([category,list])=>'<h3>'+category+'</h3><section>'+list.map(([name,id])=>'<a href="https://space.bilibili.com/'+id+'">'+name+'<small>UID '+id+'</small></a>').join('')+'</section>').join('')}
<p>可在 B 站查看<a href="https://www.bilibili.com/blackboard/2021kuoyin-PC.html">索尼音乐中国与太合音乐的投稿记录</a>、<a href="https://www.bilibili.com/video/BV1364y1f7ry/">环球音乐中国的 MV</a>及<a href="https://www.bilibili.com/video/BV1s34y1K79R/">华研国际音乐的 MV</a>。</p></article>
<footer>霁音 1.4.0 · 私人使用 · 安装包与说明请一起保存</footer></main></html>`
fs.writeFileSync('霁音-使用说明.html',html)
