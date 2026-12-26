package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Una conca piena d'acqua fra le righe z0 e z1 (escluse), con il fondo a quota zero e la superficie a quota top. Il robot affonda piano, col salto risale a
 * bracciate, e con la testa fuori dà il balzo per uscire. Le bolle di carica {x, y, z, istante in cui è stata presa o -1} gli ridanno l'energia.
 */
final class Pool {
    final int z0, z1;
    final float top;
    final List<float[]> sparks = new ArrayList<float[]>();
    boolean wet;

    Pool(int z0, int z1, float top) { this.z0 = z0; this.z1 = z1; this.top = top; }

    boolean covers(float z) { return z > z0 - 0.1f && z < z1 + 0.1f; }
    /** I piedi sono sott'acqua abbastanza da nuotare. */
    boolean swims(float z, float feet) { return covers(z) && feet < top - 0.55f; }
    boolean headOut(float feet) { return feet + World3D.PLAYER_H * 0.75f > top; }

    /** Le bolle ci sono solo per chi è partito senza energia. */
    void reset(boolean drained) { for (float[] s : sparks) s[3] = drained ? -1f : -99f; wet = false; }

    void step(World3D w) {
        boolean in = swims(w.pz, w.py);
        if (in && !wet && w.vy < -3f) { w.splash = new float[] {w.px, w.pz, w.time}; w.shake = Math.max(w.shake, 0.15f); }
        wet = in;
        int n = 0, all = sparks.size();
        for (float[] s : sparks) {
            if (s[3] == -99f) return;
            if (s[3] >= 0f) { n++; continue; }
            float dx = s[0] - w.px, dy = s[1] - (w.py + 0.6f), dz = s[2] - w.pz;
            if (dx * dx + dz * dz > 0.85f * 0.85f || Math.abs(dy) > 1.1f) continue;
            s[3] = w.time; n++;
            w.setCharge(Math.max(w.charge, n / (float) all));
            w.sparkle(s[0], s[1], s[2]);
            w.showToast(n == all ? "Batteria carica!" : "Energia " + n + "/" + all);
        }
    }
}
