package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * Gli attrezzi comuni ai livelli del cielo disegnati a mano: la mappa (una stringa = un metro di strada, da sinistra a destra), le cose
 * attorno al sentiero, gli isolotti, le gemme appollaiate.
 *
 * Simboli: spazio = vuoto, . = terreno, 1-9 = quota, j-n = quota 10-14, g = gemma a terra, A..N = quota 1-14 con gemma, = ponte di corda,
 * h = ponte con gemma, r = zolla sospesa che cede (R: con una gemma), o = disco di bronzo che lancia, c = cassa.
 */
final class SkyKit {
    private SkyKit() {}

    static void read(World3D w, String[] map) {
        int n = w.length;
        w.look = new byte[n * w.W];
        for (int z = 0; z < n; z++) {
            String s = map[Math.min(z, map.length - 1)];
            if (s.length() != 5) throw new IllegalStateException("riga " + z + ": \"" + s + "\"");
            for (int x = 0; x < 5; x++) {
                char c = s.charAt(x);
                int h = c == ' ' || c == 'r' || c == 'R' ? World3D.PIT : c >= '1' && c <= '9' ? c - '0' : c >= 'j' && c <= 'n' ? c - 'j' + 10 : c >= 'A' && c <= 'N' ? c - 'A' + 1 : c == 'p' || c == 'P' ? 15 : 0;
                w.height[z * w.W + x] = h;
                float cx = x - 2f;
                if (c == 'g' || c >= 'A' && c <= 'N' || c == 'P' || c == 'h') gem(w, cx, h + 0.7f, z + 0.5f);
                if (c == '=' || c == 'h') w.look[z * w.W + x] = World3D.LOOK_BRIDGE;
                if (c == 'R') gem(w, cx, 0.7f, z + 0.5f);
                if (c == 'r' || c == 'R') w.rafts.add(new float[] {x, z, -1f, 3.0f});
                if (c == 'o') w.springs.add(new float[] {cx, z + 0.5f});
                if (c == 'c') w.crate[z * w.W + x] = true;
            }
        }
    }

    /** Mappa in forma breve: righe separate da spazi, il vuoto è _, "6:....." ripete una riga, "3( ... )" ripete un gruppo. */
    static String[] rows(String... parts) {
        java.util.List<String> out = new java.util.ArrayList<String>();
        for (String p : parts) {
            int from = -1, times = 0;
            for (String t : p.trim().split("\\s+")) {
                if (t.endsWith("(")) { times = Integer.parseInt(t.substring(0, t.length() - 1)); from = out.size(); continue; }
                if (t.equals(")")) { java.util.List<String> g = new java.util.ArrayList<String>(out.subList(from, out.size())); for (int i = 1; i < times; i++) out.addAll(g); continue; }
                int c = t.indexOf(':'), n = c < 0 ? 1 : Integer.parseInt(t.substring(0, c));
                String r = t.substring(c + 1).replace('_', ' ');
                if (r.length() != 5) throw new IllegalStateException("riga " + out.size() + ": \"" + r + "\" in " + p);
                for (int i = 0; i < n; i++) out.add(r);
            }
        }
        return out.toArray(new String[0]);
    }

    /** I tratti di un livello uno dopo l'altro; at[i] = riga da cui comincia il tratto i. */
    static String[] join(String[] parts, int[] at) {
        java.util.List<String> all = new java.util.ArrayList<String>();
        for (int i = 0; i < parts.length; i++) { at[i] = all.size(); all.addAll(java.util.Arrays.asList(rows(parts[i]))); }
        at[parts.length] = all.size();
        return all.toArray(new String[0]);
    }

    static void sight(World3D w, float type, float x, float y, float z, float size, float turn) { w.sights.add(new float[] {type, x, y, z, size, turn}); }

    /** Giostra: n massi che girano in tondo attorno a (x, z), con la cima alla quota top. */
    static void carousel(World3D w, float x, float top, float z, float r, float size, int n, float speed) {
        for (int i = 0; i < n; i++) w.sights.add(new float[] {SkyDecor.ORBIT, x, top - TOP * size, z, size, 6.2832f * i / n, r, speed});
    }

    /** La grande ruota: come la giostra, ma in piedi, lungo la strada; con speed negativa sale dalla parte di chi arriva. */
    static void wheel(World3D w, float x, float y, float z, float r, float size, int n, float speed) {
        for (int i = 0; i < n; i++) w.sights.add(new float[] {SkyDecor.ORBIT, x, y - TOP * size, z, size, 6.2832f * i / n, r, speed, 1f});
    }

    /** Traghetto: un masso che fa la spola tra due punti (quote della cima), in period secondi andata e ritorno. */
    static void ferry(World3D w, float x0, float top0, float z0, float x1, float top1, float z1, float size, float phase, float period) {
        w.sights.add(new float[] {SkyDecor.FERRY, x0, top0 - TOP * size, z0, size, phase, x1, top1 - TOP * size, z1, period});
    }

    /** Quota della cima di un isolotto rispetto al suo centro, per unità di grandezza. */
    static final float TOP = 0.47f;

    static void isles(World3D w, float[][] steps) { for (float[] q : steps) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]); }

    /** Una gemma su ogni isolotto. */
    static void gemsOnIsles(World3D w, float[][] steps) { for (float[] q : steps) gem(w, q[0], q[1] + TOP * q[3] + 0.75f, q[2]); }

    /** Gemme su colonne, muri, menhir, spalle della cresta: {x, z}, ognuna appoggiata sulla superficie vera. */
    static void perch(World3D w, float[][] at) {
        for (float[] q : at) { float y = w.topAt(q[0], q[1]); if (y > -3f) gem(w, q[0], y + 0.7f, q[1]); else if (Boolean.getBoolean("sky.log")) System.out.println("     nessun appoggio a x " + q[0] + " z " + q[1]); }
    }

    /** Il gettone nascosto su un masso: {x, y, z, grandezza}. */
    static void secret(World3D w, float[] s) { w.coin = new float[] {s[0], 0f, s[2] + 0.2f}; w.coin[1] = w.groundUnder(w.coin[0], w.coin[2], s[1] + 3f * s[3]) + 0.7f; }
}
