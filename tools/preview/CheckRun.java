import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;
import java.util.*;

/**
 * Le corse nel cielo (55, la corsa al tramonto, e 43, dietro all'angioletto): un robot segue le gemme dall'inizio alla fine, con i pericoli sfasati ogni volta in modo diverso, e deve
 * prenderle tutte in una corsa sola senza cadere. A parte, il gettone: un segreto a cui si arriva solo con un doppio salto in volo.
 */
public class CheckRun {
    static int fails, ID = 55;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) fails++; }
    static final boolean DBG = Boolean.getBoolean("dbg");

    static float under(World3D w, float x, float z) { float y = w.groundUnder(x, z, w.py + 1.6f); return y == y ? y : -1000f; }
    static boolean hole(World3D w, float x, float z) { return under(w, x, z) < -2f || under(w, x, z) < w.py - 5.5f && under(w, x, z) < 0f; }

    /** Una corsa. In lost le gemme mancate {x, y, z}; risultato {gettone, colpi, cadute, secondi, gemme in tutto}. */
    static float[] go(float shift, boolean coin, List<float[]> lost) {
        World3D w = new World3D(new MemorySave(), ID);
        w.time = shift;
        for (Enemy3 e : w.enemies) { e.t += e.type == Enemy3.STAR ? 0 : shift * 1.37f + e.z * 0.11f * shift; if (e.type != Enemy3.BELL) e.hopT += shift * 0.7f; if (e.type == Enemy3.STAR && e.mode == 0) { float u = (shift * 0.61f + e.z * 0.37f) % 1f; e.x = e.x0 + (e.x - e.x0) * u; e.y = e.y0 + (e.y - e.y0) * u; } }
        int hits = 0, falls = 0, lastHp = w.hp, lives = w.lives; float t = 0, hold = 0; boolean second = false, got = false; float side = shift % 1f - 0.5f;
        float[] c = w.coin.clone(); int leap = 0;
        for (; t < 150 && w.state != World3D.WON; t += 1f / 60f) {
            float v = w.cartSpeed(w.pz), tx = w.px, best = 1e9f;
            for (float[] g : w.gemsList) if (g[2] > w.pz + 0.15f && g[2] < best && g[2] < w.pz + 16f) { best = g[2]; tx = g[0]; }
            if (best > 1e8f) tx = Math.max(-1f, Math.min(1f, w.px));
            // non ci si sposta di lato sul vuoto: si aspetta che la strada si allarghi
            if (w.onGround && Math.abs(tx - w.px) > 0.4f) { float s = Math.signum(tx - w.px); boolean bad = false; for (float q = 0.4f; q <= Math.abs(tx - w.px) + 0.01f; q += 0.3f) if (hole(w, w.px + s * q, w.pz + v * q / 6f)) bad = true; if (bad) tx = w.px; }
            boolean flying = !w.onGround && w.vy > 0;
            boolean want = false;
            if (w.onGround) {
                float here = w.py, a = under(w, w.px, w.pz + v * 0.05f + 0.35f), b = under(w, w.px, w.pz + v * 0.16f + 0.5f);
                if (hole(w, w.px, w.pz + v * 0.05f + 0.3f)) { int run = 0; while (run < 40 && hole(w, w.px, w.pz + 0.3f + v * 0.05f + run * 0.5f)) run++; want = true; second = run > 13; }
                else if (b > here + 0.4f && b < here + 1.6f) { want = true; second = false; }
            }
            if (coin && ID == 59) {                                  // la ferrovia: prese le gemme dell'ultimo lancio si sterza sul faraglione, poi un salto riporta sui binari
                if (w.pz > c[2] - 7f && w.pz < c[2] + 9f) { want = w.onGround && w.pz > c[2] && w.px > 2f; tx = got ? 0f : c[0]; second = false; }
            } else
            if (coin && ID == 43) { if (w.pz > c[2] - 12f && w.pz < c[2] - 7.4f) tx = 0.5f; else if (w.pz >= c[2] - 7.4f && w.pz < c[2] + 20f) tx = c[0]; }      // dietro il pilastro: superato quello, subito a sinistra
            else if (coin && w.pz > LevelRunAt.pad2 - 1f && w.pz < c[2] + 14f) {      // il segreto: doppio salto in volo, verso l'isola
                want = w.onGround && w.pz > c[2] - 3f; tx = w.pz < c[2] + 0.3f ? c[0] : 0f;
                if (w.onGround) second = false;
                if (!w.onGround && leap == 0 && w.pz > LevelRunAt.pad2 + 1.5f && w.vy < 1f && w.py > 2f) { second = true; leap = 1; hold = -0.1f; }
            }
            float jx = Math.abs(tx - w.px) < 0.08f ? 0 : Math.max(-1f, Math.min(1f, (tx - w.px) * 3f));
            if (want && hold <= 0) hold = 0.3f;
            boolean j = hold > 0; hold -= 1f / 60f;
            if (second && !w.onGround && hold < -0.02f && (w.vy < 1.5f || leap == 1)) { j = true; second = false; hold = 0.3f; leap = 2; }
            w.setInput(jx, 0, j, false);
            w.update(1f / 60f);
            if (w.hp < lastHp) { hits++; if (DBG) System.out.printf("   colpo a z %.1f x %.1f y %.1f%n", w.pz, w.px, w.py); w.hp = World3D.MAX_HP; }
            lastHp = w.hp;
            if (w.lives < lives) { falls++; if (DBG) System.out.printf("   caduto a z %.1f x %.1f%n", w.pz, w.px); lives = w.lives; if (falls > 4) break; }
            if (w.coin == null || w.coinOwned) got = true;
        }
        lost.addAll(w.gemsList);
        return new float[] {got ? 1 : 0, hits, falls, t, w.gemTotal, w.state == World3D.WON ? 1 : 0, w.pz};
    }
    static final class LevelRunAt { static float pad2; }

    public static void main(String[] a) {
        for (int id : a.length > 0 ? new int[] {Integer.parseInt(a[0])} : new int[] {55, 43, 59}) { ID = id; test(); }
        System.out.println(fails == 0 ? "TUTTO OK" : fails + " FALLITI");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Chi non salta mai sui gradini: a ognuno perde un punto vita, finisce sopra e la corsa continua, senza mai restare fermo. */
    private static void stumble() {
        World3D w = new World3D(new MemorySave(), ID);
        w.enemies.clear();
        int vaults = 0, lost = 0, hp = w.hp, bad = 0; float still = 0f, lastZ = w.pz, longest = 0f; boolean was = false; double hold = 0;
        for (float t = 0; t < 200 && w.pz < 770f; t += 1f / 60f) {
            boolean pit = w.onGround && hole(w, w.px, w.pz + 0.9f);
            if (pit) hold = 0.35; hold -= 1 / 60.0;
            float tx = 0f; for (float q = 0f; q <= 2f; q += 0.5f) { if (!hole(w, q, w.pz + 3f)) { tx = q; break; } if (!hole(w, -q, w.pz + 3f)) { tx = -q; break; } }
            w.setInput(Math.max(-1f, Math.min(1f, (tx - w.px) * 3f)), 0, hold > 0, false);
            float y0 = w.py; w.update(1f / 60f);
            boolean v = w.vaultT >= 0f;
            if (v && !was) { vaults++; if (w.hp < hp) lost++; }
            if (!v && was && w.state == World3D.PLAYING && !w.onGround) bad++;
            if (DBG && (v != was || w.state != World3D.PLAYING && w.stateTime < 0.02f)) System.out.printf("   %s z %.1f x %.1f y %.1f hp %d invuln %.1f stato %d%n", v ? "capriola" : "fine", w.pz, w.px, w.py, w.hp, w.invuln, w.state);
            was = v; hp = w.hp; if (w.state == World3D.PLAYING) { if (w.hp < World3D.MAX_HP) { w.hp = World3D.MAX_HP; hp = w.hp; } }
            w.lives = 100;
            if (w.pz > lastZ + 0.02f || w.state != World3D.PLAYING) { still = 0f; lastZ = w.pz; } else still += 1f / 60f; if (w.state != World3D.PLAYING) lastZ = -99f;
            longest = Math.max(longest, still);
        }
        ok(w.pz >= 770f && vaults >= 5 && bad == 0 && longest < 0.4f, "sui gradini presi in pieno si ruzzola sopra e si continua: " + vaults + " capriole, " + lost + " punti vita persi, fermo al massimo " + longest + " s");
        ok(lost == vaults, "e ogni capriola costa un punto vita: " + lost + " su " + vaults);
    }

    private static void test() {
        World3D w = new World3D(new MemorySave(), ID);
        ok(w.inCart() && (Levels3W.isRun(ID) || w.wood) && w.open, "il livello " + ID + " è una corsa, aperta ai lati");
        List<Float> pads = new ArrayList<Float>(); for (float[] s : w.springs) if (!pads.contains(s[1])) pads.add(s[1]); LevelRunAt.pad2 = pads.size() > 1 ? pads.get(1) : 1e9f;
        int n = DBG ? 6 : 16, hits = 0, falls = 0, full = 0, won = 0; float[] r = null; Map<String, Integer> miss = new TreeMap<String, Integer>();
        for (int i = 0; i < n; i++) { List<float[]> lost = new ArrayList<float[]>(); r = go(i * 0.53f, false, lost); hits += r[1]; falls += r[2]; won += r[5]; if (lost.isEmpty() && r[2] == 0) full++; for (float[] g : lost) { String k = String.format("%5.1f (%.1f, %.1f)", g[2], g[0], g[1]); miss.put(k, miss.containsKey(k) ? miss.get(k) + 1 : 1); } }
        for (String k : miss.keySet()) System.out.println("     gemma mancata a z " + k + ": " + miss.get(k) + " volte");
        ok(won == n, "si arriva al portone: " + won + " su " + n);
        ok(full == n, "tutte le gemme in una corsa sola, senza cadere: " + full + " su " + n + " (cadute " + falls + ")");
        ok(hits == 0, "sulla strada delle gemme non si viene mai colpiti: " + hits);
        ok(r[4] >= 100, "gemme " + (int) r[4] + ", durata " + (int) r[3] + " s");
        List<float[]> lost = new ArrayList<float[]>(); float[] q = go(0f, true, lost);
        if (ID == 59 || ID == 43) ok(lost.isEmpty(), "e prendendo il gettone non si perde nemmeno una gemma: " + lost.size());
        if (ID == 43) stumble();
        ok(q[0] == 1 && q[2] == 0 && q[5] == 1, "il gettone si prende fuori strada, e poi si continua la corsa (preso " + q[0] + ", cadute " + q[2] + ", gemme perse " + lost.size() + ")");
    }
}
