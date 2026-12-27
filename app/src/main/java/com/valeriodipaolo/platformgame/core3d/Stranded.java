package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayDeque;

/**
 * Nei livelli del cielo si può uscire dal sentiero, e da una zona alta si può cadere su una nuvola di fianco da cui non si torna più su: vivi, ma bloccati.
 * Qui, al caricamento, si guarda da quali punti fuori dal sentiero ci si può tornare (saltando, planando, col vento o con una nuvola-ascensore, secondo l'energia
 * che si ha); negli altri la nuvola non regge: il robot ci affonda e si riparte dall'ultimo punto sicuro, come cadendo nel vuoto (World3D.sinkT).
 */
final class Stranded {
    private static final float S = 0.5f, X = 14f;
    private final int nx = (int) (2 * X / S) + 1, nz;
    private final float[] h;
    private final boolean[] ok;

    Stranded(World3D w) {
        boolean twice = com.valeriodipaolo.platformgame.core.Charge.doubles(w.charge) || !w.pools.isEmpty();
        nz = (int) (w.length / S); h = new float[nx * nz]; ok = new boolean[nx * nz];
        ArrayDeque<Integer> q = new ArrayDeque<Integer>();
        for (int k = 0; k < nz; k++) for (int i = 0; i < nx; i++) {
            float x = i * S - X, y = w.groundUnder(x, k * S, 1e6f); int c = k * nx + i;
            h[c] = y != y || y < -30f ? Float.NaN : y;
            if (h[c] == h[c] && Math.abs(x) <= w.HALF - 0.2f) { ok[c] = true; q.add(c); }
        }
        float[][] ups = lifts(w); boolean[] used = new boolean[ups.length];
        while (!q.isEmpty()) {
            int c = q.poll(), i0 = c % nx, k0 = c / nx, r = 16;
            for (int dk = -r; dk <= r; dk++) for (int di = -r; di <= r; di++) {
                int i = i0 + di, k = k0 + dk, n = k * nx + i;
                if (i < 0 || k < 0 || i >= nx || k >= nz || ok[n] || h[n] != h[n]) continue;
                if (reach(h[c] - h[n], (float) Math.sqrt(di * di + dk * dk) * S, twice)) { ok[n] = true; q.add(n); }
            }
            for (int u = 0; u < ups.length; u++) {                       // da qui si arriva partendo dalla cima della corrente: allora va bene ogni posto da cui ci si entra
                float[] d = ups[u];
                if (used[u] || !reach(h[c] - d[3], Math.max(0f, (float) Math.hypot(i0 * S - X - d[0], k0 * S - d[1]) - d[2]), twice)) continue;
                used[u] = true;
                for (int k = 0; k < nz; k++) for (int i = 0; i < nx; i++) { int n = k * nx + i; if (!ok[n] && h[n] == h[n] && reach(d[4] - h[n], Math.max(0f, (float) Math.hypot(i * S - X - d[0], k * S - d[1]) - d[2]), twice)) { ok[n] = true; q.add(n); } }
            }
        }
        // dove c'è una gemma o il gettone ci si deve poter andare: se il conto sbaglia, sbaglia a favore di chi gioca
        for (float[] g : w.gemsList) free(g[0], g[2]);
        if (w.coin != null) free(w.coin[0], w.coin[2]);
    }

    /** Si arriva su un posto più alto di up a quella distanza? Con un salto fatto bene, non perfetto. */
    private static boolean reach(float up, float far, boolean twice) {
        if (up > (twice ? 3.6f : 2.1f)) return false;      // il massimo vero è 4,2 e 2,3: mezzo metro di margine
        return far <= (twice ? up > 2f ? 3.5f : up > -1f ? 5.5f : 7f : up > 1f ? 2.5f : up > -1f ? 4f : 5.5f);
    }

    /** Correnti e nuvole-ascensore: {x, z, raggio, quota più alta, quota da cui si prendono}. */
    private static float[][] lifts(World3D w) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        for (float[] d : w.drafts) l.add(new float[] {d[0], d[1], d[2], d[3], -3f});
        for (float[] s : w.sights) if ((int) s[0] == SkyDecor.LIFT) l.add(new float[] {s[1], s[3], s[4], s[2] + s[5], s[2]});
        return l.toArray(new float[0][]);
    }

    private void free(float x, float z) { for (int k = -4; k <= 4; k++) for (int i = -4; i <= 4; i++) { int c = at(x + i * S, z + k * S); if (c >= 0) ok[c] = true; } }
    private int at(float x, float z) { int i = Math.round((x + X) / S), k = Math.round(z / S); return i < 0 || k < 0 || i >= nx || k >= nz ? -1 : k * nx + i; }

    /** Chi sta in piedi lì, con i piedi a quota y, è bloccato? Basta un punto buono accanto per dire di no. */
    boolean stuck(float x, float z, float y) {
        int bad = 0;
        for (int k = -1; k <= 1; k++) for (int i = -1; i <= 1; i++) {
            int c = at(x + i * S, z + k * S);
            if (c < 0) return false;
            if (h[c] != h[c] || Math.abs(h[c] - y) > 0.9f) continue;
            if (ok[c]) return false;
            bad++;
        }
        return bad > 0;
    }
}
