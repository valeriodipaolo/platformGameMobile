package com.valeriodipaolo.platformgame.core3d;

/**
 * Un oggetto dello scenario che si tocca davvero: ci si sbatte contro, ci si salta sopra e ci si cammina. Colonne cadute, muri, menhir,
 * massi, acquedotti, isole sospese: ogni cosa disegnata accanto al sentiero ha qui la sua forma.
 */
final class Solid {
    static final int CYL = 0, BOX = 1, LOG = 2, DOME = 3, ISLE = 4;
    final int kind;
    /** Centro, faccia di sotto e di sopra (per il tronco coricato e il masso y1 è il punto più alto). */
    float x, z;
    final float y0, y1;
    /** Cilindro e masso: a = raggio. Scatola: mezze misure a (di traverso) e b (lungo il suo asse). Tronco: a = mezza lunghezza, b = raggio. */
    final float a, b;
    /** Verso dell'asse (coseno e seno). */
    final float c, s;
    /** Isola: grandezza, seme della forma (SkyfallScene.buildCap) e giro. */
    int seed;
    /** Isola: quanto è stirata in altezza la forma. */
    float tall = 1.35f;
    /** Ascensore: escursione, e di quanto è salito adesso (lo aggiorna World3D). */
    float amp, dy;
    /** Masso che viaggia: la riga di World3D.sights che dice come (SkyProps.travel); null se sta fermo. */
    float[] track;
    /** Scotta: chi ci sta sopra si brucia (i bracieri). */
    boolean hot;
    /** Isola a picco: non si stringe scendendo (i faraglioni del lago). */
    boolean sheer;

    Solid(int kind, float x, float z, float y0, float y1, float a, float b, float ang) {
        this.kind = kind; this.x = x; this.z = z; this.y0 = y0; this.y1 = y1; this.a = a; this.b = b;
        c = (float) Math.cos(ang); s = (float) Math.sin(ang);
    }

    /** Ingombro massimo dal centro. */
    float reach() { return kind == CYL || kind == DOME ? a : kind == ISLE ? 1.25f * a : (float) Math.sqrt(a * a + b * b); }

    /** Quota della superficie sopra (px, pz), allargando la sagoma di grow; NaN se si è fuori. */
    float top(float px, float pz, float grow) { return dy + shape(px, pz, grow); }

    /**
     * Di quanto un corpo largo grow, tra le quote lo e hi, è entrato di lato in questa forma; 0 se è libero. out = verso per uscirne.
     * L'isola si stringe scendendo, come la roccia che si vede: sotto l'orlo c'è posto.
     */
    float depth(float px, float pz, float lo, float hi, float grow, float[] out) {
        float dx = px - x, dz = pz - z, l = (float) Math.sqrt(dx * dx + dz * dz), r, bottom = y0 + dy, up = y1 + dy;
        if (l > reach() + grow + 0.1f) return 0f;
        if (kind == BOX || kind == LOG) {
            if (hi <= bottom || lo >= up) return 0f;
            float u = dx * c + dz * s, v = -dx * s + dz * c, hu = kind == BOX ? b : a, hv = kind == BOX ? a : b;
            if (kind == LOG && lo > up - b) { float k = (lo - up + b) / b; hv = b * (float) Math.sqrt(Math.max(0f, 1f - k * k)); }      // più su il tronco è tondo
            float du = hu + grow - Math.abs(u), dv = hv + grow - Math.abs(v);
            if (du <= 0f || dv <= 0f) return 0f;
            if (du < dv) { float g = u < 0 ? -1f : 1f; out[0] = c * g; out[1] = s * g; return du; }
            float g = v < 0 ? -1f : 1f;
            out[0] = -s * g; out[1] = c * g;
            return dv;
        }
        if (kind == ISLE) {
            float top = top(px, pz, 9f * a), drop = top - Math.min(hi, top - 0.01f);
            float qx = dx * c - dz * s, qz = dx * s + dz * c, t = drop / (1.75f * tall * a);
            if (lo >= top || t >= 1f && !sheer) return 0f;
            r = sheer ? a * SkyfallScene.rim(Math.atan2(qz, qx), seed) * (drop < 0.4f ? 0.98f : 0.92f) : a * SkyfallScene.rim(Math.atan2(qz, qx), seed) * (float) Math.pow(1f - t, 0.62);
        } else {
            if (hi <= bottom || lo >= up) return 0f;
            r = a;
            if (kind == DOME && lo > bottom) { float k = (lo - bottom) / (up - bottom); r = a * (float) Math.sqrt(Math.max(0f, 1f - k * k)); }
        }
        if (l >= r + grow) return 0f;
        out[0] = l < 1e-3f ? 1f : dx / l; out[1] = l < 1e-3f ? 0f : dz / l;
        return r + grow - l;
    }

    private float shape(float px, float pz, float grow) {
        float dx = px - x, dz = pz - z;
        switch (kind) {
            case CYL: { float r = a + grow; return dx * dx + dz * dz < r * r ? y1 : Float.NaN; }
            case ISLE: {                                                       // la stessa cima che si vede: bordo irregolare, gobbe comprese
                float qx = (dx * c - dz * s) / a, qz = (dx * s + dz * c) / a, r = (float) Math.sqrt(qx * qx + qz * qz), m = SkyfallScene.rim(Math.atan2(qz, qx), seed);
                if (r >= m + grow / a) return Float.NaN;
                if (r > m) { qx *= m / r; qz *= m / r; }
                return y1 + tall * a * SkyfallScene.capY(qx, qz, seed);
            }
            case DOME: {
                float r = a + grow, d2 = dx * dx + dz * dz;
                if (d2 >= r * r) return Float.NaN;
                float in = Math.max(0f, (float) Math.sqrt(d2) - grow) / a;
                return y0 + (y1 - y0) * (float) Math.sqrt(Math.max(0f, 1f - in * in));
            }
            default: {
                float u = dx * c + dz * s, v = -dx * s + dz * c;             // u lungo l'asse, v di traverso
                if (kind == BOX) return Math.abs(u) < b + grow && Math.abs(v) < a + grow ? y1 : Float.NaN;
                if (Math.abs(u) >= a + grow || Math.abs(v) >= b + grow) return Float.NaN;
                float in = Math.max(0f, Math.abs(v) - grow) / b;
                return y1 - b + b * (float) Math.sqrt(Math.max(0f, 1f - in * in));
            }
        }
    }
}
