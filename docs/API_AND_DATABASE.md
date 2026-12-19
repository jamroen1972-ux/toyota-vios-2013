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
