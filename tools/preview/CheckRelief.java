import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

/**
 * Controlli sui dislivelli:
 * <ul>
 *   <li>2D: nessuna scalinata a zig-zag (pendio, uno o due passi in piano, pendio nello stesso verso): le rampe sono continue;</li>
 *   <li>2D: nessun nemico che cammina resta incastrato (fermo a girarsi su se stesso, per esempio in fondo a un pendio);</li>
 *   <li>3D: mai un burrone dopo un'altura dei dossi: nel tratto prima di ogni vuoto il terreno non risale (24 m a piedi, 45 m
 *       col carrello o di corsa, dove basta un binario interrotto).</li>
 * </ul>
 */
public class CheckRelief {
    static int fails;

    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) fails++; }

    static int surf(Level lv, int x) { for (int y = 0; y < lv.h; y++) if (lv.get(x, y) == Level.GROUND || lv.slope(x, y)) return y; return -1; }

    static void zigzag(int id) {
        Level lv = new Game(new MemorySave(), id).level;
        StringBuilder where = new StringBuilder();
        for (int x = 0; x < lv.w - 4; x++) {
            int sy = surf(lv, x);
            if (sy < 0 || !lv.slope(x, sy)) continue;
            char c = lv.get(x, sy);
            for (int k = 2; k <= 3; k++) {
                int y2 = surf(lv, x + k);
                if (y2 < 0 || lv.get(x + k, y2) != c || Math.abs(y2 - sy) != 1) continue;
                boolean flat = true;
                for (int m = 1; m < k; m++) if (lv.slope(x + m, surf(lv, x + m))) flat = false;
                if (flat) where.append(' ').append(x);
            }
        }
        ok(where.length() == 0, "livello 2D " + id + ": nessuna scalinata a zig-zag" + where);
    }

    static void walkers(int id) {
        Game g = new Game(new MemorySave(), id); g.viewW = 27;
        float sx = g.player.x, sy = g.player.y;
        java.util.List<Enemy> es = new java.util.ArrayList<Enemy>(g.enemies);
        int n = es.size(), stuck = 0;
        float[] mn = new float[n], mx = new float[n], last = new float[n];
        int[] flips = new int[n];
        for (int i = 0; i < n; i++) { mn[i] = 1e9f; mx[i] = -1e9f; last[i] = es.get(i).dir; }
        for (int f = 0; f < 60 * 30; f++) {
            for (Enemy e : es) e.active = true;
            g.player.x = sx; g.player.y = sy; g.player.vx = g.player.vy = 0; g.invuln = 99;
            g.setInput(false, false, false, false); g.update(1 / 60f); g.hp = 3; g.state = Game.PLAYING;
            if (f < 60 * 20) continue;                                   // gli ultimi dieci secondi
            for (int i = 0; i < n; i++) {
                Enemy e = es.get(i);
                mn[i] = Math.min(mn[i], e.x); mx[i] = Math.max(mx[i], e.x);
                if (e.dir != last[i]) { flips[i]++; last[i] = e.dir; }
            }
        }
        StringBuilder where = new StringBuilder();
        for (int i = 0; i < n; i++) {
            Enemy e = es.get(i);
            int t = e.type;
            boolean walker = t == Enemy.BEETLE || t == Enemy.HOG || t == Enemy.SNAIL || t == Enemy.PENGUIN || t == Enemy.WHIRL;
            if (walker && !e.dead && mx[i] - mn[i] < 1.5f && flips[i] > 6) { stuck++; where.append(String.format(" %.1f", e.x)); }
        }
        ok(stuck == 0, "livello 2D " + id + ": nessun nemico incastrato" + where);
    }

    /**
     * Estate rifatta: i dossi ci sono, ma dall'occhio della camera ogni vuoto si deve vedere con anticipo (10 m a piedi, 18 col carrello):
     * la linea dall'occhio fin dentro il vuoto non tocca il terreno che sta in mezzo.
     */
    static void seen(World3D w, Scene3D sc, int lv) {
        StringBuilder where = new StringBuilder(); boolean prev = false;
        for (int z = 6; z < w.flagZ; z++) {
            boolean cart = false;
            for (float[] c : w.carts) if (z >= c[0] - 4 && z <= c[1] + 4) cart = true;
            boolean pit = false; int lane = 0;
            for (int x = -1; x <= 1; x++) if (w.topAt(x, z + 0.5f) < -500f) { pit = true; lane = x; }
            for (int k = Math.max(0, z - 5) * w.W; pit && k < (z + 1) * w.W; k++) if (w.crate != null && w.crate[k] && w.height[k] == World3D.PIT) pit = false;      // il vuoto fra due casse sospese
            if (pit && !prev) {
                int e = z; while (e < w.length && e < z + 6 && w.topAt(lane, e + 0.5f) < -500f) e++;
                float far = 0;
                for (float d = 3f; d <= 30f; d += 0.5f) {
                    float p = z - d; if (p < 1f || w.topAt(lane, p) < -500f && w.topAt(0, p) < -500f && !cart) break;
                    float base = Math.max(0f, w.topAt(lane, p)), ez = p - 3.6f, ey = base + 7.2f + sc.bendAt(ez), ty = sc.bendAt(e) - 0.5f; boolean free = true;
                    for (float q = p; q < z && free; q += 0.5f) { float h = w.topAt(lane, q); if (h < -500f) continue; if (h + sc.bendAt(q) > ey + (ty - ey) * (q - ez) / (e - ez)) free = false; }
                    if (!free) break;
                    far = d;
                }
                float need = cart ? 18f : 10f, step = 0f;
                // il ripiano più corto dell'anticipo richiesto conta intero: prima si era in volo o su un altro gradone
                for (float d = 0.5f; d <= need; d += 0.5f) { if (z - d < 1f || w.topAt(lane, z - d) < -500f) break; step = d; }
                if (far < Math.min(need, step) - 1f) where.append(String.format(" z%d (si vede da %.1f m)", z, far));
            }
            prev = pit;
        }
        ok(where.length() == 0, "livello 3D " + lv + ": ogni vuoto si vede con anticipo" + where);
    }

    static void crests(int lv) throws Exception {
        World3D w;
        try { w = new World3D(new MemorySave(), lv); } catch (Exception ex) { return; }
        java.lang.reflect.Method build = Scene3D.class.getDeclaredMethod("build", World3D.class);
        build.setAccessible(true);
        Scene3D sc = new Scene3D();
        build.invoke(sc, w);
        if (w.wood) { seen(w, sc, lv); return; }
        StringBuilder where = new StringBuilder();
        boolean prev = false;
        for (int z = 1; z < w.length; z++) {
            boolean cart = false;
            for (float[] c : w.carts) if (z >= c[0] - 4 && z <= c[1] + 4) cart = true;
            int n = 0;
            for (int x = -1; x <= 1; x++) if (w.topAt(x, z + 0.5f) < -500f) n++;
            boolean pit = n >= (cart ? 1 : 2);
            if (pit && !prev) {
                float d = cart ? 44f : 23f, lowest = 1e9f, rise = 0;
                for (float zz = z - d; zz <= z; zz += 0.5f) { float b = sc.bendAt(zz); lowest = Math.min(lowest, b); rise = Math.max(rise, b - lowest); }
                if (rise > 0.35f) where.append(String.format(" z%d (+%.1f m)", z, rise));
            }
            prev = pit;
        }
        ok(where.length() == 0, "livello 3D " + lv + ": nessun vuoto dopo un'altura" + where);
    }

    public static void main(String[] a) throws Exception {
        for (int id = 1; id <= 33; id += 2) if (!new Game(new MemorySave(), id).level.field) { zigzag(id); walkers(id); }
        for (int lv = 1; lv <= 46; lv++) crests(lv);
        for (int lv = 57; lv <= 59; lv++) crests(lv);
        System.out.println(fails == 0 ? "TUTTO OK" : fails + " controlli falliti");
        System.exit(fails == 0 ? 0 : 1);
    }
}
