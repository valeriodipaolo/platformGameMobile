package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * Terza serie di livelli 3D (26, 28, 30, 32, 34). Come per i 2D, ogni livello ruota attorno a un'idea sola, in quattro tempi:
 * la si impara al sicuro, la si sviluppa, arriva il colpo di scena, poi l'esame finale. La chiave è sempre su un percorso facoltativo
 * ma ben visibile, e le gemme indicano la corsia giusta.
 */
public final class Levels3C {
    private Levels3C() {}

    private static final int W = World3D.W5;

    /** Aspetto (tema 3D) di ciascun livello. */
    public static int theme(int id) {
        switch (id) {
            case 28: return 6;
            case 30: return 10;
            case 32: return 8;
            case 34: return 12;
            default: return 4;
        }
    }

    public static void build(World3D w, int id) {
        int len = 268;
        w.length = len;
        w.height = new int[len * w.W];
        w.crate = new boolean[len * w.W];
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
        switch (id) {
            default: throw new IllegalArgumentException("livello 3D senza versione vecchia: " + id);
        }
    }

    // ------------------------------------------------------------------ 26: il labirinto del querceto
    // Il livello è largo MAZE_W corsie (gli altri cinque). Due veri labirinti di siepi di pietra alte cinque blocchi (neanche il
    // doppio salto le scavalca): sette corridoi affiancati, una sola strada porta all'uscita e tutte le altre finiscono in un vicolo
    // cieco. Dentro, la camera sale e guarda dall'alto, ma vede solo un tratto: per trovare la strada bisogna ricordarsi dove si è
    // stati. Le gemme sono sparse in tutti i corridoi allo stesso modo, così non tradiscono la strada giusta; in fondo ai vicoli
    // ciechi più lunghi c'è una cassa, nel più profondo del labirinto grande il gettone. Tra i due labirinti una radura all'aperto.
    static final int MAZE_H = 5, MAZE_W = 13;

    /** x del centro della corsia c, nel sentiero largo w.W. */
    static float cxw(World3D w, int c) { return c - w.HALF + 0.5f; }

    /** I labirinti: {seme, colonna d'uscita}, scelti perché la strada giusta serpeggi e i vicoli ciechi siano lunghi e tanti. */
    static final long[] MAZE_A = {1048, 6}, MAZE_B = {162, 0};
    static final int MAZE_COLS = (MAZE_W + 1) / 2;

    /**
     * Albero dei passaggi di un labirinto perfetto di cols colonne per rows righe (cella i = riga * cols + colonna), costruito "a
     * crescita" partendo dalla cella d'ingresso: un po' prosegue l'ultimo corridoio aperto (corridoi lunghi), un po' riparte da un
     * punto a caso (tante biforcazioni). parent[i] è la cella da cui si è arrivati in i, -1 per l'ingresso.
     */
    static int[] mazeTree(int cols, int rows, int cin, long seed) {
        int n = rows * cols;
        int[] parent = new int[n];
        java.util.Arrays.fill(parent, -2);
        java.util.Random rnd = new java.util.Random(seed * 7919L + rows * 31L + cols);
        java.util.ArrayList<Integer> active = new java.util.ArrayList<Integer>();
        parent[cin] = -1;
        active.add(cin);
        int[] nb = new int[4];
        while (!active.isEmpty()) {
            int ai = rnd.nextFloat() < 0.75f ? active.size() - 1 : rnd.nextInt(active.size());
            int c = active.get(ai), r = c / cols, col = c % cols, k = 0;
            if (r > 0 && parent[c - cols] == -2) nb[k++] = c - cols;
            if (r < rows - 1 && parent[c + cols] == -2) nb[k++] = c + cols;
            if (col > 0 && parent[c - 1] == -2) nb[k++] = c - 1;
            if (col < cols - 1 && parent[c + 1] == -2) nb[k++] = c + 1;
            if (k == 0) { active.remove(ai); continue; }
            int v = nb[rnd.nextInt(k)];
            parent[v] = c;
            active.add(v);
        }
        return parent;
    }

    /**
     * Scava un labirinto a partire dalla riga z0: celle libere alle colonne pari e alle righe z0, z0+2, ...; siepi alte MAZE_H tutto
     * intorno, con l'ingresso nella fila z0-1 (colonna di cella cin) e l'uscita nella fila z0+2*rows-1. Gemme sparse in modo
     * uniforme in tutti i corridoi; casse in fondo ai vicoli ciechi più lunghi; nemici nei corridoi dritti; il gettone, se
     * richiesto, nel vicolo cieco più profondo.
     */
    private static void carveMaze(World3D w, int z0, int rows, int cin, long[] spec, boolean big) { carveMaze(w, z0, rows, cin, spec, big, big); }

    /** Come sopra: coin = il gettone nel vicolo più profondo (e cinque casse), foes = nemici nei corridoi dritti. */
    static void carveMaze(World3D w, int z0, int rows, int cin, long[] spec, boolean coin, boolean foes) {
        boolean big = coin;
        int cols = MAZE_COLS, cout = (int) spec[1];
        int[] par = mazeTree(cols, rows, cin, spec[0]);
        int n = rows * cols, zEnd = z0 + 2 * rows - 1;
        for (int z = z0 - 1; z <= zEnd; z++) for (int x = 0; x < w.W; x++) set(w, x, z, MAZE_H);
        for (int i = 0; i < n; i++) set(w, 2 * (i % cols), z0 + 2 * (i / cols), 0);
        for (int i = 0; i < n; i++) if (par[i] >= 0) {
            int a = i, b = par[i];
            set(w, (a % cols) + (b % cols), z0 + (a / cols) + (b / cols), 0);       // la casella fra le due celle
        }
        set(w, 2 * cin, z0 - 1, 0);
        set(w, 2 * cout, zEnd, 0);
        w.mazes.add(new float[] {z0 - 1, zEnd + 1});
        boolean[] onPath = new boolean[n];
        for (int i = (rows - 1) * cols + cout; i >= 0; i = par[i]) onPath[i] = true;
        int[] deg = new int[n];
        for (int i = 0; i < n; i++) if (par[i] >= 0) { deg[i]++; deg[par[i]]++; }
        int[] depth = new int[n];
        for (int pass = 0; pass < n; pass++) for (int i = 0; i < n; i++) if (!onPath[i] && par[i] >= 0) depth[i] = depth[par[i]] + 1;
        // gemme: una cella ogni tre, a scacchiera, sulla strada giusta come nei vicoli
        for (int i = 0; i < n; i++) if ((i / cols + (i % cols) * 2) % 3 == 1) gem(w, cxw(w, 2 * (i % cols)), 0.7f, z0 + 2 * (i / cols) + 0.5f);
        java.util.ArrayList<Integer> tips = new java.util.ArrayList<Integer>();
        for (int i = 0; i < n; i++) if (!onPath[i] && deg[i] == 1) tips.add(i);
        tips.sort((p, q) -> depth[q] - depth[p]);
        int t0 = 0;
        if (big && !tips.isEmpty()) {
            int i = tips.get(0);
            final float x = cxw(w, 2 * (i % cols)), z = z0 + 2 * (i / cols) + 0.5f;
            w.gemsList.removeIf(g -> Math.abs(g[0] - x) < 0.3f && Math.abs(g[2] - z) < 0.3f);
            w.coin = new float[] {x, 0.6f, z};
            t0 = 1;
        }
        for (int k = t0; k < Math.min(tips.size(), t0 + (big ? 5 : 2)); k++) {
            int i = tips.get(k);
            if (depth[i] < 3) break;
            final float x = cxw(w, 2 * (i % cols)), z = z0 + 2 * (i / cols) + 0.5f;
            w.gemsList.removeIf(g -> Math.abs(g[0] - x) < 0.3f && Math.abs(g[2] - z) < 0.3f);
            crate(w, 2 * (i % cols), z0 + 2 * (i / cols));
        }
        if (!foes) return;
        // nemici: nei corridoi dritti di almeno tre celle (lungo z o di traverso), uno ogni tre, mai vicino all'ingresso
        int every = 0, placed = 0;
        for (int col = 0; col < cols; col++) {
            int r = 2;
            while (r < rows) {
                int r1 = r;
                while (r1 + 1 < rows && linked(par, (r1 + 1) * cols + col, r1 * cols + col)) r1++;
                if (r1 - r >= 2 && every++ % 3 == 0) {
                    int za = z0 + 2 * r, zb = z0 + 2 * r1;
                    if (placed++ % 2 == 0) hog(w, cxw(w, 2 * col), (za + zb) / 2f + 0.5f, true, za + 0.5f, zb + 0.5f);
                    else snailW(w, 2 * col, (za + zb) / 2, za, zb);
                }
                r = r1 + 1;
            }
        }
    }

    private static boolean linked(int[] par, int a, int b) { return par[a] == b || par[b] == a; }

    /** Lumaca che pattuglia lungo z sulla corsia c del sentiero largo. */
    static void snailW(World3D w, int c, int z, int z0, int z1) {
        Enemy3 e = add(w, Enemy3.SNAIL, cxw(w, c), z + 0.5f, true, z0 + 0.5f, z1 + 0.5f, 0);
    }

    // ------------------------------------------------------------------ attrezzi propri di questa serie

    /** Muro di altezza h su tutta la larghezza, con un varco alla colonna gap (0..4). Il varco resta all'altezza del terreno vicino. */
    private static void wallH(World3D w, int z, int gap, int h) {
        int base = w.height[(z - 1) * W + 2];
        if (base < 0) base = 0;
        for (int x = 0; x < W; x++) set(w, x, z, x == gap ? base : base + h);
    }

    /** Gradino di un blocco: da qui in avanti il terreno è all'altezza h, per tutta la larghezza e fino a fine livello. */
    private static void rise(World3D w, int z, int h) {
        for (int zz = z; zz < w.length; zz++) for (int x = 0; x < W; x++) set(w, x, zz, h);
    }

    /** Gemme del volo della molla partendo da un piano alto. */
    private static void flight3(World3D w, int z, float base) {
        float[][] g = {{2.7f, 3.9f}, {5.3f, 5.2f}, {7.9f, 5.6f}, {10.5f, 4.5f}};
        for (float[] q : g) gem(w, 0, q[1] + base, z + 0.5f + q[0]);
    }

    /** Arco di gemme sopra un burrone, al quarto piano. */
    private static void arc4(World3D w, int z0, int z1) {
        int n = z1 - z0 + 1;
        for (int i = 0; i < n; i++) { float u = (i + 0.5f) / n; gem(w, 0, 4.9f + 1.5f * 4f * u * (1f - u), z0 + i + 0.5f); }
    }
}
