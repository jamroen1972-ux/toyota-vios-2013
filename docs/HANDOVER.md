# ViosCare handover
Production candidate toyota-vios-2013, source R6.3.175 (GitHub main; production deployment not independently verified); vioscare-ai-test is separate R6.3.16-Test. index.html main UI and logic: loadDb/save, renderRecords/renderTasks/renderRenewals/renderFuelLogs, collectVehicleAlerts, ask/tts/startListen, reconnectLive, openGoogleMap. cloud.js backup/sync; smart-memory.js memory; smart-youtube.js music; nicha-avatar.js persona; sw.js cache version. wrangler.toml exists; inspect deployment configuration before deploy. Preserve vehicle data, tax/insurance/inspection/LPG alerts, fuel and repair records. Requirements: external Google Maps, short Nicha speech, mini player, Android head unit and phone. Supabase references remain; verify actual backend before changing. Test microphone, reconnect, navigation/PiP, audio mix, music, backup/restore, alerts. See FEATURE_MAP and API_AND_DATABASE.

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
