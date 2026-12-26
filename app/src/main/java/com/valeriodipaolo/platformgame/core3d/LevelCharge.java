package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * Il capitolo della batteria, in coda all'autunno: la frana che scarica il robot (64), un livello intero col solo salto singolo (66), l'acqua che gli ridà
 * l'energia (68). I due compagni 2D sono in core.LevelsCharge (65 e 67).
 */
final class LevelCharge {
    private LevelCharge() {}
    static final int W = 5;

    static boolean has(int id) { return id == 64 || id == 66 || id == 68; }

    static void build(World3D w, int id) {
        w.battery = true;
        if (id == 64) landslide(w); else if (id == 66) flat(w); else basin(w);
    }

    /** Balza di prato alta h, a tutta larghezza. */
    private static void rise(World3D w, int z0, int z1, int h) { rise(w, z0, z1, h, 0, W - 1); }
    private static void rise(World3D w, int z0, int z1, int h, int x0, int x1) {
        if (w.earth == null) w.earth = new boolean[w.height.length];
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { set(w, x, z, h); w.earth[z * W + x] = true; }
    }
    private static void line(World3D w, float x, int z0, int z1, float y) { for (int z = z0; z <= z1; z++) Levels3B.gem(w, x, y + 0.7f, z + 0.5f); }
    private static void steel(World3D w, int x, int z) { Crates3D.steel(w, x, x, z, z, World3D.GROUND); }

    // ------------------------------------------------------------------ 20 · La frana

    /** Comincia come un livello d'autunno qualunque, salendo di balza in balza; poi la terra cede. */
    private static void landslide(World3D w) {
        final int H = 5, Z0 = 88, Z1 = 96, S1 = 103;
        Levels3N.base(w, 214); w.flagZ = 204;
        gemLine(w, 0, 3, 7);
        pit(w, 24, 26, 0, 4); arc(w, 0, 24, 26);
        pit(w, 36, 44, 0, 0); pit(w, 36, 44, 4, 4); gemLine(w, 0, 35, 39); acorn(w, 0f, 41);
        for (int i = 0; i < 4; i++) rise(w, 49 + 7 * i, 55 + 7 * i, i + 1);
        rise(w, 77, Z0 - 1, H); line(w, -1, 50, 54, 1); line(w, 1, 57, 61, 2); line(w, -1, 64, 68, 3); line(w, 1, 71, 75, 4); line(w, 0, 78, 86, H);
        hog(w, 0, 59.5f, false, -2f, 2f); add(w, Enemy3.BEETLE, 0f, 66.5f, false, -2f, 2f, 0); snail(w, 2, 73, 71, 75);
        for (int k = Z0 * W; k < Z1 * W; k++) w.height[k] = H;       // la crosta: alta come il prato finché regge
        w.slide = new Slide(Z0, Z1, S1, H);
        rise(w, S1, S1 + 7, H); line(w, 0, S1 + 1, S1 + 6, H);
        for (int i = 0; i < 4; i++) { rise(w, 111 + 5 * i, 115 + 5 * i, H - 1 - i); line(w, i % 2 == 0 ? -1 : 1, 112 + 5 * i, 114 + 5 * i, H - 1 - i); }
        // da qui solo il salto singolo: poche cose, chiare, per prenderci la mano
        gemLine(w, 0, 133, 136); snail(w, 2, 139, 137, 141);
        pit(w, 145, 146, 0, 4); arc(w, 0, 145, 146);
        hog(w, 0, 151.5f, false, -2f, 2f); gemLine(w, -2, 149, 154);
        rise(w, 158, 163, 1); rise(w, 164, 168, 2); line(w, 0, 159, 162, 1); line(w, 1, 165, 168, 2);
        pit(w, 173, 175, 0, 4); arc(w, 0, 173, 175);
        pit(w, 180, 188, 0, 0); pit(w, 180, 188, 4, 4); gemLine(w, -1, 180, 183); gemLine(w, 1, 185, 188); add(w, Enemy3.BEETLE, 0f, 184.5f, true, 181f, 187f, 0);
        gemLine(w, 0, 192, 198);
        Crates3D.start(w);
        Crates3D.box(w, 1, 3, 11, 12, World3D.GROUND, 1); snail(w, 1, 16, 14, 18); Crates3D.barricade(w, 20); hog(w, 0, 30.5f, false, -2f, 2f);
        Crates3D.hung(w, 0, 38); Crates3D.hung(w, 4, 41);
        Crates3D.box(w, 0, 1, 54, 54, World3D.GROUND, 2); Crates3D.box(w, 3, 4, 61, 61, World3D.GROUND, 2); Crates3D.box(w, 0, 2, 69, 69, World3D.GROUND, 1); Crates3D.box(w, 1, 3, 80, 80, World3D.GROUND, 1);
        bad(w, 0, 4, Z1, H); bad(w, 0, 0, Z0 + 1, 2); bad(w, 4, 4, Z0 + 2, 1); bad(w, 0, 0, Z0 + 4, 1); bad(w, 4, 4, Z0 + 5, 2);      // attorno a lui, e sotto la lastra
        Crates3D.box(w, 1, 3, 131, 131, World3D.GROUND, 1); Crates3D.box(w, 3, 4, 155, 155, World3D.GROUND, 1); steel(w, 2, 163); Crates3D.box(w, 0, 1, 170, 170, World3D.GROUND, 2); Crates3D.box(w, 0, 4, 190, 190, World3D.GROUND, 1);
        w.coin = new float[] {2f, 0.7f, Z1 + 3.5f};               // sotto la lastra: si passa dove una colonna di casse è già sparita, prima di farla scendere
    }
    private static void bad(World3D w, int x0, int x1, int z, int n) { Crates3D.box(w, x0, x1, z, z, 0, n); for (int x = x0; x <= x1; x++) w.bads.add(z * W + x); }

    // ------------------------------------------------------------------ 22 · In riserva

    /** Tutto col salto singolo: gradini bassi, buche corte, rinforzate che non si possono rompere e quindi reggono, nemici da saltare o da usare. */
    private static void flat(World3D w) {
        Levels3N.base(w, 262); w.flagZ = 252; w.startCharge = 0f;
        gemLine(w, 0, 3, 7); pit(w, 12, 13, 0, 4); arc(w, 0, 12, 13);
        snail(w, 1, 18, 16, 20); gemLine(w, 1, 17, 21);
        pit(w, 26, 28, 0, 4); arc(w, 0, 26, 28); hog(w, 0, 33.5f, false, -2f, 2f); gemLine(w, 2, 31, 36);
        // salita a balze: ogni gradino è alto uno, il più che si salta comodi
        rise(w, 40, 45, 1); rise(w, 46, 51, 2); rise(w, 52, 64, 3); line(w, -1, 41, 44, 1); line(w, 1, 47, 50, 2); line(w, 0, 53, 57, 3);
        add(w, Enemy3.BEETLE, 0f, 49.5f, false, -2f, 2f, 0); hog(w, 0, 60.5f, false, -2f, 2f);
        rise(w, 65, 69, 2); rise(w, 70, 74, 1); line(w, -1, 66, 68, 2); line(w, 1, 71, 73, 1);
        // il fiume di vuoto: le rinforzate sospese sono i sassi del guado
        pit(w, 80, 96, 0, 4); gemLine(w, 0, 77, 79);
        // il ceppo: tre di altezza, troppo per il salto; si arriva in cima solo rimbalzando sul topo
        rise(w, 108, 109, 3, 4, 4); add(w, Enemy3.BEETLE, 1f, 107.5f, false, 0f, 1.6f, 0); gemLine(w, -1, 102, 112);
        w.coin = new float[] {2f, 4.1f, 109f};
        // tre ricci di traverso: niente giravolta, si passa scegliendo il momento
        for (int i = 0; i < 3; i++) hog(w, i == 1 ? 1f : -1f, 119.5f + 4 * i, false, -2f, 2f); gemLine(w, 0, 117, 129);
        pit(w, 134, 135, 0, 4); arc(w, 0, 134, 135); pit(w, 139, 141, 0, 4); arc(w, 0, 139, 141);
        // il ponte che si sposta
        pit(w, 147, 166, 0, 4); int[] sl = {1, 0, 1, 2}; for (int z = 147; z <= 166; z++) for (int k = 0; k < 2; k++) set(w, sl[(z - 147) / 5] + k, z, 0);
        gemLine(w, -0.5f, 148, 150); gemLine(w, -1.5f, 153, 155); gemLine(w, -0.5f, 158, 160); gemLine(w, 0.5f, 163, 165); snail(w, 1, 159, 157, 161);
        // la seconda salita, coi gradini di ferro dove la balza è alta due
        rise(w, 174, 181, 2); rise(w, 182, 188, 4); line(w, 0, 176, 179, 2); line(w, 0, 184, 188, 4); rise(w, 189, 192, 3); rise(w, 193, 196, 2); rise(w, 197, 200, 1);
        acorn(w, 0f, 178); line(w, -1, 190, 191, 3); line(w, 1, 194, 195, 2); line(w, -1, 198, 199, 1);
        pit(w, 206, 208, 0, 4); arc(w, 0, 206, 208); add(w, Enemy3.BEETLE, 0f, 213.5f, false, -2f, 2f, 0);
        pit(w, 219, 227, 0, 1); pit(w, 219, 227, 3, 4); gemLine(w, 0, 219, 227); crow(w, 0, 235f, false, -2f, 2f, 2.0f); gemLine(w, 0, 231, 245);
        Crates3D.start(w);
        Crates3D.box(w, 1, 3, 23, 23, World3D.GROUND, 1); Crates3D.box(w, 0, 1, 37, 37, World3D.GROUND, 1); Crates3D.box(w, 3, 4, 58, 58, World3D.GROUND, 1);
        for (int i = 0; i < 4; i++) Crates3D.steel(w, i % 2 == 0 ? 1 : 2, i % 2 == 0 ? 2 : 3, 82 + 4 * i, 83 + 4 * i, -1);        // rive di ferro ogni due righe
        Crates3D.hung(w, 4, 84); Crates3D.hung(w, 0, 88); Crates3D.hung(w, 4, 92);
        Crates3D.box(w, 0, 1, 99, 99, World3D.GROUND, 1); Crates3D.box(w, 1, 3, 131, 131, World3D.GROUND, 1); Crates3D.box(w, 0, 4, 144, 144, World3D.GROUND, 1);
        steel(w, 1, 173); steel(w, 3, 173); steel(w, 1, 181); steel(w, 3, 181); Crates3D.box(w, 2, 2, 173, 173, World3D.GROUND, 1); Crates3D.box(w, 2, 2, 181, 181, World3D.GROUND, 1); Crates3D.box(w, 1, 3, 186, 186, World3D.GROUND, 1);
        Crates3D.box(w, 0, 2, 203, 203, World3D.GROUND, 1); Crates3D.box(w, 2, 4, 216, 216, World3D.GROUND, 1); Crates3D.hung(w, 0, 222); Crates3D.hung(w, 4, 224); Crates3D.box(w, 1, 3, 240, 241, World3D.GROUND, 1);
    }

    // ------------------------------------------------------------------ 24 · Il bacino

    /** Si arriva scarichi a una conca d'acqua: cinque bolle di carica sul fondo, e di là tutto quello che da scarichi non si poteva fare. */
    private static void basin(World3D w) {
        final int H = 4, P0 = 52, P1 = 72;
        Levels3N.base(w, 256); w.flagZ = 246; w.startCharge = 0f;
        gemLine(w, 0, 3, 8); pit(w, 12, 13, 0, 4); arc(w, 0, 12, 13); hog(w, 0, 19.5f, false, -2f, 2f); gemLine(w, -2, 17, 22);
        for (int i = 0; i < 3; i++) { rise(w, 26 + 6 * i, 31 + 6 * i, i + 1); line(w, i % 2 == 0 ? 1 : -1, 27 + 6 * i, 30 + 6 * i, i + 1); }
        rise(w, 44, P0 - 1, H); line(w, 0, 46, 51, H); snail(w, 1, 35, 33, 36);
        Pool p = new Pool(P0, P1, H - 0.35f); w.pools.add(p);
        rise(w, 57, 58, 2, 0, 1); rise(w, 61, 62, 2, 3, 4); rise(w, 66, 66, 3, 1, 2);      // scogli sul fondo
        p.sparks.add(new float[] {0f, 1.0f, 55.5f, -1f}); p.sparks.add(new float[] {-1.5f, 2.8f, 58f, -1f}); p.sparks.add(new float[] {1f, 0.8f, 60f, -1f});
        p.sparks.add(new float[] {1.5f, 2.8f, 62.5f, -1f}); p.sparks.add(new float[] {-1.5f, 0.8f, 65f, -1f});
        for (int z = 54; z <= 68; z += 2) Levels3B.gem(w, 1.6f * (float) Math.sin(z * 0.9f), 1.0f + 0.9f * (1f + (float) Math.sin(z * 0.7f)), z + 0.5f);
        // di nuovo pieno: il salto doppio, la giravolta, le casse
        rise(w, P1, P1 + 9, H); line(w, 0, P1 + 2, P1 + 4, H);
        rise(w, 82, 86, 3); rise(w, 87, 91, 2); rise(w, 92, 96, 1); hog(w, 0, 85.5f, false, -2f, 2f); line(w, 1, 88, 90, 2); line(w, -1, 93, 95, 1);
        pit(w, 102, 107, 0, 4); arc(w, 0, 102, 107);                                       // sei righe: da scarico non ci si arriva
        hog(w, -1f, 112.5f, false, -2f, 2f); hog(w, 1f, 116.5f, false, -2f, 2f); gemLine(w, 0, 110, 118);
        pit(w, 122, 137, 0, 4); gemLine(w, 0, 119, 121);
        rise(w, 146, 153, 3); line(w, 0, 147, 152, 3); add(w, Enemy3.BEETLE, 0f, 150.5f, false, -2f, 2f, 0);          // tre in un colpo solo: doppio salto
        pit(w, 160, 165, 0, 4); arc(w, 0, 160, 165);
        for (int i = 0; i < 3; i++) hog(w, i - 1f, 171.5f + 3 * i, false, -2f, 2f); gemLine(w, -1, 169, 180);
        pit(w, 192, 200, 0, 0); pit(w, 192, 200, 4, 4); acorn(w, 0f, 196); gemLine(w, 0, 192, 200);
        pit(w, 206, 217, 0, 4); gemLine(w, 0, 222, 226); snail(w, 2, 230, 228, 232); gemLine(w, 0, 234, 240);
        Crates3D.start(w);
        Crates3D.box(w, 1, 3, 15, 15, World3D.GROUND, 1); Crates3D.box(w, 0, 1, 24, 24, World3D.GROUND, 1); Crates3D.box(w, 3, 4, 47, 47, World3D.GROUND, 1);
        for (int[] c : new int[][] {{4, 64}, {0, 61}, {0, 69}, {4, 70}}) { steel(w, c[0], c[1]); w.crateN[c[1] * W + c[0]] = 2; }
        w.coinCrate = 69 * W;                                          // in una delle rinforzate posate sul fondo: chi risale appena carico non le guarda nemmeno
        Crates3D.barricade(w, 78); Crates3D.box(w, 0, 4, 99, 99, World3D.GROUND, 2);
        Crates3D.steps(w, 122, 5, 1, 3, 2, 1);
        Crates3D.box(w, 0, 4, 142, 142, World3D.GROUND, 1); Crates3D.field(w, 155, 3);
        Crates3D.tower(w, 0, 183, 3); Crates3D.tower(w, 4, 183, 3); Crates3D.pyramid(w, 186); Crates3D.barricade(w, 189);
        for (int x = 1; x <= 3; x++) for (int z : new int[] {207, 208, 210, 211, 213, 214, 216}) if ((x + z) % 2 == 0 || z == 216) Crates3D.box(w, x, x, z, z, -1, 1);
        Crates3D.route(w, 0, 0, 208f, 0, 0, 211f, 0, 0, 214f, 0, 0, 216.5f, 0);
        Crates3D.box(w, 0, 4, 236, 238, World3D.GROUND, 1);
    }
}
