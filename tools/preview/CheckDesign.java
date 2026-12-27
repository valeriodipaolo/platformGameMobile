import com.valeriodipaolo.platformgame.core.Levels;
import com.valeriodipaolo.platformgame.core.MemorySave;
import com.valeriodipaolo.platformgame.core3d.Enemy3;
import com.valeriodipaolo.platformgame.core3d.Levels3N;
import com.valeriodipaolo.platformgame.core3d.Levels3W;
import com.valeriodipaolo.platformgame.core3d.World3D;

/**
 * Regole di design per i livelli 3D riprogettati (Levels3N):
 *  - nessun vuoto nelle 6 righe dopo una salita su un altopiano largo (dalla salita il vuoto non si vede), fuori dalle zone di sfida;
 *  - nessun fosso a tutta larghezza più lungo di 4 righe senza una molla subito prima;
 *  - nessun tratto di più di 12 righe senza niente da fare (nemico, cassa, vuoto, cambio di quota, molla, spine, getti, tronchi);
 *  - il gettone c'è.
 */
public class CheckDesign {
    static int fails = 0;

    static void fail(String m) { fails++; System.out.println("FALLITO: " + m); }

    public static void main(String[] a) {
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        if (a.length > 0) for (String q : a) ids.add(Integer.parseInt(q));      // analisi di livelli qualunque (anche vecchi)
        else for (int id = 2; id <= 60; id++) if (Levels3N.has(id) && !Levels3W.isRun(id)) ids.add(id);      // le corse hanno altre distanze (CheckRogo)
        for (int id : ids) {
            World3D w = new World3D(new MemorySave(), id);
            String t = Levels.title(id).replace("  ·  ", " ");
            int[][] free = Levels3N.challengeZones(id);
            int W = w.W, n = Math.min(w.length, (int) w.flagZ + 1);
            // 1. vuoti dietro una salita
            for (int x = 0; x < W; x++) for (int z = 2; z < n; z++) {
                if (w.cell(x, z) != World3D.PIT || w.cell(x, z - 1) == World3D.PIT) continue;
                if (inZone(free, z)) continue;
                int top = w.cell(x, z - 1);
                // conta solo un altopiano largo (almeno tre corsie alla stessa quota o più): è la cresta larga che nasconde il vuoto;
                // un pilastro o un ponte stretto in mezzo al burrone ha il vuoto tutto intorno, ben visibile
                int wide = 0;
                for (int q = 0; q < W; q++) { int hq = w.cell(q, z - 1); if (hq != World3D.PIT && hq >= top) wide++; }
                if (wide < 3) continue;
                for (int k = 2; k <= 7 && z - k >= 0; k++) {
                    int h = w.cell(x, z - k);
                    if (h == World3D.PIT) break;
                    if (h < top) { fail(t + ": vuoto alla riga " + z + " corsia " + x + " subito dopo una salita (riga " + (z - k) + ")"); break; }
                }
            }
            // 2. fossi a tutta larghezza
            for (int z = 0; z < n; ) {
                if (!full(w, z)) { z++; continue; }
                int s = z; while (z < n && full(w, z)) z++;
                boolean spring = false;
                for (float[] sp : w.springs) if (sp[1] < s && sp[1] > s - 5) spring = true;
                if (z - s > 4 && !spring && !inZone(free, s)) fail(t + ": fosso di " + (z - s) + " righe alla " + s);
            }
            // 3. tratti vuoti
            boolean[] ev = new boolean[n + 1];
            for (int z = 1; z < n; z++) for (int x = 0; x < W; x++) if (w.cell(x, z) != w.cell(x, z - 1) || w.cell(x, z) == World3D.PIT) ev[z] = true;
            for (int z = 0; z < n; z++) for (int x = 0; x < W; x++) if (w.crate[z * W + x]) ev[z] = true;
            for (Enemy3 e : w.enemies) mark(ev, e.z, n);
            for (float[] s : w.springs) mark(ev, s[1], n);
            for (float[] s : w.thorns) mark(ev, s[1], n);
            for (float[] s : w.jets) mark(ev, s[1], n);
            for (float[] s : w.logs) mark(ev, s[0], n);
            for (float[] s : w.crushers) mark(ev, s[1], n);              // meccaniche dell'isola, delle dune, della fabbrica
            for (float[] s : w.lasers) mark(ev, s[0], n);
            for (float[] s : w.rafts) mark(ev, s[1], n);
            for (float[] s : w.winds) for (float q = s[0]; q < s[1]; q++) mark(ev, q, n);
            for (int z = 0; z < n; z++) for (int x = 0; x < W; x++) {
                int k = z * W + x;
                if ((w.belt != null && w.belt[k] != 0) || (w.quick != null && w.quick[k])) ev[z] = true;
            }
            int run = 0, start = 0;
            for (int z = 6; z < n - 4; z++) {
                if (ev[z]) { run = 0; continue; }
                if (run == 0) start = z;
                if (++run == 13) fail(t + ": tratto vuoto dalla riga " + start);
            }
            // 4. almeno cento gemme
            if (w.gemTotal < 100) fail(t + ": solo " + w.gemTotal + " gemme, casse comprese (minimo 100)");
            // 5. gettone
            if (w.coin == null && w.coinCrate < 0 && w.coinFoeIdx < 0) fail(t + ": manca il gettone");
            // 7. nessun nemico sepolto nel terreno o in un muro, né fermo fuori dalla pista: colpirebbe senza farsi vedere
            if (!Boolean.getBoolean("rj.old")) for (Enemy3 e : w.enemies) {
                int ex = (int) Math.floor(e.x + w.W / 2f), ez = (int) Math.floor(e.z);
                if (ex < 0 || ex >= w.W) { if (e.type == Enemy3.SUNNY || e.type == Enemy3.PLANT || e.type == Enemy3.SNOWMAN) fail(t + ": nemico " + e.type + " fuori pista a " + e.z); continue; }
                if (ez < 0 || ez >= w.length) continue;
                int h = w.cell(ex, ez);
                if (h != World3D.PIT && h < 90 && e.y < h - 0.3f) fail(t + ": nemico " + e.type + " sepolto a " + e.z + " (quota " + e.y + ", terreno " + h + ")");
            }
            // 8. niente gemme sopra le casse (solo nel livello 2, tutorial, e nelle casse dell'isola) e niente tronchi che attraversano un muro
            if (!Boolean.getBoolean("rj.old")) {
                if (id != 2 && id != 35) for (float[] g : w.gemsList) {
                    int gx = (int) Math.floor(g[0] + w.W / 2f), gz = (int) Math.floor(g[2]);
                    if (gx >= 0 && gx < w.W && gz >= 0 && gz < w.length && w.crate[gz * w.W + gx] && g[1] > 1.2f) fail(t + ": gemma sopra la cassa a " + gz);
                }
                for (float[] l : w.logs) { int lo = 99, hi = -1; for (int x = 0; x < w.W; x++) { int h = w.cell(x, (int) Math.floor(l[0])); if (h == World3D.PIT) continue; lo = Math.min(lo, h); hi = Math.max(hi, h); } if (hi - lo > 1) fail(t + ": un tronco attraversa un muro a " + l[0]); }
            }
            // 9. con un inseguitore non si torna indietro: niente gemme da tutte e due le parti di una spaccatura (muro alto o vuoto)
            //    lunga più di dodici righe, altrimenti prenderle tutte è impossibile
            if (!Boolean.getBoolean("rj.old") && w.fireZones.length > 0) for (int c = 1; c < w.W - 1; c++) {
                int from = -1;
                for (int z = 0; z <= w.length; z++) {
                    boolean cut = false;
                    if (z < w.length) { int h = w.cell(c, z), l = w.cell(c - 1, z), r = w.cell(c + 1, z); cut = h == World3D.PIT || (h < 99 && h >= Math.max(l, r) + 3); }
                    if (cut) { if (from < 0) from = z; continue; }
                    if (from >= 0 && z - from > 12) {
                        int left = 0, right = 0;
                        for (float[] g : w.gemsList) if (g[2] >= from && g[2] < z) { if (g[0] + w.W / 2f < c) left++; else if (g[0] + w.W / 2f >= c + 1) right++; }
                        if (left > 0 && right > 0) fail(t + ": bivio con gemme da entrambe le parti, righe " + from + "-" + (z - 1) + " (" + left + " e " + right + ")");
                    }
                    from = -1;
                }
            }
            System.out.println(t + ": controllato");
        }
        // 6. la progressione: nell'ordine del menu, ogni livello 3D è lungo almeno quanto il più lungo dei precedenti (meno un
        //    margine); fuori il labirinto (largo, si gioca a tempo) e le corse
        if (a.length == 0) {
            int best = 0; String bestT = "";
            for (int id : Levels.ORDER) {
                if (Levels.mini(id)) continue;
                if (!Levels3N.has(id) || id == 26 || id > 34 || Levels3W.isRun(id) || Levels.crates(id)) continue;      // l'estate con le casse è più lunga apposta; dal 35 in poi i tracciati sono ancora quelli vecchi
                World3D w = new World3D(new MemorySave(), id);
                String t = Levels.title(id).replace("  ·  ", " ");
                if (w.length < best - 20) fail(t + ": lungo " + w.length + ", più corto di " + bestT + " (" + best + ")");
                if (w.length > best && !w.wood) { best = w.length; bestT = t; }
            }
        }
        System.out.println(fails == 0 ? "TUTTO OK" : fails + " problemi");
        if (fails > 0) System.exit(1);
    }

    static void mark(boolean[] ev, float z, int n) { int i = (int) Math.floor(z); if (i >= 0 && i < n) ev[i] = true; }

    static boolean full(World3D w, int z) { for (int x = 0; x < w.W; x++) if (w.cell(x, z) != World3D.PIT) return false; return true; }

    static boolean inZone(int[][] zs, int z) { for (int[] q : zs) if (z >= q[0] && z <= q[1]) return true; return false; }
}
