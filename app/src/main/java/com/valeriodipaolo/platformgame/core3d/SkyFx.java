package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * I colpi del cielo: il fulmine che si annuncia, si abbatte e fa esplodere il terreno; la meteora che si schianta e lascia un cratere
 * che brucia. Tutto è funzione del tempo del nemico (Enemy3.hopT, Enemy3.t): niente stato da tenere, niente da ripulire.
 */
final class SkyFx {
    private final Scene3D s;
    private final FireFx fx;
    private Mesh bolt, stone;
    private final float[] m = new float[16];
    /** Quanto è acceso il cielo adesso per i fulmini vicini, 0..1. */
    float flash;

    SkyFx(Scene3D s, FireFx fx) { this.s = s; this.fx = fx; }

    /** Secondi dall'inizio della scarica (negativi durante l'avviso), o NaN se la nuvola sta vagando. */
    private static float boltAge(Enemy3 e) {
        float c = e.hopT % Enemy3.STORM_CYCLE;
        return c < Enemy3.STORM_WARN ? Float.NaN : c - Enemy3.STORM_HIT;
    }

    /** Lampo a tre battute, come nei fulmini veri. */
    private static float pulse(float a) {
        if (a < 0f || a > 0.55f) return 0f;
        if (a < 0.07f) return 1f;
        if (a < 0.11f) return 0.25f;
        if (a < 0.19f) return 0.9f;
        if (a < 0.22f) return 0.35f;
        return 0.75f * (1f - (a - 0.22f) / 0.33f);
    }

    private float floor(World3D w, float x, float z) {
        float g = w.topAt(x, z);
        return g < -500f ? Ridge.SEA + 0.5f : Math.max(g, 0f);
    }

    void lights(World3D w) {
        flash = 0f;
        for (Enemy3 e : w.enemies) {
            if (e.dead || Math.abs(e.z - w.pz) > 60f) continue;
            if (e.type == Enemy3.STORM) {
                float a = boltAge(e);
                if (Float.isNaN(a)) continue;
                float p = pulse(a), near = 1f - 0.75f * Math.min(1f, Math.abs(e.z - w.pz - 6f) / 50f);
                flash = Math.max(flash, p * near);
                s.lightAdd(w, e.x, floor(w, e.x, e.z) + 1.3f, e.z, a < 0 ? 0.7f * (1f + a / 0.7f) : 9f * p);
            } else if (e.type == Enemy3.STAR) {
                if (e.mode == 1) s.lightAdd(w, e.x, e.y + 0.9f, e.z, 7f * (float) Math.exp(-e.t * 4.5f) + 0.8f * Math.max(0f, 1f - e.t / 1.6f));
                else s.lightAdd(w, e.x, e.y, e.z, 1.7f);
            }
        }
    }

    void draw(World3D w, Gfx3D g) {
        marks(w, g);
        for (int q = 0; q < w.enemies.size(); q++) {
            Enemy3 e = w.enemies.get(q);
            if (e.dead || e.flung || e.z < w.pz - 9f || e.z > w.pz + 75f) continue;
            if (e.type == Enemy3.WHIRL && w.open) twister(w, g, e, q);
            else if (e.type == Enemy3.STORM) storm(w, g, e, q);
            else if (e.type == Enemy3.STAR) meteor(w, e, q);
        }
    }

    /** Carica anche ciò che si vede solo a tratti: il fulmine e il tornado. */
    void rehearse(World3D w, Gfx3D g) {
        if (bolt == null) buildBolt();
        if (ribbons == null) buildRibbons();
        Mat4.setIdentity(m);
        Mat4.translate(m, 0, w.groundY, w.pz + 5f);
        g.draw(bolt, m, 1, 1, 1, 0.02f, 1f);
        g.draw(ribbons, m, 1, 0.3f, 1, 1, 1);
    }

    private void buildBolt() {
        MeshBuilder b = new MeshBuilder();
        b.quad(-0.5f, 0, 0, 0.5f, 0, 0, 0.5f, 1, 0, -0.5f, 1, 0, 0, 0, -1, 0, 0, 1, 1);
        bolt = b.build(Img.HV_BOLT, true, true);
        bolt.castShadow = false;
    }

    // ------------------------------------------------------------------ tornado

    private Mesh ribbons;
    static final float TALL = 6.4f;

    /** Raggio dell'imbuto a quell'altezza. */
    private static float wide(float y) { return 0.52f + 0.17f * y + 0.036f * y * y; }

    /** Nastri di vapore a elica: lo shader delle cascate ci fa correre i fili d'aria lungo il giro. */
    private void buildRibbons() {
        MeshBuilder b = new MeshBuilder();
        int n = 40;
        for (int k = 0; k < 26; k++) {
            float y0 = TALL * (float) Math.pow(k / 26f, 1.35f) - 0.15f, a0 = k * 2.4f, turn = 5.2f + 1.3f * Scene3D.hash(k, 1, 331), rise = 0.6f + 0.4f * Scene3D.hash(k, 2, 331), hgt = 0.85f + 0.12f * y0, off = 0.90f + 0.22f * Scene3D.hash(k, 3, 331);
            for (int i = 0; i < n; i++) for (int[] v : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                float t = (i + v[0]) / (float) n, a = a0 - t * turn, y = y0 + rise * t + v[1] * hgt, r = wide(y) * off;
                b.vert(r * (float) Math.cos(a), y, r * (float) Math.sin(a), (float) Math.cos(a) * 0.9f, -0.35f, (float) Math.sin(a) * 0.9f, v[1], t * 0.80f);
            }
        }
        ribbons = b.build(-1, true, true);
        ribbons.castShadow = false; ribbons.spec = FireFx.TWIST; ribbons.shine = 1f;
    }

    private void twister(World3D w, Gfx3D g, Enemy3 e, int q) {
        if (ribbons == null) buildRibbons();
        float t = w.time, far = Math.abs(e.z - w.pz), S = e.reach > 0f ? e.reach : 1f, lod = (far < 22f ? 1f : far < 40f ? 0.6f : 0.35f) * (0.4f + 0.6f * S);
        float F = w.twist == e ? 1f : World3D.behind(e.z - w.pz);       // superato, si dissolve: tra la camera e il robot non resta niente
        if (F < 0.03f) return;
        for (int k = 1; k >= 0; k--) {                                         // due imbuti concentrici che girano a velocità diverse
            float sc = k == 0 ? 1f : 0.72f;
            Mat4.setIdentity(m);
            Mat4.translate(m, e.x, e.y - 0.1f, e.z);
            Mat4.rotateZ(m, 0.05f * (float) Math.sin(t * 1.7f + q)); Mat4.rotateX(m, 0.05f * (float) Math.cos(t * 1.3f + q));
            Mat4.rotateY(m, t * (k == 0 ? 5.2f : 8.4f));
            Mat4.scale(m, sc * S, S, sc * S);
            g.draw(ribbons, m, 1f, 0.3f + 0.4f * k, k == 0 ? 1f : 0.62f, F, 1);
        }
        int n = Math.round(74 * lod);
        for (int i = 0; i < n; i++) {                                           // il corpo: sbuffi che salgono girando
            float u = Scene3D.hash(i, q, 332) + t * (0.16f + 0.10f * Scene3D.hash(i, q, 333)), c = (float) Math.floor(u), h = (u - c) * TALL, r = wide(h) * (0.55f + 0.5f * Scene3D.hash(i, (int) c, 334));
            float a = 6.283f * Scene3D.hash(i, (int) c, 335) - t * 7.5f / (0.7f + 0.45f * r), sz = 0.75f + r * 1.05f, edge = Math.min(1f, Math.min((u - c) * 8f, (1f - u + c) * 3.5f));
            boolean dark = i % 3 != 0;
            fx.add(dark ? FireFx.SMOKE : FireFx.MIST, e.x + S * sway(h, t, q) + S * r * (float) Math.cos(a), e.y + S * h, e.z + S * r * (float) Math.sin(a), S * sz * 1.25f, S * sz, Scene3D.hash(i, q, 336), dark ? 0.55f : 0.4f, F * (dark ? 0.62f : 0.26f) * edge);
        }
        for (int i = 0; i < Math.round(22 * lod); i++) {                          // al piede: anello di polvere
            float u = Scene3D.hash(i, q, 337) + t * 0.9f, ag = u - (float) Math.floor(u), a = i * 0.571f - t * 6f, r = 0.7f + 1.5f * ag, sz = 0.7f + 1.1f * ag;
            fx.add(FireFx.MIST, e.x + S * r * (float) Math.cos(a), e.y + 0.25f + 0.45f * ag, e.z + S * r * (float) Math.sin(a), S * sz, S * sz * 0.7f, Scene3D.hash(i, q, 338), 0.3f + 0.3f * ag, F * 0.85f * (1f - ag));
        }
        for (int i = 0; i < Math.round(46 * lod); i++) {                          // foglie, zolle e schegge strappate da terra
            float h1 = Scene3D.hash(i, q, 339), h2 = Scene3D.hash(i, q, 340), u = h1 + t * (0.22f + 0.2f * h2), ag = u - (float) Math.floor(u), h = ag * TALL * 0.9f, r = wide(h) * (1.0f + 0.5f * h2), a = 6.283f * h2 - t * (6.5f / (0.8f + 0.4f * r));
            float sz = 0.13f + 0.20f * h1 * h1;
            fx.add(FireFx.ASH, e.x + S * sway(h, t, q) + S * r * (float) Math.cos(a), e.y + 0.2f + S * h, e.z + S * r * (float) Math.sin(a), sz, sz, h1, ag * 2f, 0.95f);
        }
        for (int i = 0; i < Math.round(26 * lod); i++) {                          // l'aria risucchiata: scie a spirale rasoterra, da dove comincia a tirare
            float h1 = Scene3D.hash(i, q, 341), u = h1 + t * 0.75f, c = (float) Math.floor(u), ag = u - c, r = World3D.SUCK_R * (1f - ag) + 0.6f, a = 6.283f * Scene3D.hash(i, (int) c, 342) - 2.6f * ag * ag - t * 0.4f;
            float sz = 0.16f + 0.10f * h1, y = e.y + 0.15f + 0.7f * Scene3D.hash(i, (int) c, 343);
            fx.add(i % 3 == 0 ? FireFx.ASH : FireFx.MIST, e.x + S * r * (float) Math.cos(a), y, e.z + S * r * (float) Math.sin(a), i % 3 == 0 ? sz : sz * 5f, i % 3 == 0 ? sz : sz * 1.2f, h1, 0.4f, 0.8f * Math.min(1f, ag * 4f));
        }
    }

    private static float sway(float h, float t, int q) { return 0.05f * h * (float) Math.sin(h * 0.6f - t * 2.3f + q); }

    // ------------------------------------------------------------------ segni a terra: dove cadrà, prima che cada

    private final java.util.ArrayList<Mesh> decals = new java.util.ArrayList<Mesh>();
    private int used;
    /** Bruciature lasciate dai fulmini: {x, quota, z, istante}. */
    private final java.util.ArrayList<float[]> burns = new java.util.ArrayList<float[]>();
    private float lastT;
    private static final int SEG = 36;
    private static final float[] FIRE = {1f, 0.30f, 0.04f}, BOLT = {0.42f, 0.74f, 1f};

    /** Quota del terreno per un segno: si adagia su gradoni e fianchi; NaN sul vuoto. */
    private float lay(World3D w, float x, float z) {
        if (Math.abs(x) <= w.HALF) { int h = w.cell(w.xi(x), World3D.zi(z)); return h == World3D.PIT || h > 90 ? Float.NaN : h + s.bumpAt(x, z); }
        float y = w.flank == null ? Float.NaN : w.flank.y(x, z);
        return y < -4f || !w.flank.solid(x, z) ? Float.NaN : y + s.bumpAt(x, z);
    }

    /** Corona tra r0 e r1 (r0 = 0: disco pieno) stesa sul terreno. */
    private void band(World3D w, Gfx3D g, float x, float z, float r0, float r1, float[] c, float alpha) {
        if (alpha < 0.02f || r1 <= r0 + 0.01f) return;
        if (used == decals.size()) { Mesh m = new Mesh(new float[SEG * 6 * Mesh.STRIDE], SEG * 6, -1, true, false); m.dynamic = true; m.radius = -1f; m.castShadow = false; decals.add(m); }
        Mesh d = decals.get(used++);
        float[] v = d.v;
        int o = 0;
        float[] ax = new float[4], az = new float[4], ay = new float[4];
        for (int i = 0; i < SEG; i++) {
            for (int k = 0; k < 4; k++) {
                float a = 6.28319f * (i + (k == 1 || k == 2 ? 1 : 0)) / SEG, r = k < 2 ? r0 : r1;
                ax[k] = x + r * (float) Math.cos(a); az[k] = z + r * (float) Math.sin(a); ay[k] = lay(w, ax[k], az[k]) + 0.085f;
            }
            if (ay[0] != ay[0] || ay[1] != ay[1] || ay[2] != ay[2] || ay[3] != ay[3]) continue;
            if (Math.max(Math.max(ay[0], ay[1]), Math.max(ay[2], ay[3])) - Math.min(Math.min(ay[0], ay[1]), Math.min(ay[2], ay[3])) > 0.45f) continue;      // niente teli sulle alzate dei gradoni: ogni piano ha il suo pezzo
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                v[o] = ax[k]; v[o + 1] = ay[k]; v[o + 2] = az[k]; v[o + 3] = 0; v[o + 4] = 1; v[o + 5] = 0; v[o + 6] = v[o + 7] = 0.5f; v[o + 8] = c[0]; v[o + 9] = c[1]; v[o + 10] = c[2]; v[o + 11] = 0;
                o += Mesh.STRIDE;
            }
        }
        d.live = o / Mesh.STRIDE; d.version++;
        Mat4.setIdentity(m);
        if (o > 0) g.draw(d, m, 1, 1, 1, Math.min(1f, alpha), 1f);
    }

    /** Il bersaglio: bordo sempre visibile, dentro un disco che si allarga e lo riempie quando manca poco (k da 0 a 1). */
    private void target(World3D w, Gfx3D g, float x, float z, float R, float[] c, float k) {
        float beat = k > 0.55f ? 0.75f + 0.25f * (float) Math.sin(w.time * 24f) : 1f;
        for (int i = 0; i < 3; i++) { float a = R * i / 3f, e = R * (i + 1) / 3f; band(w, g, x, z, a, e, c, 0.16f); band(w, g, x, z, a, Math.min(e, R * k), c, (0.22f + 0.38f * k) * beat); }
        band(w, g, x, z, R * 0.88f, R, c, 0.70f + 0.30f * k);
    }

    private final float[] spot = new float[3];

    private void marks(World3D w, Gfx3D g) {
        used = 0;
        if (w.time < lastT) burns.clear();
        for (int q = 0; q < w.enemies.size(); q++) {
            Enemy3 e = w.enemies.get(q);
            if (e.dead || e.flung || e.z < w.pz - 5f || e.z > w.pz + 42f) continue;
            if (e.type == Enemy3.STAR) {                                          // la meteora cade sempre lì: il cratere bruciato e il bersaglio non spariscono mai
                if (!w.starSpot(e, spot)) continue;
                float left = e.mode == 1 ? 1.6f - e.t + spot[2] : Math.max(0f, spot[2] - (e.y0 - e.y) / (e.hi != 0 ? -e.hi : 4.6f)), k = 1f - Math.min(1f, left / 1.5f);
                fx.add(FireFx.SCORCH, spot[0], spot[1] + 0.07f, e.z0, 2.7f, 2.7f, Scene3D.hash(q, 2, 184), w.time * 0.1f, 0.85f);
                target(w, g, spot[0], e.z0, 1.15f, FIRE, e.mode == 1 ? 0f : k);
            } else if (e.type == Enemy3.STORM) {                                  // il bersaglio cammina sotto la nuvola; quando si ferma si riempie, poi il fulmine
                float c = e.hopT % Enemy3.STORM_CYCLE, k = c < Enemy3.STORM_WARN ? 0f : Math.min(1f, (c - Enemy3.STORM_WARN) / (Enemy3.STORM_HIT - Enemy3.STORM_WARN));
                if (c < Enemy3.STORM_HIT) target(w, g, e.x, e.z, Enemy3.BLAST_R + 0.1f, BOLT, k);
                else if (c < Enemy3.STORM_HIT + 0.2f) {
                    boolean had = false;
                    for (float[] f : burns) if (Math.abs(f[0] - e.x) + Math.abs(f[2] - e.z) < 0.3f && w.time - f[3] < 1f) had = true;
                    float y = lay(w, e.x, e.z);
                    if (!had && y == y) burns.add(new float[] {e.x, y, e.z, w.time});
                }
            }
        }
        lastT = w.time;
        for (int i = burns.size() - 1; i >= 0; i--) {                                // la bruciatura resta, e si spegne piano
            float[] f = burns.get(i);
            float a = w.time - f[3];
            if (a > 9f) { burns.remove(i); continue; }
            fx.add(FireFx.SCORCH, f[0], f[1] + 0.06f, f[2], 2.6f, 2.6f, Scene3D.hash(i, 1, 184), w.time * 0.1f, Math.min(0.95f, (9f - a) / 4f));
        }
    }

    // ------------------------------------------------------------------ fulmine

    private void storm(World3D w, Gfx3D g, Enemy3 e, int q) {
        float a = boltAge(e), gy = floor(w, e.x, e.z), t = w.time;
        if (Float.isNaN(a)) return;
        boolean ground = gy > Ridge.SEA + 1f;
        if (a < 0f) {                                                        // avviso: l'aria si carica, scintille salgono da terra dove cadrà
            float k = 1f + a / (Enemy3.STORM_HIT - Enemy3.STORM_WARN);
            if (ground) {
                for (int i = 0; i < 12; i++) {
                    float u = t * 2.2f + Scene3D.hash(i, q, 171), ag = u - (float) Math.floor(u), an = 6.283f * Scene3D.hash(i, q + (int) Math.floor(u) * 7, 172), r = 0.95f * (1f - 0.5f * ag * k);
                    fx.add(FireFx.SPARK, e.x + r * (float) Math.cos(an), gy + 0.08f + 1.5f * ag * k, e.z + r * (float) Math.sin(an), 0.09f, 0.28f, Scene3D.hash(i, q, 173), ag, (0.5f + 0.5f * k) * (1f - ag));
                }
                fx.add(FireFx.GLOW, e.x, gy + 0.05f, e.z, 2.3f, 2.3f, 0.3f, 0f, 0.25f + 0.55f * k * (0.6f + 0.4f * (float) Math.sin(t * 40f)));
            }
            for (int i = 0; i < 5; i++) {                                       // la pancia della nuvola sfrigola
                float an = 6.283f * Scene3D.hash(i, (int) (t * 18f), 174);
                fx.add(FireFx.SPARK, e.x + 0.7f * (float) Math.cos(an), e.y - 0.1f + 0.2f * Scene3D.hash(i, (int) (t * 18f), 175), e.z - 0.3f, 0.35f * k, 0.35f * k, 0.5f, 0f, k);
            }
            return;
        }
        float p = pulse(a);
        if (p > 0.02f) {
            if (bolt == null) buildBolt();
            float top = e.y + 0.25f, h = top - gy;
            int beat = a < 0.11f ? 0 : a < 0.22f ? 1 : 2;
            for (int i = 0; i < 3; i++) {                                      // il canale e due rami, diversi a ogni battuta
                float side = i == 0 ? 0f : (i == 1 ? -1 : 1) * (0.5f + 0.9f * Scene3D.hash(beat, q + i, 176)), wd = i == 0 ? 2.1f : 1.1f, hh = i == 0 ? h : h * (0.45f + 0.35f * Scene3D.hash(beat, q + i, 177));
                Mat4.setIdentity(m);
                Mat4.translate(m, e.x + side * 0.35f, top - hh, e.z - 0.02f * i);
                if (i > 0) Mat4.rotateZ(m, side * 0.55f);
                Mat4.scale(m, wd * (Scene3D.hash(beat, q, 178 + i) < 0.5f ? -1 : 1), hh, 1f);
                g.draw(bolt, m, 1, 1, 1, Math.min(1f, p * (i == 0 ? 1.2f : 0.8f)), 1f);
                if (i == 0) g.draw(bolt, m, 1, 1, 1, Math.min(1f, p), 1f);
            }
        }
        if (!ground) return;
        float x = e.x, z = e.z, y = gy + 0.05f;
        if (a < 0.30f) {                                                     // lampo d'impatto
            float k = 1f - a / 0.30f;
            fx.add(FireFx.SPARK, x, y + 0.5f, z, 5.5f * (0.6f + a * 2f), 5.5f * (0.6f + a * 2f), 0.5f, 0f, k);
            fx.add(FireFx.SPARK, x, y + 0.3f, z, 2.4f, 2.4f, 0.5f, 0f, k);
            fx.add(FireFx.GLOW, x, y, z, 6.5f, 6.5f, 0.2f, 0f, k);
        }
        blast(x, y, z, a, q, 34, 1.15f, 1f);
        if (a < 0.6f) for (int i = 0; i < 9; i++) {                             // vampata breve
            float an = 6.283f * Scene3D.hash(i, q, 181), k = a / 0.6f, r = 0.2f + 1.1f * k * Scene3D.hash(i, q, 182), sz = 0.9f * (1f - 0.6f * k);
            fx.add(FireFx.FLAME, x + r * (float) Math.cos(an), y + 0.3f + 0.7f * k, z + r * (float) Math.sin(an), sz, sz * 1.3f, Scene3D.hash(i, q, 183), 0.1f + 0.8f * k, 0.95f);
        }
        dust(x, y, z, a, q, 1f);
    }

    /** Schegge incandescenti che schizzano a raggiera e ricadono. */
    private void blast(float x, float y, float z, float a, int q, int n, float force, float str) {
        if (a > 1.1f) return;
        for (int i = 0; i < n; i++) {
            float an = 6.283f * Scene3D.hash(i, q, 185), v = force * (2.2f + 4.8f * Scene3D.hash(i, q, 186)), up = force * (3.5f + 6.5f * Scene3D.hash(i, q, 187));
            float yy = y + 0.2f + up * a - 9.5f * a * a, life = 0.55f + 0.5f * Scene3D.hash(i, q, 188);
            if (yy < y || a > life) continue;
            float sz = 0.16f * (1f - 0.6f * a / life);
            fx.add(FireFx.SPARK, x + v * a * (float) Math.cos(an), yy, z + v * a * (float) Math.sin(an), sz, sz * 1.6f, Scene3D.hash(i, q, 189), a, str * (1f - a / life));
        }
    }

    private void dust(float x, float y, float z, float a, int q, float size) {
        if (a > 1.5f) return;
        for (int i = 0; i < 9; i++) {
            float an = i * 0.698f + 0.5f * Scene3D.hash(i, q, 190), k = 1f - (float) Math.exp(-a * 3.2f), r = size * (0.4f + 2.0f * k), sz = size * (0.7f + 1.5f * k);
            fx.add(FireFx.MIST, x + r * (float) Math.cos(an), y + 0.25f + 0.5f * a, z + r * (float) Math.sin(an), sz, sz * 0.75f, Scene3D.hash(i, q, 191), 0.25f + 0.5f * a / 1.5f, 0.8f * (1f - a / 1.5f));
        }
    }

    // ------------------------------------------------------------------ meteora

    private final float[] hit = new float[2];

    private void meteor(World3D w, Enemy3 e, int q) {
        float t = w.time;
        if (e.mode == 1) {                                                    // lo schianto
            float a = e.t, x = e.x, y = e.y + 0.04f, z = e.z;
            if (a < 0.35f) {
                float k = 1f - a / 0.35f;
                fx.add(FireFx.SPARK, x, y + 0.6f, z, 4.6f * (0.7f + a * 2f), 4.6f * (0.7f + a * 2f), 0.5f, 0f, k);
                fx.add(FireFx.GLOW, x, y, z, 7f, 7f, 0.2f, 0f, k);
            }
            if (a < 0.9f) for (int i = 0; i < 20; i++) {                          // palla di fuoco che si apre e sale
                float an = 6.283f * Scene3D.hash(i, q, 192), k = a / 0.9f, r = (0.3f + 1.5f * Scene3D.hash(i, q, 193)) * (1f - (float) Math.exp(-a * 7f)), sz = 1.5f * (1f - 0.65f * k) * (0.7f + 0.5f * Scene3D.hash(i, q, 194));
                fx.add(FireFx.FLAME, x + r * (float) Math.cos(an), y + 0.35f + (0.6f + 1.6f * Scene3D.hash(i, q, 195)) * k, z + r * (float) Math.sin(an), sz, sz * 1.2f, Scene3D.hash(i, q, 196), 0.08f + 0.85f * k, 0.95f);
            }
            for (int i = 0; i < 8; i++) {
                float k = a / 1.6f, an = 6.283f * Scene3D.hash(i, q, 197), r = 0.4f + 1.1f * k, sz = 1.1f + 1.8f * k;
                if (k < 1f) fx.add(FireFx.SMOKE, x + r * (float) Math.cos(an), y + 0.6f + 2.4f * k, z + r * (float) Math.sin(an), sz, sz, Scene3D.hash(i, q, 198), 0.15f + 0.8f * k, 0.7f * (1f - k));
            }
            blast(x, y, z, a, q, 30, 1.0f, 1f);
            dust(x, y, z, a, q, 1.2f);
            for (int i = 0; i < 4; i++) {                                       // il cratere brucia ancora un po'
                float u = t / 0.6f + i * 0.25f, ag = u - (float) Math.floor(u), an = i * 1.7f + q;
                fx.add(FireFx.FLAME, x + 0.55f * (float) Math.cos(an), y + 0.2f + 0.4f * ag, z + 0.55f * (float) Math.sin(an), 0.45f * (1f - 0.4f * ag), 0.6f * (1f - 0.4f * ag), i * 0.2f, ag, 0.8f * Math.max(0f, 1f - a / 1.6f));
            }
            return;
        }
        s.meteorTrail(w, e, q);
        if (w.starHit(e, hit)) {                                               // dove cadrà: un cerchio rovente che si stringe
            float left = hit[1], k = Math.max(0f, 1f - left / 1.3f);
            if (k > 0f) {
                float gy = floor(w, hit[0], e.z) + 0.05f;
                fx.add(FireFx.GLOW, hit[0], gy, e.z, 3.4f - 1.2f * k, 3.4f - 1.2f * k, 0.4f, 0f, 0.35f + 0.6f * k);
                for (int i = 0; i < 10; i++) {
                    float an = i * 0.6283f + t * 2.5f, r = 1.5f - 0.7f * k;
                    fx.add(FireFx.SPARK, hit[0] + r * (float) Math.cos(an), gy + 0.05f, e.z + r * (float) Math.sin(an), 0.13f, 0.13f, 0.5f, 0f, 0.4f + 0.6f * k);
                }
            }
        }
    }
}
