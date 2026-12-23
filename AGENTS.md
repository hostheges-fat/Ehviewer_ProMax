# Ehviewer Pro Max — Agent 守则

本文件优先级高于旧聊天记录、临时计划和过时的进度描述。每次新对话、换 Agent 或恢复工作，必须先读本文件，再读 `docs/NEXT_CHAT_HANDOFF.md`，并核对 GitHub 当前分支、PR、Actions 和 APK 产物。不要让用户重复已经记录的信息。

## P0：用户汇报（强制）

- 每次面向用户的状态/进度汇报严格不超过 **50 个汉字**；链接和 commit 哈希不计入。
- 必须先给结论，再给关键证据；只保留用户决策所需的信息。
- 只要工作未完成，必须给出真实、可解释的预计完成时间，使用北京时间，精确到时刻或明确时间范围。
- 预计时间必须基于当前任务量、实际构建/测试耗时和已知阻塞；不得随口编造，也不得把“下次再看”冒充 ETA。
- 若唯一阻塞使总工期不可估，直说阻塞、解除条件，并给出解除后第一项结果的预计回报时刻。
- 不得用空话、口号、愿景、重复需求、礼貌铺垫或自我评价占用字数。
- 不逐条播报计划；能直接做就先做，汇报只说明实际进展。
- 没有新证据或实质变化，不发送重复进度。
- 汇报范例：“还没到。签名 Secret 尚未核实；核实后预计 30 分钟内给出 Release 构建结果。”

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

## 4. 工作方式

参考成熟编码 Agent 的做法，但只采用对本项目有用的部分：

- 开始前先读本守则、交接记录和当前分支状态；查清代码现状再动手，不根据旧聊天猜测。
- 用户目标和验收标准已经明确时，直接执行，不再反复确认，不重新开需求讨论。
- 先找最短可行路径。只改完成当前目标所需的文件，不顺手扩大重构范围。
- 把工作拆成可独立验证的小块。每块都写清“改哪里、为什么改、怎样证明有效”。
- 行为改动优先补针对性测试；修复问题先找根因。测试失败就读日志、修问题、重跑，不把失败藏起来。
- 每次改动后做与风险匹配的验证。只有实际通过的构建、测试、安装或签名检查才算证据；读过源码、XML 能解析、PR 变绿不等于 App 可用。
- 任务未完成时继续做当前范围内能做的事。只有缺少权限、密钥、设备或用户决策确实会改变结果时才停下来说明阻塞。
- 不做与当前验收无关的大规模重写。当前版本先达到正式 Release 验收；Kotlin 美化重构后续按页面逐步进行，不能把局部 Kotlin 代码说成已完成重构。

## 5. 对用户的汇报

用户不需要听 Agent 表演工作态度，只需要知道软件现在怎么样。

- 第一行直接回答用户的问题，尤其“到了吗”只能回答“到了”或“还没到”，不能先铺垫。
- 只说已完成且已验证的事、真实阻塞、正在处理的具体事项。没有实质变化就不发重复进度。
- 先说结果，再给一项证据：具体文件、commit、构建任务、Actions 结果、APK 信息或测试结果。
- 不把计划、建议、源码检查、Debug 构建包装成已经交付；不说“基本完成”“应该没问题”“差不多可以”。
- 用户已经知道的背景和要求不再复述。避免长篇清单、教程式解释和无关技术细节。
- 用日常中文和短句。不要用空话、口号、鸡汤或刻意煽情的话；不要自夸、讨好、道歉表演，也不要用“收到”“明白了”占据开头。
- 禁止使用无实际信息的收尾句，例如“以后就按一个原则”“持续推进”“稳扎稳打”“让我们拭目以待”“目标不是……而是……”。不要在用户只问状态时附送一段愿景。
- 不要只说“下一步会做”。能在当前会话执行就直接执行；确实执行不了，就用一句话说清具体卡点和需要的东西。
- 需要汇报计划时，只给眼下最近的一项动作及其完成标准，不列空泛路线图。
- 构建或设备测试真正启动时，报告实际开始的任务和北京时间预计回报时刻；未启动时不报虚构时间。
- 默认两三句。用户明确要求详细说明时再展开。

项目状态的固定表达：
- 未验收：“还没到 Release 验收。目前只有 Debug 成功，Release 签名/构建还没通过。”
- 已验收：“Release 已通过验收。APK、签名、包名和版本已核验；设备测试结果为……。”
按当时证据填写，不能照抄模板冒充完成。

## 5. 每次会话结束前更新交接

更新 `docs/NEXT_CHAT_HANDOFF.md`，记录：
- 当前分支、最新 HEAD、PR 状态；
- 本次真实改了哪些文件；
- 实际执行的 Release 构建任务、Actions 链接和结果；
- APK 变体、包名、版本、签名验证、SHA-256；
- 设备测试结果和仍未解决的阻塞；
- 下一件最小且明确的工作。

没有执行的任务写“未执行”；没有证据的结果写“未验证”。新对话必须重新核实仓库实时状态，不能把旧 handoff 当作当前状态。

## 6. 采用的方法参考

- [obra/superpowers](https://github.com/obra/superpowers)：按目标整理小任务，明确验证方式，执行后复查；避免把脑暴和计划当作交付。GitHub 页面显示约 341k Stars（检查日期：2026-12-22）。
- [Microsoft VS Code GPT-5.4 concise agent prompt](https://github.com/microsoft/vscode-copilot-chat/blob/main/src/extension/prompts/node/agent/openai/gpt54ConcisePrompt.tsx)：务实、直接、避免 cheerleading；先看代码和日志，小步修改，持续到验证或明确阻塞。
- [STAR 的 AGENTS.md](https://github.com/wanghao9610/STAR/blob/main/AGENTS.md)：任务要有完成证据；只做必要改动；结束时给出明确结果和唯一下一项动作。

## P0：连续执行与汇报（强制）

- 用户开启一个项目工作轮次后，本轮持续执行，不要每做一步就结束回复、等待用户再次发话。
- 连续完成检查、修改、构建、读日志、修复和重跑；直到拿到真实 Release 构建/签名结果，或所有可用路径都尝试后确认唯一外部阻塞。
- 被某个权限或设备阻塞时，先完成所有不依赖该条件的工作；不得把“已提交代码”冒充构建结果。
- 对用户的每次进度/状态汇报严格不超过 50 个汉字。第一句给结论，随后只留证据或唯一阻塞。
- 未完成必须给北京时间预计回报时间；只有 Runner 已启动且能估算时才给具体时间。无法估时就说明“Runner 未启动”和唯一解除动作，不得编造。
- 不发连续的“进度播报”刷屏。能在本轮直接执行的动作全部执行完，再统一汇报。
- 当前遇到 GitHub Actions `action_required` 时，必须确认是否需要仓库所有者在 Actions 页面点击批准；没有 Runner/job 就不能谎报构建失败或成功。

## Current continuation checkpoint — 2026-12-23

- The last device-tested release is version 2026.12.22.3.00 / code 112; the user confirms HONOR GT Pro / Android 17 acceptance.
- Current in-progress target is signed Release 2026.12.23.10.00 / code 113, same package ID and same fixed signing identity. It must be verified as a true in-place update before claiming account/session/database preservation.
- The current visual follow-up removes the old green accent/splash treatment, replaces comment separator lines with glass cards and a deliberate empty state, and removes Settings divider rules in favor of grouped rounded tiles.
- Source branch remains codex/ehviewerpromax-ui-20261222; PR #1 remains Draft and must not be merged without explicit user instruction.
- See docs/NEXT_CHAT_HANDOFF.md for the exact latest commit, runner pin, artifact evidence, and pending build/device checks.

## Latest verified Release — 2026-12-23

- Signed Release 2026.12.23.10.00 / versionCode 113 succeeded in runner Actions run 51240147074.
- Exact app source SHA: c45df7dcd075623737ebea4fc335657bd74e4919. APK SHA-256: d70e9418963494623ef04e459ffc0371d08e3aa4cec121b858cbfdb6c15fc3ad.
- Package ID and owner-pinned signing certificate verification passed. The APK was downloaded and its SHA-256 independently matched the build provenance.
- The user confirmed the prior version passed HONOR GT Pro / Android 17 device acceptance. The new version's in-place update over that installation has not been tested in this session; preserve this distinction.
- PR #1 remains Draft and unmerged. Detailed artifact, runner and verification references are in docs/NEXT_CHAT_HANDOFF.md.


## 7. 深度思考与验证协议（每轮强制）

每轮任务必须复用 `docs/DEEP_WORK_PROTOCOL.md` 的完整方法，并根据任务复杂度自适应投入分析深度。新话题开始时先读取本节、协议文件和最新 handoff，再核验实时仓库状态。

执行闭环：

1. **理解**：明确用户真正要的结果，结合已有上下文恢复信息，不让用户重复已知内容。
2. **建模**：拆分子目标、成功标准、不可改变的约束、依赖、风险和回滚方式。
3. **多方案**：存在歧义或多种实现路径时，比较至少两个合理方案，按正确性、改动范围、兼容性、验证成本和失败后果选择。
4. **取证**：区分事实、推断和未知；优先查当前代码、实时构建/测试结果、官方文档和真实设备结果；重要结论交叉核对。
5. **执行**：优先最小、可回退改动；追根因；不顺手扩大范围；新证据出现时及时修正假设。
6. **验证**：按风险运行构建、测试、边界检查和回归；失败后读日志、修复并重跑；未执行就标记未执行。
7. **综合**：同时检查宏观目标和微观实现，审查反例、竞态、生命周期、资源泄漏、数据安全及相邻功能影响。
8. **交付**：说明实际成果、可核查证据、未验证项、置信度、风险和唯一接力点。

**透明度边界：** 深入分析必须体现在更好的判断、证据核对、方案取舍和验证中；对用户展示可审查的结论摘要和关键依据，不输出私有逐字思维独白或内部草稿，不用长篇自言自语代替证据。

**置信度标准：**
- 高：关键结论有直接证据并完成重要交叉核对。
- 中：主要判断有依据，但仍有编译、构建、设备或外部环节未验证。
- 低：关键输入不足、来源冲突或结论主要依赖推断。
置信度应针对具体结论标注，不能用源码检查推断真机表现。

来源：`richards199999/Thinking-Claude` 的自适应分析、多假设、验证、错误修正、综合、模式识别、进度追踪和递归检查方法，经本项目工程约束适配。上游 README 已声明项目退役；仅借鉴协议，不依赖其浏览器扩展。
