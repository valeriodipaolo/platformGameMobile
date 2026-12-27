package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Lo sciame (primavera): le api scendono in schiera e lanciano pungiglioni; il robot, in basso, tira ghiande da solo. Salto e giravolta restano quelli di
 * sempre e colpiscono anche loro: in testa alle api si rimbalza (anche dall'una all'altra), la giravolta le travolge e ferma i pungiglioni. Il livello è
 * superato quando sono tutte scacciate; alcune portano una gemma, che cade e va presa prima che svanisca. Cinque ondate, l'ultima con la regina; dalla
 * seconda ci sono anche i calabroni, che vogliono due ghiande. La telecamera è più lontana che altrove. Il gettone è nell'alveare appeso in alto a destra.
 */
final class MiniSwarm extends Mini {
    private static final float DX = 1.5f, DY = 1.12f, TOP = 1.9f, HIVE_Y = 3.4f;
    private final float MID = (X0 + X1) / 2f;
    private float hiveX() { return right - 1.4f; }
    private static final int HIVE_HITS = 6, QUEEN = 30;
    private static final int LAST = 4;
    private static final int[][] WAVE = {{10, 3}, {11, 4}, {12, 4}, {13, 5}, {12, 2}};
    /** Un'ape: {colonna, riga nella schiera, x, y, modo (0 in schiera, 1 in picchiata), tempo, x di partenza, y di partenza, x mirata, porta la gemma? (2 = sì), ghiande che servono ancora}. */
    final List<float[]> bees = new ArrayList<float[]>(), acorns = new ArrayList<float[]>(), stings = new ArrayList<float[]>(), gone = new ArrayList<float[]>();
    private int wave = -1, hive, felled;
    private float fx0, fy, dir = 1f, cool, stingT = 2.5f, diveT = 6f, triple, pause = 0.4f, hiveT = 9f, queenHit = 9f, queenCool;
    float[] queen, coin, flower;

    MiniSwarm(Game g) { super(g, 28, 16); }

    @Override Level level() { return field(72, 4, false); }
    private static final int GEMS = 50;
    private static final int[] CARRY = {9, 11, 12, 13, 5};
    static final float LIES = 6f;
    private int all() { int n = 1; for (int[] w : WAVE) n += w[0] * w[1]; return n; }
    @Override int goal() { return GEMS; }
    @Override int icon() { return Img.GEM + 3; }
    @Override void hud(Painter p, float sw, float s) { counter(p, sw, s, Img.S2 + 5, felled + "/" + all(), felled >= all(), 1f); }
    @Override String status() { return wave == LAST ? "LA REGINA" : "ONDATA " + (Math.max(0, wave) + 1) + " DI 5"; }
    @Override String summary() { return "Api scacciate: " + felled + "/" + all() + "   Gemme: " + g.gems + "/" + GEMS; }
    @Override String[] rules() { return new String[] {"Il robot tira ghiande da solo: scaccia tutte le api.", "Colpiscile anche saltandoci sopra o con la giravolta.", "La giravolta ferma anche i pungiglioni.", "Alcune portano una gemma: prendila prima che svanisca."}; }

    private void next() {
        wave++; fx0 = 0f; fy = -6.5f; dir = 1f; stingT = 2.6f; diveT = 5f;
        for (int r = 0; r < WAVE[wave][1]; r++) for (int c = 0; c < WAVE[wave][0]; c++) bees.add(new float[] {c, r, 0, -3f, 0, 0, 0, 0, 0, 1, wave > 0 && r < (wave + 1) / 2 ? 2 : 1});      // i calabroni stanno in cima
        for (int i = 0, k = 0; k < CARRY[wave]; i++) { float[] e = bees.get(rnd.nextInt(bees.size())); if (e[9] == 1f) { e[9] = 2f; k++; } }      // chi porta la gemma
        if (wave == LAST) { queen = new float[] {MID, -2.5f, QUEEN, 0f}; g.showToast("Arriva la regina!"); }
        else if (wave > 0) g.showToast("Un'altra ondata!");
    }

    @Override void step(float dt) {
        clampPlayer();
        Body b = g.player;
        stepDrops(dt, 3.4f, LIES);
        cool -= dt; triple -= dt; hiveT += dt; queenHit += dt; queenCool -= dt;
        if (bees.isEmpty() && queen == null) {
            if ((pause -= dt) <= 0f) { if (wave < LAST) { pause = 1.2f; next(); } else if (coin == null && drops.isEmpty()) { g.win(); return; } }
        }
        // ---- la schiera
        int cols = wave < 0 ? 0 : WAVE[wave][0];
        float target = wave == LAST ? 2.7f : 0f;
        if (fy < target) fy = Math.min(target, fy + 4.2f * dt);
        else if (!bees.isEmpty()) {
            float lo = 99f, hi = -99f, low = 0f;
            for (float[] e : bees) { float x = slot(e, cols); lo = Math.min(lo, x); hi = Math.max(hi, x); if (e[4] == 0f) low = Math.max(low, TOP + e[1] * DY + fy); }
            float v = 1.35f + 0.22f * wave + 1.7f * (1f - bees.size() / (float) (cols * WAVE[wave][1]));
            fx0 += dir * v * dt;
            if (dir > 0 && hi > right - 0.9f || dir < 0 && lo < left + 0.9f) { dir = -dir; fy += wave == LAST ? 0f : 0.32f; }
            if (low > G - 3.9f) { fy -= 2.6f; g.showToast("Troppo vicine!"); g.hurtFrom(cx(), b.y - 0.5f); }
        }
        int act = 0;
        boolean spin = g.spinning();
        for (int i = bees.size() - 1; i >= 0; i--) {
            float[] e = bees.get(i);
            float sx = slot(e, cols), sy = TOP + e[1] * DY + fy + 0.09f * (float) Math.sin(g.time * 4f + e[0]);
            e[5] += dt;
            if (e[4] == 0f) { float k = Math.min(1f, 7f * dt); if (fy < target) { e[2] = sx; e[3] = sy; } else { e[2] += (sx - e[2]) * k; e[3] += (sy - e[3]) * k; } }
            else {                                                    // picchiata: trema, scende verso dove stava il robot e risale dall'altra parte
                act++;
                float t = e[5] - 0.7f;
                if (t < 0f) { e[2] = sx + 0.08f * (float) Math.sin(g.time * 50f); e[3] = sy; e[6] = e[2]; e[7] = e[3]; e[8] = cx(); }
                else { float u = t / 2.5f; e[2] = Math.max(left + 0.6f, Math.min(right - 0.6f, e[6] + 2f * (e[8] - e[6]) * u)); e[3] = e[7] + (G - 0.75f - e[7]) * (float) Math.sin(Math.PI * Math.min(1f, u)); if (u >= 1f) { e[4] = 0f; } }
            }
            float ex = Math.abs(e[2] - cx()), foot = b.y + b.h;
            if (spin && ex < 1.55f && Math.abs(e[3] - b.y - b.h / 2) < 1.45f) { g.fx(e[2], e[3], Game.FX_SPIN); fell(i, g.facing * 5f); }
            else if (ex < 0.95f && b.vy > 0f && foot > e[3] - 0.55f && foot < e[3] + 0.35f) { g.bounce(); fell(i, 0f); }      // in testa: si rimbalza, anche dall'una all'altra
            else if (ex < 0.72f && e[3] > b.y - 0.25f && e[3] < foot) g.hurtFrom(e[2], e[3]);
        }
        boolean ready = fy >= target;
        if (ready && !bees.isEmpty() && act < 1 + wave / 2 && (diveT -= dt) <= 0f) { diveT = 5.2f - 0.7f * wave; float[] e = bees.get(rnd.nextInt(bees.size())); if (e[4] == 0f) { e[4] = 1f; e[5] = 0f; } }
        if (ready && !bees.isEmpty() && (stingT -= dt) <= 0f) {
            stingT = (wave == LAST ? 1.7f : 1.35f - 0.17f * wave) * (0.75f + 0.5f * rnd.nextFloat());
            float[] e = bees.get(rnd.nextInt(bees.size()));
            if (e[4] == 0f) stings.add(new float[] {e[2], e[3] + 0.5f, 0f, 4.8f + 0.2f * wave});
        }
        // ---- la regina
        if (queen != null) {
            queen[3] += dt;
            queen[1] = Math.min(2.6f + 0.35f * (float) Math.sin(queen[3] * 1.7f), queen[1] + 2.6f * dt);
            queen[0] = MID + 10.4f * (float) Math.sin(queen[3] * 0.62f);
            float qx = Math.abs(queen[0] - cx()), foot = b.y + b.h;
            if (spin && qx < 2.1f && Math.abs(queen[1] - b.y - b.h / 2) < 1.8f) { if (queenCool <= 0f) { queenCool = 0.6f; g.fx(queen[0], queen[1], Game.FX_SPIN); wound(4); } }
            else if (qx < 1.5f && b.vy > 0f && foot > queen[1] - 1.0f && foot < queen[1] + 0.3f) { g.bounce(); wound(4); }
            else if (qx < 1.2f && b.y < queen[1] + 0.7f && foot > queen[1] - 0.5f) g.hurtFrom(queen[0], queen[1]);
            if (queen != null && queen[3] > 3.2f && queen[3] % 2.3f < dt) for (int i = -2; i <= 2; i++) if (i % 2 == 0 || queen[2] < QUEEN / 2)      // ferita, ne lancia cinque
                stings.add(new float[] {queen[0], queen[1] + 0.9f, i * 1.25f, 4.6f});
        }
        // ---- ghiande del robot: partono da sole finché c'è qualcuno da scacciare
        if (cool <= 0f && ready && (!bees.isEmpty() || queen != null)) {
            cool = 0.24f;
            for (int i = triple > 0f ? -1 : 0; i <= (triple > 0f ? 1 : 0); i++) acorns.add(new float[] {cx() + 0.12f * i, b.y - 0.15f, i * 2.4f, 0f});
        }
        for (int i = acorns.size() - 1; i >= 0; i--) {
            float[] a = acorns.get(i);
            a[0] += a[2] * dt; a[1] -= 16f * dt; a[3] += 700f * dt;
            if (a[1] < -0.6f || strike(a)) acorns.remove(i);
        }
        for (int i = stings.size() - 1; i >= 0; i--) {
            float[] q = stings.get(i);
            q[0] += q[2] * dt; q[1] += q[3] * dt;
            if (spin && Math.abs(q[0] - cx()) < 1.3f && Math.abs(q[1] - b.y - b.h / 2) < 1.4f) { g.fx(q[0], q[1], Game.FX_DUD); stings.remove(i); continue; }
            if (Math.abs(q[0] - cx()) < 0.42f && q[1] > b.y + 0.05f && q[1] < b.y + b.h) { g.hurtFrom(q[0], q[1]); stings.remove(i); }
            else if (q[1] > G - 0.2f || q[0] < left || q[0] > right) stings.remove(i);
        }
        for (int i = gone.size() - 1; i >= 0; i--) { float[] q = gone.get(i); q[2] += dt; q[4] += 32f * dt; q[0] += q[3] * dt; q[1] += q[4] * dt; if (q[1] > ROWS + 1f) gone.remove(i); }
        if (flower != null) {
            flower[1] = Math.min(G - 0.4f, flower[1] + 2.8f * dt); flower[2] += dt;
            if (Math.abs(flower[0] - cx()) < 0.85f && flower[1] > b.y - 0.4f) { triple = 8f; g.fx(flower[0], flower[1], Game.FX_COIN); g.showToast("Tre ghiande alla volta!"); flower = null; }
            else if (flower[2] > 9f) flower = null;
        }
        if (coin != null) {
            coin[1] = Math.min(G - 0.5f, coin[1] + 3f * dt);
            if (Math.abs(coin[0] - cx()) < 0.8f && coin[1] > b.y - 0.4f) { g.fx(coin[0], coin[1], Game.FX_COIN); coin = null; g.gotCoin(); }
        }
    }

    private float slot(float[] e, int cols) { return MID + (e[0] - (cols - 1) / 2f) * DX + fx0; }

    /** L'ape i è scacciata: vola via, e se aveva una gemma la lascia cadere. */
    private void fell(int i, float push) {
        float[] e = bees.remove(i); felled++; g.score += 20;
        gone.add(new float[] {e[2], e[3], 0f, push + (rnd.nextFloat() - 0.5f) * 4f, -7f, red(e) ? 2f : 0f});
        if (e[9] == 2f) drops.add(new float[] {e[2], e[3] + 0.4f, 0f});
        if (felled % 18 == 9 && flower == null) flower = new float[] {e[2], e[3], 0f};
    }

    private void wound(int n) {
        queenHit = 0f;
        if ((queen[2] -= n) > 0f) return;
        gone.add(new float[] {queen[0], queen[1], 0f, 2f, -9f, 1f}); g.fx(queen[0], queen[1], Game.FX_COIN); queen = null; felled++; g.score += 500;
    }

    private boolean strike(float[] a) {
        for (int i = 0; i < bees.size(); i++) {
            float[] e = bees.get(i);
            if (Math.abs(e[2] - a[0]) > 0.62f || Math.abs(e[3] - a[1]) > 0.5f) continue;
            if (--e[10] > 0f) { g.fx(a[0], a[1], Game.FX_DUD); return true; }
            g.fx(e[2], e[3], Game.FX_STOMP); fell(i, a[2]);
            return true;
        }
        if (queen != null && Math.abs(queen[0] - a[0]) < 1.15f && Math.abs(queen[1] - a[1]) < 0.85f) {
            g.fx(a[0], a[1], Game.FX_STOMP); wound(1);
            return true;
        }
        if (hive < HIVE_HITS && Math.abs(a[0] - hiveX()) < 0.85f && Math.abs(a[1] - HIVE_Y) < 0.8f) {
            hiveT = 0f; g.fx(a[0], a[1], Game.FX_DUD);
            if (++hive == HIVE_HITS && !g.coinOwned) coin = new float[] {hiveX(), HIVE_Y};
            return true;
        }
        return false;
    }

    /** È un calabrone? */
    private boolean red(float[] e) { return wave > 0 && e[1] < (wave + 1) / 2; }

    @Override void behind(Painter p, float s, float cam) {
        at(p, Img.O2_CROWN + 1, s, cam, right + 1.2f, 1.1f, 8.6f, 4.6f, 0f, false, 1f);
        float w = hiveT < 0.6f ? 14f * (0.6f - hiveT) * (float) Math.sin(hiveT * 40f) : 1.5f * (float) Math.sin(g.time);
        p.sprite(Img.MG_HIVE, (hiveX() - cam) * s, (HIVE_Y - 1f) * s, 1.75f * s, 1.75f * s, 0.5f, 0.05f, w, false, 1f);
    }

    @Override void front(Painter p, float s, float cam) {
        int fr = (int) (g.time * 11f);
        for (float[] e : bees) at(p, (red(e) ? Img.MG_HORNET : Img.S2 + 5) + ((fr + (int) e[0]) & 1), s, cam, e[2] + (e[10] == 1f && red(e) && e[4] == 0f ? 0.03f * (float) Math.sin(g.time * 45f) : 0f), e[3], red(e) ? 1.55f : 1.38f, red(e) ? 1.24f : 1.1f, e[4] == 1f && e[5] > 0.7f ? 18f * Math.signum(e[8] - e[6]) : 0f, e[4] == 1f ? e[8] > e[6] : dir > 0, 1f);
        for (float[] e : bees) if (e[9] == 2f) at(p, Img.GEM + (fr / 2 + (int) e[0]) % 6, s, cam, e[2], e[3] + 0.52f, 0.58f, 0.58f, 0f, false, 1f);
        drawDrops(p, s, cam, LIES);
        if (queen != null) {
            float q = queenHit < 0.15f ? 0.1f * (float) Math.sin(queenHit * 60f) : 0f;
            at(p, Img.MG_QUEEN + (fr & 1), s, cam, queen[0] + q, queen[1], 2.8f, 2.29f, 0f, Math.cos(queen[3] * 0.62f) > 0, 1f);
            p.rect((queen[0] - 1f - cam) * s, (queen[1] + 1.2f) * s, 2f * s, 0.16f * s, 0xA0000000);
            p.rect((queen[0] - 1f - cam) * s, (queen[1] + 1.2f) * s, 2f * s * queen[2] / QUEEN, 0.16f * s, 0xFFFFB300);
        }
        for (float[] q : gone) { boolean big = q[5] == 1f; at(p, big ? Img.MG_QUEEN : q[5] == 2f ? Img.MG_HORNET : Img.S2 + 5, s, cam, q[0], q[1], big ? 2.8f : 1.38f, big ? 2.29f : 1.1f, 180f + 260f * q[2], false, 1f); }
        for (float[] q : stings) at(p, Img.MG_STING, s, cam, q[0], q[1], 0.42f, 0.7f, -(float) Math.toDegrees(Math.atan2(q[2], q[3])), false, 1f);
        for (float[] a : acorns) at(p, Img.MG_NUT, s, cam, a[0], a[1], 0.46f, 0.63f, a[3], false, 1f);
        if (flower != null) at(p, Img.MG_FLOWER, s, cam, flower[0], flower[1], 0.95f, 0.95f, 0f, false, flower[2] > 7f && fr % 2 == 0 ? 0.4f : 1f);
        if (coin != null) at(p, Img.COIN, s, cam, coin[0], coin[1], 0.9f, 0.9f, 0f, false, 1f);
        if (triple > 0f && g.state == Game.PLAYING) p.rect((cx() - 0.6f - cam) * s, (g.player.y - 0.35f) * s, 1.2f * s * triple / 8f, 0.1f * s, 0xFFFFE082);
    }
}
