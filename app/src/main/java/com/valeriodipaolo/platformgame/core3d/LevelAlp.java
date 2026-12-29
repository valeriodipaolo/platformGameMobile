package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * La montagna in 3D: granito e neve sopra un mare di nuvole, e tre azioni che negli altri temi non ci sono (Alps). "La via ferrata" (80): pareti da scalare sui ferri; "Appesi al cavo" (82): da un
 * picco all'altro lungo i cavi, saltando dall'uno all'altro; "La palla di neve" (84): la si spinge, cresce, sfonda, riempie i crepacci e fa da gradino. Il gettone non sta mai sulla strada né vicino a una
 * fila di gemme: è un particolare fuori posto (staffe che continuano sotto il bordo, un traliccio abbandonato, una nicchia che non serve a niente) per chi si ferma a guardare.
 */
final class LevelAlp {
    private LevelAlp() {}

    private static final String[] FERRATA = {
        /* 0 il sentiero sul granito */ "4:..... ..g.. ..... ..g.. ..... ..g.. 5:.....",
        /* 1 la prima parete: quattro metri, ferri da un lato all'altro */ "3:44444 .4D4. .444. .4D4. .444. 44444 4D4D4 3:44444".replace(".4D4.", "_4D4_").replace(".444.", "_444_"),
        /* 2 due file di ferri sfalsate: si balza di lato */ "3:jjjjj jJjJj 4:jjjjj jJjJj 3:jjjjj",
        /* 3 giù a terrazze */ "3:77777 7G7G7 77777 2:_____ 3:44444 4D4D4 2:44444",
        /* 4 la parete sul vuoto: ci si butta sui ferri */ "2:_____ 3:kkkkk kKkKk 6:kkkkk kKkKk 2:kkkkk",
        /* 5 un salto qualunque... coi ferri che scendono sotto il bordo */ "3:_____ 4:kkkkk 2:_____ 3:88888 8H8H8 2:88888 2:_____ 2:55555 5E5E5 2:55555 3:22222 2B2B2 3:22222",
        /* 6 la parete delle pietre */ "4:jjjjj jJjJj 7:jjjjj jJjJj 4:jjjjj",
        /* 7 la cresta spezzata, in discesa */ "2:_____ jjj__ jJj__ jjj__ 2:_____ __888 __8H8 __888 2:_____ 555__ 5E5__ 555__ 2:_____ 11111 1A1A1 3:11111",
        /* 8 il ghiaccio */ "4:99999 9I9I9 5:99999 9I9I9 3:99999",
        /* 9 il canalone */ "2:_____ 66666 6F6F6 66666 2:_____ 33333 3C3C3 33333 2:_____ 3:..... .g.g. 7:.....",
        /* 10 la grande parete e la cima */ "3:nnnnn nNnNn 4:nnnnn nNnNn 12:nnnnn",
    };
    private static final String[] CAVI = {
        /* 0 */ "4:..... ..g.. ..... ..g.. ..... ..g.. 5:.....",
        /* 1 il primo cavo */ "22:_____ 4:..... .g.g. 5:.....",
        /* 2 due cavi che finiscono nel vuoto e uno che arriva */ "44:_____ 3:..... g...g 5:.....",
        /* 3 su per i ferri */ "3:66666 6F6F6 6:66666",
        /* 4 giù in picchiata */ "34:_____ 4:..... .g.g. 6:..... .g.g. 4:.....",
        /* 5 tre cavi: sinistra, destra, centro */ "56:_____ 3:..... .g.g. 6:.....",
        /* 6 il cavo che finisce contro una parete */ "27:_____ 4:99999 9I9I9 6:99999",
        /* 7 l'ultima traversata */ "74:_____ 3:..... g.g.g 3:..... 11111 1A1A1 22222 2B2B2 14:22222",
    };
    private static final String[] PALLA = {
        /* 0 la prima palla, il primo crepaccio */ "4:..... ..g.. 14:..... 6:_____ 4:..... g...g 3:.....",
        /* 1 lo sbarramento */ "20:..... ..g.. 5:.....",
        /* 2 la palla fa da gradino */ "6:..... .g.g. 6:..... 3:33333 3C3C3 3:33333",
        /* 3 ghiaccio e ferro */ "2:_____ 3:jjjjj jJjJj 5:jjjjj",
        /* 4 il cavo nella neve */ "26:_____ 3:..... g...g 4:.....",
        /* 5 la strada stretta: non farla cadere */ "4:..... 8:_..._ _.g._ 6:_..._ 5:..... 6:_____ 3:..... .g.g. 3:.....",
        /* 6 la nicchia che non serve */ "7:..... 2:....3 ....3 ..... 9:..... 6:_____ 4:..... g...g 3:.....",
        /* 7 pupazzi e pinguini: la palla spazza tutto */ "22:..... .g.g. 5:..... 3:33333 3C3C3 4:33333",
        /* 8 l'ultima parete e la vetta */ "2:_____ 3:nnnnn nNnNn 3:nnnnn 14:nnnnn",
    };
    private static int[] AT;

    private static void map(World3D w, String[] parts) { AT = new int[parts.length + 1]; String[] m = join(parts, AT); Levels3N.base(w, m.length); read(w, m); w.flagZ = m.length - 7; }
    private static void foe(World3D w, int type, float x, float z, float lo, float hi, float y) { add(w, type, x, z, false, lo, hi, y); }
    private static void cliff(World3D w, float a, float b, int side, float h, float foot) { w.cliffs.add(new float[] {a, b, side, h, foot}); }

    /** Ferri sulla faccia z della parete, tra x0 e x1, dalla quota y0 alla y1 (le mani). */
    private static void iron(World3D w, float z, float x0, float x1, float y0, float y1) { w.climbs.add(new float[] {x0, x1, y0, y1, z, Alps.IRON}); }
    private static void ice(World3D w, float z, float x0, float x1, float y0, float y1) { w.climbs.add(new float[] {x0, x1, y0, y1, z, Alps.ICE}); }
    /** Gemme lungo la parete: coppie x, y. */
    private static void on(World3D w, float z, float... p) { for (int i = 0; i + 1 < p.length; i += 2) gem(w, p[i], p[i + 1], z - 0.45f); }
    private static void stone(World3D w, float x, float z, float top, float foot, float period, float phase) { w.stones.add(new float[] {x, z - 0.35f, top, foot, period, phase}); }
    /** Un cavo, con gemme ogni passo metri all'altezza del robot appeso (0 = nessuna). */
    private static void cable(World3D w, float x0, float y0, float z0, float x1, float y1, float z1, float step) {
        float[] c = {x0, y0, z0, x1, y1, z1}; w.cables.add(c); if (step > 0) for (float z = z0 + 3f; z < z1 - 1.5f; z += step) gem(w, Alps.cableX(c, z), Alps.cableY(c, z) - 0.85f, z);
    }
    private static void ball(World3D w, float x, float z, float r, float... goal) { w.balls.add(goal.length > 0 ? new float[] {x, z, r, goal[0], goal[1]} : new float[] {x, z, r}); }
    private static void fill(World3D w, int x0, int x1, int z0, int z1, float y) { w.fills.add(new float[] {x0, x1, z0, z1, y}); }

    static void build(World3D w, int id) { secret = null; if (id == 80) ferrata(w); else if (id == 82) cavi(w); else palla(w); }

    private static void ferrata(World3D w) {
        map(w, FERRATA); int z; final int n = w.length;
        z = AT[1]; iron(w, z, -1.6f, 1.6f, 0.4f, 4f); on(w, z, -1.4f, 1.6f, -0.5f, 2.4f, 0.5f, 3.2f, 1.4f, 4.0f); foe(w, Enemy3.BEETLE, 0, z + 9.5f, -2f, 2f, 4f);
        z = AT[2]; iron(w, z, -2.0f, -0.9f, 4.4f, 7.4f); iron(w, z, 1.0f, 2.0f, 6.6f, 10f); on(w, z, -1.5f, 5.6f, -1.5f, 7.0f, 0f, 7.6f, 1.5f, 8.2f, 1.5f, 9.6f); foe(w, Enemy3.HOG, 0, z + 7.5f, -2f, 2f, 10f);
        z = AT[4] + 2; iron(w, z, -0.8f, 0.8f, 2.8f, 6.2f); iron(w, z, -2.1f, -1.5f, 7.4f, 8.6f); iron(w, z, 0.3f, 2.1f, 9.0f, 11f); on(w, z, 0f, 4.8f, 0f, 6.2f, -1.1f, 7.6f, -1.8f, 8.8f, -0.4f, 9.6f, 1.2f, 10.4f); foe(w, Enemy3.CROW, 0, z + 7.5f, -2f, 2f, 12.6f);
        // il gettone: le staffe dall'altra parte del salto non servono a niente... e continuano sotto il bordo, fino a una mensola che dalla strada non si vede
        z = AT[5] + 3; iron(w, z, -2.0f, -1.2f, 6.0f, 10.4f); iron(w, z, -1.2f, 1.0f, 6.0f, 6.4f); iron(w, z, 1.0f, 1.9f, 3.6f, 6.4f); w.coin = new float[] {1.5f, 4.0f, z - 0.5f};
        foe(w, Enemy3.HOG, 0, AT[5] + 12.5f, -2f, 2f, 8f); foe(w, Enemy3.BEETLE, 0, AT[5] + 25.5f, -2f, 2f, 2f);
        z = AT[6]; iron(w, z, -2.0f, 2.0f, 2.4f, 10f); for (int i = 0; i < 3; i++) stone(w, -1.5f + 1.5f * i, z, 13f, 2f, 3.9f, i * 1.3f); on(w, z, -1.5f, 3.6f, 0f, 4.8f, 1.5f, 6.0f, 0f, 7.2f, -1.5f, 8.4f, 0f, 9.6f); foe(w, Enemy3.ACORN, 0, z + 11.5f, -2f, 2f, 10f);
        eagle(w, 9f, AT[7] + 9f, 12f);
        z = AT[8]; ice(w, z, -2.0f, -0.7f, 1.4f, 4.6f); iron(w, z, 0.9f, 1.8f, 4.2f, 5.2f); ice(w, z, -1.9f, -0.3f, 5.6f, 9f); on(w, z, -1.4f, 2.6f, -1.4f, 4.0f, 0.1f, 5.0f, 1.4f, 5.6f, 0.2f, 6.6f, -1.1f, 7.2f, -1.1f, 8.4f); foe(w, Enemy3.HOG, 0, z + 8.5f, -2f, 2f, 9f);
        z = AT[9] + 13; foe(w, Enemy3.ACORN, 0, z + 4.5f, -2f, 2f, 0f);
        z = AT[10]; iron(w, z, -2.0f, -1.0f, 0.4f, 4.4f); iron(w, z, 0.7f, 2.0f, 3.8f, 7.6f); ice(w, z, -2.0f, -0.4f, 6.8f, 10.8f); iron(w, z, 0.8f, 2.0f, 9.8f, 11.6f); iron(w, z, -0.9f, 0.6f, 12.6f, 14f); stone(w, 1.4f, z, 12.4f, 0f, 3.4f, 0f);
        on(w, z, -1.5f, 1.8f, -1.5f, 3.4f, 0f, 4.6f, 1.4f, 5.4f, 1.4f, 7.0f, 0.1f, 7.8f, -1.2f, 8.8f, -1.2f, 10.4f, 0.2f, 10.8f, 1.4f, 11.6f, 0.4f, 12.8f, -0.2f, 13.8f);
        w.turns = new float[][] {{8, 0}, {AT[1], -2}, {AT[2], -5}, {AT[3], 2}, {AT[4], 6}, {AT[5], 3}, {AT[6], -3}, {AT[7], -8}, {AT[8], -3}, {AT[9], 4}, {AT[10], 2}, {n, 0}};
        w.relief = new float[][] {{0, 8f}, {AT[3], 10f}, {AT[5], 13f}, {AT[7], 16f}, {AT[9], 19f}, {n + 60, 22f}};
        cliff(w, -20, AT[1] + 5, -1, 13f, 2.2f); cliff(w, AT[2] - 5, AT[2] + 9, 1, 17f, 2.6f); cliff(w, AT[4] - 2, AT[4] + 10, -1, 18f, 2.8f); cliff(w, AT[6] - 6, AT[6] + 12, 1, 19f, 2.4f); cliff(w, AT[8] - 5, AT[8] + 9, -1, 17f, 2.4f); cliff(w, AT[10] - 9, AT[10] + 7, 1, 23f, 2.6f);
        needles(w, new float[][] {{13f, -3f, AT[1] + 4f, 4f}, {-15f, -2f, AT[3] + 6f, 4.6f}, {15f, 1f, AT[5] + 14f, 4.2f}, {-14f, 0f, AT[7] + 10f, 4.6f}, {15f, 2f, AT[9] + 6f, 4.4f}});
        Crates3D.start(w); z = AT[2]; Crates3D.low(w, 1, 3, z + 10); z = AT[6]; Crates3D.pyramid(w, z + 14); Crates3D.low(w, 1, 3, z + 7); z = AT[4]; Crates3D.low(w, 1, 3, z + 11); z = AT[8]; Crates3D.low(w, 0, 4, z + 11);
    }

    private static void needles(World3D w, float[][] at) { for (float[] q : at) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]); }

    private static void cavi(World3D w) {
        map(w, CAVI); w.firm = false; int z; final int n = w.length;
        z = AT[1]; cable(w, 0f, 2.7f, z - 1f, 0f, 2.3f, z + 23f, 3f); foe(w, Enemy3.HOG, 0, z + 28.5f, -2f, 2f, 0);
        z = AT[2]; cable(w, -1.1f, 2.8f, z - 1f, -1.1f, 2.6f, z + 17f, 3f); cable(w, 1.1f, 3.0f, z + 11f, 1.1f, 2.6f, z + 32f, 3f); cable(w, -0.9f, 3.0f, z + 25f, -0.4f, 2.4f, z + 45f, 3f); foe(w, Enemy3.BEETLE, 0, z + 49.5f, -2f, 2f, 0);
        z = AT[3]; iron(w, z, -2.0f, -0.6f, 0.4f, 3.4f); iron(w, z, 0.8f, 2.0f, 2.8f, 6f); on(w, z, -1.3f, 1.8f, -1.3f, 3.2f, 0.1f, 3.8f, 1.4f, 4.6f, 1.4f, 5.8f);
        z = AT[4]; cable(w, 0f, 8.8f, z - 1f, 0f, 2.2f, z + 35f, 3f); add(w, Enemy3.CROW, 0, z + 14.5f, false, -2.4f, 2.4f, 4.7f); add(w, Enemy3.CROW, 0, z + 24.5f, false, -2.4f, 2.4f, 2.6f); foe(w, Enemy3.HOG, 0, z + 43.5f, -2f, 2f, 0);
        z = AT[5]; cable(w, 0f, 2.8f, z - 1f, 0f, 2.6f, z + 14f, 3f); cable(w, -1.9f, 3.0f, z + 9f, -1.9f, 2.4f, z + 27f, 3f); cable(w, 0f, 2.9f, z + 21f, 0f, 2.6f, z + 35f, 3f); cable(w, 1.9f, 3.1f, z + 29f, 1.9f, 2.5f, z + 46f, 3f); cable(w, 0f, 3.0f, z + 40f, 0f, 2.3f, z + 57f, 3f); eagle(w, 9f, z + 30f, 8f);
        z = AT[6]; cable(w, 0f, 2.8f, z - 1f, 0f, 3.6f, z + 24.2f, 3f); z += 27; iron(w, z, -1.4f, 1.4f, 1.4f, 5.0f); iron(w, z, -2.1f, -1.0f, 5.9f, 9f); on(w, z, 0f, 3.4f, 0f, 4.6f, -0.9f, 6.0f, -1.6f, 7.2f, -1.6f, 8.6f); foe(w, Enemy3.ACORN, 0, z + 6.5f, -2f, 2f, 9f);
        z = AT[7]; cable(w, 0f, 11.8f, z - 1f, 0f, 9.2f, z + 17f, 3f); cable(w, 1.9f, 9.6f, z + 11f, 1.9f, 7.0f, z + 29f, 3f); cable(w, 0f, 7.4f, z + 23f, 0f, 5.6f, z + 38f, 3f); cable(w, -1.9f, 6.0f, z + 32f, -1.9f, 4.4f, z + 50f, 3f); cable(w, 0f, 4.8f, z + 44f, 0f, 2.2f, z + 75f, 3f);
        add(w, Enemy3.CROW, 0, z + 60.5f, false, -2.4f, 2.4f, 2.3f);
        // il gettone: di fianco alla partenza del cavo di mezzo c'è un traliccio abbandonato su uno spuntone, con un cavo che va dalla parte sbagliata, dietro la guglia. Da lì un altro cavo riporta sulla strada
        z = AT[5]; w.sights.add(new float[] {SkyDecor.ISLE, 5.4f, -1.3f, z - 4.5f, 1.7f, 0.8f}); w.sights.add(new float[] {SkyDecor.ISLE, 6.0f, 2.6f, z + 13.4f, 2.0f, 2.2f}); cable(w, 5.4f, 2.1f, z - 4.6f, 9.2f, 1.2f, z + 16f, 0f); secret = new float[] {9.4f, -1.6f, z + 18.4f, 2.0f}; w.sights.add(new float[] {SkyDecor.ISLE, secret[0], secret[1], secret[2], secret[3], 1.9f}); cable(w, 9.0f, 2.0f, z + 18.6f, 1.2f, 2.0f, z + 57f, 0f);
        w.turns = new float[][] {{8, 0}, {AT[1], 0}, {AT[2], 3}, {AT[3], 6}, {AT[4], 2}, {AT[5], -4}, {AT[6], -7}, {AT[7], -2}, {n, 3}};
        w.relief = new float[][] {{0, 18f}, {AT[2], 19f}, {AT[4], 20f}, {AT[6], 22f}, {n + 60, 24f}};
        cliff(w, -20, AT[1] - 3, 1, 12f, 2.6f); cliff(w, AT[1] + 22, AT[2] - 2, -1, 11f, 2.4f); cliff(w, AT[3] - 8, AT[4] - 2, 1, 16f, 2.6f); cliff(w, AT[4] + 36, AT[5] - 9, -1, 12f, 2.4f); cliff(w, AT[6] - 8, AT[6] - 1, -1, 12f, 2.6f); cliff(w, AT[6] + 26, AT[7] - 2, 1, 19f, 2.6f); cliff(w, AT[7] + 74, n + 10, -1, 14f, 2.4f);
        needles(w, new float[][] {{12f, -3f, AT[1] + 11f, 4.6f}, {-12f, -4f, AT[1] + 17f, 4.2f}, {-13f, -3f, AT[2] + 14f, 4.6f}, {13f, -4f, AT[2] + 30f, 5f}, {12f, 0f, AT[4] + 16f, 4.4f}, {-12f, -3f, AT[5] + 20f, 5f}, {14f, -3f, AT[5] + 40f, 4.8f}, {-12f, -2f, AT[6] + 12f, 4.6f}, {13f, 1f, AT[7] + 20f, 5f}, {-13f, -1f, AT[7] + 44f, 4.8f}});
        Crates3D.start(w); z = AT[4] + 34; Crates3D.stairs(w, z + 5); Crates3D.low(w, 1, 3, z + 13); z = AT[6] + 27; Crates3D.low(w, 0, 4, z + 9); z = AT[2] + 44; Crates3D.low(w, 1, 3, z + 3);
    }

    private static void palla(World3D w) {
        map(w, PALLA); int z; final int n = w.length; w.snow = new float[][] {{0, 0.7f}, {AT[1], 0.9f}, {AT[2], 1f}, {n + 40, 1f}};
        z = AT[0]; ball(w, 0f, z + 9.5f, 0.55f); fill(w, 0, 4, z + 19, z + 21, 0f);
        z = AT[1]; ball(w, 0.5f, z + 4.5f, 0.55f); snowman(w, 2, z + 22, 0f);
        z = AT[2]; ball(w, -1.5f, z + 2.5f, 0.75f, -1.5f, z + 12.0f);
        z = AT[3] + 2; ice(w, z, -1.8f, 0.2f, 1.8f, 6.4f); iron(w, z, 1.2f, 2.1f, 6.0f, 7.4f); ice(w, z, -1.6f, 0f, 7.6f, 10f); on(w, z, -0.8f, 4.0f, -0.8f, 5.2f, 0.6f, 6.6f, 1.6f, 7.6f, 0.4f, 8.4f, -0.8f, 9.4f);
        z = AT[4]; cable(w, 0.8f, 12.8f, z - 1f, 0.8f, 7.6f, z + 16f, 3f); cable(w, -1.0f, 8.0f, z + 10f, -1.0f, 2.3f, z + 27f, 3f); eagle(w, 9f, z + 13f, 9f);
        z = AT[5]; ball(w, 0f, z + 2.5f, 0.6f); fill(w, 0, 4, z + 24, z + 26, 0f);
        z = AT[6]; ball(w, 1.5f, z + 1.5f, 0.75f, 1.9f, z + 5.9f); fill(w, 0, 4, z + 20, z + 22, 0f); // una mensola di roccia che non porta da nessuna parte: con la palla accanto ci si sale, e da lassù si vede che dietro la parete ci sono altri due spuntoni; il gettone è sul secondo
        w.sights.add(new float[] {SkyDecor.ISLE, 4.7f, 4.2f, z + 10.6f, 1.5f, 0.7f}); secret = new float[] {7.4f, 2.6f, z + 13.4f, 1.6f}; w.sights.add(new float[] {SkyDecor.ISLE, secret[0], secret[1], secret[2], secret[3], 2.1f});
        z = AT[7]; ball(w, 0f, z + 3.5f, 0.6f); foe(w, Enemy3.HOG, 0, z + 9.5f, -2f, 2f, 0); snowman(w, 1, z + 14, 0f); snowman(w, 3, z + 17, 0f); foe(w, Enemy3.ACORN, 0, z + 20.5f, -2f, 2f, 0);
        z = AT[8] + 2; iron(w, z, -0.8f, 0.8f, 1.6f, 5.4f); ice(w, z, -2.1f, -1.2f, 5.6f, 9.4f); iron(w, z, 0.4f, 1.8f, 8.6f, 10.6f); ice(w, z, -1.8f, -0.4f, 10.2f, 14f); on(w, z, 0f, 3.6f, 0f, 4.8f, -1.0f, 6.0f, -1.7f, 7.2f, -1.7f, 8.6f, -0.3f, 9.4f, 1.1f, 10.4f, 0f, 11.4f, -1.1f, 12.2f, -1.1f, 13.4f);
        w.turns = new float[][] {{8, 0}, {AT[1], 3}, {AT[2], 5}, {AT[3], 2}, {AT[4], -4}, {AT[5], -7}, {AT[6], -2}, {AT[7], 4}, {AT[8], 2}, {n, 0}};
        w.relief = new float[][] {{0, 26f}, {AT[1], 27f}, {AT[2], 29f}, {AT[4], 31f}, {AT[6], 34f}, {AT[8], 38f}, {n + 60, 40f}};
        cliff(w, -20, AT[0] + 14, -1, 11f, 2.8f); cliff(w, AT[1] + 2, AT[2] + 8, 1, 12f, 2.6f); cliff(w, AT[3] - 6, AT[3] + 8, -1, 18f, 2.4f); cliff(w, AT[6] - 3, AT[6] + 5, 1, 14f, 1.7f); cliff(w, AT[7] + 4, AT[7] + 22, -1, 12f, 3f); cliff(w, AT[8] - 6, AT[8] + 6, 1, 22f, 2.6f);
        needles(w, new float[][] {{14f, -4f, AT[0] + 22f, 4.8f}, {-15f, -4f, AT[2] + 6f, 4.6f}, {-13f, -2f, AT[4] + 12f, 5f}, {14f, -4f, AT[5] + 14f, 5f}, {-14f, -4f, AT[6] + 18f, 4.8f}, {15f, -3f, AT[7] + 12f, 4.6f}});
        Crates3D.start(w); z = AT[1]; for (int r = 0; r < 2; r++) Crates3D.box(w, 0, 4, z + 14 + r, z + 14 + r, World3D.GROUND, 3); w.steels.add(new int[] {0, 4, z + 14, z + 15}); z = AT[7]; Crates3D.box(w, 0, 4, z + 24, z + 24, World3D.GROUND, 3); w.steels.add(new int[] {0, 4, z + 24, z + 24}); Crates3D.low(w, 1, 3, z + 12); z = AT[5]; Crates3D.low(w, 1, 3, z + 21);
    }

    private static float[] secret;

    static void finish(World3D w, int id) { if (secret != null) secret(w, secret); Crates3D.finish(w); }
}
