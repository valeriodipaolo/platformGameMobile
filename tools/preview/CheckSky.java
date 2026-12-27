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
                for (int dz = 9; dz <= 15; dz++) for (int dx = -1; dx <= 1; dx++) { int h2 = st(w, x + dx, z + dz); if (h2 >= 0) rel(q, d, pv, how, u, x + dx, z + dz, t[0] + 8 + Math.abs(dx) + Math.abs(dz - 10), 3); }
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

    /** Davanti ai piedi il ponte ha un buco? */
    static boolean gapAhead(World3D w) {
        for (Span s : w.spans) if (w.pz > s.za - 0.6f && w.pz < s.zb) return w.footAt(w.px, w.pz + 0.35f, w.py) < -500f;
        return false;
    }

    /** Da un punto d'appoggio si arriva a prendere la gemma g? Prova direzioni e tempi di salto a caso, con la fisica vera. */
    static boolean reach(World3D w, float[] from, float[] g, Random r) {
        for (int k = 0; k < 600; k++) {
            w.px = from[0]; w.py = from[1]; w.pz = from[2]; w.vx = w.vy = w.vz = 0;
            if (from.length == 4) {                                              // parte da un ascensore, in un momento qualsiasi
                float[] top = null; for (float[] l : w.liftTops()) if (l[2] == from[2]) top = l;
                w.py = top[1] + 0.01f; w.vx = w.vy = w.vz = 0; w.state = World3D.PLAYING;
                for (int i = r.nextInt(560); i > 0; i--) { w.invuln = 5f; w.hp = 99; w.setInput(0, 0, false, false); w.update(1f / 60f); }
                if (Math.hypot(w.px - from[0], w.pz - from[2]) > 0.3 || !w.onGround) continue;
                from = new float[] {w.px, w.py, w.pz, 1f};
            }
            w.setInput(0, 0, false, false); w.state = World3D.PLAYING; w.lives = 99;
            for (int i = 0; i < (from.length == 5 ? 30 + r.nextInt(120) : 6); i++) { w.invuln = 5f; w.update(1f / 60f); }
            if (from.length != 5 && !w.onGround && !pad(w, (int) Math.floor(from[0] + 2.5f), (int) Math.floor(from[2]))) continue;
            int j1 = r.nextInt(14), hold = 6 + r.nextInt(24), j2 = j1 + 12 + r.nextInt(22);
            if (k % 4 == 3) j1 = j2 = 999;                                    // un disco lancia da solo: premere salto toglierebbe la spinta
            float aim = 0.35f * (r.nextFloat() - 0.5f);
            for (int i = 0; i < 130 && w.state == World3D.PLAYING; i++) {
                w.invuln = 5f; w.hp = 99;
                float dx = g[0] - w.px, dz = g[2] - w.pz, l = Math.max(0.05f, (float) Math.hypot(dx, dz)), c = (float) Math.cos(aim), s = (float) Math.sin(aim), v = Math.min(1f, l * 2.2f) / l;
                w.setInput((dx * c - dz * s) * v, (dx * s + dz * c) * v, i >= j1 && i < j1 + hold || i >= j2 && i < j2 + 16, false);
                w.update(1f / 60f);
                if (!w.gemsList.contains(g)) return true;
            }
        }
        return false;
    }

    /** Tutte le gemme fuori dal sentiero si prendono, dal sentiero o passando da un appiglio all'altro. */
    static void perches(int id) {
        World3D w = new World3D(new MemorySave(), id);
        w.enemies.clear();
        List<float[]> todo = new ArrayList<float[]>(), at = new ArrayList<float[]>();
        if (id == 50) { w.gemsList.add(w.coin.clone()); for (float[] q : new float[][] {{-12f, 376.6f}, {-17.4f, 386f}}) w.gemsList.add(new float[] {q[0], w.groundUnder(q[0], q[1], 9f) + 0.7f, q[1]}); }                // il gettone fuori dal sentiero si deve raggiungere come una gemma
        for (float[] g : w.gemsList) if (Math.abs(g[0]) > 2.6f) todo.add(g);
        for (int i = 0; i < w.trips(); i++) for (float t = 0; t < 30f; t += 0.2f) { float[] l = w.tripAt(i, t); for (Iterator<float[]> it = todo.iterator(); it.hasNext();) { float[] g = it.next(); if (Math.hypot(g[0] - l[0], g[2] - l[2]) < 0.6 * l[3] && g[1] - l[1] < 1.4f) { it.remove(); w.gemsList.remove(g); } } }      // queste si prendono viaggiando
        for (float[] l : w.liftTops()) for (Iterator<float[]> it = todo.iterator(); it.hasNext();) { float[] g = it.next(); if (Math.hypot(g[0] - l[0], g[2] - l[2]) < 0.1) it.remove(); }
        int tot = todo.size();
        Random r = new Random(4);
        for (float[] l : w.liftTops()) at.add(new float[] {l[0], l[1] + 0.68f, l[2], 1f});          // sulle rocce-ascensore si sale e si aspetta
        for (boolean more = true; more;) {
            more = false;
            for (Iterator<float[]> it = todo.iterator(); it.hasNext();) {
                float[] g = it.next();
                boolean ok = false;
                for (float[] p : at) if (!ok && Math.hypot(p[0] - g[0], p[2] - g[2]) < 11.5f && !w.gemsList.contains(p)) ok = reach(w, p.length > 3 ? p.clone() : new float[] {p[0], p[1] - 0.68f, p[2]}, g, r);
                for (float[] d : w.drafts) if (!ok && Math.hypot(d[0] - g[0], d[1] - g[2]) < 8.5f) ok = reach(w, new float[] {d[0], 0f, d[1], 0f, 0f}, g, r);
                if (w.spans.size() > 0) for (Span s : w.spans) s.reset2();
                for (int dz = -5; dz <= 5 && !ok; dz++) for (int x = 0; x < 5 && !ok; x += 4) { int z = (int) g[2] + dz; int h = st(w, x, z), hx = h < 0 ? (x == 0 ? 1 : 3) : x; h = st(w, hx, z); if (h >= 0 && Math.hypot(hx - 2f - g[0], dz) < 8) ok = reach(w, new float[] {hx - 2f, h + 0.02f, z + 0.5f}, g, r); }
                if (System.getProperty("pr") != null && g[2] > 160 && g[2] < 180) System.out.printf("   prova %.1f %.1f %.1f -> %b (appigli %d)%n", g[0], g[1], g[2], ok, at.size());
                if (ok) { at.add(g); it.remove(); more = true; }
            }
        }
        int up = 0;
        for (float[] l : w.liftTops()) {                                            // dal sentiero si sale sull'ascensore quando è in basso
            boolean ok = false;
            for (int k = 0; k < 500 && !ok; k++) {
                int z = (int) l[2] - 3 + r.nextInt(6), x = l[0] < 0 ? r.nextInt(2) : 4 - r.nextInt(2);
                if (st(w, x, z) < 0) continue;
                w.state = World3D.PLAYING; w.lives = 99; w.px = x - 2f; w.py = st(w, x, z) + 0.02f; w.pz = z + 0.5f; w.vx = w.vy = w.vz = 0;
                for (int i = r.nextInt(500); i > 0; i--) { w.invuln = 5f; w.setInput(0, 0, false, false); w.update(1f / 60f); }
                int j2 = 14 + r.nextInt(24);
                for (int i = 0; i < 100 && w.state == World3D.PLAYING; i++) {
                    float dx = l[0] - w.px, dz = l[2] - w.pz, q = Math.max(0.05f, (float) Math.hypot(dx, dz)), v = Math.min(1f, q * 2.2f) / q;
                    w.invuln = 5f; w.setInput(dx * v, dz * v, i < 10 || i > j2 && i < j2 + 12, false); w.update(1f / 60f);
                }
                if (w.state == World3D.PLAYING && w.onGround && Math.hypot(w.px - l[0], w.pz - l[2]) < 0.6) ok = true;
            }
            if (ok) up++; else System.out.println("     ascensore irraggiungibile a z " + l[2]);
        }
        ok(up == w.liftTops().size(), "livello " + id + ": sulle rocce-ascensore si sale dal sentiero (" + up + ")");
        for (float[] g : todo) System.out.printf("     non raggiunta: x %.1f y %.1f z %.1f%n", g[0], g[1], g[2]);
        ok(todo.isEmpty(), "livello " + id + ": le gemme fuori dal sentiero si raggiungono tutte (" + (tot - todo.size()) + " su " + tot + ")");
    }

    /** Camminando di lato si esce dal sentiero e si cade; mai un muro invisibile, mai un punto da cui non si esce. */
    static void edges(int id) {
        int fell = 0, stuck = 0, wall = 0, n = 0, cliff = 0;
        World3D w = new World3D(new MemorySave(), id);
        w.enemies.clear();
        for (int z = 4; z < w.flagZ - 6; z += 3) for (int sd = -1; sd <= 1; sd += 2) {
            int h = st(w, sd < 0 ? 0 : 4, z);
            if (h < 0) continue;
            n++;
            w.px = sd * 2f; w.py = h + 0.02f; w.pz = z + 0.5f; w.state = World3D.PLAYING; w.lives = 99; w.vx = w.vy = w.vz = 0;
            float best = 0; int i = 0;
            for (; i < 420 && w.state == World3D.PLAYING; i++) { w.invuln = 5f; w.hp = 99; w.setInput(sd, 0, i % 50 < 14, false); w.update(1f / 60f); best = Math.max(best, Math.abs(w.px)); }
            boolean near = false; for (float[] c : w.cliffs) if (c[2] == sd && z > c[0] - 9 && z < c[1] + 9) near = true;
            if (w.state != World3D.PLAYING) fell++; else if (near) cliff++; else { stuck++; System.out.printf("     fermo a x %.1f y %.1f z %.1f (da z %d)%n", w.px, w.py, w.pz, z); }
            if (best < 2.9f && !near) { wall++; System.out.println("     muro invisibile a z " + z + " lato " + sd); }
        }
        System.out.println("     livello " + id + ": " + n + " uscite di lato, " + fell + " cadute, " + cliff + " fermate da una parete");
        ok(wall == 0, "livello " + id + ": dal sentiero si esce ovunque");
        ok(stuck <= n / 12, "livello " + id + ": oltre il bordo si cade (" + stuck + " fermi)");
    }

    /** Le gemme nelle correnti si prendono partendo dal sentiero: si salta dentro e con la giravolta si scende alla quota giusta. */
    static void draftGems(int id) {
        World3D w = new World3D(new MemorySave(), id);
        w.enemies.clear();
        Random r = new Random(3);
        for (float[] d : w.drafts) for (int k = 0; k < 3; k++) {
            final float gy = 1.2f + 2.2f * k;
            int got = 0, n = 40, plain = 0;
            for (int t = 0; t < 2 * n; t++) {
                w.gemsList.clear(); float[] g = {d[0], gy, d[1]}; w.gemsList.add(g); w.state = World3D.PLAYING; w.lives = 99;
                int z = (int) d[1] - 2 + r.nextInt(5), x = 0; while (x < 4 && st(w, x, z) < 0) x++;
                if (Math.abs(d[0]) < 2.5f) { x = 1 + r.nextInt(3); z = (int) (d[1] - d[4]) - 1; while (st(w, x, z) < 0) z--; }      // corrente in mezzo alla strada: si parte dall'orlo
                w.px = x - 2f; w.py = Math.max(0, st(w, x, z)) + 0.02f; w.pz = z + 0.5f; w.vx = w.vy = w.vz = 0;
                boolean chain = true; for (int q = (int) (d[1] - d[4]) - 5; q < d[1]; q++) for (int c = 0; c < 5; c++) if (st(w, c, q) >= 0) chain = false;
                if (chain) { float[] p = w.drafts.get(w.drafts.indexOf(d) - 1); w.px = p[0]; w.pz = p[1]; w.py = p[3] - 0.6f; }      // in mezzo al vuoto: ci si arriva dalla corrente di prima
                boolean spin = false; int wait = 0;
                for (int i = 0; i < 600 && w.state == World3D.PLAYING && w.gemsList.contains(g); i++) {
                    w.hp = 99; w.invuln = 5f;
                    float dx = g[0] - w.px, dz = g[2] - w.pz, l = Math.max(0.05f, (float) Math.hypot(dx, dz)), v = Math.min(1f, l * 2f) / l;
                    if (spin && !w.spinning() && wait == 0) { spin = false; wait = 26; }                     // finita la giravolta si lascia il tasto e lo si ripreme
                    if (wait > 0) wait--; else if (i > 20 && w.py + 0.6f > g[1] + 0.5f && (Math.abs(w.px) > 2.6f || Math.abs(d[0]) < 2.5f && !w.onGround)) spin = true; else { if (spin) wait = 10; spin = false; }      // come farebbe una persona: è sopra la gemma, gira; è sotto, lascia; un attimo di ritardo
                    w.setInput(dx * v, dz * v, i > 3 && i < 24, spin && t < n);
                    w.update(1f / 60f);
                }
                if (!w.gemsList.contains(g)) { if (t < n) got++; else plain++; }
            }
            ok(got >= n * 0.9f, "livello " + id + ", " + String.format("corrente a z %.0f: la gemma a quota %.1f si prende dal sentiero con la giravolta (%d volte su %d; senza %d)", d[1], gy, got, n, plain));
        }
    }

    /** Tornado, aquila, ponte e comandi: fanno quello che devono, e se ne esce giocando. */
    static void hazards(int id) {
        // da fermi nessuno sposta il robot (niente vento, niente calamita di corsia), se non c'è un tornado vicino
        World3D w = new World3D(new MemorySave(), id);
        w.enemies.clear();
        int moved = 0;
        for (int z = 3; z < w.flagZ - 4; z += 3) for (int x = 0; x < 5; x++) {
            int h = st(w, x, z);
            boolean box = false; for (int k = (z - 1) * 5; k < (z + 2) * 5; k++) box |= w.crate[k];      // sulle casse si rimbalza
            if (box) continue;
            if (h < 0 || pad(w, x, z) || raft(w, x, z) || st(w, x, z - 1) != h || st(w, x, z + 1) != h || w.look[z * 5 + x] != 0) continue;
            w.px = x - 2f + 0.27f; w.py = h + 0.02f; w.pz = z + 0.5f; w.vx = w.vz = 0;
            for (int i = 0; i < 90; i++) { w.setInput(0, 0, false, false); w.hp = 99; w.update(1f / 60f); }
            if (Math.abs(w.px - (x - 2f + 0.27f)) > 0.02f || Math.abs(w.pz - z - 0.5f) > 0.02f) moved++;
        }
        ok(moved == 0, "livello " + id + ", fermo sta fermo: niente vento e niente scivolamenti (" + moved + " punti)");
        ok(w.winds.isEmpty() && new World3D(new MemorySave(), 52).winds.isEmpty() && new World3D(new MemorySave(), 54).winds.isEmpty(), "nessuna raffica nei livelli del cielo a piedi");

        // tornado: tira chi sta fermo, chi corre via se ne libera; giravolta e salto non gli fanno niente
        int caught = 0, free = 0, tw = 0, alive = 0;
        for (int k = 0; k < 2; k++) {
            w = new World3D(new MemorySave(), id);
            for (int i = w.enemies.size() - 1; i >= 0; i--) if (w.enemies.get(i).type != Enemy3.WHIRL) w.enemies.remove(i);
            for (int q = 0; q < w.enemies.size(); q++) {
                Enemy3 e = w.enemies.get(q);
                tw += k == 0 ? 1 : 0;
                w.state = World3D.PLAYING; w.hp = 99; w.invuln = 0;
                w.px = 0; w.pz = e.lo - 1.5f; w.py = Math.max(0, w.topAt(0, w.pz)) + 0.02f; w.vx = w.vz = 0;
                e.z = e.lo + 0.5f; e.dir = -1;
                int hp = w.hp; float zmin = 99;
                for (int i = 0; i < 260; i++) { w.setInput(0, k == 0 || id == 52 && w.pz < e.lo - 7.6f ? 0 : -1, false, i % 40 < 20); w.update(1f / 60f); }
                if (w.hp < hp) caught++;
                if (k == 1 && w.hp == hp) free++;
                if (!e.dead && !e.flung) alive++;
            }
        }
        ok(caught >= tw, "livello " + id + ", tornado: chi resta lì viene preso (" + caught + " su " + tw + ")");
        ok(free == tw, "livello " + id + ", tornado: correndo via se ne esce (" + free + " su " + tw + ")");
        ok((tw > 0 || w.wood) && alive == 2 * tw, "livello " + id + ", tornado: la giravolta non gli fa niente");

        // aquila: colpisce chi resta fermo, manca chi si sposta di lato quando scende; dall'alto la si abbatte
        int hit = 0, miss = 0, n = 0;
        for (int k = 0; k < 2; k++) {
            World3D v = new World3D(new MemorySave(), id);
            for (int q = 0; q < v.enemies.size(); q++) {
                if (v.enemies.get(q).type != Enemy3.EAGLE) continue;
                w = new World3D(new MemorySave(), id);
                Enemy3 e = w.enemies.get(q);
                w.enemies.clear(); w.enemies.add(e);
                n += k == 0 ? 1 : 0;
                int ride = -1;                                                  // sopra un tratto coi massi che viaggiano: ci si fa trovare lì
                for (int i = 0; i < w.trips(); i++) if (Math.abs(w.tripAt(i, 0f)[2] - e.z0) < 25f && st(w, 2, (int) e.z0) < 0 && st(w, 2, (int) e.z0 - 6) < 0) ride = i;
                int zz = (int) e.z0 - 2; while (st(w, 2, zz) < 0 || st(w, 1, zz) != st(w, 2, zz) || st(w, 0, zz) != st(w, 2, zz)) zz--;
                w.px = 0; w.pz = zz + 0.5f; w.py = st(w, 2, zz) + 0.02f;
                if (ride >= 0) { float[] t = w.tripAt(ride, 0f); w.px = t[0]; w.py = t[1] + 0.1f; w.pz = t[2]; }
                int hp0 = 3; w.hp = 3; w.invuln = 0;
                boolean h = false;
                for (int i = 0; i < (ride >= 0 ? 1500 : 500) && !h; i++) { float jx = k == 1 && e.mode == 2 && e.t < 0.6f ? (ride >= 0 ? Math.max(-1f, Math.min(1f, (w.tripAt(ride, 0f)[0] - 1.5f * Math.signum(e.x0) - w.px) * 4f)) : w.px > -1.6f ? -1f : 0f) : 0f; w.setInput(jx, 0, false, false); w.update(1f / 60f); if (w.hp < hp0) h = true; if (k == 1 && e.mode == 3) break; }
                if (k == 0 && !h || k == 1 && h) System.out.printf("     aquila a z %.0f: prova %d no (robot %.1f %.1f %.1f, viaggia %d)%n", e.z0, k, w.px, w.py, w.pz, ride);
                if (k == 0 && h) hit++; if (k == 1 && !h) miss++;
            }
        }
        ok(hit == n, "livello " + id + ", aquila: la picchiata arriva addosso a chi sta fermo (" + hit + " su " + n + ")");
        ok(miss == n, "livello " + id + ", aquila: spostandosi quando scende la si schiva (" + miss + " su " + n + ")");

        // ponte: dopo qualche secondo crolla tutto, e quando si riparte è di nuovo intero
        w = new World3D(new MemorySave(), id);
        w.enemies.clear();
        Span s = w.spans.get(0);
        w.px = 0; w.pz = s.za + 1f; w.py = 0.02f;
        int lives = w.lives;
        for (int i = 0; i < 900 && w.lives == lives; i++) { w.hp = 99; w.setInput(0, 0, false, false); w.update(1f / 60f); }
        boolean fell = w.lives < lives;
        for (int i = 0; i < 400; i++) { w.setInput(0, 0, false, false); w.update(1f / 60f); }
        // attraversato e crollato, resta crollato anche tornando indietro; e senza ponte si passa lo stesso, dagli isolotti accanto
        World3D v = new World3D(new MemorySave(), id);
        v.enemies.clear();
        int bad2 = 0, near = 0;
        for (Span q : v.spans) {
            v.px = 0; v.pz = q.za + 0.5f; v.py = 0.02f; v.setInput(0, 0, false, false); v.update(1f / 60f); v.update(1f / 60f);
            for (int where = 0; where < 2; where++) for (int i = 0; i < 700; i++) { v.px = 0; v.py = 0.01f; v.pz = where == 0 ? q.zb + 1f : q.za - 1.5f; v.vy = 0; v.hp = 99; v.setInput(0, 0, false, false); v.update(1f / 60f); }
            for (int i = 0; i < q.n; i++) if (q.fall[i] > v.time) bad2++;
            for (float[] g : v.gemsList) if (Math.abs(g[0]) < 1.6f && g[2] > q.za && g[2] < q.zb) for (int i = 0; i < q.n; i++) if (q.weak[i] && Math.abs(q.z[i] - g[2]) < 0.75f) { near++; break; }
        }
        ok(bad2 == 0 || id == 57, "livello " + id + ", ponte: una volta crollato non torna, da nessuna delle due parti");
        ok(near == 0, "livello " + id + ", ponte: nessuna gemma sopra le assi che cedono (" + near + ")");
        for (Span q : v.spans) {
            float[] goal = {0, 0.9f, q.zb + 1.2f};
            v.gemsList.add(goal);
            List<float[]> todo = new ArrayList<float[]>(), at = new ArrayList<float[]>();
            for (float[] g : v.gemsList) if (Math.abs(g[0]) > 2.6f && g[2] > q.za - 1f && g[2] < q.zb + 3f && g[1] > 0) todo.add(g);
            todo.add(goal);
            at.add(new float[] {1.5f, 0.7f, q.za - 0.6f});
            Random r = new Random(9);
            boolean there = false;
            for (boolean more = true; more && !there;) {
                more = false;
                for (Iterator<float[]> it = todo.iterator(); it.hasNext() && !there;) {
                    float[] g = it.next();
                    boolean ok = false;
                    for (float[] p : at) if (!ok && Math.hypot(p[0] - g[0], p[2] - g[2]) < 8f) ok = reach(v, new float[] {p[0], p[1] - 0.68f, p[2]}, g, r);
                    if (ok) { at.add(g); it.remove(); more = true; there = g == goal; }
                }
            }
            ok(there, "livello " + id + ", ponte a z " + (int) q.za + ": crollato, si passa dagli isolotti");
        }
        // aquile: il corpo e le ali non entrano mai nella roccia
        v = new World3D(new MemorySave(), id);
        for (int i = v.enemies.size() - 1; i >= 0; i--) if (v.enemies.get(i).type != Enemy3.EAGLE) v.enemies.remove(i);
        int in = 0, seen = 0;
        for (Enemy3 e : v.enemies) for (int k = 0; k < 6; k++) {
            float z0 = e.z0 - 13f + k * 3f;
            for (int i = 0; i < 900; i++) {
                int x = 2, zz = (int) z0; while (zz > 0 && st(v, x, zz) < 0) zz--;
                v.px = (k % 3 - 1) * 1.2f; v.pz = zz + 0.5f; v.py = Math.max(0, st(v, x, zz)); v.hp = 99; v.invuln = 9; v.vx = v.vz = v.vy = 0; v.setInput(0, 0, false, false); v.update(1f / 60f);
                seen++;
                float c = (float) Math.cos(e.yaw) * (float) Math.cos(e.bank), sn = (float) Math.sin(e.yaw) * (float) Math.cos(e.bank);
                boolean inside = false;
                for (int q = -1; q <= 1; q++) inside |= v.inRock(e.x + q * 1.1f * c, e.y + 0.35f + q * 1.1f * (float) Math.sin(e.bank), e.z - q * 1.1f * sn);
                if (inside && in++ < 6) System.out.printf("     aquila nella roccia: x %.1f y %.1f z %.1f fase %d%n", e.x, e.y, e.z, e.mode);
            }
        }
        ok(in <= seen / 400, "livello " + id + ", aquila: non attraversa le pareti (" + in + " istanti su " + seen + ")");
        ok(id == 57 || fell && s.fall[s.n / 2] == Span.INF, "livello " + id + ", ponte: fermandosi si cade, e ripartendo è di nuovo intero");
    }

    /** A piedi da una riga all'altra, senza cadere: i tratti tra un passaggio e l'altro coi massi che si muovono. */
    static boolean leg(int id, int z0, int z1) { FROM = z0; TO = z1; boolean r = run(id, -1, 0, "righe " + z0 + "-" + z1); FROM = TO = -1; return r; }
    static int FROM = -1, TO = -1;

    static boolean run(int id, int gx, int gz, String what) {
        World3D b = new World3D(new MemorySave(), id);
        if (FROM > 0) { int x = 2; while (st(b, x, FROM) < 0) x = (x + 1) % 5; b.px = x - 2f; b.pz = FROM + 0.5f; b.py = st(b, x, FROM) + 0.02f; b.setInput(0, 0, false, false); for (int i = 0; i < 5; i++) { b.invuln = 5; b.update(1f / 60f); } }
        int lives0 = b.lives, sx = -1, sz = -1;
        int[] mv = null; boolean air = false, second = false, coin = gx < 0; float t = 0, lastZ = 0, still = 0; int prevGem = 0;
        List<Integer> falls = new ArrayList<Integer>();
        while (t < 400) {
            t += 1f / 60f; b.hp = 99; b.invuln = 5f;
            if (b.state != World3D.PLAYING) { b.setInput(0, 0, false, false); int l = b.lives; b.update(1f / 60f); mv = null; if (b.state == World3D.WON) break; continue; }
            int x = Math.max(0, Math.min(4, (int) Math.floor(b.px + 2.5f))), z = (int) Math.floor(b.pz);
            if (TO > 0 && z >= TO && b.onGround) { if (!falls.isEmpty()) System.out.println("     cadute " + falls); return falls.isEmpty(); }
            if (!coin && b.coinOwned) coin = true;
            boolean jump = false; float jx = 0, jy = 0;
            if (b.onGround) {
                int cx = x, cz = z;
                if (st(b, x, z) < 0) {                                           // in piedi sul ciglio: vale la casella solida più vicina
                    float best = 9; for (int ax = x - 1; ax <= x + 1; ax++) for (int az = z - 1; az <= z + 1; az++) if (st(b, ax, az) >= 0) { float q = (float) Math.hypot(ax - 2f - b.px, az + 0.5f - b.pz); if (q < best) { best = q; cx = ax; cz = az; } }
                }
                mv = coin ? plan(b, cx, cz, -1, TO > 0 ? TO : b.flagZ + 4) : plan(b, cx, cz, gx, gz);
                if (mv == null) { System.out.println("     nessuna strada da x " + cx + " z " + cz); break; }
                sx = cx; sz = cz; air = false; second = false;
                float tx = mv[0] - 2f, tz = mv[1] + 0.5f, dx = tx - b.px, dz = tz - b.pz, l = (float) Math.hypot(dx, dz);
                if (mv[2] == 0 && b.pz < b.length - 2 && gapAhead(b)) { jx = 0; jy = 1; jump = true; mv = new int[] {cx, cz + 3, 1}; }      // sul ponte mancano le assi: si salta
                else if (mv[2] == 0) { float k = Math.min(1f, l * 2.5f) / Math.max(0.01f, l); jx = dx * k; jy = dz * k; if (l < 0.12f) { jx = 0; jy = 1; } }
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
                if (b.vy > 13f && pad(b, x, z) && mv[1] <= z + 2) { int[] m2 = coin ? plan(b, x, z, -1, b.flagZ + 4) : plan(b, x, z, gx, gz); if (m2 != null) { mv = m2; second = false; air = false; } }
                float tx = mv[0] - 2f, tz = mv[1] + 0.5f, dx = tx - b.px, dz = tz - b.pz, l = (float) Math.hypot(dx, dz);
                if (mv[2] == 3) { dz += 0.7f; l = (float) Math.hypot(dx, dz); }
                float k = Math.min(1f, l * 2.2f) / Math.max(0.01f, l);
                jx = dx * k; jy = dz * k;
                int th = Math.max(0, st(b, mv[0], mv[1]));
                if (mv[2] == 3) {
                    if (!second && b.vy < -4f && dz > 1.0f && b.py < th + 1.6f && !pad(b, x, z)) { second = true; air = true; jump = true; }     // premere prima toglierebbe la spinta del disco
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

    /**
     * Traversata sui massi che si muovono, come la farebbe una persona: si aspetta sull'orlo, si salta sul masso quando sta per passare vicino,
     * ci si fa portare, e si salta sul prossimo (o a terra, in (tx, tz)). hops = quali massi (indice in World3D.props.trips), nell'ordine.
     */
    static float cross(int id, float sx, float sz, int[][] hops, float tx, float tz, int n) {
        int good = 0; Random r = new Random(11);
        StringBuilder log = new StringBuilder();
        for (int k = 0; k < n; k++) {
            World3D w = new World3D(new MemorySave(), id);
            w.enemies.clear();
            float[] p = {sx, sz};
            w.px = sx; w.pz = sz; w.py = Math.max(0, w.topAt(sx, sz)) + 0.02f;
            for (int i = r.nextInt(900); i > 0; i--) { w.invuln = 5; w.px = sx; w.pz = sz; w.vx = w.vz = 0; w.setInput(0, 0, false, false); w.update(1f / 60f); }
            boolean ok = true;
            for (int h = 0; h <= hops.length && ok; h++) {
                boolean last = h == hops.length;
                float[] m = null; int which = -1; boolean flying = false, second = false; int air = 0;
                int t = 0;
                for (; t < 60 * 26; t++) {
                    w.invuln = 5; w.hp = 99;
                    if (w.state != World3D.PLAYING) { ok = false; log.append(" caduta al salto ").append(h); break; }
                    float jx = 0, jy = 0; boolean j = false;
                    if (!flying) {
                        float best = 99;
                        if (last) { best = (float) Math.hypot(tx - w.px, tz - w.pz); m = new float[] {tx, 0, tz}; }
                        else for (int q : hops[h]) { float[] a = w.tripAt(q, 0.55f); float d = (float) Math.hypot(a[0] - w.px, a[2] - w.pz); if (a[1] > w.py + 2.6f || a[1] < w.py - 3f) continue; if (d < best) { best = d; m = a; which = q; } }
                        if (last && w.py < Math.max(0, w.topAt(tx, tz)) - 2.4f) best = 99;                      // ancora troppo in basso
                        if (m == null) { w.setInput(0, 0, false, false); w.update(1f / 60f); continue; }
                        float dx = m[0] - w.px, dz = m[2] - w.pz, l = Math.max(0.05f, (float) Math.hypot(dx, dz));
                        if (best < (last ? REACH : HOP)) { flying = true; air = 0; }
                        else if (h > 0) {                                      // sul masso ci si porta dalla parte verso cui si salterà, senza sporgersi
                            float[] c = w.tripAt(lastTrip, 0f); float ox = w.px - c[0], oz = w.pz - c[2], lim = 0.45f * c[3], qx = dx / l * lim - ox, qz = dz / l * lim - oz, v = Math.min(1f, 1.5f * (float) Math.hypot(qx, qz)) / Math.max(0.05f, (float) Math.hypot(qx, qz));
                            if (Math.hypot(qx, qz) > 0.15f) { jx = qx * v * 0.6f; jy = qz * v * 0.6f; }
                        }
                    }
                    if (flying) {
                        float[] g = last ? m : w.tripAt(which, 0.05f);
                        float dx = g[0] - w.px, dz = g[2] - w.pz, l = Math.max(0.05f, (float) Math.hypot(dx, dz)), v = Math.min(1f, l * 2.4f) / l;
                        jx = dx * v; jy = dz * v; air++;
                        float want = last ? Math.max(0, w.topAt(tx, tz)) : g[1];
                        if (air < 14) j = true;
                        else if (!second && w.vy < 0.5f && (l > 1.2f || w.py < want + 0.4f)) { second = true; j = true; air = 1; }
                        else j = second && air < 14;
                        if (air > 6 && w.onGround && l < 2.4f) { lastTrip = which; break; }
                    }
                    w.setInput(jx, jy, j, false); w.update(1f / 60f);
                }
                if (t >= 60 * 26) { ok = false; log.append(" attesa infinita al salto ").append(h); }
                for (int i = 0; i < 18 && ok; i++) { w.invuln = 5; w.setInput(0, 0, false, false); w.update(1f / 60f); if (w.state != World3D.PLAYING) ok = false; }
            }
            if (ok) good++;
        }
        if (good < n) System.out.println("     da z " + sz + ":" + (log.length() > 200 ? log.substring(0, 200) : log));
        return good / (float) n;
    }
    static int lastTrip;
    static float REACH = 5.6f, HOP = 5.2f;

    /** Livello 52, le rovine di notte. */
    static void night() {
        if (REPORT) { World3D w = new World3D(new MemorySave(), 52); for (int i = 0; i < w.trips(); i++) { float[] q = w.tripAt(i, 0f); System.out.printf("     masso %d: %.1f %.1f %.1f%n", i, q[0], q[1], q[2]); } }
        ID = 52;
        int[][] L = {{1, 60}, {57, 128}, {153, 225}, {237, 336}, {356, 432}};
        for (int[] l : L) ok(leg(52, l[0], l[1]), "livello 52: a piedi dalla riga " + l[0] + " alla " + l[1]);
        int[] all = {0, 1, 2, 3, 4, 5};
        go("giostra", cross(52, 0f, 29.3f, new int[][] {all}, 0f, 57f, 40));
        go("traghetto", cross(52, 0f, 128.4f, new int[][] {{6, 7}}, 0f, 153.8f, 40));
        go("spole", cross(52, 0f, 337.4f, new int[][] {{8}, {9}, {10}, {11}}, 0f, 357f, 40));
        // il segreto: dalla terza spola, tutta a destra, si salta sull'isola grande; da dietro l'isola, sul masso; e si torna
        REACH = 7.4f; go("dalle spole all'isola del segreto", cross(52, 0f, 337.4f, new int[][] {{8}, {9}, {10}}, 12.0f, 347f, 40)); REACH = 5.6f;
        HOP = 6.6f; go("dall'isola del segreto alle spole", cross(52, 11.4f, 346.6f, new int[][] {{10}, {11}}, 0f, 357f, 40)); HOP = 5.2f;
        secret(52, 18.8f, 350.4f);
        go("pozzo del vento", rise(52, 0f, 228.4f, 0f, 238.6f, 40));
    }
    /** Un salto lungo, fuori dal sentiero, nei due versi. */
    static void hop(int id, float x0, float z0, float x1, float z1, String what) {
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); w.gemsList.clear();
        float[] a = {x0, w.groundUnder(x0, z0, 1e6f) + 0.7f, z0}, b = {x1, w.groundUnder(x1, z1, 1e6f) + 0.7f, z1};
        w.gemsList.add(a); w.gemsList.add(b);
        ok(reach(w, new float[] {a[0], a[1] - 0.68f, a[2]}, b, new Random(1)) && reach(w, new float[] {b[0], b[1] - 0.68f, b[2]}, a, new Random(2)), "livello " + id + ": " + what + ": ci si arriva e si torna");
    }

    /** Dal bordo dell'isola vicina al masso del gettone, e ritorno. */
    static void secret(int id, float x, float z) {
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); w.gemsList.clear();
        float[] c = {w.coin[0], w.coin[1], w.coin[2]}, b = {x, w.groundUnder(x, z, 1e6f) + 0.7f, z};
        w.gemsList.add(c); w.gemsList.add(b);
        ok(reach(w, new float[] {b[0], b[1] - 0.68f, b[2]}, c, new Random(1)), "livello " + id + ": il gettone nascosto si raggiunge dall'isola vicina");
        ok(reach(w, new float[] {c[0], c[1] - 0.68f, c[2]}, b, new Random(2)), "livello " + id + ": e dal gettone si torna indietro");
    }
    static void go(String what, float k) { ok(k >= 0.9f, String.format("livello %d: %s, si passa %.0f volte su 100", ID, what, 100 * k)); }

    /** Su per una corrente e fuori in cima. */
    static float rise(int id, float sx, float sz, float tx, float tz, int n) {
        int good = 0; Random r = new Random(5);
        for (int k = 0; k < n; k++) {
            World3D w = new World3D(new MemorySave(), id); w.enemies.clear();
            w.px = sx + r.nextFloat() - 0.5f; w.pz = sz; w.py = Math.max(0, w.topAt(sx, sz)) + 0.02f;
            float top = w.topAt(tx, tz); boolean done = false;
            for (int i = 0; i < 900 && !done && w.state == World3D.PLAYING; i++) {
                w.invuln = 5; w.hp = 99;
                boolean high = w.py > top + 0.25f; float dx = tx - w.px, dz = (high || w.py < 0.5f && w.pz < sz + 4f ? tz : sz + 4.6f) - w.pz, l = Math.max(0.05f, (float) Math.hypot(dx, dz)), v = Math.min(1f, l * 2f) / l;
                w.setInput(dx * v, dz * v, i > 5 && i < 25, false); w.update(1f / 60f);
                done = w.onGround && w.pz > tz - 1.5f && w.py > top - 0.1f;
            }
            if (done) good++;
        }
        return good / (float) n;
    }
    /** Livello 37 del menu (24), la festa in cielo. */
    static void fair() {
        ID = 24; int[] A = new int[15]; for (int i = 0; i < 15; i++) A[i] = LevelFair.at(i);
        for (int[] l : new int[][] {{1, A[1] - 1}, {A[2], A[7] - 1}, {A[8], A[13] - 1}, {A[13] + 8, LevelFair.at(14) + 20}}) ok(leg(24, l[0], l[1]), "livello 24: a piedi dalla riga " + l[0] + " alla " + l[1]);
        go("due giostre", cross(24, 0f, A[1] - 0.6f, new int[][] {{0, 1, 2, 3}, {4, 5, 6, 7}}, 0f, A[2] + 1f, 40));
        go("ruota panoramica", cross(24, 0f, A[7] - 0.6f, new int[][] {{8, 9, 10, 11, 12}}, 0f, A[8] + 1.5f, 40));
        go("pozzo dei petali", rise(24, 0f, A[13] - 0.6f, 0f, A[13] + 9.6f, 40));
        REACH = 7.4f; go("dalla giostra all'isola del segreto", cross(24, 0f, A[1] - 0.6f, new int[][] {{0, 1, 2, 3}}, 10.6f, A[1] + 6.4f, 40)); REACH = 5.6f;
        HOP = 6.6f; go("dall'isola del segreto alla giostra", cross(24, 10.4f, A[1] + 6.4f, new int[][] {{0, 1, 2, 3}, {4, 5, 6, 7}}, 0f, A[2] + 1f, 40)); HOP = 5.2f;
        secret(24, 16.6f, A[1] + 7.6f);
    }

    /** Di nuvola in nuvola, nell'ordine dato: {x, z}; la quota è quella della superficie sotto max. */
    static void chain(int id, String what, float max, float[][] at) {
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear();
        boolean all = true; float[][] p = new float[at.length][];
        for (int i = 0; i < at.length; i++) p[i] = new float[] {at[i][0], w.groundUnder(at[i][0], at[i][1], at[i].length > 2 ? at[i][2] : max) + 0.7f, at[i][1]};
        for (int i = 0; i + 1 < p.length; i++) { w.gemsList.clear(); w.gemsList.add(p[i + 1]); if (!reach(w, new float[] {p[i][0], p[i][1] - 0.68f, p[i][2]}, p[i + 1], new Random(i))) { all = false; System.out.printf("     %s, salto %d no: da %.1f %.1f %.1f a %.1f %.1f %.1f%n", what, i, p[i][0], p[i][1], p[i][2], p[i + 1][0], p[i + 1][1], p[i + 1][2]); } }
        ok(all, "livello " + id + ": " + what);
    }

    /** Giù dal ciglio, avanti tutta (o quasi), e di rimbalzo in rimbalzo fino alla riga z1. */
    static float dive(int id, float z0, float z1, int n) {
        int good = 0; Random r = new Random(5);
        for (int k = 0; k < n; k++) {
            World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); w.gemsList.clear();
            w.px = 2f * (r.nextFloat() - 0.5f); w.pz = z0; w.py = Math.max(0, w.topAt(w.px, z0)) + 0.02f; float f = 0.4f + 0.6f * r.nextFloat(); boolean jump = r.nextBoolean();
            for (int i = 0; i < 900 && w.state == World3D.PLAYING && !(w.onGround && w.pz > z1); i++) { w.setInput(0, f, jump && i > 4 && i < 20, false); w.update(1f / 60f); }
            if (w.onGround && w.pz > z1) good++;
        }
        return good / (float) n;
    }

    /** Livello 39 del menu (34), la vetta. */
    static void summit() {
        ID = 34; int[] A = new int[13]; for (int i = 0; i < 13; i++) A[i] = LevelSummit.at(i);
        for (int[] l : new int[][] {{1, A[4] - 1}, {A[5], A[8] - 1}, {A[8] + 6, A[10] - 1}, {A[10] + 28, A[11] + 4}, {A[12], A[12] + 58}}) ok(leg(34, l[0], l[1]), "livello 34: a piedi dalla riga " + l[0] + " alla " + l[1]);
        float[][] c = new float[12][]; c[0] = new float[] {0f, A[4] - 0.6f}; for (int i = 0; i < 10; i++) c[i + 1] = new float[] {LevelSummit.STAIR[i][0], LevelSummit.STAIR[i][2]}; c[11] = new float[] {0f, A[5] + 0.8f};
        chain(34, "la scala di nuvole si sale tutta", 99f, c);
        chain(34, "il gettone sotto la balconata si raggiunge dalla seconda loggia, e si torna indietro", 99f, new float[][] {{0f, A[6] + 8f}, {3.5f, A[6] + 8.2f}, {5f, A[6] + 3f}, {4.9f, A[6] - 2.3f}, {5f, A[6] - 7.4f}, {4.9f, A[6] - 2.3f}, {5f, A[6] + 3f}, {3.5f, A[6] + 8.2f}, {0f, A[6] + 8f}});
        chain(34, "le logge si risalgono", 99f, new float[][] {{0f, A[6] + 33f}, {0f, A[6] + 30f}, {-1f, A[6] + 25.5f}, {1f, A[6] + 21f}, {0f, A[6] + 14.5f}, {-1f, A[6] + 8f}, {1f, A[6] + 3f}, {0f, A[6] - 1.5f}});
        go("ascensori", elevator(34, 0f, A[8] - 0.6f, 0f, A[8] + 7.5f, 40));
        go("correnti", fly(34, 40));
        go("gondole", cross(34, 0f, A[11] + 4.4f, new int[][] {{0}, {1}, {2}, {3}}, 0f, A[12] + 1f, 40));
    }

    /** Livello 54, la vetta innevata. */
    static void peak() {
        if (REPORT) { World3D w = new World3D(new MemorySave(), 54); for (int i = 0; i < w.trips(); i++) { float[] q = w.tripAt(i, 0f); System.out.printf("     masso %d: %.1f %.1f %.1f%n", i, q[0], q[1], q[2]); } }
        ID = 54;
        for (int[] l : new int[][] {{1, 128}, {161, 206}, {225, 279}, {309, 377}, {385, 420}}) ok(leg(54, l[0], l[1]), "livello 54: a piedi dalla riga " + l[0] + " alla " + l[1]);
        hop(54, -5.6f, 67.2f, -13.0f, 66.4f, "l'isola del segreto"); secret(54, -19.2f, 62.0f);
        go("funivia", cross(54, 0f, 128.4f, new int[][] {{0, 1}}, 0f, 162f, 40));
        go("grande ruota", cross(54, 0f, 206.4f, new int[][] {{2, 3, 4, 5, 6}}, 0f, 226.5f, 40));
        go("correnti", fly(54, 40));
        go("ultima parete", elevator(54, 0f, 377.6f, 0f, 386.5f, 40));
    }

    /** Di corrente in corrente: ci si butta nella colonna d'aria, si sale, e dalla cima si salta nella prossima. */
    static float fly(int id, int n) {
        int good = 0; Random r = new Random(5);
        for (int k = 0; k < n; k++) {
            World3D w = new World3D(new MemorySave(), id); w.enemies.clear();
            float[][] d = w.drafts.toArray(new float[0][]); int at = 0;
            float z0 = d[0][1] - d[0][4]; int zz = (int) z0; while (st(w, 2, zz) < 0) zz--;
            w.px = 1.6f * (r.nextFloat() - 0.5f); w.pz = zz + 0.5f; w.py = 0.02f;
            float tz = d[d.length - 1][1] + d[d.length - 1][4] + 1.5f; while (st(w, 2, (int) tz) < 0) tz++;
            boolean done = false; float slop = 0.4f + 0.5f * r.nextFloat(); int press = 0;
            for (int i = 0; i < 2400 && !done && w.state == World3D.PLAYING; i++) {
                w.invuln = 5; w.hp = 99;
                boolean in = World3D.inDraft(d[at], w.px, w.pz), last = at == d.length - 1;
                boolean high = in && w.py > d[at][3] - slop;
                if (high) { if (last) at = at; else at++; press = 14; }
                float gx = high && last ? 0f : d[at][0], gz = (high || w.py > d[at][3] - slop - 0.2f) && last ? tz + 1f : d[at][1], dx = gx - w.px, dz = gz - w.pz, l = Math.max(0.05f, (float) Math.hypot(dx, dz)), v = Math.min(1f, l * 2f) / l;
                w.setInput(dx * v, dz * v, press-- > 0 || i > 5 && i < 20, false); w.update(1f / 60f);
                done = w.onGround && w.pz > tz - 1f;
            }
            if (done) good++;
        }
        return good / (float) n;
    }

    /** Con le rocce-ascensore: si salta su quando è in basso, si scende in cima. */
    static float elevator(int id, float sx, float sz, float tx, float tz, int n) {
        int good = 0; Random r = new Random(6);
        for (int k = 0; k < n; k++) {
            World3D w = new World3D(new MemorySave(), id); w.enemies.clear();
            w.px = sx; w.pz = sz; w.py = Math.max(0, w.topAt(sx, sz)) + 0.02f;
            int which = -1; List<float[]> all = w.liftTops(); float best = 99;
            for (int i = 0; i < all.size(); i++) { float q = (float) Math.hypot(all.get(i)[0] - sx, all.get(i)[2] - sz); if (q < best) { best = q; which = i; } }
            for (int i = r.nextInt(900); i > 0; i--) { w.px = sx; w.pz = sz; w.vx = w.vz = 0; w.setInput(0, 0, false, false); w.update(1f / 60f); }
            int ph = 0, air = 0; boolean done = false; float top = w.topAt(tx, tz);
            for (int i = 0; i < 2400 && !done && w.state == World3D.PLAYING; i++) {
                float[] l = w.liftTops().get(which); w.invuln = 5; w.hp = 99;
                float gx = sx, gz = sz; boolean j = false;
                if (ph == 0) { if (l[1] < w.py + 0.9f) { ph = 1; air = 0; } }
                if (ph == 1) { gx = l[0]; gz = l[2]; air++; j = air < 14 || air > 26 && air < 38 && Math.hypot(gx - w.px, gz - w.pz) > 0.9f; if (w.onGround && air > 20) ph = 2; }
                if (ph == 2) { gx = l[0]; gz = l[2]; if (w.py > top - 0.5f) { ph = 3; air = 0; } }
                if (ph == 3) { gx = tx; gz = tz + 0.5f; air++; j = air < 14 || air > 26 && air < 38; done = w.onGround && w.pz > tz - 1.2f && Math.abs(w.py - top) < 0.2f; }
                float dx = gx - w.px, dz = gz - w.pz, q = Math.max(0.05f, (float) Math.hypot(dx, dz)), v = Math.min(1f, q * 2f) / q;
                w.setInput(dx * v, dz * v, j, false); w.update(1f / 60f);
            }
            if (done) good++;
        }
        return good / (float) n;
    }
    static int ID = 52;
    static final boolean REPORT = System.getProperty("rep") != null;

    /** Angioletti e campane di un livello del paradiso: ogni angioletto colpisce chi sta fermo, si schiva, si respinge; ogni campana si attraversa. */
    static void cherubs(int id) {
        int na = 0, hit = 0, dodge = 0, back = 0, caught = 0, nb = 0, pass = 0, storms = 0;
        World3D v = new World3D(new MemorySave(), id);
        for (Enemy3 e : v.enemies) if (e.type == Enemy3.STORM) storms++;
        for (int q = 0; q < v.enemies.size(); q++) {
            int type = v.enemies.get(q).type;
            if (type == Enemy3.ANGEL) {
                na++;
                float lo = v.enemies.get(q).lo, hi = v.enemies.get(q).hi;
                int zs = -1; for (int z = (int) lo - 7; z < hi; z++) if (Math.max(0f, v.topAt(0, z + 7.8f)) - v.topAt(0, z + 0.5f) > 1.1f) continue; else if (v.topAt(0, z + 0.5f) > -500f && v.topAt(1, z + 0.5f) > -500f || v.topAt(0, z + 0.5f) > -500f && v.topAt(-1, z + 0.5f) > -500f) { zs = z; break; }
                for (int mode = 0; mode < 4; mode++) {
                    World3D w = new World3D(new MemorySave(), id);
                    Enemy3 e = w.enemies.get(q); w.enemies.clear(); w.enemies.add(e); w.gemsList.clear();
                    w.px = 0; w.pz = zs + 0.5f; w.py = Math.max(0, w.topAt(0, w.pz)) + 0.02f; w.hp = 3;
                    int hp0 = 3, sent = 0; boolean ok = false;
                    float side = 0;
                    for (int i = 0; i < 900 && !ok; i++) {
                        w.invuln = 0;
                        boolean spin = false; float ix = 0, iz = 0; boolean jump = false;
                        float[] s = w.shots.isEmpty() ? null : w.shots.get(0);
                        if (mode == 1 && s != null && Math.abs(s[2] - w.pz) < 5.5f) { if (side == 0) { side = s[0] > w.px ? -1 : 1; if (!(v.topAt(side, w.pz) > -500f && v.topAt(side, w.pz) <= w.py + 0.1f)) side = -side; } ix = Math.abs(w.px) > 0.95f ? 0 : side; }       // si scansa di un passo, dalla parte opposta a quella da cui arriva
                        if (mode == 2 && s != null) spin = Math.abs(s[2] - w.pz) < 1.5f && i % 6 < 3;
                        w.setInput(ix, iz, jump, spin); w.update(1 / 60f);
                        if (w.shots.size() > 0 && sent == 0) sent = 1;
                        if (mode == 0 && w.hp < hp0) { hit++; ok = true; }
                        if (mode == 1 && sent == 1 && w.shots.isEmpty()) { if (w.hp == hp0) dodge++; else System.out.printf("     angioletto %.0f..%.0f: preso a x %.1f y %.1f z %.1f%n", lo, hi, w.px, w.py, w.pz); ok = true; }
                        if (mode == 2 && (e.dead || e.flung)) { back++; ok = true; }
                    }
                    if (!ok && mode < 3) System.out.printf("     angioletto %.0f..%.0f prova %d: no (robot a z %.1f)%n", lo, hi, mode, w.pz);
                }
            } else if (type == Enemy3.BELL) {
                nb++; int good = 0;
                for (int ph = 0; ph < 12; ph++) {
                    World3D w = new World3D(new MemorySave(), id);
                    Enemy3 e = w.enemies.get(q); w.enemies.clear(); w.enemies.add(e);
                    float zb = e.z; w.px = 0; w.pz = zb - 1.9f; w.py = Math.max(0, w.topAt(0, w.pz)) + 0.02f; w.hp = 3; e.t = ph * 0.3f;
                    for (int i = 0; i < 80 && w.pz < zb + 1.5f; i++) { w.setInput(0, 1, i > 1 && i < 14 && w.topAt(0, w.pz + 0.6f) > w.py + 0.3f, false); w.update(1 / 60f); }
                    if (w.hp == 3 && w.pz >= zb + 1.2f) good++;
                }
                if (good >= 4) pass++; else System.out.printf("     campana %.1f: passa solo %d volte su 12%n", v.enemies.get(q).z, good);
            }
        }
        ok(storms == 0, "livello " + id + ": niente temporali");
        ok(na > 0 && hit == na && dodge == na && back == na, "livello " + id + ": angioletti (" + na + "): il bocciolo prende chi sta fermo (" + hit + "), si schiva con un passo (" + dodge + "), la giravolta lo rimanda (" + back + ")");
        ok(nb == pass, "livello " + id + ": campane (" + nb + ") superabili col tempo giusto (" + pass + ")");
    }

    /** Livello 35 del menu (12): il gettone sulla nuvola nascosta sotto la torre, e la strada per tornare. */
    static void eden() {
        World3D w = new World3D(new MemorySave(), 12); w.enemies.clear(); w.gemsList.clear();
        // dalla nuvola accanto alla cima all'isola grande, dietro, giù sul gettone; poi per tre nuvole fino al sentiero
        float[][] at = {{-4.6f, 0, 88f}, {-15.5f, 0, 85.5f}, {-20.5f, 0, 88.6f}, w.coin.clone(), {-18.2f, 0, 100f}, {-11.8f, 0, 97.5f}, {-5.4f, 0, 100f}, {-1.5f, 0, 103.5f}};
        for (float[] q : at) { if (q[1] == 0) q[1] = w.groundUnder(q[0], q[2], 12f) + 0.7f; w.gemsList.add(q); }
        boolean all = true;
        for (int i = 0; i + 1 < at.length; i++) { w.gemsList.clear(); w.gemsList.add(at[i + 1]); boolean ok = reach(w, new float[] {at[i][0], at[i][1] - 0.68f, at[i][2]}, at[i + 1], new Random(i)); if (!ok) System.out.printf("     salto %d no: da %.1f %.1f %.1f a %.1f %.1f %.1f%n", i, at[i][0], at[i][1], at[i][2], at[i + 1][0], at[i + 1][1], at[i + 1][2]); all &= ok; }
        ok(all, "livello 12: il gettone nascosto si raggiunge dalla torre, e si torna sul sentiero");
    }

    /** Quello che vale per ogni livello del cielo a piedi. */
    /** Livello 2 del menu, il bosco sul lago: a piedi dall'inizio alla fine, i trampolini, il gettone e ritorno. */
    static void lake() {
        ID = 57; boolean cr = Levels.crates(57); new World3D(new MemorySave(), 57); int[] A = new int[14]; for (int i = 0; i < 14; i++) A[i] = LevelLake.at(i);
        for (int[] l : cr ? new int[][] {{1, A[4] - 24}, {A[4] - 4, A[7] - 1}, {A[7] + 9, A[8] - 19}, {A[8] - 3, A[13] - 28}, {A[13] - 4, A[13] + 20}} : new int[][] {{1, A[7] - 1}, {A[7] + 9, A[13] + 20}}) ok(leg(57, l[0], l[1]), "livello 57: a piedi dalla riga " + l[0] + " alla " + l[1]);
        go("trampolini", dive(57, A[7] + 1.5f, A[7] + 12.5f, 40));
        chain(57, "il gettone si raggiunge dalla riva prima del pontile, passando per l'isola grande", 99f, new float[][] {{-6.2f, A[4] - 0.6f}, {-11f, A[4] + 3f}, {-15.5f, A[4] + 5f}, {-20.6f, A[4] + 7.5f}});
        chain(57, "e si torna a riva", 99f, new float[][] {{-20.6f, A[4] + 7.5f}, {-15.5f, A[4] + 5f}, {-10.5f, A[4] + 2.5f}, {-6.0f, A[4] - 0.6f}});
        firmBridges(57);
    }

    /** Livello 4 del menu, le radure. */
    static void glades() {
        ID = 58; boolean cr = Levels.crates(58); new World3D(new MemorySave(), 58); int[] A = new int[14]; for (int i = 0; i < 14; i++) A[i] = LevelGlades.at(i);
        for (int[] l : cr ? new int[][] {{1, A[2] - 24}, {A[2] - 4, A[4]}, {A[4] + 27, A[6] - 25}, {A[6] - 4, A[6] - 1}, {A[6] + 12, A[10] + 1}, {A[10] + 10, A[12] - 32}, {A[12] - 4, A[13] - 20}, {A[13] - 4, A[13] + 20}} : new int[][] {{1, A[4]}, {A[4] + 27, A[6] - 1}, {A[6] + 12, A[10] + 1}, {A[10] + 10, A[13] + 20}}) ok(leg(58, l[0], l[1]), "livello 58: a piedi dalla riga " + l[0] + " alla " + l[1]);
        go("prima zattera", cross(58, 0f, A[4] + 1.4f, new int[][] {{0}}, 0f, A[4] + 14f, 40)); go("seconda zattera", cross(58, 0f, A[4] + 15.4f, new int[][] {{1}}, 0f, A[4] + 28f, 40));
        go("mulino", cross(58, 0f, A[6] + 0.4f, new int[][] {{2, 3, 4, 5}}, 0f, A[6] + 11.5f, 40));
        go("montacarichi", elevator(58, 0f, A[10] + 2.4f, 0f, A[10] + 9.4f, 40));
        chain(58, "il gettone si raggiunge dalla riva delle zattere, passando per l'isola grande", 99f, new float[][] {{-7f, A[4] - 1.2f}, {-10.8f, A[4] + 2.2f}, {-15.5f, A[4] + 4.8f}, {-21.4f, A[4] + 8.6f}});
        chain(58, "e si torna a riva", 99f, new float[][] {{-21.4f, A[4] + 8.6f}, {-15.5f, A[4] + 4.8f}, {-10.8f, A[4] + 2.2f}, {-6.6f, A[4] - 1.2f}});
    }

    static void firmBridges(int id) {
        World3D w = new World3D(new MemorySave(), id); boolean all = !w.spans.isEmpty();
        for (Span p : w.spans) { w.px = (p.xa + p.xb) / 2; w.pz = (p.za + p.zb) / 2; w.py = 0.02f; w.vy = 0; w.enemies.clear(); for (int i = 0; i < 900; i++) { w.setInput(0, 0, false, false); w.update(1f / 60f); } if (w.py < -0.2f || w.lives < World3D.START_LIVES) all = false; }
        ok(all, "livello " + id + ": sui pontili ci si può fermare quanto si vuole");
    }

    static void common(int id) {
        World3D w = new World3D(new MemorySave(), id);
        draftGems(id);
        hazards(id);
        perches(id);
        edges(id);
        ok(w.gemTotal >= 100, "livello " + id + ": almeno cento gemme (" + w.gemTotal + ")");
        // temporali e meteore: nuvole alte e intoccabili, fulmini e schianti che fanno male solo dove cadono
        int st = 0, low = 0, stars = 0, hit = 0;
        for (Enemy3 e : w.enemies) {
            if (e.type == Enemy3.STORM) { st++; if (e.y - Math.max(0f, w.topAt(e.x, e.z)) < 4.5f) low++; }
            if (e.type == Enemy3.STAR) { if (w.cell(2, (int) Math.floor(e.z)) == World3D.PIT) continue; stars++; if (w.starHit(e, new float[2])) hit++; else System.out.println("     meteora nel vuoto a z " + e.z); }
        }
        int spots = 0;                                                               // ogni meteora ha il suo segno fisso, e cade proprio lì
        for (Enemy3 e : w.enemies) if (e.type == Enemy3.STAR) {
            float[] o = new float[3];
            if (!w.starSpot(e, o)) { spots++; continue; }
            World3D q = new World3D(new MemorySave(), id);
            Enemy3 f = q.enemies.get(w.enemies.indexOf(e));
            q.px = 0; q.pz = e.z0 - 8; q.py = 3;
            for (int i = 0; i < 400 && f.mode != 1; i++) { q.pz = e.z0 - 8; q.py = 3; q.vy = 0; q.hp = 99; q.invuln = 5; q.update(1f / 60f); }
            if (f.mode == 1 && Math.abs(f.x - o[0]) < 0.35f) spots++;
        }
        ok(spots == stars, "livello " + id + ", ogni meteora cade sul suo segno (" + spots + " su " + stars + ")");
        ok(low == 0, "livello " + id + ", temporali alti almeno 4,5 m sopra il sentiero (" + st + ")");
        ok(hit == stars, "livello " + id + ", tutte le meteore si schiantano sul sentiero, nessuna attraversa il terreno (" + hit + " su " + stars + ")");
    }

    public static void main(String[] a) {
        String only = System.getProperty("only", "57,58,12,24,34,50,52,54");
        if (only.contains("12")) {
            ok(run(12, -1, 0, "percorso"), "livello 12: il robot arriva al portone senza cadere");
            eden(); cherubs(12); common(12);
        }
        if ((" " + only.replace(',', ' ') + " ").contains(" 57 ")) { lake(); common(57); }
        if (only.contains("58")) { glades(); common(58); }
        if (only.contains("24")) { fair(); cherubs(24); common(24); }
        if (only.contains("34")) { summit(); cherubs(34); common(34); }
        if (only.contains("50")) {
            ok(run(50, -1, 0, "percorso"), "livello 50: il robot arriva al tempio senza cadere");
            common(50);
        }
        if (only.contains("52")) { night(); common(52); }
        if (only.contains("54")) { peak(); common(54); }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        System.exit(bad == 0 ? 0 : 1);
    }
}
