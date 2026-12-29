package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.MemorySave;
import java.util.*;

/**
 * La coda d'autunno in 3D: la frana cade e porta in galleria; i livelli si attraversano e ogni gemma si prende sia con l'energia sia senza (si esplorano
 * tutti i posti raggiungibili, anche con le casse di legno già rotte); in acqua si riemerge, e chi è scarico si ricarica.
 */
public class CheckCharge {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }

    /** Tutti i posti raggiungibili a piedi e saltando, da (x, z) in poi, con quella carica. */
    static Set<Integer> explore(int id, float x0, float z0, float charge, boolean wood, List<float[]> gems, boolean[] coin, float zMax) {
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); w.charge = charge; w.jets.clear(); w.logs.clear(); w.hiveZ = w.fireZ = Float.NaN; w.fireZones = new float[0][];
        if (w.slide != null && z0 > w.slide.z0) { w.slide.phase = Slide.DOWN; for (int k = w.slide.z0 * w.W; k < w.slide.z1 * w.W; k++) w.height[k] = 0; }
        if (!wood) for (int k = 0; k < w.crate.length; k++) if (w.crateKind[k] == World3D.C_WOOD) w.crate[k] = false;
        List<float[]> all = new ArrayList<float[]>(w.gemsList); float[] c0 = w.coin; boolean[] cr = w.crate.clone(); byte[] cn = w.crateN.clone();
        Set<Integer> seen = new HashSet<Integer>(); ArrayDeque<float[]> q = new ArrayDeque<float[]>(); q.add(new float[] {x0, Math.max(0, w.topAt(x0, z0)) + 0.01f, z0});
        float[][] dirs = {{0, 1}, {0.7f, 0.7f}, {-0.7f, 0.7f}, {1, 0}, {-1, 0}, {0, -1}, {0, 0.6f}, {0.35f, 0.9f}, {-0.35f, 0.9f}, {0, 0}};
        while (!q.isEmpty()) {
            float[] s = q.poll();
            if (gems == null && seen.contains(-1)) return seen;
            for (float[] d : dirs) for (int jump = 0; jump < (charge >= 0.5f ? 4 : 3); jump++) {
                if (jump == 2 && d[1] != 1) continue;
                if (d[0] == 0 && d[1] == 0 && jump == 0) continue;
                System.arraycopy(cr, 0, w.crate, 0, cr.length); System.arraycopy(cn, 0, w.crateN, 0, cn.length); Arrays.fill(w.crateDrop, 0f);
                w.gemsList.clear(); w.gemsList.addAll(gems == null ? Collections.<float[]>emptyList() : all); w.coin = c0; w.coinOwned = false; w.charge = charge;
                w.put(s[0], s[1], s[2]); w.setInput(0, 0, false, false); w.update(1 / 60f); w.update(1 / 60f);
                boolean fine = false; int stop = jump == 0 ? 14 : 150;
                for (int i = 0; i < stop; i++) {
                    w.setInput(d[0], d[1], jump > 0 && (jump == 1 ? i < 60 : jump == 2 ? i < 6 : i < 26 || i > 28 && i < 80), false); w.update(1 / 60f); w.charge = charge;
                    if (w.state != World3D.PLAYING) break;
                    if (w.pz > zMax) { seen.add(-1); break; }
                    if (jump > 0 && i > 4 && w.onGround || jump == 0 && i == stop - 1 && w.onGround) { fine = true; break; }
                }
                if (gems != null) for (float[] g : all) if (!w.gemsList.contains(g) && !gems.contains(g)) gems.add(g);
                if (coin != null && w.coinOwned) coin[0] = true;
                if (!fine || w.state != World3D.PLAYING || w.pz < z0 - 4f) continue;
                int key = Math.round((w.px + 3f) * 2f) + 40 * Math.round(w.pz * 2f) + 100000 * Math.round(w.py + 1f);
                if (seen.add(key)) q.add(new float[] {w.px, w.py + 0.01f, w.pz});
            }
        }
        return seen;
    }

    static void walk(int id, float z0, float charge, float zMax) {
        World3D f = new World3D(new MemorySave(), id); List<float[]> gems = new ArrayList<float[]>(); boolean[] coin = {false};
        Set<Integer> a = explore(id, 0, z0, charge, true, gems, coin, zMax), b = explore(id, 0, z0, charge, false, null, null, zMax);
        ok(a.contains(-1), "livello " + id + ": da riga " + z0 + " a " + zMax + " si arriva con carica " + charge + " (posti " + a.size() + ")");
        if (charge < 0.5f) ok(b.contains(-1), "livello " + id + ": anche con tutte le casse di legno già rotte (posti " + b.size() + ")");
        StringBuilder miss = new StringBuilder(); int n = 0;
        for (float[] g : f.gemsList) if (g[2] > z0 && g[2] < zMax) { boolean got = false; for (float[] h : gems) if (h[0] == g[0] && h[1] == g[1] && h[2] == g[2]) got = true; if (!got) { n++; miss.append(" " + g[0] + "," + g[1] + "," + g[2]); } }
        ok(n == 0, "livello " + id + ": ogni gemma si prende" + (n == 0 ? "" : ", mancano" + miss));
        System.out.println("     gettone preso passando: " + coin[0]);
    }

    /** La frana, giocata: si corre e basta. */
    static void slide() {
        World3D w = new World3D(new MemorySave(), 64); w.enemies.clear(); w.put(0, w.slide.H + 0.01f, w.slide.z0 - 2f); float hold = 0f; boolean fell = false;
        for (int f = 0; f < 60 * 12 && w.pz < w.slide.z1 + 6f; f++) { w.setInput(0, 1, false, false); w.update(1 / 60f); fell |= w.slide.phase == Slide.FALLING; hold = Math.max(hold, w.pz * (w.py > 4f ? 1 : 0)); if (w.state != World3D.PLAYING) break; }
        ok(fell && w.slide.phase == Slide.DOWN && w.hp == w.maxHp, "la terra frana sotto il robot, senza danni"); ok(hold < w.slide.z1, "non si scappa di là dalla frana (z " + hold + ")");
        ok(w.pz >= w.slide.z1 + 6f && w.py < 0.1f, "si prosegue in galleria (z " + w.pz + ", y " + w.py + ")");
        w = new World3D(new MemorySave(), 64); w.enemies.clear(); w.put(0, w.slide.H + 0.01f, w.slide.z0 - 2f);
        for (int f = 0; f < 60 * 20 && !w.coinOwned; f++) { boolean d = w.slide.phase == Slide.DOWN; float dx = w.coinCrate % 5 - 2 - w.px, dz = w.slide.z0 + 0.5f - w.pz, l = Math.max(0.6f, (float) Math.hypot(dx, dz)); w.setInput(d ? dx / l : 0, d ? dz / l : 1, d && w.onGround && f % 30 < 14 || d && w.vy > 0, false); w.update(1 / 60f); }
        ok(w.coinOwned, "il gettone dietro, in fondo alla buca, si prende col solo salto");
    }

    static void pool(int id) {
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); Pool p = w.pools.get(0); w.put(0, p.top + 0.36f, p.z0 - 1.5f); int k = 0;
        for (int f = 0; f < 60 * 60 && w.pz < p.z1 + 1f; f++) {
            float tx = 0, tz = p.z1 + 2f, ty = p.top; for (float[] s : p.sparks) if (s[3] == -1f) { tx = s[0]; ty = s[1] - 0.6f; tz = s[2]; break; }
            boolean done = true; for (float[] s : p.sparks) if (s[3] < 0f) done = false;
            for (float[] q : p.sparks) if (q[3] == -99f) done = false; float dx = tx - w.px, dz = tz - w.pz, d = (float) Math.hypot(dx, dz), g = Math.min(1f, d / 0.6f); boolean jam = d > 0.5f && Math.abs(w.vz) + Math.abs(w.vx) < 0.4f;
            w.setInput(d < 0.08f ? 0 : dx / d * g, d < 0.08f ? 0 : dz / d * g, w.py < ty && (w.py < p.top - 1.6f || f % 20 < 10) || jam && f % 60 < 40, false); w.hp = 3; w.update(1 / 60f); k = f;
            if (w.state != World3D.PLAYING) break;
        }
        ok(w.charge == 1f, "livello " + id + ": in acqua ci si ricarica (" + w.charge + ")"); ok(w.pz >= p.z1 + 0.9f && w.py > p.top, "livello " + id + ": si riemerge sull'altra riva dopo " + k / 60 + " s (z " + w.pz + ", y " + w.py + ")");
    }

    public static void main(String[] a) {
        int only = a.length > 0 ? Integer.parseInt(a[0]) : 0;
        for (int k = 0; k < 2; k++) {
            com.valeriodipaolo.platformgame.core.Charge.off = k == 0; float c = k;
            if (only == 0 || only == 64) { slide(); if (a.length < 2) walk(64, 1.5f, c, 104f); if (a.length < 2) walk(64, 118.5f, c, 240f); }
            if (only == 0 || only == 66) walk(66, 1.5f, c, 248f);
            if (only == 0 || only == 68) { walk(68, 1.5f, c, 50f); pool(68); walk(68, 74f, 1f, 242f); }
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
    }
}
