import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
const base=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const brand=path.resolve(base,'../assets');
const assetsDir=path.join(base,'assets');
fs.mkdirSync(assetsDir,{recursive:true});
const tokens=JSON.parse(fs.readFileSync(path.join(base,'src/tokens.json'),'utf8'));
const icons={};
for(const file of fs.readdirSync(path.join(brand,'icons')).filter(v=>v.endsWith('.svg'))){icons[file.slice(0,-4)]=fs.readFileSync(path.join(brand,'icons',file),'utf8').replace(/ role="img" aria-label="[^"]*"/g,' aria-hidden="true"');}
const vector=body=>`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" aria-hidden="true"><g fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${body}</g></svg>`;
Object.assign(icons,{chevron:vector('<path d="m14 6-6 6 6 6"/>'),back:vector('<path d="m9 5 7 7-7 7"/>'),down:vector('<path d="m6 9 6 6 6-6"/>'),up:vector('<path d="m6 15 6-6 6 6"/>'),microphone:vector('<rect x="9" y="3" width="6" height="12" rx="3"/><path d="M6 10v2a6 6 0 0 0 12 0v-2M12 18v3m-4 0h8"/>')});
const logos={};
for(const theme of ['light','dark']){const raw=fs.readFileSync(path.join(brand,'logo',`wordmark-on-${theme}.svg`),'utf8');const cropped=raw.replace('viewBox="0 0 1400 360"','viewBox="270 65 860 225"').replace(/<rect[^>]*\/>/,'');logos[theme]='data:image/svg+xml;base64,'+Buffer.from(cropped).toString('base64');fs.writeFileSync(path.join(assetsDir,`wordmark-${theme}.svg`),cropped);}
for(const [from,to] of [['IBMPlexSansArabic-Regular.ttf','regular.ttf'],['IBMPlexSansArabic-SemiBold.ttf','semibold.ttf'],['OFL-IBMPlexSansArabic.txt','OFL.txt']])fs.copyFileSync(path.join(brand,'fonts',from),path.join(assetsDir,to));
const css=fs.readFileSync(path.join(base,'src/styles.css'),'utf8')+'\n'+fs.readFileSync(path.join(base,'src/consent.css'),'utf8');
let script=fs.readFileSync(path.join(base,'src/reference.js'),'utf8');
// Navigation through fixture states belongs to the review controls, not the product UI.
script=script.replaceAll("+button(['عرض مثال النتيجة','View reference result'],'apps','tertiary')",'').replaceAll("+button(['عرض مثال النتيجة','View reference result'],'url-result','tertiary')",'').replaceAll("+button(['عرض مثال النتيجة','View reference result'],'sms-result','tertiary')",'').replaceAll("+button(['عرض مثال النتيجة','View reference result'],'health-result','tertiary')",'').replaceAll("+button(['عرض مثال النتيجة','View reference result'],'network','tertiary')",'');
script=script.replace("+note(['هذا نموذج واجهة؛ لا يطلب إذناً حقيقياً','Design reference only; no real permission request'])",'');
script=script.replace("${button(['عرض مثال القراءة','View decoded example'],'qr-found')}",'');
const controls=`<div class="review-controls" id="review-controls"><div class="review-label"><strong>SecureX · v3 implementation references</strong><br>Shared geometry. Synthetic fixtures. No real scans, clipboard or OS actions.</div><label>Screen<select id="screen"></select></label><label>Language<select id="lang"><option value="ar">العربية</option><option value="en">English</option></select></label><label>Theme<select id="theme"><option value="light">Light</option><option value="dark">Dark</option></select></label><label>Viewport<select id="size"><option value="390,844,1">390 × 844 · 100%</option><option value="320,844,1">320 × 844 · 100%</option><option value="390,844,2">390 × 844 · 200%</option><option value="320,844,2">320 × 844 · 200%</option><option value="844,390,1">844 × 390 · landscape</option></select></label><label><input id="compare" type="checkbox" checked> Compare themes</label></div>`;
const html=`<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX v3 reference</title><style>${css}</style><body>${controls}<div class="stage" id="stage"></div><p class="review-footnote">Scroll each phone to inspect secondary content. Screen, language, theme and viewport selectors preserve the selected reference route. Light/dark layouts use the same components and dimensions. The wordmark stays physically left. Review-only choices are not application state or security evaluation.</p><script>const TOKENS=${JSON.stringify(tokens)};const ASSETS=${JSON.stringify({icons,logos})};\n${script}</script></body></html>`;
fs.writeFileSync(path.join(base,'reference.html'),html);
fs.writeFileSync(path.join(base,'assets.json'),JSON.stringify({icons,logos}));
console.log('Built reference.html from shared sources.');
