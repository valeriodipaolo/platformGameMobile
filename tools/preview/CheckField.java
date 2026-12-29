import com.valeriodipaolo.platformgame.core.*;
import java.lang.reflect.*;
import java.util.*;

/**
 * La campagna d'estate 2D (FieldLevels): un esploratore prova tutte le mosse possibili (vai, salta, doppio salto, plana, stai fermo) da ogni posto in cui
 * riesce ad arrivare, con le regole vere del gioco e senza nemici, e dice se il portone, ogni gemma e il gettone si raggiungono; poi le regole del
 * livello: abbastanza gemme, niente mattoncini, casse mai sospese, nemici che non cominciano addosso a niente, un punto sicuro sempre vicino.
 */
public class CheckField {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }

    static final List<Field> F = new ArrayList<Field>(), B = new ArrayList<Field>();
    static {
        for (Field f : Game.class.getDeclaredFields()) if (!Modifier.isStatic(f.getModifiers()) && f.getType().isPrimitive() && !Modifier.isFinal(f.getModifiers())) { f.setAccessible(true); F.add(f); }
        for (Field f : Body.class.getDeclaredFields()) if (!Modifier.isStatic(f.getModifiers())) { f.setAccessible(true); B.add(f); }
    }
    static Object[] save(Game g) throws Exception { Object[] o = new Object[F.size() + B.size() + 1]; o[o.length - 1] = g.sunk.clone(); int i = 0; for (Field f : F) o[i++] = f.get(g); for (Field f : B) o[i++] = f.get(g.player); return o; }
    static void load(Game g, Object[] o) throws Exception { System.arraycopy((float[]) o[o.length - 1], 0, g.sunk, 0, g.sunk.length); int i = 0; for (Field f : F) f.set(g, o[i++]); for (Field f : B) f.set(g.player, o[i++]); float[] at = new float[2]; for (int k = 0; k < g.level.movers.size(); k++) { Sky2D.at(g.level.movers.get(k), g.time, at); g.moverPos[k * 2] = at[0]; g.moverPos[k * 2 + 1] = at[1]; } }

    static long key(Game g, boolean timed) {
        Body p = g.player;
        float u = g.swimming ? 2.6f : 1.6f; long a = (long) Math.floor(p.x * u) + (g.swimming ? 4096 : 0), b = (long) Math.floor(p.y * u) + 64, v = p.onGround ? 0 : p.vy < -6 ? 1 : p.vy < 4 ? 2 : 3, h = Math.abs(p.vx) < 2 ? 0 : p.vx > 0 ? 1 : 2, t = timed ? g.levelNo == 11 ? (long) (g.time * 6f) % 45 : g.levelNo >= 86 ? (long) (g.time * (tidal(g) ? 1.1f : 2f)) % 16 : (long) (g.time * 1.6f) % 12 : 0;
        return a << 32 | b << 16 | v << 12 | h << 8 | t;
    }

    /** Nella zona di marea contano i minuti dell'acqua, che sono lunghi. */
    static boolean tidal(Game g) { for (float[] q : g.level.tides) if (g.player.x > q[0] - 5 && g.player.x < q[1] + 2) return true; return false; }
    /** Vicino a una macchina: conta anche a che punto è del suo giro. */
    static boolean machine(Game g) {
        Body p = g.player; float x = p.x, y = p.y; if (tidal(g)) return true;
        for (float[] q : g.level.gusts) if (x > q[0] - 1 && x < q[1] + 1) return true;
        for (float[] q : g.level.presses) if (x > q[0] - 4 && x < q[0] + q[1] + 3 && y > q[2] - 5 && y < q[3] + 1) return true;
        for (float[] q : g.level.beams) if (Math.abs(x - q[0]) < 3 && y > q[1] - 2 && y < q[2] + 1) return true;
        for (float[] q : g.level.magnets) if (x > q[0] - 6 && x < q[1] + 6 && y > q[2] && y < q[2] + q[5] + 6) return true;
        return false;
    }

    /** Davanti al portone, alla sua quota: nei livelli che si ripiegano su se stessi quella colonna si passa anche più in basso. */
    static boolean atGate(Game g) { return !g.level.follow || Math.abs(g.player.y + g.player.h - g.level.flagBaseY) < 6f; }
    static boolean sky(int id) { return id == 11 || id == 23 || id == 33; }

    /** Gli aghi di ghiaccio che si sono fatti cadere finora: ogni giro si esplora con quelli piantati, e si segnano gli altri a cui si arriva sotto. */
    static final Set<Integer> felled = new TreeSet<Integer>();
    static void explore(int id) throws Exception {
        if (!new Game(new MemorySave(), id).level.needles.isEmpty()) {
            felled.clear();
            for (int round = 0; round < 12; round++) { int was = felled.size(); java.io.PrintStream o = System.out; int b0 = bad; System.setOut(new java.io.PrintStream(new java.io.ByteArrayOutputStream())); try { walk(id); } finally { System.setOut(o); bad = b0; } System.out.println("     aghi raggiunti " + felled.size() + " " + felled); if (felled.size() == was) break; }
            ok(felled.size() == new Game(new MemorySave(), id).level.needles.size(), "livello " + id + ": ogni ago si può far cadere");
        }
        walk(id);
    }
    static void walk(int id) throws Exception {
        Game g = new Game(new MemorySave(), id); g.probing = true;
        if (!g.level.needles.isEmpty()) for (int k : felled) g.fell(g.level.needles.get(k));
        Level lv = g.level, l23 = new Game(new MemorySave(), id).level;
        g.enemies.clear(); g.shards.clear();
        for (int x = 0; x < lv.w; x++) for (int y = 0; y < lv.h; y++) { char c = lv.get(x, y); if (c == Level.CRUMBLE) { boolean cave = false; for (int[] h : lv.hollows) if (x >= h[0] && x <= h[2] && y + 1 >= h[1] && y <= h[3]) cave = true; lv.set(x, y, lv.underground(x) || cave ? Level.EMPTY : Level.CLOUD); } if (c == Level.BONUS) lv.set(x, y, Level.USED); }   // le casse restano, da aprire o da scavalcare
        if (id == 23) for (int x = 0; x < lv.w; x++) for (int y = 0; y < lv.h; y++) if (l23.get(x, y) == Level.CRUMBLE) lv.set(x, y, Level.EMPTY);      // ceduti tutti: si vede se le casse di sotto si prendono, e se si risale
        if (id == 33) for (int[] q : new int[][] {{288, 14}, {278, 20}, {288, 26}}) for (int x = q[0]; x < q[0] + 4; x++) lv.set(x, q[1], Level.EMPTY);      // i pavimenti di casse della torre, sfondati
        if (id == 98) for (int x = 1; x < lv.w - 2; x++) if (lv.get(x, 26) != Level.GROUND && lv.get(x, 26) != Level.EMPTY && lv.get(x - 1, 26) == Level.GROUND && lv.get(x + 2, 26) == Level.GROUND) { lv.set(x, 26, Level.EMPTY); lv.set(x + 1, 26, Level.EMPTY); }      // le casse incassate nel prato, sfondate
        float[] coin = g.coin; g.coin = null;
        float full = 1e9f; if (!g.sparks.isEmpty()) { full = 0f; for (float[] k : g.sparks) full = Math.max(full, k[0]); g.sparks.clear(); if (Boolean.getBoolean("dry")) full = 1e9f; }      // l'acqua che ricarica: oltre l'ultima bolla si è di nuovo pieni
        for (int i = 0; i < 20; i++) g.update(1 / 60f);
        ArrayDeque<Object[]> q = new ArrayDeque<Object[]>(); Set<Long> seen = new HashSet<Long>();
        q.add(save(g)); seen.add(key(g, false));
        boolean[] got = new boolean[lv.shards.size()]; boolean gotCoin = false, gate = false; int n = 0; float far = 0;
        boolean[] on = new boolean[lv.decks.size()];
        Set<Integer> left = new TreeSet<Integer>(); if (sky(id)) for (int x = 0; x < lv.w; x++) for (int y = 0; y < lv.h; y++) if (lv.get(x, y) == Level.USED) left.add(x * 1000 + y);      // casse mai toccate da sopra né da sotto
        // mosse: {direzione, premi salto ora, lascialo premuto, giravolta}
        int[][] mv = {{1, 0, 0, 0}, {-1, 0, 0, 0}, {0, 0, 0, 0}, {1, 1, 1, 0}, {-1, 1, 1, 0}, {0, 1, 1, 0}, {1, 1, 0, 0}, {-1, 1, 0, 0}, {1, 0, 1, 0}, {-1, 0, 1, 0}, {0, 0, 1, 0}, {1, 0, 0, 1}, {-1, 0, 0, 1}};
        while (!q.isEmpty() && n < (sky(id) || id >= 75 ? 2500000 : 900000)) {
            Object[] s = q.poll(); n++;
            for (int[] m : mv) {
                load(g, s);
                if (m[1] == 1 && !g.player.onGround && g.hang < 0 && g.player.vy < -9f) continue;
                for (int i = 0; i < 11 && g.state == Game.PLAYING; i++) {
                    g.setInput(m[0] < 0, m[0] > 0, m[1] == 1 ? i != 0 && (m[2] == 1 || i < 3) : m[2] == 1, m[3] == 1);
                    g.update(1 / 60f);
                    Body p = g.player;
                    if (p.x > full) g.charge = 1f;
                    for (int k = 0; k < got.length; k++) if (!got[k]) { float[] c = lv.shards.get(k); if (p.x < c[0] + 0.8f && p.x + p.w > c[0] + 0.2f && p.y < c[1] + 0.8f && p.y + p.h > c[1] + 0.2f) got[k] = true; }
                    if (coin != null && p.x < coin[0] + 0.85f && p.x + p.w > coin[0] + 0.15f && p.y < coin[1] + 0.85f && p.y + p.h > coin[1] + 0.15f) gotCoin = true;
                    if (!left.isEmpty()) { int fy = (int) Math.floor(p.y + p.h + 0.05f), hy = (int) Math.floor(p.y - 0.05f);
                        for (int tx = (int) Math.floor(p.x); tx <= (int) Math.floor(p.x + p.w - 0.001f); tx++) { for (int y = fy; lv.get(tx, y) == Level.USED; y++) left.remove(tx * 1000 + y); left.remove(tx * 1000 + hy); } }      // rotta quella in cima si arriva alle altre
                    if (p.x > lv.flagX - 1.2f && p.onGround && atGate(g)) gate = true;
                    if (p.x > far) far = p.x;
                    if (p.onGround) for (int k = 0; k < on.length; k++) { int[] d = lv.decks.get(k); if (Math.abs(p.y + p.h - d[1]) < 0.01f && p.x + p.w > d[0] && p.x < d[0] + d[2]) on[k] = true; }
                }
                if (g.state != Game.PLAYING || g.entering || g.player.x > lv.flagX - 1 && atGate(g)) continue;
                boolean timed = g.hang >= 0 || g.ride >= 0 || g.levelNo >= 86 && machine(g);
                for (int i = 0; i < lv.movers.size() && !timed; i++) if (Math.abs(g.moverPos[i * 2] - g.player.x) < (sky(id) ? 16f : 7f) && Math.abs(g.moverPos[i * 2 + 1] - g.player.y) < 7f) timed = true;
                for (float[] r : lv.ropes) if (Math.abs(r[0] - g.player.x) < r[2] + 2f && Math.abs(r[1] + r[2] - g.player.y) < 5f) timed = true;
                if (seen.add(key(g, timed))) q.add(save(g));
            }
        }
        for (int k = 0; k < lv.needles.size(); k++) if (lv.needles.get(k)[4] == -1f) felled.add(k);
        int miss = 0; StringBuilder sb = new StringBuilder(); for (int k = 0; k < got.length; k++) if (!got[k]) { miss++; sb.append(String.format(" (%.1f, %.1f)", lv.shards.get(k)[0], lv.shards.get(k)[1])); }
        ok(gate, "livello " + id + ": il portone si raggiunge (posti visitati " + n + ", colonna più lontana " + (int) far + " su " + lv.flagX + ")");
        if (id == 65) {                                 // la via alta di "Scarico": solo rimbalzando in testa a un nemico (prova con quello vero)
            boolean up = false;
            for (int wait = 0; wait < 300 && !up; wait += 7) {
                Game h = new Game(new MemorySave(), id); Enemy foe = null; for (Enemy e : h.enemies) if (e.type == Enemy.BEETLE && e.x0 > 145 && e.x0 < 149) foe = e; h.enemies.clear(); h.enemies.add(foe); foe.active = true; h.player.x = 138; h.player.y = 8.7f;
                for (int i = 0; i < wait; i++) { h.setInput(false, false, false, false); h.update(1 / 60f); }
                boolean hit = false;
                for (int i = 0; i < 400 && !up && h.player.x < 160; i++) {
                    float d = foe.x - h.player.x; boolean go = d > 0.4f || hit; hit |= foe.flatTime > 0;
                    h.setInput(!go && !hit && d < -0.4f, go, hit || d < 3.2f && !h.player.onGround || d < 3.2f && h.player.onGround && i % 3 == 0, false); h.hp = 3; h.update(1 / 60f);
                    if (h.player.onGround && Math.abs(h.player.y + h.player.h - 5f) < 0.05f && h.player.x > 151) up = true;
                }
            }
            ok(up, "livello 65: rimbalzando sul topo si sale sulla via alta");
            if (up) for (int k = 0; k < got.length; k++) if (lv.shards.get(k)[1] < 5f && lv.shards.get(k)[0] > 151 && lv.shards.get(k)[0] < 164 && !got[k]) { got[k] = true; miss--; }
        }
        StringBuilder lb = new StringBuilder(); for (int k : left) lb.append(" " + k / 1000 + "," + k % 1000); if (sky(id)) ok(left.isEmpty(), "livello " + id + ": ogni cassa si raggiunge col salto" + (left.isEmpty() ? "" : ", tranne" + lb));
        ok(miss == 0, "livello " + id + ": ogni gemma si raggiunge" + (miss == 0 ? "" : ", mancano" + sb));
        StringBuilder off = new StringBuilder(); for (int k = 0; k < on.length; k++) if (!on[k]) off.append(" " + lv.decks.get(k)[0] + "," + lv.decks.get(k)[1]);
        System.out.println("     rami e passerelle su cui non si sale:" + (off.length() == 0 ? " nessuno" : off));
        Game e0 = new Game(new MemorySave(), id);
        if (e0.cracked != null) {                       // nel masso crepato: si cade sulla cassa che regge il riccio, che cade, scoppia e lo spacca
            Game h = e0; int cx = h.cracked[0]; Enemy burr = h.coinFoe; h.enemies.clear(); h.enemies.add(burr); burr.active = true;
            for (int i = 0; i < 240; i++) { h.player.x = cx - 5f; h.player.y = h.cracked[1] - 1f; h.player.vy = 0; h.update(1 / 60f); }
            ok(!h.coinOwned && h.cracked != null && burr.mode == 0, "livello " + id + ": passandoci accanto il riccio del masso crepato resta appeso");
            h.player.x = burr.x + burr.w / 2 - h.player.w / 2; h.player.y = burr.y0 - 4f; h.player.vy = 0;
            for (int i = 0; i < 200 && !h.coinOwned; i++) { h.hp = 3; h.setInput(false, false, false, false); h.update(1 / 60f); }
            gotCoin = h.coinOwned && h.cracked == null;
        } else if (e0.coinFoe != null) {                       // ce l'ha un nemico: lo si aspetta e, quando arriva, giravolta
            Game h = e0; Enemy foe = h.coinFoe; h.enemies.clear(); h.enemies.add(foe); foe.active = true; h.player.x = foe.x0 - 2f; h.player.y = Math.max(0, ground(h.level, (int) h.player.x) - 2f);
            boolean fly = foe.type == Enemy.CROW || foe.type == Enemy.OWL; if (fly) { int best = 0, by = 99; for (int c = (int) foe.lo; c <= (int) foe.hi; c++) { int y = 0; while (y < h.level.h && !h.level.solid(c, y)) y++; if (y < by) { by = y; best = c; } } h.player.x = best + 0.2f; h.player.y = by - 1.3f; }
            for (int i = 0; i < 1500 && !h.coinOwned; i++) { h.hp = 3; boolean near = Math.abs(foe.x - h.player.x) < 2.2f && foe.y + 1.6f > h.player.y; h.setInput(false, false, fly && near && i % 40 < 20, near); h.update(1 / 60f); }
            gotCoin = h.coinOwned;
        }
        if (e0.coinCrate != null) {                     // è in una cassa sotto altre: ci si rimbalza sopra finché non sono finite
            Game h = new Game(new MemorySave(), id); h.enemies.clear(); int cx = h.coinCrate[0], row = 0; while (!h.level.solid(cx, row)) row++;
            h.player.x = cx + 0.19f; h.player.y = row - 2.5f;
            boolean below = h.coinCrate[1] > h.level.surfaceH; if (below) { row = h.coinCrate[1]; while (Level.crate(h.level.get(cx, row - 1))) row--; h.player.y = row - 2.5f; h.fireX = Float.NaN; }
            if (!below && row < h.coinCrate[1] && !Level.crate(h.level.get(cx, row))) {      // sta sotto un tetto: la apre un pinguino lanciato (o la giravolta)
                h = new Game(new MemorySave(), id); Enemy pen = null; for (Enemy e : h.enemies) if (e.type == Enemy.PENGUIN && Math.abs(e.x0 - cx) < 14) pen = e; h.enemies.clear(); if (pen != null) { h.enemies.add(pen); pen.active = true; }
                h.player.x = cx + 3.6f; h.player.y = h.coinCrate[1] - 0.3f;
                for (int i = 0; i < 1500 && !h.coinOwned; i++) { boolean near = pen != null && pen.mode == 1 && Math.abs(pen.x - h.player.x) < 2.6f; h.hp = 3; h.setInput(false, false, near || !h.player.onGround && h.player.vy < 0, false); h.update(1 / 60f); }
            }
            for (int i = 0; i < 1500 && !h.coinOwned; i++) { h.setInput(false, false, false, h.level.get(cx, (int) (h.player.y + h.player.h + 0.5f)) == Level.STEEL); h.update(1 / 60f); }
            gotCoin = h.coinOwned;
        }
        for (float[] m : e0.leaves) {                   // ogni mucchio di foglie si disperde con una giravolta; solo camminandoci no
            Game h = new Game(new MemorySave(), id); h.enemies.clear(); int k = e0.leaves.indexOf(m); float[] pile = h.leaves.get(k);
            h.player.x = m[0] - 1.9f; h.player.y = m[1] - 1.3f;
            for (int i = 0; i < 60; i++) { h.setInput(false, h.player.x < m[0] - 0.3f, false, false); h.update(1 / 60f); }
            boolean whole = pile[3] < 0f; int was = h.gems;
            for (int i = 0; i < 20; i++) { h.setInput(false, false, false, true); h.update(1 / 60f); }
            boolean fine = whole && pile[3] >= 0f && (m[2] == 1f ? h.coinOwned : h.gems > was);
            ok(fine, "livello " + id + ": mucchio di foglie a " + m[0]); if (m[2] == 1f) gotCoin = fine;
        }
        ok(gotCoin, "livello " + id + ": il gettone si raggiunge");
    }

    /** Le gemme sui salti si prendono saltando come viene: staccando presto o tardi, con un tocco breve o tenendo premuto. */
    static void natural(int id) {
        Level l0 = new Game(new MemorySave(), id).level; int n = 0, all = 0; StringBuilder sb = new StringBuilder();
        for (float[] q : l0.leaps) for (float off : new float[] {0.15f, 0.5f, 0.9f}) for (float hold : new float[] {0.12f, 0.3f, 1f}) {
            Game g = new Game(new MemorySave(), id); g.enemies.clear(); Body p = g.player;
            List<float[]> want = new ArrayList<float[]>(); for (float[] c : g.shards) if (c[0] > q[0] - 0.6f && c[0] < q[0] + 3.2f && c[1] < q[1] - 2.5f && c[1] > q[1] - 5.5f) want.add(c);
            p.x = q[0] - 4.5f; p.y = q[1] - p.h; int hit = 0; float t = -1;
            for (int i = 0; i < 130; i++) { if (t < 0 && p.x + p.w / 2 > q[0] - off) t = 0; g.setInput(false, true, t >= 0 && t < hold, false); g.update(1 / 60f); if (t >= 0) t += 1 / 60f; }
            for (float[] c : want) if (!g.shards.contains(c)) hit++;
            n++; if (hit == want.size() && hit == 3) all++; else sb.append(String.format(" [bordo %.0f, stacco %.2f, premuto %.2f: %d su %d]", q[0], off, hold, hit, want.size()));
        }
        ok(all >= n * 0.85f, "livello " + id + ": gemme sui salti prese con un salto naturale " + all + " su " + n + sb);
        // nemici: chi salta non si inceppa, chi vola passa ad altezza robot in ogni suo giro
        Game g = new Game(new MemorySave(), id); int k = g.enemies.size(); int[] turns = new int[k]; float[] still = new float[k], low = new float[k], px = new float[k]; float[] d = new float[k];
        Arrays.fill(low, 99f);
        for (int i = 0; i < 1800; i++) {
            g.invuln = 99; g.player.x = 3; g.player.y = -6; g.player.vy = 0; for (Enemy e : g.enemies) e.active = true; g.update(1 / 60f);
            for (int j = 0; j < k; j++) { Enemy e = g.enemies.get(j); if (e.dir != d[j]) { turns[j]++; d[j] = e.dir; } if (Math.abs(e.x - px[j]) < 1e-4f) still[j]++; px[j] = e.x;
                int ty = (int) Math.floor(e.y + e.h * 0.5f); while (ty < g.level.h && !g.level.ground((int) (e.x + e.w / 2), ty) && g.level.get((int) (e.x + e.w / 2), ty) != Level.CLOUD) ty++; low[j] = Math.min(low[j], ty - e.y - e.h); }
        }
        for (int j = 0; j < k; j++) { Enemy e = g.enemies.get(j);
            if (e.type == Enemy.ACORN && g.level.theme == 0) ok(still[j] < 900 && turns[j] < 25, "     cavalletta di colonna " + (int) e.x0 + ": ferma " + (int) (still[j] / 18) + "% del tempo, giri " + turns[j]);
            if (e.type == Enemy.CROW) ok(low[j] < 0.6f, "     vespa di colonna " + (int) e.x0 + ": scende fino a " + low[j] + " dal suolo (il robot è alto 1,2)"); }
    }

    /** Riga del prato nella colonna x, -1 se è vuoto o acqua. */
    static int ground(Level l, int x) { for (int y = 0; y < Math.min(l.h, l.surfaceH); y++) if (l.get(x, y) == Level.GROUND) return y; return -1; }

    static int crates(Level l) { int n = 0; for (int x = 0; x < l.w; x++) for (int y = 0; y < l.h; y++) if (Level.crate(l.get(x, y))) n++; return n; }

    /**
     * Le stanze di casse si attraversano: dal bordo dell'isolotto, di cassa in cassa, aggiustando la mira in aria con fino a mezza casella d'errore. Sul legno,
     * sulla TNT e sulla molla si rimbalza; sulla rinforzata ci si ferma e si salta. Tocca infine l'isolotto dopo.
     */
    static void rooms(int id) {
        Level l0 = new Game(new MemorySave(), id).level;
        if (l0.crateRooms) {                            // si cade in acqua con mezza stanza rotta: torna intera, e il conto delle gemme anche
            Game g = new Game(new MemorySave(), id); g.enemies.clear(); Body p = g.player; int n0 = crates(g.level), g0 = g.gems + g.shards.size(); p.x = 22.2f; p.y = 22f; p.vy = 5f;
            int least = n0; boolean fell = false; for (int i = 0; i < 900; i++) { fell |= g.state != Game.PLAYING; g.setInput(false, !fell && p.x < 26f && i > 10, false, false); g.update(1 / 60f); least = Math.min(least, crates(g.level)); }
            ok(least < n0 && crates(g.level) == n0 && g.gems + g.shards.size() == g0, "livello " + id + ": dopo una caduta le casse della stanza tornano (" + n0 + ", poi " + least + ", poi " + crates(g.level) + "; gemme " + g.gems + ")");
        }
        for (float[] q : l0.routes) {
            int m = (q.length - 1) / 2, ok = 0, n = 0; boolean hold = q[0] == 1; String why = "";
            int g0 = (int) q[1]; while (ground(l0, g0) < 0) g0--; int R = ground(l0, g0);                       // l'ultima colonna dell'isolotto di partenza
            int g1 = (int) q[2 * m - 1] + 1; while (l0.get(g1, R) != Level.GROUND) g1++;
            for (float aim : new float[] {-0.45f, 0f, 0.45f}) for (float off : new float[] {0.1f, 0.5f, 0.9f}) {
                Game g = new Game(new MemorySave(), id); g.enemies.clear(); Body p = g.player; p.x = g0 - 1.6f; p.y = R - p.h; int k = 0, press = 0; boolean won = false, was = false, second = false; float from = R; StringBuilder w = new StringBuilder();
                for (int i = 0; i < 2400; i++) {
                    float cx = p.x + p.w / 2, tx = k < m ? q[1 + 2 * k] + 1 + aim : g1 + 1.2f, need = tx - cx, v0 = p.vy; boolean right = need > 0.15f, L = need < -0.35f;
                    if (p.onGround) { boolean start = cx < g0 + 1; if (start && cx > g0 + 1 - off || !start && press == 0) { press = !start && !hold ? 8 : 34; if (was) { press++; was = false; } second = false; from = p.y + p.h; } if (start) { right = true; L = false; } }
                    if (press > 0) press--;
                    boolean J = press > 0 || hold && !p.onGround && k > 0 || !p.onGround && p.vy > 0 && k > 0 && Math.abs(need) > 3.4f && press == 0 && i % 2 == 0;      // in ritardo: doppio salto
                    if (was && p.onGround) J = false;                                                    // atterrato col tasto ancora giù: si lascia e si ripreme
                    if (k < m && !p.onGround && !second && from - q[2 + 2 * k] > 4.6f && p.vy > -6f && p.vy < 6f) { if (was) J = false; else { J = true; second = true; } }      // più in alto di un salto: doppio salto
                    was = J; g.setInput(L, right, J, false); g.update(1 / 60f);
                    cx = p.x + p.w / 2;
                    if (g.state != Game.PLAYING) { w.append(" acqua " + Math.round(cx * 10) / 10f); break; }
                    boolean touch = p.vy < -12f && v0 > 0f || p.onGround;
                    if (touch) {
                        if (cx > g1 - 0.3f && p.onGround) { won = k >= m; if (!won) w.append(" a terra dopo " + k); break; }
                        for (int t = m - 1; t >= k; t--) if (cx > q[1 + 2 * t] - 0.5f && cx < q[1 + 2 * t] + 3.5f && Math.abs(p.y + p.h - q[2 + 2 * t]) < 0.7f) { k = t + 1; from = q[2 + 2 * t]; second = false; w.append(" " + Math.round(cx * 10) / 10f); if (p.onGround) press = 0; break; }
                    }
                }
                n++; if (won) ok++; else why = "  [mira " + aim + " stacco " + off + ":" + w + "]";
            }
            int easy = ease(id, q, g0, g1, R);                         // gradualità: d'estate si passa quasi sempre anche giocando male
            ok(ok >= n * 0.75f && easy >= (id == 63 ? 88 : id >= 87 ? 75 : 97), "livello " + id + ": stanza fra le colonne " + g0 + " e " + g1 + " attraversata " + ok + " volte su " + n + ", giocando male " + easy + "%" + (ok == n ? "" : why));
        }
    }

    /**
     * Quanto è facile una stanza: qui il robot gioca come chi la vede per la prima volta. Tiene la direzione finché gli pare di essere sopra la cassa dopo, e si
     * sbaglia fino a una casella; tiene premuto il salto quando il prossimo è lontano o più in alto; se si accorge di essere corto il doppio salto gli viene una
     * volta su due. Traversate riuscite su cento.
     */
    static int ease(int id, float[] q, int g0, int g1, int R) { int ok = 0; for (int n = 0; n < 100; n++) if (novice(id, q, g0, g1, R, new Random(n * 31L + id))) ok++; return ok; }
    static boolean novice(int id, float[] q, int g0, int g1, int R, Random rnd) {
        Game g = new Game(new MemorySave(), id); g.enemies.clear(); Body p = g.player; p.x = g0 - 1.6f; p.y = R - p.h; int m = (q.length - 1) / 2;
        g.setInput(false, false, false, false); for (int i = 0; i < 10; i++) g.update(1 / 60f);
        float tx = 0, ty = R, v0 = 0; int hold = 0; boolean air = false, save = false, was = false; float edge = g0 + 1 - 1.1f * rnd.nextFloat();
        for (int i = 0; i < 1500; i++) {
            float cx = p.x + p.w / 2; boolean J = false, right = true;
            if (!air && cx < edge) { g.setInput(false, true, false, false); g.update(1 / 60f); if (g.state != Game.PLAYING) return false; continue; }
            if (!air || p.onGround || p.vy < -12f && v0 >= 0f) {
                if (p.onGround && cx > g1) return true;
                tx = g1 + 1.4f; ty = R; for (int t = 0; t < m; t++) if (q[1 + 2 * t] + 1 > cx + 1.8f) { tx = q[1 + 2 * t] + 1; ty = q[2 + 2 * t]; break; }
                hold = tx - cx > 5f || ty < p.y + p.h - 1.2f ? 60 : p.onGround && tx - cx > 3f ? 8 : 0; tx += (rnd.nextFloat() * 2 - 1) * 1f; save = rnd.nextBoolean(); J = p.onGround && !was; air = true;
            } else if (hold-- > 0) J = true;
            if (cx > tx) right = false;
            if (save && p.vy > 4f && p.y + p.h > ty - 3f && cx < tx - 2.2f) { if (was) J = false; else { J = true; save = false; hold = 0; } }
            v0 = p.vy; was = J; g.setInput(false, right, J, false); g.update(1 / 60f);
            if (g.state != Game.PLAYING) return false;
        }
        return false;
    }

    /** La telecamera non segue i salti: né saltando sul posto, né salendo su una chioma alta fino a sei caselle; altrove si muove piano. */
    static void camera(int id) {
        Level l0 = new Game(new MemorySave(), id).level; float worst = 0f, speed = 0f, jumpMax = 0f; String at = ""; if (l0.follow && !l0.decks.isEmpty()) return;      // dove il quadro segue il robot sui rami non è fermo per scelta
        for (int[] d : l0.decks) if (d[3] >= 2) {
            Game g = new Game(new MemorySave(), id); g.enemies.clear(); Body p = g.player; float cx = d[0] + d[2] / 2f; int gy = d[1] + 1; while (gy < l0.h && !l0.ground((int) cx, gy)) gy++;
            boolean near = gy - d[1] <= 6;
            p.x = cx; p.y = gy - p.h; g.setInput(false, false, false, false); for (int i = 0; i < 200; i++) g.update(1 / 60f);
            float c0 = g.camY; for (int i = 0; i < 60; i++) { g.setInput(false, false, i < 30, false); g.update(1 / 60f); jumpMax = Math.max(jumpMax, Math.abs(g.camY - c0)); }
            int row = d[1]; while (l0.solid((int) cx, row - 1)) row--;
            p.x = cx; p.y = row - p.h - 0.1f; p.vy = 0; float prev = g.camY, m = 0f;
            for (int i = 0; i < 200; i++) { g.setInput(false, false, i > 60 && i < 90, false); g.update(1 / 60f); m = Math.max(m, Math.abs(g.camY - c0)); speed = Math.max(speed, Math.abs(g.camY - prev) * 60f); prev = g.camY; }
            if (near && m > worst) { worst = m; at = " (chioma " + d[0] + "," + d[1] + ")"; }
        }
        ok(jumpMax < 0.05f, "livello " + id + ": saltando da terra la telecamera sta ferma (" + jumpMax + ")");
        ok(worst < 0.35f, "livello " + id + ": salendo sulle chiome e saltandoci sopra la telecamera sta ferma (" + worst + at + ")");
        ok(speed < 6f, "livello " + id + ": sulle chiome più alte sale piano (" + speed + " caselle al secondo)");
        Game g = new Game(new MemorySave(), id); g.enemies.clear(); g.level.thorns.clear(); g.level.jets.clear(); g.level.gusts.clear(); g.level.presses.clear(); g.fireX = Float.NaN; float lo = 99, hi = 0, v = 0; for (int x = 3; x < l0.flagX; x++) { if (l0.underOpen && x >= l0.underX0 && x <= l0.underX1) continue; Body p = g.player; if (l0.still && l0.get(x, 0) == Level.GROUND) continue; int gy = 0; while (gy < l0.h && l0.get(x, gy) != Level.GROUND && l0.get(x, gy) != Level.QUICK && !l0.slope(x, gy)) gy++; if (gy >= l0.h || l0.get(x, gy) == Level.QUICK) continue; p.x = x + 0.2f; p.y = gy - p.h; p.vy = 0; for (int i = 0; i < (sky(id) ? 240 : 90); i++) { g.setInput(false, false, false, false); g.update(1 / 60f); } float q = p.y + p.h - g.camY; if (g.level.underX1 > g.level.underX0 && p.x > g.level.underX0 - 2 && p.x < g.level.underX1 + 2) continue;      // le grotte hanno la loro inquadratura
            if (q < 3.8f && lo > 3.8f || q > 11.5f && hi < 11.5f) System.out.println("     riga " + q + " in colonna " + x);
            lo = Math.min(lo, q); hi = Math.max(hi, q); }
        ok(lo > (l0.still ? 2.9f : 3.8f) && hi < 11.5f, "livello " + id + ": il robot a terra sta fra la riga " + lo + " e la " + hi + " su 12");
    }

    static void rules(int id) {
        Game g = new Game(new MemorySave(), id); Level lv = g.level;
        int hung = 0, brick = 0;
        for (int x = 0; x < lv.w; x++) for (int y = 0; y < lv.h; y++) {
            char c = lv.get(x, y);
            if (c == Level.BRICK || c == Level.SECRET) brick++;
            if (!lv.crateRooms && !lv.crated && (c == Level.BONUS || c == Level.STEEL) && !lv.solid(x, y + 1) && lv.get(x, y + 1) != Level.CLOUD) { hung++; System.out.println("     cassa sospesa in " + x + ", " + y); }
        }
        ok(brick == 0 && hung == 0, "livello " + id + ": niente mattoncini e niente casse a mezz'aria (" + brick + ", " + hung + ")");
        ok(g.gemTotal >= 100, "livello " + id + ": gemme " + g.gemTotal);
        int in = 0;
        for (float[] c : lv.shards) { int x = (int) Math.floor(c[0] + 0.5f), y = (int) Math.floor(c[1] + 0.5f); if (lv.solid(x, y)) { in++; System.out.println("     gemma dentro qualcosa in " + c[0] + ", " + c[1]); } }
        ok(in == 0, "livello " + id + ": nessuna gemma dentro una cassa o nel terreno");
        for (Enemy e : g.enemies) { boolean s = false; if (e.type == Enemy.SUNNY) continue; for (int x = (int) e.x; x <= (int) (e.x + e.w - 0.01f); x++) for (int y = (int) e.y; y <= (int) (e.y + e.h - 0.3f); y++) if (lv.solid(x, y)) s = true; if (s) { ok(false, "livello " + id + ": nemico " + e.type + " dentro qualcosa in " + e.x + ", " + e.y); } if (e.x < 14 && e.type != Enemy.CHESTNUT) ok(false, "nemico troppo vicino alla partenza"); }
        // per quaranta secondi i nemici fanno la loro ronda: nessuno resta incastrato né cade
        int n = g.enemies.size(); g.invuln = 1e9f; for (Enemy e : g.enemies) e.active = true;
        float[] lo = new float[n], hi = new float[n]; Arrays.fill(lo, 1e9f); Arrays.fill(hi, -1e9f);
        for (int i = 0; i < 2400; i++) { g.player.x = 4; g.player.y = -6; g.player.vy = 0; g.update(1 / 60f); for (int k = 0; k < n; k++) { Enemy e = g.enemies.get(k); e.active = true; lo[k] = Math.min(lo[k], e.x); hi[k] = Math.max(hi[k], e.x); } }
        for (int k = 0; k < n; k++) { Enemy e = g.enemies.get(k); if (e.dead) ok(false, "livello " + id + ": il nemico " + e.type + " di colonna " + (int) e.x0 + " cade fuori"); else if ((e.type == Enemy.BEETLE || e.type == Enemy.HOG || e.type == Enemy.SNAIL) && hi[k] - lo[k] < 1.5f) ok(false, "livello " + id + ": il nemico " + e.type + " di colonna " + (int) e.x0 + " è incastrato"); }
        ok(true, "livello " + id + ": " + n + " nemici in ronda");
    }

    /** -Doff=true: tutto da capo senza energia; -Ddry=true: e senza mai prendere una bolla. */
    public static void main(String[] a) throws Exception {
        Charge.off = Boolean.getBoolean("off");
        for (int id : a.length > 0 ? new int[] {Integer.parseInt(a[0])} : new int[] {1, 13, 29, 60, 61, 62, 63, 3, 15, 31, 65, 67, 11, 23, 33, 75, 77, 79, 81, 83, 86, 87, 90, 92, 94, 95, 98, 99, 100, 101, 102, 103, 104, 105}) { rules(id); camera(id); natural(id); rooms(id); explore(id); }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        System.exit(bad == 0 ? 0 : 1);
    }
}
