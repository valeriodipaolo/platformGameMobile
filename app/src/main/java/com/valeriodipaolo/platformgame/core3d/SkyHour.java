package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * L'ora del giorno di un livello del cielo: colori di foschia, luce, mare di nuvole, fondale, e quello che si vede all'orizzonte (la luna
 * piena, la catena di cime innevate).
 */
final class SkyHour {
    static final int DAY = 0, NIGHT = 1, DAWN = 2, SUNSET = 3, EDEN = 4, SUMMER = 5;
    final int id, sky;
    /** Foschia; luce del paesaggio, serena e in piena bufera; tinta del mare di nuvole e dei cumuli; atmosfera (i primi 16 numeri di Gfx3D.mood). */
    final float[] fog, clear, storm, sea, cumuli, mood;
    /** Quanto è scuro rispetto al giorno (1 = giorno): scala i grigi della bufera. */
    final float dim;
    private Mesh moon, range, sun, bow;

    private SkyHour(int id, int sky, float dim, float[] fog, float[] clear, float[] storm, float[] sea, float[] cumuli, float... mood) {
        this.id = id; this.sky = sky; this.dim = dim; this.fog = fog; this.clear = clear; this.storm = storm; this.sea = sea; this.cumuli = cumuli; this.mood = mood;
    }

    private static float[] c(float r, float g, float b) { return new float[] {r, g, b}; }

    static SkyHour of(int h) {
        if (h == NIGHT) return new SkyHour(NIGHT, Img.R3H_NIGHT, 0.34f, c(0.20f, 0.29f, 0.44f), c(0.25f, 0.34f, 0.53f), c(0.16f, 0.21f, 0.32f), c(0.30f, 0.38f, 0.54f), c(0.35f, 0.42f, 0.56f),
                0.10f, 0.17f, 0.32f, 0.4f, 1f, 0.58f, 0.26f, 0.01f, 0.24f, 0.32f, 0.47f, 0.03f, 0.78f, 0.90f, 1f, 0.35f);
        if (h == DAWN) return new SkyHour(DAWN, Img.R3H_DAWN, 0.95f, c(0.92f, 0.78f, 0.78f), c(0.64f, 0.62f, 0.72f), c(0.40f, 0.42f, 0.52f), c(0.98f, 0.90f, 0.96f), c(1.00f, 0.90f, 0.94f),
                0.86f, 0.74f, 0.80f, 0.3f, 1f, 0.58f, 0.44f, 0.24f, 0.80f, 0.74f, 0.80f, 0.08f, 1f, 0.88f, 0.84f, 0.7f);
        if (h == SUNSET) return new SkyHour(SUNSET, Img.R3H_SUNSET, 0.86f, c(0.96f, 0.64f, 0.44f), c(0.88f, 0.62f, 0.52f), c(0.38f, 0.32f, 0.42f), c(1.04f, 0.76f, 0.64f), c(1.06f, 0.74f, 0.62f),
                0.95f, 0.62f, 0.44f, 0.3f, 1f, 0.56f, 0.30f, 0.30f, 0.72f, 0.50f, 0.50f, 0.07f, 1f, 0.74f, 0.42f, 0.8f);
        if (h == EDEN) return new SkyHour(EDEN, Img.R3E_SKY, 1f, c(0.86f, 0.93f, 1.0f), c(0.62f, 0.62f, 0.65f), c(0.44f, 0.48f, 0.56f), c(0.42f, 0.60f, 0.98f), c(0.56f, 0.70f, 1.0f),      // il mare di sotto è azzurro: bianco è solo dove si mettono i piedi
               
                0.82f, 0.91f, 1.0f, 0.3f, 1f, 0.90f, 0.66f, 0.16f, 0.86f, 0.92f, 1.0f, 0.08f, 1f, 0.90f, 0.60f, 0.7f);
        if (h == SUMMER) return new SkyHour(SUMMER, Img.R3W_SKY, 1f, c(0.74f, 0.85f, 0.93f), c(0.98f, 0.92f, 0.80f), c(0.44f, 0.48f, 0.56f), c(1, 1, 1), c(1, 1, 1),
                0.66f, 0.82f, 0.96f, 0.35f, 1f, 0.90f, 0.62f, 0.12f, 0.84f, 0.90f, 0.95f, 0.08f, 1f, 0.94f, 0.66f, 0.7f);
        return new SkyHour(DAY, Img.R3H_SKY, 1f, c(0.93f, 0.80f, 0.70f), c(0.80f, 0.76f, 0.76f), c(0.36f, 0.40f, 0.52f), c(1, 1, 1), c(1, 1, 1),
                0.93f, 0.80f, 0.72f, 0.3f, 1f, 0.66f, 0.38f, 0.22f, 0.74f, 0.68f, 0.68f, 0.06f, 1f, 0.86f, 0.62f, 0.7f);
    }

    float light(int i, float gloom) { return clear[i] + (storm[i] - clear[i]) * gloom; }

    /** Quello che sta all'orizzonte, dietro il mare di nuvole: legato all'occhio, lontanissimo. */
    void far(Scene3D s, World3D w, Gfx3D g, float[] m) {
        float[] v = s.view;
        float ex = -(v[0] * v[12] + v[1] * v[13] + v[2] * v[14]), ey = -(v[4] * v[12] + v[5] * v[13] + v[6] * v[14]), ez = -(v[8] * v[12] + v[9] * v[13] + v[10] * v[14]);
        if (id == NIGHT) {
            if (moon == null) {
                MeshBuilder b = new MeshBuilder();
                b.quad(-84, -84, 0, 84, -84, 0, 84, 84, 0, -84, 84, 0, 0, 0, -1, 0, 0, 1, 1);
                moon = b.build(Img.R3H_MOON, true, false); moon.noBend = true; moon.castShadow = false;
            }
            float k = 1f - s.skyGloom();
            if (k > 0.02f) { Mat4.setIdentity(m); Mat4.translate(m, ex - 78f - 0.35f * s.turnAt(w.pz), ey + 24f, ez + 370f); g.draw(moon, m, 1, 1, 1, k, 1); }
        } else if (id == DAWN) {
            if (range == null) {
                MeshBuilder b = new MeshBuilder();
                b.quad(-420, 0, 0, 420, 0, 0, 420, 104, 0, -420, 104, 0, 0, 0, -1, 0, 0, 1, 1);
                range = b.build(Img.R3H_RANGE, true, false); range.noBend = true; range.castShadow = false;
            }
            float k = 1f - 0.8f * s.skyGloom();
            Mat4.setIdentity(m); Mat4.translate(m, ex - 0.3f * s.turnAt(w.pz), ey - 46f, ez + 372f);
            g.draw(range, m, 1, 1, 1, k, 1);
        } else if (id == EDEN) {                                         // l'arcobaleno che abbraccia tutto il cielo, e il sole
            if (bow == null) {
                MeshBuilder b = new MeshBuilder();
                b.quad(-250, 0, 0, 250, 0, 0, 250, 170, 0, -250, 170, 0, 0, 0, -1, 0, 0, 1, 1);
                bow = b.build(Img.R3E_RAINBOW, true, false); bow.noBend = true; bow.castShadow = false;
                b = new MeshBuilder();
                b.quad(-120, -120, 0, 120, -120, 0, 120, 120, 0, -120, 120, 0, 0, 0, -1, 0, 0, 1, 1);
                sun = b.build(Img.R3H_SUN, true, false); sun.noBend = true; sun.castShadow = false;
            }
            Mat4.setIdentity(m); Mat4.translate(m, ex - 60f - 0.35f * s.turnAt(w.pz), ey - 78f, ez + 372f); g.draw(bow, m, 1, 1, 1, 0.85f, 1);
        } else if (id == SUNSET) {                                      // il sole sull'orizzonte: gli si corre incontro
            if (sun == null) {
                MeshBuilder b = new MeshBuilder();
                b.quad(-150, -150, 0, 150, -150, 0, 150, 150, 0, -150, 150, 0, 0, 0, -1, 0, 0, 1, 1);
                sun = b.build(Img.R3H_SUN, true, false); sun.noBend = true; sun.castShadow = false;
            }
            float k = 1f - s.skyGloom();
            if (k > 0.02f) { Mat4.setIdentity(m); Mat4.translate(m, ex + 46f - 0.35f * s.turnAt(w.pz), ey + 5f, ez + 374f); g.draw(sun, m, 1, 1, 1, k, 1); }
        }
    }
}
