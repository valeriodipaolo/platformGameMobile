package com.valeriodipaolo.platformgame.core;

/**
 * La pausa, uguale nel 2D e nel 3D: il tasto in alto a destra ferma la partita; la metà bassa dello schermo diventa un pannello, a sinistra le scelte
 * (riprendi, riavvia, esci: le ultime due chiedono conferma), a destra quanto si è trovato in tutto il gioco. Sopra resta la partita ferma.
 * Qui ci sono stato, posizioni e disegno, senza Android; s = pixel per casella (altezza dello schermo / 12). I tocchi arrivano dal thread
 * dell'interfaccia, il disegno da un altro: per questo i campi sono volatile.
 */
public final class Pause {
    public static final int NONE = 0, RESUME = 1, RESTART = 2, EXIT = 3;

    /** La partita è ferma e il pannello è aperto. */
    public volatile boolean open;
    /** Cosa si sta chiedendo di confermare (RESTART, EXIT), o NONE. */
    private volatile int asking;
    /** Il livello è quello giusto per fermarsi? (Non a livello finito, né durante il caricamento.) */
    public volatile boolean allowed = true;
    private volatile int gems, coins, levels;
    /** Dopo aver aperto la domanda i tocchi non valgono per un attimo: un doppio tocco non deve confermare da solo. */
    private long askedAt;
    private static final long WAIT = 350_000_000L;

    // ------------------------------------------------------------------ il tasto

    private static float margin(float sw) { return 0.06f * sw; }
    private static float size(float s) { return 1.3f * s; }
    private static float btnX(float sw, float s) { return sw - margin(sw) - size(s); }
    private static float btnY(float s) { return 0.32f * s; }
    /** Bordo destro di vite e cuori: a sinistra del tasto. */
    public static float hudRight(float sw, float s) { return btnX(sw, s) - 0.4f * s; }

    /** Il tocco è sul tasto? Con un bel margine attorno, perché lo si cerca di fretta. */
    public static boolean onButton(float tx, float ty, float sw, float sh) {
        float s = sh / 12f, m = 0.45f * s;
        return tx > btnX(sw, s) - m * 0.7f && ty < btnY(s) + size(s) + m;
    }

    // ------------------------------------------------------------------ cosa succede toccando

    public void open(Save save) {
        int g = 0, c = 0, n = 0;
        for (int k = 0; k < Levels.GROUPS.length; k++) for (int id : Levels.GROUPS[k]) {
            if (Levels.trial(id)) continue;                              // le prove non fanno parte del gioco
            n++; if (save.has("l" + id + "_gem")) g++; if (save.has("l" + id + "_coin")) c++;
        }
        gems = g; coins = c; levels = n; asking = NONE; open = true;
    }

    /** Un tocco a pannello aperto. Restituisce RESUME, RESTART o EXIT quando c'è da farlo davvero. */
    public int tap(float tx, float ty, float sw, float sh, long now) {
        if (onButton(tx, ty, sw, sh)) { open = false; asking = NONE; return RESUME; }      // il tasto, premuto di nuovo, riprende
        float s = sh / 12f; int k = 0;
        if (tx > x(sw) - 0.3f * s && tx < x(sw) + w(sw, s) + 0.3f * s) for (int i = 1; i <= 3; i++) if (ty > y(i, s) - 0.12f * s && ty < y(i, s) + h(s) + 0.12f * s) k = i;
        if (k == 0) return NONE;
        if (asking == NONE) {
            if (k == RESUME) { open = false; return RESUME; }
            asking = k; askedAt = now;
            return NONE;
        }
        if (now - askedAt < WAIT || k == 1) return NONE;                 // la prima riga è la domanda
        if (k == 2) { int what = asking; asking = NONE; return what; }
        asking = NONE;
        return NONE;
    }

    /** Il tasto indietro del telefono, a pannello aperto: dalla domanda si torna alle scelte, dalle scelte alla partita. */
    public void back() { if (asking != NONE) asking = NONE; else open = false; }

    // ------------------------------------------------------------------ disegno

    private static float x(float sw) { return margin(sw); }
    private static float w(float sw, float s) { return sw / 2 - margin(sw) - 0.7f * s; }
    private static float h(float s) { return 1.45f * s; }
    /** Le tre righe del pannello, da 1 a 3. */
    private static float y(int i, float s) { return (6.55f + 1.72f * (i - 1)) * s; }

    public void draw(Painter p, float sw, float sh) {
        float s = sh / 12f;
        if (open) panel(p, sw, sh, s);
        if (!open && !allowed) return;
        float z = size(s), bx = btnX(sw, s), by = btnY(s), e = 0.05f * s;
        p.rect(bx - e, by - e, z + 2 * e, z + 2 * e, 0xD0FFFFFF);
        p.rect(bx, by, z, z, open ? 0xFF2E7D32 : 0xC0263238);
        if (open) for (int i = 0; i < 12; i++) { float u = i / 12f, l = 0.56f * z * (1f - Math.abs(2f * (i + 0.5f) / 12f - 1f)); p.rect(bx + 0.28f * z, by + (0.2f + 0.6f * u) * z, l, 0.6f * z / 12f + 0.5f, 0xFFFFFFFF); }      // triangolo: riprendi
        else for (int i = 0; i < 2; i++) p.rect(bx + (0.27f + 0.28f * i) * z, by + 0.24f * z, 0.18f * z, 0.52f * z, 0xFFFFFFFF);
    }

    private void panel(Painter p, float sw, float sh, float s) {
        p.rect(0, 0, sw, sh / 2, 0x73081018);
        p.rect(0, sh / 2, sw, sh / 2, 0xF20E1B28);
        p.rect(0, sh / 2, sw, 0.08f * s, 0xFFFFE082);
        p.text("PAUSA", sw / 2, 5.35f * s, 1.15f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        // a sinistra: le scelte, o la domanda
        int ask = asking; float x = x(sw), w = w(sw, s), h = h(s);
        if (ask == NONE) {
            button(p, x, y(1, s), w, h, s, "RIPRENDI", 0xFF2E7D32);
            button(p, x, y(2, s), w, h, s, "RIAVVIA", 0xFF37474F);
            button(p, x, y(3, s), w, h, s, "ESCI", 0xFF37474F);
        } else {
            p.text(ask == RESTART ? "Riavviare il livello?" : "Uscire dal livello?", x, y(1, s) + 0.62f * s, 0.6f * s, Painter.ALIGN_LEFT, 0xFFFFE082);
            p.text(ask == RESTART ? "Si ricomincia dall'inizio." : Story.on ? "Si torna alla mappa: conta solo chi finisce il livello." : "Si torna alla scelta dei livelli.", x, y(1, s) + 1.25f * s, 0.4f * s, Painter.ALIGN_LEFT, 0xFFCFD8DC);
            button(p, x, y(2, s), w, h, s, ask == RESTART ? "S\u00CC, RIAVVIA" : "S\u00CC, ESCI", 0xFFB23B2E);
            button(p, x, y(3, s), w, h, s, "NO", 0xFF37474F);
        }
        // a destra: tutto il gioco
        float rx = sw / 2 + 0.7f * s, rw = sw - margin(sw) - rx, ic = 1.0f * s; int g = gems, c = coins, n = Math.max(1, levels);
        for (int i = 0; i < 2; i++) {
            float yy = y(i + 1, s);
            p.image(i == 0 ? Img.GEM_FULL : Img.COIN, rx, yy + (h - ic) / 2, ic, ic, false, 1f);
            p.text(i == 0 ? "Gemme" : "Gettoni", rx + 1.4f * s, yy + 0.93f * s, 0.58f * s, Painter.ALIGN_LEFT, 0xFFFFFFFF);
            p.text((i == 0 ? g : c) + " / " + n, rx + rw, yy + 0.93f * s, 0.62f * s, Painter.ALIGN_RIGHT, 0xFFFFE082);
        }
        int pc = percent(g, c, n); float yy = y(3, s);
        p.text("Completamento", rx, yy + 0.68f * s, 0.58f * s, Painter.ALIGN_LEFT, 0xFFFFFFFF);
        p.text(pc + "%", rx + rw, yy + 0.68f * s, 0.62f * s, Painter.ALIGN_RIGHT, 0xFFFFE082);
        p.rect(rx, yy + 1.02f * s, rw, 0.3f * s, 0xFF2B3A47);
        p.rect(rx, yy + 1.02f * s, rw * (g + c) / (2f * n), 0.3f * s, 0xFFFFC93C);
    }

    /** Gemme e gettoni valgono uguale; il cento arriva solo quando non manca niente. */
    static int percent(int g, int c, int n) { return (g + c) * 100 / (2 * n); }

    private static void button(Painter p, float x, float y, float w, float h, float s, String t, int color) {
        p.rect(x, y, w, h, 0xFFFFE082);
        p.rect(x + 0.06f * s, y + 0.06f * s, w - 0.12f * s, h - 0.12f * s, color);
        p.text(t, x + w / 2, y + h / 2 + 0.22f * s, 0.62f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
    }
}
