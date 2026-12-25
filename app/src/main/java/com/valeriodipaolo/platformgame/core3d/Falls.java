package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * Le cascate del cielo. L'acqua segue la roccia vera: esce da una spaccatura, scavalca un ciglio di pietre, corre sulla parete, si stacca
 * dove la parete rientra, rimbalza sulle cenge e finisce in una pozza o nelle nuvole. Sulle isole grandi nasce da una polla sul prato.
 * Il percorso si calcola una volta sola lasciando cadere una goccia sul terreno (Flank, Solid).
 */
final class Falls {
    private final Scene3D s;
    private final FireFx fx;
    private final float[] m = new float[16];
    private final List<Fall> all = new ArrayList<Fall>();

    /** Una cascata: roccia bagnata, velo d'acqua, getto davanti; dove schizza; la pozza (o la polla). */
    private static final class Fall {
        float z, wide, len, ex, end, ez;
        Mesh wet, veil, jet;
        /** {x, y, z, forza}. */
        final List<float[]> hits = new ArrayList<float[]>();
        final List<Decal> pools = new ArrayList<Decal>();
    }

    Falls(Scene3D s, FireFx fx) { this.s = s; this.fx = fx; }

    void clear() { all.clear(); }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    // ------------------------------------------------------------------ dalla parete

    /** Sorgente a quota top sulla parete dal lato di x, a z; wide = larghezza del velo. */
    void cliff(World3D w, float x, float top, float z, float wide, Random r) {
        final float H = w.HALF, sg = x < 0 ? -1f : 1f;
        float at = -1f, best = -99f, bestD = 0f;
        for (float d = 0.2f; d < 7f; d += 0.05f) {
            float y = w.flank.y(sg * (H + d), z);
            if (y > best) { best = y; bestD = d; }
            if (y >= top) { at = d; break; }
        }
        if (at < 0f) { at = bestD; top = best - 0.2f; }
        if (top < 2.5f) return;
        Fall f = new Fall();
        f.z = z; f.wide = wide;
        source(w, sg, sg * (H + at), top, z, wide, r);
        // la goccia
        List<float[]> p = new ArrayList<float[]>();
        float px = sg * (H + at + 0.35f), py = top + 0.12f, vx = 1.5f, vy = 0f, run = 0f, lx = px, ly = py;
        p.add(new float[] {px, py, z});
        boolean pool = false;
        float air = 0f, lastHit = top;
        for (int i = 0; i < 1500; i++) {
            float dt = 0.005f;
            vy -= 9.8f * dt;
            px -= sg * vx * dt; py += vy * dt;
            float d = Math.abs(px) - H, g = d > at - 0.3f ? top + 0.06f : w.flank.y(px, z) + 0.05f, k = (g - (w.flank.y(px - sg * 0.12f, z) + 0.05f)) / 0.12f;
            if (d <= at - 0.3f && !w.flank.solid(px, z)) g = -99f;
            if (py > g) air += dt;
            else {
                if (vy < -4.5f && air > 0.12f && lastHit - g > 1.6f && f.hits.size() < 2) { lastHit = g; if (g < top - 2.0f) f.hits.add(new float[] {px, g, z, Math.min(1.4f, -vy / 7f)}); vx = 0.8f; }
                air = 0f; py = g; vy = Math.min(0f, -Math.max(0f, k) * vx);
                vx += ((k > 1.5f ? 0.9f : 1.3f) - vx) * 0.03f;
                run = k < 0.8f && py < top - 1.5f ? run + vx * dt : 0f;
                if (run > 0.45f || d < 0.5f && py < top - 1.5f) { pool = true; }
            }
            if ((px - lx) * (px - lx) + (py - ly) * (py - ly) > 0.05f || pool) { p.add(new float[] {px, py, z}); lx = px; ly = py; }
            if (pool || py < Ridge.sea(w, z) + 0.8f || d < 0.15f) break;
        }
        sheet(f, p, wide, pool, new Clear() {
            public void fix(World3D w, float[] v, float gap) {
                float sd = v[0] < 0 ? -1f : 1f;
                for (int i = 0; i < 22 && Math.abs(v[0]) > w.HALF + 0.30f && w.flank.solid(v[0], v[2]) && w.flank.y(v[0], v[2]) + gap > v[1]; i++) v[0] -= sd * 0.05f;
            }
        }, w, -sg, 0f, r);
        if (!w.eden) wet(f, w, p, sg, wide, pool);
        if (pool && w.eden) { float[] e = p.get(p.size() - 1); f.hits.add(new float[] {e[0], e[1], z, 1.2f}); }      // in paradiso l'acqua sparisce nella nuvola: solo spruzzi
        else if (pool) {
            float[] e = p.get(p.size() - 1);
            Decal d = new Decal(16, Img.R3H_POOL);
            float cx = e[0], size = wide * 1.7f + 1.0f;
            d.lay(s, w, cx, z - 0.15f, size, 6.283f * r.nextFloat(), e[1] + 0.35f, 0.05f);
            f.pools.add(d);
            f.hits.add(new float[] {e[0], e[1], z, 1.2f});
            for (int i = 0; i < 15; i++) {                                     // sassi bagnati e ciuffi attorno alla pozza
                float a = 6.283f * (i + r.nextFloat()) / 15f, q = size * (0.36f + 0.10f * r.nextFloat()), x1 = cx + q * (float) Math.cos(a), z1 = z - 0.15f + q * (float) Math.sin(a), y1 = w.groundUnder(x1, z1, e[1] + 0.9f), k = 0.10f + 0.15f * r.nextFloat();
                if (y1 != y1 || Math.abs(x1) < H + 0.1f) continue;
                if (i % 3 == 2) s.tuft(Scene3D.K_TUFT, x1, y1, z1, 0.3f + 0.3f * r.nextFloat(), 3, 0.3f, r);
                else stone(x1, y1 + k * 0.2f, z1, k * 1.2f, k * 0.8f, k, 0.62f, r);
            }
        }
        last(f, p);
    }

    private void last(Fall f, List<float[]> p) { float[] e = p.get(p.size() - 1); f.ex = e[0]; f.end = e[1]; f.ez = e[2]; all.add(f); }

    private void stone(float x, float y, float z, float rx, float ry, float rz, float t, Random r) {
        MeshBuilder b = s.mb(Scene3D.K_ROCK, z);
        s.lightAt(x, z, 1f);
        t *= 0.85f + 0.3f * r.nextFloat();
        b.colorf(s.lt[0] * t, s.lt[1] * t, s.lt[2] * t);
        b.rock(x, y, z, rx, ry, rz, r.nextInt(9999), 11, 8);
    }

    /** La sorgente: una spaccatura buia nella parete, incorniciata da massi muschiosi, con il ciglio su cui l'acqua scavalca. */
    private void source(World3D w, float sg, float x, float y, float z, float wide, Random r) {
        float a = wide * 0.62f;
        MeshBuilder b = s.mb(Scene3D.K_ROCK, z);
        if (w.eden) b.colorf(0.30f, 0.40f, 0.58f); else b.colorf(0.035f, 0.035f, 0.04f);
        b.rock(x + sg * 0.22f, y + 0.42f, z, 0.42f, 0.52f + 0.12f * wide, a * 1.05f, 5, 14, 9);                            // il buio dentro
        for (int e = -1; e <= 1; e += 2) {                                                                          // spalle
            stone(x - sg * 0.05f, y + 0.10f, z + e * (a + 0.30f), 0.55f, 0.75f + 0.25f * r.nextFloat(), 0.42f, 0.95f, r);
            stone(x + sg * 0.12f, y + 0.95f, z + e * (a + 0.10f), 0.50f, 0.50f, 0.45f, 1.0f, r);
            stone(x - sg * 0.30f, y - 0.45f, z + e * (a + 0.12f), 0.36f, 0.42f, 0.34f, 0.75f, r);
        }
        stone(x + sg * 0.02f, y + 1.32f + 0.1f * wide, z - 0.2f * wide, 0.72f, 0.42f, a * 0.95f, 1.05f, r);                      // architrave
        stone(x + sg * 0.10f, y + 1.40f + 0.1f * wide, z + 0.5f * wide, 0.62f, 0.38f, a * 0.60f, 0.95f, r);
        for (int i = 0; i < 4; i++) stone(x - sg * (0.10f + 0.08f * r.nextFloat()), y - 0.16f, z + a * (i - 1.5f) * 0.55f, 0.36f, 0.20f, a * 0.30f, 0.55f, r);      // il ciglio consumato
        for (int i = 0; i < 9; i++) {                                                                                // muschio che pende dall'architrave e dal ciglio
            float zz = z + (i / 8f - 0.5f) * 2f * (a + 0.35f), up = i % 2 == 0 ? y + 1.05f + 0.1f * wide : y - 0.02f;
            if (!w.eden && (i % 2 == 0 || Math.abs(zz - z) > a * 0.8f)) s.fringeAt(x - sg * 0.52f, zz - 0.28f, x - sg * 0.52f, zz + 0.28f, -sg, 0, up, 0.9f);
        }
        if (!w.eden) for (int i = 0; i < 6; i++) { float zz = z + (r.nextFloat() - 0.5f) * 2.6f * a; s.tuft(Scene3D.K_TUFT, x + sg * 0.1f * r.nextFloat(), y + 1.62f + 0.1f * wide, zz, 0.3f + 0.3f * r.nextFloat(), 3, 0.3f, r); }
    }

    // ------------------------------------------------------------------ dalle isole

    /** Isola grande: una polla in mezzo al prato, il ruscello che arriva all'orlo e il salto nel vuoto. */
    void isle(World3D w, final Solid o, float ang, Random r) {
        final float k = o.a, dx = (float) Math.cos(ang), dz = (float) Math.sin(ang);
        Fall f = new Fall();
        f.z = o.z; f.wide = 0.30f * k;
        List<float[]> p = new ArrayList<float[]>();
        float t = 0.10f * k, y = 0, vy = 0, v = 1.3f, lt = -9f, ly = 0;
        boolean off = false;
        for (int i = 0; i < 3000; i++) {
            float x = o.x + dx * t, z = o.z + dz * t, g = o.top(x, z, 0f);
            if (!off && g != g) { off = true; vy = -0.4f; }
            if (!off) { y = g + 0.05f; t += 0.02f; } else { vy -= 9.8f * 0.008f; y += vy * 0.008f; t += v * 0.008f; }
            if ((t - lt) * (t - lt) + (y - ly) * (y - ly) > 0.06f) { p.add(new float[] {x, y, z}); lt = t; ly = y; }
            if (y < o.y1 - 9f - 1.6f * k || y < Ridge.sea(w, z) + 0.8f) break;
        }
        if (p.size() < 4) return;
        sheet(f, p, f.wide, false, new Clear() {
            public void fix(World3D w, float[] q, float gap) { float g = o.top(q[0], q[2], 0f); if (g == g && g + gap * 0.6f > q[1]) q[1] = g + gap * 0.6f; }
        }, w, dx, dz, r);
        Decal d = new Decal(14, Img.R3H_POOL);
        d.lay(s, w, o.x + dx * 0.10f * k, o.z + dz * 0.10f * k, 0.62f * k, ang, 1e6f, 0.05f);
        f.pools.add(d);
        float rim = 0f;
        while (o.top(o.x + dx * rim, o.z + dz * rim, 0f) == o.top(o.x + dx * rim, o.z + dz * rim, 0f) && rim < 2f * k) rim += 0.05f;
        for (int i = 0; i < 26; i++) {                                              // sponde di sassi, attorno alla polla e lungo il ruscello
            float a, u, sd;
            if (i < 12) { a = 6.283f * i / 12f; u = 0.10f * k + 0.25f * k * (float) Math.cos(a); sd = 0.25f * k * (float) Math.sin(a); if (Math.abs(sd) < 0.14f * k && u > 0.1f * k) continue; }
            else { u = 0.35f * k + (rim - 0.35f * k) * ((i - 12) / 2) / 6.4f; sd = (i % 2 == 0 ? -1 : 1) * f.wide * (0.50f + 0.12f * r.nextFloat()); }
            float x = o.x + dx * u - dz * sd, z = o.z + dz * u + dx * sd, g = o.top(x, z, 0f), q = k * (0.022f + 0.022f * r.nextFloat());
            if (g == g) stone(x, g + q * 0.3f, z, q * 1.3f, q * 0.9f, q * 1.2f, 0.85f, r);
        }
        last(f, p);
    }

    // ------------------------------------------------------------------ maglie

    /** Toglie un punto dell'acqua dalla roccia. */
    private interface Clear { void fix(World3D w, float[] v, float gap); }

    /** Velo e getto lungo il percorso p; (ox, oz) = verso in cui l'acqua va, visto dall'alto. */
    private void sheet(Fall f, List<float[]> p, float wide, boolean pool, Clear c, World3D w, float ox, float oz, Random r) {
        int n = p.size();
        float[] at = new float[n];
        for (int i = 1; i < n; i++) { float[] a = p.get(i - 1), b = p.get(i); at[i] = at[i - 1] + (float) Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])); }
        float len = Math.max(1f, at[n - 1]), vend = pool ? 0.60f : 1f;              // lo shader sfuma l'ultimo terzo: con la pozza l'acqua arriva intera
        f.len = len / vend;
        for (int layer = 0; layer < 2; layer++) {
            final int cols = layer == 0 ? 12 : 6;
            float[][][] q = new float[n][cols + 1][];
            for (int i = 0; i < n; i++) {
                float[] a = p.get(i);
                float ww = wide * (layer == 0 ? 0.62f + 0.38f * sm(at[i] / 1.6f) + 0.035f * at[i] : 0.42f + 0.02f * at[i]);
                for (int j = 0; j <= cols; j++) {
                    float u = j / (float) cols - 0.5f, mv = 0.16f * wide * (Scene3D.vnoise(at[i] * 0.5f + layer * 9f, j * 0.35f + a[2], 391) - 0.5f) * sm(at[i]), out = (0.10f + 0.05f * layer) * wide * (1f - 4f * u * u) * sm(at[i] / 0.8f) + 0.05f * layer;
                    float[] v = {a[0] - oz * (u * ww + mv) + ox * out, a[1] + 0.05f * (1f - 4f * u * u), a[2] + ox * (u * ww + mv) + oz * out};
                    c.fix(w, v, 0.07f + 0.05f * layer);
                    q[i][j] = v;
                }
            }
            for (int pass = 0; pass < 4; pass++) for (int c0 = 0; c0 < 3; c0++) {        // niente seghettature: il velo è liscio lungo la corrente e di traverso
                float[][] cp = new float[n][cols + 1];
                for (int i = 0; i < n; i++) for (int j = 0; j <= cols; j++) {
                    float a = q[i][j][c0];
                    if (i > 0 && i + 1 < n) a = 0.5f * a + 0.25f * (q[i - 1][j][c0] + q[i + 1][j][c0]);
                    if (j > 0 && j < cols && c0 < 2) a = 0.6f * a + 0.2f * (q[i][j - 1][c0] + q[i][j + 1][c0]);
                    cp[i][j] = a;
                }
                for (int i = 0; i < n; i++) for (int j = 0; j <= cols; j++) q[i][j][c0] = cp[i][j];
            }
            MeshBuilder b = new MeshBuilder();
            for (int i = 0; i + 1 < n; i++) for (int j = 0; j < cols; j++) for (int[] o : new int[][] {{0, 0}, {0, 1}, {1, 1}, {0, 0}, {1, 1}, {1, 0}}) {
                float[] v = q[i + o[0]][j + o[1]];
                b.vert(v[0], v[1], v[2], ox, 0.3f, oz, (j + o[1]) / (float) cols, vend * at[i + o[0]] / len);
            }
            Mesh k = b.build(-1, true, true);
            k.castShadow = false; k.spec = FireFx.WATER; k.shine = 1f;
            if (layer == 0) f.veil = k; else f.jet = k;
        }
    }

    /** La roccia attorno all'acqua è scura e bagnata. */
    private void wet(Fall f, World3D w, List<float[]> p, float sg, float wide, boolean pool) {
        MeshBuilder b = new MeshBuilder();
        float x0 = p.get(0)[0] - sg * 0.35f, x1 = p.get(p.size() - 1)[0];
        final int n = Math.max(6, Math.round(Math.abs(x1 - x0) / 0.12f)), cols = 8;
        float[][][] q = new float[n + 1][cols + 1][];
        for (int i = 0; i <= n; i++) for (int j = 0; j <= cols; j++) {
            float x = x0 + (x1 - x0) * i / n, z = p.get(0)[2] + (j / (float) cols - 0.5f) * wide * 2.3f, e = 0.1f;
            float nx = w.flank.y(x - e, z) - w.flank.y(x + e, z), nz = w.flank.y(x, z - e) - w.flank.y(x, z + e), l = (float) Math.sqrt(nx * nx + nz * nz + 4 * e * e);
            if (w.flank.solid(x, z)) q[i][j] = new float[] {x + 0.05f * nx / l, w.flank.y(x, z) + 0.05f * 2 * e / l, z + 0.05f * nz / l};
        }
        for (int i = 0; i < n; i++) for (int j = 0; j < cols; j++) {
            if (q[i][j] == null || q[i + 1][j] == null || q[i][j + 1] == null || q[i + 1][j + 1] == null) continue;
            for (int[] o : new int[][] {{0, 0}, {0, 1}, {1, 1}, {0, 0}, {1, 1}, {1, 0}}) {
                float[] v = q[i + o[0]][j + o[1]];
                b.vert(v[0], v[1], v[2], 0, 1, 0, (j + o[1]) / (float) cols, 0.10f + 0.55f * (i + o[0]) / n);
            }
        }
        f.wet = b.build(Img.SHADOW, true, true);
        f.wet.castShadow = false;
    }

    // ------------------------------------------------------------------ fotogramma

    void draw(World3D w, Gfx3D g) {
        float t = w.time;
        for (int q = 0; q < all.size(); q++) {
            Fall f = all.get(q);
            float far = f.z - w.pz;
            if (far < -14f || far > 95f) continue;
            Mat4.setIdentity(m);
            if (f.wet != null && far < 60f) g.draw(f.wet, m, 1, 1, 1, 0.85f, 0.4f);
            for (Decal d : f.pools) if (far < 70f) g.draw(d.mesh, m, 1, 1, 1, 0.95f, 0.15f);
            g.draw(f.veil, m, f.len / 10f, Scene3D.hash(q, 1, 241), f.wide, 1, 1);
            if (far < 55f) g.draw(f.jet, m, f.len / 10f, Scene3D.hash(q, 2, 241), f.wide * 0.55f, 1, 1);
            if (far > 50f) continue;
            for (int k = 0; k < f.hits.size(); k++) {                              // dove l'acqua batte: vapore che si allarga e gocce che saltano
                float[] h = f.hits.get(k);
                for (int i = 0; i < 6; i++) {
                    float u = t / 1.5f + (i + Scene3D.hash(i, q + k, 392)) / 6f, c = (float) Math.floor(u), ag = u - c, h1 = Scene3D.hash(i, (int) c + k, 393) - 0.5f, h2 = Scene3D.hash(i, (int) c + k, 394) - 0.5f, sz = f.wide * (0.35f + 0.60f * ag) * h[3];
                    fx.add(FireFx.MIST, h[0] + h1 * (0.5f + ag) * f.wide * 0.7f, h[1] + 0.15f + 0.8f * ag * h[3], h[2] + h2 * (0.8f + ag) * f.wide, sz, sz * 0.8f, h1 + 0.5f, 0.2f + 0.4f * ag, 0.42f * (1f - ag) * Math.min(1f, ag * 6f));
                }
                if (far < 26f) for (int i = 0; i < 12; i++) {
                    float u = t / 0.6f + Scene3D.hash(i, q + k, 395), c = (float) Math.floor(u), ag = (u - c) * 0.6f, an = 6.283f * Scene3D.hash(i, (int) c, 396), v = 0.5f + 1.1f * Scene3D.hash(i, (int) c, 397), y = (1.6f + 1.5f * Scene3D.hash(i, (int) c, 398)) * h[3] * ag - 5f * ag * ag;
                    if (y > 0f) fx.add(FireFx.SPARK, h[0] + v * ag * (float) Math.cos(an), h[1] + 0.08f + y, h[2] + (Scene3D.hash(i, 3, 399) - 0.5f) * f.wide * 0.8f + v * ag * (float) Math.sin(an), 0.05f, 0.09f, 0.5f, 0f, 0.75f);
                }
            }
            if (f.hits.isEmpty()) for (int i = 0; i < 5; i++) {                       // si perde in pulviscolo
                float u = t / 1.7f + (i + Scene3D.hash(i, q, 400)) / 5f, ag = u - (float) Math.floor(u), h1 = Scene3D.hash(i, q, 401) - 0.5f, sz = f.wide * (0.8f + 1.3f * ag);
                fx.add(FireFx.MIST, f.ex + h1 * f.wide, f.end + 1.8f - 0.9f * ag, f.ez + h1 * f.wide, sz, sz * 0.8f, h1 + 0.5f, 0.3f + 0.4f * ag, 0.6f * (1f - ag));
            }
        }
    }
}
