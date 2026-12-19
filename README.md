<h1 align="center">Audio Recorder AR · 2.6.0</h1>

<p align="center">
  基于 <a href="https://github.com/Dimowner/AudioRecorder">Dimowner/AudioRecorder</a> <b>v2.5.0</b> 的定制分支<br>
  <a href="https://github.com/Enoogo/audio-recorder/releases/download/2.6.0/AudioRecorder-ar-2.6.0.apk">下载 2.6.0 APK</a> · Material 3 · 微信分享 · 快捷设置磁贴
</p>

<p align="center">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3ddc84?style=flat-square">
  <img alt="targetSdk 37" src="https://img.shields.io/badge/targetSdk-37-3ddc84?style=flat-square">
  <img alt="package" src="https://img.shields.io/badge/package-com.enoogo.ar-e8463f?style=flat-square">
  <img alt="license" src="https://img.shields.io/badge/license-Apache--2.0-blue?style=flat-square">
</p>

---

## 目录

- [这一版新增了什么](#这一版新增了什么)
- [安装](#安装)
- [使用](#使用)
- [它是怎么工作的](#它是怎么工作的)
- [代码改动清单](#代码改动清单)
- [从源码构建](#从源码构建)
- [兼容性与已知限制](#兼容性与已知限制)
- [许可与致谢](#许可与致谢)

---

## 这一版新增了什么

- **分享至微信**。在首页或录音列表点单条录音的「⋮」。当前用户下的微信支持文件分享时，菜单会显示「分享至微信」。点击后在微信中选择收件人。
- **系统分享**。「分享」保留系统分享面板，并提供音频和通用文件两种匹配方式。多选时会为每个附件提供临时只读权限。某些微信版本仅支持单个文件，此时请逐条分享。
- **Material Design 3**。录音控制区、播放进度条、录音列表、设置与对话框统一使用 Compose Material 3，支持浅色、深色和 Android 12 以上的动态配色。升级后统一使用新版界面，移除了隐藏的旧版界面切换入口。
- **Material Symbols Rounded**。界面、启动图标、通知、小部件和磁贴使用同一套图标。

### 快捷设置磁贴

| 能力 | 说明 |
| --- | --- |
| **一键录音磁贴** | 下拉快捷设置，点一下磁贴立即开始录音，再点一下停止并保存 |
| **状态图标** | 空闲时显示麦克风，录音时显示停止符号 |
| **完全复用 App 设置** | 录音仍由 App 自己的录音服务创建，格式、采样率、码率、声道、音源、命名规则、存储目录全部取自 App 内设置，磁贴不做任何覆盖 |
| **可与原版共存** | 包名改为 `com.enoogo.ar`，桌面名称显示为 **Audio Recorder AR**，官方版（`com.dimowner.audiorecorder`）可以同时安装，互不影响 |
| **状态实时同步** | 无论录音是从磁贴、桌面小部件、通知栏还是 App 内发起的，磁贴图标与文字都会同步更新 |
| **锁屏也能用** | 透明入口 Activity 声明了 `showWhenLocked`，锁屏状态下点磁贴同样可以开始录音 |

## 安装

> 目标设备：Pixel 9a（Android 15 / 16）。理论支持 Android 8.0（API 26）及以上。

1. **安装 APK**：把 `AudioRecorder-ar-2.6.0.apk` 传到手机，点击安装；系统提示「未知来源」时允许本次安装。
   装好后桌面上会出现 **Audio Recorder AR**（与原版同名图标不同名，方便区分）。
   本版沿用 2.5.0 的包名和签名，可直接覆盖安装。请勿先卸载，以免丢失私有目录内的录音。
2. **先打开一次 App**：完成初始化设置（录音格式、存储位置等）。这些设置就是磁贴录音时使用的配置。
   > 如果你需要「系统音频」录音，第一次请先在 App 内录一次，按提示授予屏幕录制权限；磁贴录制系统音频时同样会弹出该授权框。
3. **添加磁贴**：

<p align="center">
  <img src="docs/img/add-tile.png" alt="三步添加磁贴" width="100%">
</p>

4. **首次点击磁贴**：会弹出麦克风权限请求（以及 Android 13+ 的通知权限），允许一次即可。

## 使用

- **开始录音**：下拉快捷设置 → 点「录音」磁贴。面板收起，状态栏出现录音通知，磁贴变为「停止」。
- **停止录音**：再次下拉 → 点「停止」磁贴；也可以直接点通知里的停止按钮。
- **录音文件在哪**：默认保存在 App 私有目录

  ```
  /sdcard/Android/data/com.enoogo.ar/files/Music/records/
  ```

  如果希望文件出现在公共音乐目录，请在 App 设置里把存储位置改为公共目录（需要授予存储权限）。
- **录音名称**：沿用 App 设置中的命名格式，例如 `2026-12-07_09-41-12`。
- **长按磁贴**：由系统打开磁贴设置，可进入应用信息。

## 它是怎么工作的

<p align="center">
  <img src="docs/img/flow.png" alt="点击磁贴后的调用流程" width="100%">
</p>

四个组件，各管一段：

| 组件 | 作用 |
| --- | --- |
| `RecordTileService` | 磁贴本体。判断当前是否在录音：未录音则拉起透明入口，录音中则下发停止命令 |
| `TransparentRecordingActivity` | 零像素 Activity。**为什么需要它**：Android 14 起，麦克风类型的前台服务必须在 App 处于前台（对用户可见）时启动；快捷设置面板展开时 App 在后台，直接 `startForegroundService()` 会抛 `ForegroundServiceStartNotAllowedException`。这个透明 Activity 让 App 获得短暂的前台身份，随后立即 `finish()`，用户看不到任何界面。它同时负责首次的权限申请与「系统音频」授权 |
| `AudioRecordingService`（v2）/ `RecordingService`（旧版） | 真正的录音服务。磁贴只是触发它，因此录音行为与从 App 内录音完全一致，所有设置原样生效 |
| `RecordingTileState` | 进程内状态总线（`StateFlow<Boolean>`）。两个录音服务在开始/结束时写入，磁贴读取并订阅，保证图标与真实状态一致 |

几个设计取舍：

- **不在磁贴里直接录音**。磁贴只做触发，录音会话永远由 App 的录音服务创建，这样「用 App 里的设置录音」是结构性保证，而不是靠代码同步两套参数。
- **停止不需要界面**。服务已经在运行，向它投递一条 `ACTION_STOP_RECORDING` 启动命令即可，走的是通知栏停止按钮同一条收尾逻辑（补齐时长、写入标签、更新数据库）。
- **状态不落盘**。录音不可能比进程活得更久，因此状态只存在内存里，进程重启即视为未录音，避免出现「磁贴显示录音中但服务已死」的假状态。

## 代码改动清单

新增：

| 文件 | 说明 |
| --- | --- |
| `app/src/main/java/com/dimowner/audiorecorder/v2/app/RecordingShare.kt` | 共享文件 URI、音频类型映射、微信和系统分享 |
| `app/src/main/java/com/dimowner/audiorecorder/app/tile/RecordTileService.kt` | 磁贴服务：点击分发、图标/文案更新、状态订阅 |
| `app/src/main/java/com/dimowner/audiorecorder/app/tile/RecordingTileState.kt` | 进程内录音状态总线 |
| `app/src/main/res/drawable/ic_tile_rec.xml` | 磁贴图标（空闲）：Material Symbols Rounded · mic |
| `app/src/main/res/drawable/ic_tile_stop.xml` | 磁贴图标（录音中）：Material Symbols Rounded · stop_circle |
| `docs/img/*.png` | 本文档使用的示意图 |

修改：

| 文件 | 改动 |
| --- | --- |
| `app/src/main/AndroidManifest.xml` | 注册 `RecordTileService`（`BIND_QUICK_SETTINGS_TILE` + `QS_TILE` intent-filter）；为 `TransparentRecordingActivity` 增加 `android:showWhenLocked="true"` |
| `app/src/main/java/.../v2/audio/AudioRecordingService.kt` | 新增 `stopService(context)`；开始录音、`stopForegroundService()`、`onDestroy()` 时写入 `RecordingTileState` |
| `app/src/main/java/.../app/RecordingService.java` | 新增 `stopService(context)`；开始/停止/销毁时写入 `RecordingTileState`；补充 `onDestroy()` |
| `app/src/main/res/values/strings.xml`、`values-zh/strings.xml` | 磁贴标题、副标题、无障碍描述（中英文） |
| `app/build.gradle.kts` | `applicationId` 改为 `com.enoogo.ar`（debug 版为 `com.enoogo.ar.debug`），`versionName` 改为 `2.6.0-ar1` |
| `settings.gradle.kts` | 移除 `foojay-resolver-convention` 插件（它只为按需下载 JDK，本地已有 JDK 时无必要，且该插件需要访问 Gradle 插件门户） |

## 从源码构建

环境要求：

- 构建 APK 需要 JDK 17 或更高版本。运行 Android 17（API 37）的 Robolectric 测试需要 JDK 21 或更高版本。
- Android SDK：**Platform 37**、**Build-Tools 36.0.0 / 37.0.0**
- Gradle 使用仓库自带的 wrapper（9.7.1）

```bash
# 1. 指向你的 SDK
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. 构建（release 渠道，使用仓库内 debug keystore 签名）
./gradlew :app:assembleReleaseConfigRelease

# 3. 产物
# app/build/outputs/apk/releaseConfig/release/app-releaseConfig-release.apk
```

国内网络如果访问 Maven Central 或 Google Maven 较慢，可以在 `~/.gradle/init.gradle` 中加入镜像（放在最前面即可）：

```groovy
beforeSettings { settings ->
    settings.pluginManagement.repositories {
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
    }
    settings.dependencyResolutionManagement.repositories {
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
    }
}
```

> 签名说明：本仓库 `releaseConfig` 渠道使用 `app/key/debug/debug.keystore`（别名 `androiddebugkey`）。这是上游的默认配置，便于直接安装测试；如果要正式分发，请替换为你自己的签名。

## 兼容性与已知限制

- **系统版本**：minSdk 26（Android 8.0），targetSdk 37。磁贴 API 自 Android 7.0 起可用。
- **Android 14+ 的后台限制**：这也是引入透明入口 Activity 的原因；如果你在极少数深度定制 ROM 上遇到「点击无反应」，请检查系统是否禁止了后台弹出界面（部分国产 ROM 的「后台弹出界面」权限）。
- **磁贴标题长度**：Android 10 起磁贴支持副标题；Android 8.x / 9 只显示图标与清单中的默认标题「录音」。
- **与官方版数据不互通**：包名不同意味着两者是独立应用，录音文件、设置、数据库各自独立。想迁移历史录音，可在 App 内用「导入」功能。
- **系统音频录音**：需要每次会话的屏幕录制授权（Android 系统限制），磁贴会代为弹出授权框；取消授权则不会录音。
- **APK 签名**。仓库中的调试密钥是公开的，签名本身无法证明来源。请从本仓库的 Release 下载，并核对发布页中的 SHA-256。

## 许可与致谢

- 图标取自 Google [Material Symbols Rounded](https://developers.google.com/fonts/docs/material_symbols)，采用 Apache License 2.0。项目将 SVG 转为 Android 矢量资源并调整尺寸、色彩和方向。

- 本项目基于 [Dimowner/AudioRecorder](https://github.com/Dimowner/AudioRecorder) v2.5.0，遵循 **Apache License 2.0**，见 [LICENCE](LICENCE)。
- 原始英文 README 保留在 [README-upstream.md](README-upstream.md)。
- 感谢 Dmytro Ponomarenko 及所有贡献者做出这样一款干净、无广告的开源录音机。

## ⭐ Star History

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/Enoogo/audio-recorder/reposcope/assets/reposcope/star-history-dark.svg" />
  <source media="(prefers-color-scheme: light)" srcset="https://raw.githubusercontent.com/Enoogo/audio-recorder/reposcope/assets/reposcope/star-history.svg" />
  <img alt="Star History Chart" src="https://raw.githubusercontent.com/Enoogo/audio-recorder/reposcope/assets/reposcope/star-history.svg" />
</picture>
