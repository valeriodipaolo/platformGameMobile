package com.valeriodipaolo.platformgame.core;

/** Rettangolo che si muove nel livello e urta contro le caselle solide. x,y = angolo in alto a sinistra, in caselle. */
public class Body {
    public float x, y, w, h, vx, vy;
    public boolean onGround, hitWall;
    /** Casella colpita con la testa nell'ultimo passo (-1 se nessuna). */
    public int headTx = -1, headTy = -1;

    private static final float EPS = 0.001f;

    public boolean overlaps(Body o) {
        return x < o.x + o.w && x + w > o.x && y < o.y + o.h && y + h > o.y;
    }

    /**
     * Il centro dei piedi sta su un pendio nella riga ty: allora la casella solida accanto (in cima alla salita o in fondo alla
     * discesa) non fa da muro né da appoggio; conta la superficie inclinata.
     */
    private boolean slopeGoverns(Level lv, int tx, int ty) {
        int cx = (int) Math.floor(x + w / 2);
        char c = lv.get(cx, ty);                           // solo la casella in cima al pendio, non un muro dalla parte bassa
        return c == Level.SLOPE_UP || c == Level.SLOPE_U2 ? tx == cx + 1 : (c == Level.SLOPE_DN || c == Level.SLOPE_D1) && tx == cx - 1;
    }

    /** Pendii: i piedi (al centro) poggiano sulla superficie inclinata; scendendo a terra la si segue senza saltellare. */
    private void slope(Level lv, boolean wasGround) {
        float cx = x + w / 2, bot = y + h;
        int tx = (int) Math.floor(cx);
        for (int ty = (int) Math.floor(bot - 1f); ty <= (int) Math.floor(bot + (wasGround ? 0.75f : 0f)); ty++) {
            float s = lv.slopeTop(tx, ty, cx);
            if (Float.isNaN(s)) continue;
            if (bot >= s - 0.001f && bot <= ty + 1.001f || wasGround && bot < s && s - bot < 0.75f) {
                y = s - h; vy = 0; onGround = true;
                return;
            }
        }
    }

    public void move(Level lv, float dt) {
        hitWall = false;
        headTx = headTy = -1;

        boolean wasGround = onGround;
        // in cima a un pendio i piedi sono appena dentro la casella piana accanto: un gradino di pochi centesimi si sale da soli
        x += vx * dt;
        int y0 = (int) Math.floor(y), y1 = (int) Math.floor(y + h - EPS);
        if (vx > 0) {
            int tx = (int) Math.floor(x + w - EPS);
            for (int ty = y0; ty <= y1; ty++) {
                if (lv.solid(tx, ty) && !slopeGoverns(lv, tx, ty) && !(ty == y1 && wasGround && y + h - ty < 0.25f && !lv.solid(tx, ty - 1))) { x = tx - w; vx = 0; hitWall = true; break; }
            }
        } else if (vx < 0) {
            int tx = (int) Math.floor(x);
            for (int ty = y0; ty <= y1; ty++) {
                if (lv.solid(tx, ty) && !slopeGoverns(lv, tx, ty) && !(ty == y1 && wasGround && y + h - ty < 0.25f && !lv.solid(tx, ty - 1))) { x = tx + 1; vx = 0; hitWall = true; break; }
            }
        }

        float prevBottom = y + h;
        y += vy * dt;
        onGround = false;
        int x0 = (int) Math.floor(x), x1 = (int) Math.floor(x + w - EPS);
        if (vy > 0) {
            int ty = (int) Math.floor(y + h - EPS);
            for (int tx = x0; tx <= x1; tx++) {
                if (slopeGoverns(lv, tx, ty)) continue;
                // per i nemici il finto prato è prato: dentro la finta parete ci vanno e tornano, e così la indicano a chi gioca
                // la finta parete regge chi ci arriva da sopra (sembra pietra), ma di lato ci si passa
                char ct = lv.get(tx, ty);
                if (lv.solid(tx, ty) || ((ct == Level.FAKE && !(this instanceof Enemy && lv.get(tx, ty - 1) == Level.FAKE) || ct == Level.CLOUD) && prevBottom <= ty + 0.02f)
                        || ct == Level.FAKE_GROUND && this instanceof Enemy) { y = ty - h; vy = 0; onGround = true; break; }
            }
        }
        if (vy >= 0) slope(lv, wasGround);
        if (vy < 0) {
            int ty = (int) Math.floor(y);
            float cx = x + w / 2, best = Float.MAX_VALUE;
            for (int tx = x0; tx <= x1; tx++) {
                if (lv.solid(tx, ty)) {
                    float d = Math.abs(tx + 0.5f - cx);
                    if (d < best) { best = d; headTx = tx; headTy = ty; }
                }
            }
            if (headTx >= 0) {
                int hits = 0;
                for (int tx = x0; tx <= x1; tx++) if (lv.solid(tx, ty)) hits++;
                // spigolo: se tocca solo per un soffio, scivola di lato e continua a salire
                float ov = Math.min(x + w, headTx + 1) - Math.max(x, headTx);
                if (hits == 1 && ov < 0.28f && x1 > x0) {
                    if (headTx == x0) { x = headTx + 1 + EPS; headTx = headTy = -1; }
                    else if (headTx == x1) { x = headTx - w - EPS; headTx = headTy = -1; }
                }
                if (headTx >= 0) { y = ty + 1; vy = 0; }
            }
        }
    }
}
