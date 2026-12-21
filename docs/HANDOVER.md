# ViosCare handover
Production candidate toyota-vios-2013, source R6.3.176 (GitHub main; production deployment not independently verified); vioscare-ai-test is separate R6.3.16-Test. index.html main UI and logic: loadDb/save, renderRecords/renderTasks/renderRenewals/renderFuelLogs, collectVehicleAlerts, ask/tts/startListen, reconnectLive, openGoogleMap. cloud.js backup/sync; smart-memory.js memory; smart-youtube.js music; nicha-avatar.js persona; sw.js cache version. wrangler.toml exists; inspect deployment configuration before deploy. Preserve vehicle data, tax/insurance/inspection/LPG alerts, fuel and repair records. Requirements: external Google Maps, short Nicha speech, mini player, Android head unit and phone. Supabase references remain; verify actual backend before changing. Test microphone, reconnect, navigation/PiP, audio mix, music, backup/restore, alerts. See FEATURE_MAP and API_AND_DATABASE.

R6.3.160: landscape YouTube sizing adjusted; verify deployed assets and head-unit layout before declaring success.


## Current checkpoint — 2026-12-20
- Repository: jamroen1972-ux/toyota-vios-2013, branch main.
- Production URL: https://vioscare.jamroen1972.workers.dev/
- Current application R6.3.175, commit 262f56ae18947dc1d2fe2871ee35804776a5bbeb. Deployment and device test pending verification.
- Owner prefers narrowly scoped changes, approval before experiments, Thai concise communication, and updating this handover after each change.
- Do not assume access to prior ChatGPT conversations. Read this file, FEATURE_MAP, API_AND_DATABASE, current code and Git history first. Verify actual deployed version before testing.

## Maps history and unresolved issue
- Typed chat opens native Google Maps directly according to owner after uninstalling a browser-installed Maps web app. AI Live still opens an intermediate browser/Maps Go page; returning from native Maps PiP may require closing that page. Destination can be correct. Root cause not established.
- R161 activation guard regressed opening; R162 restored window.open; R163 transcript fallback; R164 Android intent produced external-app confirmation; R165 native UA/keyboard experiment; R166–168 intermediate iterations (inspect Git history for exact diffs); R169 destination/duplicate handling; R170 faster confirmation; R171 centralized dispatch; R172 removed native UA/intent branch; R173 restored old Live tool handlers and removed transcript fallback. Browser tests Chrome, Firefox, Opera did not resolve Live issue. Do not repeat these approaches without new diagnostic evidence.
- R173 baseline commit 01ce0a722d648f52d3aacd00d8d8ef5b5fd28eaa. R174 transcript-to-chat experiment commit 69266433d0e67373d6de7bdeff73ab41edbb41e6 failed owner test; rollback 7d243b8318e67dfb3653b900b5d48d370c73393e restored identical R173 index.html blob 62db449e6a988d35edc89971be34f58c665f98c6.
- R175 changes only Live instructions/tool descriptions: explicit clear destination -> call navigation immediately without asking yes; ask only for ambiguous destination; retain short safe-driving reminders and weather warnings only when actual weather data available. Do not claim native app opened unless verified. Existing map dispatch unchanged.
- Current shared navigation: window.viosNavCommand, openGoogleMap, window.viosNavAwait; HTTPS Google Maps directions via window.open(url,'_blank'). Async Live events may differ from trusted user clicks, but this is a hypothesis, not confirmed cause. Owner requested stopping Maps experiments for now.

## Android experiments (separate from main)
- experimental/vios-k-gecko: working phone GPS-fixed Gecko 1.0.0 commit a1418c42019c70cfa2eaf4d2aa0292dfd4ff2830; run 50465573869 artifact 17301770649. Branch head is later experiment, not the known working commit.
- Gecko 1.0.1 split ABI, 1.0.2 legacy packaging, and separate Firefox launcher failed installation on head unit K4811/K48 (reported Android 12, API29). Owner deleted artifacts of runs 50473866738, 50478016270, 50479197034; branches/history retained. Do not delete working APK or branches.
- experimental/vios-k-gecko-native-maps: 1.0.1 native intent interception worked for Live on phone per owner, but typed chat/keyboard issues. 1.0.2 install failed on phone; signing mismatch suspected but unverified. Permanent signing not confirmed implemented. Never commit keystore or secrets; changing signing key may require uninstall and risk local data.
- Firefox voice quality was better than Chrome on tested devices, but head-unit microphone reliability and home shortcut/install issues remain. Keep original web/PWA as primary. No APK changes in R175.

## Next account handoff
Connect GitHub with authorized access to this repository; inspect main and this checkpoint. Preserve existing cloud data and credentials, do not reset databases, change deployment configuration or expose secrets. Cloudflare/GitHub/Supabase/Google credentials are managed separately; new ChatGPT account needs its own authorized connections. GitHub history and this file are durable independent of ChatGPT account, provided owner retains repository access. Verify live version and test parked: typed and Live navigation, no redundant confirmation, reminders, PiP return, microphone, YouTube, vehicle records and backup. Record actual outcomes and update this file on every subsequent change. No further Maps architecture experiments without owner approval and new evidence.

## Live Maps Lab 1
Owner approved isolated final diagnostic after uninstalling TeraBox did not resolve issue. New standalone `live-maps-lab.html` commit 8a741ea6b8c8a738f17cb7c000e6e9a7966883a7; no changes to main application index.html. Independent Gemini Live client uses existing same-origin login token read-only and existing token endpoint; no vehicle data access. Compare manual vs Live tool dispatch with same-tab HTTPS (default) and new-tab HTTPS; logs activation and visibility, not proof of native launch. Same-tab may unload Live. No device test or deployment verified. Wrangler assets directory cloudflare-public is generated; ensure build copies lab HTML into that directory before deploying. Do not merge lab logic into main app without evidence and approval.

## Latest checkpoint R6.3.176 — 2026-12-20
Lab deployment fixed by adding live-maps-lab.html to cloudflare-build.mjs (bc3ceb8fb69c693ad71be35264b44f54ec477e09). Owner screenshots 07:26 show native navigation PiP over Lab and Live ready, mode=self, activation=false; earlier 07:25 log showed two destinations in one batch. Owner reports opening successful. R176 commit 97883c9d80e2974dfd1018dc749ec2ddadc86b2d routes Live map tools through dispatchLiveMap -> viosNavCommand(cmd,'live') -> openGoogleMap -> location.assign(url); typed chat retains window.open. Per-turn guard suppresses repeated automatic open/navigate/expand; reset at turnComplete. Existing legacy select handler retained; no broad legacy cleanup. No change to audio, memory, confirmation instructions, or APK. Same-tab navigation can unload page if browser does not hand off to Maps; existing pagehide stops Live. Production deployment and device test pending. Rollback index.html to R175 commit 262f56ae18947dc1d2fe2871ee35804776a5bbeb if needed; keep lab and documentation.

## R6.3.177 — PWA cache diagnostic
Owner confirmed R176 Live opens native Maps directly when launched through ChatGPT link and returns with PiP; installed icon still shows intermediate Maps Go page. Manifest standalone unchanged. SW only handles same-origin GET, not external Maps. Updated SW cache version R160 to R177 (8993ce7d78a550b1878c8ef6f7f40450031260b8), app version only (5c1f9a9f45a7f3c0e817fd4ab87512d20b52ccc6). Existing activation removes old shell caches only, no user data reset. Cache mismatch not proven causal. Deployment and installed PWA retest pending.

## Successful owner test — 2026-12-20 07:42 local
After recommendation to uninstall/reinstall the installed PWA from the original production URL, owner reported success and supplied screenshots showing native Google Maps active navigation (46 km, 36 min) and PiP over ViosCare with Live ready. Exact reinstall steps and displayed version were not independently verified. Keep R6.3.177 as current candidate stable checkpoint; no further Maps changes requested. Evidence supports installed-PWA state/context as a possible contributor, not a proven root cause. Retest head unit separately. Preserve Lab and prior rollback history.


## 2026-12-20 — Live Maps Lab 2
User reported intermittent Maps web/upgrade prompts again, including standalone Lab and direct ChatGPT Maps links. Toggling supported links and restarting temporarily helped; root cause remains unconfirmed. Approved Lab-only experiment commit 4fff9409c92efc6ed8553fa52edb4cb6597f7e3b: retains HTTPS self/blank, adds explicit Android Maps intent and google.navigation URI, remembers mode in sessionStorage. Manual and Live dispatch share selected method. Browser may block external protocols without user activation. No changes to main R6.3.177. Cloudflare deployment and device results not yet verified. Test each method while parked, stop navigation between attempts; record prompts and whether direct navigation succeeds.


## Native Maps 1.0.3 experiment
Lab 2 tests: HTTPS intermittent upgrade; explicit intent and navigation URI prompt on repeated voice launch, even after selecting Maps as default over HERE WeGo. Approved native experiment on experimental/vios-k-gecko-native-maps, final commit af6b056be09ef00f37cf034859f5df48f2b2279f. Intercepts exact trusted-origin HTTPS www.google.com/maps/dir/ api=1 dir_action=navigate, converts destination to package-specific Android ACTION_VIEW google.navigation. Existing intent handler retained. Separate applicationId com.vioscare.gecko.mapslab avoids old debug signature update conflict; separate local storage requires login, cloud restoration must be tested. Main R6.3.177 unchanged. Debug signing remains ephemeral; permanent signing not configured. Build/device compatibility and actual navigation interception not yet verified. Gecko engine old; update before production.


## Native Maps Live resume experiment
User confirmed installed Native Maps 1.0.3 opens Google Maps directly to destinations and returns with PiP, but Live closes code 1000. Approved fix. Main index commit 4ee2170a72f8dbf78698fd3c247db7a2f8589032 gates new behavior on Native UA 1.0.3/1.0.4: mark recent Live Maps dispatch, queue reconnect on eligible socket close/error within five minutes, wait for visible/focus, reuse existing reconnect greeting suppression, cancel pending on manual button/stop. PWA version unchanged; shared index changed, no new APK required for initial test. Actual socket close cause, page unload behavior, deployment and device tests remain unverified. Separate head-unit microphone issue not addressed.


## Native Background 1.0.4
Approved opt-in background experiment, branch experimental/vios-k-gecko-native-maps final commit b6f1fb5d054dea37b66482f2c755cbf9e3e20827. Separate package com.vioscare.gecko.backgroundlab, UA 1.0.4, BG overlay button with consent dialog, foreground service microphone/mediaPlayback type, notification stop closes activity, task removal stops service, Activity attempts session.setActive(true) on stop when enabled. Existing Maps handler unchanged. No new main web changes. Foreground service does not guarantee GeckoView background capture or YouTube playback; no audio focus changes yet. Debug signing remains temporary; new package requires login. Build and runtime not verified. Test parked with BG enabled, Live and YouTube separately then together, switch to Maps and back, test stop controls. Head unit compatibility unresolved.

Native 1.0.4 follow-up commit 9dada11fac8ad65e04ef3ded29589fd885aba99f adds Gecko NavigationDelegate.onNewSession for HTTPS links with host and no userinfo, dispatches Android ACTION_VIEW and returns null to preserve main session. Main web service/travel tiles use target=_blank and window.open; previous Native lacked new-session handler. This is a candidate fix, not device verified; blank print popups and non-HTTPS schemes are not covered. Use build for this commit rather than earlier 1.0.4 build.

## R6.3.178 and Native 1.0.4 combined fixes
Main index 9664a747fc584df0984f5362888f3c07927d419b routes explicit alert questions in localAiFallback to collectVehicleAlerts, returning count and status, no DB writes. SW e42c34f74ad18d953dd8f1f1892a8565af0e0646. Native AI intent allowlist commit e887e5dc272b0b128530ad2d9b73a601343cb313 for four exact package/host pairs with HTTPS fallback; build 50594878464 failed Java Toast context; fixed in 2ea8492bd3e96d8a77914f70c8e71134904521dd. Build, deploy and device behavior not yet verified. General chat memory not proven fixed; alert-specific fix only.

## Native 1.0.5 / R6.3.179
User rejected BG after white screen and no continuity. Native final commit e22659f4efe85d8bb503900acff09d645613fbc1 removes BG UI, manifest service and permission, forced active lifecycle; unused service source remains unregistered. Same backgroundlab package as 1.0.4, debug signing still ephemeral, no permanent signing or native update notifier configured. Build run 50598403025. Main a897ee98567c73b58774c8f6419b6db59d9265fc extends native reconnect UA to 1.0.5 and strengthens Live destination instructions; real place verification, chat/live shared memory audit, and runtime/deploy tests still pending. Web functions update via existing hosted app architecture.

## Native 1.0.5
User rejected BG due to white screen and no continuous playback. Removed BG overlay, service manifest registration and forced lifecycle activation; kept Maps and AI launch handlers. Package unchanged from 1.0.4, temporary debug signing remains; permanent signing not configured. Final icon commit eb8ebc0df587b2a343d3a748d2adc4258be0adf2 uses existing icon-192.png copied by workflow into mipmap-xxxhdpi and manifest label ViosCare. Main R6.3.179 a897ee98567c73b58774c8f6419b6db59d9265fc strengthens Live destination instructions and extends resume UA gate; actual place validation, shared memory audit and deployment not verified. No silent APK update implemented. Build/runtime pending.

## R6.3.180 AI settings
Replaced native select interaction inside AI settings dialog with in-page choice buttons, preserving original select values and dispatching input/change events. Refresh labels on open and after settings clicks. Native Gecko shell lacks PromptDelegate. Existing preview/save/reset/switch handlers unchanged; device testing and Cloudflare deployment verification pending. No APK change.

## Pending ViosCare Native 1.0.6 — user acceptance backlog, 2026-12-20
User requests collecting all issues before one APK download (slow connection). Do not build or change application code until user approves implementation. Current Native 1.0.5 / web R6.3.180 (web version visible in user screenshot).
- [ ] Stable APK signing with same package; document one-time migration from debug signature, secure key storage, verify upgrade without uninstall on subsequent releases. APK update notification and web version/cache checks; protect local and synced data.
- [ ] Native Android dialer ACTION_DIAL with validated phone number and user confirmation, all phone links/cards/emergency buttons, no automatic calls.
- [ ] Android image/file picker for Nicha profile, receipts, attachments, backup import. Audit Gecko prompt handling for choice, date/time, confirmation and other dialogs across all pages. Verify ordinary buttons, switches, preview/save/reset and existing R6.3.180 in-page choice workaround.
- [ ] Backup JSON export/import and restore validation; report category/date range, receipt attachments, optional identifiers, print and PDF save; ChatGPT export date/topics/output format/additional request and actual file download. Destructive reset confirmation and backup protection.
- [ ] Central download/save/share flow for JSON/PDF and AI export. User reports UI says download requested but no file found. Support blob-generated files, actual Android storage or user-selected destination, success only after confirmed write; popup filename/location with Open, Share (Android chooser), Open folder where supported, Close; explicit failure. Verify file exists, readable and shareable.
- [ ] YouTube explicit play/pause/stop/close (not toggle), state-aware commands in Chat and Live; after Maps/app switch player remains visible but playback stops; generic play request must resume existing track, never close or select new song unless explicitly requested. Preserve track/position where supported; investigate background playback without reintroducing BG overlay or white-screen regression.
- [ ] Actual destination verification, no substitution when not found; Chat/Live shared memory and vehicle alert data audit; previous prompt-only change not sufficient.
- [ ] Preserve branded icon/name, no BG button, clear Gecko audio, existing Nicha persona and one-minute proactive conversation (user reports still working), Maps launch/PiP, cloud and vehicle data. Audit every screen and test on phone, head unit where installable, and browser regression. Head unit APK installation remains unresolved.
- [ ] Verify build, deployment and runtime separately; report outstanding limitations, update handover before sending final APK link. Do not claim test pass without evidence.

### Additional 1.0.6 user test — parts/shop directory
User reports tapping telephone numbers in the automatically generated parts and repair shop directory does not open dialer. Shopee shop links and Google Maps navigation buttons open successfully (interpreted from user report; confirm if needed). Include directory phone links in centralized ACTION_DIAL acceptance tests; preserve working external shop and navigation links. No app code or APK changes authorized yet.

### Additional 1.0.6 user test — global date and category controls
User confirms date/category controls fail across screenshots, not only reports. Explicit acceptance coverage: vehicle first registration, tax renewal/expiry, compulsory insurance expiry, inspection dates, LPG tank manufacture/install/replacement/test dates and next inspection, repair/fuel entry dates, report and AI export date ranges, all category/output selects. Audit all date/select controls centrally, including dynamic forms; preserve existing stored dates, validation, optional empty values, input/change events and alert calculations. Verify actual selection, save and reload on Android. Screenshots are evidence of affected screens, not proof every individual control failed. No application changes or APK build yet.

### Full-app audit scope — latest user instruction
User reports date controls also fail on Edit Repair (repair date and next due date; category and position selectors shown). User explicitly requests auditing every app category rather than repeated individual reports. Inventory all static and dynamically generated forms and controls, including create/edit/list/settings flows, native prompts, date/select/file/telephone/download/print/share/confirmation, ordinary save and navigation. Create per-screen acceptance matrix and verify stored values, reload, sync and regression of working features. User is collecting issues; no app code changes or APK build until implementation approval. Do not require user to repeat identical control tests across screens before audit.

### Additional 1.0.6 test — repair history and bottom navigation ghost
User reports similar button/category failures in repair history and a nonfunctional ghost/trace of navigation controls at the bottom of the app. Audit repair history filters, details/edit/delete (use test data for destructive tests), expense page footer, native immersive/system bars, web navigation visibility, safe-area/insets, viewport and overlapping touch targets. Determine actual cause before changing; preserve real navigation and existing data. No application changes or APK build yet.

### 1.0.6 implementation started (user approved)
Partial implementation only: native branch commit 6df87f9f5d01a531d33dfc42ed2dc6c6bc9b5137 intercepts trusted tel: navigation via ACTION_DIAL and prepares UA 1.0.6 (Gradle version still 1.0.5; intermediate builds NOT for delivery). Main smart-youtube.js 5c7ca7d95102161ebcf8bc653211effc0e6e60ca separates close/pause, resumes existing player for empty play query, recognizes explicit resume; index d673fbf44c7b81ca7f8f16b8f5e3fbd503055b54 exposes close in Live tool enum, web R6.3.181. Runtime, Live prompt semantics, tel target blank, deployment and builds not verified. All remaining acceptance backlog remains open: native prompts/file picker/download/share/print, stable signing/update, full screen audit, memory/place validation. Do not distribute intermediate APK.

### Signing preparation checkpoint
Native Gradle commit d225c6c102d7ebb5020766726654eea7c36ab1c2 sets versionCode 7/name 1.0.6, retains applicationId, and configures release signing via VIOS_KEYSTORE_PATH, VIOS_KEYSTORE_PASSWORD, VIOS_KEY_ALIAS, VIOS_KEY_PASSWORD environment variables. No permanent key provisioned; connected GitHub tools lack secret management. Workflow still builds debug and is NOT a release/update artifact. Configure protected GitHub secrets and release workflow with fail-closed signing and certificate verification before delivery. Remaining full-app acceptance backlog is open. No device verification.

### R6.3.182 global form fallback checkpoint
Main commits 5095b354d86f79d832c5c8cd5a9b51a4737b6124 and 72feeb18c75236ba7d4e157b2d9e47b5cc798e6c add native-UA-only in-page select and date fallback for dynamic forms; dates currently use validated ISO Gregorian text, not full calendar. SW dd967d8c15c43f5b9d9fce16683c5bdc1a5aec1c. Static inventory 29 date markup matches, 22 select tags, 4 file inputs, not exhaustive runtime inventory. Runtime validation, accessibility, label behavior and dynamic refresh need testing. File picker/download/share/print, permanent signing, updater, bottom navigation and remaining acceptance backlog still open. Do not distribute intermediate APK.

### Release workflow checkpoint
Native branch b6a75b1918e445bf6dfe05d88c5f3dce7ba02437 changes workflow to assembleRelease, requires VIOS_KEYSTORE_BASE64 and password/alias secrets, verifies APK with apksigner before upload. No secrets provisioned or verified; build expected to fail if missing. No release artifact authorized until remaining acceptance backlog is complete. User must provision a permanent keystore securely; do not commit key material. Existing 1.0.5 remains installed.

### Staged completion plan (user requested)
Resume existing code, no restart or repeated approvals. Stage 1: verify/fix global form fallback, proper calendar, dynamic selects and repair history controls. Stage 2: native file picker and tel links. Stage 3: actual download persistence, JSON/PDF/AI export, share/open confirmation. Stage 4: navigation ghost/insets, YouTube and Live regressions, shared alerts/memory and destination verification. Stage 5: permanent signing secret provisioning, updater, version/cache checks, build and device acceptance. No intermediate APK delivery; preserve existing data and package. Mark each stage complete only with evidence; distinguish code changes, build and runtime tests. All prior acceptance items remain in scope.

### Stage 1 calendar correction
Commit 63528172073929b5f84a28c507609fc32d3ab261 fixes R182 fallback incorrectly inserted into print HTML template, relocates to actual document end, adds Thai month/Buddhist year calendar with ISO Gregorian storage and min/max checks, dynamic select refresh and detached control cleanup. Not runtime tested; repair history and all form acceptance still open. No APK delivery.

### Incremental APK releases approved
1.0.6 debug build #36 run 50608647364 succeeded (user screenshot), runtime untested. User approved temporary signing and incremental builds, preserve previous artifact. 1.0.7 adds central Gecko FilePrompt ACTION_OPEN_DOCUMENT, MIME/multiple selection and activity result handling (81a09797b375b0e1d6b2482d62ba17bdc243b352), version/workflow 64093d0bff2795c63ccf2cd748042e0b103f1b4d. Build/runtime pending. Downloads/share, memory, navigation, update and permanent signing remain open. Backup local data before uninstall; do not assume cloud covers all memory.

### 1.0.8 download checkpoint
1.0.7 #39 succeeded per user screenshot. Native 1.0.8 commit 382047bc2fc56fa3a9b2bb026911357706c3f456 adds ContentDelegate external response, ACTION_CREATE_DOCUMENT, stream copy, open/share dialog after successful write. Build head d9f4ffcb3e21a5e28adcfaa83d85250f2fa5fc53. Blob callback, PDF generation/print, cancellation/partial files, actual device tests remain unverified. No memory schema changes. Temporary debug signing remains.

### Report fallback R6.3.184
1.0.8 build #42 succeeded per user screenshot. Main f0e52c10282c16ccd04d36ea9973876a7f11e000 preserves PWA popup print and routes native report to HTML download using existing report filters. This is HTML, not PDF; native PDF/printing and blob download runtime remain unverified. No new APK needed for this web-only change. No memory changes.

### R6.3.185 media checkpoint
YouTube 19c641488035d61ea77aab4b348ddcd5d5bb8319 verifies pause/resume state, removes explicit native-only hidden pause, preserves PWA pause and BFCache player. Main expands existing Maps Live reconnect UA from 3/4/5 to 3-9 and refreshes script query. Runtime, OS background restrictions, memory parity and destination verification remain untested. No memory schema changes.

### R6.3.186 date-only fix
User confirmed 1.0.8 profile photo, download, memory, YouTube play/pause, place search and Maps work. All date controls failed. Root cause: global fallback tested el.size>1 on HTMLInputElement (default size 20), skipping dates; restrict size/multiple guard to SELECT. Commit 2a303e7361554dc38a17b2dfb59b5390a2bb543b covers 29 static date inputs plus dynamic controls, Thai Buddhist display, disabled attribute refresh. No changes to memory or other subsystems. Deployment/device test pending.

### R6.3.187 audio coexistence
User confirmed date controls work; calendar aesthetics deferred. YouTube leaked into Live mic and caused false commands, no ducking and stutter. Central duck factor 0.15 during Live listening, 0.05 during AI playback, 1 on stop, preserves requested volume; applied only when factor changes. Conservative continuous Live attenuation rather than unreliable speech detection over music. Existing echo cancellation and mic gating retained. No memory changes. Runtime and stutter/false-trigger resolution unverified.

### R6.3.188 Live transcript guard
Commit 53ef3b7c1fe07992905380d1a3366055da323e86 adds conservative Thai transcript guard for music/maps/place search/AI app actions, retaining transcript across tool calls until turn complete. Missing or foreign-only letter transcripts blocked; mixed Thai or misrecognized Thai may still pass; valid English-only commands or early tool calls may be blocked. Prompt asks repeat rather than guess. Fallback TTS only when zero primary audio seconds, checks active session and playback before speaking. Ducking and memory unchanged. Deployment/runtime unverified; user prefers gradual adjustments.

### R6.3.189 audio isolation trial
User confirms Thai transcription accurate without music, poor with music; repeat request works. Reduce Live listening music to 5% of user volume, mute during AI response, restore on stop; effective zero uses player mute. No memory or microphone changes. This is a conservative attenuation trial, not verified echo cancellation; runtime/deployment pending.

### R6.3.190 volume correction
User reported 5% continuous Live attenuation made music inaudible even at requested 100%. Restore factor 1 while listening, factor .05 during assistant response and queued playback. User speech onset detection and acoustic echo isolation remain unresolved; no claim of ducking during user speech. Memory unchanged. Runtime/deployment pending.

### R6.3.191 speech-onset ducking trial
Adaptive microphone RMS threshold (two consecutive buffers), 2s hold, 5% duck during detected activity and AI playback, normal user volume otherwise. This is an energy heuristic, not speech/music separation; music may falsely trigger or quiet speech may be missed. Existing mic echo cancellation and memory unchanged. Deployment and device testing pending.

### R6.3.192 rollback of RMS onset trial
User reported repeated music volume oscillation and bottom-screen stutter in 191. Removed RMS onset heuristic, restored response-only ducking from 190. Screen stutter cause not verified; user speech ducking remains unresolved. No memory changes. Deployment/device testing pending.

### R6.3.193 approved manual music volume
User approved normal music during listening, 50% of selected base volume during Nicha speech, 500ms stepped restoration, no mic-trigger ducking. Existing base volume commands retained; failure message distinguishes base from actual output. No memory changes. Mic/music isolation remains separate unresolved issue; deployment/device test pending.


## R6.3.194 audio capture comparison
User confirmed Drama Chat V13 can converse with music. Compared drama-chat-v13 src/app.js capture with ViosCare R6.3.193. Commit 20a547f80f651560aa5092d4132e44861ffededb changes buffer 4096→2048, averages input samples for PCM16k, skips capture frames when WebSocket backlog exceeds 262144 bytes. Preserves existing mic constraints, assistant speaking mute, 50% ducking, memory and data. No APK changes. Runtime/deploy not verified; music interference and command routing remain open. Test same device/song with Live on/off and Thai speech; do not claim echo separation solved.


## R6.3.195 startup visual jitter
User reports lower chat area flickers only while starting Live/GPS, then stable. Native picker observer previously rescanned on unrelated DOM mutations and wrote button disabled/hidden even when unchanged. Commit 97226aaf96a563c63f2ec787064271d667d88c96 makes writes idempotent and filters mutations to select/date controls and option changes. No changes to audio R6.3.194, GPS, memory, chat styling or APK. Hypothesis only; deploy and device runtime unverified. Test Live startup with YouTube open and date/select controls regression.


## R6.3.196 native startup viewport
User reports two brief white flashes on first Live startup even without YouTube, during GPS status. Commit 5066731ef1838d5ea2553586c0892212864b9999 temporarily fixes body height to measured pre-start height on native fixed chat, releases on setup complete or stop, avoids identical status text writes. No audio/GPS/memory changes. Hypothesis not confirmed; test first cold start, cancellation, error and keyboard. Deploy/runtime unverified.


## Native APK 1.0.9 startup flash experiment
Branch experimental/vios-k-gecko-native-maps. MainActivity commit 20a5c4cdc7e380ea8c9e1ff6c0560998cc7571df: dark window background, avoid redundant immersive flags, grant already-held Android permissions without requesting again, UA 1.0.9. Gradle versionCode10 commit d9fd4599011e7ecc04023ccbdcb1dd89e59f0918; artifact label commit a2d35e21f1f05cc96685f6878eeae7a794f9a15f. Same package and Gecko engine; debug signing remains temporary, may require uninstall/reinstall after backup. Build and device QA not yet confirmed. Test cold Live startup, mic/GPS, keyboard, maps and download. Root cause unconfirmed; web R6.3.196 unchanged.


## Latest user acceptance — 2026-12-20
User reports R6.3.194 improved conversation while music plays; pausing music during unclear conversation and resuming by command is acceptable. Preserve 50% assistant-speaking duck and no automatic user-speech duck. After native 1.0.9 experiment, user reports GPS-related visual flicker gone (installed APK version not explicitly confirmed). User also reports configured automatic Live reconnection works upon return; this is not evidence of continuous background microphone capture. Preserve reconnect behavior. Do not reopen these fixes without a regression or explicit request. Verify actual deployed web/APK versions before changes. Native signing remains temporary. Next account must read this handover, inspect actual branch heads and update this file after each change.


## R6.3.197 shared native calendar polish
Commit 7d081109352cbe0e899b8c7feec6db65d6149d1b updates shared native date picker: centered month/year and weekdays, flat buttons, today and selected indicators, Today shortcut, balanced footer. Preserves Gregorian ISO storage, Buddhist year display, min/max and required clear behavior, existing input/change dispatch. Select picker unchanged. No APK/audio/GPS/memory changes. Deployment and device QA pending; test month/year navigation, today, min/max, clear, cancel, save and reopen across forms.


## R6.3.198 shared native time picker
User confirmed R6.3.197 calendar appearance on device; fuel time field still showed native --:--. Approved shared 24-hour picker. Commit 6dd38e5f84bd5ee1f13f20fe30997d9fad4d4730 extends native-only picker to input[type=time], preserves HH:mm storage and input/change events, existing value or current local time on open, hour/minute wrap, current time, cancel, confirm and optional clear; validates via detached input. No native APK rebuild or audio/GPS/YouTube/memory changes. Cache bumped. Deployment and device QA pending; test save/reopen, cancel, clear, midnight and landscape.


### R6.3.198 user acceptance — 2026-12-20
User screenshot confirms the new 24-hour time picker is displayed on the actual device; after being asked to test adjustment, confirmation, saving and reopening, user reported normal operation. Treat this as user acceptance, not independent automated QA. Preserve the shared calendar and time picker unless a regression or explicit request occurs. Exact installed APK version and Cloudflare deployment logs were not independently verified.


## Native 1.0.10 navigation ghost experiment
User approved removing noninteractive bottom Android navigation symbols. Root cause not confirmed. Experimental native branch commit 37b3ebc270c787f40a1f5391131a43b6a4d40c6c uses WindowInsetsController on API30+, legacy immersive flags below, reapplies on resume and focus; UA compatibility deliberately remains 1.0.9 (8b443757b155321db8f373d10eb8357abe8197ef) because R6.3.198 reconnect regex excludes 1.0.10. Gradle versionCode11/name1.0.10 and debug artifact label head 95d98fd0197a36f2349f779b04b458e817cede1f. Web unchanged. Build and device QA pending; verify bottom symbols, swipe recovery, back/home, keyboard, Maps return and Live reconnect. Temporary debug signing; back up before installation and do not uninstall if signature mismatch without migration plan.


### Native 1.0.10 follow-up — 2026-12-20
User confirms installing APK 1.0.10. PWA shows functional Android navigation buttons; APK hides them and buttons are nonfunctional, but user sees faint residual symbols on physical display. Submitted APK screenshots do not visibly show the residual symbols. Physical display image retention is a hypothesis, not confirmed. User agreed to retain APK 1.0.10 and web R6.3.198 and stop further code changes pending observation. Do not reopen or rebuild for this issue without new evidence or user request.


## R6.3.199 alert rotation
User reports Live incorrectly says no alerts until prompted for tax, while dashboard has four. Approved frequency and rotation. Main 31e436a7820498ab33a48eb3c8377e85134df87a adds live get_vehicle_alerts tool using collectVehicleAlerts, initial activeAlerts snapshot, explicit query independent of automatic quota, consent checks, natural (1–3/item/day by urgency), fixed (1–10/item/day), once default preserving existing preference. Lowest daily count first then urgency, 2 min global and 1 hour repeat spacing, legacy daily ledger migration, profile save. No APK changes. Deploy/runtime not verified; test all four alerts on explicit Live request, rotation, consent, persistence and text mode. Sound awareness is separate next stage, not implemented. Exact historical change date not investigated.


## R6.3.200 Live acoustic awareness
User confirmed R6.3.199 direct alert count correct; approved next stage. Commit 36c4b3d9a8afbe3e62aa1a95d42fbf2a39f8d608 adds opt-in careEnabled, five event toggles and sensitivity, persisted in personality profile, reset defaults off, Live setup instructions only. Existing PCM, VAD, playback, reminders and APK unchanged. No separate recording or classifier. Reopen Live after saving. Model-dependent recognition and approximate cooldown are prompt guidance, not guaranteed or enforced. Existing audio suppression while assistant speaks remains. JS syntax checked; deployment and device tests pending. Test real cough/sneeze/laugh/sigh/pain sounds, music false positives, disabled mode and alert regression.


## R6.3.201 audio stability
User reports frequent browser fallback, foreign transcription and short startup crackles; approved audio stability first. Commit a50100b2a26c3f0741f1d452ee4f36416debabfb adds optional startup ring (default off), optional browser fallback (default on), reconnect after two consecutive completed text-only turns, 60ms scheduling lead after playback underrun, error classification and socket close diagnostics. No mic/VAD changes, no acoustic classifier, no APK changes. Foreign transcription handling remains pending; actual quota and crackle root cause unconfirmed. JS syntax checked; deploy and device QA pending. Test startup, normal audio, fallback toggle, reconnect, alerts, Maps and YouTube. Rollback reference R6.3.200.
