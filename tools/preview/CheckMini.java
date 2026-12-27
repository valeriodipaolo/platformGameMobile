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
                boolean at = hunt && !g.coinOwned && h.clock > 20f && h.clock < 40f; for (float[] q : h.items) if (q[3] == MiniHarvest.COIN) at = false;      // cinque giravolte al tronco di mezzo
                if (at) { aim = 18f; if (Math.abs(cx - 18f) < 0.8f && !g.spinning() && g.spinCool <= 0f) { spin = true; hold = 0.1f; } return; }
                for (float[] q : h.items) { if (q[7] != 0f || q[3] == 3f) continue; float eta = q[6] >= 0 ? 0f : (MiniHarvest.HANG - q[4]) + (7.8f - q[1]) / 5.5f, need = Math.abs(q[0] - cx) / 8f; if (need > eta + 0.15f && q[6] < 0) continue; if (q[3] >= 4f) eta -= 1.5f; if (eta < best) { best = eta; aim = q[0]; } }
                for (float[] q : h.items) if (q[3] == 3f && q[7] == 0f && q[6] < 0 && q[1] > 5.3f && Math.abs(q[0] - cx) < 1.2f) { if (rnd.nextBoolean()) { spin = true; hold = 0.2f; } else aim = q[0] > cx ? cx - 2f : cx + 2f; }
            } else if (m instanceof MiniCrates) {
                MiniCrates c = (MiniCrates) m; spin = false;
                if (c.held && !c.drops.isEmpty()) { aim = c.drops.get(0)[0]; return; }
                if (c.held) { jump = rnd.nextInt(3) == 0; aim = 18f; return; }
                float dt = c.vy > 0 ? (7.6f - c.y) / c.vy : 1.2f, x = c.x + (c.vy > 0 ? c.vx * dt : 0f);
                for (int i = 0; i < 3; i++) { if (x < 8.4f) x = 16.8f - x; if (x > 27.6f) x = 55.2f - x; }
                aim = x + (rnd.nextFloat() - 0.5f) * 0.9f;
                float need = Math.abs(x - cx) / 8f + 0.25f, eta = c.vy > 0 ? dt : 1.6f; float[] best = null;                 // intanto che il riccio sta su, si raccoglie
                for (float[] q : c.drops) { float go = Math.abs(q[0] - cx) / 8f, back = Math.abs(q[0] - x) / 8f; if (q[1] > 6.4f && go + back + 0.2f < eta && (best == null || q[2] > best[2])) best = q; }
                if (best != null) aim = best[0];
                if (c.vy > 0 && c.y > 6.0f && Math.abs(c.x - cx) < 1.4f) { spin = rnd.nextInt(3) > 0; hold = 0.25f; }
            } else if (m instanceof MiniSwarm) {
                MiniSwarm w = (MiniSwarm) m; spin = false; float best = 1e9f; aim = cx;
                if (w.queen != null && w.bees.size() < 4) { aim = w.queen[0]; }
                else for (float[] b : w.bees) { float d = Math.abs(b[2] - cx) - 0.4f * b[3]; if (Math.abs(b[2] - 11.5f - 0.5f) < 1f && false) continue; if (d < best) { best = d; aim = b[2]; } }
                if (hunt && !g.coinOwned && w.clock > 5f && w.clock % 14f < 5f) aim = w.right - 1.4f;
                float bd = 1e9f; for (float[] q : w.drops) if (q[1] > w.G - 4f && Math.abs(q[0] - cx) - 2f * q[2] < bd) { bd = Math.abs(q[0] - cx) - 2f * q[2]; aim = q[0]; }
                if (w.coin != null) aim = w.coin[0]; if (w.flower != null && w.flower[1] > 5f) aim = w.flower[0];
                for (float[] q : w.stings) if (q[1] > w.G - 4.8f && Math.abs(q[0] - cx) < 0.8f) aim = q[0] > cx ? cx - 1.4f : cx + 1.4f;
                for (float[] b : w.bees) if (b[4] == 1f && b[3] > w.G - 4.5f && Math.abs(b[2] - cx) < 2.2f) { if (rnd.nextInt(3) > 0) { spin = true; hold = 0.3f; } else aim = b[2] > cx ? cx - 3f : cx + 3f; }
            }
        }
    }

    public static void main(String[] a) {
        boolean ok = true;
        for (int id : new int[] {69, 70, 72}) for (int lv = 0; lv < (id == 69 ? 3 : 2); lv++) {
            int won = 0, gem = 0, coin = 0, n = 24; float dur = 0, got = 0, dead = 0; int min = 999; String fr = "";
            for (int k = 0; k < n; k++) {
                Game g = new Game(new MemorySave(), id); g.viewW = 27f;
                Bot b = new Bot(g, k * 31 + 7, lv == 0 ? 0.12f : lv == 1 ? 0.30f : 0.55f, lv == 0 ? 0.15f : lv == 1 ? 0.55f : 1.3f, lv < 2);
                float t = 0; for (; t < 480f && g.state != Game.WON && g.state != Game.GAME_OVER; t += 1f / 60) b.step(1f / 60);
                if (g.mini instanceof MiniHarvest) fr += ((MiniHarvest) g.mini).fruits + " ";
                if (g.state == Game.WON) won++; if (g.gemOwned) gem++; if (g.coinOwned) coin++; dur += t; got += g.gems; min = Math.min(min, g.gems); dead += Game.START_LIVES - g.lives;
            }
            System.out.printf("%-14s %-7s finiti %d/%d  gemma %d  gettone %d  durata %.0f s  presi %.0f (min %d) di %d  vite perse %.1f %s%n", Levels.NAMES[id], lv == 0 ? "medio" : lv == 1 ? "scarso" : "pessimo", won, n, gem, coin, dur / n, got / n, min, new Game(new MemorySave(), id).gemTotal, dead / n, fr);
            if (lv < 2 && won < n || lv < 2 && coin == 0 || lv == 0 && gem < n / 6) { ok = false; System.out.println("FALLITO"); }
        }
        Game z = new Game(new MemorySave(), 69); z.viewW = 27f;                    // chi sta fermo non lo supera, e un tocco lo fa ricominciare da capo
        for (float t = 0; t < 200f && z.state != Game.GAME_OVER; t += 1f / 60) { z.setInput(false, false, t > 1f && t < 1.1f); z.update(1f / 60); }
        boolean lost = z.state == Game.GAME_OVER; for (int i = 0; i < 120; i++) z.update(1f / 60); z.tap();
        if (!lost || z.state != Game.PLAYING || !z.mini.waiting) { ok = false; System.out.println("FALLITO raccolta: fermi si perde e si riprova"); }
        {   // lo sciame: un pungiglione a segno costa un punto vita anche girando, e anche mentre si lampeggia per il colpo di prima
            Game s = new Game(new MemorySave(), 72); s.viewW = 27f; s.mini.waiting = false; MiniSwarm q = (MiniSwarm) s.mini; int hp = s.hp, hits = 0;
            for (int i = 0; i < 30; i++) { s.setInput(false, false, false); s.update(1f / 60); }
            for (int k = 0; k < 2; k++) {
                s.setInput(false, false, false, true); for (int i = 0; i < 6; i++) { q.stings.clear(); s.update(1f / 60); }
                boolean turning = s.spinning(); q.stings.clear(); q.stings.add(new float[] {s.player.x + s.player.w / 2, s.player.y - 0.3f, 0f, 6f});
                for (int i = 0; i < 12; i++) { s.update(1f / 60); while (q.stings.size() > 1) q.stings.remove(1); }
                if (turning && s.hp == hp - 1) hits++; hp = s.hp; s.setInput(false, false, false, false); for (int i = 0; i < 45; i++) { q.stings.clear(); s.update(1f / 60); }
            }
            if (hits != 2) { ok = false; System.out.println("FALLITO sciame: il pungiglione toglie un punto vita anche girando (" + hits + " su 2)"); } else System.out.println("OK   sciame: la giravolta non ferma i pungiglioni, ogni colpo costa un punto vita");
        }
        if (ok) System.out.println("TUTTO OK: minigiochi 2D");
    }
}
