// Run after build.cjs with a local Three.js 0.160.1 distribution. No text or UI in these exports.
const fs = require('node:fs')
const path = require('node:path')
const {execFileSync} = require('node:child_process')
const {pathToFileURL} = require('node:url')
process.chdir(__dirname)
const output = path.resolve('../../../output/graduation-stage-4a/art-direction')
const edge = process.env.EDGE_PATH || 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe'
const read = file => fs.readFileSync(file,'utf8')
const html = read(path.join(output,'home.html'))
const artwork = read('art.js')
const three = process.env.THREE_PATH || '../../../output/tmp/4a-art-three/package/build/three.min.js'
const file = path.join(output,'native-art.html')
const url = pathToFileURL(file).href
const args = ['--headless','--no-first-run','--disable-background-networking',
  '--user-data-dir='+path.join(output,'../asset-render-profile'),'--enable-unsafe-swiftshader']
const render = flags => execFileSync(edge,[...args,...flags,url],{maxBuffer:16e6,stdio:['ignore','pipe','ignore']})
fs.writeFileSync(file,'<!doctype html><body><script src="'+pathToFileURL(path.resolve(three)).href+'"></script><script>'+artwork+';render()</script>')
const objects = JSON.parse(render(['--dump-dom']).toString().match(/<body>(\{.*\})<\/body>/)[1])
for(const [name,data] of Object.entries(objects)) fs.writeFileSync(path.join(output,name+'.png'),Buffer.from(data,'base64'))
fs.writeFileSync(file,html.slice(0,html.indexOf('<div class="status">'))+
  '<style>html,body{width:412px;overflow:hidden}.phone{position:absolute;left:0;top:0}.phone,.backdrop{height:490px;border-radius:0}</style></div>')
render(['--window-size=412,490','--force-device-scale-factor=3','--screenshot='+path.join(output,'orbit.png')])
