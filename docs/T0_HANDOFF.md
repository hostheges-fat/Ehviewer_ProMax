# T0 Handoff — EhViewer Pro Max

> Status: GitHub App access is now enabled for this repository. Working branch created successfully. Implementation has not yet changed app source code; this commit records the verified baseline and safety constraints.

## 1. Product requirements

- Display name: `Ehviewer1222`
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
- Existing applicationId: `com.xjs.ehviewer`.
- Existing versionCode: `111`; versionName: `2.0.2.11`.
- Existing app label: `EhViewer`.
- GitHub workflow config uses Temurin JDK 21 and `./gradlew app:assembleDebug`.
- The working runtime has JDK 21 but no configured Android SDK; no local APK build has been produced.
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
- Gradle currently hard-codes `BuildConfig.FILE_PROVIDER_AUTHORITY` as `com.hippo.ehviewer.fileprovider` for release and `com.hippo.ehviewer.debug.fileprovider` for debug. Audit every call site and align generated values with actual manifest authorities before changing applicationId.
- Debug build currently appends `.debug`; release variant is the one expected to use exact applicationId `ehviewer.pro.max`.

## 9. Security / hygiene

- Root-level `test.key` is tracked (2,677 bytes). Its contents have not been opened or exposed. Treat as potentially sensitive until file type and usage are established.
- If it is real private signing material, rotate/revoke it and remove it from Git history; deleting only the current copy is insufficient.
- Never commit keystores, passwords, API tokens, cookies, service JSON, local.properties, or machine-local configuration.
- No broad cleanup has been performed. Preserve assets, native code, licenses, migration files and build inputs until references prove safe to remove.
- A simple marker scan of `my_changes.txt` found no common token/password/private-key markers; this is not a complete secret audit.

## 10. Current execution state

- Authorization verified: GitHub App installation `188485524` lists `hostheges-fat/Ehviewer_ProMax` with push permission.
- Working branch created: `codex/ehviewerpromax-ui-20261222`.
- Branch base: `cfad605f56c7fccec027fd0a84db0dab2ef9012e`.
- This handoff file is being committed first.
- No app source changes or APK artifacts have been made yet.
- Local build is blocked by missing Android SDK configuration; use the repository's GitHub Actions once branch workflow triggers are enabled.

## 11. Next actions

- [x] Verify repository appears in GitHub App installation scope with push access.
- [x] Create isolated working branch from verified base commit.
- [x] Add this T0 continuity document.
- [ ] Inspect release tags/history to choose versionCode.
- [ ] Inspect `test.key` type and references without displaying contents; rotate and purge history if it is private signing material.
- [ ] Audit FileProvider authority call sites and all 10 paths in `my_changes.txt`.
- [ ] Record baseline CI build status.
- [ ] Create a complete feature parity matrix and UI component inventory.
- [ ] Implement requested app label, applicationId, versionName/versionCode and pastel `E` adaptive icon.
- [ ] Modernize main home UI in small commits while keeping routing and business logic intact.
- [ ] Run build, UI smoke tests, login/search/reader/download regressions, and network behavior checks.
- [ ] Produce and attach an APK only after a successful build and artifact/package verification.

## 12. Handoff rule

At each meaningful session end, update this document with branch/head, changed paths, rationale, actual tests/build results, blockers and the next smallest action. A new session must read this file and verify the live branch HEAD before continuing.
