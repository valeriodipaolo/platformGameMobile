package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * La montagna in 3D, con la macchina del bosco sul lago (Wood, versione alp): il sentiero sale davvero, e la valle col lago resta sempre più in basso. "La cengia" (80): la parete da una parte e il
 * vuoto dall'altra; "Il ponte sospeso" (82): da un versante all'altro; "La cima" (84): la neve.
 */
final class LevelAlp {
    private LevelAlp() {}

    private static final String[] LEDGE = {
        /* 0 il pascolo */ "4:..... ..g.. ..... ..g.. ..... ..g.. 11:.....",
        /* 1 la cengia si stringe: il vuoto a destra */ "2:....g 3:...._ .g.__ ...__ .g.__ ...__ .g.__ 2:...__ ..___ .g___ ..___ .g___ ..___ .g.__ ...__ .g.__ 2:...__ 4:.....",
        /* 2 i gradoni, il vuoto a sinistra */ "2:..... ..... __... __.g. __... __111 __1A1 __111 __222 __2B2 __222 _2222 _2B22 33333 3C3C3 9:33333 3C333 33333 22222 2B222 11111 111A1 4:.....",
        /* 3 la cengia rotta: salti da un pezzo all'altro */ "..... ...__ .g.__ ...__ _____ _____ ...__ .g.__ ...__ _____ _____ _...._ _____ _____ __... __.g. __... _____ _____ _____ __... __.g. __... 3:.....".replace("_...._", "_.g._"),
        /* 4 la conca: casse e marmotte */ "31:.....",
        /* 5 il ponte di corda */ "2:..... _===_ _=h=_ _===_ _=h=_ 3:_===_ _=h=_ 2:_===_ _=h=_ 3:_===_ _=h=_ 2:_===_ 4:.....",
        /* 6 la salita a zigzag lungo la parete */ "1111. 1A11. 111.. .222. .2B2. .222. ..333 ..3C3 ..333 .444. .4D4. .444. 555.. 5E5.. 555.. 66666 66F66 13:66666 5:66666 6F6F6 66666",
        /* 7 giù per il canalone: a salti, da una mensola all'altra */ "2:55555 55E55 2:55555 2:44444 44D44 44444 2:_____ 3:33333 3C3C3 33333 2:_____ 22222 2B2B2 22222 2:11111 11A11 11111 3:..... ..g.. 2:.....",
        /* 8 il bivio: la cresta alta a sinistra, il sentiero basso a destra */ "..... 1.... 11... 22_.. 22_.g 33_.. 33_.. 44_.g 4D_.. 44_.. 4D_.. 44_.g 4D_.. 44_.. 44_.. 4D_.g 44_.. 4D_.. 44_.. 33_.g 33_.. 22_.. 22_.. 11... 1.... 4:.....",
        /* 9 i pali sopra la gola */ "..g.. 2:..... _rr__ _Rr__ __rr_ __rR_ _rr__ _Rr__ 3:.._.. .g_g. .._.. _rr__ _Rr__ __rr_ __rR_ __rr_ 3:..... ..g.. 19:.....",
        /* 10 l'ultimo tratto, tutto insieme */ "3:...__ .g.__ ...__ .g.__ _____ _____ __... __.g. __... __.g. _____ _____ _____ 22222 2B2B2 22222 33333 33C33 11:33333 3C3C3 8:33333",
    };
    private static final String[] SPAN = {
        /* 0 */ "4:..... .g.g. ..... .g.g. 13:.....",
        /* 1 il primo ponte: intero */ "_===_ _=h=_ 2:_===_ _=h=_ 2:_===_ _=h=_ 2:_===_ _=h=_ 2:_===_ _=h=_ 2:_===_ 4:.....",
        /* 2 lo spuntone in mezzo alla gola */ "11111 1A1A1 22222 22B22 7:22222 2B2B2 22222 11111 11A11 3:.....",
        /* 3 il ponte coi buchi */ "2:_===_ _h==_ 2:_===_ _==h_ 3:_===_ _h==_ 2:_===_ _==h_ 2:_===_ _=h=_ 3:_===_ 3:.....",
        /* 4 la conca delle casse */ "33:.....",
        /* 5 la teleferica: due cabine */ "2:..... _..._ _.g._ 13:_____ _..._ _.g._ _..._ 13:_____ _..._ _.g._ 3:.....",
        /* 6 i tronchi che dondolano sul ponte largo */ "..... 11111 1A1A1 7:11111 11A11 7:11111 11A11 5:11111 ..... ..g.. 2:.....",
        /* 7 il montacarichi e la passerella alta */ "_..._ _.g._ _..._ 5:_____ 2:66666 66F66 66666 _666_ _6F6_ _666_ _6F6_ _66__ _6F__ _66__ __66_ __F6_ __66_ 66666 6F6F6 5:66666 55555 5E5E5 44444 33333 3C3C3 22222 11111 3:.....",
        /* 8 il ponte lungo, con chi ci passa */ "..g.. ..... 3:_===_ _=h=_ 4:_===_ _h=h_ 4:_===_ _=h=_ 4:_===_ _h=h_ 4:_===_ _=h=_ 4:_===_ 4:.....",
        /* 9 i pali, poi le rocce */ "_rr__ _Rr__ _rr__ __rr_ __rR_ __rr_ _____ 2:_..._ _.g._ _____ _rrr_ _rRr_ _rrr_ _____ 3:..... 27:.....",
        /* 10 su, fino al portone */ "11111 1A1A1 22222 22B22 33333 3C3C3 11:33333 33C33 33333 3C3C3 9:33333",
    };
    private static final String[] PEAK = {
        /* 0 la neve comincia */ "4:..... ..g.. ..... ..g.. ..... ..g.. 9:.....",
        /* 1 i crepacci */ "2:_____ 3:..... .g.g. 3:..... 3:_____ 4:..... g...g 3:..... __... __.g. 3:__... 2:_____ 2:..... ..g.. 4:.....",
        /* 2 la spalla: gradoni coi pupazzi */ "11111 1A1A1 2:11111 22222 2B2B2 8:22222 33333 33C33 9:33333 3C3C3 22222 11111 2:.....",
        /* 3 la neve che cede */ "_rrr_ _rRr_ _rrr_ _rRr_ _rrr_ 2:_..._ _rr__ _Rr__ _rr__ __rr_ __rR_ __rr_ 3:..... ..g.. 23:.....",
        /* 4 la cresta sottile */ "2:_..._ __.._ __g._ __.__ __g__ __.__ __g__ _..__ _g.__ _.___ _g___ _.___ _g.__ _..._ _.g._ __.__ __g__ 2:__.__ __g__ __.__ _..._ 3:.....",
        /* 5 il seracco: su, e giù a salti */ "11... 1A... 22... 2B2.. .333. .3C3. ..444 ..4D4 55555 5E5E5 9:55555 2:_____ 2:44444 4D4D4 2:_____ 2:33333 3C3C3 2:_____ 22222 22B22 11111 3:.....",
        /* 6 la conca gelata: casse */ "34:.....",
        /* 7 il ponte nella tormenta */ "_===_ _=h=_ 2:_===_ _=h=_ 3:_===_ _=h=_ 2:_===_ _=h=_ 3:_===_ _=h=_ 2:_===_ 3:.....",
        /* 8 la parete: su di mensola in mensola, il vuoto dietro */ "111__ 1A1__ 111__ __222 __2B2 __222 333__ 3C3__ 333__ __444 __4D4 __444 555__ 5E5__ 555__ 66666 6F6F6 9:66666 66F66 6:66666",
        /* 9 la discesa dei pinguini */ "2:55555 55E55 2:44444 44D44 2:33333 3C3C3 2:22222 22B22 11111 1A1A1 2:..... ..g.. 12:.....",
        /* 10 l'ultima cresta e la cima */ "_rr__ _Rr__ _rr__ _..__ _.g__ __rr_ __rR_ __rr_ 2:..... 11111 11A11 22222 2B2B2 33333 33C33 44444 4D4D4 55555 55E55 12:55555 5E5E5 9:55555",
    };
    private static int[] AT;

    private static void map(World3D w, String[] parts) { AT = new int[parts.length + 1]; String[] m = join(parts, AT); Levels3N.base(w, m.length); read(w, m); w.flagZ = m.length - 7; }
    private static void foe(World3D w, int type, float x, float z, float lo, float hi, float y) { add(w, type, x, z, false, lo, hi, y); }
    private static void cliff(World3D w, float a, float b, int side, float h, float foot) { w.cliffs.add(new float[] {a, b, side, h, foot}); }

    static void build(World3D w, int id) { if (id == 80) ledge(w); else if (id == 82) span(w); else peak(w); }

    private static void ledge(World3D w) {
        map(w, LEDGE); int z; final int n = w.length;
        z = AT[0]; foe(w, Enemy3.BEETLE, 0, z + 14.5f, -2f, 2f, 0);
        z = AT[2]; foe(w, Enemy3.HOG, 0, z + 21.5f, -2f, 2f, 3f);
        z = AT[4]; foe(w, Enemy3.BEETLE, 0, z + 9.5f, -2f, 2f, 0); foe(w, Enemy3.ACORN, 0, z + 21.5f, -2f, 2f, 0);
        z = AT[5]; eagle(w, 9f, z + 11f, 8f);
        z = AT[6]; foe(w, Enemy3.HOG, 0, z + 22.5f, -2f, 2f, 6f); foe(w, Enemy3.CROW, 0, z + 29.5f, -2f, 2f, 8.2f);
        z = AT[8]; add(w, Enemy3.BEETLE, 1.5f, z + 9.5f, true, z + 6f, z + 13f, 0); add(w, Enemy3.BEETLE, 1.5f, z + 18.5f, true, z + 15f, z + 22f, 0);
        z = AT[9]; foe(w, Enemy3.HOG, 0, z + 26.5f, -2f, 2f, 0); eagle(w, -9f, z + 9f, 8f);
        z = AT[10]; foe(w, Enemy3.ACORN, 0, z + 23.5f, -2f, 2f, 3f);
        w.turns = new float[][] {{8, 0}, {AT[1], -3}, {AT[2], 3}, {AT[3], 8}, {AT[4], 2}, {AT[5], -4}, {AT[6], -9}, {AT[7], -2}, {AT[8], 6}, {AT[9], 9}, {AT[10], 2}, {n, 0}};
        w.relief = new float[][] {{0, 5f}, {AT[1], 6.5f}, {AT[2], 9f}, {AT[3], 11f}, {AT[4], 12f}, {AT[5], 14f}, {AT[6], 14.5f}, {AT[7], 15f}, {AT[8], 16f}, {AT[9], 18f}, {AT[10], 20f}, {n + 60, 21f}};
        cliff(w, -20, AT[2] - 3, -1, 12f, 1.4f); cliff(w, AT[2] + 2, AT[2] + 16, 1, 12f, 1.6f); cliff(w, AT[3] - 4, AT[3] + 9, -1, 11f, 1.4f); cliff(w, AT[3] + 13, AT[4] + 26, 1, 10f, 2.6f);
        cliff(w, AT[6] - 2, AT[7] + 10, -1, 13f, 1.8f); cliff(w, AT[8] - 2, AT[8] + 30, -1, 11f, 2.4f); cliff(w, AT[9] + 20, AT[10] + 5, 1, 9f, 3.8f); cliff(w, AT[10] - 2, AT[10] + 6, -1, 11f, 1.5f); cliff(w, AT[10] + 18, n + 10, 1, 9f, 6f); cliff(w, AT[10] + 20, n + 10, -1, 9f, 6f);
        sight(w, SkyDecor.FALL, -4.4f, 9.5f, AT[2] - 9f, 2.0f, 14f); sight(w, SkyDecor.FALL, -4.8f, 12f, AT[6] + 21f, 2.2f, 16f); sight(w, SkyDecor.FALL, -4.9f, 9f, AT[8] + 14f, 1.8f, 14f);
        // il gettone: dietro la parete, una mensola che dal sentiero non si vede; ci si arriva da uno spuntone appena sotto il bordo
        w.sights.add(new float[] {SkyDecor.ISLE, 5.0f, -1.9f, AT[3] + 5f, 1.5f, 0.4f}); w.sights.add(new float[] {SkyDecor.ISLE, 7.6f, -2.6f, AT[3] + 1.5f, 1.4f, 1.4f}); secret = new float[] {8.4f, -2.2f, AT[3] - 3.5f, 1.5f}; w.sights.add(new float[] {SkyDecor.ISLE, secret[0], secret[1], secret[2], secret[3], 0.7f});
        for (float[] q : new float[][] {{15f, -4f, AT[1] + 12f, 4.6f}, {-17f, -4f, AT[3] + 16f, 4.8f}, {16f, -3f, AT[5] + 10f, 5f}, {-15.5f, -3f, AT[5] + 14f, 4.6f}, {16f, -3f, AT[8] + 16f, 5f}, {16f, -4f, AT[9] + 8f, 4.8f}}) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]);
        Crates3D.start(w);
        z = AT[0]; Crates3D.pyramid(w, z + 11); Crates3D.low(w, 1, 3, z + 18); z = AT[2]; Crates3D.barricade(w, z + 18); Crates3D.low(w, 1, 3, z + 24); z = AT[1]; Crates3D.hung(w, 4, z + 9); Crates3D.hung(w, 4, z + 14); z = AT[3]; Crates3D.hung(w, 0, z + 12); Crates3D.hung(w, 4, z + 9);
        z = AT[4]; Crates3D.chain(w, z + 1, 0, 1, 0); Crates3D.stairs(w, z + 14); Crates3D.tower(w, 0, z + 18, 3); Crates3D.tower(w, 4, z + 18, 3); Crates3D.field(w, z + 25, 4);
        z = AT[6]; Crates3D.low(w, 0, 4, z + 25); Crates3D.tower(w, 1, z + 33, 2); Crates3D.tower(w, 3, z + 33, 2); z = AT[8]; Crates3D.low(w, 3, 4, z + 14); Crates3D.low(w, 0, 1, z + 9); Crates3D.low(w, 0, 1, z + 16); z = AT[9]; Crates3D.pyramid(w, z + 22); Crates3D.barricade(w, z + 31); Crates3D.low(w, 1, 3, z + 35); z = AT[10]; Crates3D.pyramid(w, z + 27);
    }

    private static void span(World3D w) {
        map(w, SPAN); w.firm = false; int z; final int n = w.length;
        z = AT[0]; foe(w, Enemy3.HOG, 0, z + 13.5f, -2f, 2f, 0);
        z = AT[2]; foe(w, Enemy3.ACORN, 0, z + 7.5f, -2f, 2f, 2f);
        z = AT[3]; for (int q : new int[] {5, 9, 13}) w.bridgeHoles.add(z + q); eagle(w, 9f, z + 9f, 8f);
        z = AT[4]; foe(w, Enemy3.BEETLE, 0, z + 12.5f, -2f, 2f, 0); foe(w, Enemy3.HOG, 0, z + 24.5f, -2f, 2f, 0);
        z = AT[5]; ferry(w, -0.6f, -0.35f, z + 5.6f, 0.6f, -0.35f, z + 15.4f, 1.55f, 0f, 9f); ferry(w, 0.6f, -0.35f, z + 21.6f, -0.6f, -0.35f, z + 31.4f, 1.55f, 0.5f, 9f); eagle(w, -9f, z + 19f, 8f);
        z = AT[6]; bell(w, z + 6.5f, 0f); bell(w, z + 14.5f, 0.5f); bell(w, z + 21.5f, 0.25f);
        z = AT[7]; sight(w, SkyDecor.LIFT, 0f, -0.8f, z + 5.6f, 1.5f, 6.4f); foe(w, Enemy3.HOG, 0, z + 27.5f, -2f, 2f, 6f); foe(w, Enemy3.CROW, 0, z + 17.5f, -2f, 2f, 7.9f);
        z = AT[8]; w.bridgeHoles.add(z + 9); w.bridgeHoles.add(z + 20); add(w, Enemy3.CROW, 0, z + 14.5f, false, -2f, 2f, 1.9f); add(w, Enemy3.CROW, 0, z + 24.5f, false, -2f, 2f, 1.9f);
        z = AT[9]; foe(w, Enemy3.ACORN, 0, z + 25.5f, -2f, 2f, 0); foe(w, Enemy3.BEETLE, 0, z + 38.5f, -2f, 2f, 0);
        z = AT[10]; foe(w, Enemy3.HOG, 0, z + 11.5f, -2f, 2f, 3f);
        w.turns = new float[][] {{8, 0}, {AT[1], 0}, {AT[2], 3}, {AT[3], 7}, {AT[4], 3}, {AT[5], -4}, {AT[6], -8}, {AT[7], -3}, {AT[8], 4}, {AT[9], 8}, {AT[10], 3}, {n, 0}};
        w.relief = new float[][] {{0, 18f}, {AT[2], 19f}, {AT[4], 20f}, {AT[5], 21f}, {AT[6], 22f}, {AT[8], 23f}, {AT[9], 24f}, {n + 60, 26f}};
        cliff(w, -20, AT[1] - 5, 1, 10f, 2.4f); cliff(w, -20, AT[1] - 9, -1, 8f, 4f); cliff(w, AT[2] + 3, AT[3] - 4, -1, 7f, 3.4f); cliff(w, AT[4] + 3, AT[5] - 4, 1, 11f, 2.8f); cliff(w, AT[4] + 8, AT[5] - 8, -1, 7f, 5f); cliff(w, AT[6] + 2, AT[7] - 5, -1, 10f, 3.6f); cliff(w, AT[7] + 9, AT[8] - 5, 1, 12f, 2.2f); cliff(w, AT[9] + 20, AT[10], -1, 9f, 3.4f); cliff(w, AT[10] + 6, n + 10, 1, 9f, 6f); cliff(w, AT[10] + 8, n + 10, -1, 9f, 6f);
        sight(w, SkyDecor.FALL, 4.8f, 11f, AT[4] + 16f, 2.2f, 16f); sight(w, SkyDecor.FALL, 4.7f, 13f, AT[7] + 26f, 2.0f, 16f);
        for (float[] q : new float[][] {{14.5f, -5f, AT[1] + 8f, 5f}, {-16f, -4f, AT[1] + 12f, 4.6f}, {-15f, -4f, AT[3] + 10f, 5f}, {16f, -5f, AT[5] + 10f, 5.2f}, {-15f, -4f, AT[5] + 24f, 4.8f}, {15.5f, -4f, AT[8] + 12f, 5f}, {-16f, -4f, AT[8] + 22f, 5f}}) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]);
        // il gettone: sotto il ponte coi buchi c'è uno spuntone; chi si lascia cadere dal buco giusto ci atterra, e risale dagli altri
        secret = new float[] {-0.2f, -3.6f, AT[3] + 9.5f, 1.7f}; for (float[] q : new float[][] {{secret[0], secret[1], secret[2], secret[3]}, {-3.6f, -2.6f, AT[3] + 13.5f, 1.4f}, {-4.4f, -1.2f, AT[3] + 18.0f, 1.4f}}) w.sights.add(new float[] {SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]});
        Crates3D.start(w);
        z = AT[0]; Crates3D.low(w, 1, 3, z + 10); Crates3D.tower(w, 0, z + 18, 2); Crates3D.tower(w, 4, z + 18, 2); z = AT[2]; Crates3D.low(w, 0, 4, z + 10);
        z = AT[4]; Crates3D.stairs(w, z + 3); Crates3D.chain(w, z + 14, -1, 0, 1); Crates3D.barricade(w, z + 27); Crates3D.low(w, 1, 3, z + 30); z = AT[6]; Crates3D.low(w, 1, 3, z + 10); Crates3D.low(w, 1, 3, z + 18); z = AT[7]; Crates3D.low(w, 1, 3, z + 24); Crates3D.barricade(w, z + 30);
        z = AT[9]; Crates3D.pyramid(w, z + 19); Crates3D.field(w, z + 29, 5); Crates3D.tower(w, 0, z + 42, 3); Crates3D.tower(w, 4, z + 42, 3); z = AT[10]; Crates3D.low(w, 1, 3, z + 8); Crates3D.pyramid(w, z + 15);
    }

    private static void peak(World3D w) {
        map(w, PEAK); int z; final int n = w.length; w.snow = new float[][] {{0, 0.55f}, {AT[1], 0.75f}, {AT[2], 0.9f}, {AT[3], 1f}, {n + 40, 1f}};
        z = AT[0]; foe(w, Enemy3.BEETLE, 0, z + 12.5f, -2f, 2f, 0);
        z = AT[2]; snowman(w, 2, z + 13, 2f); foe(w, Enemy3.ACORN, 0, z + 20.5f, -2f, 2f, 3f);
        z = AT[3]; foe(w, Enemy3.HOG, 0, z + 25.5f, -2f, 2f, 0); snowman(w, 2, z + 34, 0f);
        z = AT[4]; eagle(w, 9f, z + 12f, 8f);
        z = AT[5]; foe(w, Enemy3.HOG, 0, z + 14.5f, -2f, 2f, 5f);
        z = AT[6]; foe(w, Enemy3.ACORN, 0, z + 11.5f, -2f, 2f, 0); snowman(w, 2, z + 26, 0f);
        z = AT[7]; eagle(w, -9f, z + 10f, 8f);
        z = AT[8]; foe(w, Enemy3.HOG, 0, z + 21.5f, -2f, 2f, 6f);
        z = AT[9]; peng(w, z + 19, -2f, 2f);
        z = AT[10]; foe(w, Enemy3.ACORN, 0, z + 25.5f, -2f, 2f, 5f);
        w.turns = new float[][] {{8, 0}, {AT[1], 4}, {AT[2], 7}, {AT[3], 2}, {AT[4], -5}, {AT[5], -8}, {AT[6], -2}, {AT[7], 5}, {AT[8], 8}, {AT[9], 2}, {AT[10], -3}, {n, 0}};
        w.relief = new float[][] {{0, 26f}, {AT[1], 27f}, {AT[2], 29f}, {AT[3], 31f}, {AT[4], 33f}, {AT[5], 34f}, {AT[6], 36f}, {AT[7], 37f}, {AT[8], 38f}, {AT[9], 40f}, {AT[10], 40f}, {n + 60, 43f}};
        cliff(w, -20, AT[1] - 4, -1, 9f, 3f); cliff(w, AT[2] + 2, AT[3] - 4, 1, 10f, 2.8f); cliff(w, AT[3] + 16, AT[4] - 3, -1, 9f, 3.4f); cliff(w, AT[5] + 2, AT[5] + 20, -1, 11f, 2.2f); cliff(w, AT[6] + 3, AT[7] - 4, 1, 10f, 3f); cliff(w, AT[8] - 1, AT[9] + 2, 1, 13f, 1.8f); cliff(w, AT[9] + 10, AT[10] - 3, -1, 8f, 3.4f);
        for (float[] q : new float[][] {{15f, -4f, AT[1] + 12f, 5f}, {-16f, -4f, AT[2] + 12f, 4.8f}, {15.5f, -4f, AT[4] + 10f, 5f}, {16f, -4f, AT[5] + 20f, 5f}, {-15f, -4f, AT[7] + 9f, 5f}, {15.5f, -4f, AT[7] + 14f, 4.6f}, {-16f, -4f, AT[8] + 16f, 5f}}) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]);
        // il gettone: dalla cresta sottile si scende a sinistra su uno spuntone, poi sullo scoglio grande con gli abeti; dietro, dove dal sentiero non si vede, c'è una mensola
        secret = new float[] {-11.6f, -2.5f, AT[4] + 24.6f, 1.4f}; for (float[] q : new float[][] {{-4.5f, -1.4f, AT[4] + 13.2f, 1.5f}, {-10.4f, -3.0f, AT[4] + 18.2f, 4.4f}, {secret[0], secret[1], secret[2], secret[3]}}) w.sights.add(new float[] {SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]});
        Crates3D.start(w);
        z = AT[0]; Crates3D.pyramid(w, z + 16); z = AT[2]; Crates3D.low(w, 1, 3, z + 9); Crates3D.barricade(w, z + 24); z = AT[3]; Crates3D.stairs(w, z + 19); Crates3D.low(w, 0, 4, z + 29); z = AT[5]; Crates3D.low(w, 1, 3, z + 17);
        z = AT[6]; Crates3D.chain(w, z + 1, 0, -1, 0); Crates3D.barricade(w, z + 16); Crates3D.tower(w, 0, z + 21, 3); Crates3D.tower(w, 4, z + 21, 3); Crates3D.field(w, z + 29, 4); z = AT[8]; Crates3D.pyramid(w, z + 25); z = AT[9]; Crates3D.low(w, 1, 3, z + 22); Crates3D.barricade(w, z + 25); z = AT[10]; Crates3D.low(w, 0, 4, z + 23); Crates3D.pyramid(w, z + 29);
    }

    /** Lo spuntone del gettone. */
    private static float[] secret;

    static void finish(World3D w, int id) { secret(w, secret); Crates3D.finish(w); }
}
