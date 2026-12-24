package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Strumento da PC: gli sprite dei livelli 2D del cielo, fotografati dagli stessi modelli dei livelli 3D (isole di roccia, massi, aquila,
 * fulmine globulare). Con il disegnatore software delle anteprime (Soft3D); la trasparenza viene dalla profondità.
 * Uso: java ... com.valeriodipaolo.platformgame.core3d.SkySprites res outDir
 */
public class SkySprites {
    static BufferedImage[] imgs;
    static final Class<?> SOFT = cls();
    static Class<?> cls() { try { return Class.forName("Soft3D"); } catch (Exception e) { throw new RuntimeException(e); } }

    interface Shot { void draw(Gfx3D g, float[] m); }

    /** Fotografa in proiezione quasi piana un riquadro largo w e alto h metri, centrato in (0, cy), a ppm pixel per metro; ss = sovracampionamento. */
    static BufferedImage shoot(float w, float h, float cy, float tilt, int ppm, boolean glow, Shot s) throws Exception {
        int ss = 2, W = Math.round(w * ppm) * ss, H = Math.round(h * ppm) * ss;
        java.lang.reflect.Constructor<?> k = SOFT.getDeclaredConstructor(int.class, int.class, BufferedImage[].class); k.setAccessible(true);
        Gfx3D g = (Gfx3D) k.newInstance(W, H, imgs);
        float dist = 60f, a = (float) Math.toRadians(tilt);
        float[] v = new float[16], p = new float[16];
        Mat4.lookAt(v, 0, cy + dist * (float) Math.sin(a), -dist * (float) Math.cos(a), 0, cy, 0);
        Mat4.perspective(p, 2f * (float) Math.toDegrees(Math.atan(h / 2f / dist)), w / h, 1f, 200f);
        g.begin(v, p, 0, 0, 0, 1000f, 2000f, 0f);
        s.draw(g, Mat4.identity());
        g.end();
        java.lang.reflect.Method im = SOFT.getDeclaredMethod("image"), cov = SOFT.getDeclaredMethod("covered", int.class, int.class);
        im.setAccessible(true); cov.setAccessible(true);
        BufferedImage c = (BufferedImage) im.invoke(g), o = new BufferedImage(W / ss, H / ss, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < H / ss; y++) for (int x = 0; x < W / ss; x++) {
            float R = 0, G = 0, B = 0, A = 0;
            for (int j = 0; j < ss; j++) for (int i = 0; i < ss; i++) {
                int q = c.getRGB(x * ss + i, y * ss + j);
                float r = ((q >> 16) & 255) / 255f, gg = ((q >> 8) & 255) / 255f, b = (q & 255) / 255f;
                float al = (Boolean) cov.invoke(g, x * ss + i, y * ss + j) ? 1f : glow ? Math.min(1f, Math.max(r, Math.max(gg, b)) * 1.2f) : 0f;
                R += r * (al >= 1f ? 1f : 1f); G += gg; B += b; A += al;
                if (al == 0f) { R -= r; G -= gg; B -= b; }
            }
            float n = ss * ss; A /= n; R /= n; G /= n; B /= n;
            if (A < 0.01f) continue;
            int a8 = Math.min(255, Math.round(A * 255)), r8 = Math.min(255, Math.round(R / A * 255)), g8 = Math.min(255, Math.round(G / A * 255)), b8 = Math.min(255, Math.round(B / A * 255));
            o.setRGB(x, y, a8 << 24 | r8 << 16 | g8 << 8 | b8);
        }
        return o;
    }

    public static void main(String[] a) throws Exception {
        imgs = new BufferedImage[Img.COUNT];
        for (int i = 0; i < Img.COUNT; i++) { File f = new File(a[0], Img.NAMES[i] + ".png"); if (f.exists()) imgs[i] = ImageIO.read(f); }
        final int[] seeds = {31, 48, 65};
        // il sotto delle isole grandi: solo roccia, vista di fronte, in tre lunghezze
        final float[][] U = {{6.6f, 3.4f}, {13f, 5.2f}, {26f, 7.6f}};
        for (int i = 0; i < 3; i++) {
            final int sd = seeds[i]; final float w = U[i][0], h = U[i][1];
            ImageIO.write(shoot(w, h, -h / 2, 0f, i == 2 ? 62 : 84, false, new Shot() { public void draw(Gfx3D g, float[] m) {
                Mesh r = SkyfallScene.buildRock(sd);
                float[] q = m.clone(); Mat4.translate(q, 0, -0.10f * h, 2f); Mat4.scale(q, w * 0.478f, h * 0.49f, 1.8f);
                g.draw(r, q, 1.25f, 1.2f, 1.14f, 1, 0);
                q = m.clone(); Mat4.translate(q, w * 0.14f, -0.06f * h, 1.2f); Mat4.rotateY(q, 2.1f); Mat4.scale(q, w * 0.30f, h * 0.40f, w * 0.30f);
                g.draw(SkyfallScene.buildRock(sd + 5), q, 1.35f, 1.3f, 1.24f, 1, 0);
                q = m.clone(); Mat4.translate(q, -w * 0.17f, -0.05f * h, 1.0f); Mat4.rotateY(q, 0.8f); Mat4.scale(q, w * 0.27f, h * 0.33f, w * 0.27f);
                g.draw(SkyfallScene.buildRock(sd + 9), q, 1.3f, 1.25f, 1.2f, 1, 0);
            } }), "png", new File(a[1], "sk_under_" + i + ".png"));
        }
        // i massi interi (viaggiano, o stanno lontani sullo sfondo): cima d'erba, e innevata
        for (int i = 0; i < 6; i++) {
            final int sd = seeds[i % 3]; final boolean snow = i > 2; final float k = i % 3 == 0 ? 1.18f : i % 3 == 1 ? 1.5f : 2.1f;
            ImageIO.write(shoot(2.5f * k, 2.75f * k, -0.74f * k, 7f, 90, false, new Shot() { public void draw(Gfx3D g, float[] m) {
                float[] q = m.clone(); Mat4.rotateY(q, sd * 0.7f); Mat4.scale(q, k, k, k);
                g.draw(SkyfallScene.buildRock(sd), q, 1.3f, 1.25f, 1.18f, 1, 0);
                Mesh c = SkyfallScene.buildCap(sd);
                if (snow) c = MeshTint.white(c);
                g.draw(c, q, snow ? 0.95f : 1.7f, snow ? 1f : 1.55f, snow ? 1.08f : 1.35f, 1, 0);
            } }), "png", new File(a[1], (snow ? "sk_isle_s" : "sk_isle_") + i % 3 + ".png"));
        }
        // l'aquila di profilo: quattro battute d'ala, la planata e la picchiata
        for (int i = 0; i < 6; i++) {
            final int f = i;
            ImageIO.write(shoot(3.4f, 2.7f, 0.42f, 10f, 80, false, new Shot() { public void draw(Gfx3D g, float[] m) {
                FoeEagle e = new FoeEagle(); Enemy3 q = new Enemy3(0, 0, true, 0, 1);
                q.type = Enemy3.EAGLE;
                float[] r = m.clone();
                if (f < 4) { q.mode = 1; q.anim = (0.6f + f * 1.5708f) / 9.5f; }
                else if (f == 4) { q.mode = 0; q.anim = 0.4f; }
                else { q.mode = 2; q.t = 0.3f; for (int z = 0; z < 60; z++) { q.anim += 0.02f; e.draw(new Nul(), m.clone(), q); } }
                Mat4.rotateY(r, 1.5708f + 0.42f); if (f == 5) Mat4.rotateX(r, 0.65f); else Mat4.rotateZ(r, 0.28f);
                e.draw(g, r, q);
            } }), "png", new File(a[1], "sk_eagle_" + i + ".png"));
        }
        ImageIO.write(shoot(1.3f, 1.3f, 0f, 20f, 170, false, new Shot() { public void draw(Gfx3D g, float[] m) {
            float[] q = m.clone(); Mat4.rotateY(q, 0.7f);
            new FoeModels().s4().drawIce(g, q, new Enemy3(0, 0, true, 0, 1), 1);
        } }), "png", new File(a[1], "sk_ice.png"));
    }

    /** Disegnatore che non disegna: serve a far assestare la posa. */
    static class Nul implements Gfx3D {
        public void begin(float[] v, float[] p, float r, float g, float b, float s, float e, float m) {} public void backdrop(Mesh m) {} public void draw(Mesh m, float[] o, float r, float g, float b, float a, float e) {}
        public void time(float t) {} public void grade(float r, float g, float b) {} public void bend(float[] t, float z, float k) {} public void lights(float[] l) {} public void mood(float[] m) {} public void end() {} public void release(Mesh m) {}
    }

    static class MeshTint {
        static Mesh white(Mesh m) {
            float[] v = m.v.clone();
            for (int i = 0; i < m.count; i++) { int o = i * Mesh.STRIDE + 8; v[o] = 0.93f; v[o + 1] = 0.96f; v[o + 2] = 1f; }
            return new Mesh(v, m.count, -1, false, false);
        }
    }
}
