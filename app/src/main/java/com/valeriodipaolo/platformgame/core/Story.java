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
    public static final int[][] COST = {{1, 10, 50}, {10, 20}};
    public static final String[] NAMES = {"Giravolta", "Doppio salto"};
    public static final String[][] WHAT = {
            {"Colpisce chi sta vicino e rompe le casse", "In aria fa anche planare", "Dura il doppio e plana più lontano"},
            {"Solo mentre il primo salto sta salendo", "In qualunque momento, anche cadendo"}};

    /** Quello con cui si comincia: tre vite, e tre punti vita per ognuna (rj.hp = punti vita in più, per gli strumenti di prova). */
    public static final int BASE_HP = 3 + Integer.getInteger("rj.hp", 0), BASE_LIVES = 3;
    /** Nei livelli scelti dal menu le vite non finiscono: servono a provare e a giocare liberi. Il limite c'è solo nella storia. */
    public static final int ENDLESS = 1000000;
    /** Cosa si compra con le gemme: più punti vita, più vite, o una vita extra che si consuma. */
    public static final int HEARTS = 0, LIVES = 1, SPARE = 2;

    private final Save s;

    public Story(Save s) {
        this.s = s;
        if (s.num("s_version") < 2) {               // la prima versione regalava le abilità col debug acceso: si ricomprano, i gettoni tornano tutti da spendere
            for (int w = 0; w < COST.length; w++) for (int i = 1; i <= COST[w].length; i++) { s.clear(key(w, i)); s.clear("s_free" + w + "_" + i); }
            s.num("s_version", 2);
        }
    }

    public boolean done(int id) { return s.has("s_l" + id + "_done"); }
    public boolean coin(int id) { return s.has("s_l" + id + "_coin"); }
    public boolean gem(int id) { return s.has("s_l" + id + "_gem"); }

    /** Un livello è aperto quando si sono finiti tutti quelli prima, minigiochi compresi. */
    public boolean open(int slot) { return slot <= here(); }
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
        for (int w = 0; w < COST.length; w++) for (int i = 0, l = level(w); i < l; i++) n -= COST[w][i];
        return n;
    }
    /** Si può comprare il gradino successivo? */
    public boolean affordable(int what) { int l = level(what); return l < COST[what].length && purse() >= COST[what][l]; }
    public boolean buy(int what) { if (!affordable(what)) return false; s.set(key(what, level(what) + 1)); load(); return true; }

    // ------------------------------------------------------------------ gemme

    private int bought(int what) { return s.num(what == HEARTS ? "s_hearts" : "s_lives"); }
    /** Quanto costa l'acquisto numero n (da zero): i punti vita 1, 2, 3, 4…; le vite 2, 2, 4, 6, 10… (ogni volta la somma delle due di prima); le vite extra sempre 1. */
    public static int price(int what, int n) {
        if (what == SPARE) return 1; if (what == HEARTS) return n + 1;
        int a = 2, b = 2; for (int i = 0; i < n; i++) { int c = a + b; a = b; b = c; } return a;
    }
    /** Le gemme dei livelli, ancora da spendere in punti vita e vite. */
    public int gems() {
        int n = 0; for (int id : Levels.ORDER) if (gem(id)) n++;
        for (int w = HEARTS; w <= LIVES; w++) for (int i = 0, k = bought(w); i < k; i++) n -= price(w, i);
        return n;
    }
    /** Le gemme riprese rigiocando un livello di cui si aveva già la gemma: comprano solo vite extra. */
    public int again() { return s.num("s_again"); }
    public int hearts() { return BASE_HP + bought(HEARTS); }
    public int lives() { return BASE_LIVES + bought(LIVES); }
    public int spare() { return s.num("s_spare"); }
    public int next(int what) { return price(what, what == SPARE ? 0 : bought(what)); }
    public boolean reachable(int what) { return (what == SPARE ? again() : gems()) >= next(what); }
    public boolean trade(int what) {
        if (!reachable(what)) return false;
        if (what == SPARE) { s.num("s_again", again() - next(what)); s.num("s_spare", spare() + 1); } else s.num(what == HEARTS ? "s_hearts" : "s_lives", bought(what) + 1);
        return true;
    }

    public void load() { spin = level(SPIN); jump = level(JUMP); }

    /** Si ricomincia da zero. */
    public void reset() {
        for (int id : Levels.ORDER) for (String k : new String[] {"_done", "_coin", "_gem"}) s.clear("s_l" + id + k);
        for (int w = 0; w < COST.length; w++) for (int i = 1; i <= COST[w].length; i++) { s.clear(key(w, i)); s.clear("s_free" + w + "_" + i); }
        for (String k : new String[] {"s_hearts", "s_lives", "s_again", "s_spare"}) s.num(k, 0);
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
            @Override public int num(String key) { return s.num(key); }
            @Override public void num(String key, int value) { s.num(key, value); }
            @Override public int maxHp() { return hearts(); }
            @Override public int maxLives() { return lives(); }
            @Override public int spare() { return Story.this.spare(); }
            @Override public void useSpare() { if (Story.this.spare() > 0) s.num("s_spare", Story.this.spare() - 1); }      // subito: usata è usata, anche se il livello non si finisce
            @Override public synchronized void begin() { found.clear(); }
            @Override public synchronized void won(String level) {
                for (String k : found) { if (k.endsWith("_gem") && s.has("s_" + k)) s.num("s_again", again() + 1); s.set("s_" + k); }
                found.clear(); s.set("s_" + level + "_done");
            }
        };
    }
}
