import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

/**
 * Livelli 3D: scendendo da una piattaforma alta a una più bassa non c'è mai un fosso nascosto dal bordo; e i massi che rotolano vanno solo in giù, sul
 * terreno, senza passare sul vuoto né dentro le casse.
 */
public class CheckEdges {
    static boolean raft(World3D w, int x, int z) { for (float[] r : w.rafts) if ((int) r[0] == x && (int) r[1] == z) return true; return false; }
    public static void main(String[] a) {
        int bad = 0, rolls = 0;
        for (int id : Levels.ORDER) {
            if (!Levels.is3D(id) || Levels.mini(id)) continue; World3D w = new World3D(new MemorySave(), id); if (w.height == null) continue; int W = w.W, P = World3D.PIT; String where = "";
            for (int z = 1; z < w.length - 1; z++) for (int x = 0; x < W; x++) {
                int h = w.height[(z - 1) * W + x]; if (h == P || h > 90 || w.height[z * W + x] != P) continue;
                int n = 0; boolean r = false; while (z + n < w.length && w.height[(z + n) * W + x] == P) { r |= raft(w, x, z + n); n++; } if (r || z + n >= w.length) continue;
                int low = w.height[(z + n) * W + x]; if (low < h && n - 1.25f * (h - low) < 1f) where += " " + z + "(" + h + ">" + low + ", fosso " + n + ")";
            }
            if (where.length() > 0) { bad++; System.out.println("FALLITO livello " + (Levels.slot(id) + 1) + " (id " + id + "): fossi nascosti a riga" + where); }
            for (float[] s : w.stones) {
                rolls++; int n = (int) s[2]; float px = 0, py = 0, pz = 0, floor = 1e9f; String why = "";
                for (int i = 0; i < n; i++) {
                    float x = s[3 + 3 * i], y = s[4 + 3 * i], z = s[5 + 3 * i]; int c = w.xi(x), q = (int) Math.floor(z); float g = w.topAt(x, z); if (g > -500f) floor = Math.min(floor, g);
                    if (i > 0 && y - py > 0.2f) why = "risale a riga " + z; if (g > -500f && y - 0.42f > g + 0.6f && w.topAt(x, z + 0.8f) < g + 0.5f && y - py > -0.05f) why = "sta per aria a riga " + z;
                    if (i > 40 && i < n - 1 && g < -500f) why = "passa sul vuoto a riga " + z; if (c >= 0 && c < W && w.crate[q * W + c] && w.height[q * W + c] > y - 1.4f) why = "passa in una cassa a riga " + z;
                    for (float[] l : w.loose) if (Math.abs(l[0] - x) < 0.85f && Math.abs(l[2] - z) < 0.85f && Math.abs(l[1] + 0.5f - y) < 0.85f) why = "passa in una cassa a riga " + z;
                    py = y;
                }
                if (why.length() > 0) { bad++; System.out.println("FALLITO livello " + (Levels.slot(id) + 1) + ": un masso " + why); }
            }
        }
        System.out.println(bad == 0 ? "TUTTO OK: niente fossi nascosti, " + rolls + " massi in ordine" : bad + " FALLITI"); if (bad > 0) System.exit(1);
    }
}
