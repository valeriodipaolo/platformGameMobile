package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Arrampicata (montagna): la parete scorre verso il basso, piano se si aspetta e in fretta se si sale, e si va su di appoggio in appoggio. Ci sono le mensole di roccia, le assi che cedono, le cabine che
 * vanno e vengono; dall'alto cadono sassi (con l'avviso) e di traverso passano i gracchi. Il livello è superato in vetta. Le gemme stanno sopra gli appoggi, quasi sempre un po' fuori strada. Il gettone è
 * in una delle tane buie sul bordo della parete: ci si deve entrare.
 */
final class MiniClimb extends Mini {
    /** Quota della vetta (righe), gemme sparse lungo la salita. */
    static final int TOP = 220, GEMS = 50;
    static final int ROCK = 0, PLANK = 1, CABIN = 2, SNOW = 3;
    /** Appoggi: {x, riga sullo schermo, larghezza, tipo, x di partenza, ampiezza, fase, secondi da quando ci si è saliti (-1 mai)}. Lo stesso indice di level.movers. */
    final List<float[]> holds = new ArrayList<float[]>();
    /** Gemme {x, y}, sassi {x, y, velocità, avviso, rotazione}, gracchi {x, y, verso}, tane {x, y, da che parte}. */
    final List<float[]> gems = new ArrayList<float[]>(), rocks = new ArrayList<float[]>(), birds = new ArrayList<float[]>(), dens = new ArrayList<float[]>();
    /** Quanto si è saliti (righe). */
    float up, speed;
    private float lastX, lastY, nextRock = 6f, nextBird = 11f, nextDen = 34f;
    private int laid, kinds;
    boolean done;

    MiniClimb(Game g) { super(g, 22, 13); }

    @Override Level level() {
        Level l = new Level(W, ROWS + 4); l.id = "l85"; l.theme = 9; l.startX = (X0 + X1) / 2f - 0.3f; l.startY = G - 1.25f; l.flagX = -50; l.flagBaseY = G;
        holds.clear(); gems.clear(); rocks.clear(); birds.clear(); dens.clear(); up = 0f; laid = 0; kinds = 0; done = false; nextRock = 6f; nextBird = 11f; nextDen = 34f;
        hold(l, X0, G, X1 - X0, ROCK, 0f); lastX = (X0 + X1) / 2f; lastY = G;
        while (lastY > -5f) next(l);
        return l;
    }
    @Override int goal() { return GEMS; }
    @Override int icon() { return Img.GEM; }
    @Override String status() { return "QUOTA " + (int) Math.min(TOP, up) + "/" + TOP; }
    @Override String summary() { return "Quota: " + (int) Math.min(TOP, up) + "/" + TOP + "   Gemme: " + g.gems + "/" + g.gemTotal; }
    @Override String[] rules() { return new String[] {"Sali di appoggio in appoggio fino in vetta.", "Le assi cedono dopo un attimo: non fermarti.", "Dall'alto cadono sassi: il punto esclamativo dice dove.", "Se esci dal fondo dello schermo perdi una vita."}; }

    private void hold(Level l, float x, float y, float w, int kind, float amp) { holds.add(new float[] {x, y, w, kind, x, amp, rnd.nextFloat() * 6f, -1f}); l.movers.add(new float[] {Sky2D.FREE, x, y, w, 0, 0, 0, 0, 0}); }

    /** L'appoggio dopo: sempre a un salto singolo dal precedente, una volta di qua e una di là. */
    private void next(Level l) {
        float h = up - (lastY - G), hard = Math.min(1f, h / TOP), dy = 2.7f + 0.9f * hard * rnd.nextFloat() + 0.3f * rnd.nextFloat();
        float w = 3.6f - 1.1f * hard + 0.8f * rnd.nextFloat(), side = lastX < X0 + 5f ? 1f : lastX > X1 - 5f ? -1f : rnd.nextBoolean() ? 1f : -1f, dx = side * (2.6f + 2.4f * rnd.nextFloat());
        float cx = Math.max(X0 + w / 2 + 0.6f, Math.min(X1 - w / 2 - 0.6f, lastX + dx)); int kind = ROCK; laid++;
        if (h > 12f && laid % 4 == 2) kind = PLANK; else if (h > 34f && laid % 5 == 3) kind = CABIN; if (kind == ROCK && h > 140f) kind = SNOW;
        if (h > TOP - 6f) { w = X1 - X0; cx = (X0 + X1) / 2f; kind = SNOW; dy = 3.2f; }
        lastY -= dy; lastX = cx; hold(l, cx - w / 2, lastY, w, kind, kind == CABIN ? 1.3f : 0f);
        if (h > TOP - 6f) { lastY = -1e6f; return; }
        // le gemme: una sopra l'appoggio ogni tanto; un'altra di lato, su un appoggio suo, per chi vuole allungare la strada
        if (kinds < GEMS && h > 2f) {
            float need = GEMS * Math.min(1f, (h + 6f) / (TOP - 16f));
            if (kinds < need) { gems.add(new float[] {cx + (rnd.nextFloat() - 0.5f) * (w - 1.4f), lastY - 0.75f}); kinds++; }
            if (kinds < need - 0.4f) {
                float ox = cx < (X0 + X1) / 2f ? cx + 6.4f : cx - 6.4f, oy = lastY - 0.4f; hold(l, ox - 1.1f, oy, 2.2f, h > 140f ? SNOW : ROCK, 0f); gems.add(new float[] {ox, oy - 0.75f}); kinds++;
            }
        }
        if (h > nextDen) { nextDen += 38f; float sd = rnd.nextBoolean() ? 1f : -1f, x = sd > 0 ? X1 - 0.2f : X0 + 0.2f, y = lastY - 0.2f; hold(l, sd > 0 ? X1 - 2.4f : X0 - 0.2f, y, 2.6f, ROCK, 0f); dens.add(new float[] {x, y, sd}); }
    }

    @Override void again() {                                             // si riparte da una mensola in mezzo, larga
        rocks.clear(); birds.clear(); Level l = g.level;
        for (float[] q : holds) if (Math.abs(q[1] - G) < 1.6f && q[2] < 12f) q[1] = 60f;
        hold(l, g.player.x - 2.2f, g.player.y + g.player.h + 0.05f, 5f, up > 140f ? SNOW : ROCK, 0f); holds.get(holds.size() - 1)[7] = -2f; sync();
    }

    private void sync() { for (int i = 0; i < holds.size(); i++) { float[] q = holds.get(i), m = g.level.movers.get(i); m[1] = q[0]; m[2] = q[1]; } if (g.moverPos.length != holds.size() * 2) g.regrow(); }

    @Override void step(float dt) {
        clampPlayer(); Body b = g.player;
        // la parete scende: piano quando si sta in basso, svelta quando si è in alto
        float feet = b.y + b.h, want = done ? 0f : up < 0.5f && feet > G - 1f ? 0f : 0.45f + 0.5f * Math.min(1f, up / TOP) + Math.max(0f, 7.4f - feet) * 1.9f;
        speed += (want - speed) * Math.min(1f, 5f * dt); float dy = speed * dt; up += dy; lastY += dy;
        for (float[] q : holds) {
            q[1] += dy; if (q[3] == CABIN) q[0] = q[4] + q[5] * (float) Math.sin(clock * 1.5f + q[6]);
            if (q[3] == PLANK && q[7] >= 0f) { q[7] += dt; if (q[7] > 0.75f) q[1] += (q[7] - 0.75f) * 26f * dt; }
        }
        if (g.ride >= 0 && g.ride < holds.size()) { float[] q = holds.get(g.ride); if (q[3] == PLANK && q[7] < 0f) q[7] = 0f; }
        for (float[] q : gems) q[1] += dy; for (float[] q : dens) q[1] += dy;
        while (lastY > -5f) next(g.level);
        for (int i = gems.size() - 1; i >= 0; i--) { float[] q = gems.get(i); if (Math.abs(q[0] - cx()) < 0.85f && q[1] > b.y - 0.4f && q[1] < feet + 0.2f) { gems.remove(i); g.fx(q[0], q[1], Game.FX_GEM); g.count(1); } }
        for (float[] q : dens) if (!g.coinOwned && Math.abs(q[0] - cx()) < 1.0f && Math.abs(q[1] - feet) < 0.6f && b.onGround) { g.fx(q[0] - q[2] * 0.6f, q[1] - 0.8f, Game.FX_COIN); g.gotCoin(); }
        if (up > 14f && !done && up < TOP - 8f) {
            if ((nextRock -= dt) < 0f) { nextRock = 4.2f - 2.0f * up / TOP + rnd.nextFloat(); rocks.add(new float[] {Math.max(X0 + 0.8f, Math.min(X1 - 0.8f, cx() + (rnd.nextFloat() - 0.5f) * 5f)), -1f, 0f, 1.1f, 0f}); }
            if (up > 40f && (nextBird -= dt) < 0f) { nextBird = 8f + 3f * rnd.nextFloat(); float d = rnd.nextBoolean() ? 1f : -1f; birds.add(new float[] {d > 0 ? X0 - 3f : X1 + 3f, 3.2f + 3.4f * rnd.nextFloat(), d}); }
        }
        for (int i = rocks.size() - 1; i >= 0; i--) {
            float[] q = rocks.get(i); if (q[3] > 0f) { q[3] -= dt; continue; }
            q[2] = Math.min(13f, q[2] + 24f * dt); q[1] += q[2] * dt; q[4] += 260f * dt;
            if (Math.abs(q[0] - cx()) < 0.72f && q[1] > b.y - 0.35f && q[1] < feet) { g.fx(q[0], q[1], Game.FX_DUD); g.hurtFrom(q[0], q[1]); rocks.remove(i); continue; }
            if (q[1] > ROWS + 2f) rocks.remove(i);
        }
        for (int i = birds.size() - 1; i >= 0; i--) {
            float[] q = birds.get(i); q[0] += q[2] * 4.6f * dt; q[1] += dy * 0.6f;
            if (Math.abs(q[0] - cx()) < 0.85f && q[1] > b.y - 0.3f && q[1] < feet + 0.25f) {
                if (b.vy > 1f && feet < q[1] + 0.45f || g.spinning()) { g.fx(q[0], q[1], Game.FX_STOMP); b.vy = -17f; birds.remove(i); continue; }
                g.hurtFrom(q[0], q[1]);
            }
            if (q[0] < X0 - 5f || q[0] > X1 + 5f) birds.remove(i);
        }
        if (up >= TOP - 1f && !done && b.onGround && g.ride >= 0 && holds.get(g.ride)[2] > 12f) { done = true; up = TOP; g.level.flagBaseY = (int) Math.floor(feet + 0.02f); g.win(); }
        sync();
        if (b.y > ROWS + 0.5f && g.state == Game.PLAYING) g.die();
    }

    private int turf(int kind) { return kind == SNOW ? Img.NE_GROUND + 1 : Img.world(9, Img.L_WALLS); }

    @Override void behind(Painter p, float s, float cam) {
        // la parete: roccia grande che scorre, più scura degli appoggi
        float sh = ROWS * s; int img = up > 130f ? Img.NE_GROUND : Img.world(9, Img.L_GROUND); float x0 = X0 - 1.2f, x1 = X1 + 1.2f, t = 4f, off = up % t;
        for (float y = -t + off - 0f; y < ROWS; y += t) for (float x = x0; x < x1 - 0.01f; x += t) {
            float w = Math.min(t, x1 - x), k = 0.4f / 1280f; p.quad(img, 0.25f + k, 0.25f + k, 0.25f + 0.25f * w / t - k, 0.5f - k, Math.round((x - cam) * s), Math.round(y * s), Math.round((x + w - cam) * s), Math.round(y * s), Math.round((y + t) * s) - Math.round(y * s), 1f);
        }
        p.rect((x0 - cam) * s, 0, (x1 - x0) * s, sh, 0x66101C2C);
        for (int i = 0; i < 7; i++) p.rect((x0 - cam) * s, 0, (0.15f + 0.1f * i) * s, sh, 0x18000008);
        for (int i = 0; i < 7; i++) p.rect((x1 - 0.15f - 0.1f * i - cam) * s, 0, (0.15f + 0.1f * i) * s, sh, 0x18000008);
        for (float[] q : dens) p.image(Img.MO_DEN, (q[0] - 1.1f - cam) * s, (q[1] - 2.06f) * s, 2.2f * s, 2.09f * s, q[2] < 0, 1f);
        for (float[] q : holds) {
            if (q[1] < -1.5f || q[1] > ROWS + 1f) continue;
            float jx = q[3] == PLANK && q[7] >= 0f && q[7] < 0.75f ? 0.05f * (float) Math.sin(clock * 80f) : 0f; int n = Math.max(1, Math.round(q[2])); float k = q[2] / n;
            if (q[3] == CABIN) { for (float e : new float[] {0.3f, q[2] - 0.3f}) Renderer.rope(p, Img.FX_ROPE, (q[0] + e - cam) * s, -0.5f * s, (q[0] + e - cam) * s, (q[1] + 0.1f) * s, 0.14f * s); Classic2D.beam(p, Classic2D.LOG, q[0], q[1], q[2], cam, s, (int) (q[4] * 3f)); continue; }
            for (int i = 0; i < n; i++) {
                float xa = Math.round((q[0] + jx + i * k - cam) * s), xb = Math.round((q[0] + jx + (i + 1) * k - cam) * s), ya = Math.round(q[1] * s);
                if (q[3] == PLANK) { p.image(Img.world(9, Img.L_CRUMBLE), xa, ya, xb - xa, k * s, false, 1f); continue; }
                int h = n == 1 ? 3 : i == 0 ? 0 : i == n - 1 ? 2 : 1; p.cell(turf((int) q[3]), h * 4 + (i & 3), 12, 16, 16, xa, ya, xb - xa, s, false);
                p.image(q[3] == SNOW ? Img.NE_GROUND + 3 : Img.world(9, Img.L_FRINGE), xa, ya - 0.24f * s, xb - xa, 0.28f * s, false, 1f);
            }
        }
        for (float[] q : gems) at(p, Img.GEM + (int) (g.time * 9f + q[0] * 3f) % 6, s, cam, q[0], q[1] + 0.05f * (float) Math.sin(g.time * 3f + q[0]), 0.74f, 0.74f, 0f, false, 1f);
        if (up > TOP - 12f) { float y = 1e9f; for (float[] q : holds) if (q[2] > 12f && q[1] < y) y = q[1]; if (y < 1e8f) { p.image(Img.NE_FIR, (X0 + 2f - cam) * s, (y - 3.4f) * s, 2.2f * s, 3.45f * s, false, 1f); p.image(Img.NE_FIR, (X1 - 4.6f - cam) * s, (y - 2.7f) * s, 1.8f * s, 2.75f * s, true, 1f); p.image(Img.FLAG, ((X0 + X1) / 2f - 0.1f - cam) * s, (y - 2.4f) * s, 1.3f * s, 0.85f * s, false, 1f); p.rect(((X0 + X1) / 2f - 0.18f - cam) * s, (y - 2.5f) * s, 0.1f * s, 2.5f * s, 0xFF6A4A2C); } }
    }

    @Override void front(Painter p, float s, float cam) {
        for (float[] q : birds) at(p, Img.world(9, Img.L_FOES) + 5 + (int) (clock * 9f) % 2, s, cam, q[0], q[1], 1.25f, 1.0f, 0f, q[2] > 0, 1f);
        for (float[] q : rocks) if (q[3] > 0f) { if ((int) (clock * 8f) % 3 > 0) { p.rect((q[0] - 0.32f - cam) * s, 0.35f * s, 0.64f * s, 0.95f * s, 0xE0C62828); p.text("!", (q[0] - cam) * s, 1.1f * s, 0.8f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF); } }
        else at(p, up > 140f ? Img.NE_ICICLE : Img.MO_ROCK, s, cam, q[0], q[1], up > 140f ? 0.7f : 1.0f, up > 140f ? 1.15f : 1.0f, up > 140f ? 0f : q[4], false, 1f);
        float h = 6.4f, x = X1 + 1.75f, y0 = 3.2f; p.rect((x - cam) * s, y0 * s, 0.16f * s, h * s, 0x90FFFFFF); float k = Math.min(1f, up / TOP); p.rect((x - 0.12f - cam) * s, (y0 + h * (1f - k)) * s - 0.12f * s, 0.4f * s, 0.24f * s, 0xFFFFC93C); p.image(Img.FLAG, (x + 0.05f - cam) * s, (y0 - 0.75f) * s, 0.8f * s, 0.55f * s, false, 1f);
    }
}
