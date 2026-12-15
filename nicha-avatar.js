(()=>{
const heading=document.querySelector('#ai .vios-chat-heading'),dialog=document.getElementById('aiSettingsDialog');if(!heading||!dialog)return;
const titleNode=[...heading.childNodes].find(n=>n.nodeType===3&&n.textContent.includes('ผู้ช่วย AI ViosCare'));
const signature=document.createElement('span'),suffix=document.createElement('span'),titleWrap=document.createElement('span');signature.className='nicha-signature';suffix.textContent=' ViosCare Assistant';titleWrap.className='nicha-title-wrap';titleWrap.append(signature,suffix);if(titleNode)titleNode.replaceWith(titleWrap);
function syncTitle(){const name=document.getElementById('assistantName')?.value.trim();const enabled=document.getElementById('assistantOn')?.checked;signature.textContent=enabled&&name?name:'นิชา';}
syncTitle();dialog.addEventListener('input',syncTitle);dialog.addEventListener('change',syncTitle);dialog.addEventListener('close',syncTitle);setInterval(syncTitle,1000);
const style=document.createElement('style');style.textContent=`
@import url('https://fonts.googleapis.com/css2?family=Dancing+Script:wght@600&family=Srisakdi:wght@700&display=swap');
.nicha-title-wrap{min-width:0;line-height:1.35;overflow-wrap:anywhere}.nicha-title-wrap{font-family:'Dancing Script','Srisakdi',cursive;font-size:1.32em;font-weight:700;letter-spacing:0}.nicha-signature{font:inherit}

body.fixed-ai-chat{background:#101114;color:#eee}
body.fixed-ai-chat #ai .vios-chat-shell{background:linear-gradient(145deg,#303238,#111216 65%);color:#eee;border:1px solid #41444b;border-radius:18px}
body.fixed-ai-chat #ai .vios-chat-heading{color:#f3f4f6}
body.fixed-ai-chat #ai .chatgpt-choices{background:linear-gradient(145deg,#3a3c43,#1b1d22);border-color:#51545b;box-shadow:none;color:#eee}
body.fixed-ai-chat #ai .ai-launch-tile{color:#eee}
body.fixed-ai-chat #ai #viosAiMessages{background:#e8edf2;border:1px solid #aebbc7}
body.fixed-ai-chat #ai .vios-ai-bubble.user{background:#b8dcfa!important;color:#17344c!important;border:1px solid #91bde0!important}
body.fixed-ai-chat #ai .vios-ai-bubble.assistant{background:#ffe39a!important;color:#382c18!important;border:1px solid #d9b968!important}
body.fixed-ai-chat #ai #viosAiQuestion{color:#fff}
body.fixed-ai-chat #ai #viosAiQuestion::placeholder{color:#a8adb5}
body.fixed-ai-chat #ai .vios-chat-controls{background:#22252b;color:#ddd}
#nichaAvatar{width:42px;height:42px;flex:0 0 42px;border-radius:50%;object-fit:cover;border:2px solid #8d949e;background:#343840;box-sizing:border-box}
#nichaAvatar.nicha-speaking{animation:nichaPulse .85s ease-in-out infinite alternate}
@keyframes nichaPulse{from{box-shadow:0 0 0 2px #7ce0b34d;transform:scale(1)}to{box-shadow:0 0 0 5px #7ce0b366;transform:scale(1.06)}}
@media(prefers-reduced-motion:reduce){#nichaAvatar.nicha-speaking{animation:none;box-shadow:0 0 0 3px #7ce0b3}}
`;document.head.append(style);
const avatar=document.createElement('img');avatar.id='nichaAvatar';avatar.alt='นิชา';const placeholder='data:image/svg+xml,'+encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><rect width="64" height="64" fill="#343840"/><circle cx="32" cy="24" r="12" fill="#d7dce3"/><path d="M9 60c0-27 46-27 46 0" fill="#d7dce3"/></svg>');avatar.src=placeholder;heading.prepend(avatar);
const section=document.createElement('div');section.innerHTML='<h3>รูปโปรไฟล์นิชา</h3><label>เลือกรูปภาพ <input type="file" accept="image/*" id="nichaPhoto"></label><button type="button" id="nichaReset">คืนรูปเริ่มต้น</button><p id="nichaPhotoStatus" role="status"></p>';dialog.append(section);
const status=document.getElementById('nichaPhotoStatus'),file=document.getElementById('nichaPhoto');
const base='https://krhqrfmwvxtcrugbhywv.supabase.co/rest/v1/vios_ai_profile',key='sb_publishable_jPlgQf74WIUM-M1q6CcvFA_lMlSLgig';
function token(){try{return JSON.parse(localStorage.getItem('vios-care-v1-auth')||'null')?.access_token||''}catch{return ''}}
async function cloud(t,method='GET',body){const c=new AbortController(),timer=setTimeout(()=>c.abort(),6000);try{const r=await fetch(base+(method==='GET'?'?select=settings&limit=1':''),{method,headers:{apikey:key,Authorization:'Bearer '+t,'Content-Type':'application/json',Prefer:'return=minimal,resolution=merge-duplicates'},body:body?JSON.stringify(body):undefined,signal:c.signal});if(!r.ok)throw Error('HTTP '+r.status);return method==='GET'?await r.json():null}finally{clearTimeout(timer)}}
let revision=0;async function load(){const t=token(),v=++revision;avatar.src=placeholder;if(!t)return;try{const rows=await cloud(t);if(v!==revision||t!==token())return;const img=rows[0]?.settings?.avatar;if(typeof img==='string'&&/^data:image\/jpeg;base64,/.test(img))avatar.src=img}catch{status.textContent='โหลดรูปจาก Cloud ไม่สำเร็จ'}}
async function save(img){const t=token();if(!t){status.textContent='กรุณาเข้าสู่ระบบก่อนบันทึกรูป';return}const v=++revision;file.disabled=true;try{const rows=await cloud(t);if(t!==token()||v!==revision)return;await cloud(t,'POST',{settings:{...(rows[0]?.settings||{}),avatar:img},updated_at:new Date().toISOString()});if(t!==token()||v!==revision)return;avatar.src=img||placeholder;status.textContent='บันทึกรูปบน Cloud แล้ว'}catch{status.textContent='บันทึกรูปไม่สำเร็จ กรุณาลองใหม่'}finally{file.disabled=false}}
file.onchange=()=>{const f=file.files[0];if(!f)return;if(f.size>15000000){status.textContent='รูปใหญ่เกิน 15 MB';return}const url=URL.createObjectURL(f),im=new Image();im.onload=()=>{try{const c=document.createElement('canvas');c.width=c.height=256;const n=Math.min(im.width,im.height);c.getContext('2d').drawImage(im,(im.width-n)/2,(im.height-n)/2,n,n,0,0,256,256);save(c.toDataURL('image/jpeg',.82))}finally{URL.revokeObjectURL(url)}};im.onerror=()=>{URL.revokeObjectURL(url);status.textContent='เปิดรูปไม่ได้'};im.src=url;file.value=''};
document.getElementById('nichaReset').onclick=()=>save(null);load();let last=token();setInterval(()=>{const t=token();if(t!==last){last=t;load()}},3000);
let timer;window.viosAvatarSpeaking=(ms=0)=>{clearTimeout(timer);avatar.classList.toggle('nicha-speaking',ms>0);if(ms>0)timer=setTimeout(()=>avatar.classList.remove('nicha-speaking'),ms)};
})();
