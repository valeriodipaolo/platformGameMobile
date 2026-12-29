"""Miniature dei temi per il menu dei livelli: cielo, monti e colline di ogni stagione, in piccolo (pip install pillow)."""
import glob, os
from PIL import Image
D = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../app/src/main/res/drawable-nodpi/')
def load(n):
    return Image.open(glob.glob(D + n + '.*')[0]).convert('RGBA')
T = [('bg_sky', 'bg_mountains', 'bg_hills'), ('au_sky', 'au_mountains', 'au_hills'), ('ar_sky', 'ar_mountains', 'ar_hills'), ('sp_sky', 'sp_mountains', 'sp_hills'),
     ('fr_sky', 'fr_mountains', 'fr_hills'), ('bg_sky', 'mo_mountains', 'mo_hills'), ('hv_sky', 'hv_mountains', 'hv_hills'), ('is_sky', 'is_mountains', 'is_hills'), ('de_sky', 'de_mountains', 'de_hills'), ('fa_sky', 'fa_mountains', 'fa_hills')]
W, H = 480, 270
for i, (s, m, h) in enumerate(T):
    im = load(s); k = H * 1.0 / im.height; im = im.resize((max(W, round(im.width * k)), H)).crop((0, 0, W, H))
    for n, f, y in ((m, .5, .30), (h, .62, .46)):
        if not n: continue
        a = load(n); a = a.resize((round(a.width * f * H / a.height), round(H * f))); im.paste(a.crop((60, 0, 60 + W, a.height)), (0, round(H * y)), a.crop((60, 0, 60 + W, a.height)))
    if h is None:
        a = load('r3j_sand').resize((200, 200))
        for x in range(0, W, 200): im.paste(a.crop((0, 0, 200, 60)), (x, H - 60))
    im.convert('RGB').save(D + 'menu_%d.jpg' % i, quality=86)
