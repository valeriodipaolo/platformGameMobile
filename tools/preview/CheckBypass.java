import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;
import java.util.*;

/**
 * Montagna 3D: una parete da scalare non si aggira. Un esploratore parte ai piedi di ognuna senza poter usare gli appigli: non deve arrivare in cima, e di fianco alla parete non deve potersi
 * infilare in un corridoio (vicolo cieco o scorciatoia che sia).
 */
public class CheckBypass {
    static final float DEEP = 2.2f;
    public static void main(String[] a) throws Exception {
        int bad = 0;
        for (int id : a.length > 0 ? new int[] {Integer.parseInt(a[0])} : new int[] {80, 82, 84}) {
            TreeSet<Integer> walls = new TreeSet<Integer>(); for (float[] c : new World3D(new MemorySave(), id).climbs) walls.add(Math.round(c[4]));
            for (int wall : walls) for (int pow = 0; pow < 2; pow++) {
                Charge.off = pow == 0; World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); w.stones.clear(); w.climbs.clear(); w.loose.clear(); w.coin = null; w.gemsList.clear(); w.coinCrate = -1;
                float top = w.topAt(0, wall + 0.5f), foot = -99f; int s = wall - 1; while (s > wall - 8 && (foot = w.topAt(0, s + 0.5f)) < -90f) s--; if (foot < -90f || top - foot < 3f) continue;
                if (pow == 1 && top - foot < 4.5f) continue;                       // quattro metri si fanno anche col doppio salto: va bene
                w.px = 0; w.pz = s + 0.5f; w.py = foot + 0.05f; for (int i = 0; i < 15; i++) w.update(1 / 60f);
                ArrayDeque<Object[]> q = new ArrayDeque<Object[]>(); Set<Long> seen = new HashSet<Long>(); q.add(Check3N.save(w)); int n = 0; boolean over = false; float deep = 0, dx = 0, dy = 0;
                float[][] dirs = {{0, 1}, {0.7f, 0.7f}, {-0.7f, 0.7f}, {1, 0}, {-1, 0}, {0, -1}};
                while (!q.isEmpty() && n < 60000) {
                    Object[] o = q.poll(); n++;
                    for (float[] d : dirs) for (int j = 0; j < 2; j++) {
                        Check3N.load(w, o); if (j == 1 && !w.onGround && (pow == 0 ? w.vy < 0f : w.vy > 4f)) continue;
                        for (int i = 0; i < 9 && w.state == World3D.PLAYING; i++) { w.setInput(d[0], d[1], j == 1 && (i > 0 || !w.onGround && w.vy > 0), false); w.hp = 3; w.update(1 / 60f); }
                        if (w.state != World3D.PLAYING || w.pz < wall - 14f || w.pz > wall + 45f || Math.abs(w.px) > 13f) continue;
                        if (w.onGround && w.pz > wall && Math.abs(w.px) < 2.5f && w.py > top - 0.5f) over = true;
                        if (w.onGround && w.pz - wall > deep && w.py < top - 0.5f) { deep = w.pz - wall; dx = w.px; dy = w.py; }
                        if (seen.add(Check3N.key(w))) q.add(Check3N.save(w));
                    }
                }
                boolean ok = !over && deep < DEEP; if (!ok) bad++;
                System.out.println((ok ? "OK   " : "FALLITO ") + "livello " + (Levels.slot(id) + 1) + ", parete a riga " + wall + (pow == 1 ? " col doppio salto" : "") + ": " + (over ? "SI AGGIRA; " : "") + "di fianco si entra per " + String.format("%.1f m (x %.1f y %.1f)", deep, dx, dy));
            }
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); if (bad > 0) System.exit(1);
    }
}
