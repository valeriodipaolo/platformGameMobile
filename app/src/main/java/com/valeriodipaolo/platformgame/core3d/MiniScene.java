package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/** Quello che le scene dei minigiochi 3D hanno in comune: camera, fondale, robot, ombre, lampi e schegge. */
abstract class MiniScene {
    final float[] view = new float[16], proj = new float[16], m = new float[16], m2 = new float[16], ident = Mat4.identity();
    final HeroModel hero = new HeroModel();
    final FireFx fx = new FireFx();
    private Mesh sky, shade, plank, ball, gem;
    Mesh crate, coin;
    /** Occhio e punto guardato, smorzati. */
    final float[] eye = new float[3], look = new float[3];
    private boolean placed;
    private float last = -1f;
    static final float[] DARK = new float[16];

    /** Secondi dall'ultimo fotogramma (al primo: 1). */
    float dt(float time) { float d = last < 0f || time < last ? 1f : Math.min(0.1f, time - last); last = time; return d; }

    void camera(float ex, float ey, float ez, float tx, float ty, float tz, float k, float fov, float aspect, float far) {
        float[] a = {ex, ey, ez}, b = {tx, ty, tz};
        for (int i = 0; i < 3; i++) { eye[i] = placed ? eye[i] + (a[i] - eye[i]) * k : a[i]; look[i] = placed ? look[i] + (b[i] - look[i]) * k : b[i]; }
        placed = true;
        Mat4.lookAt(view, eye[0], eye[1], eye[2], look[0], look[1], look[2]);
        Mat4.perspective(proj, fov, aspect, 0.3f, far);
    }

    void backdrop(Gfx3D g, int tex, float low) {
        if (sky == null) {
            MeshBuilder b = new MeshBuilder();
            b.quad(-1, low, 0.999f, 1, low, 0.999f, 1, 1, 0.999f, -1, 1, 0.999f, 0, 0, -1, 0, 0, 1, 1);
            sky = b.build(tex, false, false);
        }
        g.backdrop(sky);
    }

    /** Ombra morbida a terra: larga w, lunga l, girata di yaw. */
    void shadow(Gfx3D g, float x, float y, float z, float w, float l, float pitch, float a) {
        if (shade == null) { MeshBuilder b = new MeshBuilder().color(255, 255, 255); b.quad(-0.5f, 0, -0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0, 1, 0, 0, 0, 1, 1); shade = b.build(Img.SHADOW, true, true); shade.castShadow = false; }
        Mat4.setIdentity(m2); Mat4.translate(m2, x, y, z); Mat4.rotateX(m2, pitch); Mat4.scale(m2, w, 1f, l);
        g.draw(shade, m2, 1, 1, 1, a, 1);
    }

    static Mesh crateMesh() {
        MeshBuilder b = new MeshBuilder().color(255, 255, 255);
        b.box(0, 0.5f, 0, 1f, 1f, 1f);
        return b.build(Img.R3J_CRATE, false, true);
    }

    Mesh coinMesh() { if (coin == null) coin = CoinModel.build(); return coin; }

    void coin(Gfx3D g, float x, float y, float z, float time, float size) {
        Mat4.setIdentity(m); Mat4.translate(m, x, y, z); Mat4.rotateY(m, time * 3.2f); Mat4.rotateX(m, (float) Math.PI / 2); Mat4.scale(m, size, size, size);
        g.draw(coinMesh(), m, 1, 1, 1, 1, 0.35f);
    }

    /** Lampi e schegge di Mini3.bursts. */
    void bursts(Gfx3D g, Mini3 q) {
        if (plank == null) {
            MeshBuilder b = new MeshBuilder().color(176, 122, 66); b.box(0, 0, 0, 0.75f, 0.05f, 0.17f); plank = b.build(-1, false, true);
            b = new MeshBuilder().color(255, 255, 255); b.ellipsoid(0, 0, 0, 0.5f, 0.5f, 0.5f, 8, 6); ball = b.build(-1, false, true);
        }
        for (float[] h : q.bursts) {
            float t = h[3]; int kind = (int) h[4], sd = (int) h[5];
            if (kind == 6) {                                                 // la gemma salta fuori, va avanti col robot e svanisce
                if (t > 0.75f) continue;
                if (gem == null) { MeshBuilder b = new MeshBuilder().color(46, 214, 204); b.bipyramid(0, 0, 0, 0.36f, 0.64f, 6); gem = b.build(-1, false, true); gem.spec = 0.9f; gem.shine = 60f; }
                float sc = t < 0.5f ? 1f : 1f - (t - 0.5f) / 0.25f;
                Mat4.setIdentity(m); Mat4.translate(m, h[0], h[1] + 4.2f * t - 3.4f * t * t, h[2] + (q instanceof MiniRace ? 15f * t : 0f)); Mat4.rotateY(m, 9f * t); Mat4.scale(m, sc, sc, sc);
                g.draw(gem, m, 1, 1, 1, 1, 0.35f);
                continue;
            }
            if (kind == 2 || kind == 3 || kind == 4) {
                int n = kind == 2 ? 9 : 14; float life = kind == 2 ? 0.9f : 0.7f;
                if (t > life) continue;
                for (int i = 0; i < n; i++) {
                    float a = 6.283f * Mini3.hash(sd + i * 3), sp = 2f + 4.5f * Mini3.hash(sd + i * 3 + 1), up = 3f + 5f * Mini3.hash(sd + i * 3 + 2), sc = kind == 2 ? 1f : (0.10f + 0.30f * Mini3.hash(sd + i)) * (1f - t / life);
                    Mat4.setIdentity(m);
                    Mat4.translate(m, h[0] + (float) Math.cos(a) * sp * t, h[1] + up * t - 9f * t * t, h[2] + (float) Math.sin(a) * sp * t + (q instanceof MiniRace ? 7f * t : 0f));
                    if (kind == 2) { Mat4.rotateY(m, a + 6f * t); Mat4.rotateX(m, 9f * t + a); }
                    Mat4.scale(m, sc, sc, sc);
                    if (kind == 2) g.draw(plank, m, 1, 1, 1, 1, 0); else if (kind == 3) g.draw(ball, m, 0.95f, 0.98f, 1f, 1, 0.3f); else g.draw(ball, m, 0.45f, 0.75f, 1f, 1, 0.35f);
                }
            }
            if (kind != 3 && kind != 4 && t < 0.45f) for (int i = 0; i < 12; i++) {
                float a = 6.283f * Mini3.hash(sd + i * 5), sp = 1.5f + 4f * Mini3.hash(sd + i * 5 + 1), up = 1f + 4f * Mini3.hash(sd + i * 5 + 2);
                fx.add(FireFx.SPARK, h[0] + (float) Math.cos(a) * sp * t, h[1] + up * t - 5f * t * t, h[2] + (float) Math.sin(a) * sp * t + 5f * t, 0.24f, 0.24f, 0.5f, 0f, 1f - t / 0.45f);
            }
        }
    }

    void particles(Gfx3D g) { if (fx.any()) { fx.build(view); g.draw(fx.mesh, ident, 1, 1, 1, 1, 1); } }
}
