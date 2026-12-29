package com.valeriodipaolo.platformgame.core;

/**
 * La schermata di scelta: un riquadro per ogni tema (paesaggio, nome, quanto si è trovato) con i suoi livelli accanto; si scorre in verticale.
 * Qui ci sono solo posizioni e disegno, senza Android: così si guarda anche dal PC (tools/preview/MenuShot).
 */
public final class MenuBoard {
    /** Quello che il menu deve sapere dei salvataggi. */
    public interface State {
        boolean has(String key);
        /** Il livello ha il selettore NUOVO/VECCHIO? E quale è scelto? */
        boolean two(int id);
        boolean old(int id);
    }

    public static final int NOTHING = 0, LEVEL = 1, VERSION = 2, SKIN = 3, DEBUG = 4, ENERGY = 5, HOME = 6;
    private static final int PER_ROW = 8;
    private static final int[] TINT = {0xFF66BB6A, 0xFFFF9830, 0xFF4FC3F7, 0xFFF48FB1, 0xFFFF6A3D, 0xFFA9B7C6, 0xFF90B4FF, 0xFF4DD0C0, 0xFFE8B45A, 0xFFB0A0C8};

    public float w, h, scroll;

    private float bar() { return h * 0.15f; }
    private float gap() { return h * 0.035f; }
    private float tileH() { return h * 0.205f; }
    private float left() { return w * 0.035f; }
    private float headW() { return w * 0.175f; }
    private float tileW() { return (w - 2 * left() - headW()) / PER_ROW; }
    private static int rows(int g) { return (Levels.GROUPS[g].length + PER_ROW - 1) / PER_ROW; }
    /** Bordo alto del riquadro g, dentro il foglio che scorre. */
    private float top(int g) { float y = bar() + gap() * 0.6f; for (int i = 0; i < g; i++) y += rows(i) * tileH() + gap(); return y; }
    public float maxScroll() { return Math.max(0f, top(Levels.GROUPS.length) + gap() - h); }
    public void clamp() { scroll = Math.max(0f, Math.min(maxScroll(), scroll)); }

    /** Porta in vista il riquadro del livello in quella posizione. */
    public void show(int slot) {
        for (int g = 0, n = 0; g < Levels.GROUPS.length; n += Levels.GROUPS[g++].length)
            if (slot < n + Levels.GROUPS[g].length) { scroll = top(g) - bar() - gap() * 0.6f; clamp(); return; }
    }

    private float skinW() { return w * 0.12f; }
    private float homeW() { return w * 0.09f; }
    private float ctlH() { return h * 0.095f; }
    private float ctlY() { return h * 0.028f; }

    public void draw(Painter p, State st) {
        float s = h / 12f;
        float sw = Math.max(w, h * p.aspect(Img.SKY));
        p.image(Img.SKY, (w - sw) / 2, 0, sw, sw / p.aspect(Img.SKY), false, 1);
        p.rect(0, 0, w, h, 0x99081420);
        for (int g = 0, slot = 0; g < Levels.GROUPS.length; slot += Levels.GROUPS[g++].length) {
            float y = top(g) - scroll, gh = rows(g) * tileH();
            if (y > h || y + gh < bar()) continue;
            group(p, st, g, slot, y, gh, s);
        }
        p.rect(0, 0, w, bar(), 0xFF0A1826);
        p.rect(0, bar(), w, h * 0.004f, 0xFF4FC3F7);
        p.text("ROBO JUMP", w / 2, bar() * 0.68f, 0.95f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        boolean dbg = Debug.on;
        float cy = ctlY(), ch = ctlH(), dx = w - left() - skinW();
        p.rect(left(), cy, homeW(), ch, 0xFF37474F);
        p.text("MENU", left() + homeW() / 2, cy + ch * 0.64f, 0.36f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        float ax = left() + homeW() * 1.12f;
        p.rect(ax, cy, skinW(), ch, 0xFF2E2A50);
        p.text("ASPETTO", ax + skinW() / 2, cy + ch * 0.38f, 0.26f * s, Painter.ALIGN_CENTER, 0xFFB39DDB);
        p.text(Skin.NAMES[Skin.hero], ax + skinW() / 2, cy + ch * 0.82f, 0.34f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        p.rect(dx, cy, skinW(), ch, dbg ? 0xFFFF7043 : 0xFF3A2414);
        p.text(dbg ? "DEBUG ON" : "DEBUG OFF", dx + skinW() / 2, cy + ch * 0.64f, 0.36f * s, Painter.ALIGN_CENTER, dbg ? 0xFF1A0E05 : 0xFFFFCCBC);
        boolean on = !Charge.off;                                    // con o senza energia, per tutti i livelli
        float ex = dx - skinW() * 1.12f;
        p.rect(ex, cy, skinW(), ch, on ? 0xFF1F6B35 : 0xFF7A2A22);
        p.text("ENERGIA", ex + skinW() / 2, cy + ch * 0.38f, 0.26f * s, Painter.ALIGN_CENTER, on ? 0xFFB9F6CA : 0xFFFFCDC4);
        p.text(on ? "ON" : "OFF", ex + skinW() / 2, cy + ch * 0.82f, 0.36f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        float mx = maxScroll();                                      // a destra, dove si è arrivati scorrendo
        if (mx > 0) {
            float a = bar() + gap() * 0.5f, len = h - a - gap() * 0.5f, k = len * (h - bar()) / (h - bar() + mx);
            p.rect(w - left() * 0.45f, a, w * 0.003f, len, 0x40FFFFFF);
            p.rect(w - left() * 0.45f - w * 0.001f, a + (len - k) * scroll / mx, w * 0.005f, k, 0xCCFFFFFF);
        }
    }

    private void group(Painter p, State st, int g, int slot, float y, float gh, float s) {
        float x = left(), hw = headW(), tw = tileW(), th = tileH(), e = h * 0.006f;
        int tint = TINT[g], n = Levels.GROUPS[g].length, gems = 0, coins = 0;
        for (int id : Levels.GROUPS[g]) { if (st.has("l" + id + "_gem")) gems++; if (st.has("l" + id + "_coin")) coins++; }
        p.rect(x - e, y - e, w - 2 * left() + 2 * e, gh + 2 * e, 0xE60C1C2B);
        float v = Math.min(1f, gh / hw / (270f / 480f)), u = Math.min(1f, hw / gh * (270f / 480f));      // il paesaggio riempie la testata senza deformarsi
        p.quad(Img.MENU + g, 0.5f - u / 2, 0.5f - v / 2, 0.5f + u / 2, 0.5f + v / 2, x, y, x + hw, y, gh, 1f);
        p.rect(x, y + gh - 1.55f * s, hw, 1.55f * s, 0x70081420);
        p.rect(x - e, y - e, 2 * e, gh + 2 * e, tint);
        p.text(Levels.GROUP_NAMES[g], x + hw / 2 + e, y + gh - 0.95f * s, 0.62f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        float ic = 0.42f * s, iy = y + gh - 0.62f * s, cx = x + hw / 2 + e;
        p.image(Img.GEM_FULL, cx - 1.75f * s, iy, ic, ic, false, 1f);
        p.text(gems + "/" + n, cx - 1.25f * s, iy + ic * 0.82f, 0.38f * s, Painter.ALIGN_LEFT, 0xFFE0F7FA);
        p.image(Img.COIN, cx + 0.25f * s, iy, ic, ic, false, 1f);
        p.text(coins + "/" + n, cx + 0.75f * s, iy + ic * 0.82f, 0.38f * s, Painter.ALIGN_LEFT, 0xFFFFF3C4);
        for (int i = 0; i < n; i++) {
            int id = Levels.GROUPS[g][i];
            float bx = x + hw + (i % PER_ROW) * tw + 2 * e, by = y + (i / PER_ROW) * th + e, bw = tw - 2 * e, bh = th - 2 * e, mid = bx + bw / 2;
            boolean two = st.two(id), mini = Levels.mini(id);
            p.rect(bx, by, bw, bh, mini ? 0xFF43275F : 0xFF183449);
            p.rect(bx, by, bw, 0.07f * s, tint);
            p.text(Integer.toString(slot + i + 1), bx + 0.16f * s, by + 0.86f * s, 0.78f * s, Painter.ALIGN_LEFT, 0xFFFFFFFF);
            p.text(Levels.is3D(id) ? "3D" : "2D", bx + bw - 0.16f * s, by + 0.44f * s, 0.27f * s, Painter.ALIGN_RIGHT, Levels.is3D(id) ? 0xFFFFD27A : 0xFF9FD8FF);
            float gi = 0.36f * s;
            p.image(Img.GEM_FULL, bx + bw - 0.16f * s - 2 * gi - 0.06f * s, by + 0.56f * s, gi, gi, false, st.has("l" + id + "_gem") ? 1f : 0.2f);
            p.image(Img.COIN, bx + bw - 0.16f * s - gi, by + 0.56f * s, gi, gi, false, st.has("l" + id + "_coin") ? 1f : 0.2f);
            String[] nm = split(Levels.NAMES[id].replace(" (3D)", ""));
            float ty = by + (two || mini ? 1.22f : nm[1] == null ? 1.62f : 1.42f) * s, ts = two || mini ? 0.27f : 0.31f;
            p.text(nm[0], mid, ty, ts * s, Painter.ALIGN_CENTER, 0xFFD5ECFA);
            if (nm[1] != null) p.text(nm[1], mid, ty + (two || mini ? 0.3f : 0.38f) * s, ts * s, Painter.ALIGN_CENTER, 0xFFD5ECFA);
            if (mini) {                                             // la targhetta dei minigiochi
                float vh = bh * 0.24f;
                p.rect(bx + bw * 0.05f, by + bh - vh - e, bw * 0.9f, vh, 0xFFFFC93C);
                p.text("MINIGIOCO", mid, by + bh - vh * 0.27f - e, 0.3f * s, Painter.ALIGN_CENTER, 0xFF3A1D55);
            }
            if (two) {                                              // tocco sulla targhetta = cambia versione, non avvia
                boolean old = st.old(id);
                float vh = bh * 0.24f;
                p.rect(bx + bw * 0.08f, by + bh - vh - e, bw * 0.84f, vh, old ? 0xFF6D6D6D : 0xFF43A047);
                p.text(old ? "VECCHIO" : "NUOVO", mid, by + bh - vh * 0.27f - e, 0.3f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
            }
        }
    }

    /** Un nome lungo va su due righe, spezzato dove le due metà si somigliano di più. */
    static String[] split(String n) {
        if (n.length() <= 13) return new String[] {n, null};
        int best = -1;
        for (int i = 0; i < n.length(); i++) if (n.charAt(i) == ' ' && (best < 0 || Math.abs(2 * i - n.length()) < Math.abs(2 * best - n.length()))) best = i;
        return best < 0 ? new String[] {n, null} : new String[] {n.substring(0, best), n.substring(best + 1)};
    }

    /** Cosa c'è sotto il dito: {NOTHING} | {LEVEL o VERSION, posizione} | {SKIN} | {DEBUG}. */
    public int[] at(float px, float py, State st) {
        if (py < bar()) {
            if (px <= left() + homeW() * 1.06f) return new int[] {HOME, 0};
            if (px <= left() + homeW() * 1.12f + skinW() * 1.1f) return new int[] {SKIN, 0};
            if (px >= w - left() - skinW() * 1.06f) return new int[] {DEBUG, 0};
            if (px >= w - left() - skinW() * 2.2f) return new int[] {ENERGY, 0};
            return new int[] {NOTHING, 0};
        }
        for (int g = 0, slot = 0; g < Levels.GROUPS.length; slot += Levels.GROUPS[g++].length) {
            float y = top(g) - scroll, gx = px - left() - headW();
            if (py < y || py >= y + rows(g) * tileH() || gx < 0) continue;
            int c = (int) (gx / tileW()), row = (int) ((py - y) / tileH()), i = row * PER_ROW + c;
            if (c >= PER_ROW || i >= Levels.GROUPS[g].length) continue;
            boolean badge = st.two(Levels.GROUPS[g][i]) && py - y - row * tileH() > tileH() * 0.7f;
            return new int[] {badge ? VERSION : LEVEL, slot + i};
        }
        return new int[] {NOTHING, 0};
    }
}
