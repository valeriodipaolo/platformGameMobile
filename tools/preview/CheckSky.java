import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;
import java.util.*;

/**
 * Robot per i percorsi irregolari del cielo (LevelSky): cerca la strada tra le caselle (cammino, salto, doppio salto, dischi che lanciano,
 * zolle che cedono) e la esegue con i comandi veri. Non conta i colpi dei nemici, ma le cadute. Prova anche il gettone.
 */
public class CheckSky {
    static int bad = 0;
    static void ok(boolean c, String s) { System.out.println((c ? "OK   " : "FALLITO ") + s); if (!c) bad++; }

    static final int W = 5;
    static boolean raft(World3D w, int x, int z) { for (float[] r : w.rafts) if ((int) r[0] == x && (int) r[1] == z) return true; return false; }
    static boolean pad(World3D w, int x, int z) { for (float[] q : w.springs) if ((int) Math.floor(q[0] + 2.5f) == x && (int) Math.floor(q[1]) == z) return true; return false; }
    /** quota su cui si sta in piedi, o -99 */
    static int st(World3D w, int x, int z) {
        if (x < 0 || x >= W || z < 0 || z >= w.length) return -99;
        if (raft(w, x, z)) return 0;
        int h = w.height[z * W + x];
        if (h == World3D.PIT) return -99;
        return h + (w.crate[z * W + x] ? 1 : 0);
    }

    /** Prossima mossa verso la riga (o la casella) d'arrivo: {x, z, tipo} con tipo 0 cammina, 1 salto, 2 doppio, 3 disco. */
    static int[] plan(World3D w, int sx, int sz, int gx, int gz) {
        int n = w.length * W;
        float[] d = new float[n]; int[] pv = new int[n]; byte[] how = new byte[n];
        Arrays.fill(d, 1e9f); Arrays.fill(pv, -1);
        PriorityQueue<float[]> q = new PriorityQueue<float[]>(64, new Comparator<float[]>() { public int compare(float[] a, float[] b) { return Float.compare(a[0], b[0]); } });
        int s = sz * W + sx;
        d[s] = 0; q.add(new float[] {0, s});
        int goal = -1;
        while (!q.isEmpty()) {
            float[] t = q.poll(); int u = (int) t[1];
            if (t[0] > d[u]) continue;
            int x = u % W, z = u / W, h = st(w, x, z);
            if (gx < 0 ? z >= gz : z == gz && x == gx) { goal = u; break; }
            if (z > sz + 45) { goal = u; break; }
            if (pad(w, x, z)) {
                for (int dz = 9; dz <= 12; dz++) for (int dx = -1; dx <= 1; dx++) { int h2 = st(w, x + dx, z + dz); if (h2 >= 0) rel(q, d, pv, how, u, x + dx, z + dz, t[0] + 8 + Math.abs(dx) + Math.abs(dz - 10), 3); }
                continue;
            }
            for (int dz = -1; dz <= 5; dz++) for (int dx = -4; dx <= 4; dx++) {
                if (dx == 0 && dz == 0) continue;
                int h2 = st(w, x + dx, z + dz);
                if (h2 < 0) continue;
                int far = Math.max(Math.abs(dx), Math.abs(dz)), up = h2 - Math.max(h, 0);
                boolean edge = true, wall = false;                               // cosa c'è in mezzo
                int m = 0;
                for (int k = 1; k < far * 3; k++) { float a = k / (far * 3f); int hx = (int) Math.floor(x + 0.5f + dx * a), hz = (int) Math.floor(z + 0.5f + dz * a); int hm = st(w, hx, hz); if (hm < 0) m++; if (hm > Math.max(h, h2)) wall = true; }
                if (dx != 0 && dz != 0 && far == 1) { if (st(w, x + dx, z) < 0 || st(w, x, z + dz) < 0) m++; if (st(w, x + dx, z) > Math.max(h, h2) || st(w, x, z + dz) > Math.max(h, h2)) wall = true; }
                if (wall) continue;
                float c = raft(w, x + dx, z + dz) ? 2.5f : 0f;
                if (far == 1 && up <= 0 && m == 0) rel(q, d, pv, how, u, x + dx, z + dz, t[0] + c + (dx != 0 && dz != 0 ? 1.4f : 1f), 0);
                else if (up <= 1 && Math.hypot(dx, dz) <= 3.3f) rel(q, d, pv, how, u, x + dx, z + dz, t[0] + c + 2f + 1.2f * (float) Math.hypot(dx, dz), 1);
                else if (up <= 2 && Math.hypot(dx, dz) <= 5.1f) rel(q, d, pv, how, u, x + dx, z + dz, t[0] + c + 5f + 1.5f * (float) Math.hypot(dx, dz), 2);
            }
        }
        if (goal < 0) return null;
        int c = goal;
        while (pv[c] >= 0 && pv[c] != s) c = pv[c];
        return new int[] {c % W, c / W, how[c]};
    }

    static void rel(PriorityQueue<float[]> q, float[] d, int[] pv, byte[] how, int u, int x, int z, float c, int k) {
        int v = z * W + x;
        if (c < d[v] - 1e-4f) { d[v] = c; pv[v] = u; how[v] = (byte) k; q.add(new float[] {c, v}); }
    }

    static boolean run(int id, int gx, int gz, String what) {
        World3D b = new World3D(new MemorySave(), id);
        int lives0 = b.lives, sx = -1, sz = -1;
        int[] mv = null; boolean air = false, second = false, coin = gx < 0; float t = 0, lastZ = 0, still = 0; int prevGem = 0;
        List<Integer> falls = new ArrayList<Integer>();
        while (t < 400) {
            t += 1f / 60f; b.hp = 99; b.invuln = 5f;
            if (b.state != World3D.PLAYING) { b.setInput(0, 0, false, false); int l = b.lives; b.update(1f / 60f); mv = null; if (b.state == World3D.WON) break; continue; }
            int x = Math.max(0, Math.min(4, (int) Math.floor(b.px + 2.5f))), z = (int) Math.floor(b.pz);
            if (!coin && b.coinOwned) coin = true;
            boolean jump = false; float jx = 0, jy = 0;
            if (b.onGround) {
                int cx = x, cz = z;
                if (st(b, x, z) < 0) {                                           // in piedi sul ciglio: vale la casella solida più vicina
                    float best = 9; for (int ax = x - 1; ax <= x + 1; ax++) for (int az = z - 1; az <= z + 1; az++) if (st(b, ax, az) >= 0) { float q = (float) Math.hypot(ax - 2f - b.px, az + 0.5f - b.pz); if (q < best) { best = q; cx = ax; cz = az; } }
                }
                mv = coin ? plan(b, cx, cz, -1, b.flagZ + 4) : plan(b, cx, cz, gx, gz);
                if (mv == null) { System.out.println("     nessuna strada da x " + cx + " z " + cz); break; }
                sx = cx; sz = cz; air = false; second = false;
                float tx = mv[0] - 2f, tz = mv[1] + 0.5f, dx = tx - b.px, dz = tz - b.pz, l = (float) Math.hypot(dx, dz);
                if (mv[2] == 0) { float k = Math.min(1f, l * 2.5f) / Math.max(0.01f, l); jx = dx * k; jy = dz * k; if (l < 0.12f) { jx = 0; jy = 1; } }
                else if (mv[2] == 3) { jx = 0; jy = 1; }
                else {                                                          // salto: parte dal ciglio, nella direzione della casella d'arrivo
                    float ux = dx / l, uz = dz / l;
                    jx = ux; jy = uz;
                    boolean wait = false;
                    for (float[] r : b.rafts) if ((int) r[0] == mv[0] && (int) r[1] == mv[1] && r[2] >= 0) wait = !raft(b, cx, cz);      // la zolla è giù: si aspetta che risalga
                    boolean brink = b.cell((int) Math.floor(b.px + ux * 0.32f + 2.5f), (int) Math.floor(b.pz + uz * 0.32f)) == World3D.PIT || b.topAt(b.px + ux * 0.5f, b.pz + uz * 0.5f) > b.py + 0.3f || Math.hypot(b.px - (cx - 2f), b.pz - (cz + 0.5f)) > 0.42f && ux * (b.px - (cx - 2f)) + uz * (b.pz - cz - 0.5f) > 0.3f;
                    if (wait) { jx = (cx - 2f - b.px) * 2f; jy = (cz + 0.5f - b.pz) * 2f; }
                    else if (brink || raft(b, cx, cz)) jump = true;
                }
            } else if (mv != null) {
                if (b.vy > 13f && pad(b, x, z) && mv[1] <= z) { int[] m2 = coin ? plan(b, x, z, -1, b.flagZ + 4) : plan(b, x, z, gx, gz); if (m2 != null) { mv = m2; second = false; air = false; } }
                float tx = mv[0] - 2f, tz = mv[1] + 0.5f, dx = tx - b.px, dz = tz - b.pz, l = (float) Math.hypot(dx, dz);
                if (mv[2] == 3 && b.vy > 0 && b.py > 3f) l = l;
                float k = Math.min(1f, l * 2.2f) / Math.max(0.01f, l);
                jx = dx * k; jy = dz * k;
                int th = Math.max(0, st(b, mv[0], mv[1]));
                if (mv[2] == 3) {
                    if (!second && b.vy < -4f && dz > 1.0f) { second = true; air = true; jump = true; }     // premere prima toglierebbe la spinta del disco
                    else jump = air && b.vy > 0;
                } else if (mv[2] == 2) {
                    if (!second && b.vy < 1.0f) { second = true; jump = true; air = true; }
                    else jump = b.vy > 0 && (air || b.vy > 1.4f);
                } else if (mv[2] == 1) {
                    jump = b.vy > 0 && l > 0.9f;
                    if (!second && b.vy < -1f && l > 1.1f && b.py < th + 1.1f) { second = true; jump = true; }      // corto: si rimedia col doppio salto
                }
            }
            b.setInput(Math.max(-1, Math.min(1, jx)), Math.max(-1, Math.min(1, jy)), jump, false);
            if (System.getProperty("tr") != null && Math.abs(b.pz - Float.parseFloat(System.getProperty("tr"))) < 8 && ((int) (t * 60)) % 6 == 0) System.out.printf("   z %.2f x %.2f y %.2f vy %.1f suolo %b mossa %s salto %b%n", b.pz, b.px, b.py, b.vy, b.onGround, mv == null ? "-" : mv[0] + "," + mv[1] + "/" + mv[2], jump);
            int l0 = b.lives;
            b.update(1f / 60f);
            if (b.lives < l0) { falls.add((int) b.pz); if (falls.size() > 12) break; }
            if (Math.abs(b.pz - lastZ) > 0.02f) { still = 0; lastZ = b.pz; } else if ((still += 1f / 60f) > 9f) { System.out.println("     fermo a z " + b.pz + " x " + b.px + " mossa " + (mv == null ? "-" : mv[0] + "," + mv[1] + "/" + mv[2])); break; }
        }
        System.out.printf("     livello %d (%s): z %.1f, %.0f s, gemme %d/%d, cadute %s, gettone %b%n", id, what, b.pz, t, b.gems, b.gemTotal, falls, b.coinOwned);
        boolean won = b.state == World3D.WON;
        return won && falls.size() <= 2 && (gx < 0 || b.coinOwned);
    }

    public static void main(String[] a) {
        ok(run(12, -1, 0, "percorso"), "livello 12: il robot arriva al tempio senza cadere");
        World3D w = new World3D(new MemorySave(), 12);
        ok(run(12, (int) Math.floor(w.coin[0] + 2.5f), (int) Math.floor(w.coin[2]), "gettone"), "livello 12: il robot prende il gettone e poi arriva al tempio");
        ok(w.gemTotal >= 100, "livello 12: almeno cento gemme (" + w.gemTotal + ")");
        // temporali e meteore: nuvole alte e intoccabili, fulmini e schianti che fanno male solo dove cadono
        int st = 0, low = 0, stars = 0, hit = 0;
        for (Enemy3 e : w.enemies) {
            if (e.type == Enemy3.STORM) { st++; if (e.y - Math.max(0f, w.topAt(e.x, e.z)) < 4.5f) low++; }
            if (e.type == Enemy3.STAR) { if (w.cell(2, (int) Math.floor(e.z)) == World3D.PIT) continue; stars++; if (w.starHit(e, new float[2])) hit++; else System.out.println("     meteora nel vuoto a z " + e.z); }
        }
        ok(low == 0, "temporali alti almeno 4,5 m sopra il sentiero (" + st + ")");
        ok(hit == stars, "tutte le meteore si schiantano sul sentiero, nessuna attraversa il terreno (" + hit + " su " + stars + ")");
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        System.exit(bad == 0 ? 0 : 1);
    }
}
