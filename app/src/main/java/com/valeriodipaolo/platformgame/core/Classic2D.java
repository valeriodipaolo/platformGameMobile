package com.valeriodipaolo.platformgame.core;

/**
 * I pezzi nuovi dei livelli 2D rifatti (Level.classic) dentro la grafica originale: cielo, monti, bosco, terra, pendii, casse e nemici li disegna
 * Renderer come sempre; qui ci sono tronchi, passerelle, pali, massi, corde, zattere, acqua e la parete di roccia attorno al portone
 * (tools/gen_estate_classica.py).
 */
final class Classic2D {
    private Classic2D() {}

    static final int LOG = 0, PLANK = 1, OAK = 2, OAK_S = 3, RAFT = 0, LIFT = 1;

    private static void post(Painter p, float x, float y0, float y1, float cam, float s) {
        int n = Math.max(1, Math.round((y1 - y0) / 2f));
        for (int k = 0; k < n; k++) p.image(Img.O2_POST, (x - cam - 0.135f) * s, (y0 + (y1 - y0) * k / n) * s, 0.27f * s, (y1 - y0) / n * s + 1f, false, 1f);
    }

    /** Un tronco (o una fila d'assi) lungo n caselle, posato con la cima alla riga y. */
    private static void beam(Painter p, int kind, float x, float y, float n, float cam, float s) {
        boolean log = kind == LOG;
        float x0 = (x - cam) * s, up = log ? 14f / 96f : 0f, h = log ? 74f / 96f : 40f / 96f, e = log ? 0.12f : 0f;
        for (float a = e; a < n - e - 0.01f; a += 1f) {
            float l = Math.min(1f, n - e - a), u = ((int) (x + a) & 3) / 4f;
            float xa = Math.round(x0 + a * s), xb = Math.round(x0 + (a + l) * s);
            p.quad(log ? Img.O2_LOG : Img.O2_BOARD, u, 0f, u + 0.25f * l, 1f, xa, (y - up) * s, xb, (y - up) * s, h * s, 1f);
        }
        if (!log) return;
        for (int k = 0; k < 2; k++) p.image(Img.O2_LOGEND, x0 + (k == 0 ? 0f : n * s - 0.31f * s), y * s, 0.31f * s, 60f / 96f * s, k == 1, 1f);
    }

    static void behind(Game g, Painter p, float s, float sh) {
        Level lv = g.level;
        float cam = g.camX, a = cam - 1f, b = cam + g.viewW + 1f, t = g.time;
        int x0 = Math.max(0, (int) Math.floor(cam)), x1 = Math.min(lv.w - 1, (int) Math.floor(cam + g.viewW) + 1), y0 = Math.max(0, (int) g.camY - 1), y1 = Math.min(lv.h, (int) g.camY + 14);
        if (lv.theme == 5) { clouds(g, p, s, x0, x1, y0, y1); return; }
        if (x1 >= lv.flagX - 1) for (int y = y0; y < y1; y++) for (int x = x0; x <= x1; x++) if (lv.get(x, y) == Level.STONE) {      // la parete di roccia col portone
            float xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s), ya = Math.round(y * s), yb = Math.round((y + 1) * s);
            p.cell(Img.O2_CLIFF, x % 5, y % 5, 5, 5, xa, ya, xb - xa, yb - ya, false);
            if (lv.get(x - 1, y) != Level.STONE) { p.rect(xa, ya, 0.10f * s, yb - ya, 0x60FFFFFF & 0x38FFFFFF); }
            if (lv.get(x, y + 1) != Level.STONE && y + 1 < lv.flagBaseY) p.rect(xa, yb - 0.22f * s, xb - xa, 0.22f * s, 0x70201810);
        }
        for (float[] q : lv.posts) if (q[0] > a && q[0] < b) {
            if (q.length > 3) p.image(Img.O2_TRUNK, (q[0] - cam - 0.57f) * s, q[1] * s, 1.146f * s, (q[2] - q[1]) * s, false, 1f);
            else post(p, q[0], q[1], q[2], cam, s);
        }
        for (float[] d : lv.decor) if (d[1] + d[3] > a && d[1] < b) p.image((int) d[0], (d[1] - cam) * s, d[2] * s, d[3] * s, d[4] * s, d[5] > 0, 1f);
        for (Enemy e : g.enemies) if (e.type == Enemy.BELL && e.x0 > a - 4 && e.x0 < b + 4) {                        // il telaio del tronco che dondola
            post(p, e.x0 - 3.6f, e.y0, e.lo, cam, s); post(p, e.x0 + 3.6f, e.y0, e.lo, cam, s);
        }
        for (int[] d : lv.decks) if (d[0] + d[2] > a - 1 && d[0] < b + 1) {
            if (d[3] < OAK) { beam(p, d[3], d[0], d[1], d[2], cam, s); continue; }
            boolean on = g.player.onGround && Math.abs(g.player.y + g.player.h - d[1]) < 0.05f && g.player.x + g.player.w > d[0] && g.player.x < d[0] + d[2];      // sotto il peso la chioma cede un poco
            float w = d[3] == OAK ? 5.6f : 4.4f, h = d[3] == OAK ? 3.4f : 3.0f, x = d[0] + d[2] / 2f - w / 2 + 0.03f * (float) Math.sin(t * 1.3f + d[0]), y = d[1] - 0.28f + (on ? 0.07f : 0f);
            p.image(d[3] == OAK ? Img.O2_CROWN : Img.O2_CROWN + 1, (x - cam) * s, y * s, w * s, h * s, false, 1f);
        }
        for (int[] q : lv.boulders) if (q[0] + q[2] > a && q[0] < b)
            p.image(Img.O2_ROCK + (q[3] == 1 ? 0 : q[2] == 2 ? 1 : q[3] == 2 ? 2 : 3), (q[0] - cam - 14f / 96f) * s, (q[1] - 23f / 96f) * s, (q[2] + 28f / 96f) * s, (q[3] + 25f / 96f) * s, (q[0] & 1) == 1, 1f);
        for (float[] r : lv.ropes) {
            if (r[0] < a - 8 || r[0] > b + 8) continue;
            float an = Game.ropeAngle(r, t), kx = r[0] + r[2] * (float) Math.sin(an), ky = r[1] + r[2] * (float) Math.cos(an);
            Renderer.rope(p, Img.FX_ROPE, (r[0] - cam) * s, r[1] * s, (kx - cam) * s, (ky + 0.45f) * s, 0.17f * s);
            p.sprite(Img.FX_ROPE, (kx - cam) * s, ky * s, 0.34f * s, 0.42f * s, 0.5f, 0.5f, -(float) Math.toDegrees(an), false, 1f);      // il nodo a cui ci si tiene
        }
        for (int i = 0; i < lv.movers.size() && i * 2 + 1 < g.moverPos.length; i++) {
            float[] m = lv.movers.get(i); float x = g.moverPos[i * 2], y = g.moverPos[i * 2 + 1], w = m[3];
            if (x + w < a || x > b) continue;
            if (m[8] == LIFT) {
                for (float q : new float[] {0.3f, w - 0.3f}) Renderer.rope(p, Img.FX_ROPE, (x + q - cam) * s, (m[9] + 0.4f) * s, (x + q - cam) * s, (y + 0.1f) * s, 0.14f * s);
                beam(p, LOG, x, y, w, cam, s);
            } else p.image(Img.O2_RAFT, (x - cam) * s, (y - 14f / 96f) * s, w * s, 66f / 96f * s, false, 1f);
        }
    }

    /** Il cielo: vento, nuvole che viaggiano (lo stesso batuffolo di quelle ferme, che respira un poco), le pulegge alate a cui stanno appese le campane. */
    private static void clouds(Game g, Painter p, float s, int x0, int x1, int y0, int y1) {
        Level lv = g.level; float cam = g.camX, t = g.time;
        Sky2D.wind(g, p, s);
        for (Enemy e : g.enemies) if (e.type == Enemy.BELL && e.x0 > cam - 4 && e.x0 < cam + g.viewW + 4) p.image(Img.BELL_HOOK, (e.x0 - 1.15f - cam) * s, (e.y0 - 0.69f) * s, 2.3f * s, 1.222f * s, false, 1f);      // una puleggia con le ali: una nuvoletta sembrava una piattaforma
        for (int i = 0; i < lv.movers.size() && i * 2 + 1 < g.moverPos.length; i++) {
            float x = g.moverPos[i * 2] - cam, y = g.moverPos[i * 2 + 1], w = lv.movers.get(i)[3];
            if (x + w < -1 || x > g.viewW + 1) continue;
            for (int k = 0; k < 3; k++) p.image(Img.HV_GRASS, (x + w * (0.12f + 0.24f * k)) * s, (y + 0.22f + 0.05f * (float) Math.sin(t * 2f + k * 2f + i)) * s, w * 0.34f * s, 0.8f * s, k == 1, 1f);
            puffs(p, x, y, w, s);
        }
    }
    private static void puffs(Painter p, float x, float y, float w, float s) {
        int n = Math.round(w); float k = w / n;
        for (int i = 0; i < n; i++) p.image(Img.HV_GRASS, (x + i * k - 0.12f * k) * s, (y - 0.15f) * s, 1.24f * k * s, 0.75f * s, (i & 1) == 1, 1f);
    }

    /** Davanti al robot: l'acqua dei ruscelli (la stessa della primavera). */
    static void front(Game g, Painter p, float s) {
        Level lv = g.level;
        float cam = g.camX, t = g.time;
        for (float[] r : lv.rivers) {
            int a = Math.max((int) Math.floor(r[0]), (int) Math.floor(cam) - 1), b = Math.min((int) Math.ceil(r[1]), (int) Math.floor(cam + g.viewW) + 2);
            for (int x = a; x < b; x++) {
                if (lv.get(x, (int) Math.floor(r[2] + 0.5f)) == Level.GROUND) continue;
                float yy = r[2] - 0.12f + 0.05f * (float) Math.sin(t * 1.6f), xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s);
                float u = ((x * 64 - ((int) (t * 40f) & 255)) & 255) / 256f, k = Math.min(1f, (1f - u) / 0.25f), xm = Math.round(xa + (xb - xa) * k);
                if (xm > xa) p.quad(Img.SP_WATER, u, 0f, u + 0.25f * k, 1f, xa, yy * s, xm, yy * s, 1.5f * s, 0.92f);
                if (xb > xm) p.quad(Img.SP_WATER, 0f, 0f, 0.25f * (1f - k), 1f, xm, yy * s, xb, yy * s, 1.5f * s, 0.92f);
                p.rect(xa, (yy + 1.49f) * s, xb - xa, (lv.h - yy) * s, 0xFF1C62A6);
            }
        }
        if (g.splash != null) {
            float u = g.splash[2], x = g.splash[0] - cam, y = g.splash[1], k = 1.6f + 1.8f * u, up = 1.5f * (float) Math.sin(Math.PI * Math.min(1f, u * 1.4f + 0.12f));
            if (up > 0.02f) p.image(Img.FX_SPLASH, (x - k / 2) * s, (y - up) * s, k * s, (up + 0.25f) * s, false, Math.max(0f, 1f - u));
        }
    }
}
