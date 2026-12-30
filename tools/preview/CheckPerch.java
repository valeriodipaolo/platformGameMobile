import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

/** Nei livelli 3D nessun nemico di terra sta sulle casse: si rompono tutte, e nessuno deve restare per aria. */
public class CheckPerch {
    public static void main(String[] a) {
        int bad = 0, seen = 0;
        for (int id : Levels.ORDER) {
            if (!Levels.is3D(id) || Levels.mini(id)) continue;
            int n = new World3D(new MemorySave(), id).enemies.size();
            for (int k = 0; k < n; k++) {
                World3D w = new World3D(new MemorySave(), id); Enemy3 e = w.enemies.get(k); if (e.flies() || e.type == Enemy3.WHIRL || e.type == Enemy3.LAPILLO || w.crate == null) continue;
                seen++; java.util.Arrays.fill(w.crate, false); w.loose.clear(); float over = 1e9f, where = e.z;
                for (int i = 0; i < 150; i++) {
                    w.invuln = 9f; w.px = e.x; w.pz = e.z - 9f; w.py = e.y + 6f; w.vy = 0f; w.setInput(0, 0, false, false); w.update(1 / 60f); if (w.state != World3D.PLAYING) break;
                    float g = w.topAt(e.x, e.z); if (g > -500f) over = Math.min(over, e.y - g);
                }
                if (over < 1e8f && over > 0.35f) { bad++; System.out.printf("FALLITO livello %d (id %d): nemico di tipo %d a riga %.1f resta per aria di %.2f senza le casse%n", Levels.slot(id) + 1, id, e.type, where, over); }
            }
        }
        System.out.println(bad == 0 ? "TUTTO OK: " + seen + " nemici di terra, nessuno appoggiato sulle casse" : bad + " FALLITI"); if (bad > 0) System.exit(1);
    }
}
