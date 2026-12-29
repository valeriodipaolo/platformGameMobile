package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Arrampicata (montagna): la parete scorre verso il basso, piano se si aspetta e in fretta se si sale, e si va su di appoggio in appoggio: mensole di roccia, assi che cedono, casse su cui rimbalzare.
 * Dall'alto cadono massi: prima, nel punto esatto dove passeranno, cadono le pietruzze (nessun segnale scritto: si guarda la parete). Di traverso passano i gracchi, sempre più fitti. Il livello è superato
 * in vetta. Le gemme stanno nelle casse e sopra gli appoggi. Il gettone: ogni tanto, sul bordo della parete, c'è un nido coi suoi ovetti; in uno solo, qualcosa luccica sotto la paglia.
 */
final class MiniClimb extends Mini {
    /** Quota della vetta (righe), gemme sparse lungo la salita. */
    static final int TOP = 380, GEMS = 90;
    static final int ROCK = 0, PLANK = 1, SNOW = 3;
    /** Appoggi: {x, riga sullo schermo, larghezza, tipo, x di partenza, ampiezza, fase, secondi da quando ci si è saliti (-1 mai)}. Lo stesso indice di level.movers. */
    final List<float[]> holds = new ArrayList<float[]>();
    /** Gemme {x, y}, massi {x, y, velocità, secondi di pietruzze, rotazione, rimbalzi, deriva, grandezza}, gracchi {x, y, verso, onda, fase}, nidi {x, y, 1 = quello del gettone}, casse {x, y}. */
    final List<float[]> gems = new ArrayList<float[]>(), rocks = new ArrayList<float[]>(), birds = new ArrayList<float[]>(), nests = new ArrayList<float[]>(), crates = new ArrayList<float[]>(), bits = new ArrayList<float[]>();
    /** Quanto si è saliti (righe). */
    float up, speed;
    private float lastX, lastY, nextRock = 6f, nextBird = 11f, nextNest = 40f;
    private int laid, kinds, nested, prize; private float lastW = 20f;
    boolean done;
    /** Per i controlli: quante gemme (casse comprese) sono state messe. */
    int placed() { return kinds; }

    MiniClimb(Game g) { super(g, 22, 13); }

    @Override Level level() {
        Level l = new Level(W, ROWS + 4); l.id = "l85"; l.theme = 9; l.startX = (X0 + X1) / 2f - 0.3f; l.startY = G - 1.25f; l.flagX = -50; l.flagBaseY = G;
        holds.clear(); gems.clear(); rocks.clear(); birds.clear(); nests.clear(); crates.clear(); bits.clear(); up = 0f; laid = kinds = nested = 0; prize = 2 + rnd.nextInt(4); done = false; nextRock = 2f; nextBird = 2f; nextNest = 40f;
        hold(l, X0, G, X1 - X0, ROCK, 0f); lastX = (X0 + X1) / 2f; lastY = G; lastW = 6f;
        while (lastY > -5f) next(l);
        return l;
    }
    @Override int goal() { return GEMS; }
    @Override int icon() { return Img.GEM; }
    @Override String status() { return "QUOTA " + (int) Math.min(TOP, up) + "/" + TOP; }
    @Override String summary() { return "Quota: " + (int) Math.min(TOP, up) + "/" + TOP + "   Gemme: " + g.gems + "/" + g.gemTotal; }
    @Override String[] rules() { return new String[] {"Sali di appoggio in appoggio fino in vetta.", "Le assi cedono dopo un attimo: non fermarti.", "Dove cadono pietruzze, sta per cadere un masso.", "Se esci dal fondo dello schermo perdi una vita."}; }

    private void hold(Level l, float x, float y, float w, int kind, float amp) { holds.add(new float[] {x, y, w, kind, x, amp, rnd.nextFloat() * 6f, -1f}); l.movers.add(new float[] {Sky2D.FREE, x, y, w, 0, 0, 0, 0, 0}); }

    /** L'appoggio dopo: sempre a un salto singolo dal precedente, una volta di qua e una di là. */
    private void next(Level l) {
        float h = up - (lastY - G), hard = Math.min(1f, h / TOP), dy = 2.7f + 0.9f * hard * rnd.nextFloat() + 0.3f * rnd.nextFloat();
        float w = 3.6f - 1.1f * hard + 0.8f * rnd.nextFloat(), side = lastX < X0 + 5f ? 1f : lastX > X1 - 5f ? -1f : rnd.nextBoolean() ? 1f : -1f, dx = side * (2.6f + 2.4f * rnd.nextFloat());
        float cx = Math.max(X0 + w / 2 + 0.6f, Math.min(X1 - w / 2 - 0.6f, lastX + dx)); int kind = ROCK; laid++; float px = lastX, py = lastY;
        if (h > 12f && laid % 3 == 2) kind = PLANK; if (kind == ROCK && h > SNOWY) kind = SNOW;
        if (h > TOP - 6f) { w = X1 - X0; cx = (X0 + X1) / 2f; kind = SNOW; dy = 3.2f; }
        lastY -= dy; lastX = cx; hold(l, cx - w / 2, lastY, w, kind, 0f);
        if (h > TOP - 6f) { lastY = -1e6f; return; }
        // le gemme: nelle casse (sull'appoggio, impilate, o sospese in mezzo al salto come trampolino) e sopra gli appoggi; un'altra di lato, su un appoggio suo, per chi vuole allungare la strada
        if (kinds < GEMS && h > 2f) {
            float need = GEMS * Math.min(1f, (h + 6f) / (TOP - 16f)), end = cx < px ? cx - w / 2 + 0.55f : cx + w / 2 - 0.55f; boolean solid = kind != PLANK;
            if (kinds < need - 0.5f && laid % 5 < 2 && solid) { crate(end, lastY); crate(end, lastY - 1f); if (kinds < need) crate(end + (cx < px ? 1f : -1f), lastY); }
            else if (kinds < need && laid % 5 == 3) {                 // sospese: nel vuoto fra un appoggio e l'altro (ci si rimbalza), mai sotto l'appoggio dove si batterebbe la testa
                float d = cx < px ? -1f : 1f, a = px + d * lastW / 2f, z = cx - d * w / 2f, gap = (z - a) * d;
                if (gap > 1.3f) { float mx = (a + z) / 2f, my = (py + lastY) / 2f + 0.3f; if (gap > 2.4f) { crate(mx - 0.5f, my); crate(mx + 0.5f, my); } else crate(mx, my); }
                else for (int i = 0; i < 3; i++) crate(cx + d * (w / 2f + 1.6f) + (i - 1) * 1f, lastY - 1.2f);
            }
            else if (kinds < need) { gems.add(new float[] {cx + (rnd.nextFloat() - 0.5f) * (w - 1.4f), lastY - 0.75f}); kinds++; }
            if (kinds < need - 0.4f && laid % 2 == 0) {
                float ox = cx < (X0 + X1) / 2f ? cx + 6.4f : cx - 6.4f, oy = lastY - 0.4f; hold(l, ox - 1.1f, oy, 2.2f, h > SNOWY ? SNOW : ROCK, 0f); if (laid % 4 == 0) crate(ox + (ox > cx ? 0.5f : -0.5f), oy); else { gems.add(new float[] {ox, oy - 0.75f}); kinds++; }
            }
        }
        lastW = w;
        if (h > nextNest) {                                          // un nido sul bordo, su una sporgenza sua, dalla parte opposta all'appoggio
            float sd = cx < (X0 + X1) / 2f ? 1f : -1f, x = sd > 0 ? X1 - 1.3f : X0 + 1.3f, y = lastY - 0.3f; boolean clear = Math.abs(x - cx) > w / 2 + 1.6f; for (float[] q : holds) if (Math.abs(q[1] - y) < 1.8f && q[0] < x + 1.6f && q[0] + q[2] > x - 1.6f) clear = false;
            if (clear) { float d = Math.abs(x - cx) - w / 2 - 1.3f; int n = (int) Math.ceil((d - 3.6f) / 5.6f); for (int i = 1; i <= n; i++) hold(l, cx + sd * (w / 2 + (d - 2f * n) / (n + 1) * i + 2f * (i - 1) + 1f) - 1f, y + 0.5f + 0.5f * (i & 1), 2f, h > SNOWY ? SNOW : ROCK, 0f); nextNest += 46f; nested++; hold(l, x - 1.3f, y, 2.6f, h > SNOWY ? SNOW : ROCK, 0f); nests.add(new float[] {x, y, nested == prize ? 1f : 0f}); }
        }
    }
    private static final float SNOWY = 210f;
    /** Cassa col fondo alla quota y, centro x. */
    private void crate(float x, float y) { if (kinds >= GEMS) return; crates.add(new float[] {Math.max(X0 + 0.6f, Math.min(X1 - 0.6f, x)), y - 0.5f}); kinds++; }
    private void open(int i) { float[] q = crates.remove(i); g.fx(q[0], q[1], Game.FX_GEM); g.count(1); for (int k = 0; k < 7; k++) bits.add(new float[] {q[0], q[1], (rnd.nextFloat() - 0.5f) * 9f, -4f - 5f * rnd.nextFloat(), 0f, k % 3}); }

    @Override void again() {                                             // si riparte da una mensola in mezzo, larga
        rocks.clear(); birds.clear(); nextRock = 2.5f; nextBird = 2.5f; Level l = g.level;
        for (float[] q : holds) if (Math.abs(q[1] - G) < 1.6f && q[2] < 12f) q[1] = 60f;
        hold(l, g.player.x - 2.2f, g.player.y + g.player.h + 0.05f, 5f, up > SNOWY ? SNOW : ROCK, 0f); holds.get(holds.size() - 1)[7] = -2f; sync();
    }

    private void sync() { for (int i = 0; i < holds.size(); i++) { float[] q = holds.get(i), m = g.level.movers.get(i); m[1] = q[0]; m[2] = q[1]; } if (g.moverPos.length != holds.size() * 2) g.regrow(); }

    @Override void step(float dt) {
        clampPlayer(); Body b = g.player;
        // la parete scende: piano quando si sta in basso, svelta quando si è in alto
        float feet = b.y + b.h, want = done ? 0f : up < 0.5f && feet > G - 1f ? 0f : 0.45f + 0.5f * Math.min(1f, up / TOP) + Math.max(0f, 7.4f - feet) * 1.9f;
        speed += (want - speed) * Math.min(1f, 5f * dt); float dy = speed * dt; up += dy; lastY += dy;
        for (float[] q : holds) {
            q[1] += dy;
            if (q[3] == PLANK && q[7] >= 0f) { q[7] += dt; if (q[7] > 0.75f) q[1] += (q[7] - 0.75f) * 26f * dt; }
        }
        if (g.ride >= 0 && g.ride < holds.size()) { float[] q = holds.get(g.ride); if (q[3] == PLANK && q[7] < 0f) q[7] = 0f; }
        for (float[] q : gems) q[1] += dy; for (float[] q : nests) q[1] += dy; for (float[] q : crates) q[1] += dy;
        while (lastY > -5f) next(g.level);
        for (int i = gems.size() - 1; i >= 0; i--) { float[] q = gems.get(i); if (Math.abs(q[0] - cx()) < 0.85f && q[1] > b.y - 0.4f && q[1] < feet + 0.2f) { gems.remove(i); g.fx(q[0], q[1], Game.FX_GEM); g.count(1); } }
        for (float[] q : nests) if (q[2] == 1f && !g.coinOwned && Math.abs(q[0] - cx()) < 0.9f && Math.abs(q[1] - feet) < 0.6f && b.onGround) { g.fx(q[0], q[1] - 0.8f, Game.FX_COIN); g.gotCoin(); }
        boxes(dt, b);
        for (int i = bits.size() - 1; i >= 0; i--) { float[] q = bits.get(i); q[4] += dt; q[3] += 30f * dt; q[0] += q[2] * dt; q[1] += q[3] * dt; if (q[4] > 0.7f) bits.remove(i); }
        if (up > 10f && !done && up < TOP - 8f) {
            float k = up / TOP;
            if ((nextRock -= dt) < 0f) {                             // uno alla volta, poi a due e a tre: una scarica
                nextRock = 2.5f - 1.2f * k + 0.7f * rnd.nextFloat(); int n = k > 0.62f && rnd.nextInt(3) == 0 ? 3 : k > 0.25f && rnd.nextInt(2) == 0 ? 2 : 1; float x = cx() + (rnd.nextFloat() - 0.5f) * 3f;
                for (int i = 0; i < n; i++) rocks.add(new float[] {Math.max(X0 + 0.8f, Math.min(X1 - 0.8f, i == 0 ? x : x + (i == 1 ? 1f : -1f) * (3.2f + 2.5f * rnd.nextFloat()))), -1f, 0f, WARN + 0.35f * i, rnd.nextFloat() * 360f, 0f, 0f, 0.85f + 0.35f * rnd.nextFloat()});
            }
            if (up > 24f && (nextBird -= dt) < 0f) {
                nextBird = 3.8f - 1.7f * k + 1.2f * rnd.nextFloat(); float d = rnd.nextBoolean() ? 1f : -1f; int n = k > 0.45f && rnd.nextInt(3) == 0 ? 2 : 1;
                for (int i = 0; i < n; i++) birds.add(new float[] {d > 0 ? X0 - 3f - 2.6f * i : X1 + 3f + 2.6f * i, 2.8f + 4.4f * rnd.nextFloat(), d, rnd.nextInt(3) == 0 ? 1.1f : 0f, rnd.nextFloat() * 6f});
            }
        }
        for (int i = rocks.size() - 1; i >= 0; i--) {
            float[] q = rocks.get(i); if (q[3] > 0f) { q[3] -= dt; continue; }
            float was = q[1]; q[2] = Math.min(14f, q[2] + 26f * dt); q[1] += q[2] * dt; q[0] += q[6] * dt; q[4] += (q[6] < 0 ? -260f : 260f) * dt;
            if (q[5] < 1f && q[2] > 0f) for (float[] h : holds) if (h[2] < 12f && was + 0.4f <= h[1] && q[1] + 0.4f > h[1] && q[0] > h[0] - 0.2f && q[0] < h[0] + h[2] + 0.2f) {      // batte su una mensola, rimbalza verso il bordo più vicino e riprende a cadere
                q[5] = 1f; q[2] = -6.5f; q[6] = q[0] < h[0] + h[2] / 2 ? -2.6f : 2.6f; q[1] = h[1] - 0.4f; for (int k = 0; k < 4; k++) bits.add(new float[] {q[0], q[1] + 0.3f, (rnd.nextFloat() - 0.5f) * 6f, -3f - 3f * rnd.nextFloat(), 0f, 3f}); break;
            }
            for (int k = crates.size() - 1; k >= 0; k--) { float[] c = crates.get(k); if (Math.abs(c[0] - q[0]) < 0.8f && Math.abs(c[1] - q[1]) < 0.8f && q[2] > 0f) { gems.add(new float[] {c[0], c[1]}); for (int m = 0; m < 5; m++) bits.add(new float[] {c[0], c[1], (rnd.nextFloat() - 0.5f) * 8f, -3f - 4f * rnd.nextFloat(), 0f, m % 3}); crates.remove(k); q[2] = Math.max(2f, q[2] * 0.4f); } }      // la cassa si sfascia, la gemma resta lì
            if (Math.abs(q[0] - cx()) < 0.30f + 0.42f * q[7] && q[1] > b.y - 0.35f && q[1] < feet) { g.fx(q[0], q[1], Game.FX_DUD); g.hurtFrom(q[0], q[1]); rocks.remove(i); continue; }
            if (q[1] > ROWS + 2f) rocks.remove(i);
        }
        for (int i = birds.size() - 1; i >= 0; i--) {
            float[] q = birds.get(i); q[4] += 3.4f * dt; q[0] += q[2] * (4.6f + 1.4f * up / TOP) * dt; q[1] += dy * 0.6f + q[3] * 3.4f * (float) Math.cos(q[4]) * dt;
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

    /** Le casse: si rompono rimbalzandoci sopra, di testa o con la giravolta; di fianco sono un muro. */
    private void boxes(float dt, Body b) {
        for (int i = crates.size() - 1; i >= 0; i--) {
            float[] q = crates.get(i); float x0 = q[0] - 0.5f, x1 = q[0] + 0.5f, y0 = q[1] - 0.5f, y1 = q[1] + 0.5f, feet = b.y + b.h;
            if (q[1] > ROWS + 1f) { crates.remove(i); continue; }
            if (g.spinning() && Math.abs(q[0] - cx()) < 1.25f && b.y < y1 + 0.1f && feet > y0 - 0.1f) { open(i); continue; }
            if (b.x + b.w <= x0 + 0.02f || b.x >= x1 - 0.02f || feet <= y0 - 0.02f || b.y >= y1) continue;
            if (b.vy >= 0f && feet < y0 + 0.55f) { b.y = y0 - b.h - 0.02f; b.vy = -14f; b.onGround = false; open(i); continue; }      // sopra: si rimbalza
            if (b.vy < 0f && b.y > y1 - 0.5f && Math.min(b.x + b.w, x1) - Math.max(b.x, x0) > 0.15f) { b.y = y1 + 0.02f; b.vy = 2f; open(i); continue; }                         // sotto: di testa
            if (cx() < q[0]) b.x = x0 - b.w - 0.001f; else b.x = x1 + 0.001f; b.vx = 0f;
        }
    }
    /** Le pietruzze: per WARN secondi scendono lungo la parete, sempre più fitte, dove poi passerà il masso. */
    static final float WARN = 1.15f;

    private int turf(int kind) { return kind == SNOW ? Img.NE_GROUND + 1 : Img.world(9, Img.L_WALLS); }

    @Override void behind(Painter p, float s, float cam) {
        // la parete: roccia grande che scorre, più scura degli appoggi
        float sh = ROWS * s; int img = up > SNOWY - 10f ? Img.NE_GROUND : Img.world(9, Img.L_GROUND); float x0 = X0 - 1.2f, x1 = X1 + 1.2f, t = 4f, off = up % t;
        for (float y = -t + off - 0f; y < ROWS; y += t) for (float x = x0; x < x1 - 0.01f; x += t) {
            float w = Math.min(t, x1 - x), k = 0.4f / 1280f; p.quad(img, 0.25f + k, 0.25f + k, 0.25f + 0.25f * w / t - k, 0.5f - k, Math.round((x - cam) * s), Math.round(y * s), Math.round((x + w - cam) * s), Math.round(y * s), Math.round((y + t) * s) - Math.round(y * s), 1f);
        }
        p.rect((x0 - cam) * s, 0, (x1 - x0) * s, sh, 0x66101C2C);
        for (int i = 0; i < 7; i++) p.rect((x0 - cam) * s, 0, (0.15f + 0.1f * i) * s, sh, 0x18000008);
        for (int i = 0; i < 7; i++) p.rect((x1 - 0.15f - 0.1f * i - cam) * s, 0, (0.15f + 0.1f * i) * s, sh, 0x18000008);
        for (float[] q : holds) {
            if (q[1] < -1.5f || q[1] > ROWS + 1f) continue;
            float jx = q[3] == PLANK && q[7] >= 0f && q[7] < 0.75f ? 0.05f * (float) Math.sin(clock * 80f) : 0f; int n = Math.max(1, Math.round(q[2])); float k = q[2] / n;
            for (int i = 0; i < n; i++) {
                float xa = Math.round((q[0] + jx + i * k - cam) * s), xb = Math.round((q[0] + jx + (i + 1) * k - cam) * s), ya = Math.round(q[1] * s);
                if (q[3] == PLANK) { p.image(Img.world(9, Img.L_CRUMBLE), xa, ya, xb - xa, k * s, false, 1f); continue; }
                int h = n == 1 ? 3 : i == 0 ? 0 : i == n - 1 ? 2 : 1; p.cell(turf((int) q[3]), h * 4 + (i & 3), 12, 16, 16, xa, ya, xb - xa, s, false);
                p.image(q[3] == SNOW ? Img.NE_GROUND + 3 : Img.world(9, Img.L_FRINGE), xa, ya - 0.24f * s, xb - xa, 0.28f * s, false, 1f);
            }
        }
        for (float[] q : nests) if (q[1] > -2f && q[1] < ROWS + 1f) {
            if (q[2] == 1f && !g.coinOwned) { p.image(Img.COIN, (q[0] - 0.22f - cam) * s, (q[1] - 0.98f) * s, 0.5f * s, 0.5f * s, false, 1f); float u = (clock * 0.55f) % 1f; if (u < 0.22f) at(p, Img.HIT_TWINKLE, s, cam, q[0] + 0.12f, q[1] - 0.86f, 0.75f * (float) Math.sin(Math.PI * u / 0.22f), 0.75f * (float) Math.sin(Math.PI * u / 0.22f), 90f * u, false, 1f); }
            p.image(Img.MO_NEST, (q[0] - 1.05f - cam) * s, (q[1] - 0.98f) * s, 2.1f * s, 1.02f * s, q[0] > (X0 + X1) / 2f, 1f);
        }
        for (float[] q : crates) if (q[1] > -1f && q[1] < ROWS + 1f) p.image(Img.CRATE2, (q[0] - 0.5f - cam) * s, (q[1] - 0.5f) * s, s, s, false, 1f);
        for (float[] q : gems) at(p, Img.GEM + (int) (g.time * 9f + q[0] * 3f) % 6, s, cam, q[0], q[1] + 0.05f * (float) Math.sin(g.time * 3f + q[0]), 0.74f, 0.74f, 0f, false, 1f);
        if (up > TOP - 12f) { float y = 1e9f; for (float[] q : holds) if (q[2] > 12f && q[1] < y) y = q[1]; if (y < 1e8f) { p.image(Img.NE_FIR, (X0 + 2f - cam) * s, (y - 3.4f) * s, 2.2f * s, 3.45f * s, false, 1f); p.image(Img.NE_FIR, (X1 - 4.6f - cam) * s, (y - 2.7f) * s, 1.8f * s, 2.75f * s, true, 1f); p.image(Img.FLAG, ((X0 + X1) / 2f - 0.1f - cam) * s, (y - 2.4f) * s, 1.3f * s, 0.85f * s, false, 1f); p.rect(((X0 + X1) / 2f - 0.18f - cam) * s, (y - 2.5f) * s, 0.1f * s, 2.5f * s, 0xFF6A4A2C); } }
    }

    @Override void front(Painter p, float s, float cam) {
        for (float[] q : birds) at(p, Img.world(9, Img.L_FOES) + 5 + (int) (clock * 9f) % 2, s, cam, q[0], q[1], 1.25f, 1.0f, 0f, q[2] > 0, 1f);
        for (float[] q : bits) { float a = 1f - q[4] / 0.7f; if (q[5] < 3f) at(p, Img.CRATE_BIT + (int) q[5], s, cam, q[0], q[1], 0.4f, 0.4f, q[4] * 500f, false, a); else at(p, Img.MO_ROCK, s, cam, q[0], q[1], 0.22f, 0.22f, q[4] * 600f, false, a); }
        boolean cold = up > SNOWY;
        for (float[] q : rocks) if (q[3] > 0f || q[2] < 13f && q[5] == 0f) {      // prima il pietrisco, che continua anche mentre il masso si affaccia
            float age = WARN - q[3]; for (int k = 0; k < 15; k++) { float born = 0.065f * k, u = age - born; if (u < 0f || q[3] <= 0f && k < 4) continue; float hx = (k * 0.618f) % 1f - 0.5f, y = -0.6f + 5.5f * u + 5f * u * u, z = 0.24f + 0.22f * ((k * 0.37f) % 1f); if (y < ROWS) at(p, Img.MO_ROCK, s, cam, q[0] + hx * (0.7f + 0.5f * u), y, z, z, 700f * u + 90f * k, false, 1f); }
            if (q[3] > 0f && age > 0.1f) for (int k = 0; k < 5; k++) { float u = (clock * 1.7f + k * 0.2f) % 1f, z = 0.5f + 0.7f * u; p.rect((q[0] - 0.5f + 0.25f * k - 0.06f - cam) * s, (0.1f + 1.5f * u) * s, 0.12f * z * s, 0.12f * z * s, (int) (170 * (1f - u)) << 24 | (cold ? 0xF2F9FF : 0xD8C8AC)); }
        }
        for (float[] q : rocks) if (q[3] <= 0f) at(p, Img.MO_ROCK, s, cam, q[0], q[1], 1.05f * q[7], 1.05f * q[7], q[4], false, 1f);
        float h = 6.4f, x = X1 + 1.75f, y0 = 3.2f; p.rect((x - cam) * s, y0 * s, 0.16f * s, h * s, 0x90FFFFFF); float k = Math.min(1f, up / TOP); p.rect((x - 0.12f - cam) * s, (y0 + h * (1f - k)) * s - 0.12f * s, 0.4f * s, 0.24f * s, 0xFFFFC93C); p.image(Img.FLAG, (x + 0.05f - cam) * s, (y0 - 0.75f) * s, 0.8f * s, 0.55f * s, false, 1f);
    }
}
