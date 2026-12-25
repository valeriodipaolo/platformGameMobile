package com.valeriodipaolo.platformgame.core;

/**
 * L'estate 2D rifatta: "Il prato" (1), "Talpe e lumache" (13), "Le due strade" (29). Campagna vera al posto dei blocchi a mezz'aria: colline, rami,
 * passerelle, liane, ninfee, tane, un mulino. Niente mattoncini, niente file di casse sospese, niente scalinate di pietra. Ogni livello ha la sua ora
 * del giorno e la sua idea; il gettone è un segreto fuori strada.
 */
public final class FieldLevels {
    private final Level lv;
    /** Dove si è arrivati posando il terreno: prossima colonna e riga della superficie. */
    private int x, r;
    private final java.util.Random rnd;

    private FieldLevels(int id, int w, int h, int hour, int row) {
        lv = new Level(w, h);
        lv.id = "l" + id; lv.theme = 0; lv.tall = lv.field = true; lv.hour = hour;
        r = row; rnd = new java.util.Random(id * 97L);
        lv.startX = 4; lv.startY = row - 1.25f;
    }

    /** Il livello ha la versione nuova (nel menu: selettore NUOVO/VECCHIO). */
    public static boolean has(int id) { return id == 1 || id == 13 || id == 29; }

    public static Level build(int id) { return id == 13 ? burrows() : id == 29 ? roads() : meadow(); }

    // ------------------------------------------------------------------ terreno

    private void column(char slope) {
        if (x >= lv.w) { x++; return; }
        for (int y = r; y < lv.h; y++) lv.set(x, y, Level.GROUND);
        if (slope != 0) lv.set(x, r - 1, slope);
        x++;
    }
    private FieldLevels flat(int n) { for (int i = 0; i < n; i++) column((char) 0); return this; }
    /** Salita dolce di n righe (due colonne l'una), discesa dolce, e le stesse ripide a 45 gradi. */
    private FieldLevels up(int n) { for (int i = 0; i < n; i++) { column(Level.SLOPE_U1); column(Level.SLOPE_U2); r--; } return this; }
    private FieldLevels down(int n) { for (int i = 0; i < n; i++) { r++; column(Level.SLOPE_D1); column(Level.SLOPE_D2); } return this; }
    private FieldLevels climb(int n) { for (int i = 0; i < n; i++) { column(Level.SLOPE_UP); r--; } return this; }
    private FieldLevels slide(int n) { for (int i = 0; i < n; i++) { r++; column(Level.SLOPE_DN); } return this; }
    /** Un gradone di n righe: positivo sale, negativo scende. */
    private FieldLevels step(int n) { r -= n; return this; }
    /** Acqua larga n colonne, col pelo una riga e mezza sotto la riva. */
    private FieldLevels water(int n, float deep) { lv.rivers.add(new float[] {x - 0.6f, x + n + 0.6f, r + deep}); x += n; return this; }

    /** Scava una tana: colonne x0..x1, soffitto alla riga top, pavimento alla riga floor (esclusa). */
    private void dig(int x0, int x1, int top, int floor) { for (int c = x0; c <= x1; c++) for (int y = top; y < floor; y++) lv.set(c, y, Level.EMPTY); }
    /** Fondo buio di un pezzo di tana; open: 1 = sfuma da quel lato (imbocco). */
    private void dark(int x0, int x1, int top, int floor, int left, int right) { lv.darkRects.add(new int[] {x0, top, x1, floor, left, right}); }
    private void slope(int c, int row, char k) { lv.set(c, row, k); }

    private int top(int c) { for (int y = 0; y < lv.h; y++) if (lv.slope(c, y) || lv.get(c, y) == Level.GROUND) return y; return lv.h; }
    private float surf(int c) { int y = top(c); return lv.slope(c, y) ? lv.slopeTop(c, y, c + 0.5f) : y; }

    // ------------------------------------------------------------------ cose su cui si va

    private void deck(int c, int row, int n, int kind) { for (int i = 0; i < n; i++) lv.set(c + i, row, Level.CLOUD); lv.decks.add(new int[] {c, row, n, kind}); }
    /** Passerella d'assi coi pali piantati fino a terra. */
    private void pier(int c, int row, int n, float foot) { deck(c, row, n, Field2D.PLANK); for (int i = 0; i <= n; i += Math.max(3, n / Math.max(1, n / 4))) lv.decor.add(new float[] {Field2D.POST, Math.min(c + n - 0.4f, c + 0.4f + i), row + 0.25f, foot}); }
    /** Passerella sospesa: due corde che si perdono tra le chiome, lassù. */
    private void hung(int c, int row, int n) { deck(c, row, n, Field2D.PLANK); for (float q : new float[] {c + 0.35f, c + n - 0.35f}) lv.decor.add(new float[] {Field2D.LINE, q, -2f, row + 0.1f}); }
    private void lilies(int row, int... cols) { for (int c : cols) lv.set(c, row, Level.CRUMBLE); }
    private void stones(int c, int row, int w, int h) { for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) lv.set(c + i, row + j, Level.STONE); }
    private void crates(int c, String s) { int y = (int) surf(c) - 1; for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ') lv.set(c + i, y, s.charAt(i)); }
    private void crateAt(int c, int row, char k) { lv.set(c, row, k); }
    private void spring(int c) { lv.set(c, top(c), Level.SPRING); }
    private void rope(float px, float py, float len, float amp, float per, float ph) { lv.ropes.add(new float[] {px, py, len, amp, per, ph}); }
    private void raft(float x0, float x1, float y, float w, float ph, float per) { lv.movers.add(new float[] {Sky2D.LINE, x0, y, w, ph, x1, y, per, Field2D.RAFT, 0}); }
    private void hoist(float px, float y0, float y1, float w, float ph, float per, float hook) { lv.movers.add(new float[] {Sky2D.LINE, px, y0, w, ph, px, y1, per, Field2D.BASKET, hook}); }

    // ------------------------------------------------------------------ gemme e nemici

    private void gem(float gx, float gy) { lv.shards.add(new float[] {gx, gy}); }
    private void lay(int c, int n, int st) { for (int i = 0; i < n; i++) gem(c + i * st, surf(c + i * st) - 1.1f); }
    private void row(float c, float y, int n, float st) { for (int i = 0; i < n; i++) gem(c + i * st, y - 1.1f); }
    private void arc(float x0, float x1, float y, float h, int n) { for (int i = 0; i < n; i++) { float u = (i + 0.5f) / n; gem(x0 + (x1 - x0) * u - 0.5f, y - h * 4f * u * (1f - u)); } }

    private void foe(int c, int type, float lo, float hi) { lv.enemies.add(new float[] {c, surf(c) - 1f, type, lo, hi}); }
    private void foeAt(float c, float row, int type, float lo, float hi) { lv.enemies.add(new float[] {c, row - 1f, type, lo, hi}); }
    private void beetle(int c) { foe(c, Enemy.BEETLE, c - 8, c + 8); }
    private void hog(int c, int lo, int hi) { foe(c, Enemy.HOG, lo, hi); }
    private void snail(int c, int lo, int hi) { foe(c, Enemy.SNAIL, lo, hi); }
    private void hopper(int c) { foe(c, Enemy.ACORN, 0, 0); }
    private void mole(int c, boolean throwsClods) { lv.enemies.add(new float[] {c, surf(c) - 1f, Enemy.MOLE, 0, throwsClods ? 1 : 0}); }
    private void bee(float c, float y, float lo, float hi) { lv.enemies.add(new float[] {c, y, Enemy.CROW, lo, hi}); }
    private void hornet(float c, float y) { lv.enemies.add(new float[] {c, y, Enemy.EAGLE, 0, 0}); }
    private void fish(float c, float y, float up, float per) { lv.enemies.add(new float[] {c, y, Enemy.LAPILLO, per, up}); }
    private void cone(float c, float y) { lv.enemies.add(new float[] {c, y, Enemy.CHESTNUT, 0, 0}); }
    /** Lo sciame che gira attorno al suo alveare, appeso a (c, y). */
    private void swarm(float c, float y, float rad, float speed) { lv.decor.add(new float[] {Field2D.HIVE, c, y}); lv.enemies.add(new float[] {c - 0.45f, y + 0.6f, Enemy.SUNNY, speed, rad}); }

    // ------------------------------------------------------------------ piante e sfondi

    private void thing(int img, float c, float y, float w, int layer, float sway) { lv.decor.add(new float[] {Field2D.THING, c, y, img, w, rnd.nextInt(2), layer, sway}); }
    private void plant(int img, int c, float w, int layer, float sway) { thing(img, c + 0.5f, surf(c), w, layer, sway); }
    private void oak(int c, float k) { lv.decor.add(new float[] {Field2D.OAK, c + 0.5f, surf(c), k, rnd.nextInt(2)}); }
    private void ray(float c, float y, float h) { lv.decor.add(new float[] {Field2D.RAY, c, y, h}); }

    /** Il prato si veste da solo: fiori, cespugli, felci, spighe, massi; mai davanti alle cose da leggere. */
    private void dress(int from, int to, int... pool) {
        for (int c = from; c < to; c += 2 + rnd.nextInt(5)) {
            int y = top(c);
            if (y >= lv.h || lv.slope(c, y) && rnd.nextBoolean() || lv.solid(c, y - 1) || lv.get(c, y) != Level.GROUND && !lv.slope(c, y)) continue;
            if (Field2D.dark(lv, c, y - 2)) continue;           // sottoterra niente fiori
            int img = pool[rnd.nextInt(pool.length)];
            boolean den = false; for (float[] e : lv.enemies) if (e.length > 2 && e[2] == Enemy.MOLE && Math.abs(e[0] - c) < 3f && Math.abs(e[1] + 1 - y) < 3f) den = true;
            if (den) continue;                                  // le tane delle talpe si devono vedere
            float w = img == Img.F2_WHEAT ? 2.6f : img == Img.F2_BUSH || img == Img.F2_BUSH + 1 || img == Img.F2_BUSH + 2 ? 2.3f + 1.2f * rnd.nextFloat() : img == Img.F2_FLOWERS + 3 ? 1.5f : img == Img.F2_ROCK ? 1.7f : img == Img.F2_ROCK + 1 ? 2.8f : img == Img.F2_FENCE ? 4f : img == Img.F2_FERN ? 2.0f : img == Img.F2_SHROOMS ? 1.1f : 1.7f;
            boolean stiff = img == Img.F2_ROCK || img == Img.F2_ROCK + 1 || img == Img.F2_FENCE || img == Img.F2_SHROOMS;
            if (img == Img.F2_FENCE && (Math.abs(surf(c + 2) - surf(c)) > 0.1f || Math.abs(surf(Math.max(0, c - 2)) - surf(c)) > 0.1f)) continue;
            thing(img, c + 0.5f, surf(c), w, stiff || w > 2.2f ? Field2D.BACK : Field2D.MIDDLE, stiff ? 0f : w > 2.2f && img != Img.F2_WHEAT ? 0.7f : 2.2f);
        }
    }

    private Level done(int gate) { while (x < lv.w) column((char) 0); lv.flagX = gate; lv.flagBaseY = top(gate); return lv; }

    private static final int BUSH = Img.F2_BUSH, FL = Img.F2_FLOWERS;

    // ------------------------------------------------------------------ 1 · Il prato: mattina, si impara a muoversi

    private static Level meadow() {
        FieldLevels b = new FieldLevels(1, 338, 34, 0, 24);
        // 1. il prato d'ingresso: si cammina su e giù per colline dolci
        b.flat(10).up(1).flat(5).down(1).flat(4).up(2).flat(6); int a = 0;
        b.lay(8, 4, 2); b.lay(18, 3, 2); b.beetle(24); b.lay(28, 3, 1);
        // 2. le prime casse, posate a terra; una lumaca sul dosso
        int c2 = b.x; b.flat(5).up(1).flat(8).down(3).flat(3);
        b.crates(c2 + 2, "?"); b.crates(c2 + 9, "??"); b.snail(c2 + 13, c2 + 11, c2 + 16); b.lay(c2 + 17, 3, 2);
        // 3. il ruscello, poi un altro con un sasso nel mezzo
        int c3 = b.x; b.water(4, 1.6f).flat(5).water(3, 1.6f).flat(2).water(3, 1.6f).flat(4);
        b.arc(c3, c3 + 4, b.r - 1.4f, 1.5f, 3); b.gem(c3 + 6, b.r - 1.1f); b.gem(c3 + 7, b.r - 1.1f); b.arc(c3 + 9, c3 + 12, b.r - 1.6f, 1.2f, 2); b.gem(c3 + 12.5f, b.r - 1.1f); b.arc(c3 + 14, c3 + 17, b.r - 1.6f, 1.2f, 2);
        // 4. la grande quercia: rami uno sopra l'altro fino in cima; sotto si passa comunque
        int c4 = b.x, r4 = b.r; b.flat(26);
        b.oak(c4 + 12, 1.55f); b.deck(c4 + 4, r4 - 4, 7, Field2D.BOUGH); b.deck(c4 + 14, r4 - 7, 7, Field2D.BOUGH_R); b.deck(c4 + 4, r4 - 10, 7, Field2D.BOUGH); b.deck(c4 + 14, r4 - 13, 6, Field2D.BOUGH_R);
        b.row(c4 + 5, r4 - 4, 3, 1); b.row(c4 + 16, r4 - 7, 4, 1); b.row(c4 + 5, r4 - 10, 4, 1); b.row(c4 + 16, r4 - 13, 3, 1); b.bee(c4 + 10, r4 - 8.6f, c4 + 6, c4 + 18); b.hopper(c4 + 20); b.lay(c4 + 10, 3, 2);
        // il segreto: dalla cima, planando all'indietro, c'è un'altra quercia
        b.oak(c4 - 15 + 2, 1.35f); b.deck(c4 - 16, r4 - 12, 4, Field2D.BOUGH); b.lv.coin = new float[] {c4 - 15f, r4 - 13.2f};
        // 5. la foglia a molla porta sull'altopiano
        int c5 = b.x; b.flat(8).step(7).flat(12);
        b.spring(c5 + 3); b.arc(c5 + 3.5f, c5 + 11, b.r + 5.6f, 0f, 0); b.gem(c5 + 4.3f, b.r + 3f); b.gem(c5 + 5.4f, b.r + 0.6f); b.gem(c5 + 6.8f, b.r - 1.4f); b.gem(c5 + 8.4f, b.r - 1.8f);
        b.hog(c5 + 15, c5 + 11, c5 + 18); b.lay(c5 + 11, 4, 2);
        // 6. la lunga discesa di corsa
        int c6 = b.x; b.slide(4).flat(3).slide(5).flat(7);
        b.lay(c6 + 1, 3, 1); b.lay(c6 + 7, 5, 1); b.beetle(c6 + 16);
        // 7. lo stagno delle ninfee: affondano, non ci si ferma; un luccio salta in mezzo
        int c7 = b.x, r7 = b.r; b.water(17, 1.4f).flat(6);
        b.lilies(r7 + 1, c7 + 2, c7 + 3, c7 + 6, c7 + 7, c7 + 10, c7 + 11, c7 + 14, c7 + 15); b.fish(c7 + 8.7f, r7 + 2.4f, 5.2f, 3.4f);
        b.row(c7 + 2, r7 + 1, 2, 1); b.row(c7 + 6, r7 + 1, 2, 1); b.row(c7 + 10, r7 + 1, 2, 1); b.row(c7 + 14, r7 + 1, 2, 1);
        b.thing(Img.F2_REEDS, c7 + 1.0f, r7 + 2.6f, 2.0f, Field2D.MIDDLE, 2f); b.thing(Img.F2_REEDS, c7 + 16.6f, r7 + 2.6f, 1.8f, Field2D.MIDDLE, 2f);
        // 8. la collina con la tana: sotto si passa al buio, sopra saltano le cavallette
        int c8 = b.x, r8 = b.r; b.flat(7).step(5).flat(4).up(2).flat(14).down(2).flat(5).step(-5).flat(8);
        b.dig(c8 + 7, c8 + 37, r8 - 3, r8); b.dark(c8 + 7, c8 + 37, r8 - 3, r8, 1, 1); b.crates(c8 + 4, "?"); b.row(c8 + 12, r8, 4, 2); b.row(c8 + 26, r8, 4, 2); b.foeAt(c8 + 22, r8, Enemy.SNAIL, c8 + 18, c8 + 26); b.foeAt(c8 + 34, r8, Enemy.BEETLE, 0, 0);
        b.hopper(c8 + 17); b.hopper(c8 + 25); b.crates(c8 + 21, "?"); b.oak(c8 + 28, 0.95f);
        // 9. il fiume: due liane appese alle querce
        int c9 = b.x, r9 = b.r; b.water(9, 1.6f).flat(9).water(10, 1.6f).flat(8);
        b.oak(c9 - 4, 1.35f); b.oak(c9 + 13, 1.4f); b.rope(c9 + 4.5f, r9 - 9.5f, 6.6f, 0.62f, 2.9f, 0f); b.rope(c9 + 23f, r9 - 9.5f, 6.8f, 0.66f, 3.0f, 0.3f); b.deck(c9 - 3, r9 - 10, 10, Field2D.BOUGH_R); b.deck(c9 + 14, r9 - 10, 12, Field2D.BOUGH_R);
        b.arc(c9 + 5, c9 + 11, r9 - 3f, 1.6f, 3); b.lay(c9 + 10, 3, 1); b.arc(c9 + 23.5f, c9 + 30, r9 - 3f, 1.6f, 3); b.lay(c9 + 30, 3, 2);
        // 10. i terrazzi coi muretti a secco; un calabrone fa la guardia
        int c10 = b.x, r10 = b.r; b.flat(4).step(2).flat(6).step(2).flat(7).step(3).flat(9).step(-3).flat(5).step(-2).flat(6);
        b.hog(c10 + 7, c10 + 4, c10 + 9); b.lay(c10 + 5, 3, 2); b.lay(c10 + 11, 2, 2); b.crates(c10 + 15, "?"); b.hornet(c10 + 21, r10 - 14.5f); b.lay(c10 + 18, 4, 2); b.snail(c10 + 29, c10 + 27, c10 + 31); b.lay(c10 + 27, 3, 2); b.lay(c10 + 33, 2, 2);
        // 11. l'ultima collina, e il muro col portone
        int c11 = b.x; b.up(3).flat(6).down(2).flat(5).up(1).flat(40);
        b.lay(c11 + 1, 3, 2); b.beetle(c11 + 9); b.lay(c11 + 7, 3, 2); b.crates(c11 + 18, "?R"); b.lay(c11 + 23, 5, 2);
        b.thing(Img.F2_HAY, c11 + 9f, b.surf(c11 + 9), 2.3f, Field2D.BACK, 0f); b.thing(Img.F2_HAY, c11 + 11.4f, b.surf(c11 + 11), 1.8f, Field2D.BACK, 0f);
        b.dress(1, c11 + 30, FL, FL, FL + 1, FL + 2, BUSH, BUSH + 1, Img.F2_ROCK, Img.F2_FENCE, FL, Img.F2_FERN);
        b.oak(16, 1.1f); b.oak(c2 + 4, 0.8f); b.oak(c5 + 13, 1.0f); b.oak(c6 + 19, 1.2f); b.oak(c10 + 20, 1.0f); b.oak(c11 + 16, 1.2f);
        b.ray(14, 8, 15f); b.ray(c4 + 8, r4 - 15f, 14f); b.ray(c10 + 8, r10 - 13f, 14f);
        return b.done(c11 + 38);
    }


    // ------------------------------------------------------------------ attrezzi per le tane

    /** Dove è arrivato lo scavo: prossima colonna e riga del pavimento. */
    private int dx, df;
    private boolean mouth;

    /** Un pezzo di galleria alto h: n colonne in piano, o in discesa (dir 1) o in salita (dir -1) a 45 gradi. */
    private FieldLevels tunnel(int n, int h, int dir) {
        int x0 = dx;
        for (int i = 0; i < n; i++) {
            if (dir > 0) df++;
            int t = top(dx), roof = df - h - (dir != 0 ? 1 : 0);
            for (int y = df - h - (dir != 0 ? 1 : 0); y < df; y++) lv.set(dx, y, Level.EMPTY);
            if (dir != 0) lv.set(dx, df - 1, dir > 0 ? Level.SLOPE_DN : Level.SLOPE_UP);
            if (roof > t) lv.darkRects.add(new int[] {dx, roof, dx, df, 0, 0}); else if (t < df) lv.darkRects.add(new int[] {dx, t, dx, df, 0, 0, 1});      // dove il soffitto è crollato entra la luce
            if (dir < 0) df--;
            dx++;
        }
        return this;
    }
    private FieldLevels dive(int c, int floor) { dx = c; df = floor; return this; }
    /** Imbocco nel fianco di un rialzo: le prime colonne sfumano nella luce (left: si entra da sinistra). */
    private void entry(int c, int top, int floor, boolean left) { int k = left ? c : c - 1; for (int i = lv.darkRects.size() - 1; i >= 0; i--) { int[] d = lv.darkRects.get(i); if (d[0] == d[2] && d[1] <= floor && d[3] >= top && (d[0] == k || d[0] == k + 1)) lv.darkRects.remove(i); } lv.darkRects.add(left ? new int[] {c, top, c + 1, floor, 1, 0} : new int[] {c - 1, top, c, floor, 0, 1}); }
    /** Pozzo verticale largo w dalla superficie al pavimento. */
    private void shaft(int c, int w, int floor) { int t = 99; for (int i = 0; i < w; i++) t = Math.min(t, top(c + i)); for (int i = 0; i < w; i++) for (int y = 0; y < floor; y++) lv.set(c + i, y, Level.EMPTY); lv.darkRects.add(new int[] {c, t, c + w - 1, floor, 0, 0, 1}); }
    /** Caverna: colonne c0..c1 dal soffitto alla riga top fino al pavimento floor. */
    private void cave(int c0, int c1, int top, int floor) { dig(c0, c1, top, floor); dark(c0, c1, top, floor, 0, 0); }
    /** Pozza sotterranea: toglie il pavimento e mette l'acqua. */
    private void pool(int c0, int c1, int floor, float deep) { for (int c = c0; c <= c1; c++) for (int y = floor; y < lv.h; y++) lv.set(c, y, Level.EMPTY); dark(c0, c1, floor, lv.h, 0, 0); lv.rivers.add(new float[] {c0 - 0.6f, c1 + 1.6f, floor + deep}); }
    private void rotten(int row, int... cols) { for (int c : cols) for (int i = 0; i < 3; i++) lv.set(c + i, row, Level.CRUMBLE); }
    /** Rotoballa: due caselle per due, ci si sale sopra. */
    private void hay(int c, int row) { for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) lv.set(c + i, row - 1 - j, Level.UNDER); thing(Img.F2_HAY, c + 1f, row, 2.25f, Field2D.MIDDLE, 0f); }
    private void roots(int c, int row, float w) { lv.decor.add(new float[] {Field2D.THING, c + 0.5f, row + w * 260f / 300f - 0.1f, Img.F2_ROOTS, w, 0, Field2D.MIDDLE, 0f}); }

    // ------------------------------------------------------------------ 3 · Talpe e lumache: mezzogiorno, il grano e il mondo di sotto

    private static Level burrows() {
        FieldLevels b = new FieldLevels(13, 432, 46, 1, 18);
        // 1. il campo di grano: le talpe sbucano dove la terra è smossa
        b.flat(12).up(1).flat(9).down(1).flat(12); b.lay(7, 3, 2); b.mole(16, false); b.lay(14, 1, 1); b.lay(18, 2, 1); b.crates(21, "?"); b.mole(29, false); b.lay(26, 2, 1); b.lay(31, 3, 1);
        // 2. la conca e l'imbocco della prima tana; di sopra si passa all'aperto, ma le gemme sono sotto
        int c2 = b.x; b.slide(3).flat(2).slide(3).flat(7).step(8).flat(5); int f2 = 24, w2 = c2 + 15;
        b.lay(c2, 3, 1); b.lay(c2 + 5, 3, 1); b.snail(c2 + 11, c2 + 9, c2 + 13);
        b.flat(7).down(1).flat(12).up(2).flat(14).down(1).flat(60).down(1).flat(14).up(1).flat(9); int end2 = b.x;
        // 3. la galleria delle lumache
        b.dive(w2, f2).tunnel(20, 4, 0).tunnel(5, 4, 1).tunnel(10, 4, 0); b.entry(w2, f2 - 4, f2, true);
        b.row(w2 + 3, f2, 4, 2); b.foeAt(w2 + 9, f2, Enemy.SNAIL, w2 + 5, w2 + 13); b.foeAt(w2 + 17, f2, Enemy.SNAIL, w2 + 14, w2 + 19); b.row(w2 + 13, f2, 3, 2); for (int i = 0; i < 4; i++) b.gem(w2 + 20.5f + i, f2 + i - 0.6f);
        b.roots(w2 + 6, f2 - 4, 1.8f); b.roots(w2 + 15, f2 - 4, 1.5f); b.foeAt(w2 + 30, b.df, Enemy.MOLE, 0, 0); b.row(w2 + 27, b.df, 2, 1); b.row(w2 + 32, b.df, 2, 1);
        // 4. il fiume di sotto: assi marce e un pesce che salta
        int c4 = b.dx, f4 = b.df; b.tunnel(15, 6, 0); b.pool(c4 + 1, c4 + 13, f4, 1.8f); b.rotten(f4, c4 + 2, c4 + 6, c4 + 10); b.fish(c4 + 5.0f, f4 + 2.6f, 4.6f, 3.2f); b.fish(c4 + 9.0f, f4 + 2.6f, 4.6f, 3.8f); b.row(c4 + 3, f4, 1, 1); b.row(c4 + 7, f4, 1, 1); b.row(c4 + 11, f4, 1, 1);
        // 5. la grande caverna: tronchi incastrati uno sopra l'altro
        int c5 = b.dx, f5 = b.df; b.cave(c5, c5 + 27, f5 - 7, f5);
        b.deck(c5 + 4, f5 - 3, 5, Field2D.LOG); b.deck(c5 + 11, f5 - 4, 4, Field2D.LOG); b.deck(c5 + 17, f5 - 3, 6, Field2D.LOG); b.row(c5 + 5, f5 - 3, 3, 1); b.row(c5 + 11.5f, f5 - 4, 3, 1); b.row(c5 + 18, f5 - 3, 4, 1);
        b.foeAt(c5 + 8, f5, Enemy.BEETLE, c5 + 3, c5 + 14); b.foeAt(c5 + 20, f5, Enemy.HOG, c5 + 15, c5 + 25); b.row(c5 + 5, f5, 4, 3); b.row(c5 + 18, f5, 3, 3); b.roots(c5 + 9, f5 - 7, 2.2f); b.roots(c5 + 24, f5 - 7, 2f);
        // 6. il montacarichi del pozzo; a mezza salita, sulla sinistra, una nicchia buia: il segreto
        int c6 = c5 + 28; b.shaft(c6, 5, f5); b.hoist(c6 + 1f, f5 - 0.6f, 17.4f, 3f, 0f, 9f, 11f); int f6 = f5 - 9;
        b.cave(c6 - 9, c6 - 1, f6 - 3, f6); b.lv.coin = new float[] {c6 - 8f, f6 - 1.3f}; for (int i = 0; i < 4; i++) b.gem(c6 + 2f, f5 - 4.2f - 2.6f * i);
        b.lv.decor.add(new float[] {Field2D.POST, c6 - 0.6f, 10.6f, 19f}); b.lv.decor.add(new float[] {Field2D.POST, c6 + 5.6f, 10.6f, 19f}); b.deck(c6 - 1, 10, 7, Field2D.PLANK);
        // 7. il campo delle balle di fieno: le talpe tirano zolle, dietro le balle si sta al riparo
        int c7 = end2; b.flat(4); b.hay(c7 + 2, b.r); b.flat(30); int r7 = b.r; b.hay(c7 + 9, r7); b.hay(c7 + 9, r7 - 2); b.hay(c7 + 16, r7); b.hay(c7 + 23, r7); b.hay(c7 + 23, r7 - 2); b.hay(c7 + 25, r7);
        b.mole(c7 + 6, false); b.mole(c7 + 13, true); b.mole(c7 + 20, true); b.gem(c7 + 2.5f, r7 - 3.1f); b.gem(c7 + 9.5f, r7 - 5.1f); b.lay(c7 + 11, 1, 1); b.gem(c7 + 16.5f, r7 - 3.1f); b.gem(c7 + 23.5f, r7 - 5.1f); b.gem(c7 + 25.5f, r7 - 3.1f); b.lay(c7 + 28, 3, 2);
        // 8. la valle dell'alveare: lo sciame gira attorno al ramo, si passa quando è in alto
        int c8 = b.x; b.down(4).flat(17).up(2).flat(6); int r8 = b.surfRow(c8 + 14); b.oak(c8 + 13, 1.25f); b.deck(c8 + 13, r8 - 8, 7, Field2D.BOUGH_R); b.swarm(c8 + 18f, r8 - 8.0f, 3.1f, 1.7f); b.lay(c8 + 1, 3, 2); b.lay(c8 + 10, 2, 1); b.lay(c8 + 16, 4, 1); b.hopper(c8 + 28);
        b.row(c8 + 15, r8 - 8, 4, 1); b.deck(c8 + 6, r8 - 4, 6, Field2D.BOUGH); b.row(c8 + 7, r8 - 4, 3, 1);
        // 9. la seconda tana: si scende nel pozzo, due radici che dondolano sul lago nero
        int c9 = b.x, r9 = b.r; b.flat(66); int f9 = r9 + 12; b.shaft(c9 + 6, 6, f9); b.cave(c9 + 12, c9 + 48, f9 - 9, f9); for (int i = 0; i < 5; i++) b.gem(c9 + 8.5f, r9 + 0.5f + 2f * i);
        b.pool(c9 + 16, c9 + 25, f9, 1.6f); b.pool(c9 + 32, c9 + 42, f9, 1.6f); b.rope(c9 + 21f, f9 - 9.2f, 6.2f, 0.66f, 2.9f, 0f); b.rope(c9 + 37.5f, f9 - 9.2f, 6.2f, 0.70f, 3.0f, 0.4f); b.roots(c9 + 20, f9 - 9, 2.4f); b.roots(c9 + 37, f9 - 9, 2.4f);
        b.arc(c9 + 21.5f, c9 + 27.5f, f9 - 3f, 1.5f, 3); b.arc(c9 + 38, c9 + 44, f9 - 3f, 1.5f, 3); b.foeAt(c9 + 29, f9, Enemy.SNAIL, c9 + 27, c9 + 31); b.row(c9 + 27, f9, 4, 1.3f); b.row(c9 + 12, f9, 2, 1.5f);
        b.dive(c9 + 49, f9).tunnel(3, 5, 0).tunnel(12, 5, -1); for (int i = 0; i < 5; i++) b.gem(c9 + 53f + 2 * i, f9 - 2.0f - 2 * i);
        b.foeAt(c9 + 50, f9, Enemy.BEETLE, 0, 0);
        // l'uscita: la salita sbuca all'aperto
        // 10. i terrazzi coi muretti a secco: lumache, ricci, un calabrone
        int c10 = b.x; b.flat(4).step(3).flat(9).step(3).flat(11).step(2).flat(10).step(-4).flat(8).step(-4).flat(7); int r10 = b.surfRow(c10 + 2);
        b.stones(c10 + 10, r10 - 5, 1, 2); b.stones(c10 + 20, r10 - 9, 1, 3); b.stones(c10 + 32, r10 - 10, 1, 2);
        b.snail(c10 + 7, c10 + 5, c10 + 9); b.lay(c10 + 5, 3, 2); b.hog(c10 + 16, c10 + 14, c10 + 18); b.lay(c10 + 14, 3, 2); b.crates(c10 + 22, "?"); b.hornet(c10 + 28, r10 - 16f); b.lay(c10 + 26, 3, 2); b.mole(c10 + 35, false); b.lay(c10 + 38, 3, 2); b.beetle(c10 + 41); b.lay(c10 + 46, 2, 2);
        // 11. l'ultimo colle
        int c11 = b.x; b.climb(3).flat(5).up(1).flat(7).down(1).flat(4).up(2).flat(40); b.lay(c11, 3, 1); b.snail(c11 + 11, c11 + 9, c11 + 15); b.lay(c11 + 8, 3, 2); b.crates(c11 + 20, "R?"); b.lay(c11 + 26, 4, 2);
        b.dress(1, c11 + 34, Img.F2_WHEAT, Img.F2_WHEAT, Img.F2_WHEAT, FL + 1, FL + 1, FL + 3, FL + 3, BUSH + 2, Img.F2_ROCK, Img.F2_FENCE, FL);
        b.oak(c2 + 20, 0.9f); b.oak(c5 + 6, 1.0f); b.oak(c10 + 27, 0.9f); b.oak(c11 + 14, 1.1f);
        for (int c : new int[] {w2 + 11, c5 + 14, c9 + 29}) b.lv.decor.add(new float[] {Field2D.THING, c, b.floorOf(c), Img.F2_SHROOMS, 1.2f, 0, Field2D.MIDDLE, 0f});
        return b.done(c11 + 40);
    }

    private int surfRow(int c) { return top(c); }
    /** Il pavimento più basso di una colonna (dentro una tana). */
    private int floorOf(int c) { int y = lv.h - 1; while (y > 0 && lv.get(c, y - 1) == Level.GROUND) y--; return y; }

    // ------------------------------------------------------------------ 5 · Le due strade: il tramonto, i rami in alto e il fiume in basso

    /** Un masso posato sul terreno: c = colonna, w x h caselle (2x1, 2x2, 3x2, 3x3). Ci si sale. */
    private void boulder(int c, int w, int h) { int t = top(c) - h; for (int a = 0; a < w; a++) for (int y = 0; y < h; y++) lv.set(c + a, t + y, Level.UNDER); lv.boulders.add(new int[] {c, t, w, h}); }
    private void post(float px, float y0) { lv.posts.add(new float[] {px, y0, Math.min(lv.h, surf((int) px) + 0.15f)}); }
    /** Tronco su due pali piantati a terra. */
    private void trunk(int c, int row, int n) { deck(c, row, n, Classic2D.LOG); post(c + 0.6f, row + 0.4f); post(c + n - 0.6f, row + 0.4f); }
    /** Passerella d'assi, coi pali ogni cinque caselle o poco più. */
    private void boards(int c, int row, int n) { deck(c, row, n, Classic2D.PLANK); int k = Math.max(1, Math.round(n / 5.5f)); for (int a = 0; a <= k; a++) post(c + 0.4f + (n - 0.8f) * a / k, row + 0.25f); }
    /** Corda appesa a un telaio alto; sotto, un vuoto di nove caselle fra le due passerelle alla riga row. */
    private void swing(int gap, int row, float ph) { rope(gap + 4.5f, row - 9.2f, 6.2f, 0.60f, 2.9f, ph); deck(gap - 1, row - 10, 11, Classic2D.LOG); for (float q : new float[] {gap - 0.4f, gap + 9.4f}) lv.posts.add(new float[] {q, row - 9.6f, row + 0.3f}); }
    /** Tronco che dondola appeso al suo telaio (lo stesso nemico del 3D): si passa quando è dall'altra parte. */
    private void pendulum(int c, float ph) { float g = surf(c); lv.enemies.add(new float[] {c + 0.5f, g - 4.75f, Enemy.BELL, g, ph}); deck(c - 4, (int) g - 5, 9, Classic2D.LOG); }
    private void eagle(float c, float y) { lv.enemies.add(new float[] {c, y, Enemy.EAGLE, 0, 0}); }
    private void lift(float c, float y0, float y1, float hook, float per) { lv.movers.add(new float[] {Sky2D.LINE, c, y0, 3f, 0f, c, y1, per, Classic2D.LIFT, hook}); }

    /**
     * Le due strade: una bassa, fra prati, ruscelli, istrici e tronchi che dondolano, e una alta di tronchi e passerelle, dove si salta e ci si appende
     * di più ma chi cade ritrova il prato e non un burrone. Si dividono e si ritrovano tre volte. Grafica originale dei livelli 2D.
     */
    private static Level roads() {
        FieldLevels b = new FieldLevels(29, 372, 26, 0, 24);
        b.lv.classic = true;
        // 1. il prato: una collina e un cervo volante
        b.flat(16).climb(2).flat(7).slide(2).flat(9); b.lay(8, 4, 2); b.lay(19, 3, 2); b.beetle(31); b.lay(29, 3, 2);
        // 2. il bivio: masso, tronco, tronco e si è sulla strada alta; il sentiero passa sotto
        int c2 = b.x; b.flat(34); b.boulder(c2 + 2, 3, 2); b.trunk(c2 + 7, 19, 4); b.trunk(c2 + 13, 16, 5); b.boards(c2 + 20, 14, 13);
        b.gem(c2 + 3, 20.9f); b.row(c2 + 8, 19, 2, 1); b.row(c2 + 14, 16, 3, 1); b.row(c2 + 22, 14, 5, 2);
        b.lay(c2 + 9, 4, 2); b.snail(c2 + 24, c2 + 19, c2 + 31); b.lay(c2 + 21, 4, 2);
        // 3. in alto tronchi e vespe; in basso i ruscelli. A metà si può risalire
        int c3 = b.x; b.flat(6).water(5, 1.0f).flat(22).water(5, 1.0f).flat(12);
        b.trunk(c3 + 3, 14, 8); b.trunk(c3 + 15, 13, 7); b.boards(c3 + 26, 12, 12); b.trunk(c3 + 42, 14, 5);
        b.arc(c3 - 1, c3 + 3, 12.6f, 0.8f, 2); b.row(c3 + 5, 14, 3, 2); b.arc(c3 + 11, c3 + 15, 12f, 0.9f, 2); b.row(c3 + 17, 13, 3, 2); b.row(c3 + 28, 12, 5, 2); b.row(c3 + 43, 14, 3, 1);
        b.bee(c3 + 18, 11f, c3 + 15, c3 + 21); b.bee(c3 + 32, 10f, c3 + 27, c3 + 36);
        b.arc(c3 + 6, c3 + 11, 23f, 1.6f, 3); b.hog(c3 + 15, c3 + 12, c3 + 18); b.lay(c3 + 13, 2, 3); b.boulder(c3 + 20, 3, 3); b.trunk(c3 + 24, 18, 4); b.trunk(c3 + 19, 16, 3); b.gem(c3 + 25, 16.9f); b.gem(c3 + 20, 14.9f); b.gem(c3 + 21, 19.9f);
        b.arc(c3 + 33, c3 + 38, 23f, 1.6f, 3); b.hopper(c3 + 43); b.lay(c3 + 40, 3, 2);
        // 4. la collina dove le strade si ritrovano
        int c4 = b.x; b.climb(5).flat(16).slide(5).flat(12); b.lay(c4 + 1, 4, 1); b.crates(c4 + 9, "??"); b.snail(c4 + 14, c4 + 12, c4 + 19); b.lay(c4 + 13, 3, 2); b.lay(c4 + 21, 5, 1); b.beetle(c4 + 31);
        // 5. il montacarichi di tronchi porta alle corde; sotto, i tronchi che dondolano
        int c5 = b.x; b.flat(14).water(5, 1.0f).flat(26).water(5, 1.0f).flat(12);
        b.lift(c5 + 5, 23f, 14f, 10f, 7f); b.trunk(c5 + 3, 10, 7); for (int i = 0; i < 4; i++) b.gem(c5 + 6f, 21f - 2f * i);
        b.boards(c5 + 10, 14, 9); b.swing(c5 + 19, 14, 0f); b.trunk(c5 + 28, 14, 6); b.swing(c5 + 34, 14, 0.5f); b.boards(c5 + 43, 14, 9);
        b.row(c5 + 12, 14, 3, 2); b.arc(c5 + 20, c5 + 28, 11.2f, -0.6f, 3); b.row(c5 + 30, 14, 2, 2); b.arc(c5 + 35, c5 + 43, 11.2f, -0.6f, 3); b.row(c5 + 45, 14, 3, 2);
        b.deck(c5 + 30, 5, 3, Classic2D.LOG); b.lv.posts.add(new float[] {c5 + 31.5f, 5.4f, 14.2f}); b.lv.coin = new float[] {c5 + 31f, 3.7f};
        b.arc(c5 + 14, c5 + 19, 23f, 1.6f, 3); b.pendulum(c5 + 25, 0f); b.pendulum(c5 + 36, 1f); b.lay(c5 + 21, 2, 1); b.lay(c5 + 30, 3, 1); b.lay(c5 + 40, 2, 1); b.arc(c5 + 45, c5 + 50, 23f, 1.6f, 3); b.hog(c5 + 56, c5 + 52, c5 + 60);
        // 6. il lago: sotto le zattere, sopra la passerella lunga, con l'aquila che gira
        int c6 = b.x; b.flat(8).water(13, 1.0f).flat(7).water(21, 1.0f).flat(12);
        b.trunk(c5 + 56, 13, 5); b.row(c5 + 57, 13, 3, 1); b.boards(c6 + 3, 14, 20); b.boards(c6 + 26, 13, 24); b.row(c6 + 5, 14, 6, 3); b.row(c6 + 28, 13, 7, 3); b.eagle(c6 + 26, 8f);
        b.raft(c6 + 8.4f, c6 + 17f, 24.75f, 3.6f, 0f, 7f); b.raft(c6 + 28.6f, c6 + 36f, 24.75f, 3.6f, 0.5f, 6.4f); b.raft(c6 + 36.8f, c6 + 44.8f, 24.75f, 3.6f, 0f, 6.4f);
        for (int i = 0; i < 4; i++) b.gem(c6 + 10f + 2.8f * i, 22.9f); b.lay(c6 + 24, 2, 2); for (int i = 0; i < 6; i++) b.gem(c6 + 30f + 2.9f * i, 22.9f); b.hopper(c6 + 53); b.boulder(c6 + 22, 2, 1);
        // 7. i gradoni di roccia: le strade finiscono insieme, in cima; poi la lunga discesa
        int c7 = b.x; b.boulder(c7 - 6, 2, 2); b.step(4).flat(10).step(4).flat(16).slide(4).flat(9).slide(4).flat(34);
        b.trunk(c6 + 53, 15, 6); b.row(c6 + 54, 15, 3, 2); b.lay(c7 + 2, 3, 2); b.boulder(c7 + 7, 2, 2); b.snail(c7 + 18, c7 + 13, c7 + 24); b.lay(c7 + 13, 5, 2); b.bee(c7 + 18, 13f, c7 + 12, c7 + 25);
        b.lay(c7 + 26, 4, 1); b.hog(c7 + 35, c7 + 31, c7 + 38); b.lay(c7 + 32, 3, 2); b.lay(c7 + 39, 4, 1); b.pendulum(c7 + 53, 0f); b.lay(c7 + 47, 2, 1); b.lay(c7 + 58, 4, 2);
        return b.done(c7 + 71);
    }

    private void draft(float x0, float x1, float top, float bottom) { lv.drafts.add(new float[] {x0, x1, top, bottom}); }
    private void oak2(int c, int row, float k) { lv.decor.add(new float[] {Field2D.OAK, c + 0.5f, row, k, rnd.nextInt(2)}); }
}
