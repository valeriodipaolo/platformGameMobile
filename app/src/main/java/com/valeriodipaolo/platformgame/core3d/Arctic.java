package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Critters.*;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * Gli animali dell'inverno, modellati in creta (Clay) come quelli del bosco: pinguino imperatore, lepre di montagna, riccio brinato, gazza ladra, e il pupazzo
 * di neve pressata a mano. Sono grandi e con tinte che staccano dalla neve: si devono riconoscere da lontano. Guardano verso +z, piedi a y = 0.
 */
final class Arctic {
    private static final float PI = (float) Math.PI;
    private final float[] a = new float[16], c = new float[16], d = new float[16];
    /** Il pelo si disegna solo su chi è vicino. */
    boolean near = true;

    // ================================================================== pinguino imperatore
    private Clay.Fur peBody, peFoot;
    private Mesh peFace, peWing;

    private void buildPenguin() {
        final float[] slate = rgb(64, 66, 74), slateL = rgb(112, 116, 126), ink = rgb(14, 15, 20), white = rgb(248, 247, 240), cream = rgb(255, 232, 158), gold = rgb(255, 168, 24);
        peBody = new Clay(true).soft(0.09f)
                .add(0, 0.17f, -0.015f, 0.135f, 0, 0.36f, 0.015f, 0.186f).add(0, 0.36f, 0.015f, 0.186f, 0, 0.6f, 0.012f, 0.158f).add(0, 0.6f, 0.012f, 0.155f, 0, 0.76f, 0.0f, 0.098f)
                .add(0.055f, 0.13f, 0.0f, 0.085f, 0.055f, 0.1f, 0.0f, 0.07f)
                .soft(0.05f).add(0, 0.76f, 0, 0.092f, 0, 0.87f, 0.012f, 0.084f).add(0, 0.875f, 0.012f, 0.083f, 0, 0.865f, 0.055f, 0.06f)
                .soft(0.04f).add(0, 0.14f, -0.13f, 0.06f, 0, 0.055f, -0.235f, 0.022f)
                .fur(0.0175f, 16f, new Clay.Coat() {
                    @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) {
                        float ax = Math.abs(x), n = ns(x * 30f, y * 60f, z * 30f, 4);
                        set(o, slate); mix(o, slateL, 0.75f * n);
                        // il petto bianco, con la riga nera che lo stacca dal dorso
                        float front = sm((nz + 0.22f) * 4.5f) * (y > 0.12f ? 1f : sm((y - 0.05f) * 14f)), edge = 4f * front * (1f - front);
                        mix(o, white, front); mix(o, cream, front * sm((y - 0.52f) * 5f)); mix(o, ink, 0.95f * sm(edge * 1.5f - 0.35f));
                        float head = sm((y - 0.735f - 0.02f * nz) * 40f); mix(o, ink, head);
                        // la macchia d'oro dietro la guancia, che scende e sfuma nel petto
                        float py = (y - 0.80f) / 0.075f, pz = (z + 0.012f + 0.35f * (0.80f - y)) / 0.034f, q = (float) Math.sqrt(py * py + pz * pz);
                        if (ax > 0.03f) mix(o, gold, sm((1.15f - q) * 3f));
                        mix(o, gold, 0.75f * front * sm((y - 0.66f) * 16f) * (1f - head) * (1f - 0.4f * sm((0.05f - ax) * 30f)));
                    }
                    @Override float len(float x, float y, float z) { return y > 0.78f ? 0.004f : z > 0.06f ? 0.002f : 0.006f; }
                    @Override void comb(float x, float y, float z, float[] o) { o[0] = 0f; o[1] = -1f; o[2] = -0.12f; }
                }, 2);
        MeshBuilder b = new MeshBuilder();
        eye(b, 0.061f, 0.892f, 0.061f, 0.0145f, rgb(120, 78, 44));
        // becco lungo, un po' curvo in giù, con la fascia arancio sulla mandibola
        FoeModels.tube(b, new float[][] {{0, 0.876f, 0.095f}, {0, 0.876f, 0.14f}, {0, 0.868f, 0.19f}, {0, 0.85f, 0.232f}}, new float[] {0.026f, 0.019f, 0.013f, 0.004f}, 12, FoeModels.along(rgb(34, 32, 36), rgb(20, 18, 20)));
        for (int s = -1; s <= 1; s += 2) FoeModels.tube(b, new float[][] {{s * 0.013f, 0.862f, 0.105f}, {s * 0.0125f, 0.858f, 0.145f}, {s * 0.008f, 0.853f, 0.19f}, {s * 0.002f, 0.846f, 0.218f}}, new float[] {0.012f, 0.0115f, 0.008f, 0.003f}, 8, FoeModels.along(rgb(255, 128, 44), rgb(236, 96, 60)));
        peFace = fin(b, 0.9f, 60f);
        // l'ala: una pagaia piatta, scura fuori e chiara dentro
        b = new MeshBuilder();
        FoeModels.loft(b, new float[][] {{0, 0.02f, 0}, {0.03f, -0.06f, 0}, {0.052f, -0.17f, -0.005f}, {0.06f, -0.29f, -0.015f}, {0.056f, -0.37f, -0.03f}, {0.05f, -0.405f, -0.04f}}, new float[] {0.03f, 0.022f, 0.017f, 0.013f, 0.009f, 0.002f},
                new float[] {0.05f, 0.064f, 0.068f, 0.055f, 0.034f, 0.006f}, 0, 0, 1, 18, 1f, new FoeModels.Paint() {
            @Override void col(float t, float an, float x, float y, float z, float[] o) {
                float in = sm((0.045f * sm(t * 2f) - x) * 90f); set(o, slate); mix(o, slateL, 0.6f * ns(x * 40f, y * 50f, z * 60f, 6)); mix(o, white, 0.9f * in * (1f - sm((Math.abs(z + 0.01f) - 0.04f) * 60f))); mix(o, ink, sm((z - 0.035f) * 60f));
            }
        }, 0, 0);
        peWing = fin(b, 0.10f, 14f);
        Clay f = new Clay(false).soft(0.02f).add(0, 0.05f, -0.02f, 0.036f, 0, 0.024f, 0.02f, 0.032f);
        for (int k = -1; k <= 1; k++) f.add(k * 0.012f, 0.022f, 0.02f, 0.022f, k * 0.042f, 0.013f, 0.105f, 0.0135f);
        peFoot = f.fur(0.0115f, 20f, new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) { set(o, rgb(58, 50, 52)); mix(o, rgb(112, 96, 92), 0.6f * ns(x * 60f, y * 60f, z * 60f, 2)); mix(o, ink, sm((z - 0.1f) * 60f)); }
        }, 0);
    }

    void penguin(Gfx3D g, float[] m, Enemy3 e, boolean season) {
        if (peBody == null) buildPenguin();
        int mode = season ? 0 : e.mode; float an = e.anim, w = (float) Math.sin(an * (e.alongZ ? 9f : 13f)), slide = mode == 1 ? sm(e.t / 0.18f) : mode == 2 ? 1f - sm(e.t / 0.6f) : 0f;
        System.arraycopy(m, 0, a, 0, 16); Mat4.scale(a, 1.85f, 1.56f, 1.85f);
        if (slide > 0f) { Mat4.translate(a, 0, 0.19f * slide, -0.42f * slide); Mat4.rotateX(a, 1.44f * slide); }
        Mat4.rotateZ(a, 0.13f * w * (1f - slide));
        peBody.draw(g, a, near); g.draw(peFace, a, 1, 1, 1, 1, 0.04f);
        for (int s = -1; s <= 1; s += 2) {
            System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, s * 0.148f, 0.665f, 0.0f); if (s < 0) Mat4.scale(d, -1, 1, 1);
            Mat4.rotateZ(d, 0.12f + 0.2f * Math.abs(w) * (1f - slide) + 0.75f * slide); g.draw(peWing, d, 1, 1, 1, 1, 0);
            System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, s * 0.075f, Math.max(0f, -s * w) * 0.045f * (1f - slide), 0.035f); Mat4.rotateX(d, 1.2f * slide); peFoot.draw(g, d, near);
        }
    }

    // ================================================================== lepre di montagna: a metà della muta, dorso bruno e zampe bianche
    private Clay.Fur haBody, haHead, haHind, haFore, haTail;
    private Mesh haFace;

    private void buildHare() {
        final float[] brown = rgb(146, 104, 66), sand = rgb(198, 158, 108), dark = rgb(70, 48, 34), snow = rgb(246, 244, 238), pink = rgb(222, 160, 146);
        haBody = new Clay(true).soft(0.09f)
                .add(0, 0.33f, -0.2f, 0.155f, 0, 0.34f, 0.02f, 0.135f).add(0, 0.33f, 0.06f, 0.128f, 0, 0.37f, 0.19f, 0.098f).add(0, 0.38f, 0.19f, 0.082f, 0, 0.46f, 0.25f, 0.066f)
                .add(0.085f, 0.28f, -0.22f, 0.108f, 0.1f, 0.21f, -0.13f, 0.075f).add(0.06f, 0.31f, 0.14f, 0.07f, 0.06f, 0.25f, 0.15f, 0.055f)
                .fur(0.024f, 13f, new Clay.Coat() {
                    @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) {
                        float n = ns(x * 16f, y * 16f, z * 16f, 3), f = ns(x * 60f, y * 60f, z * 60f, 8);
                        set(o, brown); mix(o, sand, 0.75f * n); mix(o, dark, 0.45f * f * sm((ny + 0.2f) * 2f));
                        mix(o, snow, sm((-ny - 0.05f + 0.35f * (n - 0.5f)) * 3.2f));
                    }
                    @Override float len(float x, float y, float z) { return 0.026f + 0.010f * sm((0.3f - y) * 8f); }
                }, 5);
        haHead = new Clay(true).soft(0.045f)
                .add(0, 0.03f, 0.03f, 0.082f, 0, 0.012f, 0.1f, 0.062f).add(0, 0.0f, 0.13f, 0.046f, 0, -0.012f, 0.165f, 0.034f).add(0.03f, -0.018f, 0.12f, 0.036f, 0.022f, -0.02f, 0.15f, 0.03f).add(0, 0, 0, 0.066f, 0, -0.05f, -0.04f, 0.06f)
                .soft(0.018f).add(0.036f, 0.1f, 0.0f, 0.022f, 0.058f, 0.2f, -0.03f, 0.033f).add(0.058f, 0.2f, -0.03f, 0.033f, 0.082f, 0.34f, -0.075f, 0.012f).soft(0.012f).dig(0.052f, 0.17f, 0.018f, 0.016f, 0.082f, 0.31f, -0.032f, 0.009f)
                .fur(0.0155f, 17f, new Clay.Coat() {
                    @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) {
                        float ax = Math.abs(x), n = ns(x * 26f, y * 26f, z * 26f, 5);
                        set(o, brown); mix(o, sand, 0.7f * n); mix(o, snow, sm((-0.012f - y) * 40f)); mix(o, snow, 0.7f * sm((z - 0.12f) * 22f) * sm((0.03f - y) * 30f));
                        float ex = (float) Math.hypot(y - 0.045f, z - 0.075f); if (ax > 0.045f) mix(o, snow, 0.75f * sm((0.04f - ex) * 90f));
                        if (y > 0.115f) { set(o, brown); mix(o, sand, 0.5f * n); if (nz > 0.25f) mix(o, pink, 0.8f * sm((nz - 0.25f) * 3f)); mix(o, rgb(16, 13, 13), sm((y - 0.265f) * 30f)); }      // la punta delle orecchie è nera
                    }
                    @Override float len(float x, float y, float z) { if (z > 0.17f) return 0.002f; if (y > 0.115f) return 0.006f; float ex = (float) Math.hypot(y - 0.045f, z - 0.075f); return ex < 0.026f && Math.abs(x) > 0.05f ? 0.001f : 0.007f + 0.012f * sm((0.1f - z) * 12f); }
                    @Override void comb(float x, float y, float z, float[] o) { o[0] = 0f; o[1] = y > 0.1f ? 1f : -0.2f; o[2] = y > 0.1f ? -0.3f : -1f; }
                }, 5);
        MeshBuilder b = new MeshBuilder();
        eye(b, 0.069f, 0.045f, 0.08f, 0.0195f, rgb(206, 128, 40));
        b.colorf(0.42f, 0.24f, 0.22f); b.ellipsoid(0, -0.003f, 0.198f, 0.015f, 0.010f, 0.009f, 10, 7);
        for (int s = -1; s <= 1; s += 2) for (int k = -1; k <= 1; k++) FoeModels.tube(b, s * 0.025f, -0.016f, 0.178f, s * 0.13f, -0.012f + k * 0.03f, 0.15f, 0.0018f, 0.0007f, 3, FoeModels.along(rgb(60, 50, 44), rgb(230, 226, 218)));
        haFace = fin(b, 0.9f, 70f);
        Clay.Coat leg = new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) { set(o, brown); mix(o, sand, 0.6f * ns(x * 24f, y * 24f, z * 24f, 7)); mix(o, snow, sm((-0.05f - y) * 14f)); }
            @Override float len(float x, float y, float z) { return 0.013f; }
            @Override void comb(float x, float y, float z, float[] o) { o[0] = 0; o[1] = -1; o[2] = -0.2f; }
        };
        haHind = new Clay(false).soft(0.03f).add(0, 0.0f, 0, 0.075f, 0.01f, -0.1f, 0.075f, 0.05f).add(0.01f, -0.1f, 0.075f, 0.042f, 0.012f, -0.195f, -0.06f, 0.026f).add(0.012f, -0.2f, -0.06f, 0.026f, 0.014f, -0.215f, 0.13f, 0.03f).fur(0.0155f, 17f, leg, 3);
        haFore = new Clay(false).soft(0.03f).add(0, 0.01f, 0, 0.05f, 0, -0.1f, -0.015f, 0.032f).add(0, -0.1f, -0.015f, 0.029f, 0, -0.225f, 0.005f, 0.021f).add(0, -0.23f, 0.005f, 0.022f, 0, -0.236f, 0.05f, 0.02f).fur(0.0145f, 17f, leg, 3);
        haTail = new Clay(false).soft(0.03f).add(0, 0, 0, 0.045f, 0, 0.03f, -0.05f, 0.04f).fur(0.0155f, 14f, new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] o) { set(o, snow); mix(o, dark, 0.7f * sm((ny - 0.4f) * 3f)); }
            @Override float len(float x, float y, float z) { return 0.035f; }
            @Override void comb(float x, float y, float z, float[] o) { o[0] = 0; o[1] = 0.5f; o[2] = -1f; }
        }, 4);
    }

    void hare(Gfx3D g, float[] m, Enemy3 e) {
        if (haBody == null) buildHare();
        float h = Math.max(0f, e.y - e.baseY), air = sm(h / 0.35f), an = e.anim, tw = (float) Math.sin(an * 2.1f), sniff = 0.05f * (float) Math.sin(an * 9f) * (1f - air);
        System.arraycopy(m, 0, a, 0, 16); Mat4.scale(a, 1.55f, 1.5f, 1.5f);
        System.arraycopy(a, 0, c, 0, 16); Mat4.translate(c, 0, 0.3f, -0.18f); Mat4.rotateX(c, -0.18f * (1f - air) - 0.12f * air); Mat4.translate(c, 0, -0.3f, 0.18f);
        haBody.draw(g, c, near);
        System.arraycopy(c, 0, d, 0, 16); Mat4.translate(d, 0, 0.50f, 0.27f); Mat4.rotateX(d, 0.2f + sniff - 0.1f * air); Mat4.rotateY(d, 0.35f * tw * (1f - air)); Mat4.scale(d, 1.12f, 1.12f, 1.12f);
        haHead.draw(g, d, near); g.draw(haFace, d, 1, 1, 1, 1, 0.04f);
        System.arraycopy(c, 0, d, 0, 16); Mat4.translate(d, 0, 0.36f, -0.345f); haTail.draw(g, d, near);
        for (int s = -1; s <= 1; s += 2) {
            System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, s * 0.105f, 0.255f, -0.2f); if (s < 0) Mat4.scale(d, -1, 1, 1); Mat4.rotateX(d, 1.05f * air); haHind.draw(g, d, near);
            System.arraycopy(c, 0, d, 0, 16); Mat4.translate(d, s * 0.066f, 0.265f, 0.15f); if (s < 0) Mat4.scale(d, -1, 1, 1); Mat4.rotateX(d, 0.18f - 1.0f * air); haFore.draw(g, d, near);
        }
    }

    // ================================================================== riccio brinato
    private Clay.Fur hgBody, hgLeg;
    private Mesh hgFace, hgQuills;

    private void buildHog() {
        final float[] fur = rgb(150, 116, 84), furL = rgb(206, 178, 138), dark = rgb(66, 46, 34), belly = rgb(222, 204, 176), ice = rgb(214, 238, 255);
        final Clay dome = new Clay(true).soft(0.12f).add(0, 0.3f, -0.17f, 0.235f, 0, 0.3f, 0.06f, 0.225f);
        Clay o = new Clay(true).soft(0.1f).add(0, 0.27f, -0.16f, 0.2f, 0, 0.27f, 0.1f, 0.19f).add(0, 0.25f, 0.2f, 0.135f, 0, 0.215f, 0.3f, 0.085f).add(0.05f, 0.22f, 0.2f, 0.09f, 0.03f, 0.2f, 0.28f, 0.06f)
                .soft(0.04f).add(0, 0.21f, 0.32f, 0.058f, 0, 0.215f, 0.425f, 0.027f).soft(0.02f).add(0.105f, 0.345f, 0.185f, 0.034f, 0.125f, 0.375f, 0.175f, 0.03f);
        hgBody = o.fur(0.0195f, 15f, new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] q) {
                float n = ns(x * 26f, y * 26f, z * 26f, 3); set(q, fur); mix(q, furL, 0.8f * n); mix(q, belly, sm((-ny - 0.05f) * 2.5f));
                mix(q, dark, 0.8f * sm((z - 0.30f) * 14f) * sm((ny + 0.35f) * 2f));                                         // la mascherina scura sul muso
                float ex = (float) Math.hypot(y - 0.285f, z - 0.275f); if (Math.abs(x) > 0.05f) mix(q, dark, 0.7f * sm((0.05f - ex) * 60f));
            }
            @Override float len(float x, float y, float z) { return z > 0.40f ? 0.003f : 0.012f + 0.016f * sm((0.28f - z) * 8f); }
        }, 5);
        MeshBuilder b = new MeshBuilder();
        eye(b, 0.078f, 0.285f, 0.288f, 0.024f, null);
        b.colorf(0.05f, 0.04f, 0.04f); b.ellipsoid(0, 0.222f, 0.452f, 0.024f, 0.020f, 0.018f, 14, 10); b.colorf(0.8f, 0.85f, 0.9f); b.ellipsoid(0.008f, 0.234f, 0.464f, 0.005f, 0.004f, 0.003f, 6, 4);
        for (int s = -1; s <= 1; s += 2) for (int k = -1; k <= 1; k++) FoeModels.tube(b, s * 0.022f, 0.205f, 0.41f, s * 0.1f, 0.2f + 0.028f * k, 0.375f, 0.0016f, 0.0007f, 3, FoeModels.along(rgb(50, 40, 34), rgb(190, 180, 166)));
        hgFace = fin(b, 1f, 70f);
        // gli aculei: a file dal collo alla coda, bruni con l'anello chiaro e la punta gelata; quelli in alto hanno la brina attaccata
        b = new MeshBuilder(); java.util.Random r = new java.util.Random(31);
        final float[] root = rgb(52, 36, 28), ring = rgb(236, 218, 184), mid = rgb(92, 62, 42);
        for (int row = 0; row < 24; row++) for (int i = 0; i < 34; i++) {
            float u = row / 23f, el = -0.22f + (PI + 0.44f) * ((i + 0.5f * (row & 1)) / 33f), cz = 0.2f - 0.56f * u, x = (float) Math.cos(el), y = (float) Math.sin(el);
            float back = sm((-0.2f - cz) / 0.22f);
            float ex = x * (1f - 0.86f * back * back), ey = 0.3f + 0f * y; float lo = 0f, hi = 0.36f;
            if (dome.dist(0, ey, cz) > 0f) { continue; }
            for (int k = 0; k < 12; k++) { float q = (lo + hi) / 2; if (dome.dist(x * q, ey + y * q, cz) < 0) lo = q; else hi = q; }
            float px = x * lo, py = ey + y * lo, h = 0.004f; if (py < 0.17f) continue;
            float gx = dome.dist(px + h, py, cz) - dome.dist(px - h, py, cz), gy = dome.dist(px, py + h, cz) - dome.dist(px, py - h, cz), gz = dome.dist(px, py, cz + h) - dome.dist(px, py, cz - h), gl = (float) Math.sqrt(gx * gx + gy * gy + gz * gz) + 1e-9f;
            float dx = gx / gl + 0.35f * (r.nextFloat() - 0.5f), dy = gy / gl + 0.12f + 0.3f * (r.nextFloat() - 0.5f), dz = gz / gl - 0.75f + 0.35f * (r.nextFloat() - 0.5f), dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), L = 0.15f + 0.05f * r.nextFloat();
            quill(b, px, py, cz, dx / dl, dy / dl, dz / dl, L, 0.0088f, root, mid, ring, dy / dl > 0.25f && r.nextFloat() < 0.6f ? ice : r.nextFloat() < 0.35f ? ice : ring);
        }
        // il fondo della cupola (dietro) e la frangia sulla fronte
        for (int k = 0; k < 150; k++) {
            double t = 2 * Math.PI * r.nextFloat(); float q = (float) Math.sqrt(r.nextFloat()) * 0.95f, x = (float) Math.cos(t) * q, y = (float) Math.sin(t) * q; if (y < -0.45f) continue; float z = -(float) Math.sqrt(Math.max(0f, 1f - q * q));
            float dx = x + 0.3f * (r.nextFloat() - 0.5f), dy = y + 0.1f, dz = z - 0.3f, dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            quill(b, x * 0.225f, 0.3f + y * 0.225f, -0.17f + z * 0.225f, dx / dl, dy / dl, dz / dl, 0.16f + 0.04f * r.nextFloat(), 0.0088f, root, mid, ring, r.nextFloat() < 0.5f ? ice : ring);
        }
        for (int k = 0; k < 40; k++) {
            float t = -0.35f + (PI + 0.7f) * k / 39f, x = (float) Math.cos(t), y = (float) Math.sin(t); if (y < -0.1f) continue; float dx = x * 0.8f, dy = y * 0.9f + 0.15f, dz = 0.35f - 0.5f * r.nextFloat(), dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            quill(b, x * 0.17f, 0.29f + y * 0.165f, 0.215f, dx / dl, dy / dl, dz / dl, 0.1f + 0.03f * r.nextFloat(), 0.008f, root, mid, ring, ring);
        }
        hgQuills = fin(b, 0.35f, 30f);
        Clay l = new Clay(false).soft(0.02f).add(0, 0.02f, 0, 0.05f, 0, -0.06f, 0.0f, 0.036f).add(0, -0.06f, 0, 0.034f, 0, -0.095f, 0.03f, 0.028f).soft(0.008f);
        for (int k = -1; k <= 1; k++) l.add(0, -0.1f, 0.03f, 0.018f, k * 0.024f, -0.108f, 0.07f, 0.0095f);
        hgLeg = l.fur(0.0125f, 18f, new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] q) { set(q, fur); mix(q, dark, sm((-0.05f - y) * 25f)); }
            @Override float len(float x, float y, float z) { return 0.010f * sm((y + 0.08f) * 20f); }
            @Override void comb(float x, float y, float z, float[] q) { q[0] = 0; q[1] = -1; q[2] = 0; }
        }, 2);
    }
    /** Un aculeo: radice scura, anello bruno, anello chiaro, punta del colore dato. */
    private static void quill(MeshBuilder b, float x, float y, float z, float dx, float dy, float dz, float len, float r, float[] root, float[] mid, float[] ring, float[] tip) {
        float ux = Math.abs(dy) < 0.8f ? 0 : 1, uy = Math.abs(dy) < 0.8f ? 1 : 0, sx = dy * 0 - dz * uy, sy = dz * ux - dx * 0, sz = dx * uy - dy * ux, sl = (float) Math.sqrt(sx * sx + sy * sy + sz * sz); sx /= sl; sy /= sl; sz /= sl;
        float vx = dy * sz - dz * sy, vy = dz * sx - dx * sz, vz = dx * sy - dy * sx; float[] ts = {-0.05f, 0.45f, 0.72f, 1f}, rr = {0.7f, 1f, 0.72f, 0.04f}; float[][] cs = {root, mid, ring, tip};
        for (int i = 0; i < 3; i++) for (int k = 0; k < 4; k++) {
            float[][] p = new float[4][], n = new float[4][];
            for (int q = 0; q < 4; q++) { int ii = i + (q >> 1), kk = k + (q & 1); double an = kk * Math.PI / 2; float ca = (float) Math.cos(an), sa = (float) Math.sin(an), nx = sx * ca + vx * sa, ny = sy * ca + vy * sa, nz = sz * ca + vz * sa, R = r * rr[ii]; n[q] = new float[] {nx, ny, nz}; p[q] = new float[] {x + dx * len * ts[ii] + nx * R, y + dy * len * ts[ii] + ny * R, z + dz * len * ts[ii] + nz * R}; }
            for (int q : new int[] {0, 1, 3, 0, 3, 2}) { float[] o = cs[i + (q >> 1)]; b.colorf(o[0], o[1], o[2]); b.vert(p[q][0], p[q][1], p[q][2], n[q][0], n[q][1], n[q][2], 0, 0); }
        }
    }

    void hog(Gfx3D g, float[] m, Enemy3 e) {
        if (hgBody == null) buildHog();
        float walk = e.anim * 11f;
        System.arraycopy(m, 0, a, 0, 16); Mat4.scale(a, 1.75f, 1.65f, 1.65f); Mat4.translate(a, 0, 0.012f * (float) Math.abs(Math.sin(walk)), 0); Mat4.rotateZ(a, 0.04f * (float) Math.sin(walk));
        hgBody.draw(g, a, near); g.draw(hgFace, a, 1, 1, 1, 1, 0.03f);
        System.arraycopy(a, 0, d, 0, 16); float puff = 1f + 0.02f * (float) Math.sin(e.anim * 4f); Mat4.translate(d, 0, 0.3f, -0.05f); Mat4.scale(d, puff, puff, puff); Mat4.translate(d, 0, -0.3f, 0.05f); g.draw(hgQuills, d, 1, 1, 1, 1, 0.05f);
        for (int i = 0; i < 4; i++) { int s = i % 2 == 0 ? -1 : 1; System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, s * 0.115f, 0.118f, i >= 2 ? 0.17f : -0.17f); Mat4.rotateX(d, 0.55f * (float) Math.sin(walk + (i == 0 || i == 3 ? 0 : PI))); hgLeg.draw(g, d, near); }
    }

    // ================================================================== gazza ladra
    private Mesh maBody, maFace, maArm, maHand, maTail;

    private void buildMagpie() {
        final float[] jet = rgb(18, 19, 26), sheen = rgb(30, 40, 62), green = rgb(20, 46, 46), snow = rgb(250, 250, 248), grey = rgb(196, 204, 216);
        Clay o = new Clay(true).soft(0.06f).add(0, 0.2f, -0.16f, 0.05f, 0, 0.21f, -0.03f, 0.1f).add(0, 0.21f, -0.03f, 0.1f, 0, 0.245f, 0.09f, 0.092f).add(0, 0.27f, 0.13f, 0.072f, 0, 0.292f, 0.175f, 0.066f);
        final Clay body = o; final MeshBuilder b0 = new MeshBuilder();
        o.skin(b0, 0.0125f, 0f, new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] q) { pie(q, x, y, z, ny); }
            private void pie(float[] q, float x, float y, float z, float ny) { set(q, jet); if (z < 0.085f && y < 0.215f && z > -0.15f) set(q, snow); }
        });
        java.util.Random r = new java.util.Random(5); float[] col = new float[3];
        for (int row = 0; row < 34; row++) {
            float u = row / 33f, cz = -0.19f + 0.40f * u, cy = 0.2f + 0.09f * sm(u * 1.05f), L = 0.066f - 0.036f * u; int n = 24;
            if (body.dist(0, cy, cz) > 0f) continue;
            for (int i = 0; i < n; i++) {
                double an = (i + 0.5 * (row % 2) + 0.35 * (r.nextFloat() - 0.5)) * 2 * Math.PI / n; float ca = (float) Math.cos(an), sa = (float) Math.sin(an), lo = 0f, hi = 0.2f;
                for (int k = 0; k < 12; k++) { float q = (lo + hi) / 2; if (body.dist(ca * q, cy + sa * q, cz) < 0) lo = q; else hi = q; }
                float x = ca * lo, y = cy + sa * lo, h = 0.004f, gx = body.dist(x + h, y, cz) - body.dist(x - h, y, cz), gy = body.dist(x, y + h, cz) - body.dist(x, y - h, cz), gz = body.dist(x, y, cz + h) - body.dist(x, y, cz - h), gl = (float) Math.sqrt(gx * gx + gy * gy + gz * gz) + 1e-9f; gx /= gl; gy /= gl; gz /= gl;
                if (cz > 0.18f && gz > 0.45f) continue;
                float vy = -0.1f, vz = -1f, dt = gy * vy + gz * vz, fx = -gx * dt + gx * 0.14f, fy = vy - gy * dt + gy * 0.14f, fz = vz - gz * dt + gz * 0.14f;
                boolean white = cz < 0.085f && gy < 0.1f && cz > -0.15f || Math.abs(x) > 0.055f && gy > -0.2f && gy < 0.75f && cz > -0.06f && cz < 0.06f;      // ventre e spalle bianche
                set(col, white ? snow : jet); if (white) mix(col, grey, 0.35f * r.nextFloat()); else mix(col, r.nextBoolean() ? sheen : green, 0.5f * r.nextFloat());
                feather(b0, new float[] {x - gx * 0.003f, y - gy * 0.003f, cz - gz * 0.003f}, new float[] {fx, fy, fz}, new float[] {gx, gy, gz}, L, 0.4f * L, 0f, 0, col, white ? grey : jet, 1f);
            }
        }
        maBody = fin(b0, 0.08f, 12f);
        MeshBuilder b = new MeshBuilder();
        eye(b, 0.05f, 0.308f, 0.2f, 0.0135f, rgb(60, 40, 30));
        FoeModels.tube(b, new float[][] {{0, 0.292f, 0.225f}, {0, 0.292f, 0.265f}, {0, 0.283f, 0.305f}, {0, 0.268f, 0.334f}}, new float[] {0.026f, 0.021f, 0.013f, 0.002f}, 12, FoeModels.along(rgb(34, 34, 40), rgb(16, 16, 20)));
        for (int s = -1; s <= 1; s += 2) FoeModels.tube(b, new float[][] {{s * 0.035f, 0.13f, -0.05f}, {s * 0.04f, 0.1f, -0.1f}, {s * 0.036f, 0.1f, -0.16f}}, new float[] {0.012f, 0.008f, 0.006f}, 6, FoeModels.along(jet, rgb(40, 38, 42)));
        maFace = fin(b, 0.8f, 50f);
        // la coda lunga a cuneo, verde e viola come l'olio sull'acqua
        b = new MeshBuilder(); float[] top = {0, 1, 0}, dn = {0, -1, 0}; float[][] oil = {rgb(22, 74, 60), rgb(22, 62, 70), rgb(30, 46, 80), rgb(48, 34, 76), rgb(38, 28, 58)};
        for (int k = 4; k >= 0; k--) for (int s = -1; s <= 1; s += 2) feather(b, new float[] {s * 0.009f * k, 0.004f * (4 - k), 0}, new float[] {s * 0.09f * k, 0, -1f}, top, 0.44f - 0.062f * k, 0.03f, 0.03f, 0, oil[k], jet, 1.1f);
        maTail = fin(b, 0.12f, 14f);
        // le ali: braccio nero col blu metallico, mano con le remiganti bianche orlate di nero
        b = new MeshBuilder();
        FoeModels.loft(b, new float[][] {{-0.02f, 0, 0}, {0.08f, 0.010f, 0.016f}, {0.17f, 0.008f, 0.03f}, {0.25f, 0, 0.035f}}, new float[] {0.038f, 0.04f, 0.032f, 0.024f}, new float[] {0.022f, 0.018f, 0.013f, 0.009f}, 0, 1, 0, 14, 1f, FoeModels.along(jet, jet), 0, 0);
        for (int k = 0; k < 11; k++) { float t = k / 10f; feather(b, new float[] {0.25f * t, -0.002f - 0.001f * k, 0.028f * t}, new float[] {0.04f + 0.2f * t, -0.03f, -1f}, top, 0.2f + 0.02f * t, 0.027f, 0.014f, 0, rgb(30, 48, 88), jet, 1f); }
        for (int row = 0; row < 4; row++) for (int k = 0; k < 11; k++) {
            float t = (k + 0.5f * (row & 1)) / 10.5f, z = -0.03f + 0.026f * row + 0.03f * t; boolean w = row == 2 && t < 0.55f;
            feather(b, new float[] {0.26f * t, 0.011f + 0.0035f * row, z}, new float[] {0.05f + 0.18f * t, -0.09f, -1f}, top, 0.09f - 0.012f * row, 0.018f, 0.004f, 0, w ? snow : row == 0 ? sheen : jet, jet, 1f);
            feather(b, new float[] {0.26f * t, -0.010f - 0.0025f * row, z}, new float[] {0.05f + 0.18f * t, 0.05f, -1f}, dn, 0.09f - 0.012f * row, 0.018f, 0.004f, 0, jet, jet, 1f);
        }
        maArm = fin(b, 0.08f, 12f);
        b = new MeshBuilder();
        FoeModels.loft(b, new float[][] {{-0.02f, 0, 0}, {0.05f, 0, 0.004f}, {0.1f, -0.002f, -0.01f}, {0.14f, -0.004f, -0.03f}}, new float[] {0.026f, 0.023f, 0.016f, 0.005f}, new float[] {0.009f, 0.008f, 0.006f, 0.002f}, 0, 1, 0, 12, 1f, FoeModels.along(jet, jet), 0, 0);
        for (int k = 0; k < 9; k++) {
            float t = k / 8f, an = 1.3f - 1.15f * t; float[] p = {-0.01f + 0.13f * t, -0.003f - 0.001f * k, -0.01f - 0.01f * t}, q = {(float) Math.cos(an), -0.02f, -(float) Math.sin(an)}; float L = 0.21f + 0.04f * (float) Math.sin(t * PI);
            feather(b, p, q, top, L, 0.0185f, 0.018f, 0, jet, jet, 1f); feather(b, new float[] {p[0], p[1] + 0.0035f, p[2]}, q, top, L * 0.82f, 0.0125f, 0.014f, 0, snow, grey, 1f); feather(b, new float[] {p[0], p[1] - 0.0035f, p[2]}, q, dn, L * 0.82f, 0.0125f, -0.014f, 0, snow, grey, 0.95f);
        }
        maHand = fin(b, 0.15f, 16f);
    }

    void magpie(Gfx3D g, float[] m, Enemy3 e) {
        if (maBody == null) buildMagpie();
        float w = e.anim * 9f, flap = 0.12f + 0.7f * (float) Math.sin(w), lag = -0.1f - 0.5f * (float) Math.cos(w);
        System.arraycopy(m, 0, a, 0, 16); Mat4.translate(a, 0, -0.16f - 0.05f * (float) Math.sin(w), 0); Mat4.scale(a, 2.25f, 2.25f, 2.25f);
        g.draw(maBody, a, 1, 1, 1, 1, 0.03f); g.draw(maFace, a, 1, 1, 1, 1, 0.05f);
        System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, 0, 0.215f, -0.17f); Mat4.rotateX(d, 0.1f * (float) Math.sin(w * 0.5f)); g.draw(maTail, d, 1, 1, 1, 1, 0.02f);
        for (int s = -1; s <= 1; s += 2) {
            System.arraycopy(a, 0, d, 0, 16); Mat4.translate(d, s * 0.065f, 0.265f, 0.045f); if (s < 0) Mat4.scale(d, -1, 1, 1);
            Mat4.rotateZ(d, flap); g.draw(maArm, d, 1, 1, 1, 1, 0.04f); Mat4.translate(d, 0.25f, 0, 0.032f); Mat4.rotateZ(d, lag); g.draw(maHand, d, 1, 1, 1, 1, 0.04f);
        }
    }

    // ================================================================== la neve del pupazzo: tre palle pressate a mano, con le ditate, i grumi e la terra raccolta rotolando
    static Mesh snowBalls() {
        final float[] snow = rgb(252, 252, 250), shade = rgb(188, 208, 236), dirt = rgb(150, 128, 104); Clay o = new Clay(false).soft(0.05f); java.util.Random r = new java.util.Random(77);
        float[][] q = {{0.36f, 0.39f}, {0.88f, 0.285f}, {1.265f, 0.21f}};
        for (float[] s : q) {
            o.soft(0.022f).add(0, s[0], 0, s[1], 0, s[0], 0, s[1]); o.soft(0.06f);
            for (int k = 0; k < 30; k++) { float y = 1.5f * r.nextFloat() - 0.75f, t = 2 * PI * r.nextFloat(), h = (float) Math.sqrt(1 - y * y), R = (0.12f + 0.14f * r.nextFloat()) * s[1], l = s[1] - R * 0.93f; float x = h * (float) Math.cos(t), z = h * (float) Math.sin(t); o.add(x * l, s[0] + y * l, z * l, R, x * l, s[0] + y * l, z * l, R); }
        }
        // la neve ammucchiata attorno alla base: un dosso basso, irregolare, con qualche zolla
        o.soft(0.16f).add(0, -0.62f, 0, 0.78f, 0, -0.62f, 0, 0.78f); o.soft(0.09f);
        for (int k = 0; k < 16; k++) { float t = 2 * PI * k / 16f + 0.4f * r.nextFloat(), l = 0.34f + 0.2f * r.nextFloat(), R = 0.05f + 0.05f * r.nextFloat(), y = 0.1f - 0.22f * (l - 0.34f) / 0.2f * 0.5f; o.add((float) Math.cos(t) * l, y - 0.02f, (float) Math.sin(t) * l, R, (float) Math.cos(t) * (l + 0.07f), y - 0.05f, (float) Math.sin(t) * (l + 0.07f), R * 0.8f); }
        MeshBuilder b = new MeshBuilder();
        o.skin(b, 0.032f, 2.2f, new Clay.Coat() {
            @Override void col(float x, float y, float z, float nx, float ny, float nz, float[] c) {
                float n = ns(x * 9f, y * 9f, z * 9f, 3), f = ns(x * 45f, y * 45f, z * 45f, 8); set(c, snow); mix(c, shade, 0.4f * sm(1.1f - 1.6f * n) + 0.25f * f + 0.45f * sm((-ny - 0.1f) * 1.6f));
                mix(c, dirt, 0.55f * sm((ns(x * 14f, y * 14f, z * 14f, 21) - 0.78f) * 9f) * sm((0.9f - y) * 2f));
            }
        });
        Mesh m = b.build(Img.FOE_SNOW, false, true); m.spec = 0.10f; m.shine = 10f; return m;
    }
}
