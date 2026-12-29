package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * L'isola e il deserto all'aperto, con la macchina del bosco sul lago (Wood.land): "La laguna" (88), sempre sull'acqua, di scoglio in scoglio e di zattera in zattera; "Il canyon" (91), sul bordo di una gola
 * col fiume in fondo. E "La fonderia" (96), con la macchina della fabbrica: sotto le passerelle c'è metallo fuso.
 */
final class LevelLands {
    private LevelLands() {}

    private static final String[] LAGOON = {
        /* 0 la spiaggia */ "4:..... ..g.. ..... ..g.. ..... ..g.. 11:.....",
        /* 1 i primi scogli */ "2:_____ 3:..... .g.g. ..... 2:_____ 2:___.. ___g. 2:___.. 2:_____ 2:..___ .g___ 2:..___ 2:_____ 4:.....",
        /* 2 il promontorio */ "11111 1A1A1 2:11111 22222 2B2B2 9:22222 33333 3C3C3 5:33333 22222 2B2B2 11111 3:.....",
        /* 3 il pontile */ "_===_ _=h=_ 3:_===_ _h==_ 3:_===_ _==h_ 3:_===_ _=h=_ 2:_===_ 5:.....",
        /* 4 la cala delle casse */ "32:.....",
        /* 5 le zattere */ "2:..... _..._ _.g._ 13:_____ _..._ _.g._ _..._ 13:_____ _..._ _.g._ 3:.....",
        /* 6 il bivio: gli scogli alti a sinistra, la lingua di sabbia a destra */ "..... 1.... 11... 22_.. 22_.g 33_.. 33_.. 4D_.g 44_.. _____ 44_.. 4D_.. 44_.g _____ _____ 55_.. 5E_.g 55_.. _____ 4D_.. 44_.g 33_.. 2B_.. 11... 1.... 4:.....",
        /* 7 i pali del vecchio molo */ "..g.. 2:..... _rr__ _Rr__ __rr_ __rR_ _rr__ _Rr__ __rr_ __rR_ 3:.._.. .g_g. .._.. ___rr ___Rr __rr_ __rR_ _rr__ _Rr__ 3:..... ..g.. 17:.....",
        /* 8 la scogliera: su a zigzag */ "1111. 1A11. 111.. .222. .2B2. .222. ..333 ..3C3 ..333 .444. .4D4. .444. 555.. 5E5.. 555.. 55555 55E55 11:55555",
        /* 9 giù a salti, da uno scoglio all'altro */ "2:_____ 2:44444 4D4D4 44444 2:_____ 2:33333 33C33 33333 2:_____ 2:22222 2B2B2 22222 2:_____ 11111 1A1A1 11111 3:.....",
        /* 10 l'ultima spiaggia */ "2:_____ _..._ _.g._ _..._ 2:_____ __... __.g. __... 2:_____ 2:..... .g.g. 12:..... ..g.. 9:.....",
    };
    private static final String[] CANYON = {
        /* 0 l'orlo */ "4:..... .g.g. ..... .g.g. 12:.....",
        /* 1 le lastre sospese sul vuoto */ "_rrr_ _rRr_ _rrr_ 3:..... ..g.. 2:..... _rr__ _Rr__ __rr_ __rR_ _rr__ _Rr__ 4:.....",
        /* 2 le terrazze rosse */ "11111 11A11 22222 2B2B2 33333 33C33 10:33333 _____ _____ 22222 2B2B2 2:22222 _____ _____ 11111 11A11 11111 3:.....",
        /* 3 l'arco di roccia, stretto */ "2:_..._ __.._ __g._ __.__ __g__ __.__ __.__ __g__ __.__ _..__ _g.__ _.___ _g___ _.___ _..._ _.g._ 4:.....",
        /* 4 l'accampamento: casse */ "31:.....",
        /* 5 il ponte di corda, col vento */ "_===_ _=h=_ 3:_===_ _h==_ 3:_===_ _==h_ 3:_===_ _h==_ 3:_===_ _=h=_ 2:_===_ 4:.....",
        /* 6 il montacarichi e la strada alta */ "_..._ _.g._ _..._ 5:_____ 2:66666 66F66 66666 _666_ _6F6_ _666_ _66__ _6F__ _66__ _666_ __66_ __F6_ __66_ 66666 6F6F6 6:66666 55555 5E5E5 44444 33333 3C3C3 22222 11111 3:.....",
        /* 7 i pinnacoli */ "2:_____ __.__ _.g._ __.__ 2:_____ _1___ 1A1__ _1___ 2:_____ ___2_ __2B2 ___2_ 2:_____ 333__ 3C3__ 333__ 2:_____ 22222 2B2B2 11111 3:.....",
        /* 8 la carovana: scorpioni e casse */ "26:.....",
        /* 9 la cengia, prima da una parte poi dall'altra */ "2:...__ .g.__ ...__ ..___ .g___ ..___ .g.__ ...__ 2:_____ 2:__... __.g. __... ___.. ___g. ___.. __.g. __... 4:.....",
        /* 10 la scalinata del portone */ "11111 1A1A1 22222 22B22 33333 3C3C3 10:33333 44444 44D44 55555 5E5E5 17:55555",
    };
    private static final String[] FOUNDRY = {
        /* 0 l'ingresso */ "4:..... ..g.. ..... ..g.. ..... ..g.. 9:.....",
        /* 1 il nastro in salita di gradini */ "3:..... 11111 1A1A1 2:11111 22222 2B2B2 2:22222 33333 3C3C3 9:33333 22222 11111 3:.....",
        /* 2 le lastre sul metallo fuso */ "_rrr_ _rRr_ _rrr_ _rRr_ 3:..... _rr__ _Rr__ _rr__ __rr_ __rR_ __rr_ ___rr ___Rr 3:..... ..g.. 5:.....",
        /* 3 le presse sulla passerella */ "_..._ _.g._ 3:_..._ _.g._ 3:_..._ _.g._ 3:_..._ _.g._ 3:_..._ 4:.....",
        /* 4 il deposito delle casse */ "30:.....",
        /* 5 il bivio: in alto le passerelle, in basso il nastro */ "..... 1.... 11... 22_.. 33_.. 44_.. 4D_.. 44_.. 2:4D_.. 44_.. ___.. ___.. 44_.. 4D_.. 44_.. 4D_.. ___.. ___.. 44_.. 4D_.. 44_.. 33_.. 22_.. 11... 1.... 4:.....",
        /* 6 i laser sul vuoto */ "2:_..._ _.g._ 2:_..._ 2:_____ 2:_..._ _.g._ 2:_..._ 2:_____ 2:_..._ _.g._ 2:_..._ 4:.....",
        /* 7 la colata: lastre che si alternano */ "_rr__ _Rr__ _rr__ _..__ _.g__ __rr_ __rR_ __rr_ ___._ __g._ _rr__ _Rr__ _rr__ __rr_ __rR_ 3:..... ..g.. 12:.....",
        /* 8 la torre: su e giù */ "11111 1A1A1 22222 2B2B2 33333 3C3C3 44444 4D4D4 9:44444 ____1 ____2 2:33333 3C3C3 33333 _____ _____ 2:22222 2B2B2 22222 _____ _____ 11111 11A11 3:.....",
        /* 9 la spedizione */ "3:..... .g.g. 23:.....",
    };
    private static int[] AT;
    private static float[] secret;

    private static void map(World3D w, String[] parts) { AT = new int[parts.length + 1]; String[] m = join(parts, AT); Levels3N.base(w, m.length); read(w, m); w.flagZ = m.length - 7; }
    private static Enemy3 foe(World3D w, int type, float z, float y) { return add(w, type, 0, z, false, -2f, 2f, y); }
    private static void crab(World3D w, float z, float y) { foe(w, Enemy3.BEETLE, z, y).skin = Enemy3.SKIN_CRAB; }
    private static void tiki(World3D w, int col, float z, float y) { Enemy3 e = add(w, Enemy3.SNOWMAN, col - 2f, z, false, col - 2f, col - 2f, y); e.skin = Enemy3.SKIN_TIKI; }
    private static void scorpion(World3D w, float z, float y) { foe(w, Enemy3.BEETLE, z, y).skin = Enemy3.SKIN_SCORPION; }
    private static void vulture(World3D w, float z, float y) { foe(w, Enemy3.CROW, z, y).skin = Enemy3.SKIN_VULTURE; }
    private static void robot(World3D w, float z, float y) { foe(w, Enemy3.BEETLE, z, y).skin = Enemy3.SKIN_ROBOT; }
    private static void cliff(World3D w, float a, float b, int side, float h, float foot) { w.cliffs.add(new float[] {a, b, side, h, foot}); }
    private static void isle(World3D w, float x, float y, float z, float k) { sight(w, SkyDecor.ISLE, x, y, z, k, z); }

    static void build(World3D w, int id) { if (id == 88) lagoon(w); else if (id == 91) canyon(w); else foundry(w); }

    private static void lagoon(World3D w) {
        map(w, LAGOON); w.firm = true; int z; final int n = w.length;
        z = AT[0]; crab(w, z + 13.5f, 0); z = AT[2]; crab(w, z + 11.5f, 2f); tiki(w, 4, z + 19.5f, 3f); z = AT[4]; crab(w, z + 10.5f, 0); crab(w, z + 22.5f, 0);
        z = AT[6]; add(w, Enemy3.BEETLE, 1.5f, z + 5.5f, true, z + 3.5f, z + 8.5f, 0).skin = Enemy3.SKIN_CRAB; z = AT[7]; tiki(w, 0, z + 31.5f, 0); crab(w, z + 37.5f, 0); z = AT[8]; crab(w, z + 24.5f, 5f); z = AT[10]; crab(w, z + 20.5f, 0); tiki(w, 4, z + 22.5f, 0);
        z = AT[5]; ferry(w, -0.6f, -0.35f, z + 5.6f, 0.6f, -0.35f, z + 15.4f, 1.55f, 0f, 9f); ferry(w, 0.6f, -0.35f, z + 21.6f, -0.6f, -0.35f, z + 31.4f, 1.55f, 0.5f, 9f);
        w.turns = new float[][] {{8, 0}, {AT[1], 4}, {AT[2], 8}, {AT[3], 3}, {AT[4], -4}, {AT[5], -8}, {AT[6], -2}, {AT[7], 5}, {AT[8], 8}, {AT[9], 2}, {AT[10], -3}, {n, 0}};
        cliff(w, AT[2] + 6, AT[3] - 5, -1, 7f, 3f); cliff(w, AT[4] + 6, AT[5] - 6, 1, 8f, 3.4f); cliff(w, AT[8] - 1, AT[8] + 24, -1, 9f, 1.9f); cliff(w, AT[10] + 18, n + 10, 1, 6f, 6f);
        sight(w, SkyDecor.FALL, 4.8f, 8f, AT[4] + 17f, 2.0f, 12f);
        for (float[] q : new float[][] {{13f, -3f, AT[1] + 6f, 3.6f}, {-15f, -3f, AT[1] + 16f, 4.6f}, {15f, -3f, AT[3] + 9f, 4.8f}, {-13f, -3f, AT[3] + 3f, 3.4f}, {-15f, -3f, AT[5] + 10f, 4.8f}, {14f, -3f, AT[5] + 22f, 4.4f}, {14.5f, -3f, AT[6] + 12f, 4.6f}, {-14f, -3f, AT[7] + 8f, 4.6f}, {15f, -3f, AT[9] + 8f, 4.6f}, {-15f, -3f, AT[9] + 16f, 4.8f}}) isle(w, q[0], q[1], q[2], q[3]);
        // il gettone: dal pontile si scende su uno scoglio basso, poi sull'isola con le palme; dietro, dalla parte del mare, c'è una mensola che dal pontile non si vede
        float s = AT[3] + 9f; secret = new float[] {-11.8f, -2.4f, s + 8.6f, 1.4f}; isle(w, -4.4f, -1.4f, s, 1.5f); isle(w, -10.2f, -2.6f, s + 3.6f, 3.6f); isle(w, secret[0], secret[1], secret[2], secret[3]);
        Crates3D.start(w);
        z = AT[0]; Crates3D.pyramid(w, z + 11); Crates3D.low(w, 1, 3, z + 17); z = AT[2]; Crates3D.barricade(w, z + 9); Crates3D.low(w, 1, 3, z + 14);
        z = AT[4]; Crates3D.stairs(w, z + 3); Crates3D.chain(w, z + 13, 0, -1, 0); Crates3D.tower(w, 0, z + 20, 3); Crates3D.tower(w, 4, z + 20, 3); Crates3D.field(w, z + 25, 4);
        z = AT[6]; Crates3D.low(w, 3, 4, z + 11); Crates3D.low(w, 3, 4, z + 17); z = AT[7]; Crates3D.pyramid(w, z + 34); Crates3D.low(w, 0, 4, z + 41); z = AT[8]; Crates3D.low(w, 1, 3, z + 20); z = AT[10]; Crates3D.barricade(w, z + 17); Crates3D.low(w, 1, 3, z + 24);
    }

    private static void canyon(World3D w) {
        map(w, CANYON); w.firm = false; int z; final int n = w.length;
        z = AT[0]; scorpion(w, z + 13.5f, 0); z = AT[2]; scorpion(w, z + 11.5f, 3f); vulture(w, z + 20.5f, 5f); z = AT[4]; scorpion(w, z + 10.5f, 0); scorpion(w, z + 23.5f, 0);
        z = AT[5]; w.bridgeHoles.add(z + 7); w.bridgeHoles.add(z + 11); w.bridgeHoles.add(z + 15); vulture(w, z + 13.5f, 2f); z = AT[6]; sight(w, SkyDecor.LIFT, 0f, -0.8f, z + 5.6f, 1.5f, 6.4f); scorpion(w, z + 29.5f, 6f); vulture(w, z + 18.5f, 7.9f);
        z = AT[8]; scorpion(w, z + 8.5f, 0); scorpion(w, z + 17.5f, 0); z = AT[10]; scorpion(w, z + 10.5f, 3f); vulture(w, z + 25.5f, 7f);
        w.turns = new float[][] {{8, 0}, {AT[1], -4}, {AT[2], -8}, {AT[3], -3}, {AT[4], 5}, {AT[5], 9}, {AT[6], 3}, {AT[7], -5}, {AT[8], -8}, {AT[9], -1}, {AT[10], 4}, {n, 0}};
        w.relief = new float[][] {{0, 22f}, {AT[2], 23f}, {AT[4], 24f}, {AT[6], 25f}, {AT[8], 26f}, {n + 60, 28f}};
        cliff(w, -20, AT[1] - 5, -1, 10f, 2.6f); cliff(w, AT[2] + 5, AT[2] + 16, 1, 11f, 2.4f); cliff(w, AT[4] + 3, AT[5] - 4, -1, 12f, 2.6f); cliff(w, AT[4] + 9, AT[5] - 8, 1, 7f, 4.6f); cliff(w, AT[6] + 9, AT[7] - 5, -1, 12f, 2.2f); cliff(w, AT[8] + 3, AT[9] - 3, 1, 11f, 2.8f); cliff(w, AT[9] + 1, AT[9] + 8, -1, 10f, 1.6f); cliff(w, AT[9] + 12, AT[10] + 2, 1, 10f, 1.6f); cliff(w, AT[10] + 18, n + 10, -1, 9f, 6f);
        for (float[] q : new float[][] {{14.5f, -5f, AT[1] + 8f, 5f}, {-16f, -4f, AT[1] + 14f, 4.6f}, {-15f, -4f, AT[3] + 9f, 5f}, {16f, -5f, AT[5] + 8f, 5.2f}, {-15f, -4f, AT[5] + 16f, 4.8f}, {15.5f, -4f, AT[7] + 8f, 5f}, {-15f, -4f, AT[7] + 18f, 4.8f}}) isle(w, q[0], q[1], q[2], q[3]);
        // il gettone: dalla strada alta si vede, là sotto, un pinnacolo più basso; da quello si passa sulla mesa grande, e dietro la mesa, più giù, c'è una mensola che dalla strada resta coperta
        float s = AT[3] + 6f; secret = new float[] {10.8f, -2.6f, s + 8.4f, 1.4f}; isle(w, 3.6f, -1.0f, s, 1.4f); isle(w, 8.6f, -1.6f, s + 3.2f, 3.4f); isle(w, secret[0], secret[1], secret[2], secret[3]);
        Crates3D.start(w);
        z = AT[0]; Crates3D.low(w, 1, 3, z + 11); Crates3D.tower(w, 0, z + 17, 2); Crates3D.tower(w, 4, z + 17, 2); z = AT[2]; Crates3D.pyramid(w, z + 9); Crates3D.low(w, 1, 3, z + 14);
        z = AT[4]; Crates3D.chain(w, z + 2, 0, 1, 0); Crates3D.barricade(w, z + 14); Crates3D.stairs(w, z + 17); Crates3D.low(w, 0, 4, z + 27); z = AT[6]; Crates3D.low(w, 1, 3, z + 26);
        z = AT[8]; Crates3D.pyramid(w, z + 4); Crates3D.tower(w, 0, z + 12, 3); Crates3D.tower(w, 4, z + 12, 3); Crates3D.field(w, z + 20, 4); z = AT[10]; Crates3D.barricade(w, z + 13); Crates3D.low(w, 1, 3, z + 23);
    }

    private static void foundry(World3D w) {
        map(w, FOUNDRY); w.look = null; w.belt = new byte[w.length * w.W]; int z;
        z = AT[0]; robot(w, z + 13.5f, 0); z = AT[1]; Levels3W.belt(w, z, z + 2, 0, 4, 3); robot(w, z + 16.5f, 3f); z = AT[2]; robot(w, z + 21.5f, 0);
        z = AT[3]; for (int i = 0; i < 3; i++) { Levels3J.crusher(w, 1, z + 4 + 5 * i, 2.8f, 0.9f * i); Levels3J.crusher(w, 2, z + 4 + 5 * i, 2.8f, 0.9f * i); Levels3J.crusher(w, 3, z + 4 + 5 * i, 2.8f, 0.9f * i); }
        z = AT[4]; robot(w, z + 9.5f, 0); Levels3W.drone(w, z + 21);
        z = AT[5]; for (int q = z + 4; q <= z + 20; q++) for (int x = 3; x <= 4; x++) w.belt[q * w.W + x] = 3; Levels3J.crusher(w, 3, z + 9, 2.6f, 0f); Levels3J.crusher(w, 4, z + 9, 2.6f, 1.3f); Levels3J.crusher(w, 3, z + 16, 2.6f, 1.3f); Levels3J.crusher(w, 4, z + 16, 2.6f, 0f);
        z = AT[6]; Levels3W.laser(w, z + 2, 2.8f, 0f, -1); Levels3W.laser(w, z + 9, 2.8f, 0.9f, -1); Levels3W.laser(w, z + 16, 2.8f, 1.8f, -1);
        z = AT[7]; robot(w, z + 21.5f, 0); Levels3W.drone(w, z + 27); z = AT[8]; robot(w, z + 12.5f, 4f);
        z = AT[9]; Levels3W.belt(w, z + 6, z + 12, 0, 4, 4); Levels3W.laser(w, z + 9, 2.6f, 0f, 2); robot(w, z + 15.5f, 0);
        Crates3D.start(w);
        z = AT[0]; Crates3D.low(w, 1, 3, z + 10); Crates3D.pyramid(w, z + 16); z = AT[1]; Crates3D.low(w, 1, 3, z + 19); z = AT[2]; Crates3D.low(w, 0, 4, z + 23);
        z = AT[4]; Crates3D.stairs(w, z + 3); Crates3D.barricade(w, z + 12); Crates3D.tower(w, 0, z + 16, 3); Crates3D.tower(w, 4, z + 16, 3); Crates3D.field(w, z + 23, 4); z = AT[7]; Crates3D.chain(w, z + 23, 0, -1, 0); z = AT[8]; Crates3D.low(w, 1, 3, z + 14); z = AT[9]; Crates3D.pyramid(w, z + 3);
    }

    static void finish(World3D w, int id) {
        if (id == 96) w.coin = new float[] {2f, 1.7f, AT[8] + 17.5f};          // appena dietro la torre, tre blocchi sotto il ciglio: ci si lascia cadere rasente al muro
        else secret(w, secret);
        Crates3D.finish(w);
    }
}
