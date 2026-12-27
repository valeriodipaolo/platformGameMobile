import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

import java.util.*;

/** Per 25 secondi si guarda dove passa ogni nemico: mai dentro un rilievo (colpirebbe senza farsi vedere), mai a terra sul vuoto. */
public class CheckBuried {
    /** Un ponte di corda non è terreno: ci si passa anche sotto. */
    static boolean onSpan(World3D w, float z) { for (Span s : w.spans) if (z > s.za - 0.5f && z < s.zb + 0.5f) return true; return false; }

    public static void main(String[] a) {
        int bad = 0, n = 0;
        for (int id : Levels.ORDER) {
            if (Levels.mini(id)) continue;      // i minigiochi li prova CheckMini
            if (!Levels.is3D(id)) continue;
            World3D w = new World3D(new MemorySave(), id);
            if (w.enemies.isEmpty()) continue;
            Set<Enemy3> told = Collections.newSetFromMap(new IdentityHashMap<Enemy3, Boolean>());
            // il robot fa il giro del livello, sospeso in alto e intoccabile: i nemici si muovono solo quando è vicino
            for (float z = 4; z < w.length - 4; z += 12) for (int f = 0; f < 90; f++) {
                w.pz = z; w.px = 0; w.py = 30f; w.vy = 0; w.hp = 3; w.invuln = 9f; if (!Float.isNaN(w.fireZ)) w.fireZ = z - 30f;
                w.setInput(0, 0, false, false); w.update(1f / 60f);
                if (f % 3 != 0) continue;
                for (Enemy3 e : w.enemies) {
                    if (e.dead || e.flung || e.flatTime > 0 || told.contains(e) || e.type == Enemy3.LAPILLO || e.type == Enemy3.STAR || e.type == Enemy3.EAGLE || e.type == Enemy3.WHIRL && w.open) continue;      // il tornado è aria, l'aquila sorvola
                    int x = (int) Math.floor(e.x + w.W / 2f), zz = (int) Math.floor(e.z);
                    if (x < 0 || x >= w.W || zz < 0 || zz >= w.length || onSpan(w, e.z)) continue;
                    n++;
                    int h = w.cell(x, zz);
                    String why = h != World3D.PIT && h < 90 && e.y < h - 0.35f ? "dentro il rilievo (quota " + e.y + ", terreno " + h + ")"
                            : h == World3D.PIT && !e.flies() && e.type != Enemy3.SUNNY && e.type != Enemy3.STORM && w.rafts.isEmpty() ? "sul vuoto" : null;
                    if (why != null) { told.add(e); bad++; System.out.println("FALLITO " + Levels.title(id) + " (id " + id + "): nemico " + e.type + " aspetto " + e.skin + " a z " + e.z + " x " + e.x + " " + why); }
                }
            }
        }
        System.out.println(bad == 0 ? "TUTTO OK (" + n + " posizioni)" : bad + " FALLITI");
        if (bad > 0) System.exit(1);
    }
}
