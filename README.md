# 霁音 1.4

给安卓手机设计的免费开源大曲库轻体量音乐软件。安装包与使用说明见下方「下载安装」；其余文件用于维护。

## 下载安装

打开 [Releases · 霁音 1.4.0](https://github.com/Iridiumw/JiYinMusic/releases/tag/v1.4.0)，在 **Assets** 中下载 `JiYin-1.4.apk`（86,911 字节）。也可使用下载直链：<https://github.com/Iridiumw/JiYinMusic/releases/download/v1.4.0/JiYin-1.4.apk>。

安装步骤、限制与音源档案见仓库中的「霁音-使用说明.html」；同内容也可从 Release 的 `JiYin-1.4-guide.html` 下载后用浏览器离线打开。安卓 9 及以上可安装，首次安装需允许来源应用「安装未知应用」。

## 实现

- **找歌**：默认「综合」范围用一个关键词同时列出相关歌手（横向卡片，可点进全部作品）与歌曲；也可切到「歌手」或「歌曲」单独查询。歌曲目录优先向酷狗音乐查询歌手、专辑与版本等元数据，未命中时回退网易云音乐；综合页点「加载更多歌曲」只追加歌曲。点歌后从 B 站公开视频匹配 AAC 音轨并在线串流。也可以粘贴 B 站视频地址、BV 号或带 `https://` 的 b23.tv 短链接直接播放投稿及分 P。没有离线下载。
- **B 站音源档案**：`assets/data.js` 收录 34 个已核对的唱片公司、音乐人及音乐社区账号 UID，用于优先排序与核对来源；搜索不限于该名单。收录不代表每条投稿已获授权，也不能保证所有地区可播放。
- **歌词**：自动按歌名、歌手、时长、版本匹配网易云音乐、酷狗音乐与 LRCLIB；支持逐行高亮、点击跳转、手动搜索候选、粘贴 LRC 或纯文本、±0.5 秒校时和恢复自动匹配。QQ 音乐接口在测试时返回 HTTP 500，未启用。仅在线获取歌词，歌词文本由选定歌词服务提供。
- **播放**：点一首歌只播这一首，不连带添加相邻歌曲；列表上方「播放全部」才把当前列表设为队列，歌曲右侧「＋」单独追加到队尾。系统 MediaSession / 前台媒体通知、音频焦点、列表循环 / 单曲循环 / 随机 / 顺序播放、「下一首播放」、收藏、本地歌单、最近播放（最多 120 首）、上次队列。手选歌词与校时偏移按曲目保存在本机，歌词覆盖最多 80 份。
- **换源**：播放页进度条上方点「AAC · 音源」按钮，再搜一遍 B 站公开投稿并逐个确认可用音轨，列出投稿标题、上传者、时长与平台实际提供的 AAC 码率，点「使用」即切换并保持播放进度。手动选择的音源按曲目保存在本机，重启后继续生效；可「恢复自动匹配的音源」。直接粘贴的 BV 投稿也能换源，原始投稿保留用于还原。**1.4 修复**：换源面板的搜索框粘贴 BV 号、带 BV 号的视频链接或 b23.tv / bili2233.cn 短链接时，原先会被转成标题关键词重新搜索，无法定位到指定投稿。现在会直接读取该 BV 的标题、上传者、时长与音轨，排在最前并标为「指定 BV」，其余候选仍然保留；指定投稿不可用时在面板顶部说明原因。投稿标题里的「无损 / Hi-Res」只是上传者文案，实际音质为 AAC。
- **隐私与网络**：没有自建服务器、账号登录、广告或统计。网络权限仅用于上述公开接口；Android 通知权限用于媒体播放通知。图片只允许从 B 站与网易云封面域名加载。签名密钥在 `private/`，不要随安装包发送。

## 本地构建

使用 Java 17 与 Android SDK，`minSdk 28`，`targetSdk 35`。在 Windows PowerShell 中于本目录执行 `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\build.ps1`（系统禁止直接运行脚本时可用此写法）。脚本默认用 Processing 随附的 JDK，也可设置 `JAVA_HOME`。Build Tools 35.0.0 位于 `tools/android-15`，Android Platform 35 的 `android.jar` 位于 `tools/android-35`。脚本使用 aapt2、javac、D8、zipalign、apksigner 生成并验证签名包，输出 `JiYin-1.4.apk`。

`private/` 保存个人签名密钥及口令，请单独安全备份且不要公开。后续覆盖安装必须复用该签名并提高 `AndroidManifest.xml` 的 `versionCode`。本次 1.4.0（versionCode 5）安装包大小 86,911 字节，SHA-256：`756BE20A55AE735A8CA8E2A6708BD1EE86161CF90FAE3E3CB7FEEE42F3025A5C`。说明可用 `node guide.cjs` 重建；脚本读取 `JiYin-1.4.apk`、`assets/data.js` 与 `out/v13-home.png`、`out/v13-final-cover.png`、`out/v13-final-lyrics.png`、`out/v13-final-source-sheet.png`、`out/source-bv-located.png`。

## 目录

- `src/Catalog.java`：酷狗曲库元数据（含网易云回退）、综合搜索、歌手/专辑页面、版本识别与 B 站音源匹配评分；`sources()` 汇总可换音源候选并短时缓存探测结果（每次返回都会刷新当前曲目与手选状态）。
- `src/Lyrics.java`：歌词候选评分、文本时间范围校验、自动选词；`src/Music.java` 负责各平台 HTTP 请求、B 站搜索/分 P/音轨和歌词下载。
- `src/Player.java`：解析音轨、备用线路、MediaPlayer、前台媒体会话、播放队列、通知；手选音源覆盖（SharedPreferences `sources`）与 `chooseSource()` 切换、进度保持；`src/Order.java` 负责循环/随机队列。
- `src/Main.java`：WebView 资源、向内置界面开放的 JS 桥、B 站分享入口与权限请求。
- `assets/index.html`、`app.js`、`app.css`、`data.js`、`sky.svg`：白紫主题界面、目录搜索、歌单、播放页与歌词交互。`assets/lyrics.js` 是早期原型的保留文件，当前页面不加载。
- `tests/`：接口与匹配探测脚本。`ui.cjs` 使用 Playwright 与模拟原生桥做界面交互测试（含默认综合搜索、综合分页、歌手往返与单独范围，以及换源面板、选择、提示与恢复自动），最新修改后已通过；`SourcesProbe.java` 是真实网络的换源候选探测；`AllCheck.java` 是真实网络的综合搜索检查；其余 Java 检查依赖桌面版 `org.json`。`avd.ps1` 需另备 Android Emulator、Platform Tools、Android 16 default x86_64 镜像与系统 WebView。
- `out/`：测试产物与真实 Android 16 模拟器截图（`v12-home-final.png`、`v12-all.png`、`v12-playing.png`、`v12-lyrics.png`、`v12-all-more.png` 等）。

## 验证边界

1.3.0 已在 Android 16（API 36）模拟器验证覆盖安装、搜索「我们的歌 王力宏」后真实联网播放、打开换源面板（14 个候选）、切到更高码率投稿后保持进度并继续播放、重启后记住手选音源、恢复自动匹配回到原音源，以及直接打开 B 站投稿后的换源与还原；并验证面板在缓存命中后仍正确标出当前与自动首选音源。1.2 阶段已验证默认综合搜索（歌手与歌曲同时返回）、歌手作品往返、单独范围、综合分页、点歌队列仅一首、后台媒体会话、自动及手动歌词、歌单及收藏。1.4.0 的 BV 换源定位修复已通过桌面真网络探测（输入其他投稿的 BV、完整 URL 带跟踪参数、当前投稿的 BV、短链均正确定位并保留其他候选；无效 BV 与无法解析的短链给出明确提示）和 Playwright 界面测试（`ui.cjs` 15 requests：定位成功与失败提示、恢复关键词检索）。1.4.0 未重新在模拟器或真机逐项回归，只对 1.3.0 做了上文的 Android 16 模拟器验证。`SourcesProbe.java` 与 `AllCheck.java` 通过。模拟器没有启用音频输出，未评价实际音质；未在真机逐项验证。公开接口、投稿与授权状态随时可能变化，应用不绕过付费、登录或地区限制。
