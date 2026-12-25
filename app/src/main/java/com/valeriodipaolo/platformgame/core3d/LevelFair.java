package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Livello 37 del menu (24), "Cielo alto": la festa in cielo. Qui è tutto un luna park di nuvole, stelle e soli: due giostre che girano al
 * contrario, le canne di un organo gigante, i tappeti elastici, la ruota panoramica, la strada di nuvolette che disegna un cuore e una
 * stella. I simboli della mappa li spiega SkyKit.
 */
public final class LevelFair {
    private LevelFair() {}

    private static final String[] PARTS = {
        /* 0 la piazza: due soli girano attorno a due palchi */ "4:..... ..g.. ..... .g.g. ..... ..... ..... 1...1 ..... ..2.. .2B2. ..2.. ..... g...g ..... 1...1 ..... ..2.. .2B2. ..2.. ..... g...g ..... ..g.. 3:.....",
        /* 1 le due giostre */ "6:_____ 2:__2__ 12:_____ 2:__2__ 5:_____",
        /* 2 */ "..... ..g.. ..... 1...1 1...1 ..... .g.g. .....",
        /* 3 le canne dell'organo */ "11___ 1A___ _____ _22__ _2B__ _____ __33_ __C3_ _____ ___44 ___4D _____ __55_ __5E_ _____ _66__ _F6__ _____ 77___ 7G___ _____ _777_ 2:77777 7G7G7 5:77777 77G77 3:77777",
        /* 4 il tuffo */ "2:66666 2:44444 2:22222 3:..... ..g.. 2:.....",
        /* 5 i tappeti elastici */ "5:ooooo 8:_____ 5:ooooo 8:_____ 5:ooooo 7:_____ 7:..... ..g.. .....",
        /* 6 la pioggia di stelle, tra le bancarelle */ "..... c...c ..... .1.1. .A.A. .1.1. ..... ..g.. ..... 1.1.1 1.A.1 1.1.1 ..... g...g ..... .1.1. .A.A. .1.1. ..... c.g.c ..... ..... ..g.. .....",
        /* 7 la ruota panoramica */ "18:_____",
        /* 8 in alto: i cancelli del sole e le campane */ "lllll llLll 3:lllll nnlnn lllll lLlLl 3:lllll nlnnn lllll lLllL 3:lllll nnnln lllll llLll 5:lllll",
        /* 9 la discesa di colonna in colonna */ "_lll_ _lLl_ 2:_____ __jj_ __jJ_ 2:_____ 88___ 8H___ 2:_____ _66__ _6F__ 2:_____ __44_ __4D_ 2:_____ _22__ _2B__ 2:..... ..g.. ..... 4( _..._ _..._ _.g._ _..._ _..._ ) 2:.....",
        /* 10 il cuore e la stella: nuvolette che cedono */ "_rrr_ rrrrr rr_rr r___r rr_rr _rRr_ __r__ __.__ _.g._ __.__ __r__ _rRr_ rrrrr rrRrr _rrr_ _r_r_ rR_Rr r___r 2:_..._ _.g._ _..._ rr_rr rr_rr rRrRr rrrrr _rrr_ __r__ 2:..... ..g.. .....",
        /* 11 il giardino dei giochi */ "..... 1...1 11.11 1A.A1 11.11 1...1 ..... g...g ..... ..2.. .232. .3C3. .232. ..2.. ..... g...g ..... c.g.c ..... 22... 2B... 22.11 ...1A 22.11 2B... 22... ..... ..g.. .....",
        /* 12 l'arcobaleno coi soli */ "3:_===_ _=h=_ 3:_===_ _h==_ 2:_===_ _=h=_ 3:_===_ _==h_ 3:_===_ _=h=_ 2:_===_ ..... ..g.. .....",
        /* 13 il pozzo dei petali */ "7:_____ 99999 99I99 99999 9I9I9 99999 99999 2:77777 7G777 2:55555 555E5 2:33333 3C333 2:11111 ..... ..g.. .....",
        /* 14 il viale */ "..... g...g ..... 1...1 1A.A1 1...1 ..... g...g ..... ..g.. ..... c.g.c ..... g...g ..... ..g.. ..... c.g.c ..... g...g ..... ..g.. 13:.....",
    };
    private static final int[] AT = new int[PARTS.length + 1];
    private static final String[] MAP = join(PARTS, AT);

    static int rows() { return MAP.length; }

    /** Inizio dei tratti, per gli strumenti di prova. */
    public static int at(int part) { return AT[part]; }

    static void build(World3D w) {
        read(w, MAP);
        w.flagZ = MAP.length - 9;
        int z;
        // --- la piazza: i soli girano attorno ai palchi, uno per verso
        ring(w, 0f, 1.0f, 13.5f, 2.35f, 1.35f); ring(w, 0f, 1.0f, 21.5f, 2.35f, -1.5f); for (Enemy3 e : w.enemies) e.x = 2.35f;
        // --- le due giostre: quattro nuvole ciascuna, girano in versi opposti; il pilastro in mezzo è il palo
        z = AT[1]; carousel(w, 0f, 0.7f, z + 7f, 5.3f, 1.72f, 4, 0.42f); carousel(w, 0f, 0.7f, z + 21f, 5.3f, 1.72f, 4, -0.42f);
        // --- l'organo: le stelle cadono sulle canne, una sì e una no; in cima l'angioletto
        z = AT[3]; fall(w, 0.5f, z + 7f); fall(w, 0.5f, z + 13f); fall(w, -1.5f, z + 19f); angel(w, z + 24f, z + 32f);
        // --- tappeti
        z = AT[5]; for (int i = 0; i < 3; i++) for (float[] q : new float[][] {{2.7f, 3.9f}, {5.3f, 5.2f}, {7.9f, 5.6f}, {10.5f, 4.5f}, {12.6f, 2.8f}}) gem(w, 0, q[1], z + 0.6f + 13 * i + 1.6f * i + q[0]); eagle(w, 9f, AT[6] - 2f, 9f);
        // --- pioggia di stelle
        z = AT[6]; float[][] m = {{0f, 2.5f}, {-2f, 5.5f}, {2f, 8.5f}, {-1f, 11.5f}, {0f, 14.5f}, {2f, 17.5f}, {-1f, 21.5f}};
        for (float[] q : m) fall(w, q[0], z + q[1]);
        // --- la ruota: cinque nuvole che salgono in tondo fino al piano alto
        wheel(w, 0f, 7.4f, AT[7] + 9.1f, 7.0f, 1.7f, 5, -0.34f);
        // --- i cancelli: un sole nel varco, una campana tra l'uno e l'altro
        z = AT[8]; sun(w, 0f, 13.55f, z + 4.45f, 1.1f, 1.7f); bell(w, z + 9.0f, 0f); sun(w, -1f, 13.55f, z + 10.45f, 1.1f, -1.9f); bell(w, z + 15.0f, 0.5f); sun(w, 1f, 13.55f, z + 16.45f, 1.1f, 2.0f);
        // --- la passerella delle campane: quattro, sempre più sfasate, su una strada larga tre
        z = AT[9] + 23; for (int i = 0; i < 4; i++) bell(w, z + 2.5f + 5f * i, 0.30f * i);
        eagle(w, -9f, AT[9] + 12f, 15f);
        // --- cuore e stella
        angel(w, AT[10] + 26f, AT[10] + 32f);
        // --- giochi
        z = AT[11]; twister(w, z + 14.6f, z + 18f); bell(w, z + 7.5f, 0.2f); angel(w, z + 19f, z + 28f);
        // --- arcobaleno: i soli gli girano attorno
        z = AT[12]; w.bridgeHoles.add(z + 5); w.bridgeHoles.add(z + 12); sun(w, 0f, 0.6f, z + 5.5f, 2.6f, 1.6f); sun(w, 0f, 0.6f, z + 13f, 2.6f, -1.8f);
        // --- pozzo
        z = AT[13]; w.drafts.add(new float[] {0f, z + 4f, 2.5f, 10.3f, 3.6f}); bell(w, z + 11.3f, 0.6f); eagle(w, 9f, z + 20f, 12f);
        // --- viale
        z = AT[14]; twister(w, z + 7f, z + 11f);

        w.turns = new float[][] {{10, 0}, {28, 0}, {AT[1] + 26, -3}, {AT[3] + 10, 4}, {AT[4], 8}, {AT[5] + 10, 6}, {AT[6] + 10, -3}, {AT[7] + 10, -8}, {AT[8] + 10, -8}, {AT[9] + 14, 0}, {AT[10] + 16, 6}, {AT[11] + 14, 8}, {AT[12] + 10, 1}, {AT[13], -6}, {AT[14], -7}, {AT[14] + 30, -3}};
        w.relief = new float[][] {{8, 1}, {28, 0}, {AT[2], -0.5f}, {AT[3] + 20, 2}, {AT[4] + 8, 0}, {AT[6], 1.5f}, {AT[7], 3}, {AT[8] + 10, 3}, {AT[10], 0}, {AT[11] + 14, 3}, {AT[12] + 10, 1}, {AT[13] + 10, 2}, {AT[14] + 10, 5}, {AT[14] + 30, 6}};
        w.cliffs.add(new float[] {AT[6] + 2, AT[6] + 20, -1, 8f}); w.cliffs.add(new float[] {AT[11] + 2, AT[11] + 22, 1, 9f});

        isles(w, STEPS);
        z = AT[1];
        sight(w, SkyDecor.ISLE, 13.8f, -1.6f, z + 6f, 4.4f, 0.4f);                                                    // l'isola che le giostre sfiorano
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.6f);
        // fontane, alberi in fiore, festoni
        for (float[] q : new float[][] {{-4.8f, 5f}, {4.8f, 5f}, {4.9f, 17.4f}, {-4.9f, 25.5f}, {4.9f, AT[2] + 4}, {-4.9f, AT[4] + 9}, {4.9f, AT[4] + 9}, {4.9f, AT[6] + 10}, {-4.9f, AT[11] + 7}, {-4.9f, AT[11] + 20}, {4.9f, AT[13] - 1.5f}, {-4.9f, AT[14] + 7}, {4.9f, AT[14] + 7}, {-5f, AT[14] + 19}, {5f, AT[14] + 19}}) sight(w, SkyDecor.FOUNT, q[0], 0, q[1], 1.15f, 0);
        for (float[] q : new float[][] {{-4.4f, 11f, 4.4f}, {4.5f, 12f, 4.2f}, {4.6f, 24f, 4.8f}, {-4.5f, AT[2] + 3, 4.6f}, {4.6f, AT[3] - 1, 4.2f}, {4.5f, AT[6] + 4, 4.6f}, {4.6f, AT[6] + 18, 4.4f}, {-4.5f, AT[9] + 25, 4.2f}, {-4.5f, AT[11] + 2, 4.6f}, {-4.4f, AT[11] + 13, 4.8f}, {4.5f, AT[11] + 26, 4.4f}, {-4.5f, AT[14] + 1, 4.4f}, {4.5f, AT[14] + 13, 4.8f}, {-4.5f, AT[14] + 13, 4.6f}})
            sight(w, SkyDecor.TREE, q[0], 0, q[1], q[2], q[0] < 0 ? -0.35f : 0.35f);
        for (float x : new float[] {-3.4f, 3.4f}) { sight(w, SkyDecor.FLAGS, x, 0, 8f, 18f, 0); sight(w, SkyDecor.FLAGS, x, 0, AT[14] + 2f, 18f, 0); }
        sight(w, SkyDecor.FLAGS, -3.5f, 0, AT[12] - 1.5f, 22f, 0);
        sight(w, SkyDecor.FALL, -4.8f, 6.5f, AT[6] + 8f, 2.2f, 9f); sight(w, SkyDecor.FALL, 4.8f, 6.8f, AT[11] + 12f, 2.4f, 9f);
        // isole grandi attorno
        float[][] far = {{-16f, 0f, 20f, 5.5f}, {-15f, 1f, AT[1] + 16, 5f}, {17f, 0f, AT[2] + 6, 5.5f}, {-17f, 3f, AT[3] + 14, 6f}, {16f, 4f, AT[3] + 26, 5f}, {16f, 0f, AT[5] + 8, 5f}, {-16f, 1f, AT[5] + 22, 5.5f}, {18f, 0f, AT[6] + 14, 6f}, {-17f, 6f, AT[7] + 12, 6f}, {17f, 7f, AT[8] + 8, 5.5f}, {-18f, 5f, AT[9] + 2, 6f}, {17f, 2f, AT[9] + 18, 6f}, {-16f, 0f, AT[10] + 14, 5f}, {17f, -1f, AT[10] + 26, 5.5f}, {-18f, 2f, AT[11] + 18, 6f}, {16f, 0f, AT[12] + 12, 5f}, {-17f, 3f, AT[13] + 6, 6f}, {18f, 2f, AT[14] + 2, 6f}};
        for (int i = 0; i < far.length; i++) sight(w, SkyDecor.ISLE, far[i][0], far[i][1], far[i][2], far[i][3], i * 0.9f);
    }

    /** Stella che cade sempre su (x, z), qualunque sia la quota. */
    static void fall(World3D w, float x, float z) { float sd = x > 0 ? 1f : -1f, h = Math.max(0f, w.topAt(x, z)); star(w, x + sd * 5f, h + 8.4f, z, -sd * 2.5f, -4.2f); }

    /** Isolotti fuori dal sentiero: {x, y, z, grandezza}. */
    private static final float[][] STEPS = {
        {4.4f, 1.2f, AT[3] + 1.5f, 1.6f}, {-4.4f, 2.4f, AT[3] + 7.0f, 1.6f}, {-4.6f, 3.4f, AT[3] + 11.2f, 1.5f}, {4.6f, 5.2f, AT[3] + 16.4f, 1.6f}, {4.6f, 6.0f, AT[3] + 20.6f, 1.55f},     // attorno all'organo
        {-4.6f, 0.4f, AT[5] + 2.5f, 1.6f}, {4.6f, 0.4f, AT[5] + 15.5f, 1.6f}, {-4.6f, 0.4f, AT[5] + 28.5f, 1.6f},                                                                         // di fianco ai tappeti
        {-4.4f, 10.6f, AT[9] + 5f, 1.6f}, {4.6f, 7.6f, AT[9] + 9.4f, 1.6f}, {4.8f, 5.6f, AT[9] + 13.6f, 1.6f}, {-4.4f, 3.6f, AT[9] + 17.4f, 1.6f},                                          // giù per le colonne
        {4.5f, 0.4f, AT[10] + 4f, 1.6f}, {-4.4f, 0.4f, AT[10] + 9f, 1.6f}, {4.5f, 0.5f, AT[10] + 13.5f, 1.6f}, {-4.5f, 0.4f, AT[10] + 18f, 1.6f}, {4.5f, 0.4f, AT[10] + 22.5f, 1.6f},            // attorno al cuore e alla stella
        {4.4f, 0.3f, AT[12] + 1f, 1.6f}, {5.5f, 0.8f, AT[12] + 5f, 1.55f}, {4.7f, 0.5f, AT[12] + 9.2f, 1.6f}, {5.5f, 0.9f, AT[12] + 13.4f, 1.55f}, {4.4f, 0.4f, AT[12] + 17.4f, 1.6f},          // accanto all'arcobaleno
    };

    /** Il segreto: una nuvola dietro l'isola grande che la prima giostra sfiora. Ci si arriva saltando giù dalla giostra al momento giusto. */
    static final float[] SECRET = {19.6f, -2.6f, AT[1] + 9.2f, 1.8f};

    static void finish(World3D w) {
        int z = AT[1];
        for (int k = 0; k < 2; k++) for (int i = 0; i < 8; i++) { float a = i * 0.7854f + 0.39f; gem(w, 5.3f * (float) Math.cos(a), 1.5f, z + 7f + 14f * k + 5.3f * (float) Math.sin(a)); }      // sulla strada delle giostre
        for (int k = 0; k < 2; k++) gem(w, 0f, 2.7f, z + 7f + 14f * k);
        z = AT[13]; for (int i = 0; i < 7; i++) gem(w, 1.5f * (float) Math.sin(i * 1.5f), 0.9f + 1.5f * i, z + 4f + 1.9f * (float) Math.cos(i * 1.5f));                                         // nel pozzo: una spirale che sale
        gemsOnIsles(w, STEPS);
        secret(w, SECRET);
    }
}
