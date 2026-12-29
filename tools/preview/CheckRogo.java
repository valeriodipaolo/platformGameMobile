import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

/** Livello 31 (id 20), la corsa nel rogo: un robot corre dall'inizio alla fine, con i tempi di nemici e getti sfasati, e deve prendere tutto. */
public class CheckRogo {
    static int fails;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) fails++; }

    static boolean pit(World3D w, float x, float z) { return w.cell((int) Math.floor(x + w.HALF), (int) Math.floor(z)) == World3D.PIT; }

    /** Una corsa intera. Restituisce {gemme mancanti, gettone preso, colpi, vite perse, secondi}. */
    static float[] go(float shift, boolean coin, boolean dbg) {
        World3D w = new World3D(new MemorySave(), 20);
        w.time = shift;
        for (Enemy3 e : w.enemies) e.t += shift * 1.37f + e.z * 0.11f * shift;
        java.util.List<float[]> todo = new java.util.ArrayList<float[]>(w.gemsList);
        int lives = (-w.deaths), hits = 0, lastHp = w.hp;
        float cz = w.coin[2], cx = w.coin[0], t = 0, hold = 0, prevVy = 0;
        boolean second = false, toCoin = false, back = false;
        for (; t < 120 && w.state != World3D.WON; t += 1f / 60f) {
            // la corsia: quella della prossima gemma; per il gettone, un salto di traverso all'andata e uno al ritorno
            float tx = w.px, best = 1e9f;
            for (float[] g : w.gemsList) if (g[2] > w.pz + 0.1f && g[2] < best && g[2] < w.pz + 16f) { best = g[2]; tx = g[0]; }
            if (best > 1e8f) tx = 1f * Math.signum(Math.round(w.px));
            boolean want = false;
            if (coin && w.pz > cz - 12f && w.pz < cz + 5f) {
                if (w.pz < cz - 7.5f) tx = 1f;
                else if (w.coin != null) { tx = cx; if (!toCoin && w.onGround) { want = true; toCoin = true; } }
                else { tx = 1f; if (!back && w.onGround) { want = true; back = true; } }
            }
            if (w.onGround && Math.abs(tx - w.px) > 0.5f && pit(w, w.px + Math.signum(tx - w.px), w.pz + 0.3f) && !(toCoin && !back) && !back)      // accanto c'è la lava: aspetta sul bordo della corsia
                tx = (float) Math.floor(w.px + w.HALF) + 0.5f - w.HALF + 0.2f * Math.signum(tx - w.px);
            float jx = Math.abs(tx - w.px) < 0.08f ? 0 : Math.signum(tx - w.px);
            float v = w.cartSpeed(w.pz);
            int run = 0;
            if (w.onGround && pit(w, w.px, w.pz + v * 0.05f)) { while (pit(w, w.px, w.pz + v * 0.05f + run)) run++; if (run < 16 && !(jx != 0 && !pit(w, tx, w.pz + 0.5f))) { want = true; second = run > 5; } }
            for (float[] l : w.logs) { float d = l[0] - w.pz; if (w.onGround && d > 0 && d < v * 0.36f) want = true; }
            if (want && hold <= 0 && w.onGround) hold = 0.3f;
            boolean j = hold > 0;
            hold -= 1f / 60f;
            if (second && !w.onGround && hold < -0.02f && w.vy < 1.5f) { j = true; second = false; hold = 0.3f; }
            w.setInput(jx, 0, j, false);
            w.update(1f / 60f);
            if (w.hp < lastHp) { hits++; if (dbg) System.out.printf("   colpo a z=%.1f x=%.1f y=%.1f%n", w.pz, w.px, w.py); w.hp = w.maxHp; }
            lastHp = w.hp;
            if ((-w.deaths) < lives) { if (dbg) System.out.printf("   caduto/raggiunto a z=%.1f x=%.1f fuoco=%.1f%n", w.pz, w.px, w.fireZ); break; }
        }
        if (dbg) for (float[] g : w.gemsList) System.out.printf("   gemma mancata x=%.1f y=%.1f z=%.1f%n", g[0], g[1], g[2]);
        return new float[] {w.gemsList.size(), w.coin == null || w.coinOwned ? 1 : 0, hits, lives - (-w.deaths), t, todo.size(), w.gemTotal};
    }

    public static void main(String[] a) {
        boolean dbg = Boolean.getBoolean("dbg");
        World3D w = new World3D(new MemorySave(), 20);
        ok(w.inCart() && Levels3W.isRun(20), "il livello 31 è una corsa come le altre");
        float[] r = null;
        int full = 0, n = 24, hits = 0;
        for (int i = 0; i < n; i++) {
            float[] q = go(i * 0.37f, true, dbg);
            hits += q[2];
            if (q[0] == 0 && q[1] == 1 && q[3] == 0) full++; else if (dbg) System.out.println("  sfasamento " + i + ": " + java.util.Arrays.toString(q));
            r = q;
        }
        ok(full == n, "tutte le gemme e il gettone in una corsa sola, con qualunque tempo dei pericoli: " + full + " su " + n + " (colpi " + hits + ")");
        ok(hits == 0, "nella corsia delle gemme non si viene mai colpiti: " + hits);
        ok(r[6] >= 100, "gemme: " + r[6] + ", durata " + r[4] + " s");
        System.out.println(fails == 0 ? "TUTTO OK" : fails + " FALLITI");
        System.exit(fails == 0 ? 0 : 1);
    }
}
