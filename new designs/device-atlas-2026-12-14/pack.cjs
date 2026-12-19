// Build a single portable, offline review page from local sources.
const fs=require('node:fs');
process.chdir(__dirname);
const read=p=>fs.readFileSync(p,'utf8');
const data=(p,mime)=>'data:'+mime+';base64,'+fs.readFileSync(p).toString('base64');
const mark=theme=>'../redesign-v3-2026-10-12/assets/wordmark-'+theme+'.svg';
const logos={light:data(mark('light'),'image/svg+xml'),dark:data(mark('dark'),'image/svg+xml')};
const html=read('index.html').replace(mark('dark'),logos.dark)
  .replace(/<link rel="stylesheet" href="([^"]+)">/g,(_,f)=>'<style>'+read(f).replace(/url\('([^']+\.ttf)'\)/g,(_,font)=>'url('+data(font,'font/ttf')+')')+'</style>')
  .replace(/<script src="([^"]+)"><\/script>/g,(_,f)=>'<script>\n'+(f==='studio.js'?'const logos='+JSON.stringify(logos)+';\n':'')+
    read(f).replace("../redesign-v3-2026-10-12/assets/wordmark-'+theme+'.svg","'+logos[theme]+'")+'\n</script>');
fs.writeFileSync('Device-atlas.html',html);
