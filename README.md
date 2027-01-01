# 快捷下载 · 安卓壳（QuickJet WebView Shell）

把电脑上跑的「快捷下载」变成一个真正的安卓 App：独立图标、打开无地址栏。

## 它是什么

一个极小的安卓程序（WebView 壳，约 140 KB），启动后加载：
`http://<你电脑的局域网 IP>:18777`

所以它本质是「遥控器 + 取件窗口」：

- 手机贴链接、选画质、点开始下载，真正干活的是电脑；
- 下载好的文件存在电脑里，不在手机上；
- 手机和电脑必须在同一个 WiFi，电脑上的「快捷下载.exe」必须开着。

## 为什么不做成独立下载器

安卓上要跑 yt-dlp 得把整个 CPython 编进 APK（python-for-android / buildozer），
这条路试了 5 次都在编译 CPython 阶段失败。WebView 壳不需要编译 Python，
单次构建 51 秒，体积 140 KB。

## 拿 APK

这个仓库是公开的，不用登录也能下载：

```
https://raw.githubusercontent.com/malegetang/quickjet-app/main/dist/app-debug.apk
```

每次构建成功会自动更新 `dist/app-debug.apk`。

## 首次使用

1. 电脑上双击「快捷下载.exe」，确认页面能打开；
2. 第一次用前双击一次「放行防火墙（手机访问）.bat」；
3. 手机连同一个 WiFi，打开 App，填 `192.168.3.26:18777`，点「连接」；
4. 地址会被记住，下次直接进。

改地址：按手机返回键 →「重新填地址」。

安装时需要在手机上允许「未知来源应用」。
