package com.valeriodipaolo.platformgame.core3d;

import java.util.Random;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * I rialzi del cielo: dove il gioco ha caselle più alte, qui si vede montagna vera e non cubi. Ogni casella è un pezzo di balza con la
 * cima erbosa e i fianchi di roccia; la forma viene da un rumore che dipende solo dal punto del mondo, quindi le caselle vicine combaciano
 * e gli spigoli si perdono. Chi gioca cammina sempre dove vede: lo scarto dal bordo vero resta entro due palmi.
 * Qui anche i ponti di corda e le zolle sospese.
 */
final class Crag {
    private final Scene3D s;
    private static final int SUB = 4;

    Crag(Scene3D s) { this.s = s; }

    /** Spostamento naturale di un punto della roccia. */
    private static void wobble(float[] p, float amp) {
        float x = p[0], y = p[1], z = p[2];
        float a = MeshBuilder.noise3(x * 1.15f, y * 0.9f, z * 1.15f, 201) - 0.5f, b = MeshBuilder.noise3(x * 1.15f, y * 0.9f, z * 1.15f, 202) - 0.5f;
        float c = MeshBuilder.noise3(x * 3.6f, y * 2.6f, z * 3.6f, 203) - 0.5f, d = MeshBuilder.noise3(x * 3.6f, y * 2.6f, z * 3.6f, 204) - 0.5f;
        p[0] += amp * (1.5f * a + 0.55f * c); p[2] += amp * (1.5f * b + 0.55f * d);
        p[1] += amp * 0.35f * (MeshBuilder.noise3(x * 1.7f, y, z * 1.7f, 205) - 0.5f);
    }

    /** Il vicino copre questa casella fin qui? (fuori dal corridoio c'è il fianco della cresta) */
    private int nb(World3D w, int x, int z) {
        if (x < 0 || x >= w.W) return beside(w, x < 0 ? 0 : 1, z);
        int h = Scene3D.vis(w, x, z);
        return h == World3D.PIT ? -40 : h;
    }

    private int[][] flankTop;
    private World3D flankOf;

    /**
     * Fuori dal corridoio c'è il fianco della cresta: quanto è alto lungo quella riga, se arriva a filo di una quota (allora la balza ci si
     * salda, senza ciglio né fessura); -1 se resta più in basso.
     */
    private int beside(World3D w, int side, int z) {
        if (flankOf != w) { flankOf = w; flankTop = new int[2][w.length + 8]; for (int[] a : flankTop) java.util.Arrays.fill(a, Integer.MIN_VALUE); }
        if (z < 0 || z >= flankTop[0].length) return -1;
        int v = flankTop[side][z];
        if (v == Integer.MIN_VALUE) {
            float x = (side == 0 ? -1 : 1) * (w.HALF + 0.001f), m = Math.min(s.groundAt(x, z + 0.001f), Math.min(s.groundAt(x, z + 0.5f), s.groundAt(x, z + 0.999f)));
            v = (int) Math.floor(m + 0.30f);
            flankTop[side][z] = v = v < 1 ? -1 : v;
        }
        return v;
    }

    void cell(World3D w, int x, int z, int h) {
        float fx = x - w.HALF;
        boolean l = nb(w, x - 1, z) < h, r = nb(w, x + 1, z) < h, n = nb(w, x, z - 1) < h, f = nb(w, x, z + 1) < h;
        MeshBuilder top = s.mb(w.wood ? Scene3D.K_GRASS : Scene3D.K_BANK, z);
        float[][][] g = new float[SUB + 1][SUB + 1][];
        for (int i = 0; i <= SUB; i++) for (int j = 0; j <= SUB; j++) g[i][j] = point(fx, z, i, j, h, 0f, h);
        for (int i = 0; i < SUB; i++) for (int j = 0; j < SUB; j++) {
            float[][] q = {g[i][j], g[i + 1][j], g[i + 1][j + 1], g[i][j + 1]};
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float[] p = q[k];
                s.lightAt(p[0], p[2], 1f);
                float t = (1.06f + 0.16f * (Scene3D.vnoise(p[0] * 0.8f, p[2] * 0.8f, 206) - 0.5f)) * foot(w, x, z, h, p[0] - fx, p[2] - z);
                float e = 0.10f, nx = (up(p[0] - e, p[2]) - up(p[0] + e, p[2])), nz = (up(p[0], p[2] - e) - up(p[0], p[2] + e)), m = (float) Math.sqrt(nx * nx + nz * nz + 4 * e * e);
                top.colorf(s.lt[0] * t, s.lt[1] * t, s.lt[2] * t);
                top.vert(p[0], p[1], p[2], nx / m, 2 * e / m, nz / m, p[0] * 0.5f, p[2] * 0.5f);
            }
        }
        if (l) side(w, x, z, h, 0);
        if (r) side(w, x, z, h, 1);
        if (n) side(w, x, z, h, 2);
        if (f) side(w, x, z, h, 3);
        Random rr = new Random(x * 131 + z * 17);
        for (int k = w.land == 2 || w.alp == 2 || w.alp > 0 && rr.nextFloat() < 0.8f ? 3 : w.alp > 0 ? 2 : 0; k < 3 && !(w.wood && z >= w.flagZ); k++) s.tuft(Scene3D.K_TUFT, fx + 0.1f + 0.8f * rr.nextFloat(), h - 0.02f, z + 0.1f + 0.8f * rr.nextFloat(), 0.16f + 0.16f * rr.nextFloat(), 3, 0.3f, rr);
        if (rr.nextFloat() < 0.16f) pebble(fx + 0.15f + 0.7f * rr.nextFloat(), h, z + 0.15f + 0.7f * rr.nextFloat(), 0.07f + 0.08f * rr.nextFloat(), rr);
    }

    /** Ombra al piede delle caselle più alte attorno: così i gradoni si leggono anche dall'alto. (u, v) = posizione nella casella. */
    static float foot(World3D w, int x, int z, int h, float u, float v) {
        float d = 9f;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            if (i == 0 && j == 0 || !up1(w, x + i, z + j, h)) continue;
            float dx = i == 0 ? 0f : i < 0 ? Math.max(0f, u) : Math.max(0f, 1f - u), dz = j == 0 ? 0f : j < 0 ? Math.max(0f, v) : Math.max(0f, 1f - v);
            d = Math.min(d, (float) Math.sqrt(dx * dx + dz * dz));
        }
        return d > 0.8f ? 1f : 0.42f + 0.58f * sm(d / 0.8f);
    }

    private static boolean up1(World3D w, int x, int z, int h) { return x >= 0 && x < w.W && z >= 0 && z < w.length && Scene3D.vis(w, x, z) > h; }

    void pebble(float x, float y, float z, float k, Random r) {
        MeshBuilder b = s.mb(Scene3D.K_ROCK, z);
        s.lightAt(x, z, 1f);
        float t = 0.85f + 0.3f * r.nextFloat();
        b.colorf(s.lt[0] * t, s.lt[1] * t, s.lt[2] * t);
        b.rock(x, y + k * 0.15f, z, k * (0.9f + 0.6f * r.nextFloat()), k * (0.5f + 0.4f * r.nextFloat()), k * (0.9f + 0.6f * r.nextFloat()), r.nextInt(9999), 8, 5);
    }

    private static float up(float x, float z) { return 0.045f * (MeshBuilder.noise3(x * 2.1f, 0, z * 2.1f, 207) - 0.5f) * 2f; }

    /** Quanto è pieno il quadrato di mezzo metro attorno a (x, z) di terreno alto almeno h: 1 dentro, 0,5 sul bordo, 0,25 sugli spigoli. */
    private float full(float x, float z, int h) {
        World3D w = s.lvl;
        float u = x + w.HALF - 0.5f, v = z - 0.5f;
        int i = (int) Math.floor(u), j = (int) Math.floor(v);
        u -= i; v -= j;
        return ((nb(w, i, j) >= h ? 1 - u : 0) + (nb(w, i + 1, j) >= h ? u : 0)) * (1 - v) + ((nb(w, i, j + 1) >= h ? 1 - u : 0) + (nb(w, i + 1, j + 1) >= h ? u : 0)) * v;
    }

    /**
     * Punto (i, j) della griglia della casella alla quota y; out = quanto sporge il fianco lì. Tutto dipende solo da dove sta il punto e
     * da quali caselle attorno sono alte almeno h: due caselle vicine trovano lo stesso risultato e non resta nessuna fessura.
     */
    private float[] point(float fx, float fz, int i, int j, float y, float out, int h) {
        float x = fx + i / (float) SUB, z = fz + j / (float) SUB, e = 0.25f, F = full(x, z, h);
        float gx = full(x + e, z, h) - full(x - e, z, h), gz = full(x, z + e, h) - full(x, z - e, h), l = (float) Math.sqrt(gx * gx + gz * gz);
        float[] p = {x, y, z};
        if (l > 1e-3f && F < 0.99f) {
            float in = 0.34f * sm((0.5f - F) * 4f) - (F <= 0.76f ? out : 0f);              // spigoli smussati verso l'interno, fianchi in fuori
            p[0] += gx / l * in; p[2] += gz / l * in;
        }
        // saldata al fianco: il bordo resta dritto e a filo, come la maglia dei lati
        boolean weld = Math.abs(Math.abs(x) - s.lvl.HALF) < 0.001f && F > 0.99f;
        if (!weld) wobble(p, 0.17f);
        if (weld && y == h) { p[1] = Math.max(h - 0.02f, Math.min(h + 0.35f, s.groundAt(Math.signum(x) * (s.lvl.HALF + 0.001f), z))) + 0.01f; return p; }
        if (y == h) { float k = Math.min(1f, (1f - F) * 2f); p[1] = h + up(p[0], p[2]) - 0.06f * k * k; }
        return p;
    }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    /** Fianco libero: dal prato della cima giù fino al terreno del vicino, o fin dentro le nuvole. */
    private void side(World3D w, int x, int z, int h, int sd) {
        float fx = x - w.HALF, base = 0;
        int nx = sd == 0 ? x - 1 : sd == 1 ? x + 1 : x, nz = sd == 2 ? z - 1 : sd == 3 ? z + 1 : z;
        int hn = nb(w, nx, nz);
        if (nx < 0 || nx >= w.W) { float gx = nx < 0 ? -w.HALF - 0.25f : w.HALF + 0.25f; base = Math.min(s.groundAt(gx, z), Math.min(s.groundAt(gx, z + 0.5f), s.groundAt(gx, z + 1f))) - 0.5f; if (base < -2f) base = -18f; }
        else base = hn == -40 ? -18f : hn - 0.35f;
        java.util.ArrayList<Float> ys = new java.util.ArrayList<Float>();
        float y = h;
        ys.add(y); y -= 0.10f; ys.add(y);
        while (y > base) { y -= y > -3f ? 0.36f : 1.6f; ys.add(Math.max(base, y)); }
        int rows = ys.size();
        float[][][] p = new float[rows][SUB + 1][];
        for (int a = 0; a < rows; a++) for (int k = 0; k <= SUB; k++) {
            int i = sd == 0 ? 0 : sd == 1 ? SUB : k, j = sd == 2 ? 0 : sd == 3 ? SUB : k;
            float yy = ys.get(a), dn = h - yy;
            float ledge = Scene3D.vnoise((fx + i / 4f + z + j / 4f) * 0.9f, yy * 1.7f, 208);
            float out = a == 0 ? 0f : a == 1 ? 0.02f : -0.05f + 0.05f * Math.min(4f, dn) + 0.20f * (ledge - 0.45f) * Math.min(1f, dn);     // sotto il ciglio rientra, poi si allarga a balze
            if (w.alp > 0 && sd == 2 && dn > 0.2f) out = 0.02f + 0.12f * (ledge - 0.45f);      // la parete coi ferri è liscia: se facesse pancia coprirebbe appigli e robot
            p[a][k] = point(fx, z, i, j, yy, Math.max(-0.07f, out), h);
        }
        MeshBuilder b = s.mb(Scene3D.K_FOREST, z);
        float sx = sd == 0 ? -1 : sd == 1 ? 1 : 0, sz = sd == 2 ? -1 : sd == 3 ? 1 : 0;
        for (int a = 0; a + 1 < rows; a++) for (int k = 0; k < SUB; k++) {
            int[][] o = {{a, k}, {a, k + 1}, {a + 1, k + 1}, {a, k}, {a + 1, k + 1}, {a + 1, k}};
            for (int[] q : o) {
                float[] v = p[q[0]][q[1]], A = p[Math.max(0, q[0] - 1)][q[1]], B = p[Math.min(rows - 1, q[0] + 1)][q[1]], C = p[q[0]][Math.max(0, q[1] - 1)], D = p[q[0]][Math.min(SUB, q[1] + 1)];
                float ux = B[0] - A[0], uy = B[1] - A[1], uz = B[2] - A[2], vx = D[0] - C[0], vy = D[1] - C[1], vz = D[2] - C[2];
                float mx = uy * vz - uz * vy, my = uz * vx - ux * vz, mz = ux * vy - uy * vx, m = (float) Math.sqrt(mx * mx + my * my + mz * mz) + 1e-9f;
                if (mx * sx + mz * sz < 0) m = -m;
                s.lightAt(v[0], v[2], 1f);
                float foot = base > -10f ? 0.38f + 0.42f * sm((v[1] - base) / 1.0f) : 0.85f, lip = q[0] <= 1 ? 1.25f : 0.90f;
                float t = foot * lip * 0.98f; if (w.alp > 0) t = (sd == 2 ? 1.75f : 1.15f) * (0.55f + 0.45f * foot) * lip * (0.86f + 0.28f * Scene3D.vnoise(v[0] * 1.1f, v[1] * 0.8f, 211));      // la parete che si scala guarda chi arriva: deve leggersi
                if (w.wood) b.colorf(s.lt[0] * t * Wood.rock[0], s.lt[1] * t * Wood.rock[1], s.lt[2] * t * Wood.rock[2]); else
                b.colorf(s.lt[0] * t, s.lt[1] * t, s.lt[2] * t);
                b.vert(v[0], v[1], v[2], mx / m, my / m, mz / m, 0, 0);
            }
        }
        if (w.alp == 0) for (int k = 0; k < SUB; k++) {                                          // erba che pende dal ciglio, a chiazze
            float[] a = p[0][k], c = p[0][k + 1];
            float hang = Scene3D.vnoise(a[0] * 1.3f + 5f, a[2] * 1.3f + h, 209);
            if (hang > 0.42f) s.fringeAt(a[0], a[2], c[0], c[2], sx, sz, Math.min(a[1], c[1]) + 0.03f, 0.35f + 0.9f * (hang - 0.42f) / 0.58f);
        }
    }

    // ------------------------------------------------------------------ ponti di corda

    /** Un ponte sospeso per ogni gruppo di righe con caselle LOOK_BRIDGE: assi consumate, corde che pendono, pali alle estremità. */
    void bridges(World3D w) {
        if (w.look == null || w.wood && !w.carts.isEmpty()) return;
        for (int z = 1; z < w.length - 1; z++) {
            if (!bridge(w, z) || bridge(w, z - 1)) continue;
            int z1 = z;
            while (bridge(w, z1 + 1)) z1++;
            int x0 = w.W, x1 = -1;
            for (int x = 0; x < w.W; x++) if (w.look[z * w.W + x] == World3D.LOOK_BRIDGE) { x0 = Math.min(x0, x); x1 = Math.max(x1, x); }
            build(x0 - w.HALF, x1 + 1 - w.HALF, z, z1 + 1);
        }
    }

    private static boolean bridge(World3D w, int z) {
        for (int x = 0; x < w.W; x++) if (z >= 0 && z < w.length && w.look[z * w.W + x] == World3D.LOOK_BRIDGE) return true;
        return false;
    }

    /** La parte ferma: pali storti alle estremità, con la corda annodata. Assi e corde si muovono: le disegna spans. */
    private void build(float xa, float xb, float za, float zb) {
        Random r = new Random((long) (za * 31));
        float[] rope = {0.62f, 0.50f, 0.34f};
        if (s.lvl.eden) {                                                         // in paradiso: colonnine di marmo con la sfera d'oro
            for (int sd = -1; sd <= 1; sd += 2) for (int e = 0; e < 2; e++) {
                float x = sd < 0 ? xa - 0.14f : xb + 0.14f, z = e == 0 ? za - 0.15f : zb + 0.15f;
                Eden.column(s.mb(Scene3D.K_STONE, z), x, -0.25f, z, 0.11f, 1.35f);
                s.mb(Scene3D.K_DIRT, z).colorf(1f, 1f, 1f).ellipsoid(x, 1.24f, z, 0.17f, 0.17f, 0.17f, 14, 10);
            }
            return;
        }
        for (int sd = -1; sd <= 1; sd += 2) for (int e = 0; e < 2; e++) {
            float x = sd < 0 ? xa - 0.10f : xb + 0.10f, z = e == 0 ? za - 0.15f : zb + 0.15f, lx = 0.10f * sd, h = 1.25f + 0.3f * r.nextFloat();
            FoeModels.tube(s.mb(Scene3D.K_TRUNK, z), x, -0.4f, z, x + lx, h, z + 0.08f * (r.nextFloat() - 0.5f), 0.10f, 0.075f, 9, FoeModels.flat(new float[] {1.2f, 1.02f, 0.84f}));
            FoeModels.tube(s.mb(Scene3D.K_PROP, z), x + lx * 0.6f, 0.86f, z, x + lx * 0.7f, 1.0f, z, 0.115f, 0.115f, 9, FoeModels.flat(rope));
        }
    }

    private Mesh[] plankMesh, ropeMesh;
    private final MeshBuilder tmp = new MeshBuilder();

    private static Mesh dyn(int verts, int tex) { Mesh m = new Mesh(new float[verts * Mesh.STRIDE], verts, tex, false, true); m.dynamic = true; m.radius = -1f; return m; }

    private void load(Mesh m) {
        int n = Math.min(tmp.n, m.v.length);
        System.arraycopy(tmp.d, 0, m.v, 0, n);
        m.live = n / Mesh.STRIDE; m.version++;
        tmp.n = 0;
    }

    /** Assi e corde dei ponti: ondeggiano sotto il peso, le assi si staccano e precipitano, alla fine le corde si strappano e pendono. */
    void spans(World3D w, Gfx3D g, float[] ident, float near, float far) {
        if (w.spans.isEmpty() || w.wood && !w.carts.isEmpty()) return;      // la ferrovia ha i suoi ponti: Wood.trestles
        int cnt = w.spans.size();
        if (plankMesh == null || plankMesh.length != cnt) { plankMesh = new Mesh[cnt]; ropeMesh = new Mesh[cnt]; }
        for (int q = 0; q < cnt; q++) {
            Span p = w.spans.get(q);
            if (p.zb < near - 2f || p.za > far) continue;
            if (plankMesh[q] == null) { plankMesh[q] = dyn(p.n * 36, s.ktex[Scene3D.K_TRUNK]); ropeMesh[q] = dyn(6000, -1); if (w.eden) { plankMesh[q] = dyn(p.n * 36, com.valeriodipaolo.platformgame.core.Img.R3E_IRIS); plankMesh[q].spec = 0.35f; plankMesh[q].shine = 40f; ropeMesh[q].spec = 0.9f; ropeMesh[q].shine = 30f; } }
            float t = w.time, load = w.onGround && w.pz > p.za && w.pz < p.zb ? 1f : 0f;
            tmp.n = 0;
            for (int i = 0; i < p.n; i++) {
                float z = p.z[i], h1 = Scene3D.hash(i, q, 321), h2 = Scene3D.hash(i, q, 322), h3 = Scene3D.hash(i, q, 323), h4 = Scene3D.hash(i, q, 324), age = t - p.fall[i];
                if (age > 1.7f) continue;
                float dz = z - w.pz, y = sag(z, p.za, p.zb) - 0.045f - 0.05f * load * (float) Math.exp(-dz * dz * 1.3f) + 0.012f * (float) Math.sin(t * 2.1f + z * 0.8f), x = 0.02f * (float) Math.sin(t * 1.3f + z * 0.4f);
                float tone = 1.15f + 0.6f * h1, yaw = 0.07f * (h2 - 0.5f), roll = 0.05f * (h3 - 0.5f), pitch = 0f, ea = p.xa - 0.12f - 0.16f * h2, eb = p.xb + 0.12f + 0.16f * h3;
                if (h4 < 0.10f) { if (h1 < 0.5f) ea += 0.35f; else eb -= 0.35f; }
                if (age > -0.35f && age <= 0f) { float k = 1f + age / 0.35f; roll += 0.10f * k * (float) Math.sin(t * 55f + i); y -= 0.03f * k; }             // cigola prima di staccarsi
                if (age > 0f) { y -= 1.2f * age + 9f * age * age; roll += (h1 - 0.5f) * 5.5f * age; pitch = (h2 - 0.5f) * 9f * age; yaw += (h3 - 0.5f) * 1.6f * age; }
                if (w.eden) { yaw *= 0.2f; if (age <= 0f) roll *= 0.3f; ea = p.xa - 0.10f; eb = p.xb + 0.10f; tone = 0.93f + 0.07f * h1; tmp.colorf(tone, tone, tone); } else
                tmp.colorf(0.92f * tone, 0.80f * tone, 0.66f * tone);
                plank(tmp, ea + x, eb + x, y, z, 0.105f + 0.03f * h3, 0.035f, yaw, Math.max(-1.4f, Math.min(1.4f, roll)), pitch);
            }
            load(plankMesh[q]);
            plankMesh[q].snow = 0.72f * s.snowAt(p.za);
            g.draw(plankMesh[q], ident, 1, 1, 1, 1, w.eden ? 0.45f : 0);
            float a = t >= p.snap ? t - p.snap : 0f, th = a <= 0f ? 0f : 1.42f * (1f - (float) (Math.exp(-1.5f * a) * Math.cos(2.7f * a)));
            float[] rope = w.eden ? new float[] {1.0f, 0.78f, 0.36f} : new float[] {0.62f, 0.50f, 0.34f};
            float len = p.zb - p.za;
            int n = Math.max(6, Math.round(len / 0.8f));
            for (int sd = -1; sd <= 1; sd += 2) {
                float x = sd < 0 ? p.xa - 0.10f : p.xb + 0.10f;
                for (int level = 0; level < 2; level++) {
                    float[] o = null;
                    for (int i = 0; i <= n; i++) {
                        float z = p.za + len * i / n;
                        float[] c = hung(x + 0.02f * (float) Math.sin(t * 1.3f + z * 0.4f), level == 0 ? hand(z, p.za, p.zb) : sag(z, p.za, p.zb) - 0.07f, z, p.zb, th, level);
                        if (o != null) FoeModels.tube(tmp, o[0], o[1], o[2], c[0], c[1], c[2], 0.028f, 0.028f, 5, FoeModels.flat(rope));
                        o = c;
                    }
                }
                int k = 0;
                for (float z = p.za + 0.5f; z < p.zb - 0.2f; z += 0.95f, k++) {
                    float[] c = hung(x, sag(z, p.za, p.zb) - 0.06f, z, p.zb, th, 1), d = hung(x + 0.03f * (Scene3D.hash(k, q, 325) - 0.5f), hand(z, p.za, p.zb), z, p.zb, th, 0);
                    FoeModels.tube(tmp, c[0], c[1], c[2], d[0], d[1], d[2], 0.014f, 0.014f, 4, FoeModels.flat(rope));
                }
            }
            load(ropeMesh[q]);
            g.draw(ropeMesh[q], ident, 1, 1, 1, 1, 0);
        }
    }

    /** Un punto della corda, che dopo lo strappo ruota attorno al capo rimasto legato (z1). */
    private static float[] hung(float x, float y, float z, float z1, float th, int level) {
        if (th <= 0f) return new float[] {x, y, z};
        float l = z1 - z, a = th * Math.min(1f, 0.55f + 0.45f * l / 3f), y0 = level == 0 ? 0.95f : -0.05f, dy = y - y0;
        return new float[] {x, y0 + dy * (float) Math.cos(a) - l * (float) Math.sin(a), z1 - l * (float) Math.cos(a) - dy * (float) Math.sin(a) * 0.3f + 0.12f};
    }

    private static float sag(float z, float za, float zb) { float t = Math.max(0f, Math.min(1f, (z - za) / (zb - za))); return -0.01f - 0.05f * 4f * t * (1 - t); }

    private static float hand(float z, float za, float zb) { float t = Math.max(0f, Math.min(1f, (z - za) / (zb - za))); return 1.0f - 0.34f * 4f * t * (1 - t); }

    private void plank(MeshBuilder b, float xa, float xb, float y, float z, float hw, float hh, float yaw, float roll, float pitch) {
        float cx = (xa + xb) / 2, hl = (xb - xa) / 2;
        float[][] c = new float[8][];
        float cr = (float) Math.cos(roll), sr = (float) Math.sin(roll), cp = (float) Math.cos(pitch), sp = (float) Math.sin(pitch), cy = (float) Math.cos(yaw), sy = (float) Math.sin(yaw);
        for (int i = 0; i < 8; i++) c[i] = turn((i & 1) == 0 ? -hl : hl, (i & 2) == 0 ? -hh : hh, (i & 4) == 0 ? -hw : hw, cr, sr, cp, sp, cy, sy, cx, y, z);
        int[][] f = {{2, 3, 7, 6}, {0, 1, 5, 4}, {0, 1, 3, 2}, {4, 5, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        float[][] n = {{0, 1, 0}, {0, -1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
        for (int k = 0; k < 6; k++) {
            float[] m = turn(n[k][0], n[k][1], n[k][2], cr, sr, cp, sp, cy, sy, 0, 0, 0);
            for (int q : new int[] {0, 1, 2, 0, 2, 3}) {
                int i = f[k][q];
                float[] v = c[i];
                b.vert(v[0], v[1], v[2], m[0], m[1], m[2], s.lvl.eden ? (i & 4) == 0 ? 0.02f : 0.98f : ((i & 4) == 0 ? -hw : hw) * 1.5f + ((i & 2) == 0 ? 0f : 0.1f) + z * 1.5f, s.lvl.eden ? (i & 1) == 0 ? 0.02f : 0.98f : ((i & 1) == 0 ? -hl : hl) * 0.45f + z * 0.37f);
            }
        }
    }

    private static float[] turn(float x, float y, float z, float cr, float sr, float cp, float sp, float cy, float sy, float ox, float oy, float oz) {
        float y1 = y * cp - z * sp, z1 = y * sp + z * cp, x2 = x * cr - y1 * sr, y2 = x * sr + y1 * cr;
        return new float[] {ox + x2 * cy + z1 * sy, oy + y2, oz - x2 * sy + z1 * cy};
    }

    // ------------------------------------------------------------------ zolle sospese (le zattere del cielo)

    private Mesh[] rock, cap;

    /** Grandezza di una zolla. */
    static final float RAFT = 0.74f, CREPE_Y = 0.50f;
    private Mesh crepe;

    /** Pezzi di montagna che galleggiano: reggono un istante chi ci sale, poi cedono e precipitano nelle nuvole; dopo un po' ne risale un'altra. */
    void rafts(World3D w, Gfx3D g, float near, float far) {
        if (w.rafts.isEmpty()) return;
        if (rock == null) {
            rock = new Mesh[3]; cap = new Mesh[3];
            for (int i = 0; i < 3; i++) if (w.eden) { rock[i] = Eden.isleBody(61 + i * 13, RAFT, true); cap[i] = Eden.isleTop(61 + i * 13, RAFT); } else { rock[i] = SkyfallScene.buildRock(61 + i * 13); cap[i] = SkyfallScene.buildCap(61 + i * 13); }
        }
        float[] m = new float[16];
        for (float[] r : w.rafts) {
            float z = r[1] + 0.5f, x = r[0] - w.HALF + 0.5f;
            if (z < near || z > far + 4) continue;
            float sink = World3D.raftSink(r, w.time), age = r[2] < 0 ? -1f : w.time - r[2];
            float y = -0.36f + 0.05f * (float) Math.sin(w.time * 1.4f + z * 2.1f + x), k = RAFT, shake = 0f;
            if (age >= 0f && age < 0.55f) shake = age / 0.55f;                       // trema prima di cedere
            else if (sink > 0f) {
                if (age < r[3]) { float t = age - 0.55f; if (t > 1.3f) continue; y -= 11f * t * t + 1.2f * t; }
                else y -= 2.5f * sink;                                             // un'altra risale dalle nuvole
            }
            if (w.wood) { s.wood.post(g, x + 0.03f * shake * (float) Math.sin(w.time * 47f), age >= 0f && sink > 0f && age >= r[3] ? -2.5f * sink : y + 0.36f - 0.05f * (float) Math.sin(w.time * 1.4f + z * 2.1f + x), z, 0f, r[0] * 1.9f + r[1] * 0.7f); continue; }
            int v = ((int) (r[0] * 3 + r[1])) % 3;
            Mat4.setIdentity(m);
            Mat4.translate(m, x + 0.03f * shake * (float) Math.sin(w.time * 47f), y, z);
            Mat4.rotateY(m, r[0] * 1.9f + r[1] * 0.7f);
            Mat4.rotateZ(m, 0.03f * (float) Math.sin(w.time * 1.1f + z) + 0.05f * shake * (float) Math.sin(w.time * 39f) + (sink > 0f && age < r[3] ? 0.9f * (age - 0.55f) : 0f));
            Mat4.scale(m, k, k * 1.15f, k);
            rock[v].snow = cap[v].snow = s.snowAt(z);
            g.draw(rock[v], m, 0.95f, 0.93f, 0.9f, 1, 0);
            if (!w.eden) { g.draw(cap[v], m, 1.55f, 1.4f, 1.35f, 1, 0); continue; }
            g.draw(cap[v], m, 1.06f, 1.12f, 1.30f, 1, 0);                              // le nuvole che cedono: più grigie delle altre, con l'orlo segnato e piene di crepe
            if (crepe == null) { MeshBuilder b = new MeshBuilder(); b.colorf(1f, 1f, 1f); b.quad(-0.86f, 0, -0.86f, 0.86f, 0, -0.86f, 0.86f, 0, 0.86f, -0.86f, 0, 0.86f, 0, 1, 0, 0, 0, 1, 1); crepe = b.build(Img.R3E_CREPE, true, false); crepe.castShadow = false; }
            Mat4.translate(m, 0f, CREPE_Y, 0f); g.draw(crepe, m, 1f, 1f, 1f, 1f, 0.35f);
        }
    }
}
