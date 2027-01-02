package com.valeriodipaolo.platformgame.core3d;

import java.util.Random;

import com.valeriodipaolo.platformgame.core.Img;

/**
 * L'estate della storia, nei livelli 3D rifatti (2, 4 e 6 del menu): un bosco in riva al lago, in pieno sole. Il sentiero corre tra prati,
 * colline e radure; di lato si va dove si vuole, fino all'acqua, e ci si sale sopra (massi, tronchi caduti, ceppi, faraglioni). La macchina è
 * quella dei livelli aperti del cielo (World3D.open); qui ci sono la forma del terreno, il lago, il bosco, le cose di legno.
 * (Immagini: tools/gen_estate.py.)
 */
final class Wood {
    /** Pelo dell'acqua, e fin dove si può entrare a piedi. */
    static final float LAKE = -2.2f, WADE = 0.60f;

    /** Il pelo dell'acqua alla riga z, rispetto al sentiero: il lago è piano, è il sentiero che sale e scende (World3D.relief). */
    static float lake(World3D w, float z) { return w.relief == null ? LAKE : LAKE - Scene3D.nodes(w.relief, z); }
    /** Pezzi in più per SkyProps.pieces: albero {x, y, z, altezza, specie, seme, finezza}, ceppo {x, y, z, raggio, altezza}, tronco caduto {x, y, z, raggio, lunghezza, verso}. */
    static final int TREE = 4, STUMP = 5, LOG = 6;
    /** Valore di Mesh.spec che dice allo shader di disegnare acqua di lago. */
    static final float WATER = -8f;
    /** Tinta della roccia: grigia e fresca, al sole caldo dell'estate altrimenti pare sabbia. */
    static final float[] ROCK = {0.62f, 0.68f, 0.74f};

    /** Le trame; K_GLOW qui è legno segato. */
    static final int[] K_TEX = {Img.R3W_TURF, Img.R3_DIRT, Img.R3_ROCK, Img.R3W_TURF, Img.R3W_ROCK, Img.R3_BARK,
            Img.R3W_LEAVES, Img.R3_TUFT, Img.R3_FERN, Img.R3_FLOWERS, Img.R3W_ROCK, Img.R3_RAY, Img.R3_FIRTREE, Img.R3A_FOLIAGE, -1, Img.R3M_TIMBER};
    static final int[] K_TEX_SNOW = K_TEX.clone();
    static { K_TEX_SNOW[7] = K_TEX_SNOW[8] = Img.R3B_TUFT; K_TEX_SNOW[9] = Img.R3B_FLOWERS; K_TEX_SNOW[12] = Img.R3B_TREE; }
    /** Chiome: querce, faggi, tigli. */
    static final float[][] TINT = {{0.46f, 0.66f, 0.26f}, {0.54f, 0.74f, 0.28f}, {0.40f, 0.60f, 0.28f}, {0.62f, 0.76f, 0.32f}};

    /** I livelli rifatti: nel menu hanno la targhetta NUOVO/VECCHIO finché Valerio non sceglie. */
    public static boolean has(int id) { return id >= 57 && id <= 59 || alp(id) > 0 || land(id) > 0; }
    /** La montagna: pascoli d'alta quota (1), neve (2). */
    static int alp(int id) { return id == 80 ? 1 : id == 82 ? 3 : id == 84 ? 2 : 0; }
    /** In alta quota l'erba non arriva: granito, ghiaia, neve; sotto, un mare di nuvole. */
    static final int[] K_TEX_ALP = {Img.R3H_ROCK, Img.R3H_ROCK, Img.R3H_ROCK, Img.R3H_ROCK, Img.R3H_ROCK, Img.R3_BARK, Img.R3W_LEAVES, Img.R3A_TUFT, Img.R3_FERN, Img.R3B_FLOWERS, Img.R3H_ROCK, Img.R3_RAY, Img.R3B_TREE, Img.R3A_FOLIAGE, -1, Img.R3M_TIMBER};
    static final int[] K_TEX_PEAK = K_TEX_ALP.clone();
    static { K_TEX_PEAK[0] = K_TEX_PEAK[3] = Img.R3B_GRASS; K_TEX_PEAK[7] = Img.R3B_TUFT; }
    static final float[] ROCK_ALP = {0.80f, 0.80f, 0.84f};

    /** L'isola (1), il canyon del deserto (2). */
    static int land(int id) { return id == 88 ? 1 : id == 91 ? 2 : 0; }
    static final int[] K_TEX_ISLE = {Img.R3J_SAND, Img.R3J_SAND, Img.R3_ROCK, Img.R3J_GRASS, Img.R3W_ROCK, Img.R3_BARK, Img.R3J_CROWN, Img.R3J_TUFT, Img.R3_FERN, Img.R3J_FLOWERS, Img.R3W_ROCK, Img.R3_RAY, Img.R3J_TREE, Img.R3J_FOLIAGE, -1, Img.R3M_TIMBER};
    static final int[] K_TEX_CANYON = {Img.R3S_SAND, Img.R3S_STONE, Img.R3S_STONE, Img.R3S_SAND, Img.R3S_STONE, Img.R3_BARK, Img.R3J_CROWN, Img.R3A_TUFT, Img.R3_FERN, Img.R3J_FLOWERS, Img.R3S_STONE, Img.R3_RAY, Img.R3J_TREE, Img.R3J_FOLIAGE, -1, Img.R3M_TIMBER};
    /** Tinta della roccia nel livello che si sta disegnando. */
    static float[] rock = ROCK;
    static final float[] ROCK_ISLE = {0.80f, 0.74f, 0.66f}, ROCK_CANYON = {1.12f, 0.72f, 0.52f};
    /** Chiaro della sabbia sui fianchi: quella del deserto, al sole, altrimenti brucia. */
    static float soil = 1.05f, soilG = 1f, soilB = 1f;

    private final Scene3D s;
    private Mesh lake, hills, woods, bark, rings, deck, deckLogs, ram, rope, wheel;
    private final float[] m = new float[16], a = new float[16];

    Wood(Scene3D s) { this.s = s; }

    private static float sm(float t) { t = Math.max(0f, Math.min(1f, t)); return t * t * (3 - 2 * t); }

    // ------------------------------------------------------------------ il terreno

    private static int cellH(World3D w, int xi, int z) { int h = Scene3D.vis(w, xi, z); return h == World3D.PIT || h >= 90 ? 0 : Math.max(0, h); }

    /**
     * Quota del bordo del sentiero che il prato di fianco segue. Una sporgenza più corta di tre righe non solleva il prato (la maglia si strapperebbe
     * in schegge): resta un sasso col suo fianco di roccia, posato sull'erba.
     */
    static boolean broad(World3D w, int xi, int z) { return edge(w, xi, z + 0.5f) >= cellH(w, xi, z); }

    private static float edge(World3D w, int xi, float z) {
        int i = (int) Math.floor(z), best = 0;
        for (int k = -2; k <= 0; k++) best = Math.max(best, Math.min(cellH(w, xi, i + k), Math.min(cellH(w, xi, i + k + 1), cellH(w, xi, i + k + 2))));
        return best;
    }

    /**
     * Quota dei fianchi, d metri fuori dal sentiero: un prato mosso che scende al lago. Dove il sentiero sale, il terreno sale con lui e digrada in
     * collina; dove il livello mette una sponda (World3D.cliffs) sale un costone di roccia col bosco in cima; accanto ai vuoti l'acqua arriva sotto.
     */
    static float height(World3D w, float x, float z, float d) {
        float side = x < 0 ? 40f : 0f, sh = 1.6f + 4.2f * Scene3D.vnoise(z * 0.055f + side, 3.3f, 91);
        sh += (7.5f - sh) * sm((z - w.flagZ + 14f) / 8f);
        float u = Math.max(0f, d - sh), y = -0.34f * u - 0.022f * u * u;
        y += (0.75f * (Scene3D.vnoise(x * 0.30f, z * 0.28f, 93) - 0.42f) + 0.26f * (Scene3D.vnoise(x * 0.95f, z * 0.9f, 94) - 0.5f)) * sm((d - 0.1f) / 1.6f);
        if (y < lake(w, z) + 0.35f) y = lake(w, z) + 0.35f - (lake(w, z) + 0.35f - y) * 0.55f;                       // la spiaggia entra piano nell'acqua
        // il sentiero rialzato è una collina: la scarpata scende dolce, e più ci si allontana più i gradini si perdono
        int xi = x < 0 ? 0 : w.W - 1;
        float r = 0.10f + 0.85f * d, e = 0f;
        for (int k = -3; k <= 3; k++) e += edge(w, xi, d < 0.05f ? z : z + r * k / 3f) / 7f;
        if (d < 0.05f) e = Math.min(edge(w, xi, z - 0.01f), edge(w, xi, z + 0.01f));
        if (e > 0.01f) {
            float run = Math.min(11.5f, 1.5f + 1.55f * e), t = Math.min(1f, d / run), q = e - 0.12f * sm(d / 0.8f) - e * (0.55f * t + 0.45f * t * t) + 0.35f * (Scene3D.vnoise(x * 0.6f, z * 0.6f, 97) - 0.5f) * sm(d / 1.2f);
            y = Math.max(y, q + Math.min(0f, y) * t);
        }
        float g = Ridge.gap(w, x, z);
        for (float[] c : w.cliffs) {
            if (c[2] * x < 0 || z < c[0] - 8f || z > c[1] + 8f) continue;
            float k = sm((z - c[0] + 7f) / 10f) * sm((c[1] + 7f - z) / 10f);
            if (k <= 0) continue;
            float foot = (c.length > 4 ? c[4] : 2.6f) + 1.3f * (Scene3D.vnoise(z * 0.16f + side, 9.1f, 101) - 0.5f), v = Math.max(0f, d - foot), hh = c[3] * (0.72f + 0.5f * Scene3D.vnoise(z * 0.08f + side, 5.5f, 102));
            float rock = 1.5f * (Scene3D.vnoise(x * 0.5f, z * 0.45f, 104) - 0.5f) + 0.7f * (Scene3D.vnoise(x * 1.3f, z * 1.2f, 105) - 0.5f);
            float q = hh * sm(v / (1.7f + 1.3f * Scene3D.vnoise(z * 0.17f + side, 2.2f, 103))) + rock * sm(v / 1.1f), tt = q / 1.5f, ff = (float) Math.floor(tt);
            q += (1.5f * (ff + sm((tt - ff - 0.3f) / 0.5f)) - q) * 0.45f * sm(v / 1.0f) * (1f - sm((q - hh * 0.75f) / 1.5f));      // cenge, tranne in cima
            q += 0.10f * Math.max(0f, v - 3f);
            y += (Math.max(y, q) - y) * k;
        }
        g += 0.7f * (Scene3D.vnoise(x * 0.8f, z * 0.8f, 98) - 0.5f) * sm(g);
        float down = sm((2.4f - g) / 2.4f) * sm((d + 0.02f) / (0.9f * g + 0.02f));                 // accanto a un vuoto la riva scende sott'acqua
        y += (Math.min(y, lake(w, z) - 1.6f) - y) * down;
        return Math.max(lake(w, z) - 3.8f, y);
    }

    // ------------------------------------------------------------------ gli oggetti che si toccano

    /** Alberi, massi, ceppi e tronchi caduti sparsi sulle rive, e i pali delle altalene. */
    static void place(SkyProps p, World3D w, Flank f) {
        for (Enemy3 e : w.enemies) if (e.type == Enemy3.BELL) for (int sd = -1; sd <= 1; sd += 2) {
            float x = sd * POST_X, y = f.y(x, e.z0);
            p.solids.add(new Solid(Solid.CYL, x, e.z0, y - 1f, e.y0 + BEAM, 0.16f, 0, 0));
        }
        Random r = new Random(17 + w.levelNo);
        boolean run = !w.carts.isEmpty();
        float thin = w.length > 450 ? 1.9f : w.length > 330 ? 1.25f : 1f;                              // percorsi lunghi: bosco più rado (memoria)
        for (int side = -1; side <= 1; side += 2) {
            float H = side * w.HALF;
            for (float z = -7f; z < w.length + 14f; z += (4.6f + 5.5f * r.nextFloat()) * thin) tree(p, w, f, H + side * (3.7f + 1.9f * r.nextFloat()), z, 2, r);
            for (float z = -7f; z < w.length + 14f; z += (2.4f + 2.8f * r.nextFloat()) * thin) tree(p, w, f, H + side * (6.2f + 3.0f * r.nextFloat()), z, 1, r);
            for (float z = -7f; z < w.length + 14f; z += (2.0f + 2.2f * r.nextFloat()) * thin) tree(p, w, f, H + side * (9.6f + 4.6f * r.nextFloat()), z, 0, r);
            for (float z = 2f; z < w.length + 8f; z += (3.0f + 5f * r.nextFloat()) * thin) {               // massi muschiosi
                float d = 1.0f + 6.5f * r.nextFloat(), x = H + side * d, k = 0.30f + 0.62f * r.nextFloat() * r.nextFloat() + 0.05f * d, rx = k * (0.9f + 0.5f * r.nextFloat()), ry = k * (0.55f + 0.5f * r.nextFloat()), rz = k * (0.9f + 0.5f * r.nextFloat()), tone = 0.9f + 0.25f * r.nextFloat();
                int sd = r.nextInt(9999);
                if (Ridge.gap(w, x, z) < 1.2f || z > w.flagZ - 3f && z < w.flagZ + 3f || p.taken(x, z, Math.max(rx, rz) + 0.5f)) continue;
                float y = f.y(x, z);
                if (y < lake(w, z) - 0.7f || Math.abs(f.y(x, z + 0.5f) - y) + Math.abs(f.y(x + 0.5f, z) - y) > 0.9f) continue;
                boolean wet = false;
                for (float[] q : w.sights) if (q[0] == SkyDecor.FALL && q[1] * x > 0 && Math.abs(q[3] - z) < q[4] + 1.2f) wet = true;
                if (wet) continue;
                p.pieces.add(new float[] {SkyProps.ROCK, x, y, z, rx, ry, rz, sd, tone, k});
                if (ry > 0.25f) p.solids.add(new Solid(Solid.DOME, x, z, y - 0.2f, y + k * 0.12f + ry * 0.95f, (rx + rz) * 0.52f, 0, 0));
            }
            if (run || w.alp > 0) continue;
            for (float z = 12f + 9f * r.nextFloat(); z < w.flagZ - 8f; z += 17f + 19f * r.nextFloat()) {      // un ceppo o un tronco caduto, su cui salire
                boolean log = r.nextFloat() < 0.45f;
                float d = 1.5f + 1.9f * r.nextFloat(), x = H + side * d, y = f.y(x, z);
                if (y < lake(w, z) + 0.4f || Ridge.gap(w, x, z) < 2.2f) continue;
                if (log) {
                    float len = 2.6f + 1.6f * r.nextFloat(), an = 1.5708f + 0.5f * (r.nextFloat() - 0.5f), rad = 0.30f + 0.12f * r.nextFloat();
                    if (p.taken(x, z, 1.7f)) continue;
                    trunk(p, x, y, z, rad, len, an);
                } else {
                    float rad = 0.42f + 0.22f * r.nextFloat(), h = 0.45f + 0.35f * r.nextFloat();
                    if (p.taken(x, z, rad + 0.7f)) continue;
                    p.pieces.add(new float[] {STUMP, x, y - 0.12f, z, rad, h});
                    p.solids.add(new Solid(Solid.CYL, x, z, y - 1f, y - 0.12f + h, rad, 0, 0));
                }
            }
        }
    }

    static void trunk(SkyProps p, float x, float y, float z, float rad, float len, float an) {
        p.pieces.add(new float[] {LOG, x, y, z, rad, len, an});
        p.solids.add(new Solid(Solid.LOG, x, z, y - 0.5f, y + rad * 1.75f, len / 2, rad, an));
    }

    private static void tree(SkyProps p, World3D w, Flank f, float x, float z, int fine, Random r) {
        float h = (fine == 2 ? 5.2f : 6.0f) + 3.4f * r.nextFloat(), q = r.nextFloat();
        int sd = r.nextInt(9999);
        if (Ridge.gap(w, x, z) < 1.8f || Math.abs(z - w.flagZ) < 3.2f || p.taken(x, z, 1.1f)) return;
        float y = f.y(x, z);
        if (y < lake(w, z) + 0.45f || Math.abs(f.y(x, z + 0.6f) - y) + Math.abs(f.y(x + 0.5f, z) - y) > 1.5f) return;
        for (float[] d : w.sights) if (d[0] != SkyDecor.TREE && Math.abs(d[1] - x) < d[4] + 2.2f && Math.abs(d[3] - z) < d[4] + 2.2f) return;      // niente chiome dentro le isole e le macchine
        if (w.land == 2) {                                                                                  // nel canyon niente bosco: cactus, cespugli secchi, qualche albero morto
            if (fine == 0 || q > 0.62f) return; float hh = q < 0.34f ? 1.9f + 1.5f * r.nextFloat() : 0.9f; p.pieces.add(new float[] {TREE, x, y, z, hh, q < 0.34f ? 3 : q < 0.42f ? 5 : 4, sd, fine}); if (q < 0.42f) p.solids.add(new Solid(Solid.CYL, x, z, y - 1f, y + hh * 0.9f, 0.30f, 0, 0)); return;
        }
        if (w.land == 1) { if (fine == 0 && q > 0.45f || fine == 1 && q > 0.75f) return; p.pieces.add(new float[] {TREE, x, y, z, 3.6f + 3.2f * r.nextFloat(), q < 0.62f || fine < 2 ? 2 : 0, sd, Math.min(fine, 1)}); p.solids.add(new Solid(Solid.CYL, x, z, y - 1f, y + 2f, 0.22f, 0, 0)); return; }
        if (w.alp > 0) return;                                       // in alto il bosco si dirada
        boolean fir = q < 0.38f || w.alp > 0;
        p.pieces.add(new float[] {TREE, x, y, z, fir ? h * 1.18f : h, fir ? 1 : 0, sd, fine});
        p.solids.add(new Solid(Solid.CYL, x, z, y - 1f, y + 0.5f * h, 0.14f + 0.02f * h, 0, 0));
    }

    // ------------------------------------------------------------------ disegno di ciò che sta fermo

    void build(World3D w, int z0, int z1) {
        lake(w, z0, z1);
        far(w, z0, z1);
        Random r = new Random(23);
        for (float[] p : w.props.pieces) {
            float x = p[1], z = p[3], y = s.meshAt(x, z);
            int k = (int) p[0];
            if (k == TREE) grow(x, y - 0.12f, z, p[4], (int) p[5], (int) p[6], (int) p[7]);
            else if (k == SkyProps.ROCK) {
                s.lightAt(x, z, 1f);
                MeshBuilder b = s.mb(Scene3D.K_ROCK, z);
                b.colorf(s.lt[0] * p[8], s.lt[1] * p[8], s.lt[2] * p[8]);
                b.rock(x, y + p[9] * 0.12f, z, p[4], p[5], p[6], (int) p[7], 11, 8);
                for (int i = 0; i < 4; i++) { float an = 6.283f * r.nextFloat(), xx = x + p[4] * 1.1f * (float) Math.cos(an), zz = z + p[6] * 1.1f * (float) Math.sin(an); s.tuft(Scene3D.K_TUFT, xx, s.meshAt(xx, zz), zz, 0.25f + 0.25f * r.nextFloat(), 3, 0.3f, r); }
            } else if (k == STUMP) stump(x, p[2], z, p[4], p[5], r);
            else if (k == LOG) fallen(x, y, z, p[4], p[5], p[6], r);
            else if (k == SkyProps.DRUM) fallen(x, y, z, p[4], p[5], p[6], r);
            else if (k == SkyProps.BLOCK) s.skyDecor.block(p);
        }
        for (Enemy3 e : w.enemies) if (e.type == Enemy3.BELL) gallows(w, e);
        ground(w, z0, z1, r);
    }

    private void grow(float x, float y, float z, float h, int kind, int seed, int fine) {
        Random r = new Random(seed);
        s.lightAt(x, z, 1f);
        float tone = 0.92f + 0.2f * r.nextFloat();
        if (kind == 2) { float[] l = {s.lt[0] * 1.9f, s.lt[1] * 1.8f, s.lt[2] * 1.7f}; MeshBuilder f = s.mb(Scene3D.K_FROND, z); Scene3D.palm(s.mb(Scene3D.K_TRUNK, z), new MeshBuilder(), l, x, y, z, h, new Random(seed)); Scene3D.palm(new MeshBuilder(), f, new float[] {s.lt[0] * 0.62f, s.lt[1] * 0.86f, s.lt[2] * 0.80f}, x, y, z, h, new Random(seed)); return; }
        if (kind == 3) { DryDecor.saguaro(s.mb(Scene3D.K_PROP, z), s.lt, x, y, z, h, r); return; }
        if (kind == 4) { if (r.nextFloat() < 0.5f) DryDecor.shrub(s.mb(Scene3D.K_PROP, z), s.lt, x, y + 0.08f, z, h, r); else DryDecor.barrel(s.mb(Scene3D.K_PROP, z), s.lt, x, y + 0.1f, z, 0.34f, r); return; }
        if (kind == 5) { DryDecor.deadTree(s.mb(Scene3D.K_PROP, z), s.lt, x, y, z, 2.6f, r); return; }
        if (kind == 1) { if (fine > 0) s.fir(x, y, z, h, h * 0.21f, tone, true, r); else s.impostor(x, y, z, h, tone * 1.05f, r); }
        else oak(x, y, z, h, tone, fine, r);
        if (fine > 0) s.decor.roots(x, y, z, 0.12f + 0.016f * h, 4, r);
    }

    /**
     * Albero a foglia larga: tronco che si apre in branche, masse di fogliame piccole e scure all'interno, e sopra un guscio di ciuffi di foglie
     * vere, ognuno illuminato come la parte di chioma a cui appartiene. fine: 2 vicino al sentiero, 0 in fondo.
     */
    private void oak(float x, float y, float z, float h, float tone, int fine, Random r) {
        MeshBuilder tb = s.mb(Scene3D.K_TRUNK, z), cb = s.mb(Scene3D.K_CROWN, z), bb = s.mb(Scene3D.K_BLOB, z);
        float[][] tn = s.lvl.land == 1 ? Scene3D.JUNGLE_TINT : TINT; float[] tc = tn[r.nextInt(tn.length)];
        float r0 = 0.10f + 0.019f * h, lean = 0.05f * h * (r.nextFloat() - 0.5f), fork = h * (0.36f + 0.08f * r.nextFloat()), cr = h * 0.30f, cy = y + h * 0.68f, ry = h * 0.30f, wind = Math.min(1.2f, 0.3f + h * 0.09f);
        FoeModels.Paint bark = FoeModels.flat(new float[] {1.0f, 0.93f, 0.84f});
        FoeModels.tube(tb, new float[][] {{x, y - 0.2f, z}, {x, y + 0.35f, z}, {x + 0.4f * lean, y + fork * 0.6f, z}, {x + lean, y + fork, z}}, new float[] {r0 * 1.6f, r0 * 1.12f, r0 * 0.92f, r0 * 0.80f}, fine == 2 ? 10 : 7, bark);
        int nl = fine == 2 ? 13 : fine == 1 ? 8 : 5;
        float[][] lobe = new float[nl][];
        for (int i = 0; i < nl; i++) {
            float a = i * 2.39996f + 0.5f * r.nextFloat(), v = (i + 0.5f) / nl, up = 1f - 1.75f * v, q = (float) Math.sqrt(Math.max(0f, 1f - up * up)), k = cr * (fine == 2 ? 0.46f : fine == 1 ? 0.56f : 0.68f) * (0.80f + 0.4f * r.nextFloat());
            float px = x + lean + cr * 0.74f * q * (float) Math.cos(a), py = cy + ry * 0.72f * up + 0.10f * h * (r.nextFloat() - 0.5f), pz = z + cr * 0.74f * q * (float) Math.sin(a);
            lobe[i] = new float[] {px, py, pz, k};
            if (fine > 0 && i % (fine == 2 ? 2 : 3) == 1) FoeModels.tube(tb, new float[][] {{x + lean * 0.9f, y + fork * 0.94f, z}, {x + lean + (px - x - lean) * 0.45f, y + fork + (py - y - fork) * 0.62f, z + (pz - z) * 0.45f}, {px, py, pz}}, new float[] {r0 * 0.55f, r0 * 0.34f, r0 * 0.12f}, 5, bark);
            s.foliageLobe(bb, px, py, pz, k * 0.86f, k * 0.72f, k * 0.86f, fine == 2 ? 8 : 6, fine == 2 ? 5 : 4, tc, 0.62f * tone, wind, r);
        }
        int cards = fine == 2 ? 42 : fine == 1 ? 26 : 13;
        for (float[] l : lobe) for (int i = 0; i < cards; i++) {
            float u = 1f - 1.8f * (i + r.nextFloat()) / cards, a = 6.2832f * r.nextFloat(), q = (float) Math.sqrt(1f - u * u), k = l[3], out = 0.72f + 0.30f * r.nextFloat();
            float px = l[0] + k * out * q * (float) Math.cos(a), py = l[1] + k * 0.85f * out * u, pz = l[2] + k * out * q * (float) Math.sin(a);
            float nx = px - x - lean + 0.8f * (px - l[0]), ny = (py - cy) * 1.1f + 0.35f * h * 0.3f + 0.8f * (py - l[1]), nz = pz - z + 0.8f * (pz - l[2]), nn = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-4f;
            float hi = sm((py - y - h * 0.36f) / (h * 0.55f)), t = tone * (0.62f + 0.50f * hi) * (0.86f + 0.28f * r.nextFloat());
            float[] c = {tc[0] * (0.90f + 0.24f * r.nextFloat()), tc[1] * (0.92f + 0.16f * r.nextFloat()), tc[2] * (0.8f + 0.4f * r.nextFloat())};
            s.lcN = true; s.lcNx = nx / nn; s.lcNy = ny / nn - 0.1f; s.lcNz = nz / nn;
            s.leafCard(cb, px, py, pz, k * (fine == 0 ? 1.25f : fine == 1 ? 0.90f : 0.72f) * (0.75f + 0.5f * r.nextFloat()), 6.28f * r.nextFloat(), 2.4f * (r.nextFloat() - 0.5f), c, t, wind);
        }
        s.lcN = false;
    }

    /** Lì il terreno è abbastanza piano perché ci cresca qualcosa di piccolo. */
    private boolean flat(float x, float z) { float y = s.meshAt(x, z); return Math.abs(s.meshAt(x + 0.4f, z) - y) + Math.abs(s.meshAt(x, z + 0.4f) - y) + Math.abs(s.meshAt(x - 0.4f, z) - y) < 0.75f; }

    /** Un albero messo a mano dal livello (SkyDecor.TREE). */
    void tree(float x, float y, float z, float h, Random r) { grow(x, y - 0.12f, z, h * 1.35f, 0, r.nextInt(9999), 2); }

    private static final float[] RING0 = {0.60f, 0.40f, 0.22f}, RING1 = {0.92f, 0.74f, 0.50f}, RIM = {0.34f, 0.25f, 0.17f};

    /** Il taglio di un tronco: anelli, qualche spacco, la corteccia attorno. */
    private static void cut(MeshBuilder b, float x, float y, float z, float rad, float light, int seed) {
        final int n = 28, rg = 11;
        for (int i = 0; i < rg; i++) for (int j = 0; j < n; j++) {
            float[][] v = new float[4][];
            for (int k = 0; k < 4; k++) {
                float a = (j + (k == 1 || k == 2 ? 1 : 0)) * 6.2832f / n, q = (i + (k >= 2 ? 1 : 0)) / (float) rg, w = q * (1f + 0.05f * (float) Math.sin(a * 3f + seed) * q);
                v[k] = new float[] {x + rad * w * (float) Math.cos(a), y, z + rad * w * (float) Math.sin(a), q, a};
            }
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float q = v[k][3], t = i == rg - 1 ? 0f : i % 2 == 0 ? 0.55f : 0.95f;
                t *= 0.80f + 0.35f * Scene3D.vnoise(v[k][4] * 2f, q * 6f, seed); if (Math.abs((v[k][4] + seed) % 2.09f - 0.5f) < 0.06f && q > 0.25f) t *= 0.45f;
                float[] c0 = i == rg - 1 ? RIM : RING0;
                b.colorf((c0[0] + (RING1[0] - c0[0]) * t) * light, (c0[1] + (RING1[1] - c0[1]) * t) * light, (c0[2] + (RING1[2] - c0[2]) * t) * light);
                b.vert(v[k][0], v[k][1], v[k][2], 0, 1, 0, 0.5f, 0.5f);
            }
        }
    }

    /** Fianco di corteccia da y0 a y1, che in basso si allarga nelle radici (flare). */
    private static void barkSide(MeshBuilder b, float x, float y0, float y1, float z, float rad, float flare, float lr, float lg, float lb, int seed) {
        final int n = 26, rows = Math.max(4, Math.round((y1 - y0) / 0.45f));
        float[][][] p = new float[rows + 1][n + 1][];
        for (int i = 0; i <= rows; i++) for (int j = 0; j <= n; j++) {
            float v = i / (float) rows, a = (j % n) * 6.2832f / n, dn = (1 - v) * (y1 - y0), fl = flare * (float) Math.exp(-dn < -4f ? 0 : -(v * (y1 - y0)) * 1.6f), rib = 0.5f + 0.5f * (float) Math.cos(a * 6f + seed);
            float q = rad * (1f + 0.05f * (float) Math.sin(a * 3f + seed)) * (1f + 0.05f * (Scene3D.vnoise(a * 4f + 3f, v * 5f, seed) - 0.5f) * 2f) + rad * fl * (0.35f + 0.65f * rib);
            p[i][j] = new float[] {x + q * (float) Math.cos(a), y0 + v * (y1 - y0), z + q * (float) Math.sin(a), j * Math.max(1f, Math.round(rad * 2.4f)) / (float) n, (y0 + v * (y1 - y0)) * 0.38f, a, v};
        }
        for (int i = 0; i < rows; i++) for (int j = 0; j < n; j++) for (int[] o : new int[][] {{0, 0}, {0, 1}, {1, 1}, {0, 0}, {1, 1}, {1, 0}}) {
            float[] v = p[i + o[0]][j + o[1]];
            float t = 0.62f + 0.38f * v[6], mo = sm((Scene3D.vnoise(v[5] * 1.5f, v[1] * 0.7f, seed + 5) - 0.45f) * 4f) * 0.6f;         // muschio
            b.colorf((lr + (0.70f * lr - lr) * mo) * t, (lg + (1.15f * lg - lg) * mo) * t, (lb + (0.45f * lb - lb) * mo) * t);
            b.vert(v[0], v[1], v[2], (float) Math.cos(v[5]), 0.1f, (float) Math.sin(v[5]), v[3], v[4]);
        }
    }

    void stump(float x, float y, float z, float rad, float h, Random r) {
        s.lightAt(x, z, 1f);
        barkSide(s.mb(Scene3D.K_TRUNK, z), x, y - 0.3f, y + h, z, rad, 0.75f, s.lt[0] * 1.15f, s.lt[1] * 1.08f, s.lt[2], (int) (x * 7 + z));
        cut(s.mb(Scene3D.K_PROP, z), x, y + h + 0.004f, z, rad * 1.02f, (s.lt[0] + s.lt[1]) * 0.5f, (int) (z * 3));
        if (r.nextFloat() < 0.8f && flat(x + rad * 1.7f, z - rad * 0.5f)) s.decor.mushrooms(x + rad * 1.7f, z - rad * 0.5f, r);
    }

    private void fallen(float x, float y, float z, float rad, float len, float an, Random r) {
        final float dx = (float) Math.cos(an), dz = (float) Math.sin(an);
        s.lightAt(x, z, 1f);
        final float lr = s.lt[0], lg = s.lt[1], lb = s.lt[2];
        float[][] c = new float[7][];
        float[] rr = new float[7];
        for (int i = 0; i < 7; i++) { float t = i / 6f - 0.5f; c[i] = new float[] {x + dx * len * t, y + rad * 0.75f, z + dz * len * t}; rr[i] = rad * (1f + 0.04f * (float) Math.sin(i * 2.1f + z)); }
        final int seed = (int) (x * 13 + z * 7);
        FoeModels.loft(s.mb(Scene3D.K_TRUNK, z), c, rr, rr, 0, 1, 0, 16, 1f, new FoeModels.Paint() {
            @Override void col(float t, float a, float px, float py, float pz, float[] o) {
                float up = (float) Math.sin(a), q = 0.72f + 0.4f * Math.max(0f, up), mo = 0.75f * sm((up - 0.15f + 0.9f * (Scene3D.vnoise(px * 1.6f, pz * 1.6f, seed) - 0.5f)) / 0.4f);
                o[0] = lr * q * (1.1f - 0.45f * mo); o[1] = lg * q * (1.02f + 0.28f * mo); o[2] = lb * q * (0.95f - 0.5f * mo);
            }
        }, 2f, 0.6f);
        MeshBuilder b = s.mb(Scene3D.K_PROP, z);
        for (int e = -1; e <= 1; e += 2) {
            float cx = x + e * dx * (len / 2 + 0.004f), cz = z + e * dz * (len / 2 + 0.004f);
            Decor.disc(b, cx, y + rad * 0.75f, cz, e * dx, 0, e * dz, rad, 18, new float[] {0.75f * lr, 0.52f * lr, 0.32f * lr}, new float[] {RIM[0] * lr, RIM[1] * lr, RIM[2] * lr});
            Decor.disc(b, cx + e * dx * 0.004f, y + rad * 0.75f, cz + e * dz * 0.004f, e * dx, 0, e * dz, rad * 0.88f, 18, new float[] {0.86f * lr, 0.64f * lr, 0.42f * lr}, new float[] {0.70f * lr, 0.48f * lr, 0.29f * lr});
        }
        for (int i = 0; i < 2; i++) { float t = (r.nextFloat() - 0.5f) * len * 0.7f, sd = i == 0 ? 1 : -1, mx = x + dx * t - dz * sd * (rad + 0.2f), mz = z + dz * t + dx * sd * (rad + 0.2f); if (flat(mx, mz)) s.decor.mushrooms(mx, mz, r); }
    }

    /** Erba, fiori, felci, cespugli, canne sulla riva. */
    private void ground(World3D w, int z0, int z1, Random r) {
        final float H = w.HALF;
        float thin = w.length > 450 ? 1.9f : 1f; if (w.land == 2) thin = 9f; if (w.alp > 0) thin = w.alp == 2 ? 14f : 5f;
        for (float z = 0; z < w.length; z += 0.5f * thin) for (float xx = -H; xx < H; xx += 0.5f) {              // sul sentiero erba bassa, rada dove si cammina
            float x = xx + 0.5f * r.nextFloat(), zz = z + 0.5f * r.nextFloat();
            int xi = (int) Math.floor(x + H), zi = (int) Math.floor(zz);
            if (xi < 0 || xi >= w.W || zi >= w.flagZ || Scene3D.vis(w, xi, zi) != 0 || w.look != null && w.look[zi * w.W + xi] != 0) continue;
            if (w.land > 0 || w.alp > 0) continue;                                 // sulla sabbia del sentiero non cresce niente
            if (Math.abs(x - Scene3D.trailX(zz)) < 0.55f || !w.carts.isEmpty() && Math.abs(x) < 1.6f) continue;
            s.tuft(r.nextFloat() < 0.05f ? Scene3D.K_FLOWER : Scene3D.K_TUFT, x, s.groundAt(x, zz), zz, 0.20f + 0.15f * r.nextFloat(), 3, 0.35f, r);
        }
        for (int side = -1; side <= 1; side += 2) {
            for (float z = z0; z < z1; z += (0.30f + 0.24f * r.nextFloat()) * thin) for (int k = 0; k < 4; k++) {
                float d = 0.05f + 9.5f * (float) Math.pow(r.nextFloat(), 1.7f), x = side * (H + d), q = r.nextFloat(), y = s.meshAt(x, z);
                if (y < lake(w, z) - 0.25f || Ridge.gap(w, x, z) < 0.5f) continue;
                float st = Math.abs(s.meshAt(x + 0.3f, z) - y) + Math.abs(s.meshAt(x, z + 0.3f) - y);
                if (y < lake(w, z) + 0.22f) { if (q < 0.55f) for (int i = 0; i < 2; i++) s.tuft(Scene3D.K_TUFT, x + 0.3f * i, y, z + 0.2f * i, 0.85f + 0.55f * r.nextFloat(), 3, 0.14f, r); continue; }      // canne
                if (st > 0.42f) continue;
                boolean patch = Scene3D.vnoise(x * 0.42f + 9, z * 0.42f, 41) > 0.60f;
                if (patch && q < 0.5f) s.tuft(Scene3D.K_FLOWER, x, y, z, 0.36f + 0.3f * r.nextFloat(), 3, 0.15f, r);
                else if (d > 1.6f && q < 0.17f) s.fern(x, y, z, 0.5f + 0.5f * r.nextFloat(), r);
                else s.tuft(Scene3D.K_TUFT, x, y, z, 0.28f + 0.40f * r.nextFloat(), d < 3f ? 3 : 4, 0.32f, r);
            }
            if (w.land == 2 || w.alp > 0) continue;
            for (float z = z0 + 3f; z < w.flagZ - 3f; z += (4f + 6f * r.nextFloat()) * thin) {
                float d = 2.4f + 5f * r.nextFloat(), x = side * (H + d), y = s.meshAt(x, z);
                if (y < lake(w, z) + 0.5f || Ridge.gap(w, x, z) < 1.6f || w.props.taken(x, z, 0.9f) || !flat(x, z)) continue;
                if (r.nextFloat() < 0.5f) s.decor.bush(x, z, 0.40f + 0.32f * r.nextFloat(), r); else s.decor.mushrooms(x, z, r);
            }
        }
    }

    // ------------------------------------------------------------------ isolotti: faraglioni di roccia, ceppi giganti

    /** Faraglione: cima d'erba (la stessa forma che si calpesta), fianchi di roccia fin sotto l'acqua. I grandi hanno alberi e una cascata. */
    void isle(World3D w, Solid o, Random r) {
        final float k = o.a, tl = o.tall, bot = Math.min(lake(w, o.z) - 1.0f, o.y1 - 2f);
        final int n = k > 3f ? 56 : 36, rings = k > 3f ? 10 : 6;
        MeshBuilder g = s.mb(Scene3D.K_GRASS, o.z);
        s.lightAt(o.x, o.z, 1f);
        float lr = s.lt[0], lg = s.lt[1], lb = s.lt[2];
        for (int i = 0; i < rings; i++) for (int j = 0; j < n; j++) {
            float[][] q = new float[4][];
            for (int c = 0; c < 4; c++) q[c] = capAt(o, (j + (c == 1 || c == 2 ? 1 : 0)) * 6.2832f / n, (i + (c >= 2 ? 1 : 0)) / (float) rings);
            for (int c : new int[] {0, 1, 2, 0, 2, 3}) {
                float x = q[c][0], z = q[c][2], e = 0.06f, h = top(o, x, z), nx = h - top(o, x + e, z), nz = h - top(o, x, z + e), l = (float) Math.sqrt(nx * nx + nz * nz + e * e), t = (w.land == 2 ? 0.80f : 1.08f) - 0.16f * q[c][3] * q[c][3];
                g.colorf(lr * t, lg * t, lb * t);
                g.vert(x, q[c][1], z, nx / l, e / l, nz / l, x * 0.5f, z * 0.5f);
            }
        }
        MeshBuilder b = s.mb(Scene3D.K_FOREST, o.z);
        int rows = Math.max(5, Math.round((o.y1 - bot) / (k > 3f ? 0.7f : 0.5f)));
        float[][][] p = new float[rows + 1][n + 1][];
        for (int i = 0; i <= rows; i++) for (int j = 0; j <= n; j++) {
            float an = (j % n) * 6.2832f / n; float[] c = capAt(o, an, 1f);
            float v = i / (float) rows, y = c[1] + 0.01f + (bot - c[1]) * v, rx = c[0] - o.x, rz = c[2] - o.z;
            float cr = Scene3D.vnoise((float) Math.cos(an) * 2.4f + 9f + y * 0.35f, (float) Math.sin(an) * 2.4f + 9f, o.seed + 4) - 0.5f, fine = Scene3D.vnoise((float) Math.cos(an) * 7f + 9f, (float) Math.sin(an) * 7f + y * 1.6f + 9f, o.seed + 5) - 0.5f;
            float q = 1f - 0.10f * sm(v * 6f) + 0.05f * v + (0.26f * cr + 0.10f * fine) * sm(v * 5f);
            p[i][j] = new float[] {o.x + rx * q, y, o.z + rz * q};
        }
        for (int i = 0; i < rows; i++) for (int j = 0; j < n; j++) for (int[] c : new int[][] {{0, 0}, {0, 1}, {1, 1}, {0, 0}, {1, 1}, {1, 0}}) {
            int a = i + c[0], e = j + c[1];
            float[] v = p[a][e], A = p[Math.max(0, a - 1)][e], B = p[Math.min(rows, a + 1)][e], C = p[a][(e - 1 + n) % n], D = p[a][(e + 1) % n];
            float ux = B[0] - A[0], uy = B[1] - A[1], uz = B[2] - A[2], vx = D[0] - C[0], vy = D[1] - C[1], vz = D[2] - C[2], nx = vy * uz - vz * uy, ny = vz * ux - vx * uz, nz = vx * uy - vy * ux, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-6f;
            if (nx * (v[0] - o.x) + nz * (v[2] - o.z) < 0) l = -l;
            float t = (a == 0 ? 0.62f : 1f) * (0.75f + 0.25f * sm((v[1] - lake(w, o.z) + 0.2f) / 1.2f));                     // bagnata al pelo dell'acqua
            b.colorf(lr * t * rock[0], lg * t * rock[1], lb * t * rock[2]);
            b.vert(v[0], v[1], v[2], nx / l, ny / l, nz / l, 0, 0);
        }
        int tufts = w.land == 2 || w.alp > 0 ? 0 : Math.round(10 * k);
        for (int i = 0; i < tufts; i++) {
            float an = 6.283f * r.nextFloat(), q = (float) Math.sqrt(r.nextFloat()) * 0.98f; float[] c = capAt(o, an, q);
            s.tuft(i % 6 == 0 ? Scene3D.K_FLOWER : Scene3D.K_TUFT, c[0], c[1] - 0.02f, c[2], 0.24f + 0.28f * r.nextFloat(), 3, 0.3f, r);
        }
        if (k > 3f) for (int i = 0; i < 4; i++) {                                                          // un boschetto in cima
            float an = (o.x > 0 ? 0f : 3.1416f) + 0.9f * (i - 1.5f); float[] c = capAt(o, an, 0.55f + 0.2f * (i % 2));
            if (w.alp == 0 && (w.land < 2 || i == 0)) grow(c[0], c[1] - 0.1f, c[2], w.land == 2 ? 2.4f : 3.6f + 2.4f * r.nextFloat(), w.land == 1 ? 2 : w.land == 2 ? 3 : w.alp > 0 ? 1 : i % 2, r.nextInt(9999), 0);
        }
    }

    private static float top(Solid o, float x, float z) { float qx = ((x - o.x) * o.c - (z - o.z) * o.s) / o.a, qz = ((x - o.x) * o.s + (z - o.z) * o.c) / o.a; return o.y1 + o.tall * o.a * SkyfallScene.capY(qx, qz, o.seed); }

    /** Punto della cima verso an, a frazione q del raggio: {x, y, z, q}. */
    private static float[] capAt(Solid o, float an, float q) {
        float r = SkyfallScene.rim(an, o.seed) * q, lx = r * (float) Math.cos(an), lz = r * (float) Math.sin(an);
        return new float[] {o.x + o.a * (lx * o.c + lz * o.s), o.y1 + o.tall * o.a * SkyfallScene.capY(lx, lz, o.seed), o.z + o.a * (-lx * o.s + lz * o.c), q};
    }

    // ------------------------------------------------------------------ macchine di legno

    static final float POST_X = 3.25f;
    /** Quanto la trave sta sopra il perno: più in alto della telecamera, così passandoci sotto non copre mai il robot. */
    static final float BEAM = 3.6f;

    private void beam(float x0, float y0, float z0, float x1, float y1, float z1, float th) {
        float z = (z0 + z1) / 2;
        s.lightAt(x0, z, 1f);
        MeshBuilder b = s.mb(Scene3D.K_GLOW, z);
        float l = (s.lt[0] + s.lt[1]) * 0.5f;
        plank(b, x0, y0, z0, x1, y1, z1, th, th, l * 0.95f);
    }

    /** Trave a sezione rettangolare tra due punti, con le venature lungo l'asse. */
    static void plank(MeshBuilder b, float x0, float y0, float z0, float x1, float y1, float z1, float wd, float th, float tone) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= l; dy /= l; dz /= l;
        float ux = -dz, uy = 0, uz = dx, ul = (float) Math.sqrt(ux * ux + uz * uz);
        if (ul < 1e-3f) { ux = 1; uz = 0; ul = 1; }
        ux /= ul; uz /= ul;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux, a = wd / 2, c = th / 2;
        float[][] o = {{ux * a + vx * c, vy * c, uz * a + vz * c}, {-ux * a + vx * c, vy * c, -uz * a + vz * c}, {-ux * a - vx * c, -vy * c, -uz * a - vz * c}, {ux * a - vx * c, -vy * c, uz * a - vz * c}};
        for (int k = 0; k < 4; k++) {
            float[] p = o[k], q = o[(k + 1) % 4];
            float nx = p[0] + q[0], ny = p[1] + q[1], nz = p[2] + q[2], nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz), v = k % 2 == 0 ? wd : th;
            b.colorf(tone, tone * 0.98f, tone * 0.95f);
            b.quad(x0 + p[0], y0 + p[1], z0 + p[2], x0 + q[0], y0 + q[1], z0 + q[2], x1 + q[0], y1 + q[1], z1 + q[2], x1 + p[0], y1 + p[1], z1 + p[2], nx / nl, ny / nl, nz / nl, 0.1f + 0.27f * k, 0, 0.1f + 0.27f * k + v * 0.7f, l * 0.55f);
        }
        for (int e = -1; e <= 1; e += 2) {
            float ex = e < 0 ? x0 : x1, ey = e < 0 ? y0 : y1, ez = e < 0 ? z0 : z1;
            b.colorf(tone * 0.85f, tone * 0.78f, tone * 0.70f);
            b.quad(ex + o[0][0], ey + o[0][1], ez + o[0][2], ex + o[1][0], ey + o[1][1], ez + o[1][2], ex + o[2][0], ey + o[2][1], ez + o[2][2], ex + o[3][0], ey + o[3][1], ez + o[3][2], e * dx, e * dy, e * dz, 0.2f, 0.2f, 0.3f, 0.3f);
        }
    }

    /** Il portale di travi a cui è appeso il tronco che dondola. */
    private void gallows(World3D w, Enemy3 e) {
        float top = e.y0 + BEAM, z = e.z0;
        for (int sd = -1; sd <= 1; sd += 2) {
            float x = sd * POST_X, y = Math.max(lake(w, z) - 2f, s.meshAt(x, z)) - 0.4f;
            beam(x, y, z, x, top, z, 0.26f);
            beam(x, top - 0.95f, z, x - sd * 0.95f, top, z, 0.14f);
            beam(x + sd * 0.02f, y + 0.2f, z - 0.75f, x, y + 1.6f, z, 0.13f); beam(x + sd * 0.02f, y + 0.2f, z + 0.75f, x, y + 1.6f, z, 0.13f);
        }
        beam(-POST_X - 0.45f, top + 0.12f, z, POST_X + 0.45f, top + 0.12f, z, 0.30f);
    }

    /** La gru del montacarichi: un palo piantato di fianco, un braccio sopra la pedana. d = riga di World3D.sights. */
    void crane(World3D w, float[] d) {
        float x = d[1], z = d[3], k = d[4], up = d[2] + d[5] + 5.2f, sd = x < 0 ? -1f : 1f, px = x + sd * (k + 0.75f), y = Math.max(lake(w, z) - 2f, s.meshAt(px, z)) - 0.5f;
        beam(px, y, z, px, up + 0.3f, z, 0.34f);
        beam(px + sd * 0.5f, up, z, x - sd * 0.4f, up, z, 0.26f);
        beam(px, up - 1.5f, z, px - sd * 1.4f, up, z, 0.18f);
    }

    /** I due cavalletti che reggono il perno della ruota. */
    void trestle(World3D w, float[] d) {
        float x = d[1], y = d[2] + SkyKit.TOP * d[4] + 0.9f, z = d[3], R = d[6], k = d[4];
        for (int sd = -1; sd <= 1; sd += 2) for (int e = -1; e <= 1; e += 2) beam(x + sd * (k + 0.55f), Math.max(lake(w, z) - 2f, y - R - 3f), z + e * R * 0.45f, x + sd * (k + 0.55f), y + 0.15f, z, 0.30f);
        beam(x - k - 0.8f, y, z, x + k + 0.8f, y, z, 0.28f);
    }

    /** I ponti della ferrovia: tavolato, longheroni, cavalletti di travi incrociate fin sul fondo. */
    void trestles(World3D w) {
        for (Span p : w.spans) {
            float x0 = p.xa, x1 = p.xb;
            for (float z = p.za + 0.13f; z < p.zb; z += 0.26f) { s.lightAt(0, z, 1f); plank(s.mb(Scene3D.K_GLOW, z), x0 + 0.02f, -0.06f, z, x1 - 0.02f, -0.06f, z, 0.24f, 0.10f, s.lt[1] * (0.80f + 0.22f * Scene3D.hash((int) (z * 4f), 1, 711))); }
            for (int sd = 0; sd < 2; sd++) for (float z = p.za; z < p.zb - 0.1f; z += 1f) { float x = sd == 0 ? x0 + 0.12f : x1 - 0.12f; beam(x, -0.25f, z, x, -0.25f, Math.min(p.zb, z + 1f), 0.28f); }
            for (float z = p.za + 0.4f; z < p.zb; z += 4f) {
                float bot = lake(w, z) - 1.6f, h = -0.35f - bot, sp = 0.10f * h;
                beam(x0 + 0.15f, -0.35f, z, x0 - sp, bot, z, 0.24f); beam(x1 - 0.15f, -0.35f, z, x1 + sp, bot, z, 0.24f); beam(0, -0.35f, z, 0, bot, z, 0.22f);
                for (float y = -0.55f; y > bot + 1f; y -= 2.2f) { float q = 0.10f * (-0.35f - y), q2 = 0.10f * (-0.35f - y + 2.2f); beam(x0 + 0.15f - q, y, z - 0.12f, x1 - 0.15f + q, y, z - 0.12f, 0.16f); if (y - 2.2f > bot) beam(x0 + 0.15f - q, y, z + 0.12f, x1 - 0.15f + q2, y - 2.2f, z + 0.12f, 0.13f); }
                if (z + 4f < p.zb) for (int sd = 0; sd < 2; sd++) { float x = sd == 0 ? x0 + 0.02f : x1 - 0.02f, q = (sd == 0 ? -1 : 1) * 0.10f * Math.min(2.6f, h * 0.8f); beam(x, -0.45f, z, x + q, -0.35f - Math.min(2.6f, h * 0.8f), z + 4f, 0.13f); }
            }
        }
    }

    private static Mesh timber(MeshBuilder b) { Mesh q = b.build(Img.R3M_TIMBER, false, true); q.spec = 0.06f; q.shine = 14f; return q; }

    /** Raggio dei pali che affondano: due vicini (a un metro) si sfiorano e non si compenetrano mai, nemmeno mentre uno va giù. */
    static final float POST = 0.475f;

    private void meshes() {
        MeshBuilder b = new MeshBuilder();
        barkSide(b, 0, -13f, -0.01f, 0, POST, 0f, 1.15f, 1.08f, 1.0f, 5);
        bark = b.build(Img.R3_BARK, false, true); bark.spec = 0.03f; bark.shine = 8f;
        b = new MeshBuilder(); cut(b, 0, 0, 0, POST + 0.012f, 0.95f, 3);
        rings = b.build(-1, false, true);
        // pedana rotonda di tavole, raggio 1, cima a quota zero
        b = new MeshBuilder();
        for (int i = 0; i < 9; i++) {
            float x = -0.889f + i * 0.2222f, h = (float) Math.sqrt(Math.max(0f, 1f - x * x)) * 0.99f, t = 0.86f + 0.22f * Scene3D.hash(i, 3, 701);
            plank(b, x, -0.035f, -h, x, -0.035f, h, 0.212f, 0.07f, t);
        }
        for (int e = -1; e <= 1; e += 2) plank(b, -0.86f, -0.10f, e * 0.42f, 0.86f, -0.10f, e * 0.42f, 0.14f, 0.09f, 0.7f);
        for (int i = 0; i < 24; i++) { float a0 = i * 6.2832f / 24, a1 = a0 + 6.2832f / 24; plank(b, 1.0f * (float) Math.cos(a0), -0.07f, 1.0f * (float) Math.sin(a0), 1.0f * (float) Math.cos(a1), -0.07f, 1.0f * (float) Math.sin(a1), 0.05f, 0.17f, 0.62f); }
        deck = timber(b);
        b = new MeshBuilder();                                                                       // i tronchi che la tengono a galla
        for (int i = -2; i <= 2; i++) { float h = (float) Math.sqrt(1f - 0.16f * i * i) * 1.02f; FoeModels.tube(b, 0.40f * i, -0.30f, -h, 0.40f * i, -0.30f, h, 0.19f, 0.19f, 12, FoeModels.flat(new float[] {1.0f, 0.95f, 0.9f})); }
        deckLogs = b.build(Img.R3_BARK, false, true);
        b = new MeshBuilder();                                                                       // il tronco che dondola: corteccia, due cerchi di ferro
        barkSide(b, 0, 0f, World3D.BELL_H, 0, 0.50f, 0f, 1.25f, 1.15f, 1.05f, 9);
        ram = b.build(Img.R3_BARK, false, true); ram.spec = 0.03f; ram.shine = 8f;
        b = new MeshBuilder();
        for (float y : new float[] {0.16f, World3D.BELL_H - 0.28f}) { b.colorf(0.20f, 0.20f, 0.22f); b.cylinder(0, y, y + 0.12f, 0, 0.545f, 0.545f, 26, true, true); }
        MeshBuilder c = b;
        cut(c, 0, World3D.BELL_H + 0.004f, 0, 0.51f, 0.95f, 7);
        Decor.disc(c, 0, -0.004f, 0, 0, -1, 0, 0.51f, 26, RING1, RING0);
        ramTop = c.build(-1, false, true); ramTop.spec = 0.25f; ramTop.shine = 20f;
        b = new MeshBuilder().color(168, 140, 98);
        b.cylinder(0, 0, 1f, 0, 0.035f, 0.035f, 7, false, false);
        rope = b.build(-1, false, true);
        // la ruota del mulino, raggio 1: due cerchi, otto raggi per parte; lo spessore lo dà chi la disegna (asse x)
        b = new MeshBuilder();
        for (int e = -1; e <= 1; e += 2) for (int i = 0; i < 40; i++) { float a0 = i * 0.15708f, a1 = a0 + 0.1576f; plank(b, e, (float) Math.sin(a0), (float) Math.cos(a0), e, (float) Math.sin(a1), (float) Math.cos(a1), 0.05f, 0.055f, 0.85f + 0.1f * (i % 3)); }
        for (int e = -1; e <= 1; e += 2) for (int i = 0; i < 8; i++) { float a0 = i * 0.7854f; plank(b, e, 0, 0, e, 0.99f * (float) Math.sin(a0), 0.99f * (float) Math.cos(a0), 0.045f, 0.045f, 0.8f); }
        for (int i = 0; i < 24; i++) { float a0 = i * 0.2618f; plank(b, -1, 0.97f * (float) Math.sin(a0), 0.97f * (float) Math.cos(a0), 1, 0.97f * (float) Math.sin(a0), 0.97f * (float) Math.cos(a0), 0.035f, 0.10f, 0.75f); }      // pale
        wheel = timber(b);
    }
    private Mesh ramTop;

    /** Trampolino: un ceppo largo e basso con un telo teso da un giro di corda. {base, telo}. */
    static Mesh[] pad() {
        MeshBuilder b = new MeshBuilder();
        barkSide(b, 0, -0.05f, 0.24f, 0, 0.60f, 0.10f, 1.25f, 1.15f, 1.05f, 4);
        Mesh q = b.build(Img.R3_BARK, false, true); q.spec = 0.03f; q.shine = 8f;
        b = new MeshBuilder();
        final int n = 32;
        float[][] pr = {{0f, 0.020f}, {0.16f, 0.018f}, {0.18f, 0.018f}, {0.34f, 0.022f}, {0.36f, 0.022f}, {0.50f, 0.034f}, {0.56f, 0.045f}, {0.62f, 0.030f}, {0.645f, -0.02f}};
        for (int i = 0; i + 1 < pr.length; i++) for (int j = 0; j < n; j++) {
            float[][] v = new float[4][];
            for (int k = 0; k < 4; k++) { float[] c = pr[i + (k >= 2 ? 1 : 0)]; float an = (j + (k == 1 || k == 2 ? 1 : 0)) * 6.2832f / n; v[k] = new float[] {c[0] * (float) Math.cos(an), c[1], c[0] * (float) Math.sin(an), c[0], an}; }
            boolean red = i < 1 || i == 2 || i == 3;
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float t = 0.90f + 0.14f * Scene3D.vnoise(v[k][0] * 9f + 4f, v[k][2] * 9f + 4f, 71), sl = i < 5 ? 0.12f : i == 5 ? -0.2f : 0.7f;
                if (red) b.colorf(0.80f * t, 0.24f * t, 0.15f * t); else b.colorf(0.93f * t, 0.87f * t, 0.74f * t);
                b.vert(v[k][0], v[k][1], v[k][2], sl * (float) Math.cos(v[k][4]), 1f, sl * (float) Math.sin(v[k][4]), 0.5f, 0.5f);
            }
        }
        for (int j = 0; j < 24; j++) { float a0 = j * 0.2618f, a1 = a0 + 0.2618f; FoeModels.tube(b, 0.645f * (float) Math.cos(a0), -0.03f, 0.645f * (float) Math.sin(a0), 0.645f * (float) Math.cos(a1), -0.03f, 0.645f * (float) Math.sin(a1), 0.028f, 0.028f, 6, FoeModels.flat(j % 2 == 0 ? new float[] {0.62f, 0.50f, 0.32f} : new float[] {0.52f, 0.41f, 0.26f})); }
        return new Mesh[] {q, b.wrap(0, 1.3f).build(Img.FOE_NUT, false, true)};        // vernice sbiadita sulle venature del legno
    }

    /** Palo di tronco che spunta dall'acqua: quando ci si sale, dopo un attimo affonda. */
    void post(Gfx3D g, float x, float y, float z, float tilt, float turn) {
        if (bark == null) meshes();
        Mat4.setIdentity(m); Mat4.translate(m, x, y, z); Mat4.rotateZ(m, tilt); Mat4.rotateY(m, turn);
        g.draw(bark, m, 1, 1, 1, 1, 0); g.draw(rings, m, 0.80f, 0.76f, 0.70f, 1, 0);
    }

    private void ropeTo(Gfx3D g, float x0, float y0, float z0, float x1, float y1, float z1) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), h = (float) Math.sqrt(dx * dx + dz * dz);
        Mat4.setIdentity(a); Mat4.translate(a, x0, y0, z0); Mat4.rotateY(a, (float) Math.atan2(dx, dz)); Mat4.rotateX(a, (float) Math.atan2(h, dy)); Mat4.scale(a, 1f, l, 1f);
        g.draw(rope, a, 1, 1, 1, 1, 0);
    }

    /** Il tronco che dondola: la fisica è quella della campana (World3D.stepBell). */
    void swing(Gfx3D g, World3D w, Enemy3 e) {
        if (bark == null) meshes();
        float an = World3D.bellAngle(e, 0f), L = World3D.BELL_L, sa = (float) Math.sin(an), ca = (float) Math.cos(an), up = L - World3D.BELL_H;
        for (int k = -1; k <= 1; k += 2) ropeTo(g, e.x0 + k * 0.34f * ca + up * sa, e.y0 - up * ca + k * 0.34f * sa, e.z0, e.x0 + k * 0.5f, e.y0 + BEAM, e.z0);
        Mat4.setIdentity(m); Mat4.translate(m, e.x0, e.y0, e.z0); Mat4.rotateZ(m, an); Mat4.translate(m, 0, -L, 0); Mat4.rotateY(m, 0.6f);
        g.draw(ram, m, 1, 1, 1, 1, 0); g.draw(ramTop, m, 1, 1, 1, 1, 0);
    }

    /** Pedane: montacarichi, chiatte, ruota. (x, y, z) = centro com'è in World3D.sights, d = la riga, q = il suo posto. */
    void platform(Gfx3D g, World3D w, float[] d, float x, float y, float z, int q) {
        if (bark == null) meshes();
        float k = d[4], top = y + SkyKit.TOP * k;
        Mat4.setIdentity(m); Mat4.translate(m, x, top, z);
        if (d[0] == SkyDecor.FERRY) Mat4.rotateZ(m, 0.02f * (float) Math.sin(w.time * 1.3f + q));
        System.arraycopy(m, 0, a, 0, 16);
        Mat4.scale(m, k, 1f, k); g.draw(deck, m, 1, 1, 1, 1, 0);
        if (d[0] == SkyDecor.FERRY) { Mat4.scale(m, 1f, 1.6f, 1f); g.draw(deckLogs, m, 1, 1, 1, 1, 0); Mat4.translate(m, 0, -0.22f, 0); g.draw(deckLogs, m, 0.9f, 0.9f, 0.9f, 1, 0); }
        if (d[0] == SkyDecor.LIFT) {
            float hook = top + 2.3f;
            for (int i = 0; i < 4; i++) { float an = 0.7854f + i * 1.5708f; ropeTo(g, x + 0.93f * k * (float) Math.cos(an), top - 0.05f, z + 0.93f * k * (float) Math.sin(an), x, hook, z); }
            ropeTo(g, x, hook, z, x, d[2] + d[5] + 5.2f, z);
        }
        if (d[0] == SkyDecor.ORBIT && d.length > 8) {
            float cy = d[2] + SkyKit.TOP * k, an = d[5] + d[7] * w.time, R = d[6];
            for (int e = -1; e <= 1; e += 2) ropeTo(g, x + e * 0.92f * k, top, z, x + e * 0.92f * k, top + 0.02f + 0.9f, z);
            if (d[5] == 0f) { Mat4.setIdentity(m); Mat4.translate(m, d[1], cy + 0.9f, d[3]); Mat4.rotateX(m, -an); Mat4.scale(m, k + 0.28f, R, R); g.draw(wheel, m, 1, 1, 1, 1, 0); }
        }
    }

    // ------------------------------------------------------------------ il lago e le colline lontane

    private void lake(World3D w, int z0, int z1) {
        if (w.alp > 0) { clouds(w, z0, z1); return; }
        MeshBuilder b = new MeshBuilder();
        float[] X = {-520, -200, -80, -40, -26, -20, -17, -15, -13.5f, -12, -10.5f, -9, -8, -7, -6, -5, -4, -3.2f, -2.5f, -1.5f, -0.5f, 0.5f, 1.5f, 2.5f, 3.2f, 4, 5, 6, 7, 8, 9, 10.5f, 12, 13.5f, 15, 17, 20, 26, 40, 80, 200, 520};
        float za = z0 - 40, zb = z1 + 20;
        float[][] dp = new float[X.length][Math.round(zb - za) + 1];
        for (int i = 0; i < X.length; i++) for (int j = 0; j < dp[i].length; j++) dp[i][j] = depth(w, X[i], za + j);
        for (int j = 0; j + 1 < dp[0].length; j++) for (int i = 0; i + 1 < X.length; i++) {
            int s1 = 1;
            if (dp[i][j] < -0.6f && dp[i + 1][j] < -0.6f && dp[i][j + s1] < -0.6f && dp[i + 1][j + s1] < -0.6f) continue;      // sotto terra
            for (int[] c : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                float q = Math.max(0f, Math.min(1f, dp[i + c[0]][j + c[1] * s1] / 3.0f));
                b.colorf(q, 0, 0); float vz = za + j + c[1] * s1; s.swing(X[i + c[0]], vz, s.sw); b.vert(X[i + c[0]] + s.turnAt(vz) + s.sw[0], LAKE, vz + s.sw[1], 0, 1, 0, 0, 0);
            }
        }
        b.colorf(1, 0, 0);
        for (float z = zb; z < zb + 600f; z += 60f) for (float x = -520f; x < 520f; x += 80f) b.quad(x, LAKE, z, x + 80f, LAKE, z, x + 80f, LAKE, z + 60f, x, LAKE, z + 60f, 0, 1, 0, 0, 0, 1, 1);
        lake = b.build(-1, false, true);
        lake.spec = WATER; lake.shine = w.land == 1 ? 1f : 0f; lake.castShadow = false; lake.noBend = true;      // piatto: le curve sono già nei vertici
    }

    /** Il mare di nuvole sotto l'alta quota, coi cumuli che ne escono. */
    private void clouds(World3D w, int z0, int z1) {
        MeshBuilder b = new MeshBuilder(); final float T = 56f, y = LAKE - 1.0f;
        for (float z = z0 - 60f; z < z1 + 700f; z += 40f) for (float x = -520f; x < 520f; x += 80f) b.quad(x, y, z, x + 80f, y, z, x + 80f, y, z + 40f, x, y, z + 40f, 0, 1, 0, x / T, -(z + 40f) / (T * 0.62f), (x + 80f) / T, -z / (T * 0.62f));
        lake = b.build(Img.R3H_SEA, false, true); lake.spec = FireFx.CLOUDS; lake.shine = 0.0026f; lake.castShadow = false; lake.noBend = true;
        b = new MeshBuilder(); Random r = new Random(41); final float cp = (float) Math.cos(0.30f), sp = (float) Math.sin(0.30f);
        for (float z = z1 + 330f; z > z0 - 10f; z -= 6f + 6f * r.nextFloat()) for (int side = -1; side <= 1; side += 2) {
            if (r.nextFloat() < 0.25f) continue; float k = r.nextFloat(), size = 9f + 22f * r.nextFloat() * (0.35f + k), x = side * (size * 0.38f + 14f + 110f * k * k) + s.turnAt(z); int cell = r.nextInt(4); boolean flip = r.nextBoolean();
            float u0 = (cell % 2) * 0.5f + 0.002f, u1 = u0 + 0.496f, v0 = (cell / 2) * 0.5f + 0.002f, v1 = v0 + 0.496f; if (flip) { float q = u0; u0 = u1; u1 = q; }
            Ridge.puff(b, x, y + 0.05f, z, size * 0.5f, y + size * 0.66f * cp, z + size * 0.66f * sp, 0.92f + 0.12f * r.nextFloat(), u0, v0, u1, v1);
        }
        puffs = b.build(Img.R3H_CUMULI, true, true); puffs.spec = FireFx.CLOUDS; puffs.shine = 0.0026f; puffs.castShadow = false; puffs.noBend = true;
    }
    private Mesh puffs;

    /** Quanta acqua c'è in quel punto (negativo = terra emersa). */
    private float depth(World3D w, float x, float z) {
        float d = Math.abs(x) - w.HALF;
        if (d >= 14.9f) return Math.min(3f, lake(w, z) - land(w, x, z) + (d > 40f ? 1f : 0f));
        if (d > 0.01f) return lake(w, z) - w.flank.y(x, z);
        float best = 1.3f;                                                                         // tra due rive del sentiero: più bassa vicino alla terra
        for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) {
            int xi = (int) Math.floor(x + w.HALF) + i, zi = (int) Math.floor(z) + j;
            if (xi < 0 || xi >= w.W || Scene3D.vis(w, xi, zi) == World3D.PIT) continue;
            float dx = Math.max(0f, Math.max(xi - w.HALF - x, x - (xi + 1 - w.HALF))), dz = Math.max(0f, Math.max(zi - z, z - zi - 1));
            best = Math.min(best, 0.55f * (float) Math.sqrt(dx * dx + dz * dz));
        }
        return best;
    }

    /** Terra oltre la maglia dei fianchi: la sponda del lago, poi colline sempre più alte. */
    private static float land(World3D w, float x, float z) {
        float ax = Math.abs(x), side = x < 0 ? 40f : 0f, q = Math.max(0f, Math.min(w.length, z)), near = w.flank.y(Math.signum(x) * (w.HALF + 14.6f), q);
        float x0 = 27f + 16f * Scene3D.vnoise(z * 0.017f + side, 1.7f, 111), y = lake(w, z) - 1.2f + (ax - x0) * (0.24f + 0.16f * Scene3D.vnoise(z * 0.012f + side, 4.1f, 112));
        if (w.land == 2) {                                                                  // mese a gradoni: terrazze piatte e pareti rosse
            float rg = Scene3D.vnoise(z * 0.024f + side, ax * 0.014f, 118), h = Math.max(0f, (ax - x0) * (0.55f + 0.9f * rg)) + 5f * Scene3D.vnoise(z * 0.09f + side, ax * 0.05f, 119); h = Math.min(h, 24f + 34f * rg);
            float st = 6.5f, t = h / st, f = (float) Math.floor(t); y = lake(w, z) - 1.2f + st * (f + sm((t - f - 0.62f) / 0.30f)) * sm((ax - x0) / 3f);
        } else if (w.land == 1) { y = Math.min(y - 0.1f * (ax - x0), lake(w, z) + 3f + 9f * Scene3D.vnoise(z * 0.02f + side, 7.7f, 113)); if (Scene3D.vnoise(z * 0.013f + side, 2.9f, 120) < 0.46f) y = lake(w, z) - 2f; }      // isole qua e là, e mare aperto
        else if (w.alp > 0) {                                                                    // vette: creste aguzze, sempre più alte verso il fondo valle
            float rg = 1f - Math.abs(2f * Scene3D.vnoise(z * 0.021f + side, ax * 0.012f, 116) - 1f), hi = 1f - Math.abs(2f * Scene3D.vnoise(z * 0.055f + side, ax * 0.05f, 117) - 1f);
            y = lake(w, z) - 1.2f + (ax - x0) * (0.34f + 0.62f * rg * rg) + 5f * (hi - 0.5f) * sm((ax - x0) / 20f); y = Math.min(y, lake(w, z) + 34f + 46f * rg + 8f * hi);
        } else
        y = Math.min(y, 18f + 16f * Scene3D.vnoise(z * 0.02f + side, 7.7f, 113)) + 3f * (Scene3D.vnoise(x * 0.05f, z * 0.05f, 114) - 0.5f);
        if (near > lake(w, z) - 1f) y = Math.max(y, lake(w, z) - 2f + (near - lake(w, z) + 2f) * (1f - sm((ax - 17.4f) / 11f)));      // la collina si richiude nel lago
        return Math.max(lake(w, z) - 2f, y);
    }

    /** Dietro le rupi la montagna scende a picco: lì la maglia larga delle colline (un'erba scura stirata, staccata dalla parete) non va bene. */
    private static boolean steep(World3D w, int side, int z) {
        for (int q = -4; q <= 8; q += 2) if (w.flank.y(side * (w.HALF + 14.6f), Math.max(0f, Math.min(w.length, z + q))) > lake(w, z) + 5f) return true;
        return false;
    }

    /** Il retro delle rupi: la stessa roccia della parete, a maglia fitta, attaccata al filo del fianco. */
    private void back(World3D w, int side, int za, int zb) {
        float[] X = {w.HALF + 14.6f, w.HALF + 15.1f, 18.2f, 19f, 20f, 21f, 22.4f, 24f};
        for (int z = za; z < zb; z++) for (int i = 0; i + 1 < X.length; i++) {
            float[][] v = {{X[i], z}, {X[i + 1], z}, {X[i + 1], z + 1}, {X[i], z + 1}};
            for (int h = 0; h < 2; h++) {
                float[][] p = new float[3][]; for (int k = 0; k < 3; k++) { float[] q = v[h == 0 ? k : k == 0 ? 0 : k + 1]; float x = side * q[0]; p[k] = new float[] {x, q[0] < w.HALF + 14.7f ? w.flank.y(x, q[1]) : land(w, x, q[1]) + (q[0] > 23f ? 0f : 1.5f * (Scene3D.vnoise(x * 0.5f, q[1] * 0.45f, 104) - 0.5f)), q[1]}; }
                float ux = p[1][0] - p[0][0], uy = p[1][1] - p[0][1], uz = p[1][2] - p[0][2], vx = p[2][0] - p[0][0], vy = p[2][1] - p[0][1], vz = p[2][2] - p[0][2];
                float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) * (ny < 0 ? -1f : 1f); if (Math.abs(l) < 1e-6f) continue;
                boolean rk = Math.abs(ny / l) < 0.71f; MeshBuilder b = s.mb(rk ? Scene3D.K_FOREST : Scene3D.K_BANK, z);
                for (float[] q : p) { s.lightAt(q[0], q[2], 1f); if (rk) b.colorf(s.lt[0] * rock[0], s.lt[1] * rock[1], s.lt[2] * rock[2]); else b.colorf(s.lt[0] * soil, s.lt[1] * soil * soilG, s.lt[2] * soil * soilB); b.vert(q[0], q[1], q[2], nx / l, ny / l, nz / l, rk ? q[2] * 0.5f : q[0] * 0.5f, rk ? q[1] * 0.5f : q[2] * 0.5f); }
            }
        }
    }

    private void far(World3D w, int z0, int z1) {
        MeshBuilder b = new MeshBuilder(), t = new MeshBuilder();
        float[] X = {17.4f, 19, 21, 24, 28, 33, 39, 46, 56, 70, 90, 120, 170, 260};
        int za = z0 - 30, zb = z1 + 60;
        for (int side = -1; side <= 1; side += 2) {
            for (int z = za; z < zb; z += 4) for (int i = 0; i + 1 < X.length; i++) {
                float[][] v = {{X[i], z}, {X[i + 1], z}, {X[i + 1], z + 4}, {X[i], z + 4}};
                float lz = lake(w, z); if (land(w, side * X[i], z) < lz - 1f && land(w, side * X[i + 1], z) < lz - 1f && land(w, side * X[i + 1], z + 4) < lz - 1f) continue;
                if (X[i] < 24f && w.land < 2 && w.alp == 0 && z + 4 > z0 && z < z1 && steep(w, side, z)) { if (i == 0) back(w, side, Math.max(z0, z), Math.min(z1, z + 4)); continue; }
                float mxq = side * 0.5f * (X[i] + X[i + 1]); boolean face = (w.alp > 0 || w.land == 2) && Math.abs(land(w, mxq + 1f, z + 2f) - land(w, mxq - 1f, z + 2f)) > 1.5f;
                for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                    float x = side * v[k][0], zz = v[k][1], y = land(w, x, zz), nx = y - land(w, x + 1f, zz), nz = y - land(w, x, zz + 1f), l = (float) Math.sqrt(nx * nx + nz * nz + 1f), c = y < lake(w, zz) + 0.5f ? 0.55f : 0.42f;
                    if (w.land == 2) { float up = y - lake(w, zz), st = 6.5f, band = (up * 0.55f + 0.6f * Scene3D.vnoise(x * 0.05f, zz * 0.05f, 123)) % 1f, k2 = Math.min(1f, 1.6f / l), q = 0.62f + 0.24f * k2; q *= 0.72f; b.colorf(q * 1.22f, q * (0.70f + 0.16f * k2 + (band < 0.3f ? 0.10f : 0f)), q * (0.46f + 0.14f * k2 + (band < 0.3f ? 0.12f : 0f))); } else
                    if (w.alp > 0) { float up = y - lake(w, zz), k2 = Math.min(1f, 1.5f / l), sn = sm((up - (w.alp == 2 ? 4f : 20f) + 16f * (Scene3D.vnoise(x * 0.07f, zz * 0.07f, 122) - 0.5f)) / 7f) * sm((k2 - 0.42f) / 0.30f), t0 = 0.62f + 0.34f * k2; b.colorf(t0 * 0.86f + (1.9f - t0) * sn, t0 * 0.90f + (1.95f - t0) * sn, t0 * 1.06f + (2.25f - t0) * sn); } else
                    b.colorf(c, c, c); boolean st = w.alp > 0 || w.land == 2; float cu = 0.075f, su = st ? (face ? zz : x) * cu : x * 0.22f, sv = st ? (face ? y + 0.35f * x : 1.15f * zz) * cu : zz * 0.22f; b.vert(x, y, zz, nx / l, 1f / l, nz / l, su, sv);
                }
            }
            Random r = new Random(41 + side);
            float[] R = {18.2f, 20.5f, 23.5f, 27.5f, 32f, 38f, 45f, 54f, 65f, 80f, 100f, 128f};
            if (w.land != 2 && w.alp == 0) for (float x0 : R) for (float z = za; z < zb; ) {
                float size = 7.5f + 0.035f * x0 + 4f * r.nextFloat(), x = side * (x0 + 1.6f * (r.nextFloat() - 0.5f)), y = land(w, x, z), c = 0.92f + 0.18f * r.nextFloat();
                int cell = w.land == 1 ? r.nextBoolean() ? 0 : 3 : w.alp > 0 || r.nextFloat() < 0.12f ? 2 : new int[] {0, 1, 3}[r.nextInt(3)];
                boolean flip = r.nextBoolean();
                z += size * (0.40f + 0.25f * r.nextFloat()) * (x0 > 50f ? 1.5f : 1f);
                if (y < lake(w, z) + 0.25f || w.land == 1 && r.nextFloat() < 0.3f || w.alp > 0 && y > lake(w, z) + 17f + 7f * r.nextFloat()) continue;
                if (x0 < 27f && w.flank.y(side * (w.HALF + 14.6f), Math.max(0f, Math.min(w.length, z))) < lake(w, z)) continue;
                float hw = size * 0.5f, u0 = (cell % 2) * 0.5f + 0.003f, u1 = u0 + 0.494f, v0 = (cell / 2) * 0.5f + 0.003f, v1 = v0 + 0.494f;
                if (flip) { float q = u0; u0 = u1; u1 = q; }
                float[][] p = {{x - hw, y - 0.5f, u0, v1}, {x + hw, y - 0.5f, u1, v1}, {x + hw, y - 0.5f + size, u1, v0}, {x - hw, y - 0.5f + size, u0, v0}};
                for (int k : new int[] {0, 1, 2, 0, 2, 3}) { float q = k < 2 ? 0.72f * c : c; if (w.alp == 2) t.colorf(q * 1.5f, q * 1.35f, q * 1.75f); else t.colorf(q, q, q); t.vert(p[k][0], p[k][1], z, 0, 0.80f, -0.60f, p[k][2], p[k][3]); }
            }
        }
        hills = b.build(w.alp > 0 ? Img.R3H_ROCK : w.land == 2 ? Img.R3S_STONE : w.land == 1 ? Img.R3J_GRASS : Img.R3W_TURF, false, true); hills.castShadow = false;
        woods = t.build(Img.R3W_WOODS, false, true); woods.cutout = true; woods.castShadow = false;
    }

    void draw(Gfx3D g, float[] ident) {
        if (puffs != null) g.draw(lake, ident, s.hour.sea[0], s.hour.sea[1], s.hour.sea[2], 1, 0); else
        g.draw(lake, ident, 1, 1, 1, 1, 0);
        g.draw(hills, ident, 1, 1, 1, 1, 0);
        if (puffs != null) { float[] c = s.hour.cumuli; g.draw(puffs, ident, c[0], c[1], c[2], 1, 0); return; }
        g.draw(woods, ident, 1, 1, 1, 1, 0);
    }

    // ------------------------------------------------------------------ la muraglia col portone

    static final float WALL_H = 15f, WALL_W = 40f;

    /** Mura di pietra viva da una riva all'altra, più alte dell'inquadratura: oltre la porta non si vede niente. Origine al centro della soglia. */
    static void wall(MeshBuilder b, float gy) { wall(b, gy, false); }

    /** hut = in alta quota non una muraglia ma il rifugio: facciata di pietra con lo stesso portone, tetto spiovente carico di neve, finestre accese. */
    static void wall(MeshBuilder b, float gy, boolean hut) {
        final float WALL_W = hut ? 5.6f : Wood.WALL_W, WALL_H = hut ? 6.2f : Wood.WALL_H;
        Random r = new Random(77);
        float top = gy + WALL_H, y = Math.min(-6f, gy - 7f);
        for (int row = 0; y < top; row++) {
            float sh = y > gy - 2f && y < gy + 7f ? 0.72f + 0.30f * r.nextFloat() : 1.3f + 0.4f * r.nextFloat(), x = -WALL_W - 1.4f * r.nextFloat();
            while (x < WALL_W) {
                float sw = sh * (1.15f + 0.9f * r.nextFloat());
                boolean door = y < gy + 3.7f && y + sh > gy + 0.05f;
                float[][] parts = !door || x >= 1.3f || x + sw <= -1.3f ? new float[][] {{x, x + sw}} : new float[][] {{x, -1.3f}, {1.3f, x + sw}};
                for (float[] p : parts) {
                    float q = p[1] - p[0];
                    if (q < 0.12f) continue;
                    float t = 0.70f + 0.26f * r.nextFloat(), wr = r.nextFloat(), cx = (p[0] + p[1]) / 2;
                    b.colorf(t * (0.98f + 0.05f * wr), t * 0.96f, t * (0.90f - 0.04f * wr));
                    int mk = b.mark();
                    if (Math.abs(cx) < 9f && y > gy - 2f && y < gy + 7f) b.roundBox(cx, y + sh / 2, 0.12f * r.nextFloat(), q * 0.975f, sh * 0.965f, 1.0f + 0.3f * r.nextFloat(), Math.min(q, sh) * 0.16f, 63, 1);
                    else b.box(cx, y + sh / 2, 0.18f * r.nextFloat(), q * 0.98f, sh * 0.97f, 1.1f);
                    b.rough(mk, Math.min(q, sh) * 0.07f, 1.3f, 300 + row);
                }
                x += sw;
            }
            y += sh;
        }
        float bot = Math.min(-6f, gy - 7f), mid = (top + bot) / 2, hh = top - bot;
        b.colorf(0.40f, 0.38f, 0.35f);                                                              // dietro alle pietre un muro pieno
        b.box(-WALL_W / 2 - 0.65f, mid, 0.55f, WALL_W - 1.3f, hh, 0.4f); b.box(WALL_W / 2 + 0.65f, mid, 0.55f, WALL_W - 1.3f, hh, 0.4f);
        b.box(0, (gy + 3.6f + top) / 2, 0.55f, 2.7f, top - gy - 3.6f, 0.4f); b.box(0, (gy + bot) / 2, 0.55f, 2.7f, gy - bot, 0.4f);
        if (hut) roof(b, gy, top, WALL_W);
        if (!hut) for (int sd = -1; sd <= 1; sd += 2) for (int k = 0; k < 16; k++) for (int j = 0; j < 5; j++) {      // e continua a perdita d'occhio
            float t = 0.62f + 0.14f * r.nextFloat(); b.colorf(t, t * 0.97f, t * 0.90f);
            int mk = b.mark(); b.box(sd * (WALL_W + 5f + 10f * k), bot + (j + 0.5f) * hh / 5f, 0.1f, 10f, hh / 5f, 1.1f); b.rough(mk, 0.10f, 0.6f, 40 + k);
        }
        if (!hut) for (float mx = -WALL_W; mx < WALL_W; mx += 1.9f) { float t = 0.66f + 0.18f * r.nextFloat(); b.colorf(t, t * 0.96f, t * 0.88f); int mk = b.mark(); b.roundBox(mx, top + 0.55f, 0f, 1.1f, 1.3f, 1.2f, 0.08f, 63, 1); b.rough(mk, 0.07f, 1.4f, 510 + (int) (mx * 3)); }
        for (int sd = -1; sd <= 1; sd += 2) for (int k = 0; k < 5; k++) { b.colorf(1.0f, 0.98f, 0.92f); int mk = b.mark(); b.roundBox(sd * 1.62f, gy + 0.38f + k * 0.76f, -0.18f, 0.66f, 0.74f, 1.3f, 0.08f, 63, 1); b.rough(mk, 0.045f, 2f, 400 + k + sd * 9); }
        for (int i = 0; i < 9; i++) { float an = 3.1416f * (i + 0.5f) / 9f, q = 1.72f; b.colorf(1.0f, 0.98f, 0.92f); int mk = b.mark(); b.roundBox(-q * (float) Math.cos(an), gy + 3.72f + 0.62f * (float) Math.sin(an), -0.20f, 0.60f, 0.72f, 1.35f, 0.08f, 63, 1); b.rough(mk, 0.045f, 2f, 420 + i); }      // l'arco
        for (int sd = -1; sd <= 1; sd += 2) for (int k = 0; k < (hut ? 6 : 11); k++) { float t = 0.80f + 0.12f * r.nextFloat(); b.colorf(t, t * 0.96f, t * 0.9f); int mk = b.mark(); b.roundBox(sd * 5.6f, gy - 0.4f + k * 1.05f, -0.55f, 1.9f - 0.04f * k, 1.03f, 1.5f - 0.05f * k, 0.12f, 63, 1); b.rough(mk, 0.07f, 1.4f, 600 + k); }      // contrafforti
        b.colorf(0.16f, 0.15f, 0.14f);
        b.box(-1.45f, gy + 1.9f, 3.2f, 0.3f, 3.8f, 6.4f); b.box(1.45f, gy + 1.9f, 3.2f, 0.3f, 3.8f, 6.4f);
        b.box(0, gy + 3.75f, 3.2f, 2.9f, 0.3f, 6.4f); b.box(0, gy + 0.03f, 3.3f, 2.9f, 0.1f, 6.2f);
    }

    /** Timpano di tronchi, spioventi con la neve, camino, due finestre accese con le imposte rosse, i fianchi della casa. */
    private static void roof(MeshBuilder b, float gy, float top, float hw) {
        final float D = 9f, over = 0.9f, up = 3.4f;
        for (int k = 0; k < 9; k++) { float u = (k + 0.5f) / 9f, w = (hw + 0.2f) * (1f - u) * 2f, t = 0.85f + 0.2f * ((k * 7) % 3) / 2f; b.colorf(0.52f * t, 0.34f * t, 0.21f * t); b.roundBox(0, top + up * u, 0.25f, w, up / 9f + 0.02f, 0.5f, 0.1f, 63, 1); }
        for (int sd = -1; sd <= 1; sd += 2) {
            float x0 = sd * (hw + over), y0 = top - up * over / hw, l = (float) Math.sqrt(hw * hw + up * up), nx = sd * up / l, ny = hw / l;
            for (int q = 0; q < 2; q++) {                                             // assi scure e, sopra, un palmo di neve
                float th = q == 0 ? 0.16f : 0.52f, z0 = q == 0 ? -1.1f : -0.95f, a = q == 0 ? 0f : 0.16f; if (q == 0) b.colorf(0.34f, 0.23f, 0.16f); else b.colorf(1.32f, 1.38f, 1.52f);
                float ax = x0 + nx * a, ay = y0 + ny * a, cx = nx * a, cy = top + up + ny * a, tx = nx * (th - a), ty = ny * (th - a);
                if (sd > 0) { b.quad(cx + tx, cy + ty, z0, ax + tx, ay + ty, z0, ax + tx, ay + ty, D, cx + tx, cy + ty, D, nx, ny, 0, 0, 0, 1, 1); } else b.quad(ax + tx, ay + ty, z0, cx + tx, cy + ty, z0, cx + tx, cy + ty, D, ax + tx, ay + ty, D, nx, ny, 0, 0, 0, 1, 1);
                if (sd > 0) b.quad(cx, cy, z0, ax, ay, z0, ax + tx, ay + ty, z0, cx + tx, cy + ty, z0, 0, 0, -1, 0, 0, 1, 1); else b.quad(ax, ay, z0, cx, cy, z0, cx + tx, cy + ty, z0, ax + tx, ay + ty, z0, 0, 0, -1, 0, 0, 1, 1);
                b.quad(ax, ay, z0, ax + tx, ay + ty, z0, ax + tx, ay + ty, D, ax, ay, D, sd, 0, 0, 0, 0, 1, 1); b.quad(ax + tx, ay + ty, z0, ax, ay, z0, ax, ay, D, ax + tx, ay + ty, D, sd, 0, 0, 0, 0, 1, 1);
            }
            b.colorf(0.50f, 0.47f, 0.44f); b.box(sd * (hw - 0.2f), gy + (top - gy) / 2 - 1f, D / 2, 0.4f, top - gy + 2f, D);
            float wx = sd * 3.7f, wy = gy + 2.9f; b.colorf(1.9f, 1.35f, 0.62f); b.box(wx, wy, -0.42f, 1.0f, 1.2f, 0.2f); b.colorf(0.30f, 0.20f, 0.14f); b.box(wx, wy, -0.55f, 0.09f, 1.25f, 0.07f); b.box(wx, wy, -0.55f, 1.05f, 0.09f, 0.07f); b.box(wx, wy - 0.68f, -0.60f, 1.3f, 0.14f, 0.35f); b.box(wx, wy + 0.68f, -0.55f, 1.25f, 0.14f, 0.2f);
            for (int q = -1; q <= 1; q += 2) { b.colorf(0.80f, 0.16f, 0.12f); b.box(wx + q * 0.86f, wy, -0.55f, 0.52f, 1.3f, 0.1f); b.colorf(1f, 0.96f, 0.88f); b.box(wx + q * 0.86f, wy, -0.62f, 0.30f, 0.12f, 0.05f); }
        }
        b.colorf(0.62f, 0.58f, 0.55f); b.roundBox(-2.6f, top + 3.1f, 3.4f, 1.1f, 3.0f, 1.1f, 0.08f, 63, 1); b.colorf(1.3f, 1.36f, 1.5f); b.roundBox(-2.6f, top + 4.7f, 3.4f, 1.25f, 0.35f, 1.25f, 0.14f, 63, 2);
    }

    /** L'edera sulle mura. */
    void ivy(MeshBuilder b, float gy) {
        Random r = new Random(5);
        for (int i = 0; i < 46; i++) {
            float x = (i % 2 == 0 ? -1 : 1) * (2.6f + 12f * r.nextFloat() * r.nextFloat() + 2f * r.nextFloat()), y = gy + 0.5f + 9f * r.nextFloat() * (0.4f + 0.6f * r.nextFloat()), k = 0.45f + 0.6f * r.nextFloat();
            s.foliageLobe(b, x, y, -0.62f, k, k * 1.15f, 0.22f, 9, 6, new float[] {0.36f, 0.54f, 0.22f}, 0.85f + 0.3f * r.nextFloat(), 0.15f, r);
        }
    }
}
