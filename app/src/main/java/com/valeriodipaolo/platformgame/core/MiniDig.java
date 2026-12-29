package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Tesoro sepolto (isola): ogni salto, atterrando, scava una casella di sabbia. Il cercametalli dice quanto si è vicini al forziere (acqua, fuochino, fuoco) ma non quanto è in fondo; intanto l'acqua sale
 * nelle buche, e quando arriva in cima l'onda le richiude tutte. Il livello è superato con cinque forzieri prima della settima onda. Le gemme sepolte si intravedono nella sabbia, le altre sono nei forzieri.
 * Il gettone è sotto la palma con la croce incisa sul tronco, in fondo.
 */
final class MiniDig extends Mini {
    static final int CHESTS = 5, WAVES = 7, IN_CHEST = 5, LOOSE = 25, DEEP = 5; static final float LONG = 27f;
    final int S;                                                         // la riga della spiaggia
    int found, wave; float water, wash, digT = 9f, openT = 9f, top, nextCrab = 5f; int[] chest; int[] opened;
    /** Gemme sepolte {colonna, riga}, granchi {x, y, verso, vy, giù?}, sabbia che schizza {x, y, vx, vy, età}. */
    final List<int[]> buried = new ArrayList<int[]>(); final List<float[]> crabs = new ArrayList<float[]>(), dust = new ArrayList<float[]>();
    private boolean was = true;

    MiniDig(Game g) { super(g, 22, 14); S = G - 2; }
    int palm() { return X1 - 3; }

    @Override Level level() {
        Level l = new Level(W, ROWS); l.id = "l89"; l.theme = 6; l.startX = (X0 + X1) / 2f - 0.3f; l.startY = S - 1.2f; l.flagX = -50; l.flagBaseY = S;
        for (int x = 0; x < W; x++) for (int y = S; y < ROWS; y++) l.set(x, y, x < X0 || x >= X1 || y >= S + DEEP ? Level.STONE : Level.GROUND);
        found = wave = 0; water = ROWS + 0.2f; wash = 0f; chest = null; opened = null; buried.clear(); crabs.clear(); dust.clear(); nextCrab = 5f;
        while (buried.size() < LOOSE) { int[] q = {X0 + rnd.nextInt(X1 - X0), S + rnd.nextInt(DEEP)}; boolean dup = q[0] == palm() && q[1] == S + DEEP - 1; for (int[] o : buried) dup |= o[0] == q[0] && o[1] == q[1]; if (!dup) buried.add(q); }
        hide(l); return l;
    }
    private void hide(Level l) { int[] old = chest; do chest = new int[] {X0 + 1 + rnd.nextInt(X1 - X0 - 2), S + 1 + rnd.nextInt(DEEP - 1)}; while (chest[0] == palm() || l.get(chest[0], chest[1]) != Level.GROUND || old != null && Math.abs(old[0] - chest[0]) < 5); }

    @Override int goal() { return LOOSE + CHESTS * IN_CHEST; }
    @Override int icon() { return Img.GEM + 3; }
    @Override void hud(Painter p, float sw, float s) { counter(p, sw, s, Img.MG_CHEST, found + "/" + CHESTS, found >= CHESTS, openT < 0.3f ? 1.4f - openT : 1f); }
    @Override String status() { return wave >= WAVES - 1 ? "ULTIMA ONDA" : "ONDA " + (wave + 1) + " DI " + WAVES; }
    @Override String summary() { return "Forzieri: " + found + "/" + CHESTS + "   Gemme: " + g.gems + "/" + g.gemTotal; }
    @Override String lostText() { return "LA MAREA HA COPERTO TUTTO"; }
    @Override String[] rules() { return new String[] {"Salta: atterrando scavi la sabbia sotto i piedi.", "Il cercametalli dice se sei vicino al forziere:", "acqua, fuochino, fuoco! Trovane cinque.", "Quando l'onda arriva le buche si richiudono."}; }
    @Override void again() { crabs.clear(); nextCrab = 3f; if (g.player.y > S - 1.5f) g.player.y = S - 1.5f; }

    @Override void step(float dt) {
        clampPlayer(); Body b = g.player; float feet = b.y + b.h; digT += dt; openT += dt;
        if (b.onGround) {
            if (!was && feet - top > 1.25f) dig((int) Math.floor(cx()), (int) Math.floor(feet + 0.05f));
            top = feet; was = true;
        } else { was = false; top = Math.min(top, feet); }
        // l'acqua
        if (wash > 0f) { wash += dt; if (wash > 1.5f) wash = 0f; }
        else {
            water -= (ROWS + 0.2f - S - 0.3f) / LONG * dt;
            if (water <= S + 0.3f) {
                boolean under = feet > S + 0.6f; wash = 0.01f; water = ROWS + 0.2f; crabs.clear(); for (int x = X0; x < X1; x++) for (int y = S; y < S + DEEP; y++) g.level.set(x, y, Level.GROUND);
                if (under) { b.y = S - b.h - 0.02f; b.vy = -9f; g.hurtFrom(cx() - 0.5f, S); }
                if (++wave >= WAVES) { g.lose(); return; }
            }
        }
        // i granchi
        if ((nextCrab -= dt) < 0f && crabs.size() < 1 + wave / 2) { nextCrab = 5.2f - 0.4f * wave + 2f * rnd.nextFloat(); float d = cx() > (X0 + X1) / 2f ? 1f : -1f; crabs.add(new float[] {d > 0 ? left - 1f : right + 1f, S, d, 0f, 0f}); }
        for (int i = crabs.size() - 1; i >= 0; i--) {
            float[] q = crabs.get(i); int c = (int) Math.floor(q[0]), y = (int) Math.floor(q[1] + 0.05f); boolean on = c < 0 || c >= W || g.level.solid(c, y);
            if (on) { if (q[4] == 0f) q[0] += q[2] * (2.3f + 0.25f * wave) * dt; q[1] = c < 0 || c >= W ? S : y; q[3] = 0f; if (y > S && q[4] == 0f) q[4] = 0.01f; } else { q[3] += 40f * dt; q[1] += q[3] * dt; q[0] = c + 0.5f; }
            if (q[4] > 0f && (q[4] += dt) > 3f || q[0] < left - 3f || q[0] > right + 3f) { crabs.remove(i); continue; }      // caduto in una buca: si insabbia
            if (Math.abs(q[0] - cx()) < 0.85f && feet > q[1] - 0.95f && b.y < q[1]) {
                if (b.vy > 1f && feet < q[1] - 0.2f || g.spinning()) { g.fx(q[0], q[1] - 0.5f, Game.FX_STOMP); g.bounce(); g.score += 50; crabs.remove(i); } else g.hurtFrom(q[0], q[1] - 0.4f);
            }
        }
        for (int i = dust.size() - 1; i >= 0; i--) { float[] q = dust.get(i); q[4] += dt; q[3] += 34f * dt; q[0] += q[2] * dt; q[1] += q[3] * dt; if (q[4] > 0.6f) dust.remove(i); }
        if (found >= CHESTS && openT > 1.0f) g.win();
    }

    private void dig(int c, int r) {
        if (c < X0 || c >= X1 || r < S || r >= S + DEEP || g.level.get(c, r) != Level.GROUND || found >= CHESTS) return;
        g.level.set(c, r, Level.EMPTY); digT = 0f; g.fx(c + 0.5f, r + 0.3f, Game.FX_DUD); for (int i = 0; i < 10; i++) dust.add(new float[] {c + rnd.nextFloat(), r + 0.2f, (rnd.nextFloat() - 0.5f) * 7f, -5f - 6f * rnd.nextFloat(), 0f});
        for (int i = buried.size() - 1; i >= 0; i--) { int[] q = buried.get(i); if (q[0] == c && q[1] == r) { buried.remove(i); g.fx(c + 0.5f, r + 0.4f, Game.FX_GEM); g.count(1); } }
        if (c == palm() && r == S + DEEP - 1 && !g.coinOwned) { g.fx(c + 0.5f, r + 0.3f, Game.FX_COIN); g.gotCoin(); }
        if (chest[0] == c && chest[1] == r) { found++; openT = 0f; opened = chest; g.score += 200; g.fx(c + 0.5f, r + 0.2f, Game.FX_COIN); g.count(IN_CHEST); if (found < CHESTS) hide(g.level); }
    }

    @Override void behind(Painter p, float s, float cam) {
        float h = 7.2f, w = h * 620f / 700f; p.image(Img.IS_PALM, (palm() + 0.5f - 0.40f * w - cam) * s, (S - h + 0.25f) * s, w * s, h * s, false, 1f);
        p.sprite(Img.FX_ROPE, (palm() + 0.66f - cam) * s, (S - 1.5f) * s, 0.10f * s, 0.6f * s, 0.5f, 0.5f, 40f, false, 1f); p.sprite(Img.FX_ROPE, (palm() + 0.66f - cam) * s, (S - 1.5f) * s, 0.10f * s, 0.6f * s, 0.5f, 0.5f, -40f, false, 1f);
        for (int x = X0; x < X1; x++) for (int y = S; y < S + DEEP; y++) if (g.level.get(x, y) != Level.GROUND) { int xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s), ya = Math.round(y * s), yb = Math.round((y + 1) * s); p.rect(xa, ya, xb - xa, yb - ya, 0xFF7A5530); if (y == S || g.level.get(x, y - 1) == Level.GROUND) p.rect(xa, ya, xb - xa, 0.14f * s, 0x50301808); }
    }

    @Override void front(Painter p, float s, float cam) {
        for (int[] q : buried) if (g.level.get(q[0], q[1]) == Level.GROUND) at(p, Img.GEM + 1, s, cam, q[0] + 0.5f, q[1] + 0.55f, 0.52f, 0.52f, 20f, false, 0.62f + 0.3f * (float) Math.max(0, Math.sin(g.time * 2.2f + q[0] * 1.7f)));
        float y = wash > 0f ? S + 5f - 6.4f * (float) Math.sin(Math.PI * wash / 1.5f) : water;
        for (int x = X0; x < X1; x++) if (wash > 0f || y < S + DEEP) {
            float xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s); boolean lid = false;
            if (wash > 0f) continue;
            for (int r = S; r < S + DEEP; r++) if (g.level.get(x, r) != Level.GROUND && r + 1 > y) { float ya = Math.max(y, r) * s; p.rect(xa, ya, xb - xa, (r + 1) * s - ya, 0x902A9FC8); if (!lid && r <= y) p.rect(xa, ya, xb - xa, 0.07f * s, 0xC0E8FBFF); lid = true; }
        }
        if (wash > 0f) {                                                 // l'onda passa su tutta la spiaggia
            float xa = 0f, w = (g.viewW + 1f) * s; p.rect(xa, y * s, w, (ROWS - y) * s, 0xB02A9FC8);
            for (int x = (int) cam; x < cam + g.viewW + 1; x++) p.quad(Img.SP_WATER, (x & 3) / 4f, 0f, (x & 3) / 4f + 0.25f, 0.5f, (x - cam) * s, (y - 0.15f) * s, (x + 1 - cam) * s, (y - 0.15f) * s, 0.8f * s, 1f);
        }
        for (float[] q : crabs) at(p, Img.world(6, Img.L_FOES) + (int) (clock * 8f) % 2, s, cam, q[0], q[1] - 0.45f, 1.35f, 1.0f, 0f, q[2] > 0, q[4] > 2f ? 3f - q[4] : 1f);
        for (float[] q : dust) p.rect((q[0] - 0.06f - cam) * s, (q[1] - 0.06f) * s, 0.13f * s, 0.13f * s, (int) (255 * (1f - q[4] / 0.6f)) << 24 | 0xE8C88A);
        if (opened != null && openT < 1.1f) { float k = Math.min(1f, openT * 5f), up = Math.min(1.6f, openT * 4f); at(p, Img.MG_CHEST, s, cam, opened[0] + 0.5f, opened[1] - up + 0.2f, 1.9f * k, 1.58f * k, 0f, false, openT > 0.8f ? (1.1f - openT) / 0.3f : 1f); }
        if (waiting || found >= CHESTS || g.state != Game.PLAYING) return;
        // il cercametalli: tre scritte e onde che battono più in fretta da vicino
        float d = Math.abs(chest[0] + 0.5f - cx()); int col = d < 0.75f ? 0xFF4030 : d < 4f ? 0xFFA62A : 0x5CC8FF; String t = d < 0.75f ? "FUOCO!" : d < 4f ? "fuochino" : "acqua"; float beat = (clock * (d < 0.75f ? 3.4f : d < 4f ? 1.8f : 0.8f)) % 1f, top = g.player.y - 0.55f, tw = d < 0.75f ? 1.9f : d < 4f ? 2.0f : 1.6f;
        p.rect((cx() - tw / 2 - cam) * s, (top - 0.62f) * s, tw * s, 0.72f * s, 0xC0102030); p.rect((cx() - tw / 2 - cam) * s, (top + 0.05f) * s, tw * (1f - beat) * s, 0.06f * s, 0xFF000000 | col); p.text(t, (cx() - cam) * s, (top - 0.09f) * s, 0.5f * s, Painter.ALIGN_CENTER, 0xFF000000 | col);
        float sc = 9f; p.rect((X0 - 1.6f - cam) * s, 2.6f * s, 0.18f * s, sc * 0.5f * s, 0x90FFFFFF); float k = (ROWS + 0.2f - water) / (ROWS - S - 0.1f); p.rect((X0 - 1.6f - cam) * s, (2.6f + sc * 0.5f * (1f - k)) * s, 0.18f * s, sc * 0.5f * k * s, 0xFF2A9FC8);
    }
}
