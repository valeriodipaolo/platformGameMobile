package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;
import com.valeriodipaolo.platformgame.core.Painter;

import java.util.ArrayList;
import java.util.List;

/**
 * Gara di slitte (inverno): una discesa sola contro tre pinguini. La slitta va da sé, si sterza; le frecce azzurre sulla neve danno la spinta, le rampe
 * fanno volare, i massi frenano. Con la giravolta si spaccano le casse (e ogni cassa dà una spintarella) e si manda in testacoda chi sta accanto.
 * La gemma a chi arriva primo; il gettone è sopra il bordo della pista, e ci si arriva solo dalla rampa piccola a ridosso del margine, dietro l'abete.
 */
public final class MiniRace extends Mini3 {
    static final float LEN = 1500f, HW = 5.2f;
    static final int BOOST = 0, RAMP = 1, CRATE = 2, ROCK = 3, SNOWMAN = 4, SMALL_RAMP = 5;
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
    /** Cose sulla pista {tipo, z, di traverso, quando è stata rotta (-1 = intera)}. */
    final List<float[]> things = new ArrayList<float[]>();
    final float[] coin = new float[3];
    int smashed, arrived;
    float endT = -1f, hitT = 9f;
    private final RaceScene scene = new RaceScene(this);

    MiniRace(World3D w) {
        super(w);
        float[] lat = {-1.3f, 1.3f, -3.6f, 3.6f}, base = {0f, 15.8f, 16.4f, 17.0f};
        for (int i = 0; i < 4; i++) { Sled s = sleds[i] = new Sled(i); s.lat = s.goal = lat[i]; s.z = i == 0 ? 0f : 1.5f; s.base = base[i]; }
        me = sleds[0];
        course();
    }

    // ------------------------------------------------------------------ la pista

    static float cx(float z) { return smooth(z / 90f) * (15f * (float) Math.sin(z * 0.0113f) + 8.5f * (float) Math.sin(z * 0.0231f + 1.1f)); }
    static float cy(float z) { return -0.085f * z + smooth(z / 60f) * (2.4f * (float) Math.sin(z * 0.0205f) + 3.4f * (float) Math.sin(z * 0.0131f + 0.7f)); }
    /** Quota della neve: la pista è una conca, coi bordi rialzati. */
    static float ground(float z, float lat) { float t = Math.max(0f, Math.abs(lat) - 4.4f); return cy(z) + 0.30f * t * t; }

    private void put(int type, float z, float lat) { things.add(new float[] {type, z, lat, -1f}); }

    private void course() {
        // disegnata a mano, a quadri di 60 metri: prima le frecce, poi le casse, le rampe, i massi, e alla fine tutto insieme
        put(BOOST, 70, 0); put(BOOST, 110, -2.6f); put(BOOST, 150, 2.6f);
        for (int i = -1; i <= 1; i++) put(CRATE, 190, i * 1.25f); put(BOOST, 215, 0);
        put(RAMP, 250, 0); put(BOOST, 285, 1.6f);
        put(ROCK, 325, -2.4f); put(ROCK, 325, 2.6f); put(BOOST, 332, 0); put(CRATE, 360, -3.4f); put(CRATE, 360, -2.2f); put(BOOST, 375, -2.8f);
        put(ROCK, 405, 0.4f); put(RAMP, 435, -2.7f); put(BOOST, 440, 2.9f);
        for (int i = 0; i < 4; i++) put(SNOWMAN, 480 + i * 17, i % 2 == 0 ? -1.7f : 1.9f); put(BOOST, 556, -1.7f);
        for (int i = -2; i <= 2; i++) put(CRATE, 590, i * 1.25f); put(BOOST, 612, 2.5f); put(BOOST, 612, -2.5f);
        put(ROCK, 650, -3.5f); put(ROCK, 650, -0.8f); put(RAMP, 655, 2.6f); put(BOOST, 700, 2.4f);
        put(ROCK, 735, 3.2f); put(ROCK, 735, 0.6f); put(CRATE, 760, -3f); put(CRATE, 772, -3f); put(CRATE, 784, -3f); put(BOOST, 800, -3f);
        put(SMALL_RAMP, 846, -4.55f); put(SNOWMAN, 850, 1.2f); put(BOOST, 862, 2.8f);
        coin[0] = 864.5f; coin[1] = -5.6f; coin[2] = 0f;
        put(RAMP, 905, 0); put(ROCK, 940, -2.8f); put(ROCK, 940, 2.8f); put(BOOST, 948, 0);
        for (int i = 0; i < 5; i++) { put(CRATE, 985 + i * 11, 3.2f * (float) Math.sin(i * 1.3f)); }
        put(BOOST, 1050, -1f); put(SNOWMAN, 1080, -3f); put(SNOWMAN, 1080, 0f); put(SNOWMAN, 1080, 3f); put(BOOST, 1090, 1.5f);
        put(RAMP, 1125, 2.2f); put(ROCK, 1128, -1.6f); put(BOOST, 1170, 2.2f); put(ROCK, 1200, 2.4f); put(ROCK, 1215, -0.5f); put(ROCK, 1230, -3.2f); put(BOOST, 1238, 2.6f);
        for (int i = -3; i <= 3; i++) if (i != 1) put(CRATE, 1270, i * 1.25f); put(BOOST, 1290, 1.25f);
        put(RAMP, 1325, -1.5f); put(SNOWMAN, 1330, 3f); put(BOOST, 1366, -2f); put(ROCK, 1395, 0f); put(BOOST, 1402, 3f); put(BOOST, 1402, -3f); put(BOOST, 1445, 0);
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
            float top = s.stun > 0f ? 5.5f : (s == me ? CRUISE : pace(s)) + (s.boost > 0f ? PUSH : 0f);
            s.v += clamp(top - s.v, -16f * dt, (s.boost > 0f ? 26f : 8f) * dt);
            s.z += s.v * dt;
            if (!s.ground) { s.vh -= 20f * dt; s.h += s.vh * dt; if (s.h <= 0f) { s.h = 0f; s.vh = 0f; s.ground = true; } }
            touch(s);
            if (s.z >= LEN) { s.place = ++arrived; if (s == me) finish(); }
        }
        for (int i = 0; i < 4; i++) for (int j = i + 1; j < 4; j++) bump(sleds[i], sleds[j]);
        if (!w.coinOwned && Math.abs(me.z - coin[0]) < 1.3f && Math.abs(me.lat - coin[1]) < 1.5f && me.h > 0.7f) { w.miniCoin(); burst(cx(me.z) + coin[1], ground(me.z, coin[1]) + 2f, me.z, 5); }
        w.gems = 5 - rank();
        put();
        if (endT >= 0f && (endT += dt) > 2.4f) w.miniWin();
    }

    private void finish() {
        endT = 0f;
        if (me.place == 1) { w.miniGem(); w.showToast("PRIMO!"); } else w.showToast(me.place + "° posto");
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
            if (t[3] >= 0f || t[0] == BOOST || t[0] == RAMP || t[0] == SMALL_RAMP || t[1] < s.z + 1f || t[1] > s.z + 24f) continue;
            float d = best - t[2];
            if (Math.abs(d) < 1.5f) best = t[2] + (d >= 0f && t[2] < HW - 1.8f || t[2] < -HW + 1.8f ? 1.65f : -1.65f);
        }
        s.goal = clamp(best, -HW + 0.5f, HW - 0.5f);
    }

    private void stun(Sled s, float t) { if (s.shield > 0f) return; s.stun = t; s.stunAngle = 0f; s.boost = 0f; if (s == me) { hitT = 0f; w.shake = 0.5f; } }

    private void touch(Sled s) {
        for (float[] t : things) {
            float dz = t[1] - s.z;
            if (dz > 3f || dz < -RAMP_L - 1f || t[3] >= 0f) continue;
            int k = (int) t[0];
            float dl = Math.abs(t[2] - s.lat);
            if (k == BOOST) { if (dl < 1.35f && Math.abs(dz) < 2.4f && s.h < 0.4f && s.boost < 1.1f) { s.boost = 1.25f; if (s == me) burst(cx(s.z) + s.lat, ground(s.z, s.lat) + 0.6f, s.z, 0); } }
            else if (k == RAMP || k == SMALL_RAMP) {                        // la rampa va da t[1] a t[1] + RAMP_L e alza chi ci passa
                float u = (s.z - t[1]) / RAMP_L, hw = k == RAMP ? 1.7f : 0.95f;
                if (u < 0f || dl > hw) continue;
                if (u <= 1f) { float y = RAMP_H * u; if (s.h <= y + 0.05f) { s.h = y; s.ground = false; s.vh = 6.4f + 0.12f * s.v; } }
            } else {
                boolean spin = s == me && spinning();
                float r = k == ROCK ? 1.15f : k == SNOWMAN ? 0.95f : 1.0f;
                if (dl > r + (spin && k != ROCK ? 0.55f : 0f) || Math.abs(dz) > 0.95f || s.h > (k == SNOWMAN ? 1.7f : 0.95f)) continue;
                burst(cx(t[1]) + t[2], ground(t[1], t[2]) + 0.6f, t[1], k == CRATE ? 2 : k == SNOWMAN ? 3 : 1);
                if (k != ROCK) { t[3] = time; if (Math.abs(s.z - me.z) < 40f) w.shake = Math.max(w.shake, s == me ? 0.25f : 0f); }
                if (spin && k != ROCK) { if (k == CRATE) { s.boost = Math.max(s.boost, 0.5f); smashed++; } }
                else if (k == CRATE) { s.v *= 0.6f; if (s == me) { hitT = 0f; smashed++; } }
                else { stun(s, k == ROCK ? 0.95f : 0.8f); s.vlat = (s.lat >= t[2] ? 1f : -1f) * 6f; if (k == ROCK) { s.v = 4f; s.shield = Math.max(s.shield, s.stun > 0f ? 0f : s.shield); s.lat = clamp(t[2] + (s.lat >= t[2] ? 1f : -1f) * (r + 0.05f), -HW, HW); } }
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
    @Override public String[] rules() { return new String[] {"Arriva primo! Le frecce azzurre danno la spinta.", "La giravolta spacca le casse e fa sbandare gli avversari.", "Occhio ai massi: quelli frenano e basta."}; }
    @Override public String status() { int t = (int) Math.max(0f, clock - COUNT); return "TEMPO " + t / 60 + ":" + (t % 60 < 10 ? "0" : "") + t % 60; }
    @Override public String count() { return rank() + "° di 4"; }
    @Override public int icon() { return Img.S2 + 20; }
    @Override public String summary() { return me.place == 1 ? "Sei arrivato primo!" : "Sei arrivato " + me.place + "° su 4   (la gemma è di chi arriva primo)"; }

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

    @Override void render(Gfx3D g, float aspect) { scene.render(g, aspect); }
}
