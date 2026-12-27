package com.valeriodipaolo.platformgame.core3d;

/**
 * I fianchi della cresta come terreno vero: nei livelli del cielo si esce dal sentiero, si cammina sulle spalle erbose, ci si arrampica
 * sulle cenge e, dove la roccia è troppo ripida, si scivola giù e si cade. La quota è la stessa della maglia disegnata (Scene3D, Ridge).
 */
final class Flank {
    /** Distanze dal bordo a cui la maglia dei fianchi ha i vertici: le usa anche Scene3D per disegnarla. */
    static final float[] D = {0, 0.35f, 0.75f, 1.15f, 1.55f, 1.95f, 2.4f, 2.9f, 3.4f, 3.9f, 4.5f, 5.2f, 6.0f, 7.0f, 8.4f, 10f, 12f, 15f};
    /** Pendenza oltre la quale non ci si regge in piedi, e quota sotto la quale il fianco non sorregge più (si finirebbe in un punto senza ritorno). */
    static final float STEEP = 1.45f, LOWEST = -3.2f;
    private final World3D w;
    private final float[][] node = new float[2][];
    private final int rows;

    boolean wood() { return w.wood; }

    Flank(World3D w) {
        this.w = w;
        rows = 2 * w.length + 3;
        for (int i = 0; i < 2; i++) { node[i] = new float[rows * D.length]; java.util.Arrays.fill(node[i], Float.NaN); }
    }

    private float at(int side, int row, int k) {
        row = Math.max(0, Math.min(rows - 1, row));
        int i = row * D.length + k;
        float v = node[side][i];
        if (v != v) node[side][i] = v = Ridge.height(w, (side == 0 ? -1 : 1) * (w.HALF + D[k]), row * 0.5f, D[k]);
        return v;
    }

    /** Quota del fianco in (x, z), con |x| oltre il bordo del sentiero; oltre la maglia, il vuoto. */
    float y(float x, float z) {
        float d = Math.abs(x) - w.HALF;
        if (d <= 0f) return 0f;
        if (d >= D[D.length - 1]) return -50f;
        int k = 0, sd = x < 0 ? 0 : 1;
        while (d >= D[k + 1]) k++;
        float t = (d - D[k]) / (D[k + 1] - D[k]), v = z * 2f;
        int r = (int) Math.floor(v);
        v -= r;
        float a = at(sd, r, k), b = at(sd, r, k + 1), c = at(sd, r + 1, k), e = at(sd, r + 1, k + 1);
        return (a + (b - a) * t) * (1 - v) + (c + (e - c) * t) * v;
    }

    /** Pendenza in (x, z): g = {dy/dx, dy/dz}; restituisce la sua grandezza. */
    float slope(float x, float z, float[] g) {
        float e = 0.14f, sg = Math.signum(x), x0 = x - e, x1 = x + e;
        if (Math.abs(x0) < w.HALF && x0 * sg < w.HALF) x0 = sg * (w.HALF + 0.001f);
        if (Math.abs(x1) < w.HALF && x1 * sg < w.HALF) x1 = sg * (w.HALF + 0.001f);
        g[0] = (y(x1, z) - y(x0, z)) / Math.max(0.05f, Math.abs(x1 - x0)) * (x1 >= x0 ? 1f : -1f);
        g[1] = (y(x, z + e) - y(x, z - e)) / (2 * e);
        return (float) Math.sqrt(g[0] * g[0] + g[1] * g[1]);
    }

    private float[][] rim;

    /** Fin dove, uscendo dal sentiero alla mezza riga r, si cammina: distanza dal bordo a cui la nuvola comincia a scendere ripida (un po' prima di dove si scivola) o finisce. */
    private float rim(int side, int r) {
        if (rim == null) { rim = new float[2][rows]; for (float[] q : rim) java.util.Arrays.fill(q, Float.NaN); }
        r = Math.max(0, Math.min(rows - 1, r));
        float v = rim[side][r];
        if (v != v) {
            float z = r * 0.5f, g[] = new float[2]; v = 0f;
            while (v < 14f) { float x = (side == 0 ? -1 : 1) * (w.HALF + v + 0.15f); if (!solid(x, z) || slope(x, z, g) > 0.8f || y(x, z) < LOWEST) break; v += 0.15f; }
            rim[side][r] = v;
        }
        return v;
    }

    /** 0 = ci si cammina, 1 = di lì si scivola giù (o è una parete): il confine, da disegnare. */
    float unsafe(float x, float z) {
        float v = z * 2f; int r = (int) Math.floor(v), s = x < 0 ? 0 : 1; v -= r;
        return Eden.sm((Math.abs(x) - w.HALF - (rim(s, r) * (1 - v) + rim(s, r + 1) * v) + 0.05f) / 0.4f);
    }

    /** C'è terreno? Falso nel bordo frastagliato accanto ai vuoti, dove la maglia disegnata è ritagliata. */
    boolean solid(float x, float z) {
        int xi = x < 0 ? 0 : w.W - 1, zi = (int) Math.floor(z);
        float ex = Math.abs(x) - w.HALF;
        for (int q = zi - 1; q <= zi + 1; q++) {
            if (Scene3D.vis(w, xi, q) != World3D.PIT) continue;
            float dz = Math.max(0f, Math.max(q - z, z - q - 1));
            if (ex * ex + dz * dz < 0.35f * 0.35f) return false;
        }
        return true;
    }
}
