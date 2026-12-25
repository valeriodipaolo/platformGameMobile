package com.valeriodipaolo.platformgame.core3d;

/**
 * Ponte di corda che cede: le assi calpestate si staccano poco dopo, qualcuna cade per conto suo, a tratti ne vengono giù tre o quattro
 * di fila (si salta), e dopo qualche secondo si strappano le corde e crolla tutto, dall'inizio verso la fine.
 */
public final class Span {
    /** Bordi del ponte. */
    public final float xa, xb, za, zb;
    public final int n;
    /** Per ogni asse: posizione, istante in cui si stacca (INF = regge), scossa ricevuta di recente. */
    public final float[] z, fall;
    public final boolean[] weak;
    /** Istante del primo passo sul ponte (-1 = mai), istante in cui si strappano le corde. */
    public float t0 = -1f, snap = INF;
    public static final float INF = 1e9f, PITCH = 0.31f, HOLD = 0.55f;
    private final int seed;
    /** Lo si attraversa di corsa: i buchi si aprono molto prima, e le assi che si staccano da sole sono solo quelle già passate. */
    boolean run;
    /** Pontile solido: non cede mai. */
    boolean firm;

    Span(float xa, float xb, float za, float zb, int[] holes) {
        this.xa = xa; this.xb = xb; this.za = za; this.zb = zb;
        seed = (int) (za * 31);
        n = Math.round((zb - za + 0.1f) / PITCH) + 1;
        z = new float[n]; fall = new float[n]; weak = new boolean[n];
        for (int i = 0; i < n; i++) z[i] = za - 0.05f + (zb - za + 0.1f) * i / (n - 1f);
        for (int h : holes) for (int i = 0; i < n; i++) if (z[i] > h && z[i] < h + 1.15f) weak[i] = true;
        reset();
    }

    void reset() { java.util.Arrays.fill(fall, INF); t0 = -1f; snap = INF; }

    /** Per i controlli automatici: il ponte torna intero. */
    public void reset2() { reset(); }

    /** Secondi che il ponte regge dal primo passo: si passa senza correre alla cieca, ma non ci si ferma. */
    float hold() { return 2.6f + (zb - za) / 7f * 1.6f; }

    private void drop(int i, float at) { if (at < fall[i]) fall[i] = at; }

    /** px, pz = robot; on = ci sta camminando sopra. */
    void step(float t, float px, float pz, boolean on) {
        if (firm) return;
        if (on && t0 < 0f) {
            t0 = t;
            snap = t + hold();
            if (!run) for (int i = 0; i < n; i++) if (Scene3D.hash(i, seed, 311) < 0.13f) drop(i, t + 0.6f + 2.6f * Scene3D.hash(i, seed, 312));     // qualcuna si stacca da sola, qua e là
        }
        if (t0 < 0f) return;
        for (int i = 0; i < n; i++) {
            if (on && Math.abs(z[i] - pz) < 0.2f) drop(i, t + HOLD + 0.35f * Scene3D.hash(i, seed, 313));
            if (weak[i] && z[i] - pz < (run ? 11f : 3.6f) && z[i] > pz) drop(i, t + 0.12f * Scene3D.hash(i, seed, 314));                                    // il buco si apre davanti, in tempo per vederlo
        }
        if (t >= snap) for (int i = 0; i < n; i++) drop(i, snap + (z[i] - za) / 9f + 0.12f * Scene3D.hash(i, seed, 315));                      // cede tutto, a partire da dietro
    }

    boolean down(float t) { return t0 >= 0f && t > snap + (zb - za) / 9f + 1.2f; }

    /** C'è un'asse sotto i piedi in z? */
    boolean holds(float pz, float t) {
        for (int i = 0; i < n; i++) if (Math.abs(z[i] - pz) < 0.27f && t < fall[i]) return true;
        return false;
    }
}
