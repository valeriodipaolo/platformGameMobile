package com.valeriodipaolo.platformgame.core;

import java.util.Random;

/**
 * Spaccacasse (autunno): un riccio appallottolato rimbalza tra il robot e un muro di casse. Con la giravolta parte più forte e ne sfonda due di fila.
 * Il livello è superato quando le casse sono tutte rotte. Da ognuna cade una gemma, che va presa prima che svanisca: rompere non basta. Il gettone è
 * dietro un masso crepato nell'argine, che cede al terzo colpo del riccio.
 */
final class MiniCrates extends Mini {
    /** I muri stanno attaccati in cima, così c'è spazio per veder tornare il riccio; in mezzo alla prima fila ci sono le scritte. */
    private static final String[][] WALL = {
            {"..ooo......ooo..",
             ".oooooooooooooo.",
             "..oooo.oo.oooo.."},
            {"Xooo........oooX",
             "oooo.oooooo.oooo",
             "o.oooooXXooooo.o"}};
    private static final int C0 = 10, R0 = 0, ROWS = 3;
    static final float R = 0.46f;
    float x, y, vx, vy;
    /** In testa al robot, pronto a partire; stordito a terra (secondi rimasti); colpi che sfondano ancora; pausa dopo un tocco del robot. */
    boolean held = true;
    float dazed;
    private int pierce, wall = -1, left, sinceRobot;
    private float touch, roll, drop, calm;
    static final float LIES = 9f, ROCK_Y = 5.4f;
    int broken;
    private int total;
    /** Il masso crepato: da che parte sta (-1 sinistra, 1 destra), quanti colpi ha preso, da quanto. */
    final int side = new Random().nextInt(2) * 2 - 1;
    int cracks;
    private float crackT = 9f;
    private float[] coin;

    MiniCrates(Game g) { super(g); }

    @Override Level level() { return field(70, 1, true); }
    @Override int goal() { int n = 0; for (String[] w : WALL) for (String r : w) for (int i = 0; i < r.length(); i++) if (r.charAt(i) != '.') n++; return n; }
    @Override int icon() { return Img.GEM + 3; }
    @Override String status() { return "CASSE " + broken + "/" + goal(); }
    @Override String summary() { return "Casse rotte: " + broken + "/" + goal() + "   Gemme: " + g.gems + "/" + g.gemTotal; }
    @Override String[] rules() { return new String[] {"Fai rimbalzare il riccio e rompi tutte le casse.", "Da ogni cassa cade una gemma: prendile prima che svaniscano.", "Con la giravolta parte più forte e ne sfonda due di fila.", "Colpendolo di lato si sceglie dove mandarlo."}; }
    @Override boolean hops() { return true; }

    private void build() {
        wall++; left = 0; drop = 4.5f; 
        for (int r = 0; r < WALL[wall].length; r++) for (int i = 0; i < 16; i++) {
            char c = WALL[wall][r].charAt(i);
            if (c == '.') continue;
            g.level.set(C0 + i, R0 + r, c == 'X' ? Level.STEEL : Level.BONUS); left++;
        }
    }

    private float speed() { return 7.0f + 0.9f * Math.min(1f, clock / 120f) + (pierce > 0 ? 2.4f : 0f); }

    @Override void again() { held = true; dazed = 0f; }

    @Override void step(float dt) {
        clampPlayer();
        if (wall < 0) build();
        if (drop > 0f) drop = Math.max(0f, drop - 9f * dt);
        touch -= dt; calm += dt; crackT += dt;
        stepDrops(dt, 3.1f, LIES);
        if (left == 0 && wall + 1 == WALL.length) {                       // casse finite: resta il tempo di raccogliere le ultime gemme
            held = true; x = cx(); y = g.player.y - R + 0.06f; roll = 0f;
            stepCoin(dt);
            if (calm > 1f && coin == null && drops.isEmpty()) g.win();
            return;
        }
        stepCoin(dt);
        Body b = g.player;
        if (dazed > 0f) {                                              // caduto: rimbalza un poco, poi torna in testa al robot
            dazed -= dt; vy += 40f * dt; y += vy * dt; x += vx * dt; roll += vx * 60f * dt;
            if (y > G - R) { y = G - R; vy = -Math.abs(vy) * 0.5f; vx *= 0.6f; }
            if (dazed <= 0f) held = true;
            return;
        }
        if (held) {
            x = cx(); y = b.y - R + 0.06f; roll = 0f;
            if (drop <= 0f && (g.pressed() || g.spinning())) { held = false; pierce = 0; launch(g.facing * 0.32f); }
            return;
        }
        if (drop > 0f && y < 5f && vy < 0f) vy = -vy;                 // mentre scende il muro nuovo resta sotto
        float v = speed(), l = (float) Math.sqrt(vx * vx + vy * vy);
        vx *= v / l; vy *= v / l;
        if (Math.abs(vy) < 0.38f * v) { vy = (vy < 0 ? -1 : 1) * 0.38f * v; vx = Math.signum(vx) * v * 0.925f; }      // mai di traverso per mezz'ora
        x += vx * dt;
        if (x < X0 + R) { x = X0 + R; vx = Math.abs(vx); bank(-1); } else if (x > X1 - R) { x = X1 - R; vx = -Math.abs(vx); bank(1); }
        else if (crate((int) Math.floor(x + Math.signum(vx) * R), (int) Math.floor(y))) { x -= vx * dt; vx = -vx; }
        y += vy * dt;
        if (y < R) { y = R; vy = Math.abs(vy); }
        else if (crate((int) Math.floor(x), (int) Math.floor(y + Math.signum(vy) * R)) || crate((int) Math.floor(x - 0.3f), (int) Math.floor(y + Math.signum(vy) * R * 0.8f)) || crate((int) Math.floor(x + 0.3f), (int) Math.floor(y + Math.signum(vy) * R * 0.8f))) { y -= vy * dt; vy = -vy; }
        roll += vx * 45f * dt;
        boolean spin = g.spinning();
        float ex = spin ? 0.6f : 0.28f, ey = spin ? 0.5f : 0.05f;
        if (touch <= 0f && x + R * 0.8f > b.x - ex && x - R * 0.8f < b.x + b.w + ex && y + R > b.y - ey && y - R < b.y + b.h && (vy > 0f || spin)) {
            touch = 0.18f; sinceRobot = 0;
            pierce = spin ? 2 : 0;
            launch(Math.max(-1f, Math.min(1f, (x - cx()) / 0.95f)) * 0.95f + g.player.vx * 0.012f);
            g.fx(x, y + R * 0.5f, spin ? Game.FX_SPIN : Game.FX_STOMP);
        }
        if (y > G - R) {                                               // a terra: un cuore in meno
            y = G - R; vy = -7f; vx *= 0.4f; dazed = 0.8f; pierce = 0;
            g.fx(x, G - 0.3f, Game.FX_HURT);
            if (g.hp > 1) { g.hp--; g.hurtT = 0f; } else g.die();
        }
        if (left == 0 && wall + 1 < WALL.length) { build(); g.showToast("Arriva un altro muro!"); }
    }

    private void stepCoin(float dt) {
        if (coin == null) return;
        if (coin[1] < G - 0.5f) coin[1] += 2.6f * dt; else if ((coin[2] += dt) > 9f) coin = null;
        if (coin != null && Math.abs(coin[0] - cx()) < 0.9f && coin[1] > g.player.y - 0.4f) { g.fx(coin[0], coin[1], Game.FX_COIN); coin = null; g.gotCoin(); }
    }

    /** Il riccio ha battuto contro l'argine da quella parte. */
    private void bank(int sd) {
        if (sd != side || cracks >= 3 || Math.abs(y - ROCK_Y) > 0.95f) return;
        cracks++; crackT = 0f;
        float ex = sd < 0 ? X0 : X1;
        g.fx(ex, y, Game.FX_DUD);
        if (cracks == 3) { g.shatter((int) (ex - (sd < 0 ? 1 : 0)), (int) ROCK_Y, true); if (!g.coinOwned) coin = new float[] {ex - sd * 0.7f, ROCK_Y, 0f}; }
    }

    /** Parte verso l'alto, inclinato di a radianti; quando restano poche casse, un aiutino verso la più vicina alla mira. */
    private void launch(float a) {
        a = Math.max(-1.05f, Math.min(1.05f, a));
        if (left <= 9 && left > 0) {
            float best = 0.42f, to = a;
            for (int r = 0; r < ROWS; r++) for (int i = 0; i < 16; i++) {
                if (!Level.crate(g.level.get(C0 + i, R0 + r))) continue;
                float t = (float) Math.atan2(C0 + i + 0.5f - x, y - (R0 + r + 0.5f));
                if (Math.abs(t - a) < best) { best = Math.abs(t - a); to = t; }
            }
            a = to;
        }
        float v = speed(); vx = v * (float) Math.sin(a); vy = -v * (float) Math.cos(a);
    }

    /** Il riccio tocca la casella: true = ci rimbalza. */
    private boolean crate(int tx, int ty) {
        char c = g.level.get(tx, ty);
        if (ty < R0 || ty >= R0 + ROWS || !Level.crate(c)) return false;
        calm = 0f;
        if (c == Level.STEEL && pierce == 0) {                         // la rinforzata perde le fasce di ferro, poi è una cassa come le altre
            g.level.set(tx, ty, Level.BONUS); g.fx(tx + 0.5f, ty + 0.5f, Game.FX_DUD); return true;
        }
        g.level.set(tx, ty, Level.EMPTY); left--;
        g.shatter(tx, ty, c == Level.STEEL);
        g.fx(tx + 0.5f, ty + 0.5f, Game.FX_STOMP);
        broken++;
        drops.add(new float[] {tx + 0.5f, ty + 0.5f, 0f});
        if (pierce > 0) { pierce--; return false; }
        return true;
    }

    /** Quanto è ancora in alto il muro che scende (caselle): lo usa Renderer per spostare le casse. */
    @Override float lift() { return drop; }

    @Override void behind(Painter p, float s, float cam) { }

    @Override void front(Painter p, float s, float cam) {
        float ex = side < 0 ? X0 - 0.62f : X1 + 0.62f, j = crackT < 0.3f ? 0.06f * (float) Math.sin(crackT * 90f) : 0f;
        if (cracks < 3) { float z = 1.25f, x0 = (ex + j - z / 2 - cam) * s, y0 = (ROCK_Y - z / 2) * s; for (int i = 0; i <= cracks; i++) p.quad(Img.FX_BOULDER, 0.08f, 0.24f, 0.92f, 1f, x0, y0, x0 + z * s, y0, z * s, i == 0 ? 1f : 0.45f); }      // senza l'erba in cima
        else p.rect((ex - 0.6f - cam) * s, (ROCK_Y - 0.6f) * s, 1.2f * s, 1.2f * s, 0xE0140C08);
        drawDrops(p, s, cam, LIES);
        if (coin != null) { float k = 0.9f + 0.05f * (float) Math.sin(g.time * 5f); at(p, Img.COIN, s, cam, coin[0], coin[1], k, k, 0f, false, coin[2] > 3.5f && (int) (g.time * 10f) % 2 == 0 ? 0.4f : 1f); }
        if (pierce > 0 && !held && dazed <= 0f) for (int i = 3; i >= 1; i--) at(p, Img.MG_BALL, s, cam, x - vx * 0.022f * i, y - vy * 0.022f * i, 1.15f, 1.15f, roll, false, 0.32f - 0.08f * i);
        if (g.state == Game.PLAYING || !held) at(p, Img.MG_BALL, s, cam, x, y, 1.16f, 1.16f, roll, false, 1f);
        if (held && !waiting && drop <= 0f && g.state == Game.PLAYING && clock > 0.6f) p.text("Salta per lanciarlo", (cx() - cam) * s, (y - 0.95f) * s, 0.4f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
    }
}
