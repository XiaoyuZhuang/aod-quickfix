# AOD QuickFix

在不支持常亮全屏 AOD 的荣耀设备上，尝试通过修改系统参数，一键开启常亮全屏 AOD。

<p align="center">
  <a href="https://github.com/XiaoyuZhuang/aod-quickfix/releases/latest">
    <img src="https://img.shields.io/github/v/release/XiaoyuZhuang/aod-quickfix?display_name=tag&logo=github" alt="Latest release">
  </a>
  <a href="https://github.com/XiaoyuZhuang/aod-quickfix/actions/workflows/release.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/XiaoyuZhuang/aod-quickfix/release.yml?branch=main&label=build&logo=githubactions" alt="Build status">
  </a>
  <img src="https://img.shields.io/badge/Android-6.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 6.0+">
</p>

## 功能

- **权限状态：** 检查是否已获得 `WRITE_SECURE_SETTINGS` 系统设置写入权限。
- **ADB 命令复制：** 一键复制授权命令，不需要手动输入包名。
- **当前数值：** 读取并显示 `aod_display_mode` 当前值。
- **一键设置：** 将 `aod_display_mode` 写入为 `1`，并重新读取结果进行验证。
- **简洁界面：** 纯黑背景、白色文字和绿色操作按钮。
- **系统安全区域：** 正常避开顶部状态栏和底部系统导航区域，不遮挡系统状态信息。
- **轻量与隐私：** 不申请网络权限、不收集数据、不运行后台常驻服务。

## 下载

前往 [Releases](https://github.com/XiaoyuZhuang/aod-quickfix/releases/latest) 下载最新 APK。

## 安装与授权

### 1. 安装 APK

在手机上下载并安装 Release 中的 `AOD-QuickFix-v1.0.0.apk`。

### 2. 开启 USB 调试

在 Android 手机的开发者选项中开启 USB 调试，然后使用 USB 数据线连接电脑，并允许这台电脑进行调试。

### 3. 执行 ADB 授权命令

在应用中点击 **复制 ADB 命令**，然后在电脑的 CMD 或 PowerShell 中执行：

```bash
adb shell pm grant com.xiaoyu.aodquickfix android.permission.WRITE_SECURE_SETTINGS
```

如果电脑提示找不到 `adb`，请先安装 Android SDK Platform-Tools，并在 Platform-Tools 目录打开终端。

### 4. 设置参数

回到手机应用，点击刷新，确认权限状态显示为已授权，然后点击 **一键设定为 1**。应用会重新读取参数，并显示实际写入结果。

该授权通常在设备重启后仍然保留；如果卸载应用后重新安装，需要再次执行 ADB 授权命令。

## 从源码构建

### 环境要求

- JDK 17
- Android SDK Platform 35
- Android SDK Build-Tools 35.0.0
- Gradle 8.9

### 构建 Debug APK

在仓库根目录执行：

```bash
gradle --no-daemon assembleDebug
```

APK 输出路径：

```
app/build/outputs/apk/debug/app-debug.apk
```

也可以使用 Android Studio 打开本仓库，并使用上述 Android SDK 与 Gradle 版本进行同步和构建。

## 自动构建与 Release

发布新版本时，先更新 `app/build.gradle.kts` 中的 `versionCode` 和 `versionName`，然后在源码提交后创建并推送版本标签，例如：

```bash
git tag v1.0.1
git push origin v1.0.1
```

GitHub Actions 会自动编译 APK，并将其发布到对应版本的 GitHub Release。最新安装包始终可以从 [Releases 页面](https://github.com/XiaoyuZhuang/aod-quickfix/releases/latest) 获取。

## 兼容性说明

- 本应用修改的是 Android `Settings.Secure` 中的 `aod_display_mode`，将其设为 `1`。
- 该参数是否生效取决于荣耀设备型号、MagicOS 版本及系统固件实现；不能保证所有荣耀机型都支持常亮全屏 AOD。
- 如果应用显示写入成功但息屏效果没有变化，可能是当前系统版本不再使用该参数，或还有其他厂商限制。
- 本应用不需要 Root，但必须通过 ADB 授予 `WRITE_SECURE_SETTINGS` 权限。

## 权限与隐私

应用仅声明 `WRITE_SECURE_SETTINGS` 权限，不包含网络权限，不会向服务器发送设备信息或使用记录。ADB 授权由 Android 系统执行，应用本身不会尝试提权。

## 签名说明

Release 使用 Android Debug 签名构建。不同 CI 构建之间签名可能不同；如果安装新构建时提示签名不一致，需要先卸载旧版本再安装。
