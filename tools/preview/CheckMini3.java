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

        private void fly(MiniFlight q) {
            float[] to = null; for (float[] o : q.rings) if (o[3] == 0f) { to = o; break; }
            if (to == null) { jx = jy = 0; return; }
            float tx = to[0], ty = to[1] - 0.4f;
            if (hunt && !w.coinOwned && q.z > 735 && q.z < 790) { tx = q.coin[0]; ty = q.coin[1] - 0.6f; }
            else for (float[] o : q.isles) if (o[2] > q.z && o[2] < q.z + 26 && Math.abs(o[0] - tx) < o[3] + 1f && ty < o[1] + 0.42f * o[3] + 1f && ty > o[1] - 1.85f * o[3]) ty = o[1] + o[3] * 0.42f + 1.8f;
            boolean side = false; for (float[] o : q.gems) if (o[3] == 0f && o[2] > q.z + 1f && o[2] < to[2] && !side) { tx = o[0]; ty = o[1] - 0.6f; side = true; to = o; }
            for (float[] o : q.storms) if (o[3] < 0 && Math.abs(o[2] - q.z) < 4f && Math.hypot(o[0] - q.x, o[1] - q.y) < 3f) s = true;
            tx += off; ty += off * 0.7f;
            float dx = tx - q.x, dy = ty - q.y, k = Math.max(0.35f, (to[2] - q.z) / 17f);
            jx = Math.abs(dx) < 0.4f ? 0 : Math.max(-1, Math.min(1, dx / k / 7f)); jy = Math.abs(dy) < 0.4f ? 0 : Math.max(-1, Math.min(1, dy / k / 6f));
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
        if (ok) System.out.println("TUTTO OK: minigiochi 3D");
    }
}
