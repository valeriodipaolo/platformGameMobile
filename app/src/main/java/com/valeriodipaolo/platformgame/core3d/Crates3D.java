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
    static void start(World3D w) { w.steels.clear(); w.prizes.clear(); w.guide = false; w.stackable(); }

    /**
     * Le gemme sul salto servono a insegnarlo, e basta: ci sono solo nella prima figura del livello 2. Dopo, una cassa ha già la sua gemma dentro, e
     * metterne altre sopra non dice più niente (regola di Valerio). prize = quelle che hanno un motivo: nascoste dietro una pila, o da raggiungere
     * usando la pila come trampolino prima di averla smontata.
     */
    static void gem(World3D w, float x, float y, float z) { if (w.guide) Levels3B.gem(w, x, y, z); }
    static void prize(World3D w, float x, float y, float z) { Levels3B.gem(w, x, y, z); w.prizes.add(w.gemsList.get(w.gemsList.size() - 1)); }
    static void finish(World3D w) { for (int[] s : w.steels) for (int z = s[2]; z <= s[3]; z++) for (int x = s[0]; x <= s[1]; x++) w.crateKind[z * w.W + x] = World3D.C_STEEL; w.steels.clear();
        if (w.levelNo != 2) w.gemsList.removeIf(g -> { int x = (int) Math.floor(g[0] + w.HALF), z = (int) Math.floor(g[2]); return x >= 0 && x < w.W && z >= 0 && z < w.length && w.crate[z * w.W + x] && !w.prizes.contains(g); });
        w.gemsList.removeIf(g -> { int x = (int) Math.floor(g[0] + w.HALF), z = (int) Math.floor(g[2]), k = z * w.W + x; return x >= 0 && x < w.W && z >= 0 && z < w.length && w.crate[k] && g[1] > w.crateBase(k) - 0.3f && g[1] < w.crateBase(k) + w.crateCount(k) + 0.4f; });      // quelle rimaste dentro una pila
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
        for (float[] s : w.springs) if (s[1] >= z) s[1] += n;
        for (float[] s : w.thorns) if (s[1] >= z) s[1] += n;
        for (float[] s : w.jets) if (s[1] >= z) s[1] += n;
        for (float[] s : w.logs) if (s[0] >= z) s[0] += n;
        for (float[] s : w.fireZones) if (s[0] >= z) s[0] += n;
        if (w.hiveZ >= z) w.hiveZ += n;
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

    // ------------------------------------------------------------------ le stesse figure, facili: sul prato, o sul vuoto ma larghe

    /** Gradini sul vuoto profondi deep, con buchi di gap righe: finché il buco è di una riga sola si passa quasi correndo. Lunghi gap + n (deep + gap). */
    static void steps(World3D w, int p, int n, int x0, int x1, int deep, int gap) {
        float[] r = new float[3 * n]; float cx = (x0 + x1) / 2f - 2f; int st = deep + gap;
        for (int i = 0; i < n; i++) { int z = p + gap + st * i; box(w, x0, x1, z, z + deep - 1, -1, 1); r[3 * i] = cx; r[3 * i + 1] = z + deep / 2f; one(w, cx, z - st + deep / 2f, cx, z + deep / 2f, 0); }
        route(w, 0, r);
    }
    /**
     * Due casse sospese in fila accanto a un sentiero, a filo della terra. Una cassa sospesa si prende saltandoci sopra, mai con la giravolta stando a terra (regola
     * di Valerio): fra lei e ogni posto dove si sta in piedi c'è sempre almeno una casella di vuoto. Se dove la si vuole non c'è spazio, scivola nel posto buono più
     * vicino, da cui si arriva e si torna con un salto; se non ce n'è, niente cassa.
     */
    static void hung(World3D w, int x, int z) {
        int bx = -1, bz = 0, best = 99;
        for (int dz = -4; dz <= 4; dz++) for (int q = 0; q < w.W; q++) {
            int cost = 2 * Math.abs(dz) + Math.abs(q - x);
            if (cost >= best || z + dz < 1 || !free(w, q, z + dz) || !free(w, q, z + dz + 1) || !near(w, q, z + dz)) continue;
            best = cost; bx = q; bz = z + dz;
        }
        if (bx >= 0) box(w, bx, bx, bz, bz + 1, -1, 1);
    }
    /** Vuoto, e fuori dalla portata della giravolta di chi sta a terra: attorno non c'è terreno né un'altra cassa sospesa. Le nuvolette che cedono contano come terreno, anche se nella mappa sono buchi: le casse ci finivano dentro. */
    private static boolean free(World3D w, int x, int z) {
        for (int c = z - 1; c <= z + 1; c++) for (int q = Math.max(0, x - 1); q <= Math.min(w.W - 1, x + 1); q++) if (c < 0 || c >= w.length || w.height[c * w.W + q] != World3D.PIT || w.crate[c * w.W + q] || w.raftAt(q, c)) return false;
        return true;
    }
    /** C'è terreno a un salto, più o meno alla stessa quota? */
    private static boolean near(World3D w, int x, int z) {
        for (int c = Math.max(0, z - 3); c <= Math.min(w.length - 1, z + 4); c++) for (int q = Math.max(0, x - 2); q <= Math.min(w.W - 1, x + 2); q++) { int h = w.height[c * w.W + q]; if (h != World3D.PIT && h <= 1) return true; }
        return false;
    }
    /** Un tavolato di casse senza buchi, da riva a riva: si rimbalza dove si vuole, ogni cassa presa lascia un buco. */
    static void deck(World3D w, int p, int len, int x0, int x1, int n) {
        box(w, x0, x1, p, p + len - 1, -n, n);
        for (int i = 1; i + 1 < len; i += 2) gem(w, i / 2 % 2 == 0 ? -1 : 1, 2.0f, p + i + 0.5f);
        route(w, 0, 0, p + 1.5f, 0, 0, p + len / 2f, 0, 0, p + len - 1.5f, 0);
    }
    /** Sul prato: file di casse da prendere rimbalzando dall'una all'altra; chi sbaglia è sull'erba. at = corsia centrale, da -1 a 1. */
    static void chain(World3D w, int z, int... at) {
        for (int i = 0; i < at.length; i++) { int q = z + 4 * i, a = at[i] < 0 ? 0 : at[i] > 0 ? 3 : 1, b = at[i] < 0 ? 1 : at[i] > 0 ? 4 : 3; box(w, a, b, q, q, World3D.GROUND, 1); if (i > 0) one(w, at[i - 1] * 1.5f, q - 3.5f, at[i] * 1.5f, q + 0.5f, 1f); }
    }
    /** Una distesa di casse sul prato, da riga a riga: ci si rimbalza sopra finché ce n'è, di lato si passa a piedi. */
    static void field(World3D w, int z, int len) { box(w, 1, 3, z, z + len - 1, World3D.GROUND, 1); for (int i = 1; i < len; i += 2) gem(w, i / 2 % 2 == 0 ? -1 : 1, 3.0f, z + i + 0.5f); }
    /** Il bivio sul prato: a sinistra casse basse, a destra pile sempre più alte. */
    static void choice(World3D w, int z) {
        for (int i = 0; i < 3; i++) { int q = z + 4 * i; box(w, 0, 1, q, q, World3D.GROUND, 1); box(w, 3, 4, q, q, World3D.GROUND, i + 1); if (i > 0) { one(w, -1.5f, q - 3.5f, -1.5f, q + 0.5f, 1f); one(w, 1.5f, q - 3.5f, 1.5f, q + 0.5f, i + 1f); } }
        gem(w, 1.5f, 5.0f, z + 8.5f);
    }
    /** L'arco sul prato: pile di 1, 2, 3, 2, 1. Di lato si passa a piedi. */
    static void mound(World3D w, int z) {
        for (int i = 0; i < 5; i++) { int n = 3 - Math.abs(2 - i); box(w, 1, 3, z + 4 * i, z + 4 * i, World3D.GROUND, n); if (i > 0) one(w, 0, z + 4 * i - 3.5f, 0, z + 4 * i + 0.5f, 3 - Math.abs(2 - i)); }
        gem(w, 0, 5.0f, z + 8.5f);
    }
    /** Le colonne sul prato: tre pile da due per due, da smontare con calma. */
    static void pillars(World3D w, int z) {
        for (int i = 0; i < 3; i++) { int a = i % 2 == 0 ? 0 : 3; box(w, a, a + 1, z + 6 * i, z + 6 * i + 1, World3D.GROUND, 3); gem(w, a - 1.5f, 4.7f, z + 6 * i + 1f); gem(w, a - 1.5f, 5.4f, z + 6 * i + 1f); }
    }

    // ------------------------------------------------------------------ livello 2 · Bosco. Tutte le casse stanno sul prato: qui si impara soltanto a rimbalzare

    /** Righe aggiunte prima del bivio (l'inizio) e in tutto. */
    static final int S2 = 48, S14 = 16;

    /** Prima metà: le torri nella radura, le file sull'erba, la piramide, e l'arco sul prato. */
    static void wood1(World3D w) {
        start(w);
        insert(w, 89, 32); mound(w, 95);
        w.crate[78 * W + 2] = false; pyramid(w, 77); beetle(w, 0, 81.0f, false, -2f, 2f);
        sweep(w, 59, 64); insert(w, 63, 16); ground(w, 58, 80); w.guide = true; chain(w, 63, 0, 0, 0, 0); w.guide = false;
        w.crate[45 * W + 1] = false; w.crate[47 * W + 3] = false; tower(w, 1, 45, 2); tower(w, 3, 47, 3);
    }
    /** Seconda metà: lo zigzag sull'erba, poi una distesa di casse. */
    static void wood2(World3D w) {
        int z = 131 + S2 + 4; insert(w, z - 3, 49);
        chain(w, z + 2, 0, -1, 0, 1); snail(w, 1, z + 24, z + 20, z + 26);
        field(w, z + 30, 8);
        finish(w);
    }

    // ------------------------------------------------------------------ livello 4 · Radure

    static void glades1(World3D w) {
        start(w);
        for (int x = 1; x <= 3; x += 2) w.crate[65 * W + x] = false;
        stairs(w, 63);
        insert(w, 52, S14); chain(w, 55, 0, 1, 0);
        tower(w, 2, 27, 3); prize(w, 0, 0.6f, 28.7f); w.crate[9 * W + 1] = w.crate[9 * W + 3] = false; pyramid(w, 9);
        box(w, 0, 0, 36, 36, World3D.GROUND, 2); box(w, 4, 4, 36, 36, World3D.GROUND, 2); gem(w, -2, 3.6f, 36.5f); gem(w, 2, 3.6f, 36.5f);
    }
    static void glades2(World3D w) {
        // il bivio: sul prato, poi l'arco
        int f = 240 + S14; insert(w, f, 34); int p = f + 2;
        choice(w, p); mound(w, p + 13);
        int a = 194 + S14; box(w, 0, 0, a, a, World3D.GROUND, 2); box(w, 2, 2, a, a, World3D.GROUND, 3); box(w, 4, 4, a, a, World3D.GROUND, 2); gem(w, -2, 3.6f, a + 0.5f); gem(w, 0, 4.6f, a + 0.5f); gem(w, 2, 3.6f, a + 0.5f);
        int c = 168 + S14; insert(w, c, 26); pillars(w, c + 2); prize(w, 1.5f, 0.6f, c + 10.7f); beetle(w, 0, c + 11.5f, false, -2f, 2f); beetle(w, 0, c + 22.5f, false, -2f, 2f);
        finish(w);
    }

    // ------------------------------------------------------------------ livello 8 · Il lago: la prima volta che le casse stanno sull'acqua. Una sola, larga quanto la strada

    static void lake(World3D w) {
        start(w);
        int p = LevelLake.at(4) - 23; chain(w, p, 0); steps(w, p + 7, 1, 0, 4, 3, 1); chain(w, p + 15, 1, -1);
        int s = LevelLake.at(6) - 8; stairs(w, s + 1); prize(w, 0, 5.0f, s + 6.2f); prize(w, 0, 4.4f, s + 7.3f); snail(w, 0, s + 4, s, s + 6);
        field(w, LevelLake.at(8) - 18, 6); tower(w, 0, LevelLake.at(8) - 8, 2); tower(w, 2, LevelLake.at(8) - 6, 3); prize(w, 0, 0.6f, LevelLake.at(8) - 4.3f); tower(w, 4, LevelLake.at(8) - 8, 2);
        mound(w, LevelLake.at(13) - 24); beetle(w, 0, LevelLake.at(13) - 3.5f, false, -2f, 2f);
        int v = LevelLake.at(13); w.crate[(v + 7) * W + 2] = false; pyramid(w, v + 7); tower(w, 0, v + 15, 3); tower(w, 4, v + 15, 3); beetle(w, 0, v + 11.5f, false, -2f, 2f);
    }

    // ------------------------------------------------------------------ livello 10 · Radure sull'acqua: un passaggio solo, due casse larghe

    static void glades(World3D w) {
        start(w);
        chain(w, LevelGlades.at(2) - 20, 0, 1, 0, -1, 0);
        int p = LevelGlades.at(6) - 24; pillars(w, p + 2); prize(w, 0.3f, 4.9f, p + 18.2f); prize(w, 1.2f, 4.4f, p + 19.2f); int c = LevelGlades.at(5) + 17; tower(w, 0, c, 3); tower(w, 4, c, 3); snail(w, 2, p + 18, p + 16, p + 22);
        int s = LevelGlades.at(10) - 9; stairs(w, s + 2); beetle(w, 0, s + 6.5f, false, -2f, 2f);
        p = LevelGlades.at(12) - 31; steps(w, p + 5, 2, 0, 4, 3, 1); choice(w, p + 17); beetle(w, 0, p + 28.5f, false, -2f, 2f);
        field(w, LevelGlades.at(13) - 16, 8); beetle(w, 0, LevelGlades.at(13) - 2.5f, false, -2f, 2f);
    }

    // ------------------------------------------------------------------ autunno: nuovi modi di starci in mezzo

    /** Mezzi muri alti due, una volta di qua e una di là: li si aggira di corsa, li si scavalca o si apre un varco con la giravolta. */
    static void slalom(World3D w, int z, int n) { for (int i = 0; i < n; i++) box(w, i % 2 == 0 ? 0 : 2, i % 2 == 0 ? 2 : 4, z + 4 * i, z + 4 * i, World3D.GROUND, 2); }
    /** La barricata: tutta la strada, alta due. Non la si aggira: la si sfonda o la si scavalca. */
    static void barricade(World3D w, int z) { box(w, 0, 4, z, z, World3D.GROUND, 2); }

    /** 15 · Bosco d'autunno: l'idea del livello sono i burroni. Le casse stanno sugli spiazzi in mezzo, e una volta sola fanno da ponte. */
    static void chasms(World3D w) {
        start(w);
        w.gemsList.removeIf(g -> Math.abs(g[2] - 94.5f) < 0.6f || Math.abs(g[2] - 242.5f) < 0.6f && g[0] < -1f);      // sarebbero proprio dietro le casse, dove non si vedono
        for (int x = 0; x < 5; x++) w.crate[224 * W + x] = w.crate[236 * W + x] = false;
        tower(w, 0, 224, 2); tower(w, 4, 224, 2); barricade(w, 238); hog(w, 0, 240.5f, false, -2f, 2f);
        insert(w, 190, 17); pit(w, 192, 198, 0, 4); steps(w, 192, 2, 1, 3, 2, 1); snail(w, 1, 203, 201, 205);
        insert(w, 169, 16); slalom(w, 171, 3); hog(w, 0, 181.5f, false, -2f, 2f);
        w.crate[100 * W] = w.crate[100 * W + 4] = false; tower(w, 0, 100, 3); tower(w, 4, 100, 3); prize(w, -2f, 0.6f, 101.7f); field(w, 91, 3);
        // lungo i sentieri, poche casse sospese a due a due: una strada in più per chi vuole saltare, mai obbligata
        hung(w, 2, 27); hung(w, 2, 30);                         // fra i due ponti ai lati
        hung(w, 0, 160); hung(w, 4, 162);                       // attorno al ponte dello scoiattolo
        hung(w, 3, 230); hung(w, 4, 234);                       // la scorciatoia della serpentina
    }
    /** 17 · Querceto: ricci di castagno appesi e gufi. Le casse sono il riparo: chi sta fermo dietro è salvo, chi ci rimbalza sopra corre. */
    static void oaks(World3D w) {
        start(w);
        tower(w, 1, 299, 2); tower(w, 3, 299, 2);
        insert(w, 271, 15); pit(w, 273, 279, 0, 4); steps(w, 273, 2, 1, 3, 2, 1); hog(w, 0, 283.5f, false, -2f, 2f);
        for (int x = 0; x < 5; x++) w.crate[212 * W + x] = w.crate[216 * W + x] = false;
        slalom(w, 212, 2);
        insert(w, 198, 17); pit(w, 201, 210, 0, 4); steps(w, 201, 3, 1, 3, 2, 1);
        hung(w, 3, 250); hung(w, 3, 253); hung(w, 1, 261); hung(w, 1, 264);      // accanto ai due sentieri, dalla parte del vuoto
        tower(w, 0, 103, 3); tower(w, 4, 103, 3); prize(w, 2f, 0.6f, 104.7f);
        field(w, 34, 3);
        w.crateN[9 * W + 1] = w.crateN[9 * W + 3] = 2;
    }
    /**
     * 19 · Labirinto: tre labirinti di pietra in cui si obbedisce ai muri, e un quarto tutto di casse, dove i muri si sfondano: la rivincita. Vicino alla
     * pietra le casse restano basse, sennò ci si salirebbe sopra saltando il labirinto.
     */
    static void maze(World3D w) {
        String[] m = {
            "cccccc.cccccc",
            "c...c...c...c",
            "c.c.c.ccc.c.c",
            "c.c...c...c.c",
            "c.ccccc.ccc.c",
            "c.....c.c...c",
            "ccc.c.c.c.ccc",
            "c...c...c...c",
            "c.ccccccc.c.c",
            "c...c.....c.c",
            "c.c.c.ccccc.c",
            "c.c...c.....c",
            "cccccccc.cccc"};
        int z0 = 132, n = 22; w.flagZ += n;
        for (float[] g : w.gemsList) if (g[2] >= z0 - 2) g[2] += n;
        for (Enemy3 e : w.enemies) if (e.z >= z0 - 2) e.z += n;
        start(w);
        for (int z = 0; z < m.length; z++) for (int x = 0; x < 13; x++) if (m[z].charAt(x) == 'c') box(w, x, x, z0 + z, z0 + z, World3D.GROUND, z == 0 ? 1 : 2);
        for (int[] g : new int[][] {{1, 1}, {5, 3}, {9, 3}, {1, 7}, {7, 6}, {11, 9}, {5, 9}, {1, 11}, {9, 11}}) prize(w, g[0] + 0.5f - w.HALF, 0.7f, z0 + g[1] + 0.5f);
        w.crateMaze = new float[] {z0, z0 + m.length};
        add(w, Enemy3.HOG, 0f, z0 + 7.5f, false, -1f, 1f, 0); snailAt(w, 1, z0 + 9, z0 + 8, z0 + 11);
        // le radure in mezzo: una fila per rifiatare prima del secondo, e un campo di casse basse fra le cavallette
        for (int x = 1; x < w.W; x += 3) w.crateN[31 * w.W + x] = 2;
        for (int x = 2; x <= 10; x += 2) { box(w, x, x, 72, 72, World3D.GROUND, 1); box(w, x, x, 78, 78, World3D.GROUND, 1); }
        for (int x = 4; x <= 8; x++) box(w, x, x, 75, 75, World3D.GROUND, x == 6 ? 2 : 1);
    }
    private static void snailAt(World3D w, int x, float z, float lo, float hi) { Levels3C.snailW(w, x, (int) z, (int) lo, (int) hi); }

    // ------------------------------------------------------------------ inverno

    /** Toglie le casse che c'erano nelle righe date: al loro posto ne arrivano altre. */
    static void clear(World3D w, int... rows) { for (int z : rows) for (int x = 0; x < W; x++) w.crate[z * W + x] = false; }
    /** Una cassa per terra, o una fila bassa. */
    static void low(World3D w, int x0, int x1, int z) { box(w, x0, x1, z, z, World3D.GROUND, 1); }

    /** 26 · Lago gelato: i lastroni. Le casse galleggiano accanto al ghiaccio e allargano gli approdi; sotto una sola ce n'è un'altra, e lì c'è il gettone. */
    static void frozenLake(World3D w) {
        start(w); clear(w, 64, 130, 140, 156);
        low(w, 1, 3, 308 - 1);
        hung(w, 1, 285); low(w, 2, 2, 264); hung(w, 3, 261); hung(w, 1, 257);
        hung(w, 2, 241);
        box(w, 4, 4, 190, 190, -2, 2); w.coinCrate = 190 * W + 4;          // due, una sopra l'altra: da sopra pare una cassa come le altre
        hung(w, 1, 175); barricade(w, 156);
        insert(w, 148, 14); pit(w, 150, 156, 0, 4); steps(w, 150, 2, 1, 3, 2, 1);
        low(w, 0, 0, 140); pyramid(w, 131); low(w, 1, 3, 104);
        hung(w, 1, 94); hung(w, 3, 84); hung(w, 3, 73);
        tower(w, 0, 64, 2); tower(w, 4, 64, 2); hung(w, 3, 48); hung(w, 1, 33); low(w, 1, 3, 27);
    }
    /** 28 · Ghiaccio: le traiettorie. Le casse riparano dalle palle di neve, una palla per cassa; il pinguino lanciato le sfonda; accanto al ponte sono il posto dove scansarsi. */
    static void ice(World3D w) {
        start(w); clear(w, 89, 286);
        tower(w, 1, 286, 2); tower(w, 3, 286, 2); low(w, 1, 3, 269);
        hung(w, 4, 253); hung(w, 0, 251); hung(w, 2, 240); hung(w, 2, 229); field(w, 221, 2);
        insert(w, 178, 14); pit(w, 180, 186, 0, 4); steps(w, 180, 2, 1, 3, 2, 1);
        box(w, 3, 3, 203, 203, -2, 1); w.coinCrate = 203 * W + 3; prize(w, 1f, 0.15f, 203.5f);          // incastrata in fondo a una delle fessure, che tutti saltano senza guardarci dentro
        pyramid(w, 94); tower(w, 0, 89, 2); tower(w, 4, 89, 2); low(w, 1, 3, 71);
        hung(w, 3, 62); hung(w, 1, 58); low(w, 2, 3, 39); low(w, 1, 3, 20);
    }
    /** 30 · Arcipelago: di molla in molla. Le casse stanno ai fianchi delle isole; il gettone è dietro il balcone alto, dove si scende guardando avanti. */
    static void isles(World3D w) {
        start(w); clear(w, 125);
        hung(w, 3, 307); hung(w, 1, 303); low(w, 1, 3, 287);
        hung(w, 4, 259); hung(w, 1, 250); hung(w, 3, 242); hung(w, 4, 215); hung(w, 0, 201);
        insert(w, 185, 17); pit(w, 187, 196, 0, 4); steps(w, 187, 3, 1, 3, 2, 1);
        for (int z = 181; z <= 183; z++) set(w, 0, z, 0);
        low(w, 0, 0, 181); w.coinCrate = 181 * W; w.coin = null;
        low(w, 0, 1, 176); low(w, 3, 4, 163); tower(w, 0, 125, 2); tower(w, 4, 125, 2);
        hung(w, 4, 110); hung(w, 0, 109); pyramid(w, 94); hung(w, 1, 88); hung(w, 0, 80); hung(w, 4, 78); hung(w, 4, 68);
        low(w, 1, 3, 51); tower(w, 0, 36, 2); tower(w, 4, 36, 2);
    }

    // ------------------------------------------------------------------ primavera

    /**
     * Dove si è inseguiti (sciame, fuoco) niente stanze da smontare con calma: casse singole in fila sulla corsia, una ogni quattro righe, che si prendono rimbalzando
     * in avanti senza fermarsi (regola di Valerio; la prova CheckChase).
     */
    static void file(World3D w, int x, int z, int n) { for (int i = 0; i < n; i++) low(w, x, x, z + 4 * i); }
    /** 34 · Primavera e api: i voli. In mezzo ai fiumi adesso c'è legno: chi sbaglia il volo ha dove posarsi. La stanza sull'acqua viene prima del nido: dopo c'è lo sciame, e si corre. */
    static void bees(World3D w) {
        start(w); clear(w, 9, 69, 188, 238, 291);
        file(w, 2, 335, 1); file(w, 2, 284, 3); file(w, 2, 238, 1); file(w, 2, 227, 2); file(w, 2, 188, 3);
        insert(w, 164, 18); pit(w, 166, 179, 0, 4); zigzag(w, 166, -1, 0, 1);
        tower(w, 1, 162, 2); tower(w, 3, 162, 2); hung(w, 0, 152); hung(w, 4, 154); tower(w, 0, 140, 2); tower(w, 4, 140, 2); low(w, 1, 3, 130);
        low(w, 1, 3, 83); tower(w, 1, 69, 2); tower(w, 3, 69, 2); hung(w, 2, 57); low(w, 1, 3, 23); pyramid(w, 9);
    }
    /** 36 · Giardino: piante e rane. Le casse stanno accanto ai sentieri, fuori dalla portata delle piante: è di lì che si gira al largo. */
    static void garden(World3D w) {
        start(w);
        low(w, 1, 3, 346); hung(w, 3, 340); hung(w, 1, 334); tower(w, 0, 301, 2); tower(w, 4, 301, 2); barricade(w, 277); pyramid(w, 242);
        hung(w, 2, 235); hung(w, 2, 224); hung(w, 2, 215); hung(w, 1, 201); hung(w, 1, 180);
        insert(w, 165, 14); pit(w, 167, 173, 0, 4); steps(w, 167, 2, 1, 3, 2, 1);
        low(w, 0, 1, 140); low(w, 3, 4, 130); pyramid(w, 90); low(w, 0, 1, 78); hung(w, 3, 55); hung(w, 1, 49); low(w, 1, 3, 30); low(w, 1, 3, 9);
    }
    /** Casse in mezzo ai rovi, al posto delle spine: tengono su chi ci passa sopra, e rotte lasciano un angolo libero. */
    static void over(World3D w, int x0, int x1, int z0, int z1) {
        w.thorns.removeIf(t -> t[1] > z0 && t[1] < z1 + 1 && t[0] + w.HALF > x0 && t[0] + w.HALF < x1 + 1);
        box(w, x0, x1, z0, z1, World3D.GROUND, 1);
    }
    /** 38 · Rovi: sopra le spine c'è una seconda strada, fatta di casse; e in mezzo al roveto ce n'è una che non porta da nessuna parte. */
    static void brambles(World3D w) {
        start(w); clear(w, 140);
        barricade(w, 351); low(w, 1, 3, 340); low(w, 1, 3, 320); tower(w, 0, 294, 2); tower(w, 4, 294, 2);
        hung(w, 1, 286); hung(w, 3, 281); hung(w, 1, 273); low(w, 1, 3, 265); pyramid(w, 232); barricade(w, 201); hung(w, 2, 183); low(w, 1, 3, 174);
        hung(w, 3, 166); hung(w, 2, 159); hung(w, 2, 150);
        insert(w, 143, 14); pit(w, 145, 151, 0, 4); steps(w, 145, 2, 1, 3, 2, 1);
        tower(w, 0, 139, 2); tower(w, 4, 139, 2); low(w, 0, 0, 130); w.coinCrate = 130 * W; w.coin = null;
        over(w, 3, 4, 118, 119); over(w, 0, 1, 114, 115); pyramid(w, 104); over(w, 1, 3, 95, 96); low(w, 1, 3, 89);
        over(w, 1, 3, 65, 66); over(w, 1, 3, 61, 62); over(w, 1, 3, 57, 58); over(w, 2, 4, 45, 46); over(w, 0, 0, 37, 38); over(w, 3, 4, 22, 23); over(w, 0, 1, 18, 19); low(w, 1, 3, 9);
    }

    // ------------------------------------------------------------------ fuoco

    /** 41 · Bosco in fiamme: ogni ostacolo ha il suo ritmo. Le casse stanno dove il fuoco dà respiro; una barricata chiude la radura, e tutti la aprono nel mezzo. */
    static void wildfire(World3D w) {
        start(w); clear(w, 90, 196);
        file(w, 2, 376, 2); hung(w, 0, 365); file(w, 2, 312, 1); file(w, 2, 287, 1); hung(w, 4, 267); file(w, 2, 251, 1); file(w, 2, 227, 1);
        hung(w, 0, 212); tower(w, 0, 196, 2); tower(w, 4, 196, 2);
        insert(w, 191, 14); pit(w, 193, 199, 0, 4); steps(w, 193, 2, 1, 3, 2, 1);          // qui il fuoco si è fermato
        low(w, 1, 3, 149); barricade(w, 102); w.coinCrate = 102 * W + 4;          // sotto, nell'angolo della barricata
        tower(w, 4, 90, 2); low(w, 2, 2, 90); low(w, 1, 3, 83); low(w, 1, 3, 34); pyramid(w, 11);
    }
    /** 44 · Fuga dal rogo: più strade e il fuoco dietro. Dove il fuoco si ferma c'è una distesa di casse: una su venti ha il gettone, e per trovarla bisogna fermarsi. */
    static void escape(World3D w) {
        start(w); clear(w, 104, 162, 238);
        file(w, 2, 381, 1); file(w, 2, 365, 1); file(w, 2, 348, 1); hung(w, 4, 332); file(w, 2, 309, 1); file(w, 2, 279, 1);
        insert(w, 241, 8); box(w, 0, 4, 242, 245, World3D.GROUND, 1); w.coinCrate = 244 * W + 1;
        tower(w, 0, 238, 2); tower(w, 4, 238, 2); low(w, 1, 3, 205); hung(w, 0, 170); hung(w, 4, 160); low(w, 0, 0, 162);
        hung(w, 4, 131); hung(w, 0, 125); hung(w, 4, 119);
        insert(w, 106, 14); pit(w, 108, 114, 0, 4); steps(w, 108, 2, 1, 3, 2, 1); low(w, 1, 3, 120); hog(w, 0, 124.5f, false, -2f, 2f);
        tower(w, 0, 104, 2); tower(w, 4, 104, 2); low(w, 1, 3, 41); pyramid(w, 12);
    }

    // ------------------------------------------------------------------ cielo: le strade restano quelle; poche casse, dove c'è da saltare o da riprendere fiato

    /** 52 · Sulle nuvole. Dove il terreno cede e sui ponti niente casse: lì si corre (regola di Valerio). */
    static void eden(World3D w) {
        start(w); clear(w, 315, 390, 396);
        tower(w, 0, 396, 2); tower(w, 4, 396, 2); pyramid(w, 390); pyramid(w, 312);
        low(w, 1, 3, 192); hung(w, 1, 175); hung(w, 4, 155); hung(w, 1, 145); pyramid(w, 105);
        low(w, 1, 3, 92); tower(w, 0, 45, 2); tower(w, 4, 45, 2); low(w, 1, 3, 20);
    }
    /** 49 · Cielo alto. */
    static void fair(World3D w) {
        start(w); clear(w, 159, 177, 322, 396, 402);
        pyramid(w, 402); tower(w, 0, 396, 2); tower(w, 4, 396, 2); low(w, 1, 3, 357); tower(w, 1, 332, 2); tower(w, 3, 332, 2); barricade(w, 303);
        low(w, 1, 3, 249); low(w, 1, 3, 177); tower(w, 0, 159, 2); tower(w, 4, 159, 2); low(w, 1, 3, 108); low(w, 1, 3, 94); low(w, 1, 3, 58); barricade(w, 27); low(w, 1, 3, 7);
    }
    /** 51 · La vetta. */
    static void summit(World3D w) {
        start(w);
        final int d = LevelSummit.at(6), e = LevelSummit.at(7) - 208;              // la discesa di loggia in loggia, e quanto ha spostato il resto
        low(w, 1, 3, 400 + e); tower(w, 0, 291 + e, 2); tower(w, 4, 291 + e, 2); hung(w, 2, 246 + e); low(w, 1, 3, 241 + e); hung(w, 1, 227 + e); hung(w, 0, 215 + e);
        pyramid(w, d + 34); low(w, 1, 3, d + 16); low(w, 1, 3, 154); low(w, 1, 3, 95); low(w, 1, 3, 72); low(w, 1, 3, 48); pyramid(w, 20);
    }

    static void beetle(World3D w, float x, float z, boolean along, float lo, float hi) { add(w, Enemy3.BEETLE, x, z, along, lo, hi, 0); }
}
