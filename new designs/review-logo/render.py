"""Isolated logo proposal. Nothing here updates the approved brand-kit assets."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent
DEEP = '#0F3038'
TILE = '#205B54'
LIME = '#D4FA67'
WHITE = '#FFFFFF'

# A fitted, angular version of the accepted interrupted-X signal.
MAIN = [(300,300),(414,300),(724,724),(610,724)]
UPPER = [(607,300),(740,300),(566,522),(492,420)]
LOWER = [(430,514),(504,614),(420,724),(288,724)]

def mark_svg(color=LIME):
    return ''.join(f'<polygon points="{" ".join(f"{x},{y}" for x,y in poly)}" fill="{color}"/>' for poly in (UPPER,LOWER,MAIN))

icon_svg = f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024" role="img" aria-label="SecureX icon proposal">
<rect width="1024" height="1024" rx="224" fill="{TILE}"/>
{mark_svg()}
</svg>'''
(OUT/'icon-proposal.svg').write_text(icon_svg+'\n',encoding='utf-8')

# Supersampled raster export keeps corners and letter edges crisp.
S=3
icon=Image.new('RGBA',(1024*S,1024*S),(0,0,0,0));d=ImageDraw.Draw(icon)
d.rounded_rectangle((0,0,1024*S-1,1024*S-1),radius=224*S,fill=TILE)
for poly in (UPPER,LOWER,MAIN): d.polygon([(x*S,y*S) for x,y in poly],fill=LIME)
icon=icon.resize((1024,1024),Image.Resampling.LANCZOS)
icon.save(OUT/'icon-proposal.png')

# Review lockup: a compact SemiBold word with a bespoke vector X. The SVG
# retains editable text for this proposal; a final approved master can be outlined.
word_svg=f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1400 360" role="img" aria-label="SecureX wordmark proposal">
<rect width="1400" height="360" rx="28" fill="{DEEP}"/>
<text x="276" y="246" fill="{WHITE}" font-family="Bahnschrift,Arial,sans-serif" font-weight="600" font-size="200" letter-spacing="-5">Secure</text>
<g transform="translate(889 68) scale(.52) translate(-288 -300)">{mark_svg()}</g>
</svg>'''
(OUT/'wordmark-proposal.svg').write_text(word_svg+'\n',encoding='utf-8')

W,H=1400,360
panel=Image.new('RGB',(W*S,H*S),DEEP);p=ImageDraw.Draw(panel)
font=ImageFont.truetype('C:/Windows/Fonts/bahnschrift.ttf',200*S)
font.set_variation_by_name('SemiBold')
word='Secure';track=-5*S
width=sum(p.textlength(ch,font=font) for ch in word)+track*(len(word)-1)
mark_width=(740-288)*.52*S
gap=4*S
left=(W*S-width-mark_width-gap)/2
x=left
for ch in word:
    p.text((round(x),95*S),ch,font=font,fill=WHITE,stroke_width=0)
    x+=p.textlength(ch,font=font)+track
mark_x=x+gap
mark_y=68*S
for poly in (UPPER,LOWER,MAIN):
    p.polygon([(round(mark_x+(vx-288)*.52*S),round(mark_y+(vy-300)*.52*S)) for vx,vy in poly],fill=LIME)
panel=panel.resize((W,H),Image.Resampling.LANCZOS)
panel.save(OUT/'wordmark-proposal.png')

print('Created two isolated logo proposals')
