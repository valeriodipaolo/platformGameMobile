package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;
import com.valeriodipaolo.platformgame.core.Painter;

import java.util.ArrayList;
import java.util.List;

/**
 * Gara di slitte (inverno): una discesa sola, dalla cima al paese in fondo alla valle (una slitta non ha motore: la pista scende sempre, a tratti ripida, e
 * più è ripida più si corre), contro tre pinguini, e il livello è superato solo arrivando primi. La slitta va da sé, si sterza. Nelle casse ci
 * sono le gemme, e si prendono tutte in una corsa sola: quelle a terra stanno in fila sulla traiettoria buona, quelle sospese si raggiungono solo in volo,
 * dalle rampe. Danno la spinta le frecce azzurre (passandoci sopra) e le girandole (con una giravolta lì accanto). Massi e pupazzi di neve frenano.
 * Il gettone è sopra il bordo della pista, e ci si arriva solo dalla rampa piccola a ridosso del margine, dietro l'abete.
 */
public final class MiniRace extends Mini3 {
    static final float LEN = 1500f, HW = 5.2f;
    static final int BOOST = 0, RAMP = 1, CRATE = 2, ROCK = 3, SNOWMAN = 4, SMALL_RAMP = 5, PINWHEEL = 6;
    static final float RAMP_L = 4.2f, RAMP_H = 1.35f, COUNT = 3.2f;
    private static final float CRUISE = 15.5f, PUSH = 6.5f;

    /** Una slitta: posizione lungo la pista e di traverso, velocità, quota sopra la neve. */
    static final class Sled {
        final int kind;                                                  // 0 il robot, 1..3 i pinguini
        float z, lat, v, vlat, h, vh, boost, stun, stunAngle, shield, goal, base, plan;
        int place;                                                        // posto all'arrivo, 0 = ancora in gara
        boolean ground = true;
        final Enemy3 bird = new Enemy3(0, 0, true, 0, 0);
        Sled(int kind) { this.kind = kind; }
    }

    final Sled[] sleds = new Sled[4];
    final Sled me;
    /** Cose sulla pista {tipo, z, di traverso, quando è stata rotta o usata (-1 = mai), quota sopra la neve}. */
    final List<float[]> things = new ArrayList<float[]>();
    final float[] coin = new float[3];
    int arrived, total;
    float endT = -1f, hitT = 9f;
    private RaceScene scene;

    MiniRace(World3D w) {
        super(w);
        float[] lat = {-1.3f, 1.3f, -3.6f, 3.6f}, base = {0f, 15.4f, 16.0f, 16.6f};
        for (int i = 0; i < 4; i++) { Sled s = sleds[i] = new Sled(i); s.lat = s.goal = lat[i]; s.z = i == 0 ? 0f : 1.5f; s.base = base[i]; }
        me = sleds[0];
        course();
        w.gemTotal = total;
    }

    // ------------------------------------------------------------------ la pista

    static float cx(float z) { return smooth(z / 90f) * (15f * (float) Math.sin(z * 0.0113f) + 8.5f * (float) Math.sin(z * 0.0231f + 1.1f)); }
    /** Pendenza media, e i muri: tratti dove la pista scende di altri {metri} in {lunghezza} a partire da z. */
    static final float SLOPE = 0.19f;
    static final float[][] STEEP = {{158, 42, 7.5f}, {438, 44, 7f}, {560, 44, 8.5f}, {776, 56, 10f}, {990, 54, 11f}, {1196, 50, 9f}, {1286, 44, 9f}, {1410, 60, 13f}};
    /** Una rampa dolce: 0 fino a 0, poi sale fino ad avere pendenza 1 dopo l metri. */
    private static float ease(float z, float l) { if (z <= 0f) return 0f; if (z >= l) return z - l / 2f; float u = z / l; return l * (u * u * u - u * u * u * u / 2f); }
    /** Quota della pista: dal cancelletto in cima (piano, se no le slitte partirebbero da sole) scende sempre, e spiana solo dopo il traguardo. */
    static float cy(float z) {
        float in = smooth(z / 220f) * (1f - smooth((z - LEN + 220f) / 220f)), y = -SLOPE * (ease(z - 5f, 26f) - ease(z - LEN - 6f, 46f));
        for (float[] s : STEEP) y -= s[2] * smooth((z - s[0]) / s[1]);
        return y + in * (1.7f * (float) Math.sin(z * 0.0205f) + 2.3f * (float) Math.sin(z * 0.0131f + 0.7f));
    }
    /** Quanto scende la pista lì (metri per metro). */
    static float slope(float z) { return (cy(z - 1f) - cy(z + 1f)) / 2f; }
    /** Quota della neve: la pista è una conca, coi bordi rialzati. */
    static float ground(float z, float lat) { float t = Math.max(0f, Math.abs(lat) - 4.4f); return cy(z) + 0.30f * t * t; }

    private void put(int type, float z, float lat) { things.add(new float[] {type, z, lat, -1f, 0f}); }
    private void crate(float z, float lat, float up) { things.add(new float[] {CRATE, z, lat, -1f, up}); total++; }
    /** Una fila di casse a terra: n, una ogni gap metri, dalla corsia a alla b. */
    private void file(float z, int n, float gap, float a, float b) { for (int i = 0; i < n; i++) crate(z + i * gap, n == 1 ? a : a + (b - a) * i / (n - 1), 0f); }
    /** Rampa con tre casse sospese sulla parabola del salto: ci si passa dentro sia andando piano sia con la spinta, e da terra non ci si arriva. */
    private void leap(float z, float lat) { put(RAMP, z, lat); crate(z + RAMP_L + 3f, lat, 2.8f); crate(z + RAMP_L + 7f, lat, 3.2f); crate(z + RAMP_L + 11f, lat, 3.0f); }

    private void course() {
        put(BOOST, 70, 0); file(100, 4, 8, 0f, 2.2f); put(PINWHEEL, 148, 1.5f); put(BOOST, 176, 0f);
        leap(205, 0);
        put(ROCK, 252, -3f); put(ROCK, 252, 3f); put(BOOST, 257, 0); file(286, 3, 8, -1.4f, -3f); put(PINWHEEL, 326, -2.2f); put(ROCK, 346, 1f);
        leap(376, -2.7f); put(BOOST, 416, -1.5f);
        for (int i = 0; i < 3; i++) { float sd = i % 2 == 0 ? 1f : -1f; put(SNOWMAN, 445 + i * 30, -1.7f * sd); crate(445 + i * 30, 1.6f * sd, 0f); }
        put(PINWHEEL, 530, 1.4f); file(562, 4, 8, 2.6f, -0.4f); put(BOOST, 607, -1.4f);
        put(ROCK, 642, 2.8f); put(ROCK, 642, 0f); leap(640, -2.6f); put(PINWHEEL, 692, -0.6f);
        put(ROCK, 726, -3f); put(ROCK, 726, -0.2f); file(726, 2, 9, 2.2f, 2.8f); put(BOOST, 762, 1.5f);
        put(SNOWMAN, 792, 2.6f); file(792, 3, 8, -1.2f, -2.8f);
        put(SMALL_RAMP, 846, -4.55f); put(SNOWMAN, 850, 1.2f); put(BOOST, 862, 2.8f);
        coin[0] = 864.5f; coin[1] = -5.6f; coin[2] = 0f;
        leap(905, 0); put(ROCK, 947, -2.8f); put(ROCK, 947, 2.8f); put(PINWHEEL, 953, 0);
        for (int i = 0; i < 5; i++) crate(986 + i * 12, 2.4f * (float) Math.sin(i * 1.1f), 0f);
        put(BOOST, 1062, -1f); put(SNOWMAN, 1092, -3f); put(SNOWMAN, 1092, -0.2f); put(SNOWMAN, 1092, 3.2f); crate(1092, 1.5f, 0f); put(PINWHEEL, 1108, 1.7f);
        leap(1137, 2.2f); put(ROCK, 1140, -1.6f); put(BOOST, 1182, 2f);
        put(ROCK, 1208, 2.6f); crate(1208, 0.2f, 0f); put(ROCK, 1225, -0.8f); crate(1225, 1.6f, 0f); put(ROCK, 1242, -3f); crate(1242, 0f, 0f); put(PINWHEEL, 1266, 0.6f);
        file(1292, 3, 8, -0.6f, -2.2f); leap(1335, -1.5f); put(SNOWMAN, 1340, 2.6f);
        put(PINWHEEL, 1380, 0f); put(ROCK, 1402, -0.8f); crate(1402, 1.8f, 0f); put(BOOST, 1416, 1.6f); put(BOOST, 1452, 0);
    }

    // ------------------------------------------------------------------ la corsa

    boolean go() { return clock > COUNT; }

    @Override void idle(float dt) {
        if (w.state == World3D.WON) for (Sled s : sleds) coast(s, dt);
        put();
    }

    private void put() { w.pz = me.z; w.px = me.lat; w.py = me.h; w.vz = me.v; w.vx = me.vlat; }

    @Override void step(float dt) {
        hitT += dt;
        if (!go()) { put(); return; }
        for (Sled s : sleds) {
            if (s.place > 0) { coast(s, dt); continue; }
            s.shield -= dt;
            float to;
            if (s == me) {
                to = joyX * 7.6f;
                if (jumpHit && s.ground) { s.vh = 6.6f; s.ground = false; }
            } else { drive(s, dt); to = clamp((s.goal - s.lat) * 3.2f, -5.5f, 5.5f); }
            if (s.stun > 0f) { s.stun -= dt; to *= 0.25f; s.stunAngle += 11f * dt; if (s.stun <= 0f) { s.stunAngle = 0f; s.shield = 2.2f; } }
            s.vlat += clamp(to - s.vlat, -46f * dt, 46f * dt);
            s.lat = clamp(s.lat + s.vlat * dt, -HW, HW);
            if (Math.abs(s.lat) >= HW) s.vlat = 0f;
            if (s.boost > 0f) s.boost -= dt;
            float top = s.stun > 0f ? 5.5f : (s == me ? CRUISE : pace(s)) + (s.boost > 0f ? PUSH : 0f) + clamp((slope(s.z) - SLOPE) * 9f, -1.2f, 2.6f);      // la spinta è solo la discesa: dove è ripido si corre di più
            s.v += clamp(top - s.v, -16f * dt, (s.boost > 0f ? 26f : 8f) * dt);
            s.z += s.v * dt;
            if (!s.ground) { s.vh -= 20f * dt; s.h += s.vh * dt; if (s.h <= 0f) { s.h = 0f; s.vh = 0f; s.ground = true; } }
            touch(s);
            if (s.z >= LEN) { s.place = ++arrived; if (s == me) finish(); }
        }
        for (int i = 0; i < 4; i++) for (int j = i + 1; j < 4; j++) bump(sleds[i], sleds[j]);
        if (!w.coinOwned && Math.abs(me.z - coin[0]) < 1.3f && Math.abs(me.lat - coin[1]) < 1.5f && me.h > 0.7f) { w.miniCoin(); burst(cx(me.z) + coin[1], ground(me.z, coin[1]) + 2f, me.z, 5); }
        put();
        if (endT >= 0f && (endT += dt) > 2.4f) { if (me.place == 1) w.miniWin(); else w.miniLose(); }
    }

    private void finish() {
        endT = 0f;
        if (me.place == 1) w.showToast("PRIMO!"); else w.showToast(me.place + "° posto");
    }

    /** Dopo il traguardo si scivola ancora un po' e ci si ferma. */
    private void coast(Sled s, float dt) { s.v = Math.max(0f, s.v - 7f * dt); s.z += s.v * dt; s.lat += (s.goal - s.lat) * 0.4f * dt; if (!s.ground) { s.vh -= 20f * dt; s.h = Math.max(0f, s.h + s.vh * dt); s.ground = s.h <= 0f; } }

    /** Un pinguino molto avanti rallenta, molto indietro si sbriga: la gara resta viva fino in fondo. */
    private float pace(Sled s) { float d = s.z - me.z; return s.base + (d > 6f ? -Math.min(2.6f, (d - 6f) * 0.10f) : d < -8f ? Math.min(2.0f, (-8f - d) * 0.09f) : 0f); }

    int rank() { if (me.place > 0) return me.place; int r = 1; for (Sled s : sleds) if (s != me && (s.place > 0 || s.z > me.z)) r++; return r; }

    /** Dove punta un pinguino: scansa quello che ha davanti, e se c'è una spinta vicina ogni tanto ci va. */
    private void drive(Sled s, float dt) {
        if ((s.plan -= dt) > 0f) return;
        s.plan = 0.22f + 0.2f * rnd.nextFloat();
        float best = s.goal + 0.8f * (rnd.nextFloat() - 0.5f);
        for (float[] t : things) {
            if (t[3] >= 0f || t[1] < s.z + 3f || t[1] > s.z + 34f) continue;
            int k = (int) t[0];
            if (k == BOOST && hash((int) t[1] * 7 + s.kind) < 0.42f && Math.abs(t[2] - s.lat) < 4f) { best = t[2]; break; }
        }
        for (int pass = 0; pass < 3; pass++) for (float[] t : things) {
            if (t[3] >= 0f || t[0] == BOOST || t[0] == RAMP || t[0] == SMALL_RAMP || t[4] > 0f || t[1] < s.z + 1f || t[1] > s.z + 24f) continue;
            float d = best - t[2];
            if (Math.abs(d) < 1.5f) best = t[2] + (d >= 0f && t[2] < HW - 1.8f || t[2] < -HW + 1.8f ? 1.65f : -1.65f);
        }
        s.goal = clamp(best, -HW + 0.5f, HW - 0.5f);
    }

    private void stun(Sled s, float t) { if (s.shield > 0f) return; s.stun = t; s.stunAngle = 0f; s.boost = 0f; if (s == me) { hitT = 0f; w.shake = 0.5f; } }

    private void touch(Sled s) {
        for (float[] t : things) {
            float dz = t[1] - s.z;
            if (dz > 3f || dz < -RAMP_L - 1f || t[3] >= 0f || t[0] == CRATE && s != me) continue;      // le casse sono del robot: i pinguini le scansano
            int k = (int) t[0];
            float dl = Math.abs(t[2] - s.lat);
            if (k == BOOST) { if (dl < 1.35f && Math.abs(dz) < 2.4f && s.h < 0.4f && s.boost < 1.1f) { s.boost = 1.25f; if (s == me) burst(cx(s.z) + s.lat, ground(s.z, s.lat) + 0.6f, s.z, 0); } }
            else if (k == RAMP || k == SMALL_RAMP) {                        // la rampa va da t[1] a t[1] + RAMP_L e alza chi ci passa
                float u = (s.z - t[1]) / RAMP_L, hw = k == RAMP ? 1.7f : 0.95f;
                if (u < 0f || dl > hw) continue;
                if (u <= 1f) { float y = RAMP_H * u; if (s.h <= y + 0.05f) { s.h = y; s.ground = false; s.vh = 6.4f + 0.12f * s.v; } }
            } else if (k == PINWHEEL) {                                      // la girandola: girandole accanto parte anche lei, e il vento spinge
                if (s != me || !spinning() || dl > 1.9f || dz > 1.8f || dz < -1.4f || s.h > 1.6f) continue;
                t[3] = time; s.boost = 1.35f; w.shake = Math.max(w.shake, 0.15f); burst(cx(t[1]) + t[2], ground(t[1], t[2]) + 1.4f, t[1], 0); burst(cx(t[1]) + t[2], ground(t[1], t[2]) + 1.4f, t[1], 5);
            } else if (k == CRATE) {                                         // toccarla basta: si rompe e la gemma è del robot
                if (dl > 1.25f || Math.abs(dz) > 0.95f || s.h > t[4] + 1f || s.h + 1.55f < t[4]) continue;
                t[3] = time; float gx = cx(t[1]) + t[2], gy = ground(t[1], t[2]) + t[4] + 0.6f;
                burst(gx, gy, t[1], 2); gem(gx, gy + 0.3f, t[1], 6);
            } else {
                boolean spin = s == me && spinning();
                float r = k == ROCK ? 1.15f : 0.95f;
                if (dl > r + (spin && k == SNOWMAN ? 0.55f : 0f) || Math.abs(dz) > 0.95f || s.h > (k == SNOWMAN ? 1.7f : 0.95f)) continue;
                burst(cx(t[1]) + t[2], ground(t[1], t[2]) + 0.6f, t[1], k == SNOWMAN ? 3 : 1);
                if (k == SNOWMAN) t[3] = time;
                if (s == me) w.shake = Math.max(w.shake, 0.25f);
                if (spin && k == SNOWMAN) continue;
                stun(s, k == ROCK ? 0.95f : 0.8f); s.vlat = (s.lat >= t[2] ? 1f : -1f) * 6f;
                if (k == ROCK) { s.v = 4f; s.shield = Math.max(s.shield, s.stun > 0f ? 0f : s.shield); s.lat = clamp(t[2] + (s.lat >= t[2] ? 1f : -1f) * (r + 0.05f), -HW, HW); }
            }
        }
    }

    private void bump(Sled a, Sled b) {
        float dz = b.z - a.z, dl = b.lat - a.lat;
        if (Math.abs(a.h - b.h) > 0.9f || a.place > 0 || b.place > 0) return;
        if (a == me && spinning() && Math.abs(dz) < 2.3f && Math.abs(dl) < 2.1f && b.stun <= 0f && b.shield <= 0f) {
            stun(b, 1.15f); b.vlat = Math.signum(dl == 0f ? 1f : dl) * 7f; burst(cx(b.z) + b.lat, ground(b.z, b.lat) + 0.9f, b.z, 1); return;
        }
        if (Math.abs(dz) > 1.55f || Math.abs(dl) > 0.98f) return;
        float push = (0.98f - Math.abs(dl)) * 0.5f, sg = dl >= 0f ? 1f : -1f;
        a.lat = clamp(a.lat - sg * push, -HW, HW); b.lat = clamp(b.lat + sg * push, -HW, HW);
        a.vlat = Math.min(a.vlat * sg, -1.2f) * sg; b.vlat = Math.max(b.vlat * sg, 1.2f) * sg;
    }

    // ------------------------------------------------------------------ schermo

    @Override public boolean steers() { return true; }
    @Override public String[] rules() { return new String[] {"Arriva primo per superare il livello.", "Nelle casse ci sono le gemme: quelle sospese, dalle rampe.", "Frecce azzurre: spinta. Girandole: spinta se ci giri accanto.", "La giravolta manda in testacoda anche gli avversari."}; }
    @Override public String status() { return rank() + "° DI 4"; }
    @Override public String summary() { return (me.place == 1 ? "Primo!   " : "Per superare il livello devi arrivare primo   ") + "Gemme: " + w.gems + "/" + total; }
    @Override public String lostText() { return "SEI ARRIVATO " + me.place + "°"; }

    static final int[] COLOR = {0xFFFFFFFF, 0xFFE53935, 0xFFFFC107, 0xFF43A047};

    @Override public void hud(Painter p, float sw, float sh) {
        float s = sh / 12f, bw = 7f * s, x = sw / 2 - bw / 2, y = 1.55f * s;
        p.rect(x, y, bw, 0.14f * s, 0x90102030); p.rect(x + bw - 0.05f * s, y - 0.13f * s, 0.1f * s, 0.4f * s, 0xFFFFFFFF);
        for (int i = 3; i >= 0; i--) { float u = clamp(sleds[i].z / LEN, 0f, 1f), k = (i == 0 ? 0.42f : 0.3f) * s, yy = y + (i == 0 ? 0.07f : -0.26f) * s; p.rect(x + bw * u - k / 2 - 0.03f * s, yy - k / 2 - 0.03f * s, k + 0.06f * s, k + 0.06f * s, 0xFF000000); p.rect(x + bw * u - k / 2, yy - k / 2, k, k, i == 0 ? 0xFF42A5F5 : COLOR[i]); }
        if (!waiting && clock < COUNT + 0.8f) {
            int n = (int) Math.ceil(COUNT - 0.2f - clock);
            float f = 1f - ((COUNT - 0.2f - clock) % 1f + 1f) % 1f;
            p.text(n > 0 ? Integer.toString(n) : "VIA!", sw / 2, 6f * s, (2.6f - 0.8f * Math.min(1f, f * 2f)) * s, Painter.ALIGN_CENTER, n > 0 ? 0xFFFFE082 : 0xFF69F0AE);
        }
    }

    /** Riprovando si tiene la scena già costruita: la pista è la stessa. */
    @Override void adopt(Mini3 old) { if (old instanceof MiniRace && ((MiniRace) old).scene != null) { scene = ((MiniRace) old).scene; scene.play(this); } }

    @Override void render(Gfx3D g, float aspect) { if (scene == null) { scene = new RaceScene(); scene.play(this); } scene.render(g, aspect); }
}
