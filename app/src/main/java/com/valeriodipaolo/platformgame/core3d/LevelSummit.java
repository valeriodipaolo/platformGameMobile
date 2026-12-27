package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;
import static com.valeriodipaolo.platformgame.core3d.SkyKit.*;

/**
 * Livello 39 del menu (34), "La vetta": la salita più alta del paradiso. Dal giardino al chiostro, di arcobaleno in arcobaleno, su per la
 * scala di nuvole che gira attorno a due colonne; poi giù di loggia in loggia, e di nuovo su: ascensori, correnti di petali, gondole, fino al
 * portone in cima, quattordici metri sopra le nuvole. I simboli della mappa li spiega SkyKit.
 */
public final class LevelSummit {
    private LevelSummit() {}

    private static final String[] PARTS = {
        /* 0 il giardino */ "4:..... ..g.. ..... 11... 1A1.. 221.. 22B.. 2.... ..... g...g ..... ..122 ..1B2 ...22 ....2 ..... .g.g. 3:.....",
        /* 1 il chiostro: corridoi tra i muri, o di muro in muro */ "..1.. 33.33 3C.33 33..3 3...3 3g..3 3..33 33.C3 33..3 3...3 3..g3 ..... 1...1 33.33 33.3C 3..33 3g..3 3...3 33..3 3C3.3 33..3 3...3 3.g.3 33.33 ..... ..g.. .....",
        /* 2 tre arcobaleni */ "2:_===_ _=h=_ 3:_===_ _h==_ 2:_===_ ..... ..g.. ..... 2:_===_ _==h_ 3:_===_ _=h=_ 2:_===_ ..... ..g.. ..... 2:_===_ _h==_ 3:_===_ _==h_ 2:_===_ ..... .g.g. .....",
        /* 3 le terrazze pensili */ "3:11111 11A11 22111 2B211 3:22222 2B2B2 22222 22233 22C33 3:33333 3C3C3 33333 44333 4D433 3:44444 4D4D4 44444 44455 44E55 5:55555 55E55 2:55555",
        /* 4 la scala di nuvole attorno alle due colonne */ "8:_____ __n__ 14:_____ __n__ 7:_____",
        /* 5 la balconata */ "3:mmmmm mMmMm 3:mmmmm nnmnn nNmnn 3:mmmmm mmMmm 4:mmmmm nmmmn nMmMn 3:mmmmm mMmMm 4:mmmmm mmMmm 3:mmmmm",
        /* 6 le logge: si scende di due metri per volta, da una parte e dall'altra; ogni gradino si può anche risalire */ "_____ __kkk __kKk __kKk __kkk _____ 999__ 9I9__ 9I9__ 999__ _____ 77777 7G7G7 77777 77777 7G7G7 77777 77777 _____ __555 __5E5 __5E5 __555 _____ 333__ 3C3__ 3C3__ 333__ _____ 11111 1A1A1 11111 3:..... ..g.. 2:.....",
        /* 7 l'arcipelago */ "2:_..._ _.g._ _..._ 2:_____ __... __.g. __... 2:_____ ...__ .g.__ _rr__ _rr__ __rr_ __Rr_ ___rr ___.. ___.g ___.. 2:_____ _.1._ _1A1_ _111_ _.1._ 2:_____ ...__ .g.__ ...__ ..... ..g.. 2:.....",
        /* 8 gli ascensori, e la cresta dei soli */ "6:_____ 2:99999 9I9I9 99999 _999_ _99__ _9I__ _99__ _999_ __99_ __9I_ __99_ _999_ _9I9_ _999_ 99___ 9I___ 99___ _999_ 99999 99I99 2:99999",
        /* 9 giù per la cascata */ "2:77777 7G7G7 77777 2:55555 5E5E5 55555 2:33333 3C3C3 33333 2:11111 1A1A1 11111 ..... ..g.. 2:.....",
        /* 10 le correnti di petali */ "28:_____ 2:99999 9I9I9 99999",
        /* 11 le gondole */ "88888 77777 77G77 2:77777 18:_____",
        /* 12 la vetta */ "2:nnnnn nNnNn 3:nnnnn mmmmm lllll lLlLl 3:lllll mmlmm nNlNn mmlmm 3:lllll lLlLl lllll mmmmm nnnnn nnNnn 4:nnnnn mnnnm Mnnnm mmnmm mMnmM mmnmm mnnnm mnnnM 3:nnnnn nNnNn 4:nnnnn nnNnn 2:nnnnn NnnnN 2:nnnnn nnNnn 2:nnnnn NnnnN 2:nnnnn nnNnn 14:nnnnn",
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
        // --- giardino: il primo angioletto; chiostro: una campana nella corte in mezzo
        angel(w, 11f, 21f); z = AT[1]; bell(w, z + 11.5f, 0f);
        // --- arcobaleni
        z = AT[2]; w.bridgeHoles.add(z + 4); w.bridgeHoles.add(z + 16); w.bridgeHoles.add(z + 28); eagle(w, 9f, z + 11f, 8f); angel(w, z + 34f, z + 38f);
        // --- terrazze: una campana ogni due ripiani
        z = AT[3]; bell(w, z + 7.5f, 0f); LevelFair.fall(w, 0.5f, z + 14.5f); bell(w, z + 21.5f, 0.4f); angel(w, z + 26f, z + 33f);
        // --- balconata: tre campane fuori tempo, e in fondo due angioletti che si danno il cambio
        z = AT[5]; bell(w, z + 5.5f, 0f); bell(w, z + 14.5f, 0.35f); bell(w, z + 21.5f, 0.7f); angel(w, z + 24f, z + 29f); eagle(w, 10f, z + 11f, 20f);
        // --- le logge: una campana su quella grande in mezzo, una stella sulla penultima
        z = AT[6]; bell(w, z + 14.5f, 0.15f); LevelFair.fall(w, -0.5f, z + 27.2f); eagle(w, 9f, z + 13f, 9f);
        // --- arcipelago
        z = AT[7]; bell(w, z + 24.0f, 0.2f); angel(w, z + 30f, z + 35f); eagle(w, 9f, z + 11f, 8f);
        // --- cresta dei soli: girano attorno alla lama di marmo
        z = AT[8]; sight(w, SkyDecor.LIFT, -1.6f, -1.0f, z + 1.4f, 1.6f, 9.6f); sight(w, SkyDecor.LIFT, 1.9f, -1.0f, z + 2.3f, 1.6f, 9.6f);
        ring(w, -0.5f, 9.9f, z + 12.5f, 2.6f, 1.6f); ring(w, 0.7f, 9.9f, z + 17.0f, 2.6f, -1.7f); ring(w, -1f, 9.9f, z + 23.0f, 2.6f, 1.8f);
        // --- cascata
        z = AT[9]; LevelFair.fall(w, 1f, z + 2.5f); LevelFair.fall(w, -1f, z + 7.5f); LevelFair.fall(w, 1f, z + 12.5f); LevelFair.fall(w, -1f, z + 17.5f);
        // --- correnti: da una colonna di petali all'altra
        z = AT[10]; w.drafts.add(new float[] {0f, z + 5f, 2.4f, 5.0f, 2.6f}); w.drafts.add(new float[] {2.6f, z + 13f, 2.4f, 6.5f, 2.6f}); w.drafts.add(new float[] {-2.4f, z + 21f, 2.4f, 8.0f, 2.6f}); w.drafts.add(new float[] {0f, z + 26.6f, 2.4f, 10.4f, 1.6f});
        // --- gondole: quattro nuvole che attraversano la strada, una più su dell'altra
        z = AT[11] + 5; ferry(w, 4.2f, 8.1f, z + 2.6f, -4.2f, 8.1f, z + 2.6f, 1.75f, 0f, 8f); ferry(w, -4.4f, 9.9f, z + 6.9f, 4.4f, 9.9f, z + 6.9f, 1.75f, 0.1f, 8.6f);
        ferry(w, 4.4f, 11.7f, z + 11.2f, -4.4f, 11.7f, z + 11.2f, 1.75f, 0.2f, 8.2f); ferry(w, -3.6f, 13.3f, z + 15.3f, 3.6f, 13.3f, z + 15.3f, 1.75f, 0.1f, 7.6f);
        // --- vetta
        z = AT[12]; angel(w, z + 9f, z + 19f); bell(w, z + 17.5f, 0f); twister(w, z + 24f, z + 27.5f); bell(w, z + 38.0f, 0.5f); angel(w, z + 40f, z + 52f); LevelFair.fall(w, 1.5f, z + 44.5f); LevelFair.fall(w, -1.5f, z + 50.5f);

        w.turns = new float[][] {{10, 0}, {AT[1], -2}, {AT[2], 1}, {AT[2] + 16, 7}, {AT[3], 5}, {AT[4], -2}, {AT[4] + 31, -5}, {AT[6], 0}, {AT[7] + 10, 6}, {AT[8], 5}, {AT[8] + 20, -2}, {AT[10], -7}, {AT[10] + 28, -5}, {AT[11] + 20, 2}, {AT[12] + 20, 6}, {AT[12] + 50, 3}};
        w.relief = new float[][] {{8, 0}, {AT[1], 0.5f}, {AT[2], 0.5f}, {AT[3], 0}, {AT[4], 2}, {AT[6], 1}, {AT[7] + 20, 0}, {AT[8] + 10, 0.5f}, {AT[9] + 10, 1}, {AT[10] + 10, 1}, {AT[12], 2.5f}, {AT[12] + 40, 4}, {AT[12] + 60, 4.5f}};
        w.cliffs.add(new float[] {AT[3] + 2, AT[3] + 32, 1, 12f}); w.cliffs.add(new float[] {AT[9] + 1, AT[9] + 18, -1, 12f});
        for (int sd = -1; sd <= 1; sd += 2) w.cliffs.add(new float[] {AT[12] + 36, MAP.length + 8, sd, 13f});      // il sagrato in cima è un altopiano di cumuli

        isles(w, STEPS); isles(w, STAIR);
        isles(w, BACK);
        sight(w, SkyDecor.ISLE, SECRET[0], SECRET[1], SECRET[2], SECRET[3], 0.6f);
        for (float[] q : new float[][] {{4.8f, 3f}, {-4.8f, 16f}, {-4.9f, AT[1] - 2}, {4.9f, AT[1] - 2}, {4.9f, AT[1] + 26}, {-4.8f, AT[2] + 10.5f}, {4.8f, AT[2] + 22.5f}, {-4.9f, AT[2] + 34}, {-4.9f, AT[6] + 34}, {4.9f, AT[6] + 34}, {4.8f, AT[7] + 33}, {4.9f, AT[9] + 19}, {-4.9f, AT[9] + 19}}) sight(w, SkyDecor.FOUNT, q[0], 0, q[1], 1.15f, 0);
        for (float[] q : new float[][] {{-4.4f, 4f, 4.6f}, {4.5f, 10f, 4.2f}, {-4.5f, 22f, 4.4f}, {4.5f, AT[1] + 12, 4.8f}, {-4.5f, AT[1] + 11, 4.4f}, {4.6f, AT[2] - 1, 4.2f}, {-4.6f, AT[6] + 36.5f, 4.6f}, {4.6f, AT[7] - 1, 4.4f}, {-4.4f, AT[7] + 33, 4.4f}, {4.5f, AT[9] + 16, 4.6f}})
            sight(w, SkyDecor.TREE, q[0], 0, q[1], q[2], q[0] < 0 ? -0.35f : 0.35f);
        sight(w, SkyDecor.FLAGS, 3.4f, 0, 6f, 14f, 0); sight(w, SkyDecor.FLAGS, -3.5f, 0, AT[2] - 1, 12f, 0); sight(w, SkyDecor.FLAGS, 3.5f, 0, AT[2] + 23, 12f, 0); sight(w, SkyDecor.FLAGS, -3.4f, 0, AT[3] + 2, 30f, 0);
        sight(w, SkyDecor.FALL, 4.8f, 9f, AT[3] + 10f, 2.2f, 12f); sight(w, SkyDecor.FALL, 4.8f, 10f, AT[3] + 24f, 2.6f, 12f); sight(w, SkyDecor.FALL, -4.6f, 11f, AT[6] + 14f, 2.2f, 12f); sight(w, SkyDecor.FALL, -4.8f, 9f, AT[9] + 5f, 2.4f, 12f); sight(w, SkyDecor.FALL, -4.8f, 8f, AT[9] + 13f, 2.0f, 10f);
        float[][] far = {{16f, -1f, 18f, 5.5f}, {-16f, 0f, 34f, 5.5f}, {17f, 1f, AT[1] + 20, 5f}, {-16f, -1f, AT[2] + 14, 5f}, {17f, 0f, AT[2] + 30, 6f}, {-17f, 3f, AT[3] + 14, 6f}, {17f, 6f, AT[4] + 24, 5.5f}, {-18f, 7f, AT[4] + 8, 5f}, {18f, 7f, AT[5] + 14, 6f}, {17f, 3f, AT[6] + 14, 5.5f}, {-16f, 2f, AT[6] + 22, 5f}, {-16f, 0f, AT[7] + 14, 5.5f}, {17f, -1f, AT[7] + 26, 5.5f}, {-17f, 5f, AT[8] + 10, 6f}, {17f, 5f, AT[8] + 26, 5f}, {17f, 2f, AT[9] + 14, 6f}, {-17f, 1f, AT[10] + 8, 5.5f}, {17f, 3f, AT[10] + 22, 6f}, {-18f, 7f, AT[11] + 14, 6f}, {18f, 9f, AT[12] + 6, 6f}, {-18f, 9f, AT[12] + 26, 6f}, {19f, 9f, AT[12] + 46, 6f}};
        for (int i = 0; i < far.length; i++) sight(w, SkyDecor.ISLE, far[i][0], far[i][1], far[i][2], far[i][3], i * 0.9f);
    }

    /** La scala: mezzo giro a destra attorno alla prima colonna, mezzo giro a sinistra attorno alla seconda; ogni nuvola quasi un metro più su. */
    public static final float[][] STAIR = new float[10][];
    static {
        for (int i = 0; i < 10; i++) {
            int k = i / 5; float a = (18f + 36f * (i % 5)) * 0.0174533f, zc = AT[4] + 8.5f + 15.2f * k, s = 1.62f, top = 5.75f + 0.82f * i;
            STAIR[i] = new float[] {(k == 0 ? 7f : -7f) * (float) Math.sin(a), top - TOP * s, zc - 7f * (float) Math.cos(a), s};
        }
    }

    /** Isolotti fuori dal sentiero: {x, y, z, grandezza}. */
    private static final float[][] STEPS = {
        {4.4f, 0.4f, AT[2] + 1f, 1.6f}, {5.5f, 0.9f, AT[2] + 5f, 1.55f}, {4.5f, 0.4f, AT[2] + 8.6f, 1.6f},                                     // accanto agli arcobaleni, da parti alterne
        {-4.4f, 0.4f, AT[2] + 13f, 1.6f}, {-5.5f, 0.9f, AT[2] + 17f, 1.55f}, {-4.5f, 0.4f, AT[2] + 20.6f, 1.6f},
        {4.4f, 0.4f, AT[2] + 25f, 1.6f}, {5.5f, 0.9f, AT[2] + 29f, 1.55f}, {4.5f, 0.4f, AT[2] + 32.6f, 1.6f},
        {-3.4f, 10.5f, AT[6] + 3.0f, 1.55f}, {3.5f, 8.3f, AT[6] + 8.2f, 1.55f}, {-3.4f, 4.6f, AT[6] + 21.2f, 1.55f}, {3.5f, 2.6f, AT[6] + 26.2f, 1.55f},     // di fronte a ogni loggia, dove manca il pavimento
        {4.6f, 12.4f, AT[5] + 9f, 1.6f}, {4.8f, 12.9f, AT[5] + 13f, 1.6f},                                                                     // fuori dalla balconata
        {-4.4f, 0.4f, AT[7] + 5f, 1.6f}, {4.5f, 0.4f, AT[7] + 11f, 1.6f}, {-4.4f, 0.4f, AT[7] + 17.5f, 1.6f}, {4.6f, 0.4f, AT[7] + 24f, 1.6f},   // l'arcipelago largo
        {-4.6f, 8.2f, AT[8] + 15.5f, 1.6f}, {4.6f, 8.4f, AT[8] + 21f, 1.6f},                                                                    // attorno alla cresta
    };

    /**
     * Il segreto: sotto la balconata. Chi scende guarda avanti; dalla nuvola di fronte alla seconda loggia, tornando sui propri passi, una fila di
     * nuvole costeggia il muro di marmo e finisce col gettone, otto metri sotto il parapetto. Si torna indietro per la stessa strada.
     */
    static final float[] SECRET = {5.0f, 5.6f, AT[6] - 7.6f, 1.75f};
    public static final float[][] BACK = {{5.0f, 7.3f, AT[6] + 3.0f, 1.5f}, {4.9f, 6.4f, AT[6] - 2.3f, 1.5f}};

    static void finish(World3D w) {
        gemsOnIsles(w, STEPS); gemsOnIsles(w, STAIR);
        int z = AT[11] + 5;
        gem(w, 0f, 9.0f, z + 2.6f); gem(w, 0f, 10.8f, z + 6.9f); gem(w, 0f, 12.6f, z + 11.2f); gem(w, 0f, 14.2f, z + 15.3f);
        for (float x : new float[] {-1.6f, 1.9f}) for (int i = 0; i < 3; i++) gem(w, x, 2.4f + 2.6f * i, AT[8] + (x < 0 ? 1.4f : 2.3f));      // sulla corsa degli ascensori
        secret(w, SECRET);
    }
}
