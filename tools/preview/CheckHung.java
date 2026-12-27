import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.World3D;

/** Le casse sospese sul vuoto si prendono saltandoci sopra: da terra la giravolta non ci deve arrivare. Fra la cassa e il terreno serve almeno una casella vuota. */
public class CheckHung {
    public static void main(String[] a) {
        int bad = 0, seen = 0;
        for (int id : Levels.ORDER) {
            if (Levels.mini(id)) continue;      // i minigiochi li prova CheckMini
            if (Levels.trial(id) || !Levels.crates(id) && id < 60) continue;
            StringBuilder b = new StringBuilder(); int n = 0;
            if (Levels.NAMES[id].contains("3D")) {
                World3D w = new World3D(new MemorySave(), id); int W = w.W; if (w.crate == null) continue;
                for (int z = 0; z < w.length; z++) for (int x = 0; x < W; x++) {
                    int k = z * W + x; if (!w.crate[k] || w.height[k] != World3D.PIT) continue; n++;
                    int base = w.crateBase(k), top = base + w.crateCount(k); boolean hit = false;
                    for (int c = Math.max(0, z - 1); c <= z + 1; c++) for (int q = Math.max(0, x - 1); q <= Math.min(W - 1, x + 1); q++) { int h = w.height[c * W + q]; hit |= h != World3D.PIT && h <= top + 0.2f && h + 1.25f >= base; }
                    if (hit) b.append(" (").append(x).append(' ').append(z).append(')');
                }
            } else {
                Level l = new Game(new MemorySave(), id).level; int G = l.surfaceH - 2;
                for (int x = 1; x < l.w - 1; x++) for (int y = 1; y < l.h - 1; y++) {
                    if (!Level.crate(l.get(x, y))) continue; boolean open = true;
                    for (int q = y + 1; q < l.h; q++) if (l.solid(x, q) || l.slope(x, q)) open = false; if (!open) continue; n++;
                    for (int d = -1; d <= 1; d += 2) if (l.solid(x + d, y) && !Level.crate(l.get(x + d, y)) && l.get(x + d, y) != Level.CRUMBLE && !l.solid(x + d, y - 1)) { b.append(" (").append(x).append(' ').append(y).append(')'); break; }
                }
            }
            seen += n; if (b.length() > 0) bad++;
            if (n > 0) System.out.println((b.length() == 0 ? "OK   " : "FALLITO ") + "livello " + (Levels.slot(id) + 1) + " [" + id + "]: " + n + " casse sospese, tutte fuori dalla giravolta di chi sta a terra" + (b.length() == 0 ? "" : ", tranne" + b));
        }
        System.out.println(bad == 0 ? "TUTTO OK (" + seen + " casse)" : bad + " FALLITI"); if (bad > 0) System.exit(1);
    }
}
