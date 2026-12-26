package com.valeriodipaolo.platformgame.core3d;

/**
 * La frana. In cima alla salita, alto H, il prato fra le righe z0 e z1 è solo una crosta: quando il robot ci arriva in mezzo la terra trema e viene giù tutto
 * con lui. In fondo si apre una galleria, dalla riga z1 alla z2, e il livello continua lì sotto fino a riemergere.
 */
final class Slide {
    static final int IDLE = 0, TREMOR = 1, FALLING = 2, DOWN = 3;
    static final float TREMOR_T = 0.6f;

    final int z0, z1, z2, H;
    int phase;
    /** Tempo dall'inizio della fase. */
    float t;

    Slide(int z0, int z1, int z2, int h) { this.z0 = z0; this.z1 = z1; this.z2 = z2; H = h; }

    /** La riga è scavata sotto il prato? (la buca e la galleria) */
    boolean hollow(int z) { return z >= z0 && z < z2; }

    void reset() { phase = IDLE; t = 0f; }

    /** Mentre crolla non si corre oltre la crosta: di là il prato resta su. */
    boolean blocks(World3D w, float z, float r) { return (phase == TREMOR || phase == FALLING && w.py > 2f) && z + r > z1 - 0.1f && z > w.pz; }

    void step(World3D w, float dt) {
        t += dt;
        if (phase == IDLE) {
            if (w.pz > z0 + 4f && w.pz < z1 && w.state == World3D.PLAYING) { phase = TREMOR; t = 0f; w.showToast("La terra trema!"); }
        } else if (phase == TREMOR) {
            w.shake = Math.max(w.shake, 0.28f);
            if (t < TREMOR_T) return;
            phase = FALLING; t = 0f;
            for (int k = z0 * w.W; k < z1 * w.W; k++) w.height[k] = 0;
            w.dropFrom();
        } else if (phase == FALLING) {
            if (t < 0.4f) w.shake = Math.max(w.shake, 0.3f);
            if (w.onGround && t > 0.2f) { phase = DOWN; t = 0f; w.shake = 0.55f; }
        }
    }
}
