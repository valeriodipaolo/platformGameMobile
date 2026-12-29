package com.valeriodipaolo.platformgame.core;

/**
 * Ordine dei livelli nel gioco. Gli identificativi interni (1..11) restano quelli storici (salvataggi, test); qui si decide solo
 * in che ordine si giocano e quali sono 3D.
 */
public final class Levels {
    private Levels() {}

    /** Nome di ogni livello, per id. */
    public static final String[] NAMES = {null, "Il prato", "Bosco (3D)", "Prato d'autunno", "Bosco d'autunno (3D)", "Tundra boreale", "Lago gelato (3D)",
            "Prato in fiamme", "Bosco in fiamme (3D)", "Primavera", "Primavera e api (3D)", "Il cielo", "Sulle nuvole (3D)",
            "Tartarughe e istrici", "Radure (3D)", "Castagne e gufi", "Querceto (3D)", "Neve e pupazzi", "Ghiaccio (3D)",
            "Brace e serpenti", "Rogo (3D)", "Rane e fiori", "Giardino (3D)", "Stelle e soli", "Cielo alto (3D)",
            "Valle delle molle", "Labirinto (3D)", "Ghiaccio fragile", "Arcipelago (3D)", "Le due strade", "Rovi (3D)",
            "Pioggia di ricci", "Fuga dal rogo (3D)", "Scala celeste", "La vetta (3D)",
            "Le casse (3D)", "Il masso (3D)", "Il fiume (3D)",
            "Le dune", "La fabbrica", "La miniera",
            "Carrello nel bosco (3D)", "Discesa sugli sci (3D)", "Corsa tra le nuvole (3D)",
            "Fuga dalla valanga (3D)", "Fuga dalla lava (3D)", "Fuga dallo sciame (3D)",
            null, "Caduta dal cielo (3D)",              // il 47 era il calcetto, ora un gioco a parte
            // le prove del 24 dicembre 2026 (id 49-56): tolte, al loro posto c'è la montagna
            null, null, null, null, null, null, null, null,
            // la seconda estate: i livelli 3D rifatti, uno di seguito all'altro dopo quelli di prima (id 57-59)
            "Il lago (3D)", "Radure sull'acqua (3D)", "La ferrovia (3D)",
            // e i loro compagni 2D rifatti (id 60-62), più quello fatto di casse (63)
            "Le colline", "Lungo il fiume", "Fra le querce", "Casse sul lago",
            // il capitolo della batteria, in coda all'autunno: la frana, due livelli col solo salto singolo, due con l'acqua che ricarica (id 64-68)
            "La frana (3D)", "Il guado", "I due colli (3D)", "La sorgente", "Il bacino (3D)",
            // i minigiochi, uno in fondo a ogni stagione; quello del fuoco invece la apre, perché parte dalla primavera (id 69-74)
            "Raccolta", "Spaccacasse", "Gara di slitte (3D)", "Lo sciame", "Pompiere (3D)", "Volo tra le stelle (3D)",
            // la primavera allungata (id 75-78)
            "Il grande ciliegio", "Le ninfee (3D)", "Soffioni", "Bufera di petali (3D)",
            // la montagna dello sfondo (id 79-85)
            "Tane e marmotte", "La via ferrata (3D)", "La parete", "Appesi al cavo (3D)", "Aghi di ghiaccio", "La palla di neve (3D)", "Arrampicata",
            // l'isola (86-89), il deserto (90-93), la fabbrica (94-97)
            "La marea", "Casse nella giungla", "La laguna (3D)", "Tesoro sepolto",
            "Sabbie mobili", "Il canyon (3D)", "Dentro la piramide", "Il verme delle sabbie",
            "Catena di montaggio", "Le gru", "La fonderia (3D)", "Controllo qualit\u00E0",
            // le casse sospese, un livello per tema come "Casse sul lago" (98-105)
            "Casse fra le foglie", "Casse sul ghiaccio", "Casse e soffioni", "Casse sulla lava", "Casse nel vuoto", "Casse fra le nuvole", "Casse nel canyon", "Catena di casse"};

    /** "LIVELLO 7 · Querceto": numero nell'ordine di gioco e nome. */
    public static String title(int id) { return "LIVELLO " + (slot(id) + 1) + "  \u00B7  " + NAMES[id].replace(" (3D)", ""); }

    /**
     * Ordine di gioco, per tema: estate, autunno, inverno, primavera, incendio, cielo (in ogni tema 2D e 3D si alternano); in coda
     * i mondi senza stagione (isola tropicale, dune, fabbrica, miniera), che nel menu sono verdi, e le prove, rosse.
     */
    public static final int[] ORDER;
    /** Gli stessi livelli divisi per tema: nel menu ogni tema è un riquadro a sé. */
    public static final int[][] GROUPS = {
            {1, 2, 13, 14, 29, 41, 60, 57, 61, 58, 62, 59, 63, 69},
            {3, 4, 15, 16, 31, 26, 98, 70, 64, 65, 66, 67, 68},
            {5, 6, 17, 18, 27, 28, 99, 44, 42, 71},
            {9, 10, 25, 22, 75, 76, 21, 30, 77, 78, 100, 72, 46},
            {73, 7, 8, 19, 20, 101, 32, 45},
            {79, 80, 81, 82, 83, 84, 102, 85},
            {11, 12, 23, 24, 33, 34, 103, 43, 48, 74},
            {35, 86, 36, 87, 37, 89, 88},
            {38, 90, 91, 92, 104, 93},
            {39, 94, 40, 95, 96, 105, 97}};
    public static final String[] GROUP_NAMES = {"Estate", "Autunno", "Inverno", "Primavera", "Fuoco", "Montagna", "Cielo", "Isola", "Deserto", "Fabbrica"};
    static {
        int n = 0; for (int[] g : GROUPS) n += g.length;
        ORDER = new int[n]; n = 0;
        for (int[] g : GROUPS) for (int id : g) ORDER[n++] = id;
    }

    /** Livelli delle quattro stagioni, del fuoco e del cielo rifatti con le casse da attraversare saltando (vedi Crates2D e Crates3D): Valerio ha scelto i nuovi, dei vecchi non c'è più traccia nel menu. */
    public static boolean crated(int id) {
        return id == 1 || id == 2 || id == 13 || id == 14 || id == 29 || id == 57 || id == 58 || id >= 60 && id <= 62
                || id == 3 || id == 4 || id == 15 || id == 16 || id == 31 || id == 26
                || id == 5 || id == 6 || id == 17 || id == 18 || id == 27 || id == 28
                || id == 9 || id == 10 || id == 25 || id == 22 || id == 21 || id == 30
                || id == 7 || id == 8 || id == 19 || id == 32
                || id == 11 || id == 12 || id == 23 || id == 24 || id == 33 || id == 34 || id >= 75 && id <= 105 && !mini(id);
    }

    /** Per gli strumenti da PC: rj.old = tutte le versioni vecchie, rj.nocrates = solo l'estate senza casse. */
    static final boolean PLAIN = Boolean.getBoolean("rj.old") || Boolean.getBoolean("rj.nocrates");
    /** Livelli rifatti ancora da scegliere: nel menu avrebbero il selettore NUOVO/VECCHIO. Al momento nessuno. */
    public static boolean choice(int id) { return false; }
    /** Per quali di questi si è scelta la versione vecchia (la riempie il menu dalle preferenze). */
    public static final boolean[] OLD = new boolean[160];
    /** Di quel livello si gioca la versione con le casse? */
    public static boolean crates(int id) { return !PLAIN && (crated(id) || choice(id) && !OLD[id]); }

    /** Prove fuori dalla storia, in coda al menu e in rosso. */
    public static boolean trial(int id) { return id >= 49 && id <= 56; }

    /** Il livello da cui viene la prova o la versione rifatta: ne tiene i semi casuali. */
    public static int origin(int id) { return id == 57 ? 2 : id == 58 ? 14 : id == 59 ? 41 : trial(id) ? new int[] {11, 12, 23, 24, 33, 34, 43, 48, 74}[id - 49] : id; }

    /** Ha uno dei temi delle stagioni (estate, autunno, inverno, primavera, incendio, cielo); gli altri stanno in coda. */
    public static boolean seasonal(int id) { return (id < 35 || id > 40) && !trial(id); }

    /** Un minigioco: regole sue, nel menu ha la targhetta. */
    public static boolean mini(int id) { return id >= 69 && id <= 74 || id == 85 || id == 89 || id == 93 || id == 97; }

    public static boolean is3D(int id) { return id == 76 || id == 78 || id == 80 || id == 82 || id == 84 || id == 88 || id == 91 || id == 96 || id == 71 || id == 73 || id == 74 || id == 64 || id == 66 || id == 68 || id < 60 && (id % 2 == 0 || id >= 35 && id != 49 && id != 51 && id != 53); }      // l'isola tropicale è tutta in 3D

    /** Posizione (0..) di un livello nell'ordine di gioco. */
    public static int slot(int id) {
        for (int i = 0; i < ORDER.length; i++) if (ORDER[i] == id) return i;
        return 0;
    }

    /** Identificativo del livello successivo, 0 se è l'ultimo. */
    public static int next(int id) {
        int s = slot(id);
        return s + 1 < ORDER.length ? ORDER[s + 1] : 0;
    }

    /** Testo di fine livello vinto. */
    public static String wonText(int id) {
        int n = next(id);
        return n == 0 ? "Tocca lo schermo per tornare al menu" : "Tocca lo schermo per il livello " + (slot(n) + 1);
    }
}
