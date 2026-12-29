package com.valeriodipaolo.platformgame.core;

/** Una schermata fuori dai livelli (inizio, mappa della storia): stato, posizioni e disegno senza Android, così si guarda anche dal PC (tools/preview/StoryShot). */
public abstract class Board {
    /** Cosa chiede un tocco a chi ospita la schermata. */
    public static final int NOTHING = 0, PLAY = 1, HOME = 2, STORY = 3, FREE = 4, SETTINGS = 5;

    public float w, h, time;

    public void size(float w, float h) { this.w = w; this.h = h; }
    public void step(float dt) { time += dt; }
    public abstract void draw(Painter p);
    /** Un tocco secco. */
    public abstract int tap(float x, float y);
    /** Il dito trascina di dx pixel; lasciandolo va a v pixel al secondo. */
    public void drag(float dx) { }
    public void fling(float v) { }
    /** Il tema che si ha davanti (i fondali vicini si preparano prima). */
    public int near() { return 0; }
    /** Il tasto indietro: false = la schermata non ha niente da chiudere. */
    public boolean back() { return false; }

    // ------------------------------------------------------------------ pezzi comuni

    static void button(Painter p, float x, float y, float w, float h, float s, String t, float size, int color, int ink) {
        p.rect(x + 0.05f * s, y + 0.08f * s, w, h, 0x70000000);
        p.rect(x, y, w, h, 0xFFFFE082);
        p.rect(x + 0.055f * s, y + 0.055f * s, w - 0.11f * s, h - 0.11f * s, color);
        p.rect(x + 0.055f * s, y + 0.055f * s, w - 0.11f * s, (h - 0.11f * s) * 0.42f, 0x1CFFFFFF);
        p.text(t, x + w / 2, y + h / 2 + size * 0.35f * s, size * s, Painter.ALIGN_CENTER, ink);
    }
    static void panel(Painter p, float x, float y, float w, float h, float s) {
        p.rect(x + 0.08f * s, y + 0.12f * s, w, h, 0x80000000);
        p.rect(x, y, w, h, 0xFFFFE082);
        p.rect(x + 0.06f * s, y + 0.06f * s, w - 0.12f * s, h - 0.12f * s, 0xF4102030);
    }
    static boolean in(float px, float py, float x, float y, float w, float h, float m) { return px >= x - m && px <= x + w + m && py >= y - m && py <= y + h + m; }

    /** Il robot in piedi (o in cammino) coi piedi in (x, y), alto t pixel; step = fase del passo, sotto zero = fermo. */
    static void hero(Painter p, float x, float y, float t, float step, boolean left) {
        int img = Img.skin(step < 0f ? Img.HERO_IDLE : Img.runFrame((int) (step * Img.RUN_FRAMES) % Img.RUN_FRAMES), Skin.hero); float k = t * p.aspect(img);
        p.image(Img.SHADOW, x - 0.34f * t, y - 0.09f * t, 0.68f * t, 0.17f * t, false, 0.8f);
        p.image(img, x - k / 2, y - t, k, t, left, 1f);
    }
}
