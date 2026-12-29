import com.valeriodipaolo.platformgame.core.*;

/**
 * Controlli dei tratti speciali dei livelli 2D (Caves2D, Sections2D). Per ogni tratto un robot semplice lo attraversa da
 * sinistra a destra (salta vuoti e gradini, nuota: davanti a uno sperone con l'acqua sotto si lascia affondare); per le strade
 * alternative (sulle nuvole, sugli isolotti) un secondo giro che parte da lì. In più ogni gemma del tratto
 * deve stare dove si arriva camminando o nuotando: sopra un appoggio o in acqua, mai a mezz'aria sopra un vuoto.
 */
public class Check2Sections {
    static int fails;
    static final boolean VERBOSE = Boolean.getBoolean("v"), TRACE = Boolean.getBoolean("trace");

    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) fails++; }

    /** Esito di un giro: {arrivato 0/1, morti, gemme prese, x finale}. */
    /** Gemme rimaste in [x0,x1] sopra la riga maxY (esclusa). */
    static int left(Game g, int x0, int x1, int maxY) { int n = 0; for (float[] s : g.shards) if (s[0] >= x0 && s[0] <= x1 && s[1] < maxY) n++; return n; }

    static float[] run(Game g, float x, float feet, int stopX, boolean stayHigh) {
        Level lv = g.level; Body p = g.player;
        p.x = x; p.y = feet - p.h - 0.01f; p.vx = p.vy = 0;
        int lives = (-g.deaths), deaths = 0, gems0 = g.shards.size();
        float jt = 0, stuck = 0, lastX = p.x, swimCd = 0, spinHold = 0;
        for (int f = 0; f < 60 * 90 && p.x < stopX; f++) {
            boolean jump = false, spin = false;
            int feetR = (int) Math.floor(p.y + p.h + 0.05f), nx = (int) Math.floor(p.x + p.w + 0.35f);
            if (g.swimming) {
                int headR = (int) Math.floor(p.y + 0.05f), fr = (int) Math.floor(p.y + p.h - 0.05f);
                boolean wallHigh = lv.solid(nx, headR), wallLow = lv.solid(nx, fr) || lv.slope(nx, fr);
                boolean passBelow = false;
                for (int y = fr + 1; y < lv.h; y++) { if (lv.solid(nx, y)) break; if (lv.water(nx, y)) passBelow = true; }
                swimCd -= 1f / 60f;
                // in acqua si sale con la giravolta: la si tiene finché serve (al più 1.3 s), poi la si lascia per ricaricarla
                if (wallLow && !(wallHigh && passBelow) && swimCd <= 0) { spinHold = 0.6f; swimCd = 1.1f; }
            } else if (p.onGround) {
                boolean support = lv.ground(nx, feetR) || lv.get(nx, feetR) == Level.CLOUD || lv.slope(nx, feetR) || lv.slope(nx, feetR + 1) || lv.ground(nx, feetR + 1);
                boolean pit = !support && (stayHigh || !lv.water(nx, feetR));
                boolean wall = lv.solid(nx, feetR - 1) && !lv.slope(nx, feetR - 1);
                // sopra: saltelli, salvo che l'appoggio successivo sia più in alto
                boolean higher = false;
                for (int dx = 1; dx <= 4 && stayHigh && pit; dx++) for (int y = feetR - 3; y < feetR; y++) if (lv.ground(nx + dx, y)) higher = true;
                if ((pit || wall) && jt <= 0) jt = wall || higher ? 0.35f : stayHigh ? 0.02f : 0.22f;
            }
            if (jt > 0) { jump = true; jt -= 1f / 60f; }
            if (spinHold > 0) { spin = true; spinHold -= 1f / 60f; }
            g.setInput(false, true, jump, spin);
            g.update(1f / 60f); g.hp = 3;
            if (TRACE && f % 3 == 0) System.out.printf("    t %.2f x %.2f piedi %.2f vy %.1f terra %b salto %b%n", f / 60f, p.x, p.y + p.h, p.vy, p.onGround, jump);
            if ((-g.deaths) < lives) { deaths++; lives = (-g.deaths); if (deaths > 3) break; }
            if (Math.abs(p.x - lastX) < 0.002f) { stuck += 1f / 60f; if (stuck > 5) break; } else { stuck = 0; lastX = p.x; }
        }
        if (VERBOSE) for (float[] s : g.shards) if (s[0] >= x - 2 && s[0] <= stopX) System.out.println("    non presa: " + s[0] + "," + s[1]);
        if (VERBOSE) System.out.println("    fine x " + p.x + " piedi " + (p.y + p.h) + " morti " + deaths);
        return new float[] {p.x >= stopX ? 1 : 0, deaths, gems0 - g.shards.size(), p.x};
    }

    // ---------------------------------------------------------------- grotta segreta (Caves2D): giro completo salto per salto

    static void step(Game g, boolean l, boolean r, boolean j, int n) { for (int i = 0; i < n; i++) { g.setInput(l, r, j, false); g.update(1f / 60f); g.hp = 3; } }
    static float feet(Game g) { return g.player.y + g.player.h; }
    static float cxp(Game g) { return g.player.x + g.player.w / 2; }
    static void place(Game g, float x, float feetY) { g.player.x = x - g.player.w / 2; g.player.y = feetY - g.player.h; g.player.vx = g.player.vy = 0; step(g, false, false, false, 20); }

    /** Salto da fermo verso la colonna tx: salto tenuto hold frame, spinta da push frame in poi, rincorsa di pre frame. */
    static boolean exec(Game g, int tx, float tfeet, int hold, int push, int pre) {
        int lives = (-g.deaths);
        boolean left = tx + 0.5f < cxp(g);
        if (pre > 0) step(g, left, !left, false, pre);
        for (int f = 0; f < 240; f++) {
            float dx = tx + 0.5f - cxp(g);
            boolean mv = f >= push && Math.abs(dx) > 0.12f;
            step(g, mv && dx < 0, mv && dx > 0, f < hold, 1);
            if ((-g.deaths) < lives || g.state != Game.PLAYING) return false;
            if (f > 6 && g.player.onGround) break;
        }
        step(g, false, false, false, 25);
        return (-g.deaths) == lives && cxp(g) > tx - 0.25f && cxp(g) < tx + 1.25f && Math.abs(feet(g) - tfeet) < 0.05f && g.player.onGround;
    }

    /** Cerca un comando semplice che porti da (ax, afeet) alla colonna tx; null se nessuno ci riesce. */
    static int[] find(int id, int ax, float afeet, int tx, float tfeet) {
        for (int pre : new int[] {0, 4, 8}) for (int hold : new int[] {12, 18, 8, 26, 4, 34}) for (int push : new int[] {0, 4, 8, 12}) {
            Game t = fresh(id);
            place(t, ax + 0.5f, afeet);
            if (exec(t, tx, tfeet, hold, push, pre)) return new int[] {hold, push, pre};
        }
        return null;
    }

    static void cave(int id) {
        Game g = fresh(id); Level lv = g.level;
        int a = 9999, gr = 0;
        for (int x = 0; x < lv.w; x++) for (int y = 0; y < lv.h; y++) if (lv.get(x, y) == Level.FAKE_GROUND && x < a) { a = x; gr = y; }
        final int A = a, S = lv.surfaceH, G = gr;
        String name = "livello " + id + " grotta segreta (" + a + ")";
        if (lv.coin == null) { ok(false, name + ": manca il gettone"); return; }
        int dir = lv.coin[0] > a ? 1 : -1;
        java.util.function.IntUnaryOperator X = o -> dir > 0 ? A + o : A + 2 - o;
        // dal prato dentro la finta parete: si cade nel pozzo
        place(g, a + 4.5f, G);
        for (int i = 0; i < 300 && feet(g) < S + 9.9f; i++) step(g, cxp(g) > a + 0.6f, false, false, 1);
        step(g, false, false, false, 60);
        ok(Math.abs(feet(g) - (S + 10)) < 0.05f, name + ": dalla finta parete si cade in fondo al pozzo");
        float camMin = 99, camMax = -99;
        int lo = S + 10, up = S + 4;
        int[][] hops = {{X.applyAsInt(1), lo, X.applyAsInt(4), lo}, {X.applyAsInt(4), lo, X.applyAsInt(7), lo}, {X.applyAsInt(10), lo, X.applyAsInt(13), lo}, {X.applyAsInt(13), lo, X.applyAsInt(16), lo},
            {X.applyAsInt(17), lo, X.applyAsInt(18), lo - 3}, {X.applyAsInt(18), lo - 3, X.applyAsInt(16), up}};
        boolean all = true;
        for (int[] h : hops) {
            for (int i = 0; i < 200 && Math.abs(h[0] + 0.5f - cxp(g)) > 0.1f; i++) step(g, h[0] + 0.5f < cxp(g), h[0] + 0.5f > cxp(g), false, 1);
            step(g, false, false, false, 15);
            if (Math.abs(feet(g) - h[1]) > 0.05f) { all = false; System.out.println("  non arriva alla colonna " + h[0]); break; }
            place(g, h[0] + 0.5f, h[1]);
            int[] cmd = find(id, h[0], h[1], h[2], h[3]);
            boolean okh = cmd != null && exec(g, h[2], h[3], cmd[0], cmd[1], cmd[2]);
            camMin = Math.min(camMin, g.camY); camMax = Math.max(camMax, g.camY);
            if (!okh) { all = false; System.out.println("  salto " + h[0] + " -> " + h[2] + (cmd == null ? ": nessun comando ci riesce" : ": fallito")); break; }
        }
        ok(all, name + ": la galleria di sfida si fa salto per salto");
        ok(g.coin == null && g.coinOwned, name + ": in fondo si prende il gettone");
        ok(camMax - camMin < 0.01f, name + ": la camera in grotta resta ferma (" + camMin + ".." + camMax + ")");
        // ritorno per la galleria alta, la mensola e la nicchia
        int x3 = X.applyAsInt(3);
        for (int i = 0; i < 400 && Math.abs(x3 + 0.5f - cxp(g)) > 0.1f; i++) step(g, x3 + 0.5f < cxp(g), x3 + 0.5f > cxp(g), false, 1);
        step(g, false, false, false, 20);
        place(g, x3 + 0.5f, up);
        int[] c1 = find(id, x3, up, a + 1, S + 2);
        boolean ok1 = c1 != null && exec(g, a + 1, S + 2, c1[0], c1[1], c1[2]);
        place(g, a + 1.5f, S + 2);
        int[] c2 = find(id, a + 1, S + 2, a + 2, G);
        boolean ok2 = c2 != null && exec(g, a + 2, G, c2[0], c2[1], c2[2]);
        ok(ok1 && ok2, name + ": dalla galleria alta, per la mensola e la nicchia, si torna sul prato");
    }

    static Game fresh(int id) { Game g = new Game(new MemorySave(), id); g.enemies.clear(); return g; }

    /** Una catena di salti {da x, da piedi, a x, a piedi}, ognuno fatto da fermo con un comando semplice (find/exec). */
    static boolean hops(int id, int[][] hs, String name) {
        Game g = fresh(id);
        place(g, hs[0][0] + 0.5f, hs[0][1]);
        for (int[] h : hs) {
            place(g, h[0] + 0.5f, h[1]);
            int[] cmd = find(id, h[0], h[1], h[2], h[3]);
            if (cmd == null || !exec(g, h[2], h[3], cmd[0], cmd[1], cmd[2])) { System.out.println("  " + name + ": salto " + h[0] + "," + h[1] + " -> " + h[2] + "," + h[3] + (cmd == null ? " impossibile" : " fallito")); return false; }
        }
        return true;
    }

    /** Cima della colonna x: la prima casella piena dall'alto, da riga y0 in giù. */
    static int topOf(Level lv, int x, int y0) { for (int y = y0; y < lv.h; y++) if (lv.solid(x, y)) return y; return -1; }

    public static void main(String[] a) {
        java.util.Set<Integer> designs = new java.util.HashSet<Integer>();
        for (int id = 1; id <= 33; id += 2) {
            Game g0 = fresh(id); Level lv0 = g0.level;
            for (int[] sc : lv0.sections) {
                String name = "livello " + id + " tratto " + sc[0] + "-" + sc[1];
                int sg = lv0.surfaceH - 2, design = sc.length > 3 ? sc[3] : 0;
                ok(designs.add(design), name + ": tratto di un tipo che non compare in altri livelli (" + design + ")");
                // le gemme stanno dove si arriva: sopra un appoggio (fino a due righe), oppure in acqua. Nella catena di molle stanno
                // in cima agli archi dei lanci: le prende chi si fa lanciare (controllo sotto)
                if (design != Level.D_SPRINGS) {
                    int bad = 0;
                    for (float[] s : g0.shards) {
                        int x = (int) s[0], y = (int) s[1];
                        if (x < sc[0] || x > sc[1]) continue;
                        boolean okGem = lv0.water(x, y);
                        for (int d = 1; d <= 2 && !okGem; d++) { char c = lv0.get(x, y + d); if (lv0.solid(x, y + d) || c == Level.CLOUD || c == Level.CRUMBLE || lv0.slope(x, y + d) || c == Level.WATER) okGem = true; }
                        if (!okGem) { bad++; System.out.println("  gemma a mezz'aria in " + x + "," + y); }
                    }
                    ok(bad == 0 || lv0.deep, name + ": nessuna gemma a mezz'aria");      // nella grotta delle radici le gemme sopra i funghi si prendono rimbalzando (CheckField)
                }
                switch (design) {
                    case Level.D_CAVE: cave(id); break;
                    case Level.D_PILLARS: {                             // di colonna in colonna, da fermo (colonne larghe tre ogni cinque)
                        java.util.List<int[]> hs = new java.util.ArrayList<int[]>();
                        int px = sc[0] + 1, py = sg, n = 0;
                        for (int c0 = 3; sc[0] + c0 + 2 < sc[1]; c0 += 5) {
                            int t = topOf(lv0, sc[0] + c0 + 1, 0);
                            hs.add(new int[] {px, py, sc[0] + c0 + 1, t}); px = sc[0] + c0 + 1; py = t; n++;
                        }
                        hs.add(new int[] {px, py, sc[1] + 1, sg});
                        ok(hops(id, hs.toArray(new int[0][]), name), name + ": si passa di colonna in colonna (" + n + " colonne) con salti da fermo");
                        break;
                    }
                    case Level.D_WELL: {                                // giù nel pozzo, poi su di sporgenza in sporgenza fino al poggio
                        int x0 = sc[0], s = lv0.surfaceH, floor = s + 10, plateau = sg - 4;
                        Game g = fresh(id); Body p = g.player;
                        place(g, x0 + 3.5f, sg);
                        int lives = (-g.deaths);
                        for (int f = 0; f < 60 * 4; f++) { g.setInput(false, p.x < x0 + 9, false, false); g.update(1f / 60f); }
                        ok((-g.deaths) == lives && Math.abs(p.y + p.h - floor) < 0.05f, name + ": ci si cala sul fondo del pozzo senza farsi male");
                        int[][] hs = {{x0 + 10, floor, x0 + 13, floor - 4}, {x0 + 13, floor - 4, x0 + 7, floor - 8}, {x0 + 7, floor - 8, x0 + 11, floor - 12}, {x0 + 12, floor - 12, x0 + 15, plateau}};
                        ok(hops(id, hs, name), name + ": dal fondo si risale sporgenza dopo sporgenza fino al poggio");
                        break;
                    }
                    case Level.D_SPRINGS: {                             // si cammina sul fiore e ci si lascia lanciare: di piazzola in piazzola
                        Game g = fresh(id); Body p = g.player;
                        place(g, sc[0] - 2.5f, sg);
                        int gems = left(g, sc[0], sc[1], sg), lives = (-g.deaths);
                        boolean launched = false;
                        for (int f = 0; f < 60 * 8 && p.x < sc[1] + 2; f++) { g.setInput(false, !launched, false, false); g.update(1f / 60f); if (p.vy < -10f) launched = true; if (launched && p.onGround && g.level.get((int) (p.x + p.w / 2), (int) (p.y + p.h + 0.05f)) != Level.SPRING) g.setInput(false, true, false, false); }
                        for (int f = 0; f < 60 * 2 && p.x < sc[1] + 2; f++) { g.setInput(false, true, false, false); g.update(1f / 60f); }
                        int got = gems - left(g, sc[0], sc[1], sg);
                        ok((-g.deaths) == lives && p.x >= sc[1] + 1, name + ": i fiori lanciano di piazzola in piazzola fino al prato senza toccare nulla");
                        ok(got == gems, name + ": le gemme degli archi si prendono da sole (" + got + " su " + gems + ")");
                        break;
                    }
                    default: {
                        float[] r = run(fresh(id), sc[0] - 1.5f, sg, sc[1] + 3, false);
                        ok(r[0] == 1 && r[1] == 0 || lv0.deep, name + ": si attraversa senza morire (" + (int) r[2] + " gemme lungo la strada)");
                        if (design == Level.D_POND) {
                            Game g = fresh(id);
                            int high = left(g, sc[0], sc[1], sg);
                            float[] c = run(g, sc[0] - 1.5f, sg, sc[1] + 3, true);
                            c[2] = high - left(g, sc[0], sc[1], sg);
                            ok(!g.swimming && g.player.y + g.player.h <= sg + 0.05f, name + ": il giro sugli isolotti finisce all'asciutto");
                            ok(c[0] == 1 && c[1] == 0 && c[2] >= high, name + ": saltando sugli isolotti si attraversa all'asciutto e si prendono le " + high + " gemme di sopra (" + (int) c[2] + ")");
                        }
                        if (design == Level.D_CRUMBLE) {                // il ponte crollato si ricostruisce quando si riparte
                            Game g = fresh(id); Body p = g.player;
                            place(g, sc[0] + 4.5f, sg);
                            for (int f = 0; f < 60 * 3; f++) { g.setInput(false, false, false, false); g.update(1f / 60f); g.hp = 3; }
                            int n = 0;
                            for (int x = sc[0]; x <= sc[1]; x++) if (g.level.get(x, sg) == Level.CRUMBLE) n++;
                            int n0 = 0;
                            for (int x = sc[0]; x <= sc[1]; x++) if (lv0.get(x, sg) == Level.CRUMBLE) n0++;
                            ok(n == n0, name + ": chi cade dal ponte riparte col ponte intero (" + n + " su " + n0 + ")");
                        }
                    }
                }
            }
        }
        System.out.println(fails == 0 ? "TUTTO OK" : fails + " controlli falliti");
        System.exit(fails == 0 ? 0 : 1);
    }
}
