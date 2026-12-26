package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * La coda dell'autunno, in 3D: la frana che porta il livello sottoterra (64), i colli da passare un salto alla volta (66), il bacino (68). Si fanno sia con
 * l'energia sia senza (vedi core.Charge): lo decide chi gioca, non il livello. I due compagni 2D sono in core.LevelsCharge (65 e 67).
 */
final class LevelCharge {
    private LevelCharge() {}
    static final int W = 5;

    static boolean has(int id) { return id == 64 || id == 66 || id == 68; }

    static void build(World3D w, int id) {
        if (id == 64) landslide(w); else if (id == 66) flat(w); else basin(w);
    }

    /** Il profilo del sentiero, a coppie {riga, quota}: fra un punto e l'altro il prato sale o scende in pendio, senza gradini. Le quote sono intere. */
    private static void hills(World3D w, int... at) {
        w.grade = new float[w.length + 1]; if (w.earth == null) w.earth = new boolean[w.height.length];
        for (int i = 0; i + 3 < at.length; i += 2) for (int z = at[i]; z <= at[i + 2]; z++) {
            float u = (z - at[i]) / (float) (at[i + 2] - at[i]), e = 0.5f * u + 0.5f * u * u * (3f - 2f * u);
            w.grade[z] = u >= 1f ? at[i + 3] : at[i + 1] + (at[i + 3] - at[i + 1]) * e;
        }
        for (int z = at[at.length - 2]; z <= w.length; z++) w.grade[z] = at[at.length - 1];
        for (int z = 0; z < w.length; z++) {
            float a = w.grade[z], b = w.grade[z + 1]; if (a == 0f && b == 0f) continue;
            for (int x = 0; x < W; x++) { set(w, x, z, (int) Math.floor(Math.min(a, b) + 1e-4f)); w.earth[z * W + x] = true; }
        }
    }
    /** Un rialzo di terra coi fianchi a picco. */
    private static void mound(World3D w, int z0, int z1, int h, int x0, int x1) { for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { set(w, x, z, h); w.earth[z * W + x] = true; } }
    private static void stone(World3D w, int z0, int z1, int h, int x0, int x1) { for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) set(w, x, z, h); }
    /** Gemme lungo il pendio, a mezz'altezza sul prato. */
    private static void up(World3D w, float x, int z0, int z1) { for (int z = z0; z <= z1; z++) Levels3B.gem(w, x, w.rampY(z + 0.5f) + 0.7f, z + 0.5f); }
    private static void line(World3D w, float x, int z0, int z1, float y) { for (int z = z0; z <= z1; z++) Levels3B.gem(w, x, y + 0.7f, z + 0.5f); }
    private static void steel(World3D w, int x, int z) { Crates3D.steel(w, x, x, z, z, World3D.GROUND); }

    // ------------------------------------------------------------------ 20 · La frana

    /** Comincia come un livello d'autunno qualunque, su per il colle; in cima la terra cede tutta insieme, e il livello continua nella galleria lì sotto. */
    private static void landslide(World3D w) {
        final int H = 8, Z0 = 106, Z1 = 117, Z2 = 222;
        Levels3N.base(w, 254); w.flagZ = 244;
        hills(w, 0, 0, 48, 0, 58, 2, 64, 2, 74, 4, 81, 4, 99, H, Z1, H, Z1 + 1, 0, w.length, 0);
        for (int z = Z0; z < Z1 + 1; z++) for (int x = 0; x < W; x++) { w.earth[z * W + x] = false; set(w, x, z, z < Z1 ? H : 0); }      // la crosta: alta come il prato finché regge
        w.slide = new Slide(Z0, Z1, Z2, H);
        gemLine(w, 0, 3, 7);
        pit(w, 24, 26, 0, 4); arc(w, 0, 24, 26);
        pit(w, 36, 44, 0, 0); pit(w, 36, 44, 4, 4); gemLine(w, 0, 35, 39); acorn(w, 0f, 41);
        up(w, -1, 49, 56); hog(w, 0, 61.5f, false, -2f, 2f); up(w, 1, 65, 72); add(w, Enemy3.BEETLE, 0f, 78.5f, false, -2f, 2f, 0); up(w, 0, 83, 98); line(w, 0, 100, 104, H);
        // sottoterra
        Branches3D.vault(w, Z1, Z2, 1.6f);
        gemLine(w, 0, Z1 + 2, Z1 + 6);
        pit(w, 129, 131, 0, 4); arc(w, 0, 129, 131);
        Levels3W.rockAt(w, 1, 137, 4.4f); Levels3W.rockAt(w, 3, 141, 4.4f); gemLine(w, 0, 135, 143);              // i sassi si staccano dal soffitto
        pit(w, 147, 157, 0, 0); pit(w, 147, 157, 4, 4); gemLine(w, -1, 147, 151); gemLine(w, 1, 153, 157); Levels3W.bat(w, 154);
        stone(w, 162, 163, 1, 0, 2); stone(w, 166, 167, 1, 2, 4); gem(w, -1f, 1.7f, 163f); gem(w, 1f, 1.7f, 167f); snail(w, 1, 170, 168, 172);
        pit(w, 175, 188, 0, 4); stone(w, 178, 179, 0, 1, 3); stone(w, 182, 183, 0, 1, 3); stone(w, 186, 186, 0, 1, 3); arc(w, 0, 175, 177); arc(w, 0, 180, 181); arc(w, 0, 184, 185);
        add(w, Enemy3.BEETLE, 0f, 193.5f, false, -2f, 2f, 0);
        for (int i = 0; i < 3; i++) Levels3W.rockAt(w, 1 + i, 203 + 3 * i, 4.4f); gemLine(w, -1, 198, 211); Levels3W.bat(w, 215); gemLine(w, 0, 214, 221);
        // di nuovo alla luce
        hog(w, 0, 230.5f, false, -2f, 2f); gemLine(w, 0, 226, 240);
        Crates3D.start(w);
        Crates3D.box(w, 1, 3, 11, 12, World3D.GROUND, 1); snail(w, 1, 16, 14, 18); Crates3D.barricade(w, 20); hog(w, 0, 30.5f, false, -2f, 2f);
        Crates3D.hung(w, 0, 38); Crates3D.hung(w, 4, 41);
        Crates3D.box(w, 0, 1, 59, 59, World3D.GROUND, 2); Crates3D.box(w, 2, 4, 75, 75, World3D.GROUND, 1); Crates3D.box(w, 1, 3, 102, 102, World3D.GROUND, 1);
        Crates3D.box(w, 4, 4, Z0, Z0, 0, 1); w.coinCrate = Z0 * W + 4;          // in fondo alla buca, alle spalle di chi cade: tutti guardano la galleria
        Crates3D.box(w, 1, 3, 126, 126, World3D.GROUND, 1); Crates3D.hung(w, 0, 150); Crates3D.hung(w, 4, 154); Crates3D.hung(w, 0, 180); Crates3D.hung(w, 4, 184);
        Crates3D.barricade(w, 197); Crates3D.box(w, 0, 2, 226, 227, World3D.GROUND, 1); Crates3D.box(w, 2, 4, 236, 236, World3D.GROUND, 2);
    }

    // ------------------------------------------------------------------ 22 · I due colli

    /** Due colli e in mezzo il vuoto: buche corte, rinforzate che reggono, nemici da saltare o da usare come molla. Basta il salto singolo. */
    private static void flat(World3D w) {
        Levels3N.base(w, 262); w.flagZ = 252;
        hills(w, 0, 0, 39, 0, 47, 2, 53, 2, 60, 4, 65, 4, 78, 0, 169, 0, 178, 2, 184, 2, 192, 4, 196, 4, 205, 0, w.length, 0);
        gemLine(w, 0, 3, 7); pit(w, 12, 13, 0, 4); arc(w, 0, 12, 13);
        snail(w, 1, 18, 16, 20); gemLine(w, 1, 17, 21);
        pit(w, 26, 28, 0, 4); arc(w, 0, 26, 28); hog(w, 0, 33.5f, false, -2f, 2f); gemLine(w, 2, 31, 36);
        up(w, -1, 40, 46); add(w, Enemy3.BEETLE, 0f, 50.5f, false, -2f, 2f, 0); up(w, 1, 54, 59); hog(w, 0, 63.5f, false, -2f, 2f); up(w, 0, 66, 76);
        // il fiume di vuoto: le rinforzate sospese sono i sassi del guado
        pit(w, 81, 97, 0, 4);
        // il ceppo: tre di altezza, troppo per il salto singolo; si arriva in cima rimbalzando sul topo. La cassa lassù non è una cassa qualunque
        mound(w, 108, 109, 3, 4, 4); add(w, Enemy3.BEETLE, 1f, 107.5f, false, 0f, 1.6f, 0); gemLine(w, -1, 102, 112);
        // tre ricci di traverso: si passa scegliendo il momento
        for (int i = 0; i < 3; i++) hog(w, i == 1 ? 1f : -1f, 119.5f + 4 * i, false, -2f, 2f); gemLine(w, 0, 117, 129);
        pit(w, 134, 135, 0, 4); arc(w, 0, 134, 135); pit(w, 139, 141, 0, 4); arc(w, 0, 139, 141);
        // il ponte che si sposta
        pit(w, 147, 166, 0, 4); int[] sl = {1, 0, 1, 2}; for (int z = 147; z <= 166; z++) for (int k = 0; k < 2; k++) set(w, sl[(z - 147) / 5] + k, z, 0);
        gemLine(w, -0.5f, 148, 150); gemLine(w, -1.5f, 153, 155); gemLine(w, -0.5f, 158, 160); gemLine(w, 0.5f, 163, 165); snail(w, 1, 159, 157, 161);
        up(w, 0, 170, 177); acorn(w, 0f, 181); up(w, 1, 185, 191); up(w, -1, 197, 204);
        pit(w, 208, 210, 0, 4); arc(w, 0, 208, 210); add(w, Enemy3.BEETLE, 0f, 214.5f, false, -2f, 2f, 0);
        pit(w, 220, 228, 0, 1); pit(w, 220, 228, 3, 4); gemLine(w, 0, 220, 228); crow(w, 0, 235f, false, -2f, 2f, 2.0f); gemLine(w, 0, 231, 245);
        Crates3D.start(w);
        Crates3D.box(w, 1, 3, 23, 23, World3D.GROUND, 1); Crates3D.box(w, 0, 1, 37, 37, World3D.GROUND, 1); Crates3D.box(w, 3, 4, 61, 61, World3D.GROUND, 1);
        for (int i = 0; i < 4; i++) Crates3D.steel(w, i % 2 == 0 ? 1 : 2, i % 2 == 0 ? 2 : 3, 83 + 4 * i, 84 + 4 * i, -1);        // rive di ferro ogni due righe
        Crates3D.hung(w, 4, 85); Crates3D.hung(w, 0, 89); Crates3D.hung(w, 4, 93);
        Crates3D.box(w, 4, 4, 109, 109, World3D.GROUND, 1); w.coinCrate = 109 * W + 4;
        Crates3D.box(w, 0, 1, 100, 100, World3D.GROUND, 1); Crates3D.box(w, 1, 3, 131, 131, World3D.GROUND, 1); Crates3D.box(w, 0, 4, 144, 144, World3D.GROUND, 1);
        Crates3D.box(w, 1, 3, 179, 179, World3D.GROUND, 1); Crates3D.box(w, 0, 4, 194, 194, World3D.GROUND, 1);
        Crates3D.box(w, 2, 4, 217, 217, World3D.GROUND, 1); Crates3D.hung(w, 0, 223); Crates3D.hung(w, 4, 225); Crates3D.box(w, 1, 3, 240, 241, World3D.GROUND, 1);
    }

    // ------------------------------------------------------------------ 24 · Il bacino

    /** In cima al colle una conca d'acqua: chi è senza energia ci trova cinque bolle, e di là quello che senza energia non si può fare. */
    private static void basin(World3D w) {
        final int H = 4, P0 = 52, P1 = 72;
        Levels3N.base(w, 256); w.flagZ = 246;
        hills(w, 0, 0, 26, 0, 34, 2, 39, 2, 46, H, 81, H, 97, 0, w.length, 0);
        for (int z = P0; z < P1; z++) for (int x = 0; x < W; x++) { set(w, x, z, 0); w.earth[z * W + x] = false; }
        gemLine(w, 0, 3, 8); pit(w, 12, 13, 0, 4); arc(w, 0, 12, 13); hog(w, 0, 19.5f, false, -2f, 2f); gemLine(w, -2, 17, 22);
        up(w, 1, 27, 33); snail(w, 1, 36, 35, 38); up(w, -1, 40, 45); line(w, 0, 48, 51, H);
        Pool p = new Pool(P0, P1, H - 0.35f); w.pools.add(p);
        mound(w, 57, 58, 2, 0, 1); mound(w, 61, 62, 2, 3, 4); mound(w, 66, 66, 3, 1, 2);      // scogli sul fondo
        p.sparks.add(new float[] {0f, 1.0f, 55.5f, -1f}); p.sparks.add(new float[] {-1.5f, 2.8f, 58f, -1f}); p.sparks.add(new float[] {1f, 0.8f, 60f, -1f});
        p.sparks.add(new float[] {1.5f, 2.8f, 62.5f, -1f}); p.sparks.add(new float[] {-1.5f, 0.8f, 65f, -1f});
        for (int z = 54; z <= 68; z += 2) Levels3B.gem(w, 1.6f * (float) Math.sin(z * 0.9f), 1.0f + 0.9f * (1f + (float) Math.sin(z * 0.7f)), z + 0.5f);
        // di qua serve tutto: il salto doppio, la giravolta, le casse
        line(w, 0, P1 + 2, P1 + 4, H); up(w, 0, 82, 95);
        pit(w, 102, 107, 0, 4); arc(w, 0, 102, 107);                                       // sei righe: da scarico non ci si arriva
        hog(w, -1f, 112.5f, false, -2f, 2f); hog(w, 1f, 116.5f, false, -2f, 2f); gemLine(w, 0, 110, 118);
        pit(w, 122, 137, 0, 4); gemLine(w, 0, 119, 121);
        mound(w, 146, 153, 3, 0, 4); line(w, 0, 147, 152, 3); add(w, Enemy3.BEETLE, 0f, 150.5f, false, -2f, 2f, 0);          // tre in un colpo solo: doppio salto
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
