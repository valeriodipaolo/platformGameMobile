package com.valeriodipaolo.platformgame.core3d;

/**
 * Fuoco a particelle: tutte le fiamme vicine (il fronte che insegue, i getti, i tronchi accesi) sono sbuffi morbidi rivolti alla
 * camera, sparsi in profondità, che nascono, salgono e si sfilacciano. La forma di ogni sbuffo la calcola lo shader (rumore che
 * scorre: GlShaders, spec = FIRE), quindi nessuno è uguale all'altro. Un'unica mesh aggiornata a ogni fotogramma: un solo disegno.
 * Nel colore del vertice viaggiano: rosso = seme, verde = età (0..1), blu = forza + tipo (0 fiamma, 2 fumo, 4 bagliore, 6 bruciato, 8 scintilla, 10 fuliggine,
 * 12 nebbia o polvere).
 */
final class FireFx {
    /** Valore di Mesh.spec che accende il ramo "fuoco" dello shader. */
    static final float FIRE = -1f;
    /** Valore di Mesh.spec che accende il ramo "lava" (coordinate texture = posizione nel mondo). */
    static final float LAVA = -2f;
    /** Valore di Mesh.spec delle cortine ai lati del percorso (muro di fuoco e fumo, nebbia). */
    static final float CURTAIN = -3f;
    /** Valore di Mesh.spec del mare di nuvole e dei cumuli: immagini già illuminate, che sfumano nella foschia dell'orizzonte (shine = quanto per metro). */
    static final float CLOUDS = -4f;
    /** Valore di Mesh.spec delle cascate: tinta = {lunghezza in decine di metri, seme, larghezza}. */
    static final float WATER = -6f;
    /** Valore di Mesh.spec dei nastri del tornado. */
    static final float TWIST = -7f;
    /** Valore di Mesh.spec del mare visto dall'alto: la trama è la veduta aerea (alfa 1 = acqua), lo shader ci mette onde e sole; shine = metri per ripetizione. */
    static final float OCEAN = -5f;
    static final int FLAME = 0, SMOKE = 2, GLOW = 4, SCORCH = 6, SPARK = 8, ASH = 10, MIST = 12, PETAL = 14;
    private static final int MAX = 1500, VERTS = 6;
    final Mesh mesh;
    private final float[] v = new float[MAX * VERTS * Mesh.STRIDE];
    private final float[] px = new float[MAX], py = new float[MAX], pz = new float[MAX], sw = new float[MAX], sh = new float[MAX],
            seed = new float[MAX], age = new float[MAX], k = new float[MAX];
    private final boolean[] flat = new boolean[MAX];
    private final long[] order = new long[MAX];
    private int n;

    FireFx() {
        mesh = new Mesh(v, MAX * VERTS, -1, true, false);
        mesh.dynamic = true;
        mesh.radius = -1f;                                           // mai scartata: i vertici cambiano di continuo
        mesh.castShadow = false;
        mesh.spec = FIRE;
    }

    void clear() { n = 0; }

    boolean any() { return n > 0; }

    void add(int type, float x, float y, float z, float w, float h, float sd, float ag, float str) {
        if (n >= MAX || str <= 0.01f) return;
        px[n] = x; py[n] = y; pz[n] = z; sw[n] = w * 0.5f; sh[n] = h * 0.5f;
        seed[n] = sd; age[n] = ag; k[n] = type + Math.min(0.98f, str);
        flat[n] = type == GLOW || type == SCORCH;
        n++;
    }

    /** Compone la mesh: dal più lontano al più vicino, rivolta alla camera (view = matrice di vista, per colonne). */
    void build(float[] view) {
        float rx = view[0], ry = view[4], rz = view[8], ux = view[1], uy = view[5], uz = view[9], fx = view[2], fy = view[6], fz = view[10];
        // le fiamme stanno a metà tra "dritte" e "di faccia alla camera": dall'alto non si schiacciano, di lato restano verticali
        float vx = ux * 0.6f, vy = uy * 0.6f + 0.4f, vz = uz * 0.6f, vl = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        vx /= vl; vy /= vl; vz /= vl;
        for (int i = 0; i < n; i++) {
            float d = px[i] * fx + py[i] * fy + pz[i] * fz + (flat[i] ? -200f : 0f);      // cresce verso la camera; a terra: prima di tutto
            order[i] = ((long) ((d + 5000f) * 1000f) << 12) | i;
        }
        java.util.Arrays.sort(order, 0, n);
        int o = 0;
        for (int q = 0; q < n; q++) {
            int i = (int) (order[q] & 0xFFF);
            float ax = rx * sw[i], ay = ry * sw[i], az = rz * sw[i], bx = vx * sh[i], by = vy * sh[i], bz = vz * sh[i];
            if (flat[i]) { ax = sw[i]; ay = az = 0; bx = by = 0; bz = sh[i]; }
            o = vert(o, i, -1, -1, ax, ay, az, bx, by, bz);
            o = vert(o, i, 1, -1, ax, ay, az, bx, by, bz);
            o = vert(o, i, 1, 1, ax, ay, az, bx, by, bz);
            o = vert(o, i, -1, -1, ax, ay, az, bx, by, bz);
            o = vert(o, i, 1, 1, ax, ay, az, bx, by, bz);
            o = vert(o, i, -1, 1, ax, ay, az, bx, by, bz);
        }
        mesh.live = n * VERTS;
        mesh.version++;
    }

    private int vert(int o, int i, float s, float t, float ax, float ay, float az, float bx, float by, float bz) {
        v[o] = px[i] + ax * s + bx * t; v[o + 1] = py[i] + ay * s + by * t; v[o + 2] = pz[i] + az * s + bz * t;
        v[o + 3] = 0; v[o + 4] = 1; v[o + 5] = 0;
        v[o + 6] = s; v[o + 7] = t;
        v[o + 8] = seed[i]; v[o + 9] = age[i]; v[o + 10] = k[i];
        v[o + 11] = 0;
        return o + Mesh.STRIDE;
    }
}
