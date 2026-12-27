package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;
import com.valeriodipaolo.platformgame.core.Painter;

import java.util.ArrayList;
import java.util.List;

/**
 * Volo tra le stelle (cielo): il robot vola di notte su una nuvoletta che va avanti da sé; con la levetta si sposta in ogni direzione e infila gli anelli
 * di stelle, seguendo la scia di polvere luminosa. Nuvole di tempesta (la giravolta le disperde), isole sospese e meteore fanno male. Il gettone sta
 * sotto l'isola grande: gli anelli ci passano sopra, chi scende a guardare lo trova.
 * Il livello è superato con GOAL anelli; le gemme sono a parte, in archi che si allontanano dalla scia tra un anello e l'altro.
 */
public final class MiniFlight extends Mini3 {
    static final float LEN = 1540f, V = 18f, RING_R = 2.4f, GAP = 34f;
    /** Quanto è schiacciata l'isola grande. */
    static final float BIG = 0.5f;
    static final int RINGS = 42, GOAL = 30;
    /** Anelli {x, y, z, stato (0 davanti, 1 preso, 2 mancato), quando}; tempeste {x, y, z, quando è stata dispersa o -1}; isole {x, y, z, raggio, seme}. */
    final List<float[]> rings = new ArrayList<float[]>(), storms = new ArrayList<float[]>(), isles = new ArrayList<float[]>();
    /** Gemme {x, y, z, presa}. */
    final List<float[]> gems = new ArrayList<float[]>();
    /** Meteore {z del robot a cui partono, x, y, z dell'incrocio, direzione, secondi di volo o -1}. */
    final List<float[]> meteors = new ArrayList<float[]>();
    static final float METEOR_T = 2.6f, METEOR_V = 17f;
    final float[] coin = new float[3];
    float x, y, z, vx, vy, speed = V, hitT = 9f, endT = -1f;
    int taken;
    private final FlightScene scene = new FlightScene(this);

    MiniFlight(World3D w) { super(w); course(); y = py(0f); x = px(0f); put(); }

    /** La scia: il centro della strada. */
    static float px(float z) { return smooth((z - 20f) / 120f) * (12f * (float) Math.sin(z * 0.0135f) + 6.5f * (float) Math.sin(z * 0.0295f + 0.8f)); }
    static float py(float z) { return smooth((z - 40f) / 160f) * (5.4f * (float) Math.sin(z * 0.0185f) + 3.2f * (float) Math.sin(z * 0.034f + 1.4f)); }

    private void course() {
        for (int i = 0; i < RINGS; i++) { float q = 60f + i * GAP; rings.add(new float[] {px(q), py(q), q, 0f, 0f}); }
        float[][] st = {{250, 4.5f, 1f}, {318, -4.5f, -1f}, {386, 5f, 2f}, {455, -4f, 2.5f}, {522, 4f, -2.5f}, {590, -5f, 0f}, {658, 4.4f, 1.5f}, {930, -4f, -2f}, {998, 4.2f, 2f}, {1066, -4f, 1f}, {1100, 4.5f, -1f}, {1202, -3.9f, 2f}, {1236, 4.2f, 0f}, {1304, -4.2f, -1f}, {1372, 4f, 1.5f}, {1406, -4f, -1.5f}};
        for (float[] s : st) storms.add(new float[] {px(s[0]) + s[1], py(s[0]) + s[2], s[0], -1f});
        float[][] is = {{180, -10f, -4f, 4.2f}, {290, 11f, -5f, 4.8f}, {420, -11f, 2f, 4.4f}, {560, 10.5f, -4f, 5f}, {640, -10f, -3f, 4.2f}, {900, 11f, 3f, 4.6f}, {1030, -10.5f, -4f, 5f}, {1150, 10.5f, -2f, 4.6f}, {1270, -11f, 3f, 4.8f}, {1390, 11f, -4f, 5f}, {1470, -10f, -3f, 4.2f}};
        for (int i = 0; i < is.length; i++) isles.add(new float[] {px(is[i][0]) + is[i][1], py(is[i][0]) + is[i][2], is[i][0], is[i][3], i});
        float gz = 786f, gy = py(gz) - 8.4f;                                      // l'isola grande, sotto la strada
        isles.add(new float[] {px(gz), gy, gz, 7.6f, 12f}); coin[0] = px(gz); coin[1] = gy - 8.6f; coin[2] = gz + 1f;
        // le gemme: tre per volta, un arco che esce dalla scia e ci rientra; da che parte (gradi) e in quali intervalli tra gli anelli
        int[][] ar = {{1, 0}, {3, 180}, {5, 90}, {8, 200}, {10, 90}, {12, 270}, {14, 150}, {17, 30}, {19, 270}, {24, 180}, {26, 0}, {28, 200}, {30, 120}, {33, 0}, {35, 180}, {37, 60}, {39, 180}, {40, 200}};
        for (int[] a : ar) for (int k = 0; k < 3; k++) {
            float q = 60f + a[0] * GAP + 10.5f + 6.5f * k, o = k == 1 ? 4.3f : 3.3f, an = a[1] * 0.01745f;
            gems.add(new float[] {px(q) + o * (float) Math.cos(an), py(q) + o * 0.85f * (float) Math.sin(an), q, 0f});
        }
        w.gemTotal = gems.size();
        for (int i = 0; i < 9; i++) { float q = 877f + i * 68f; meteors.add(new float[] {q - METEOR_T * V, px(q) + (i % 3 - 1) * 2.2f, py(q) + (i % 2 == 0 ? 1.4f : -1f), q, i % 2 == 0 ? 1f : -1f, -1f}); }
    }

    private void put() { w.px = x; w.py = y; w.pz = z; w.vx = vx; w.vy = vy; w.vz = speed; }

    @Override void idle(float dt) {
        if (w.state == World3D.DYING) { y -= 9f * dt; vx = 0f; }
        else if (w.state == World3D.WON) { z += speed * dt; speed = Math.max(6f, speed - 5f * dt); }
        put();
    }

    @Override void again() { y = Math.max(y, py(z)); x = px(z); vx = vy = 0f; }

    @Override void step(float dt) {
        hitT += dt;
        vx += clamp(joyX * 10.5f - vx, -44f * dt, 44f * dt);
        vy += clamp(joyY * 9f - vy, -38f * dt, 38f * dt);
        if (jumpHit) vy = Math.max(vy, 9.5f);
        z += speed * dt; x = clamp(x + vx * dt, px(z) - 13f, px(z) + 13f); y = clamp(y + vy * dt, py(z) - 18.5f, py(z) + 10f);
        for (float[] r : rings) if (r[3] == 0f && z >= r[2]) {
            float d = (float) Math.hypot(x - r[0], y + 0.5f - r[1]);
            r[4] = time;
            if (d < RING_R + 0.45f) { r[3] = 1f; w.score += 50; burst(r[0], r[1], r[2] + 1f, 5); if (++taken == GOAL) w.showToast("Bastano: livello superato!"); }
            else r[3] = 2f;
        }
        for (float[] e : gems) if (e[3] == 0f && Math.abs(e[2] - z) < 0.9f && Math.hypot(e[0] - x, e[1] - y - 0.6f) < 1.55f) { e[3] = 1f; gem(e[0], e[1], e[2] + 0.5f, 5); }
        for (float[] s : storms) {
            if (s[3] >= 0f || Math.abs(s[2] - z) > 5f) continue;
            float d = (float) Math.sqrt((s[0] - x) * (s[0] - x) + (s[1] - y - 0.5f) * (s[1] - y - 0.5f) + (s[2] - z) * (s[2] - z));
            if (spinning() && d < 3.1f) { s[3] = time; burst(s[0], s[1], s[2], 4); w.score += 100; }
            else if (d < 1.75f) { hurt(s[0], s[1], s[2]); s[3] = time; }
        }
        for (float[] s : isles) {                                               // un tronco di prato in cima e un cono di roccia che scende a punta
            float dx = x - s[0], dz = z - s[2], k = s[4] == 12f ? BIG : 1f, dy = y + 0.4f - s[1], d = (float) Math.hypot(dx, dz);
            if (dy > 0.42f * s[3] * k + 0.3f || d > (dy >= 0f ? s[3] : s[3] * Math.max(0f, 1f + dy / (1.85f * k * s[3]))) + 0.4f) continue;
            if (Math.abs(dx) > s[3] * 0.5f) { vx = Math.signum(dx) * 9f; x += Math.signum(dx) * 14f * dt; } else { float up = dy > -0.5f * s[3] * k ? 1f : -1f; vy = up * 9f; y += up * 14f * dt; }
            hurt(x, y, z + 0.6f);
        }
        for (float[] q : meteors) {
            if (q[5] < 0f) { if (z >= q[0]) q[5] = 0f; else continue; }
            q[5] += dt;
            float[] p = meteor(q);
            if (Math.abs(p[2] - z) < 1.6f && Math.hypot(p[0] - x, p[1] - y - 0.5f) < 1.5f && q[5] < 5f) hurt(p[0], p[1], p[2]);
        }
        if (!w.coinOwned && Math.abs(z - coin[2]) < 1.6f && Math.hypot(x - coin[0], y + 0.5f - coin[1]) < 1.9f) { w.miniCoin(); burst(coin[0], coin[1], coin[2] + 1f, 5); }
        if (z >= LEN && endT < 0f) { endT = 0f; for (int i = 0; i < 6; i++) burst(px(LEN) + 6f * (rnd.nextFloat() - 0.5f), py(LEN) + 6f * (rnd.nextFloat() - 0.5f), LEN + 6f + 4f * i, 5); }
        put();
        if (endT >= 0f && (endT += dt) > 1.0f) { if (taken >= GOAL) w.miniWin(); else w.miniLose(); }
    }

    /** Dov'è la meteora adesso: attraversa la strada di lato, scendendo. */
    static float[] meteor(float[] q) { float u = q[5] - METEOR_T; return new float[] {q[1] + q[4] * METEOR_V * u, q[2] - 7f * u, q[3]}; }

    private void hurt(float ax, float ay, float az) {
        if (w.invuln > 0f) return;
        hitT = 0f; burst(ax, ay, az, 1); w.miniHurt();
    }

    @Override public String[] rules() { return new String[] {"Passa dentro ad almeno " + GOAL + " anelli: segui la scia luminosa.", "Le gemme sono fuori dalla scia: esci, prendile e rientra.", "La giravolta disperde le nuvole di tempesta."}; }
    @Override public String status() { int n = 0; for (float[] r : rings) if (r[3] == 0f) n++; return "ANCORA " + n + " ANELLI"; }
    @Override public String summary() { return "Anelli: " + taken + " (ne servono " + GOAL + ")   Gemme: " + w.gems + "/" + w.gemTotal; }

    @Override public String lostText() { return "TROPPO POCHI ANELLI"; }

    @Override public void hud(Painter p, float sw, float sh) {
        counter(p, sw, sh / 12f, Img.MG_RING, taken + "/" + GOAL, taken >= GOAL);
        float s = sh / 12f, bw = 7f * s, bx = sw / 2 - bw / 2, by = 1.55f * s, u = clamp(z / LEN, 0f, 1f);
        p.rect(bx, by, bw, 0.12f * s, 0x90102030); p.rect(bx, by, bw * u, 0.12f * s, 0xFFFFD54F);
        for (float[] r : rings) if (r[3] == 1f && time - r[4] < 0.7f) { float f = (time - r[4]) / 0.7f; p.text("+1", sw / 2, (4.4f - 0.9f * f) * s, 0.8f * s, Painter.ALIGN_CENTER, (int) (255 * (1f - f)) << 24 | 0xFFE082); }
    }

    @Override void render(Gfx3D g, float aspect) { scene.render(g, aspect); }
}
