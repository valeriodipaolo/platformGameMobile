package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Dove stanno e quanto sono grandi le cose attorno al sentiero del cielo: massi, colonne spezzate, rocchi caduti, muri, menhir, alberi,
 * bracieri, acquedotti, isole. Una sola descrizione per chi le disegna (Ridge, SkyDecor) e per chi ci sbatte contro (Solid): quello che
 * si vede è quello che si tocca.
 */
final class SkyProps {
    /** {tipo, x, y, z, ...}: BLOCK sx sy sz tono; DRUM raggio lunghezza angolo tono; COLUMN raggio altezza seme; ROCK rx ry rz seme tono. */
    static final int BLOCK = 0, DRUM = 1, COLUMN = 2, ROCK = 3;
    final List<float[]> pieces = new ArrayList<float[]>();
    final List<Solid> solids = new ArrayList<Solid>();
    /** Le rocce che vanno su e giù. */
    final List<Solid> lifts = new ArrayList<Solid>();
    /** I massi che viaggiano (giostre e traghetti): portano con sé chi ci sta sopra. */
    final List<Solid> trips = new ArrayList<Solid>();
    private Solid[][] rows = new Solid[0][];
    private static final Solid[] NONE = new Solid[0];

    /** Caso legato al posto, non all'ordine in elenco: aggiungere una cosa non cambia le altre. */
    static Random seed(World3D w, int i) { float[] d = w.sights.get(i); return new Random(com.valeriodipaolo.platformgame.core.Levels.origin(w.levelNo) * 7919L + Math.round(d[1] * 10f) * 104729L + Math.round(d[3] * 10f) * 1299709L + SALT); }
    private static final long SALT = 5;

    SkyProps(World3D w) {
        Flank f = w.flank;
        for (int i = 0; i < w.sights.size(); i++) {
            float[] d = w.sights.get(i);
            Random r = seed(w, i);
            float t = d[0], x = d[1], z = d[3], k = d[4], ang = d[5];
            if (t == SkyDecor.WALL) wall(f, x, z, k, ang, r);
            else if (t == SkyDecor.FALLEN) fallen(f, x, z, k, ang, r);
            else if (t == SkyDecor.MENHIR) { float y = f.y(x, z); if (y > -4f) solids.add(new Solid(Solid.CYL, x, z, y - 1f, y - 0.4f + 0.97f * (k + 0.4f), 0.19f * k, 0, 0)); }
            else if (t == SkyDecor.TREE) { float y = f.y(x, z); if (y > -4f) solids.add(new Solid(Solid.CYL, x, z, y - 1f, y + 0.62f * k, 0.06f * k + 0.05f, 0, 0)); }
            else if (t == SkyDecor.BRAZIER) { float y = f.y(x, z); Solid b = new Solid(Solid.CYL, x, z, y - 1f, y + 1.14f, 0.46f, 0, 0); b.hot = true; solids.add(b); }
            else if (t == SkyDecor.FOUNT) { float y = f.y(x, z); solids.add(new Solid(Solid.CYL, x, z, y - 1f, y + 0.62f, k, 0, 0)); solids.add(new Solid(Solid.CYL, x, z, y - 1f, y + 1.75f, 0.42f * k, 0, 0)); }
            else if (t == SkyDecor.AQUEDUCT) aqueduct(w, d, i);
            else if (t == SkyDecor.ISLE) { Solid s = isle(x, z, d[2], k, ang, i); s.sheer = w.wood; solids.add(s); }
            else if (t == SkyDecor.STUMP) { pieces.add(new float[] {Wood.STUMP, x, Wood.lake(w, z) - 1.2f, z, k, d[2] - Wood.lake(w, z) + 1.2f}); solids.add(new Solid(Solid.CYL, x, z, -20f, d[2], k, 0, 0)); }
            else if (t == SkyDecor.LIFT) { Solid s = w.wood ? deck(x, z, d[2], k) : isle(x, z, d[2], k, z, i); s.amp = ang; s.dy = lift(ang, z, w.time); solids.add(s); lifts.add(s); }
            else if (t == SkyDecor.ORBIT || t == SkyDecor.FERRY) { Solid s = w.wood ? deck(x, z, d[2], k) : isle(x, z, d[2], k, ang, i); s.track = d; solids.add(s); trips.add(s); move(s, w.time); }
        }
        scatter(w, f);
        index(w.length + 40);
    }

    /** i = posto nell'elenco: decide quale delle tre forme (SkyDecor). */
    /** Dove sta adesso un masso che viaggia: out = {x, y, z}. Il traghetto rallenta agli estremi e aspetta un attimo. */
    static void travel(float[] d, float t, float[] out) {
        if (d[0] == SkyDecor.ORBIT) { float a = d[5] + d[7] * t; float c = d[6] * (float) Math.cos(a), q = d[6] * (float) Math.sin(a); if (d.length > 8) { out[0] = d[1]; out[1] = d[2] + q; out[2] = d[3] + c; } else { out[0] = d[1] + c; out[1] = d[2]; out[2] = d[3] + q; } return; }
        float u = t / d[9] + d[5];
        u = 2f * (u - (float) Math.floor(u)); if (u > 1f) u = 2f - u;                  // andata e ritorno
        u = Math.max(0f, Math.min(1f, (u - 0.07f) / 0.86f)); u = u * u * (3 - 2 * u) * 0.5f + u * 0.5f;
        out[0] = d[1] + (d[6] - d[1]) * u; out[1] = d[2] + (d[7] - d[2]) * u; out[2] = d[3] + (d[8] - d[3]) * u;
    }

    private static final float[] AT = new float[3];
    static void move(Solid s, float t) { travel(s.track, t, AT); s.x = AT[0]; s.dy = AT[1] - s.track[2]; s.z = AT[2]; }

    private static Solid isle(float x, float z, float y, float k, float ang, int i) { Solid s = new Solid(Solid.ISLE, x, z, y - 0.6f * k, y, k, 0, ang); s.seed = 31 + (i % 3) * 17; return s; }

    /** Pedana rotonda di legno: la cima sta dove starebbe quella dell'isola. */
    private static Solid deck(float x, float z, float y, float k) { return new Solid(Solid.CYL, x, z, y + SkyKit.TOP * k - 0.45f, y + SkyKit.TOP * k, k, 0, 0); }

    /** La roccia di una zolla sospesa come la disegna Crag.rafts: serve solo per i fianchi, sopra si sta sulla casella. */
    static Solid raft(World3D w, float[] r) {
        if (w.wood) return new Solid(Solid.CYL, r[0] - w.HALF + 0.5f, r[1] + 0.5f, -20f, -0.05f, Wood.POST, 0, 0);
        Solid s = new Solid(Solid.ISLE, r[0] - w.HALF + 0.5f, r[1] + 0.5f, -1f, -0.36f, Crag.RAFT, 0, r[0] * 1.9f + r[1] * 0.7f);
        s.tall = 1.15f; s.seed = 61 + ((int) (r[0] * 3 + r[1])) % 3 * 13;
        return s;
    }

    /** Di quanto è salita una roccia-ascensore: su e giù con dolcezza, ferma un attimo in basso e in alto. */
    static float lift(float amp, float z, float t) { float u = 0.5f - 0.65f * (float) Math.cos(t * 0.72f + z); u = Math.max(0f, Math.min(1f, u)); return amp * u; }

    /** Quota della cima erbosa di un'isola rispetto al suo centro, per unità di grandezza. */
    static final float ISLE_TOP = 0.50f;

    private void index(int len) {
        List<List<Solid>> l = new ArrayList<List<Solid>>();
        for (int i = 0; i < len; i++) l.add(null);
        for (Solid s : solids) {
            float r = s.reach() + 0.4f, za = s.z, zb = s.z;
            if (s.track != null) { float[] d = s.track; za = d[0] == SkyDecor.ORBIT ? d[3] - d[6] : Math.min(d[3], d[8]); zb = d[0] == SkyDecor.ORBIT ? d[3] + d[6] : Math.max(d[3], d[8]); }      // chi viaggia sta in tutte le righe che tocca
            for (int q = Math.max(0, (int) Math.floor(za - r)); q <= Math.min(len - 1, (int) Math.floor(zb + r)); q++) {
                if (l.get(q) == null) l.set(q, new ArrayList<Solid>());
                l.get(q).add(s);
            }
        }
        rows = new Solid[len][];
        for (int i = 0; i < len; i++) rows[i] = l.get(i) == null ? NONE : l.get(i).toArray(NONE);
    }

    Solid[] near(float z) {
        int i = (int) Math.floor(z);
        return i < 0 || i >= rows.length ? NONE : rows[i];
    }

    /** Muro diroccato: filari irregolari che si sgretolano verso le estremità. ang = altezza al colmo. */
    private void wall(Flank f, float x, float z0, float len, float h, Random r) {
        for (float z = z0; z < z0 + len; ) {
            float bw = 0.6f + 0.6f * r.nextFloat(), zc = z + bw / 2, u = (zc - z0) / len, top = h * (0.35f + 0.65f * (float) Math.sin(3.1416f * u)) * (0.80f + 0.3f * r.nextFloat());
            float y = Math.abs(x) > 2.5f ? f.y(x, zc) : 0f, yy = y - 0.3f;
            z += bw;
            if (y < -3f) continue;
            while (yy < y + top) {
                float bh = 0.34f + 0.16f * r.nextFloat();
                pieces.add(new float[] {BLOCK, x + 0.08f * (r.nextFloat() - 0.5f), yy + bh / 2, zc + 0.05f * (r.nextFloat() - 0.5f), 0.62f + 0.12f * r.nextFloat(), bh * 0.98f, bw * 0.97f, 0.75f + 0.3f * r.nextFloat()});
                yy += bh;
            }
            solids.add(new Solid(Solid.BOX, x, zc, y - 1f, yy, 0.33f, bw / 2 + 0.01f, LONG));
        }
    }

    /** Colonna gigante caduta, in rocchi: len = lunghezza, ang = direzione. */
    private void fallen(Flank f, float x, float z, float len, float ang, Random r) {
        float dx = (float) Math.cos(ang), dz = (float) Math.sin(ang), rad = 0.55f;
        for (float t = 0; t < len; ) {
            float l = 1.1f + 0.5f * r.nextFloat(), cx = x + dx * (t + l / 2) + 0.12f * (r.nextFloat() - 0.5f), cz = z + dz * (t + l / 2) + 0.12f * (r.nextFloat() - 0.5f);
            drum(f, cx, cz, rad, l * 0.94f, ang + 0.16f * (r.nextFloat() - 0.5f), 1.0f);
            t += l + 0.08f + 0.2f * r.nextFloat();
        }
    }

    private void drum(Flank f, float x, float z, float rad, float len, float ang, float tone) {
        if (f.wood()) { float y = Math.abs(x) > 2.5f ? f.y(x, z) : 0f; if (y > -4f) Wood.trunk(this, x, y, z, rad, len, ang); return; }
        float y = Math.abs(x) > 2.5f ? f.y(x, z) : 0f;
        if (y < -4f) return;
        pieces.add(new float[] {DRUM, x, y, z, rad, len, ang, tone});
        solids.add(new Solid(Solid.LOG, x, z, y - 0.5f, y + rad * 1.55f, len / 2, rad, ang));
    }

    /** Pezzi di canale ancora in piedi in cima all'acquedotto: ci si corre sopra. La stessa sequenza la usa SkyDecor per disegnarli. */
    private void aqueduct(World3D w, float[] d, int i) {
        float x = d[1], top = d[2], z0 = d[3];
        boolean[] up = spans(w, i, d[4]);
        float[] t = tops(w, i, d[4], top);
        for (int k = 0; k < up.length; k++) {
            float z = z0 + k * STEP;
            boolean l = k > 0 && up[k - 1], r = up[k];
            solids.add(new Solid(Solid.BOX, x, z, -20f, l || r ? top : t[k], 0.75f, 0.62f, LONG));
            if (r) solids.add(new Solid(Solid.BOX, x, z + STEP / 2, top - 0.7f, top, 0.84f, STEP / 2, LONG));
        }
    }

    /** Verso di chi è disteso lungo il sentiero. */
    private static final float LONG = 1.5708f;
    static final float STEP = 5.2f;

    /** Quota di ogni pilone: qualcuno è crollato. */
    static float[] tops(World3D w, int i, float len, float top) {
        Random r = seed(w, i);
        int n = Math.round(len / STEP);
        float[] t = new float[n + 1];
        if (w.sights.get(i)[5] == 1f) { java.util.Arrays.fill(t, top); return t; }       // tutto in piedi: ci si passa sopra
        for (int k = 0; k <= n; k++) { float u = r.nextFloat(), q = r.nextFloat(); t[k] = u < 0.20f && k > 0 && t[k - 1] == top ? top - 1.4f - 1.2f * q : top; }
        return t;
    }

    /** L'arco dopo il pilone k è in piedi? */
    static boolean[] spans(World3D w, int i, float len) {
        float[] t = tops(w, i, len, 0f);
        boolean[] s = new boolean[t.length];
        for (int k = 0; k + 1 < t.length; k++) s[k] = t[k] == 0f && t[k + 1] == 0f;
        return s;
    }

    /** Massi che affiorano e resti di un colonnato sulle spalle della cresta. */
    private void scatter(World3D w, Flank f) {
        if (w.eden) { Eden.place(this, w, f); return; }
        if (w.wood) { Wood.place(this, w, f); return; }
        Random r = new Random(17);
        final float H = w.HALF, z0 = -10, z1 = w.length + 12;
        for (int side = -1; side <= 1; side += 2) {
            for (float z = z0; z < z1; z += 2.1f + 2.4f * r.nextFloat()) {
                float d = 0.8f + 7f * r.nextFloat(), x = side * (H + d), k = 0.25f + 0.75f * r.nextFloat() * r.nextFloat() + 0.07f * d;
                float rx = k * (0.8f + 0.5f * r.nextFloat()), ry = k * (0.45f + 0.5f * r.nextFloat()), rz = k * (0.8f + 0.5f * r.nextFloat()), tone = 0.85f + 0.25f * r.nextFloat();
                int sd = r.nextInt(9999);
                if (Ridge.gap(w, x, z) < 1.2f || taken(x, z, Math.max(rx, rz) + 0.4f)) continue;
                float y = f.y(x, z);
                pieces.add(new float[] {ROCK, x, y, z, rx, ry, rz, sd, tone, k});
                if (y > -4f && ry > 0.25f) solids.add(new Solid(Solid.DOME, x, z, y - 0.2f, y + k * 0.12f + ry * 0.95f, (rx + rz) * 0.52f, 0, 0));
            }
            for (float z = z0 + 9f + 7f * r.nextFloat(); z < z1 - 4f; z += 11f + 13f * r.nextFloat()) {
                float d = 0.95f + 0.7f * r.nextFloat(), x = side * (H + d), rad = 0.30f + 0.05f * r.nextFloat(), h = 0.5f + 2.3f * r.nextFloat();
                float dx = side * (H + d + 1.1f + 0.8f * r.nextFloat()), dz = z + 1.2f * (r.nextFloat() - 0.3f), dl = 0.7f + 0.8f * r.nextFloat(), da = 3.1416f * r.nextFloat();
                boolean both = r.nextFloat() < 0.6f;
                int sd = r.nextInt(9999);
                if (Ridge.gap(w, x, z) < 1.4f || Ridge.cliffK(w, x, z) > 0.2f || z > w.flagZ - 3f || taken(x, z, 0.9f)) continue;
                float y = f.y(x, z);
                pieces.add(new float[] {COLUMN, x, y, z, rad, h, sd});
                if (y > -4f) {
                    solids.add(new Solid(Solid.BOX, x, z, y - 0.6f, y + 0.21f, rad * 1.5f, rad * 1.5f, 0));
                    solids.add(new Solid(Solid.CYL, x, z, y - 0.6f, y + 0.2f + h, rad, 0, 0));
                }
                if (both && !taken(dx, dz, 0.9f)) drum(f, dx, dz, 0.3f, dl, da, 1f);
            }
        }
    }

    /** C'è già qualcosa lì? Due oggetti non si compenetrano. */
    boolean taken(float x, float z, float r) {
        for (Solid s : solids) if (s.kind != Solid.BOX || s.y0 > -10f) { if (s.top(x, z, r) == s.top(x, z, r)) return true; }
        return false;
    }
}
