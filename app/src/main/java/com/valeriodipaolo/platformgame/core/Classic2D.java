package com.valeriodipaolo.platformgame.core;

/**
 * I pezzi nuovi dei livelli 2D rifatti (Level.classic) dentro la grafica originale: cielo, monti, bosco, terra, pendii, casse e nemici li disegna
 * Renderer come sempre; qui ci sono tronchi, passerelle, pali, massi, corde, zattere, acqua e la parete di roccia attorno al portone
 * (tools/gen_estate_classica.py).
 */
final class Classic2D {
    private Classic2D() {}

    static final int LOG = 0, PLANK = 1, OAK = 2, OAK_S = 3, CHERRY = 4, CHERRY_S = 5, BOUGH = 6, PALM = 7, STEEL = 8, RAFT = 0, LIFT = 1;

    private static void post(Painter p, float x, float y0, float y1, float cam, float s) {
        int n = Math.max(1, Math.round((y1 - y0) / 2f));
        for (int k = 0; k < n; k++) p.image(Img.O2_POST, (x - cam - 0.135f) * s, (y0 + (y1 - y0) * k / n) * s, 0.27f * s, (y1 - y0) / n * s + 1f, false, 1f);
    }

    /** Un tronco (o una fila d'assi) lungo n caselle, posato con la cima alla riga y. */
    /** from = da quale pezzo della trama si comincia: è legato al tronco, non a dove si trova, così quelli che si muovono non cambiano disegno. */
    static void beam(Painter p, int kind, float x, float y, float n, float cam, float s, int from) {
        boolean log = kind == LOG;
        float x0 = (x - cam) * s, up = log ? 14f / 96f : 0f, h = log ? 74f / 96f : 40f / 96f, e = log ? 0.12f : 0f;
        for (float a = e; a < n - e - 0.01f; a += 1f) {
            float l = Math.min(1f, n - e - a), u = (from + (int) a & 3) / 4f;
            float xa = Math.round(x0 + a * s), xb = Math.round(x0 + (a + l) * s);
            p.quad(log ? Img.O2_LOG : Img.O2_BOARD, u, 0f, u + 0.25f * l, 1f, xa, (y - up) * s, xb, (y - up) * s, h * s, 1f);
        }
        if (!log) return;
        for (int k = 0; k < 2; k++) p.image(Img.O2_LOGEND, x0 + (k == 0 ? 0f : n * s - 0.31f * s), y * s, 0.31f * s, 60f / 96f * s, k == 1, 1f);
    }

    private static float lip(Level lv, int x, int y) { return lv.get(x, y) == Level.STONE || lv.get(x, y) == Level.FAKE ? 0.2f : lv.get(x, y) == Level.GROUND || lv.get(x, y) == Level.FAKE_GROUND ? lv.theme >= 6 ? 0.2f : 0.08f : 0f; }

    /** L'immagine della parete di fondo: in montagna secondo la stanza (1 terra, 2 galleria, 3 cristalli, 4 ghiaccio), altrove quella del mondo. */
    private static int back(Level lv, int kind, int y) { return lv.theme == 9 ? Img.MO_BACK + (y <= lv.snow && kind == 1 ? 3 : kind - 1) : Img.caveBg(lv.theme); }

    /**
     * Le stanze sotto terra. La parete di fondo si vede dove c'è un tetto, e continua un poco dietro la roccia davanti, così fra le due non resta mai aria; vicino a soffitto e pareti è in ombra.
     * Dove la stanza dà sull'aperto finisce con un orlo di roccia irregolare, non con un taglio.
     */
    private static void inside(Level lv, Painter p, float s, float cam, int x0, int x1, int y0, int y1) {
        if (lv.hollows.isEmpty()) return;
        for (int y = y0; y < y1; y++) for (int x = x0; x <= x1; x++) {
            int k = lv.inner(x, y); boolean in = k > 0;
            if (!in) { if (!hides(lv, x, y) || lv.slope(x, y)) continue; for (int i = -1; i <= 1 && k == 0; i++) for (int j = -1; j <= 1 && k == 0; j++) k = lv.inner(x + i, y + j); if (k == 0) continue; }
            int img = back(lv, k, y), n = lv.theme == 9 ? 8 : 4; float xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s), ya = Math.round(y * s), yb = Math.round((y + 1) * s), e = 0.3f / 1024f, u = Math.floorMod(x, n) / (float) n, v = Math.floorMod(y, n) / (float) n;
            p.quad(img, u + e, v + e, u + 1f / n - e, v + 1f / n - e, xa, ya, xb, ya, yb - ya, 1f);
            if (!in) continue;
            int m = (corner(lv, x, y) ? 1 : 0) + (corner(lv, x + 1, y) ? 2 : 0) + (corner(lv, x, y + 1) ? 4 : 0) + (corner(lv, x + 1, y + 1) ? 8 : 0); if (m > 0) p.cell(Img.MO_SHADE, m & 3, m >> 2, 4, 4, xa, ya, xb - xa, yb - ya, false);      // l'ombra della roccia, sfumata: gli spigoli delle caselle non si vedono
            if (hides(lv, x, y)) continue;                                        // dietro una finta parete: da fuori non deve vedersi niente
            if (y > 0 && lv.inner(x, y - 1) == 0 && !hides(lv, x, y - 1) && lv.get(x, y - 1) != Level.THIN) for (int i = 0; i < 12; i++) {      // aperta in alto (un camino): il bordo di dietro è frastagliato
                float xx = x + i / 12f, r = 0.34f + 0.16f * (float) Math.sin(xx * 2.3f + y) + 0.08f * (float) Math.sin(xx * 5.9f), xs = (xx - cam) * s, xe = (xx + 1f / 12f - cam) * s + 1f, h = r * s, ua = u + i / 12f / n; p.quad(img, ua, v + (1f - r) / n, ua + 1f / 12f / n, v + 1f / n - e, xs, ya - h, xe, ya - h, h + 1f, 1f);
                p.rect(xs, ya - h, xe - xs, 0.13f * s, 0xFF8A8078); p.rect(xs, ya - h, xe - xs, 0.035f * s, 0xFF2A2320);
            }
            for (int d = -1; d <= 1; d += 2) if (lv.inner(x + d, y) == 0 && !hides(lv, x + d, y)) for (int i = 0; i < 24; i++) {      // la bocca
                float yy = y + i / 24f, r = 0.44f + 0.24f * (float) Math.sin(yy * 1.9f + x) + 0.10f * (float) Math.sin(yy * 4.7f) + 0.03f * (float) Math.sin(yy * 11f), xo = d > 0 ? x + 1 : x - r, vv = v + i / 24f / n;
                float ua = Math.floorMod(x + d, n) / (float) n; ua = d > 0 ? ua : ua + (1f - r) / n; float xs = (xo - cam) * s, xe = (xo + r - cam) * s, h = s / 24f + 1f;
                p.quad(img, ua + e, vv, ua + r / n - e, vv + 1f / 24f / n, xs, yy * s, xe, yy * s, h, 1f); float rim = 0.13f * s; p.rect(d > 0 ? xe - rim : xs, yy * s, rim, h, 0xFF8A8078); p.rect(d > 0 ? xe - 0.035f * s : xs, yy * s, 0.035f * s, h, 0xFF2A2320);
            }
        }
    }
    /** Una delle quattro caselle attorno a quello spigolo è roccia? */
    private static boolean corner(Level lv, int x, int y) { return hides(lv, x, y) || hides(lv, x - 1, y) || hides(lv, x, y - 1) || hides(lv, x - 1, y - 1); }
    private static boolean dry(Level lv, int x, int y, boolean seen) { char c = lv.get(x, y); return lv.solid(x, y) || !seen && (c == Level.FAKE || c == Level.FAKE_GROUND); }
    private static boolean hides(Level lv, int x, int y) { char c = lv.get(x, y); return y >= lv.h || c == Level.GROUND || c == Level.STONE || c == Level.FAKE_GROUND || c == Level.FAKE || lv.slope(x, y); }

    static void behind(Game g, Painter p, float s, float sh) {
        Level lv = g.level;
        float cam = g.camX, a = cam - 1f, b = cam + g.viewW + 1f, t = g.time;
        int x0 = Math.max(0, (int) Math.floor(cam)), x1 = Math.min(lv.w - 1, (int) Math.floor(cam + g.viewW) + 1), y0 = Math.max(0, (int) g.camY - 1), y1 = Math.min(lv.h, (int) g.camY + 14);
        if (lv.theme == 5) { clouds(g, p, s, x0, x1, y0, y1); return; }
        if (lv.theme < 6 && x1 >= lv.flagX - 1) for (int y = y0; y < y1; y++) for (int x = x0; x <= x1; x++) if (lv.get(x, y) == Level.STONE) {      // la parete di roccia col portone
            float xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s), ya = Math.round(y * s), yb = Math.round((y + 1) * s);
            p.cell(Img.O2_CLIFF, x % 5, y % 5, 5, 5, xa, ya, xb - xa, yb - ya, false);
            if (lv.get(x - 1, y) != Level.STONE) { p.rect(xa, ya, 0.10f * s, yb - ya, 0x60FFFFFF & 0x38FFFFFF); }
            if (lv.get(x, y + 1) != Level.STONE && y + 1 < lv.flagBaseY) p.rect(xa, yb - 0.22f * s, xb - xa, 0.22f * s, 0x70201810);
        }
        inside(lv, p, s, cam, x0, x1, y0, y1);
        for (int[] q : lv.hollows) if (q.length == 4 && q[2] + 1 > a && q[0] < b) {      // dentro il tronco (o in una grotta): la parete di fondo, un filo sotto l'orlo irregolare di quella davanti
            float l = q[0] - lip(lv, q[0] - 1, (q[1] + q[3]) / 2), r = q[2] + 1 + lip(lv, q[2] + 1, (q[1] + q[3]) / 2), u = q[1] - lip(lv, (q[0] + q[2]) / 2, q[1] - 1), d = q[3] + 1 + lip(lv, (q[0] + q[2]) / 2, q[3] + 1);
            int img = Img.CH_HOLLOW;
            for (int y = (int) Math.floor(Math.max(y0, u) / 4f) * 4; y < Math.min(y1 + 1, d); y += 4) for (int x = (int) Math.floor(Math.max(x0, l) / 4f) * 4; x < Math.min(x1 + 1, r); x += 4) {
                float xa = Math.max(l, x), xb = Math.min(r, x + 4), ya = Math.max(u, y), yb = Math.min(d, y + 4), py = Math.round((ya) * s), px = Math.round((xa - cam) * s);
                if (xb > xa && yb > ya) p.quad(img, (xa - x) / 4f, (ya - y) / 4f, (xb - x) / 4f, (yb - y) / 4f, px, py, Math.round((xb - cam) * s), py, Math.round(yb * s) - py, 1f);
            }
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
            if (d[3] < OAK) { beam(p, d[3], d[0], d[1], d[2], cam, s, d[0]); continue; }
            if (d[3] == PALM) {                                        // palma: si sta sul ciuffo; la terza misura del ponte dice quanto è alta
                float tall = d.length > 4 ? d[4] : 5, ww = 4.9f, hh = ww * 700f / 620f, yt = d[1] + 0.25f - 226f / 700f * hh, cut = 0.52f, yc = yt + cut * hh, foot = d[1] + tall + 0.1f; boolean fl = (d[0] & 1) == 1;
                float xa = (d[0] + d[2] / 2f - (fl ? 300f / 620f : 320f / 620f) * ww - cam) * s, xb = xa + ww * s, ua = fl ? 1f : 0f, ub = 1f - ua;      // la chioma è sempre grande uguale (quanto l'appoggio): si allunga solo il tronco
                p.quad(Img.IS_PALM, ua, cut, ub, 1f, xa, yc * s, xb, yc * s, (foot - yc) * s, 1f); p.quad(Img.IS_PALM, ua, 0f, ub, cut, xa, yt * s, xb, yt * s, (yc - yt) * s + 0.5f, 1f); continue;
            }
            if (d[3] == STEEL) {                                       // passerella di grigliato
                float xa = (d[0] - cam) * s, w8 = d[2] * s, y8 = d[1] * s; p.rect(xa, y8, w8, 0.34f * s, 0xFF20242B); p.rect(xa, y8, w8, 0.09f * s, 0xFFB4BDCA); for (float q = 0.12f; q < d[2]; q += 0.25f) p.rect(xa + q * s, y8 + 0.13f * s, 0.11f * s, 0.15f * s, 0xFF77808E); p.rect(xa, y8 + 0.30f * s, w8, 0.06f * s, 0xFFE0A020); continue;
            }
            if (d[3] == BOUGH) {                                       // un ramo di ciliegio, con i suoi mazzi di fiori sotto e ai capi
                for (int k = 0; k < d[2]; k += 2) { float q = 1.5f + 0.4f * ((d[0] * 7 + k * 3) % 5) / 4f, yy = d[1] + 0.25f + 0.06f * (float) Math.sin(t * 1.4f + d[0] + k); p.image(Img.CH_CROWN + (k / 2 + d[0]) % 2, (d[0] + k + 0.8f - q / 2 - cam) * s, yy * s, q * s, q * 0.64f * s, (k & 2) == 0, 1f); }
                beam(p, LOG, d[0], d[1], d[2], cam, s, d[0]); continue;
            }
            boolean on = g.player.onGround && Math.abs(g.player.y + g.player.h - d[1]) < 0.05f && g.player.x + g.player.w > d[0] && g.player.x < d[0] + d[2];      // sotto il peso la chioma cede un poco
            boolean big = d[3] == OAK || d[3] == CHERRY; int cr = d[3] >= CHERRY ? Img.CH_CROWN : lv.theme == 1 ? Img.AU_CROWN : Img.O2_CROWN;
            float w = big ? 5.6f : 4.4f, h = big ? 3.4f : 3.0f, x = d[0] + d[2] / 2f - w / 2 + 0.03f * (float) Math.sin(t * 1.3f + d[0]), y = d[1] - 0.28f + (on ? 0.07f : 0f);
            p.image(big ? cr : cr + 1, (x - cam) * s, y * s, w * s, h * s, false, 1f);
        }
        for (int[] q : lv.boulders) if (q[0] + q[2] > a && q[0] < b)
            p.image(Img.O2_ROCK + (q[3] == 1 ? 0 : q[2] == 2 ? 1 : q[3] == 2 ? 2 : 3), (q[0] - cam - 14f / 96f) * s, (q[1] - 23f / 96f) * s, (q[2] + 28f / 96f) * s, (q[3] + 25f / 96f) * s, (q[0] & 1) == 1, 1f);
        machines(g, p, s, a, b);
        for (float[] q : lv.needles) if (q[0] + 2 > a && q[0] < b) {
            boolean set = q[4] == 3f; float j = q[4] == 1f ? 0.07f * (float) Math.sin(t * 75f) : set && q[5] < 0.3f ? 0.05f * (float) Math.sin(t * 60f) * (1f - q[5] / 0.3f) : 0f, y = q[6] - (set ? 0.12f : 0.28f);
            p.image(Img.NE_NEEDLE, (q[0] - 0.08f + j - cam) * s, y * s, 2.16f * s, (q[2] + 0.1f) * s, false, 1f);
            if (q[4] == 1f) for (int k = 0; k < 5; k++) { float u = (t * 2.6f + k * 0.2f) % 1f; p.rect((q[0] + 0.2f + 0.36f * k - cam) * s, (q[1] + 0.2f + 3.6f * u * u) * s, 0.09f * s, 0.09f * s, 0xFFF4FBFF); }
            if (set && q[5] < 0.5f) for (int k = 0; k < 9; k++) { float u = q[5] / 0.5f, dx = (k - 4) * 0.42f * u * 1.7f, yy = q[6] + q[2] - 1f - 1.5f * u * (1f - u) * (1.2f + 0.5f * (k % 3)); p.rect((q[0] + 0.93f + dx - cam) * s, yy * s, 0.15f * s, 0.15f * s, (int) (255 * (1f - u)) << 24 | 0xF4FBFF); }
        }
        for (int[] q : lv.flues) if (q[1] + 2 > a && q[0] - 1 < b) for (int d = 0; d < 2; d++) for (float y = q[2] + 0.30f + 0.36f * d; y < q[3] + 1f; y += 0.80f) {      // i ferri: gli stessi della via ferrata in 3D, arancioni dove passano le mani
            if (y < y0 - 1 || y > y1 + 1 || !lv.solid(d == 0 ? q[0] - 1 : q[1] + 1, (int) y)) continue; float xw = d == 0 ? q[0] : q[1] + 1, l = 0.44f, xa = (d == 0 ? xw - 0.06f : xw - l) - cam;
            p.rect(xa * s, (y - 0.02f) * s, (l + 0.06f) * s, 0.23f * s, 0xFF2A1C14); p.rect((xa + 0.03f) * s, (y + 0.01f) * s, l * s, 0.17f * s, 0xFFD98A3A); p.rect((xa + 0.03f) * s, (y + 0.02f) * s, l * s, 0.055f * s, 0xFFFFCF8A);
        }
        for (int y = y0; y < y1; y++) for (int x = x0; x <= x1; x++) if (lv.get(x, y) == Level.THIN) { boolean top = lv.get(x, y - 1) != Level.THIN; float xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s), ya = Math.round(y * s), yb = Math.round((y + 1) * s), u = (x & 1) * 0.5f, v = top ? 0f : 0.5f; p.quad(Img.NE_THIN, u, v, u + 0.5f, v + 0.5f, xa, ya, xb, ya, yb - ya, 1f); }
        if (g.thinT < 0.7f) for (int k = 0; k < 16; k++) { float u = g.thinT / 0.7f, vx = (k * 0.618f % 1f - 0.5f) * 9f, vy = -5f - 4f * (k * 0.37f % 1f); p.rect((g.thinX + 0.5f + vx * g.thinT - cam) * s, (g.thinY + vy * g.thinT + 16f * g.thinT * g.thinT) * s, 0.26f * s, 0.2f * s, (int) (235 * (1f - u)) << 24 | 0xBFE6FA); }
        for (float[] r : lv.ropes) {
            if (r[0] < a - 8 || r[0] > b + 8) continue;
            float an = Game.ropeAngle(r, t), kx = r[0] + r[2] * (float) Math.sin(an), ky = r[1] + r[2] * (float) Math.cos(an);
            if (lv.theme == 6) {                                         // nella giungla una liana vera, a pezzi lunghi due caselle
                float deg = -(float) Math.toDegrees(an); for (float d0 = 0f; d0 < r[2] + 0.4f; d0 += 1.9f) p.sprite(Img.IS_VINE, (r[0] + d0 * (float) Math.sin(an) - cam) * s, (r[1] + d0 * (float) Math.cos(an)) * s, 0.96f * s, 1.95f * s, 0.5f, 0f, deg, false, 1f);
                continue;
            }
            Renderer.rope(p, Img.FX_ROPE, (r[0] - cam) * s, r[1] * s, (kx - cam) * s, (ky + 0.45f) * s, 0.17f * s);
            p.sprite(Img.FX_ROPE, (kx - cam) * s, ky * s, 0.34f * s, 0.42f * s, 0.5f, 0.5f, -(float) Math.toDegrees(an), false, 1f);      // il nodo a cui ci si tiene
        }
        for (float[] q : lv.rollers) if (Math.max(q[0], q[1]) + 2 > a && Math.min(q[0], q[1]) - 2 < b) {
            for (int e = 0; e < 2; e++) p.image(Img.MO_DEN, (q[e] - 1.75f - cam) * s, (q[2] - 3.28f) * s, 3.5f * s, 3.33f * s, e == 1, 1f);
            float u = Sky2D.roll(q, t); if (u < 0f) { if (u > -0.8f) for (int k = 0; k < 3; k++) p.rect((q[0] - 0.8f + 0.6f * k + 0.1f * (float) Math.sin(t * 60f + k) - cam) * s, (q[2] - 0.25f - 0.5f * ((t * 3f + k * 0.4f) % 1f)) * s, 0.14f * s, 0.14f * s, 0xFFC8B8A0); continue; }
            float x = q[0] + (q[1] - q[0]) * u, len = Math.abs(q[1] - q[0]), k = Math.min(1f, Math.min(u, 1f - u) * len / 0.9f), d = 2f * Sky2D.ROLL * (0.55f + 0.45f * k); p.sprite(Img.MO_ROCK, (x - cam) * s, (q[2] - d / 2) * s, d * s, d * s, 0.5f, 0.5f, (float) Math.toDegrees((x - q[0]) / Sky2D.ROLL), false, Math.min(1f, 2f * k));
        }
        for (int i = 0; i < lv.movers.size() && i * 2 + 1 < g.moverPos.length; i++) {
            float[] m = lv.movers.get(i); float x = g.moverPos[i * 2], y = g.moverPos[i * 2 + 1], w = m[3];
            if (x + w < a || x > b) continue;
            if (m[0] == Sky2D.FLOAT) { p.sprite(Img.O2_RAFT, (x + w / 2 - cam) * s, (y + 0.2f) * s, w * s, 0.70f * s, 0.5f, 0.5f, 1.6f * (float) Math.sin(t * 1.5f + i), false, 1f); continue; }
            if (m[0] == Sky2D.SEED) { p.sprite(Img.CH_PUFF, (x + w / 2 - cam) * s, (y - 0.05f) * s, w * 1.12f * s, w * 0.85f * s, 0.5f, 0.05f, 4f * (float) Math.sin(t * 1.7f + i), false, 1f); continue; }
            if (m[8] == LIFT) {
                for (float q : new float[] {0.3f, w - 0.3f}) Renderer.rope(p, Img.FX_ROPE, (x + q - cam) * s, (m[9] + 0.4f) * s, (x + q - cam) * s, (y + 0.1f) * s, 0.14f * s);
                beam(p, LOG, x, y, w, cam, s, i);
            } else p.image(Img.O2_RAFT, (x - cam) * s, (y - 14f / 96f) * s, w * s, 66f / 96f * s, false, 1f);
        }
    }

    /** I nastri: davanti al terreno, che li coprirebbe. */
    static void belts(Game g, Painter p, float s, float a, float b) {
        Level lv = g.level; float cam = g.camX, t = g.time;
        for (float[] q : lv.belts) if (q[1] > a && q[0] < b) {
            for (int x = (int) Math.max(q[0], Math.floor(a)); x <= Math.min(q[1], b); x++) {
                float u = ((x - t * q[3]) / 2f) % 1f; if (u < 0) u += 1f; float xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s), y = q[2] * s, k = Math.min(1f, (1f - u) / 0.5f), xm = Math.round(xa + (xb - xa) * k); boolean back = q[3] < 0;
                p.sprite(Img.FA_ROLLER, (x + 0.5f - cam) * s, y + 0.33f * s, 0.40f * s, 0.40f * s, 0.5f, 0.5f, t * q[3] * 260f, false, 1f);
                if (!back) { p.quad(Img.FA_BELT, u, 0f, u + 0.5f * k, 0.18f, xa, y, xm, y, 0.18f * s, 1f); if (xb > xm) p.quad(Img.FA_BELT, 0f, 0f, 0.5f * (1f - k), 0.18f, xm, y, xb, y, 0.18f * s, 1f); }
                else { float v = 1f - u; float k2 = Math.min(1f, v / 0.5f); float xn = Math.round(xa + (xb - xa) * k2); p.quad(Img.FA_BELT, v, 0f, v - 0.5f * k2, 0.18f, xa, y, xn, y, 0.18f * s, 1f); if (xb > xn) p.quad(Img.FA_BELT, 1f, 0f, 1f - 0.5f * (1f - k2), 0.18f, xn, y, xb, y, 0.18f * s, 1f); }
                p.rect(xa, y + 0.50f * s, xb - xa, 0.12f * s, 0xFF23262C);
            }
        }
    }

    /** Presse, gru e raggi. */
    private static void machines(Game g, Painter p, float s, float a, float b) {
        Level lv = g.level; float cam = g.camX, t = g.time;
        for (float[] m : lv.magnets) if (m[1] + 2 > a && m[0] - 2 < b) {
            float x0 = m[0] - 1.6f, x1 = m[1] + 1.6f, x = Sky2D.crane(m, t); p.rect((x0 - cam) * s, (m[2] - 0.30f) * s, (x1 - x0) * s, 0.30f * s, 0xFF4A5160); p.rect((x0 - cam) * s, (m[2] - 0.30f) * s, (x1 - x0) * s, 0.07f * s, 0xFFB9C2CF); p.rect((x0 - cam) * s, (m[2] - 0.05f) * s, (x1 - x0) * s, 0.05f * s, 0xFF14171C);
            for (float q = x0 + 0.4f; q < x1; q += 1.2f) p.rect((q - cam) * s, (m[2] - 0.22f) * s, 0.10f * s, 0.10f * s, 0xFFE0B030);
            p.rect((x - 0.45f - cam) * s, (m[2] - 0.12f) * s, 0.9f * s, 0.30f * s, 0xFFE0A020); p.rect((x - 0.05f - cam) * s, (m[2] + 0.15f) * s, 0.10f * s, (m[5] - 1.35f) * s, 0xFF20242B);
            p.image(Img.FA_MAGNET, (x - 0.86f - cam) * s, (m[2] + m[5] - 1.34f) * s, 1.72f * s, 1.34f * s, false, 1f);
            boolean on = g.hang >= Game.MAGNET && lv.magnets.get(g.hang - Game.MAGNET) == m; for (int k = 0; k < 3; k++) { float u = (t * 1.6f + k / 3f) % 1f, w = 0.9f + 0.7f * u; p.rect((x - w / 2 - cam) * s, (m[2] + m[5] + 0.12f + 0.9f * u) * s, w * s, 0.045f * s, (int) ((on ? 220 : 120) * (1f - u)) << 24 | 0x9FE0FF); }
        }
        for (float[] q : lv.presses) if (q[0] + q[1] > a && q[0] < b) {
            float bot = Sky2D.press(q, t), top = bot - q[6], j = Sky2D.shaking(q, t) ? 0.05f * (float) Math.sin(t * 70f) : 0f, w = q[1]; boolean stone = lv.theme != 8;
            float st = q[2] - q[6] - 6f; for (int y = (int) Math.floor(q[2] - q[6] - 0.05f), k = 0; k < 9; y--, k++) if (lv.get((int) q[0] + 1, y) != Level.EMPTY) { st = y + 0.5f; break; }
            if (stone) { Renderer.rope(p, Img.FX_ROPE, (q[0] + w * 0.25f - cam) * s, st * s, (q[0] + w * 0.25f - cam) * s, (top + 0.2f) * s, 0.2f * s); Renderer.rope(p, Img.FX_ROPE, (q[0] + w * 0.75f - cam) * s, st * s, (q[0] + w * 0.75f - cam) * s, (top + 0.2f) * s, 0.2f * s); }
            else { p.rect((q[0] + w * 0.36f - cam) * s, st * s, w * 0.28f * s, (top + 0.2f - st) * s, 0xFF8A93A0); p.rect((q[0] + w * 0.40f - cam) * s, st * s, w * 0.07f * s, (top + 0.2f - st) * s, 0xFFDCE2EA); p.rect((q[0] + w * 0.36f - cam) * s, st * s, 0.05f * s, (top + 0.2f - st) * s, 0xFF16181C); p.rect((q[0] + w * 0.64f - 0.05f - cam) * s, st * s, 0.05f * s, (top + 0.2f - st) * s, 0xFF16181C); }
            p.image(!stone ? Img.FA_PRESS : lv.theme == 7 ? Img.DE_PRESS : Img.IS_PRESS, (q[0] + j - cam) * s, top * s, w * s, q[6] * s, false, 1f);
        }
        for (float[] q : lv.beams) if (q[0] > a - 1 && q[0] < b) {
            float on = Sky2D.beam(q, t), x = (q[0] + 0.5f - cam) * s, y0 = q[1] * s, h = (q[2] - q[1]) * s;
            for (int k = 0; k < 2; k++) { float y = k == 0 ? y0 : y0 + h - 0.35f * s; p.rect(x - 0.34f * s, y, 0.68f * s, 0.35f * s, 0xFF2A2E36); p.rect(x - 0.26f * s, y + 0.06f * s, 0.52f * s, 0.23f * s, on == 1f ? 0xFFFF5040 : on > 0f && (int) (t * 12f) % 2 == 0 ? 0xFFFFC040 : 0xFF6A2A26); }
            if (on == 1f) { float f = 0.85f + 0.15f * (float) Math.sin(t * 50f); p.rect(x - 0.24f * s * f, y0 + 0.3f * s, 0.48f * s * f, h - 0.6f * s, 0x50FF3020); p.rect(x - 0.12f * s, y0 + 0.3f * s, 0.24f * s, h - 0.6f * s, 0xC0FF5040); p.rect(x - 0.045f * s, y0 + 0.3f * s, 0.09f * s, h - 0.6f * s, 0xFFFFF0E0); }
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
        belts(g, p, s, cam - 1f, cam + g.viewW + 1f);
        int qa = Math.max(0, (int) Math.floor(cam)), qb = Math.min(lv.w - 1, (int) Math.floor(cam + g.viewW) + 1), qc = Math.max(0, (int) g.camY - 1), qd = Math.min(lv.h, (int) g.camY + 14);
        for (int y = qc; y < qd; y++) for (int x = qa; x <= qb; x++) if (lv.get(x, y) == Level.QUICK) {      // sabbie mobili: davanti al robot, che ci sprofonda dentro
            boolean top = lv.get(x, y - 1) != Level.QUICK; float xa = Math.round((x - cam) * s), xb = Math.round((x + 1 - cam) * s), dy = top ? 0.10f + 0.05f * (float) Math.sin(t * 1.3f + x * 0.8f) : 0f, u = (((x & 3) + t * 0.10f) % 4f) / 4f, k = Math.min(1f, (1f - u) / 0.25f), xm = Math.round(xa + (xb - xa) * k), ya = (y + dy) * s, h = Math.round((y + 1) * s) - ya;
            if (xm > xa) p.quad(Img.DE_QUICK, u, top ? 0f : 0.35f, u + 0.25f * k, 1f, xa, ya, xm, ya, h, 1f); if (xb > xm) p.quad(Img.DE_QUICK, 0f, top ? 0f : 0.35f, 0.25f * (1f - k), 1f, xm, ya, xb, ya, h, 1f);
            if (top) { p.rect(xa, ya, xb - xa, 0.05f * s, 0xC0FFE9B8); for (int i = 0; i < 2; i++) { float v = (t * 0.45f + x * 0.37f + i * 0.5f) % 1f; p.rect(xa + (0.2f + 0.5f * i) * s, ya + 0.16f * s, 0.30f * v * s, 0.035f * s, (int) (150 * (1f - v)) << 24 | 0x5A3512); } }
        }
        boolean seen = !lv.tides.isEmpty() && Renderer.behindFake(lv, g.player);                          // dietro una finta parete l'acqua si vede solo quando ci si è dentro
        for (float[] q : lv.tides) if (q[1] > cam && q[0] < cam + g.viewW) {                              // la marea: velo d'acqua davanti a tutto, con le onde in cima
            float y = Sky2D.tide(q, t), x0 = Math.max(q[0], cam), x1 = Math.min(q[1], cam + g.viewW), xa = (x0 - cam) * s, w = (x1 - x0) * s; 
            for (int x = (int) Math.floor(x0); x < x1; x++) {             // solo dove c'è posto: la terra resta asciutta
                float xl = Math.round((Math.max(x0, x) - cam) * s), xr = Math.round((Math.min(x1, x + 1) - cam) * s); int low = Math.min(lv.h, (int) g.camY + 14);
                for (int yy = (int) Math.floor(y + 0.18f); yy < low; yy++) if (!dry(lv, x, yy, seen)) { float ya = Math.max(y + 0.18f, yy); int e = yy; while (e + 1 < low && !dry(lv, x, e + 1, seen)) e++; p.rect(xl, ya * s, xr - xl, (e + 1 - ya) * s, 0x662A9FC8); float yd = Math.max(ya, y + 2.5f); if (e + 1 > yd) p.rect(xl, yd * s, xr - xl, (e + 1 - yd) * s, 0x301A6FA8); yy = e; }
            }
            for (int x = (int) Math.floor(x0); x < x1; x++) { float l = Math.max(x0, x), rr = Math.min(x1, x + 1); if (dry(lv, x, (int) Math.floor(y + 0.2f), seen)) continue; float u = ((x * 64 - ((int) (t * 40f) & 255)) & 255) / 256f, k = Math.min(1f, (1f - u) / 0.25f), xl = Math.round((l - cam) * s), xr = Math.round((rr - cam) * s), xm = Math.round(xl + (xr - xl) * k), yy = (y - 0.12f + 0.05f * (float) Math.sin(t * 1.9f + x * 0.7f)) * s;
                if (xm > xl) p.quad(Img.SP_WATER, u, 0f, u + 0.25f * k, 0.5f, xl, yy, xm, yy, 0.75f * s, 0.9f); if (xr > xm) p.quad(Img.SP_WATER, 0f, 0f, 0.25f * (1f - k), 0.5f, xm, yy, xr, yy, 0.75f * s, 0.9f); }
        }
        for (float[] q : lv.bubbles) if (q[0] > cam - 1 && q[0] < cam + g.viewW + 1) for (int i = 0; i < 9; i++) {      // bollicine: dove c'è aria dietro, qualcosa filtra
            float top = 1e9f; for (float[] w : lv.tides) if (q[0] > w[0] - 1 && q[0] < w[1] + 1) top = Math.min(top, Sky2D.tide(w, t)); if (top > q[1]) continue; float ph = t * 0.42f + i / 9f + 0.06f * (i % 3), u = ph % 1f, z = (0.12f + 0.10f * (i * 0.37f % 1f)) * (0.6f + 0.6f * u), y = q[1] - (q[1] - top - 0.15f) * u, x = q[0] + 0.16f * (float) Math.sin(t * 3f + i * 2f) + 0.35f * u * (i % 2 == 0 ? 1f : 0.4f);
            if (ph % 3f < 2.2f) p.image(Img.HIT_RING, (x - z - cam) * s, (y - z) * s, 2 * z * s, 2 * z * s, false, 0.9f * (1f - u * u * u));
        }
        for (float[] q : lv.gusts) if (q[1] > cam && q[0] < cam + g.viewW) {                              // sabbia (o neve) portata dalla raffica
            float f = Sky2D.gust(q, t), so = Sky2D.soon(q, t), per = q[2], ph = t / per + q[3], n = (float) Math.floor(ph), u = ph - n, run = n * 2f + (u < 0.5f ? 1f - (float) Math.cos(Math.PI * u / 0.5f) : 2f), dir = Math.signum(q[4]); int col = lv.snow > 0 ? 0xFFFFFF : 0xF6D79A;
            int cnt = (int) ((q[1] - q[0]) * 5f); for (int i = 0; i < cnt; i++) { float hx = (i * 0.6180339f) % 1f, hy = (i * 0.7548777f) % 1f, x = q[0] + (((hx * (q[1] - q[0]) + dir * (run * 7f * (0.7f + 0.6f * hy) + t * 0.3f)) % (q[1] - q[0])) + (q[1] - q[0])) % (q[1] - q[0]), yy = g.camY + 12.5f * hy, al = Math.max(0.10f * so, f); if (al > 0.03f && x > cam - 1 && x < cam + g.viewW + 1) p.rect((x - cam) * s, yy * s, (0.25f + 1.5f * f) * s, 0.045f * s, (int) (al * (90 + 110 * hx)) << 24 | col); }
        }
        if (g.splash != null) {
            float u = g.splash[2], x = g.splash[0] - cam, y = g.splash[1], k = 1.6f + 1.8f * u, up = 1.5f * (float) Math.sin(Math.PI * Math.min(1f, u * 1.4f + 0.12f));
            if (up > 0.02f) p.image(Img.FX_SPLASH, (x - k / 2) * s, (y - up) * s, k * s, (up + 0.25f) * s, false, Math.max(0f, 1f - u));
        }
    }
}
