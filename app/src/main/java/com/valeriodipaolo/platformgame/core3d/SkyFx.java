package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * I colpi del cielo: il fulmine che si annuncia, si abbatte e fa esplodere il terreno; la meteora che si schianta e lascia un cratere
 * che brucia. Tutto è funzione del tempo del nemico (Enemy3.hopT, Enemy3.t): niente stato da tenere, niente da ripulire.
 */
final class SkyFx {
    private final Scene3D s;
    private final FireFx fx;
    private Mesh bolt, stone;
    private final float[] m = new float[16];
    /** Quanto è acceso il cielo adesso per i fulmini vicini, 0..1. */
    float flash;

    SkyFx(Scene3D s, FireFx fx) { this.s = s; this.fx = fx; }

    /** Secondi dall'inizio della scarica (negativi durante l'avviso), o NaN se la nuvola sta vagando. */
    private static float boltAge(Enemy3 e) {
        float c = e.hopT % Enemy3.STORM_CYCLE;
        return c < Enemy3.STORM_WARN ? Float.NaN : c - Enemy3.STORM_HIT;
    }

    /** Lampo a tre battute, come nei fulmini veri. */
    private static float pulse(float a) {
        if (a < 0f || a > 0.55f) return 0f;
        if (a < 0.07f) return 1f;
        if (a < 0.11f) return 0.25f;
        if (a < 0.19f) return 0.9f;
        if (a < 0.22f) return 0.35f;
        return 0.75f * (1f - (a - 0.22f) / 0.33f);
    }

    private float floor(World3D w, float x, float z) {
        float g = w.topAt(x, z);
        return g < -500f ? Ridge.sea(w, z) + 0.5f : Math.max(g, 0f);
    }

    void lights(World3D w) {
        flash = 0f;
        for (Enemy3 e : w.enemies) {
            if (e.dead || Math.abs(e.z - w.pz) > 60f) continue;
            if (e.type == Enemy3.STORM) {
                float a = boltAge(e);
                if (Float.isNaN(a)) continue;
                float p = pulse(a), near = 1f - 0.75f * Math.min(1f, Math.abs(e.z - w.pz - 6f) / 50f);
                flash = Math.max(flash, p * near);
                s.lightAdd(w, e.x, floor(w, e.x, e.z) + 1.3f, e.z, a < 0 ? 0.7f * (1f + a / 0.7f) : 9f * p);
            } else if (e.type == Enemy3.STAR) {
                if (w.ice()) continue;                                       // il ghiaccio non fa luce
                if (e.mode == 1) s.lightAdd(w, e.x, e.y + 0.9f, e.z, 7f * (float) Math.exp(-e.t * 4.5f) + 0.8f * Math.max(0f, 1f - e.t / 1.6f));
                else {
                    s.lightAdd(w, e.x, e.y, e.z, 1.7f);
                    if (w.starSpot(e, spot)) { float k = near(w, e); s.lightAdd(w, spot[0], spot[1] + 0.6f, e.z0, 0.35f + 2.6f * k * k); }      // il cratere si arroventa
                }
            }
        }
    }

    void draw(World3D w, Gfx3D g) {
        marks(w, g);
        roses(w);
        if (w.sinkIn > 0f) for (int i = 0; i < 14; i++) {                        // la nuvola che non regge: vapore attorno al robot che affonda
            float ag = (w.time * 1.4f + i / 14f) % 1f, an = i * 2.4f, r0 = 0.35f + 0.6f * ag;
            fx.add(FireFx.MIST, w.px + r0 * (float) Math.cos(an), w.py + 1.5f * w.sinkIn + 0.15f + 0.5f * ag, w.pz + r0 * (float) Math.sin(an), 0.4f + 0.7f * ag, 0.4f + 0.6f * ag, Scene3D.hash(i, 1, 701), 0.4f, 0.8f * (1f - ag));
        }
        if (w.wood && w.splash != null) plunge(w.splash[0], Wood.lake(w, w.splash[1]), w.splash[1], w.time - w.splash[2]);
        for (int q = 0; q < w.enemies.size(); q++) {
            Enemy3 e = w.enemies.get(q);
            if (e.dead || e.flung || e.z < w.pz - 9f || e.z > w.pz + 75f) continue;
            if (e.type == Enemy3.WHIRL && w.open) twister(w, g, e, q);
            else if (e.type == Enemy3.STORM) storm(w, g, e, q);
            else if (e.type == Enemy3.STAR) { if (w.eden && e.mode == 1) Eden.burst(fx, e, q); else meteor(w, e, q); }
            else if (e.type == Enemy3.SUNNY && w.eden) Eden.corona(fx, w.time, e.x, e.y + 0.35f, e.z, q);
        }
    }

    /** Carica anche ciò che si vede solo a tratti: il fulmine e il tornado. */
    void rehearse(World3D w, Gfx3D g) {
        if (bolt == null) buildBolt();
        if (ribbons == null) buildRibbons();
        Mat4.setIdentity(m);
        Mat4.translate(m, 0, w.groundY, w.pz + 5f);
        g.draw(bolt, m, 1, 1, 1, 0.02f, 1f);
        g.draw(ribbons, m, 1, 0.3f, 1, 1, 1);
    }

    private void buildBolt() {
        MeshBuilder b = new MeshBuilder();
        b.quad(-0.5f, 0, 0, 0.5f, 0, 0, 0.5f, 1, 0, -0.5f, 1, 0, 0, 0, -1, 0, 0, 1, 1);
        bolt = b.build(Img.trial(Img.HV_BOLT), true, true);
        bolt.castShadow = false;
    }

    // ------------------------------------------------------------------ tornado

    private Mesh ribbons, core;
    static final float TALL = 6.4f;

    /** Raggio dell'imbuto a quell'altezza. */
    private static float wide(float y) { if (y < 0f) return Math.max(0.12f, 0.52f + 0.22f * y); return 0.52f + 0.17f * y + 0.036f * y * y; }

    /** Nastri di vapore a elica: lo shader delle cascate ci fa correre i fili d'aria lungo il giro. */
    private void buildRibbons() {
        MeshBuilder b = new MeshBuilder();
        int n = 40;
        for (int k = 0; k < 15; k++) {
            float y0 = TALL * (float) Math.pow(k / 15f, 1.30f) - 1.3f, a0 = k * 2.4f, turn = 5.2f + 1.3f * Scene3D.hash(k, 1, 331), rise = 0.6f + 0.4f * Scene3D.hash(k, 2, 331), hgt = 1.05f + 0.16f * y0, off = 0.90f + 0.22f * Scene3D.hash(k, 3, 331);
            for (int i = 0; i < n; i++) for (int[] v : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                float t = (i + v[0]) / (float) n, a = a0 - t * turn, y = y0 + rise * t + v[1] * hgt, r = wide(y) * off;
                b.vert(r * (float) Math.cos(a), y, r * (float) Math.sin(a), (float) Math.cos(a) * 0.9f, -0.35f, (float) Math.sin(a) * 0.9f, v[1], t * 0.80f);
            }
        }
        MeshBuilder c = new MeshBuilder();                                      // il cuore: un imbuto pieno e scuro, che copre quello che ha dietro (e costa pochissimo)
        final int sg = 30, rows = 22;
        for (int i = 0; i < rows; i++) for (int j = 0; j < sg; j++) for (int[] v : new int[][] {{0, 0}, {0, 1}, {1, 1}, {0, 0}, {1, 1}, {1, 0}}) {
            float y = -1.6f + (TALL + 1.95f) * (i + v[0]) / rows, a = (j + v[1]) % sg * 6.2832f / sg, tw = a + y * 0.95f, ca = (float) Math.cos(a), sa = (float) Math.sin(a), l = 0.085f + 0.022f * (float) Math.sin(tw * 3f) + 0.014f * (float) Math.sin(tw * 5f + 1f) + 0.012f * y / TALL, q = wide(y) * (0.66f + 0.05f * (float) Math.sin(tw * 3f) + 0.03f * (float) Math.sin(y * 3.3f));
            c.colorf(l, l * 0.98f, l * 1.10f);
            c.vert(q * ca, y, q * sa, ca * 0.9f, -0.35f, sa * 0.9f, 0.5f, 0.5f);
        }
        core = c.build(-1, false, true);
        core.castShadow = false;
        ribbons = b.build(-1, true, true);
        ribbons.castShadow = false; ribbons.spec = FireFx.TWIST; ribbons.shine = 1f;
    }

    private void twister(World3D w, Gfx3D g, Enemy3 e, int q) {
        if (ribbons == null) buildRibbons();
        float t = w.time, far = Math.abs(e.z - w.pz), S = e.reach > 0f ? e.reach : 1f, lod = (w.twist == e ? 0.45f : far < 22f ? 1f : far < 40f ? 0.6f : 0.35f) * (0.4f + 0.6f * S);
        float F = w.twist == e ? 1f : World3D.behind(e.z - w.pz);       // superato, si dissolve: tra la camera e il robot non resta niente
        if (F < 0.03f) return;
        for (int k = 1; k >= 0; k--) {                                         // il cuore opaco e, attorno, i nastri di vapore: girano a velocità diverse
            float sc = k == 1 ? sm(F * 1.3f - 0.3f) : 1f;
            if (sc < 0.05f) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, e.x, e.y - 0.1f, e.z);
            Mat4.rotateZ(m, 0.05f * (float) Math.sin(t * 1.7f + q)); Mat4.rotateX(m, 0.05f * (float) Math.cos(t * 1.3f + q));
            Mat4.rotateY(m, t * (k == 0 ? 5.2f : 7.4f));
            Mat4.scale(m, sc * S, S, sc * S);
            if (w.eden) { if (k == 0) { g.draw(ribbons, m, 0f, 0.3f, 1f, F * 0.75f, 1); } continue; }       // in paradiso un mulinello chiaro, che trascina petali
            if (k == 1) g.draw(core, m, 1, 1, 1, 1, 0.1f); else g.draw(ribbons, m, 1f, 0.3f, 0.72f, F * 0.85f, 1);
        }
        int n = Math.round(24 * lod);
        for (int i = 0; i < n; i++) {                                           // il corpo: sbuffi che salgono girando
            float u = Scene3D.hash(i, q, 332) + t * (0.16f + 0.10f * Scene3D.hash(i, q, 333)), c = (float) Math.floor(u), h = (u - c) * TALL, r = wide(h) * (0.80f + 0.3f * Scene3D.hash(i, (int) c, 334));
            float a = 6.283f * Scene3D.hash(i, (int) c, 335) - t * 7.5f / (0.7f + 0.45f * r), sz = 0.70f + r * 0.70f, edge = Math.min(1f, Math.min((u - c) * 8f, (1f - u + c) * 3.5f));
            boolean dark = i % 3 != 0 && !w.eden;
            fx.add(dark ? FireFx.SMOKE : FireFx.MIST, e.x + S * sway(h, t, q) + S * r * (float) Math.cos(a), e.y + S * h, e.z + S * r * (float) Math.sin(a), S * sz * 1.25f, S * sz, Scene3D.hash(i, q, 336), dark ? 0.55f : 0.4f, F * (dark ? 0.62f : 0.26f) * edge);
        }
        for (int i = 0; i < Math.round(13 * lod); i++) {                          // al piede: anello di polvere
            float u = Scene3D.hash(i, q, 337) + t * 0.9f, ag = u - (float) Math.floor(u), a = i * 0.571f - t * 6f, r = 0.7f + 1.5f * ag, sz = 0.7f + 1.1f * ag;
            fx.add(FireFx.MIST, e.x + S * r * (float) Math.cos(a), soil(w, e, e.x + S * r * (float) Math.cos(a), e.z + S * r * (float) Math.sin(a)) + 0.25f + 0.45f * ag, e.z + S * r * (float) Math.sin(a), S * sz, S * sz * 0.7f, Scene3D.hash(i, q, 338), 0.3f + 0.3f * ag, F * 0.85f * (1f - ag));
        }
        for (int i = 0; i < Math.round(36 * lod); i++) {                          // foglie, zolle e schegge strappate da terra
            float h1 = Scene3D.hash(i, q, 339), h2 = Scene3D.hash(i, q, 340), u = h1 + t * (0.22f + 0.2f * h2), ag = u - (float) Math.floor(u), h = ag * TALL * 0.9f, r = wide(h) * (1.0f + 0.5f * h2), a = 6.283f * h2 - t * (6.5f / (0.8f + 0.4f * r));
            float sz = 0.13f + 0.20f * h1 * h1;
            fx.add(w.eden ? FireFx.PETAL : FireFx.ASH, e.x + S * sway(h, t, q) + S * r * (float) Math.cos(a), e.y + 0.2f + S * h, e.z + S * r * (float) Math.sin(a), sz, sz, h1, ag * 2f, 0.95f);
        }
        for (int i = 0; i < Math.round(18 * lod); i++) {                          // l'aria risucchiata: scie a spirale rasoterra, da dove comincia a tirare
            float h1 = Scene3D.hash(i, q, 341), u = h1 + t * 0.75f, c = (float) Math.floor(u), ag = u - c, r = World3D.SUCK_R * (1f - ag) + 0.6f, a = 6.283f * Scene3D.hash(i, (int) c, 342) - 2.6f * ag * ag - t * 0.4f;
            float sz = 0.16f + 0.10f * h1, y = soil(w, e, e.x + S * r * (float) Math.cos(a), e.z + S * r * (float) Math.sin(a)) + 0.15f + 0.7f * Scene3D.hash(i, (int) c, 343);
            fx.add(i % 3 == 0 ? w.eden ? FireFx.PETAL : FireFx.ASH : FireFx.MIST, e.x + S * r * (float) Math.cos(a), y, e.z + S * r * (float) Math.sin(a), i % 3 == 0 ? sz : sz * 5f, i % 3 == 0 ? sz : sz * 1.2f, h1, 0.4f, 0.8f * Math.min(1f, ag * 4f));
        }
    }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    /** Il suolo vicino al piede del tornado; dove non c'è, la sua quota. */
    private static float soil(World3D w, Enemy3 e, float x, float z) { float y = w.groundUnder(x, z, e.y + 1.6f); return y != y || y < e.y - 2.5f ? e.y : y; }

    private static float sway(float h, float t, int q) { return 0.05f * h * (float) Math.sin(h * 0.6f - t * 2.3f + q); }

    // ------------------------------------------------------------------ segni a terra: dove cadrà, prima che cada

    /** Cratere di una meteora: la buca bruciata e le sue braci, stesi una volta sola. */
    private final java.util.IdentityHashMap<Enemy3, Decal[]> pits = new java.util.IdentityHashMap<Enemy3, Decal[]>();
    /** Bruciature lasciate dai fulmini: posto, istante, immagine stesa. */
    private static final class Burn { float x, y, z, t; Decal d; }
    private final java.util.ArrayList<Burn> burns = new java.util.ArrayList<Burn>();
    private final java.util.ArrayList<Decal> spare = new java.util.ArrayList<Decal>();
    private float lastT;
    private final float[] spot = new float[3];

    /** Quanto manca allo schianto: 0 lontano, 1 adesso. */
    private float near(World3D w, Enemy3 e) {
        if (e.mode == 1) return 0f;
        float left = Math.max(0f, spot[2] - (e.y0 - e.y) / (e.hi != 0 ? -e.hi : 4.6f));
        return 1f - Math.min(1f, left / 1.6f);
    }

    /** Sassi anneriti sparsi attorno ai crateri, e quelli grossi sull'orlo: fanno parte del terreno. */
    void rubble(World3D w) {
        for (Enemy3 e : w.enemies) {
            if (e.type != Enemy3.STAR || w.eden || !w.starSpot(e, spot)) continue;
            java.util.Random r = new java.util.Random(Math.round(e.z0 * 10f) * 31L);
            for (int i = 0; i < 17; i++) {
                float a = 6.283f * r.nextFloat(), d = i < 9 ? 0.72f + 0.22f * r.nextFloat() : 0.9f + 1.0f * r.nextFloat(), x = spot[0] + d * (float) Math.cos(a), z = e.z0 + d * (float) Math.sin(a), y = w.groundUnder(x, z, spot[1] + 0.3f), k = (i < 9 ? 0.09f : 0.05f) + 0.08f * r.nextFloat() * r.nextFloat();
                if (y != y) continue;
                MeshBuilder b = s.mb(Scene3D.K_ROCK, z);
                float t = 0.30f + 0.35f * r.nextFloat();
                if (w.ice()) b.colorf(1.3f * t + 0.4f, 1.4f * t + 0.45f, 1.5f * t + 0.5f); else b.colorf(t, t * 0.93f, t * 0.88f);
                b.rock(x, y + s.bumpAt(x, z) + k * 0.25f, z, k * (0.9f + 0.7f * r.nextFloat()), k * (0.6f + 0.5f * r.nextFloat()), k * (0.9f + 0.7f * r.nextFloat()), r.nextInt(9999), 8, 5);
            }
        }
    }

    private void marks(World3D w, Gfx3D g) {
        float t = w.time;
        if (t < lastT) { for (Burn f : burns) spare.add(f.d); burns.clear(); }
        lastT = t;
        for (int q = 0; q < w.enemies.size(); q++) {
            Enemy3 e = w.enemies.get(q);
            if (e.dead || e.flung || e.z0 < w.pz - 12f || e.z0 > w.pz + 70f) continue;
            if (e.type == Enemy3.STAR && w.eden) { if (w.starSpot(e, spot)) { float k = near(w, e); medal(w, g, e, k); fx.add(FireFx.SPARK, spot[0], spot[1] + 0.12f, e.z0, 1.2f + 1.6f * k, 0.5f + 0.5f * k, 0.5f, 0f, 0.25f + 0.7f * k); for (int i = 0; i < 6; i++) { float ag = (t * 0.8f + i / 6f) % 1f, an = i * 2.4f; fx.add(FireFx.SPARK, spot[0] + 0.7f * (float) Math.cos(an), spot[1] + 0.1f + 1.1f * ag * (0.4f + k), e.z0 + 0.7f * (float) Math.sin(an), 0.13f, 0.13f, 0.5f, 0f, (0.4f + 0.6f * k) * (1f - ag)); } } }
            else if (e.type == Enemy3.STAR) crater(w, g, e, q, t);
            else if (e.type == Enemy3.STORM) cloudShade(w, g, e, q, t);
        }
        for (int i = burns.size() - 1; i >= 0; i--) {                                // la bruciatura resta e fuma, poi l'erba la riprende
            Burn f = burns.get(i);
            float a = t - f.t;
            if (a > 16f) { spare.add(f.d); burns.remove(i); continue; }
            Mat4.setIdentity(m);
            g.draw(f.d.mesh, m, 1, 1, 1, Math.min(0.95f, (16f - a) / 6f), 0.35f);
            if (a < 7f) for (int k = 0; k < 4; k++) {
                float u = t / 2.2f + k * 0.25f, ag = u - (float) Math.floor(u), h1 = Scene3D.hash(k, i + (int) Math.floor(u), 361) - 0.5f;
                fx.add(FireFx.MIST, f.x + 0.5f * h1 + 0.3f * ag, f.y + 0.15f + 1.3f * ag, f.z + 0.4f * h1, 0.35f + 0.6f * ag, 0.5f + 0.6f * ag, Scene3D.hash(k, i, 362), 0.4f, 0.5f * (1f - ag) * Math.min(1f, (7f - a) / 3f));
            }
        }
    }

    /** Nel paradiso le stelle cadono sul marmo e sulle nuvole, bianchi: il punto è segnato da un medaglione blu e oro, che resta sempre lì e si accende quando la stella arriva. */
    private void medal(World3D w, Gfx3D g, Enemy3 e, float k) {
        Decal[] d = pits.get(e);
        if (d == null) { d = new Decal[] {new Decal(10, Img.STAR_SPOT, 96)}; d[0].lay(s, w, spot[0], e.z0, 2.5f, 0f, spot[1] + 0.6f, spot[1] > 0.5f ? 0.13f : 0.06f); pits.put(e, d); }      // le lastre di marmo sono disegnate un poco più alte di dove si cammina
        float b = 1f + 0.35f * k * (0.5f + 0.5f * (float) Math.sin(w.time * 22f));
        Mat4.setIdentity(m);
        g.draw(d[0].mesh, m, b, b, b, 1f, 0.25f + 0.5f * k);
    }

    /**
     * Il punto dove cade sempre quella meteora: un cratere vero, con le crepe, i sassi buttati fuori e il fumo. Man mano che la prossima si
     * avvicina la terra si scalda: le crepe si accendono, le braci si alzano, i sassolini saltano.
     */
    private void crater(World3D w, Gfx3D g, Enemy3 e, int q, float t) {
        if (!w.starSpot(e, spot)) return;
        float x = spot[0], y = spot[1], z = e.z0;
        if (w.ice()) { iceSpot(w, g, e, q, t, x, y, z); return; }
        Decal[] d = pits.get(e);
        if (d == null) {
            float an = 6.283f * Scene3D.hash(q, 4, 363);
            d = new Decal[] {new Decal(14, Img.R3H_CRATER), new Decal(14, Img.R3H_EMBER)};
            d[0].lay(s, w, x, z, 3.7f, an, y + 0.6f, 0.055f); d[1].lay(s, w, x, z, 3.7f, an, y + 0.6f, 0.075f);
            pits.put(e, d);
        }
        float k = near(w, e), after = e.mode == 1 ? (float) Math.exp(-e.t * 0.9f) : 0f, heat = Math.min(1f, 0.16f + 0.84f * k * k + after), fl = 0.86f + 0.10f * (float) Math.sin(t * 7.3f + q) + 0.06f * (float) Math.sin(t * 17f + q * 3f);
        Mat4.setIdentity(m);
        g.draw(d[0].mesh, m, 1, 1, 1, 1f, 0.25f);
        g.draw(d[1].mesh, m, 1f, 0.24f + 0.70f * heat * heat, 0.05f + 0.75f * heat * heat, Math.min(1f, (0.12f + heat) * fl), 1f);      // rosso cupo da fredda, gialla poco prima dello schianto
        if (z > w.pz + 40f) return;
        for (int i = 0; i < 3; i++) {                                            // un filo di fumo, sempre
            float u = t / 2.6f + i / 3f, ag = u - (float) Math.floor(u), h1 = Scene3D.hash(i, q + (int) Math.floor(u), 364) - 0.5f;
            fx.add(FireFx.SMOKE, x + 0.6f * h1 + 0.35f * ag, y + 0.2f + 1.5f * ag, z + 0.5f * h1, 0.4f + 0.8f * ag, 0.55f + 0.8f * ag, Scene3D.hash(i, q, 365), 0.35f + 0.6f * ag, 0.32f * (1f - ag));
        }
        int n = 3 + Math.round(20f * k);
        for (int i = 0; i < n; i++) {                                            // braci che si staccano, sempre di più
            float u = t * (0.5f + 0.4f * Scene3D.hash(i, q, 366)) + Scene3D.hash(i, q, 367), c = (float) Math.floor(u), ag = u - c, a = 6.283f * Scene3D.hash(i, (int) c, 368), r = 0.75f * (float) Math.sqrt(Scene3D.hash(i, (int) c, 369)), sz = 0.05f + 0.05f * Scene3D.hash(i, q, 370);
            fx.add(FireFx.SPARK, x + r * (float) Math.cos(a) + 0.2f * (float) Math.sin(ag * 6f + i), y + 0.08f + (0.8f + 1.2f * k) * ag, z + r * (float) Math.sin(a), sz, sz * 1.4f, 0.4f, ag, (0.5f + 0.5f * k) * (1f - ag));
        }
        if (k > 0.35f) for (int i = 0; i < 14; i++) {                                 // la terra trema: i sassolini saltellano
            float u = t * 4.2f + Scene3D.hash(i, q, 371), c = (float) Math.floor(u), ag = u - c, a = 6.283f * Scene3D.hash(i, q, 372), r = 0.5f + 0.9f * Scene3D.hash(i, q, 373);
            fx.add(FireFx.ASH, x + r * (float) Math.cos(a), y + 0.06f + (k - 0.3f) * 0.55f * 4f * ag * (1f - ag), z + r * (float) Math.sin(a), 0.09f, 0.09f, Scene3D.hash(i, q, 374), 0.3f * i, 0.95f);
        }
    }

    /** Dove cade il ghiaccio: la neve è già scavata fino alla terra, attorno i blocchi degli altri crolli; prima dell'impatto piove polvere di neve. */
    private void iceSpot(World3D w, Gfx3D g, Enemy3 e, int q, float t, float x, float y, float z) {
        Decal[] d = pits.get(e);
        if (d == null) { d = new Decal[] {new Decal(14, Img.R3H_CRATER)}; d[0].lay(s, w, x, z, 3.4f, 6.283f * Scene3D.hash(q, 4, 363), y + 0.6f, 0.055f); pits.put(e, d); }
        float k = near(w, e);
        Mat4.setIdentity(m);
        g.draw(d[0].mesh, m, 1.25f, 1.35f, 1.5f, 0.62f, 0.45f);
        if (z > w.pz + 40f) return;
        int n = 2 + Math.round(16f * k);
        for (int i = 0; i < n; i++) {                                            // polvere e scaglie che piovono dall'alto, sempre di più
            float u = t * (0.9f + 0.5f * Scene3D.hash(i, q, 366)) + Scene3D.hash(i, q, 367), c = (float) Math.floor(u), ag = u - c, a = 6.283f * Scene3D.hash(i, (int) c, 368), r = 0.8f * (float) Math.sqrt(Scene3D.hash(i, (int) c, 369)), sz = 0.05f + 0.07f * Scene3D.hash(i, q, 370);
            fx.add(FireFx.SPARK, x + r * (float) Math.cos(a), y + 3.4f * (1f - ag * ag), z + r * (float) Math.sin(a), sz, sz * (1.2f + 1.5f * ag), 0.4f, ag, 0.35f + 0.5f * k);
        }
        if (k > 0.3f) for (int i = 0; i < 5; i++) {
            float u = t * 1.6f + i / 5f, ag = u - (float) Math.floor(u), a = i * 1.26f + q;
            fx.add(FireFx.MIST, x + 0.7f * (float) Math.cos(a), y + 0.25f + 0.2f * ag, z + 0.7f * (float) Math.sin(a), 0.5f + 0.7f * ag, 0.35f + 0.4f * ag, i * 0.2f, 0.3f + 0.5f * ag, 0.55f * k * (1f - ag));
        }
    }

    /** Lo schianto del ghiaccio: uno sbuffo di neve che si apre, e schegge che schizzano. */
    private void iceBurst(World3D w, Enemy3 e, int q) {
        float a = e.t, x = e.x, y = e.y + 0.04f, z = e.z;
        if (a < 1.3f) for (int i = 0; i < 16; i++) {
            float k = a / 1.3f, an = 6.283f * Scene3D.hash(i, q, 192), v = 1f - (float) Math.exp(-a * 4.2f), r = (0.3f + 2.1f * Scene3D.hash(i, q, 193)) * v, sz = 0.7f + 1.7f * v;
            fx.add(FireFx.MIST, x + r * (float) Math.cos(an), y + 0.3f + 1.7f * Scene3D.hash(i, q, 195) * v, z + r * (float) Math.sin(an), sz, sz * 0.9f, Scene3D.hash(i, q, 196), 0.25f + 0.6f * k, 0.95f * (1f - k));
        }
        blast(x, y, z, a, q, 26, 0.8f, 0.9f);
    }

    /** Il temporale: a terra lo segue l'ombra scura della nuvola; quando si ferma e si carica, dal suolo scappano archi elettrici. */
    private void cloudShade(World3D w, Gfx3D g, Enemy3 e, int q, float t) {
        float c = e.hopT % Enemy3.STORM_CYCLE;
        float gy = w.topAt(e.x, e.z);
        if (gy < -500f) return;
        if (c >= Enemy3.STORM_WARN && c < Enemy3.STORM_HIT && e.z < w.pz + 45f) {
            if (bolt == null) buildBolt();
            float k = (c - Enemy3.STORM_WARN) / (Enemy3.STORM_HIT - Enemy3.STORM_WARN);
            int f = (int) (t * 17f), n = 3 + Math.round(7f * k);
            for (int i = 0; i < n; i++) {
                float a = 6.283f * Scene3D.hash(i, f, 375), r = 1.0f * (float) Math.sqrt(Scene3D.hash(i, f, 376)), x = e.x + r * (float) Math.cos(a), z = e.z + r * (float) Math.sin(a), y = w.groundUnder(x, z, gy + 1.2f), h = (0.35f + 0.9f * Scene3D.hash(i, f, 377)) * (0.6f + 0.6f * k);
                if (y != y) continue;
                Mat4.setIdentity(m);
                Mat4.translate(m, x, y, z);
                Mat4.rotateZ(m, 1.9f * (Scene3D.hash(i, f, 378) - 0.5f));
                Mat4.scale(m, 0.40f * h * (Scene3D.hash(i, f, 379) < 0.5f ? -1 : 1), h, 1f);
                g.draw(bolt, m, 1, 1, 1, 0.65f + 0.35f * k, 1f);
            }
        }
        if (c >= Enemy3.STORM_HIT && c < Enemy3.STORM_HIT + 0.25f) {
            for (Burn b : burns) if (Math.abs(b.x - e.x) + Math.abs(b.z - e.z) < 0.3f && t - b.t < 1f) return;
            Burn b = new Burn();
            b.x = e.x; b.y = gy; b.z = e.z; b.t = t;
            b.d = spare.isEmpty() ? new Decal(14, Img.R3H_BURN) : spare.remove(spare.size() - 1);
            b.d.lay(s, w, e.x, e.z, 3.0f, 6.283f * Scene3D.hash(q, f(t), 380), gy + 0.8f, 0.06f);
            burns.add(b);
        }
    }

    /**
     * Le ombre a macchia del fotogramma, per lo shader (Gfx3D.mood da 24 in poi): 0 il robot, 1 e 2 le nuvole più vicine, 3 l'aquila.
     * v = matrice di vista.
     */
    void shades(World3D w, float[] mood, float[] v) {
        for (int i = 24; i < Gfx3D.MOOD; i++) mood[i] = 0f;
        if (w.state != World3D.DYING) shade(mood, v, 0, w.px, w.py + 0.05f, w.pz, 0.98f, 0.96f);
        Enemy3 a = null, b = null, g = null;
        for (Enemy3 e : w.enemies) {
            if (e.dead || e.flung || e.z < w.pz - 9f || e.z > w.pz + 50f) continue;
            float d = Math.abs(e.z - w.pz - 3f);
            if (e.type == Enemy3.STORM || e.type == Enemy3.BELL) { if (a == null || d < Math.abs(a.z - w.pz - 3f)) { b = a; a = e; } else if (b == null || d < Math.abs(b.z - w.pz - 3f)) b = e; }
            else if ((e.type == Enemy3.EAGLE || e.type == Enemy3.ANGEL) && (g == null || d < Math.abs(g.z - w.pz - 3f))) g = e;
        }
        if (a != null) shade(mood, v, 1, a.x, a.y, a.z, a.type == Enemy3.BELL ? 1.05f : 2.1f, 0.74f);
        if (b != null) shade(mood, v, 2, b.x, b.y, b.z, b.type == Enemy3.BELL ? 1.05f : 2.1f, 0.74f);
        if (g != null) shade(mood, v, 3, g.x, g.y, g.z, g.type == Enemy3.ANGEL ? 0.75f : 1.3f, 0.78f);
    }

    private void shade(float[] mood, float[] v, int i, float x, float y, float z, float r, float k) {
        s.swing(x, z, s.sw); x += s.turnAt(z) + s.sw[0]; y += s.bendAt(z); z += s.sw[1];
        for (int q = 0; q < 3; q++) mood[24 + i * 4 + q] = v[q] * x + v[4 + q] * y + v[8 + q] * z + v[12 + q];
        mood[27 + i * 4] = r; mood[40 + i] = k;
    }

    /** Petali: la scia dei boccioli in volo e lo scoppio quando toccano qualcosa. */
    private void roses(World3D w) {
        for (float[] s : w.shots) if (s.length > 8) for (int i = 0; i < 12; i++) {
            float ag = (w.time * 1.5f + i / 12f) % 1f, d = 0.13f + 0.85f * ag / 8.5f, h = Scene3D.hash(i, (int) (w.time * 1.5f + i / 12f), 651) - 0.5f, h2 = Scene3D.hash(i, 3, 652) - 0.5f;
            fx.add(FireFx.PETAL, s[0] - s[3] * d + 0.35f * h * ag, s[1] - s[4] * d - 0.35f * ag * ag + 0.2f * h2 * ag, s[2] - s[5] * d, 0.13f, 0.13f, 0.40f * Scene3D.hash(i, 5, 653) / 7.3f, ag, 0.95f * (1f - ag));
        }
        for (float[] p : w.petals) for (int i = 0; i < 26; i++) {
            float a = p[3], an = 6.2832f * Scene3D.hash(i, 1, 661), v = 0.8f + 2.2f * Scene3D.hash(i, 2, 662), up = 0.6f + 2.2f * Scene3D.hash(i, 3, 663), sl = (1f - (float) Math.exp(-3f * a)) / 3f;      // l'aria li frena, poi scendono volteggiando
            fx.add(FireFx.PETAL, p[0] + v * sl * (float) Math.cos(an) + 0.10f * (float) Math.sin(a * 5f + i), p[1] + up * sl * 1.6f - 0.75f * a * a, p[2] + v * sl * (float) Math.sin(an), 0.17f, 0.17f, 0.40f * Scene3D.hash(i, 4, 664) / 7.3f, a, Math.min(0.95f, 2.2f * (1.6f - a)));
        }
    }

    private static int f(float t) { return (int) (t * 10f); }

    // ------------------------------------------------------------------ fulmine

    private void storm(World3D w, Gfx3D g, Enemy3 e, int q) {
        float a = boltAge(e), gy = floor(w, e.x, e.z), t = w.time;
        if (Float.isNaN(a)) return;
        boolean ground = gy > Ridge.SEA + 1f;
        if (a < 0f) {                                                        // avviso: l'aria si carica, scintille salgono da terra dove cadrà
            float k = 1f + a / (Enemy3.STORM_HIT - Enemy3.STORM_WARN);
            if (ground) {
                for (int i = 0; i < 12; i++) {
                    float u = t * 2.2f + Scene3D.hash(i, q, 171), ag = u - (float) Math.floor(u), an = 6.283f * Scene3D.hash(i, q + (int) Math.floor(u) * 7, 172), r = 1.05f * (float) Math.sqrt(Scene3D.hash(i, q + (int) Math.floor(u) * 7, 381));
                    fx.add(FireFx.SPARK, e.x + r * (float) Math.cos(an), gy + 0.08f + 1.5f * ag * k, e.z + r * (float) Math.sin(an), 0.09f, 0.28f, Scene3D.hash(i, q, 173), ag, (0.5f + 0.5f * k) * (1f - ag));
                }
            }
            for (int i = 0; i < 5; i++) {                                       // la pancia della nuvola sfrigola
                float an = 6.283f * Scene3D.hash(i, (int) (t * 18f), 174);
                fx.add(FireFx.SPARK, e.x + 0.7f * (float) Math.cos(an), e.y - 0.1f + 0.2f * Scene3D.hash(i, (int) (t * 18f), 175), e.z - 0.3f, 0.35f * k, 0.35f * k, 0.5f, 0f, k);
            }
            return;
        }
        float p = pulse(a);
        if (p > 0.02f) {
            if (bolt == null) buildBolt();
            float top = e.y + 0.25f, h = top - gy;
            int beat = a < 0.11f ? 0 : a < 0.22f ? 1 : 2;
            for (int i = 0; i < 3; i++) {                                      // il canale e due rami, diversi a ogni battuta
                float side = i == 0 ? 0f : (i == 1 ? -1 : 1) * (0.5f + 0.9f * Scene3D.hash(beat, q + i, 176)), wd = i == 0 ? 2.1f : 1.1f, hh = i == 0 ? h : h * (0.45f + 0.35f * Scene3D.hash(beat, q + i, 177));
                Mat4.setIdentity(m);
                Mat4.translate(m, e.x + side * 0.35f, top - hh, e.z - 0.02f * i);
                if (i > 0) Mat4.rotateZ(m, side * 0.55f);
                Mat4.scale(m, wd * (Scene3D.hash(beat, q, 178 + i) < 0.5f ? -1 : 1), hh, 1f);
                g.draw(bolt, m, 1, 1, 1, Math.min(1f, p * (i == 0 ? 1.2f : 0.8f)), 1f);
                if (i == 0) g.draw(bolt, m, 1, 1, 1, Math.min(1f, p), 1f);
            }
        }
        if (!ground) return;
        float x = e.x, z = e.z, y = gy + 0.05f;
        if (a < 0.30f) {                                                     // lampo d'impatto
            float k = 1f - a / 0.30f;
            fx.add(FireFx.SPARK, x, y + 0.5f, z, 5.5f * (0.6f + a * 2f), 5.5f * (0.6f + a * 2f), 0.5f, 0f, k);
            fx.add(FireFx.SPARK, x, y + 0.3f, z, 2.4f, 2.4f, 0.5f, 0f, k);
            fx.add(FireFx.GLOW, x, y, z, 6.5f, 6.5f, 0.2f, 0f, k);
        }
        blast(x, y, z, a, q, 34, 1.15f, 1f);
        if (a < 0.6f) for (int i = 0; i < 9; i++) {                             // vampata breve
            float an = 6.283f * Scene3D.hash(i, q, 181), k = a / 0.6f, r = 0.2f + 1.1f * k * Scene3D.hash(i, q, 182), sz = 0.9f * (1f - 0.6f * k);
            fx.add(FireFx.FLAME, x + r * (float) Math.cos(an), y + 0.3f + 0.7f * k, z + r * (float) Math.sin(an), sz, sz * 1.3f, Scene3D.hash(i, q, 183), 0.1f + 0.8f * k, 0.95f);
        }
        dust(x, y, z, a, q, 1f);
    }

    /** Schegge incandescenti che schizzano a raggiera e ricadono. */
    private void blast(float x, float y, float z, float a, int q, int n, float force, float str) {
        if (a > 1.1f) return;
        for (int i = 0; i < n; i++) {
            float an = 6.283f * Scene3D.hash(i, q, 185), v = force * (2.2f + 4.8f * Scene3D.hash(i, q, 186)), up = force * (3.5f + 6.5f * Scene3D.hash(i, q, 187));
            float yy = y + 0.2f + up * a - 9.5f * a * a, life = 0.55f + 0.5f * Scene3D.hash(i, q, 188);
            if (yy < y || a > life) continue;
            float sz = 0.16f * (1f - 0.6f * a / life);
            fx.add(FireFx.SPARK, x + v * a * (float) Math.cos(an), yy, z + v * a * (float) Math.sin(an), sz, sz * 1.6f, Scene3D.hash(i, q, 189), a, str * (1f - a / life));
        }
    }

    /** Il tonfo nel lago: una corona di spruzzi che si apre e ricade, e un po' di schiuma sul pelo dell'acqua. */
    private void plunge(float x, float y, float z, float a) {
        for (int i = 0; i < 46; i++) {
            float an = 6.283f * Scene3D.hash(i, 7, 185), v = 0.5f + 1.7f * Scene3D.hash(i, 7, 186), up = 2.6f + 4.4f * Scene3D.hash(i, 7, 187);
            float r = 0.25f + v * a, yy = y + up * a - 9.5f * a * a, sz = 0.10f + 0.13f * Scene3D.hash(i, 7, 188);
            if (yy < y) continue;
            fx.add(FireFx.MIST, x + r * (float) Math.cos(an), yy, z + r * (float) Math.sin(an), 0.8f * sz, 2.6f * sz, Scene3D.hash(i, 7, 189), 0.12f, 1f);
        }
        for (int i = 0; i < 14; i++) {
            float an = i * 0.449f, k = 1f - (float) Math.exp(-a * 2.6f), r = 0.25f + 1.5f * k, sz = 0.35f + 0.45f * k;
            fx.add(FireFx.MIST, x + r * (float) Math.cos(an), y + 0.06f, z + r * (float) Math.sin(an), sz, sz * 0.35f, Scene3D.hash(i, 7, 191), 0.3f, 0.75f * Math.max(0f, 1f - a / 1.2f));
        }
    }

    private void dust(float x, float y, float z, float a, int q, float size) {
        if (a > 1.5f) return;
        for (int i = 0; i < 9; i++) {
            float an = i * 0.698f + 0.5f * Scene3D.hash(i, q, 190), k = 1f - (float) Math.exp(-a * 3.2f), r = size * (0.4f + 2.0f * k), sz = size * (0.7f + 1.5f * k);
            fx.add(FireFx.MIST, x + r * (float) Math.cos(an), y + 0.25f + 0.5f * a, z + r * (float) Math.sin(an), sz, sz * 0.75f, Scene3D.hash(i, q, 191), 0.25f + 0.5f * a / 1.5f, 0.8f * (1f - a / 1.5f));
        }
    }

    // ------------------------------------------------------------------ meteora

    private void meteor(World3D w, Enemy3 e, int q) {
        float t = w.time;
        if (w.ice()) { if (e.mode == 1) iceBurst(w, e, q); else s.meteorTrail(w, e, q); return; }
        if (e.mode == 1) {                                                    // lo schianto
            float a = e.t, x = e.x, y = e.y + 0.04f, z = e.z;
            if (a < 0.35f) {
                float k = 1f - a / 0.35f;
                fx.add(FireFx.SPARK, x, y + 0.6f, z, 4.6f * (0.7f + a * 2f), 4.6f * (0.7f + a * 2f), 0.5f, 0f, k);
                fx.add(FireFx.GLOW, x, y, z, 7f, 7f, 0.2f, 0f, k);
            }
            if (a < 0.9f) for (int i = 0; i < 20; i++) {                          // palla di fuoco che si apre e sale
                float an = 6.283f * Scene3D.hash(i, q, 192), k = a / 0.9f, r = (0.3f + 1.5f * Scene3D.hash(i, q, 193)) * (1f - (float) Math.exp(-a * 7f)), sz = 1.5f * (1f - 0.65f * k) * (0.7f + 0.5f * Scene3D.hash(i, q, 194));
                fx.add(FireFx.FLAME, x + r * (float) Math.cos(an), y + 0.35f + (0.6f + 1.6f * Scene3D.hash(i, q, 195)) * k, z + r * (float) Math.sin(an), sz, sz * 1.2f, Scene3D.hash(i, q, 196), 0.08f + 0.85f * k, 0.95f);
            }
            for (int i = 0; i < 8; i++) {
                float k = a / 1.6f, an = 6.283f * Scene3D.hash(i, q, 197), r = 0.4f + 1.1f * k, sz = 1.1f + 1.8f * k;
                if (k < 1f) fx.add(FireFx.SMOKE, x + r * (float) Math.cos(an), y + 0.6f + 2.4f * k, z + r * (float) Math.sin(an), sz, sz, Scene3D.hash(i, q, 198), 0.15f + 0.8f * k, 0.7f * (1f - k));
            }
            blast(x, y, z, a, q, 30, 1.0f, 1f);
            dust(x, y, z, a, q, 1.2f);
            for (int i = 0; i < 4; i++) {                                       // il cratere brucia ancora un po'
                float u = t / 0.6f + i * 0.25f, ag = u - (float) Math.floor(u), an = i * 1.7f + q;
                fx.add(FireFx.FLAME, x + 0.55f * (float) Math.cos(an), y + 0.2f + 0.4f * ag, z + 0.55f * (float) Math.sin(an), 0.45f * (1f - 0.4f * ag), 0.6f * (1f - 0.4f * ag), i * 0.2f, ag, 0.8f * Math.max(0f, 1f - a / 1.6f));
            }
            return;
        }
        s.meteorTrail(w, e, q);
    }
}
