package com.valeriodipaolo.platformgame.core;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * La modalità storia: i livelli si aprono uno dopo l'altro, i gettoni trovati si spendono in abilità. Ha un salvataggio suo (chiavi "s_…"), separato da
 * quello della modalità libera, e si salva solo a fine livello: quello che si è preso in un livello non finito non conta.
 */
public final class Story {
    /** Si sta giocando la storia? E a che punto sono le abilità (0 = non ancora comprata). Le leggono i livelli, attraverso Charge. */
    public static volatile boolean on;
    public static volatile int spin, jump;

    public static final int SPIN = 0, JUMP = 1;
    /** Quanti gettoni costa ogni gradino, abilità per abilità. */
    public static final int[][] COST = {{2, 5, 12}, {3, 8}};
    public static final String[] NAMES = {"Giravolta", "Doppio salto"};
    public static final String[][] WHAT = {
            {"Colpisce chi sta vicino e rompe le casse", "In aria fa anche planare", "Dura il doppio e plana più lontano"},
            {"Solo mentre il primo salto sta salendo", "In qualunque momento, anche cadendo"}};

    /** Per gli strumenti di prova: punti vita in più (rj.hp). */
    private static final int SPARE = Integer.getInteger("rj.hp", 0);
    /** I punti vita con cui si comincia ogni livello, in tutt'e due le modalità: uno, più uno per ogni livello di cui si sono prese tutte le gemme. */
    public static int hearts(Save s) { int n = 1 + SPARE; for (int id : Levels.ORDER) if (s.has("l" + id + "_gem")) n++; return n; }
    public int hearts() { int n = 1; for (int id : Levels.ORDER) if (gem(id)) n++; return n; }

    private final Save s;

    public Story(Save s) { this.s = s; }

    public boolean done(int id) { return s.has("s_l" + id + "_done"); }
    public boolean coin(int id) { return s.has("s_l" + id + "_coin"); }
    public boolean gem(int id) { return s.has("s_l" + id + "_gem"); }

    /** Un livello è aperto quando si è finito quello prima: sono tutti obbligatori, minigiochi compresi. */
    public boolean open(int slot) { return slot <= 0 || Debug.on || done(Levels.ORDER[slot]) || done(Levels.ORDER[slot - 1]); }
    /** Il punto in cui si è arrivati: il primo livello ancora da finire (o l'ultimo di tutti). */
    public int here() {
        for (int i = 0; i < Levels.ORDER.length; i++) if (!done(Levels.ORDER[i])) return i;
        return Levels.ORDER.length - 1;
    }
    public int count() { int n = 0; for (int id : Levels.ORDER) if (done(id)) n++; return n; }

    // ------------------------------------------------------------------ abilità

    private static String key(int what, int level) { return "s_skill" + what + "_" + level; }
    public int level(int what) { int n = 0; while (n < COST[what].length && s.has(key(what, n + 1))) n++; return n; }
    /** I gettoni ancora da spendere. */
    public int purse() {
        int n = 0; for (int id : Levels.ORDER) if (coin(id)) n++;
        for (int w = 0; w < COST.length; w++) for (int i = 0, l = level(w); i < l; i++) if (!s.has("s_free" + w + "_" + (i + 1))) n -= COST[w][i];
        return n;
    }
    /** Si può comprare il gradino successivo? */
    public boolean affordable(int what) { int l = level(what); return l < COST[what].length && (Debug.on || purse() >= COST[what][l]); }
    public boolean buy(int what) {
        if (!affordable(what)) return false;
        int l = level(what) + 1; if (Debug.on) s.set("s_free" + what + "_" + l); s.set(key(what, l)); load(); return true;      // col debug è un regalo: non tocca i gettoni
    }
    /** Solo col debug: si toglie l'ultimo gradino, per provare il gioco senza. */
    public void drop(int what) { int l = level(what); if (l > 0) { s.clear(key(what, l)); s.clear("s_free" + what + "_" + l); load(); } }

    public void load() { spin = level(SPIN); jump = level(JUMP); }

    /** Si ricomincia da zero. */
    public void reset() {
        for (int id : Levels.ORDER) for (String k : new String[] {"_done", "_coin", "_gem"}) s.clear("s_l" + id + k);
        for (int w = 0; w < COST.length; w++) for (int i = 1; i <= COST[w].length; i++) { s.clear(key(w, i)); s.clear("s_free" + w + "_" + i); }
        load();
    }

    // ------------------------------------------------------------------ dentro un livello

    /** Il salvataggio da dare a un livello giocato nella storia: tiene da parte gemma e gettone, e li scrive solo quando il livello è finito. */
    public Save run() {
        return new Save() {
            private final Set<String> found = new LinkedHashSet<String>();
            @Override public synchronized boolean has(String key) { return found.contains(key) || s.has("s_" + key); }
            @Override public synchronized void set(String key) { found.add(key); }
            @Override public synchronized void clear(String key) { found.remove(key); }
            @Override public synchronized void begin() { found.clear(); }
            @Override public synchronized void won(String level) { for (String k : found) s.set("s_" + k); found.clear(); s.set("s_" + level + "_done"); }
        };
    }
}
