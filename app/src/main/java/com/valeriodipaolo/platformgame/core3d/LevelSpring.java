package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/** La primavera allungata, in 3D: "Le ninfee" (76) e "Bufera di petali" (78). */
final class LevelSpring {
    private LevelSpring() {}
    static final int W = 5;

    static boolean has(int id) { return id == 76 || id == 78; }
    static void build(World3D w, int id) { if (id == 76) lilies(w); else storm(w); }

    /** Ninfea larga n caselle con l'angolo in (x, z): tutta insieme, regge un secondo scarso da quando ci si sale, va sotto, e dopo un po' torna su. */
    static void pad(World3D w, int x, int z, int n) {
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) w.rafts.add(new float[] {x + i, z + j, -1f, n > 1 ? 3.6f : 2.8f, z * W + x, n > 1 ? 1.1f : 0.6f, i == 0 && j == 0 ? n : 0});
    }
    /** Fila di ninfee piccole una attaccata all'altra: si passa solo di corsa. at = colonna, riga per riga. */
    private static void trail(World3D w, int z, int... at) { for (int i = 0; i < at.length; i++) { pad(w, at[i], z + i, 1); if (i % 2 == 0) gem(w, at[i] - 2, 0.75f, z + i + 0.5f); } }
    private static void lake(World3D w, int z0, int z1) { pit(w, z0, z1, 0, 4); }
    private static void rock(World3D w, int x0, int x1, int z0, int z1, int h) { for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) set(w, x, z, h); }

    // ------------------------------------------------------------------ 76 · Le ninfee

    /** L'idea: foglie che reggono poco. Prima larghe, poi alternate alle casse, poi le file da fare di corsa; gli isolotti sono il fiato, e le rane li sanno usare anche loro. */
    private static void lilies(World3D w) {
        Levels3N.base(w, 352); w.flagZ = 342; Crates3D.start(w);
        gemLine(w, 0, 3, 7); Crates3D.pyramid(w, 11); frog(w, 2, 17); gemLine(w, -1, 14, 19);
        // 1. il primo stagno: tre foglie larghe, dritte
        lake(w, 23, 34); pad(w, 1, 24, 2); pad(w, 2, 28, 2); pad(w, 1, 32, 2); arc(w, -0.5f, 26, 27); arc(w, 0, 30, 31);
        gemLine(w, 0, 37, 40); plant(w, 1, 42); plant(w, 3, 44); Crates3D.low(w, 1, 3, 47);
        // 2. foglie e casse a turno: sulla cassa si rimbalza, sulla foglia ci si posa
        lake(w, 51, 74); pad(w, 0, 52, 2); Crates3D.box(w, 1, 3, 56, 57, -1, 1); pad(w, 3, 60, 2); Crates3D.box(w, 1, 3, 64, 65, -1, 1); pad(w, 1, 68, 2); pad(w, 2, 72, 2); gem(w, -1.5f, 0.8f, 53f); gem(w, 1.5f, 0.8f, 61f); gem(w, -0.5f, 0.8f, 69f); crow(w, 0, 66f, false, -2f, 2f, 1.9f);
        gemLine(w, 1, 77, 80); frog(w, 2, 81); Crates3D.tower(w, 0, 84, 2); Crates3D.tower(w, 4, 84, 2); gemLine(w, 0, 84, 87);
        // 3. la prima fila di foglie piccole, da fare di corsa; poi lo stagno delle rane, coi sassi
        lake(w, 90, 101); trail(w, 90, 2, 2, 2, 2, 1, 1, 1, 2, 2, 3, 3, 3);
        rock(w, 0, 4, 102, 104, 0); lake(w, 105, 122); pad(w, 2, 106, 2); rock(w, 1, 3, 110, 112, 0); frog(w, 2, 111); pad(w, 0, 114, 2); pad(w, 3, 114, 2); rock(w, 1, 3, 118, 120, 0); gem(w, 0.5f, 0.8f, 107f); gem(w, -1.5f, 0.8f, 115f); gem(w, 1.5f, 0.8f, 115f); Crates3D.low(w, 1, 3, 119);
        // 4. l'isola: a sinistra le terrazze fiorite, a destra il prato con le piante; in mezzo la siepe
        for (int z = 128; z <= 152; z++) set(w, 2, z, z > 138 && z < 142 ? 0 : 2);
        for (int z = 130; z <= 151; z++) { int h = z < 133 ? 1 : z < 147 ? 2 : 1; set(w, 0, z, h); set(w, 1, z, h); }
        plant(w, 0, 136, 2f); plant(w, 1, 144, 2f); for (int z = 133; z <= 146; z += 2) gem(w, z % 4 == 1 ? -2f : -1f, 2.7f, z + 0.5f); Crates3D.box(w, 0, 1, 140, 140, World3D.GROUND, 1);
        plant(w, 3, 132); plant(w, 4, 137); snail(w, 3, 146, 143, 150); gemLine(w, 1, 129, 131); gemLine(w, 2, 133, 135); Crates3D.low(w, 3, 4, 141); gemLine(w, 1, 143, 149);
        // 5. il lago a due strade: foglie piccole di corsa a sinistra, foglie larghe a destra; a metà uno scoglio dove le due strade si toccano. Dietro lo scoglio alto c'è una foglia che da qui non si vede
        lake(w, 157, 190); trail(w, 157, 1, 1, 0, 0, 0, 1, 1, 0, 0, 1); pad(w, 3, 158, 2); pad(w, 3, 162, 2); gem(w, 1.5f, 0.8f, 159f); gem(w, 1.5f, 0.8f, 163f);
        rock(w, 1, 4, 167, 170, 0); rock(w, 0, 0, 167, 171, 3); pad(w, 0, 173, 2); w.coin = new float[] {-2f, 0.9f, 174f}; Crates3D.low(w, 2, 3, 169);
        Crates3D.box(w, 3, 4, 172, 172, -1, 1); trail(w, 176, 2, 2, 3, 3, 3, 2, 2, 1, 1, 1, 2, 2, 3, 3, 3); crow(w, 0, 181f, false, -2f, 2f, 2.1f);
        // 6. il fiore a molla: lancia sopra il fiume, dall'altra parte il giardino dei rovi
        gemLine(w, 0, 193, 196); frog(w, 1, 198); Crates3D.barricade(w, 202); padRow(w, 207, 0, 4); pit(w, 208, 216, 0, 4); flight(w, 207); frog(w, 3, 221);
        for (int z = 226; z <= 240; z += 2) for (int x = 0; x < W; x++) if (x != (z < 234 ? 1 : 3)) thorn(w, x, z); plant(w, 1, 233); gemLine(w, -1, 226, 231); gemLine(w, 1, 234, 240); Crates3D.box(w, 1, 3, 244, 244, World3D.GROUND, 2);
        // 7. foglie larghe sempre più lontane, api, e rane sugli scogli
        lake(w, 250, 282); pad(w, 1, 251, 2); pad(w, 3, 255, 2); pad(w, 1, 259, 2); rock(w, 1, 3, 263, 265, 0); frog(w, 2, 264); pad(w, 0, 268, 2); Crates3D.box(w, 2, 4, 271, 272, -1, 1); pad(w, 1, 275, 2); pad(w, 2, 279, 2); crow(w, 0, 257f, false, -2f, 2f, 1.9f); crow(w, 0, 274f, false, -2f, 2f, 1.9f);
        gem(w, -0.5f, 0.8f, 252f); gem(w, 1.5f, 0.8f, 256f); gem(w, -0.5f, 0.8f, 260f); gem(w, -1.5f, 0.8f, 269f); gem(w, -0.5f, 0.8f, 276f); gem(w, 0.5f, 0.8f, 280f);
        snail(w, 2, 287, 285, 290); gemLine(w, 0, 284, 291); Crates3D.tower(w, 1, 293, 2); Crates3D.tower(w, 3, 293, 2);
        // 8. l'esame: la fila lunga, le casse, l'ultima foglia
        lake(w, 297, 324); trail(w, 297, 2, 1, 1, 0, 0, 1, 1, 2, 2, 3, 3); Crates3D.box(w, 1, 3, 310, 311, -1, 1); trail(w, 314, 2, 2, 2, 1, 1, 1, 2, 2); pad(w, 2, 322, 2); crow(w, 0, 303f, false, -2f, 2f, 2.1f);
        frog(w, 2, 329); gemLine(w, 0, 327, 332); Crates3D.low(w, 0, 4, 334); gemLine(w, 0, 336, 339);
    }

    // ------------------------------------------------------------------ 78 · Bufera di petali

    /** Raffica che spinge verso dir fra le righe z0 e z1. */
    private static void gust(World3D w, int z0, int z1, float per, float phase, float dir) { w.winds.add(new float[] {z0, z1, per, phase, dir}); }
    /** Siepe: dietro, dalla parte opposta a quella da cui soffia, il vento non arriva. */
    private static void hedge(World3D w, int x, int z0, int z1) { for (int z = z0; z <= z1; z++) set(w, x, z, 2); }

    /** L'idea: raffiche di traverso, che si vedono arrivare dai petali. Si corre da una siepe all'altra: lì dietro il vento non spinge. */
    private static void storm(World3D w) {
        Levels3N.base(w, 344); w.flagZ = 334; w.gustK = 2.5f; Crates3D.start(w);
        gemLine(w, 0, 3, 7); Crates3D.low(w, 1, 3, 10); hog(w, 0, 15.5f, false, -2f, 2f); gemLine(w, 1, 13, 18);
        // 1. la prima raffica, sul prato: sposta e basta. Poi il primo argine, con le siepi di qua
        gust(w, 21, 34, 4.4f, 0f, 1f); gemLine(w, -2, 22, 32); snail(w, 3, 28, 25, 31);
        pit(w, 38, 62, 0, 0); pit(w, 38, 62, 4, 4); hedge(w, 0, 42, 45); hedge(w, 0, 51, 54); hedge(w, 0, 59, 61); gust(w, 37, 63, 4.4f, 1.0f, 1f); gemLine(w, -1, 42, 45); gemLine(w, 0, 47, 50); gemLine(w, -1, 51, 54); Crates3D.low(w, 2, 3, 57);
        gemLine(w, 0, 65, 68); frog(w, 2, 70); Crates3D.pyramid(w, 74);
        // 2. sul fiume, di cassa in cassa, col vento di fianco
        pit(w, 79, 95, 0, 4); Crates3D.box(w, 0, 4, 80, 82, -1, 1); Crates3D.box(w, 0, 4, 85, 87, -1, 1); Crates3D.box(w, 0, 4, 90, 92, -1, 1); gust(w, 78, 96, 4.4f, 0.6f, -1f);
        gemLine(w, -1, 98, 101); plant(w, 1, 104); plant(w, 3, 106); gemLine(w, 0, 108, 111);
        // 3. l'argine a raffiche alterne: due siepi per parte, si cambia riparo. In fondo alla seconda siepe c'è un vano: ci si entra solo dall'alto
        pit(w, 114, 150, 0, 0); pit(w, 114, 150, 4, 4); hedge(w, 0, 117, 120); hedge(w, 4, 124, 127); hedge(w, 0, 131, 134); hedge(w, 4, 138, 141); hedge(w, 0, 145, 149);
        gust(w, 113, 122, 4.2f, 0f, 1f); gust(w, 122, 129, 4.2f, 1.4f, -1f); gust(w, 129, 136, 4.2f, 2.8f, 1f); gust(w, 136, 143, 4.2f, 0f, -1f); gust(w, 143, 151, 4.2f, 1.4f, 1f);
        gemLine(w, -1, 117, 120); gemLine(w, 1, 124, 127); gemLine(w, -1, 131, 134); gemLine(w, 1, 138, 141); snail(w, 2, 130, 128, 133); Crates3D.low(w, 1, 3, 136); gemLine(w, -1, 145, 149);
        // 4. le terrazze: in cima si balla, e le rane aspettano il momento buono
        for (int x = 0; x < W; x++) { for (int z = 156; z <= 158; z++) set(w, x, z, 1); for (int z = 159; z <= 161; z++) set(w, x, z, 2); for (int z = 162; z <= 180; z++) set(w, x, z, 3); for (int z = 181; z <= 183; z++) set(w, x, z, 2); for (int z = 184; z <= 186; z++) set(w, x, z, 1); }
        for (int z = 166; z <= 168; z++) set(w, 0, z, 5); for (int z = 174; z <= 176; z++) set(w, 4, z, 5); gust(w, 162, 171, 4.4f, 0f, 1f); gust(w, 171, 181, 4.4f, 2.0f, -1f); frog(w, 3, 165); frog(w, 1, 173); gemLine3(w, 0, 3.7f, 163, 170); gemLine3(w, 1, 3.7f, 172, 179); Crates3D.box(w, 1, 3, 171, 171, World3D.GROUND, 1);
        gem(w, -1, 1.7f, 156.5f); gem(w, 0, 2.7f, 160.5f); gem(w, 1, 2.7f, 182.5f); gem(w, 0, 1.7f, 185.5f);
        // 5. il bivio: a sinistra della siepe si sta al riparo, ma ci sono le piante; a destra è tutto vento, ma ci sono le casse. A metà un varco
        for (int z = 194; z <= 222; z++) if (z < 207 || z > 209) set(w, 2, z, 2); gust(w, 193, 223, 4.4f, 0.4f, 1f); plant(w, 0, 198); plant(w, 1, 204); plant(w, 0, 214); plant(w, 1, 219); gemLine(w, -1, 194, 197); gemLine(w, -2, 200, 203); gemLine(w, -2, 209, 212); gemLine(w, -1, 215, 218);
        pit(w, 199, 202, 4, 4); pit(w, 212, 215, 4, 4); Crates3D.low(w, 3, 4, 196); Crates3D.low(w, 3, 4, 205); Crates3D.box(w, 3, 4, 210, 210, World3D.GROUND, 2); Crates3D.low(w, 3, 4, 218); gemLine(w, 1, 198, 203); gemLine(w, 1, 211, 216);
        // 6. il volo col vento
        frog(w, 2, 228); padRow(w, 233, 0, 4); pit(w, 234, 242, 0, 4); flight(w, 233); gust(w, 232, 243, 4.4f, 0f, 1f); hog(w, 0, 247.5f, false, -2f, 2f); Crates3D.barricade(w, 251); gemLine(w, 0, 254, 257);
        // 7. il ponte che gira: a ogni svolta una siepe
        pit(w, 260, 290, 0, 4); int[] a = {1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0}; for (int i = 0; i < a.length; i++) { set(w, a[i], 260 + i, 0); set(w, a[i] + 1, 260 + i, 0); }
        set(w, 0, 266, 2); set(w, 0, 267, 2); set(w, 4, 274, 2); set(w, 4, 275, 2); set(w, 0, 281, 2); set(w, 0, 282, 2); gust(w, 259, 269, 4.4f, 0f, 1f); gust(w, 269, 277, 4.4f, 1.5f, -1f); gust(w, 277, 291, 4.4f, 3.0f, 1f); gemLine(w, -1, 261, 266); gemLine(w, 1, 269, 274); gemLine(w, -1, 278, 282); gemLine(w, -1.5f, 285, 289); snail(w, 1, 286, 284, 289);
        // 8. l'esame: siepi, casse, rane, e l'ultima raffica davanti al portone
        gemLine(w, 0, 292, 295); wall(w, 298, 3); plant(w, 1, 300); wall(w, 303, 1); gem(w, 1, 0.8f, 298.5f); gem(w, -1, 0.8f, 303.5f); pit(w, 307, 311, 0, 4); Crates3D.box(w, 0, 4, 308, 310, -1, 1); gust(w, 306, 330, 4.4f, 0f, -1f); pit(w, 314, 327, 0, 0); hedge(w, 4, 318, 321); frog(w, 2, 324); gemLine(w, 1, 314, 321); Crates3D.low(w, 1, 4, 326); gemLine(w, 0, 328, 331);
        // il vano nella terza siepe dell'argine: chiuso davanti e di fianco, aperto solo sopra
        set(w, 0, 133, 0); set(w, 1, 131, 2); set(w, 1, 132, 2); set(w, 1, 133, 2); set(w, 1, 134, 2); w.gemsList.removeIf(g -> g[2] > 130 && g[2] < 135 && g[0] < -0.5f); gemLine(w, 0, 131, 134); w.coin = new float[] {-2f, 0.8f, 133.5f};
    }

    static void finish(World3D w, int id) { Crates3D.finish(w); }
}
