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
        /* 5 un salto qualunque... coi ferri che scendono sotto il bordo, fino a una sella che unisce i due picchi */ "3:44444 4:kkkkk 2:_____ 3:88888 8H8H8 2:88888 2:_____ 2:55555 5E5E5 2:55555 3:22222 2B2B2 3:22222",
        /* 6 il canalone dei massi: dalle bocche in fondo rotolano giù per i gradini fino oltre il ciglio della prima parete */ "3:jjjjj jJjJj 6:jjjjj jJjJj 5:kkkkk kKkKk 3:kkkkk 4:lllll lLlLl 4:lllll 3:ppppp pPpPp 4:ppppp 2:_____ 2:lllll lLlLl 3:lllll",
        /* 7 la cresta spezzata, in discesa */ "2:_____ jjj__ jJj__ jjj__ 2:_____ __888 __8H8 __888 2:_____ 555__ 5E5__ 555__ 2:_____ 11111 1A1A1 3:11111",
        /* 8 il ghiaccio */ "4:99999 9I9I9 5:99999 9I9I9 3:99999",
        /* 9 la balconata: un terrazzino a metà parete, poi di traverso sul vuoto */ "2:99999 3:ll___ Ll___ 3:ll___ 3:ppppp pPpPp 3:ppppp 2:_____ 2:lllll lLlLl 2:lllll 2:_____ 2:99999 9I9I9 2:99999",
        /* 10 il canalone */ "2:_____ 66666 6F6F6 66666 2:_____ 33333 3C3C3 33333 2:_____ 4:..... .g.g. 4:..... .g.g. 5:.....",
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
    private static void hole(World3D w, float x, float y, float z) { w.holes.add(new float[] {x, y, z}); }
    /** Un cavo, con gemme ogni passo metri all'altezza del robot appeso (0 = nessuna). */
    private static void cable(World3D w, float x0, float y0, float z0, float x1, float y1, float z1, float step) {
        float[] c = {x0, y0, z0, x1, y1, z1}; w.cables.add(c); if (step > 0) for (float z = z0 + 3f; z < z1 - 1.5f; z += step) gem(w, Alps.cableX(c, z), Alps.cableY(c, z) - 0.85f, z);
    }
    private static void ball(World3D w, float x, float z, float r, float... goal) { w.balls.add(goal.length > 0 ? new float[] {x, z, r, goal[0], goal[1]} : new float[] {x, z, r}); }
    private static void fill(World3D w, int x0, int x1, int z0, int z1, float y) { w.fills.add(new float[] {x0, x1, z0, z1, y}); }

    static void build(World3D w, int id) { secret = null; BALCONIES.clear(); PEAKS.clear(); if (id == 80) ferrata(w); else if (id == 82) cavi(w); else palla(w); }

    private static void ferrata(World3D w) {
        map(w, FERRATA); int z; final int n = w.length;
        z = AT[1]; iron(w, z, -1.6f, 1.6f, 0.4f, 4f); on(w, z, -1.4f, 1.6f, -0.5f, 2.4f, 0.5f, 3.2f, 1.4f, 4.0f); foe(w, Enemy3.BEETLE, 0, z + 9.5f, -2f, 2f, 4f);
        z = AT[2]; iron(w, z, -2.0f, -0.9f, 4.4f, 7.4f); iron(w, z, 1.0f, 2.0f, 6.6f, 10f); on(w, z, -1.5f, 5.6f, -1.5f, 7.0f, 0f, 7.6f, 1.5f, 8.2f, 1.5f, 9.6f); foe(w, Enemy3.HOG, 0, z + 7.5f, -2f, 2f, 10f);
        z = AT[4] + 2; iron(w, z, -0.8f, 0.8f, 2.8f, 6.2f); iron(w, z, -2.1f, -1.5f, 7.4f, 8.6f); iron(w, z, 0.3f, 2.1f, 9.0f, 11f); on(w, z, 0f, 4.8f, 0f, 6.2f, -1.1f, 7.6f, -1.8f, 8.8f, -0.4f, 9.6f, 1.2f, 10.4f); foe(w, Enemy3.CROW, 0, z + 7.5f, -2f, 2f, 12.6f);
        // il gettone: la scala sull'altra parete non serve per saltare di là... quindi porta giù. In fondo i due picchi sono uniti da una sella; il gettone è ai piedi della parete da cui si arriva, e da sopra non si vede
        z = AT[5] + 3; iron(w, z, -1.9f, -0.5f, 4.4f, 11f); w.coin = new float[] {1.8f, 4.7f, AT[5] + 0.55f}; w.slots.add(new float[] {AT[5], AT[5] + 3, 4f, 11f});
        foe(w, Enemy3.HOG, 0, AT[5] + 12.5f, -2f, 2f, 8f); foe(w, Enemy3.BEETLE, 0, AT[5] + 25.5f, -2f, 2f, 2f);
        z = AT[6]; iron(w, z, -2.0f, 2.0f, 2.4f, 10f); hole(w, -1.5f, 12f, z + 29); hole(w, 1.5f, 12f, z + 29);
        Alps.roll(w, 3.9f, 0f, z + 29, z, 5.2f, z + 30f, -1.5f, z, -1.5f); Alps.roll(w, 3.9f, 1.3f, z + 29, z, 5.2f, z + 30f, 1.5f, z, 1.5f); Alps.roll(w, 3.9f, 2.6f, z + 29, z, 5.2f, z + 30f, -1.5f, z + 20f, -1.5f, z + 13f, 0f, z, 0f); on(w, z, -1.5f, 3.6f, 0f, 4.8f, 1.5f, 6.0f, 0f, 7.2f, -1.5f, 8.4f, 0f, 9.6f); 
        z = AT[6] + 29; iron(w, z, -0.45f, 0.45f, 12.4f, 15f); on(w, z, 0f, 13.4f, 0f, 14.6f); foe(w, Enemy3.HOG, 0, z + 5.5f, -2f, 2f, 15f); foe(w, Enemy3.BEETLE, 0, z + 13.5f, -2f, 2f, 12f);
        eagle(w, 9f, AT[7] + 9f, 12f);
        z = AT[8]; ice(w, z, -2.0f, -0.7f, 1.4f, 4.6f); iron(w, z, 0.9f, 1.8f, 4.2f, 5.2f); ice(w, z, -1.9f, -0.3f, 5.6f, 9f); on(w, z, -1.4f, 2.6f, -1.4f, 4.0f, 0.1f, 5.0f, 1.4f, 5.6f, 0.2f, 6.6f, -1.1f, 7.2f, -1.1f, 8.4f); foe(w, Enemy3.HOG, 0, z + 8.5f, -2f, 2f, 9f);
        z = AT[9] + 2; iron(w, z, -2.0f, -0.8f, 9.4f, 12f); on(w, z, -1.4f, 10.6f, -1.4f, 11.8f); z += 7; iron(w, z, -2.0f, -1.2f, 12.4f, 14f); ice(w, z, -0.7f, 0.5f, 12.9f, 14.1f); iron(w, z, 1.0f, 2.0f, 13.0f, 15f); on(w, z, -1.6f, 13.6f, -0.1f, 13.6f, 1.4f, 14.0f, 1.4f, 15.0f); foe(w, Enemy3.HOG, 0, z + 4.5f, -2f, 2f, 15f); foe(w, Enemy3.CROW, 0, z + 11.5f, -2f, 2f, 14.4f);
        z = AT[11]; foe(w, Enemy3.ACORN, 0, AT[10] + 7.5f, -2f, 2f, 3f); hole(w, 0f, 0f, z); hole(w, 1.5f, 0f, z); Alps.roll(w, 3.4f, 0f, z, -1f, 5.2f, z + 1f, 0f, z - 5f, 0f, z - 9f, -1.4f, z - 16f, -1.4f); Alps.roll(w, 3.4f, 1.7f, z, -1f, 5.2f, z + 1f, 1.5f, z - 8f, 1.5f, z - 13f, 0.4f, z - 16f, 0.4f);
        z = AT[11]; iron(w, z, -2.0f, -1.0f, 0.4f, 4.4f); iron(w, z, 0.7f, 2.0f, 3.8f, 7.6f); ice(w, z, -2.0f, -0.4f, 6.8f, 10.8f); iron(w, z, 0.8f, 2.0f, 9.8f, 11.6f); iron(w, z, -0.9f, 0.6f, 12.6f, 14f); 
        on(w, z, -1.5f, 1.8f, -1.5f, 3.4f, 0f, 4.6f, 1.4f, 5.4f, 1.4f, 7.0f, 0.1f, 7.8f, -1.2f, 8.8f, -1.2f, 10.4f, 0.2f, 10.8f, 1.4f, 11.6f, 0.4f, 12.8f, -0.2f, 13.8f);
        w.turns = new float[][] {{8, 0}, {AT[1], -2}, {AT[2], -5}, {AT[3], 2}, {AT[4], 6}, {AT[5], 3}, {AT[6], -3}, {AT[7], -8}, {AT[8], -3}, {AT[9], -6}, {AT[10], 4}, {AT[11], 2}, {n, 0}};
        w.relief = new float[][] {{0, 8f}, {AT[3], 10f}, {AT[5], 13f}, {AT[7], 16f}, {AT[10], 19f}, {n + 60, 22f}};
        cliff(w, -20, AT[1] + 5, -1, 13f, 2.2f); cliff(w, AT[2] - 5, AT[2] + 9, 1, 17f, 2.6f); cliff(w, AT[4] - 2, AT[4] + 10, -1, 18f, 2.8f); cliff(w, AT[6] - 6, AT[6] + 32, 1, 21f, 2.4f); cliff(w, AT[8] - 5, AT[8] + 9, -1, 17f, 2.4f); cliff(w, AT[11] - 9, AT[11] + 7, 1, 23f, 2.6f);
        side(w, 7.6f, 0f, AT[1] - 6f, 2.6f, 0); side(w, -7.4f, 4f, AT[1] + 7f, 2.5f, 1); side(w, -7.4f, 10f, AT[2] + 7f, 2.5f, 3); side(w, -11.6f, 10.6f, AT[2] + 9f, 1.8f, 2); side(w, 7.4f, 11f, AT[4] + 9f, 2.5f, 0); side(w, 7.2f, 8f, AT[5] + 12.5f, 2.3f, 1);
        side(w, -7.4f, 2f, AT[5] + 25f, 2.5f, 3); side(w, -7.4f, 10f, AT[6] + 9f, 2.6f, 2); side(w, -11.4f, 9.4f, AT[6] + 12f, 1.8f, 0); side(w, 7.4f, 9f, AT[8] + 9f, 2.5f, 1); side(w, -7.4f, 0f, AT[10] + 20f, 2.6f, 0); side(w, 7.4f, 12f, AT[9] + 19.5f, 2.5f, 2); side(w, -7.4f, 12f, AT[6] + 40f, 2.4f, 1); side(w, -6.8f, 13.8f, AT[11] + 8f, 2.6f, 3);
        needles(w, new float[][] {{15f, 1f, AT[5] + 20f, 4.2f}, {-15f, 0f, AT[7] + 10f, 4.6f}});
        Crates3D.start(w); z = AT[2]; Crates3D.low(w, 1, 3, z + 10); z = AT[6]; Crates3D.pyramid(w, z + 34); Crates3D.low(w, 1, 3, z + 41); z = AT[9]; Crates3D.low(w, 1, 3, z + 14); Crates3D.low(w, 1, 3, z + 28); z = AT[4]; Crates3D.low(w, 1, 3, z + 11); z = AT[8]; Crates3D.low(w, 0, 4, z + 11);
    }

    private static void needles(World3D w, float[][] at) { for (float[] q : at) sight(w, SkyDecor.ISLE, q[0], q[1], q[2], q[3], q[2]); }

    /**
     * Le gemme sugli ultimi n cavi, una strada sola: su ognuno si fermano dove comincia il successivo (è il momento di saltare) e riprendono dove quel salto fa arrivare. Mai due file affiancate: una escluderebbe l'altra.
     */
    private static void route(World3D w, int n, float step) {
        int from = w.cables.size() - n; for (int i = from; i < from + n; i++) { float[] c = w.cables.get(i); float a = c[2] + (i == from ? 3f : 7.5f), b = i == from + n - 1 ? c[5] - 1.5f : w.cables.get(i + 1)[2] + 0.8f; for (float z = a; z <= b; z += step) gem(w, Alps.cableX(c, z), Alps.cableY(c, z) - 0.85f, z); }
    }
    /** Uno spuntone sotto l'ultimo cavo, con due casse in cima: ci si passa in mezzo a piedi uniti. */
    private static void peak(World3D w, float z) {
        float[] c = w.cables.get(w.cables.size() - 1); float x = Alps.cableX(c, z), y = Alps.cableY(c, z) - Alps.ARMS - 0.25f; w.sights.add(new float[] {SkyDecor.ISLE, x, y - 0.6f, z, 1.15f, z}); PEAKS.add(new float[] {x, y, z});
    }
    private static final java.util.List<float[]> PEAKS = new java.util.ArrayList<float[]>();

    private static void cavi(World3D w) {
        map(w, CAVI); w.firm = false; int z; final int n = w.length;
        z = AT[1]; cable(w, 0f, 2.7f, z - 1f, 0f, 2.3f, z + 23f, 0f); route(w, 1, 2.6f); foe(w, Enemy3.HOG, 0, z + 28.5f, -2f, 2f, 0);
        z = AT[2]; cable(w, -1.1f, 2.8f, z - 1f, -1.1f, 2.6f, z + 19f, 0f); cable(w, 1.1f, 3.0f, z + 10f, 1.1f, 2.7f, z + 33f, 0f); cable(w, -1.1f, 3.0f, z + 23f, -0.3f, 2.4f, z + 45f, 0f); route(w, 3, 2.2f); foe(w, Enemy3.BEETLE, 0, z + 49.5f, -2f, 2f, 0);
        z = AT[3]; iron(w, z, -2.0f, -0.6f, 0.4f, 3.4f); iron(w, z, 0.8f, 2.0f, 2.8f, 6f); on(w, z, -1.3f, 1.8f, -1.3f, 3.2f, 0.1f, 3.8f, 1.4f, 4.6f, 1.4f, 5.8f);
        z = AT[4]; cable(w, 0f, 8.8f, z - 1f, 0f, 2.2f, z + 35f, 0f); route(w, 1, 2.8f); peak(w, z + 11f); peak(w, z + 27f); add(w, Enemy3.CROW, 0, z + 18.5f, false, -2.4f, 2.4f, 3.9f); foe(w, Enemy3.HOG, 0, z + 43.5f, -2f, 2f, 0);
        z = AT[5]; cable(w, 0f, 2.8f, z - 1f, 0f, 2.7f, z + 16f, 0f); cable(w, -1.9f, 3.0f, z + 7f, -1.9f, 2.6f, z + 29f, 0f); cable(w, 0f, 3.0f, z + 19f, 0f, 2.7f, z + 39f, 0f); cable(w, 1.9f, 3.2f, z + 30f, 1.9f, 3.4f, z + 50f, 0f); cable(w, 0f, 3.0f, z + 40f, 0f, 2.3f, z + 57f, 0f); route(w, 5, 2.1f); eagle(w, -9f, z + 24f, 8f);
        // il gettone: su questa cengia arriva anche un altro cavo, senza gemme, che scende da un picco rimasto indietro. Scivolando non ci si passa; ma sui cavi si può anche risalire
        w.sights.add(new float[] {SkyDecor.ISLE, 6.2f, 2.4f, z + 45f, 2.1f, 2.2f}); cable(w, 5.7f, 5.0f, z + 46f, 1.6f, 2.4f, z + 61.5f, 0f); secret = new float[] {6.5f, 2.4f, z + 44.2f, 2.1f};
        z = AT[6]; cable(w, 0f, 2.8f, z - 1f, 0f, 3.6f, z + 24.2f, 0f); route(w, 1, 2.6f); peak(w, z + 13f); z += 27; iron(w, z, -1.4f, 1.4f, 1.4f, 5.0f); iron(w, z, -2.1f, -1.0f, 5.9f, 9f); on(w, z, 0f, 3.4f, 0f, 4.6f, -0.9f, 6.0f, -1.6f, 7.2f, -1.6f, 8.6f); foe(w, Enemy3.ACORN, 0, z + 6.5f, -2f, 2f, 9f);
        z = AT[7]; cable(w, 0f, 11.8f, z - 1f, 0f, 9.6f, z + 18f, 0f); cable(w, 1.9f, 10.4f, z + 9f, 1.9f, 7.6f, z + 31f, 0f); cable(w, 0f, 8.6f, z + 21f, 0f, 6.2f, z + 42f, 0f); cable(w, -1.9f, 7.2f, z + 32f, -1.9f, 4.8f, z + 53f, 0f); cable(w, 0f, 5.8f, z + 43f, 0f, 2.2f, z + 75f, 0f); route(w, 5, 2.2f); peak(w, z + 57f); peak(w, z + 68f);
        add(w, Enemy3.CROW, 0, z + 62.5f, false, -2.4f, 2.4f, 2.2f);
        w.turns = new float[][] {{8, 0}, {AT[1], 0}, {AT[2], 3}, {AT[3], 6}, {AT[4], 2}, {AT[5], -4}, {AT[6], -7}, {AT[7], -2}, {n, 3}};
        w.relief = new float[][] {{0, 18f}, {AT[2], 19f}, {AT[4], 20f}, {AT[6], 22f}, {n + 60, 24f}};
        cliff(w, -20, AT[1] - 3, 1, 12f, 2.6f); cliff(w, AT[1] + 22, AT[2] - 2, -1, 11f, 2.4f); cliff(w, AT[3] - 8, AT[4] - 2, 1, 16f, 2.6f); cliff(w, AT[4] + 36, AT[5] - 9, -1, 12f, 2.4f); cliff(w, AT[6] - 8, AT[6] - 1, -1, 12f, 2.6f); cliff(w, AT[6] + 26, AT[7] - 2, 1, 19f, 2.6f); cliff(w, AT[7] + 74, n + 10, -1, 14f, 2.4f);
        side(w, -7.4f, 0f, 7f, 2.5f, 0); side(w, 7.4f, 0f, AT[1] + 27f, 2.5f, 1); side(w, -7.4f, 0f, AT[2] + 49f, 2.4f, 3); side(w, -7.4f, 6f, AT[3] + 5f, 2.5f, 2); side(w, 7.4f, 0f, AT[4] + 40f, 2.4f, 0); side(w, 7.4f, 0f, AT[5] + 62f, 2.5f, 1); side(w, -6.8f, 8.8f, AT[6] + 33f, 2.6f, 3); side(w, 7.4f, 2f, AT[7] + 88f, 2.5f, 0);
        needles(w, new float[][] {{12f, -3f, AT[1] + 11f, 4.6f}, {-12f, -4f, AT[1] + 17f, 4.2f}, {-13f, -3f, AT[2] + 14f, 4.6f}, {13f, -4f, AT[2] + 30f, 5f}, {12f, 0f, AT[4] + 16f, 4.4f}, {-13f, -3f, AT[5] + 20f, 5f}, {15f, -4f, AT[5] + 46f, 4.6f}, {-12f, -2f, AT[6] + 12f, 4.6f}, {13f, 1f, AT[7] + 20f, 5f}, {-13f, -1f, AT[7] + 44f, 4.8f}});
        Crates3D.start(w); z = AT[4] + 34; Crates3D.stairs(w, z + 5); Crates3D.low(w, 1, 3, z + 13); z = AT[6] + 27; Crates3D.low(w, 0, 4, z + 9); z = AT[2] + 44; Crates3D.low(w, 1, 3, z + 3);
    }

    private static void palla(World3D w) {
        map(w, PALLA); int z; final int n = w.length; w.snow = new float[][] {{0, 0.7f}, {AT[1], 0.9f}, {AT[2], 1f}, {n + 40, 1f}};
        z = AT[0]; ball(w, 0f, z + 9.5f, 0.55f); fill(w, 0, 4, z + 19, z + 21, 0f);
        z = AT[1]; ball(w, 0.5f, z + 4.5f, 0.55f); snowman(w, 2, z + 22, 0f);
        z = AT[2]; ball(w, -1.5f, z + 2.5f, 0.75f, -1.5f, z + 12.0f);
        z = AT[3] + 2; ice(w, z, -1.8f, 0.2f, 1.8f, 6.4f); iron(w, z, 1.2f, 2.1f, 6.0f, 7.4f); ice(w, z, -1.6f, 0f, 7.6f, 10f); on(w, z, -0.8f, 4.0f, -0.8f, 5.2f, 0.6f, 6.6f, 1.6f, 7.6f, 0.4f, 8.4f, -0.8f, 9.4f);
        z = AT[4]; cable(w, 0.8f, 12.8f, z - 1f, 0.8f, 7.6f, z + 17f, 0f); cable(w, -1.0f, 8.6f, z + 8f, -1.0f, 2.3f, z + 27f, 0f); route(w, 2, 2.1f); eagle(w, 9f, z + 13f, 9f);
        z = AT[5]; ball(w, 0f, z + 2.5f, 0.6f); fill(w, 0, 4, z + 24, z + 26, 0f);
        z = AT[6]; ball(w, 1.5f, z + 1.5f, 0.75f, 1.9f, z + 5.9f); fill(w, 0, 4, z + 20, z + 22, 0f); // una mensola di roccia che non porta da nessuna parte: con la palla accanto ci si sale, e da lassù si vede che dietro la parete ci sono altri due spuntoni; il gettone è sul secondo
        w.sights.add(new float[] {SkyDecor.ISLE, 4.7f, 4.2f, z + 10.6f, 1.5f, 0.7f}); secret = new float[] {7.4f, 2.6f, z + 13.4f, 1.6f}; w.sights.add(new float[] {SkyDecor.ISLE, secret[0], secret[1], secret[2], secret[3], 2.1f});
        z = AT[7]; ball(w, 0f, z + 3.5f, 0.6f); foe(w, Enemy3.HOG, 0, z + 9.5f, -2f, 2f, 0); snowman(w, 1, z + 14, 0f); snowman(w, 3, z + 17, 0f); foe(w, Enemy3.ACORN, 0, z + 20.5f, -2f, 2f, 0);
        z = AT[8] + 2; iron(w, z, -0.8f, 0.8f, 1.6f, 5.4f); ice(w, z, -2.1f, -1.2f, 5.6f, 9.4f); iron(w, z, 0.4f, 1.8f, 8.6f, 10.6f); ice(w, z, -1.8f, -0.4f, 10.2f, 14f); on(w, z, 0f, 3.6f, 0f, 4.8f, -1.0f, 6.0f, -1.7f, 7.2f, -1.7f, 8.6f, -0.3f, 9.4f, 1.1f, 10.4f, 0f, 11.4f, -1.1f, 12.2f, -1.1f, 13.4f);
        w.turns = new float[][] {{8, 0}, {AT[1], 3}, {AT[2], 5}, {AT[3], 2}, {AT[4], -4}, {AT[5], -7}, {AT[6], -2}, {AT[7], 4}, {AT[8], 2}, {n, 0}};
        w.relief = new float[][] {{0, 26f}, {AT[1], 27f}, {AT[2], 29f}, {AT[4], 31f}, {AT[6], 34f}, {AT[8], 38f}, {n + 60, 40f}};
        cliff(w, -20, AT[0] + 14, -1, 11f, 2.8f); cliff(w, AT[1] + 2, AT[2] + 8, 1, 12f, 2.6f); cliff(w, AT[3] - 6, AT[3] + 8, -1, 18f, 2.4f); cliff(w, AT[6] - 3, AT[6] + 5, 1, 14f, 1.7f); cliff(w, AT[7] + 4, AT[7] + 22, -1, 12f, 3f); cliff(w, AT[8] - 6, AT[8] + 6, 1, 22f, 2.6f);
        side(w, 7.4f, 0f, AT[0] + 9f, 2.5f, 0); side(w, -7.4f, 0f, AT[1] + 7f, 2.5f, 1); side(w, -7.4f, 0f, AT[2] + 6f, 2.4f, 3); side(w, 7.4f, 10f, AT[3] + 7f, 2.5f, 2); side(w, 7.4f, 0f, AT[5] + 2f, 2.4f, 1); side(w, -7.4f, 0f, AT[6] + 10f, 2.5f, 0); side(w, 7.4f, 0f, AT[7] + 9f, 2.5f, 3); side(w, -6.8f, 13.8f, AT[8] + 10f, 2.6f, 0);
        needles(w, new float[][] {{14f, -4f, AT[0] + 22f, 4.8f}, {-15f, -4f, AT[2] + 6f, 4.6f}, {-13f, -2f, AT[4] + 12f, 5f}, {14f, -4f, AT[5] + 14f, 5f}, {-14f, -4f, AT[6] + 18f, 4.8f}, {15f, -3f, AT[7] + 12f, 4.6f}});
        Crates3D.start(w); z = AT[1]; for (int r = 0; r < 2; r++) Crates3D.box(w, 0, 4, z + 14 + r, z + 14 + r, World3D.GROUND, 3); w.steels.add(new int[] {0, 4, z + 14, z + 15}); z = AT[7]; Crates3D.box(w, 0, 4, z + 24, z + 24, World3D.GROUND, 3); w.steels.add(new int[] {0, 4, z + 24, z + 24}); Crates3D.low(w, 1, 3, z + 12); z = AT[5]; Crates3D.low(w, 1, 3, z + 21);
    }

    private static float[] secret;

    /** Uno spuntone di fianco alla strada, alla portata di un salto: quota della cima, grandezza, e cosa ci sta sopra (vedi finish). */
    private static void side(World3D w, float x, float top, float z, float k, int what) { w.sights.add(new float[] {SkyDecor.ISLE, x, top - 0.55f * k, z, k, x * 0.7f + z}); BALCONIES.add(new float[] {x, top, z, k, what}); }
    private static final java.util.List<float[]> BALCONIES = new java.util.ArrayList<float[]>();
    private static float ground(World3D w, float x, float z, float top) { return w.groundUnder(x, z, top + 1.2f); }
    /** 0 = piramide di casse, 1 = fila di casse e gemme davanti, 2 = torre e gemme attorno, 3 = angolo di casse con le gemme in mezzo. */
    private static void furnish(World3D w) {
        for (float[] p : PEAKS) for (int i = -1; i <= 1; i += 2) { float y = ground(w, p[0], p[2] + 0.5f * i, p[1] + 1f); if (y > p[1] - 1.6f) Loose.add(w, p[0], y - 0.03f, p[2] + 0.5f * i); else if (Boolean.getBoolean("sky.log")) System.out.println("     picco storto " + p[2] + " " + y + " " + p[1]); }
        for (float[] b : BALCONIES) {
            float x = b[0], t = b[1], z = b[2], in = x > 0 ? -1f : 1f; int k = (int) b[4]; float[][] c = k == 0 ? new float[][] {{-0.98f, 0, 0}, {0, 0, 0}, {0.98f, 0, 0}, {0, 0, 1}} : k == 1 ? new float[][] {{0, -0.98f, 0}, {0, 0, 0}, {0, 0.98f, 0}} : k == 2 ? new float[][] {{0, 0, 0}, {0, 0, 1}, {0, 0, 2}} : new float[][] {{-0.98f * in, 0.5f, 0}, {-0.98f * in, -0.48f, 0}, {0, 0.98f, 0}, {-0.98f * in, 0.5f, 1}};
            float low = 1e9f; for (float[] q : c) low = Math.min(low, ground(w, x + q[0], z + q[1], t)); if (low < t - 3f) { if (Boolean.getBoolean("sky.log")) System.out.println("     spuntone storto " + x + " " + z + " " + low); continue; }
            for (float[] q : c) Loose.add(w, x + q[0], low - 0.04f + q[2] * Loose.H, z + q[1]);
            float r = 0.62f * b[3]; for (int i = 0; i < 3; i++) { float gx = k == 3 ? x + in * (0.2f + 0.55f * i) : x + in * r * (k == 1 ? 0.9f : 1f), gz = k == 3 ? z - 0.2f - 0.5f * i : z + (i - 1) * 0.95f, gy = ground(w, gx, gz, t); if (gy > t - 1.5f) gem(w, gx, gy + 0.7f, gz); }
        }
    }

    static void finish(World3D w, int id) { furnish(w); if (secret != null) secret(w, secret); Crates3D.finish(w); }
}
