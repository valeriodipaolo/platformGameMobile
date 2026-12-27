package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Raccolta (estate): il robot tiene un cesto in testa e prende la frutta che cade da tre alberi; le pigne fanno male. Una giravolta accanto a un
 * tronco lo scuote e fa cadere un po' di frutta in più; in una delle chiome, che ogni tanto luccica, c'è la mela d'oro: è il gettone.
 */
final class MiniHarvest extends Mini {
    private static final float[] TREE = {11.6f, 18f, 24.4f};
    private static final int CONE = 3, GOLD = 4;
    static final float TIME = 90f, HANG = 1.25f;
    static final int GOAL = 60;
    /** Quello che cade: {x, y, vy, tipo, tempo appeso, giro, tempo a terra (-1 = in aria), vx se una giravolta l'ha spazzato via}. */
    final List<float[]> items = new ArrayList<float[]>();
    private final float[] shake = {9f, 9f, 9f}, rest = {0f, 0f, 0f};
    private final int golden = rnd.nextInt(3);
    private float next = 0.3f, left = TIME, lastX = 18f, plop = 9f;
    private int kinds;

    MiniHarvest(Game g) { super(g); }

    @Override Level level() { return field(69, 0, false); }
    @Override int goal() { return GOAL; }
    @Override int icon() { return Img.MG_APPLE; }
    @Override String status() { int t = (int) Math.ceil(Math.max(0f, left)); return "TEMPO " + t / 60 + ":" + (t % 60 < 10 ? "0" : "") + t % 60; }
    @Override String summary() { return "Frutta raccolta: " + g.gems + "   (per la gemma: " + GOAL + ")"; }
    @Override String[] rules() { return new String[] {"Prendi con il cesto la frutta che cade dagli alberi.", "Attento alle pigne: schivale, o spazzale via con la giravolta.", "Una giravolta accanto a un tronco lo scuote."}; }

    private static float hangY(float x) { float b = 9f; for (float t : TREE) b = Math.min(b, Math.abs(x - t)); return 4.05f - 0.10f * b * b; }

    private void add(float x, int kind, float hung) { items.add(new float[] {x, hangY(x), 0f, kind, hung, 0f, -1f, 0f}); }

    @Override void step(float dt) {
        clampPlayer();
        left -= dt; plop += dt;
        float k = 1f - Math.max(0f, left) / TIME;                      // 0 all'inizio, 1 alla fine
        next -= dt;
        if (next <= 0f && left > 2f) {
            next = 1.45f - 0.75f * k;
            boolean cone = clock > 9f && rnd.nextFloat() < 0.14f + 0.12f * k && kinds > 1;
            float x = 0f;
            for (int i = 0; i < 20; i++) {                             // mai troppo lontano dall'ultima: ci si arriva sempre
                float t = TREE[rnd.nextInt(3)];
                x = t + (rnd.nextFloat() * 2f - 1f) * 2.5f;
                float d = Math.abs(x - lastX);
                if (d < 7.5f - 1.5f * k && d > 1.4f) break;
            }
            kinds = cone ? 0 : kinds + 1;
            if (!cone) lastX = x;
            add(x, cone ? CONE : rnd.nextInt(3), 0f);
        }
        Body b = g.player;
        for (int i = 0; i < 3; i++) {
            shake[i] += dt; rest[i] -= dt;
            if (!g.spinning() || Math.abs(cx() - TREE[i]) > 1.0f || rest[i] > 0f || b.y + b.h < G - 3f) continue;
            shake[i] = 0f; rest[i] = 12f;
            for (int j = 0; j < 3; j++) add(TREE[i] - 2f + 2f * j + (rnd.nextFloat() - 0.5f), rnd.nextInt(3), HANG - 0.15f - 0.45f * j);
            if (i == golden && !g.coinOwned) add(TREE[i] + (rnd.nextBoolean() ? 1.6f : -1.6f), GOLD, HANG - 1.2f);
            g.fx(TREE[i], b.y + 0.5f, Game.FX_SPIN);
        }
        for (int i = items.size() - 1; i >= 0; i--) {
            float[] q = items.get(i);
            int t = (int) q[3];
            if (q[7] != 0f) { q[0] += q[7] * dt; q[2] += 30f * dt; q[1] += q[2] * dt; q[5] += 900f * dt; if (q[1] > 13f) items.remove(i); continue; }
            if (q[4] < HANG) { q[4] += dt; continue; }
            if (q[6] < 0f) {
                q[2] = Math.min(4.6f + 1.6f * k + (t == CONE ? 0.8f : 0f), q[2] + 14f * dt); q[1] += q[2] * dt; q[5] += (t == CONE ? 160f : 40f) * dt * (q[0] % 2f < 1f ? 1f : -1f);
                if (q[1] > G - 0.38f) { q[1] = G - 0.38f; q[6] = 0f; }
            } else if ((q[6] += dt) > (t == CONE ? 0.5f : 2.2f)) { items.remove(i); continue; }
            float dx = Math.abs(q[0] - cx());
            if (t == CONE) {
                boolean touch = dx < (g.spinning() ? 1.1f : 0.62f) && q[1] > b.y - (g.spinning() ? 0.8f : 0.25f) && q[1] < b.y + b.h;
                if (!touch || q[6] >= 0f) continue;
                if (g.spinning()) { q[7] = (q[0] >= cx() ? 1 : -1) * 13f; q[2] = -9f; g.fx(q[0], q[1], Game.FX_SPIN); }
                else { g.hurtFrom(q[0], q[1]); q[7] = (q[0] >= cx() ? 1 : -1) * 5f; q[2] = -8f; }
            } else if (dx < 0.95f && q[1] > b.y - 0.75f && q[1] < b.y + b.h + 0.1f) {
                items.remove(i); plop = 0f;
                g.fx(cx(), b.y - 0.45f, Game.FX_GEM);
                if (t == GOLD) g.gotCoin(); else g.count(1);
            }
        }
        if (left <= 0f && items.isEmpty() || left < -3f) g.win();
    }

    @Override void behind(Painter p, float s, float cam) {
        for (int i = 0; i < 3; i++) {
            float sh = shake[i] < 0.7f ? (0.7f - shake[i]) * 0.28f * (float) Math.sin(shake[i] * 48f) : 0f, w = 1.75f;
            p.image(Img.O2_TRUNK, (TREE[i] - w / 2 - cam) * s, 3f * s, w * s, (G + 0.15f - 3f) * s, i == 1, 1f);
            float sway = 0.05f * (float) Math.sin(g.time * 0.9f + i * 2f);
            int c = i == 1 ? Img.O2_CROWN + 1 : Img.O2_CROWN;
            at(p, c, s, cam, TREE[i] + sh + sway, 2.35f, 7.3f, 4.9f, 0f, i == 2, 1f);
            if (i == golden && !g.coinOwned) {
                float gl = (g.time + 1.3f) % 3.4f;
                if (gl < 0.4f) { float k = (float) Math.sin(Math.PI * gl / 0.4f); at(p, Img.HV_SPARK, s, cam, TREE[i] + 1.7f, 2.9f, 0.9f * k, 0.9f * k, 0f, false, k); }
            }
        }
        for (float[] q : items) draw(p, s, cam, q);
    }

    private void draw(Painter p, float s, float cam, float[] q) {
        int t = (int) q[3], img = t == CONE ? Img.MG_CONE : t == GOLD ? Img.MG_GOLD : t == 1 ? Img.MG_PEAR : t == 2 ? Img.MG_PEACH : Img.MG_APPLE;
        float grow = Math.min(1f, 0.25f + q[4] / 0.45f), x = q[0], a = 1f, z = (t == CONE ? 0.92f : t == GOLD ? 1.1f : 0.98f) * grow;
        if (q[4] < HANG && q[4] > HANG - 0.55f) x += 0.07f * (float) Math.sin(g.time * 40f);      // trema: sta per cadere
        if (q[6] > 1.5f) a = 1f - (q[6] - 1.5f) / 0.7f; else if (t == CONE && q[6] > 0f) a = 1f - q[6] / 0.5f;
        at(p, img, s, cam, x, q[1], z, z * (t == CONE ? 1.14f : 1f), t == CONE || q[7] != 0f ? q[5] : 12f * (float) Math.sin(q[5] * 0.05f), false, a);
    }

    @Override void front(Painter p, float s, float cam) {
        if (g.state != Game.PLAYING) return;
        Body b = g.player;
        float bump = plop < 0.18f ? 0.10f * (float) Math.sin(Math.PI * plop / 0.18f) : 0f, y = b.y - 0.62f + bump, al = g.invuln > 0 && (int) (g.time * 14f) % 2 == 0 ? 0.4f : 1f;
        int n = Math.min(5, g.gems);
        float[][] pile = {{-0.42f, 0f}, {0.4f, 0.02f}, {0f, -0.08f}, {-0.2f, -0.32f}, {0.24f, -0.3f}};
        int[] img = {Img.MG_APPLE, Img.MG_PEAR, Img.MG_PEACH, Img.MG_PEAR, Img.MG_APPLE};
        for (int i = n - 1; i >= 0; i--) at(p, img[i], s, cam, cx() + pile[i][0], y - 0.36f + pile[i][1], 0.62f, 0.62f, 20f * pile[i][0], false, al);
        at(p, Img.MG_BASKET, s, cam, cx(), y, 1.75f, 1.12f, 0f, false, al);
    }
}
