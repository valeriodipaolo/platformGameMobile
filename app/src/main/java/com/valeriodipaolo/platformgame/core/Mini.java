package com.valeriodipaolo.platformgame.core;

import java.util.Random;

/**
 * Un minigioco 2D: un campo che sta tutto in una schermata (dalla colonna X0 alla X1), il robot con i comandi di sempre e una regola sola.
 * Tre cose sempre distinte: l'obiettivo, che fa superare il livello; le gemme, da raccogliere una per una; il gettone, nascosto in un punto segreto.
 * Sta dentro a Game (che pensa a movimento, colpi, vite, gemma e gettone) al posto di nemici e portone. Prima di cominciare c'è un cartello con
 * le istruzioni: si parte toccando un comando qualunque. Il terreno è una riga più su del solito, così i pulsanti non coprono il robot.
 */
public abstract class Mini {
    /** Il campo va dalla colonna X0 alla X1, su W colonne; il prato è alla riga G e lo schermo ne mostra ROWS in altezza (12 di solito; di più = telecamera più lontana). */
    public final int X0 = 8, X1, W, G, ROWS;
    /** Fin dove si va: gli argini, oppure i bordi dello schermo quando il campo è aperto (niente rialzi che sembrano scalabili e muri che non si vedono). */
    float left, right;
    private boolean open;
    final Game g;
    final Random rnd = new Random();
    /** Cartello delle istruzioni ancora su; da quanto. */
    public boolean waiting = true;
    public float shown;
    /** Tempo di gioco vero (senza cartello). */
    public float clock;

    Mini(Game g) { this(g, 20, 12); }
    Mini(Game g, int wide, int rows) { this.g = g; X1 = X0 + wide; W = X1 + 8; ROWS = rows; G = rows * 3 / 4; left = X0; right = X1; }

    static Mini of(Game g) {
        switch (g.levelNo) {
            case 69: return new MiniHarvest(g);
            case 70: return new MiniCrates(g);
            case 85: return new MiniClimb(g);
            case 89: return new MiniDig(g);
            case 93: return new MiniWorm(g);
            case 97: return new MiniSort(g);
            case 72: return new MiniSwarm(g);
            default: return null;
        }
    }

    /** wall = due argini fino in cima; altrimenti il prato va da un bordo all'altro dello schermo. */
    final Level field(int id, int theme, boolean wall) {
        open = !wall;
        Level l = new Level(W, ROWS);
        l.id = "l" + id; l.theme = theme;
        for (int x = 0; x < W; x++) {
            boolean in = x >= X0 && x < X1;
            for (int y = in || !wall ? G : 0; y < ROWS; y++) l.set(x, y, Level.GROUND);
        }
        l.startX = (X0 + X1) / 2f - 0.3f; l.startY = G - 1.2f; l.flagX = -50; l.flagBaseY = G;
        return l;
    }

    abstract Level level();
    /** Quante gemme ci sono. */
    abstract int goal();
    abstract void step(float dt);
    /** Dietro e davanti al robot, in caselle: x = (colonna - cam) * s. */
    abstract void behind(Painter p, float s, float cam);
    abstract void front(Painter p, float s, float cam);
    abstract String[] rules();
    /** La riga in alto al centro (tempo, ondata) e l'immagine del conto. */
    abstract String status();
    abstract int icon();
    abstract String summary();
    /** Quello che serve in più in alto sullo schermo; il titolo quando il livello non è superato. */
    void hud(Painter p, float sw, float s) { }
    String lostText() { return "PARTITA FINITA"; }
    /** Il robot ha battuto la testa (o girato) contro la cassa in (tx, ty). true = si è rotta. */
    boolean hit(int tx, int ty) { return false; }
    /** Si riparte dopo aver perso una vita. */
    void again() { }
    /** Il salto è corto? */
    boolean hops() { return false; }
    /** Quanto sono ancora in alto le casse che scendono (caselle). */
    float lift() { return 0f; }

    final float cx() { return g.player.x + g.player.w / 2; }
    final void clampPlayer() {
        Body b = g.player;
        if (open) { left = Math.max(0f, g.camX) + 0.15f; right = Math.min(W, g.camX + g.viewW) - 0.15f; }
        if (b.x < left + 0.02f) { b.x = left + 0.02f; b.vx = Math.max(0, b.vx); }
        if (b.x + b.w > right - 0.02f) { b.x = right - 0.02f - b.w; b.vx = Math.min(0, b.vx); }
    }

    /** Il conto dell'obiettivo, accanto a quello delle gemme. */
    static void counter(Painter p, float sw, float s, int img, String text, boolean done, float pulse) {
        float x = 0.06f * sw + 3.35f * s, z = 0.82f * s * pulse, h = z / Math.max(1f, p.aspect(img)), w = h * p.aspect(img);
        p.image(img, x + 0.41f * s - w / 2, 0.73f * s - h / 2, w, h, false, 1f);
        p.text(text, x + 0.95f * s, 0.95f * s, 0.5f * s, Painter.ALIGN_LEFT, done ? 0xFF9CFF8A : 0xFFFFFFFF);
    }

    /** Gemme che cadono e vanno prese col corpo: {x, y, secondi a terra}. */
    final java.util.List<float[]> drops = new java.util.ArrayList<float[]>();
    final void stepDrops(float dt, float fall, float lies) {
        Body b = g.player;
        for (int i = drops.size() - 1; i >= 0; i--) {
            float[] q = drops.get(i);
            if (q[1] < G - 0.45f) q[1] = Math.min(G - 0.45f, q[1] + fall * dt); else if ((q[2] += dt) > lies) { drops.remove(i); continue; }
            if (Math.abs(q[0] - cx()) < 0.8f && q[1] > b.y - 0.4f && q[1] < b.y + b.h + 0.2f) { drops.remove(i); g.fx(q[0], q[1], Game.FX_GEM); g.count(1); }
        }
    }
    final void drawDrops(Painter p, float s, float cam, float lies) {
        for (float[] q : drops) at(p, Img.GEM + (int) (g.time * 9f + q[0] * 3f) % 6, s, cam, q[0], q[1] + (q[2] > 0f ? 0.05f * (float) Math.sin(g.time * 4f + q[0]) : 0f), 0.78f, 0.78f, 0f, false, q[2] > lies - 1.6f && (int) (g.time * 9f) % 2 == 0 ? 0.35f : 1f);
    }

    static void at(Painter p, int img, float s, float cam, float x, float y, float w, float h, float deg, boolean flip, float a) {
        if (a > 0.01f) p.sprite(img, (x - cam) * s, y * s, w * s, h * s, 0.5f, 0.5f, deg, flip, Math.min(1f, a));
    }

    /** Il cartello con le istruzioni. */
    final void panel(Painter p, float sw, float sh) {
        if (!waiting) return;
        float s = sh / 12f, w = 15.5f * s, h = 5.3f * s, x = (sw - w) / 2, y = 2.75f * s;
        int a = (int) (235 * Math.min(1f, shown * 5f));
        p.rect(x - 0.08f * s, y - 0.08f * s, w + 0.16f * s, h + 0.16f * s, a << 24 | 0xFFE082);
        p.rect(x, y, w, h, a << 24 | 0x14283A);
        p.text(Levels.NAMES[g.levelNo], sw / 2, y + 0.98f * s, 0.8f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
        String[] r = rules();
        for (int i = 0; i < r.length; i++) p.text(r[i], sw / 2, y + (1.85f + 0.68f * i) * s, 0.45f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        float k = 0.6f + 0.4f * (float) Math.sin(shown * 5f);
        p.text("Tocca un comando per cominciare", sw / 2, y + h - 0.32f * s, 0.42f * s, Painter.ALIGN_CENTER, (int) (255 * k) << 24 | 0xB9F6CA);
    }
}
