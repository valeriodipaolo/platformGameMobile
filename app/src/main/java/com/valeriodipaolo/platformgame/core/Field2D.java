package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Il disegno della campagna d'estate 2D (Level.field): il terreno è una superficie continua, con la cotica d'erba che segue colline e pendii, la
 * terra coi sassi, le tane scavate dentro; attorno alberi, passerelle, mulino, fiumi e nemici da cartone animato. Le regole stanno in Game.
 */
public final class Field2D {
    private Field2D() {}

    /** Cose disegnate (Level.decor): {tipo, x, y, ...}. y = quota del piede (o del punto d'attacco, per ciò che pende). */
    public static final int THING = 20, OAK = 21, MILL = 22, HIVE = 23, RAY = 24, POST = 25, LINE = 26;
    /** Piani dei disegni: dietro al terreno, davanti al terreno ma dietro al robot, davanti a tutto. */
    public static final int BACK = 0, MIDDLE = 1, FRONT = 2;
    /** Aspetto delle passerelle (Level.decks) e dei massi mobili (ultimo numero di Level.movers). */
    public static final int LOG = 0, PLANK = 1, BOUGH = 2 /* il ramo viene da destra */, BOUGH_R = 3 /* da sinistra */, RAFT = 0, BASKET = 1, CRADLE = 2;

    private static final int DAWN = 0, NOON = 1, DUSK = 2;
    private static final float BAND_UP = 56f / 96f, BAND_H = 176f / 96f;

    private static float hash(int a, int b) { float h = (float) Math.sin(a * 127.1f + b * 311.7f) * 43758.547f; return h - (float) Math.floor(h); }

    // ------------------------------------------------------------------ il terreno: per ogni colonna i suoi tratti di terra piena

    /** Un tratto di terra in una colonna: da dove a dove (righe), la superficie smussata in cinque punti, se sopra ha altra terra (pavimento di una tana). */
    private static final class Run { int r0, r1; char slope; final float[] h = new float[5]; boolean den, roof; }

    /** La foglia a molla sta piantata nel prato: attorno la terra continua. */
    private static boolean earth(Level lv, int x, int y) { char c = lv.get(x, y); return c == Level.GROUND || c == Level.SPRING; }

    /** Da che quota comincia a scurire la terra, colonna per colonna: una media larga, così accanto ai gradoni non resta una riga verticale. */
    private static float[] deep;

    private static Level cached;
    private static Run[][] runs;

    private static void survey(Level lv) {
        if (cached == lv) return;
        Run[][] a = new Run[lv.w][];
        for (int x = 0; x < lv.w; x++) {
            List<Run> l = new ArrayList<Run>();
            for (int y = 0; y < lv.h; y++) {
                boolean s = lv.slope(x, y);
                if (!s && !earth(lv, x, y)) continue;
                Run r = new Run(); r.r0 = y; r.slope = s ? lv.get(x, y) : 0; r.den = !l.isEmpty() || dark(lv, x, y - 2);
                y++;
                while (y < lv.h && earth(lv, x, y)) y++;
                r.r1 = y; r.roof = y < lv.h; l.add(r);
                y--;
            }
            a[x] = l.toArray(new Run[0]);
        }
        for (int x = 0; x < lv.w; x++) for (Run r : a[x]) for (int i = 0; i < 5; i++) {
            float f = i / 4f, y0 = raw(lv, r, x, f), sum = 0f;
            for (int k = -3; k <= 3; k++) { float v = near(lv, a, x + f + k * 0.21f, y0); sum += v == v ? v : y0; }
            r.h[i] = sum / 7f;
        }
        deep = new float[lv.w];
        for (int x = 0; x < lv.w; x++) {
            float own = a[x].length > 0 ? a[x][0].h[2] : lv.h, sum = 0f, n = 0f;
            for (int k = -5; k <= 5; k++) { int c = Math.max(0, Math.min(lv.w - 1, x + k)); float q = 6f - Math.abs(k), v = a[c].length > 0 ? Math.min(a[c][0].h[2], own + 9f) : own; sum += q * Math.max(v, own - 9f); n += q; }
            deep[x] = sum / n;
        }
        runs = a; cached = lv;
    }

    private static float raw(Level lv, Run r, int x, float f) { return r.slope == 0 ? r.r0 : lv.slopeTop(x, r.r0, x + f); }

    /** La superficie che prosegue quella di quota y0, al punto x; NaN se lì il terreno s'interrompe o fa un salto. */
    private static float near(Level lv, Run[][] a, float x, float y0) {
        int c = (int) Math.floor(x);
        if (c < 0 || c >= lv.w) return Float.NaN;
        for (Run r : a[c]) { float v = raw(lv, r, c, x - c); if (Math.abs(v - y0) < 0.72f) return v; }
        return Float.NaN;
    }

    private static int band(Level lv) { return lv.hour; }

    private static void strip(Painter p, int img, int x, int i, float ya, float yb, float up, float h, float cam, float s, float alpha) {
        float u = (x & 7) / 8f + i / 32f, x0 = Math.round((x + i / 4f - cam) * s), x1 = Math.round((x + (i + 1) / 4f - cam) * s);
        p.quad(img, u, 0f, u + 1 / 32f, 1f, x0, Math.round((ya - up) * s), x1, Math.round((yb - up) * s), Math.round(h * s) + 1, alpha);
    }

    /** Un riquadro di trama ancorata al mondo (otto caselle per otto), da y0 a y1 nella colonna x, tra i quarti i0 e i1. */
    private static void fill(Painter p, int img, int x, int i0, int i1, float y0, float y1, float cam, float s, float alpha) {
        float xa = Math.round((x + i0 / 4f - cam) * s), xb = Math.round((x + i1 / 4f - cam) * s), u0 = (x & 7) / 8f + i0 / 32f, u1 = (x & 7) / 8f + i1 / 32f;
        while (y0 < y1 - 0.001f) {
            float k = (float) Math.floor(y0 / 8f + 0.0001f), e = Math.min(y1, (k + 1) * 8f), pa = Math.round(y0 * s), pb = Math.round(e * s);
            if (pb > pa) p.quad(img, u0, Math.max(0f, y0 / 8f - k), u1, Math.min(1f, e / 8f - k), xa, pa, xb, pa, pb - pa, alpha);
            y0 = e;
        }
    }

    private static void ground(Level lv, Painter p, float cam, float s, int x0, int x1, float top, float bot) {
        for (int[] d : lv.darkRects) for (int x = Math.max(d[0], x0); x <= Math.min(d[2], x1); x++) {               // le tane: fondo scuro, che all'imbocco sfuma
            float l = d[4] == 0 ? 99f : x - d[0], q = d[5] == 0 ? 99f : d[2] - x;
            if (d.length > 6) {                                                          // pozzo aperto in cima: il buio comincia piano
                for (int j = 0; j < 8; j++) { float y = d[1] + j * 0.25f; if (y > top - 1 && y < bot) fill(p, Img.F2_DEN, x, 0, 4, y, y + 0.25f, cam, s, (j + 0.5f) / 8f); }
                fill(p, Img.F2_DEN, x, 0, 4, Math.max(top, d[1] + 2), Math.min(bot, d[3] + 1), cam, s, 1f);
            } else if (l >= 2f && q >= 2f) fill(p, Img.F2_DEN, x, 0, 4, Math.max(top, d[1]), Math.min(bot, d[3] + 1), cam, s, 1f);
            else for (int i = 0; i < 4; i++) fill(p, Img.F2_DEN, x, i, i + 1, Math.max(top, d[1]), Math.min(bot, d[3] + 1), cam, s, Math.min(1f, Math.min(l + (i + 0.5f) / 4f, q + (3.5f - i) / 4f) / 2f));
        }
        for (int x = x0; x <= x1; x++) for (Run r : runs[x]) {
            float lo = Math.min(bot, r.r1), hi = Math.min(r.h[0], r.h[4]);
            if (lo < top || hi > bot + 1) continue;
            boolean flat = Math.abs(r.h[0] - r.h[2]) < 0.01f && Math.abs(r.h[4] - r.h[2]) < 0.01f && Math.abs(r.h[1] - r.h[2]) < 0.01f && Math.abs(r.h[3] - r.h[2]) < 0.01f;
            for (int i = 0; i < 4; i += flat ? 4 : 1) {
                float yt = flat ? r.h[0] : Math.max(r.h[i], r.h[i + 1]) + 0.05f;
                fill(p, Img.F2_SOIL, x, i, flat ? 4 : i + 1, Math.max(yt, top), lo, cam, s, 1f);
                if (!flat && r.den) {                                                    // nelle tane l'orlo è sottile: sotto, una fetta di terra inclinata copre gli scalini
                    float xa = Math.round((x + i / 4f - cam) * s), xb = Math.round((x + (i + 1) / 4f - cam) * s), u = (x & 7) / 8f + i / 32f, v = (r.h[i] / 8f) % 1f, q = Math.max(0f, Math.min(0.9f, (r.h[i] - deep[x]) / 6f));
                    if (v > 0.93f) v = 0.93f;
                    p.quad(Img.F2_SOIL, u, v, u + 1 / 32f, v + 0.05f, xa, Math.round(r.h[i] * s), xb, Math.round(r.h[i + 1] * s), 0.4f * s, 1f);
                    p.quad(Img.F2_SHADE, 0f, q, 1f, q + 0.08f, xa, Math.round(r.h[i] * s), xb, Math.round(r.h[i + 1] * s), 0.4f * s, 1f);
                }
            }
            float g = Math.max(r.h[0], r.h[4]), d0 = deep[x], xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s);      // più giù, più scuro
            if (r.den && !flat) for (int i = 0; i < 4; i++) {                                // pavimento in pendenza di una tana: l'ombra segue il pendio a quarti di casella
                float b = Math.max(r.h[i], r.h[i + 1]) + 0.14f, q = Math.max(0f, Math.min(0.9f, (b - deep[x]) / 6f)), ia = Math.round((x + i / 4f - cam) * s), ib = Math.round((x + (i + 1) / 4f - cam) * s);
                if (b < g) p.quad(Img.F2_SHADE, 0f, q, 1f, q + 0.08f, ia, Math.round(b * s), ib, Math.round(b * s), Math.round(g * s) - Math.round(b * s), 1f);
            }
            if (g < bot && r.r1 - g > 1f) {
                float b = Math.max(g, d0), e = Math.min(lo, Math.max(b, d0 + 6f));
                if (b < e) p.quad(Img.F2_SHADE, 0f, Math.min(0.99f, (b - d0) / 6f), 1f, Math.min(1f, (e - d0) / 6f), xa, Math.round(b * s), xb, Math.round(b * s), Math.round(e * s) - Math.round(b * s), 1f);
                if (lo > e) p.rect(xa, Math.round(e * s), xb - xa, Math.round(lo * s) - Math.round(e * s), 0x962A1408);
            }
        }
        for (int x = x0; x <= x1; x++) for (Run r : runs[x]) {                                                          // fianchi e soffitti
            for (int y = Math.max(r.r0 + (r.slope != 0 ? 1 : 0), (int) top); y < Math.min(r.r1, bot + 1); y++) {
                float ya = Math.round((y == r.r0 ? r.h[0] + 0.12f : y) * s), yb = Math.round((y + 1) * s), w = Math.round(0.667f * s);
                if (yb <= ya) continue;
                if (!lv.ground(x - 1, y) || lv.get(x - 1, y) == Level.UNDER) p.cell(Img.F2_SIDE, 0, y & 3, 1, 4, Math.round((x - cam) * s) - 0.417f * s, ya, w, yb - ya, false);
                if (!lv.ground(x + 1, y) || lv.get(x + 1, y) == Level.UNDER) p.cell(Img.F2_SIDE, 0, (y + 2) & 3, 1, 4, Math.round((x + 1 - cam) * s) - 0.25f * s, ya, w, yb - ya, true);
            }
            if (r.roof && lv.get(x, r.r1) != Level.CRUMBLE) p.quad(Img.F2_CEIL, (x & 7) / 8f, 0f, (x & 7) / 8f + 0.125f, 1f, Math.round((x - cam) * s), Math.round((r.r1 - 0.36f) * s), Math.round((x + 1 - cam) * s), Math.round((r.r1 - 0.36f) * s), 1.25f * s, 1f);
        }
        for (int x = x0; x <= x1; x++) for (Run r : runs[x]) {                                                          // cotica d'erba, o terra battuta nelle tane
            float hi = Math.min(r.h[0], r.h[4]);
            if (hi > bot + 1 || hi < top - 2) continue;
            for (int i = 0; i < 4; i++) strip(p, r.den ? Img.F2_BAND + 3 : Img.F2_BAND + band(lv), x, i, r.h[i], r.h[i + 1], BAND_UP, BAND_H, cam, s, 1f);
            if (r.den) continue;
            int cap = Img.F2_CAP + band(lv);
            if (near(lv, runs, x - 0.05f, r.h[0]) != near(lv, runs, x - 0.05f, r.h[0]) && x > 0 && !lv.solid(x - 1, r.r0)) p.image(cap, (x - cam - 58f / 96f) * s, (r.h[0] - BAND_UP) * s, 140f / 96f * s, BAND_H * s, false, 1f);
            if (near(lv, runs, x + 1.05f, r.h[4]) != near(lv, runs, x + 1.05f, r.h[4]) && x < lv.w - 1 && !lv.solid(x + 1, r.r0)) p.image(cap, (x + 1 - cam - 82f / 96f) * s, (r.h[4] - BAND_UP) * s, 140f / 96f * s, BAND_H * s, true, 1f);
        }
    }

    // ------------------------------------------------------------------ fondali

    static void backdrop(Game g, Painter p, float s, float sw, float sh) {
        Level lv = g.level;
        float up = lv.h - 12f - g.camY, cam = g.camX;
        p.image(Img.F2_SKY + lv.hour, 0, 0, sw, sh, false, 1f);
        Renderer.layer(p, Img.F2_CLOUDS, (cam * 0.03f + g.time * 0.10f) * s, (0.1f + up * 0.05f) * s, 5.6f * s, sw);
        Renderer.layer(p, Img.F2_FAR, cam * s * 0.06f, (3.0f + Math.min(3.4f, up * 0.10f)) * s, 6f * s, sw);
        if (lv.hour == DUSK) p.rect(0, 0, sw, sh, 0x38FFA25C);
        float ym = 4.2f + Math.min(5.2f, up * 0.17f), yn = 6.2f + Math.min(7.5f, up * 0.30f);
        Renderer.layer(p, Img.F2_MID, cam * s * 0.15f, ym * s, 7.2f * s, sw);
        if (ym + 7.1f < 12f) p.rect(0, (ym + 7.1f) * s, sw, sh, 0xFF62A03A);
        if (yn < 12f) Renderer.layer(p, Img.F2_NEAR, cam * s * 0.32f, yn * s, 6.5f * s, sw);
        if (yn + 6.4f < 12f) p.rect(0, (yn + 6.4f) * s, sw, sh, 0xFF679C68);
        p.rect(0, 0, sw, sh, lv.hour == DUSK ? 0x30FF8A48 : lv.hour == NOON ? 0x22FFF0B8 : 0x26E4F6FF);             // aria: il fondo sta indietro, il gioco davanti
    }

    /** Il muro di cinta col portone: dietro non si vede niente. */
    static void wall(Game g, Painter p, float s, float sw) {
        Level lv = g.level;
        float x0 = lv.flagX - 3.2f - g.camX;
        if (x0 > sw / s) return;
        int top = (int) Math.floor(g.camY) - 1;
        for (int ty = top / 8 * 8 - 8; ty < Math.min(lv.flagBaseY + 1, top + 16); ty += 8) for (int k = 0; k < 6; k++) {
            float x = x0 + k * 8f;
            if (x > sw / s || ty + 8 < top) continue;
            p.image(Img.F2_WALL, Math.round(x * s), Math.round(ty * s), Math.round((x + 8f) * s) - Math.round(x * s), Math.round((ty + 8f) * s) - Math.round(ty * s), false, 1f);
        }
        for (int i = 0; i < 5; i++) p.rect(x0 * s + i * 0.10f * s, (top - 1) * s, 0.10f * s, 16f * s, (0x60 - i * 0x12) << 24 | 0x2A2016);      // lo spigolo in ombra
    }

    // ------------------------------------------------------------------ cose

    private static void thing(Painter p, Game g, float[] d, float s) {
        float x = d[1] - g.camX, w = d[4], h = w / p.aspect((int) d[3]), sway = d.length > 7 ? d[7] : 0f;
        if (x + w < -1 || x - w > g.viewW + 1) return;
        float a = sway == 0f ? 0f : sway * ((float) Math.sin(g.time * 1.5f + d[1] * 0.7f) + 0.5f * (float) Math.sin(g.time * 2.7f + d[1] * 1.9f));
        p.sprite((int) d[3], x * s, (d[2] + 0.07f) * s, w * s, h * s, 0.5f, 1f, a, d[5] != 0f, 1f);
    }

    private static void layer(Game g, Painter p, float s, int which) {
        float t = g.time;
        for (float[] d : g.level.decor) {
            int k = (int) d[0];
            if ((k == THING ? (int) d[6] : k == POST ? BACK : k == RAY ? FRONT : BACK) != which) continue;
            float x = d[1] - g.camX;
            if (k == THING) { thing(p, g, d, s); continue; }
            if (x < -9 || x > g.viewW + 9) continue;
            if (k == OAK) {
                float q = d[3], tw = 4.9f * q, th = tw * 860f / 470f;
                p.image(Img.F2_TRUNK, (x - tw / 2) * s, (d[2] + 0.42f - th) * s, tw * s, th * s, d[4] != 0f, 1f);
                float cy = d[2] - th * 0.86f;
                for (int i = 0; i < 4; i++) {
                    float dx = new float[] {-3.0f, 3.1f, 0.1f, 0f}[i] * q, dy = new float[] {0.2f, 0.6f, -1.6f, 0.9f}[i] * q, w = new float[] {5.6f, 5.4f, 8.6f, 6.4f}[i] * q;
                    int img = i == 2 ? Img.F2_CROWN : Img.F2_CROWN + 1;
                    p.sprite(img, (x + dx) * s, (cy + dy) * s, w * s, w / p.aspect(img) * s, 0.5f, 0.6f, 1.1f * (float) Math.sin(t * 0.8f + i * 1.3f + d[1]), i == 1 || d[4] != 0f, 1f);
                }
            } else if (k == MILL) {
                float q = d[3], w = 5.8f * q, h = w * 900f / 560f, hx = x, hy = d[2] - h * 0.80f;
                p.image(Img.F2_MILL, (x - w / 2) * s, (d[2] + 0.1f - h) * s, w * s, h * s, false, 1f);
                for (int i = 0; i < 4; i++) p.sprite(Img.F2_SAIL, hx * s, hy * s, 1.55f * d[4] / 5.8f * s, d[4] * s, 0.5f, 1f, (float) Math.toDegrees(d[5] * t) + 90f * i + 90f, false, 1f);
                p.image(Img.F2_HUB, (hx - 0.55f) * s, (hy - 0.55f) * s, 1.1f * s, 1.1f * s, false, 1f);
            } else if (k == LINE) rope(p, x, Math.max(d[2], g.camY - 1f), x, d[3], s);
            else if (k == HIVE) p.sprite(Img.F2_HIVE, x * s, d[2] * s, 1.5f * s, 1.5f * 230f / 170f * s, 0.5f, 0f, 2.5f * (float) Math.sin(t * 1.1f + d[1]), false, 1f);
            else if (k == RAY) p.image(Img.F2_RAY, (x - 1.5f) * s, d[2] * s, 5f * s, d[3] * s, false, 0.75f + 0.25f * (float) Math.sin(t * 0.7f + d[1]));
            else if (k == POST) for (float y = d[2]; y < d[3]; y += 4f) p.quad(Img.F2_POST, 0f, 0f, 1f, Math.min(1f, (d[3] - y) / 4f), Math.round((x - 0.28f) * s), Math.round(y * s), Math.round((x + 0.28f) * s), Math.round(y * s), Math.min(4f, d[3] - y) * s + 1f, 1f);
        }
    }

    static boolean dark(Level lv, int x, int y) { for (int[] d : lv.darkRects) if (x >= d[0] && x <= d[2] && y >= d[1] && y <= d[3]) return true; return false; }

    private static void rope(Painter p, float x0, float y0, float x1, float y1, float s) {
        float dx = x1 - x0, dy = y1 - y0, l = (float) Math.sqrt(dx * dx + dy * dy), a = (float) Math.toDegrees(Math.atan2(-dx, dy));
        for (float q = 0; q < l; q += 1.5f) { float e = Math.min(1.5f, l - q); p.sprite(Img.F2_ROPE, (x0 + dx * q / l) * s, (y0 + dy * q / l) * s, 0.25f * s, e * s + 1f, 0.5f, 0f, a, false, 1f); }
    }

    // ------------------------------------------------------------------ il mondo

    static void world(Game g, Painter p, float s, float sw, float sh) {
        Level lv = g.level;
        survey(lv);
        float cam = g.camX, t = g.time, top = g.camY - 1f, bot = g.camY + 13f;
        int x0 = Math.max(0, (int) Math.floor(cam) - 1), x1 = Math.min(lv.w - 1, (int) Math.floor(cam + g.viewW) + 1);
        layer(g, p, s, BACK);
        for (float[] r : lv.ropes) if (r[0] > cam - 8 && r[0] < cam + g.viewW + 8) {
            float a = Game.ropeAngle(r, t), kx = r[0] + r[2] * (float) Math.sin(a), ky = r[1] + r[2] * (float) Math.cos(a);
            rope(p, r[0] - cam, r[1], kx - cam, ky, s);
            p.sprite(Img.F2_KNOB, (kx - cam) * s, ky * s, 0.95f * s, 1.03f * s, 0.5f, 0.5f, (float) Math.toDegrees(-a), false, 1f);
        }
        for (int y = Math.max(0, (int) top); y < Math.min(lv.h, bot + 1); y++) for (int x = x0; x <= x1; x++) if (lv.get(x, y) == Level.SPRING) {      // foglia a molla: la spirale sta sottoterra e scatta fuori
            float k = x == g.springTx && y == g.springTy && g.springAge < 0.5f ? g.springAge / 0.5f : -1f, w = 2.3f, h = w * 150f / 200f;
            float out = 0.98f + (k < 0f ? 0.03f * (float) Math.sin(t * 2f + x) : 0.95f * (float) Math.sin(Math.PI * Math.min(1f, k * 1.25f)) * (1f - 0.4f * k));
            p.image(k >= 0f && k < 0.12f ? Img.F2_SPRING + 1 : Img.F2_SPRING, (x + 0.5f - w / 2 - cam) * s, (y - out) * s, w * s, h * s, false, 1f);
        }
        ground(lv, p, cam, s, x0, x1, top, bot);
        for (int[] d : lv.decks) {                                                       // passerelle: due testate e il corpo in mezzo
            if (d[0] + d[2] < cam - 1 || d[0] > cam + g.viewW + 1 || d[1] < top - 2 || d[1] > bot + 1) continue;
            int img = d[3] == PLANK ? Img.F2_PLANK : d[3] >= BOUGH ? Img.F2_BOUGH : Img.F2_LOG;
            for (int i = 0; i < d[2]; i++) {
                int c = i == 0 ? 0 : i == d[2] - 1 ? 3 : 1 + (i & 1);
                float xa = Math.round((d[0] + i - cam) * s), xb = Math.round((d[0] + i + 1 - cam) * s);
                boolean fl = d[3] == BOUGH_R; if (fl) c = i == 0 ? 3 : i == d[2] - 1 ? 0 : 1 + (i & 1);
                p.cell(img, c, 0, 4, 1, xa, (d[1] - 34f / 96f) * s, xb - xa, 1.5f * s, fl);
            }
        }
        for (int y = Math.max(0, (int) top); y < Math.min(lv.h, bot + 1); y++) for (int x = x0; x <= x1; x++) {
            char c = lv.get(x, y);
            float xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s), ya = Math.round(y * s), yb = Math.round((y + 1) * s);
            if (c == Level.STONE) p.cell(Img.F2_DRYWALL, x & 3, y & 1, 4, 2, xa, ya, xb - xa, yb - ya, false);
            else if (c == Level.BONUS || c == Level.STEEL || c == Level.USED) {
                float off = x == g.bumpTx && y == g.bumpTy ? -(float) Math.sin(Math.PI * g.bumpAge / Game.BUMP_TIME) * 0.3f * s : 0f;
                p.image(c == Level.BONUS ? Img.CRATE2 : c == Level.STEEL ? Img.CRATE2_STEEL : Img.CRATE2_USED, xa, ya + off, xb - xa, yb - ya, false, 1f);
            } else if (c == Level.CRUMBLE && dark(lv, x, y)) {                             // nelle tane: assi marce che cedono
                float age = g.crumbleAge(x, y), k = age < 0 ? 0f : age / Game.CRUMBLE_DELAY;
                p.cell(Img.F2_PLANK, x & 3, 0, 4, 1, xa + 0.05f * k * (float) Math.sin(t * 90f) * s, ya + (0.12f * k - 34f / 96f) * s, xb - xa, 1.5f * s, false);
            } else if (c == Level.CRUMBLE) {                                               // ninfea: chi ci sale la fa affondare
                float age = g.crumbleAge(x, y), k = age < 0 ? 0f : age / Game.CRUMBLE_DELAY, bob = 0.04f * (float) Math.sin(t * 1.7f + x * 1.3f);
                p.image(Img.F2_LILY, xa - 0.12f * s, ya + (0.02f + bob + 0.35f * k * k - 0.12f) * s, 1.25f * s, 0.87f * s, (x & 1) == 1, 1f - 0.4f * k);
                if ((x * 7 + y) % 3 == 0) p.image(Img.F2_LOTUS, xa + 0.45f * s, ya + (bob + 0.35f * k * k - 0.42f) * s, 0.5f * s, 0.42f * s, false, 1f - 0.4f * k);
            }
        }
        layer(g, p, s, MIDDLE);
        for (int i = 0; i < lv.movers.size(); i++) {
            float[] m = lv.movers.get(i);
            float x = g.moverPos[i * 2] - cam, y = g.moverPos[i * 2 + 1], w = m[3];
            int skin = (int) m[8];
            if (x > g.viewW + 2 || x + w < -2) continue;
            if (skin == RAFT) p.image(Img.F2_RAFT, x * s, (y - 40f / 96f * w / 4f) * s, w * s, w * 150f / 384f * s, false, 1f);
            else {
                float k = w / 2.96f, hk = skin == BASKET ? m[9] : 0f;
                if (skin == BASKET) rope(p, x + w / 2, hk, x + w / 2, y - 2.45f * k, s);
                p.image(Img.F2_BASKET, (x - 0.08f * k) * s, (y - 250f / 96f * k) * s, 300f / 96f * k * s, 330f / 96f * k * s, false, 1f);
            }
        }
        for (float[] d : lv.drafts) {                                                    // aria calda: soffioni che salgono
            if (d[1] < cam - 1 || d[0] > cam + g.viewW + 1) continue;
            float w = d[1] - d[0], h = d[3] - d[2];
            for (int i = 0; i < 26; i++) {
                float sp = 0.5f + 0.5f * hash(i, 11), u = (t * sp * 4.5f / h + hash(i, 12)) % 1f, y = d[3] - h * u, x = d[0] + w * (0.08f + 0.84f * hash(i, 13)) + 0.35f * (float) Math.sin(t * 1.7f + i), k = 0.45f + 0.4f * hash(i, 14);
                p.sprite(Img.F2_FLUFF, (x - cam) * s, y * s, k * s, k * 1.5f * s, 0.5f, 0.5f, 25f * (float) Math.sin(t * 1.3f + i * 2f), false, (float) Math.sin(Math.PI * Math.min(1f, u * 1.02f)));
            }
        }
    }

    private static final int[] FRAMES = {7, 7, 5, 4, 0, 0, 6, 8};

    private static void frame(Painter p, int img, int i, int n, float x, float foot, float w, float h, boolean right, float s) { p.cell(img, i, 0, n, 1, (x - w / 2) * s, (foot + 0.04f - h) * s, w * s, h * s, right); }

    /** I nemici da cartone animato. */
    static boolean foe(Game g, Painter p, float s, Enemy e) {
        float cam = g.camX, x = e.x + e.w / 2 - cam, foot = e.y + e.h, t = g.time;
        if (x < -4 || x > g.viewW + 4) return true;
        boolean flat = e.flatTime > 0;
        float sd = Float.isNaN(e.sdir) ? e.dir : e.sdir;
        boolean right = sd > 0 || sd == 0 && e.dir > 0;
        boolean fall = e.flung;
        float turn = !Float.isNaN(e.sdir) && Math.abs(sd) < 0.999f && e.onGround ? 0.16f * (1f - Math.abs(sd)) : 0f;                  // girandosi fa un saltello
        foot -= turn;
        switch (e.type) {
            case Enemy.BEETLE: frame(p, Img.F2_BEETLE, flat ? 6 : (int) (e.anim * 9f) % 6, 7, x, foot, 1.25f, 1.0f, right, s); return true;
            case Enemy.HOG: frame(p, Img.F2_HOG, fall ? 6 : (int) (e.anim * 8f) % 6, 7, x, foot, 1.5f, 1.13f, right, s); return true;
            case Enemy.CROW: frame(p, Img.F2_BEE, flat ? 4 : (int) (e.anim * 22f) % 4, 5, x, foot + 0.22f, 1.35f, 1.19f, right, s); return true;
            case Enemy.EAGLE: frame(p, Img.F2_HORNET, e.mode == 2 && e.t < 0.7f ? 4 + (int) (e.anim * 24f) % 2 : (int) (e.anim * 24f) % 4, 6, x, foot + 0.35f, 1.95f, 1.63f, right, s); return true;
            case Enemy.ACORN: frame(p, Img.F2_HOPPER, flat ? 3 : !e.onGround ? 2 : (int) (e.anim * 5f) % 2, 4, x, foot, 1.42f, 1.12f, right, s); return true;
            case Enemy.SNAIL: frame(p, Img.F2_SNAIL, flat ? 7 : e.mode == 1 ? 4 : e.mode == 2 ? 5 + (int) (e.anim * 6f) % 2 : (int) (e.anim * 4f) % 4, 8, x, foot, 1.42f, 1.02f, right, s); return true;
            case Enemy.MOLE: {
                float c = e.t % 4.4f;
                int f = flat || fall ? 5 : e.mode == 0 ? 0 : e.mode == 1 ? 1 : e.hi > 0 && c > 2.75f && c < 3.3f ? 4 : c < 2.62f || c > 3.7f ? 2 : 3;
                float shake = e.mode == 1 ? 0.04f * (float) Math.sin(t * 60f) : 0f;
                frame(p, Img.F2_MOLE, f, 6, x + shake, foot + 0.03f, 1.62f, 1.49f, right, s);
                if (e.mode == 1 && !flat) for (int i = 0; i < 5; i++) { float u = (t * 2.4f + i * 0.2f) % 1f, dx = (i - 2) * 0.22f * (1f + u); p.image(Img.F2_CLOD, (x + dx - 0.09f) * s, (foot - 0.35f - 1.1f * u * (1f - u) * 2f) * s, 0.18f * s, 0.17f * s, false, 1f - u); }
                return true;
            }
            case Enemy.LAPILLO: {
                if (e.mode == 0) return true;
                float u = e.t % (e.lo > 0 ? e.lo : 2.6f) / 1.5f;
                p.cell(Img.F2_FISH, u < 0.5f ? 0 : 1, 0, 2, 1, (x - 0.52f) * s, (e.y - 0.45f) * s, 1.05f * s, 1.5f * s, false);
                return true;
            }
            case Enemy.CHESTNUT: p.sprite(Img.F2_CONE, x * s, (e.y + e.h / 2) * s, 1.0f * s, 0.97f * s, 0.5f, 0.5f, e.mode == 1 ? 9f * (float) Math.sin(t * 45f) : e.mode == 3 ? (e.x * 110f) % 360f : 0f, false, flat ? 0.4f : 1f); return true;
            case Enemy.SUNNY: for (int i = 0; i < 9; i++) {                              // lo sciame: api piccole che girano strette
                float a = t * (3.2f + 0.7f * hash(i, 5)) + i * 2.1f, r = 0.18f + 0.48f * hash(i, 6), bx = x + r * (float) Math.cos(a), by = e.y + e.h / 2 + r * 0.85f * (float) Math.sin(a * 1.3f + i);
                p.image(Img.F2_MINI + ((int) (t * 20f + i) & 1), (bx - 0.27f) * s, (by - 0.22f) * s, 0.54f * s, 0.45f * s, Math.sin(a) > 0, 1f);
            } return true;
            default: return false;
        }
    }

    /** Davanti al robot: l'acqua dei fiumi, il tonfo, l'erba alta, i raggi di sole. */
    static void front(Game g, Painter p, float s) {
        Level lv = g.level;
        float cam = g.camX, t = g.time;
        for (float[] r : lv.rivers) {
            int a = Math.max((int) Math.floor(r[0]), (int) Math.floor(cam) - 1), b = Math.min((int) Math.ceil(r[1]), (int) Math.floor(cam + g.viewW) + 2);
            for (int x = a; x < b; x++) {
                if (lv.get(x, (int) Math.floor(r[2] + 0.5f)) == Level.GROUND) continue;
                float yy = r[2] - 26f / 96f + 0.05f * (float) Math.sin(t * 1.6f), xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s);
                int sh = (int) Math.floor(t * 0.6f * 32f) & 255;                              // l'acqua scorre piano: la trama scivola di un trentaduesimo per volta
                float u = ((x * 32 - sh) & 255) / 256f;
                if (u > 0.875f) { float k = (1f - u) / 0.125f, xm = Math.round(xa + (xb - xa) * k); if (xm > xa) p.quad(Img.F2_WATER, u, 0f, 1f, 1f, xa, yy * s, xm, yy * s, 3f * s, 1f); if (xb > xm) p.quad(Img.F2_WATER, 0f, 0f, u - 0.875f, 1f, xm, yy * s, xb, yy * s, 3f * s, 1f); }
                else p.quad(Img.F2_WATER, u, 0f, u + 0.125f, 1f, xa, yy * s, xb, yy * s, 3f * s, 1f);
                if (r[2] + 2.6f < lv.h) p.rect(xa, (yy + 2.98f) * s, xb - xa, (lv.h - yy) * s, 0xFF143F6D);
            }
        }
        if (g.splash != null) {
            float u = g.splash[2], x = g.splash[0] - cam, y = g.splash[1], k = 1.6f + 1.8f * u;
float up = 1.5f * (float) Math.sin(Math.PI * Math.min(1f, u * 1.4f + 0.12f));
            if (up > 0.02f) p.image(Img.F2_SPLASH, (x - k / 2) * s, (y - up) * s, k * s, (up + 0.25f) * s, false, Math.max(0f, 1f - u));
        }
        layer(g, p, s, FRONT);
    }

    /** Sullo schermo, sopra a tutto: la luce dell'ora, polline e lucciole. */
    static void atmosphere(Game g, Painter p, float s, float sw, float sh) {
        Level lv = g.level;
        float t = g.time, cam = g.camX;
        if (lv.hour == DUSK) p.rect(0, 0, sw, sh, 0x1CFF7A3C);
        for (int i = 0; i < 26; i++) {
            float sp = 0.02f + 0.03f * hash(i, 41), x = ((hash(i, 42) + t * sp - cam * 0.012f) % 1.1f + 1.1f) % 1.1f - 0.05f, y = hash(i, 43) + 0.05f * (float) Math.sin(t * 0.8f + i * 2f), k = 0.10f + 0.10f * hash(i, 44);
            if (lv.hour == DUSK) { float b = 0.5f + 0.5f * (float) Math.sin(t * 2.2f + i * 1.7f); k *= 2.6f; p.image(Img.F2_GLOW, x * sw, y * sh, k * s, k * s, false, 0.75f * b); }
            else p.image(Img.F2_GLOW, x * sw, y * sh, k * s, k * s, false, 0.6f);
        }
    }

    static void clod(Painter p, float x, float y, float s, float t) { p.sprite(Img.F2_CLOD, x * s, y * s, 0.5f * s, 0.47f * s, 0.5f, 0.5f, t * 500f % 360f, false, 1f); }
}
