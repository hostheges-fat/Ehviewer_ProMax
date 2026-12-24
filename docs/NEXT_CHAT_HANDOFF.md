# 最新接力检查点 — 2026-12-23（深度工作协议已纳入仓库）

# 当前续接记录 — 2026-12-23（Biometric 1.4.0-alpha05）

- Forge run `51279565525` 已确认 `1.4.0-rc01` AAR 同样声明 minSdk 24，不能用于保留本项目 minSdk 23 的正式包。
- AndroidX 官方 1.4.0-alpha05 发布记录明确将库默认 minSdk 调整为 API 23；本项目现切换至 `androidx.biometric:biometric:1.4.0-alpha05` 以保留 API 23 安装门槛。
- 当前 app release `minifyEnabled false`，因此 RC01 专门针对 R8 在 API 28 以下剥除回调的问题不在此变体生效路径；仍须依实际 Forge 构建确认 API 37 编译、Manifest 合并和 APK 安装元数据。
- 不修改 app 的 minSdk，不使用 `tools:overrideLibrary`。
- 最新产品源码提交：`fc864abe321d00f0303f147acbfdde161686769c`；还未有该 SHA 的构建结果。

# 当前续接记录 — 2026-12-23（Biometric minSdk 23 兼容版）

- 上次 Forge run `51279047058` 已通过 Kotlin/Java 编译与资源合并，Manifest merger 最终失败，根因是 AndroidX Biometric `1.4.0` 的 AAR 声明 `minSdkVersion 24)，与本项目要求保留的 `minSdk 23` 不兼容。
- 不提高应用 minSdk，不用 `tools:overrideLibrary` 强行绕过检查，以免破坏 Android 6.0 / API 23 的安装兼容性。
- 已切换为 `androidx.biometric:biometric:1.4.0-rc01`：官方 1.4.0 发布说明确认 RC 包含 `compileSdk 37` 且 API 28 以下的 FingerprintManager 回调 R8 修复；1.4.0-alpha05 起官方将该库默认 minSdk 调整为 API 23，RC 未记录提高 minSdk 的变更。新版本实际 Manifest 仍待 Forge 验证。
- 继续保留 `BiometricPrompt` / `BIOMETRIC_STRONG` 及 app lock 图案逻辑。发布构建必须再次验证 minSdk 23 能与 RC AAR 合并。
- 当前最新产品提交：`9825d38e351807415f7f90dc6a376f1d2e3238db`；尚未生成新 APK。

# 当前续接记录 — 2026-12-23（资源格式兼容修复）

- 最新产品源码提交：`f8f0e4a72b8ca7772d7797325b96c116bd74f121`。
- Forge run `51277400877` 已通过 Kotlin/Java 编译阶段，但 Android 资源合并发现多语言字符串使用非位置参数（例如 `%1s`、`%s ... %s`），AAPT 因此拒绝打包。
- 已统一修正 `scene_download_title`、`scene_download_title_new` 与 `wifi_server_opened` 的格式占位符：按原顺序改为 `%1$s` / `%2$s`。涉及默认英文、简体/繁体中文、日语、德语、西班牙语、韩语、泰语等资源。
- 文案、参数顺序和运行行为没有改变；修改只让 Android 格式字符串声明明确，避免资源合并阶段报错。
- 当前 Biometric 依赖保持稳定版 `1.4.0`；API 37 移除平台 FingerprintManager 的安全页兼容实现仍然保留。
- 本次资源修复尚未经过新 Forge Release 运行；必须继续完成 signed Release、包名/114版本、固定证书和 SHA-256 验证，不能把上次资源失败的 run 当成 APK。
- PR #1 仍 open / Draft / unmerged。

# 当前续接记录 — 2026-12-23（Biometric 1.4.0 稳定版与 API 37 兼容）

- 最新源码提交：`66cb5f9c973c772e3030a61e665d70d2a2e182b2`。
- Android API 37 编译已确认移除了 `android.hardware.fingerprint.FingerprintManager`；原安全页平台 API 已迁移为 AndroidX `BiometricManager` / `BiometricPrompt`，继续保留图案锁、原指纹启用偏好键、解锁成功后的原 Scene 流程。
- 生物识别检测与提示现在使用相同的 `BIOMETRIC_STRONG` 门槛；认证取消不会误显示不可恢复错误。提示的英文与简体中文副标题已补齐，Scene 暂停/销毁会取消提示并清理引用。
- Android 官方于 2026-12-15 发布 AndroidX Biometric 1.4.0，并明确经典 BiometricPrompt 实现继续兼容。项目原依赖 `1.2.0-alpha01` 太旧，已更新至稳定 `1.4.0`，以跟进最新系统的安全提示兼容实现。
- Forge run `51277242241` 使用先前源码 SHA `af819368229015bcbb87347e742872cce609ab73`，此前状态为 queued；该 SHA 尚使用 Biometric 1.2.0-alpha01。最新依赖 1.4.0 已提交在本节 SHA，必须由后续 Forge Release 编译验证。
- 最新目标仍为 `ehviewer.pro.max` / `2026.12.23.13.00` / versionCode 114；签名密钥、期望证书指纹、Release 变体和旧版 113 APK 均不变。
- 此 checkpoint 没有 APK 成品或编译通过结论；必须继续 Release 构建、读取 Kotlin/Java/R8/资源错误并修复，直至元数据、签名、哈希与 artifact 全部验证。
- PR #1 继续保持 open / Draft / unmerged。

# 当前续接记录 — 2026-12-23（瓷白花笺继续开发）

## Release 114 验证结果 — 2026-12-23

- Forge Release run `51277242241`：success；源代码 SHA `af819368229015bcbb87347e742872cce609ab73`；真实执行 `:app:assembleAppReleaseRelease` 成功。
- API 37 / Build Tools 37.0.0 安装、JDK21、固定签名材料准备、Release 编译、包元数据校验、固定证书校验、provenance 生成和 artifact 上传全部成功。
- APK: `app-appRelease-release.apk`，34,104,401 bytes；包名 `ehviewer.pro.max`；版本 `2026.12.23.13.00`；versionCode `114`；compileSdk 37 / Android 17；非 debuggable 校验通过。
- Forge `apksigner verify --verbose --print-certs` 通过；证书 SHA-256 与 Forge 受保护的 owner-pinned `EXPECTED_SIGNING_CERT_SHA256` 一致。构建流水线与已验收 version-113 使用同一固定签名身份配置。
- APK SHA-256：`6f82dee27badf2274101bcd7a3b4bd4ace52db8f734643842a6b50472e8e5aae`。下载后的 Artifact provenance 中该值与本地重新计算结果一致；APK ZIP 完整性检查通过。
- Artifact ID `17638134272`；artifact SHA-256 `88f260e21d344ddef8590109480e2d82727f25ad133a43cc6cfbe6df59b375d6`；run: https://github.com/hostheges-fat/Ginnungagap-Forge/actions/runs/51277242241
- Forge pin 保持在产品源码 SHA `af819368229015bcbb87347e742872cce609ab73`；版本 114 APK 已构建，不代表已在 HONOR GT Pro 完成覆盖安装。
- 仍需真机验证从版本 113 原位更新、账户/Cookie/收藏/历史/下载数据保留，以及抽屉/详情动效观感；不可声称这些设备项目已通过。PR #1 继续保持 Draft / open / unmerged。


- 当前源码工作分支：`codex/ehviewerpromax-ui-20261222`；本节写入前最新源码提交：`7fad0f3d575fd223de433e2ce0f38946bfe094ed`。
- PR #1 继续保持 open / Draft / unmerged。
- `PetalDrawer.kt` 的分类选中条现为 400ms `PetalSpring`，与 HTML 样板 pop 曲线和时长一致；滚动菜单时高亮块同步扣除实际滚动距离，避免滚动后高亮与菜单项错位。现有导航 ID、Scene 路由和数据加载均未改。
- Release run `51276307774`（源码 SHA `f2c447f8aac78c7128bcacb9eefadddd87a932db`）已成功安装 SDK、读取签名材料，但 Java 编译失败。具体失败原因是 Android API 37 的 `android.jar` 已移除 `android.hardware.fingerprint.FingerprintManager`；旧代码在 `SecurityScene.java` 和 `SetSecurityActivity.java` 引用了它。
- Forge run `51276562100` 使用源码 SHA `a091d1d39b17cba0beac20a553b646ef0509703f`，在本节更新时仍处于 Gradle build 阶段；该 SHA 仍包含上述旧平台指纹 API，不作为交付候选。
- 已将安全页指纹调用迁移为 AndroidX `BiometricManager` / `BiometricPrompt`，用强生物识别认证取代已从 API 37 SDK 移除的平台类；图案锁逻辑、图案设置偏好键和现有启用开关保留。英文和简体中文都新增系统认证提示副标题；提示回调与 Scene 销毁时清理引用。
- 上述最新安全兼容修复截至 `7fad0f3d575fd223de433e2ce0f38946bfe094ed` 仅完成源码读回，**尚未通过 Android Release 编译**。需将 Forge pin 更新到该 SHA，并检查真实 Release 编译、APK 元数据、固定签名证书、哈希和 Artifact；失败后必须读日志修复再重跑。
- 版本仍为 `ehviewer.pro.max` / `2026.12.23.13.00` / versionCode `114`。Forge 签名身份和 version-113 已验收 APK 不变；尚无 version-114 APK。
- 不把源码检查或 Debug 替代 Release；无 HONOR GT Pro 实机回归证据时，不声称覆盖安装及账户/Cookie/收藏/历史/下载保留已通过。


> 本节优先于下方历史记录。新话题先读根目录 `AGENTS.md`、`docs/DEEP_WORK_PROTOCOL.md`、本文件，再核对 GitHub 实时状态。不要沿用旧记录里的 HEAD 或构建状态。

## 当前工程状态

- 源码仓库：`hostheges-fat/Ehviewer_ProMax`
- 工作分支：`codex/ehviewerpromax-ui-20261222`
- 本轮续接前的 UI 基线提交：`b50231e50cc43257c6fdc4496f619a69c183fb88`；之后最新动效微调提交：`4434947255b1905bc6080b5a7649867b73ea2805`。
- 本轮新增深度工作协议：`docs/DEEP_WORK_PROTOCOL.md`，提交 `3441acae8e02a09a320f6c196c04c63f1342ca56`
- 根目录 `AGENTS.md` 已新增每轮强制遵循该协议的规则，提交 `fd4c933d7dcc4114b5864c6d6f3d11246fe3a1d0`
- PR #1：open / Draft / unmerged；未经用户明确授权不得合并。
- 目标设备：HONOR GT Pro / Android 17；简体中文。
- 目标版本：包名 `ehviewer.pro.max`，版本名 `2026.12.23.13.00`，versionCode `114`。

## Compile diagnosis and fixes — 2026-12-23

- Exact signed Release run `51274777505` compiled source SHA `9ed85cbd75d57df498c849f9d0a3a545987bacfa`; SDK install and signing-secret preparation passed, Kotlin compilation failed.
- Compiler diagnostics identified four source issues:
  - `PetalDrawer.kt`: multiplication of `Int` by `Dp` was invalid. It now multiplies the numeric dp count first and converts the result with `.dp`; the 400ms PetalSpring indicator curve remains unchanged.
  - `PetalHomeHeaderView.kt`: `ComposeView` is final and cannot be subclassed. The custom XML view now extends `FrameLayout` and owns a full-size `ComposeView`, preserving the public `updateHeader` and `setAccentColor` methods used by Java.
  - `PetalHomeHeaderView.kt`: animation APIs were imported from the wrong packages. `animateColorAsState` and `animateFloat` imports are corrected.
  - `GalleryListSceneDialog.kt`: removed an explicit import of the internal `weight` extension; Compose Row/Column scopes provide the intended scope extension at its call sites.
- Fix commits: `189d5849c2f84240df9f2a9742920dfd650c4eab`, `560b26b23e700d0306bc7def36489e03286d2088`, `aacc5c056adcf18661b2f3748c36b778ec1756db`.
- Read-back confirms all four fixes are present. These changes have not yet passed a new Android compile; do not describe the candidate as buildable until the next Forge Release run finishes package and signing verification.
- Forge run `51274777505` used the corrected API 37.0 SDK package and reached Kotlin compilation; the source compile failures are now addressed at the working branch head.
- Latest source HEAD after these fixes: `aacc5c056adcf18661b2f3748c36b778ec1756db`. PR #1 remains open / Draft / unmerged.

## 构建修复记录 — Android 17 API 37.0 SDK 包名

- 首次 Forge Release run `51273521363` 在安装 Android SDK 时停止，尚未执行 Gradle 编译；日志明确显示 `platforms;android-37` 不存在。
- 核实 Android 17 的实际 SDK 平台包名是 `platforms;android-37.0`，Build Tools 包名仍为 `build-tools;37.0.0`。
- Forge 的 `.github/workflows/ehviewer-release.yml` 已修正为安装 `android-37.0` 并检查 `android.jar`、`aapt`、`apksigner`；尚待下一次正式签名构建验证。
- 本次仅修复构建环境包名，不降低 app 的 `compileSdk 37`，也未改业务代码或正式签名材料。
- 重跑前 source SHA 会因本 handoff 记录而更新；version 114、包名及 Release 签名校验要求保持不变。

## Release 编译诊断修复 — 2026-12-23

- Forge Release run `51275626970` 已实际执行到 Kotlin 编译阶段，失败根因是 `PetalDrawerState` 的 Kotlin 属性 setter 与同名显式方法生成相同 JVM 签名（`setSelectedItem(I)V`、`setDrawerOpen(Z)V`）。
- 已将显式方法改名为 `updateSelectedItem` / `updateDrawerOpen`，并同步修改 `MainActivity.java` 的全部调用点；这是编译层修复，不改变抽屉状态与导航行为。
- 修复提交：`678758afad3aa27315d7981d0a05c7e42c656922`（PetalDrawer）与 `85660afbaecd3177c882522bd1f92698a894a45d`（MainActivity；当前分支 HEAD）。
- 当前需将 Forge 的 `.ehviewer-release-revision` 指向本记录更新后的最新源码 HEAD，重新执行完整签名 Release。此前失败的 `51275626970` 未产出 APK。
- `PetalHomeHeaderView.kt` 的动画 import 修正已包含在此前源提交；当前这轮失败日志未报告该文件错误，新的构建需再次确认全量 Kotlin 编译通过。

## 当前续接记录 — 2026-12-23（侧栏选中动效对齐）

- 最新源码提交：`4434947255b1905bc6080b5a7649867b73ea2805`。
- 对照 `ehviewer-motion-demo.html` 注释与 CSS：选中条要求 400ms 的 `pop=cubic-bezier(.2,1.35,.4,1)`；此前 Android 版本误用了 260ms 的非回弹 `PetalEase`。
- `PetalDrawer.kt` 已改为 `tween(400, easing = PetalSpring)`，匹配样板回弹曲线与时长；仅改变选中条位置动画。
- `MainActivity.onSelect`、`onNavigationItemSelected`、原 Scene 路由及分类数据加载保持不变；没有把 UI 动效引入业务层。
- 已从 GitHub 读回新文件并核验改动只命中选中指示器参数。此改动尚未 Android 编译、APK、帧率或 HONOR GT Pro 实机验证。
- Forge Release pin 仍为 `c45df7dcd075623737ebea4fc335657bd74e4919`；不为未验收视觉候选启动正式签名 Release。
- PR #1 仍 open / Draft / unmerged。

## 新增的 UI 实现（仅源码读回，尚未编译验证）

- 抽屉分类指示器改为 260ms `PetalEase`，消除旧弹簧过冲；导航 ID 和原点击处理保留。
- AMOLED 抽屉使用纯黑背景和近黑表面。
- 画廊列表卡片调整封面比例、内边距、标题间距和分类圆角标签，继续沿用原数据、分类色、图片加载与点击逻辑。
- 详情封面特效增加 1150ms 的光带/射线/粒子/光环时序，以及持续的封面内全息光带和星点闪烁；临时硬件位图副本在异常时也会回收。
- 首页 Hero 增加轻微缩放和位置漂移。
- 标签长按菜单从旧 AlertDialog 改为 Compose Petal 风格底部操作面板；定义、添加过滤、复制、已登录时的关注/隐藏订阅动作仍然连接原有处理函数。
- 关键提交：`9fac2befdb1181da44237623587ae5918915e693`（封面环境光效）、`102ed6b6dc7c265b9ab6238450641aa7bfd05203`（标签操作面板）、`5d6ccaec321dacf9ea1867467e465936fb202ab4`（Hero 漂移）、`b50231e50cc43257c6fdc4496f619a69c183fb88`（详情光效时间修正）。
- 以上改动均已从 GitHub 读回核对；**没有** Android 编译、APK、运行截图或 HONOR 真机回归结果。不可声称通过测试。

## 思考与工作方法（每轮强制）

- 方法来源：`richards199999/Thinking-Claude` 的自适应深度分析、问题拆解、多假设比较、证据核对、错误修正、知识综合、模式识别、进度追踪和递归验证。
- 上游 README 已声明项目退役；本项目只吸收其思考协议，不复制浏览器扩展。
- 每轮遵循 `docs/DEEP_WORK_PROTOCOL.md`：理解 → 建模 → 多方案 → 取证 → 决策 → 执行 → 验证/反证 → 综合 → 交付。
- 对用户提供结论、关键证据、方案取舍、置信度、未验证事项和风险；不输出私有逐字思维独白或内部草稿。分析深度按任务风险和复杂度调整。
- 复杂任务必须交叉核对、考虑反例和边界条件；简单任务快速完成，但不能降低事实标准。

## 构建通道（不可更改）

- 所有 Ehviewer Android 构建与测试只放在公开仓库 `hostheges-fat/Ginnungagap-Forge`。
- 绝不能在源码 Fork `Ehviewer_ProMax` 的 Actions 里构建或测试。
- 正确工作流：Forge 的 `.github/workflows/ehviewer-release.yml`；`.github/workflows/build-and-test.yml` 面向另一项目的 `ASGARD/build.gradle.kts` 结构，不适用于本项目。
- Forge 的 `.ehviewer-release-revision` 仍固定为已验收版本 113 源码 `c45df7dcd075623737ebea4fc335657bd74e4919`。当前视觉候选还未完成验收，不要提前移动 Release pin。
- Forge Release 工作流按固定签名证书核验，构建 `:app:assembleAppReleaseRelease`，验证包名、版本、versionCode、非 debuggable、签名指纹并生成 SHA-256。
- 之前源码 Fork 的 Actions run `51265341293` 是 `action_required` 且没有 jobs；不得再用它做构建，也不要再让用户去批准那个 Fork workflow。
- 当前仍无 version 114 APK、无签名/哈希检查、无视觉截图、无覆盖安装和账户/Cookie/收藏/历史/下载保留测试。

## 新话题的直接接力顺序

1. 读取 `AGENTS.md`、`docs/DEEP_WORK_PROTOCOL.md`、本 handoff 和 `ehviewer-motion-demo.html`；核验源码分支、PR #1、Forge pin 与工作流实时状态。
2. 从现有代码和 HTML 样板继续做视觉映射；逐屏推进，不重写业务层，不再重复需求整理。
3. 对新改动进行针对性复核，重点检查 Compose API、Android 生命周期、动画清理、RecyclerView 复用、无障碍和原事件处理。
4. 视觉候选准备好后，才用 Forge 的正确工作流启动 Release；核验 version 114 APK、证书、SHA-256 和源码 SHA。
5. 最后在 HONOR GT Pro / Android 17 做覆盖安装及登录/Cookie/收藏/历史/下载/阅读回归。没有真机证据就明确标为未验收。

---

# Current checkpoint — 2026-12-23 (list, drawer, detail motion)

- Source branch: `codex/ehviewerpromax-ui-20261222`; latest HEAD: `44a8ad7baa9c0698ef4a1cd728986592296fbe93`.
- PR #1 remains open / Draft / unmerged. Do not merge without explicit user authorization.
- Build/test lane: **only** `hostheges-fat/Ginnungagap-Forge`. Never trigger Android Actions in the fork source repository `Ehviewer_ProMax`.
- Forge workflow `.github/workflows/ehviewer-release.yml` is the correct Ehviewer workflow. It fetches an exact public source SHA, builds `:app:assembleAppReleaseRelease`, verifies package `ehviewer.pro.max`, versionName `2026.12.23.13.00`, versionCode `114`, non-debuggable status, fixed owner signing certificate, then publishes APK + provenance.
- Forge workflow `.github/workflows/build-and-test.yml` is for a different source layout (`source/ASGARD/build.gradle.kts`) and must not be used for Ehviewer. The Ehviewer Release workflow currently does not run JVM unit tests.
- Forge pin `.ehviewer-release-revision` remains at the accepted version-113 SHA `c45df7dcd075623737ebea4fc335657bd74e4919`. Do not advance this pin until the visual/functional candidate is ready for the signed Release build. Manual workflow dispatch is supported in YAML, but the current GitHub connector exposes no workflow-dispatch action.
- The abandoned source-fork Actions run `51265341293` was `action_required` with zero jobs; it was not a build and must not be used again.

## UI work in the current continuation

- Drawer category indicator: removed the overshoot; now uses 260ms `PetalEase`. Existing nav IDs and callbacks remain unchanged.
- Theme: Compose drawer now distinguishes Dark from AMOLED; AMOLED uses black `#000000` background and `#080808` surface.
- Gallery list: cover proportion now matches the sample's 100:138 ratio; card inner padding is 10dp, title gap 14dp, and category label is a rounded pill while retaining the live category color and existing text/metadata/actions. Existing RecyclerView data and click handlers remain.
- Detail transition effects: total burst is 1150ms; shimmer 550ms, rays start at 220ms for 700ms, 16 particles start at 300ms for 850ms and travel 90–225dp, white ring starts at 320ms for 650ms and scales 0.3→2.6. Title starts at 300ms; detail sections start at 420ms with 60ms stagger, 450ms duration and 28dp lift. Existing gallery detail and reader/download actions remain untouched.
- Cover accent extraction now recycles a temporary hardware-bitmap copy in `finally`, including when extraction fails.
- Read-back verified the changed source files and the Gradle metadata. No Android compile or runtime screenshot was produced in this continuation.

## Release/acceptance state

- `app/build.gradle` confirms `applicationId=ehviewer.pro.max`, `versionName=2026.12.23.13.00`, `versionCode=114`.
- Still no version-114 APK, signature/hash verification, HONOR GT Pro Android 17 install, or account/Cookie/favorites/history/download persistence test.
- Preserve the network freeze zone, persisted preference keys, existing Java Scene navigation, app data and database. Do not replace the business layer with Compose.
- Next: continue comparing list/detail surfaces against `ehviewer-motion-demo.html`; once the candidate is visually/behaviorally ready, update only the Forge revision pin to this exact source SHA and inspect the resulting real signed Release artifact. Then run the HONOR GT Pro in-place upgrade and functional checks.
- Never call the old fork workflow. Never claim build/test success without the actual Forge run and device evidence.

---

# Current checkpoint — 2026-12-23 (drawer motion + AMOLED palette)

- Source branch: `codex/ehviewerpromax-ui-20261222`; latest product-code commit: `89edc083682a7e4f6282deb0dcd793252716a123`.
- PR #1 remains open / Draft / unmerged. Do not merge without explicit user authorization.
- Drawer category switching: the selected-position indicator no longer uses the overshooting `PetalSpring`; it now moves for 260ms with `PetalEase`. Navigation IDs and callbacks are unchanged.
- AMOLED drawer: `PetalTheme` now distinguishes Dark from Black. Black mode uses `#000000` for the drawer background and `#080808` for its surface; `MainActivity` passes the actual theme mode into the Compose drawer state.
- Read-back verification passed for `PetalDrawer.kt`, `PetalTheme.kt`, and `MainActivity.java`. No Android compile or HONOR GT Pro runtime screenshot has been produced for these latest changes.
- Build/test lane is exclusively `hostheges-fat/Ginnungagap-Forge`; never run Android Actions in the fork source repository `Ehviewer_ProMax`.
- Forge workflow `.github/workflows/ehviewer-release.yml` is active. It triggers on a trusted `main` push that changes `.ehviewer-release-revision`, or manual dispatch with an exact 40-character source SHA. It builds `:app:assembleAppReleaseRelease`, checks package/version 114 and verifies the owner-pinned signing certificate using the existing Forge secrets.
- Forge pin still points to accepted version-113 source `c45df7dcd075623737ebea4fc335657bd74e4919`. Do not move it until the current visual/functional candidate is ready for a signed Release build.
- Fork-source Actions run `51265341293` was `action_required` with zero jobs; it is not a build result and must not be used again.
- Target remains `ehviewer.pro.max`, version `2026.12.23.13.00`, versionCode `114`. No version-114 APK, new signer/hash verification, or post-update device test exists yet.

---

# Current checkpoint — 2026-12-23 (drawer motion + build lane)

- Source branch: `codex/ehviewerpromax-ui-20261222`; latest product-code commit: `1984713ff301663b85b4a7dbf152af6e411a5209`.
- PR #1 remains open / Draft / unmerged. Do not merge without explicit user authorization.
- Fixed the drawer category-selection indicator: removed the overshooting `PetalSpring` easing and shortened the motion from 400ms to 260ms with `PetalEase`. This targets the observed springy bounce when switching drawer categories; navigation IDs and callbacks are unchanged.
- Read-back verified `PetalDrawer.kt` now uses `tween(260, easing=PetalEase)` for the selected-position animation. Android compilation and HONOR GT Pro runtime verification are not yet performed.
- Build/test lane is exclusively `hostheges-fat/Ginnungagap-Forge`; never run Android Actions in the fork source repository `Ehviewer_ProMax`.
- Forge has an active `.github/workflows/ehviewer-release.yml`: push to `main` after changing `.ehviewer-release-revision`, or manual dispatch with an exact 40-character source SHA. It builds `:app:assembleAppReleaseRelease`, checks package/version 114, and verifies the owner-pinned signing certificate using existing Forge secrets.
- Forge pin currently remains `c45df7dcd075623737ebea4fc335657bd74e4919` (accepted version 113 source). Do not move the Release pin until the current visual/functional candidate is ready for a signed Release build.
- The source-fork workflow run `51265341293` was `action_required` with zero jobs; this is not a build result and must not be used again.
- Target remains package `ehviewer.pro.max`, version `2026.12.23.13.00`, versionCode `114`; preserve the same signing identity for in-place update eligibility.
- No version-114 APK, new signer/hash verification, visual screenshot, or post-update device test has been produced in this pass.

---

# Kotlin first UI milestone — authoritative status (2026-12-23)

> This section is the current checkpoint. Older sections below are historical; verify live GitHub state before relying on them.

- Source repository: `hostheges-fat/Ehviewer_ProMax`
- Branch: `codex/ehviewerpromax-ui-20261222`
- Latest source HEAD: `a419c967ce1b48d92898a0f59988ec4261e575e3`
- PR #1: open, Draft, unmerged. Do not merge without explicit user authorization.
- Target: `ehviewer.pro.max`, `2026.12.23.13.00`, versionCode `114`; previous signed release is `2026.12.23.10.00` / code `113`, SHA-256 `d70e9418963494623ef04e459ffc0371d08e3aa4cec121b858cbfdb6c15fc3ad`.
- Implemented so far: Compose Porcelain Petal theme/drawer/Hero, real existing navigation callbacks, live-data list adapter, cover accent extraction, list/detail transitions and decorative detail overlay, native card geometry, preference-header surface updates, and detail/download/history surface polish. The application remains hybrid Kotlin + existing Java/XML; it is not yet a full Kotlin/Compose rewrite.
- Latest source push check: Actions run `51265341293` returned `action_required`; its jobs endpoint reports `total_count: 0`. This is an owner approval gate, not a compiler result.
- Local runtime has Java but no Gradle executable, Android SDK, `ANDROID_HOME` or `ANDROID_SDK_ROOT`; local Android build cannot run here.
- Builder repo `hostheges-fat/Ginnungagap-Forge` is configured for version114 / 13.00, but `.ehviewer-release-revision` remains pinned to the previously accepted source `c45df7dcd075623737ebea4fc335657bd74e4919`. Do not move the release pin before visual/functional acceptance and explicit build readiness.
- No APK for version114, no new APK hash/signature check, no visual screenshots, and no HONOR GT Pro / Android 17 overwrite test have been produced. These remain unverified.
- Latest patch fixes recycled-row reading-progress updates and removes the unintended account-name Toast. Fixed duplicate in-flight cover-accent extraction by queueing all listeners per image key and delivering the shared sampled color to each still-valid holder.
- Next required external gate: repository owner approves the pending source Actions run. Once a real runner starts, report a Beijing-time ETA and inspect actual Gradle output; do not claim a Release build until that workflow produces it.

---

# Ehviewer Pro Max — next chat handoff

> Every new session must read the repository-root `AGENTS.md` first, then this handoff, then verify live GitHub state. Do not restart planning or ask the user to repeat known details.

## Current Kotlin milestone

- Intended versionName: `2026.12.23.13.00`; versionCode: `114`; applicationId remains `ehviewer.pro.max`.
- Compose is the new presentation layer only. Native scenes, adapters, cache, requests, sign-in, cookies, database and reader remain the data/behavior source of truth.
- Do not merge PR #1: it remains Draft until visual, functional and device acceptance.
- Fixed release signing identity and previous signed APK baseline must remain unchanged.
- This Kotlin milestone is partial: detail shared-element animation, settings/download/other scene restyling, full regressions and on-device overwrite acceptance remain open.

## Current repository state

- Repository: `hostheges-fat/Ehviewer_ProMax`
- Working branch: `codex/ehviewerpromax-ui-20261222`
- Verified source HEAD before this checkpoint: `404ccb6e6f2a93b41183654b1d8ee4b6f10b1021`.
- Draft PR #1: https://github.com/hostheges-fat/Ehviewer_ProMax/pull/1
- Base branch: `BiLi_PC_Gamer`; the working branch is isolated and has not been merged.

## Product target

- Personal-use app for HONOR GT Pro, Android 17, Simplified Chinese.
- `applicationId`: `ehviewer.pro.max`
- Current intended versionName: `2026.12.23.13.00`
- Current intended versionCode: `114`
- Source namespace stays `com.hippo.ehviewer`.
- Preserve the existing real login/cookie, EH/EX source, gallery/search, detail, reader, downloads, favorites, history, database, settings, DNS/Hosts/DoH/proxy/TLS and file/permission flows.

## Actual visual work already committed

- Porcelain Petal / 瓷白花笺 foundation: porcelain, rose, lilac and restrained champagne accents across Light, Dark and AMOLED.
- Launcher identity and app label updated to Ehviewer Pro Max.
- Main drawer has a softer header, active item state and theme-aware colors while keeping the existing menu IDs and handlers.
- Gallery SearchBar uses a translucent theme-matched tint, fine edge highlight and restrained elevation. This is glass-inspired styling, not real-time backdrop blur.
- Both gallery adapters' List and Grid item layouts share the updated card geometry; data, image loading and adapter behavior were not rewritten.
- Gallery detail header title typography is clearer; the download/read action card uses an 18dp raised surface; tag group labels have a separate rose tone in all three themes; tag rows have a little more vertical space.
- The short design guide is in `DESIGN.md`; the longer guide is `docs/UI_STYLE_GUIDE.md`; historical notes are in `docs/T0_HANDOFF.md`.
- Design rules are guidance, not a cage. Adapt the design whenever it makes the first release clearer, prettier, more coherent or smoother.

## Build and test status at handoff

- The Build GitHub Actions workflow is active and its push trigger includes the working branch.
- For the verified head above, GitHub returned zero push workflow runs and no commit status checks.
- No successful Android compile, APK artifact, emulator run or HONOR GT Pro device test has been verified. Do not state otherwise.
- There is no current test run and therefore no valid finish-time estimate yet.

## Next execution order

1. Start a real `app:assembleDebug` build through the branch's GitHub Actions workflow or a verified Android build environment. At the moment the build starts, tell the user the estimated completion clock time in **Beijing time (UTC+08:00)**, in one short sentence.
2. Read the actual run result and logs. Fix the first concrete failure, then rebuild; do not infer success from source read-back.
3. After a successful build, verify the APK artifact, package ID and version, then test install/launch and the first-release core flows on HONOR GT Pro when the device is available.
4. Prioritize a usable first version: install/launch, sign-in/session restore, browse/search, detail, reader gestures, favorites/history, download/archive reading, persisted settings and existing network behavior. Full-project Kotlin migration can remain incremental.
5. Continue the detail/download/reader and remaining screen polish after the build baseline is real.

## User communication

- Chinese only.
- Each progress report should be only two or three short sentences; one sentence, one point.
- When build/test starts, state the expected finish as a specific Beijing-time clock point, e.g. `预计北京时间 21:35 给你构建结果。` Update it if the run materially changes.
- No long technical narration, no repeated options, no empty reassurance, and no asking the user to repeat known information.
- The user values visible engineering progress and honest results over explanations.


## Continuation checkpoint — 2026-12-22

- Repository access and push permissions were re-verified for this branch.
- Previous branch head: `46746e1bc4cf94483d4afcca4490d032c6cdfe54`.
- This checkpoint commit is intended to trigger the configured GitHub Actions `Build` workflow on push.
- Build and APK artifact status are pending; do not infer success from the push.
- Continue from the actual workflow result and logs, then resume detail/download/reader polish without changing protected networking behavior.

- Download-list polish: `item_download.xml` now reuses `GalleryCard.Petal` (14dp corners and restrained elevation) while retaining its existing reactive theme surface, spacing, progress widgets, controls, adapter and drag behavior.
- Build status remains unverified: the checkpoint commit did not produce a visible GitHub Actions run, and the local environment still has no Android SDK. Do not describe this as a successful build.


## Seamless continuation contract — 2026-12-22

- User-facing progress updates: Chinese only, at most 20 Chinese characters per update; each sentence carries one point.
- When a real build starts, immediately report a concrete expected completion clock time in Beijing time (UTC+08:00). Recalculate and report if the run materially changes.
- Never ask the user to poll GitHub Actions or check the build manually. The assistant/automation owns status checks and reports only meaningful changes or required user actions.
- The scheduled ChatGPT check is supplementary only; it must never delay or replace immediate active project work.
- Current CI truth: workflow `.github/workflows/build.yml` is active, but the branch has zero workflow runs and zero commit checks. Closing/reopening draft PR #1 did not create a run. Do not describe an APK build as started or successful.
- Local build truth: this runtime has JDK 21 but no Android SDK; outbound GitHub DNS access is unavailable, so a local checkout/build could not be started here.
- Next action: obtain a real workflow run using an available authorized dispatch/trigger path; then inspect logs/artifact and fix concrete failures. Preserve PR #1 as draft until a verified build is available.

- Reader-control polish: `gallery_slider_background_dark` now uses the warm `dark_background` token, AMOLED controls use `#080808`, and the bottom seek panel gains 4dp vertical breathing room plus 4dp elevation. Gallery paging/zoom gestures and page rendering logic were not changed.
- Download list polish remains limited to applying `GalleryCard.Petal` to `item_download.xml`; progress/actions/drag behavior remain unchanged.
- Latest source edits: `app/src/main/res/values/colors.xml`, `app/src/main/res/layout/activity_gallery.xml`, `app/src/main/res/layout/item_download.xml`. They have been written and read-back verification is still required; no Android compile is available in this runtime.

- Gallery detail header safety polish: title, uploader, and category metadata are now constrained to the space before the overflow-action button. This prevents long gallery titles/metadata from colliding with the top-right action menu; no gallery data or click behavior changed.
- Latest code commit for this change: `bab7563bb60effedf4fb779fbfcc306c25872f48`. The XML was read back from the branch and contains all three end-bound constraints.
- CI remains unstarted: latest branch check still shows zero workflow runs, zero commit statuses, zero artifacts. The GitHub Actions workflow itself is active, but this connector exposes no workflow-dispatch write action; do not claim an APK build has started.

- Download-label polish: added `bg_download_label_card.xml` with a 14dp theme-aware surface and hairline divider-color stroke; label rows now have 8dp separation and touch feedback on rename/delete/reorder controls. IDs, text binding, drag handling, rename/delete callbacks and persistence are unchanged.
- Latest code commits: `bab7563bb60effedf4fb779fbfcc306c25872f48` (detail header) and `744f632aa6183ab1b34b2d46873685e15e29bdb5` (download labels).
- Latest XML read-back confirms the new background and row styles are present. No build or APK is verified.

- Settings header rows: `BasePreference` now uses a 72dp minimum height converted with display density instead of a fixed 200px. This keeps header tap targets consistent across device density while leaving preference navigation and persistence unchanged.
- Resource hygiene: the plain-text splash heading inside `SplashTheme` was converted to an XML comment; all three splash theme items remain unchanged.
- Latest code commits: `4b785432e7883ecbb7376b44459b304592a194d6` (splash resource cleanup) and `067e4fb80575d2e4d805dda0b3ebbc20e0fa0087` (settings row height).
- CI check at the latest branch head: workflow metadata is active, but the repository has zero Actions runs across all branches, zero commit statuses, and zero APK artifacts. No workflow-dispatch write action is exposed in this GitHub connection; no build has started and no completion estimate should be announced until an actual run exists.

- Settings landing page: `BasePreference` now explicitly binds the existing `item_preference_header.xml` row layout. The row uses a density-independent 72dp target, theme-aware selected background, touch ripple, consistent 16sp title/13sp summary hierarchy, and keeps the six existing header destinations and preference IDs intact.
- Read-back verification: all four `BasePreference` constructors call the layout initializer; all six settings header entries still use `BasePreference`; the custom row exposes the required Android icon/title/summary IDs.
- Latest settings UI commits: `8539a4170c2b8d907b7e8dc5fbdb3c37d6f883a2` and `e8de250efb7e136d6952a35a8d9d419620201cdb`.

- Settings selected-state color polish: Light uses the existing porcelain blush token, Dark uses the warm raised-plum surface, and AMOLED uses a near-black petal-tinted token. All three selector files were read back and point at the intended theme-specific colors.
- Latest preference styling commits: `8539a4170c2b8d907b7e8dc5fbdb3c37d6f883a2`, `e8de250efb7e136d6952a35a8d9d419620201cdb`, `8f07ebc1a3d47eaac17adf4dc5ad9cc2aed3e744`, `47fc2673195af4e5a09e4db417d419987b4a3aa9`, `bc05eb8a542c55b6f4a626bb075f17453481bbef`, `0030b5e95b06be6fbd430843226dfdd612e3c82d`.

- Gallery detail scrolling fix: `gallery_detail_info.xml` and `gallery_detail_actions.xml` now wrap content height rather than requesting the full parent height. This prevents the info/action sections from reserving a screen-sized blank region inside the vertically scrolling detail page. All existing view IDs, click listeners and rating/favorite controls remain unchanged.
- Download-label accessibility: delete and reorder icons now expose localized content descriptions in English and Simplified Chinese.
- Latest verified detail layout commits: `3952ee3e3ea60ae8287eac3a47159a01845efcef` and `505cec2435099782f18893f1eb0bd200950aefeb`. Read-back confirms both roots use `wrap_content`.

- Gallery detail action targets: introduced `GalleryDetailAction` with a 56dp minimum width/height, centered labels/icons and balanced padding. Applied it to favorite, rate, share, torrent, archiver, H@H, similar-gallery and cover-search actions; all original IDs, ripple setup and click handlers remain intact.
- Read-back verified all nine action text views use the new style. Android build remains unverified.

- Gallery comment readability: usernames now use a medium 14sp accent treatment; timestamps use 12sp secondary text aligned to the username baseline; comment bodies fill the available width and use 2dp line spacing. Padding is RTL-aware. The LinkifyTextView and its HTML/link/image loading path are unchanged.
- Read-back verified the updated comment row XML. No Android compile is available in this environment.

- Detail navigation targets: comment and preview entry labels now have a centered 48dp minimum touch height, matching the existing clickable parent containers.
- Latest detail touch/readability commits: `55f686b37806084e7c976d6972470dcd0fe226cc`, `758eeb1586c4a72b197242ee5011578ec1d8ad8a`, `5969e4358ee7c690c91bd2f1efee71ebae915cbb`, `ccab50d04b06ee7286975630938824929f6a1138`, `ea9ffa3dd6af83c12aba314d12664add5b0ba808`, `ecdcb9f4676d8752bbae2d231c95800e4040bdf2`.


## Active continuation — 2026-12-22

- Gallery detail action layout: the nine actions now use a 56dp minimum target and centered icon/label content; detail info/actions wrap content instead of reserving parent-height space.
- Gallery detail comments: usernames are medium 14sp and ellipsized before the timestamp; timestamps are 12sp secondary; comment bodies use available width and 2dp line spacing. Comment and preview entry labels are centered with 48dp minimum height.
- Detail inline previews: fixed a null dereference by validating `previewSet` before reading its size; the detail screen now creates and schedules at most 27 preview tiles, with the full collection still available in the separately paginated preview scene. The first 12 remain prioritized for immediate loading.
- Preview captions use a compact 12sp secondary style with consistent spacing.
- Download-item start/pause controls are 48x48dp with localized English/Chinese accessibility labels; adapter click handlers and download-service actions are unchanged.
- Latest source HEAD before this handoff update: `404ccb6e6f2a93b41183654b1d8ee4b6f10b1021`. Read-back verified the affected layouts and the preview code. No Actions run, commit check, APK artifact, compile, emulator, or HONOR GT Pro test exists yet.

- Latest detail refinements after the previous checkpoint: action icons/labels are centered vertically; the “More information” entry has a centered 48dp target; long comment usernames ellipsize before the timestamp.
- Preview performance correction: validates a nullable `previewSet` before reading `size()`, and caps detail-screen tile creation/image scheduling at 27. The separate `GalleryPreviewsScene` still loads the complete preview collection through its existing paginated helper.
- Download controls: start and pause image targets are 48x48dp, with localized `download_item_start` / `download_item_pause` accessibility descriptions.
- Build blocker diagnosis: this repository is a GitHub fork (`fork=true`). GitHub documents that workflows in forks do not run by default until GitHub Actions is enabled on the fork. The Build workflow itself is active and has push/pull_request/workflow_dispatch triggers, but this connection exposes no repository Actions-enable or workflow-dispatch write operation. The only remaining setup action is enabling Actions for this fork from its Actions tab; after that, push a new meaningful commit to trigger the build.
- Latest source HEAD before this checkpoint: `5096a96b14bd4f9e9b8aa06b127296ea7cf48de7`. Current evidence remains zero Actions runs, zero commit checks, and zero APK artifacts; no compile or device test is verified.

- Reader auto-turn control: upgraded its clickable target from 45dp to 48dp, added a theme ripple and keyboard focus, removed its previous accessibility exclusion, and added English/Simplified Chinese start/stop descriptions that update as auto-turn is toggled. The page-turn scheduling and navigation logic are unchanged.
- Latest reader accessibility commits: `bc2b3f87233ac326e9c8148a398dbbf0fca1a9b7`, `6d7b653ade4b86baaa792ba41f90e4ab419ebb8f`, `2adc05c19f3e07cd3b65fd703b0d1041c7d24cd1`, `dde71e765a5b1ba23a043a43ab0992bfd494d7d8`.
- Latest source HEAD before this handoff update: `dde71e765a5b1ba23a043a43ab0992bfd494d7d8`. Read-back verified the layout, both language resources and the toggle-state descriptions in `GalleryActivity`.


## Continued execution — 2026-12-22

- Download row reuse: clear `readProgress` before binding the current item, and access the optional spider-info map safely. This prevents another gallery's page counter lingering in a recycled row and avoids a null-map dereference.
- Download progress now displays a real clamped percentage instead of raw finished/total integers; the indeterminate state for unknown totals remains unchanged. Percent and transfer speed use secondary text color, with the percentage slightly emphasized.
- Download search dialog reuses `SearchBar.Petal` and its glass-edge foreground, with RTL-aware margins.
- Quick-search rows now share the rounded theme-aware card surface, action ripples and localized English/Simplified Chinese delete/reorder descriptions. Stored search IDs, click/delete and drag-reorder behavior are unchanged.
- Gallery tag chips have a centered 32dp minimum height.
- Top-list holder binding now clears old table children before adding the current period's entries, preventing duplicate rows after RecyclerView reuse. Entry corner radii now scale with density, and entries plus period headings have 48dp touch targets.
- Read-back verified all updated layouts and the two adapter code paths. Latest source HEAD before this handoff update: `938b71076d3b4e09e944294cd095d5048985bcae`.
- CI remains blocked before build start: fork Actions are not enabled. Workflow metadata is active, but this integration offers no Actions-enable or workflow-dispatch write operation. Current run/check/artifact counts remain zero; no APK or device test is verified.


## Download, search and top-list continuation — 2026-12-22

- Download RecyclerView correctness: clear the previous row's read-progress label, read the optional spider-info map safely, and show a clamped percentage instead of raw byte/count integers. Transfer speed and percentage now use secondary text colors.
- Local import rows: local archives and local albums now hide Start/Stop controls because `DownloadManager.startDownload()` explicitly ignores every item with a non-null `archiveUri`. This removes visible no-op actions without changing download-service behavior.
- Archive thumbnails: set a stable URI key on the image view and reject late background callbacks when the RecyclerView holder has been rebound. Local-album thumbnails already used a similar tag guard.
- Quick-search rows now share the rounded theme-aware surface and ripple feedback, with English/Simplified Chinese accessibility descriptions for delete/reorder. Download search uses the Petal glass search style and RTL-aware margins.
- Search polish: action divider now uses `?attr/dividerColor`; category filter card uses `GalleryCard.Petal`; category choices are 48dp tall; gallery tag chips are 32dp tall and gain theme ripple feedback.
- Top-list correctness: clear recycled table children before adding new rows; scale card radius by display density; list entries and period headings now have 48dp minimum touch height and header ripple.
- Read-back verified the changed Kotlin/Java/XML resources. Latest source HEAD before this handoff update: `5be8f317888c149ce37527749c40b961b506f9bd`.
- Public repository audit: `test.key` has a DER header consistent with a PKCS#12 PFX v3 container. It is not referenced by `app/build.gradle`, root `build.gradle`, or the Build workflow. Do not expose its contents or delete/rotate it blindly; confirm whether it is intentionally retained test signing material before removing it.
- CI truth: workflow metadata is active; repository Actions runs, commit checks and APK artifacts remain zero. This fork still needs GitHub Actions enabled by its owner; the current connector cannot perform that settings/dispatch write action. No APK build, emulator test or HONOR GT Pro test is verified.


## Latest detail/search correctness pass — 2026-12-22

- Gallery tag-group rows now use `wrap_content` height inside the vertical detail ScrollView, matching the tags container and avoiding full-height blank rows.
- Comment and preview entry TextViews have valid self-closing XML, centered content and 48dp minimum height. A structural XML check passed for eight recently edited layout files; this is not a substitute for Android resource compilation.
- Search image/advanced-filter margins and top-list horizontal spacing now use start/end properties for RTL mirroring.
- Latest source HEAD before this handoff update: `b7bf30efd43f3e559240f9673e62f13f055185d3`. The PR remains open and draft.
- CI still has zero workflow runs, zero checks and zero APK artifacts. No build was started; the fork Actions enablement remains the external blocker.


## Download row follow-through — 2026-12-22

- Reading-progress chips now disappear when there is no page position; previously an empty TextView still reserved horizontal space beside the category badge. Active page positions remain visible, and active download progress continues to hide the chip.
- Read-back verified the state binder hides empty labels and the indeterminate-progress guard remains intact. Latest source HEAD before this handoff update: `64a8dd3e6c9d2e84c58f0b04e7bdf80af87142b2`.
- Latest CI check remains unchanged: Build workflow metadata is active; runs=0, checks=0, APK artifacts=0. No real build started.


## Active correctness pass — 2026-12-22

- Reader auto-turn now supports a configured zero-second initial delay: the first page turn can run immediately while the repeat period is clamped to at least one second, avoiding the ScheduledExecutorService zero-period exception that previously left the UI showing “pause” without a running task.
- Gallery detail's delayed preview jobs now load only while their image view is still a child of the currently bound preview grid. This prevents detached/replaced preview views from starting late image loads after gallery rebinding or view recreation.
- Download-label and quick-search row actions now reject `NO_POSITION`, negative and out-of-range RecyclerView positions before reading their backing lists.
- Download start/pause controls are aligned, both 48x48dp; empty reading-progress chips are hidden. Existing download/service actions are unchanged.
- XML repair: `gallery_detail_actions.xml` and `gallery_top_list_item.xml` had malformed TextView attribute boundaries from earlier style insertion. Both have been reconstructed as valid self-closing TextViews; the nine action views still use `GalleryDetailAction`, and top-list item retains its 48dp minimum height.
- Structural parsing has now passed for all 48 changed XML resource files (layouts, drawables, colors, mipmaps, values and localized strings). This only verifies XML well-formedness and does not replace Gradle/AAPT resource compilation.
- Latest source HEAD before this handoff update: `a0eaec8fd9d02872e2592ebe3637f48de3b59ac1`. PR #1 remains open, draft, and based on `BiLi_PC_Gamer`.
- Build blocker remains external: the fork's Build workflow metadata is active, but GitHub reports zero workflow runs, commit checks and APK artifacts. GitHub's fork policy requires Actions to be enabled on the fork before runs execute. The connected GitHub interface has no Actions-enable or workflow-dispatch write operation, so no build has started. No APK, emulator run or HONOR GT Pro runtime test is verified.


## Sign-in, favorites and memory follow-through — 2026-12-22

- Login: username/password now expose Android autofill hints. Register/sign-in buttons and WebView/Cookie/Guest links use 48dp targets; alternative links show theme ripple. Authentication handlers and request flow were not changed.
- Cookie sign-in: credential fields have consistent vertical spacing and import/confirm actions have 48dp minimum height. Cookie parsing, clipboard import and session handling remain unchanged.
- Favorites search now uses the Petal glass search surface with RTL-aware margins. History fast scroller uses logical `end` gravity and start/end padding.
- Download thumbnail cache is now access-ordered and capped at 24 entries. Evicted bitmaps are not force-recycled, so visible ImageViews keep valid references.
- Reader auto-turn supports a zero-second initial delay with a positive repeat period. Detail preview jobs check that their view still belongs to the active grid before loading.
- The 48 previously changed XML resources and four new login/cookie/favorites/history layouts passed structural XML parsing. This is not Android Gradle/AAPT compilation.
- Latest source HEAD before this handoff update: `d7bfe9132de95cae1076fa73a7f50b89666ae7ca`. PR #1 remains open/draft on `BiLi_PC_Gamer`.
- Build is still blocked before start: Build workflow metadata is active, but Actions runs/checks/APK artifacts are all zero. The fork owner must enable Actions; the current connector cannot change this setting or dispatch runs. No APK/emulator/HONOR GT Pro test is verified.


## Active continuation — archive, previews and favorites accessibility

- Archive thumbnail extraction now closes both Pipe output streams in worker `finally` blocks and closes both decoder input streams with `use`. It waits for the first extraction thread to exit before reusing the same archive object for the second decode, then waits for the second worker before archive cleanup. This avoids concurrent access to one 7z archive and prevents writers being left blocked on a closed pipe.
- Local album thumbnail decoding now closes the bounds stream before opening a second stream for bitmap decode.
- Download thumbnail workers check the ImageView's current URI/GID key before beginning expensive archive/local decoding, and still check again before applying the result. The shared access-ordered memory cache remains capped at 24 entries.
- Full preview-list rows now unload the old Conaco image, reset clipping and clear the caption when recycled into a position whose page data is not loaded. This avoids showing a previous page's thumbnail in a loading row.
- Favorites shortcut FABs expose localized labels for go-to, refresh, download/delete/move selected, random whole-collection/current-page, sort and select-all. The primary FAB announces expand/collapse/exit-selection state; the select-all FAB switches between select-all and deselect-all descriptions as selection changes. Action indices and handlers are unchanged.
- Read-back verified the 9 favorites FAB descriptions, all 13 English/Simplified Chinese labels, dynamic selection/primary-state callbacks, archive pipe closure/serialization, and preview row cleanup.
- Latest source HEAD before this checkpoint: `a50bcb2647bacf8fa5296e2cac3e50405f9698dd`. PR #1 remains open and draft on `BiLi_PC_Gamer`.
- Build evidence remains zero runs, zero check-runs and zero APK artifacts. The workflow is active, but Actions has not been enabled on this fork. No build has started; no APK, emulator or HONOR GT Pro runtime test is verified.


## Current continuation — detail, reader and batch-action quality

- Gallery detail preview guard now walks the complete ViewParent chain from the nested image view to the active preview grid. The earlier direct-parent equality check was too strict because each image is nested inside its preview item row; this correction preserves thumbnail loading while still rejecting detached/recycled rows.
- Archive thumbnail decode is serialized per archive instance. Each writer closes its Pipe output in `finally`, each decoder closes its input with `use`, and the first extraction worker exits before the second pass reuses the same archive. The second worker is also joined before archive cleanup.
- Local album thumbnails close the bounds stream before opening the decode stream. Download thumbnail work checks the current row key before decode and before applying results; cache remains bounded to 24 entries.
- Full preview-list rows unload/reset old image content and clear captions when the target page is not yet present, preventing recycled pages from displaying stale thumbnails.
- Favorites toolbar shortcuts now have localized labels for all actions; primary and select-all buttons announce their current action/selection state. Random-from-collection and random-from-current-page labels match their distinct handlers.
- Download batch shortcuts now have localized labels for select-all/start/pause/delete/move/random. Drag-reorder announces enable/disable state; entering and exiting custom selection mode updates the primary FAB description. Existing batch action handlers are unchanged.
- Horizontal layout properties across all 39 changed layout XML files now use logical start/end alignment, margins and padding. A second structural XML parse passed for all 39 layouts, plus seven resource XML files (English/Chinese strings, colors, dimens, styles, attrs and themes). New accessibility string IDs were verified in both locales.
- Latest source HEAD before this handoff update: `9685ac2e3c433473dec6af8f9a90e1a2fdfac691`. PR #1 remains open, draft, based on `BiLi_PC_Gamer`, and unmerged.
- Build remains blocked before start: Build workflow is active but there are zero Actions runs, zero commit checks and zero APK artifacts. Fork Actions must be enabled by the repository owner; this connector cannot change that setting or dispatch a run. No APK, emulator or HONOR GT Pro test is verified.


## Active continuation — RTL, previews and batch accessibility

- Gallery detail preview attachment validation now walks the full `ViewParent` chain from the nested image view to the active preview grid. This fixes an overly strict direct-parent check while still rejecting detached/recycled rows.
- Full preview-list page labels expose localized spoken page descriptions; rows without loaded data unload the old image, reset clipping, and clear both the visible caption and spoken description.
- Archive thumbnail two-pass extraction is serialized per archive instance, both Pipe endpoints are closed, and decoder inputs use `use`. Local-album bounds and decode streams close independently.
- Download batch FABs now have localized descriptions for select-all/start/pause/remove/move/random/drag-toggle; selection mode and drag enablement update the primary/toggle descriptions dynamically.
- Favorites FABs now have localized descriptions for all nine actions; selection exit, expand/collapse and select/deselect states are announced accurately.
- Horizontal alignment, margins and padding across all 39 changed layout XML files now use logical RTL-aware attributes. Structural parsing passed for all 39 changed layouts and 7 values resource XML files. All `@string` references in the changed layouts resolve in default English resources; new strings are paired in Simplified Chinese.
- Latest source HEAD before this handoff update: `5cdb7db10b0f5f3f3b76c20ec9d9ef194fcda237`. PR #1 remains open/draft on `BiLi_PC_Gamer`.
- Build has not started: the Build workflow is active but no Actions run, check-run or APK artifact exists. This fork still requires Actions enablement by its owner; the connected GitHub interface cannot change that setting or dispatch the workflow. No APK/emulator/HONOR GT Pro test is verified.


## Build activation and lifecycle fixes — 2026-12-22

- GitHub Actions is now running for the fork. The latest source commit `599db6aec5c3a51589dd3a8b642aa28ef5fd42d0` has both push and pull_request Build jobs running; the independent Fastlane metadata validation check has completed successfully. The build step itself was still in progress at the last read-back, with no APK artifact published yet.
- Archive thumbnail extraction was refactored into `decodeArchiveEntry`. Both decode passes now use the same cleanup path: decoder input always closes, worker output always closes, and the caller always joins the extractor even when BitmapFactory throws or returns early. Interrupted joins interrupt the blocked writer, wait for it to exit, then restore the caller's interrupt flag. This prevents a failed first pass from leaving a worker using an archive that is already reused or closed.
- Reader auto-page-turn now stops when the activity enters `onPause`, and also on destroy. Pending main-thread page-turn callbacks are removed and callbacks check the active flag before advancing. This prevents unseen page jumps and background battery use when the reader leaves the foreground. Starting manually while the reader is visible recreates the scheduler as needed.
- Reader shutdown is now null-safe and centralized; the executor is stopped once, cleared on destroy, and the dedicated handler queue is drained.
- Static source read-back verified both changes. Runtime testing and Android compile outcome are pending the active Build workflow.
- Latest source HEAD: `599db6aec5c3a51589dd3a8b642aa28ef5fd42d0`. PR #1 remains open/draft on `BiLi_PC_Gamer`; no merge was performed.


## First successful Android build — 2026-12-22

- The first Android compile reached Java compilation and failed on one source error: `BasePreference.java` referenced `R.layout.item_preference_header` without importing `com.hippo.ehviewer.R`. This was fixed in commit `f0b8306cb0bee5667f15cc530407daeb1d57c6e4`.
- Both Build workflows for that exact source commit passed: PR run `51037149062` and Push run `51037142005`. Fastlane metadata validation also passed. GitHub produced the `Build` artifact ZIP with `appRelease/debug/app-appRelease-debug.apk`.
- APK metadata: applicationId `ehviewer.pro.max`, variant `appReleaseDebug`, versionName `2026.12.22.3.00`, versionCode `112`, minSdkVersionForDexing `23`. The APK ZIP integrity check passed. Extracted file SHA-256: `f3e889a1350c9707ea68ce30e12c258b1e8c7dedc755d17b7bdbe377fdeef7e3`. The extracted file is at `/mnt/data/Ehviewer-Pro-Max-debug.apk` in the current work session.
- CI trigger cleanup: `.github/workflows/build.yml` now runs push builds only on `BiLi_PC_Gamer`; feature branches build through the PR trigger, avoiding duplicate push+pull_request builds on each feature commit. Manual `workflow_dispatch` remains enabled.
- Current branch head after CI trigger cleanup: `5c7bafbcfc2bb67a3b72e796b537ded9ad81ee12`. PR #1 remains open and draft against `BiLi_PC_Gamer`; it has not been merged.
- The successful APK was built from source head `f0b8306cb0bee5667f15cc530407daeb1d57c6e4`; the subsequent `5c7bafbc` commit only changes workflow triggers. No emulator install or HONOR GT Pro runtime test has been performed yet.


## Agent rules and current acceptance checkpoint — 2026-12-22

- Canonical communication, scope and Release acceptance rules are now in the repository-root `AGENTS.md`. Read it before continuing work in every new session.
- The user only accepts a signed **Release** APK. Current state is **not accepted**: the known successful build is `appReleaseDebug`; `.github/workflows/build.yml` still runs `./gradlew app:assembleDebug`.
- Current implementation is primarily Java/XML visual refinement plus targeted stability fixes. It is not a completed Kotlin-first UI rewrite. Do not claim otherwise.
- This milestone is to finish and verify the current version as a real signed Release. Do not expand into a broad rewrite before this version is ready.
- Use the user's existing GitHub-managed signing material through Actions Secrets. Never expose secret values or use the unverified tracked `test.key` as the production signing key.
- Latest agent-rules commit: `7974b5f645f3fe9d026e1814aa32e352c55b2e5e`. PR #1 remains Draft; no merge.
- Next action: inspect available signing-secret names securely, wire the existing secret-backed signing into the Release workflow, then build and verify the actual release variant. If the secret cannot be accessed, report that exact blocker without asking the user to paste credentials.


## Communication and execution rules update — 2026-12-22

- Root `AGENTS.md` now contains the current work method and plain-Chinese reporting rules. It is the first file every new session must read.
- The rules are based on a synthesis of obra/superpowers (small tasks with explicit verification), Microsoft's VS Code GPT-5.4 concise agent prompt (pragmatic, factual, no cheerleading, small iterative edits), and the STAR repository's AGENTS.md (minimal scope, evidence-based completion, one concrete next action).
- Latest AGENTS.md commit: `20079e57d80df45b2f51550ecfa901447b10b264`.
- Reporting rule: answer the user's question first; state only verified results, the real blocker, and the immediate concrete action. No ceremonial acknowledgements, motivational slogans, rephrasing the user's request, repeated plans, or claims based on source inspection alone.
- Engineering rule: inspect current state, make the smallest useful change, verify it, and continue until complete or genuinely blocked. Current user acceptance remains signed Release APK only.


## P0 汇报要求 — 2026-12-22

- 用户要求所有状态/进度汇报严格不超过 50 个汉字，先结论后证据。
- 工作未完成必须给合理的北京时间预计完成/回报时刻；无法估时则说明唯一阻塞和解除条件，不得编造。
- 禁止空话、口号、复述需求、礼貌铺垫和没有实质信息的进度播报。
- 规则详见仓库根目录 `AGENTS.md` 的“P0：用户汇报（强制）”。

## P0 continuous-work checkpoint — 2026-12-22

- Root `AGENTS.md` now requires the assistant to keep working within one conversation turn until a real Release result is obtained or a genuine external blocker is exhausted. Status reports are limited to 50 Chinese characters and must include a Beijing-time ETA when a runner has actually started.
- Current branch before this handoff update: `3f255efbd4da88878c9f20137bb73f6426afd749`; PR #1 is still Draft.
- `.github/workflows/build.yml` now targets the actual `:app:assembleAppReleaseRelease` task, reports only configured signing-secret names (never their values), checks APK metadata and signature, and uploads the Release candidate.
- Latest run for that head: https://github.com/hostheges-fat/Ehviewer_ProMax/actions/runs/51044668652. Status is `action_required` and GitHub reports zero jobs; the runner has not started. The repository owner must click **Approve and run workflow** for the run before the build and secret-name check can execute.
- Local build is not available in this runtime: JDK 21 exists, but Android SDK/adb/apksigner are absent and `git clone` cannot resolve github.com.
- The tracked root `test.key` is a PKCS#12 container in this public repository. Do not use this publicly accessible file as the production signing key. Discover and use the user's private GitHub Actions signing secrets only after the workflow is approved.
- Current Release result: not built, not signed, not accepted. The old `appReleaseDebug` artifact is not a Release deliverable.
- Next action after approval: inspect the secret names reported by the run, wire the existing private signing values into Gradle/Actions without logging them, then build and verify the signed Release APK.


## Release build result and signing blocker — 2026-12-22

- Actual Release Gradle task `:app:assembleAppReleaseRelease` **succeeded** on commit `7f46323de8f1e4d84a1732aa791b6f2d570da136` in 3m23s.
- GitHub Actions artifact `17545670626` contains `app-appRelease-release-unsigned.apk`; APK SHA-256: `afe3444c46be53e4e2af7a9820665e83bae8ca48a4b7fdf538ea6154e81deda2`. This is an unsigned Release candidate, not an accepted deliverable.
- The first verification script failed before invoking `apksigner`: Android Build Tools selection accidentally passed literal backslash-n separators to `find -printf`, producing an invalid path. This was corrected in workflow commit `91303d491565b86b1a16d19d50afbfa1fcc58441` using `ls | sort -V`.
- The signing inventory step exposed only the default `github_token`; no Release signing Actions Secrets exist at this repository's workflow scope. Do not treat the token as signing material.
- Root `test.key` is publicly committed. Its leading DER structure is PKCS#12/PFX; because it is public, do not use it as a production signing secret. Do not copy it into the workflow or disclose its bytes.
- Gradle now accepts a protected PKCS#12 keystore via environment variables. The workflow requires these GitHub Actions Secrets: `EHVIEWER_RELEASE_KEYSTORE_BASE64`, `EHVIEWER_RELEASE_STORE_PASSWORD`, `EHVIEWER_RELEASE_KEY_ALIAS`, `EHVIEWER_RELEASE_KEY_PASSWORD`. The keystore must be private and must not be the publicly exposed `test.key`.
- Latest commits: Gradle signing support `1693a4dfe1aa292d3c7f03f4eb7750b7c8820088`; signed-Release workflow and verifier fix `91303d491565b86b1a16d19d50afbfa1fcc58441`.
- The current signed Release workflow cannot proceed until those four Actions Secrets are available. The latest workflow run for commit `91303d49` is blocked with `action_required`; no signed APK exists. Device testing has not occurred.
- P0 communication/continuous-execution requirements are in root `AGENTS.md`; every new session must read it first.


## Final checkpoint for this session — 2026-12-22

- Latest branch HEAD: `5ae479cdb1fc2d3e9480199a8b6b7cb7d991a720`; PR #1 remains open/Draft against `BiLi_PC_Gamer`.
- The actual Release task succeeded on `7f46323de8f1e4d84a1732aa791b6f2d570da136`; it produced only `app-appRelease-release-unsigned.apk`. SHA-256: `afe3444c46be53e4e2af7a9820665e83bae8ca48a4b7fdf538ea6154e81deda2`. Not accepted.
- Failure of the first verifier was traced to an incorrectly escaped build-tools version separator; workflow now picks the newest Build Tools directory with `ls | sort -V`.
- `app/build.gradle` now uses environment-supplied PKCS#12 signing configuration. Workflow `91303d491565b86b1a16d19d50afbfa1fcc58441` requires four named Actions Secrets and uploads only after metadata and apksigner checks pass.
- A safe setup guide is at `docs/RELEASE_SIGNING.md`. The Actions secret inventory from the completed run contained only `github_token`; no signing secrets were configured. Do not use public `test.key`.
- Latest signed-release workflow run for commit `91303d49` is blocked with `action_required`; no signed APK exists. Add the four secrets described in `docs/RELEASE_SIGNING.md`, then approve/trigger a Release run.
- Two earlier Release runs on commit `1693a4dfe1aa292d3c7f03f4eb7750b7c8820088` were still running when this checkpoint was written. They use the earlier workflow revision and are not valid final acceptance.
- No HONOR GT Pro / Android 17 install test has been run.
- Root `AGENTS.md` now includes the user's P0 rule: continue all available work in one turn until the real build result or one external blocker; keep every user-facing status update under 50 Chinese characters and provide a Beijing-time ETA or the exact blocker.


## Signed Release checkpoint — 2026-12-22 (public runner build)

- Source branch: `codex/ehviewerpromax-ui-20261222`; source HEAD: `0f8166b4c2ba2bec8e46d02f128e22df40266f9a`.
- PR #1 remains open/Draft against `BiLi_PC_Gamer`; it was not merged.
- The owner selected the other public repository `hostheges-fat/Ginnungagap-Forge` as the build runner. A separate workflow `.github/workflows/ehviewer-release.yml` was added there; the existing runner workflows and their `.build-revision` pin were left unchanged.
- Runner workflow commit: `f58afa3a525cb4e1f6f4887325b54a7727422d53`; source pin commit in runner repo: `1c808b8c4170089e83c498adb161ef4e19b13be2`, pinning the exact source HEAD above.
- Successful Actions run: https://github.com/hostheges-fat/Ginnungagap-Forge/actions/runs/51066983264 (completed 2026-12-22 13:20:17Z).
- Actual Gradle task: `:app:assembleAppReleaseRelease`; build, package metadata verification, fixed signing-certificate verification and artifact upload all succeeded.
- Signing used the existing owner-configured Actions Secrets `ASITDO_KEYSTORE_BASE64` and `ASITDO_KEYSTORE_PASSWORD`, alias `asitdo-upload`, and the runner's `EXPECTED_SIGNING_CERT_SHA256` variable. Secret values were not printed or committed. Public source-repository `test.key` was not used.
- Artifact: `Ehviewer-Pro-Max-Release-0f8166b4c2ba2bec8e46d02f128e22df40266f9a`, artifact ID `17551205870`, 17,334,623 bytes, expires 2026-12-25 13:19:42Z.
- Verified APK: `app-appRelease-release.apk`; package `ehviewer.pro.max`; versionName `2026.12.22.3.00`; versionCode `112`; `debuggable=false`; Android APK signature verified and signer SHA-256 matched the owner's pinned certificate fingerprint.
- APK SHA-256: `b5a5c8826be4099d1cae7acd57c49cad19b5bf5c765c94fbad2d691e60d91f46`.
- Device acceptance remains outstanding: HONOR GT Pro / Android 17 installation and launch have not been tested. Do not describe the build as device-accepted or guarantee an in-place update until device testing and installed-app signer compatibility are verified.
- The public-runner workflow is a separate build lane. Do not move product source into the runner repository, and keep the exact source SHA pin explicit.

## Visual acceptance follow-up — 2026-12-23

- User reports that the previous signed Release has already passed HONOR GT Pro / Android 17 real-device acceptance. This is user-confirmed device acceptance; do not confuse it with a new build's post-update installation test.
- The previous signed Release artifact was downloaded again from runner run 51066983264. Artifact 17551205870 remains unexpired at this checkpoint (17,334,623 bytes; expiry 2026-12-25 13:19:42Z). The ZIP contained the APK and provenance file. Extracted APK SHA-256 independently matches b5a5c8826be4099d1cae7acd57c49cad19b5bf5c765c94fbad2d691e60d91f46; provenance identifies source 0f8166b4c2ba2bec8e46d02f128e22df40266f9a, package ehviewer.pro.max, version 2026.12.22.3.00 (112), and expected certificate verification.
- User rejected the previous Light appearance and requested a full visual correction: no legacy green UI or startup flash, readable contrast, better comments/spacing, cleaner Settings inspired by iOS 26, glass/frosted surfaces, and improved visual containment across screens.
- Current source target: ehviewer.pro.max, versionName 2026.12.23.10.00, versionCode 113. Same application ID and signing identity are retained so this is an in-place update candidate; persistence/upgrade compatibility must still be confirmed by installing the new signed APK over the device's existing installation.
- Source changes on this branch: app/build.gradle version bump; light/dark/AMOLED theme accent normalization; legacy green color tokens redirected to the Petal palette; opaque porcelain splash background; comments changed from full-width separators to spaced glass cards with a dedicated empty state; Settings headers changed to rounded grouped surfaces and divider rules removed.
- The runner workflow .github/workflows/ehviewer-release.yml was updated to enforce version 113 / 2026.12.23.10.00; its existing fixed signer and secret-backed signing flow are preserved.
- Source branch remains codex/ehviewerpromax-ui-20261222; PR #1 remains open/Draft against BiLi_PC_Gamer; never merge without user instruction.
- Latest source commit before this handoff update: cf5fea85c9de3c7a9fde05a8c12cb051da56c1b4. Latest runner workflow commit: 0a4450931e21d95a75fbb2d8e19f6fff078f6de9.
- Static read-back checks passed for version fields, opaque splash, comment card/empty-state surfaces, removal of comment divider decoration, removal of Settings divider attributes, three theme secondary accents, and replacement of identified legacy green hex tokens. Android Release build and the new APK's signer/metadata/SHA-256 are pending.
- The previous Release APK is not the new version and must not be presented as the current deliverable. Next action: pin this exact source commit in runner .ehviewer-release-revision, trigger the signed Release workflow, inspect all logs and artifacts, and then run the new in-place upgrade check on HONOR GT Pro if the device is available.

## Release dispatch checkpoint — 2026-12-23

- Final app-source commit for the requested UI/version changes: c45df7dcd075623737ebea4fc335657bd74e4919. This includes the additional global Settings divider removal in BasePreferenceFragmentCompat.
- Runner workflow commit: 0a4450931e21d95a75fbb2d8e19f6fff078f6de9. Runner source-pin commit: bb6ddd15d436a44b09215fb8ca3244633b8e3ccb; .ehviewer-release-revision points to the exact app-source commit above.
- The runner workflow is active and accepts workflow_dispatch with a required full source SHA. The connector can read GitHub Actions state but has no workflow-dispatch write action. A push made through the connected GitHub file API updated the pin but did not create a runner workflow run. Do not report that a Release build has started.
- The source PR check for commit 8d4c0be4d7d0e19f432cb7fc2e1a78194d1ce5ba is action_required with zero jobs; this is not a Release build. PR #1 remains Draft and unmerged.
- The one remaining external action is to manually dispatch the active runner workflow for source SHA c45df7dcd075623737ebea4fc335657bd74e4919 in GitHub Actions. Once a run exists, inspect the actual Gradle task, signing verification, artifact, and new APK metadata before proceeding.

## Signed Release 2026.12.23.10.00 — 2026-12-23

- Final app code/source SHA: c45df7dcd075623737ebea4fc335657bd74e4919. The later source-branch commits only update handoff documentation; runner pin remains intentionally fixed to this exact app source SHA.
- Runner verifier fix commit: 38e2a36a3fa187be7aeb4e50f5a6ed4df6447408. The verifier now checks package ehviewer.pro.max, versionCode 113 and versionName 2026.12.23.10.00, and writes matching provenance.
- Runner pin commit: 3621c5933c8c8202b54cbcde3ca21ddc8a2b7341; it points to app source SHA c45df7dcd075623737ebea4fc335657bd74e4919.
- Successful signed Release run: https://github.com/hostheges-fat/Ginnungagap-Forge/actions/runs/51240147074. Run conclusion success; actual task :app:assembleAppReleaseRelease succeeded; metadata checks, debuggable=false check, apksigner verification against the owner's pinned certificate, provenance generation and artifact upload all succeeded.
- Verified APK: app-appRelease-release.apk; package ehviewer.pro.max; versionName 2026.12.23.10.00; versionCode 113; stable signing identity verified. APK SHA-256: d70e9418963494623ef04e459ffc0371d08e3aa4cec121b858cbfdb6c15fc3ad.
- Artifact: 17623772955, Ehviewer-Pro-Max-Release-c45df7dcd075623737ebea4fc335657bd74e4919, 17,349,402 bytes, expires 2026-12-26 03:48:49Z. Artifact ZIP digest: 0311c99d189c65600d3a5b2954deb527ffd6cb938224986dd28734ca34eb7cc0. It was downloaded and the extracted APK SHA-256 was independently recomputed; it matches provenance and Actions output.
- Earlier runs 51239471330 and 51239642942 also compiled the Release successfully but failed only because their workflow revisions still expected the previous version 112 / 2026.12.22.3.00. The verifier and provenance checks were corrected before the final successful run; do not treat either earlier run as a deliverable.
- The new build preserves applicationId and the owner's fixed signing identity and increases versionCode from 112 to 113. This makes it an in-place update candidate; no login, cookie, database, networking or account-state implementation was changed. The new APK has not been installed over the existing HONOR GT Pro installation in this session, so actual post-update account-state retention remains untested here.
- User confirmed the prior version was accepted on HONOR GT Pro / Android 17. Do not claim that the new version's post-update device acceptance has occurred.
- PR #1 remains open/Draft and unmerged.


## Implementation notes — Kotlin UI migration

- Compose Hero is fed by the live ListUrlBuilder and GalleryInfo helper; list data, pagination, sorting, filters and image loading remain on the original adapter.
- Compose drawer uses the existing menu IDs and invokes the original MainActivity menu callback. Native limits/quota and theme footer are retained.
- Cover accent sampling is performed on an executor from the existing thumbnail image callback and cached by image key. Only the decorative Hero highlight changes.
- Kotlin, AGP and Gradle versions remain pinned; compileSdk is moved to API 37. targetSdk remains 30 to avoid changing permission/runtime behavior in this visual milestone.
- No claim of final build, device install or business regression until a matching CI artifact and physical HONOR GT Pro test are verified.


## Kotlin first visual milestone — continuation checkpoint (2026-12-23)

- Latest source branch head at this checkpoint: `aff41417a9e321b8f229f402b1d2c917621b059c`; verify live state before continuing. PR #1 remains Draft and unmerged.
- Added a decorative detail overlay tied to the actual detail cover: shimmer, radial rays, sixteen star glints and expanding white rings. It is non-clickable and skips when Android animations are disabled.
- Native shared cover transition has separate timings: 620ms into the detail scene and 300ms on return. Existing shared-element names and real detail actions/data are retained.
- Visible information/actions/tags/comments/previews enter sequentially at 60ms intervals after real GalleryDetail data is bound. No sample gallery or dummy action is inserted.
- No local Android build is possible in this environment because Android SDK/Gradle are not installed. GitHub Actions for source commits returned `action_required` before creating a job; owner approval is required before a CI build can actually start. No APK or new device screenshots exist.
- The release runner's version metadata is prepared for `2026.12.23.13.00` / code `114`, but its source revision pin must remain on the previous accepted release until visual + functional acceptance and the new signed APK are verified.


## List card geometry checkpoint

- List gallery cards now have 8dp horizontal content gutters, 8dp row spacing, 8dp internal padding, a minimum 138dp cover height (width follows the existing 2:3 image ratio), a 20dp outer radius with the custom asymmetric outline, and a 4dp elevation/6dp max.
- The list's existing measured thumbnail-height calculation is preserved as the minimum when it is larger; the 138dp value is only a lower bound for visual consistency and does not change gallery identity or adapter ordering.


## Recycled-row correctness checkpoint — 2026-12-23

- Guarded the asynchronous reading-progress callback with the holder's current gallery ID. A delayed database lookup can no longer paint one gallery's page progress onto a recycled row belonging to another gallery.
- Removed an unintended display-name Toast from the profile refresh path; refreshing the account/drawer profile now updates the real text and avatar without a popup.
- No authentication, cookie, network, persistence, download or database schema behavior changed.
- This patch is source-only until the exact Release runner has completed; no build or device result is claimed.


## Automation continuation — 2026-12-23 15:13 Beijing

- Live PR #1: open / Draft / unmerged; base `BiLi_PC_Gamer`; head before this handoff update `0cfc625fa41259cb891998955db791179eda56e3`.
- Source branch `app/build.gradle` currently declares `ehviewer.pro.max`, versionName `2026.12.23.13.00`, versionCode `114`. This supersedes the older 112 target in historical PR text; do not downgrade the package version to 112 because the signed installed baseline is already version 113.
- The source branch's PR and push Actions checks for this head both ended `action_required`; the PR run had zero jobs and zero artifacts. These are not Android build results and the source fork is not the approved build lane.
- Forge main pin is `0cfc625fa41259cb891998955db791179eda56e3`. Correct Forge Release run `51273521363` started 2026-12-23 15:12:34 Beijing and failed before Gradle or signing: Android SDK Manager stable channel could not find `platforms;android-37`; Build Tools installation step exited 1, signing and build steps were skipped, and no artifact exists.
- Minimal Forge workflow fix committed as `cc1dba85274da615bc302814538bf83f57f5c522`: install Android 17 API 37 and Build Tools using SDK Manager channel 3 (preview/canary), rather than stable. The pin file was touched in follow-up commit `c288d3df7b79d6bb4d832448ee8ccebf1bf4a341` without changing the source SHA; no new workflow run was visible through Actions run queries at the time of this checkpoint.
- The GitHub connector exposes no workflow-dispatch action. A manual dispatch with source SHA `0cfc625fa41259cb891998955db791179eda56e3` is the remaining external trigger if the push event does not start. Do not rerun the old failed run because it would use its original workflow revision.
- No Release APK, signature/hash check, or HONOR GT Pro / Android 17 test was produced. Preserve the Forge source pin and signing identity; do not claim success.



## Release candidate checkpoint — 2026-12-23 (authoritative latest)

- Source product commit pinned for release: `6043630d428ed256b8644bffb0ad98c7f863ccd0`.
- Forge release runner revision: `24261e05273a863c75f373e399e8e6284d6dcd83`.
- Forge run `51287398594` completed successfully. Actual task `:app:assembleAppReleaseRelease`, package metadata verification, fixed signing certificate verification, provenance generation and artifact upload all passed.
- Verified package: `ehviewer.pro.max`, versionName `2026.12.23.13.00`, versionCode `114`, non-debuggable Release.
- Extracted APK: `Ehviewer-Pro-Max-2026.12.23.13.00-v114.apk`, 34,183,751 bytes. SHA-256: `ececee93f50ccaab101cca061c168b431a78577972d4bd4da33ab9f973a94366`. Workflow provenance records `stable_signing=VERIFIED_EXPECTED_CERTIFICATE`.
- Release run URL: https://github.com/hostheges-fat/Ginnungagap-Forge/actions/runs/51287398594
- Additional source-side UI safety fixes included: clip all detail-cover effects to the actual visible cover bounds; preserve the original title's styled spans when the staggered title entrance ends or is interrupted; compute the home Hero collapse from the RecyclerView's actual scroll offset; restore sufficient bottom scroll clearance in the Compose drawer; remove an accidental duplicate Hero from the ranking screen; and declare the Android XML namespace for the separated detail primary-actions layout.
- The release build uncovered and fixed three real compile/resource issues before success: missing `android` namespace on `gallery_detail_primary_actions.xml`; invalid escaped Java newline/carriage-return character literals; and a typo using `ViewUtils.$` instead of `ViewUtils.$$ ` for the detail action-card lookup. Current source has the corrected forms.
- Current branch head/product SHA and Forge pin were identical at release time. PR #1 is still open, Draft and unmerged. Do not merge without explicit approval.
- The signed artifact is verified for in-place update identity, but no physical HONOR GT Pro installation or post-update data-retention test was performed in this run. Do not claim device acceptance or a real-device regression pass.
- Local extracted APK was independently hashed and matches the workflow provenance. This is the release file to deliver; do not substitute an earlier v114 failed-build attempt.


## 自动巡检续接 — 2026-12-24 15:52 Beijing

- Live PR #1 remains open / Draft / unmerged; base `BiLi_PC_Gamer`; head `7392f00ce72ea36ce687c1da1dace4f7d076602e`.
- Current branch `app/build.gradle` is `ehviewer.pro.max`, versionName `2026.12.23.13.00`, versionCode `114`; this conflicts with the latest task instruction's requested `2026.12.22.3.00` / code `112`. Do not downgrade without resolving which release target is authoritative.
- Source-fork Actions run `51288239595` for this exact HEAD concluded `action_required`; jobs count is zero and artifacts count is zero. This is not a build and must not be rerun as the Android build lane.
- The designated Forge workflow is active, but its live main-branch revision now checks versionName `2026.12.24.07.25` / versionCode `1015`, and its pin is `e9994402d717eef17ff5f801bb4be4c0271acc04`. Its latest successful run `51464513410` built that different source/version, so it is not evidence for this PR head or version 112/114.
- No workflow-dispatch write action is exposed by the connected GitHub tools in this run. Do not mutate the shared Forge workflow/pin blindly: it is presently configured for a different release line.
- No current-HEAD APK artifact, metadata verification, or new HONOR GT Pro device evidence exists. PR remains untouched and unmerged. Next safe action is to reconcile the intended target version (112 versus current branch 114) and align an isolated/verified Forge release workflow before triggering a signed build.
