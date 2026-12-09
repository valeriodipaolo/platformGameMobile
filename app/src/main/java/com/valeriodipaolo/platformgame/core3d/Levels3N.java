package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * Livelli 3D riprogettati (dicembre 2026). Ogni livello qui ha anche la versione vecchia, che resta nel codice di prima
 * (LevelTwo, Levels3B, ...): nel menu si sceglie quale giocare. Il livello nuovo costruisce terreno, gemme e nemici (build) e poi,
 * dopo le rifiniture comuni, mette casse rinforzate, gettone e tratti speciali da sé (finish): niente LevelFix, niente rinforzo
 * automatico di una cassa su tre, niente Coins3D/Branches3D.
 *
 * Principi seguiti in tutti i livelli nuovi:
 *  - un'idea centrale per livello (una meccanica o un nemico del tema), presentata da sola, poi messa alla prova, poi combinata;
 *  - difficoltà che cresce dentro il livello e da un livello all'altro; un finale che riassume;
 *  - mai un vuoto dietro una cresta o un'altura: ogni burrone si vede arrivare, in piano o dall'alto;
 *  - fossi al massimo di 4 righe, atterraggi di almeno 2 righe, salite a gradini di uno;
 *  - le gemme indicano la strada o il gesto (sopra una cassa, ad arco sopra un salto, nel varco): mai sparse a caso;
 *  - niente tratti vuoti lunghi, niente copie: un ostacolo che torna, torna con qualcosa in più;
 *  - il gettone è una sfida facoltativa vera, diversa in ogni livello, fuori dal percorso che basta per finire.
 */
public final class Levels3N {
    private Levels3N() {}

    private static final int W = World3D.W5;

    /** Il livello ha una versione nuova. */
    public static boolean has(int id) {
        switch (id) {
            case 2: case 14: return true;
            default: return false;
        }
    }

    /** Terreno, gemme, nemici. */
    static void build(World3D w, int id) {
        switch (id) {
            case 2: LevelTwoN.build(w); break;
            case 14: base(w, 254); radure(w); break;
            default: throw new IllegalArgumentException("livello senza versione nuova: " + id);
        }
    }

    /** Dopo le rifiniture comuni: casse rinforzate, gettone, tratti speciali. */
    static void finish(World3D w, int id) {
        switch (id) {
            case 2:
                steel(w, 4, 33);
                Branches3D.fork(w, 91, -1, "F4 FORD F2 U U U3 G2 F4 B6 U U0 TOP", "F2 U U U7 G2 N6 F4 G3 F4 V V V4");
                break;
            case 14:
                steel(w, 4, 57);
                Passages3D.place(w, 70, Passages3D.terraces());
                w.coin = new float[] {-1f, 6.9f, 144.0f};        // sul quarto pilastro della sfida dopo la collina
                break;
            default: break;
        }
    }

    // ------------------------------------------------------------------ comuni
    static void base(World3D w, int len) {
        w.length = len;
        w.height = new int[len * W];
        w.crate = new boolean[len * W];
        w.gemsList.clear();
        w.enemies.clear();
        w.jets.clear();
        w.logs.clear();
        w.springs.clear();
        w.thorns.clear();
        w.chase = 0;
        w.fireStart = Float.NaN;
        w.fireZones = new float[0][];
        w.hiveZ = Float.NaN;
    }

    /** Cassa rinforzata (si apre solo con la giravolta) alla corsia x, riga z. */
    static void steel(World3D w, int x, int z) {
        int k = z * w.W + x;
        if (!w.crate[k]) throw new IllegalStateException("nessuna cassa in " + x + "," + z);
        w.crateKind[k] = World3D.C_STEEL;
    }

    // ------------------------------------------------------------------ LIVELLO 4 · Radure (14)
    private static void radure(World3D w) {
        // avvio: prato, gemme al centro, due casse
        gemLine(w, 0, 0, 5); crate(w, 1, 9); crate(w, 3, 9);
        // 1. la lumaca: arriva incontro al centro, con una gemma sopra il suo percorso (saltandoci sopra la si schiaccia)
        gemLine(w, 0, 10, 11); snail(w, 2, 16, 13, 18); gem(w, 0, 1.6f, 15.5f);
        // primo fosso corto
        pit(w, 21, 23, 0, 4); arc(w, 0, 21, 23); gemLine(w, 0, 25, 26);
        // 2. il cinghiale: corre di traverso, le gemme ad arco sopra la sua corsa dicono di saltarlo
        hog(w, 0, 33, false, -2f, 2f); gem(w, -1, 1.9f, 33.5f); gem(w, 0, 2.3f, 33.5f); gem(w, 1, 1.9f, 33.5f);
        // muretto con il varco al centro: la gemma nel varco
        stones(w, 40, new int[] {1, 1, 0, 1, 1}); gem(w, 0, 0.7f, 40.5f); gemLine(w, 0, 43, 44);
        // 3. il corvo: vola di traverso sopra un fossetto, proprio dove si salta (lo si prende con la giravolta)
        pit(w, 50, 51, 0, 4); crow(w, 0, 50.5f, false, -2f, 2f, 2.2f); gem(w, 0, 1.4f, 48.5f); gem(w, 0, 1.4f, 53.5f);
        // casse: una semplice e una rinforzata
        crate(w, 0, 57); crate(w, 4, 57); gem(w, -2, 1.9f, 57.5f); gem(w, 2, 1.9f, 57.5f);
        gemLine(w, 0, 62, 65);
        // 4. le terrazze sospese (Passages3D, righe 70-103), poi la collina: si sale a gradoni, in cima il corvo, e si scende a gradoni
        //    (nessun burrone dietro la cresta: dal basso non si vedrebbe)
        for (int x = 0; x < W; x++) {
            set(w, x, 108, 1); set(w, x, 109, 1); set(w, x, 110, 2); set(w, x, 111, 2); set(w, x, 112, 3); set(w, x, 113, 3);
            for (int z = 114; z <= 121; z++) set(w, x, z, 4);
            set(w, x, 122, 3); set(w, x, 123, 3);
        }
        for (int x = 2; x < W; x++) { set(w, x, 124, 2); set(w, x, 125, 2); set(w, x, 126, 1); set(w, x, 127, 1); }
        gem(w, 0, 1.7f, 108.5f); gem(w, 0, 2.7f, 110.5f); gem(w, 0, 3.7f, 112.5f);
        crow(w, 0, 117.5f, false, -2f, 2f, 5.7f); gemLine3(w, -2, 4.7f, 115, 116); gemLine3(w, 2, 4.7f, 119, 120);
        gem(w, 1, 2.7f, 124.5f); gem(w, 1, 1.7f, 126.5f);
        // la sfida del gettone, facoltativa: finita la discesa, a sinistra del prato un vuoto con quattro pilastri sempre più alti,
        // sfalsati tra le due corsie; il vuoto comincia in piano (si vede bene, non dietro una cresta). Dal prato si arriva solo al
        // primo e al secondo; il terzo è largo una riga sola, sul quarto c'è il gettone
        for (int x = 0; x < 2; x++) { set(w, x, 124, 2); set(w, x, 125, 2); set(w, x, 126, 1); set(w, x, 127, 1); }
        pit(w, 130, 145, 0, 1);
        for (int z = 132; z <= 133; z++) set(w, 0, z, 2);
        for (int z = 136; z <= 137; z++) set(w, 1, z, 4);
        set(w, 0, 140, 5);
        for (int z = 143; z <= 144; z++) set(w, 1, z, 6);
        gem(w, -2, 2.7f, 132.5f); gem(w, -1, 4.7f, 136.5f); gem(w, -2, 5.7f, 140.5f);
        // 5. tre muretti, ognuno con qualcosa in più: il primo da solo, il secondo con una lumaca nel varco, il terzo pieno con il cinghiale dietro
        stones(w, 146, new int[] {1, 1, 1, 1, 0}); gem(w, 2, 0.7f, 146.5f);
        stones(w, 154, new int[] {0, 1, 1, 1, 1}); snail(w, 0, 157, 154, 160); gem(w, -2, 0.7f, 154.5f);
        stones(w, 162, new int[] {1, 1, 1, 1, 1}); gem(w, 0, 1.8f, 162.5f); hog(w, 0, 165, false, -2f, 2f);
        // un solo sentiero a zig-zag sopra il vuoto: prima a sinistra, poi a destra, con un corvo che lo percorre
        pit(w, 171, 177, 2, 4); pit(w, 180, 186, 0, 2);
        gemLine(w, -2, 172, 176); gemLine(w, 2, 181, 185); crow(w, 2, 183, true, 180f, 186f, 2.2f);
        // 6. le ghiande: cadono tra le casse (la giravolta le rimanda indietro)
        crate(w, 0, 194); crate(w, 2, 194); crate(w, 4, 194);
        acorn(w, -1f, 199); acorn(w, 1f, 204); gemLine(w, 0, 197, 206);
        // 7. il finale: fossi sempre più lunghi (2, 3, 4: l'ultimo vuole il doppio salto), poi il ponticello con una lumaca incontro
        pit(w, 212, 213, 0, 4); arc(w, 0, 212, 213);
        pit(w, 217, 219, 0, 4); arc(w, 0, 217, 219);
        pit(w, 223, 226, 0, 4); arc(w, 0, 223, 226);
        pit(w, 231, 238, 0, 1); pit(w, 231, 238, 3, 4); snail(w, 2, 236, 231, 238); gemLine(w, 0, 231, 233);
        gemLine(w, 0, 241, 244);
        w.flagZ = 246;
    }

}
