package com.valeriodipaolo.platformgame.core3d;

/**
 * La frana (livello "La frana"). Su un prato alto H il suolo fra le righe z0 e z1 è solo una crosta: quando il robot ci arriva in mezzo la terra trema e
 * viene giù con lui. In fondo alla buca una fila di casse avariate, alla riga z1, regge quel che resta del prato: una lastra lunga fino all'altro ciglio (s1),
 * che è troppo in alto. Ogni cassa rotta scarica il robot; quando in una colonna non ne restano più la lastra scende, e alla fine è la salita per uscire.
 */
final class Slide {
    static final int IDLE = 0, TREMOR = 1, FALLING = 2, DOWN = 3;
    static final float TREMOR_T = 0.65f, UNDER = 0.5f;
    /** La carica minima finché c'è ancora da rompere: la giravolta non deve mancare prima della fine. */
    static final float MIN = 0.09f;

    final int z0, z1, s1, H;
    int phase, total;
    /** Tempo dall'inizio della fase; quota del ciglio basso della lastra e sua velocità; istante dell'ultimo tonfo. */
    float t, near, v, thud = -9f;

    Slide(int z0, int z1, int s1, int h) { this.z0 = z0; this.z1 = z1; this.s1 = s1; H = h; near = h; }

    /** Quota della lastra in z. */
    float top(float z) { return near + (H - near) * Math.max(0f, Math.min(1f, (z - z1) / (s1 - z1))); }
    boolean over(float z) { return z >= z1 && z < s1; }
    /** Il robot è sotto la lastra. */
    boolean beneath(World3D w) { return phase == DOWN && over(w.pz + 0.2f) && w.py < top(w.pz) - 0.6f; }

    /** Quante casse sono ancora in piedi nella colonna più alta, e quante in tutto. */
    int tallest(World3D w) { int m = 0; for (int x = 0; x < w.W; x++) m = Math.max(m, w.crateCount(z1 * w.W + x)); return m; }
    int left(World3D w) { int n = 0; for (int k = z0 * w.W; k < (z1 + 1) * w.W; k++) if (w.crateKind[k] == World3D.C_BAD) n += w.crateCount(k); return n; }

    void reset(World3D w) {
        phase = IDLE; t = 0f; near = H; v = 0f; total = left(w);
    }

    /** Il passo è chiuso? Prima del crollo non si corre sulla parte che resta; dopo, la lastra ferma chi ci va a sbattere col petto. */
    boolean blocks(World3D w, float z, float feet, float r) {
        if (phase == TREMOR || phase == FALLING) return z + r > z1 - 0.6f && feet > -1f && z > w.pz;
        if (phase == IDLE || !over(Math.min(s1 - 0.01f, z + r)) || z + r < z1) return false;
        float y = top(z + r);
        return y > feet + 0.35f && feet + World3D.PLAYER_H > y - UNDER;
    }

    void step(World3D w, float dt) {
        t += dt;
        switch (phase) {
            case IDLE:
                if (w.pz > z0 + 3.2f && w.pz < z1 && w.state == World3D.PLAYING) { phase = TREMOR; t = 0f; w.showToast("La terra trema!"); }
                break;
            case TREMOR:
                w.shake = Math.max(w.shake, 0.28f);
                if (t < TREMOR_T) break;
                phase = FALLING; t = 0f;
                for (int k = z0 * w.W; k < z1 * w.W; k++) w.height[k] = 0;
                w.dropFrom(H);
                break;
            case FALLING:
                if (t < 0.3f) w.shake = Math.max(w.shake, 0.3f);
                if (w.onGround && t > 0.2f) { phase = DOWN; t = 0f; thud = w.time; w.shake = 0.5f; w.showToast("Casse avariate: ti scaricano!"); }
                break;
            default:
                settle(w, dt);
        }
    }

    private void settle(World3D w, float dt) {
        int k = tallest(w), n = left(w);
        boolean on = w.onGround && over(w.pz) && Math.abs(w.py - top(w.pz)) < 0.25f, below = over(w.pz) && w.py < top(w.pz) - 0.6f;
        if (k > 0 && (on || below && k <= 1)) {                   // ci è salito (o ci sta sotto): le ultime cedono da sole
            for (int x = 0; x < w.W; x++) while (w.crateCount(z1 * w.W + x) > 0) w.breakCrate(z1 * w.W + x);
            k = 0;
        }
        w.setCharge(k == 0 ? 0f : Math.max(MIN, (n - 1f) / Math.max(1, total - 1)));
        if (below && k == 0) { w.pz = Math.max(z1 - 0.6f, w.pz - 9f * dt); w.vz = 0f; }      // chi sta sotto viene spinto fuori prima che scenda
        float goal = k == 0 ? 0.12f : k;
        if (below && k == 0) goal = Math.max(goal, near);
        if (near > goal) {
            v += 22f * dt; near -= v * dt;
            if (near <= goal) { near = goal; thud = w.time; w.shake = Math.max(w.shake, k == 0 ? 0.55f : 0.22f); if (k == 0) w.showToast("Scarico: resta solo il salto"); v = 0f; }
        }
    }

}
