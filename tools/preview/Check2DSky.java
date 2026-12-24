import com.valeriodipaolo.platformgame.core.*;
import java.util.*;

/**
 * Mondi alti dei livelli 2D del cielo (SkyLevels): si arriva al tempio e a tutte le gemme? Un robot prova salti a caso ma sensati (verso un'isola,
 * un masso o una gemma, scegliendo quando partire e quanto tenere premuto) da ogni posto già raggiunto, con i massi e le correnti veri.
 */
public class Check2DSky {
    static int bad;
    static void ok(boolean c, String s) { System.out.println((c ? "OK   " : "FALLITO ") + s); if (!c) bad++; }
    static final float DT = 1 / 60f;

    static Game g; static Level lv; static Random r = new Random(5);
    /** Un posto dove stare: isola (indice) o masso (indice, mov). */
    static final class Node { int i; boolean mov; int rate = -1; Node from; float x0, x1; }

    /** Il piano d'appoggio alla colonna x più vicino alla riga hint. */
    static float topAt(int x, int hint) {
        float best = Float.NaN;
        for (int y = Math.max(0, hint - 7); y < Math.min(lv.h, hint + 8); y++) {
            float t = lv.slope(x, y) ? y + 0.5f : lv.solid(x, y) && lv.get(x, y) != Level.UNDER && !lv.solid(x, y - 1) && !lv.slope(x, y - 1) ? y : Float.NaN;
            if (t == t && (best != best || Math.abs(t - hint) < Math.abs(best - hint))) best = t;
        }
        return best;
    }

    /** Mette il robot fermo sul posto n; false se non ci si regge. */
    static boolean stand(Node n) {
        g.newLife();
        if (n.mov) {
            float[] p = new float[2], m = lv.movers.get(n.i);
            g.time = r.nextFloat() * 40f; Sky2D.at(m, g.time, p);
            g.player.x = p[0] + 0.2f + (m[3] - 1.0f) * r.nextFloat(); g.player.y = p[1] - g.player.h - 0.03f;
        } else {
            int[] s = lv.isles.get(n.i); int x = s[0] + r.nextInt(s[1] - s[0] + 1); float t = topAt(x, (s[2] + s[3]) / 2); if (t != t) return false;
            g.time = r.nextFloat() * 40f; g.player.x = x + 0.19f; g.player.y = t - g.player.h - 0.6f;
        }
        for (int k = 0; k < 12; k++) { g.setInput(false, false, false, false); g.invuln = 9; g.update(DT); }
        return g.player.onGround && g.state == Game.PLAYING;
    }

    static boolean on(Node n) {
        if (!g.player.onGround) return false;
        if (n.mov) return g.ride == n.i;
        int[] s = lv.isles.get(n.i); float cx = g.player.x + 0.31f, f = g.player.y + g.player.h;
        return g.ride < 0 && cx > s[0] - 0.3f && cx < s[1] + 1.3f && f > Math.min(s[2], s[3]) - 6 && f < Math.max(s[2], s[3]) + 6 && Math.abs(topAt((int) cx, (int) f) - f) < 0.7f;
    }

    /** Un tentativo verso (tx, ty) (che può muoversi): vero se si arriva su goal, o se si prende la gemma. */
    static boolean attempt(Node goal, float[] gem) {
        int wait = r.nextInt(90), hold = 4 + r.nextInt(26), j2 = wait + 10 + r.nextInt(34), hold2 = 4 + r.nextInt(26), lead = r.nextInt(3) == 0 ? 0 : r.nextInt(26); boolean spin = r.nextInt(6) == 0;
        float off = 2.5f * (r.nextFloat() - 0.5f); float[] p = new float[2]; int still = 0;
        for (int k = 0; k < 330; k++) {
            float tx;
            if (gem != null) tx = gem[0] + 0.5f + off * 0.25f;
            else if (goal.mov) { float[] m = lv.movers.get(goal.i); Sky2D.at(m, g.time + 0.25f, p); tx = p[0] + m[3] / 2 + off * 0.3f; }
            else { int[] s = lv.isles.get(goal.i); float cx = g.player.x + 0.31f; tx = cx < s[0] ? s[0] + 1.1f + Math.abs(off) : cx > s[1] + 1 ? s[1] - 0.1f - Math.abs(off) : cx; }
            if (gem == null && !goal.mov) {                                  // il piano è più in alto, e c'è una corrente: ci si fa portare su prima di uscirne
                float cx = g.player.x + 0.31f, row = Math.min(lv.isles.get(goal.i)[2], lv.isles.get(goal.i)[3]);
                if (g.player.y + g.player.h > row - 1.0f) for (float[] d : lv.drafts) if (d[2] < row && (cx > d[0] - 0.2f && cx < d[1] + 0.2f || (d[0] - cx) * (tx - cx) > 0 && Math.abs(d[0] - cx) < Math.abs(tx - cx))) tx = (d[0] + d[1]) / 2 + off * 0.3f;
            }
            float dx = tx - g.player.x - 0.31f;
            boolean go = k >= wait - lead, jump = k >= wait && k < wait + hold || k >= j2 && k < j2 + hold2;
            g.invuln = 9; g.hp = 3;
            g.setInput(go && dx < -0.12f, go && dx > 0.12f, jump, spin && k > j2 + hold2);
            g.update(DT);
            if (g.state != Game.PLAYING) return false;
            if (gem != null) { if (!g.shards.contains(gem) && (g.coin != null || gem != COIN)) return true; }
            else if (k > wait && on(goal)) { if (++still > 3) return true; } else still = 0;
        }
        return false;
    }
    /** Fulmini globulari, aquile e temporali non passano mai dentro la roccia. */
    static void clear(int id) {
        StringBuilder bad = new StringBuilder();
        g = new Game(new MemorySave(), id); lv = g.level; g.viewW = 26.7f;
        List<Enemy> all = new ArrayList<Enemy>(g.enemies);
        for (Enemy e : all) if (e.type == Enemy.SUNNY || e.type == Enemy.EAGLE || e.type == Enemy.STORM) {
            g.enemies.clear(); g.enemies.add(e); float ox = e.x, oy = e.y; int in = 0;
            for (int k = 0; k < 1500; k++) {
                g.newLife(); g.invuln = 9; g.player.x = Math.max(1, ox - 9 + (k % 750) * 0.02f); g.player.y = Math.max(1, Math.min(lv.h - 3, oy + 3)); g.update(DT);
                for (int y = (int) Math.floor(e.y + 0.15f); y <= (int) Math.floor(e.y + e.h - 0.15f); y++) for (int x = (int) Math.floor(e.x + 0.15f); x <= (int) Math.floor(e.x + e.w - 0.15f); x++) if (lv.ground(x, y)) { in++; y = 999; break; }
            }
            if (in > 0) bad.append(String.format(" tipo %d a %.0f,%.0f (%d)", e.type, ox, oy, in));
        }
        ok(bad.length() == 0, "livello " + id + ": niente nemici dentro la roccia" + bad);
    }
    static final float[] COIN = new float[2];

    static void level(int id) {
        g = new Game(new MemorySave(), id); lv = g.level; g.viewW = 26.7f; g.enemies.clear();
        List<Node> all = new ArrayList<Node>();
        for (int i = 0; i < lv.isles.size(); i++) { Node n = new Node(); n.i = i; all.add(n); }
        for (int i = 0; i < lv.movers.size(); i++) { Node n = new Node(); n.i = i; n.mov = true; all.add(n); }
        for (Node n : all) {
            if (!n.mov) { n.x0 = lv.isles.get(n.i)[0]; n.x1 = lv.isles.get(n.i)[1] + 1; continue; }
            float[] p = new float[2]; n.x0 = 1e9f; n.x1 = -1e9f; for (float t = 0; t < 40; t += 0.25f) { Sky2D.at(lv.movers.get(n.i), t, p); n.x0 = Math.min(n.x0, p[0]); n.x1 = Math.max(n.x1, p[0] + lv.movers.get(n.i)[3]); }
        }
        ArrayDeque<Node> q = new ArrayDeque<Node>(); all.get(0).rate = 100; q.add(all.get(0));
        while (!q.isEmpty()) {
            Node a = q.poll();
            for (Node b : all) {
                if (b.rate >= 0 && b.rate >= 25 || b == a || b.x0 > a.x1 + 14 || b.x1 < a.x0 - 14) continue;
                int got = 0, n = 0;
                for (; n < 220; n++) { if (!stand(a)) continue; if (attempt(b, null)) got++; if (n == 90 && got == 0) break; if (got >= 12) break; }
                int rate = got == 0 ? -1 : Math.max(1, 100 * got / Math.max(1, n));
                if (rate > b.rate) { boolean fresh = b.rate < 0; b.rate = rate; if (fresh) { b.from = a; q.add(b); } }
            }
        }
        StringBuilder no = new StringBuilder(); int gate = -1;
        for (Node n : all) {
            if (n.rate < 0) no.append(n.mov ? " masso " : " isola ").append(String.format("%.0f-%.0f", n.x0, n.x1));
            if (!n.mov && lv.isles.get(n.i)[0] <= lv.flagX && lv.isles.get(n.i)[1] >= lv.flagX) gate = all.indexOf(n);
        }
        if (System.getProperty("rep") != null) for (Node n : all) System.out.printf("     %s %.0f-%.0f  %d%%  da %s%n", n.mov ? "masso" : "isola", n.x0, n.x1, n.rate, n.from == null ? "-" : String.format("%.0f", n.from.x0));
        ok(gate >= 0 && all.get(gate).rate > 0, "livello " + id + ": si arriva al tempio");
        int hard = 0; StringBuilder hs = new StringBuilder(); for (Node n = gate >= 0 ? all.get(gate) : null; n != null && n.from != null; n = n.from) if (n.rate < 4) { hard++; hs.append(String.format(" %.0f->%.0f (%d%%)", n.from.x0, n.x0, n.rate)); }
        ok(hard == 0, "livello " + id + ": nessun passaggio obbligato quasi impossibile" + hs);
        ok(no.length() == 0, "livello " + id + ": si raggiunge ogni isola e ogni masso" + no);
        // le gemme (e il gettone): dal posto raggiunto più vicino
        List<float[]> items = new ArrayList<float[]>(); for (float[] s : lv.shards) items.add(s); if (lv.coin != null) { COIN[0] = lv.coin[0]; COIN[1] = lv.coin[1]; items.add(COIN); }
        int miss = 0; StringBuilder ms = new StringBuilder();
        for (float[] it : items) {
            List<Node> near = new ArrayList<Node>(); for (Node n : all) if (n.rate > 0 && it[0] > n.x0 - 11 && it[0] < n.x1 + 11) near.add(n);
            final float[] f = it; Collections.sort(near, new Comparator<Node>() { public int compare(Node a, Node b) { return Float.compare(d(a, f), d(b, f)); } });
            boolean got = false;
            for (int t = 0; t < 700 && !got; t++) for (int k = 0; k < Math.min(14, near.size()) && !got; k++) {
                g.shards.clear(); float[] gem = it == COIN ? COIN : new float[] {it[0], it[1]}; if (it != COIN) g.shards.add(gem); g.coin = it == COIN ? new float[] {it[0], it[1]} : null;
                if (stand(near.get(k)) && (it != COIN && !g.shards.contains(gem) || attempt(null, gem))) got = true;
            }
            if (!got) { miss++; ms.append(String.format(" %s%.0f,%.0f", it == COIN ? "GETTONE " : "", it[0], it[1])); }
        }
        ok(miss == 0, "livello " + id + ": tutte le " + lv.shards.size() + " gemme e il gettone si prendono" + ms);
        ok(g.gemTotal >= 100, "livello " + id + ": almeno cento gemme (" + g.gemTotal + ")");
    }
    static float d(Node n, float[] f) { return Math.max(0, Math.max(n.x0 - f[0], f[0] - n.x1)) + (n.mov ? 0.5f : Math.abs(lv.isles.get(n.i)[2] - f[1]) * 0.3f); }

    public static void main(String[] a) {
        for (int id : a.length > 0 ? new int[] {Integer.parseInt(a[0])} : new int[] {49, 51, 53}) { clear(id); level(id); }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        System.exit(bad == 0 ? 0 : 1);
    }
}
