package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.*;

/** I minigiochi 3D giocati da un giocatore finto, medio e scarso: si finiscono? Quanto durano, chi vince? */
public final class CheckMini3 {
    public static final class Bot {
        final World3D w; final java.util.Random r; final float slow, err; float t, jx, jy, off; boolean j, s; public boolean hunt;
        public Bot(World3D w, long seed, float slow, float err) { this.w = w; r = new java.util.Random(seed); this.slow = slow; this.err = err; }
        public void step(float dt) {
            Mini3 m = w.mini;
            if (m.waiting) { w.setInput(0, 0, m.shown > 0.6f && (int) (m.shown * 10) % 2 == 0, false); w.update(dt); return; }
            t -= dt; j = s = false;
            if (t <= 0f) { t = slow * (0.7f + 0.6f * r.nextFloat()); off = (r.nextFloat() * 2 - 1) * err; if (m instanceof MiniRace) race((MiniRace) m); else if (m instanceof MiniFlight) fly((MiniFlight) m); else if (m instanceof MiniFire) fire((MiniFire) m); }
            w.setInput(jx, jy, j, s); w.update(dt);
        }

        /** Punta la levetta sulla prossima cosa da prendere (anello o gemma) e, se in quella corsia arriva qualcosa, si sposta di lato. */
        private void fly(MiniFlight q) {
            float tx = 0f, ty = 0f, near = 1e9f; boolean ring = false;
            for (float[] o : q.rings) if (o[3] == 0f && o[2] > q.z + 0.5f && o[2] < near) { near = o[2]; tx = o[0] - MiniFlight.px(o[2]); ty = o[1] - 0.5f - MiniFlight.py(o[2]); ring = true; }
            for (float[] o : q.gems) if (o[3] == 0f && o[2] > q.z + 0.5f && o[2] < near) { near = o[2]; tx = o[0] - MiniFlight.px(o[2]); ty = o[1] - 0.6f - MiniFlight.py(o[2]); ring = false; }
            if (hunt && !w.coinOwned && q.z > 715 && q.z < 789) { jx = 0f; jy = -1f; return; }
            for (float[] o : q.owls) if (o[3] < 0 && Math.abs(o[2] - q.z) < 4f && Math.hypot(o[0] - q.x, o[1] - q.y) < 3f) s = true;
            java.util.List<float[]> bad = new java.util.ArrayList<float[]>();
            for (float[] o : q.meteors) if (o[2] > q.z - 1f && o[2] < q.z + 13f && o[2] < near + 6f) bad.add(new float[] {o[0], o[1] - 0.5f});
            for (float[] o : q.owls) if (o[3] < 0 && o[2] > q.z - 1f && o[2] < q.z + 13f && o[2] < near + 6f) bad.add(new float[] {o[0] - MiniFlight.px(o[2]), o[1] - 0.5f - MiniFlight.py(o[2])});
            for (int k = 0; k < 2; k++) for (float[] b : bad) { float dx = tx - b[0], dy = ty - b[1], d = (float) Math.hypot(dx, dy); if (d < 2.6f) { if (d < 0.1f) { dx = q.ox < 0f ? -1f : 1f; dy = 0f; d = 1f; } tx = b[0] + dx / d * 2.9f; ty = b[1] + dy / d * 2.9f; } }
            jx = Math.max(-1f, Math.min(1f, (tx + off) / MiniFlight.REACH_X)); jy = Math.max(-1f, Math.min(1f, (ty + off * 0.7f) / MiniFlight.REACH_Y));
        }

        private void fire(MiniFire q) {
            float tx = 0, tz = 0, best = 1e9f;
            boolean need = q.water < 1f || q.fires.isEmpty() && q.water < MiniFire.TANK;
            if (!need) for (float[] f : q.fires) { float d = (float) Math.hypot(f[0] - q.x, f[1] - q.z) - 3f * f[2]; for (float[] t : q.trees) if (t[2] < 1f && Math.hypot(t[0] - f[0], t[1] - f[1]) < 2.4f) d -= 3f; if (d < best) { best = d; tx = f[0]; tz = f[1]; } }
            if (hunt && !need && q.fires.isEmpty() && !w.coinOwned) { tx = q.stump[0]; tz = q.stump[1]; best = 0f; if (Math.hypot(tx - q.x, tz - q.z) < 2.6f && q.stump[2] < 3f) s = true; }
            boolean box = false; if (q.fires.isEmpty() || !need && best > 6f) for (float[] c : q.crates) { float d = (float) Math.hypot(c[0] - q.x, c[1] - q.z); if (!box || d < best) { best = d; tx = c[0]; tz = c[1]; box = true; } }
            if (box && q.water > 2.5f && best < 1.7f) { s = true; return; } if (box && best < 2.6f && q.ground) j = true;
            float dx = tx + off - q.x, dz = tz + off - q.z, l = (float) Math.hypot(dx, dz);
            if (!need && !box && !q.fires.isEmpty() && l < 2.4f) { s = true; jx = jy = 0; return; }
            if (l < 0.6f) { jx = jy = 0; return; }
            jx = dx / l; jy = dz / l;
        }

        private void race(MiniRace q) {
            MiniRace.Sled me = q.me; float to = me.lat, near = 1e9f;
            for (float[] o : q.things) { if (o[3] >= 0 || o[1] < me.z + 1f || o[1] > me.z + 38f || o[1] > near) continue; int k = (int) o[0]; if ((k == MiniRace.CRATE || k == MiniRace.BOOST || k == MiniRace.PINWHEEL || k == MiniRace.RAMP) && Math.abs(o[2] - me.lat) < 0.45f * (o[1] - me.z) + 0.6f) { near = o[1]; to = o[2]; } }
            for (int k = 0; k < 2; k++) for (float[] o : q.things) {
                if (o[0] != MiniRace.ROCK && o[0] != MiniRace.SNOWMAN || o[3] >= 0 || o[1] < me.z + 1f || o[1] > me.z + 24f || o[1] > near + 1f) continue;
                if (Math.abs(o[2] - to) < 1.3f) to = o[2] + (o[2] > 0 ? -1.6f : 1.6f);
            }
            for (float[] o : q.things) if (o[0] == MiniRace.PINWHEEL && o[3] < 0 && o[1] > me.z - 1f && o[1] < me.z + 7f && Math.abs(o[2] - me.lat) < 1.9f) s = true;
            for (MiniRace.Sled e : q.sleds) if (e != me && Math.abs(e.z - me.z) < 2f && Math.abs(e.lat - me.lat) < 1.9f && r.nextInt(3) == 0) s = true;
            to += off; if (hunt && me.z > 812 && me.z < 868) to = me.z < 851 ? -4.55f : -5.2f; jx = Math.abs(to - me.lat) < 0.3f ? 0 : to > me.lat ? 1 : -1; jy = 0;
        }
    }

    static boolean say(boolean c, String s) { System.out.println((c ? "OK   " : "FALLITO ") + s); return c; }

    /** Il volo (livello 59): i comandi e le corsie. */
    static boolean flight() {
        boolean ok = true;
        World3D w = new World3D(new MemorySave(), 74); MiniFlight q = (MiniFlight) w.mini; q.waiting = false;
        for (int i = 0; i < 60; i++) { w.setInput(0, 0, false, false); w.update(1f / 60f); }
        float still = 0f; for (int i = 0; i < 300; i++) { w.setInput(0, 0, false, false); w.update(1f / 60f); still = Math.max(still, (float) Math.hypot(q.ox, q.oy)); }
        int n = 0; while (q.ox < 0.9f * MiniFlight.REACH_X && n < 200) { w.setInput(1, 0, false, false); w.update(1f / 60f); n++; }
        float over = 0f; for (int i = 0; i < 30; i++) { w.setInput(1, 0, false, false); w.update(1f / 60f); over = Math.max(over, q.ox); }
        int b = 0; while (q.ox > 0.1f * MiniFlight.REACH_X && b < 200) { w.setInput(0, 0, false, false); w.update(1f / 60f); b++; }
        ok &= say(still < 0.05f && n < 32 && b < 32 && over < MiniFlight.REACH_X * 1.03f, "volo: senza toccare niente resta in strada (" + still + " m); a fondo corsa in " + n / 60f + " s, in mezzo in " + b / 60f + " s, senza oltrepassare");
        int gemsSafe = 0, ringsSafe = 0;
        for (float[] m : q.meteors) {
            for (float[] g : q.gems) if (Math.abs(g[2] - m[2]) < 7f && Math.hypot(g[0] - MiniFlight.px(g[2]) - m[0], g[1] - MiniFlight.py(g[2]) - m[1]) < 3f) gemsSafe++;
            for (float[] g : q.rings) if (Math.abs(g[2] - m[2]) < 6f) ringsSafe++;
        }
        for (float[] m : q.owls) for (float[] g : q.gems) if (Math.abs(g[2] - m[2]) < 7f && Math.hypot(g[0] - m[0], g[1] - m[1]) < 3f) gemsSafe++;
        ok &= say(gemsSafe == 0 && ringsSafe == 0, "volo: meteore e gufi non stanno mai nella corsia delle gemme, né sugli anelli (" + gemsSafe + ", " + ringsSafe + ")");
        boolean same = true; for (float[] g : q.gems) if (Math.hypot((g[0] - MiniFlight.px(g[2])) / MiniFlight.REACH_X, (g[1] - 0.6f - MiniFlight.py(g[2])) / MiniFlight.REACH_Y) > 1.02) same = false;
        ok &= say(same, "volo: ogni gemma si raggiunge con la levetta");
        int best = 0, hit = 0; for (int k = 0; k < 8; k++) {
            World3D v = new World3D(new MemorySave(), 74); v.charge = 0f; Bot t = new Bot(v, k, 0.16f, 0.35f); int hp = v.hp;
            for (float s = 0; s < 200f && v.state != World3D.WON && v.state != World3D.GAME_OVER; s += 1f / 60) { t.step(1f / 60); if (v.hp < hp) hit++; hp = v.hp; }
            if (v.gemOwned) best++;
        }
        ok &= say(best >= 6 && hit <= 6, "volo: puntando la levetta si prendono tutte le gemme (" + best + " volte su 8) e si schivano le meteore senza energia (colpi " + hit + " in 8 partite)");
        World3D z = new World3D(new MemorySave(), 74); z.mini.waiting = false; int h0 = 0, hp = z.hp; for (float s = 0; s < 200f && z.state == World3D.PLAYING; s += 1f / 60) { z.setInput(0, 0, false, false); z.update(1f / 60); if (z.hp < hp) h0++; hp = z.hp; }
        return say(h0 >= 3 && z.state != World3D.WON, "volo: chi non tocca niente viene colpito e non vince (colpi " + h0 + ", anelli " + ((MiniFlight) z.mini).taken + ")") & ok;
    }

    private static final int[] IDS = {71, 73, 74};

    public static void main(String[] a) {
        boolean ok = true;
        for (int id : IDS) for (int lv = 0; lv < 2; lv++) {
            int won = 0, gem = 0, coin = 0, n = 24; float dur = 0; String res = "";
            for (int k = 0; k < n; k++) {
                World3D w = new World3D(new MemorySave(), id); Bot b = new Bot(w, k * 17 + 3, lv == 0 ? 0.14f : 0.35f, lv == 0 ? 0.3f : 1.1f); b.hunt = k % 2 == 0;
                float t = 0; for (; t < 420f && w.state != World3D.WON && w.state != World3D.GAME_OVER; t += 1f / 60) b.step(1f / 60);
                if (w.state == World3D.WON) won++; if (w.gemOwned) gem++; if (w.coinOwned) coin++; dur += t; res += " " + (w.mini instanceof MiniRace ? ((MiniRace) w.mini).rank() + ":" : "") + w.mini.count().split("/")[0];
            }
            System.out.printf("%-20s %-7s finiti %d/%d  gemma %d  gettone %d  durata %.0f s |%s%n", Levels.NAMES[id], lv == 0 ? "medio" : "scarso", won, n, gem, coin, dur / n, res);
            if (id == 74 && won < n || lv == 0 && won < n * 3 / 4 || won < n / 2 || lv == 0 && (gem < n / 24 || coin == 0)) { ok = false; System.out.println("FALLITO"); }
        }
        float flat = 9f; for (float z = 12f; z < MiniRace.LEN; z += 0.5f) flat = Math.min(flat, MiniRace.slope(z));
        ok &= say(flat > 0.02f && MiniRace.slope(1f) < 0.02f, "slitte: dal cancelletto al traguardo la pista scende sempre (pendenza minima " + flat + ")");
        ok &= flight();
        if (ok) System.out.println("TUTTO OK: minigiochi 3D");
    }
}
