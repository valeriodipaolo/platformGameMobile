import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.World3D;
import java.util.*;

/**
 * Dove si è inseguiti (fuoco, sciame) le casse si devono poter prendere tutte, senza fermarsi più di quanto conceda chi insegue. Si fa il conto passando una volta sola:
 * ogni cassa costa un rimbalzo, correndo si riprende vantaggio, e il vantaggio non deve mai scendere sotto un terzo di quello massimo.
 */
public class CheckChase {
    static final float BOUNCE = 0.75f;
    public static void main(String[] a) {
        int bad = 0;
        for (int id : Levels.ORDER) {
            if (Levels.mini(id)) continue;      // i minigiochi li prova CheckMini
            if (Levels.trial(id) || !Levels.crates(id)) continue;
            float[][] zones; int len; int[] n; float hive = Float.NaN, run;
            if (Levels.NAMES[id].contains("3D")) {
                World3D w = new World3D(new MemorySave(), id); if (w.crate == null) continue;
                zones = w.fireZones; hive = w.hiveZ; len = w.length; n = new int[len]; run = 6.5f;
                for (int z = 0; z < len; z++) for (int x = 0; x < w.W; x++) if (w.crate[z * w.W + x]) n[z] += w.crateCount(z * w.W + x);
            } else {
                Level l = new Game(new MemorySave(), id).level; zones = l.fireZones; len = l.w; n = new int[len]; run = 7f;
                for (int x = 0; x < len; x++) for (int y = 0; y < Math.min(l.h, l.surfaceH); y++) if (Level.crate(l.get(x, y))) n[x]++;
            }
            if (zones.length == 0) continue;
            float lead = 99f, worst = 9f; int at = -1, tot = 0; StringBuilder s = new StringBuilder();
            for (int z = 0; z < len; z++) {
                float v = 0f, gap = 0f; for (float[] q : zones) if (z >= q[0]) { v = q[1]; gap = q.length > 2 ? q[2] : 1e9f; }
                if (v == 0f || !Float.isNaN(hive) && z < hive) { lead = Float.isNaN(hive) ? 99f : 4.5f; continue; }
                lead = Math.min(lead + 1f, gap) - v * (1f / run + n[z] * BOUNCE); tot += n[z];
                if (!Float.isNaN(hive) && z < hive + 6f) continue;                 // il nido è appena caduto: lo sciame parte vicino apposta
                if (lead / gap < worst) { worst = lead / gap; at = z; }
                if (lead < Math.min(5f, gap / 3f) && n[z] > 0) s.append(" ").append(z).append(":").append(Math.round(lead));
            }
            boolean ok = worst >= 1f / 3f; if (!ok) bad++;
            System.out.println((ok ? "OK   " : "FALLITO ") + "livello " + (Levels.slot(id) + 1) + " [" + id + "]: inseguiti, " + tot + " casse da prendere al volo; vantaggio minimo " + Math.round(100 * worst) + "% alla riga " + at + s);
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); if (bad > 0) System.exit(1);
    }
}
