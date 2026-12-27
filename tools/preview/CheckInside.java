import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

/** Casse 3D sospese: mai dentro (o a portata di giravolta di) una nuvoletta che cede, mai dentro un isolotto, una roccia o un ponte. E dove il terreno cede niente casse e poche gemme. */
public class CheckInside {
    public static void main(String[] a) {
        int bad = 0;
        for (int id : Levels.ORDER) {
            if (!Levels.is3D(id) || Levels.mini(id) || Levels.trial(id)) continue;
            World3D w = new World3D(new MemorySave(), id); if (w.crate == null) continue; int W = w.W, n = 0; StringBuilder b = new StringBuilder();
            boolean[] raft = new boolean[w.length * W]; for (float[] r : w.rafts) raft[(int) r[1] * W + (int) r[0]] = true;
            for (int k = 0; k < w.crate.length; k++) {
                if (!w.crate[k] || w.height[k] != World3D.PIT) continue; n++; int x = k % W, z = k / W; String why = null;
                for (int c = Math.max(0, z - 1); c <= Math.min(w.length - 1, z + 1); c++) for (int q = Math.max(0, x - 1); q <= Math.min(W - 1, x + 1); q++) if (raft[c * W + q]) why = c == z && q == x ? "nella nuvoletta" : "accanto alla nuvoletta";
                float lo = w.crateBase(k), hi = lo + w.crateCount(k); boolean[] all = w.crate; w.crate = new boolean[all.length];
                for (float dx = 0.1f; dx < 1f; dx += 0.4f) for (float dz = 0.1f; dz < 1f; dz += 0.4f) { float t = w.topAt(x - w.HALF + dx, z + dz); if (t > lo + 0.05f && t < hi + 0.9f) why = "dentro qualcosa alto " + t; }
                w.crate = all;
                if (why != null) b.append(" (" + x + " " + z + " " + why + ")");
            }
            if (b.length() > 0) bad++;
            if (n > 0) System.out.println((b.length() == 0 ? "OK   " : "FALLITO ") + "livello " + (Levels.slot(id) + 1) + " [" + id + "]: " + n + " casse sospese, nessuna conficcata" + (b.length() == 0 ? "" : ", tranne" + b));
            if (w.rafts.isEmpty()) continue;
            int near = 0, box = 0; for (float[] r : w.rafts) { for (float[] g : w.gemsList) if (Math.abs(g[2] - r[1] - 0.5f) < 0.6f && Math.abs(g[0] - (r[0] - w.HALF + 0.5f)) < 0.6f) near++; for (int q = 0; q < W; q++) if (w.crate[(int) r[1] * W + q]) box++; }
            System.out.println("     livello " + (Levels.slot(id) + 1) + ": " + w.rafts.size() + " nuvolette che cedono, gemme sopra " + near + ", casse nella stessa riga " + box + "; gemme in tutto " + w.gemTotal);
            if (box > 0 && (id < 35 || id > 40)) { bad++; System.out.println("FALLITO livello " + (Levels.slot(id) + 1) + ": casse dove il terreno cede"); }
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); System.exit(bad == 0 ? 0 : 1);
    }
}
