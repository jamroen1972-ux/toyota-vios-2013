# API and storage
พบ Supabase endpoint ใน index.html, cloud.js, smart-memory.js, smart-youtube.js, nicha-avatar.js; auth key name vios-care-v1-auth. ตรวจ server functions และ Cloudflare deployment แยกต่างหาก; Gemini credentials และ YouTube integration ต้องตรวจ configuration จริง ไม่บันทึกค่าคีย์. Open-Meteo และ BigDataCloud ใช้ข้อมูลอากาศ/ตำแหน่ง; Google Maps external links. อย่าสรุปว่า migration เสร็จทุกส่วน เพราะยังมี Supabase references.
## Hosts observed (รวมลิงก์ ไม่ใช่ทุก host เป็น API)

- index.html: https://upload.wikimedia.org, https://claude.ai, https://www.google.com, https://gemini.google.com, https://chat.deepseek.com, https://..., https://maps.google.com, https://www.waze.com, https://play.google.com, https://www.windy.com, https://www.roojai.com, https://www.msig-thai.com, https://www.chubb.com, https://krhqrfmwvxtcrugbhywv.supabase.co, https://open-meteo.com, https://geocoding-api.open-meteo.com, https://api.open-meteo.com, https://api.bigdatacloud.net, https://chatgpt.com, https://www.youtube.com

- cloud.js: https://krhqrfmwvxtcrugbhywv.supabase.co

- smart-memory.js: https://krhqrfmwvxtcrugbhywv.supabase.co

- smart-youtube.js: https://music.youtube.com, https://www.youtube.com, https://krhqrfmwvxtcrugbhywv.supabase.co

- nicha-avatar.js: https://fonts.googleapis.com, https://krhqrfmwvxtcrugbhywv.supabase.co

- sw.js: 

- wrangler.toml: 

ห้ามบันทึกค่าคีย์จริงหรือ token. ยังไม่ได้ตรวจ runtime secrets.

## Verified API inventory (root source R6.3.159)
- Supabase project endpoint: index.html and cloud.js, smart-memory.js, smart-youtube.js, nicha-avatar.js. Browser uses publishable key and authenticated access token; do not copy values into docs. Auth /auth/v1/token, logout; REST vios_care_data and vios_ai_profile. Edge functions vioscare-ai (chat), vioscare-live-token (ephemeral Gemini token), vioscare-weather, vioscare-maps-test, vioscare-youtube. Server secrets not accessible from inspected frontend; check Supabase dashboard and function source for exact provider key names.
- Google Gemini API: Live WebSocket generativelanguage.googleapis.com, ephemeral token from vioscare-live-token. Chat backend provider/key configuration not verified. AI Studio https://aistudio.google.com/ .
- Google Maps/Places: vioscare-maps-test backend and external Google Maps links; exact server key not verified. Google Cloud Console https://console.cloud.google.com/ .
- YouTube: smart-youtube.js calls vioscare-youtube and YouTube player; verify server YouTube Data API key separately; Premium is account subscription not API key.
- Open-Meteo forecast/geocoding and BigDataCloud reverse-geocode-client: direct public calls, no key passed in inspected code.
- Browser Web Speech, Geolocation, Web Audio, WebSocket: no app API key, permissions required.
- Cloudflare: wrangler.toml worker vioscare, assets ./cloudflare-public; files at that path returned 404 from GitHub. Deployment may generate assets elsewhere; inspect pipeline. Do not infer current production backend from root source. Cloudflare dashboard https://dash.cloudflare.com/ ; Supabase https://supabase.com/dashboard .
