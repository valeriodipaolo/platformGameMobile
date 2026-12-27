package com.valeriodipaolo.platformgame.core;

/** I minigiochi 2D: un giocatore automatico medio e uno scarso li finiscono? Quanto durano, quanto prendono, il gettone si può avere? Con -Dv=1 stampa le partite. */
public final class CheckMini {
    /** Un giocatore finto: guarda ogni r secondi, sbaglia di e caselle. */
    public static final class Bot {
        final Game g; final java.util.Random rnd; final float r, e; float t, aim = 18f; boolean jump, spin; float hold; final boolean hunt;
        public Bot(Game g, long seed, float r, float e, boolean hunt) { this.g = g; rnd = new java.util.Random(seed); this.r = r; this.e = e; this.hunt = hunt; }

        public void step(float dt) {
            Mini m = g.mini;
            if (m.waiting) { g.setInput(false, false, m.shown > 0.6f && (int) (m.shown * 10) % 2 == 0, false); g.update(dt); return; }
            t -= dt; hold -= dt; jump = false;
            if (t <= 0f) { t = r * (0.7f + 0.6f * rnd.nextFloat()); look(m); aim += (rnd.nextFloat() * 2 - 1) * e; }
            float d = aim - m.cx(); boolean l = d < -0.18f, rr = d > 0.18f;
            g.setInput(l, rr, jump, spin && hold > 0f); g.update(dt);
        }

        private void look(Mini m) {
            float cx = m.cx();
            if (m instanceof MiniHarvest) {
                MiniHarvest h = (MiniHarvest) m; float best = 1e9f; aim = cx; spin = false;
                if (hunt && !g.coinOwned && h.clock % 26f > 13f && h.items.size() < 3) { float tr = new float[] {11.6f, 18f, 24.4f}[(int) (h.clock / 26f) % 3]; aim = tr; if (Math.abs(cx - tr) < 0.8f) { spin = true; hold = 0.2f; } }
                for (float[] q : h.items) { if (q[7] != 0f || q[3] == 3f) continue; float eta = q[6] >= 0 ? 0f : (MiniHarvest.HANG - q[4]) + (7.8f - q[1]) / 5.5f, need = Math.abs(q[0] - cx) / 8f; if (need > eta + 0.15f && q[6] < 0) continue; if (q[3] == 4f) eta -= 3f; if (eta < best) { best = eta; aim = q[0]; } }
                for (float[] q : h.items) if (q[3] == 3f && q[7] == 0f && q[6] < 0 && q[1] > 5.3f && Math.abs(q[0] - cx) < 1.2f) { if (rnd.nextBoolean()) { spin = true; hold = 0.2f; } else aim = q[0] > cx ? cx - 2f : cx + 2f; }
            } else if (m instanceof MiniCrates) {
                MiniCrates c = (MiniCrates) m; spin = false;
                if (c.held) { jump = rnd.nextInt(3) == 0; aim = 18f; return; }
                float dt = c.vy > 0 ? (7.6f - c.y) / c.vy : 1.2f, x = c.x + (c.vy > 0 ? c.vx * dt : 0f);
                for (int i = 0; i < 3; i++) { if (x < 8.4f) x = 16.8f - x; if (x > 27.6f) x = 55.2f - x; }
                aim = x + (rnd.nextFloat() - 0.5f) * 0.9f;
                if (c.vy > 0 && c.y > 6.2f && Math.abs(c.x - cx) < 1.4f) { spin = rnd.nextInt(3) > 0; hold = 0.25f; }
            } else if (m instanceof MiniSwarm) {
                MiniSwarm w = (MiniSwarm) m; spin = true; hold = 1f; float best = 1e9f; aim = cx;
                if (w.queen != null && w.bees.size() < 4) { aim = w.queen[0]; }
                else for (float[] b : w.bees) { float d = Math.abs(b[2] - cx) - 0.4f * b[3]; if (Math.abs(b[2] - 11.5f - 0.5f) < 1f && false) continue; if (d < best) { best = d; aim = b[2]; } }
                for (int c : new int[] {11, 17, 23}) if (Level.crate(g.level.get(c, 6)) || Level.crate(g.level.get(c + 1, 6))) if (aim > c - 0.3f && aim < c + 2.3f) aim = aim < c + 1 ? c - 0.4f : c + 2.4f;
                if (hunt && !g.coinOwned && w.clock > 5f && w.clock % 14f < 5f) aim = 26.7f;
                if (w.coin != null) aim = w.coin[0]; if (w.flower != null && w.flower[1] > 5f) aim = w.flower[0];
                for (float[] q : w.stings) if (q[1] > 4.2f && Math.abs(q[0] - cx) < 0.8f) aim = q[0] > cx ? cx - 1.4f : cx + 1.4f;
                for (float[] b : w.bees) if (b[4] == 1f && b[3] > 4.5f && Math.abs(b[2] - cx) < 2.2f) aim = b[2] > cx ? cx - 3f : cx + 3f;
            }
        }
    }

    public static void main(String[] a) {
        boolean ok = true;
        for (int id : new int[] {69, 70, 72}) for (int lv = 0; lv < 2; lv++) {
            int won = 0, gem = 0, coin = 0, n = 24; float dur = 0, got = 0, dead = 0; int min = 999;
            for (int k = 0; k < n; k++) {
                Game g = new Game(new MemorySave(), id); g.viewW = 27f;
                Bot b = new Bot(g, k * 31 + 7, lv == 0 ? 0.12f : 0.30f, lv == 0 ? 0.15f : 0.55f, true);
                float t = 0; for (; t < 480f && g.state != Game.WON && g.state != Game.GAME_OVER; t += 1f / 60) b.step(1f / 60);
                if (g.state == Game.WON) won++; if (g.gemOwned) gem++; if (g.coinOwned) coin++; dur += t; got += g.gems; min = Math.min(min, g.gems); dead += Game.START_LIVES - g.lives;
            }
            System.out.printf("%-14s %-7s finiti %d/%d  gemma %d  gettone %d  durata %.0f s  presi %.0f (min %d) di %d  vite perse %.1f%n", Levels.NAMES[id], lv == 0 ? "medio" : "scarso", won, n, gem, coin, dur / n, got / n, min, new Game(new MemorySave(), id).gemTotal, dead / n);
            if (won < n || lv == 0 && gem < n * 2 / 3 || coin == 0) { ok = false; System.out.println("FALLITO"); }
        }
        if (ok) System.out.println("TUTTO OK: minigiochi 2D");
    }
}
