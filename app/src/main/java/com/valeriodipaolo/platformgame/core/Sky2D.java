package com.valeriodipaolo.platformgame.core;

/**
 * I livelli 2D del cielo come mondi alti: isole sospese a tutte le quote, massi che viaggiano e portano il robot, correnti che sollevano,
 * tempo che cambia. Qui ci sono i movimenti dei massi e il disegno di ciò che gli altri mondi non hanno; il resto è in Game e Renderer.
 */
public final class Sky2D {
    private Sky2D() {}

    /** Ora del giorno (Level.hour). */
    public static final int DAY = 0, NIGHT = 1, DAWN = 2;

    /** Masso che viaggia: {tipo, x, y, larghezza, fase, ...}; LINE: x1, y1, periodo; ORBIT: raggio, velocità (x, y = centro). x = bordo sinistro, y = piano d'appoggio. */
    public static final int LINE = 0, ORBIT = 1;
    /** Seme di soffione {SEED, x, y, larghezza, sfasamento, deriva, caduta, durata, 0}: fermo a mezz'aria finché non ci si sale; poi il vento lo porta e il peso lo fa scendere (quanto, lo tiene Game.sunk). */
    public static final int SEED = 2, FREE = 3;      // FREE: sta dove lo mette chi lo guida (MiniClimb)

    /** Zattera o cassone che galleggia: {FLOAT, x, riga a cui resta posato, larghezza, 0, marea: riga bassa, riga alta, periodo, disegno, fase}. */
    public static final int FLOAT = 4;

    /** Pelo dell'acqua di una marea al tempo t: ferma in basso, sale, ferma in alto, scende. */
    static float tide(float low, float high, float per, float phase, float t) {
        float u = t / per + phase; u -= (float) Math.floor(u); float k = u < 0.32f ? 0f : u < 0.50f ? (u - 0.32f) / 0.18f : u < 0.82f ? 1f : 1f - (u - 0.82f) / 0.18f;
        k = k * k * (3 - 2 * k); return low + (high - low) * k;
    }
    static float tide(float[] m, float t) { return tide(m[2], m[3], m[4], m[5], t); }
    /** Forza della raffica, 0..1. */
    static float gust(float[] g, float t) { float u = t / g[2] + g[3]; u -= (float) Math.floor(u); return u < 0.5f ? (float) Math.sin(Math.PI * u / 0.5f) : 0f; }
    /** Manca poco alla raffica? 0..1. */
    static float soon(float[] g, float t) { float u = t / g[2] + g[3]; u -= (float) Math.floor(u); return u > 0.86f ? (u - 0.86f) / 0.14f : 0f; }
    /** Dov'è il gancio della gru (x), e a che velocità va. */
    static float crane(float[] m, float t) { float u = t / m[3] + m[4]; u = 2f * (u - (float) Math.floor(u)); if (u > 1f) u = 2f - u; u = Math.max(0f, Math.min(1f, (u - 0.10f) / 0.80f)); return m[0] + (m[1] - m[0]) * u * u * (3 - 2 * u); }
    /** Riga del fondo della pressa: ferma in alto, trema, giù di colpo, risale piano. */
    static float press(float[] q, float t) { float u = t / q[4] + q[5]; u -= (float) Math.floor(u); float k = u < 0.50f ? 0f : u < 0.56f ? (u - 0.50f) / 0.06f : u < 0.70f ? 1f : 1f - (u - 0.70f) / 0.30f; return q[2] + (q[3] - q[2]) * k * k; }
    static boolean slamming(float[] q, float t) { float u = t / q[4] + q[5]; u -= (float) Math.floor(u); return u >= 0.50f && u < 0.57f; }
    static boolean shaking(float[] q, float t) { float u = t / q[4] + q[5]; u -= (float) Math.floor(u); return u >= 0.36f && u < 0.50f; }
    /** Il raggio: 1 acceso, fra 0 e 1 sta per accendersi. */
    /** Raggio del masso che rotola; a che punto della corsa è (0..1), o quanti secondi mancano alla prossima (negativo). */
    static final float ROLL = 0.95f;
    static float roll(float[] q, float t) { float run = Math.abs(q[1] - q[0]) / q[3], u = (t + q[5]) % q[4]; return u < run ? u / run : u - q[4]; }
    static float beam(float[] b, float t) { float u = t / b[3] + b[4]; u -= (float) Math.floor(u); return u < 0.45f ? 1f : u > 0.82f ? 0.5f : 0f; }

    /** Dove sta il masso m al tempo t: out = {x del bordo sinistro, y della cima}. */
    public static void at(float[] m, float t, float[] out) {
        if (m[0] == ORBIT) { float a = m[4] + m[6] * t; out[0] = m[1] + m[5] * (float) Math.cos(a) - m[3] / 2; out[1] = m[2] + m[5] * (float) Math.sin(a); return; }
        if (m[0] == SEED) { out[0] = m[1]; out[1] = m[2] + 0.12f * (float) Math.sin(t * 1.6f + m[4]); return; }
        if (m[0] == FLOAT) { out[0] = m[1]; out[1] = Math.min(m[2], tide(m[5], m[6], m[7], m[9], t) - 0.22f); return; }
        if (m[0] == FREE) { out[0] = m[1]; out[1] = m[2]; return; }
        float u = t / m[7] + m[4];
        u = 2f * (u - (float) Math.floor(u)); if (u > 1f) u = 2f - u;
        u = Math.max(0f, Math.min(1f, (u - 0.07f) / 0.86f)); u = u * u * (3 - 2 * u) * 0.5f + u * 0.5f;      // rallenta agli estremi e aspetta un attimo
        out[0] = m[1] + (m[5] - m[1]) * u; out[1] = m[2] + (m[6] - m[2]) * u;
    }

    static float weather(Game g) {
        Level lv = g.level;
        float x = lv.steep ? lv.h - g.player.y : g.player.x;
        float[][] w = lv.weather;
        if (w == null) return 0f;
        if (x <= w[0][0]) return w[0][1];
        for (int i = 1; i < w.length; i++) if (x < w[i][0]) { float t = (x - w[i - 1][0]) / (w[i][0] - w[i - 1][0]); return w[i - 1][1] + (w[i][1] - w[i - 1][1]) * t; }
        return w[w.length - 1][1];
    }

    private static float hash(int a, int b) { float h = (float) Math.sin(a * 127.1f + b * 311.7f) * 43758.547f; return h - (float) Math.floor(h); }

    /** Fondali: cielo dell'ora giusta, vette, banchi di nuvole; salendo scendono, ognuno alla sua velocità. */
    static void backdrop(Game g, Painter p, float s, float sw, float sh) {
        Level lv = g.level;
        float up = lv.h - 12f - g.camY, cam = g.camX;                                    // quanto si è in alto
        int sky = lv.hour == NIGHT ? Img.SK_NIGHT : lv.hour == DAWN ? Img.SK_DAWN : Img.HV_SKY;
        if (lv.hour == DAWN) p.image(sky, 0, 0, sw, sh, false, 1); else Renderer.layer(p, sky, cam * s * 0.02f, 0, sh, sw);
        float sink = Math.min(4.6f, up * 0.10f);
        float ym = (lv.hour == NIGHT ? 4.6f : 3.4f) + sink;
        if (lv.hour == DAWN) Renderer.layer(p, Img.R3H_RANGE, cam * s * 0.08f, (ym - 0.4f) * s, 5.6f * s, sw); else Renderer.layer(p, lv.hour == NIGHT ? Img.SK_MOUNTAINS_N : Img.HV_MOUNTAINS, cam * s * 0.10f, ym * s, 6.6f * s, sw);
        // isole lontane, velate dall'aria
        for (int i = 0; i < 13; i++) {
            float d = 0.14f + 0.20f * hash(i, 1), span = 60f, x = ((hash(i, 2) * span - cam * d) % span + span) % span - 8f, y = -3f + 17f * hash(i, 3) + up * d * 0.9f - lv.h * 0.12f, k = 0.9f + 3.6f * (d - 0.14f) / 0.20f * (0.6f + 0.6f * hash(i, 4));
            if (x > sw / s + 2 || y > 13f || y < -6f) continue;
            p.image((lv.hour == DAY ? Img.SK_FAR : Img.SK_SLOPE + (lv.hour == NIGHT ? 1 : 4)) + i % 3, x * s, y * s, k * s, k * 1.1f * s, i % 2 == 0, 1f);
        }
        float yh = Math.min(8.4f, 6.4f + up * 0.20f);
        if (yh < 12f) { Renderer.layer(p, lv.hour == NIGHT ? Img.SK_HILLS_N : Img.HV_HILLS, cam * s * 0.30f, yh * s, 5.8f * s, sw); }
        if (yh + 5.7f < 12f) p.rect(0, (yh + 5.7f) * s, sw, sh, lv.hour == NIGHT ? 0xFF7C8DB0 : 0xFFCDBFC4);
    }

    /** Una casella di terra delle isole: roccia di un disegno largo otto caselle, prato in cima, fianchi scoscesi. */
    static void ground(Level lv, Painter p, int tx, int ty, float x0, float y0, float x1, float y1, float s) {
        float w = x1 - x0, h = y1 - y0;
        p.cell(Img.SK_ROCK, tx & 7, ty & 7, 8, 8, x0, y0, w, h, false);
        char up = lv.get(tx, ty - 1);
        boolean open = !lv.ground(tx, ty - 1) || up == Level.UNDER || up == Level.DOOR;
        if (!lv.ground(tx - 1, ty) || lv.get(tx - 1, ty) == Level.UNDER) p.cell(Img.SK_EDGE, 0, ty & 3, 1, 4, x0 - 0.22f * s, y0, 0.5f * s, h, false);
        if (!lv.ground(tx + 1, ty) || lv.get(tx + 1, ty) == Level.UNDER) p.cell(Img.SK_EDGE, 0, (ty + 2) & 3, 1, 4, x1 - 0.28f * s, y0, 0.5f * s, h, true);
        if (open) { p.cell(Img.SK_TURF, tx & 3, 0, 4, 1, x0, y0, w, h, false); p.image(Img.HV_FRINGE, x0, y0 - 0.27f * s, w, 0.29f * s, false, 1); }
    }

    /** Dietro alle caselle: cascate, colonne, la roccia che pende sotto le isole. */
    static void behind(Game g, Painter p, float s) {
        Level lv = g.level;
        float cam = g.camX, t = g.time, vw = g.viewW;
        for (float[] d : lv.decor) {
            float x = d[1] - cam;
            if (x < -8 || x > vw + 8) continue;
            switch ((int) d[0]) {
                case FALL: {                                                             // tratti di cascata che scendono uno sull'altro
                    float w = d[3], len = d[4], seg = 3.2f, step = 1.05f;
                    int n = (int) Math.ceil((len + seg) / step);
                    for (int i = 0; i < n; i++) {
                        float u = (i * step + t * 5.2f) % (len + seg) - seg * 0.55f, a = Math.min(1f, (u + seg * 0.55f) / 1.2f) * Math.min(1f, (len + seg * 0.45f - u) / 3.2f);
                        p.image(Img.SK_FALL, (x - w / 2 * (1f + 0.02f * u)) * s, (d[2] + u) * s, w * (1f + 0.04f * u) * s, seg * s, i % 2 == 0, Math.max(0f, a));
                    }
                    for (int i = 0; i < 4; i++) { float u = (t * 0.5f + i * 0.25f) % 1f; p.image(Img.SK_MIST, (x - w * (0.8f + u)) * s, (d[2] + len - 1.4f + 0.5f * u) * s, w * (1.6f + 2f * u) * s, (1.0f + 0.9f * u) * s, i % 2 == 0, 0.8f * (1f - u)); }
                    break;
                }
                case COLUMN: p.image(Img.SK_COLUMN + (int) d[3], (x - 0.55f) * s, (d[2] - (d[3] == 0 ? 3.7f : 2.2f)) * s, 1.1f * s, (d[3] == 0 ? 3.85f : 2.35f) * s, d[4] > 0, 1); break;
                default: break;
            }
        }
    }

    /** Le correnti che sollevano. */
    static void wind(Game g, Painter p, float s) {
        Level lv = g.level; float cam = g.camX, t = g.time, vw = g.viewW;
        for (float[] d : lv.drafts) {                                                    // correnti: fili d'aria che salgono, sempre visibili
            if (d[1] < cam - 1 || d[0] > cam + vw + 1) continue;
            float w = d[1] - d[0], h = d[3] - d[2];
            for (int i = 0; i < 22; i++) {
                float sp = 0.45f + 0.5f * hash(i, 11), u = (t * sp * 6f / h + hash(i, 12)) % 1f, y = d[3] - h * u, x = d[0] + w * hash(i, 13) + 0.25f * (float) Math.sin(t * 2f + i), l = 1.2f + 1.6f * hash(i, 14), a = 0.62f * (float) Math.sin(Math.PI * u);
                p.image(Img.SK_FALL, (x - 0.10f - cam) * s, y * s, 0.22f * s, l * s, i % 2 == 0, a);
            }
            for (int i = 0; i < 7; i++) { float u = (t * 0.45f + hash(i, 15)) % 1f; p.image(Img.SK_MIST, (d[0] + w * hash(i, 16) - 1.1f - cam) * s, (d[3] - h * u - 0.5f) * s, 2.2f * s, 1.1f * s, i % 2 == 0, 0.5f * (float) Math.sin(Math.PI * u)); }
            for (int i = 0; i < 5; i++) { float u = (t * 0.33f + hash(i, 17)) % 1f; p.image(Img.SK_ISLE + i % 3, (d[0] + w * (0.5f + 0.45f * (float) Math.sin(t * 2.2f + i * 2f)) - cam) * s, (d[3] - h * u) * s, 0.28f * s, 0.3f * s, i % 2 == 0, (float) Math.sin(Math.PI * u)); }
        }
    }

    /** Davanti alle caselle, dietro al robot: neve sui prati, massi che viaggiano, correnti, bracieri. */
    static void front(Game g, Painter p, float s) {
        Level lv = g.level;
        float cam = g.camX, t = g.time, vw = g.viewW;
        int x0 = Math.max(0, (int) cam - 1), x1 = Math.min(lv.w - 1, (int) (cam + vw) + 1), y0 = Math.max(0, (int) g.camY - 2), y1 = Math.min(lv.h - 1, (int) g.camY + 14);
        for (float[] u : lv.under) {
            float x = u[0] - cam;
            if (x > vw + 1 || x + u[2] < -1) continue;
            int img = Img.SK_UNDER + (u[2] < 9f ? 0 : u[2] < 19f ? 1 : 2);
            p.image(img, (x - 0.12f) * s, (u[1] - 0.62f) * s, (u[2] + 0.24f) * s, (u[3] + 0.56f) * s, u[4] > 0, 1);
        }
        if (lv.hour == DAWN) for (int ty = y0; ty <= y1; ty++) for (int tx = x0; tx <= x1; tx++) {
            char c = lv.get(tx, ty);
            if ((c == Level.GROUND || c == Level.STONE) && (!lv.ground(tx, ty - 1) || lv.get(tx, ty - 1) == Level.UNDER && ty == lv.flagBaseY)) p.cell(Img.SK_SNOW, tx & 3, 0, 4, 1, (tx - cam) * s, (ty - 0.24f) * s, s, 0.75f * s, false);
            else if (c == Level.SLOPE_UP || c == Level.SLOPE_DN) p.image(Img.SK_SNOW_SLOPE, (tx - cam) * s, (ty - 0.33f) * s, s, 1.72f * s, c == Level.SLOPE_DN, 1);
        }
        wind(g, p, s);
        for (int i = 0; i < lv.movers.size(); i++) {
            float[] m = lv.movers.get(i);
            float x = g.moverPos[i * 2] - cam, y = g.moverPos[i * 2 + 1], w = m[3];
            if (x > vw + 1 || x + w < -1) continue;
            int v = i % 3;
            for (int k = 0; k < 3; k++) { float u = (t * 0.6f + k / 3f + i * 0.21f) % 1f; p.image(Img.SK_MIST, (x + w * (0.1f + 0.25f * k)) * s, (y + 0.7f * w + 0.5f * u) * s, w * 0.6f * s, w * 0.3f * s, k == 1, 0.6f * (float) Math.sin(Math.PI * u)); }
            // la cima erbosa sporge un poco oltre l'appoggio, come nel 3D
            p.image((lv.hour == DAWN ? Img.SK_ISLE_S : Img.SK_ISLE) + v, (x - w * 0.10f) * s, (y - w * TOPS[v]) * s, w * 1.20f * s, w * 1.32f * s, false, 1);
        }
        for (float[] d : lv.decor) if ((int) d[0] == BRAZIER) {
            float x = d[1] - cam;
            if (x < -4 || x > vw + 4) continue;
            p.image(Img.SK_BRAZIER, (x - 0.5f) * s, (d[2] - 1.2f) * s, 1.0f * s, 1.25f * s, false, 1);
        }
        // crateri: sempre lo stesso punto, che si arroventa quando la meteora sta per arrivare
        for (Enemy e : g.enemies) if (e.type == Enemy.STAR && !Float.isNaN(e.spotX)) {
            float x = e.spotX - cam;
            if (x < -3 || x > vw + 3) continue;
            boolean ice = lv.hour == DAWN;
            p.image(Img.SK_CRATER, (x - 1.15f) * s, (e.spotY - 0.16f) * s, 2.3f * s, 0.55f * s, false, ice ? 0.45f : 1);
            float near = e.mode == 0 ? Math.max(0f, 1f - (e.spotY - e.y) / 11f) : 0f;
            if (!ice) p.image(Img.SK_GLOW, (x - 1.4f) * s, (e.spotY - 0.9f) * s, 2.8f * s, 1.5f * s, false, Math.min(1f, 0.15f + 0.85f * near));
        }
    }

    /** I nemici che nei mondi alti hanno un loro disegno; false = ci pensa Renderer. Le luci (fulmini globulari, meteore) stanno in glow. */
    static boolean foe(Game g, Painter p, float s, Enemy e) {
        float x = e.x + e.w / 2 - g.camX, y = e.y + e.h / 2, t = g.time;
        if (e.type == Enemy.SUNNY || e.type == Enemy.STAR) return true;
        if (x < -4 || x > g.viewW + 4) return e.type == Enemy.EAGLE || e.type == Enemy.TWISTER;
        if (e.type == Enemy.TWISTER) {
            float w = 3.3f, h = 4.6f, f = e.anim * 11f;
            int k = (int) f % 4;
            for (int i = 0; i < 2; i++) p.image(Img.SK_TWISTER + (k + i) % 4, (x - w / 2 + 0.10f * (float) Math.sin(e.anim * 3f)) * s, (e.y + e.h + 0.12f - h) * s, w * s, h * s, false, i == 0 ? 1f : f - (float) Math.floor(f));
            return true;
        }
        if (e.type == Enemy.EAGLE) {
            boolean right = e.dir > 0;
            int k = e.mode == 1 ? (int) (e.anim * 9f) % 4 : e.mode == 2 ? (e.t < 0.75f ? 5 : (int) (e.anim * 9f) % 4) : (e.anim % 5f) < 1.2f ? (int) (e.anim * 8f) % 4 : 4;
            float w = 3.4f, h = 2.7f, squash = e.flatTime > 0 ? 0.4f : 1f;
            p.image(Img.SK_EAGLE + k, (x - w / 2) * s, (y - h * 0.55f * squash) * s, w * s, h * squash * s, !right, 1);
            return true;
        }
        return false;
    }

    /** Ciò che fa luce da sé: si disegna dopo il buio della notte. */
    private static void glow(Game g, Painter p, float s) {
        Level lv = g.level;
        float cam = g.camX, cy = g.camY, t = g.time;
        for (Enemy e : g.enemies) {
            if (e.dead) continue;
            float x = e.x + e.w / 2 - cam, y = e.y + e.h / 2 - cy;
            if (e.type == Enemy.STAR && !Float.isNaN(e.spotX)) x = e.mode == 1 ? e.spotX - cam : x;
            if (x < -5 || x > g.viewW + 5) continue;
            if (e.type == Enemy.SUNNY && !e.flung) {
                float k = 2.3f * (1f + 0.05f * (float) Math.sin(t * 31f + e.x0));
                p.image(Img.SK_BALL + ((int) (t * 13f) + (int) e.x0 & 3), (x - k / 2) * s, (y - k / 2) * s, k * s, k * s, ((int) (t * 7f) & 1) == 0, 1);
            } else if (e.type == Enemy.STAR && !Float.isNaN(e.spotX)) {
                boolean ice = lv.hour == DAWN;
                if (e.mode == 0) {
                    if (ice) {
                        for (int i = 0; i < 6; i++) p.image(Img.SK_MIST, (x - 0.5f - 0.05f * i * e.lo / 3f) * s, (y - 0.4f - 0.5f * i) * s, 1.0f * s, 0.8f * s, i % 2 == 0, 0.7f - 0.1f * i);
                        p.image(Img.SK_ICE, (x - 0.62f) * s, (y - 0.62f) * s, 1.24f * s, 1.24f * s, ((int) (t * 6f) & 1) == 0, 1);
                    } else p.image(Img.FX_STAR, (x - (e.lo > 0 ? 1.55f : 0.75f)) * s, (y - 1.5f) * s, 2.3f * s, 2.3f * s, e.lo > 0, 1);
                } else if (e.t < 1.3f) {                                                 // lo schianto
                    float a = e.t, gy = e.spotY - cy;
                    if (!ice) {
                        if (a < 0.4f) p.image(Img.SK_GLOW, (x - 4f) * s, (gy - 4.4f) * s, 8f * s, 8f * s, false, 1f - a / 0.4f);
                        if (a < 0.7f) for (int i = 0; i < 5; i++) { float r = 0.55f * (i - 2) * (1f + a), k = (1.9f - 0.5f * Math.abs(i - 2)) * (1f - 0.5f * a / 0.7f); p.image(Img.SK_FLAME + (i + (int) (t * 12f)) % 4, (x + r - 0.45f * k) * s, (gy - 1.25f * k) * s, 0.9f * k * s, 1.3f * k * s, i % 2 == 0, Math.min(1f, (0.7f - a) * 3f)); }
                    }
                    for (int i = 0; i < 6; i++) { float u = a / 1.3f, dir = i - 2.5f, k = 1.0f + 1.5f * u; p.image(Img.SK_MIST, (x + dir * (0.35f + 0.55f * u) - k) * s, (gy - 0.7f - 0.9f * u * (1f + 0.3f * (i % 3))) * s, 2f * k * s, k * s, i % 2 == 0, (ice ? 1f : 0.6f) * (1f - u)); }
                    for (int i = 0; i < 12; i++) { float v = (hash(i, 31) - 0.5f) * 11f, up = 4f + 7f * hash(i, 32), yy = up * a - 11f * a * a; if (yy < 0) continue; float k = (0.10f + 0.10f * hash(i, 33)) * s; p.rect((x + v * a) * s, (gy - yy) * s, k, k, ice ? 0xFFDCEBFA : i % 2 == 0 ? 0xFFFFB040 : 0xFF3A2A22); }
                }
            }
        }
    }

    /** Il buio della notte o della bufera, in due mani: la prima (k alto) sul paesaggio, la seconda leggera anche su robot, gemme e nemici, che così si leggono. */
    static void veil(Game g, Painter p, float y, float sw, float sh, float k) {
        Level lv = g.level;
        float w = weather(g), flash = 0f;
        for (Enemy e : g.enemies) if (e.type == Enemy.STORM && !e.dead && Math.abs(e.x - g.player.x) < 16f && Game.stormPhase(e.hop) == 2) flash = 0.5f + 0.5f * (float) Math.sin(g.time * 47f);
        float a = lv.hour == NIGHT ? (0.62f + 0.14f * w) * (1f - 0.55f * flash) : 0.50f * w * (1f - 0.7f * flash);
        if (a > 0.004f) p.rect(0, y, sw, sh, ((int) (a * k * 255) << 24) | (lv.hour == NIGHT ? 0x0A1638 : lv.hour == DAWN ? 0x3A4660 : 0x2A3244));
    }

    /** Sopra a tutto il mondo: notte, bufera, pioggia o neve, e le luci che la bucano. */
    static void atmosphere(Game g, Painter p, float s, float sw, float sh) {
        Level lv = g.level;
        float w = weather(g), t = g.time, cam = g.camX, cy = g.camY;
        veil(g, p, 0f, sw, sh, 0.26f);
        for (float[] d : lv.decor) if ((int) d[0] == BRAZIER) {
            float x = d[1] - cam, y = d[2] - 1.0f - cy;
            if (x < -6 || x > g.viewW + 6 || y < -4 || y > 16) continue;
            float f = 0.9f + 0.1f * (float) Math.sin(t * 13f + d[1]);
            float gl = lv.hour == NIGHT ? 7.5f : 3.4f;
            p.image(Img.SK_GLOW, (x - gl / 2 * f) * s, (y - gl / 2 * f) * s, gl * f * s, gl * f * s, false, lv.hour == NIGHT ? 0.85f : 0.5f);
            p.image(Img.SK_FLAME + (int) (t * 11f + d[1]) % 4, (x - 0.42f) * s, (y - 1.02f) * s, 0.84f * s, 1.15f * s, ((int) (t * 5f) & 1) == 0, 1);
        }
        glow(g, p, s);
        if (w > 0.02f && lv.hour != DAWN) for (int i = 0; i < (int) (90 * w); i++) {       // pioggia di traverso
            float u = (t * (1.7f + 0.5f * hash(i, 21)) + hash(i, 22)) % 1f, x = (hash(i, 23) * 1.3f - 0.15f + 0.09f * u) * sw;
            p.rect(x, (u * 1.15f - 0.1f) * sh, Math.max(1f, 0.018f * s), (0.5f + 0.4f * hash(i, 24)) * s, ((int) (95 * w) << 24) | 0xCFDCF0);
        }
        if (lv.hour == DAWN) for (int i = 0; i < 46 + (int) (110 * w); i++) {              // fiocchi: calmi, poi quasi orizzontali
            float sp = (0.10f + 0.10f * hash(i, 21)) * (1f + 1.6f * w), u = (t * sp + hash(i, 22)) % 1f, dr = 0.10f + 0.9f * w, k = (0.05f + 0.06f * hash(i, 25)) * s;
            float x = ((hash(i, 23) * 1.4f + dr * u - cam * 0.03f) % 1.4f + 1.4f) % 1.4f - 0.2f;
            p.image(Img.SK_MIST, (x + 0.01f * (float) Math.sin(t * 1.3f + i)) * sw, (u * 1.1f - 0.05f) * sh, k * (1f + 1.5f * w), k, false, 1f);
        }
    }

    /** Quanto la cima del disegno sta sopra il piano d'appoggio, per unità di larghezza. */
    private static final float[] TOPS = {0.145f, 0.10f, 0.105f};

    /** Cose dietro o attorno (Level.decor): {tipo, x, y, ...}. FALL: larghezza, lunghezza. COLUMN: 0 alta o 1 spezzata, verso. */
    public static final int FALL = 1, COLUMN = 2, BRAZIER = 3;
}
