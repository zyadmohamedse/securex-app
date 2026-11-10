"""Encode native UI motion frames and package the reviewable local proposal."""
from pathlib import Path
from PIL import Image
import json
import zipfile

ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT/'new designs/consumer-journey-full-2026-10-20'
def package():
    motion=BASE/'motion'
    motion.mkdir(exist_ok=True)
    for name in ['onboarding','network-check']:
        files=sorted((ROOT/'output/full-motion-frames'/name).glob('*.png'))
        if len(files)!=40:
            raise ValueError(f'Expected 40 motion frames: {name}')
        frames=[Image.open(f).convert('RGB') for f in files]
        # Shared palette avoids independent-frame color flicker.
        palette=frames[0].quantize(colors=128)
        encoded=[f.quantize(palette=palette,dither=Image.Dither.NONE) for f in frames]
        encoded[0].save(motion/f'{name}.gif',save_all=True,append_images=encoded[1:],duration=100,loop=0,optimize=True,disposal=2)
        for f in frames+encoded:
            f.close()
    target=BASE/'full-journey-images.zip'
    files=[p for p in BASE.rglob('*') if p.is_file() and p!=target and 'src' not in p.relative_to(BASE).parts]
    with zipfile.ZipFile(target,'w',compression=zipfile.ZIP_DEFLATED,compresslevel=6) as archive:
        for p in files:
            archive.write(p,p.relative_to(BASE).as_posix())
    with zipfile.ZipFile(target) as archive:
        corrupt=archive.testzip()
        if corrupt:
            raise ValueError(f'Archive integrity failure: {corrupt}')
    print(json.dumps({'archive':str(target),'files':len(files),'bytes':target.stat().st_size,'motion':['motion/onboarding.gif','motion/network-check.gif']}))

if __name__=='__main__':
    package()
