# Ehviewer Pro Max — Agent 守则

本文件优先级高于旧聊天记录、临时计划和过时的进度描述。每次新对话、换 Agent 或恢复工作，必须先读本文件，再读 `docs/NEXT_CHAT_HANDOFF.md`，并核对 GitHub 当前分支、PR、Actions 和 APK 产物。不要让用户重复已经记录的信息。

## 1. 当前唯一目标：把这一版 Release 做到可验收

用户只验收 **正式签名 Release APK**。Debug APK、`appReleaseDebug`、源码截图、XML 检查、Fastlane 元数据检查，都不能算版本交付，也不能说“已验收”。

截至 2026-12-22 本检查点：
- 开发分支：`codex/ehviewerpromax-ui-20261222`；基线分支：`BiLi_PC_Gamer`；PR #1 保持 Draft，未经用户要求不得合并。
- 已有一次成功 Android 构建，但生成的是 **Debug** 变体 `appReleaseDebug`，不是 Release。
- `.github/workflows/build.yml` 当前执行 `./gradlew app:assembleDebug`，没有证明 Release 能构建或签名。
- 当前版本配置为 applicationId `ehviewer.pro.max`、versionName `2026.12.22.3.00`、versionCode `112`。
- 因此当前结论是：**还没到验收。** 新对话必须重新核实最新状态，不得沿用这条历史结论冒充实时检查。

本阶段不要为了“架构先进”而扩大范围。先把当前这版做成可靠、可安装、可验证的 Release 交给用户。用户之后仍希望 Kotlin 美化重构，但当前代码主要是既有 Java/XML 界面的视觉调整和局部修复，**不等于已经完成 Kotlin-first 重构**。不要夸大，不要把 Kotlin 重构当成本版 Release 验收的借口或前置条件；确有 Release 阻塞时只做必要、最小的修复。

## 2. Release 验收门槛（缺一不可）

1. 使用用户已存放在其 GitHub 账号/仓库相关设置中的签名资料。先检查现有 GitHub Actions workflow、Gradle 配置，以及可安全查看的 Secret 名称；只引用已经确认存在的 Secret 名称，不猜名称、不索要用户在聊天里粘贴密码或私钥。
2. 签名值只能通过 GitHub Actions Secrets/安全环境变量传给构建步骤；禁止打印、回显、写入日志、提交仓库、上传为独立产物或写进 handoff。任何时候都不得输出 Secret 值。
3. 仓库根目录当前有历史文件 `test.key`。它尚未完成安全鉴定，**不得擅自把它当正式签名密钥使用**。正式签名必须来自用户指定的 GitHub 安全存储。
4. 确认 productFlavor 与 buildType 后，执行实际 Release 变体任务（当前配置预期为 `appReleaseRelease`，先用 Gradle task 列表确认准确任务名），不得再用 `assembleDebug` 代替。
5. 对最终 APK 实际检查：构建任务成功；APK 文件存在且可解包；`applicationId`、版本名和 versionCode 正确；`debuggable=false`；签名验证通过（例如 `apksigner verify --verbose --print-certs`）；记录 SHA-256；确认产物来自本次记录的源码提交。
6. 能使用目标设备时，至少验证 HONOR GT Pro / Android 17 的安装和启动；设备不可用时，明确标为未实测，不能编造。
7. 提供可拿到的 APK、SHA-256、版本信息、签名验证结果、源码提交和 Actions 构建记录。只有以上 Release 检查完成，才可说“可交付/达到验收”；正式发布到 GitHub Release 还需确实创建成功，不能把 Actions Artifact 说成 GitHub Release。

如果目前无法读取 Secret 名称或没有权限访问设置，先完成代码和 workflow 能做的部分，再把**唯一真实阻塞**简短报告给用户。不要假称已经找到密钥或已经签名。

## 3. 改代码的边界

- 保留现有 EH/EX 登录、Cookie、画廊、搜索、详情、阅读器、下载、收藏、历史、数据库和网络行为。
- DNS、Hosts、DoH、代理、TLS、Cookie 和站点请求逻辑是保护区；视觉重构不得顺手重写。
- 不要用 Demo、假数据、空白页面或静态假按钮替代现有功能。
- 保留上游 LICENSE、NOTICE 和第三方许可。
- 改动应小步可回退；每次只解决明确问题，并用实际构建/测试验证。
- 不能因为代码里有 Kotlin 文件或局部 Kotlin 修复，就宣称 UI 已完成 Kotlin 重构。

## 4. 对用户怎么汇报

用户只关心这一版**到底能不能验收**。汇报第一句先给结论：到了 / 还没到。

- 全程用自然、直白的中文；通常两三句，每句只讲一件事。
- 不要长篇复述需求、空泛鼓励、AI 式绕圈、堆术语、反复讲计划，尤其不要把“准备做”写成“已经完成”。
- 只报告三类事实：已经实际完成并验证的结果、当前真实阻塞、下一项正在推进的具体工作。
- 没有 Release 就直说“还早着，当前只有 Debug，Release 还没过”；不要拿 Debug、PR 绿色或设计文档包装成验收进度。
- 构建/测试真正开始时，给出北京时间预计汇报时刻；状态有实质变化再更新。不要让用户盯 Actions、手动催进度，也不要承诺后台稍后交付。
- 不要在每次汇报中重新解释项目背景。用户已给过的目标、设备、包名和验收要求直接沿用。

推荐表达方式：
- 未达到：“还没到验收。目前只有 Debug 成功，Release 签名和安装验证还没过。”
- 达到：“到了。这份是正式签名 Release，包名/版本/签名均已核验，设备安装启动也通过。”
按实际证据替换内容，不得照抄模板冒充结果。

## 5. 每次会话结束前更新交接

更新 `docs/NEXT_CHAT_HANDOFF.md`，记录：
- 当前分支、最新 HEAD、PR 状态；
- 本次真实改了哪些文件；
- 实际执行的 Release 构建任务、Actions 链接和结果；
- APK 变体、包名、版本、签名验证、SHA-256；
- 设备测试结果和仍未解决的阻塞；
- 下一件最小且明确的工作。

没有执行的任务写“未执行”；没有证据的结果写“未验证”。新对话必须重新核实仓库实时状态，不能把旧 handoff 当作当前状态。
