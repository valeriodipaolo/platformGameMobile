package com.valeriodipaolo.platformgame.core;

/** I minigiochi 2D: un giocatore automatico medio e uno scarso li finiscono? Quanto durano, quanto prendono, il gettone si può avere? Con -Dv=1 stampa le partite. */
public final class CheckMini {
    /** Un giocatore finto: guarda ogni r secondi, sbaglia di e caselle. */
    public static final class Bot {
        final Game g; final java.util.Random rnd; final float r, e; float t, aim = 18f; boolean jump, spin; float hold; float[] to; final boolean hunt;
        public Bot(Game g, long seed, float r, float e, boolean hunt) { this.g = g; rnd = new java.util.Random(seed); this.r = r; this.e = e; this.hunt = hunt; }

        public void step(float dt) {
            Mini m = g.mini;
            if (m.waiting) { g.setInput(false, false, m.shown > 0.6f && (int) (m.shown * 10) % 2 == 0, false); g.update(dt); return; }
            t -= dt; hold -= dt; jump = false;
            if (t <= 0f) { t = r * (0.7f + 0.6f * rnd.nextFloat()); look(m); aim += (rnd.nextFloat() * 2 - 1) * e; }
            float d = aim - m.cx(); boolean l = d < -0.18f, rr = d > 0.18f;
            g.setInput(l, rr, jump || (m instanceof MiniClimb || m instanceof MiniDig || m instanceof MiniSort) && hold > 0f && !g.player.onGround, spin && hold > 0f); g.update(dt);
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
            } else if (m instanceof MiniClimb) {      // sale sull'appoggio dopo: ci si mette sotto il bordo e salta tenendo premuto
                MiniClimb c = (MiniClimb) m; spin = false; float feet = g.player.y + g.player.h; Body bd = g.player;
                if (!bd.onGround && to != null && to[1] < 14f) { aim = to[0] + to[2] / 2; return; }      // in volo si tiene la mira scelta da terra
                to = null; boolean den = false;
                float[] nest = null; if (hunt && !g.coinOwned) for (float[] q : c.nests) if (q[2] == 1f && q[1] < feet + 1.5f && q[1] > feet - 7f && q[1] < 11f) nest = q;
                if (nest != null) {                       // verso il nido, di appoggio in appoggio
                    if (Math.abs(nest[1] - feet) < 0.4f && Math.abs(nest[0] - cx) < 2f) { aim = nest[0]; return; }
                    float near = 1e9f; for (float[] q : c.holds) { float mid = q[0] + q[2] / 2, gapx = Math.max(0f, Math.abs(mid - cx) - q[2] / 2), up = feet - q[1]; if (up > 4.3f || up < -2.6f || gapx > (up > 3.2f ? 4.2f : 5.4f) || q[7] >= 0f || Math.abs(up) < 0.1f && gapx < 0.1f || q[1] > 11.5f) continue; float v = Math.abs(mid - nest[0]) + 0.6f * Math.abs(q[1] - nest[1]); if (v < near) { near = v; to = q; } }
                    if (to != null) { aim = to[0] + to[2] / 2; jump = true; hold = 0.6f; return; }
                }
                if (feet < 9.5f && bd.onGround && rnd.nextInt(3) > 0) for (float[] q : c.crates) if (q[1] > feet - 4f && q[1] < feet + 0.2f && Math.abs(q[0] - cx) < 4.4f && c.up > 1f) { to = new float[] {q[0] - 0.4f, q[1] - 0.5f, 0.8f}; aim = q[0]; jump = true; hold = 0.6f; return; }      // le casse: ci si salta sopra (o ci si batte la testa)
                float[] gem = null; for (float[] q : c.gems) if (Math.abs(q[1] + 0.75f - feet) < 0.5f && Math.abs(q[0] - cx) < 2.2f) gem = q;
                if (gem != null && c.up > 1f && feet < 9f) { aim = gem[0]; return; }      // la gemma su questo stesso appoggio
                if (to == null) for (int pass = 0; pass < 2 && to == null; pass++) for (float[] q : c.holds) if (q[1] < feet - 0.5f && q[1] > feet - 4.3f && q[1] > 0.8f && q[7] < 0f && Math.abs(q[0] + q[2] / 2 - cx) - q[2] / 2 < (feet - q[1] > 3.4f ? 4.4f : 5.2f)) {
                    boolean has = false; for (float[] k : c.gems) if (Math.abs(k[1] + 0.75f - q[1]) < 0.3f && k[0] > q[0] - 0.2f && k[0] < q[0] + q[2] + 0.2f) has = true;
                    if (pass == 0 && !(has && feet < 9f)) continue; if (to == null || q[1] < to[1] - 0.3f && pass == 1 || has && q[1] > to[1]) to = q; }
                if (to == null) { aim = cx; return; }
                aim = to[0] + to[2] / 2; if (den) { aim = to[0] + 0.4f; return; }
                if (c.clock > 0.3f) { jump = true; hold = 0.6f; }
            } else if (m instanceof MiniDig) {          // segue "fuoco": il primo giro a tentoni, poi si mette sopra e scava; da una buca profonda esce saltando
                MiniDig d = (MiniDig) m; spin = false; float feet = g.player.y + g.player.h; if (d.chest == null) return;
                int c = d.chest[0]; float far = Math.abs(c + 0.5f - cx); boolean secret = hunt && !g.coinOwned && d.found >= 1;
                if (secret) c = d.palm(); else if (d.found >= 2 && d.wave < 5 && d.found < 5) { float best = 1e9f; for (int[] q : d.buried) { boolean low = q[1] > d.S + 4; float v = Math.abs(q[0] - cx) + 2f * (q[1] - d.S); if (!low && v < best) { best = v; c = q[0]; } } if (d.buried.isEmpty()) c = d.chest[0]; }
                aim = c + 0.5f + (secret || far < 0.75f || r < 0.2f ? 0f : (rnd.nextFloat() - 0.5f) * 1.2f); if (r > 0.2f) aim = c + 0.5f + (aim - c - 0.5f) * 0.4f;
                for (float[] q : d.crabs) if (Math.abs(q[0] - cx) < 2.0f && Math.abs(q[1] - feet) < 1f && g.player.onGround) { jump = true; hold = 0.3f; }
                if (Math.abs(aim - cx) < 0.32f && g.player.onGround) { jump = true; hold = 0.16f; } else if (feet > d.S + 0.5f && g.player.onGround) { jump = true; hold = 0.6f; }
            } else if (m instanceof MiniWorm) {
                MiniWorm w = (MiniWorm) m; spin = false; float best = 1e9f, bx = cx; for (float[] q : w.barrels) if (q[1] >= w.G - 0.1f && Math.abs(q[0] - cx) < best) { best = Math.abs(q[0] - cx); bx = q[0]; }
                if (hunt && !g.coinOwned && w.life < 6) { bx = w.skullT >= 0f ? w.skullX() - 1.6f : w.skullX() - 0.5f; if (w.coinY >= 0f && w.mode != 2) { aim = bx; return; } }
                float[] gem = null; for (float[] q : w.drops) if (gem == null || q[2] > gem[2]) gem = q;
                if (w.mode == 0) aim = gem != null && w.t < 1.0f + r * 2f ? gem[0] : bx; else if (w.mode == 1) { aim = cx > w.x ? w.x + 4.5f : w.x - 4.5f; if (aim < w.left + 1f) aim = w.x + 5f; if (aim > w.right - 1f) aim = w.x - 5f; }
                else { float a = Math.min(w.x0, w.x1), z = Math.max(w.x0, w.x1); aim = cx < (a + z) / 2f ? a - 3f : z + 3f; if (gem != null && (gem[0] < a - 1.5f || gem[0] > z + 1.5f)) aim = gem[0]; if (aim < w.left + 0.5f || aim > w.right - 0.5f) aim = (a + z) / 2f; }
            } else if (m instanceof MiniSort) {
                MiniSort q0 = (MiniSort) m; spin = false; float[] best = null; for (float[] q : q0.bots) if (q[3] < 0f && (q[1] == MiniSort.BAD && q[2] == 0f || q[1] == MiniSort.OFF && hunt) && (best == null || q[0] > best[0]) && (q[0] - cx) < 7f) best = q;
                float[] gem = null; for (float[] q : q0.drops) if (Math.abs(q[0] - cx) < 5f) gem = q;
                if (best == null) { aim = gem != null ? gem[0] : 18f; for (float[] q : q0.bots) if (q[1] == MiniSort.BAD && Math.abs(q[0] - cx) < 1.6f && g.player.onGround) { jump = true; hold = 0.3f; } return; }
                float lead = q0.speed * 0.42f; if (!g.player.onGround) { aim = best[0] + 0.12f * q0.speed; return; }
                aim = best[0] + 2.1f; if (best[0] + lead > cx - 1.3f && Math.abs(best[0] - cx) > 0.7f) { jump = true; hold = 0.22f; aim = best[0] + lead; }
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

    /** L'arrampicata: le gemme fuori strada il robot di prova non le va a cercare; almeno metà deve prenderle passando. */
    static int g0(int id) { return new Game(new MemorySave(), id).gemTotal; }
    public static void main(String[] a) {
        boolean ok = true;
        for (int id : new int[] {69, 70, 72, 85, 89, 93, 97}) for (int lv = 0; lv < (id == 69 ? 3 : 2); lv++) {
            int won = 0, gem = 0, coin = 0, n = 24; float dur = 0, got = 0, dead = 0; int min = 999; String fr = "";
            for (int k = 0; k < n; k++) {
                Game g = new Game(new MemorySave(), id); g.viewW = 27f;
                Bot b = new Bot(g, k * 31 + 7, lv == 0 ? 0.12f : lv == 1 ? 0.30f : 0.55f, lv == 0 ? 0.15f : lv == 1 ? 0.55f : 1.3f, lv < 2);
                float t = 0; for (; t < 480f && g.state != Game.WON && g.state != Game.GAME_OVER; t += 1f / 60) b.step(1f / 60);
                if (g.mini instanceof MiniHarvest) fr += ((MiniHarvest) g.mini).fruits + " ";
                if (g.mini instanceof MiniClimb && g.state == Game.WON && ((MiniClimb) g.mini).placed() != MiniClimb.GEMS) fr += "MESSE " + ((MiniClimb) g.mini).placed() + " ";
                if (g.state == Game.WON) won++; if (g.gemOwned) gem++; if (g.coinOwned) coin++; dur += t; got += g.gems; min = Math.min(min, g.gems); dead += Game.START_LIVES - g.lives;
            }
            System.out.printf("%-14s %-7s finiti %d/%d  gemma %d  gettone %d  durata %.0f s  presi %.0f (min %d) di %d  vite perse %.1f %s%n", Levels.NAMES[id], lv == 0 ? "medio" : lv == 1 ? "scarso" : "pessimo", won, n, gem, coin, dur / n, got / n, min, new Game(new MemorySave(), id).gemTotal, dead / n, fr);
            if (lv < 2 && won < (id == 85 ? n - 2 : n) || lv < 2 && coin == 0 || lv == 0 && (id == 85 ? min < g0(id) * 0.25f : id == 97 ? min < g0(id) / 2 : gem < n / 6)) { ok = false; System.out.println("FALLITO"); }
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
