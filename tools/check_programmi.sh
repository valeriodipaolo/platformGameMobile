#!/bin/sh
# Il telefono disegna terreno, rocce e nuvole con programmi ridotti; l'anteprima da PC usa quello completo. Qui le stesse mesh si disegnano nei due modi: devono venire uguali.
# uso: check_programmi.sh cartella_classi
cd "$(dirname "$0")/.."; C=${1:-build/preview/classes}; T=$(mktemp -d); bad=0
for q in "12 113" "34 230" "43 40" "2 60" "6 60" "8 60"; do set -- $q
  for p in "true full" "cloud cloudfull"; do set -- $1 $2 $p; i=0
    for m in $3 $4; do java -Dsolid=$m -Dwarm=30 -Dupd=4 -cp $C GlDump $T/d.bin $1 $2 0 >/dev/null 2>&1; EGL_PLATFORM=surfaceless python3 tools/glreplay.py $T/d.bin $T/$i.png 500 225 >/dev/null 2>$T/e || { echo "FALLITO livello $1: $(tail -1 $T/e)"; bad=1; }; i=$((i+1)); done
    python3 - $T $1 $2 $3 <<'P' || bad=1
import sys
from PIL import Image, ImageChops, ImageStat
a, b = [Image.open('%s/%d.png' % (sys.argv[1], i)).convert('RGB') for i in (0, 1)]
d = sum(ImageStat.Stat(ImageChops.difference(a, b)).mean) / 3
print(('OK   ' if d < 0.6 else 'FALLITO ') + 'livello [%s] a %s, programma %s: differenza media %.3f su 255' % (sys.argv[2], sys.argv[3], 'ridotto' if sys.argv[4] == 'true' else 'nuvole', d)); sys.exit(d >= 0.6)
P
  done
done
rm -r $T; [ $bad = 0 ] && echo "TUTTO OK" || { echo FALLITI; exit 1; }
