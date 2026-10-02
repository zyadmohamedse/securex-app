"""Generate SecureX brand assets with the approved icon and wordmark."""
from pathlib import Path
import json
from PIL import Image, ImageDraw, ImageFont
from draw import COLORS, ROOT, BRAND_POLYGONS

ASSETS = ROOT / 'assets'
LOGO = ASSETS / 'logo'
TOKENS = ASSETS / 'tokens'
ICONS = ASSETS / 'icons'
BRAND = ASSETS / 'brand'
for folder in (LOGO, TOKENS, ICONS, BRAND): folder.mkdir(parents=True, exist_ok=True)

def save(path, body, view='0 0 1024 1024', title='SecureX'):
    path.write_text(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{view}" role="img" aria-label="{title}">{body}</svg>\n', encoding='utf-8')

MARK_POLYGONS = BRAND_POLYGONS

def mark_svg(color):
    return ''.join(f'<polygon points="{" ".join(f"{x},{y}" for x,y in poly)}" fill="{color}"/>' for poly in MARK_POLYGONS)

save(LOGO/'app-icon.svg', f'<rect width="1024" height="1024" rx="224" fill="{COLORS["icon_bg"]}"/>' + mark_svg(COLORS['gold']),title='SecureX black and gold app icon')
for variant,color in [('gold',COLORS['gold']),('black',COLORS['icon_bg']),('one-color','#000000')]:
    save(LOGO/f'mark-{variant}.svg',mark_svg(color),title=f'SecureX {variant} mark')
for legacy in ('mark-lime.svg','mark-deep.svg'):
    (LOGO/legacy).unlink(missing_ok=True)

scale=3
im=Image.new('RGBA',(1024*scale,1024*scale),(0,0,0,0));d=ImageDraw.Draw(im)
d.rounded_rectangle((0,0,1024*scale-1,1024*scale-1),radius=224*scale,fill=COLORS['icon_bg'])
for poly in MARK_POLYGONS:d.polygon([(x*scale,y*scale) for x,y in poly],fill=COLORS['gold'])
im.resize((1024,1024),Image.Resampling.LANCZOS).save(LOGO/'app-icon-1024.png')

def render_wordmark(variant, background, ink, accent):
    body=(f'<rect width="1400" height="360" rx="28" fill="{background}"/>'
          f'<text x="276" y="246" fill="{ink}" font-family="Bahnschrift,Arial,sans-serif" font-weight="600" font-size="200" letter-spacing="-5">Secure</text>'
          f'<g transform="translate(889 68) scale(.52) translate(-288 -300)">{mark_svg(accent)}</g>')
    save(LOGO/f'wordmark-{variant}.svg',body,'0 0 1400 360',f'SecureX wordmark {variant}')
    w,h=1400,360
    panel=Image.new('RGB',(w*scale,h*scale),background);p=ImageDraw.Draw(panel)
    font=ImageFont.truetype('C:/Windows/Fonts/bahnschrift.ttf',200*scale)
    font.set_variation_by_name('SemiBold')
    word='Secure';tracking=-5*scale
    width=sum(p.textlength(ch,font=font) for ch in word)+tracking*(len(word)-1)
    mark_width=(740-288)*.52*scale
    x=(w*scale-width-mark_width-4*scale)/2
    for ch in word:
        p.text((round(x),95*scale),ch,font=font,fill=ink)
        x+=p.textlength(ch,font=font)+tracking
    mark_x=x+4*scale
    for poly in MARK_POLYGONS:
        p.polygon([(round(mark_x+(vx-288)*.52*scale),round(68*scale+(vy-300)*.52*scale)) for vx,vy in poly],fill=accent)
    panel.resize((w,h),Image.Resampling.LANCZOS).save(LOGO/f'wordmark-{variant}.png')

render_wordmark('on-dark',COLORS['deep'],'#FFFFFF',COLORS['gold'])
render_wordmark('on-light','#FFFFFF',COLORS['ink'],COLORS['garnet'])

roles = {
  'background': 'canvas', 'surface': 'paper', 'text-primary': 'ink', 'header': 'deep',
  'primary-action': 'brand', 'hero-accent': 'gold', 'logo-background': 'icon_bg',
  'feature-accent': 'garnet', 'success': 'green', 'information': 'blue',
  'caution': 'amber', 'review': 'coral', 'navigation-active': 'nav_active',
  'secondary-text': 'muted', 'border': 'line'
}
tokens = {
  'name':'SecureX', 'palette':'Black Gold + Garnet', 'direction':'rtl', 'base_frame':{'width':390,'height':844,'export_scale':3},
  'colors':COLORS, 'semantic_roles':{key:COLORS[value] for key,value in roles.items()},
  'typography':{'family':'IBM Plex Sans Arabic','weights':{'regular':400,'semibold':600},'sizes_sp':{'hero':27,'page_title':22,'section':17,'body':13,'supporting':11,'label':10},'line_height':{'body':1.55,'heading':1.25}},
  'spacing_dp':[4,8,12,16,22,28,36,48],
  'radii_dp':{'small':8,'control':11,'card':17,'hero':24,'pill':99},
  'touch_target_dp':48, 'stroke_dp':2,
  'motion':{'duration_ms':{'quick':150,'standard':240},'easing':'ease-out','reduced_motion':'remove_nonessential'}
}
(TOKENS/'tokens.json').write_text(json.dumps(tokens,ensure_ascii=False,indent=2),encoding='utf-8')
css=[':root {']+[f'  --sx-{key.replace("_","-")}: {value};' for key,value in COLORS.items()]+['  --sx-font-ar: "IBM Plex Sans Arabic", system-ui, sans-serif;','  --sx-radius-card: 17px;','  --sx-radius-control: 11px;','  --sx-touch-target: 48px;','}']
(TOKENS/'tokens.css').write_text('\n'.join(css)+'\n',encoding='utf-8')

paths={
 'home':'<path d="M3 10 12 3l9 7v11H3z"/><path d="M9 21v-7h6v7"/>',
 'scan':'<path d="M4 9V5h5m6 0h5v4m0 6v4h-5m-6 0H4v-4M8 12h8"/>',
 'settings':'<path d="M4 7h16M4 17h16"/><circle cx="9" cy="7" r="2"/><circle cx="16" cy="17" r="2"/>',
 'shield':'<path d="M12 2 20 5v6c0 5-3 8-8 11-5-3-8-6-8-11V5z"/><path d="m8 12 3 3 5-6"/>',
 'lock':'<rect x="5" y="10" width="14" height="11" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/>',
 'link':'<path d="m9 15 6-6M10 7l1-1a5 5 0 0 1 7 7l-2 2M8 9l-2 2a5 5 0 0 0 7 7l1-1"/>',
 'message':'<path d="M4 5h16v12H9l-5 4zM8 10h8M8 14h6"/>',
 'qr':'<path d="M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h3m4 0v3m-7 4h7m-4-4v4"/>',
 'wifi':'<path d="M2 10a16 16 0 0 1 20 0M6 14a10 10 0 0 1 12 0M10 18a4 4 0 0 1 4 0"/><circle cx="12" cy="21" r=".7" fill="currentColor"/>',
 'apps':'<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>',
 'eye':'<path d="M2 12c3-4 6-6 10-6s7 2 10 6c-3 4-6 6-10 6s-7-2-10-6z"/><circle cx="12" cy="12" r="3"/>',
 'clock':'<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
 'info':'<circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 7h.01"/>',
 'alert':'<path d="M12 2 22 20H2zM12 8v6M12 17h.01"/>',
 'check':'<path d="m4 12 5 5L20 5"/>',
 'book':'<path d="M3 5h7l2 2 2-2h7v15h-7l-2 2-2-2H3zM12 7v13"/>',
 'camera':'<path d="M3 7h4l2-3h6l2 3h4v12H3z"/><circle cx="12" cy="13" r="3"/>',
 'trash':'<path d="M5 6h14M9 4h6M7 6l1 15h8l1-15M10 10v7m4-7v7"/>',
 'globe':'<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c-5 5-5 13 0 18m0-18c5 5 5 13 0 18"/>',
 'bell':'<path d="M5 17 7 15V9a5 5 0 0 1 10 0v6l2 2zM10 20h4"/>',
 'chart':'<path d="M3 20v-7h4v7m3 0V9h4v11m3 0V4h4v16M2 21h20"/>',
 'list':'<path d="M8 6h13M8 12h13M8 18h13M3 6h1M3 12h1M3 18h1"/>',
 'fingerprint':'<circle cx="12" cy="12" r="8"/><circle cx="12" cy="12" r="4"/><path d="M12 11v10"/>',
 'help':'<circle cx="12" cy="12" r="9"/><path d="M9 9a3 3 0 0 1 6 0c0 2-3 3-3 5m0 4h.01"/>',
 'refresh':'<path d="M20 4v5h-5M4 20v-5h5M20 9a8 8 0 0 0-15-2M4 15a8 8 0 0 0 15 2"/>'
}
for name,content in paths.items():
    save(ICONS/f'{name}.svg',f'<g fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">{content}</g>','0 0 24 24',f'SecureX {name} icon')

# Splash is a presentational export; implementation should use the platform splash API.
splash=Image.new('RGB',(1170,2532),COLORS['deep']);sd=ImageDraw.Draw(splash)
tile=Image.open(LOGO/'app-icon-1024.png').convert('RGBA').resize((290,290),Image.Resampling.LANCZOS)
splash.paste(tile,(440,900),tile)
splash.paste(Image.open(LOGO/'wordmark-on-dark.png').resize((550,141),Image.Resampling.LANCZOS),(310,1220))
splash.save(LOGO/'splash-portrait.png',optimize=True)

board=Image.new('RGB',(1600,1060),COLORS['canvas']);bd=ImageDraw.Draw(board)
bd.rounded_rectangle((0,0,1600,370),radius=0,fill=COLORS['deep'])
tile=Image.open(LOGO/'app-icon-1024.png').convert('RGBA').resize((190,190),Image.Resampling.LANCZOS)
board.paste(tile,(90,100),tile)
board.paste(Image.open(LOGO/'wordmark-on-dark.png').resize((700,180),Image.Resampling.LANCZOS),(315,80))
font_med=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf',32)
font_small=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',22)
bd.text((325,275),'Arabic-first security, made understandable.',font=font_med,fill=COLORS['gold'])
bd.text((80,420),'DESIGN SYSTEM / 01',font=font_med,fill=COLORS['ink'])
swatches=[('Black',COLORS['icon_bg']),('Gold',COLORS['gold']),('Garnet',COLORS['garnet']),
          ('Graphite',COLORS['brand']),('Healthy',COLORS['green']),('Canvas',COLORS['canvas'])]
for i,(name,color) in enumerate(swatches):
    x=80+(i%3)*235;y=485+(i//3)*185
    bd.rounded_rectangle((x,y,x+190,y+76),radius=16,fill=color,outline=COLORS['line'])
    bd.text((x,y+87),name,font=font_small,fill=COLORS['ink'])
    bd.text((x,y+117),color,font=font_small,fill=COLORS['muted'])
for i,name in enumerate(('home','analyze','settings')):
    screen=Image.open(ROOT/'screens'/f'{name}.png').convert('RGB')
    screen.thumbnail((212,458))
    x=900+i*215
    board.paste(screen,(x,410))
    bd.text((x,900),name.upper(),font=font_small,fill=COLORS['ink'])
bd.text((80,880),'IBM Plex Sans Arabic',font=font_med,fill=COLORS['ink'])
bd.text((80,930),'400 Regular   /   600 SemiBold',font=font_small,fill=COLORS['muted'])
bd.text((80,982),'390 x 844 dp   ·   RTL   ·   48 dp touch target',font=font_small,fill=COLORS['ink'])
board.save(BRAND/'brand-board.png',optimize=True)
print(f'Generated {len(paths)} icons and brand assets')
