package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;
import com.valeriodipaolo.platformgame.core.Painter;

import java.util.ArrayList;
import java.util.List;

/**
 * Volo tra le stelle (cielo): il robot vola di notte su una nuvoletta che va avanti da sé e segue le curve della strada da sola. La levetta dice DOVE
 * stare rispetto alla strada, non quanto accelerare: spinta tutta da una parte porta il robot da quella parte e ce lo tiene, lasciata lo riporta in
 * mezzo. Così gli anelli stanno a metà corsa della levetta (o in mezzo), le gemme a fondo corsa: basta puntarle.
 * I pericoli viaggiano in corsie: le meteore arrivano di fronte, sempre nella stessa corsia, precedute da una scia di faville che dice quale; la
 * corsia buona è quella degli anelli e delle gemme. I gufi stanno fermi a mezz'aria (la giravolta li caccia).
 * Il gettone sta sotto l'isola grande: chi tiene giù la levetta a lungo scende più del solito, e lo trova.
 * Il livello è superato con GOAL anelli; le gemme sono a parte, tra un anello e l'altro.
 */
public final class MiniFlight extends Mini3 {
    static final float LEN = 1540f, V = 17f, RING_R = 2.4f, GAP = 34f;
    /** Quanto porta lontano la levetta a fondo corsa, di lato e in altezza; e quante volte tanto, se la si tiene premuta a lungo. */
    static final float REACH_X = 6.2f, REACH_Y = 4.9f, FAR = 3.0f, HOLD = 1.0f;
    /** Quanto è schiacciata l'isola grande. */
    static final float BIG = 0.5f;
    static final int RINGS = 42, GOAL = 30;
    /** Anelli {x, y, z, stato (0 davanti, 1 preso, 2 mancato), quando}; gufi {x, y, z, quando è stato cacciato o -1}; isole {x, y, z, raggio, seme}. */
    final List<float[]> rings = new ArrayList<float[]>(), owls = new ArrayList<float[]>(), isles = new ArrayList<float[]>();
    /** Gemme {x, y, z, presa}. */
    final List<float[]> gems = new ArrayList<float[]>();
    /** Meteore {x e y della corsia rispetto alla strada, z dell'incrocio col robot}. */
    final List<float[]> meteors = new ArrayList<float[]>();
    static final float METEOR_K = 1.15f, METEOR_SEEN = 80f;
    final float[] coin = new float[3];
    /** Posizione; ox e oy = scarto dalla strada, vx e vy = quanto in fretta cambia. */
    float x, y, z, ox, oy, vx, vy, speed = V, hitT = 9f, endT = -1f, held;
    int taken;
    private final FlightScene scene = new FlightScene(this);

    MiniFlight(World3D w) { super(w); course(); x = px(0f); y = py(0f); put(); }

    /** La strada: il centro, con le sue curve. */
    static float px(float z) { return smooth((z - 20f) / 120f) * (12f * (float) Math.sin(z * 0.0135f) + 6.5f * (float) Math.sin(z * 0.0295f + 0.8f)); }
    static float py(float z) { return smooth((z - 40f) / 160f) * (5.4f * (float) Math.sin(z * 0.0185f) + 3.2f * (float) Math.sin(z * 0.034f + 1.4f)); }

    private static float cos(int a) { return a < 0 ? 0f : (float) Math.cos(a * 0.0174533f); }
    private static float sin(int a) { return a < 0 ? 0f : (float) Math.sin(a * 0.0174533f); }

    /**
     * Il percorso, un anello per volta: {da che parte è l'anello, da che parte sono le gemme prima del prossimo, corsie delle meteore..., 1000 + corsia
     * dei gufi...}. Le parti sono in gradi (0 destra, 90 su, 180 sinistra, 270 giù), -1 = in mezzo o niente.
     */
    private static final int[][] WAY = {
        // si impara: anelli in mezzo, poi da una parte; le gemme più in fuori, dalla stessa parte
        {-1, -1}, {-1, 0}, {0, -1}, {-1, 180}, {180, -1}, {90, 90}, {-1, -1}, {0, 0}, {-1, 270}, {270, -1},
        // i gufi, fermi dalla parte opposta alle gemme o in mezzo alla strada
        {-1, 180, 1000}, {180, -1}, {0, 0, 999}, {0, 45, 1180}, {90, -1}, {180, 180, 999}, {-1, 90, 1270}, {90, -1}, {0, 315, 1135}, {-1, -1},
        // l'isola grande sotto la strada
        {90, -1}, {90, -1}, {-1, -1},
        // le meteore: prima da un lato, poi in mezzo, poi due per volta
        {-1, 0, 180}, {0, -1}, {-1, 180, 0}, {180, 180, -1}, {180, -1}, {0, 0, -1}, {0, -1, 180}, {90, 90, -1, 270}, {-1, 270, 90}, {0, 0, -1, 180}, {-1, -1},
        // tutto insieme
        {180, 180, -1, 1000}, {180, -1}, {-1, 45, 225, 1180}, {0, 0, -1, 180}, {270, 270, -1, 90}, {-1, 180, 0, 1090}, {180, 135, -1, 0}, {90, -1}};

    private void course() {
        for (int i = 0; i < RINGS; i++) {
            float q = 60f + i * GAP, mid = q + GAP / 2f; int[] c = WAY[i];
            rings.add(new float[] {px(q) + 0.58f * REACH_X * cos(c[0]), py(q) + 0.58f * REACH_Y * sin(c[0]), q, 0f, 0f});
            if (c[1] >= 0) for (int k = -1; k <= 1; k++) { float g = mid + 5.5f * k; gems.add(new float[] {px(g) + 0.96f * REACH_X * cos(c[1]), py(g) + 0.96f * REACH_Y * sin(c[1]) + 0.6f, g, 0f}); }
            for (int k = 2; k < c.length; k++) {
                if (c[k] >= 999) { int a = c[k] - 1000; owls.add(new float[] {px(mid) + 0.75f * REACH_X * cos(a), py(mid) + 0.75f * REACH_Y * sin(a) + 0.5f, mid, -1f}); }
                else meteors.add(new float[] {0.8f * REACH_X * cos(c[k]), 0.8f * REACH_Y * sin(c[k]) + 0.5f, mid});
            }
        }
        w.gemTotal = gems.size();
        float[][] is = {{180, -13f, -4f, 4.2f}, {290, 13f, -5f, 4.8f}, {420, -13f, 2f, 4.4f}, {560, 13f, -4f, 5f}, {640, -13f, -3f, 4.2f}, {900, 13f, 3f, 4.6f}, {1030, -13f, -4f, 5f}, {1150, 13f, -2f, 4.6f}, {1270, -13f, 3f, 4.8f}, {1390, 13f, -4f, 5f}, {1470, -13f, -3f, 4.2f}};
        for (int i = 0; i < is.length; i++) isles.add(new float[] {px(is[i][0]) + is[i][1], py(is[i][0]) + is[i][2], is[i][0], is[i][3], i});
        float gz = 786f, gy = py(gz) - 7.6f;                                      // l'isola grande, sotto la strada
        isles.add(new float[] {px(gz), gy, gz, 6.4f, 12f}); coin[0] = px(gz); coin[1] = gy - 6.6f; coin[2] = gz + 1f;
    }

    private void put() { w.px = x; w.py = y; w.pz = z; w.vx = vx; w.vy = vy; w.vz = speed; }

    @Override void idle(float dt) {
        if (w.state == World3D.DYING) { y -= 9f * dt; vx = 0f; }
        else if (w.state == World3D.WON) { z += speed * dt; speed = Math.max(6f, speed - 5f * dt); }
        put();
    }

    @Override void again() { ox = oy = vx = vy = held = 0f; x = px(z); y = py(z); }

    @Override void step(float dt) {
        hitT += dt;
        float l = (float) Math.hypot(joyX, joyY), jx = l > 1f ? joyX / l : joyX, jy = l > 1f ? joyY / l : joyY;
        held = l > 0.9f ? held + dt : Math.max(0f, held - 5f * dt);              // a fondo corsa a lungo: si esplora più in là
        float far = 1f + (FAR - 1f) * smooth((held - HOLD) / 0.8f), top = 1f + (Math.min(far, 1.5f) - 1f);
        vx = follow(ox, vx, jx * REACH_X * far, dt); ox += vx * dt;
        vy = follow(oy, vy, jy * REACH_Y * (jy > 0f ? top : far), dt); oy += vy * dt;
        float z0 = z; z += speed * dt; x = px(z) + ox; y = py(z) + oy;
        for (float[] r : rings) if (r[3] == 0f && z >= r[2]) {
            float d = (float) Math.hypot(x - r[0], y + 0.5f - r[1]);
            r[4] = time;
            if (d < RING_R + 0.45f) { r[3] = 1f; w.score += 50; burst(r[0], r[1], r[2] + 1f, 5); if (++taken == GOAL) w.showToast("Bastano: livello superato!"); }
            else r[3] = 2f;
        }
        for (float[] e : gems) {
            if (e[3] != 0f || Math.abs(e[2] - z) > 9f) continue;
            float dx = x - e[0], dy = y + 0.6f - e[1], d = (float) Math.hypot(dx, dy);
            if (d < 2.6f && d > 0.05f) { float k = Math.min(d, 9f * dt) / d; e[0] += dx * k; e[1] += dy * k; }      // vicine, gli vengono incontro
            if (Math.abs(e[2] - z) < 0.9f && d < 1.8f) { e[3] = 1f; gem(e[0], e[1], e[2] + 0.5f, 5); }
        }
        for (float[] s : owls) {
            if (s[3] >= 0f || Math.abs(s[2] - z) > 5f) continue;
            float d = (float) Math.sqrt((s[0] - x) * (s[0] - x) + (s[1] - y - 0.5f) * (s[1] - y - 0.5f) + (s[2] - z) * (s[2] - z));
            if (spinning() && d < 3.1f) { s[3] = time; burst(s[0], s[1], s[2], 4); w.score += 100; }
            else if (d < 1.6f) { hurt(s[0], s[1], s[2]); s[3] = time; }
        }
        for (float[] s : isles) {                                               // un tronco di prato in cima e un cono di roccia che scende a punta
            float dx = x - s[0], dz = z - s[2], k = s[4] == 12f ? BIG : 1f, dy = y + 0.4f - s[1], d = (float) Math.hypot(dx, dz);
            if (dy > 0.42f * s[3] * k + 0.3f || d > (dy >= 0f ? s[3] : s[3] * Math.max(0f, 1f + dy / (1.85f * k * s[3]))) + 0.4f) continue;
            if (Math.abs(dx) > s[3] * 0.5f) { vx = Math.signum(dx) * 9f; ox += Math.signum(dx) * 14f * dt; } else { float up = dy > -0.5f * s[3] * k ? 1f : -1f; vy = up * 9f; oy += up * 14f * dt; }
            hurt(x, y, z + 0.6f);
        }
        for (float[] q : meteors) {
            float[] p = meteor(q, z);
            if (Math.abs(p[2] - z) < 1.6f && Math.hypot(p[0] - x, p[1] - y - 0.5f) < 1.5f) hurt(p[0], p[1], p[2]);
        }
        if (!w.coinOwned && Math.abs(z - coin[2]) < 1.6f && Math.hypot(x - coin[0], y + 0.5f - coin[1]) < 2.3f) { w.miniCoin(); burst(coin[0], coin[1], coin[2] + 1f, 5); }
        if (z >= LEN && endT < 0f) { endT = 0f; for (int i = 0; i < 6; i++) burst(px(LEN) + 6f * (rnd.nextFloat() - 0.5f), py(LEN) + 6f * (rnd.nextFloat() - 0.5f), LEN + 6f + 4f * i, 5); }
        put();
        if (endT >= 0f && (endT += dt) > 1.0f) { if (taken >= GOAL) w.miniWin(); else w.miniLose(); }
    }

    /** Verso il punto indicato dalla levetta: svelto, senza oltrepassarlo e senza strappi. */
    private static float follow(float p, float v, float to, float dt) {
        final float k = 9.5f; float a = k * k * (to - p) - 2f * k * v;
        return clamp(v + a * dt, -19f, 19f);
    }

    /** Dov'è la meteora quando il robot è a z: viene incontro lungo la sua corsia, che segue le curve della strada. */
    static float[] meteor(float[] q, float z) { float mz = q[2] + METEOR_K * (q[2] - z); return new float[] {px(mz) + q[0], py(mz) + q[1], mz}; }

    private void hurt(float ax, float ay, float az) {
        if (w.invuln > 0f) return;
        hitT = 0f; burst(ax, ay, az, 1); w.miniHurt();
    }

    /** Niente salto: qui basta la levetta. */
    @Override public boolean jumps() { return false; }

    @Override public String[] rules() { return new String[] {"Punta la levetta dove vuoi andare: se la lasci, torni in mezzo alla strada.", "Passa dentro ad almeno " + GOAL + " anelli. Le gemme sono più in fuori: levetta a fondo.", "Le meteore arrivano di fronte: le faville dicono dove. Spostati da un'altra parte."}; }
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
