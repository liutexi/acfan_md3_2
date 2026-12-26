# AcFan MD3 客户端

一个基于 Jetpack Compose Material 3 的 AcFan API 客户端原型，采用 MD3 卡片、导航栏、搜索框和动态色彩层级。

## 已实现

- 动态 API 基地址
- 热搜、视频、社区快捷入口
- 搜索接口调用
- 公开接口响应卡片展示
- Material 3 首页与底部导航
- OkHttp 异步请求与错误状态

## 构建

需要 JDK 17+、Android SDK 35、Gradle 9.6：

```bash
./gradlew assembleDebug
```

APK 输出：`app/build/outputs/apk/debug/app-debug.apk`

## API

默认域名来自逆向报告中的可用动态域名：

`https://acFGKFw9.ailbf9c3.work/api/`

修改 `AcFanApi.kt` 中的 `baseUrl` 即可切换域名。

当前只接入公开 GET 接口，登录、写操作和受保护接口需要在合法会话下补充鉴权层。
