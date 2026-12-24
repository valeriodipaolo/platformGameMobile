package com.valeriodipaolo.platformgame.core3d;

/**
 * Un oggetto dello scenario che si tocca davvero: ci si sbatte contro, ci si salta sopra e ci si cammina. Colonne cadute, muri, menhir,
 * massi, acquedotti, isole sospese: ogni cosa disegnata accanto al sentiero ha qui la sua forma.
 */
final class Solid {
    static final int CYL = 0, BOX = 1, LOG = 2, DOME = 3;
    final int kind;
    /** Centro, faccia di sotto e di sopra (per il tronco coricato e il masso y1 è il punto più alto). */
    final float x, z, y0, y1;
    /** Cilindro e masso: a = raggio. Scatola: mezze misure a (di traverso) e b (lungo il suo asse). Tronco: a = mezza lunghezza, b = raggio. */
    final float a, b;
    /** Verso dell'asse (coseno e seno). */
    final float c, s;
    /** Ascensore: escursione, e di quanto è salito adesso (lo aggiorna World3D). */
    float amp, dy;
    /** Scotta: chi ci sta sopra si brucia (i bracieri). */
    boolean hot;

    Solid(int kind, float x, float z, float y0, float y1, float a, float b, float ang) {
        this.kind = kind; this.x = x; this.z = z; this.y0 = y0; this.y1 = y1; this.a = a; this.b = b;
        c = (float) Math.cos(ang); s = (float) Math.sin(ang);
    }

    /** Ingombro massimo dal centro. */
    float reach() { return kind == CYL || kind == DOME ? a : (float) Math.sqrt(a * a + b * b); }

    /** Quota della superficie sopra (px, pz), allargando la sagoma di grow; NaN se si è fuori. */
    float top(float px, float pz, float grow) { return dy + shape(px, pz, grow); }

    private float shape(float px, float pz, float grow) {
        float dx = px - x, dz = pz - z;
        switch (kind) {
            case CYL: { float r = a + grow; return dx * dx + dz * dz < r * r ? y1 : Float.NaN; }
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
