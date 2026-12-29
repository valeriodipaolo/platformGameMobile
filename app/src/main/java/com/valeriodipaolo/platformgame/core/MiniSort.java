package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Controllo qualità (fabbrica): sul nastro passano robottini. Quelli guasti, con la spia rossa, vanno schiacciati saltandoci sopra; quelli buoni, con la spia verde, devono arrivare in fondo interi.
 * Ogni sbaglio costa un punto vita, e toccare un guasto di fianco dà la scossa. Più avanti ce ne sono con la spia che lampeggia e si decide solo a metà nastro. Quarantacinque giusti e il livello è
 * superato. Il gettone è dentro un robottino spento, che non è né rosso né verde.
 */
final class MiniSort extends Mini {
    static final int NEED = 45, GEMS = 50; static final int OK = 0, BAD = 1, OFF = 2;
    /** {x, tipo, indeciso (1) o no, schiacciato da (-1 no), y}. */
    final List<float[]> bots = new ArrayList<float[]>();
    int sorted, wrong; float next = 1.2f, speed = 2.4f, alarm = 9f, good = 9f, nextOff = 24f; int run, last;

    MiniSort(Game g) { super(g, 28, 14); }

    @Override Level level() { Level l = field(97, 8, false); bots.clear(); sorted = wrong = run = 0; next = 1.2f; speed = 2.4f; nextOff = 24f; alarm = good = 9f; l.belts.add(new float[] {0, W - 1, G, 2.4f}); return l; }
    @Override int goal() { return GEMS; }
    @Override int icon() { return Img.GEM + 3; }
    @Override void hud(Painter p, float sw, float s) { counter(p, sw, s, Img.MG_BOT, sorted + "/" + NEED, sorted >= NEED, good < 0.25f ? 1.35f - good : 1f); }
    @Override String status() { return sorted < 15 ? "PRIMO TURNO" : sorted < 30 ? "SECONDO TURNO" : "STRAORDINARI"; }
    @Override String summary() { return "Pezzi giusti: " + sorted + "/" + NEED + "   Gemme: " + g.gems + "/" + GEMS; }
    @Override String[] rules() { return new String[] {"Spia rossa: è guasto, saltaci sopra!", "Spia verde: è buono, lascialo passare.", "Ogni sbaglio ti costa un punto vita.", "Non toccare i guasti di fianco: danno la scossa."}; }
    @Override void again() { for (int i = bots.size() - 1; i >= 0; i--) if (Math.abs(bots.get(i)[0] - cx()) < 5f) bots.remove(i); }

    private void error(float x) { wrong++; alarm = 0f; g.hurtFrom(x, G - 0.5f); }
    private void gem(float x, float y, int n) { for (int i = 0; i < n && g.gems + drops.size() < GEMS; i++) drops.add(new float[] {Math.max(left + 0.8f, Math.min(right - 0.8f, x + (i - (n - 1) / 2f) * 1.3f)), y, 0f}); }

    @Override void step(float dt) {
        clampPlayer(); stepDrops(dt, 4.5f, 5f); Body b = g.player; float feet = b.y + b.h, k = Math.min(1f, sorted / (float) NEED); alarm += dt; good += dt; speed = 2.4f + 1.7f * k; g.level.belts.get(0)[3] = speed;
        for (float[] q : drops) if (q[2] > 0f) q[0] = Math.min(right - 0.7f, q[0] + 0.35f * speed * dt);
        if ((next -= dt) < 0f && sorted < NEED) {
            next = (1.65f - 0.65f * k) * (0.8f + 0.5f * rnd.nextFloat()); int kind = rnd.nextInt(100) < 48 ? BAD : OK; run = kind == last ? run + 1 : 0; if (run > 2) { kind = 1 - kind; run = 0; } last = kind;
            if (clock > nextOff && !g.coinOwned) { nextOff = clock + 19f; kind = OFF; }
            bots.add(new float[] {left - 0.9f, kind, kind != OFF && sorted >= 15 && rnd.nextInt(100) < 30 ? 1f : 0f, -1f, 0f});
        }
        for (int i = bots.size() - 1; i >= 0; i--) {
            float[] q = bots.get(i); if (q[3] >= 0f) { q[3] += dt; q[0] += speed * dt; if (q[3] > 0.7f) bots.remove(i); continue; }
            q[0] += speed * dt; if (q[2] == 1f && q[0] > (X0 + X1) / 2f - 2f) q[2] = 0f;
            float d = Math.abs(q[0] - cx());
            if (q[0] > right + 0.4f) { bots.remove(i); if (q[1] == BAD) error(right); else if (q[1] == OK) { sorted++; good = 0f; g.score += 20; gem(right - 2.2f, 2.2f, 1); } }
            else if (d < 0.92f && b.vy > 1f && feet > G - 1.75f && feet < G - 0.75f) {
                q[3] = 0f; g.bounce(); g.fx(q[0], G - 1f, Game.FX_STOMP);
                if (q[1] == BAD) { sorted++; good = 0f; g.score += 30; gem(q[0], G - 2.4f, 2); } else if (q[1] == OFF) { g.fx(q[0], G - 1.2f, Game.FX_COIN); g.gotCoin(); } else error(q[0]);
            } else if (q[1] == BAD && q[2] == 0f && d < 0.68f && feet > G - 1.1f && g.invuln <= 0f) { alarm = 0f; g.hurtFrom(q[0], G - 0.5f); }
        }
        if (sorted >= NEED && (drops.isEmpty() || good > 5f) && good > 0.8f) g.win();
    }

    @Override void behind(Painter p, float s, float cam) {
        for (int i = 0; i < 4; i++) { float x = X0 + 2.5f + 7.5f * i; p.image(Img.FA_LAMP, (x - cam) * s, (G - 4.6f) * s, 1.75f * s, 4.6f * s, i % 2 == 0, 1f); }
        for (float[] q : bots) {
            boolean unsure = q[2] == 1f; int img = Img.MG_BOT + (unsure ? (int) (clock * 7f + q[0]) % 2 : (int) q[1]); float j = q[1] == BAD && !unsure ? 0.04f * (float) Math.sin(clock * 55f + q[0]) : 0f;
            if (q[3] >= 0f) p.image(img, (q[0] - 0.95f - cam) * s, (G - 0.42f) * s, 1.9f * s, 0.46f * s, false, Math.min(1f, (0.7f - q[3]) * 3f)); else p.image(img, (q[0] - 0.72f + j - cam) * s, (G - 1.68f) * s, 1.44f * s, 1.73f * s, false, 1f);
            if (q[1] == BAD && !unsure && q[3] < 0f && (int) (clock * 11f + q[0] * 3f) % 4 == 0) for (int i = 0; i < 3; i++) p.rect((q[0] - 0.6f + 1.2f * rnd.nextFloat() - cam) * s, (G - 1.6f + 1.2f * rnd.nextFloat()) * s, 0.09f * s, 0.09f * s, 0xFFFFF0A0);
        }
    }

    @Override void front(Painter p, float s, float cam) {
        Classic2D.belts(g, p, s, cam - 1f, cam + g.viewW + 1f); drawDrops(p, s, cam, 5f);
        for (int sd = 0; sd < 2; sd++) {                                  // le bocche del nastro, ai due bordi dello schermo
            float w = 1.15f, x = sd == 0 ? left - 0.35f : right - w + 0.35f, y = G - 2.6f; p.rect((x - cam) * s, y * s, w * s, 2.6f * s, 0xFF4A5160); p.rect((x - cam) * s, y * s, w * s, 0.16f * s, 0xFFB9C2CF);
            for (int i = 0; i < 5; i++) p.rect((x - cam) * s, (y + 0.42f + 0.42f * i) * s, w * s, 0.18f * s, i % 2 == 0 ? 0xFFF0C020 : 0xFF23262C);
            int lamp = sd == 0 ? 0xFF5CC8FF : alarm < 0.8f && (int) (alarm * 12f) % 2 == 0 ? 0xFFFF3020 : good < 0.5f ? 0xFF5CFF70 : 0xFF3A4350; p.rect((x + w / 2 - 0.22f - cam) * s, (y - 0.36f) * s, 0.44f * s, 0.36f * s, 0xFF20242B); p.rect((x + w / 2 - 0.15f - cam) * s, (y - 0.30f) * s, 0.30f * s, 0.26f * s, lamp);
        }
        if (alarm < 0.35f) p.rect(0, 0, (g.viewW + 1) * s, ROWS * s, (int) (70 * (1f - alarm / 0.35f)) << 24 | 0xFF2010);
    }
}
