import { mkdirSync, copyFileSync } from "node:fs";
const files = ["index.html","live-maps-lab.html","cloud.js","smart-memory.js","nicha-avatar.js","smart-youtube.js","mile-banner.css","service-icons.webp","vios-wall-wordmark.webp","manifest.webmanifest","icon-192.png","icon-512.png","vioscare-chat-banner.jpg","vioscare-home-banner.webp","vioscare-logo-mask.png","sw.js","youtube-diagnostic.html","nicha-gps-lab.html"];
mkdirSync("cloudflare-public",{recursive:true});
for(const file of files) copyFileSync(file,"cloudflare-public/"+file);
