"""Build four compact review sheets from the current screen exports."""
from pathlib import Path
import json
from PIL import Image, ImageDraw, ImageFont

root = Path(__file__).resolve().parents[1]
pages = json.loads((root/'screens.json').read_text(encoding='utf-8'))
out = root/'previews'; out.mkdir(exist_ok=True)
font = ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',19)
for group in range(4):
    subset = pages[group*9:(group+1)*9]
    sheet = Image.new('RGB',(1218,1728),'#EAF0EB')
    draw = ImageDraw.Draw(sheet)
    for index,page in enumerate(subset):
        col,row = index%3,index//3
        x,y = 20+col*400,20+row*565
        screen = Image.open(root/'screens'/f"{page['id']}.png").convert('RGB')
        screen = screen.resize((244,528),Image.Resampling.LANCZOS)
        sheet.paste(screen,(x+70,y))
        draw.text((x+70,y+532),page['id'],font=font,fill='#112F36')
    sheet.save(out/f'screens-{group+1}.jpg',quality=90,optimize=True)
print('Generated four preview sheets')
