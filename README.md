# 密码本

密码本是一款完全离线、只在本机保存数据的密码管理 App：用主密码加密保险库，按分类保存账号和密码，支持搜索、排序、指纹解锁、备份导入导出和多种主题。

- 应用名：密码本（English：Password Book）
- 版本：1.6.02（versionCode 77）
- 包名：`com.xingxi.passwordbook`
- 系统要求：Android 9 及以上（minSdk 28）
- 网络权限：无
- 本仓库只包含当前发布的普通版。

## 界面预览

以下为界面预览，使用示例数据：

| 主界面 | 暗夜蓝 | 暖纸 |
| --- | --- | --- |
| ![主界面](screenshots/01-main.png) | ![暗夜蓝](screenshots/02-night.png) | ![暖纸](screenshots/03-warm-paper.png) |

## 功能

- 保存分类、名称、账号、密码和备注；可按分类筛选、搜索名称、按时间或名称排序。
- 用主密码解锁；主密码用 PBKDF2-HMAC-SHA256（600,000 次迭代）派生密钥，记录用 AES-256-GCM 加密。
- 可选指纹解锁；离开应用立即锁定，前台 5 分钟无操作自动锁定。
- 密码本成功复制后自动清空剪贴板；截屏、录屏和最近任务预览默认被拦截。
- 支持导出、导入加密备份；备份文件损坏时可从备份恢复。导入时如果备份密码与当前主密码相同，会保留当前加密密钥和指纹解锁；只有备份密码不同才需要重新启用指纹解锁。
- 5 套主题、中英文界面、20 组桌面图标和名称预设。
- 关于页版本号、作者两行右侧居中有一枚 64dp 的小圆猫头像。
- 应用没有网络权限，数据留在本机应用私有目录，不设账号，不做云同步。

## 安装

1. 下载本仓库的 [`apk/密码本.apk`](apk/密码本.apk)。
2. 如果手机提示，允许当前文件管理器安装未知来源应用。
3. 点击 APK 安装。首次打开后设置主密码；忘记主密码无法找回，请提前导出备份。
4. 已安装同一签名旧版普通版时，可以直接覆盖安装，原有数据保留。

如果你下载的是源码 ZIP，里面不包含 APK；安装包单独在交付文件或 GitHub 仓库的 `apk/` 目录。

## 需要的权限

| 权限 | 用途 |
| --- | --- |
| `android.permission.USE_BIOMETRIC` | 可选；使用系统指纹验证解锁，不授权时不使用指纹 |

密码本不申请 `INTERNET` 权限，也不申请存储、相机或位置权限。

## 从源码构建

环境：JDK 17、Android SDK Platform 35、Android SDK Build-Tools 35.0.0。工程使用 Android Gradle Plugin 8.7.3 和 Gradle Wrapper 8.9。

```bash
# 在项目根目录；Android Studio 会自动生成 local.properties
./gradlew :app:assembleDebug
# 输出：app/build/outputs/apk/debug/app-debug.apk
```

发布版需要自己提供签名密钥，不要把密钥和口令提交到仓库：

```bash
cp keystore.properties.example keystore.properties
# 编辑 keystore.properties，填入自己的 .jks 路径、口令和别名
./gradlew :app:assembleRelease
```

仓库里的 `apk/密码本.apk` 是作者签名的普通版；源码包不包含签名密钥。

## 源码结构

- `app/src/main/java/com/xingxi/passwordbook/`：主界面、加密保险库、备份和语言文案
- `app/src/main/res/`：图标、主题预览、布局用资源和字符串
- `screenshots/`：README 的界面预览

## 数据和备份

密码本只在本机工作，没有账号和云同步。卸载应用或清除应用数据会删除本机记录；请用“设置 → 导出本应用备份”保存加密备份，并把备份文件和主密码分开保管。

---

## English

Password Book (密码本) is a fully offline Android password manager. The vault is encrypted with a master password (PBKDF2-HMAC-SHA256, 600,000 iterations; AES-256-GCM) and supports categories, search, sorting, fingerprint unlock, encrypted backup export/import and multiple themes. Importing a backup with the same password keeps the current encryption key and fingerprint unlock. The UI is Chinese/English bilingual, and a 64dp cat avatar sits to the right of the version and author lines on the About page. The app requests no network permission.

- Package: `com.xingxi.passwordbook` · Android 9+
- Download: [apk/密码本.apk](apk/密码本.apk)
