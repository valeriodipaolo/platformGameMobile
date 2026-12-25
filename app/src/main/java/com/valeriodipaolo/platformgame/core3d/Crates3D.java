package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Levels3B.*;

/**
 * L'estate con le casse, versione 3D: le stanze da attraversare di cassa in cassa e le pile da smontare rimbalzandoci sopra, dentro i livelli che c'erano già.
 * Sul legno si rimbalza sempre (3 caselle e mezza lasciando il salto, quasi 5 tenendolo premuto) e la cassa non c'è più; la rinforzata regge, e sta solo dove
 * bisogna fermarsi a scegliere o a riprendere fiato. Ogni livello prende le figure adatte alla sua idea, mai due volte la stessa di seguito.
 */
final class Crates3D {
    private Crates3D() {}
    private static final int W = World3D.W5;

    /** Casse nelle colonne x0..x1, righe z0..z1: pile da n che poggiano alla quota base (GROUND = per terra). */
    static void box(World3D w, int x0, int x1, int z0, int z1, int base, int n) {
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { int k = z * w.W + x; w.crate[k] = true; w.crateB[k] = (byte) base; w.crateN[k] = (byte) n; }
    }
    static void steel(World3D w, int x0, int x1, int z0, int z1, int base) { box(w, x0, x1, z0, z1, base, 1); w.steels.add(new int[] {x0, x1, z0, z1}); }
    /** Le rinforzate si segnano alla fine: i tipi delle casse nascono dopo il tracciato. */
    static void start(World3D w) { w.steels.clear(); w.stackable(); }
    static void finish(World3D w) { for (int[] s : w.steels) for (int z = s[2]; z <= s[3]; z++) for (int x = s[0]; x <= s[1]; x++) w.crateKind[z * w.W + x] = World3D.C_STEEL; w.steels.clear();
        w.gemsList.removeIf(g -> { int x = World3D.xi5(g[0]), z = (int) Math.floor(g[2]), k = z * W + x; return x >= 0 && x < W && z >= 0 && z < w.length && w.crate[k] && g[1] > w.crateBase(k) - 0.3f && g[1] < w.crateBase(k) + w.crateCount(k) + 0.4f; });      // quelle rimaste dentro una pila
    }

    static void route(World3D w, int hold, float... at) { float[] r = new float[at.length + 1]; r[0] = hold; System.arraycopy(at, 0, r, 1, at.length); w.crateRoutes.add(r); }

    /** Tre gemme sul salto da (x0, z0) a (x1, z1), con i piedi che partono dalla quota y. */
    static void hop(World3D w, float x0, float z0, float x1, float z1, float y) {
        for (int i = 1; i <= 3; i++) { float u = i / 4f; gem(w, x0 + (x1 - x0) * u, y + 0.7f + 1.5f * 4f * u * (1f - u), z0 + (z1 - z0) * u); }
    }
    static void one(World3D w, float x0, float z0, float x1, float z1, float y) { gem(w, (x0 + x1) / 2f, y + 2.0f, (z0 + z1) / 2f); }

    static void ground(World3D w, int z0, int z1) { for (int z = z0; z <= z1; z++) for (int x = 0; x < W; x++) { set(w, x, z, 0); w.crate[z * W + x] = false; } }
    /** Le gemme fra le righe a e b se ne vanno: lì ne arrivano altre, sui salti nuovi. */
    static void sweep(World3D w, float a, float b) { w.gemsList.removeIf(g -> g[2] >= a && g[2] <= b + 1); }

    /** Apre n righe di prato alla riga z: tutto quello che sta oltre slitta in avanti. */
    static void insert(World3D w, int z, int n) {
        int c = w.W, a = z * c, m = w.length * c, d = n * c;
        int[] h = new int[m + d]; System.arraycopy(w.height, 0, h, 0, a); System.arraycopy(w.height, a, h, a + d, m - a); w.height = h;
        boolean[] q = new boolean[m + d]; System.arraycopy(w.crate, 0, q, 0, a); System.arraycopy(w.crate, a, q, a + d, m - a); w.crate = q;
        w.crateN = open(w.crateN, a, d, (byte) 0); w.crateB = open(w.crateB, a, d, World3D.GROUND); if (w.crateKind != null) w.crateKind = open(w.crateKind, a, d, (byte) 0);
        w.crateDrop = new float[m + d];
        w.length += n; w.flagZ += n;
        for (float[] g : w.gemsList) if (g[2] >= z) g[2] += n;
        for (Enemy3 e : w.enemies) if (e.z >= z) { e.z += n; if (e.alongZ) { e.lo += n; e.hi += n; } }
        for (int[] s : w.steels) if (s[2] >= z) { s[2] += n; s[3] += n; }
        for (float[] r : w.crateRoutes) for (int i = 2; i < r.length; i += 3) if (r[i] >= z) r[i] += n;
        if (w.coin != null && w.coin[2] >= z) w.coin[2] += n;
        if (w.coinCrate >= a) w.coinCrate += d;
    }
    private static byte[] open(byte[] o, int a, int d, byte v) { byte[] r = new byte[o.length + d]; java.util.Arrays.fill(r, v); System.arraycopy(o, 0, r, 0, a); System.arraycopy(o, a, r, a + d, o.length - a); return r; }

    // ------------------------------------------------------------------ le stanze: p è la prima riga di vuoto

    /** Il ponte: n gradini di legno a filo della riva, tutti dritti. Lungo 4n + 2. */
    static void bridge(World3D w, int p, int n) {
        float[] r = new float[3 * n];
        for (int i = 0; i < n; i++) { int z = p + 2 + 4 * i; box(w, 1, 3, z, z + 1, -1, 1); r[3 * i] = 0; r[3 * i + 1] = z + 1; hop(w, 0, z - 3, 0, z + 1, 0); }
        gem(w, 0, 2.0f, p + 4 * n + 1f);
        route(w, 0, r);
    }
    /** Lo zigzag: gli stessi gradini una volta di qua e una di là; at = corsie centrali, da -1 a 1. */
    static void zigzag(World3D w, int p, int... at) {
        float[] r = new float[3 * at.length]; float px = 0, pz = p - 1f;
        for (int i = 0; i < at.length; i++) { int z = p + 2 + 4 * i, a = at[i] < 0 ? 0 : at[i] > 0 ? 3 : 1, b = at[i] < 0 ? 1 : at[i] > 0 ? 4 : 3; float cx = at[i] * 1.5f; box(w, a, b, z, z + 1, -1, 1); r[3 * i] = cx; r[3 * i + 1] = z + 1; hop(w, px, pz, cx, z + 1, 0); px = cx; pz = z + 1; }
        route(w, 0, r);
    }
    /** L'arco: su di un gradino per volta e poi giù; tenendo premuto si sale. Lungo 22. */
    static void arch(World3D w, int p) {
        int[] top = {0, 1, 2, 1, 0}; float[] r = new float[15];
        for (int i = 0; i < 5; i++) { int z = p + 2 + 4 * i; box(w, 1, 3, z, z + 1, top[i] - 1, 1); r[3 * i] = 0; r[3 * i + 1] = z + 1; r[3 * i + 2] = top[i]; one(w, 0, z - 3, 0, z + 1, Math.max(i == 0 ? 0 : top[i - 1], top[i]) - 0.3f); }
        for (int i = -1; i <= 1; i++) gem(w, i, 4.3f, p + 11f);
        route(w, 1, r);
    }
    /** Le colonne: si entra dall'alto, si scende rimbalzando sul posto e dall'ultima cassa si riparte. Lunga 5n + 4. */
    static void columns(World3D w, int p, int n) {
        float[] r = new float[3 * n];
        for (int i = 0; i < n; i++) { int z = p + 3 + 5 * i; float cx = i % 2 == 0 ? -0.5f : 0.5f; int a = i % 2 == 0 ? 1 : 2; box(w, a, a + 1, z, z + 1, -2, 3); r[3 * i] = cx; r[3 * i + 1] = z + 1; r[3 * i + 2] = 1; gem(w, cx, 2.9f, z + 1f); gem(w, cx, 3.6f, z + 1f); one(w, i == 0 ? 0 : -cx, z - 4, cx, z + 1, 0.8f); }
        route(w, 1, r);
    }
    /** Il pavimento: due strati di casse. Più se ne prendono, meno ne resta sotto i piedi. Lungo len + 4. */
    static void floor(World3D w, int p, int len) {
        box(w, 1, 3, p + 2, p + 1 + len, -2, 2);
        for (int i = 0; i + 1 < len; i += 2) gem(w, i / 2 % 2 == 0 ? -1 : 1, 2.0f, p + 3f + i);
        route(w, 0, 0, p + 3, 0, 0, p + 3 + (len - 2) / 2, 0, 0, p + 1 + len, 0);
    }
    /**
     * Il bivio: a sinistra si va bassi e di passo corto, a destra si sale e si va di passo lungo; in mezzo la rinforzata, l'unico posto dove fermarsi: da lì
     * si può tornare a prendere l'altra strada. Lungo 26.
     */
    static void fork(World3D w, int p) {
        box(w, 1, 3, p + 2, p + 3, -1, 1); hop(w, 0, p - 1, 0, p + 3, 0);
        box(w, 0, 1, p + 6, p + 7, -1, 1); box(w, 0, 1, p + 10, p + 11, -1, 1); one(w, 0, p + 3, -1.5f, p + 7, 0); one(w, -1.5f, p + 7, -1.5f, p + 11, 0);
        box(w, 3, 4, p + 6, p + 7, 0, 1); box(w, 3, 4, p + 10, p + 11, 1, 1); one(w, 0, p + 3, 1.5f, p + 7, 0.8f); one(w, 1.5f, p + 7, 1.5f, p + 11, 1.8f); gem(w, 1.5f, 4.0f, p + 11f);
        steel(w, 1, 3, p + 14, p + 14, 0); one(w, -1.5f, p + 11, 0, p + 14, 0.6f); one(w, 1.5f, p + 11, 0, p + 14, 1.8f);
        box(w, 0, 1, p + 18, p + 19, -1, 1); box(w, 0, 1, p + 22, p + 23, -1, 1); one(w, 0, p + 15, -1.5f, p + 19, 0.8f); one(w, -1.5f, p + 19, -1.5f, p + 23, 0);
        box(w, 3, 4, p + 18, p + 19, 1, 1); box(w, 3, 4, p + 22, p + 23, 1, 1); one(w, 0, p + 15, 1.5f, p + 19, 1.6f); one(w, 1.5f, p + 19, 1.5f, p + 23, 2f); gem(w, 1.5f, 4.0f, p + 23f);
        route(w, 0, 0, p + 3, 0, -1.5f, p + 7, 0, -1.5f, p + 11, 0, 0, p + 14.5f, 1, -1.5f, p + 19, 0, -1.5f, p + 23, 0);
        route(w, 1, 0, p + 3, 0, 1.5f, p + 7, 1, 1.5f, p + 11, 2, 0, p + 14.5f, 1, 1.5f, p + 19, 2, 1.5f, p + 23, 2);
    }

    // ------------------------------------------------------------------ a terra

    /** La gradinata: tre file sempre più alte, larghe tre corsie; dall'ultima si arriva alle gemme in alto. Di lato si passa a piedi. */
    static void stairs(World3D w, int z) { for (int i = 0; i < 3; i++) box(w, 1, 3, z + i, z + i, World3D.GROUND, i + 1); for (int i = -1; i <= 1; i++) gem(w, i, 5.0f, z + 3.2f); gem(w, 0, 5.4f, z + 4.4f); }
    /** Colonna da smontare rimbalzandoci sopra, con le gemme sulla sua verticale. */
    static void tower(World3D w, int x, int z, int n) { box(w, x, x, z, z, World3D.GROUND, n); int y = crateFloor(w, x, z); gem(w, x - 2, y + n + 1.6f, z + 0.5f); }
    private static int crateFloor(World3D w, int x, int z) { return Math.max(0, w.height[z * W + x]); }
    /** Piramide 1-2-1 di traverso alla strada. */
    static void pyramid(World3D w, int z) { box(w, 1, 1, z, z, World3D.GROUND, 1); box(w, 2, 2, z, z, World3D.GROUND, 2); box(w, 3, 3, z, z, World3D.GROUND, 1); gem(w, 0, 3.7f, z + 0.5f); }

    // ------------------------------------------------------------------ livello 2 · Bosco

    /** Righe aggiunte prima del bivio (l'inizio) e in tutto. */
    static final int S2 = 48, S14 = 16;

    /** Prima metà: il ponte al posto del burrone lungo, le torri nella radura, la piramide, e l'arco prima del bivio fra i sassi. */
    static void wood1(World3D w) {
        start(w);
        insert(w, 89, 32); pit(w, 94, 115, 0, 4); arch(w, 94); beetle(w, 0, 91.5f, false, -2f, 2f); hog(w, 0, 118.5f, false, -2f, 2f);
        w.crate[78 * W + 2] = false; pyramid(w, 77); beetle(w, 0, 79.5f, false, -2f, 2f);
        sweep(w, 59, 64); insert(w, 63, 16); ground(w, 58, 80); pit(w, 64, 77, 0, 4); bridge(w, 64, 3);
        w.crate[45 * W + 1] = false; w.crate[47 * W + 3] = false; tower(w, 1, 45, 3); tower(w, 3, 47, 3);
    }
    /** Seconda metà: lo zigzag, poi il pavimento. */
    static void wood2(World3D w) {
        int z = 131 + S2 + 4; insert(w, z - 3, 49);
        pit(w, z + 1, z + 18, 0, 4); zigzag(w, z + 1, -1, 0, 1, 0); beetle(w, 0, z + 22.5f, false, -2f, 2f); snail(w, 1, z + 24, z + 20, z + 26);
        pit(w, z + 28, z + 41, 0, 4); floor(w, z + 28, 10);
        finish(w);
    }

    // ------------------------------------------------------------------ livello 4 · Radure

    /** La vespa vola di traverso proprio dove si rimbalza: il ponte sul fosso dove già stava. */
    static void glades1(World3D w) {
        start(w);
        for (int x = 1; x <= 3; x += 2) w.crate[65 * W + x] = false;
        stairs(w, 63); beetle(w, 0, 61.5f, false, -2f, 2f);
        sweep(w, 48, 52); insert(w, 51, S14); pit(w, 50, 67, 0, 4); bridge(w, 50, 4);
        box(w, 1, 3, 9, 9, World3D.GROUND, 1); tower(w, 2, 27, 3); w.crate[9 * W + 1] = w.crate[9 * W + 3] = false; pyramid(w, 9);
        box(w, 0, 0, 36, 36, World3D.GROUND, 2); box(w, 4, 4, 36, 36, World3D.GROUND, 2); gem(w, -2, 3.6f, 36.5f); gem(w, 2, 3.6f, 36.5f);
    }
    static void glades2(World3D w) {
        int f = 240 + S14; insert(w, f, 34); pit(w, f + 2, f + 27, 0, 4); fork(w, f + 2); hog(w, 0, f + 31.5f, false, -2f, 2f);
        int a = 194 + S14; box(w, 0, 0, a, a, World3D.GROUND, 2); box(w, 2, 2, a, a, World3D.GROUND, 3); box(w, 4, 4, a, a, World3D.GROUND, 2); gem(w, -2, 3.6f, a + 0.5f); gem(w, 0, 4.6f, a + 0.5f); gem(w, 2, 3.6f, a + 0.5f);
        int c = 168 + S14; insert(w, c, 26); pit(w, c + 2, c + 20, 0, 4); columns(w, c + 2, 3); beetle(w, 0, c + 23.5f, false, -2f, 2f);
        finish(w);
    }

    // ------------------------------------------------------------------ livello 8 · Il lago: si imparano le stanze, una figura per volta

    static void lake(World3D w) {
        start(w);
        int p = LevelLake.at(4) - 23; bridge(w, p, 4); beetle(w, 0, p + 20.5f, false, -2f, 2f);
        int s = LevelLake.at(6) - 8; stairs(w, s + 1); snail(w, 0, s + 4, s, s + 6); snail(w, 4, s + 2, s, s + 6);
        p = LevelLake.at(8) - 18; floor(w, p, 10);
        hog(w, 0, LevelLake.at(13) - 29.5f, false, -2f, 2f); arch(w, LevelLake.at(13) - 27); beetle(w, 0, LevelLake.at(13) - 2.5f, false, -2f, 2f);
        int v = LevelLake.at(13); w.crate[(v + 7) * W + 2] = false; pyramid(w, v + 7); tower(w, 0, v + 15, 3); tower(w, 4, v + 15, 3); beetle(w, 0, v + 12.5f, false, -2f, 2f);
    }

    // ------------------------------------------------------------------ livello 10 · Radure sull'acqua: le stesse figure con qualcuno in mezzo

    static void glades(World3D w) {
        start(w);
        int p = LevelGlades.at(2) - 23; zigzag(w, p, 0, 1, 0, -1); crow(w, 0, p + 9f, false, -2f, 2f, 2.2f); beetle(w, 0, p + 20.5f, false, -2f, 2f);
        p = LevelGlades.at(6) - 24; columns(w, p, 3); int c = LevelGlades.at(5) + 17; tower(w, 0, c, 3); tower(w, 4, c, 3); snail(w, 2, p + 21, p + 19, p + 23);
        int s = LevelGlades.at(10) - 9; stairs(w, s + 2); beetle(w, 0, s + 6.5f, false, -2f, 2f);
        p = LevelGlades.at(12) - 31; fork(w, p); hog(w, 0, p + 28.5f, false, -2f, 2f);
        p = LevelGlades.at(13) - 19; floor(w, p, 10); beetle(w, 0, p + 16.5f, false, -2f, 2f);
    }

    static void beetle(World3D w, float x, float z, boolean along, float lo, float hi) { add(w, Enemy3.BEETLE, x, z, along, lo, hi, 0); }
}
