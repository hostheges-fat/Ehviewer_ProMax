# T0 Handoff — EhViewer Pro Max

> Status: GitHub App access verified; isolated implementation branch created. Initial product identity and launcher branding changes are committed. No APK build has been verified yet.

## 1. Product requirements

### Personal-device target (owner confirmed)
- Personal-use software only; do not spend effort on commercial product polish, wide device coverage, store compliance, or broad OEM compatibility unless it affects the target handset.
- Primary device: HONOR GT Pro.
- OS target: Android 17.
- UI language: Simplified Chinese (zh-CN).
- First-release acceptance: install and launch reliably on this handset; Chinese navigation and core browse/search/login/read/download flows work smoothly.
- Visual priority: comfortable one-handed use, clear text hierarchy, smooth scrolling/gestures, restrained transitions, low jank and sensible battery/memory use. Avoid expensive visual effects that make the image reader slower.
- Do not treat the version as a public-market product release; prioritize this device and personal workflow.

- Display name: `Ehviewer Pro Max` (internal product identifier: `Ehviewer1222`)
- Android applicationId requested: `ehviewer.pro.max`
- Version name requested: `2026.12.22.3.00`
- Launcher mark: soft pastel / fairy-tale style uppercase `E`
- Kotlin-first UI modernization; preserve all working EHViewer features and service behavior.
- Preserve existing E-Hentai / ExHentai endpoints, request semantics, login/cookies, source selection, proxy, Hosts, DoH, and TLS behavior.

## 2. Repository and working branch

- Repository: https://github.com/hostheges-fat/Ehviewer_ProMax
- Base branch: `BiLi_PC_Gamer`
- Base commit: `cfad605f56c7fccec027fd0a84db0dab2ef9012e`
- Base commit date: `2026-12-20T07:20:27Z`
- Working branch: `codex/ehviewerpromax-ui-20261222`
- Working branch was created from the exact base commit above.
- GitHub App installation `188485524` now lists this repository with push/admin/maintain permissions.
- Do not commit product work directly to `BiLi_PC_Gamer`; keep changes on the working branch and review via PR.

## 3. Build baseline (source inspection)

- Gradle Groovy DSL; wrapper `./gradlew` exists.
- Android Gradle Plugin: `9.5.3`.
- Kotlin Android plugin: `2.2.10`.
- Java/Kotlin bytecode target: Java 21.
- `compileSdk 35`, `minSdk 23`, `targetSdk 30`.
- Existing namespace: `com.hippo.ehviewer`.
- Base-branch applicationId: `com.xjs.ehviewer`; working branch now uses `ehviewer.pro.max`.
- Base-branch versionCode/versionName: `111` / `2.0.2.11`; working branch now uses `112` / `2026.12.22.3.00`.
- Base-branch app label: `EhViewer`; working branch now uses `Ehviewer Pro Max`.
- GitHub workflow config uses Temurin JDK 21 and `./gradlew app:assembleDebug`.
- The working runtime has JDK 21 but no configured Android SDK; no local APK build has been produced.
- Debug applicationIdSuffix has been removed so the debug APK also uses the requested exact package ID ehviewer.pro.max.
- The latest base commit query returned no associated push workflow runs; CI success is not yet established.

Versioning: set requested versionName exactly. Select a monotonically increasing integer versionCode after examining release/tag history. Changing applicationId creates a separate Android install identity, not an in-place update to `com.xjs.ehviewer`.

## 4. Feature parity — preserve existing behavior

- Sign-in, cookie sign-in, WebView sign-in, profile fetch, site selection.
- Gallery browse/list, quick search, image search, detail, comments, previews, ratings, top lists.
- Favorites, subscriptions/watched, history, filters, blacklist, tag search/management.
- Online reader, local/archive reader, image sharing and original-image save.
- Downloads, archive downloads, torrent, labels, download search, import/export, cancellation.
- Settings, proxy/Hosts/DNS, reading/display, privacy/security/biometric, update flow.
- Wi-Fi transfer server/client, local DB, backup, SAF/FileProvider, shortcuts, deep links, notifications, foreground services.

Do not remove a route or replace its behavior until a screen/action parity matrix and regression test exist.

## 5. Network freeze zone

Keep these paths and behaviors unchanged during visual/UI work:

- `app/src/main/java/com/hippo/ehviewer/EhProxySelector.java`: direct/system/HTTP/SOCKS proxy modes.
- `app/src/main/java/com/hippo/ehviewer/client/EhHosts.java`: DNS precedence is user Hosts DB, enabled built-in EH/EX mappings, enabled DoH (`https://77.88.8.1/dns-query`), then system DNS; returned addresses are shuffled.
- `app/src/main/java/com/hippo/ehviewer/Hosts.java`: SQLite-backed Hosts store and IP parsing.
- `app/src/main/java/com/hippo/ehviewer/EhApplication.java`: main and image OkHttp clients, caches, shared cookie jar, DNS, proxy, interceptors, Set-Cookie sync to WebView, conditional VPN/domain-fronting TLS branch. Main client uses 10s connect/read/write timeout and a 10-idle/5-minute pool; image client intentionally disables redirects and uses 20s connect/read/write/call timeouts. Do not normalize these differences.
- `app/src/main/java/com/hippo/ehviewer/Settings.java`: preserve persisted network preference keys, defaults, migrations, and accessors.
- `app/src/main/java/com/hippo/ehviewer/client/**`: preserve EhClient/EhEngine/request builders/cookies/parsers/URL construction and request semantics.
- `app/src/main/res/xml/network_security_config.xml`: preserve trust anchors and domain policy.
- `AndroidManifest.xml`: preserve network permissions, domain/deep-link filters, services, provider grants and network config.

Kotlin UI/Compose/ViewModels may orchestrate existing domain interfaces only; they must not reimplement network/auth/cookie/download/parser logic.

## 6. UI migration strategy

- Existing main navigation uses Java `MainActivity`, `StageActivity` / `SceneFragment`, Material NavigationView and custom drawer.
- Keep current navigation, state restoration, intents and deep-link behavior while migrating one presentation surface at a time.
- Introduce Kotlin-first presentation and Compose/View interoperability only where it is incrementally safe; do not replace the app architecture wholesale.
- Style direction: porcelain/cream surfaces, petal-pink primary, soft lilac secondary, muted cocoa text, restrained gold/sparkle details; precise spacing/type, rounded card geometry, quiet dividers and restrained elevation.
- Support light/dark/AMOLED, accessible contrast and 48dp touch targets.
- Preserve reader gestures and performance; avoid heavy blur/compositing over image content and avoid blocking image decode with animation.

## 7. Existing owner changes — do not replay blindly

`my_changes.txt` contains a 1,100-line patch record for 10 paths:
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/hippo/ehviewer/client/EhTagDatabase.java`
- `app/src/main/java/com/hippo/ehviewer/ui/TagSelectorActivity.java`
- `app/src/main/java/com/hippo/ehviewer/ui/scene/gallery/list/GalleryListScene.java`
- `app/src/main/java/com/hippo/ehviewer/widget/SearchLayout.java`
- `app/src/main/res/drawable/bg_tag_selector.xml`
- `app/src/main/res/layout/item_tag_chip.xml`
- `app/src/main/res/layout/search_normal.xml`
- `app/src/main/res/values/strings.xml`
- `gradle/wrapper/gradle-wrapper.properties`

These paths and the tag-selection flow already exist on the live branch. The patch file is provenance/audit material, not a replay script. A section-by-section review is still required before editing any of these paths.

## 8. Package / FileProvider migration risk

- Keep source namespace `com.hippo.ehviewer` unless source-level reasons justify changing it.
- Requested `ehviewer.pro.max` is an applicationId change.
- Manifest provider uses `${applicationId}.fileprovider`.
- Gradle sets both release/debug `BuildConfig.FILE_PROVIDER_AUTHORITY` to `ehviewer.pro.max.fileprovider`; the debug `applicationIdSuffix` is removed so the generated value matches the manifest's `${applicationId}.fileprovider`.
- Re-check every `BuildConfig.FILE_PROVIDER_AUTHORITY` call site before any future applicationId or build-type change.

## 9. Security / hygiene

- Root-level `test.key` is tracked (2,677 bytes). Its contents have not been opened or exposed. Treat as potentially sensitive until file type and usage are established.
- If it is real private signing material, rotate/revoke it and remove it from Git history; deleting only the current copy is insufficient.
- Never commit keystores, passwords, API tokens, cookies, service JSON, local.properties, or machine-local configuration.
- No broad cleanup has been performed. Preserve assets, native code, licenses, migration files and build inputs until references prove safe to remove.
- A simple marker scan of `my_changes.txt` found no common token/password/private-key markers; this is not a complete secret audit.

## 10. Current execution state

### User-facing progress preference
- Report in plain Chinese, without engineering-heavy phrasing or self-justifying analysis.
- One sentence should communicate one concrete, user-visible meaning or next step.
- Stop to report only when a test run is actually in progress; state a specific expected finish time in Beijing time (China Standard Time, UTC+08:00). Do not fabricate an ETA when no test is running.
- Avoid status chatter that does not change the user's understanding of usability, next delivery, or a real blocker.

### First usable personal build estimate
- Estimate: about 3–5 focused development days for the first installable daily-use version on HONOR GT Pro / Android 17 / Simplified Chinese.
- Scope: stable build/install/startup, first-pass home and key navigation refresh, preserve core browse/search/login/reader/download behavior, and targeted device regression.
- A full restyle and Kotlin migration of every legacy screen is a separate follow-up measured in additional weeks; it is not a prerequisite for the first usable build.


- Authorization verified: GitHub App installation `188485524` lists `hostheges-fat/Ehviewer_ProMax` with push permission.
- Working branch: `codex/ehviewerpromax-ui-20261222`; base `cfad605f56c7fccec027fd0a84db0dab2ef9012e`.
- T0 document commit: `3b58decdc2a960774615de086bf8a3c85e409c7b`.
- Product metadata commit: `b753cea8bfe5361c486dee97fc7432a85687e012`.
- App label commit: `904f4d5147bcd2f27352e121afe2424337a69e28`.
- Pastel launcher vector commit: `11fffabb47a6dd227f6b651dd3ce632cbacf204e`.
- Manifest launcher icon commit: `31629ae5a53c570fe05fca4c27f3fa9ed1849cd0`.
- Working branch now has applicationId `ehviewer.pro.max`, versionCode `112`, versionName `2026.12.22.3.00`, app label `Ehviewer1222`, aligned FileProvider authority constants, and a pastel uppercase-E vector icon.
- A draft PR is open: https://github.com/hostheges-fat/Ehviewer_ProMax/pull/1 (head `codex/ehviewerpromax-ui-20261222`, base `BiLi_PC_Gamer`). The workflow is configured for pushes and PRs targeting only `BiLi_PC_Gamer`; no run was returned by the workflow-runs query for the current PR head. Local build remains blocked by missing Android SDK; no APK is available.

## 11. Next actions

- [x] Verify repository appears in GitHub App installation scope with push access.
- [x] Create isolated working branch from verified base commit.
- [x] Add this T0 continuity document.
- [ ] Inspect release tags/history to choose versionCode.
- [ ] Inspect `test.key` type and references without displaying contents; rotate and purge history if it is private signing material.
- [ ] Audit FileProvider authority call sites and all 10 paths in `my_changes.txt`.
- [ ] Record baseline CI build status.
- [ ] Create a complete feature parity matrix and UI component inventory.
- [x] Implement applicationId, versionName/versionCode, pastel `E` adaptive icon, and the `Ehviewer Pro Max` app label for Simplified Chinese.
- [x] Add the first shared Porcelain Petal color palette and apply it to light, dark and AMOLED theme foundations.
- [ ] Continue the home, gallery/search, detail, downloads, sign-in and reader visual pass in small commits while keeping routing and business logic intact.
- [ ] Run build, UI smoke tests, login/search/reader/download regressions, and network behavior checks.
- [ ] Produce and attach an APK only after a successful build and artifact/package verification.

## 12. Handoff rule

At each meaningful session end, update this document with branch/head, changed paths, rationale, actual tests/build results, blockers and the next smallest action. A new session must read this file and verify the live branch HEAD before continuing.


## 13. Session log — 2026-12-22

- Confirmed GitHub App installation now includes this repository with push/admin/maintain permissions.
- Created `codex/ehviewerpromax-ui-20261222` from the verified base commit; original base branch was not modified.
- Committed the initial handoff document and the first branding/metadata slice described above.
- Updated `app/build.gradle`, `app/src/main/res/values/strings.xml`, `app/src/main/AndroidManifest.xml`, and added `app/src/main/res/drawable/ic_launcher_pro_max.xml`.
- Read-back verification confirms applicationId, version values, label, FileProvider manifest placeholder, and launcher icon references are consistent at the file-text level.
- GitHub Actions returned no workflow runs for the latest commit; no compilation or runtime test has been claimed.
- Next: verify Gradle/AGP wrapper compatibility and CI behavior; audit authority call sites, test.key, version tags, and feature parity before broader UI work.

- Draft PR #1 created to expose the initial slice to review and target the existing CI workflow; it was not merged. Workflow-run lookup returned no runs for the PR head.


## 14. User device and personal-use acceptance standard

- Intended device: HONOR GT Pro only.
- Intended OS baseline: Android 17 as stated by the user.
- Primary UI language: Simplified Chinese.
- Distribution/use: personal software for one owner's device, not a commercial product or public app-store release.
- Do not spend effort on broad multi-device market coverage, storefront polish, marketing assets, analytics growth, or enterprise/product concerns unless they directly affect this device's real use.
- First-version acceptance must prioritize install/launch, sign-in (including existing WebView/cookie paths), browse/search, detail/reader gestures, favorites/history, download and local archive reading, persistent settings, and recovery after app/process restart.
- Keep the existing network source selection, Hosts/DNS/DoH/proxy/TLS behavior intact; verify real network outcomes on the target device rather than optimizing for synthetic benchmarks alone.
- Test UI for the target device's actual screen resolution, refresh rate and system font/display settings when available; don't guess the exact hardware configuration if it has not been read from the device.
- User-facing progress reports should be plain-language Chinese. Each sentence should state one concrete result or next action with an obvious impact on the user's experience. Avoid engineering jargon, internal reasoning, verbose process narration, and claims that no longer help the user decide what happens next.
- Pause development only when an actual test is being run. When a test run is active and expected completion can be estimated, tell the user the expected finish time in Beijing time (UTC+8). Do not invent a test run, imply background work, or promise delivery later without a running execution.

## 15. First-version acceptance checklist for HONOR GT Pro / Android 17

- [ ] Install on the actual HONOR GT Pro without signing/update conflicts; document that the new applicationId installs as a separate app from the old package.
- [ ] Chinese text, toolbar, dialog, system bars, gesture navigation and keyboard layout remain readable and correctly inset.
- [ ] Launch, sign in, switch EH/EX site and restore session after relaunch.
- [ ] Gallery list, text search, advanced search, tag selector and image search work.
- [ ] Gallery detail, comments/previews/favorites work.
- [ ] Reader: swipe/page navigation, progress restore, screen orientation and long image rendering work without touch interception.
- [ ] Downloads: queue/cancel/resume, archive download, storage permission / SAF selection, file naming and completed archive opening work.
- [ ] Existing settings persist; Hosts, built-in hosts, DoH and proxy mode selections still work.
- [ ] Background download/notification behavior and restart recovery work under HONOR power management.
- [ ] No regression to deep links, file intents, Wi-Fi transfer, local archive reader, backup/restore and shortcuts.
- [ ] Build and package metadata confirm exact applicationId/versionName and output APK installability.



## 14. Personal target and reporting preference — 2026-12-22

- The user confirmed this is personal-use software, targeting HONOR GT Pro / Android 17 / Simplified Chinese only.
- First usable build estimate communicated: 3–5 focused development days, for device install, launch, key UI refresh, and core-flow regression; whole-project all-screen Kotlin restyle is explicitly not included in that first milestone.
- User requests plain, natural Chinese progress messages, one clear point per sentence, no unnecessary engineering narration.
- When an actual test run is in progress and work pauses for it, report the expected finish as an explicit Beijing-time clock time. Do not provide made-up ETAs when no test is running.
- Debug applicationIdSuffix .debug was removed so assembleDebug can produce package ehviewer.pro.max; debug FileProvider authority now matches ${applicationId}.fileprovider.
- .github/workflows/build.yml push trigger now includes codex/ehviewerpromax-ui-20261222; workflow read-back confirms it is active, but Actions API currently reports zero workflow runs for this branch.


## 16. Session log — 2026-12-22, first visual foundation

- Continued on `codex/ehviewerpromax-ui-20261222`; the working branch was already 17 commits ahead of `BiLi_PC_Gamer` and had the initial app identity, version, FileProvider value, launcher icon, and visual style guide. No new branch was created.
- Added the named Porcelain Petal palette to `app/src/main/res/values/colors.xml`: petal rose, deep rose, on-dark rose, lilac, champagne, porcelain, blush, ink, divider, and dark-surface tokens.
- Applied porcelain backgrounds and a quiet porcelain toolbar to the light theme; applied warm plum-charcoal surfaces and softened rose active states to Dark; retained pure black surfaces for AMOLED.
- Updated the default and Simplified Chinese app labels to `Ehviewer Pro Max`.
- Files changed in this pass: `app/src/main/res/values/colors.xml`, `app/src/main/res/values/themes.xml`, `app/src/main/res/values/strings.xml`, and `app/src/main/res/values-zh-rCN/strings.xml`.
- The four file changes were read back from the branch and the expected palette/theme/label values were present.
- GitHub Actions returned no workflow run for the latest head commit for either `push` or `pull_request`; no local Android SDK build was available. No APK, successful compile, or device test is claimed.
- Existing applicationId `ehviewer.pro.max`, versionCode `112`, versionName `2026.12.22.3.00`, source namespace, navigation, sign-in, gallery, reader, download, database, and network stack were not changed in this visual pass.
- Next smallest action: obtain one successful Android build on CI or the target handset, then check the home/navigation surface on HONOR GT Pro before advancing to gallery/search.


## 17. Session log — 2026-12-22, main drawer and gallery entry polish

- Kept the existing `MainActivity`, `EhDrawerLayout`, `NavigationView`, and `GalleryListScene` navigation path. No replacement navigation framework or placeholder screens were introduced.
- Drawer menu now uses a theme-aware petal tint selector and a rounded blush selected-item surface; all existing menu item IDs and click handlers remain intact.
- Drawer header keeps the user's avatar, editable background image, and display name. Added a subtle plum overlay and the app-name wordmark without removing the existing image customization callbacks.
- Theme-cycle control now uses porcelain in Light and warm plum surface in Dark; AMOLED stays black.
- Gallery search entry now uses a softer 18dp rounded card and slightly higher elevation. Existing SearchBar class, search suggestions, filtering, query submission, and list data behavior are unchanged.
- Files changed in this pass: `activity_main.xml`, `nav_header_main.xml`, `nav_item_tint.xml`, `nav_item_background.xml`, `nav_header_overlay.xml`, `MainActivity.java`, `styles.xml`, and `scene_gallery_list.xml`.
- No gallery list adapter, site request, pagination, login, download, reader, database, or networking behavior was changed.
- Source-level read-back checks confirmed the navigation tint/background references, header overlay/wordmark, theme-switch surface colors, and SearchBar style application. Android compilation and HONOR GT Pro runtime verification remain outstanding.
- Next: review gallery list row cards and search/filter expanded states, then proceed to gallery detail. Do not mark this slice complete until a successful build and target-device check are available.


## 18. Session log — 2026-12-22, design reference library and first glass treatment

- Reviewed the five supplied design references and translated their useful lessons into Android-specific rules. Added root `DESIGN.md` as the concise, agent-readable design contract and extended `docs/UI_STYLE_GUIDE.md` with glass-material guardrails.
- Added theme-aware glass surface and edge colors for Light, Dark, and AMOLED. The first search-bar treatment uses a translucent tint, a fine highlight stroke, and restrained elevation; it is glass-inspired styling, not true real-time backdrop blur.
- Unified the corner/elevation treatment for both existing gallery adapter variants in List and Grid mode. Only the four existing item layouts changed; adapter selection, cover loading, pagination, sorting, filtering, search, favorites, and download state logic were not edited.
- Added `app/src/main/res/drawable/search_bar_glass_foreground.xml` and applied it only to the existing gallery SearchBar. The original SearchBar view, suggestion behavior, keyboard actions, and listeners remain intact.
- Resource and layout files were committed to `codex/ehviewerpromax-ui-20261222`. Read-back/resource consistency checks are still required. No Android compile, APK, emulator run, or HONOR GT Pro runtime test is claimed at this point.
- True live backdrop blur is intentionally deferred until a small-surface implementation with a non-blur fallback can be measured on the target device; the reader and moving gallery covers will not be blurred.
- Next: read back every changed resource, check whether GitHub Actions actually starts for the new head, then fix any resource/build errors before expanding into detail-page work.


## 19. Session log — 2026-12-22, gallery detail surface polish

- Refined the existing gallery detail hero title typography with a medium-weight system face and slightly more comfortable line spacing.
- Replaced the detail page's small-corner download/read action card with the shared petal action-card treatment: 18dp corners, low elevation, and a little more breathing room. Existing view IDs, click listeners, download/read handlers, and layout hierarchy remain unchanged.
- Kept the hero's existing theme-driven color and transition target intact; no extra overlay was retained after checking the frame/elevation relationship.
- No GalleryDetailScene Java behavior, request flow, rating, favorite, comments, preview, or download logic was changed.
- Next: run the Android debug build through the branch push workflow, then inspect the build result before further UI work.

- Follow-up detail polish: the download/read action card now uses an 18dp raised surface, the title has a clearer medium-weight hierarchy, tag-group labels use a separate high-contrast rose tone in all three themes, and tag groups have a small vertical breathing space. Existing tag click/long-click behavior remains unchanged.


## 20. Session log — 2026-12-22, next-chat handoff

- Verified current branch head before this handoff note: `46746e1bc4cf94483d4afcca4490d032c6cdfe54`; latest product UI commits cover gallery detail title/action-card/tag-group polish.
- Updated `DESIGN.md` to make the visual direction explicitly flexible rather than a rigid specification. The first-release visual result and usability take priority over literal rule-following.
- Added `docs/NEXT_CHAT_HANDOFF.md` with the current repository state, completed slices, verified build status, next execution order, and the user's short-report / Beijing-time estimate preference.
- Latest verified build status remains: workflow active, but zero Actions runs and no combined status checks for the head; no APK or successful compile has been verified.
- Next chat should read `docs/NEXT_CHAT_HANDOFF.md` and `docs/T0_HANDOFF.md`, continue on the same working branch, and start with a real Android debug build. At test/build start, give one specific Beijing-time estimated finish point.
