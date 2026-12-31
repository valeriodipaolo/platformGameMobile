package com.valeriodipaolo.platformgame.core3d;

/**
 * Casse libere: di legno, appoggiate dove capita fuori dalla strada (spuntoni, terrazze), non sulle caselle del sentiero. Si comportano come le altre: da sopra ci si rimbalza e si rompono, la giravolta le
 * rompe, di fianco fermano; se si toglie quella sotto, quella sopra scende.
 */
final class Loose {
    private Loose() {}
    static final float H = 0.96f, HALF = 0.48f;

    /** {x, quota del fondo, z, 1 = intera, quota di appoggio, perno x, perno z del gruppo (nelle curve girano tutte insieme)}. */
    static void add(World3D w, float x, float y, float z, float ax, float az) { w.loose.add(new float[] {x, y, z, 1f, y, ax, az}); }

    static float top(World3D w, float x, float z, float feet) {
        float best = -1000f; for (float[] q : w.loose) { if (q[3] == 0f || Math.abs(q[2] - z) > HALF + 0.22f || Math.abs(q[0] - x) > HALF + 0.22f) continue; float t = q[1] + H; if (t <= feet + 0.3f && t > best) best = t; } return best;
    }
    static boolean blocks(World3D w, float x, float z, float feet) {
        for (float[] q : w.loose) if (q[3] != 0f && Math.abs(q[2] - z) < HALF + World3D.R_WALL && Math.abs(q[0] - x) < HALF + World3D.R_WALL && feet < q[1] + H - 0.08f && feet + World3D.PLAYER_H > q[1] + 0.05f) {
            float now = Math.max(Math.abs(q[2] - w.pz), Math.abs(q[0] - w.px)); if (Math.max(Math.abs(q[2] - z), Math.abs(q[0] - x)) < now) return true;      // chi ci è già a contatto può sempre allontanarsi
        }
        return false;
    }

    static void step(World3D w, float dt) {
        for (float[] q : w.loose) {
            if (q[3] == 0f) continue;
            if (q[1] > q[4] + 0.001f) q[1] = Math.max(q[4], q[1] - 7f * dt);
            if (Math.abs(q[2] - w.pz) > 2f || Math.abs(q[0] - w.px) > 2f) continue;
            float dx = Math.abs(q[0] - w.px), dz = Math.abs(q[2] - w.pz), t = q[1] + H;
            if (w.spinning() && dx < 1.15f && dz < 1.15f && w.py < t && w.py + World3D.PLAYER_H > q[1]) { smash(w, q); continue; }
            if (w.onGround && dx < HALF + 0.22f && dz < HALF + 0.22f && Math.abs(w.py - t) < 0.06f) { smash(w, q); w.bounceOff(); return; }
        }
    }
    static void smash(World3D w, float[] q) {
        q[3] = 0f; for (float[] o : w.loose) if (o[3] != 0f && Math.abs(o[0] - q[0]) < 0.6f && Math.abs(o[2] - q[2]) < 0.6f && o[4] > q[4]) o[4] = Math.max(q[4], o[4] - H);
        w.looseGem(q[0], q[1] + 0.5f, q[2], q[4]);
    }
}
