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
        for (int q = 0; q < w.enemies.size(); q++) {
            Enemy3 e = w.enemies.get(q);
            if (e.dead || e.flung || e.z < w.pz - 9f || e.z > w.pz + 75f) continue;
            if (e.type == Enemy3.STORM) storm(w, g, e, q);
            else if (e.type == Enemy3.STAR) meteor(w, e, q);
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
            if (bolt == null) {
                MeshBuilder b = new MeshBuilder();
                b.quad(-0.5f, 0, 0, 0.5f, 0, 0, 0.5f, 1, 0, -0.5f, 1, 0, 0, 0, -1, 0, 0, 1, 1);
                bolt = b.build(Img.HV_BOLT, true, true);
                bolt.castShadow = false;
            }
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
        fx.add(FireFx.SCORCH, x, y, z, 2.6f, 2.6f, Scene3D.hash(q, 1, 184), t * 0.1f, Math.min(1f, a * 12f));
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
            fx.add(FireFx.SCORCH, x, y, z, 3.2f, 3.2f, Scene3D.hash(q, 2, 184), t * 0.1f, 1f);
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
