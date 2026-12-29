package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Il verme delle sabbie (deserto): il mucchietto di sabbia insegue il robot, si ferma, trema e il verme salta fuori proprio lì. Non lo si può colpire: bisogna fargli ingoiare i barili di dinamite,
 * facendosi inseguire fin sopra uno di loro e togliendosi in tempo. Sei barili e il livello è superato. A ogni salto a vuoto sputa gemme. Il gettone è sotto il teschio di bue: solo il verme lo sposta.
 */
final class MiniWorm extends Mini {
    static final int LIFE = 6, GEMS = 50;
    final List<float[]> barrels = new ArrayList<float[]>();             // {x, y, vy}
    final List<float[]> bits = new ArrayList<float[]>();                // sabbia {x, y, vx, vy, età}
    /** 0 insegue sotto la sabbia, 1 trema, 2 fuori. */
    int mode; float x, t, x0, x1, hurt = 9f, skullT = -1f, nextBarrel = 1f, coinY = -1f; int life, out, leaps; boolean fed;

    MiniWorm(Game g) { super(g, 26, 14); }
    float skullX() { return X1 - 0.6f; }

    @Override Level level() { Level l = field(93, 7, false); barrels.clear(); bits.clear(); mode = 0; x = X0 - 2f; t = 0f; life = LIFE; out = leaps = 0; hurt = 9f; skullT = -1f; nextBarrel = 1f; coinY = -1f; barrels.add(new float[] {X0 + 5f, G, 0f}); barrels.add(new float[] {X0 + 18f, G, 0f}); return l; }
    @Override int goal() { return GEMS; }
    @Override int icon() { return Img.GEM + 3; }
    @Override void hud(Painter p, float sw, float s) { counter(p, sw, s, Img.MG_BARREL, (LIFE - life) + "/" + LIFE, life <= 0, hurt < 0.3f ? 1.4f - hurt : 1f); }
    @Override String status() { return life > 4 ? "HA FAME" : life > 2 ? "È ARRABBIATO" : life > 0 ? "È FURIOSO" : "INDIGESTIONE"; }
    @Override String summary() { return "Barili ingoiati: " + (LIFE - life) + "/" + LIFE + "   Gemme: " + g.gems + "/" + GEMS; }
    @Override String[] rules() { return new String[] {"Il verme ti insegue sotto la sabbia.", "Quando il mucchietto trema, spostati: salta fuori lì!", "Portalo sotto i barili: deve ingoiarne sei.", "Raccogli le gemme che sputa."}; }
    @Override void again() { mode = 0; t = 0f; x = cx() > (X0 + X1) / 2f ? left - 2f : right + 2f; }

    /** Punto del corpo a frazione u dell'arco. */
    private float ax(float u) { return x0 + (x1 - x0) * u; }
    private float ay(float u) { return G + 1.6f - (6.6f + 0.25f * Math.abs(x1 - x0)) * (float) Math.sin(Math.PI * Math.max(0f, Math.min(1f, u))); }
    private float len() { return 0.42f; }
    private float slow() { return 1.55f - 0.07f * (LIFE - life); }

    @Override void step(float dt) {
        clampPlayer(); stepDrops(dt, 6f, 6f); Body b = g.player; float feet = b.y + b.h, rage = LIFE - life; hurt += dt; t += dt;
        if ((nextBarrel -= dt) < 0f) { nextBarrel = 3.2f; if (barrels.size() < 2 && life > 0) { float bx; int tries = 0; do bx = X0 + 2f + (X1 - X0 - 5f) * rnd.nextFloat(); while (tries++ < 40 && (Math.abs(bx - cx()) < 4f || !barrels.isEmpty() && Math.abs(bx - barrels.get(0)[0]) < 6f)); barrels.add(new float[] {bx, -1f, 0f}); } }
        for (float[] q : barrels) if (q[1] < G) { q[2] += 30f * dt; q[1] = Math.min(G, q[1] + q[2] * dt); }
        if (life <= 0) { if (hurt > 1.4f && (drops.isEmpty() || hurt > 6f) && coinY < 0f) g.win(); }
        else if (mode == 0) {
            float v = 6.2f + 0.55f * rage, d = cx() - x; x += Math.max(-v * dt, Math.min(v * dt, d));
            if (t > 1.2f && Math.abs(d) < 0.35f && b.onGround || t > 5f) { mode = 1; t = 0f; }
            if (rnd.nextInt(4) == 0) puff(x, 1, 2.5f);
        } else if (mode == 1) {
            if (rnd.nextInt(2) == 0) puff(x, 1, 5f);
            if (t > 0.80f - 0.045f * rage) {
                mode = 2; t = 0f; fed = false; float dir = cx() >= x ? 1f : -1f, span = life > 4 ? 1.8f : life > 2 ? 4.2f : 6.4f; x0 = x; x1 = x + dir * span; if (x1 < left + 1f || x1 > right - 1f) x1 = x - dir * span; puff(x, 16, 11f);
                for (int i = barrels.size() - 1; i >= 0; i--) if (Math.abs(barrels.get(i)[0] - x) < 1.35f) { barrels.remove(i); fed = true; nextBarrel = 2.2f; }
                if (Math.abs(x - skullX()) < 1.5f && skullT < 0f) { skullT = 0f; if (!g.coinOwned) coinY = G - 4f; }
            }
        } else {
            float u = t / slow();
            if (u < 1f + len()) for (int i = 0; i < 9; i++) { float k = u - len() * i / 9f; if (k <= 0f || k >= 1f) continue; if (Math.abs(ax(k) - cx()) < 0.95f && ay(k) > b.y - 0.6f && ay(k) - 0.6f < feet && g.invuln <= 0f) { g.hurtFrom(ax(k), ay(k)); break; } }
            if (fed && u > 0.42f) { fed = false; life--; hurt = 0f; g.score += 300; g.fx(ax(u), ay(u), Game.FX_COIN); g.fx(ax(u) - 0.6f, ay(u) + 0.5f, Game.FX_HURT); spit(ax(u), ay(u), 6); if (life == 0) g.showToast("Il verme ha fatto indigestione!"); }
            if (u >= 1f + len()) { mode = 0; t = 0f; x = x1; if (life > 0 && ++leaps > 0) spit(x1, G - 1f, 2); puff(x1, 8, 7f); }
        }
        if (skullT >= 0f) skullT += dt;
        if (coinY >= 0f) { coinY = Math.min(G - 0.55f, coinY + 6f * dt); if (Math.abs(skullX() - 1.6f - cx()) < 0.8f && coinY > b.y - 0.4f) { g.fx(skullX() - 1.6f, coinY, Game.FX_COIN); coinY = -1f; g.gotCoin(); } }
        for (int i = bits.size() - 1; i >= 0; i--) { float[] q = bits.get(i); q[4] += dt; q[3] += 30f * dt; q[0] += q[2] * dt; q[1] += q[3] * dt; if (q[4] > 0.8f || q[1] > G + 0.3f) bits.remove(i); }
    }

    private void spit(float px, float py, int n) { for (int i = 0; i < n && g.gems + drops.size() < GEMS; i++) drops.add(new float[] {Math.max(left + 0.8f, Math.min(right - 0.8f, px + (i - (n - 1) / 2f) * 1.25f)), Math.min(py, G - 1.2f) - 0.8f * (i % 2), 0f}); }
    private void puff(float px, int n, float v) { for (int i = 0; i < n; i++) bits.add(new float[] {px + (rnd.nextFloat() - 0.5f) * 1.6f, G - 0.1f, (rnd.nextFloat() - 0.5f) * v, -v * (0.4f + 0.7f * rnd.nextFloat()), 0f}); }

    @Override void behind(Painter p, float s, float cam) {
        for (int c : new int[] {X0 - 4, X0 + 1, X1 - 5, X1 + 4}) p.image(Img.DE_CACTUS, (c - cam) * s, (G - 3.4f - 0.3f * (c % 3)) * s, (2.1f + 0.2f * (c % 3)) * s, (3.45f + 0.3f * (c % 3)) * s, c % 2 == 0, 1f);
        if (skullT < 0f) at(p, Img.MG_SKULL, s, cam, skullX(), G - 0.55f, 1.8f, 1.28f, -8f, false, 1f); else if (skullT < 1.2f) at(p, Img.MG_SKULL, s, cam, skullX() + 5f * skullT, G - 0.55f - 13f * skullT + 14f * skullT * skullT, 1.8f, 1.28f, 500f * skullT, false, 1f);
        if (coinY >= 0f) Renderer.coin(p, (skullX() - 1.6f - cam) * s, coinY * s, 0.95f * s, g.time, 1f);
        for (float[] q : barrels) p.image(Img.MG_BARREL, (q[0] - 0.62f - cam) * s, (q[1] - 1.5f) * s, 1.24f * s, 1.55f * s, false, 1f);
        if (mode == 2) {
            float u = t / slow(); final int n = 16;
            for (int i = n; i >= 0; i--) {
                float k = u - len() * i / n; if (k <= 0.02f || k >= 0.98f) continue; float x = ax(k), y = ay(k), dx = ax(k + 0.01f) - ax(k - 0.01f), dy = ay(k + 0.01f) - ay(k - 0.01f), deg = (float) Math.toDegrees(Math.atan2(dx, -dy));
                float w = (i > n - 5 ? 0.7f + 0.14f * (n - i) : 1.3f + 0.05f) * (hurt < 0.5f ? 1.25f : 1f) * 1.25f;
                if (y > G + 0.9f) continue; if (i == 0) at(p, Img.MG_WORM, s, cam, x, y, 2.3f, 2.3f, deg, false, 1f); else at(p, Img.MG_WORM_SEG, s, cam, x, y, w, w * 0.62f, deg, false, 1f);
            }
        }
    }

    @Override void front(Painter p, float s, float cam) {
        // il terreno copre la parte del verme che è ancora sotto: una striscia di sabbia ridisegnata davanti
        if (mode == 2) for (float q : new float[] {x0, x1}) for (int c = (int) Math.floor(q) - 2; c <= (int) Math.floor(q) + 2; c++) { int xa = Math.round((c - cam) * s), xb = Math.round((c + 1 - cam) * s); for (int y = G; y < ROWS; y++) Walls2D.ground(g.level, p, c, y, xa, Math.round(y * s), xb, Math.round((y + 1) * s), s, 1f); }
        drawDrops(p, s, cam, 6f);
        if (life > 0 && (mode < 2)) { float j = mode == 1 ? 0.10f * (float) Math.sin(clock * 60f) : 0f, h = mode == 1 ? 0.95f : 0.55f + 0.08f * (float) Math.sin(clock * 12f); at(p, Img.FX_MOUND, s, cam, x + j, G - h / 2 + 0.06f, 2.3f, h, 0f, false, 1f); if (mode == 1) for (int k = 0; k < 14; k++) { float u = (clock * 2.4f + k * 0.0714f * 3f) % 1f, side = (k * 0.618f % 1f - 0.5f) * 2f, z = 0.12f + 0.10f * (k * 0.37f % 1f); p.rect((x + side * (0.5f + 0.9f * u) - z / 2 - cam) * s, (G - 0.3f - (2.2f + 1.2f * (k % 3)) * 1.6f * u * (1f - u)) * s, z * s, z * s, (int) (255 * (1f - u * u)) << 24 | (k % 2 == 0 ? 0xE8B870 : 0xC48A48)); }      // la sabbia che ribolle: sta per uscire
        }
        for (float[] q : bits) p.rect((q[0] - 0.07f - cam) * s, (q[1] - 0.07f) * s, 0.15f * s, 0.15f * s, (int) (255 * (1f - q[4] / 0.8f)) << 24 | 0xE0A860);
    }
}
