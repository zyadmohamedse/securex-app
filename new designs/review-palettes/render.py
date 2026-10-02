"""Render three isolated SecureX color proposals without changing the brand kit."""
from pathlib import Path
import json
import subprocess
import sys
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
OUT = Path(__file__).resolve().parent
sys.path.insert(0, str(ROOT / 'src'))
import draw
import render_screens

BASE = draw.COLORS.copy()
draw.LEGACY_REMAP.clear()  # This archived review supplies its own color adapter.
PROPOSALS = [
    {
        'id':'01-blue-current','name':'Blue Current','mood':'Clear  ·  optimistic  ·  precise',
        'colors':{
            'canvas':'#F3F7FC','paper':'#FFFFFF','ink':'#172B49','deep':'#142B57',
            'brand':'#2455AF','brand_soft':'#274473','lime':'#A7E6FB','mint':'#E0F4EF',
            'green':'#188F7B','cobalt':'#405CCA','cobalt_soft':'#E6EAFA',
            'amber':'#DCA84C','amber_soft':'#FFF0D5','coral':'#E97771','coral_soft':'#FCE5E2',
            'lilac':'#EAE7F8','violet':'#7564B6','sky':'#DDEFF9','blue':'#3C88B4',
            'muted':'#6D8093','faint':'#9DAEBB','line':'#DCE5EF'
        }
    },
    {
        'id':'02-plum-studio','name':'Plum Studio','mood':'Expressive  ·  approachable  ·  calm',
        'colors':{
            'canvas':'#FAF7F9','paper':'#FFFFFF','ink':'#30253B','deep':'#33243E',
            'brand':'#684A78','brand_soft':'#594060','lime':'#FFD2BD','mint':'#E4F3EB',
            'green':'#378E72','cobalt':'#7359C0','cobalt_soft':'#EEE9F8',
            'amber':'#DCA358','amber_soft':'#FFF0DD','coral':'#DC7776','coral_soft':'#FBE6E5',
            'lilac':'#EEE7F4','violet':'#8B69A4','sky':'#E3F1F2','blue':'#4F8D9A',
            'muted':'#857D8A','faint':'#B1A8B2','line':'#EBE3E9'
        }
    },
    {
        'id':'03-warm-graphite','name':'Warm Graphite','mood':'Confident  ·  grounded  ·  warm',
        'colors':{
            'canvas':'#F7F6F2','paper':'#FFFFFF','ink':'#263138','deep':'#252C33',
            'brand':'#3B4D52','brand_soft':'#3D484D','lime':'#FFCE81','mint':'#E0F0E8',
            'green':'#2B8F74','cobalt':'#B94C2B','cobalt_soft':'#FBE9E1',
            'amber':'#D49A40','amber_soft':'#FFF0D7','coral':'#D66D61','coral_soft':'#FBE6DE',
            'lilac':'#EAE7EE','violet':'#796D8F','sky':'#E0EFF0','blue':'#4E8995',
            'muted':'#748188','faint':'#A5AFAE','line':'#DFE5E1'
        }
    },
    {
        'id':'04-black-cherry','name':'Black Cherry','mood':'Bold  ·  focused  ·  rich',
        'colors':{
            'canvas':'#F7F5F6','paper':'#FFFFFF','ink':'#2A252A','deep':'#19191D',
            'brand':'#702A43','brand_soft':'#482934','lime':'#EDB7C2','mint':'#E4F0E9',
            'green':'#338B70','cobalt':'#8C2F4D','cobalt_soft':'#F6E2E9',
            'amber':'#C9924E','amber_soft':'#FFF1DC','coral':'#D87573','coral_soft':'#FCE6E5',
            'lilac':'#EAE4EB','violet':'#805C86','sky':'#E5EEF0','blue':'#4A7F8E',
            'muted':'#786F78','faint':'#A9A0A8','line':'#E8E2E6'
        }
    },
    {
        'id':'05-oxblood-mist','name':'Oxblood Mist','mood':'Quiet  ·  refined  ·  reassuring',
        'colors':{
            'canvas':'#F7F5F3','paper':'#FFFFFF','ink':'#352A30','deep':'#3B232B',
            'brand':'#6D3545','brand_soft':'#5A343F','lime':'#E8D7D6','mint':'#E5F0E7',
            'green':'#3E8B6D','cobalt':'#596271','cobalt_soft':'#E7E9ED',
            'amber':'#C69455','amber_soft':'#F7EEDC','coral':'#C66E6A','coral_soft':'#F9E9E4',
            'lilac':'#E9E3EA','violet':'#80647E','sky':'#E3ECEE','blue':'#4F7D87',
            'muted':'#807981','faint':'#B1A8A8','line':'#E7E0E1'
        }
    },
    {
        'id':'06-silver-merlot','name':'Silver Merlot','mood':'Minimal  ·  cool  ·  elegant',
        'colors':{
            'canvas':'#F3F4F5','paper':'#FFFFFF','ink':'#2B2D32','deep':'#292B30',
            'brand':'#723349','brand_soft':'#4B4047','lime':'#E4E4E1','mint':'#E5F0E9',
            'green':'#3A8D73','cobalt':'#873851','cobalt_soft':'#F2E4E8',
            'amber':'#C8974C','amber_soft':'#F9EDD8','coral':'#CB7270','coral_soft':'#F9E7E6',
            'lilac':'#E9E7EC','violet':'#80677C','sky':'#E4EBED','blue':'#5B828F',
            'muted':'#7A8087','faint':'#ADB2B5','line':'#DDE1E3'
        }
    },
    {
        'id':'07-black-gold','name':'Black Gold','mood':'Sharp  ·  warm  ·  assured',
        'colors':{
            'canvas':'#F5F4F1','paper':'#FFFFFF','ink':'#262A2E','deep':'#17191C',
            'brand':'#2B3034','brand_soft':'#34383B','lime':'#F2B633','mint':'#E2F0E8',
            'green':'#2D8D72','cobalt':'#535D66','cobalt_soft':'#E6E9EC',
            'amber':'#D69A29','amber_soft':'#FFF0D3','coral':'#D97569','coral_soft':'#FBE4DE',
            'lilac':'#EAE7EE','violet':'#786D89','sky':'#DEECEE','blue':'#4C8290',
            'muted':'#777E82','faint':'#A7AFB1','line':'#E0E4E2',
            'nav_active':'#9B680A','action_text':'#94620A'
        }
    },
]

def rgb(color): return tuple(int(color[i:i+2],16) for i in (1,3,5))
def mix(a,b,t):
    aa,bb=rgb(a),rgb(b)
    return '#'+''.join(f'{round(x*(1-t)+y*t):02X}' for x,y in zip(aa,bb))

def adapt(color):
    if not isinstance(color,str): return color
    return HARD_CODED.get(color.upper(),color)

# Only the three review pages are rendered. Their legacy illustration colors
# are redirected to the new semantic surfaces while the base assets stay intact.
orig_box=draw.Canvas.box
orig_line=draw.Canvas.line
orig_ar=draw.Canvas.ar
orig_icon=draw.Canvas.icon
orig_circles=draw.Canvas.clipped_circles
def box(self,xy,fill,radius=0,outline=None,width=1):return orig_box(self,xy,adapt(fill),radius,adapt(outline),width)
def line(self,points,fill,width=1):return orig_line(self,points,adapt(fill),width)
def ar(self,x,y,value,size=13,color=None,bold=False,anchor='rt'):return orig_ar(self,x,y,value,size,adapt(color),bold,anchor)
def icon(self,name,x,y,size=20,color=None,width=1.8):return orig_icon(self,name,x,y,size,adapt(color),width)
def circles(self,rect,radius,items):
    return orig_circles(self,rect,radius,[(shape,adapt(fill),adapt(outline),width) for shape,fill,outline,width in items])
draw.Canvas.box=box; draw.Canvas.line=line; draw.Canvas.ar=ar; draw.Canvas.icon=icon; draw.Canvas.clipped_circles=circles

def mark(drawer,x,y,size,accent):
    for poly in draw.BRAND_POLYGONS:
        drawer.polygon([(x+vx/1024*size,y+vy/1024*size) for vx,vy in poly],fill=accent)

def palette_icon(palette,size=180):
    scale=3
    icon=Image.new('RGBA',(size*scale,size*scale),(0,0,0,0));d=ImageDraw.Draw(icon)
    d.rounded_rectangle((0,0,size*scale-1,size*scale-1),radius=round(size*.219*scale),fill=palette['brand_soft'])
    mark(d,0,0,size*scale,palette['lime'])
    return icon.resize((size,size),Image.Resampling.LANCZOS)

def logo_word(drawer,x,y,palette):
    font=ImageFont.truetype('C:/Windows/Fonts/bahnschrift.ttf',92)
    font.set_variation_by_name('SemiBold')
    drawer.text((x,y),'Secure',font=font,fill='#FFFFFF')
    width=drawer.textlength('Secure',font=font)
    for poly in draw.BRAND_POLYGONS:
        drawer.polygon([(x+width+9+(vx-288)/452*82,y+17+(vy-300)/424*82) for vx,vy in poly],fill=palette['lime'])

manifest=[]
for proposal in PROPOSALS:
    palette=proposal['colors'];draw.COLORS.clear();draw.COLORS.update(palette)
    HARD_CODED={
        '#F8FBF6':'#FFFFFF',
        '#BAD4CD':mix(palette['deep'],'#FFFFFF',.68),
        '#BFD7D0':mix(palette['deep'],'#FFFFFF',.68),
        '#BED5CF':mix(palette['deep'],'#FFFFFF',.68),
        '#3F7468':mix(palette['deep'],palette['lime'],.30),
        '#477D70':mix(palette['deep'],palette['lime'],.38),
        '#3B6450':mix(palette['ink'],palette['lime'],.20),
        '#426264':mix(palette['ink'],palette['lime'],.24),
        '#4C6F61':mix(palette['ink'],palette['lime'],.27),
        '#90A5F5':mix(palette['cobalt'],'#FFFFFF',.40),
        '#DDE5FF':mix(palette['cobalt'],'#FFFFFF',.76),
        '#B98525':mix(palette['amber'],palette['ink'],.28),
        '#8C9DA0':palette['faint'],
    }
    group=OUT/proposal['id'];group.mkdir(parents=True,exist_ok=True)
    text_boards=[]
    for fn in (render_screens.home,render_screens.analyze,render_screens.settings):
        canvas=fn()
        path=group/f'{canvas.id}.png'
        canvas.save_base(path)
        text_boards.append({'path':str(path),'text':canvas.text_commands})
    temp=group/'.text.json';temp.write_text(json.dumps(text_boards,ensure_ascii=False),encoding='utf-8')
    try:
        subprocess.run(['pwsh','-NoProfile','-File',str(ROOT/'src'/'render_text.ps1'),
                        '-ManifestPath',str(temp),'-FontDirectory',str(ROOT/'assets'/'fonts')],check=True)
    finally:temp.unlink(missing_ok=True)

    canvas=Image.new('RGB',(1600,1100),palette['canvas']);d=ImageDraw.Draw(canvas)
    d.rectangle((0,0,1600,265),fill=palette['deep'])
    icon_image=palette_icon(palette,170);canvas.paste(icon_image,(75,45),icon_image)
    logo_word(d,275,73,palette)
    font_title=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf',40)
    font_body=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',23)
    font_small=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',21)
    d.text((1030,77),proposal['name'],font=font_title,fill='#FFFFFF')
    d.text((1030,136),proposal['mood'],font=font_body,fill=mix(palette['deep'],'#FFFFFF',.75))
    d.text((78,290),'PALETTE',font=font_small,fill=palette['ink'])
    swatches=[('Header','deep'),('Highlight','lime'),('Action','brand'),('Feature','cobalt'),('Healthy','green'),('Canvas','canvas')]
    for i,(label,key) in enumerate(swatches):
        x=78+i*241
        d.rounded_rectangle((x,332,x+214,397),radius=12,fill=palette[key],outline=palette['line'],width=2)
        d.text((x,408),label,font=font_small,fill=palette['ink'])
        d.text((x,434),palette[key],font=font_small,fill=palette['muted'])
    for i,page_id in enumerate(('home','analyze','settings')):
        img=Image.open(group/f'{page_id}.png').convert('RGB').resize((270,584),Image.Resampling.LANCZOS)
        x=154+i*465
        canvas.paste(img,(x,492))
        d.rounded_rectangle((x-2,490,x+272,1078),radius=5,outline=palette['line'],width=2)
        d.text((x,470),page_id.upper(),font=font_small,fill=palette['ink'])
    canvas.save(group/'palette-board.png',optimize=True)
    manifest.append({'id':proposal['id'],'name':proposal['name'],'mood':proposal['mood'],'colors':palette})

draw.COLORS.clear();draw.COLORS.update(BASE)
(OUT/'palettes.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
comparison=Image.new('RGB',(1600,965),'#F5F4F4');d=ImageDraw.Draw(comparison)
title_font=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf',42)
label_font=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf',25)
small_font=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',20)
d.text((70,37),'Warm Graphite + three burgundy directions',font=title_font,fill='#252C33')
for i,proposal in enumerate(PROPOSALS[2:6]):
    palette=proposal['colors'];x=69+i*385
    d.text((x,120),proposal['name'],font=label_font,fill='#252C33')
    d.text((x,153),proposal['mood'],font=small_font,fill='#6B676A')
    for j,key in enumerate(('deep','lime','brand','cobalt')):
        d.rounded_rectangle((x+j*68,192,x+j*68+55,224),radius=6,fill=palette[key])
    home=Image.open(OUT/proposal['id']/'home.png').convert('RGB').resize((270,584),Image.Resampling.LANCZOS)
    comparison.paste(home,(x,255))
    d.rounded_rectangle((x-2,253,x+272,841),radius=5,outline='#D8D4D5',width=2)
    d.text((x,865),'HOME SCREEN',font=small_font,fill='#6B676A')
comparison.save(OUT/'comparison-graphite-burgundy.png',optimize=True)
gold_comparison=Image.new('RGB',(1140,910),'#F5F4F1');gd=ImageDraw.Draw(gold_comparison)
gd.text((58,35),'Warm Graphite  /  Black Gold',font=title_font,fill='#252C33')
for i,proposal in enumerate((PROPOSALS[2],PROPOSALS[6])):
    palette=proposal['colors'];x=120+i*550
    gd.text((x,105),proposal['name'],font=label_font,fill='#252C33')
    for j,key in enumerate(('deep','lime','brand','cobalt')):
        gd.rounded_rectangle((x+j*72,153,x+j*72+59,187),radius=6,fill=palette[key])
    home=Image.open(OUT/proposal['id']/'home.png').convert('RGB').resize((300,649),Image.Resampling.LANCZOS)
    gold_comparison.paste(home,(x,212))
    gd.rounded_rectangle((x-2,210,x+302,863),radius=5,outline='#D8D4D5',width=2)
gold_comparison.save(OUT/'comparison-graphite-gold.png',optimize=True)
print(f'Rendered {len(PROPOSALS)} isolated palette directions and {len(PROPOSALS)*3} Arabic screens')
