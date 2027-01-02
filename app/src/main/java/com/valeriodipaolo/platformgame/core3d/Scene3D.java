package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;

import java.util.Random;

/** Costruisce i modelli del livello 3D e disegna un fotogramma su un Gfx3D. */
public final class Scene3D {
    private static final float FOG_R = 0.745f, FOG_G = 0.847f, FOG_B = 0.933f;
    private static final float PIT_DEPTH = 5f, LAVA_DEPTH = 3.2f;
    private static final float SEAM = 3.4f;                    // distanza dal sentiero a cui il prato lascia il posto al sottobosco
    private static final int CH = 16;                          // il paesaggio è diviso in blocchi lunghi 16 m: si disegnano solo quelli vicini

    // tipi di mesh a blocchi
    static final int K_GRASS = 0, K_DIRT = 1, K_STONE = 2, K_BANK = 3, K_FOREST = 4, K_TRUNK = 5, K_CROWN = 6,
            K_TUFT = 7, K_FERN = 8, K_FLOWER = 9, K_ROCK = 10, K_RAY = 11, K_FIR = 12, K_BLOB = 13, K_PROP = 14, K_GLOW = 15, K_TRAIL = 16, K_FROND = 17, K_N = 18;
    /** Sentiero di terra battuta che serpeggia in mezzo al prato: mezza larghezza e posizione del centro. */
    static final float TRAIL_HW = 0.8f;

    static float trailX(float z) {
        return 1.25f * (float) Math.sin(z * 0.19f) + 0.55f * (float) Math.sin(z * 0.071f + 1.3f);
    }
    private static final int[] K_TEX_SUMMER = {Img.R3_GRASS, Img.R3_DIRT, Img.R3_ROCK, Img.R3_GRASS, Img.R3_FOREST, Img.R3_BARK,
            Img.R3_BRANCH, Img.R3_TUFT, Img.R3_FERN, Img.R3_FLOWERS, Img.R3_ROCK, Img.R3_RAY, Img.R3_FIRTREE, Img.R3A_FOLIAGE};
    private static final int[] K_TEX_AUTUMN = {Img.R3A_GRASS, Img.R3_DIRT, Img.R3_ROCK, Img.R3A_GRASS, Img.R3A_FOREST, Img.R3_BARK,
            Img.R3A_CROWN, Img.R3A_TUFT, Img.R3_FERN, Img.R3A_FLOWERS, Img.R3_ROCK, Img.R3_RAY, Img.R3A_TREE, Img.R3A_FOLIAGE};
    private static final int[] K_TEX_SPRING = {Img.R3D_GRASS, Img.R3_DIRT, Img.R3_ROCK, Img.R3D_GRASS, Img.R3D_FOREST, Img.R3_BARK,
            Img.R3D_CROWN, Img.R3D_TUFT, Img.R3_FERN, Img.R3D_FLOWERS, Img.R3_ROCK, Img.R3_RAY, Img.R3D_TREE, Img.R3D_FOLIAGE};
    private static final int[] K_TEX_AURORA = {Img.R3B_GRASS, Img.R3B_ICE, Img.R3_ROCK, Img.R3B_GRASS, Img.R3B_FOREST, Img.R3_BARK,
            Img.R3B_BRANCH, Img.R3B_TUFT, Img.R3B_TUFT, Img.R3B_FLOWERS, Img.R3_ROCK, Img.R3_RAY, Img.R3B_TREE, Img.R3B_ICE};
    private static final int[] K_TEX_FIRE = {Img.R3C_GRASS, Img.R3C_LAVA, Img.R3_ROCK, Img.R3C_GRASS, Img.R3C_FOREST, Img.R3_BARK,
            Img.R3C_BRANCH, Img.R3C_TUFT, Img.R3C_TUFT, Img.R3C_FLOWERS, Img.R3_ROCK, Img.R3_RAY, Img.R3C_TREE, Img.R3C_BRANCH};
    private static final int[] K_TEX_JUNGLE = {Img.R3J_GRASS, Img.R3J_SAND, Img.R3J_TEMPLE, Img.R3J_GRASS, Img.R3J_FOREST, Img.R3_BARK,
            Img.R3J_CROWN, Img.R3J_TUFT, Img.R3_FERN, Img.R3J_FLOWERS, Img.R3_ROCK, Img.R3_RAY, Img.R3J_TREE, Img.R3J_FOLIAGE};
    /** Chiome della giungla: verdi profondi, qualche verde acido e un albero in fiore. */
    static final float[][] JUNGLE_TINT = {{1.02f, 1.12f, 0.92f}, {0.84f, 1.02f, 0.84f}, {1.18f, 1.16f, 0.82f}, {0.90f, 1.08f, 1.02f}, {1.10f, 1.06f, 0.78f}, {1.30f, 1.00f, 0.78f}};      // la fronda è già verde
    static final float[][] JUNGLE_LEAF = {{0.55f, 0.95f, 0.5f}, {0.4f, 0.8f, 0.42f}, {0.7f, 1.0f, 0.45f}, {0.45f, 0.9f, 0.6f}, {0.62f, 0.86f, 0.38f}, {1.0f, 0.62f, 0.5f}};
    private static final int[] K_TEX_DESERT = {Img.R3S_SAND, Img.R3S_STONE, Img.R3S_STONE, Img.R3S_SAND, Img.R3S_DUNE, Img.R3_BARK,
            Img.R3J_CROWN, Img.R3J_TUFT, Img.R3_FERN, Img.R3J_FLOWERS, Img.R3_ROCK, Img.R3_RAY, Img.R3J_TREE, Img.R3J_FOLIAGE};
    private static final int[] K_TEX_FACTORY = {Img.R3F_FLOOR, Img.R3F_PANEL, Img.R3F_BLOCK, Img.R3F_PANEL, Img.R3F_PANEL, Img.R3_BARK,
            Img.R3J_CROWN, Img.R3J_TUFT, Img.R3_FERN, Img.R3J_FLOWERS, Img.R3F_PANEL, Img.R3_RAY, Img.R3J_TREE, Img.R3J_FOLIAGE, Img.R3F_METAL};      // in fabbrica gli arredi sono di metallo verniciato, graffiato e macchiato di ruggine
    private static final int[] K_TEX_MINE = {Img.R3M_ROCK, Img.R3M_WALL, Img.R3M_BLOCK, Img.R3M_ROCK, Img.R3M_WALL, Img.R3M_TIMBER,
            Img.R3J_CROWN, Img.R3J_TUFT, Img.R3_FERN, Img.R3J_FLOWERS, Img.R3M_WALL, Img.R3_RAY, Img.R3J_TREE, Img.R3J_FOLIAGE};
    private static final int[] K_TEX_HEAVEN = {Img.R3H_TURF, Img.R3H_ROCK, Img.R3H_MARBLE, Img.R3H_SLOPE, Img.R3H_ROCK, Img.R3_BARK,
            Img.R3A_CROWN, Img.R3A_TUFT, Img.R3_FERN, Img.R3D_FLOWERS, Img.R3H_ROCK, Img.R3_RAY, Img.R3D_TREE, Img.R3D_FOLIAGE};
    /** Tinte delle chiome d'autunno: arancio, rosso, giallo, ruggine, verde, zucca. */
    static final float[][] AUTUMN_TINT = {{1.0f, 0.76f, 0.42f}, {1.0f, 0.50f, 0.38f}, {1.0f, 0.96f, 0.46f},
            {0.96f, 0.66f, 0.36f}, {0.76f, 0.9f, 0.40f}, {1.0f, 0.60f, 0.28f}};

    /** Tinte delle chiome di primavera: ciliegi rosa e bianchi, qualche albero verde tenero. */
    static final float[][] SPRING_TINT = {{1.0f, 0.78f, 0.88f}, {1.0f, 0.92f, 0.96f}, {1.0f, 0.70f, 0.82f},
            {0.80f, 1.0f, 0.60f}, {1.0f, 0.96f, 0.98f}, {0.72f, 1.0f, 0.55f}};
    /** Estate: cespugli di un verde naturale, più scuro e meno acido. */
    static final float[][] SUMMER_TINT = {{0.62f, 0.74f, 0.50f}, {0.56f, 0.70f, 0.52f}, {0.70f, 0.76f, 0.46f}, {0.52f, 0.66f, 0.48f}};
    float[][] tints() { return jungle ? JUNGLE_TINT : spring ? SPRING_TINT : ktex == K_TEX_SUMMER ? SUMMER_TINT : ktex == Wood.K_TEX || ktex == Wood.K_TEX_SNOW ? Wood.TINT : AUTUMN_TINT; }

    private static final class Tree {
        float x, y, z, h, rad, tint;
        int row;
    }

    final float[] view = new float[16];
    private final float[] proj = new float[16], m = new float[16], m2 = new float[16];
    private final float[] ident = Mat4.identity();

    private Mesh sky, mountains, pitFloor, pitWater, padDome, padTop, beeBody, beeWings, hiveMesh, hiveTree, hiveBranch, hiveRope;
    private Mesh[][] land;                       // [tipo][blocco]
    private MeshBuilder[][] mbs;
    private int zBase, nChunks;
    private Tree[] trees;
    World3D lvl;
    private float[] fadeG;
    private int fadeZ0, fadeNz;
    private Mesh leaf, crateStar;
    private final FoeModels foes = new FoeModels();
    boolean autumn, aurora, fire, spring, heaven, jungle;
    /** Isola tropicale: 14 giungla di giorno, 16 tempio al tramonto, 18 fiume di notte. */
    int isle;
    /** Mondi senza bosco: 20 deserto, 22 fabbrica, 24 miniera (0 negli altri). */
    int dry;
    final Decor decor = new Decor(this);
    final Earth earth = new Earth(this);
    /** Il bosco sul lago dell'estate rifatta. */
    final Wood wood = new Wood(this);
    private Mesh wing;
    private Mesh flake, curtain;
    int[] ktex = K_TEX_SUMMER;
    private float pitD = PIT_DEPTH;
    private float fogR = FOG_R, fogG = FOG_G, fogB = FOG_B;
    /** Quanto il bordo dei burroni si arrotonda verso il basso (0 = spigolo vivo). */
    private float lip;
    private Mesh flame, ember, logMesh, vent;
    private Mesh[] thornMesh;
    Mesh crate, shadow;
    private Mesh gem, coin, ring, gateStone, gateDoor, gateGold, gateLight;
    private final HeroModel hero = new HeroModel();
    private int builtFor = -1;
    /** Inquadrature provate (il gioco usa la 4, "Alta"; le altre restano per le anteprime): distanza dietro il robot, altezza dell'occhio, quanto avanti guarda e a che quota. */
    public static final String[] CAM_NAMES = {"Classica", "Vicina", "Vicina e inclinata", "Alta", "Dall'alto"};
    private static final float[] CAM_BACK = {6.0f, 4.2f, 3.9f, 6.2f, 3.6f}, CAM_EYE = {3.3f, 2.9f, 4.3f, 6.0f, 7.2f},
            CAM_AHEAD = {5.0f, 4.5f, 3.0f, 4.5f, 2.2f}, CAM_LOOKY = {1.0f, 0.9f, 0.3f, 0.3f, -0.2f};
    /** Inquadratura del gioco (indice 0..4): scelta da Valerio, niente selettore. */
    public static int camPreset = 3;

    float camZ;
    private float turnK = Float.NaN, spunZ;
    private boolean spun;
    private float camX, camY = 0, camEye, mazeK, caveK, forkK, forkOff, gR = 1, gG = 1, gB = 1;
    /** Luci delle grotte (i cristalli): {x, y, z, r, g, b}. */
    private final java.util.ArrayList<float[]> caveLights = new java.util.ArrayList<>();
    private boolean camEyeInit;
    private float backK, nearZ, farZ;
    private static final int[] PEEK_KINDS = {K_BANK, K_FOREST, K_TUFT};      // solo la montagna: colonne, menhir, muri e alberi restano interi
    private static final int[] PEEK_WOOD = {K_BANK, K_FOREST, K_TUFT, K_CROWN, K_BLOB, K_FROND, K_TRUNK};      // nel bosco si aprono anche le chiome
    boolean back;
    private boolean camInit;
    final float[] lt = new float[3];

    // ------------------------------------------------------------------ rumore e luce calcolata in anticipo

    static float hash(int x, int z, int s) {
        int h = x * 374761393 + z * 668265263 + s * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / 16777215f;
    }

    static float vnoise(float x, float z, int s) {
        int xi = (int) Math.floor(x), zi = (int) Math.floor(z);
        float fx = x - xi, fz = z - zi;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        float a = hash(xi, zi, s), b = hash(xi + 1, zi, s), c = hash(xi, zi + 1, s), d = hash(xi + 1, zi + 1, s);
        return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
    }

    /**
     * Moltiplicatore di colore in (x, z): variazione dell'erba, ombre degli alberi proiettate dal sole (più fredde e azzurre,
     * perché lì arriva solo la luce del cielo) con macchie di luce tra le foglie. Risultato in lt[0..2].
     */
    void lightAt(float x, float z, float base) {
        float macro = 0.84f + 0.32f * vnoise(x * 0.17f, z * 0.17f, 9) + 0.08f * (vnoise(x * 0.9f, z * 0.9f, 4) - 0.5f);
        float dry = vnoise(x * 0.11f + 30, z * 0.11f, 3);
        float r = macro * (1f + 0.22f * dry), g = macro * (1f + 0.04f * dry), b = macro * (1f - 0.28f * dry);
        // ombre
        float sdx = -Gfx3D.LX, sdz = -Gfx3D.LZ, sl = (float) Math.sqrt(sdx * sdx + sdz * sdz);
        sdx /= sl;
        sdz /= sl;
        float sunlit = 1f;
        int lo = firstTree(z - 16f);
        for (int k = lo; k < trees.length; k++) {
            Tree t = trees[k];
            if (t.z > z + 6f) break;
            float yc = t.h * 0.55f;
            float cx = t.x - Gfx3D.LX / Gfx3D.LY * yc, cz = t.z - Gfx3D.LZ / Gfx3D.LY * yc;
            float dx = x - cx, dz = z - cz;
            float along = dx * sdx + dz * sdz, perp = -dx * sdz + dz * sdx;
            float major = t.rad * 1.2f + t.h * 0.42f, minor = t.rad * 1.3f;
            float d2 = (along / major) * (along / major) + (perp / minor) * (perp / minor);
            if (d2 >= 1f) continue;
            float cover = 1f - Math.max(0f, (float) Math.sqrt(d2) - 0.5f) * 2f;
            cover = Math.max(0f, Math.min(1f, cover));
            cover *= 0.45f + 0.55f * vnoise(x * 1.3f + 11, z * 1.3f, 5);          // spiragli di luce tra le foglie
            sunlit *= 1f - cover * 0.92f;
        }
        float sh = 1f - sunlit;
        r *= (1f - sh) + sh * 0.50f;
        g *= (1f - sh) + sh * 0.58f;
        b *= (1f - sh) + sh * 0.72f;
        if (this.dry == 24) {                                     // in miniera la luce viene solo dalle lanterne, una ogni sette passi
            float dz = ((z - 2f) % 7f + 7f) % 7f;
            dz = Math.min(dz, 7f - dz);
            float k = 0.74f + 0.56f * (float) Math.exp(-dz * dz / 4f) * (float) Math.exp(-Math.max(0f, Math.abs(x) - 2.5f) * 0.25f);
            r *= k * 1.02f; g *= k * 0.97f; b *= k * 0.90f;
        }
        lt[0] = r * base;
        lt[1] = g * base;
        lt[2] = b * base;
    }

    private void grade(Gfx3D g, float r, float gg, float b) { gR = r; gG = gg; gB = b; g.grade(r, gg, b); }

    // ------------------------------------------------------------------ grotte

    private float[] caveAt(float x, float z) {
        for (float[] c : lvl.caves) if (x >= c[0] && x <= c[1] && z >= c[2] && z <= c[3]) return c;
        return null;
    }

    /** Larghezza del fondo della caverna fuori dal percorso, tra l'ultima corsia e la parete esterna. */
    private static final float CAVE_FLOOR = 2.2f;

    /** Lato della grotta: -1 a sinistra del costone, +1 a destra, 0 galleria (tutto il sentiero sotto la volta). */
    private static int caveSide(float[] c) { return c.length > 8 ? (int) c[8] : -1; }

    /** Lati con la parete esterna e il fondo largo della caverna: quello della grotta, o tutti e due in una galleria. */
    private static int[] outerSides(float[] c) { int s = caveSide(c); return s == 0 ? new int[] {-1, 1} : new int[] {s}; }

    private static boolean outerAt(float[] c, int s) { int k = caveSide(c); return k == 0 || k == s; }

    /** Bordo del percorso della grotta dal lato s. */
    private static float edgeX(float[] c, int s) { return s < 0 ? c[0] : c[1]; }

    /** (x, z) sta sotto la volta di una grotta, allargata di m (e della collina di roccia verso l'esterno)? */
    private boolean overCave(float x, float z, float m) {
        for (float[] c : lvl.caves) {
            float a = c[0] - (outerAt(c, -1) ? CAVE_FLOOR + 6f : 0f) - m, b = c[1] + (outerAt(c, 1) ? CAVE_FLOOR + 6f : 0f) + m;
            if (x >= a && x <= b && z >= c[2] - m && z <= c[3] + m) return true;
        }
        return false;
    }

    /** (x, z) è sul prato accanto al ramo all'aperto di un bivio, dove la camera di quel ramo si sposta? */
    private boolean besideFork(float x, float z, float m) {
        for (float[] c : lvl.caves) {
            int s = caveSide(c);
            if (s == 0 || z <= c[6] - 8f - m || z >= c[7] + 4f + m) continue;
            if (s < 0 ? x > HALF && x < HALF + 7f + m : x < -HALF && x > -HALF - 7f - m) return true;
        }
        return false;
    }

    // colori della grotta secondo il tema: roccia, cristallo principale e secondario
    private float rockR = 0.86f, rockG = 0.81f, rockB = 0.75f, caveDark = 1f;
    private float[] crystA = {0.42f, 0.86f, 1f}, crystB = {0.78f, 0.5f, 1f};

    private void cavePalette(int theme) {
        caveDark = 1f;
        crystA = new float[] {0.42f, 0.86f, 1f}; crystB = new float[] {0.78f, 0.5f, 1f};
        rockR = 0.86f; rockG = 0.81f; rockB = 0.75f;
        if (theme == 4) { rockR = 0.92f; rockG = 0.77f; rockB = 0.62f; crystA = new float[] {1f, 0.72f, 0.3f}; crystB = new float[] {0.45f, 0.85f, 1f}; }
        else if (theme == 6) { rockR = 0.78f; rockG = 0.88f; rockB = 1.02f; crystA = new float[] {0.72f, 0.95f, 1f}; crystB = new float[] {0.92f, 0.97f, 1f}; caveDark = 0.75f; }
        else if (theme == 10) { rockR = 0.72f; rockG = 0.82f; rockB = 0.6f; crystA = new float[] {1f, 0.56f, 0.86f}; crystB = new float[] {0.5f, 0.9f, 1f}; }
        else if (theme == 12) { rockR = 0.9f; rockG = 0.88f; rockB = 0.86f; crystA = new float[] {0.5f, 0.88f, 1f}; crystB = new float[] {1f, 0.86f, 0.45f}; caveDark = 0.85f; }
    }

    /** Quota dell'intradosso della volta: segue il muro che la regge (alto quanto serve sopra il salto più alto). */
    private float roofY(float[] c, float z) {
        int a = (int) c[6], b = (int) c[7] - 1;
        float t = z - 0.5f;
        int i0 = (int) Math.floor(t);
        float f = t - i0;
        int z0 = Math.max(a, Math.min(b, i0)), z1 = Math.max(a, Math.min(b, i0 + 1));
        return lvl.caveRoof[z0] * (1 - f) + lvl.caveRoof[z1] * f;       // raccordata: la camera, che ci sta sotto, non scatta
    }

    /** La casella (x, z) è il costone di roccia di un bivio (disegnato a massi, non a blocchi)? */
    private boolean caveWall(int x, int z) {
        for (float[] c : lvl.caves) if (x == (int) c[5] && z >= c[6] && z < c[7]) return true;
        return false;
    }

    /** Cima del costone alla z data: le quote delle caselle raccordate, senza gradini. */
    private float costoneTop(float[] c, float z) {
        int wl = (int) c[5], a = (int) c[6], b = (int) c[7] - 1;
        float t = z - 0.5f;
        int i0 = (int) Math.floor(t);
        float f = t - i0;
        f = f * f * (3 - 2 * f);
        int z0 = Math.max(a, Math.min(b, i0)), z1 = Math.max(a, Math.min(b, i0 + 1));
        return lvl.height[z0 * W + wl] * (1 - f) + lvl.height[z1 * W + wl] * f;
    }

    /** Quanto la roccia rientra dal filo della casella (sempre >= 0): gobbe grandi, piccole e qualche cengia. */
    private static float costoneIn(float y, float z, float sgn) {
        // gobbe grandi e piccole, e strati di roccia quasi orizzontali (appena inclinati): una parete naturale, non un tramezzo
        float strata = y * 1.15f + 0.35f * vnoise(z * 0.25f, sgn * 5f, 34) * 3f + z * 0.06f;
        float band = strata - (float) Math.floor(strata);
        band = band < 0.75f ? band / 0.75f : (1f - band) / 0.25f;     // dente di sega: ogni strato sporge in alto e rientra sotto
        float v = 0.04f + 0.24f * vnoise(y * 0.6f + sgn * 7f, z * 0.45f, 31) + 0.1f * vnoise(y * 2.2f, z * 2.0f + sgn * 3f, 32)
                + 0.09f * band * vnoise(z * 0.35f, y * 0.3f + sgn, 35)
                + 0.1f * Math.max(0f, vnoise(y * 0.4f, z * 0.18f + sgn, 33) * 2f - 1f)
                + 0.16f * Math.max(0f, 1f - Math.abs(vnoise(z * 1.1f + sgn * 2f, y * 0.12f, 36) * 2f - 1f) * 4f);   // fenditure verticali
        return Math.min(0.46f, v);
    }

    /** Muschio ed erba sulla roccia all'aperto (0 = niente): sulle facce rivolte in su e a chiazze lungo le pareti. */
    private float mossK;

    private void rockVert(MeshBuilder b, float[] p, float[] n, float u, float v) {
        float tone = 0.82f + 0.3f * vnoise(p[1] * 1.4f + p[0], p[2] * 1.4f, 40);
        if (p[1] < 0.7f) tone *= 0.78f + 0.22f * Math.max(0f, p[1] / 0.7f);              // piede in ombra
        if (p[1] < 0f) tone *= Math.max(0.06f, 1f + p[1] * 0.3f);                         // dove accanto c'è un vuoto: giù nel buio
        if (mossK > 0f) {
            float up = Math.max(0f, Math.min(1f, (n[1] - 0.35f) / 0.4f));
            float streak = Math.max(0f, vnoise(p[2] * 0.7f + p[0] * 0.5f, p[1] * 0.22f, 46) * 2.2f - 1.0f);   // colature verdi lungo le pareti
            float m = mossK * Math.min(1f, up * (0.6f + 0.6f * vnoise(p[0] * 0.9f, p[2] * 0.9f, 47)) + streak * 1.6f);
            float mt = tone * (0.8f + 0.25f * vnoise(p[0] * 3f, p[2] * 3f, 48));
            b.colorf(rockR * tone * (1 - m) + 0.40f * mt * m, rockG * tone * (1 - m) + 0.52f * mt * m, rockB * tone * (1 - m) + 0.24f * mt * m);
            b.vert(p[0], p[1], p[2], n[0], n[1], n[2], u, v);
            return;
        }
        b.colorf(rockR * tone, rockG * tone, rockB * tone);
        b.vert(p[0], p[1], p[2], n[0], n[1], n[2], u, v);
    }

    /** Se non è null, rockGrid orienta ogni normale verso (x, y) = (orientC[0], orientC[1]) (orientC[2] = +1) o via da lì (-1). */
    private float[] orientC;

    /** Griglia di punti -> triangoli con normali morbide (calcolate sulla griglia), orientate verso (ox, oy, oz). */
    private void rockGrid(MeshBuilder b, float[][][] P, float ox, float oy, float oz, boolean uvZ) {
        int nu = P.length, nv = P[0].length;
        float[][][] N = new float[nu][nv][];
        for (int i = 0; i < nu; i++) for (int j = 0; j < nv; j++) {
            float[] a = P[Math.max(0, i - 1)][j], bb = P[Math.min(nu - 1, i + 1)][j], c = P[i][Math.max(0, j - 1)], d = P[i][Math.min(nv - 1, j + 1)];
            float ux = bb[0] - a[0], uy = bb[1] - a[1], uz = bb[2] - a[2], vx = d[0] - c[0], vy = d[1] - c[1], vz = d[2] - c[2];
            float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
            float qx = ox, qy = oy, qz = oz;
            if (orientC != null) { qx = (orientC[0] - P[i][j][0]) * orientC[2]; qy = (orientC[1] - P[i][j][1]) * orientC[2]; qz = 0; }
            if (nx * qx + ny * qy + nz * qz < 0) { nx = -nx; ny = -ny; nz = -nz; }
            float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-6f;
            N[i][j] = new float[] {nx / l, ny / l, nz / l};
        }
        int[][] q = {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i + 1 < nu; i++) for (int j = 0; j + 1 < nv; j++) {
            boolean flat = Math.abs(N[i][j][1]) + Math.abs(N[i + 1][j + 1][1]) > 1.35f;      // dove è quasi piano la trama si stende da sopra: di fianco si stirava in lunghe strisce
            for (int[] k : q) {
                float[] p = P[i + k[0]][j + k[1]];
                rockVert(b, p, N[i + k[0]][j + k[1]], (uvZ ? p[2] : p[0]) * 0.4f, (flat ? uvZ ? p[0] : p[2] : p[1]) * 0.4f);
            }
        }
    }

    /** Fianco del costone verso la grotta (sgn -1) o verso il ramo all'aperto (+1). */
    private void costoneSide(World3D w, float[] c, float sgn) {
        float wx = c[5] - HALF + 0.5f, zs = c[6], ze = c[7];
        // il fianco scende ben sotto il prato: lungo i vuoti accanto al costone la parete continua giù nel buio
        int nz = (int) Math.ceil((ze - zs) / 0.3f), ny = 48;
        float[][][] P = new float[nz + 1][ny + 1][];
        for (int i = 0; i <= nz; i++) {
            float z = zs + (ze - zs) * i / nz, top = costoneTop(c, z);
            float tz = Math.min(1f, Math.min(z - zs, ze - z) / 0.8f);
            for (int j = 0; j <= ny; j++) {
                float y = -6f + (top + 6f) * j / ny;
                float ty = Math.min(1f, (top - y) / 0.6f);
                float in = 0.03f + (costoneIn(y, z, sgn) - 0.03f) * tz * ty;
                P[i][j] = new float[] {wx + sgn * (0.5f - in), y, z};
            }
        }
        // a pezzi di un metro e mezzo: ogni pezzo nel suo blocco, così la parete lontana si libera con il resto
        for (int i0 = 0; i0 < nz; i0 += 5) {
            int i1 = Math.min(nz, i0 + 5);
            float[][][] part = java.util.Arrays.copyOfRange(P, i0, i1 + 1);
            rockGrid(mb(K_ROCK, part[0][0][2]), part, sgn, 0, 0, true);
        }
        // la cima: una cresta irregolare appena sopra la quota del muro
        for (int i0 = 0; i0 < nz; i0 += 5) {
            int i1 = Math.min(nz, i0 + 5), nx = 4;
            float[][][] T = new float[i1 - i0 + 1][nx + 1][];
            for (int i = i0; i <= i1; i++) {
                float z = zs + (ze - zs) * i / nz, top = costoneTop(c, z);
                for (int k = 0; k <= nx; k++) {
                    float x = wx - 0.47f + 0.94f * k / nx, edge = 1f - Math.abs(k - nx / 2f) / (nx / 2f);
                    T[i - i0][k] = new float[] {x, top + 0.02f + edge * 0.35f * vnoise(x * 3f, z * 1.3f, 44), z};
                }
            }
            if (sgn > 0) rockGrid(mb(K_ROCK, T[0][0][2]), T, 0, 1, 0, true);
        }
    }

    /** Testate del costone, all'inizio e alla fine del bivio: rientrano verso l'interno come i fianchi. */
    private void costoneEnds(World3D w, float[] c) {
        float wx = c[5] - HALF + 0.5f;
        for (int e = 0; e < 2; e++) {
            float ze = e == 0 ? c[6] : c[7], sz = e == 0 ? 1f : -1f, top = costoneTop(c, ze);
            int nx = 8, ny = 32;
            float[][][] P = new float[nx + 1][ny + 1][];
            for (int i = 0; i <= nx; i++) {
                float x = wx - 0.5f + i / (float) nx, tx = Math.min(1f, (0.5f - Math.abs(x - wx)) / 0.25f);
                for (int j = 0; j <= ny; j++) {
                    float y = -0.3f + (top + 0.3f) * j / ny, ty = Math.min(1f, (top - y) / 0.6f);
                    float in = 0.03f + (costoneIn(y, x * 2f + e * 9f, sz) - 0.03f) * tx * ty;
                    P[i][j] = new float[] {x, y, ze + sz * in};
                }
            }
            rockGrid(mb(K_ROCK, ze), P, 0, 0, -sz, false);
        }
    }

    /** Sezione della volta: esponenti della superellisse (parete quasi dritta che si piega in un soffitto quasi piano). */
    private static final float VAULT_PX = 0.55f, VAULT_PY = 0.7f;
    /** La parete della caverna rientra di tanto rispetto al vecchio filo dei massi. */
    private static final float VAULT_IN = 1.1f;

    /**
     * Parete esterna e volta della grotta (lato s): un'unica superficie di roccia viva, dal fondo alla cima, con gobbe e strati;
     * sopra, la collina che la copre, con muschio ed erba dove la roccia guarda il cielo; alle due bocche l'orlo tra le due.
     * cx = x dove la volta finisce (centro del costone o della galleria).
     */
    private void caveVault(World3D w, float[] c, int s, float wx, float cx, Random r) {
        float moss = w.theme == 6 || w.theme == 4 || w.theme == 12 ? 0f : 1f;          // ghiaccio, fuoco, cielo: niente muschio
        float z0 = c[2], z1 = c[3];
        float ow = (s < 0 ? c[0] - CAVE_FLOOR - 1.35f : c[1] + CAVE_FLOOR + 1.35f) - s * VAULT_IN;
        float a = Math.abs(ow - cx);
        boolean tunnel = c[5] < 0;
        int nz = Math.max(2, (int) Math.ceil((z1 - z0) / 0.3f)), nb = 3, na = 30, nj = nb + na;
        float[][][] IN = new float[nz + 1][nj + 1][], OUT = new float[nz + 1][nj + 1][];
        for (int i = 0; i <= nz; i++) {
            float z = z0 + (z1 - z0) * i / nz, b = roofY(c, z);
            float top = tunnel ? b + 1.6f : Math.max(b + 0.8f, costoneTop(c, z) + 0.3f);
            float taper = Math.min(1f, Math.min(z - z0, z1 - z) / 2.2f);
            taper = taper * taper * (3 - 2 * taper);
            float tw = 0.45f + 2.6f * taper, tt = 0.5f + (top - b - 0.5f) * taper;
            for (int j = 0; j <= nj; j++) {
                float px, py, ox, oy;
                if (j < nb) {                                            // sotto il fondo: la parete continua un poco nella terra
                    float y = -1.2f + 1.2f * j / nb;
                    px = ow; py = y; ox = ow + s * tw; oy = y - 0.6f;
                } else {
                    float th = (float) (Math.PI / 2) * (j - nb) / na, co = Math.max(0f, (float) Math.cos(th)), si = Math.min(1f, (float) Math.sin(th));   // a 90° il coseno in float è appena negativo: pow darebbe NaN
                    float ex = (float) Math.pow(co, VAULT_PX), ey = (float) Math.pow(si, VAULT_PY);
                    px = cx + s * a * ex; py = b * ey;
                    ox = cx + s * (a + tw) * ex - (j == nj && !tunnel ? s * 0.5f : 0f);
                    oy = -0.6f + (b + tt + 0.6f) * ey;
                }
                // rilievo: verso l'esterno della caverna (mai dentro lo spazio dei salti), gobbe grandi, piccole e strati
                float ang = (float) Math.atan2(py - b * 0.3f, (px - cx) * s), dxr = (float) Math.cos(ang) * s, dyr = (float) Math.sin(ang);
                float k = j / (float) nj;
                float d = 0.5f * vnoise(k * 4f + s, z * 0.55f, 51) + 0.2f * vnoise(k * 13f, z * 1.7f, 52)
                        + 0.12f * Math.abs((float) Math.sin(py * 1.9f + 0.8f * vnoise(z * 0.3f, k, 53) * 3f));
                d *= 0.35f + 0.65f * taper + 0.3f * (1 - taper) * vnoise(k * 7f, z, 54);
                IN[i][j] = new float[] {px + dxr * d, py + dyr * d, z};
                float d2 = 0.45f * vnoise(k * 3f - s, z * 0.4f, 55) + 0.18f * vnoise(k * 11f, z * 1.4f, 56) - 0.25f;
                OUT[i][j] = new float[] {ox + dxr * d2, oy + dyr * d2, z};
            }
        }
        float cyC = 0f;
        for (int i0 = 0; i0 < nz; i0 += 5) {                            // a pezzi di un metro e mezzo, come il costone
            int i1 = Math.min(nz, i0 + 5);
            float zz = IN[i0][0][2];
            orientC = new float[] {cx, roofY(c, zz) * 0.3f, 1f};
            rockGrid(mb(K_ROCK, zz), java.util.Arrays.copyOfRange(IN, i0, i1 + 1), 0, 0, 0, true);
            orientC = new float[] {cx, cyC - 2f, -1f};
            mossK = moss;
            if (w.slide == null) rockGrid(mb(K_ROCK, zz), java.util.Arrays.copyOfRange(OUT, i0, i1 + 1), 0, 0, 0, true);      // sottoterra il fuori non c'è
            mossK = 0f;
        }
        // orli delle bocche: dalla volta alla collina, un poco sbrecciati
        for (int e = 0; e < 2; e++) {
            int i = e == 0 ? 0 : nz;
            float sz = e == 0 ? -1f : 1f;
            float[][][] R = new float[nj + 1][3][];
            for (int j = 0; j <= nj; j++) {
                float[] p = IN[i][j], q = OUT[i][j];
                for (int m = 0; m < 3; m++) {
                    float t = m / 2f, bul = (float) Math.sin(Math.PI * t) * (0.15f + 0.35f * vnoise(j * 0.35f, e * 5f, 57));
                    R[j][m] = new float[] {p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t, p[2] + sz * bul};
                }
            }
            orientC = null;
            mossK = 0.5f * moss;
            rockGrid(mb(K_ROCK, IN[i][0][2]), R, 0, 0, sz, false);
            mossK = 0f;
        }
        orientC = null;
    }

    /** Quota dell'intradosso della volta alla x data (per appendere le stalattiti alla roccia). */
    float vaultY(float[] c, int s, float wx, float cx, float x, float z) {
        float ow = (s < 0 ? c[0] - CAVE_FLOOR - 1.35f : c[1] + CAVE_FLOOR + 1.35f) - s * VAULT_IN;
        float a = Math.abs(ow - cx), dd = Math.min(1f, Math.abs(x - cx) / a);
        float co = (float) Math.pow(dd, 1f / VAULT_PX), si = (float) Math.sqrt(Math.max(0f, 1f - co * co));
        return roofY(c, z) * (float) Math.pow(si, VAULT_PY);
    }

    private void rockf(MeshBuilder rk, Random r, float x, float y, float z, float rx, float ry, float rz, float tone, int segs, int rings) {
        float sh = tone * (0.88f + 0.24f * r.nextFloat());
        rk.colorf(sh * rockR, sh * rockG, sh * rockB);
        rk.rock(x, y, z, rx, ry, rz, r.nextInt(99999), segs, rings);
    }

    /**
     * La grotta: dentro una collina di roccia. Dal lato esterno (o dai due lati, in una galleria) un fondo largo di pietrisco e una
     * parete di massi grandi fino alla volta; la volta di lastroni va da una parete all'altra, o dalla parete al costone che divide
     * i rami. Fuori la gobba della collina, a ogni estremità una bocca con l'architrave, qualche stalattite lungo le pareti (mai
     * sopra il percorso), grappoli di cristalli che fanno luce, e ai bordi di ogni vuoto un grappolo che lo segna.
     */
    private void buildCaves(World3D w) {
        caveLights.clear();
        cavePalette(w.theme);
        for (float[] c : w.caves) {
            Random r = new Random(41 + (int) c[2]);
            float x0 = c[0], x1 = c[1], z0 = c[2], z1 = c[3];
            boolean tunnel = c[5] < 0;
            int cs = caveSide(c);
            float wx = tunnel ? 0f : c[5] - HALF + 0.5f;                // centro del costone
            if (!tunnel) {
                // il costone: una parete di roccia viva sui due lati. Le gobbe vanno solo verso l'interno: la faccia non entra mai
                // nelle corsie, chi ci corre accanto la sfiora e non la attraversa
                mossK = w.theme == 6 || w.theme == 4 || w.theme == 12 ? 0f : 0.8f;   // la faccia all'aperto: colature di muschio
                costoneSide(w, c, -cs);
                mossK = 0f;
                costoneSide(w, c, cs);
                costoneEnds(w, c);
                // alle due testate un cumulo di massi che sale verso la collina: il costone non è una lastra che spunta dal prato
                for (int e = 0; e < 2; e++) {
                    float ze = e == 0 ? c[6] : c[7], dz = e == 0 ? 1f : -1f;
                    for (int k = 0; k < 5; k++) {
                        float z = ze + dz * (0.35f + 0.5f * k), top = costoneTop(c, z);
                        float y = Math.min(top - 0.6f, 1.6f + k * 1.25f);
                        rockf(mb(K_ROCK, z), r, wx + (r.nextFloat() - 0.5f) * 0.25f, y, z, 0.72f + 0.1f * r.nextFloat(), 0.9f + 0.4f * r.nextFloat(), 0.6f + 0.2f * r.nextFloat(), 1f, 9, 6);
                    }
                }
                // sulla cima, massi che sporgono appena: il profilo del costone è frastagliato come una cresta, non una riga dritta
                for (float z = c[6] + 0.6f; z < c[7] - 0.4f; z += 1.1f + 0.8f * r.nextFloat()) {
                    float top = costoneTop(c, z), hy = 0.35f + 0.9f * r.nextFloat();
                    rockf(mb(K_ROCK, z), r, wx + cs * (0.15f + 0.35f * r.nextFloat()), top + hy * 0.45f, z, 0.6f + 0.25f * r.nextFloat(), hy, 0.7f + 0.4f * r.nextFloat(), 1f, 8, 5);
                }
            }
            // estremi della volta: le pareti esterne (o la parete e il costone)
            float left = outerAt(c, -1) ? x0 - CAVE_FLOOR - 1.35f : wx, right = outerAt(c, 1) ? x1 + CAVE_FLOOR + 1.35f : wx;
            for (int s : outerSides(c)) {
                float ow = s < 0 ? left : right;
                caveVault(w, c, s, tunnel ? 0f : wx, tunnel ? (left + right) * 0.5f : wx, r);
                // qualche macigno ai piedi della collina, all'esterno, e ai lati delle bocche
                if (w.slide == null) for (float z = z0 - 0.5f; z < z1 + 0.5f; z += 2.5f + 2.5f * r.nextFloat()) {
                    float x = ow + s * (2.6f + 1.2f * r.nextFloat());
                    rockf(mb(K_ROCK, z), r, x, groundAt(x, z) + 0.1f, z, 0.7f + 0.6f * r.nextFloat(), 0.45f + 0.4f * r.nextFloat(), 0.7f + 0.5f * r.nextFloat(), 0.95f, 8, 5);
                }
                for (int e = 0; e < 2; e++) {
                    float z = e == 0 ? z0 - 0.4f : z1 + 0.4f;
                    for (int k = 0; k < 3; k++) {
                        float x = ow + s * (0.2f + 1.1f * k + 0.4f * r.nextFloat());
                        rockf(mb(K_ROCK, z), r, x, groundAt(x, z) + 0.15f, z + (e == 0 ? -0.3f : 0.3f) * r.nextFloat(), 0.55f + 0.35f * r.nextFloat(), 0.4f + 0.5f * r.nextFloat() * (3 - k) / 3f, 0.6f, 0.95f, 8, 5);
                    }
                }
                float ex = edgeX(c, s);
                // fondo della caverna fuori dal percorso: pietrisco, stalagmiti, qualche grappolo di cristalli per terra
                for (float z = z0 + 0.5f; z < z1 - 0.3f; z += 0.9f + 1.3f * r.nextFloat()) {
                    float d = 0.35f + (CAVE_FLOOR - 0.3f) * r.nextFloat(), x = ex + s * d, gy = groundAt(x, z);
                    float u = r.nextFloat();
                    if (u < 0.45f) rockf(mb(K_ROCK, z), r, x, gy + 0.05f, z, 0.2f + 0.25f * r.nextFloat(), 0.12f + 0.15f * r.nextFloat(), 0.2f + 0.2f * r.nextFloat(), 0.9f, 6, 4);
                    else if (u < 0.8f && d > 0.6f) {
                        float hgt = 0.6f + 1.6f * r.nextFloat();
                        rockf(mb(K_ROCK, z), r, x, gy + hgt * 0.4f, z, 0.22f + 0.1f * hgt, hgt * 0.55f, 0.22f + 0.1f * hgt, 0.9f, 7, 5);
                    } else if (d > 0.5f) {
                        float[] col = r.nextFloat() < 0.25f ? crystB : crystA;
                        MeshBuilder gl = mb(K_GLOW, z);
                        for (int k = 0; k < 5; k++) {
                            float a = r.nextFloat() * 6.28f, rr = 0.15f * r.nextFloat();
                            gl.colorf(col[0] * (0.85f + 0.3f * r.nextFloat()), col[1] * (0.85f + 0.3f * r.nextFloat()), col[2]);
                            gl.quartz(x + rr * (float) Math.cos(a), gy + 0.1f, z + rr * (float) Math.sin(a), 0.05f + 0.04f * r.nextFloat(), 0.2f + 0.3f * r.nextFloat(), r.nextInt(99));
                        }
                        caveLights.add(new float[] {x, gy + 0.5f, z, col[0], col[1], col[2]});
                    }
                }
                // stalattiti sopra il fondo largo
                for (float z = z0 + 1.5f; z < z1 - 1f; z += 2.0f + 2.0f * r.nextFloat()) {
                    float x = ex + s * (0.4f + CAVE_FLOOR * r.nextFloat()), ry = vaultY(c, s, tunnel ? 0f : wx, tunnel ? (left + right) * 0.5f : wx, x, z), len = 0.7f + 1.6f * r.nextFloat();
                    rockf(mb(K_ROCK, z), r, x, ry - len * 0.4f, z, 0.18f, len * 0.6f, 0.18f, 0.9f, 6, 4);
                }
                // cristalli sulla parete esterna, ognuno con la sua luce
                for (float z = z0 + 2.5f; z < z1 - 1f; z += 3.0f + 1.2f * r.nextFloat()) {
                    float x = ex + s * (CAVE_FLOOR + 0.05f), nx = -s;
                    float y = groundAt(x, z) + 1.0f + 1.4f * r.nextFloat();
                    float[] col = r.nextFloat() < 0.25f ? crystB : crystA;
                    MeshBuilder gl = mb(K_GLOW, z);
                    int nc = 5 + r.nextInt(3);
                    for (int k = 0; k < nc; k++) {
                        gl.colorf(col[0] * (0.85f + 0.3f * r.nextFloat()), col[1] * (0.85f + 0.3f * r.nextFloat()), col[2]);
                        gl.quartz(x + nx * 0.08f * r.nextFloat(), y + (r.nextFloat() - 0.5f) * 0.5f, z + (r.nextFloat() - 0.5f) * 0.6f, 0.04f + 0.05f * r.nextFloat(), 0.18f + 0.25f * r.nextFloat(), r.nextInt(99));
                    }
                    caveLights.add(new float[] {x + nx * 0.6f, y, z, col[0], col[1], col[2]});
                }
            }
            // stalattiti lungo il costone, alte (sopra lo spazio dei salti)
            if (!tunnel) for (float z = z0 + 1.5f; z < z1 - 1f; z += 2.4f + 2.4f * r.nextFloat()) {
                float x = cs < 0 ? x1 - 0.2f : x0 + 0.2f, ry = roofY(c, z), len = 0.7f + 0.9f * r.nextFloat();
                rockf(mb(K_ROCK, z), r, x, ry - len * 0.4f, z, 0.18f, len * 0.6f, 0.18f, 0.9f, 6, 4);
            }
            // ai bordi di ogni vuoto del percorso un grappolo di cristalli sul fondo accanto: segna e illumina il bordo
            int l0 = (int) Math.floor(x0 + HALF + 0.01f), l1 = (int) Math.floor(x1 + HALF - 0.01f);
            int es = outerSides(c)[0];
            for (int z = (int) z0; z <= (int) z1; z++) {
                boolean edge = false;
                int etop = 0;
                for (int l = l0; l <= l1; l++) {
                    int hc = vis(w, l, z), hp = vis(w, l, z - 1);
                    boolean pit = hc == World3D.PIT, prev = hp == World3D.PIT;
                    if (pit != prev) { edge = true; etop = Math.max(etop, pit ? hp : hc); }
                }
                if (!edge) continue;
                float x = edgeX(c, es) + es * 0.4f, gy = groundAt(x, z);
                MeshBuilder gl = mb(K_GLOW, z);
                for (int k = 0; k < 6; k++) {
                    float a = r.nextFloat() * 6.28f, rr = 0.16f * r.nextFloat();
                    gl.colorf(crystA[0] * (0.85f + 0.3f * r.nextFloat()), crystA[1], crystA[2]);
                    gl.quartz(x + rr * (float) Math.cos(a), gy + 0.12f, z + rr * (float) Math.sin(a), 0.05f + 0.04f * r.nextFloat(), 0.22f + 0.3f * r.nextFloat(), r.nextInt(99));
                }
                caveLights.add(new float[] {x - es * 0.9f, Math.max(gy + 0.6f, etop + 0.9f), z, crystA[0], crystA[1], crystA[2]});   // la luce sta all'altezza del bordo
            }
            if (w.coin != null && w.inCave(w.coin[0], w.coin[2]))      // il gettone d'oro brilla in fondo: luce calda
                caveLights.add(new float[] {w.coin[0], w.coin[1], w.coin[2], 1f, 0.78f, 0.4f});
        }
    }

    /**
     * Scurisce tutto ciò che sta dentro una grotta: per ogni vertice si guarda lo spazio verso cui è rivolto (un passo lungo la
     * normale) e, se è sotto la volta, lo si porta in penombra; la luce entra dalle due bocche e sfuma in tre metri, i cristalli
     * fanno pozze di luce colorata. Così il muro ha un lato in ombra e uno al sole e la volta è buia sotto e illuminata sopra.
     */
    private void shadeCaves() {
        if (lvl.caves.isEmpty()) return;
        for (float[] c : lvl.caves) {
            // sotto la volta: via erba, fiori, felci e cespugli; il prato e il sottobosco diventano terra
            float fx0 = c[0] - (outerAt(c, -1) ? CAVE_FLOOR + 1.6f : 0f), fx1 = c[1] + (outerAt(c, 1) ? CAVE_FLOOR + 1.6f : 0f), fz0 = c[2], fz1 = c[3];
            int q0 = Math.max(0, (int) Math.floor((fz0 - 1 - zBase) / CH)), q1 = Math.min(nChunks - 1, (int) Math.floor((fz1 + 1 - zBase) / CH));
            int[] gone = {K_TUFT, K_FERN, K_FLOWER, K_BLOB, K_FROND, K_CROWN, K_TRUNK, K_FIR, K_TRAIL, K_RAY};
            int[] earth = {K_GRASS, K_BANK, K_FOREST};
            for (int ch = q0; ch <= q1; ch++) {
                for (int k : gone) if (mbs[k][ch] != null) moveTris(mbs[k][ch], null, fx0, fx1, fz0, fz1, roofY(c, fz0) + 9f);
                for (int k : earth) if (mbs[k][ch] != null) {
                    if (mbs[K_DIRT][ch] == null) mbs[K_DIRT][ch] = new MeshBuilder();
                    moveTris(mbs[k][ch], mbs[K_DIRT][ch], fx0, fx1, fz0, fz1, 3f);
                }
            }
            int c0 = Math.max(0, (int) Math.floor((c[2] - 3 - zBase) / CH)), c1 = Math.min(nChunks - 1, (int) Math.floor((c[3] + 3 - zBase) / CH));
            for (int k = 0; k < K_N; k++) {
                if (k == K_GLOW || k == K_RAY) continue;
                for (int ch = c0; ch <= c1; ch++) {
                    MeshBuilder b = mbs[k][ch];
                    if (b == null) continue;
                    for (int i = 0; i < b.n; i += Mesh.STRIDE) {
                        float px = b.d[i] + b.d[i + 3] * 0.4f, py = b.d[i + 1] + b.d[i + 4] * 0.4f, pz = b.d[i + 2] + b.d[i + 5] * 0.4f;
                        if (px < c[0] - (outerAt(c, -1) ? CAVE_FLOOR + 1.0f : -0.05f) || px > c[1] + (outerAt(c, 1) ? CAVE_FLOOR + 1.0f : 0.05f) || pz < c[2] || pz > c[3]) continue;
                        if (py > roofY(c, pz) + 0.75f) continue;
                        float dz = Math.min(pz - c[2], c[3] - pz) / 3f;
                        float in = dz >= 1 ? 1 : dz * dz * (3 - 2 * dz);
                        float lr = 0, lg = 0, lb = 0;
                        for (float[] L : caveLights) {
                            float ex = px - L[0], ey = py - L[1], ez = pz - L[2], d2 = ex * ex + ey * ey + ez * ez;
                            if (d2 > 30f) continue;
                            float wgt = (float) Math.exp(-d2 / 4f) * 0.65f;
                            lr += L[3] * wgt; lg += L[4] * wgt; lb += L[5] * wgt;
                        }
                        // il percorso resta ben illuminato (i vuoti si vedono), il resto della caverna in penombra; nei vuoti la luce
                        // cala con la profondità, così il bordo si stacca netto
                        float out = Math.max(0f, Math.max(c[0] - px, px - c[1]));
                        float dark = (0.2f + 0.25f * Math.min(1f, out)) * caveDark;
                        float base = 1f - dark * in;
                        if (out <= 0f && py < -0.05f) base *= Math.max(0.12f, 1f + py * 0.55f);
                        b.d[i + 8] *= base + lr * in;
                        b.d[i + 9] *= base + lg * in;
                        b.d[i + 10] *= base * 1.04f + lb * in;
                    }
                }
            }
        }
    }

    /**
     * Nei bivi: la faccia di un blocco che dà su un vuoto si scurisce scendendo dal bordo, così il vuoto si legge come un salto nel
     * buio e non come l'alzata di uno scalino (le alzate vere, senza vuoto davanti, restano chiare).
     */
    private void shadePitFaces(World3D w) {
        for (float[] c : w.caves) {
            int c0 = Math.max(0, (int) Math.floor((c[6] - 2 - zBase) / CH)), c1 = Math.min(nChunks - 1, (int) Math.floor((c[7] + 2 - zBase) / CH));
            for (int ch = c0; ch <= c1; ch++) {
                MeshBuilder b = mbs[K_STONE][ch];
                if (b == null) continue;
                for (int i = 0; i < b.n; i += Mesh.STRIDE) {
                    float nx = b.d[i + 3], ny = b.d[i + 4], nz = b.d[i + 5];
                    if (Math.abs(ny) > 0.6f) continue;
                    float vx = b.d[i], vy = b.d[i + 1], vz = b.d[i + 2];
                    int xi = (int) Math.floor(vx - nx * 0.25f + HALF), zi = (int) Math.floor(vz - nz * 0.25f);
                    int xq = (int) Math.floor(vx + nx * 0.4f + HALF), zq = (int) Math.floor(vz + nz * 0.4f);
                    if (xi < 0 || xi >= W || xq < 0 || xq >= W || zi < c[6] - 1 || zi > c[7] || zq < 0 || zq >= w.length) continue;
                    int h = vis(w, xi, zi);
                    if (h <= 0 || vis(w, xq, zq) != World3D.PIT) continue;
                    float k = Math.max(0.05f, 0.36f - (h - vy) * 0.3f);       // scuro fin dal bordo: al sole sembrerebbe un gradino
                    b.d[i + 8] *= k; b.d[i + 9] *= k; b.d[i + 10] *= k;
                }
            }
        }
    }

    /** Sposta in dst (o butta, se dst è null) i triangoli di b col baricentro nel riquadro e sotto la quota yMax. */
    private static void moveTris(MeshBuilder b, MeshBuilder dst, float x0, float x1, float z0, float z1, float yMax) {
        int T = 3 * Mesh.STRIDE, w = 0;
        float[] d = b.d;
        for (int i = 0; i + T <= b.n; i += T) {
            float cx = (d[i] + d[i + Mesh.STRIDE] + d[i + 2 * Mesh.STRIDE]) / 3f;
            float cy = (d[i + 1] + d[i + Mesh.STRIDE + 1] + d[i + 2 * Mesh.STRIDE + 1]) / 3f;
            float cz = (d[i + 2] + d[i + Mesh.STRIDE + 2] + d[i + 2 * Mesh.STRIDE + 2]) / 3f;
            boolean in = cx >= x0 && cx <= x1 && cz >= z0 && cz <= z1 && cy < yMax;
            if (in) {
                if (dst != null) for (int v = 0; v < 3; v++) {
                    int o = i + v * Mesh.STRIDE;
                    dst.colorf(d[o + 8], d[o + 9], d[o + 10]);
                    dst.vert(d[o], d[o + 1], d[o + 2], d[o + 3], d[o + 4], d[o + 5], d[o + 6], d[o + 7]);
                }
                continue;
            }
            if (w != i) System.arraycopy(d, i, d, w, T);
            w += T;
        }
        b.n = w;
    }

    private int firstTree(float z) {
        int lo = 0, hi = trees.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (trees[mid].z < z) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    /** Occlusione ambientale ai vertici del prato: più scuro accanto ai blocchi e ai burroni. */
    private static float aoAt(World3D w, float x, float z) {
        int cx = (int) Math.floor(x + w.HALF + 1e-3f), cz = (int) Math.floor(z + 1e-3f);
        float ao = 1f;
        for (int dx = -1; dx <= 0; dx++) {
            for (int dz = -1; dz <= 0; dz++) {
                int xi = cx + dx, zi = cz + dz;
                if (xi < 0 || xi >= w.W) continue;
                int h = vis(w, xi, zi);
                if (h == World3D.PIT) ao -= 0.10f;
                else if (h > 0) ao -= 0.13f * Math.min(h, 2);
            }
        }
        return Math.max(0.4f, ao);
    }

    MeshBuilder mb(int kind, float z) {
        int c = Math.max(0, Math.min(nChunks - 1, (int) Math.floor((z - zBase) / CH)));
        if (only != null && !only[c]) return sink;                       // si ricostruiscono solo alcuni pezzi (restoreFreed)
        if (mbs[kind][c] == null) mbs[kind][c] = new MeshBuilder();
        return mbs[kind][c];
    }

    /** Vertice con colore dell'ombra/luce calcolata. */
    private void gv(MeshBuilder b, float x, float y, float z, float nx, float ny, float nz, float u, float v, float base, float ao) {
        lightAt(x, z, base);
        b.colorf(lt[0] * ao, lt[1] * ao, lt[2] * ao);
        b.vert(x, y, z, nx, ny, nz, u, v);
    }

    // ---- forma del terreno

    /** Quanto il prato del sentiero può ondulare in ogni punto: 0 accanto a burroni e blocchi, 1 in campo aperto. */
    private void buildFade(World3D w, int z0, int z1) {
        int nx = W * 2 + 1;
        fadeZ0 = z0;
        fadeNz = (z1 - z0) * 2 + 1;
        fadeG = new float[nx * fadeNz];
        for (int iz = 0; iz < fadeNz; iz++) {
            for (int ix = 0; ix < nx; ix++) {
                float x = -HALF + ix * 0.5f, z = z0 + iz * 0.5f, best = 9f;
                int cx = (int) Math.floor(x + HALF), cz = (int) Math.floor(z);
                for (int xi = cx - 2; xi <= cx + 2; xi++) {
                    if (xi < 0 || xi >= W) continue;
                    for (int zi = cz - 2; zi <= cz + 2; zi++) {
                        if (vis(w, xi, zi) == 0) continue;
                        float x0 = xi - HALF;
                        float dx = Math.max(0, Math.max(x0 - x, x - (x0 + 1))), dz = Math.max(0, Math.max(zi - z, z - (zi + 1)));
                        best = Math.min(best, (float) Math.sqrt(dx * dx + dz * dz));
                    }
                }
                float t = Math.min(1f, best / 1.5f);
                fadeG[iz * nx + ix] = t * t * (3 - 2 * t);
            }
        }
    }

    float fadeAt(float x, float z) {
        int nx = W * 2 + 1;
        float gx = (Math.max(-HALF, Math.min(HALF, x)) + HALF) * 2f;
        float gz = Math.max(0, Math.min(fadeNz - 1.001f, (z - fadeZ0) * 2f));
        int ix = Math.min(nx - 2, (int) gx), iz = (int) gz;
        float fx = gx - ix, fz = gz - iz;
        float a = fadeG[iz * nx + ix], b = fadeG[iz * nx + ix + 1], c = fadeG[(iz + 1) * nx + ix], d = fadeG[(iz + 1) * nx + ix + 1];
        return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
    }

    /** Ondulazione del prato (solo estetica: le regole del gioco restano su terreno piano). */
    float bumpAt(float x, float z) {
        if (fadeG == null) return 0;
        return fadeAt(x, z) * 0.13f * ((vnoise(x * 0.35f, z * 0.35f, 31) - 0.5f) * 1.2f + (vnoise(x * 0.9f, z * 0.9f, 32) - 0.5f) * 0.8f);
    }

    private static float sm(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /** Altezza del terreno: sentiero ondulato, sponde che salgono con una curva dolce, bosco a dossi. */
    /**
     * Quota su cui poggia un oggetto della pista (rovo, getto, tronco, molla, cactus): il piano della sua casella. groundAt da solo dà
     * il prato e non i blocchi rialzati: sui rialzi i pericoli finivano disegnati dentro la pietra, invisibili, ma ferivano lo stesso.
     */
    private float propY(World3D w, float x, float z) {
        int h = w.cell((int) Math.floor(x + World3D.HALF5), (int) Math.floor(z));
        float g = groundAt(x, z);
        return h == World3D.PIT || h >= 90 ? g : Math.max(g, h);
    }

    float groundAt(float x, float z) {
        float y = groundBase(x, z);
        if (lip <= 0) return y;
        return y - lipDrop(x, z);
    }

    /** Il bordo dei burroni si piega verso il basso con un quarto di cerchio (solo estetica), seguendo il contorno frastagliato. */
    private float lipDrop(float x, float z) {
        float f = edgeField(x, z);
        if (f >= lip) return 0f;
        if (f <= 0f) return lip;
        float k = lip - f;
        return lip - (float) Math.sqrt(Math.max(0f, lip * lip - k * k));
    }

    /**
     * Distanza dal bordo frastagliato dei burroni: negativa dentro il vuoto. Il contorno vero (quello del gioco) è il quadrato
     * della casella; quello disegnato si mangia da 0 a ~0,4 m di terreno con un rumore, così le voragini non sono rettangoli.
     * Solo grafica: chi gioca non cade prima, al massimo vede il vuoto un po' più largo.
     */
    float edgeField(float x, float z) {
        int cx = (int) Math.floor(x + HALF), cz = (int) Math.floor(z);
        cx = Math.max(-1, Math.min(W, cx));
        float best = 2f;
        for (int xi = cx - 2; xi <= cx + 2; xi++) {
            if (xi < 0 || xi >= W) continue;
            for (int zi = cz - 2; zi <= cz + 2; zi++) {
                if (vis(lvl, xi, zi) != World3D.PIT) continue;
                float x0 = xi - HALF;
                float dx = Math.max(0, Math.max(x0 - x, x - (x0 + 1))), dz = Math.max(0, Math.max(zi - z, z - (zi + 1)));
                best = Math.min(best, (float) Math.sqrt(dx * dx + dz * dz));
            }
        }
        if (best >= 2f) return best;
        float j = jag(x, z);
        // passerelle strette (vuoto da due lati opposti): il bordo resta quasi quello vero, se no la passerella sparirebbe
        int gx = (int) Math.floor(x + HALF);
        if (gx >= 0 && gx < W && vis(lvl, gx, cz) != World3D.PIT) {
            boolean narrow = (gx > 0 && gx < W - 1 && vis(lvl, gx - 1, cz) == World3D.PIT && vis(lvl, gx + 1, cz) == World3D.PIT)
                    || (vis(lvl, gx, cz - 1) == World3D.PIT && vis(lvl, gx, cz + 1) == World3D.PIT)
                    || ((gx == 0 || gx == W - 1) && vis(lvl, gx == 0 ? 1 : gx - 1, cz) == World3D.PIT);
            if (narrow) j = Math.min(j, 0.1f);
        }
        return best - j;
    }

    /** Quanto terreno si mangia il burrone in quel punto (0..~0,8): dentro il corridoio e anche nei prati ai lati. */
    private float jag(float x, float z) {
        if (heaven && Math.abs(x) > HALF) return 0f;                          // in cielo il fianco accanto ai vuoti sprofonda da sé (Ridge.height): ritagliarlo aprirebbe buchi nella montagna
        float n = 0.5f * vnoise(x * 0.9f, z * 0.9f, 60) + 0.32f * vnoise(x * 2.1f, z * 2.1f, 61) + 0.18f * vnoise(x * 5f + 7, z * 5f, 62);
        float k = Math.max(0f, Math.min(1f, (n - 0.22f) / 0.56f));
        k = k * k * (3 - 2 * k);
        // dove si salta (in mezzo al corridoio) il bordo resta vicino a quello vero; verso i lati il burrone si allarga e si
        // sfrangia molto, fuori dal corridoio diventa una spaccatura irregolare che entra nel prato
        float e = Math.max(0f, Math.min(1f, (Math.abs(x) - (HALF - 1.3f)) / 1.3f));
        float amp = 0.45f + 0.75f * e + (Math.abs(x) > HALF ? 0.35f : 0f);
        if (heaven) return (0.03f + amp * k + 0.25f * e) * sm((HALF - Math.abs(x)) / 0.45f);      // verso il bordo il ciglio torna dritto e si salda al fianco
        return 0.03f + amp * k + 0.25f * e;
    }

    private float groundBase(float x, float z) {
        float d = Math.abs(x) - HALF, y = bumpAt(x, z);
        if (d <= 0) return d > -1e-4f ? y + earth.rise(z, 0f) : y;                  // sul filo del sentiero già la quota del pendio, se no il primo palmo di prato è una parete
        if (heaven) return y + Ridge.height(lvl, x, z, d);
        if (dry == 24) {                                                                     // la gola della miniera: pareti a picco
            float rock = 1.0f * ridge(x * 0.85f, z * 0.6f, 51) + 0.45f * ridge(x * 2.1f, z * 1.7f, 53) + 0.18f * ridge(x * 5f, z * 4.3f, 55);   // spuntoni e scaglie di roccia
            return y + 7.5f * sm((d - 1.6f) / 2.6f) + (1.2f * (vnoise(x * 0.4f, z * 0.3f, 41) - 0.5f) + 0.7f * (vnoise(x * 1.4f, z * 1.1f, 43) - 0.5f) + 0.25f * (vnoise(x * 3.7f, z * 3.1f, 47) - 0.5f)) * sm(d / 2f)
                    + (rock - 0.8f) * sm((d - 1.3f) / 1.2f);
        }
        if (dry == 22) return y + 0.5f * sm((d - 1.1f) / 0.25f);                                                                   // fabbrica: pavimento piano e marciapiede rialzato
        if (dry == 20) {                                                                                                             // dune: dorsali oblique, sopravento dolce e sottovento ripido
            float u = (x * 0.55f + z * 0.83f) * 0.085f + 1.2f * vnoise(x * 0.04f + 7, z * 0.04f, 44);
            float pp = u - (float) Math.floor(u), prof = pp < 0.72f ? (float) Math.pow(pp / 0.72f, 1.6) : (1f - pp) / 0.28f;
            return y + 0.45f * sm(d / 2f) + sm((d - 1f) / 6f) * (1.2f + 3.6f * vnoise(x * 0.05f + 2, z * 0.05f, 42)) * prof
                    + 0.25f * sm(d / 3f) * (vnoise(x * 0.5f, z * 0.5f, 45) - 0.5f);
        }
        return y + earth.rise(z, d) + lumps(x, z, d);
    }

    /** Le gobbe del prato fuori dal sentiero. */
    float lumps(float x, float z, float d) {
        if (d <= 0f) return 0f;
        float y = sm(d / SEAM) * (1.2f + 0.7f * vnoise(x * 0.07f + 5, z * 0.07f, 21));
        y += sm(d / 7f) * 1.8f * (vnoise(x * 0.11f, z * 0.11f, 22) - 0.45f);
        y += Math.min(1f, d / 1.5f) * 0.16f * (vnoise(x * 0.7f, z * 0.7f, 23) - 0.5f);
        return y;
    }

    /** Vertice di terreno: altezza e normale dalla forma del terreno, colore = luce calcolata per tinta. */
    /** Rumore a creste (1 - |2n-1|): spigoli vivi come la roccia spaccata. */
    private static float ridge(float x, float z, int seed) {
        return 1f - Math.abs(2f * vnoise(x, z, seed) - 1f);
    }

    private Mesh fxRing, fxStar, fxTwinkle, fxClink, fxStreak, fxImpact;

    /** Anello d'urto e stellina a cinque punte (gli stessi dell'effetto sulla tartaruga), scintilla a quattro raggi per la giravolta. */
    private void buildFx() {
        MeshBuilder b = new MeshBuilder().color(255, 255, 255);
        b.ring(0, 0, 0, 0.8f, 1f, 32);
        fxRing = b.build(-1, true, true);
        b = new MeshBuilder();
        b.colorf(1f, 0.86f, 0.25f);
        for (int k = 0; k < 5; k++) {
            double a0 = k * 2 * Math.PI / 5, a1 = a0 + Math.PI / 5, am = a0 - Math.PI / 5;
            float ox = (float) Math.sin(a0) * 0.12f, oy = (float) Math.cos(a0) * 0.12f;
            float ix = (float) Math.sin(a1) * 0.05f, iy = (float) Math.cos(a1) * 0.05f, jx = (float) Math.sin(am) * 0.05f, jy = (float) Math.cos(am) * 0.05f;
            for (int sd = -1; sd <= 1; sd += 2) {
                b.vert(0, 0, sd * 0.025f, 0, 0, sd, 0, 0); b.vert(jx, jy, 0, 0, 0, sd, 0, 0); b.vert(ox, oy, 0, 0, 0, sd, 0, 0);
                b.vert(0, 0, sd * 0.025f, 0, 0, sd, 0, 0); b.vert(ox, oy, 0, 0, 0, sd, 0, 0); b.vert(ix, iy, 0, 0, 0, sd, 0, 0);
            }
        }
        fxStar = b.build(-1, false, false);
        b = new MeshBuilder().color(255, 255, 255);                          // scintilla: quadrato con la trama hit_twinkle, rivolto alla camera
        b.quad(-0.5f, -0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0, 0, -1, 0, 1, 1, 0);
        fxTwinkle = b.build(Img.HIT_TWINKLE, true, false);
        fxTwinkle.castShadow = false;
        fxTwinkle.overlay = true;                                            // la giravolta: il robot che gira davanti non la deve coprire
        b = new MeshBuilder().color(255, 255, 255);
        b.quad(-0.5f, -0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0, 0, -1, 0, 1, 1, 0);
        fxClink = b.build(Img.HIT_CLINK, true, false);
        fxClink.castShadow = false; fxClink.overlay = true;
        b = new MeshBuilder().color(255, 255, 255);
        b.quad(-0.5f, -0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0, 0, -1, 0, 1, 1, 0);
        b.quad(-0.5f, -0.09f, 0, 0.5f, -0.09f, 0, 0.5f, 0.09f, 0, -0.5f, 0.09f, 0, 0, 0, -1, 0, 1, 1, 0);   // scintilla in volo: la testa rovente a +x
        fxStreak = b.build(Img.HIT_STREAK, true, false);
        fxStreak.castShadow = false; fxStreak.overlay = true;
        b = new MeshBuilder().color(255, 255, 255);
        b.quad(-0.5f, -0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0, 0, -1, 0, 1, 1, 0);
        fxImpact = b.build(Img.HIT_IMPACT, true, false);
        fxImpact.castShadow = false; fxImpact.overlay = true;
    }

    /**
     * Effetto di ogni colpo a segno. Dall'alto (nemico, cassa, fiore-molla): lampo a stella nel punto dell'urto, anello che si allarga
     * sul suolo e raggiera di stelline che schizzano in su. Giravolta: niente anello, un effetto più fine: una scintilla bianca e netta
     * nel punto del colpo che si accende e si spegne in un lampo, e qualche scintilla piccola che schizza via nella direzione del colpo.
     */
    /** Numero pseudo-casuale in [0,1) da due interi: le scintille cambiano da un colpo all'altro ma non tremolano da un fotogramma all'altro. */
    private static float hr(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xffff) / 65536f;
    }

    private void drawHits(World3D w, Gfx3D g) {
        if (w.hits.isEmpty()) return;
        if (fxRing == null) buildFx();
        for (float[] h : w.hits) {
            float t = h[3], k = 1f - t / World3D.FX_LIFE;
            if (h[4] == World3D.FX_HURT) {                                    // colpo subito: la botta nel punto dell'urto (ferma durante il fermo-immagine)
                int lv = com.valeriodipaolo.platformgame.core.Fx.hurt;
                float q = com.valeriodipaolo.platformgame.core.Fx.k(lv), life = 0.24f;
                if (t > life) continue;
                int seed = (int) (h[0] * 131f + h[2] * 71f);
                float pop = t < 0.035f ? 0.55f + 0.6f * t / 0.035f : t < 0.13f ? 1.15f - 0.15f * (t - 0.035f) / 0.095f : 1f - (t - 0.13f) / (life - 0.13f);
                float sc = 1.15f * (0.65f + 0.35f * q) * pop;
                Mat4.setIdentity(m);
                Mat4.translate(m, h[0], h[1], h[2]);
                Mat4.rotateZ(m, hr(seed, 1) * 6.28f);
                Mat4.scale(m, sc, sc, sc);
                g.draw(fxImpact, m, 1, 1, 1, t < 0.13f ? 1f : Math.max(0f, pop), 1f);
                continue;
            }
            if (h[4] == World3D.FX_DUD) {                                     // colpo a vuoto: l'acciaio (o il guscio) respinge il colpo e sprizza scintille
                int lv = com.valeriodipaolo.platformgame.core.Fx.dud;
                float q = com.valeriodipaolo.platformgame.core.Fx.k(lv);
                if (t > 0.6f) continue;
                if (t < 0.07f) {                                               // lampo secco nel punto dell'urto
                    float f = t / 0.07f, sc = 0.6f * q * (1f - f * f);
                    Mat4.setIdentity(m);
                    Mat4.translate(m, h[0], h[1], h[2]);
                    Mat4.scale(m, sc, sc, sc);
                    g.draw(fxTwinkle, m, 1.6f, 1.45f, 1.1f, 1, 1f);
                }
                boolean onTop = h[1] - h[5] < 0.2f;                            // sopra la cassa: a raggiera sotto i piedi; sul guscio: verso il robot
                int n = com.valeriodipaolo.platformgame.core.Fx.count(11, lv), seed = (int) (h[0] * 131f + h[2] * 71f);
                for (int i = 0; i < n; i++) {
                    float r1 = hr(seed, i), r2 = hr(seed + 17, i), r3 = hr(seed + 31, i), life = 0.28f + 0.3f * r3;
                    if (t > life) continue;
                    float an, sp = (3.2f + 3.6f * r2) * (0.75f + 0.25f * q), up;
                    float vx, vz;
                    if (onTop) { an = (i + 0.6f * r1) * 6.2832f / n; vx = (float) Math.cos(an) * sp; vz = (float) Math.sin(an) * sp * 0.6f; up = 1.2f + 2.6f * r1; }
                    else {                                                     // ventaglio che torna indietro, verso chi ha colpito
                        an = (float) Math.atan2(-h[7], -h[6]) + (r1 - 0.5f) * 2.4f;
                        vx = (float) Math.cos(an) * sp; vz = (float) Math.sin(an) * sp; up = 0.8f + 3.2f * r2;
                    }
                    float vyNow = up - 9.8f * t, x = h[0] + vx * t, y = h[1] + up * t - 4.9f * t * t, z = h[2] + vz * t;
                    float sv = (float) Math.sqrt(vx * vx + vyNow * vyNow), len = Math.max(0.08f, Math.min(0.36f, sv * 0.05f)) * (0.7f + 0.3f * q), u = t / life;
                    Mat4.setIdentity(m);
                    Mat4.translate(m, x, y, z);
                    Mat4.rotateZ(m, (float) Math.atan2(vyNow, vx));
                    Mat4.scale(m, len, 0.42f + 0.18f * q, 1f);
                    g.draw(fxStreak, m, 1.7f, 1.5f - 0.45f * u, 1.2f - 0.7f * u, (float) Math.pow(1f - u, 0.6f), 1f);
                }
                continue;
            }
            if (h[4] == World3D.FX_GEM || h[4] == World3D.FX_COIN) {         // raccolta: corona di scintille che si apre e sale, lampo al centro
                int lv = com.valeriodipaolo.platformgame.core.Fx.pick;
                float q = com.valeriodipaolo.platformgame.core.Fx.k(lv), life = 0.55f;
                if (t > life) continue;
                boolean gold = h[4] == World3D.FX_COIN;
                float cr = gold ? 1.5f : 0.75f, cg = gold ? 1.2f : 1.35f, cb = gold ? 0.45f : 1.55f, u = t / life;
                if (t < 0.18f) {
                    float f = t / 0.18f, sc = 1.9f * q * (float) Math.sin(f * Math.PI) * (gold ? 1.3f : 1f);
                    Mat4.setIdentity(m);
                    Mat4.translate(m, h[0], h[1], h[2]);
                    Mat4.rotateZ(m, f * 0.6f);
                    Mat4.scale(m, sc, sc, sc);
                    g.draw(fxTwinkle, m, 1.6f, 1.6f, 1.6f, 1, 1f);
                }
                int n = com.valeriodipaolo.platformgame.core.Fx.count(gold ? 10 : 7, lv);
                for (int i = 0; i < n; i++) {
                    float an = i * 6.2832f / n + t * 2f, rr = (0.15f + 0.75f * (1f - (1f - u) * (1f - u))) * (0.6f + 0.4f * q);
                    Mat4.setIdentity(m);
                    Mat4.translate(m, h[0] + (float) Math.cos(an) * rr, h[1] + 0.9f * u * (0.6f + 0.4f * q) + 0.12f * (float) Math.sin(an * 2f), h[2] + (float) Math.sin(an) * rr);
                    Mat4.rotateZ(m, i + t * 8f);
                    float sc = 0.6f * (0.6f + 0.4f * q) * (1f - u) * (0.75f + 0.25f * (float) Math.sin(t * 45f + i * 1.7f));
                    Mat4.scale(m, sc, sc, sc);
                    g.draw(fxTwinkle, m, cr, cg, cb, 1, 1f);
                }
                continue;
            }
            if (h[4] == World3D.FX_SPIN) {
                int lv = com.valeriodipaolo.platformgame.core.Fx.spin;
                float q = com.valeriodipaolo.platformgame.core.Fx.kSpin(lv), life = 0.5f;
                if (t > life) continue;
                if (t < 0.3f) {                                                // il colpo: pieno subito (si vede anche nel fermo-immagine), poi si spegne
                    float f = t / 0.3f, sc = 2.6f * q * (float) Math.pow(1f - f, 0.6f) * (1f + 0.12f * (float) Math.sin(t * 60f));
                    Mat4.setIdentity(m);
                    Mat4.translate(m, h[0], h[1], h[2] - 0.1f);
                    Mat4.rotateZ(m, 0.4f + f * 0.7f);
                    Mat4.scale(m, sc, sc, sc);
                    g.draw(fxTwinkle, m, 1.5f, 1.2f, 0.55f, 1, 1f);         // alone dorato
                    Mat4.scale(m, 0.5f, 0.5f, 0.5f);
                    Mat4.rotateZ(m, 0.785f);
                    g.draw(fxTwinkle, m, 1.7f, 1.7f, 1.7f, 1, 1f);          // cuore bianco
                }
                float dx = h[6], dz = h[7];
                int n = com.valeriodipaolo.platformgame.core.Fx.count(8, lv);
                for (int i = 0; i < n; i++) {                                  // scintille a ventaglio nella direzione del colpo, veloci e lunghe
                    float off = (i - (n - 1) / 2f) * (2.2f / n), ca = (float) Math.cos(off), sa = (float) Math.sin(off);
                    float ddx = dx * ca - dz * sa, ddz = dx * sa + dz * ca;
                    float sp = 2.2f + 0.6f * ((i * 7) % 3), u = t / life, d = sp * (1f - (1f - u) * (1f - u)) * 0.5f * (0.6f + 0.4f * q);
                    Mat4.setIdentity(m);
                    Mat4.translate(m, h[0] + ddx * d, h[1] + 0.3f * (float) Math.sin(i * 2.3f) * u + 0.2f * u, h[2] + ddz * d - 0.1f);
                    Mat4.rotateZ(m, i + t * 6f);
                    float sc = 0.75f * (0.6f + 0.4f * q) * (1f - u * u) * (0.7f + 0.3f * (float) Math.sin(t * 40f + i));
                    Mat4.scale(m, sc, sc, sc);
                    g.draw(fxTwinkle, m, 1.5f, 1.3f, 0.8f, 1, 1f);
                }
                continue;
            }
            int lv = com.valeriodipaolo.platformgame.core.Fx.jump;
            float q = com.valeriodipaolo.platformgame.core.Fx.k(lv);
            if (t < 0.16f) {                                                   // lampo: una stella grande che esplode e si spegne in un attimo
                float f = t / 0.16f, sc = 4f * q * (float) Math.sin(f * Math.PI);
                Mat4.setIdentity(m);
                Mat4.translate(m, h[0], h[1], h[2]);
                Mat4.rotateZ(m, f * 0.8f);
                Mat4.scale(m, sc, sc, sc);
                g.draw(fxStar, m, 1.6f, 1.6f, 1.6f, 1, 1f);
            }
            if (lv >= 1) {                                                     // anello d'urto sul suolo (dal livello 2; al 5 sono due)
                for (int r = 0; r < (lv >= 4 ? 2 : 1); r++) {
                    float tr = t - r * 0.1f;
                    if (tr < 0) continue;
                    Mat4.setIdentity(m);
                    Mat4.translate(m, h[0], h[5] + 0.05f, h[2]);
                    float rr = 0.5f + tr * 3.4f * q;
                    Mat4.scale(m, rr, 1, rr);
                    g.draw(fxRing, m, 1, 1, 1, 0.8f * (1f - tr / World3D.FX_LIFE) * Math.min(1f, 0.6f + 0.3f * q), 1f);
                }
            }
            int n = com.valeriodipaolo.platformgame.core.Fx.count(7, lv);
            for (int i = 0; i < n; i++) {                                      // raggiera di stelline che schizzano in su e ricadono
                float an = i * 6.2832f / n + 0.3f, d = 0.3f + t * 2.4f * (0.6f + 0.4f * q), up = 0.25f + (t * 2.6f - t * t * 5f) * (0.6f + 0.4f * q);
                Mat4.setIdentity(m);
                Mat4.translate(m, h[0] + (float) Math.cos(an) * d, h[1] + up, h[2] + (float) Math.sin(an) * d);
                Mat4.rotateY(m, w.time * 3f + i);
                Mat4.rotateZ(m, t * 12f + i);
                float sc = 1.6f * (0.6f + 0.4f * q) * (0.4f + 0.6f * k);
                Mat4.scale(m, sc, sc, sc);
                g.draw(fxStar, m, 1, 1, 1, 1, 1f);
            }
        }
    }

    // ---- dossi del terreno: il livello sale e scende su colline dolci. Solo grafica (il gioco resta in piano): la scena intera,
    //      robot, nemici e camera compresi, si alza della stessa quota h(z), così tutto resta coerente.
    private final float[] hill = new float[257];        // 0-127 i dossi, 128-255 le curve (stesso passo lungo z), 256: curva vera
    private float hillZ0, hillK;
    private boolean hillsOn;

    private void buildHills(World3D w) {
        float amp = heaven && !Levels3W.isSki(w.levelNo) ? 4.2f : dry == 22 || dry == 24 || Levels3W.isSki(w.levelNo) ? 0f
                : dry == 20 ? 3.8f : jungle ? 3.4f : aurora ? 4.6f : fire ? 4.0f : autumn ? 5.0f : spring ? 4.4f : 5.0f;
        hillsOn = amp > 0;
        hillZ0 = -30f;
        float span = w.length + 90f;
        hillK = 127f / span;
        // profilo a tratti, diverso per ogni livello: pianure lunghe e irregolari, ogni tanto una salita o una discesa verso un'altra
        // pianura, qualche altura o conca isolata. Niente ondulazione continua: la maggior parte del percorso è in piano.
        java.util.Random rnd = new java.util.Random(com.valeriodipaolo.platformgame.core.Levels.origin(w.levelNo) * 7919L + 13);
        float[] kz = new float[64], kh = new float[64];    // nodi: tra due nodi o piano (stessa quota) o raccordo morbido
        int nk = 0;
        float z = hillZ0, h = 0f, minRamp = Math.max(12f, 3.2f / hillK);
        kz[nk] = z; kh[nk++] = 0f;
        z = 22f + 10f * rnd.nextFloat();                    // la partenza è sempre in piano
        kz[nk] = z; kh[nk++] = 0f;
        while (z < w.length + 60f && nk < 60) {
            float r = rnd.nextFloat();
            if (r < 0.62f) {                                // salita o discesa verso una nuova pianura
                float dh = amp * (0.3f + 0.45f * rnd.nextFloat());
                boolean up = h + dh > amp * 0.9f ? false : h - dh < -amp * 0.5f ? true : rnd.nextFloat() < 0.55f;
                h += up ? dh : -dh;
                z += minRamp + 4f + rnd.nextFloat() * 16f;
            } else if (r < 0.82f) {                         // altura isolata: sale e ridiscende quasi alla stessa quota
                float top = amp * (0.35f + 0.45f * rnd.nextFloat()), half = minRamp * 0.75f + rnd.nextFloat() * 6f;
                z += half; kz[nk] = z; kh[nk++] = h + top;
                z += 3f + rnd.nextFloat() * 8f; kz[nk] = z; kh[nk++] = h + top;
                z += half;
            } else {                                        // conca: scende e risale
                float low = amp * (0.3f + 0.35f * rnd.nextFloat()), half = minRamp * 0.75f + rnd.nextFloat() * 6f;
                z += half; kz[nk] = z; kh[nk++] = h - low;
                z += 4f + rnd.nextFloat() * 10f; kz[nk] = z; kh[nk++] = h - low;
                z += half;
            }
            kz[nk] = z; kh[nk++] = h;
            z += 8f + rnd.nextFloat() * 26f;                // poi un tratto più o meno in piano, di lunghezza qualsiasi
            kz[nk] = z; kh[nk++] = h;
        }
        for (int i = 0; i < 128; i++) {
            float zi = hillZ0 + i / hillK, v = kh[nk - 1];
            for (int k = 1; k < nk; k++) if (zi < kz[k]) { float t = (zi - kz[k - 1]) / Math.max(0.01f, kz[k] - kz[k - 1]); v = kh[k - 1] + (kh[k] - kh[k - 1]) * t * t * (3f - 2f * t); break; }
            // anche i tratti "in piano" non sono un biliardo: un lieve ondeggiare lungo e irregolare
            float und = (float) Math.sin(zi * 0.061f + com.valeriodipaolo.platformgame.core.Levels.origin(w.levelNo) * 1.3f) * 0.6f + (float) Math.sin(zi * 0.137f + w.levelNo * 2.1f) * 0.4f;
            hill[i] = v + amp * 0.13f * und * sm((zi - 6f) / 20f);
        }
        java.util.Arrays.fill(hill, 128, 256, 0f);
        hill[256] = w.wood || heaven && !Levels3W.isSki(w.levelNo) ? 1f : 0f;      // nel cielo le righe scorrevano solo di lato: i blocchi di marmo in curva erano rombi e i salti non si leggevano
        if (heaven) buildTurns(w);
        if (hillsOn && !w.wood) clearHazards(w);                   // nel bosco sul lago la quota è quella scritta nel livello: da lì si calcola anche il pelo dell'acqua
    }

    /** Il sentiero nel cielo curva: la scena si sposta di lato di x(z), come i dossi la alzano di h(z). Il gioco resta diritto. */
    private void buildTurns(World3D w) {
        if (w.relief != null) for (int i = 0; i < 128; i++) hill[i] = nodes(w.relief, hillZ0 + i / hillK);
        float[][] t = w.turns;
        if (t == null) {                                               // curve morbide, alterne, di lunghezza e ampiezza diverse; dritto alla partenza e davanti al tempio
            java.util.Random r = new java.util.Random(com.valeriodipaolo.platformgame.core.Levels.origin(w.levelNo) * 131L + 5);
            java.util.ArrayList<float[]> n = new java.util.ArrayList<float[]>();
            boolean run = Levels3W.isRun(w.levelNo);
            float z = 14f, x = 0f, sg = r.nextBoolean() ? 1 : -1;
            n.add(new float[] {z, 0f});
            while (z < w.flagZ - 70f) {
                float dz = (run ? 55f : 34f) + 30f * r.nextFloat();
                z += dz; x += sg * dz * (0.13f + 0.09f * r.nextFloat()); sg = x > 9f ? -1 : x < -9f ? 1 : -sg;
                n.add(new float[] {z, x});
                if (r.nextFloat() < 0.35f) { z += 8f + 8f * r.nextFloat(); n.add(new float[] {z, x}); }
            }
            n.add(new float[] {w.flagZ - 14f, x});
            t = n.toArray(new float[0][]);
        }
        for (int i = 0; i < 128; i++) hill[128 + i] = nodes(t, hillZ0 + i / hillK);
        gentle(w);
        // dove di fianco alla strada ci sono spuntoni con le casse le curve sono larghe: in quelle strette ciò che sta fuori si allungava quasi del doppio
        if (w.sheer) for (int n = 0; n < 6; n++) { float a = hill[128]; for (int i = 1; i < 127; i++) { float b = hill[128 + i]; hill[128 + i] = 0.25f * a + 0.5f * b + 0.25f * hill[129 + i]; a = b; } }
    }

    /** Pendenza massima delle curve (metri di lato per metro), e dei dossi dove si salta. */
    private static final float TURN_MAX = 0.24f, JUMP_SLOPE = 0.04f;

    /**
     * Curve e dossi sono solo disegnati: il gioco è diritto e in piano. Dove si salta (un vuoto o un gradino lì vicino) i dossi quasi spariscono, sennò il blocco dove si
     * vuole arrivare sembra più in alto o più in basso di com'è; le curve non superano mai i 13 gradi, sennò le distanze sembrano più lunghe del vero.
     */
    private void gentle(World3D w) {
        float step = 1f / hillK, up = hill[0], side = hill[128], oldUp = hill[0], oldSide = hill[128];
        for (int i = 1; i < 128; i++) {
            float z = hillZ0 + (i - 0.5f) * step, max = 0.45f;
            for (int k = (int) (z - 4f); k <= z + 4f && max > JUMP_SLOPE; k++) if (jumpRow(w, k)) max = JUMP_SLOPE;
            float du = hill[i] - oldUp, ds = hill[128 + i] - oldSide; oldUp = hill[i]; oldSide = hill[128 + i];
            up += Math.max(-max * step, Math.min(max * step, du)); side += Math.max(-TURN_MAX * step, Math.min(TURN_MAX * step, ds));
            hill[i] = up; hill[128 + i] = side;
        }
    }

    /** Alla riga z si salta: manca un pezzo di strada, o fra lei e la riga dopo c'è un gradino. */
    private static boolean jumpRow(World3D w, int z) {
        if (z < 1 || z + 1 >= w.length) return false;
        for (int x = 0; x < w.W; x++) { int a = w.height[z * w.W + x], b = w.height[(z + 1) * w.W + x]; if (a != b && x > 0 && x < w.W - 1) return true; }
        return false;
    }

    /** Neve a quella distanza dalla partenza, 0..1. */
    float snowAt(float z) { return lvl.snow == null ? 0f : nodes(lvl.snow, z); }
    /** L'ora del cielo di questo livello, e quanta luce resta nella bufera rispetto al giorno. */
    SkyHour hour = SkyHour.of(SkyHour.DAY);
    private float hourK() { return heaven ? hour.dim : 1f; }
    float skyFlash() { return skyFx.flash; }
    float skyGloom() { return skyDecor.gloom; }

    /** Valore in z di una linea a nodi {z, v}, raccordata con dolcezza; prima e dopo resta ferma. */
    static float nodes(float[][] n, float z) {
        if (z <= n[0][0]) return n[0][1];
        for (int k = 1; k < n.length; k++) if (z < n[k][0]) return n[k - 1][1] + (n[k][1] - n[k - 1][1]) * sm((z - n[k - 1][0]) / Math.max(0.01f, n[k][0] - n[k - 1][0]));
        return n[n.length - 1][1];
    }

    /**
     * Curva vera (estate sul lago): un punto a x dal centro del sentiero gira con la sezione, che resta perpendicolare alla strada. out = di quanto si sposta
     * in x (oltre alle curve) e in z. Lo stesso conto dello shader: oltre i tre metri dal centro l'effetto si ferma piano, sennò il terreno si ripiegherebbe.
     */
    void swing(float x, float z, float[] out) {
        out[0] = out[1] = 0f;
        if (hill[256] < 0.5f) return;
        float s = turnAt(z + 0.5f) - turnAt(z - 0.5f), xe = arm(x), co = 1f / (float) Math.sqrt(1f + s * s);
        out[0] = xe * (co - 1f); out[1] = -xe * s * co;
    }
    final float[] sw = new float[2];
    /** Braccio con cui un punto a x dal centro gira nelle curve (lo stesso dello shader): lontano dalla strada si ferma a otto metri. */
    private static float arm(float x) { float ax = Math.abs(x); return Math.signum(x) * (Math.min(ax, 3f) + 5f * (1f - (float) Math.exp(-Math.max(ax - 3f, 0f) / 5f))); }
    private float pull;

    /** Scarto di lato delle curve in z. */
    public float turnAt(float z) {
        if (!hillsOn) return 0f;
        float s = Math.max(0f, Math.min(126.99f, (z - hillZ0) * hillK));
        int i = (int) s;
        float t = s - i, a = hill[128 + Math.max(0, i - 1)], b = hill[128 + i], c = hill[128 + i + 1], d = hill[128 + Math.min(127, i + 2)];
        return b + 0.5f * t * (c - a + t * (2f * a - 5f * b + 4f * c - d + t * (3f * (b - c) + d - a)));
    }

    /**
     * Il percorso lì è un vuoto da saltare (burrone, fiume, buco tra i binari)? A piedi quando mancano due delle tre corsie
     * centrali; col carrello (o di corsa) basta un binario interrotto, perché va schivato in velocità.
     */
    private static boolean pitRow(World3D w, int z, boolean cart) {
        int n = 0;
        for (int x = -1; x <= 1; x++) if (w.topAt(x, z + 0.5f) < -500f) n++;
        return n >= (cart ? 1 : 2);
    }

    /** Lunghezza del tratto prima di un vuoto in cui i dossi non risalgono mai: a piedi e col carrello (che va più veloce). */
    static final float CLEAR_WALK = 24f, CLEAR_CART = 45f;

    /**
     * Mai un burrone dopo un'altura: prima di ogni vuoto da saltare, per CLEAR_WALK metri (CLEAR_CART col carrello) i dossi non
     * risalgono, scendono o restano in piano fino al bordo, così il vuoto si vede da lontano. Se il terreno saliva verso il
     * bordo, il tratto si alza alla quota del bordo e la salita resta più indietro, addolcita. Nessuna eccezione.
     */
    private void clearHazards(World3D w) {
        java.util.ArrayList<int[]> pits = new java.util.ArrayList<int[]>();      // {z del bordo, carrello?}
        boolean prev = false;
        for (int z = 1; z < w.length; z++) {
            boolean cart = false;
            for (float[] c : w.carts) if (z >= c[0] - 4 && z <= c[1] + 4) cart = true;
            boolean pit = pitRow(w, z, cart);
            if (pit && !prev) pits.add(new int[] {z, cart ? 1 : 0});
            prev = pit;
        }
        float step = 0.25f / hillK;                                  // la salita più ripida che resta: 25 cm per metro
        // dall'ultimo al primo: il tratto davanti a un burrone parte dalla quota già sistemata per quello dopo
        for (int k = pits.size() - 1; k >= 0; k--) {
            int z = pits.get(k)[0];
            boolean cart = pits.get(k)[1] == 1;
            float len = cart ? CLEAR_CART : CLEAR_WALK;
            int i1 = Math.min(127, (int) Math.ceil((z - hillZ0) * hillK) + 1), i0 = Math.max(0, (int) Math.floor((z - len - hillZ0) * hillK) - 1);
            for (int i = i1 - 1; i >= i0; i--) hill[i] = Math.max(hill[i], hill[i + 1]);       // verso il bordo mai in salita
            for (int i = i0 - 1; i >= 0; i--) {                                               // la salita rimasta, più indietro, non è un muro
                float lim = hill[i + 1] - step;
                if (hill[i] >= lim) break;
                hill[i] = lim;
            }
        }
    }

    /** Piano orizzontale lungo z diviso a strisce di 2 m (con u, v interpolati), così nello shader può seguire i dossi. */
    private static void stripZ(MeshBuilder b, float x0, float x1, float y, float z0, float z1, float u0, float v0, float u1, float v1) {
        int n = Math.max(1, (int) Math.ceil((z1 - z0) / 2f));
        for (int i = 0; i < n; i++) {
            float za = z0 + (z1 - z0) * i / n, zb = z0 + (z1 - z0) * (i + 1) / n;
            float va = v1 + (v0 - v1) * i / n, vb = v1 + (v0 - v1) * (i + 1) / n;     // come quad(): il lato in z0 ha v1, quello in z1 ha v0
            b.quad(x0, y, za, x1, y, za, x1, y, zb, x0, y, zb, 0, 1, 0, u0, vb, u1, va);
        }
    }

    /** Quota dei dossi in z (la stessa interpolazione dello shader). */
    public float bendAt(float z) {
        if (!hillsOn) return 0f;
        float sIdx = (z - hillZ0) * hillK;
        int i = (int) Math.floor(sIdx);
        float t = sIdx - i, a = hs(i - 1), b = hs(i), c = hs(i + 1), d = hs(i + 2);
        return b + 0.5f * t * (c - a + t * (2f * a - 5f * b + 4f * c - d + t * (3f * (b - c) + d - a)));
    }

    private float hs(int i) { return hill[Math.max(0, Math.min(127, i))]; }

    /** Ombra di contatto al piede dei tronchi: il terreno si scurisce dove il tronco lo tocca (la luce del cielo lì non arriva). */
    private float trunkAO(float x, float z) {
        if (trees == null || trees.length == 0) return 1f;
        float ao = 1f;
        for (int k = firstTree(z - 2f); k < trees.length; k++) {
            Tree t = trees[k];
            if (t.z > z + 2f) break;
            float dx = x - t.x, dz = z - t.z, d = (float) Math.sqrt(dx * dx + dz * dz), r0 = 0.12f + 0.012f * t.h;
            if (d > r0 + 1.6f) continue;
            ao *= 1f - 0.55f * (float) Math.exp(-Math.max(0f, d - r0) / 0.4f);
        }
        return ao;
    }

    /** La casella sul bordo da quel lato è una balza rialzata? */
    private boolean raised(World3D w, int side, int z) { int h = vis(w, side < 0 ? 0 : W - 1, z); return h != World3D.PIT && h >= 1 && h < 90; }

    /** Quota della maglia del fianco sul bordo del sentiero, nella riga z a f metri dal suo inizio (gli stessi vertici: ogni mezzo metro). */
    private float seamY(World3D w, int side, int z, float f) {
        float x = side * (HALF + 0.001f);
        if (rowNearPit(w, side, z)) return groundAt(x, z + f);
        float a = f < 0.5f ? 0f : 0.5f, t = (f - a) * 2f;
        return groundAt(x, z + a) * (1 - t) + groundAt(x, z + a + 0.5f) * t;
    }

    private final float[] tint = new float[3];

    private void ground(MeshBuilder b, float x, float z, float u, float v, float tr, float tg, float tb) {
        float e = 0.25f, xa = x - e, xb = x + e;
        if (heaven && Math.abs(x) > HALF && Math.abs(x) < HALF + e) { if (x < 0) xb = -HALF - 0.001f; else xa = HALF + 0.001f; }      // sul bordo la pendenza è quella del fianco, non il salto verso il prato
        float nx = (groundAt(xa, z) - groundAt(xb, z)) * 2 * e / Math.max(0.01f, xb - xa), nz = groundAt(x, z - e) - groundAt(x, z + e), ny = 2 * e;
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        lightAt(x, z, 1f);
        float ao = trunkAO(x, z);
        if (lvl.eden) { Eden.shade(x, z, Math.abs(x) - HALF, tint); tr *= tint[0]; tg *= tint[1]; tb *= tint[2];
            float k = Math.abs(x) > HALF && lvl.flank != null ? lvl.flank.unsafe(x, z) : 0f; if (lip > 0f) k = Math.max(k, sm(1.6f * lipDrop(x, z) / lip)); tr *= 1f - Eden.BLUE[0] * k; tg *= 1f - Eden.BLUE[1] * k; tb *= 1f - Eden.BLUE[2] * k; }      // bianco = ci si cammina, azzurro = si cade
        b.colorf(lt[0] * tr * ao, lt[1] * tg * ao, lt[2] * tb * ao);
        b.vert(x, groundAt(x, z), z, nx / l, ny / l, nz / l, u, v);
    }

    // ------------------------------------------------------------------ modelli fissi

    private void genTrees(int z0, int z1) {
        java.util.ArrayList<Tree> list = new java.util.ArrayList<>();
        Random r = new Random(7);
        if (heaven || dry != 0) { trees = new Tree[0]; return; }
        // percorsi lunghi (corse, carrelli): alberi più radi, altrimenti i vertici del bosco riempiono la memoria del telefono
        float thin = lvl.length > 450 ? 2.6f : 1f;
        for (int side = -1; side <= 1; side += 2) {
            for (int row = 0; row < 5; row++) {
                for (float z = z0; z < z1; z += (autumn && row < 2 ? 3.3f + row * 0.6f : 2.1f + row * 0.5f) * thin) {
                    Tree t = new Tree();
                    t.row = row;
                    t.x = side * (HALF + (lvl.theme == 4 || lvl.theme >= 10 ? 4.4f : 3.0f) + (lvl.mazes.isEmpty() ? 0 : 3f) + row * 2.6f + r.nextFloat() * 2.0f);   // col labirinto visto dall'alto, alberi più lontani dalle siepi
                    t.z = z + r.nextFloat() * 1.8f;
                    t.h = 5.0f + r.nextFloat() * 4.0f + row * 0.5f;
                    t.rad = t.h * 0.25f * (0.85f + 0.3f * r.nextFloat());
                    t.tint = 0.8f + r.nextFloat() * 0.3f;
                    t.y = groundAt(t.x, t.z) - 0.15f;
                    if (row < 2 && !jungle && r.nextFloat() < (fire ? 0.42f : 0.2f)) continue;      // radure: tra i tronchi si vede cosa c'è dietro (il fuoco, la nebbia)
                    if (overCave(t.x, t.z, t.rad + 1.2f)) continue;          // niente chiome che bucano la volta di una grotta
                    if (besideFork(t.x, t.z, t.rad)) continue;                // accanto al ramo all'aperto del bivio: prato libero, la camera sta lì
                    list.add(t);
                }
            }
        }
        trees = list.toArray(new Tree[0]);
        java.util.Arrays.sort(trees, new java.util.Comparator<Tree>() {
            public int compare(Tree a, Tree b) { return Float.compare(a.z, b.z); }
        });
    }

    private int W = World3D.W5;
    private float HALF = World3D.W5 / 2f;

    private void build(World3D w) {
        builtFor = w.length;
        lvl = w;
        W = w.W; HALF = w.HALF; Decor.half = HALF; DryDecor.half = HALF;
        int[] standing = null;                      // le caselle che il masso può abbattere non vanno nel terreno fisso: si disegnano a parte
        if (w.breakH != null) {
            standing = new int[w.height.length];
            for (int i = 0; i < w.height.length; i++) { standing[i] = w.height[i]; if (w.breakH[i] != 0) w.height[i] = w.breakFloor[i]; }
        }
        heaven = w.theme == 12; Wood.rock = w.land == 1 ? Wood.ROCK_ISLE : w.land == 2 ? Wood.ROCK_CANYON : w.alp > 0 ? Wood.ROCK_ALP : Wood.ROCK; Wood.soil = w.land == 2 ? 0.66f : 1.05f; Wood.soilG = w.land == 2 ? 0.88f : 1f; Wood.soilB = w.land == 2 ? 0.76f : 1f;
        pitD = heaven ? 20f : PIT_DEPTH;
        spring = w.theme == 10;
        jungle = w.theme == 14 || w.theme == 16 || w.theme == 18;
        isle = jungle ? w.theme : 0;
        dry = w.theme == 20 || w.theme == 22 || w.theme == 24 ? w.theme : 0;
        autumn = w.theme == 4 || spring || jungle;       // la primavera (e la giungla) usano gli alberi a chioma larga dell'autunno, con altri colori
        aurora = w.theme == 6;
        fire = w.theme == 8;
        ktex = dry == 20 ? K_TEX_DESERT : dry == 22 ? K_TEX_FACTORY : dry == 24 ? K_TEX_MINE : jungle ? K_TEX_JUNGLE : heaven ? w.eden ? Eden.K_TEX : w.wood ? w.alp == 2 ? Wood.K_TEX_PEAK : w.alp > 0 ? Wood.K_TEX_ALP : w.land == 1 ? Wood.K_TEX_ISLE : w.land == 2 ? Wood.K_TEX_CANYON : Wood.K_TEX : K_TEX_HEAVEN : spring ? K_TEX_SPRING : fire ? K_TEX_FIRE : aurora ? K_TEX_AURORA : autumn ? K_TEX_AUTUMN : K_TEX_SUMMER;
        if (!autumn && !heaven) { fogR = 0.56f; fogG = 0.62f; fogB = 0.38f; }      // estate: luce verde-oro tra i tronchi
        if (heaven) { hour = SkyHour.of(w.hour); fogR = hour.fog[0]; fogG = hour.fog[1]; fogB = hour.fog[2]; lip = 0.5f; }
        else if (spring) { fogR = 0.88f; fogG = 0.68f; fogB = 0.74f; lip = 0.5f; }
        else if (autumn) { fogR = 0.90f; fogG = 0.68f; fogB = 0.42f; lip = 0.5f; }
        if (aurora) { fogR = 0.13f; fogG = 0.30f; fogB = 0.46f; lip = 0.5f; }
        if (fire) { fogR = 0.50f; fogG = 0.235f; fogB = 0.13f; lip = 0.5f; }
        if (lip == 0f) lip = 0.4f;                                    // bordo dei burroni arrotondato ovunque, non a spigolo vivo
        if (isle == 14) { fogR = 0.50f; fogG = 0.70f; fogB = 0.56f; }
        if (isle == 16) { fogR = 0.86f; fogG = 0.44f; fogB = 0.25f; }
        if (isle == 18) { fogR = 0.09f; fogG = 0.17f; fogB = 0.27f; }
        if (dry == 20) { fogR = 0.86f; fogG = 0.56f; fogB = 0.30f; }
        if (dry == 22) { fogR = 0.40f; fogG = 0.225f; fogB = 0.145f; }
        if (dry == 24) { fogR = 0.05f; fogG = 0.04f; fogB = 0.05f; }
        MeshBuilder b;
        int z0 = -8, z1 = w.length + 40;
        zBase = z0;
        nChunks = (z1 - z0) / CH + 1;
        mbs = new MeshBuilder[K_N][nChunks];
        if (w.slide != null) {                       // la crosta che crolla si disegna a parte: il terreno fermo ha già la buca
            standing = w.height.clone();
            for (int k = w.slide.z0 * W; k < w.slide.z1 * W; k++) w.height[k] = 0;
        }
        earth.prepare(w);
        buildFade(w, z0, z1);
        genTrees(z0, z1);
        buildMazeSides(w);

        b = new MeshBuilder();                                         // cielo: occupa la parte alta dello schermo, con la foschia all'orizzonte
        float skyLow = heaven ? -1f : 0.18f;                           // in cielo il fondale riempie tutto lo schermo, anche sotto l'orizzonte
        b.quad(-1, skyLow, 0.999f, 1, skyLow, 0.999f, 1, 1, 0.999f, -1, 1, 0.999f, 0, 0, -1, 0, 0, 1, 1);
        sky = b.build(dry == 20 ? Img.R3S_SKY : dry == 22 ? Img.R3F_SKY : dry == 24 ? Img.R3M_SKY : isle == 16 ? Img.R3J_DUSK : isle == 18 ? Img.R3J_NIGHT : jungle ? Img.R3J_SKY : heaven ? hour.sky : spring ? Img.R3D_SKY : fire ? Img.R3C_SKY : aurora ? Img.R3B_SKY : autumn ? Img.R3A_SKY : Img.R3_SKY, false, false);

        b = new MeshBuilder();                                         // montagne lontane
        b.quad(-330, -4, 0, 330, -4, 0, 330, 78, 0, -330, 78, 0, 0, 0, -1, 0, 0, 2, 1);
        buildHills(w);
        mountains = b.build(dry == 20 ? Img.R3S_MOUNTAINS : dry == 22 ? Img.R3F_MOUNTAINS : dry == 24 ? Img.R3M_MOUNTAINS : jungle ? Img.R3J_MOUNTAINS : heaven ? Img.R3H_MOUNTAINS : spring ? Img.R3D_MOUNTAINS : fire ? Img.R3C_MOUNTAINS : aurora ? Img.R3B_MOUNTAINS : autumn ? Img.R3A_MOUNTAINS : Img.R3_MOUNTAINS, true, fire);
        if (fire) mountains.fogK = 0.7f;        // la montagna in fiamme sta dietro la foschia, non ritagliata sopra
        mountains.noBend = true;                                 // lontane e legate alla camera: non seguono i dossi
        b = new MeshBuilder();                                         // tenda d'aurora, molto alta e lontana
        b.quad(-350, 0, 0, 350, 0, 0, 350, 105, 0, -350, 105, 0, 0, 0, -1, 0, 0, 2.4f, 1);
        curtain = b.build(Img.R3B_AURORA, true, false);
        curtain.noBend = true;

        int[] order = {0, 1, 2, 0, 2, 3};
        // ---- corridoio: prato ondulato a quadrati di mezzo metro, pietra e pareti di terra
        for (int z = z0; z < z1; z++) {
            for (int x = 0; x < W; x++) {
                int h = vis(w, x, z);
                float fx = x - HALF;
                if (h == World3D.PIT) continue;
                if (w.earthAt(x, z) && (h > 0 || w.isRamp(x, z))) { earth.cell(w, x, z, h); trailCell(w, x, z, h); continue; }
                if (w.isRamp(x, z)) { rampCell(w, x, z, fx); continue; }
                if (heaven && w.look != null && z >= 0 && z < w.length && w.look[z * W + x] == World3D.LOOK_BRIDGE) continue;       // ponte di corda: Crag.bridges
                if (h == 0) {
                    boolean cave = w.inCave(fx + 0.5f, z + 0.5f);
                    MeshBuilder g = mb(cave ? K_DIRT : K_GRASS, z);   // in grotta niente prato: terra e roccia
                    boolean nearPit = false;
                    if (lip > 0) {
                        for (int ax = x - 2; ax <= x + 2; ax++) for (int az = z - 2; az <= z + 2; az++) {
                            if (ax >= 0 && ax < W && vis(w, ax, az) == World3D.PIT) nearPit = true;
                        }
                    }
                    if (nearPit) jaggedCell(w, g, fx, z);
                    else {
                        int sub = 2;
                        float e = 1f / sub;
                        for (int sx = 0; sx < sub; sx++) {
                            for (int sz = 0; sz < sub; sz++) {
                                float qx = fx + sx * e, qz = z + sz * e;
                                float[][] c = {{qx, qz}, {qx + e, qz}, {qx + e, qz + e}, {qx, qz + e}};
                                for (int k : order) {
                                    float ex = Math.abs(c[k][0]) / HALF;
                                    float t = (1.08f - 0.10f * ex * ex) * aoAt(w, c[k][0], c[k][1]);
                                    ground(g, c[k][0], c[k][1], c[k][0] * 0.5f, c[k][1] * 0.5f, t, t, t);
                                }
                            }
                        }
                    }
                    if (!cave) trailCell(w, x, z, 0);
                } else {
                    // il terreno continua sotto ai massi (in ombra): dagli spigoli arrotondati non si deve vedere il vuoto
                    MeshBuilder gs = mb(K_GRASS, z);
                    float[][] gc = {{fx, z}, {fx + 1, z}, {fx + 1, z + 1}, {fx, z + 1}};
                    if (heaven) {                                             // attorno allo spigolo smussato il prato continua, con la stessa ombra di quello accanto
                        for (int sx = 0; sx < 2; sx++) for (int sz = 0; sz < 2; sz++) for (int k : order) {
                            float qx = fx + (sx + gc[k][0] - fx) * 0.5f, qz = z + (sz + gc[k][1] - z) * 0.5f, t = 0.62f;
                            ground(gs, qx, qz, qx * 0.5f, qz * 0.5f, t, t, t);
                        }
                    } else
                    for (int k : order) ground(gs, gc[k][0], gc[k][1], gc[k][0] * 0.5f, gc[k][1] * 0.5f, 0.42f, 0.42f, 0.42f);
                    if (heaven && !w.eden) { crag.cell(w, x, z, h); if (w.wood && Wood.broad(w, x, z)) trailCell(w, x, z, h); continue; }               // balze di roccia vera, non blocchi
                    MeshBuilder s = mb(K_STONE, z);
                    boolean cw = caveWall(x, z);
                    if (cw) h = 0;                                        // il costone del bivio: massi (buildCaves), niente blocchi
                    boolean round = true;                                  // nessuno spigolo vivo: al minimo uno smusso
                    boolean lite = heaven || !w.mazes.isEmpty();           // labirinto e torri del cielo: migliaia di pietre, vedi mortar()
                    float rr = autumn || aurora || fire || heaven ? 0.2f : dry == 22 ? 0.06f : dry == 0 && !jungle ? 0.07f : 0.11f;
                    if (!cw) blockTop(w, x, z, h);
                    s.colorf(0.5f, 0.47f, 0.43f);
                    s.box(fx + 0.5f, -0.2f, z + 0.5f, 0.94f, 0.7f, 0.94f);
                    for (int k = 0; k < h; k++) {
                        // masso sepolto: coperto sopra e su tutti e quattro i lati, non si vede mai (nelle torri alte sono la maggior parte)
                        if (k + 1 < h && x > 0 && x + 1 < W && vis(w, x - 1, z) > k && vis(w, x + 1, z) > k
                                && z > 0 && vis(w, x, z - 1) > k && vis(w, x, z + 1) > k) continue;
                        s.colorf(0.96f + 0.08f * hash(x, z, k), 0.96f + 0.06f * hash(x, z, k + 7), 0.96f);
                        int faces = 63 & ~8;                              // la faccia di sotto poggia sempre su qualcosa
                        if (x + 1 < W && vis(w, x + 1, z) > k) faces &= ~1;
                        if (x > 0 && vis(w, x - 1, z) > k) faces &= ~2;
                        if (k + 1 < h) faces &= ~4;
                        if (vis(w, x, z + 1) > k) faces &= ~16;
                        if (z > 0 && vis(w, x, z - 1) > k) faces &= ~32;
                        int mk = s.mark();
                        float bs = lvl.eden ? 0.995f : 0.98f;
                        if (round) s.roundBox(fx + 0.5f, k + 0.5f, z + 0.5f, bs, bs, bs, dry == 22 ? rr : lvl.eden ? 0.03f : heaven ? 0.07f : rr + 0.1f, faces, lite ? 1 : 2);
                        if (dry != 22) s.rough(mk, w.eden ? 0.002f : heaven ? 0.06f : 0.17f, 1.3f, 5);              // pietre sbozzate, non cubi (la fabbrica resta squadrata)
                        else s.box(fx + 0.5f, k + 0.5f, z + 0.5f, 1, 1, 1);
                        if (round && lite) {
                            if (lvl.eden) s.colorf(0.80f, 0.79f, 0.80f); else if (heaven) s.colorf(0.62f, 0.58f, 0.52f); else s.colorf(0.58f, 0.55f, 0.5f);
                            mortar(s, fx, k, z, faces);
                        } else if (round) {       // nucleo scuro e giunti pieni: tra un masso arrotondato e l'altro non si vede attraverso
                            // giunti tra le pietre: pietra in ombra, non nero (con le pietre irregolari se ne vedono molti)
                            if (lvl.eden) s.colorf(0.80f, 0.79f, 0.80f); else if (heaven) s.colorf(0.62f, 0.58f, 0.52f); else s.colorf(0.58f, 0.55f, 0.5f);
                            s.box(fx + 0.5f, k + 0.5f, z + 0.5f, 0.8f, 0.8f, 0.8f);
                            boolean nx = x + 1 < W && vis(w, x + 1, z) > k, nz = vis(w, x, z + 1) > k;
                            if (nx) s.box(fx + 1f, k + 0.5f, z + 0.5f, 0.42f, 0.8f, 0.8f);
                            if (nz) s.box(fx + 0.5f, k + 0.5f, z + 1f, 0.8f, 0.8f, 0.42f);
                            if (nx && nz && vis(w, x + 1, z + 1) > k) s.box(fx + 1f, k + 0.5f, z + 1f, 0.42f, 0.8f, 0.42f);   // spigolo tra quattro pietre
                            if (k + 1 < h) {
                                s.box(fx + 0.5f, k + 1f, z + 0.5f, 0.8f, 0.42f, 0.8f);
                                // incroci dei giunti: dove si incontrano quattro pietre restava un buco scuro, come se non poggiassero
                                if (nx && vis(w, x + 1, z) > k + 1) s.box(fx + 1f, k + 1f, z + 0.5f, 0.42f, 0.42f, 0.8f);
                                if (nz && vis(w, x, z + 1) > k + 1) s.box(fx + 0.5f, k + 1f, z + 1f, 0.8f, 0.42f, 0.42f);
                                s.quad(fx + 0.1f, k + 1f, z + 0.1f, fx + 0.9f, k + 1f, z + 0.1f, fx + 0.9f, k + 1f, z + 0.9f, fx + 0.1f, k + 1f, z + 0.9f, 0, 1, 0, 0, 0, 1, 1);
                            }
                        }
                    }
                }
                if (w.eden && h > 0) { MeshBuilder q = mb(K_STONE, z); q.colorf(0.86f, 0.86f, 0.90f); q.box(fx + 0.5f, -0.35f, z + 0.5f, 0.985f, 0.8f, 0.985f); }      // il marmo entra nella nuvola: niente fessura scura
                MeshBuilder d = mb(w.eden ? K_FOREST : K_DIRT, z);
                if (h == 0 && lip > 0) continue;                       // il prato ha già la sua parete frastagliata
                if (vis(w, x, z - 1) == World3D.PIT) wallZ(d, fx, z, 1);
                if (vis(w, x, z + 1) == World3D.PIT) wallZ(d, fx, z + 1, -1);
                if (x > 0 && vis(w, x - 1, z) == World3D.PIT) wallX(d, fx, z, 1);
                if (x < W - 1 && vis(w, x + 1, z) == World3D.PIT) wallX(d, fx + 1, z, -1);
            }
            MeshBuilder d = mb(w.eden ? K_FOREST : K_DIRT, z);
        }

        b = new MeshBuilder().color(7, 6, 5);                      // fondo dei burroni: buio (lava nell'incendio); prima verdastro, sembrava un buco
        // più largo del corridoio: il vuoto frastagliato entra nei lati; nei livelli bui (miniera, notte) arriva fin sotto le pareti,
        // così da una fessura tra due superfici si vede il fondo scuro e non il cielo chiaro
        float fw = dry == 24 || isle == 18 ? 30f : HALF + 3.2f;
        boolean melt = fire || w.levelNo == 96;
        if (melt) stripZ(b, -fw - 1f, fw + 1f, -LAVA_DEPTH, z0, z1, -fw - 1f, z1, fw + 1f, z0);      // lava: la trama la calcola lo shader dalla posizione
        else stripZ(b, -fw, fw, -PIT_DEPTH, z0, z1, 0.5f, 0.5f, 0.5f, 0.5f);   // a strisce: segue i dossi del terreno
        pitFloor = b.build(-1, false, true);
        if (melt) { pitFloor.spec = FireFx.LAVA; pitFloor.castShadow = false; }
        if ((spring || jungle) && isle != 16 && isle != 18) {      // di giorno: acqua vera (lo shader dei laghi), con cielo e bosco riflessi; in giungla turchese
            b = new MeshBuilder(); float[] wx = {-HALF - 1.4f, -HALF + 0.1f, -1.2f, 1.2f, HALF - 0.1f, HALF + 1.4f}, dp = {0.06f, 0.22f, 0.62f, 0.62f, 0.22f, 0.06f};      // vicino alle rive il fondale si vede
            for (float z = z0; z < z1; z += 2f) for (int i = 0; i < 5; i++) for (int k : new int[] {0, 1, 2, 0, 2, 3}) { int c = i + (k == 1 || k == 2 ? 1 : 0); b.colorf(dp[c], 0f, 0f); b.vert(wx[c], -0.72f, z + (k >= 2 ? 2f : 0f), 0, 1, 0, 0, 0); }
            pitFloor = b.build(-1, false, true); pitFloor.spec = Wood.WATER; pitFloor.shine = jungle ? 1f : 0f; pitFloor.castShadow = false;
        } else if (spring || jungle) {                                    // nei burroni scorre un fiume: due piani d'acqua, quello sopra trasparente e mosso
            float wy = -0.75f, zl = (z1 - z0) / 3f;
            b = new MeshBuilder();
            float ww = HALF + 1.4f;
            stripZ(b, -ww, ww, wy, z0, z1, 0, 0, 2.2f, zl);
            pitFloor = b.build(jungle ? Img.R3J_WATER : Img.R3D_WATER, false, true);
            b = new MeshBuilder();
            stripZ(b, -HALF, HALF, 0, z0, z1, 0.3f, 0.2f, 2.0f, zl * 1.3f);
            pitWater = b.build(jungle ? Img.R3J_WATER : Img.R3D_WATER, true, true);
            if (jungle || spring) { pitWater.spec = 0.9f; pitWater.shine = 70f; }   // riflessi del sole sull'acqua
        }

        w.loading = Math.min(w.loading, 1f) < 1f ? 0.2f : 1f;
        // ---- lati: un'unica superficie continua dal bordo del sentiero al bosco. Il prato sfuma nel sottobosco:
        //      le due texture si incontrano con lo stesso colore medio, così non si vede lo stacco.
        float[] D = heaven ? Flank.D.clone() : dry == 24 ? new float[] {0, 0.35f, 0.75f, 1.2f, 1.5f, 1.8f, 2.1f, 2.4f, 2.7f, 3.0f, SEAM, 3.7f, 4.0f, 4.4f, 4.8f, 6f, 8f, 11f, 15f, 20f, 27f, 36f}
                : new float[] {0, 0.35f, 0.75f, 1.2f, 1.7f, 2.3f, SEAM, 4.6f, 6f, 8f, 11f, 15f, 20f, 27f, 36f};   // miniera: la parete fitta di vertici
        float[] seamG = autumn || aurora || fire || heaven ? new float[] {1f, 1f, 1f} : new float[] {1.214f, 1.064f, 1.073f};
        float[] seamF = autumn || aurora || fire || heaven ? new float[] {1f, 1f, 1f} : new float[] {0.850f, 0.943f, 0.936f};
        for (int z = z0; z < z1; z++) {
            for (int side = -1; side <= 1; side += 2) {
                boolean pitNear = rowNearPit(w, side, z);
                // sul bordo esatto il terreno è quello del prato, a quota zero: accanto a una balza rialzata il fianco comincia un millimetro
                // più in là, alla quota sua, se no lungo la parete si apre un solco che arriva fin sotto il sentiero
                // (accanto a un vuoto, a quella del vuoto: niente quinte in piedi nel nulla)
                D[0] = heaven && (raised(w, side, z) || vis(w, side < 0 ? 0 : W - 1, z) == World3D.PIT) ? 0.001f : 0f;
                for (int k = 0; k + 1 < D.length; k++) {
                    boolean grassy = D[k + 1] <= SEAM + 0.01f;
                    boolean cliffy = heaven && grassy && (D[k] > 0.7f && Ridge.cliffK(w, side * HALF, z + 0.5f) > 0.25f || Math.abs(Ridge.height(w, side * (HALF + D[k + 1]), z + 0.5f, D[k + 1]) - Ridge.height(w, side * (HALF + D[k]), z + 0.5f, D[k])) > 1.0f * (D[k + 1] - D[k]));
                    if (w.wood) cliffy = w.flank.slope(side * (HALF + 0.5f * (D[k] + D[k + 1])), z + 0.5f, tint) > 1.0f;
                    boolean scar = !heaven && !w.wood && earth.scar(z, D[k], D[k + 1]);
                    MeshBuilder g = mb(scar ? K_DIRT : (grassy || w.wood) && !cliffy ? K_BANK : K_FOREST, z);             // dove è ripido, roccia pura
                    if (pitNear && D[k] < 2.4f && grassy) {                 // il burrone entra un po' nel prato: niente parete dritta
                        final float sd = side;
                        final boolean craggy = cliffy;
                        clipGrid(g, side * (HALF + D[k]), side * (HALF + D[k + 1]), z, z + 1,
                                Math.max(2, Math.round((D[k + 1] - D[k]) * 8)), 8, z, new Shade() {
                            public void vert(MeshBuilder g, float x, float zz) {
                                float d = Math.abs(x) - HALF, t = d / SEAM, bs = (0.98f - 0.13f * t) * (1f - 0.7f * lipDrop(x, zz) / lip * 0.45f);
                                if (w.wood) ground(g, x, zz, x * 0.5f, zz * 0.5f, craggy ? Wood.rock[0] : Wood.soil, craggy ? Wood.rock[1] : Wood.soil * Wood.soilG, craggy ? Wood.rock[2] : Wood.soil * Wood.soilB); else if (heaven) ground(g, x, zz, zz * 0.5f, (d * 0.7f - groundAt(x, zz)) * 0.5f, bs, bs, bs); else
                                ground(g, x, zz, x * 0.5f, zz * 0.5f, bs * (1 + (seamG[0] - 1) * t), bs * (1 + (seamG[1] - 1) * t), bs * (1 + (seamG[2] - 1) * t));
                            }
                        });
                        continue;
                    }
                    // la prima striscia tocca il prato del corridoio, che ha un vertice anche a metà casella: lo stesso qui, così
                    // lungo il bordo non restano fessure (da cui si vedrebbe il cielo come una riga chiara)
                    if (heaven && pitNear && k > 0 && D[k] >= 2.4f && D[k - 1] < 2.4f) {      // prima striscia dopo quelle ritagliate: 8 vertici dentro, 2 fuori, così la parete non ha fessure
                        float a = D[k], o = D[k + 1];
                        for (int i = 0; i < 8; i++) for (float[] v : new float[][] {{a, z + i / 8f}, {a, z + (i + 1) / 8f}, {o, i < 2 ? z : i < 6 ? z + 0.5f : z + 1}}) forestVert(g, side, v[0], v[1], seamF);
                        for (int i = 0; i < 2; i++) for (float[] v : new float[][] {{a, z + 0.25f + 0.5f * i}, {o, z + 0.5f * i}, {o, z + 0.5f + 0.5f * i}}) forestVert(g, side, v[0], v[1], seamF);
                        continue;
                    }
                    if (!heaven && pitNear && !grassy && D[k] == SEAM) {                // dopo le strisce ritagliate (8 vertici per casella): stessa suddivisione sul bordo interno
                        for (int i = 0; i < 8; i++) {
                            float za = z + i / 8f, zb = z + (i + 1) / 8f, zo = i < 4 ? z : z + 1;
                            for (float[] v : new float[][] {{D[k], za}, {D[k], zb}, {D[k + 1], zo}}) forestVert(g, side, v[0], v[1], seamF);
                        }
                        for (float[] v : new float[][] {{D[k], z + 0.5f}, {D[k + 1], z}, {D[k + 1], z + 1}}) forestVert(g, side, v[0], v[1], seamF);
                        continue;
                    }
                    float[][] c = k == 0 && !heaven ? new float[][] {{D[0], z}, {D[1], z}, {D[0], z + 0.5f}, {D[0], z + 0.5f}, {D[1], z}, {D[1], z + 1},
                            {D[0], z + 0.5f}, {D[1], z + 1}, {D[0], z + 1}}
                            : dry == 24 || heaven ? new float[][] {{D[k], z}, {D[k + 1], z}, {D[k + 1], z + 0.5f}, {D[k], z}, {D[k + 1], z + 0.5f}, {D[k], z + 0.5f},
                                    {D[k], z + 0.5f}, {D[k + 1], z + 0.5f}, {D[k + 1], z + 1}, {D[k], z + 0.5f}, {D[k + 1], z + 1}, {D[k], z + 1}}
                            : new float[][] {{D[k], z}, {D[k + 1], z}, {D[k + 1], z + 1}, {D[k], z}, {D[k + 1], z + 1}, {D[k], z + 1}};
                    if (w.wood) {                                             // bosco: roccia o prato triangolo per triangolo, così il piede delle rupi non è a denti di sega
                        for (int q = 0; q + 2 < c.length; q += 3) {
                            float[] A = c[q], B = c[q + 1], C = c[q + 2];
                            float ya = groundAt(side * (HALF + A[0]), A[1]), yb = groundAt(side * (HALF + B[0]), B[1]), yc = groundAt(side * (HALF + C[0]), C[1]);
                            float ny = (B[0] - A[0]) * (C[1] - A[1]) - (B[1] - A[1]) * (C[0] - A[0]), nd = (yb - ya) * (C[1] - A[1]) - (B[1] - A[1]) * (yc - ya), nz = (B[0] - A[0]) * (yc - ya) - (yb - ya) * (C[0] - A[0]);
                            boolean rk = nd * nd + nz * nz > 0.95f * ny * ny;
                            MeshBuilder t = mb(rk ? K_FOREST : w.land == 1 && Math.min(ya, Math.min(yb, yc)) < Wood.lake(w, z) + 1.1f + 0.7f * vnoise(z * 0.3f, side * 5f, 124) ? K_DIRT : K_BANK, z);
                            for (float[] v : new float[][] {A, B, C}) ground(t, side * (HALF + v[0]), v[1], side * (HALF + v[0]) * 0.5f, v[1] * 0.5f, rk ? Wood.rock[0] : Wood.soil, rk ? Wood.rock[1] : Wood.soil * Wood.soilG, rk ? Wood.rock[2] : Wood.soil * Wood.soilB);
                            if (w.alp > 0 && rk) t.faceLast();
                        }
                        continue;
                    }
                    for (int q = 0; q < c.length; q++) {
                        float d = c[q][0], x = side * (HALF + d), zz = c[q][1];
                        if (scar) { float dk = 0.95f + 0.25f * (vnoise(zz * 0.8f, d * 3f, 96) - 0.5f); ground(g, x, zz, zz * 0.5f, groundAt(x, zz) * 0.5f + d * 0.2f, dk, dk * 0.9f, dk * 0.8f); }
                        else if (grassy) {
                            float t = d / SEAM, bs = 0.98f - 0.13f * t;
                            if (w.wood) ground(g, x, zz, x * 0.5f, zz * 0.5f, cliffy ? Wood.rock[0] : Wood.soil, cliffy ? Wood.rock[1] : Wood.soil * Wood.soilG, cliffy ? Wood.rock[2] : Wood.soil * Wood.soilB);
                            else if (heaven) ground(g, x, zz, zz * 0.5f, (d * 0.7f - groundAt(x, zz)) * 0.5f, bs, bs, bs);      // fianchi: la trama scende con la roccia, senza stirarsi
                            else if (dry == 24) ground(g, x, zz, zz * 0.5f, groundAt(x, zz) * 0.5f + d * 0.25f, bs, bs, bs);   // parete: la trama corre in verticale
                            else ground(g, x, zz, x * 0.5f, zz * 0.5f, bs * (1 + (seamG[0] - 1) * t), bs * (1 + (seamG[1] - 1) * t), bs * (1 + (seamG[2] - 1) * t));
                        } else if (w.wood) {
                            ground(g, x, zz, x * 0.5f, zz * 0.5f, cliffy ? Wood.rock[0] : Wood.soil, cliffy ? Wood.rock[1] : Wood.soil * Wood.soilG, cliffy ? Wood.rock[2] : Wood.soil * Wood.soilB);
                        } else if (heaven) {
                            ground(g, x, zz, zz * 0.4f, (d * 0.7f - groundAt(x, zz)) * 0.4f, 0.95f, 0.95f, 0.95f);
                        } else if (dry == 24) {
                            float t = Math.min(1f, (d - SEAM) / 4f), bs = 0.85f - 0.15f * t;
                            ground(g, x, zz, zz * 0.34f, groundAt(x, zz) * 0.34f + d * 0.15f, bs, bs, bs);
                        } else {
                            float t = Math.min(1f, (d - SEAM) / 4f), bs = 0.85f - 0.15f * t;
                            ground(g, x, zz, x * 0.34f, zz * 0.34f, bs * (seamF[0] + (1 - seamF[0]) * t), bs * (seamF[1] + (1 - seamF[1]) * t), bs * (seamF[2] + (1 - seamF[2]) * t));
                        }
                    }
                }
            }
        }

        // dove una riga ritagliata fitta (accanto a un vuoto) incontra una riga a maglia larga, le due superfici non combaciano del
        // tutto e si apriva una scheggia chiara: una striscia verticale dello stesso prato chiude la fessura
        if (dry != 24) for (int z = z0 + 1; z < z1; z++) for (int side = -1; side <= 1; side += 2) {
            if (rowNearPit(w, side, z) == rowNearPit(w, side, z - 1)) continue;
            MeshBuilder g = mb(K_BANK, z);
            final float[] SD = heaven ? Flank.D : SIDE_D;                    // gli stessi vertici della maglia larga
            for (int k = 0; SD[k] < (heaven ? 2.4f : SEAM); k++) {
                float d0 = k == 0 && heaven && (raised(w, side, z) || vis(w, side < 0 ? 0 : W - 1, z) == World3D.PIT) && (raised(w, side, z - 1) || vis(w, side < 0 ? 0 : W - 1, z - 1) == World3D.PIT) ? 0.001f : SD[k], d1 = SD[k + 1], y0 = groundAt(side * (HALF + d0), z), y1 = groundAt(side * (HALF + d1), z);
                int n = Math.max(2, Math.round((d1 - d0) * 8));
                for (int i = 0; i < n; i++) {
                    float[] px = new float[2], hi = new float[2], lo = new float[2];
                    for (int q = 0; q < 2; q++) {
                        float t = (i + q) / (float) n, x = side * (HALF + d0 + (d1 - d0) * t), fine = groundAt(x, z), chord = y0 + (y1 - y0) * t;
                        px[q] = x; hi[q] = Math.max(fine, chord); lo[q] = Math.min(fine, chord) - 0.12f;
                    }
                    if (w.sheer && Math.max(hi[0] - lo[0], hi[1] - lo[1]) > 0.5f) {       // alta come una parete: è roccia, non neve o prato
                        MeshBuilder t = mb(K_FOREST, z);
                        for (int v : new int[] {0, 1, 3, 0, 3, 2}) {
                            ground(t, px[v & 1], z, px[v & 1] * 0.5f, z * 0.5f, Wood.rock[0], Wood.rock[1], Wood.rock[2]);
                            t.d[t.n - Mesh.STRIDE + 1] = v < 2 ? lo[v & 1] : hi[v & 1]; t.d[t.n - Mesh.STRIDE + 3] = 0f; t.d[t.n - Mesh.STRIDE + 4] = 0.25f; t.d[t.n - Mesh.STRIDE + 5] = -0.97f;
                        }
                        continue;
                    }
                    for (int v : new int[] {0, 1, 3, 0, 3, 2}) {
                        ground(g, px[v & 1], z, px[v & 1] * 0.5f, z * 0.5f, 0.92f, 0.92f, 0.92f);      // stesso colore del prato in quel punto
                        g.d[g.n - Mesh.STRIDE + 1] = v < 2 ? lo[v & 1] : hi[v & 1];
                        if (heaven && hi[v & 1] - lo[v & 1] > 0.5f) { g.d[g.n - Mesh.STRIDE + 3] = 0f; g.d[g.n - Mesh.STRIDE + 4] = 0.25f; g.d[g.n - Mesh.STRIDE + 5] = -0.97f; }      // sulle pareti la scheggia è alta: la trama va proiettata di fronte, non di lato
                    }
                }
            }
        }

        // gonna scura sotto il bordo del corridoio: se tra il prato del sentiero e quello dei lati resta una fessura di un pixel,
        // si vede questa e non il cielo
        for (int z = z0; z < z1; z++) for (int side = -1; side <= 1; side += 2) {
            int edge = side < 0 ? 0 : W - 1;
            if (vis(w, edge, z) == World3D.PIT || vis(w, edge, z - 1) == World3D.PIT || vis(w, edge, z + 1) == World3D.PIT) continue;
            MeshBuilder g = mb(K_BANK, z);
            float x = side * HALF;
            g.colorf(0.05f, 0.045f, 0.04f);
            for (int h = 0; h < 2; h++) {
                float za = z + h * 0.5f, zb = za + 0.5f, ya = groundAt(x, za), yb = groundAt(x, zb);
                g.quad(x, ya - 0.01f, za, x, yb - 0.01f, zb, x, yb - 0.5f, zb, x, ya - 0.5f, za, -side, 0, 0, 0, 0, 0.1f, 0.1f);
            }
        }

        // cielo: i massi del sentiero rialzato hanno il bordo irregolare, il fianco comincia dritto. Un lembo dello stesso terreno entra
        // sotto i massi e chiude la fessura, da cui si vedeva il vuoto sotto il percorso
        if (heaven) for (int z = z0; z < z1; z++) for (int side = -1; side <= 1; side += 2) {
            int h = vis(w, side < 0 ? 0 : W - 1, z);
            if (h == World3D.PIT || h < 1 || h >= 90) continue;
            MeshBuilder g = mb(K_FOREST, z);
            for (int i = 0; i < 4; i++) {
                float za = z + i * 0.25f, zb = za + 0.25f, x0 = side * (HALF + 0.01f), x1 = side * (HALF - 0.55f), ya = seamY(w, side, z, i * 0.25f), yb = seamY(w, side, z, i * 0.25f + 0.25f), la = Math.min(ya, h - 0.14f), lb = Math.min(yb, h - 0.14f);
                float[][] q = {{x0, ya, za}, {x0, yb, zb}, {x1, lb, zb}, {x1, la, za}, {x1, la - 1.2f, za}, {x1, lb - 1.2f, zb}, {x0, ya - 1.3f, za}, {x0, yb - 1.3f, zb}};
                for (int k : i == 0 ? new int[] {0, 1, 2, 0, 2, 3, 3, 2, 5, 3, 5, 4, 0, 3, 4, 0, 4, 6} : i == 3 ? new int[] {0, 1, 2, 0, 2, 3, 3, 2, 5, 3, 5, 4, 1, 2, 5, 1, 5, 7} : new int[] {0, 1, 2, 0, 2, 3, 3, 2, 5, 3, 5, 4}) {
                    lightAt(q[k][0], q[k][2], 1f);
                    if (w.sheer) { g.colorf(lt[0] * 0.8f * Wood.rock[0], lt[1] * 0.8f * Wood.rock[1], lt[2] * 0.8f * Wood.rock[2]); if (Math.abs(yb - ya) > 0.5f) { g.vert(q[k][0], q[k][1], q[k][2], 0, 0.25f, -0.97f, q[k][0] * 0.4f, q[k][1] * 0.4f); continue; } }      // ripida come una parete: roccia vista di fronte
                    else g.colorf(lt[0] * 0.8f, lt[1] * 0.8f, lt[2] * 0.8f);
                    g.vert(q[k][0], q[k][1], q[k][2], 0, 1, 0, q[k][2] * 0.4f, q[k][0] * 0.4f);
                }
            }
        }

        // negli angoli tra la parete del sentiero che guarda un vuoto e il fianco: dietro alle due superfici, un tramezzo di roccia in ombra,
        // tutto dentro la montagna, così dalle rientranze non si vede dall'altra parte
        if (heaven) for (int z = Math.max(1, z0); z < z1; z++) for (int side = -1; side <= 1; side += 2) for (int e = 0; e < 2; e++) {
            int c = side < 0 ? 0 : W - 1, h = vis(w, c, z);
            if (h == World3D.PIT || h >= 90 || vis(w, c, e == 0 ? z - 1 : z + 1) != World3D.PIT) continue;
            MeshBuilder g = mb(K_FOREST, z);
            float zz = z + (e == 0 ? 0.24f : 0.76f);
            final int n = 14;
            for (int i = 0; i < n; i++) {
                float[] t = new float[2], xs = new float[2];
                for (int q = 0; q < 2; q++) { float d = -0.8f + 1.5f * (i + q) / n; xs[q] = side * (HALF + d); t[q] = d <= 0f ? h - 0.45f : Math.min(h - 0.45f, groundAt(xs[q], zz) - 0.12f); }
                if (t[0] < -15f && t[1] < -15f) continue;
                for (int k : new int[] {0, 1, 3, 0, 3, 2}) {
                    lightAt(xs[k & 1], zz, 1f);
                    g.colorf(lt[0] * 0.45f, lt[1] * 0.45f, lt[2] * 0.45f);
                    g.vert(xs[k & 1], k < 2 ? t[k] : -16f, zz, 0, 0.1f, e == 0 ? -1f : 1f, 0, 0);
                }
            }
        }

        earth.seams(w);
        if (w.loading < 1f) w.loading = 0.35f;
        atmos.lamps.clear();
        hot.clear();
        atmos.build(w, z0, z1);
        buildTrees();
        if (heaven) { ridge.build(w, z0, z1); crag.bridges(w); skyDecor.build(w); skyFx.rubble(w); if (w.alp > 0) { alpsArt = new AlpsArt(this); alpsArt.build(w); } }
        else if (dry != 0) buildDry(w, z0, z1);
        else {
            buildUndergrowth(w, z0, z1);
            decor.build(w, z0, z1);
        }
        if (dry == 0 && !heaven) buildRays(z0, z1);
        if (!w.carts.isEmpty() && dry != 24 && !Levels3W.isRun(w.levelNo)) buildRails(w, z0, z1, new Random(77));     // varianti della miniera nei temi principali (nelle corse a piedi niente binari)     // varianti della miniera nei temi principali
        buildCaves(w);
        buildObjects();
        shadePitFaces(w);
        shadeCaves();

        if (w.loading < 1f) w.loading = 0.5f;
        // ---- da builder a mesh, con materiale
        land = new Mesh[K_N][nChunks];
        freed = new boolean[nChunks];
        anyFreed = false;
        for (int k = 0; k < K_N; k++) {
            for (int c = 0; c < nChunks; c++) {
                if (mbs[k][c] == null) continue;
                boolean steep = heaven && !w.eden && (k == K_BANK && (!w.wood || w.alp > 0) || k == K_FOREST);
                boolean vapor = w.eden && (k == K_GRASS || k == K_BANK || k == K_FOREST);
                if (steep || vapor) mbs[k][c].worldUV();
                Mesh mesh = mbs[k][c].build(k == K_TRAIL ? Img.R3_TRAIL : k == K_FROND ? w.wood ? w.land > 0 ? Img.R3J_FROND : w.alp == 2 ? Img.R3B_BRANCH : Img.R3_BRANCH : Img.R3J_FROND : k < ktex.length ? ktex[k] : -1, k == K_RAY || k == K_TRAIL, true);
                mbs[k][c] = null;                       // il builder non serve più: la memoria si libera subito, non a fine costruzione
                mesh.releasable = true;
                if (w.snow != null) mesh.snow = nodes(w.snow, zBase + (c + 0.5f) * CH);
                if (k == K_CROWN || k == K_TUFT || k == K_FERN || k == K_FLOWER || k == K_FIR || k == K_FROND) mesh.cutout = true;
                if (k == K_GRASS || k == K_DIRT || k == K_BANK || k == K_TUFT || k == K_FLOWER || k == K_RAY || k == K_TRAIL || k == K_GLOW) mesh.castShadow = false;
                switch (k) {
                    case K_GRASS: case K_BANK: mesh.spec = 0.05f; mesh.shine = 10f; break;
                    case K_STONE: case K_ROCK: mesh.spec = 0.07f; mesh.shine = 14f; break;
                    case K_PROP: mesh.spec = 0.12f; mesh.shine = 22f; break;
                    case K_GLOW: mesh.spec = 0.9f; mesh.shine = 50f; break;
                    // il fogliame si vede da entrambi i lati: niente riflesso, che sul rovescio lo farebbe apparire grigio
                    default: break;
                }
                if (w.wood && k == K_GLOW) { mesh.spec = 0.06f; mesh.shine = 14f; mesh.castShadow = true; }
                if (steep) { mesh.spec = 0.05f; mesh.shine = Ridge.TRIPLANAR; }
                if (vapor) { mesh.spec = k == K_GRASS ? 0.5f : 1f; mesh.shine = Eden.VAPOR; }
                if (w.eden) { if (k == K_STONE || k == K_ROCK) { mesh.spec = 0.30f; mesh.shine = 34f; } else if (k == K_DIRT) { mesh.spec = 0.95f; mesh.shine = 26f; } }
                land[k][c] = mesh;
            }
        }
        mbs = null;
        if (standing != null) System.arraycopy(standing, 0, w.height, 0, standing.length);
        buildBreakables(w);
        earth.models(w);
    }

    /**
     * Casella della rampa del tempio: lastricato inclinato in quattro lastre (leggermente diverse di tono, con le fughe), fianchi di
     * pietra sui bordi del sentiero e sopra le buche.
     */
    private void rampCell(World3D w, int x, int z, float fx) {
        MeshBuilder s = mb(K_STONE, z);
        float y0 = w.rampY(z), y1 = w.rampY(z + 1), slope = y1 - y0;
        float ny = 1f / (float) Math.sqrt(1 + slope * slope), nz = -slope * ny;
        for (int sx = 0; sx < 2; sx++) for (int sz = 0; sz < 2; sz++) {
            float ax = fx + sx * 0.5f + 0.02f, bx = fx + sx * 0.5f + 0.48f, az = z + sz * 0.5f + 0.02f, bz = z + sz * 0.5f + 0.48f;
            float ya = w.rampY(az), yb = w.rampY(bz), t = 0.9f + 0.14f * hash(x * 2 + sx, z * 2 + sz, 5);
            s.colorf(t, t * 0.98f, t * 0.94f);
            s.quad(ax, ya + 0.02f, az, bx, ya + 0.02f, az, bx, yb + 0.02f, bz, ax, yb + 0.02f, bz, 0, ny, nz, ax * 0.5f, az * 0.5f, bx * 0.5f, bz * 0.5f);
        }
        s.colorf(0.45f, 0.42f, 0.38f);                                       // fughe: il letto di malta sotto le lastre
        s.quad(fx, y0, z, fx + 1, y0, z, fx + 1, y1, z + 1, fx, y1, z + 1, 0, ny, nz, 0, 0, 0.5f, 0.5f);
        s.colorf(0.85f, 0.82f, 0.78f);
        if (x == 0) s.quad(fx, -0.6f, z + 1, fx, -0.6f, z, fx, y0, z, fx, y1, z + 1, -1, 0, 0, z * 0.5f, -0.3f, (z + 1) * 0.5f, y1 * 0.5f);
        if (x == W - 1) s.quad(fx + 1, -0.6f, z, fx + 1, -0.6f, z + 1, fx + 1, y1, z + 1, fx + 1, y0, z, 1, 0, 0, z * 0.5f, -0.3f, (z + 1) * 0.5f, y1 * 0.5f);
        if (z > 0 && vis(w, x, z - 1) == World3D.PIT) s.quad(fx, -3f, z, fx + 1, -3f, z, fx + 1, y0, z, fx, y0, z, 0, 0, -1, fx * 0.5f, -1.5f, (fx + 1) * 0.5f, y0 * 0.5f);
        if (vis(w, x, z + 1) == World3D.PIT) s.quad(fx + 1, -3f, z + 1, fx, -3f, z + 1, fx, y1, z + 1, fx + 1, y1, z + 1, 0, 0, 1, fx * 0.5f, -1.5f, (fx + 1) * 0.5f, y1 * 0.5f);
    }

    private Mesh[] breakCols;
    private Mesh debrisMesh;

    /** Colonne di pietra del tempio alte 1..6 blocchi (per le caselle abbattibili) e il frammento di pietra dei detriti. */
    private void buildBreakables(World3D w) {
        breakCols = null; debrisMesh = null;
        if (w.breakH == null) return;
        int tex = ktex.length > K_STONE ? ktex[K_STONE] : -1;
        breakCols = new Mesh[7];
        for (int h = 1; h <= 6; h++) {
            MeshBuilder s = new MeshBuilder();
            for (int k = 0; k < h; k++) {
                s.colorf(0.96f + 0.08f * hash(h, k, 3), 0.96f + 0.06f * hash(h, k, 9), 0.96f);
                int mk = s.mark();
                s.roundBox(0, k + 0.5f, 0, 0.98f, 0.98f, 0.98f, 0.3f, 63 & ~8, 2);
                s.rough(mk, 0.17f, 1.3f, 5 + k);
                s.colorf(0.58f, 0.55f, 0.5f);
                s.box(0, k + 0.5f, 0, 0.8f, 0.8f, 0.8f);
            }
            breakCols[h] = s.build(tex, false, true);
            breakCols[h].spec = 0.07f; breakCols[h].shine = 14f;
        }
        MeshBuilder d = new MeshBuilder();
        d.colorf(0.92f, 0.9f, 0.86f);
        int mk = d.mark();
        d.roundBox(0, 0, 0, 1f, 0.8f, 0.9f, 0.18f, 63, 1);
        d.rough(mk, 0.12f, 2.5f, 11);
        debrisMesh = d.build(tex, false, true);
        debrisMesh.spec = 0.07f; debrisMesh.shine = 14f;
    }

    /** Colonne ancora in piedi e detriti che volano quando il masso le travolge. */
    private void drawBreakables(World3D w, Gfx3D g) {
        if (breakCols == null) return;
        int z0 = Math.max(0, (int) nearZ - 1), z1 = Math.min(w.length - 1, (int) farZ + 1);
        for (int z = z0; z <= z1; z++) for (int x = 0; x < W; x++) {
            int i = z * W + x;
            if (w.breakH[i] == 0) continue;
            int f = w.breakFloor[i], h = w.height[i] - f;
            if (h <= 0) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, x - HALF + 0.5f, f, z + 0.5f);
            g.draw(breakCols[Math.min(6, h)], m, 1, 1, 1, 1, 0);
        }
        for (float[] d : w.debris) {
            Mat4.setIdentity(m);
            Mat4.translate(m, d[0], d[1], d[2]);
            Mat4.rotateY(m, d[6] * 0.7f);
            Mat4.rotateX(m, d[6]);
            float sc = d[9] * Math.min(1f, d[8] * 2f);
            Mat4.scale(m, sc, sc, sc);
            g.draw(debrisMesh, m, 1, 1, 1, 1, 0);
        }
    }

    /** Tratto di sentiero battuto sopra una casella di prato: quattro strisce per lato, appoggiate al terreno. */
    private void trailCell(World3D w, int x, int z, int h) {
        if (heaven && !lvl.wood || dry != 0) return;
        float fx = x - HALF;
        MeshBuilder t = mb(K_TRAIL, z);
        float[] tint = spring ? new float[] {1.0f, 0.97f, 0.9f} : fire ? new float[] {0.75f, 0.6f, 0.5f} : aurora ? new float[] {1.25f, 1.7f, 2.75f} : autumn ? new float[] {0.92f, 0.82f, 0.74f} : new float[] {1f, 0.96f, 0.9f};
        if (lvl.land > 0) tint = new float[] {1.10f, 1.14f, 1.08f};           // sulla sabbia la pista è sabbia battuta, non terra
        int[] order = {0, 1, 2, 0, 2, 3};
        for (int sz = 0; sz < 2; sz++) {
            float za = z + sz * 0.5f, zb = za + 0.5f;
            float ca = trailX(za), cb = trailX(zb);
            for (int k = 0; k < 4; k++) {
                float u0 = k / 4f, u1 = (k + 1) / 4f;
                float xa0 = ca + (u0 * 2 - 1) * TRAIL_HW, xa1 = ca + (u1 * 2 - 1) * TRAIL_HW, xb0 = cb + (u0 * 2 - 1) * TRAIL_HW, xb1 = cb + (u1 * 2 - 1) * TRAIL_HW;
                float lo = Math.max(fx, Math.min(xa0, xb0)), hi = Math.min(fx + 1, Math.max(xa1, xb1));
                if (hi <= lo) continue;
                // ritaglio sulla casella: i vertici restano dentro [fx, fx+1]
                float[][] c = {{Math.max(fx, Math.min(fx + 1, xa0)), za, 0}, {Math.max(fx, Math.min(fx + 1, xa1)), za, 0},
                        {Math.max(fx, Math.min(fx + 1, xb1)), zb, 0}, {Math.max(fx, Math.min(fx + 1, xb0)), zb, 0}};
                c[0][2] = (c[0][0] - ca) / (2 * TRAIL_HW) + 0.5f; c[1][2] = (c[1][0] - ca) / (2 * TRAIL_HW) + 0.5f;
                c[2][2] = (c[2][0] - cb) / (2 * TRAIL_HW) + 0.5f; c[3][2] = (c[3][0] - cb) / (2 * TRAIL_HW) + 0.5f;
                boolean overVoid = false;
                for (float[] cc : c) if (edgeField(cc[0], cc[1]) < 0.08f) overVoid = true;
                if (overVoid) continue;                                 // il sentiero si ferma prima del bordo frastagliato
                for (int q : order) {
                    float px = c[q][0], pz = c[q][1];
                    lightAt(px, pz, 1f);
                    float ao = h > 0 ? 1f : aoAt(w, px, pz);
                    t.colorf(lt[0] * tint[0] * ao, lt[1] * tint[1] * ao, lt[2] * tint[2] * ao);
                    t.vert(px, w.earthAt(x, z) ? (w.isRamp(x, z) ? w.rampY(pz) : h) + bumpAt(px, pz) + 0.03f : h == 0 ? groundAt(px, pz) + 0.03f : h + 0.05f, pz, 0, 1, 0, c[q][2], pz * 0.5f);
                }
            }
        }
    }

    /**
     * Giunti delle pietre del labirinto, leggeri: al posto del nucleo e dei giunti a blocchetti (una sessantina di triangoli a pietra)
     * una lastra scura appena dietro ogni faccia scoperta, larga quanto la casella. Le lastre delle pietre vicine combaciano, così tra
     * una pietra smussata e l'altra si vede il giunto e non attraverso. faces: come roundBox (0 +x, 1 -x, 2 +y, 4 +z, 5 -z).
     */
    private static void mortar(MeshBuilder s, float fx, int k, int z, int faces) {
        float in = 0.1f;
        if ((faces & 1) != 0) s.quad(fx + 1 - in, k, z, fx + 1 - in, k, z + 1, fx + 1 - in, k + 1, z + 1, fx + 1 - in, k + 1, z, 1, 0, 0, 0, 0, 1, 1);
        if ((faces & 2) != 0) s.quad(fx + in, k, z + 1, fx + in, k, z, fx + in, k + 1, z, fx + in, k + 1, z + 1, -1, 0, 0, 0, 0, 1, 1);
        if ((faces & 4) != 0) s.quad(fx, k + 1 - in, z, fx + 1, k + 1 - in, z, fx + 1, k + 1 - in, z + 1, fx, k + 1 - in, z + 1, 0, 1, 0, 0, 0, 1, 1);
        if ((faces & 16) != 0) s.quad(fx + 1, k, z + 1 - in, fx, k, z + 1 - in, fx, k + 1, z + 1 - in, fx + 1, k + 1, z + 1 - in, 0, 0, 1, 0, 0, 1, 1);
        if ((faces & 32) != 0) s.quad(fx, k, z + in, fx + 1, k, z + in, fx + 1, k + 1, z + in, fx, k + 1, z + in, 0, 0, -1, 0, 0, 1, 1);
    }

    /** Nel cielo il sentiero è una lastra di nuvola sospesa: ciuffi sotto ai bordi, un orlo soffice sopra e, molto in basso, qualche nuvola lontana per dare l'altezza. */
    /**
     * Labirinto: i corridoi sui bordi hanno anche loro un muro dalla parte del bosco (fuori dalla griglia), alto quanto quelli
     * interni, con le stesse pietre sbozzate: da fuori il labirinto è un blocco chiuso, dentro i corridoi sono tutti uguali.
     */
    private void buildMazeSides(World3D w) {
        for (float[] m : w.mazes) {
            for (int z = (int) m[0]; z < (int) m[1]; z++) {
                MeshBuilder s = mb(K_STONE, z);
                for (int side = -1; side <= W; side += W + 1) {
                    float fx = side - HALF;
                    for (int k = 0; k < Levels3C.MAZE_H; k++) {
                        s.colorf(0.96f + 0.08f * hash(side + 9, z, k), 0.96f + 0.06f * hash(side + 9, z, k + 7), 0.96f);
                        int faces = 63 & ~8;
                        if (k + 1 < Levels3C.MAZE_H) faces &= ~4;
                        if (z > (int) m[0]) faces &= ~32;
                        if (z + 1 < (int) m[1]) faces &= ~16;
                        int mk = s.mark();
                        s.roundBox(fx + 0.5f, k + 0.5f, z + 0.5f, 0.98f, 0.98f, 0.98f, 0.3f, faces, 1);
                        s.rough(mk, 0.17f, 1.3f, 5);
                        s.colorf(0.58f, 0.55f, 0.5f);
                        mortar(s, fx, k, z, faces | (side < 0 ? 1 : 2));       // verso il sentiero si salda al muro d'ingresso e d'uscita
                    }
                }
            }
        }
    }

    /**
     * Gemma tagliata: corona a gradini (tavola piatta in cima, faccette a otto lati) e padiglione lungo che finisce a punta, ogni faccetta
     * piatta con la sua tinta (dall'acqua chiara al verde-azzurro profondo), più un cuore luminoso dentro che si vede tra le faccette.
     */
    static Mesh buildGem() {
        MeshBuilder b = new MeshBuilder();
        final int N = 6;
        float[][] ring = {{0.0f, 0.38f, 0.05f}, {0.0f, 0.24f, 0.16f}, {0.0f, 0.06f, 0.21f}, {0.0f, -0.12f, 0.15f}, {0.0f, -0.38f, 0.0f}};   // (_, y, raggio)
        float[][] base = {{0.55f, 0.98f, 0.95f}, {0.28f, 0.86f, 0.84f}, {0.12f, 0.66f, 0.7f}, {0.05f, 0.42f, 0.52f}};
        for (int r = 0; r + 1 < ring.length; r++) for (int k = 0; k < N; k++) {
            float tw = (r & 1) * 0.5f;                                              // le faccette di un giro sfalsate rispetto a quello dopo
            float a0 = (k + tw) * 6.2832f / N, a1 = (k + 1 + tw) * 6.2832f / N, b0 = (k + tw - 0.5f) * 6.2832f / N, b1 = (k + tw + 0.5f) * 6.2832f / N;      // ogni giro è sfalsato di mezzo passo: triangoli alternati, senza fessure
            float y0 = ring[r][1], r0 = ring[r][2], y1 = ring[r + 1][1], r1 = ring[r + 1][2];
            float[] p0 = {(float) Math.cos(a0) * r0, y0, (float) Math.sin(a0) * r0}, p1 = {(float) Math.cos(a1) * r0, y0, (float) Math.sin(a1) * r0};
            float[] q0 = {(float) Math.cos(b0) * r1, y1, (float) Math.sin(b0) * r1}, q1 = {(float) Math.cos(b1) * r1, y1, (float) Math.sin(b1) * r1};
            float[] c = base[Math.min(base.length - 1, r)];
            float var = 0.68f + 0.62f * (((k * 7 + r * 3) % 5) / 4f);                 // ogni faccetta riflette diversamente
            facet(b, p0, p1, q1, c, var);
            if (r1 > 0.001f) facet(b, p0, q1, q0, c, var * 0.8f);
        }
        // tavola piatta in cima
        for (int k = 0; k < N; k++) {
            float a0 = k * 6.2832f / N, a1 = (k + 1) * 6.2832f / N, rr = ring[0][2], y = ring[0][1];
            facet(b, new float[] {0, y, 0}, new float[] {(float) Math.cos(a1) * rr, y, (float) Math.sin(a1) * rr}, new float[] {(float) Math.cos(a0) * rr, y, (float) Math.sin(a0) * rr},
                    new float[] {0.75f, 1f, 1f}, 1f);
        }
        Mesh m = b.build(-1, false, true);
        m.spec = 1.0f; m.shine = GlShaders.CRYSTAL;
        return m;
    }

    /** Un triangolo piatto con la normale della faccia e la tinta c * k. */
    private static void facet(MeshBuilder b, float[] p, float[] q, float[] r, float[] c, float k) {
        float ux = q[0] - p[0], uy = q[1] - p[1], uz = q[2] - p[2], vx = r[0] - p[0], vy = r[1] - p[1], vz = r[2] - p[2];
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (nl < 1e-8f) return;
        nx /= nl; ny /= nl; nz /= nl;
        float cx = (p[0] + q[0] + r[0]) / 3f, cz = (p[2] + q[2] + r[2]) / 3f;
        if (nx * cx + nz * cz < 0 && Math.abs(ny) < 0.99f) { nx = -nx; ny = -ny; nz = -nz; }      // normale verso fuori
        b.colorf(Math.min(1f, c[0] * k), Math.min(1f, c[1] * k), Math.min(1f, c[2] * k));
        b.vert(p[0], p[1], p[2], nx, ny, nz, 0, 0);
        b.vert(q[0], q[1], q[2], nx, ny, nz, 1, 0);
        b.vert(r[0], r[1], r[2], nx, ny, nz, 0, 1);
    }

    /**
     * Cumulo: n batuffoli sferici accavallati (uno grande al centro, gli altri attorno e più in alto), colorati vertice per vertice come
     * una nuvola vera: sommità calde e luminose, fianchi azzurrini, base piatta grigio-azzurra in ombra. lt = luce del posto (null = piena).
     */
    static void cloudCluster(MeshBuilder p, float cx, float cy, float cz, float rx, float ry, float rz, int n, Random r, float[] lt) {
        java.util.ArrayList<float[]> s = new java.util.ArrayList<float[]>();
        cloudSpecs(s, cx, cy, cz, rx, ry, rz, n, r, lt);
        if (!p.discard) for (int i = 0; i < s.size(); i++) puff(p, s.get(i), s, i, false);
    }

    // un batuffolo: centro, raggi, quota della pancia piatta, luce, direzione in cui spunta dal batuffolo padre (0 = nessuna), risoluzione minima
    private static final int PF_X = 0, PF_Y = 1, PF_Z = 2, PF_RX = 3, PF_RY = 4, PF_RZ = 5, PF_BASE = 6, PF_LR = 7, PF_DX = 10, PF_SEG = 13;

    /** I batuffoli di un cumulo (vedi cloudCluster), aggiunti a out senza disegnarli. */
    static void cloudSpecs(java.util.List<float[]> out, float cx, float cy, float cz, float rx, float ry, float rz, int n, Random r, float[] lt) {
        float lr = lt == null ? 1f : lt[0] * 1.1f, lg = lt == null ? 1f : lt[1] * 1.1f, lb = lt == null ? 1f : lt[2] * 1.1f;
        for (int k = 0; k < n; k++) {
            float a = r.nextFloat() * 6.283f, d = k == 0 ? 0f : 0.45f + 0.35f * r.nextFloat(), s = k == 0 ? 1f : 0.45f + 0.35f * r.nextFloat();
            float bx = cx + (float) Math.cos(a) * d * rx, bz = cz + (float) Math.sin(a) * d * rz, by = cy + (k == 0 ? 0f : (0.1f + 0.35f * r.nextFloat()) * ry);
            float prx = rx * s, pry = ry * s * 1.15f, prz = rz * s, base = cy - ry * 0.55f;
            out.add(new float[] {bx, by, bz, prx, pry, prz, base, lr, lg, lb, 0, 0, 0, n == 3 ? 10 : 13});
            // bolle secondarie sulla parte alta: il "cavolfiore" del cumulo, con le pieghe in ombra dove si attaccano
            int nb = n == 1 ? 5 : n == 3 ? 1 : 2;
            for (int q = 0; q < nb; q++) {
                float ba = r.nextFloat() * 6.283f, bny = 0.25f + 0.6f * r.nextFloat(), bh = (float) Math.sqrt(1f - bny * bny);
                float dx = (float) Math.cos(ba) * bh, dz = (float) Math.sin(ba) * bh, ss = 0.34f + 0.16f * r.nextFloat();
                out.add(new float[] {bx + dx * prx * 0.8f, by + bny * pry * 0.8f, bz + dz * prz * 0.8f, prx * ss, pry * ss * 1.05f, prz * ss, base, lr, lg, lb,
                        dx, bny, dz, 9});
            }
        }
    }

    /** Il punto v (x, y, z) è sicuramente dentro il batuffolo o (lim2 = quadrato del limite, vedi puff)? */
    private static boolean inside(float[] v, float[] o, float lim2) {
        if (v[1] < o[PF_BASE] + 0.1f * o[PF_RY]) return false;
        float ux = (v[0] - o[PF_X]) / o[PF_RX], uy = (v[1] - o[PF_Y]) / o[PF_RY], uz = (v[2] - o[PF_Z]) / o[PF_RZ];
        return ux * ux + uy * uy + uz * uz < lim2;
    }

    private static void puff(MeshBuilder p, float[] f, java.util.List<float[]> all, int self, boolean fromAbove) {
        puff(p, f, all, self, null, fromAbove);
    }

    /**
     * Un batuffolo di cumulo dal vero: sfera deformata a "cavolfiore" (tre ottave di rumore a bolle, creste tonde e pieghe strette),
     * le pieghe più scure come succede nelle nuvole vere (luce che non entra), sommità calde e luminose, fianchi in ombra grigio-azzurri,
     * pancia piatta sotto la quota base. La risoluzione cresce con la grandezza, così le nuvole lontane e grandi restano piene di dettaglio.
     * Dei triangoli si tengono solo quelli che si possono vedere: non quelli chiusi dentro un altro batuffolo di all (ord = all in
     * ordine di z, o null per guardarli tutti), né, se la nuvola si vede solo dall'alto (fromAbove), quelli della pancia piatta.
     */
    private static void puff(MeshBuilder p, float[] f, java.util.List<float[]> all, int self, int[] ord, boolean fromAbove) {
        float cx = f[PF_X], cy = f[PF_Y], cz = f[PF_Z], rx = f[PF_RX], ry = f[PF_RY], rz = f[PF_RZ], base = f[PF_BASE];
        float lr = f[PF_LR], lg = f[PF_LR + 1], lb = f[PF_LR + 2];
        float[] dir = f[PF_DX] == 0 && f[PF_DX + 1] == 0 && f[PF_DX + 2] == 0 ? null : new float[] {f[PF_DX], f[PF_DX + 1], f[PF_DX + 2]};
        int minSeg = (int) f[PF_SEG];
        float R = Math.max(rx, Math.max(ry, rz));
        final int SEG = Math.max(minSeg, Math.min(18, Math.round(8f + R * 4f))), RING = Math.max(6, SEG * 3 / 5);
        int seed = (int) (cx * 13.1f + cz * 7.3f) & 1023;
        float f1 = 1.7f / R, f2 = 4.1f / R, f3 = 9.5f / R;
        float[][][] P = new float[RING + 1][SEG + 1][];
        for (int i = 0; i <= RING; i++) for (int j = 0; j <= SEG; j++) {
            double th = Math.PI * i / RING, ph = 2 * Math.PI * (j % SEG) / SEG;
            float nx = (float) (Math.sin(th) * Math.cos(ph)), ny = (float) Math.cos(th), nz = (float) (Math.sin(th) * Math.sin(ph));
            float wx = cx + nx * rx, wy = cy + ny * ry, wz = cz + nz * rz;
            float b1 = Math.abs(2f * MeshBuilder.noise3(wx * f1, wy * f1, wz * f1, seed) - 1f);
            float b2 = Math.abs(2f * MeshBuilder.noise3(wx * f2, wy * f2, wz * f2, seed + 7) - 1f);
            float b3 = Math.abs(2f * MeshBuilder.noise3(wx * f3, wy * f3, wz * f3, seed + 13) - 1f);
            float bump = 0.55f * b1 + 0.3f * b2 + 0.15f * b3;                        // 0 = piega, 1 = cresta
            float up = 0.45f + 0.55f * Math.max(0f, ny);                               // sotto la pancia resta liscia
            float d = 1f + (bump - 0.4f) * 0.3f * up;
            float x = cx + nx * rx * d, y = cy + ny * ry * d, z = cz + nz * rz * d;
            boolean flat = y <= base;
            if (flat) y = base;
            P[i][j] = new float[] {x, y, z, nx, ny, nz, bump, flat ? 1 : 0};
        }
        // i punti chiusi dentro un altro batuffolo. I vertici di un batuffolo non scendono mai sotto l'88% dei suoi raggi (la
        // deformazione va da 0,88 a 1,18), le sue facce piatte tagliano un po' più dentro (tanto più quanto sono grandi): un
        // punto entro quel limite, e un po' sopra la pancia piatta, è nascosto di sicuro. Un triangolo con i tre vertici
        // nascosti nello stesso batuffolo è tutto dentro (il limite è un ellissoide, convesso) e non si disegna.
        int[][] hid = new int[RING + 1][SEG + 1];                                     // indice in occ del batuffolo che lo copre, -1 = nessuno
        for (int[] row : hid) java.util.Arrays.fill(row, -1);
        float[][] occ = null;
        float[] lim2 = null;
        if (all != null && all.size() > 1) {
            int a0 = 0, a1 = all.size();
            if (ord != null) {                                                        // solo quelli con la z abbastanza vicina
                float reach = R * 1.2f + 4f;
                int lo = 0, hi = ord.length;
                while (lo < hi) { int m = (lo + hi) >>> 1; if (all.get(ord[m])[PF_Z] < cz - reach) lo = m + 1; else hi = m; }
                a0 = lo;
                lo = a0; hi = ord.length;
                while (lo < hi) { int m = (lo + hi) >>> 1; if (all.get(ord[m])[PF_Z] <= cz + reach) lo = m + 1; else hi = m; }
                a1 = lo;
            }
            occ = new float[a1 - a0][];
            lim2 = new float[a1 - a0];
            int no = 0;
            for (int k = a0; k < a1; k++) {
                int idx = ord != null ? ord[k] : k;
                if (idx == self) continue;
                float[] o = all.get(idx);
                float oR = Math.max(o[PF_RX], Math.max(o[PF_RY], o[PF_RZ]));
                float dx = o[PF_X] - cx, dy = o[PF_Y] - cy, dz = o[PF_Z] - cz, lim = R * 1.2f + oR;
                if (dx * dx + dy * dy + dz * dz >= lim * lim) continue;              // troppo lontano per coprirne un pezzo
                int oSeg = Math.max((int) o[PF_SEG], Math.min(18, Math.round(8f + oR * 4f))), oRing = Math.max(6, oSeg * 3 / 5);
                double half = 0.5 * Math.hypot(Math.PI / oRing, 2 * Math.PI / oSeg);   // mezza diagonale di una faccia, in angolo
                float kk = (float) (0.88 * Math.cos(half)) - 0.02f;
                lim2[no] = kk * kk;
                occ[no++] = o;
            }
            for (int i = 0; i <= RING && no > 0; i++) for (int j = 0; j <= SEG; j++) {
                float[] v = P[i][j];
                for (int k = 0; k < no; k++) if (inside(v, occ[k], lim2[k])) { hid[i][j] = k; break; }
            }
        }
        // normali dalla superficie deformata (differenze sul reticolo), con il verso verso fuori
        float[][][] N = new float[RING + 1][SEG + 1][];
        for (int i = 0; i <= RING; i++) for (int j = 0; j <= SEG; j++) {
            float[] v = P[i][j];
            if (i == 0 || i == RING || v[7] > 0) { N[i][j] = v[7] > 0 ? new float[] {0, -1, 0} : new float[] {v[3], v[4], v[5]}; continue; }
            float[] a = P[i + 1][j], b = P[i - 1][j], c = P[i][(j + 1) % SEG], e = P[i][(j + SEG - 1) % SEG];
            float ux = a[0] - b[0], uy = a[1] - b[1], uz = a[2] - b[2], vx = c[0] - e[0], vy = c[1] - e[1], vz = c[2] - e[2];
            float qx = uy * vz - uz * vy, qy = uz * vx - ux * vz, qz = ux * vy - uy * vx, l = (float) Math.sqrt(qx * qx + qy * qy + qz * qz);
            if (l < 1e-9f) { N[i][j] = new float[] {v[3], v[4], v[5]}; continue; }
            qx /= l; qy /= l; qz /= l;
            if (qx * v[3] + qy * v[4] + qz * v[5] < 0) { qx = -qx; qy = -qy; qz = -qz; }
            N[i][j] = new float[] {qx, qy, qz};
        }
        float[][][] C = new float[RING + 1][SEG + 1][];
        for (int i = 0; i <= RING; i++) for (int j = 0; j <= SEG; j++) {
            float[] v = P[i][j], n = N[i][j];
            float sun = Math.max(0f, n[0] * -0.35f + n[1] * 0.8f + n[2] * -0.3f), top = 0.5f + 0.5f * v[4];
            float ao = 0.62f + 0.38f * Math.min(1f, v[6] * 1.5f);                     // le pieghe del cavolfiore in ombra
            if (dir != null) ao *= 0.5f + 0.5f * sm((v[3] * dir[0] + v[4] * dir[1] + v[5] * dir[2] + 0.5f) / 1.1f);   // dove la bolla si attacca
            float k = Math.min(1f, 0.3f * top + 0.85f * sun) * ao;
            float cr = 0.4f + 0.66f * k, cg = 0.47f + 0.58f * k, cb = 0.66f + 0.38f * k;   // dall'ombra grigio-azzurra al bianco caldo
            if (v[7] > 0) { cr = 0.56f; cg = 0.62f; cb = 0.76f; }
            C[i][j] = new float[] {Math.min(1.05f, cr) * lr, Math.min(1.05f, cg) * lg, Math.min(1.05f, cb) * lb};
        }
        int[][][] tri = {{{0, 0}, {1, 0}, {1, 1}}, {{0, 0}, {1, 1}, {0, 1}}};
        for (int i = 0; i < RING; i++) for (int j = 0; j < SEG; j++) for (int t = 0; t < 2; t++) {
            if (i == 0 && t == 1 || i == RING - 1 && t == 0) continue;              // ai poli due vertici coincidono: triangolo nullo
            int[][] q = tri[t];
            float[] v0 = P[i + q[0][0]][j + q[0][1]], v1 = P[i + q[1][0]][j + q[1][1]], v2 = P[i + q[2][0]][j + q[2][1]];
            if (fromAbove && v0[7] > 0 && v1[7] > 0 && v2[7] > 0) continue;            // pancia piatta, rivolta in basso
            boolean covered = false;
            for (int[] e : q) {                                                        // tutto dentro uno stesso batuffolo?
                int k = hid[i + e[0]][j + e[1]];
                if (k < 0) { covered = false; break; }
                if (!covered && inside(v0, occ[k], lim2[k]) && inside(v1, occ[k], lim2[k]) && inside(v2, occ[k], lim2[k])) covered = true;
            }
            if (covered) continue;
            for (int[] e : q) {
                int ii = i + e[0], jj = j + e[1];
                float[] v = P[ii][jj], n = N[ii][jj], c = C[ii][jj];
                p.colorf(c[0], c[1], c[2]);
                p.vert(v[0], v[1], v[2], n[0], n[1], n[2], 0, 0);
            }
        }
    }

    /** In cima ai massi del percorso: neve nel livello dell'aurora, altrimenti ciuffi d'erba corta e muschio. */
    private void blockTop(World3D w, int x, int z, int h) {
        float fx = x - HALF;
        Random r = new Random(x * 131 + z * 17);
        if (heaven) {                                                      // lastricato antico: lastre consumate, ognuna un po' fuori quota
            MeshBuilder p = mb(K_STONE, z);
            lightAt(fx + 0.5f, z + 0.5f, 1f);
            float t = 0.92f + 0.2f * r.nextFloat();
            p.colorf(lt[0] * t, lt[1] * t, lt[2] * t);
            int mk = p.mark();
            int faces = 4;                                                  // sotto poggia; di lato solo dove il vicino è più basso
            if (x + 1 >= W || vis(w, x + 1, z) < h) faces |= 1;
            if (x == 0 || vis(w, x - 1, z) < h) faces |= 2;
            if (vis(w, x, z + 1) < h) faces |= 16;
            if (z == 0 || vis(w, x, z - 1) < h) faces |= 32;
            p.roundBox(fx + 0.5f, h + 0.012f * r.nextFloat(), z + 0.5f, 1.0f, 0.14f, 1.0f, 0.045f, faces, 1);
            if (lvl.eden) {                                                  // marmo lucido, e sull'orlo una fascia d'oro
                p.rough(mk, 0.003f, 1.9f, 7);
                MeshBuilder g = mb(K_DIRT, z);
                g.colorf(1f, 1f, 1f);
                float y = h - 0.115f;
                if ((faces & 1) != 0) g.box(fx + 0.985f, y, z + 0.5f, 0.07f, 0.07f, 1.0f);
                if ((faces & 2) != 0) g.box(fx + 0.015f, y, z + 0.5f, 0.07f, 0.07f, 1.0f);
                if ((faces & 16) != 0) g.box(fx + 0.5f, y, z + 0.985f, 1.0f, 0.07f, 0.07f);
                if ((faces & 32) != 0) g.box(fx + 0.5f, y, z + 0.015f, 1.0f, 0.07f, 0.07f);
                return;
            }
            p.rough(mk, 0.025f, 1.9f, 7);
            if (r.nextFloat() < 0.35f) tuft(K_TUFT, fx + (r.nextBoolean() ? 0.03f : 0.97f), h + 0.05f, z + r.nextFloat(), 0.12f + 0.1f * r.nextFloat(), 3, 0.3f, r);
            return;
        }
        if (aurora) {
            MeshBuilder p = mb(K_PROP, z);
            lightAt(fx + 0.5f, z + 0.5f, 1f);
            p.colorf(lt[0] * 2.3f, lt[1] * 2.35f, lt[2] * 2.4f);
            p.roundBox(fx + 0.5f, h + 0.02f, z + 0.5f, 1.03f, 0.16f, 1.03f, 0.075f);
            return;
        }
        for (int k = 0; k < 3; k++) {
            float tx = fx + 0.12f + 0.76f * r.nextFloat(), tz = z + 0.12f + 0.76f * r.nextFloat();
            tuft(K_TUFT, tx, h - 0.02f, tz, 0.13f + 0.1f * r.nextFloat(), 3, 0.3f, r);
        }
        // ciuffi al piede delle facce libere: il masso sembra affondare nell'erba
        int[][] nb = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : nb) {
            int ax = x + d[0], az = z + d[1];
            if (ax < 0 || ax >= W || vis(w, ax, az) != 0) continue;
            for (int k = 0; k < 2; k++) {
                float o = 0.15f + 0.7f * r.nextFloat();
                float tx = fx + 0.5f + d[0] * 0.56f + (d[0] == 0 ? o - 0.5f : 0), tz = z + 0.5f + d[1] * 0.56f + (d[1] == 0 ? o - 0.5f : 0);
                tuft(K_TUFT, tx, groundAt(tx, tz), tz, 0.2f + 0.16f * r.nextFloat(), 3, 0.3f, r);
            }
        }
    }

    // ---- alberi

    private static void bq(MeshBuilder b, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz,
                           float dx, float dy, float dz, float nx, float ny, float nz, float u0, float u1,
                           float sa, float sb, float sw1, float sw2) {
        // a-b alla base (u0), c-d in punta (u1); sa/sb = ombreggiatura alla base e in punta, sw = peso del vento
        b.sway(sw1);
        b.vert(ax, ay, az, nx, ny, nz, u0, 0);
        b.vert(bx, by, bz, nx, ny, nz, u0, 1);
        b.sway(sw2);
        b.vert(cx, cy, cz, nx, ny, nz, u1, 1);
        b.sway(sw1);
        b.vert(ax, ay, az, nx, ny, nz, u0, 0);
        b.sway(sw2);
        b.vert(cx, cy, cz, nx, ny, nz, u1, 1);
        b.vert(dx, dy, dz, nx, ny, nz, u1, 0);
        b.sway(0);
    }

    /** Un ramo: una o due falde di cartoncino (la seconda piega più verso il basso), con la texture di un ramo di abete. */
    private void bough(MeshBuilder cb, float x, float y, float z, float a, float R, float d1, float d2, float ws, float tone,
                       float swk, boolean two, Random r) {
        float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
        float roll = (r.nextFloat() - 0.5f) * 1.0f;
        float lx = -sa, ly = roll * 0.55f, lz = ca, ll = (float) Math.sqrt(lx * lx + ly * ly + lz * lz);
        lx /= ll; ly /= ll; lz /= ll;
        float p0x = x + ca * 0.05f, p0y = y, p0z = z + sa * 0.05f;
        float L1 = two ? 0.55f * R : R, n1 = (float) Math.sqrt(1 + d1 * d1);
        float p1x = p0x + ca / n1 * L1, p1y = p0y - d1 / n1 * L1, p1z = p0z + sa / n1 * L1;
        float nx = ca * 0.4f + (r.nextFloat() - 0.5f) * 0.3f, ny = 0.9f, nz = sa * 0.4f + (r.nextFloat() - 0.5f) * 0.3f;
        float nn = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= nn; ny /= nn; nz /= nn;
        float t = tone * (0.95f + 0.1f * r.nextFloat());
        // rami vicini: oltre alla falda orizzontale, una seconda falda di traverso che pende sotto il ramo (volume da ogni lato)
        int sheets = two ? 2 : 1;
        for (int sh = 0; sh < sheets; sh++) {
            float ws2 = ws;
            float qx = lx, qy = ly, qz = lz, oy = 0f;
            if (sh == 1) {
                qx = lx * 0.35f; qy = -0.94f; qz = lz * 0.35f;
                float ql = (float) Math.sqrt(qx * qx + qy * qy + qz * qz);
                qx /= ql; qy /= ql; qz /= ql;
                ws2 = ws * 0.62f;
                oy = -ws2 * 0.55f;                                   // appesa sotto il ramo, non a metà
            }
            emitBough(cb, p0x, p0y + oy * 0.4f, p0z, p1x, p1y + oy, p1z, ca, sa, R, d2, qx, qy, qz, ws2, nx, ny, nz, t, swk, two);
        }
        cb.sway(0);
    }

    private void emitBough(MeshBuilder cb, float p0x, float p0y, float p0z, float p1x, float p1y, float p1z, float ca, float sa, float R, float d2,
                           float lx, float ly, float lz, float ws, float nx, float ny, float nz, float t, float swk, boolean two) {
        float u1 = two ? 0.5f : 1f, w0 = ws * 0.45f, w1 = ws;
        cb.colorf(t * 0.55f, t * 0.58f, t * 0.5f);
        float[] dark = {t * 0.55f, t * 0.58f, t * 0.5f}, lit = {t, t * 1.02f, t * 0.92f};
        // base scura, punta chiara: il colore cambia da un lato all'altro del quad, quindi emetto i vertici uno a uno
        float[][] q = {
            {p0x - lx * w0, p0y - ly * w0, p0z - lz * w0, 0, 0}, {p0x + lx * w0, p0y + ly * w0, p0z + lz * w0, 0, 1},
            {p1x + lx * w1, p1y + ly * w1, p1z + lz * w1, u1, 1}, {p1x - lx * w1, p1y - ly * w1, p1z - lz * w1, u1, 0}};
        float[] swv = {0, 0, swk * (two ? 0.45f : 1f), swk * (two ? 0.45f : 1f)};
        float[][] col = {dark, dark, lit, lit};
        int[] ord = {0, 1, 2, 0, 2, 3};
        for (int k : ord) {
            cb.colorf(col[k][0], col[k][1], col[k][2]);
            cb.sway(swv[k]);
            cb.vert(q[k][0], q[k][1], q[k][2], nx, ny, nz, q[k][3], q[k][4]);
        }
        if (two) {
            float L2 = 0.5f * R, n2 = (float) Math.sqrt(1 + d2 * d2);
            float p2x = p1x + ca / n2 * L2, p2y = p1y - d2 / n2 * L2, p2z = p1z + sa / n2 * L2, w2 = ws * 0.85f;
            float[][] q2 = {
                {p1x - lx * w1, p1y - ly * w1, p1z - lz * w1, 0.5f, 0}, {p1x + lx * w1, p1y + ly * w1, p1z + lz * w1, 0.5f, 1},
                {p2x + lx * w2, p2y + ly * w2, p2z + lz * w2, 1, 1}, {p2x - lx * w2, p2y - ly * w2, p2z - lz * w2, 1, 0}};
            float[] sw2 = {swk * 0.45f, swk * 0.45f, swk, swk};
            float[][] c2 = {lit, lit, lit, lit};
            for (int k : ord) {
                cb.colorf(c2[k][0], c2[k][1], c2[k][2]);
                cb.sway(sw2[k]);
                cb.vert(q2[k][0], q2[k][1], q2[k][2], nx, ny * 0.9f, nz, q2[k][3], q2[k][4]);
            }
        }
        cb.sway(0);
    }

    /** Abete con rami veri: tronco in vista in basso, poi livelli di rami che pendono. detailed = ogni ramo piegato in due falde. */
    private static final float[] CHAR = {0.09f, 0.075f, 0.07f};

    void fir(float x, float y0, float z, float h, float rad, float tint, boolean detailed, Random r) {
        MeshBuilder tb = mb(K_TRUNK, z), cb = mb(lvl.wood ? K_FROND : K_CROWN, z);
        float k = (0.8f + 0.2f * tint) * (fire ? 0.5f : 1f);                      // nel rogo il tronco è carbonizzato
        tb.colorf(k, k * 0.96f, k * 0.92f);
        float base = y0 - 0.3f, topY = y0 + h * 0.97f, r0 = 0.09f + 0.012f * h;
        int pieces = Math.max(1, (int) Math.ceil((topY - base) / 2.4f));
        for (int p = 0; p < pieces; p++) {
            float ya = base + (topY - base) * p / pieces, yb = base + (topY - base) * (p + 1) / pieces;
            tb.cylinder(x, ya, yb, z, r0 * (1f - 0.92f * p / pieces), r0 * (1f - 0.92f * (p + 1) / pieces), 7, false, false);
        }
        int whorls = detailed ? 18 : 9;
        float swBase = Math.min(1.6f, 0.5f + h * 0.14f);
        for (int i = 0; i < whorls; i++) {
            float f = i / (whorls - 1f);
            float yb = y0 + h * (0.2f + 0.8f * f);
            int per = Math.max(3, Math.round((detailed ? 9.5f : 5.4f) - (detailed ? 4.2f : 3.2f) * f));
            float R = Math.max(0.35f, rad * (1.12f - 0.94f * f) + 0.15f);
            float rot0 = r.nextFloat() * 6.283f;
            boolean top = i == whorls - 1;
            float tone = tint * (0.86f + 0.2f * f);
            for (int q = 0; q < per; q++) {
                float a = rot0 + q * 6.283f / per + (r.nextFloat() - 0.5f) * 0.7f;
                if (fire && !top && r.nextFloat() < 0.55f) {                          // abete bruciato: tanti rami spogli, monconi neri
                    float L = R * (0.4f + 0.5f * r.nextFloat()), ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                    FoeModels.tube(tb, x, yb, z, x + ca * L, yb - 0.12f * L + (r.nextFloat() - 0.4f) * 0.2f, z + sa * L, 0.035f + 0.01f * h * (1f - f), 0.006f, 4, FoeModels.flat(CHAR));
                    continue;
                }
                if (top) bough(cb, x, yb, z, a, R * 0.9f + 0.2f, -1.7f, -1.7f, R * 0.3f + 0.08f, tone, swBase * 0.8f, false, r);
                else bough(cb, x, yb + (r.nextFloat() - 0.5f) * 0.18f, z, a, R * (0.85f + 0.3f * r.nextFloat()),
                        0.10f + 0.12f * (1f - f), 0.55f + 0.3f * (1f - f), R * (detailed ? 0.25f : 0.3f), tone, swBase * (0.55f + 0.7f * f), detailed, r);
            }
        }
    }

    boolean lcN;
    float lcNx, lcNy, lcNz;

    /** Un cartoncino di fogliame, centrato in (x,y,z), ruotato e inclinato; più scuro in basso. */
    void leafCard(MeshBuilder cb, float x, float y, float z, float size, float yaw, float tilt, float[] tc, float tone, float swayK) {
        float ca = (float) Math.cos(yaw), sa = (float) Math.sin(yaw), ct = (float) Math.cos(tilt), st = (float) Math.sin(tilt);
        float h = size / 2;
        // asse orizzontale del cartoncino (ca,0,sa); asse "su" inclinato di tilt verso la normale
        float ux = -sa * st, uy = ct, uz = ca * st;
        float[][] q = {{-h, -h}, {h, -h}, {h, h}, {-h, h}};
        float[][] uv = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};
        int[] ord = {0, 1, 2, 0, 2, 3};
        float nx = sa * ct, ny = st, nz = -ca * ct;
        if (lcN) { nx = lcNx; ny = lcNy; nz = lcNz; }                  // normale della chioma: la fronda prende la luce come il lobo a cui appartiene
        for (int k : ord) {
            float a = q[k][0], b = q[k][1];
            float low = 0.84f + 0.16f * (b + h) / size;
            cb.colorf(tc[0] * tone * low, tc[1] * tone * low, tc[2] * tone * low);
            cb.sway(swayK * (0.5f + 0.5f * (b + h) / size));
            cb.vert(x + ca * a + ux * b, y + uy * b, z + sa * a + uz * b, nx, ny + 0.3f, nz, uv[k][0], uv[k][1]);
        }
        cb.sway(0);
    }

    /**
     * Lobo di fogliame: un ellissoide pieno, irregolare, con normali morbide e un mosaico di foglie come texture.
     * Più scuro in basso (ombra interna), più chiaro in cima; il vento lo fa oscillare in alto.
     */
    void foliageLobe(MeshBuilder bb, float cx, float cy, float cz, float rx, float ry, float rz, int segs, int rings,
                             float[] tc, float tone, float swayK, Random r) {
        float[] ph = {r.nextFloat() * 6.28f, r.nextFloat() * 6.28f, r.nextFloat() * 6.28f, r.nextFloat() * 6.28f};
        int n = (rings + 1) * (segs + 1);
        float[][] p = new float[n][9];            // x y z nx ny nz u v, ciuffo (0 = piega, 1 = cresta)
        int nseed = (int) (cx * 17.3f + cz * 5.1f) & 1023;
        float fq = 1.9f / Math.max(0.4f, Math.min(rx, rz));
        for (int i = 0; i <= rings; i++) {
            double a = Math.PI * i / rings;
            for (int j = 0; j <= segs; j++) {
                double b = 2 * Math.PI * j / segs;
                float ux = (float) (Math.sin(a) * Math.cos(b)), uy = (float) Math.cos(a), uz = (float) (Math.sin(a) * Math.sin(b));
                // ciuffi di foglie: rumore "a bolle" (creste tonde, pieghe strette), come le masse di fogliame vere
                float bx = ux * 2.2f, by = uy * 2.2f, bz = uz * 2.2f;
                float bump = 0.65f * Math.abs(2f * MeshBuilder.noise3(bx * fq + 3, by * fq, bz * fq, nseed) - 1f)
                        + 0.35f * Math.abs(2f * MeshBuilder.noise3(bx * fq * 2.3f, by * fq * 2.3f, bz * fq * 2.3f + 5, nseed + 3) - 1f);
                if (j == segs) bump = p[i * (segs + 1)][8];                                     // la cucitura combacia
                float d = 1f + 0.1f * (float) Math.sin(ux * 3.3 + uz * 1.7 + ph[0]) + 0.07f * (float) Math.sin(uy * 4.1 + ux * 2.3 + ph[1])
                        + 0.28f * (bump - 0.45f);
                float[] q = p[i * (segs + 1) + j];
                q[8] = bump;
                q[0] = cx + ux * rx * d; q[1] = cy + uy * ry * d * (uy < 0 ? 0.8f : 1f); q[2] = cz + uz * rz * d;
                float nxx = ux / rx, nyy = uy / ry, nzz = uz / rz, l = (float) Math.sqrt(nxx * nxx + nyy * nyy + nzz * nzz);
                q[3] = nxx / l; q[4] = nyy / l * 0.8f + 0.25f; q[5] = nzz / l;
                q[6] = j / (float) segs * (6.2832f * Math.max(rx, rz) * (float) Math.sin(a)) / 2.6f;
                q[7] = i / (float) rings * (3.1416f * ry) / 2.6f;
            }
        }
        for (int i = 0; i < rings; i++) {
            for (int j = 0; j < segs; j++) {
                float[][] qs = {p[i * (segs + 1) + j], p[(i + 1) * (segs + 1) + j], p[(i + 1) * (segs + 1) + j + 1], p[i * (segs + 1) + j + 1]};
                int[] ord = {0, 1, 2, 0, 2, 3};
                // proiezione piana secondo l'asse dominante della faccia: niente schiacciamento ai poli
                float anx = 0, any = 0, anz = 0;
                for (float[] q : qs) { anx += q[3]; any += q[4] - 0.25f; anz += q[5]; }
                int axis = Math.abs(any) >= Math.abs(anx) && Math.abs(any) >= Math.abs(anz) ? 1 : (Math.abs(anx) > Math.abs(anz) ? 0 : 2);
                for (int k : ord) {
                    float[] q = qs[k];
                    float up = (q[1] - (cy - ry)) / (2 * ry);
                    float shade = (0.6f + 0.55f * Math.max(0f, Math.min(1f, up))) * tone * (0.58f + 0.42f * Math.min(1f, q[8] * 1.5f));   // pieghe in ombra
                    bb.colorf(tc[0] * shade, tc[1] * shade, tc[2] * shade);
                    bb.sway(swayK * (0.4f + 0.6f * Math.max(0f, Math.min(1f, up))));
                    float uk = lvl.wood ? 1.15f : 2.6f, u = (axis == 0 ? q[2] : q[0]) / uk + ph[3], v = (axis == 1 ? q[2] : q[1]) / uk;
                    bb.vert(q[0], q[1], q[2], q[3], q[4], q[5], u, v);
                }
            }
        }
        bb.sway(0);
    }

    /** Cespuglio: una massa in ombra e attorno le fronde. */
    void bush(float x, float y, float z, float rh, float rv, float[] tc, float tone, float wind, Random r) {
        if (ktex[K_CROWN] == Img.R3_BRANCH || ktex[K_CROWN] == Img.R3B_BRANCH || ktex[K_CROWN] == Img.R3C_BRANCH) { foliageLobe(mb(K_BLOB, z), x, y, z, rh, rv, rh, 7, 4, tc, tone, wind, r); return; }      // fra gli abeti le fronde sono rami d'abete
        foliageLobe(mb(K_BLOB, z), x, y, z, rh * 0.82f, rv * 0.80f, rh * 0.82f, 7, 4, tc, 0.62f * tone, wind, r);
        MeshBuilder cb = mb(K_CROWN, z); int n = rh > 0.6f ? 26 : 16;
        for (int f = 0; f < n; f++) {
            float u = 1f - 1.5f * (f + r.nextFloat()) / n, a = 6.2832f * r.nextFloat(), q = (float) Math.sqrt(Math.max(0f, 1f - u * u)), nx = q * (float) Math.cos(a), nz = q * (float) Math.sin(a), t = tone * (0.72f + 0.34f * (0.5f + 0.5f * u)) * (0.86f + 0.28f * r.nextFloat());
            lcN = true; lcNx = nx; lcNy = u; lcNz = nz; leafCard(cb, x + nx * rh * 0.88f, y + u * rv * 0.88f, z + nz * rh * 0.88f, Math.max(0.30f, rh * (0.75f + 0.5f * r.nextFloat())), 6.28f * r.nextFloat(), 2.2f * (r.nextFloat() - 0.5f), tc, t, wind); lcN = false;
        }
    }

    /**
     * Albero a foglia larga (autunno, primavera, giungla): tronco che si apre in branche, masse interne piccole e in ombra, e attorno un guscio di fronde
     * vere, ognuna illuminata come la parte di chioma a cui appartiene. lobes 4 = vicino al sentiero, 3 = seconda fila e cespugli.
     */
    void broadleaf(float x, float y0, float z, float h, float rad, float tint, int lobes, Random r) {
        MeshBuilder tb = mb(K_TRUNK, z), cb = mb(K_CROWN, z), bb = mb(K_BLOB, z);
        boolean near = lobes >= 4, bush = h < 3.4f;
        float[] tc = tints()[r.nextInt(tints().length)];
        float k = 0.8f + 0.2f * tint, r0 = 0.1f + 0.016f * h, lean = 0.05f * h * (r.nextFloat() - 0.5f), fork = h * (0.34f + 0.08f * r.nextFloat()), cr = rad * 1.45f + 0.35f, cy = y0 + h * 0.70f, ry = Math.max(h * 0.27f, cr * 0.62f), wind = Math.min(1.4f, 0.4f + h * 0.1f);
        FoeModels.Paint bark = FoeModels.flat(new float[] {k, k * 0.92f, k * 0.84f});
        FoeModels.tube(tb, new float[][] {{x, y0 - 0.3f, z}, {x, y0 + 0.4f, z}, {x + 0.4f * lean, y0 + fork * 0.6f, z}, {x + lean, y0 + fork, z}, {x + lean * 1.3f, cy, z}}, new float[] {r0 * 1.6f, r0 * 1.15f, r0 * 0.95f, r0 * 0.82f, r0 * 0.3f}, near ? 9 : 7, bark);
        int nl = near ? 11 : bush ? 5 : 8, cards = near ? 34 : bush ? 24 : 26;
        for (int i = 0; i < nl; i++) {
            float a = i * 2.39996f + 0.5f * r.nextFloat(), up = 1f - 1.75f * (i + 0.5f) / nl, q = (float) Math.sqrt(Math.max(0f, 1f - up * up)), lr = cr * (near ? 0.46f : bush ? 0.60f : 0.52f) * (0.80f + 0.4f * r.nextFloat());
            float px = x + lean + cr * 0.74f * q * (float) Math.cos(a), py = cy + ry * 0.74f * up + 0.06f * h * (r.nextFloat() - 0.5f), pz = z + cr * 0.74f * q * (float) Math.sin(a);
            if (i % 2 == 1) FoeModels.tube(tb, new float[][] {{x + lean * 0.9f, y0 + fork * 0.94f, z}, {x + lean + (px - x - lean) * 0.45f, y0 + fork + (py - y0 - fork) * 0.62f, z + (pz - z) * 0.45f}, {px, py, pz}}, new float[] {r0 * 0.55f, r0 * 0.34f, r0 * 0.12f}, 5, bark);
            foliageLobe(bb, px, py, pz, lr * 0.66f, lr * 0.55f, lr * 0.66f, near ? 8 : 6, near ? 5 : 4, tc, 0.80f * (0.9f + 0.15f * tint), wind, r);
            for (int f = 0; f < cards; f++) {
                float u = 1f - 1.85f * (f + r.nextFloat()) / cards, fa = 6.2832f * r.nextFloat(), fl = (float) Math.sqrt(Math.max(0f, 1f - u * u)), out = 0.70f + 0.32f * r.nextFloat();
                float fx = px + lr * out * fl * (float) Math.cos(fa), fy = py + lr * 0.85f * out * u, fz = pz + lr * out * fl * (float) Math.sin(fa);
                float nx = fx - x - lean + 0.8f * (fx - px), ny = (fy - cy) * 1.1f + 0.30f * cr + 0.8f * (fy - py), nz = fz - z + 0.8f * (fz - pz), nn = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-4f;
                float hi = sm((fy - cy + ry) / (1.7f * ry)), t = (0.9f + 0.15f * tint) * (0.66f + 0.46f * hi) * (0.86f + 0.28f * r.nextFloat());
                float[] c = {tc[0] * (0.90f + 0.20f * r.nextFloat()), tc[1] * (0.88f + 0.22f * r.nextFloat()), tc[2] * (0.84f + 0.30f * r.nextFloat())};
                lcN = true; lcNx = nx / nn; lcNy = ny / nn - 0.1f; lcNz = nz / nn;
                leafCard(cb, fx, fy, fz, Math.max(0.42f, lr * (near ? 0.86f : 1.0f) * (0.75f + 0.5f * r.nextFloat())), 6.28f * r.nextFloat(), 1.5f * (r.nextFloat() - 0.5f), c, t, wind);
                lcN = false;
            }
        }
    }

    /** Albero lontano: tre cartoncini incrociati con l'immagine di un abete intero. */
    void impostor(float x, float y0, float z, float h, float tint, Random r) {
        MeshBuilder cb = mb(K_FIR, z);
        float top = y0 + h * 1.04f, bot = y0 - 0.15f, hw = h * 1.04f * 0.5f * (autumn ? 0.8f : 0.92f), rot = r.nextFloat() * 3.14f;
        float t = tint * 0.95f, sw = Math.min(1.6f, 0.4f + h * 0.11f) * 0.9f;
        float[] tc = autumn ? tints()[Math.abs((int) (x * 7.3f + z * 3.1f)) % tints().length] : new float[] {1, 1, 1};
        float cr = tc[0], cg = tc[1], cbl = tc[2];
        for (int k = 0; k < 3; k++) {
            float a = rot + k * 1.0472f, cx = (float) Math.cos(a) * hw, cz = (float) Math.sin(a) * hw;
            float nx = (float) Math.sin(a) * 0.5f, nz = -(float) Math.cos(a) * 0.5f;
            cb.colorf(t * 0.75f * cr, t * 0.78f * cg, t * 0.7f * cbl);
            cb.sway(0);
            cb.vert(x - cx, bot, z - cz, nx, 0.85f, nz, 0, 1);
            cb.vert(x + cx, bot, z + cz, nx, 0.85f, nz, 1, 1);
            cb.colorf(t * cr, t * 1.02f * cg, t * 0.95f * cbl);
            cb.sway(sw);
            cb.vert(x + cx, top, z + cz, nx, 0.85f, nz, 1, 0);
            cb.colorf(t * 0.75f * cr, t * 0.78f * cg, t * 0.7f * cbl);
            cb.sway(0);
            cb.vert(x - cx, bot, z - cz, nx, 0.85f, nz, 0, 1);
            cb.colorf(t * cr, t * 1.02f * cg, t * 0.95f * cbl);
            cb.sway(sw);
            cb.vert(x + cx, top, z + cz, nx, 0.85f, nz, 1, 0);
            cb.vert(x - cx, top, z - cz, nx, 0.85f, nz, 0, 0);
            cb.sway(0);
        }
    }

    private void buildTrees() {
        Random r = new Random(11);
        if (autumn && trees.length > 0) jungleBackdrop();
        for (Tree t : trees) {
            if (t.row == 0) decor.roots(t.x, t.y, t.z, 0.1f + 0.014f * t.h, 3, r);
            if (autumn) {
                if (t.row == 0) broadleaf(t.x, t.y, t.z, t.h, t.rad, t.tint, 4, r);
                else if (t.row == 1) broadleaf(t.x, t.y, t.z, t.h, t.rad, t.tint, 3, r);
                else impostor(t.x, t.y, t.z, t.h, t.tint, r);
            } else if (t.row == 0) fir(t.x, t.y, t.z, t.h, t.rad, t.tint, true, r);
            else if (t.row == 1) fir(t.x, t.y, t.z, t.h, t.rad, t.tint, false, r);
            else impostor(t.x, t.y, t.z, t.h, t.tint, r);
        }
    }

    /**
     * Fondo della giungla: dietro l'ultima fila d'alberi una cortina continua di sottobosco fitto (lo stesso mosaico di foglie
     * delle chiome, molto scuro), così tra i tronchi non si vede più il cielo chiaro come un buco bianco.
     */
    private void jungleBackdrop() {
        float z0 = trees[0].z - 10f, z1 = trees[trees.length - 1].z + 10f;
        float[] bt = {0, 0, 0};                                                  // tinta media delle chiome del tema
        for (float[] t : tints()) { bt[0] += t[0] / tints().length; bt[1] += t[1] / tints().length; bt[2] += t[2] / tints().length; }
        if (jungle) { bt[0] = 0.9f; bt[1] = 1.05f; bt[2] = 0.85f; }
        for (int side = -1; side <= 1; side += 2) {
            for (float z = z0; z < z1; z += 4f) {
                MeshBuilder b = mb(K_BLOB, z);
                float x = side * (HALF + 19.5f), ya = groundAt(x, z), yb = groundAt(x, z + 4f);
                float hA = 7f + 2.5f * vnoise(z * 0.2f, 1f, 9), hB = 7f + 2.5f * vnoise((z + 4f) * 0.2f, 1f, 9);
                float[][] q = {{z, ya - 0.6f, 0}, {z + 4f, yb - 0.6f, 0}, {z + 4f, yb + hB, 1}, {z, ya - 0.6f, 0}, {z + 4f, yb + hB, 1}, {z, ya + hA, 1}};
                for (float[] v : q) {
                    float k = 0.22f + 0.2f * v[2];
                    b.colorf(k * bt[0], k * bt[1], k * bt[2]);
                    b.vert(x, v[1], v[0], -side, 0.2f, 0, v[0] / 2.6f, v[1] / 2.6f);
                }
            }
        }
    }

    // ---- sottobosco

    /** Felce: rosetta di fronde che si alzano dal centro e ricadono verso l'esterno. */
    void fern(float x, float y, float z, float size, Random r) {
        MeshBuilder b = mb(K_FERN, z);
        lightAt(x, z, 1f);
        float lr = lt[0], lg = lt[1], lb = lt[2];
        if (autumn && !spring && !jungle) { lr *= 1.25f; lg *= 0.8f; lb *= 0.45f; }
        int nf = 9 + r.nextInt(4), segs = 3;
        float rot = r.nextFloat() * 6.283f;
        for (int k = 0; k < nf; k++) {
            float az = rot + k * 6.283f / nf + (r.nextFloat() - 0.5f) * 0.5f;
            float L = size * (0.8f + 0.4f * r.nextFloat()), lift = 0.45f + 0.3f * r.nextFloat();
            float ca = (float) Math.cos(az), sa = (float) Math.sin(az), hw = L * 0.105f;
            float tone = 0.9f + 0.3f * r.nextFloat();
            float[][] pl = new float[segs + 1][3], pr = new float[segs + 1][3];
            for (int i = 0; i <= segs; i++) {
                float t = i / (float) segs;
                float hr = L * 0.85f * t, yv = y + L * lift * (float) Math.sin(t * 2.5f);
                float w = hw * (i == segs ? 0.55f : 1f);
                pl[i][0] = x + ca * hr + sa * w; pl[i][1] = yv; pl[i][2] = z + sa * hr - ca * w;
                pr[i][0] = x + ca * hr - sa * w; pr[i][1] = yv; pr[i][2] = z + sa * hr + ca * w;
            }
            for (int i = 0; i < segs; i++) {
                float t0 = i / (float) segs, t1 = (i + 1) / (float) segs;
                float s0 = (0.5f + 0.5f * t0) * tone, s1 = (0.5f + 0.5f * t1) * tone;
                float nx = ca * 0.3f, nz = sa * 0.3f;
                b.sway(t0 * 0.7f);
                b.colorf(lr * s0, lg * s0, lb * s0);
                b.vert(pl[i][0], pl[i][1], pl[i][2], nx, 0.95f, nz, t0, 0);
                b.vert(pr[i][0], pr[i][1], pr[i][2], nx, 0.95f, nz, t0, 1);
                b.sway(t1 * 0.7f);
                b.colorf(lr * s1, lg * s1, lb * s1);
                b.vert(pr[i + 1][0], pr[i + 1][1], pr[i + 1][2], nx, 0.95f, nz, t1, 1);
                b.sway(t0 * 0.7f);
                b.colorf(lr * s0, lg * s0, lb * s0);
                b.vert(pl[i][0], pl[i][1], pl[i][2], nx, 0.95f, nz, t0, 0);
                b.sway(t1 * 0.7f);
                b.colorf(lr * s1, lg * s1, lb * s1);
                b.vert(pr[i + 1][0], pr[i + 1][1], pr[i + 1][2], nx, 0.95f, nz, t1, 1);
                b.vert(pl[i + 1][0], pl[i + 1][1], pl[i + 1][2], nx, 0.95f, nz, t1, 0);
            }
        }
        b.sway(0);
    }

    /** Ciuffo d'erba (o di fiori): cartoncini disposti a raggiera che si aprono verso l'esterno. */
    void tuft(int kind, float x, float y, float z, float size, int cards, float lean, Random r) {
        if (dry == 22) return;                                    // in fabbrica non cresce l'erba
        if (lip > 0 && edgeField(x, z) < 0.05f) return;                // sopra il vuoto frastagliato non cresce niente
        MeshBuilder b = mb(kind, z);
        lightAt(x, z, 1f);
        float lr = lt[0], lg = lt[1], lb = lt[2];
        float rot = r.nextFloat() * 6.283f, hw = size * 0.5f;
        for (int k = 0; k < cards; k++) {
            float a = rot + k * 6.283f / cards, ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            float bx = x + ca * size * 0.06f, bz = z + sa * size * 0.06f;
            float tx = bx + ca * size * lean, tz = bz + sa * size * lean;
            float px = -sa * hw, pz = ca * hw, tone = 0.95f + 0.2f * r.nextFloat();
            float dk = 0.68f * tone;
            b.sway(0);
            b.colorf(lr * dk, lg * dk, lb * dk);
            b.vert(bx - px, y - 0.03f, bz - pz, ca * 0.3f, 0.95f, sa * 0.3f, 0, 1);
            b.vert(bx + px, y - 0.03f, bz + pz, ca * 0.3f, 0.95f, sa * 0.3f, 1, 1);
            b.sway(1);
            b.colorf(lr * tone, lg * tone, lb * tone);
            b.vert(tx + px, y + size, tz + pz, ca * 0.3f, 0.95f, sa * 0.3f, 1, 0);
            b.sway(0);
            b.colorf(lr * dk, lg * dk, lb * dk);
            b.vert(bx - px, y - 0.03f, bz - pz, ca * 0.3f, 0.95f, sa * 0.3f, 0, 1);
            b.sway(1);
            b.colorf(lr * tone, lg * tone, lb * tone);
            b.vert(tx + px, y + size, tz + pz, ca * 0.3f, 0.95f, sa * 0.3f, 1, 0);
            b.vert(tx - px, y + size, tz - pz, ca * 0.3f, 0.95f, sa * 0.3f, 0, 0);
        }
        b.sway(0);
    }

    private void buildUndergrowth(World3D w, int z0, int z1) {
        Random r = new Random(21);
        // erba bassa e fitta su tutto il sentiero (tranne vicino a burroni e blocchi), con qualche fiore
        for (float z = 0; z < w.length; z += 0.4f) {
            for (float xx = -HALF; xx < HALF; xx += 0.4f) {
                float x = xx + r.nextFloat() * 0.4f, zz = z + r.nextFloat() * 0.4f;
                int xi = (int) Math.floor(x + HALF), zi = (int) Math.floor(zz);
                if (xi < 0 || xi >= W || vis(w, xi, zi) != 0 || fadeAt(x, zz) < 0.36f) continue;
                if (Math.abs(x - trailX(zz)) < TRAIL_HW * (0.5f + 0.35f * r.nextFloat())) continue;
                float e = Math.abs(x) / HALF;
                float size = 0.22f + 0.14f * r.nextFloat() + 0.2f * e * e * r.nextFloat();
                if (aurora && r.nextFloat() < 0.82f) continue;                 // sulla neve spunta solo qualche ciuffo d'erba secca
                tuft(K_TUFT, x, groundAt(x, zz), zz, size, 3, 0.35f, r);
                if (r.nextFloat() < 0.07f && !fire) tuft(K_FLOWER, x, groundAt(x, zz), zz, 0.26f + 0.12f * r.nextFloat(), 3, 0.12f, r);
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            // lati: densissimo vicino al sentiero, poi sempre più rado, con macchie di fiori
            float thinU = lvl.length > 450 ? 2f : 1f;                  // percorsi lunghi: sottobosco più rado (memoria)
            for (float z = z0; z < z1; z += (0.34f + r.nextFloat() * 0.25f) * thinU) {
                for (int k = 0; k < 4; k++) {
                    float d = 0.02f + (float) Math.pow(r.nextFloat(), 1.9f) * 10f;
                    float x = side * (HALF + d), y = groundAt(x, z), q = r.nextFloat();
                    boolean patch = vnoise(x * 0.45f + 9, z * 0.45f, 41) > 0.6f;
                    if (fire && q < 0.4f) continue;                          // bosco bruciato: sottobosco rado, niente fiori
                    if (patch && q < 0.55f && !fire) tuft(K_FLOWER, x, y, z, 0.38f + r.nextFloat() * 0.3f, 3, 0.15f, r);
                    else if (d > 0.9f && q < 0.2f) fern(x, y, z, 0.5f + r.nextFloat() * 0.5f, r);
                    else if (!aurora || r.nextFloat() < 0.35f) tuft(K_TUFT, x, y, z, 0.3f + r.nextFloat() * 0.45f + 0.03f * d, d < 2f ? 3 : 4, 0.32f, r);
                }
            }
            // abeti giovani
            for (float z = z0; z < z1; z += 3.5f + r.nextFloat() * 5f) {
                float d = 1.4f + r.nextFloat() * 3.2f, x = side * (HALF + d), h = 1.0f + r.nextFloat() * 1.6f;
                if (jungle) palm(x, groundAt(x, z) - 0.05f, z, h * 1.6f + 1.4f, r);
                else if (autumn) broadleaf(x, groundAt(x, z) - 0.05f, z, h + 0.6f, h * 0.35f, 0.95f + 0.2f * r.nextFloat(), 3, r);
                else fir(x, groundAt(x, z) - 0.05f, z, h, h * 0.3f, 0.95f + 0.2f * r.nextFloat(), false, r);
            }
            // massi muschiati: appoggiati sulla quota più bassa della maglia di terreno sotto di loro e affondati
            for (float z = z0; z < z1; z += 3.5f + r.nextFloat() * 4f) {
                float d = 0.3f + r.nextFloat() * 3.5f, rad = 0.3f + r.nextFloat() * 0.5f;
                float rx = rad * 1.25f, ry = rad * 1.0f, rz = rad * 1.1f;
                d = Math.max(d, rx * 1.32f + 0.08f);                   // il masso (con le sue gobbe) resta fuori dal sentiero percorribile
                float x = side * (HALF + d);
                float low = meshAt(x, z);
                for (int k = 0; k < 14; k++) {
                    double a = k * Math.PI / 6;
                    low = Math.min(low, meshAt(x + (float) Math.cos(a) * rx * 1.1f, z + (float) Math.sin(a) * rz * 1.1f));
                    low = Math.min(low, meshAt(x + (float) Math.cos(a) * rx * 0.5f, z + (float) Math.sin(a) * rz * 0.5f));
                }
                float y = low + ry * 0.5f;
                MeshBuilder rb = mb(K_ROCK, z);
                lightAt(x, z, 1f);
                float rt = fire ? 0.36f : 0.95f;                        // nel rogo i massi sono anneriti dalla fuliggine
                rb.colorf(lt[0] * rt, lt[1] * rt, lt[2] * rt);
                rb.rock(x, y, z, rx, ry, rz, (int) (z * 31) + side, 10, 7);
            }
        }
    }

    private static final float[] SIDE_D = {0, 0.35f, 0.75f, 1.2f, 1.7f, 2.3f, SEAM, 4.6f, 6f, 8f, 11f, 15f, 20f, 27f, 36f};

    /** Riga del lato vicina a un vuoto: lì il prato si ritaglia sul contorno frastagliato, con una maglia fitta. */
    private boolean rowNearPit(World3D w, int side, int z) {
        for (int dz = -2; dz <= 2; dz++) for (int xi = 0; xi < 2; xi++) if (vis(w, side < 0 ? xi : W - 1 - xi, z + dz) == World3D.PIT) return true;
        return false;
    }

    /** Altezza della superficie realmente disegnata ai lati del sentiero (interpolazione della maglia), non quella teorica. */
    float meshAt(float x, float z) {
        if (lip > 0 && edgeField(x, z) < 0.05f) return groundAt(x, z) - pitD - 30f;   // nel vuoto frastagliato: la decorazione finisce sotto il fondo, dove non si vede (sul fondo si vedeva)
        float d = Math.abs(x) - HALF;
        if (d <= 0) return groundAt(x, z);
        if (heaven) return lvl.flank.y(x, z) + bumpAt(x, z);
        float sg = Math.signum(x);
        int k = 0;
        while (k + 2 < SIDE_D.length && d >= SIDE_D[k + 1]) k++;
        float d0 = SIDE_D[k], d1 = SIDE_D[k + 1], fz0 = (float) Math.floor(z);
        float tx = Math.max(0, Math.min(1, (d - d0) / (d1 - d0))), tz = z - fz0;
        float a = groundAt(sg * (HALF + d0), fz0), b = groundAt(sg * (HALF + d1), fz0);
        float c = groundAt(sg * (HALF + d1), fz0 + 1), e = groundAt(sg * (HALF + d0), fz0 + 1);
        float bil = (a + (b - a) * tx) * (1 - tz) + (e + (c - e) * tx) * tz;
        return Math.min(bil, Math.min(Math.min(a, b), Math.min(c, e)) + 0.5f * (bil - Math.min(Math.min(a, b), Math.min(c, e))));
    }

    private void buildRays(int z0, int z1) {
        Random r = new Random(33);
        for (float z = z0; z < z1; z += 5f + r.nextFloat() * 5f) {
            MeshBuilder b = mb(K_RAY, z);
            float x = (r.nextFloat() < 0.5f ? -1 : 1) * (HALF - 1f + r.nextFloat() * 6.5f);
            float H = 9f + r.nextFloat() * 3f, t = H / Gfx3D.LY;
            float tx = x, ty = H, tz = z;
            float bx = x - Gfx3D.LX * t, bz = z - Gfx3D.LZ * t;
            float wd = 0.5f + r.nextFloat() * 0.7f;
            b.colorf(1, 1, 1);
            b.quad(bx - wd, 0, bz, bx + wd, 0, bz, tx + wd, ty, tz, tx - wd, ty, tz, 0, 1, 0, 0, 0, 1, 1);
            b.quad(bx, 0, bz - wd, bx, 0, bz + wd, tx, ty, tz + wd, tx, ty, tz - wd, 0, 1, 0, 0, 0, 1, 1);
        }
    }

    /** Altezza da disegnare: prima dell'inizio e dopo la fine il prato continua. */
    static int vis(World3D w, int x, int z) {
        if (z < 0 || z >= w.length) return 0;
        if (w.look != null && w.look[z * w.W + x] == World3D.LOOK_BRIDGE) return World3D.PIT;      // sotto un ponte di corda c'è il vuoto: le testate hanno la loro parete anche quando è crollato
        return w.height[z * w.W + x];
    }

    /** Vertice del sottobosco ai lati (oltre la cucitura con il prato): a distanza d dal bordo del sentiero. */
    private void forestVert(MeshBuilder g, int side, float d, float zz, float[] seamF) {
        float x = side * (HALF + d);
        if (lvl.wood) { boolean rk = g == mb(K_FOREST, zz) || g == mb(K_FOREST, zz - 0.01f); ground(g, x, zz, x * 0.5f, zz * 0.5f, rk ? Wood.rock[0] : Wood.soil, rk ? Wood.rock[1] : Wood.soil * Wood.soilG, rk ? Wood.rock[2] : Wood.soil * Wood.soilB); return; }
        if (heaven) { ground(g, x, zz, zz * 0.4f, (d * 0.7f - groundAt(x, zz)) * 0.4f, 0.95f, 0.95f, 0.95f); return; }
        float t = Math.min(1f, (d - SEAM) / 4f), bs = 0.85f - 0.15f * t;
        ground(g, x, zz, x * 0.34f, zz * 0.34f, bs * (seamF[0] + (1 - seamF[0]) * t), bs * (seamF[1] + (1 - seamF[1]) * t), bs * (seamF[2] + (1 - seamF[2]) * t));
    }

    /** Parete di terra che scende nel vuoto e si scurisce verso il fondo. Vertici: a-b in alto, poi giù. */
    private void wall(MeshBuilder d, float ax, float az, float bx, float bz, float nx, float nz) {
        float top = -lip;
        d.colorf(1f, 0.95f, 0.9f);
        d.vert(ax, top, az, nx, 0, nz, 0, 0);
        d.vert(bx, top, bz, nx, 0, nz, 1, 0);
        if (heaven) d.colorf(0.6f, 0.58f, 0.56f); else if (fire) d.colorf(1.2f, 0.3f, 0.08f); else d.colorf(0.04f, 0.05f, 0.045f);
        d.vert(bx, -pitD, bz, nx, 0, nz, 1, pitD);
        d.vert(bx, -pitD, bz, nx, 0, nz, 1, pitD);
        d.vert(ax, -pitD, az, nx, 0, nz, 0, pitD);
        d.colorf(1f, 0.95f, 0.9f);
        d.vert(ax, top, az, nx, 0, nz, 0, 0);
    }

    /**
     * Casella di prato accanto a un burrone: griglia fitta, ogni quadratino ritagliato dove il contorno frastagliato passa
     * (il pezzo nel vuoto non si disegna) e, lungo il taglio, una parete di terra irregolare che scende.
     */
    private void jaggedCell(final World3D w, MeshBuilder g, float fx, int z) {
        clipGrid(g, fx, fx + 1, z, z + 1, 8, 8, z, new Shade() {
            public void vert(MeshBuilder g, float x, float zz) {
                float ex = Math.abs(x) / HALF;
                float t = (1.08f - 0.10f * ex * ex) * aoAt(w, x, zz) * (1f - 0.7f * lipDrop(x, zz) / lip * 0.45f);
                ground(g, x, zz, x * 0.5f, zz * 0.5f, t, t, t);
            }
        });
    }

    /** Come colorare un vertice di terreno (prato del corridoio o prato dei lati). */
    private interface Shade {
        void vert(MeshBuilder g, float x, float z);
    }

    /** Rettangolo di terreno diviso in nx x nz quadratini, ritagliati sul contorno frastagliato, con la parete lungo il taglio. */
    private void clipGrid(MeshBuilder g, float xa, float xb, float za, float zb, int nxs, int nzs, int chunkZ, Shade sh) {
        float[] px = new float[8], pz = new float[8];
        boolean[] cut = new boolean[8];
        for (int sx = 0; sx < nxs; sx++) {
            for (int sz = 0; sz < nzs; sz++) {
                float qx0 = xa + (xb - xa) * sx / nxs, qx1 = xa + (xb - xa) * (sx + 1) / nxs;
                float qz0 = za + (zb - za) * sz / nzs, qz1 = za + (zb - za) * (sz + 1) / nzs;
                float[][] c = {{qx0, qz0}, {qx1, qz0}, {qx1, qz1}, {qx0, qz1}};
                if (xb < xa) {                                          // lato sinistro: stesso giro dei vertici
                    c = new float[][] {{qx1, qz0}, {qx0, qz0}, {qx0, qz1}, {qx1, qz1}};
                }
                float[] fv = new float[4];
                boolean any = false, all = true;
                for (int k = 0; k < 4; k++) {
                    fv[k] = edgeField(c[k][0], c[k][1]);
                    if (fv[k] >= 0) any = true; else all = false;
                }
                if (!any) continue;
                int n = 0;
                for (int k = 0; k < 4; k++) {                       // ritaglio del quadratino: resta la parte con terreno
                    int k2 = (k + 1) & 3;
                    if (fv[k] >= 0) { px[n] = c[k][0]; pz[n] = c[k][1]; cut[n] = false; n++; }
                    if ((fv[k] >= 0) != (fv[k2] >= 0)) {
                        float t = fv[k] / (fv[k] - fv[k2]);
                        px[n] = c[k][0] + (c[k2][0] - c[k][0]) * t; pz[n] = c[k][1] + (c[k2][1] - c[k][1]) * t; cut[n] = true; n++;
                    }
                }
                for (int k = 1; k + 1 < n; k++) {
                    sh.vert(g, px[0], pz[0]);
                    sh.vert(g, px[k], pz[k]);
                    sh.vert(g, px[k + 1], pz[k + 1]);
                }
                if (all) continue;
                for (int k = 0; k < n; k++) {                       // il lato tra due punti di taglio è il bordo: lì scende la parete
                    int k2 = (k + 1) % n;
                    if (cut[k] && cut[k2]) cliff(mb(lvl.eden ? K_FOREST : K_DIRT, chunkZ), px[k], pz[k], px[k2], pz[k2]);
                }
            }
        }
    }

    /** Spostamento orizzontale della parete a una certa profondità: sporgenze e rientranze di roccia, uguali per pezzi vicini. */
    private float cliffDx(float x, float z, int row) {
        return row == 0 ? 0f : (vnoise(x * 2.2f + row * 5.3f, z * 2.2f, 71) - 0.5f) * 0.55f;
    }

    private float cliffDz(float x, float z, int row) {
        return row == 0 ? 0f : (vnoise(x * 2.2f, z * 2.2f + row * 5.3f, 72) - 0.5f) * 0.55f;
    }

    /**
     * Erba che pende dal bordo del burrone (ciuffi capovolti, un po' sporgenti) e ogni tanto un cespuglio a cavallo del bordo:
     * nasconde il punto dove il prato si piega e la parete comincia.
     */
    private void fringe(float ax, float az, float bx, float bz, float nx, float nz) {
        fringeAt(ax, az, bx, bz, nx, nz, groundAt((ax + bx) * 0.5f, (az + bz) * 0.5f) + 0.04f, 1f);
    }

    void fringeAt(float ax, float az, float bx, float bz, float nx, float nz, float top, float k0) {
        if (dry == 22 || dry == 24 || lvl.eden || dry == 20 || lvl.land == 2) return;      // né in fabbrica, né in miniera, né sulla sabbia
        float mx = (ax + bx) * 0.5f, mz = (az + bz) * 0.5f;
        if (lvl.inCave(mx, mz)) return;                                    // in grotta l'erba non cresce
        float ex = (bx - ax) * 0.45f, ez = (bz - az) * 0.45f;                // un po' più larga del segmento: la frangia non ha buchi
        float len = k0 * (0.3f + 0.55f * vnoise(mx * 3.1f, mz * 3.1f, 81));
        MeshBuilder t = mb(K_TUFT, (int) Math.floor(mz));
        lightAt(mx, mz, 1f);
        for (int layer = 0; layer < 2; layer++) {
            float out = 0.03f + layer * 0.07f, lean = 0.12f + layer * 0.12f, l2 = len * (1f - 0.3f * layer);
            float tone = 0.9f + 0.2f * vnoise(mx * 7f + layer, mz * 7f, 82), dk = 0.45f * tone;
            float x0 = mx + nx * out, z0 = mz + nz * out, x1 = mx + nx * (out + lean), z1 = mz + nz * (out + lean);
            float[][] p = {{x0 - ex * 1.6f, top, z0 - ez * 1.6f, 0, 1}, {x0 + ex * 1.6f, top, z0 + ez * 1.6f, 1, 1},
                    {x1 + ex * 1.9f, top - l2, z1 + ez * 1.9f, 1, 0}, {x1 - ex * 1.9f, top - l2, z1 - ez * 1.9f, 0, 0}};
            int[] ord = {0, 1, 2, 0, 2, 3};
            for (int k : ord) {
                boolean tip = k >= 2;
                float c = tip ? dk : tone;                                   // in alto alla luce, le punte che pendono in ombra
                t.colorf(lt[0] * c, lt[1] * c, lt[2] * c);
                t.sway(tip ? 0.6f : 0f);
                t.vert(p[k][0], p[k][1], p[k][2], nx * 0.5f, 0.85f, nz * 0.5f, p[k][3], p[k][4]);
            }
        }
        t.sway(0);
        // cespuglio a cavallo del bordo, ogni tanto
        float hsh = vnoise(mx * 9.3f, mz * 9.3f, 83);
        if (dry == 0 && !fire && !heaven && Math.abs(mx) > 1.3f && hsh > 0.78f && Math.abs(Math.sin(mx * 12.9898f + mz * 78.233f) * 43758.5453f) % 1f < 0.07f) {
            float rad = 0.22f + 0.2f * vnoise(mx * 2f, mz * 2f, 84);
            float[] tc = tints()[(int) (hsh * 997) % tints().length];
            float[] col = {tc[0] * lt[0] * 0.62f, tc[1] * lt[1] * 0.62f, tc[2] * lt[2] * 0.62f};
            bush(mx + nx * rad * 0.35f, top - rad * 0.35f, mz + nz * rad * 0.35f, rad * 1.2f, rad, col, 0.95f, 0.3f, new Random((long) (mx * 1000 + mz * 7)));
        }
    }

    /** Parete frastagliata sotto il segmento di bordo a-b: quattro fasce che sporgono e rientrano, faccette come roccia. */
    private void cliff(MeshBuilder d, float ax, float az, float bx, float bz) {
        float[] ys = heaven ? new float[] {0f, -0.9f, -2.0f, -3.6f, -6.2f, -11f, -pitD} : new float[] {0f, -0.9f, -2.0f, -pitD};
        float ta = groundAt(ax, az), tb = groundAt(bx, bz);
        for (int r = 0; r + 1 < ys.length; r++) {
            float ya0 = r == 0 ? ta : ys[r], yb0 = r == 0 ? tb : ys[r], y1 = ys[r + 1];
            if (heaven) {                                                  // il fianco può essere già più in basso di questa fascia
                ya0 = Math.min(ya0, ta); yb0 = Math.min(yb0, tb);
                if (y1 >= Math.min(ya0, yb0)) continue;
            }
            float[][] p = {
                {ax + cliffDx(ax, az, r), ya0, az + cliffDz(ax, az, r)},
                {bx + cliffDx(bx, bz, r), yb0, bz + cliffDz(bx, bz, r)},
                {bx + cliffDx(bx, bz, r + 1), y1, bz + cliffDz(bx, bz, r + 1)},
                {ax + cliffDx(ax, az, r + 1), y1, az + cliffDz(ax, az, r + 1)}};
            // normale della faccetta, girata verso il vuoto (dalla parte dove il campo è negativo)
            float ux = p[1][0] - p[0][0], uy = p[1][1] - p[0][1], uz = p[1][2] - p[0][2];
            float vx = p[3][0] - p[0][0], vy = p[3][1] - p[0][1], vz = p[3][2] - p[0][2];
            float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
            float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-6f;
            nx /= nl; ny /= nl; nz /= nl;
            float mx = (ax + bx) * 0.5f, mz = (az + bz) * 0.5f;
            if (edgeField(mx + nx * 0.05f, mz + nz * 0.05f) > edgeField(mx - nx * 0.05f, mz - nz * 0.05f)) { nx = -nx; ny = -ny; nz = -nz; }
            if (r == 0) {
                float hl = (float) Math.sqrt(nx * nx + nz * nz) + 1e-6f;
                fringe(ax, az, bx, bz, nx / hl, nz / hl);
            }
            float la = (float) Math.sqrt((bx - ax) * (bx - ax) + (bz - az) * (bz - az));
            float ua = ax + az, ub = ua + la;
            float[] u = {ua, ub, ub, ua};
            int[] ord = {0, 1, 2, 0, 2, 3};
            for (int k : ord) {
                float depth = -p[k][1] / (heaven ? 11f : pitD);
                float c = heaven ? 1f - 0.5f * Math.min(1f, depth) : 1f - 0.96f * (float) Math.pow(Math.max(0f, Math.min(1f, depth * 1.15f)), 0.7f);
                if (lvl.eden) d.colorf(0.80f * c, 0.84f * c, 0.94f * c); else if (heaven) d.colorf(c, c * 0.98f, c * 0.96f);
                else if (fire) {                                        // la lava arroventa la parete dal basso
                    float hot = Math.max(0f, Math.min(1f, (depth * pitD - 0.7f) / (LAVA_DEPTH - 0.7f)));
                    d.colorf(Math.max(0.3f, c) + 0.85f * hot * hot, Math.max(0.24f, c * 0.95f) + 0.1f * hot * hot, Math.max(0.22f, c * 0.9f) * (1f - 0.7f * hot));
                } else d.colorf(c, c * 0.95f, c * 0.9f);
                d.vert(p[k][0], p[k][1], p[k][2], nx, ny, nz, u[k] * 0.5f, -p[k][1] * 0.5f);
            }
        }
    }

    /** Parete lungo x alla quota z; dir = +1 se il vuoto sta verso z minore. */
    private void wallZ(MeshBuilder d, float fx, float z, int dir) {
        wall(d, fx, z, fx + 1, z, 0, -1);
    }

    private void wallX(MeshBuilder d, float x, float z, int dir) {
        wall(d, x, z, x, z + 1, dir > 0 ? -1 : 1, 0);
    }

    private static void pumpVert(MeshBuilder b, double a, double ph, float rx, float ry, float cy) {
        float ux = (float) (Math.sin(a) * Math.cos(ph)), uy = (float) Math.cos(a), uz = (float) (Math.sin(a) * Math.sin(ph));
        float rib = 1f + 0.07f * (float) Math.cos(10 * ph);
        float py = cy + uy * ry * (1f - 0.16f * (float) Math.pow(Math.abs(uy), 8));
        float nx = ux / rx, ny = uy / ry, nz = uz / rx;
        float wave = 0.7f * (float) Math.sin(10 * ph) * (float) Math.sin(a);
        nx += -uz * wave / Math.max(0.2f, (float) Math.sin(a)) * 0.3f;
        nz += ux * wave / Math.max(0.2f, (float) Math.sin(a)) * 0.3f;
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        float k = 0.80f + 0.2f * (0.5f + 0.5f * (float) Math.cos(10 * ph)), g = 0.88f + 0.12f * uy;
        b.colorf(0.98f * k * g, 0.54f * k * g, 0.15f * k * g);
        b.vert(ux * rx * rib, py, uz * rx * rib, nx / l, ny / l, nz / l, 0.5f, 0.5f);
    }

    /** Cassa bonus d'autunno: una zucca a spicchi con una stella luminosa intagliata sui quattro lati. */
    private void buildPumpkin() {
        MeshBuilder b = new MeshBuilder();
        int segs = 30, rings = 14;
        float rx = 0.5f, ry = 0.45f, cy = 0.46f;
        for (int i = 0; i < rings; i++) {
            double a0 = Math.PI * i / rings, a1 = Math.PI * (i + 1) / rings;
            for (int j = 0; j < segs; j++) {
                double p0 = 2 * Math.PI * j / segs, p1 = 2 * Math.PI * (j + 1) / segs;
                pumpVert(b, a0, p0, rx, ry, cy); pumpVert(b, a1, p0, rx, ry, cy); pumpVert(b, a1, p1, rx, ry, cy);
                pumpVert(b, a0, p0, rx, ry, cy); pumpVert(b, a1, p1, rx, ry, cy); pumpVert(b, a0, p1, rx, ry, cy);
            }
        }
        b.colorf(0.40f, 0.52f, 0.18f);
        b.cylinder(0.02f, cy + ry * 0.82f, cy + ry + 0.2f, 0, 0.075f, 0.05f, 7, true, false);
        crate = b.build(-1, false, true);
        crate.spec = 0.3f; crate.shine = 26f;
        MeshBuilder st = new MeshBuilder();
        for (int f = 0; f < 4; f++) {
            float ph = f * (float) Math.PI / 2, dx = (float) Math.cos(ph), dz = (float) Math.sin(ph), tx = -dz, tz = dx;
            float[][] pts = new float[10][2];
            for (int i = 0; i < 10; i++) {
                float ang = (float) (-Math.PI / 2 + i * Math.PI / 5), rr = i % 2 == 0 ? 0.2f : 0.085f;
                pts[i][0] = (float) Math.cos(ang) * rr;
                pts[i][1] = (float) Math.sin(ang) * rr;
            }
            st.colorf(1f, 0.88f, 0.32f);
            for (int i = 0; i < 10; i++) {
                float[][] tri = {{0, 0}, pts[i], pts[(i + 1) % 10]};
                for (float[] v : tri) {
                    float t = v[0], hgt = v[1];
                    float out = rx * (float) Math.sqrt(Math.max(0.02f, 1 - (t / rx) * (t / rx) - (hgt / ry) * (hgt / ry))) * (1f + 0.07f * (float) Math.cos(10 * ph)) + 0.02f;
                    st.vert(dx * out + tx * t, cy + hgt, dz * out + tz * t, dx, 0, dz, 0.5f, 0.5f);
                }
            }
        }
        crateStar = st.build(-1, false, true);
    }

    private void buildObjects() {
        MeshBuilder b = new MeshBuilder();
        b.quad(-0.5f, -0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0, 0, 1, 0, 0, 1, 1);
        b.quad(0.5f, -0.5f, 0, -0.5f, -0.5f, 0, -0.5f, 0.5f, 0, 0.5f, 0.5f, 0, 0, 0, -1, 0, 0, 1, 1);
        leaf = b.build(Img.R3_LEAF, false, true);
        leaf.cutout = true;
        b = new MeshBuilder();
        b.roundBox(0, 0.5f, 0, 0.96f, 0.96f, 0.96f, 0.07f, 63, 3);              // spigoli smussati come una cassa vera
        crate = b.build(Img.R3J_CRATE, false, true);                           // legno vero: assi, venature, chiodi (tools/gen_crate_wood.py)
        crate.spec = 0.15f; crate.shine = 18f;
        if ((autumn && !spring && !jungle) || aurora) buildPumpkin();
        buildCrates();
        if (jungle || dry != 0) buildIsland();
        buildBoom();
        padDome = padTop = null;
        if (lvl.wood) { Mesh[] q = Wood.pad(); padDome = q[0]; padTop = q[1]; }
        else if (!spring && !heaven) buildTrampoline();
        if (spring || heaven && !lvl.wood) {                                        // casse gialle con la stella rosa; fiori a molla e rovi
            b = new MeshBuilder();
            b.roundBox(0, 0.5f, 0, 0.96f, 0.96f, 0.96f, 0.16f, 63, 3);
            crate = b.build(heaven ? Img.HV_BONUS : Img.SP_BONUS, false, true);
            crate.spec = 0.3f; crate.shine = 24f;
            if (heaven) buildGong(); else {
            padDome = Bloom.leaves(); padTop = Bloom.corolla();
            }
            thornMesh = new Mesh[] {FoeModels4.bramble(0), FoeModels4.bramble(1), FoeModels4.bramble(2)};   // tre cespugli diversi: a ogni casella sempre lo stesso
            b = new MeshBuilder();                                      // ape (asse lungo y): addome ambra ad anelli bruni, torace di peluria dorata, testa scura, zampe
            FoeModels.ballY(b, 0, -0.05f, 0, 0.088f, 0.155f, 0.088f, 16, 16, new FoeModels.Paint() {
                @Override void col(float t, float a, float px, float py, float pz, float[] o) {
                    float q = sm((0.5f + 0.5f * (float) Math.sin(py * 62f + 1.2f) - 0.42f) * 3.2f), n = 0.88f + 0.24f * vnoise(a * 9f, py * 90f, 31);
                    o[0] = (0.17f + 0.62f * q) * n; o[1] = (0.10f + 0.34f * q) * n; o[2] = (0.06f + 0.05f * q) * n;
                }
            }, 3f, 2f);
            FoeModels.ballY(b, 0, 0.11f, 0, 0.082f, 0.082f, 0.082f, 14, 10, new FoeModels.Paint() {
                @Override void col(float t, float a, float px, float py, float pz, float[] o) { float n = 0.70f + 0.50f * vnoise(a * 14f, py * 120f, 33); o[0] = 0.66f * n; o[1] = 0.45f * n; o[2] = 0.17f * n; }
            }, 4f, 3f);
            FoeModels.ballY(b, 0, 0.205f, 0, 0.052f, 0.042f, 0.046f, 12, 8, FoeModels.flat(new float[] {0.15f, 0.11f, 0.08f}), 2f, 1f);
            b.colorf(0.05f, 0.04f, 0.04f); for (int k = -1; k <= 1; k += 2) {
                b.ellipsoid(k * 0.038f, 0.215f, 0.012f, 0.02f, 0.026f, 0.024f, 7, 5);
                FoeModels.tube(b, new float[][] {{k * 0.012f, 0.238f, 0.02f}, {k * 0.035f, 0.285f, 0.05f}, {k * 0.05f, 0.30f, 0.08f}}, new float[] {0.006f, 0.005f, 0.004f}, 4, FoeModels.flat(new float[] {0.08f, 0.06f, 0.05f}));
                for (int q = 0; q < 3; q++) FoeModels.tube(b, new float[][] {{k * 0.05f, 0.15f - 0.045f * q, -0.05f}, {k * 0.13f, 0.14f - 0.07f * q, -0.10f}, {k * 0.12f, 0.10f - 0.09f * q, -0.17f}}, new float[] {0.011f, 0.009f, 0.005f}, 4, FoeModels.flat(new float[] {0.20f, 0.12f, 0.07f}));
            }
            beeBody = b.build(Img.FOE_FUR, false, true);
            beeBody.spec = 0.1f; beeBody.shine = 10f;
            b = new MeshBuilder().color(235, 245, 255);                // ali: due piccole lame traslucide
            b.quad(0.04f, 0.1f, 0.02f, 0.3f, 0.12f, 0.1f, 0.3f, -0.02f, 0.1f, 0.04f, -0.02f, 0.02f, 0, 1, 0, 0, 0, 1, 1);
            b.quad(0.04f, -0.02f, 0.02f, 0.3f, -0.02f, 0.1f, 0.3f, 0.12f, 0.1f, 0.04f, 0.1f, 0.02f, 0, -1, 0, 0, 0, 1, 1);
            b.quad(-0.04f, 0.1f, 0.02f, -0.04f, -0.02f, 0.02f, -0.3f, -0.02f, 0.1f, -0.3f, 0.12f, 0.1f, 0, 1, 0, 0, 0, 1, 1);
            b.quad(-0.04f, -0.02f, 0.02f, -0.04f, 0.1f, 0.02f, -0.3f, 0.12f, 0.1f, -0.3f, -0.02f, 0.1f, 0, -1, 0, 0, 0, 1, 1);
            beeWings = b.build(-1, true, true);
            b = new MeshBuilder().color(226, 182, 104);                // nido: cesta di paglia a fasce, con l'ingresso scuro sul davanti (verso chi arriva)
            float[] hr = {0.5f, 0.62f, 0.67f, 0.56f, 0.38f};
            for (int i = 0; i < 5; i++) {
                if (i % 2 == 0) b.color(226, 182, 104); else b.color(190, 140, 70);
                b.ellipsoid(0, -0.62f + i * 0.31f, 0, hr[i], 0.2f, hr[i], 12, 6);
            }
            b.color(150, 108, 56);
            b.ellipsoid(0, 0.95f, 0, 0.1f, 0.1f, 0.1f, 8, 5);
            b.color(36, 24, 12);
            b.ellipsoid(0, -0.18f, -0.6f, 0.19f, 0.15f, 0.09f, 10, 6);
            hiveMesh = b.build(-1, false, true);
            hiveMesh.spec = 0.05f; hiveMesh.shine = 6f;
            b = new MeshBuilder().color(98, 68, 44);                   // ciliegio del nido: tronco e ramo, con grandi chiome di fiori
            b.cylinder(0, 0, 7.2f, 0, 0.52f, 0.36f, 10, true, true);
            b.colorf(1.0f, 0.76f, 0.84f);
            b.ellipsoid(0, 7.2f, 0, 2.3f, 1.4f, 2.3f, 12, 7);
            b.colorf(0.96f, 0.64f, 0.78f);
            b.ellipsoid(-1.3f, 6.5f, 0.6f, 1.5f, 1.0f, 1.5f, 10, 6);
            b.colorf(1.0f, 0.86f, 0.9f);
            b.ellipsoid(0.9f, 6.9f, -0.8f, 1.5f, 1.0f, 1.5f, 10, 6);
            hiveTree = b.build(-1, false, true);
            b = new MeshBuilder().color(98, 68, 44);
            b.cylinder(0, 0, 3.7f, 0, 0.22f, 0.13f, 8, true, true);
            hiveBranch = b.build(-1, false, true);
            b = new MeshBuilder().color(150, 120, 80);
            b.cylinder(0, 0, 1.0f, 0, 0.035f, 0.035f, 6, false, false);
            hiveRope = b.build(-1, false, true);
        }
        if (fire) {                                                    // casse di roccia incandescente
            b = new MeshBuilder();
            b.roundBox(0, 0.5f, 0, 0.96f, 0.96f, 0.96f, 0.16f, 63, 3);
            crate = b.build(Img.R3C_LAVA, false, true);
            crate.spec = 0.2f; crate.shine = 20f;
            b = new MeshBuilder();                                     // fiamma e brace: due piani incrociati, visibili da entrambi i lati
            b.quad(-0.5f, 0, 0, 0.5f, 0, 0, 0.5f, 1, 0, -0.5f, 1, 0, 0, 0, 1, 0, 0, 1, 1);
            b.quad(0.5f, 0, 0, -0.5f, 0, 0, -0.5f, 1, 0, 0.5f, 1, 0, 0, 0, -1, 0, 0, 1, 1);
            flame = b.build(Img.R3C_FLAME, true, true);
            b = new MeshBuilder();
            b.quad(-0.5f, -0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0, 0, 1, 0, 0, 1, 1);
            b.quad(0.5f, -0.5f, 0, -0.5f, -0.5f, 0, -0.5f, 0.5f, 0, 0.5f, 0.5f, 0, 0, 0, -1, 0, 0, 1, 1);
            ember = b.build(Img.R3C_EMBER, true, true);
            b = new MeshBuilder().color(150, 105, 80);                 // tronco in fiamme che rotola (asse lungo z)
            b.cylinder(0, -0.65f, 0.65f, 0, 0.42f, 0.42f, 12, true, true);
            logMesh = b.build(Img.R3_BARK, false, true);
            b = new MeshBuilder();                                     // bocca dei getti: disco piatto sul terreno
            b.quad(-0.95f, 0, -0.95f, -0.95f, 0, 0.95f, 0.95f, 0, 0.95f, 0.95f, 0, -0.95f, 0, 1, 0, 0, 0, 1, 1);
            vent = b.build(Img.R3C_VENT, true, true);
            logMesh.spec = 0.05f; logMesh.shine = 8f;
        }
        if (aurora) {                                                  // casse di ghiaccio con la stella luminosa
            b = new MeshBuilder();
            b.roundBox(0, 0.5f, 0, 0.96f, 0.96f, 0.96f, 0.16f, 63, 3);
            crate = b.build(Img.R3B_ICE, false, true);
            crate.spec = 0.7f; crate.shine = 40f;
            b = new MeshBuilder();
            b.quad(-0.5f, -0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0, 0, 1, 0, 0, 1, 1);
            b.quad(0.5f, -0.5f, 0, -0.5f, -0.5f, 0, -0.5f, 0.5f, 0, 0.5f, 0.5f, 0, 0, 0, -1, 0, 0, 1, 1);
            flake = b.build(Img.R3B_FLAKE, true, true);
        }

        gem = buildGem();

        coin = CoinModel.build();

        b = new MeshBuilder();
        b.quad(-0.5f, 0, -0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0, 1, 0, 0, 0, 1, 1);
        shadow = b.build(Img.SHADOW, true, true);

        b = new MeshBuilder().color(225, 244, 255);
        b.ring(0, 0, 0, 0.86f, 1f, 28);
        ring = b.build(-1, true, true);

        // portone del traguardo: una muraglia di pietre irregolari altissima (la cima non si vede) e larga oltre il bosco,
        // l'arco del portone, e dietro i battenti un corridoio buio che finisce in una luce bianca: oltre non si vede nulla
        b = new MeshBuilder();
        gateY = Math.max(0, lvl.flagZ >= 0 && lvl.flagZ < lvl.length ? lvl.height[lvl.flagZ * W + 2] : 0);   // il portone poggia sul pavimento davanti
        gateGold = null;
        if (lvl.eden) {
            MeshBuilder q = new MeshBuilder();
            Eden.gold(q, gateY);
            gateGold = q.build(Img.R3E_GOLD, false, true); gateGold.castShadow = false; gateGold.spec = 0.95f; gateGold.shine = 26f; gateGold.fogK = 0.45f;
            Eden.wall(b, gateY);
        } else if (lvl.wood) {
            MeshBuilder q = new MeshBuilder();
            if (lvl.alp == 0) wood.ivy(q, gateY);
            gateGold = q.build(Img.R3A_FOLIAGE, false, true); gateGold.castShadow = false; gateGold.fogK = 0.45f;
            Wood.wall(b, gateY, lvl.alp > 0);
        } else if (heaven) Ridge.temple(b, gateY);
        else {
            final float gy = gateY;
            java.util.Random rg = new java.util.Random(77);
            float y = -0.6f;
            int row = 0;
            while (y < 12.4f) {                                                   // muraglia da castello: più alta del bosco ma non una torre fino al cielo
                float sh = y < 6f ? 0.8f + 0.25f * rg.nextFloat() : 1.0f + 0.35f * rg.nextFloat();
                float x = -26f - rg.nextFloat() * 1.2f;
                while (x < 26f) {                                                 // larga oltre il bosco: dai lati non si vede oltre
                    float sw = sh * (1.1f + 0.9f * rg.nextFloat());
                    float cx = x + sw / 2;
                    boolean inDoorRows = y < gy + 3.7f && y + sh > gy + 0.05f;
                    // una pietra che invade il vano del portone si taglia al bordo del vano, invece di sparire lasciando un buco
                    float[][] parts = !inDoorRows || x >= 1.3f || x + sw <= -1.3f ? new float[][] {{x, sw}}
                            : new float[][] {{x, -1.3f - x}, {1.3f, x + sw - 1.3f}};
                    for (float[] pt : parts) {
                    if (pt[1] < 0.12f) continue;
                    float pcx = pt[0] + pt[1] / 2, psw = pt[1];
                    {
                        float t = (y < 7f ? 0.7f : 0.6f) + 0.22f * rg.nextFloat();             // pietre di toni diversi, più scure in alto (in ombra)
                        float warm = rg.nextFloat();
                        b.colorf(t * (0.98f + 0.06f * warm), t * (0.93f + 0.05f * rg.nextFloat()), t * (0.84f + 0.08f * rg.nextFloat()));
                        int mk = b.mark();
                        float d = 0.9f + 0.4f * rg.nextFloat();
                        if (y < 7f && Math.abs(pcx) < 8f) b.roundBox(pcx, y + sh / 2, 0.15f * rg.nextFloat(), psw * 0.97f, sh * 0.96f, d, Math.min(psw, sh) * 0.18f, 63, 1);
                        else b.box(pcx, y + sh / 2, 0.2f * rg.nextFloat(), psw * 0.97f, sh * 0.96f, d);
                        b.rough(mk, Math.min(psw, sh) * 0.09f, 1.3f, 300 + row);
                    }
                    }
                    x += sw;
                }
                y += sh;
                row++;
            }
            // malta scura dietro le pietre, continua fin sul bordo del vano del portone (prima tra pilastro e malta restava
            // una fessura da cui si vedeva il cielo), e un secondo muro pieno più indietro: nessun buco verso l'esterno
            float top0 = y;
            b.colorf(0.42f, 0.4f, 0.37f);
            float hb = top0 + 1.2f;
            b.box(-14.15f, hb / 2 - 0.7f, 0.55f, 25.7f, hb + 0.6f, 0.4f);                        // da x -27 a -1.3
            b.box(14.15f, hb / 2 - 0.7f, 0.55f, 25.7f, hb + 0.6f, 0.4f);
            b.box(0, (gy + 3.6f + hb) / 2, 0.55f, 2.7f, hb - gy - 3.6f, 0.4f);                  // sopra il vano
            b.box(0, (gy - 1.0f) / 2, 0.55f, 2.7f, gy + 1.0f, 0.4f);                             // sotto la soglia
            b.colorf(0.2f, 0.19f, 0.18f);
            b.box(-14.6f, hb / 2 - 0.7f, 7.0f, 26.8f, hb + 0.6f, 0.4f);                          // muro di fondo, dietro il corridoio
            b.box(14.6f, hb / 2 - 0.7f, 7.0f, 26.8f, hb + 0.6f, 0.4f);
            b.box(0, (gy + 3.6f + hb) / 2, 7.0f, 2.4f, hb - gy - 3.6f, 0.4f);
            for (int sd = -1; sd <= 1; sd += 2) b.box(sd * 27.2f, hb / 2 - 0.7f, 3.8f, 0.4f, hb + 0.6f, 6.8f);   // fianchi chiusi
            // cornice sporgente e merli in cima, con le feritoie: si legge come le mura di un castello, non come una lastra
            float top = y;
            b.colorf(0.74f, 0.71f, 0.65f);
            { int mk = b.mark(); b.box(0, top + 0.18f, -0.15f, 54f, 0.36f, 1.5f); b.rough(mk, 0.05f, 1.5f, 501); }
            b.colorf(0.62f, 0.6f, 0.55f);
            { int mk = b.mark(); b.box(0, top + 0.75f, 0.35f, 54f, 0.8f, 1.0f); b.rough(mk, 0.06f, 1.5f, 502); }       // parapetto dietro i merli
            for (float mx = -26.2f; mx < 26.4f; mx += 1.8f) {
                float t = 0.66f + 0.18f * rg.nextFloat();
                b.colorf(t, t * 0.96f, t * 0.88f);
                int mk = b.mark();
                b.roundBox(mx, top + 1.0f, -0.1f, 1.05f, 1.3f, 1.1f, 0.08f, 63, 1);
                b.rough(mk, 0.07f, 1.4f, 510 + (int) (mx * 3));
                b.colorf(0.12f, 0.11f, 0.1f);
                b.box(mx, top + 1.05f, -0.66f, 0.12f, 0.55f, 0.02f);                                 // feritoia
            }
            // arco: pilastri e architrave più chiari
            b.colorf(1.02f, 1.0f, 0.96f);
            for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 4; k++) { int mk = b.mark(); b.roundBox(side * 1.6f, gy + 0.45f + k * 0.9f, -0.1f, 0.62f, 0.88f, 1.2f, 0.1f, 63, 1); b.rough(mk, 0.04f, 2f, 400 + k + side * 9); }
            for (int i = 0; i < 5; i++) { int mk = b.mark(); b.roundBox(-1.68f + i * 0.84f, gy + 3.95f, -0.1f, 0.82f, 0.8f, 1.25f, 0.1f, 63, 1); b.rough(mk, 0.04f, 2f, 420 + i); }
            // corridoio dietro i battenti: pareti e volta scure
            b.colorf(0.16f, 0.15f, 0.14f);
            b.box(-1.45f, gy + 1.9f, 3.2f, 0.3f, 3.8f, 6.4f);
            b.box(1.45f, gy + 1.9f, 3.2f, 0.3f, 3.8f, 6.4f);
            b.box(0, gy + 3.75f, 3.2f, 2.9f, 0.3f, 6.4f);
            b.box(0, gy - 0.05f, 3.2f, 2.9f, 0.1f, 6.4f);
        }
        gateStone = b.build(lvl.eden ? Img.R3E_MARBLE : heaven && !lvl.wood ? Img.R3H_MARBLE : Img.R3_ROCK, false, true);
        gateStone.castShadow = false; gateStone.snow = 0.85f * snowAt(lvl.flagZ);
        gateStone.fogK = 0.45f;                // da lontano resta una muraglia di pietra velata, non un rettangolo bianco
        b = new MeshBuilder().color(255, 248, 230);                          // la luce in fondo al corridoio
        b.quad(-1.3f, 0, 6.3f, 1.3f, 0, 6.3f, 1.3f, 3.6f, 6.3f, -1.3f, 3.6f, 6.3f, 0, 0, -1, 0, 0, 1, 1);
        gateLight = b.build(-1, false, false);
        gateStone.spec = 0.07f; gateStone.shine = 14f;
        b = new MeshBuilder();                                                // battente: cardine sull'origine, si estende verso x positivo
        if (lvl.eden) Eden.door(b); else
        b.box(0.64f, 1.8f, 0, 1.4f, 3.9f, 0.12f);           // un po' più largo e alto del vano: i battenti si sovrappongono, niente fessure
        gateDoor = b.build(lvl.eden ? Img.R3E_GOLD : Img.R3_WOOD, false, true);
        gateDoor.spec = lvl.eden ? 0.95f : 0.12f; gateDoor.shine = lvl.eden ? 26f : 18f;

    }

    /** Punta a tre facce: base centrata in P, direzione D, lunghezza len, mezza larghezza w. */
    private static void spike(MeshBuilder b, float px, float py, float pz, float dx, float dy, float dz, float len, float w, float[] c0, float[] c1) {
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= l; dy /= l; dz /= l;
        // due assi perpendicolari a D
        float ax = Math.abs(dy) < 0.9f ? 0 : 1, ay = Math.abs(dy) < 0.9f ? 1 : 0;
        float e1x = dy * 0 - dz * ay, e1y = dz * ax - dx * 0, e1z = dx * ay - dy * ax;
        float el = (float) Math.sqrt(e1x * e1x + e1y * e1y + e1z * e1z);
        e1x /= el; e1y /= el; e1z /= el;
        float e2x = dy * e1z - dz * e1y, e2y = dz * e1x - dx * e1z, e2z = dx * e1y - dy * e1x;
        float[][] base = new float[3][3];
        for (int i = 0; i < 3; i++) {
            float a = i * 2.0944f, c = (float) Math.cos(a) * w, s2 = (float) Math.sin(a) * w;
            base[i][0] = px + e1x * c + e2x * s2; base[i][1] = py + e1y * c + e2y * s2; base[i][2] = pz + e1z * c + e2z * s2;
        }
        float tx = px + dx * len, ty = py + dy * len, tz = pz + dz * len;
        for (int i = 0; i < 3; i++) {
            float[] a = base[i], c = base[(i + 1) % 3];
            float ux = c[0] - a[0], uy = c[1] - a[1], uz = c[2] - a[2], vx = tx - a[0], vy = ty - a[1], vz = tz - a[2];
            float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            nx /= nl; ny /= nl; nz /= nl;
            float mx = (a[0] + c[0]) / 2 - px, my = (a[1] + c[1]) / 2 - py, mz = (a[2] + c[2]) / 2 - pz;
            if (nx * mx + ny * my + nz * mz < 0) { nx = -nx; ny = -ny; nz = -nz; }
            b.colorf(c0[0], c0[1], c0[2]);
            b.vert(a[0], a[1], a[2], nx, ny, nz, 0.5f, 0.5f);
            b.vert(c[0], c[1], c[2], nx, ny, nz, 0.5f, 0.5f);
            b.colorf(c1[0], c1[1], c1[2]);
            b.vert(tx, ty, tz, nx, ny, nz, 0.5f, 0.5f);
        }
    }

    private static float[] rgb(int r, int g, int b) {
        return new float[] {r / 255f, g / 255f, b / 255f};
    }

    private static float[] mix(float[] a, float[] b, float t, float k) {
        return new float[] {(a[0] + (b[0] - a[0]) * t) * k, (a[1] + (b[1] - a[1]) * t) * k, (a[2] + (b[2] - a[2]) * t) * k};
    }

    /** Ellissoide con sfumatura dal basso (bot) all'alto (top) e normali morbide. */
    private static void gball(MeshBuilder b, float cx, float cy, float cz, float rx, float ry, float rz, int segs, int rings, float[] bot, float[] top) {
        float[][] p = new float[(rings + 1) * (segs + 1)][6];
        for (int i = 0; i <= rings; i++) {
            double a = Math.PI * i / rings;
            for (int j = 0; j <= segs; j++) {
                double t = 2 * Math.PI * j / segs;
                float ux = (float) (Math.sin(a) * Math.cos(t)), uy = (float) Math.cos(a), uz = (float) (Math.sin(a) * Math.sin(t));
                float[] q = p[i * (segs + 1) + j];
                q[0] = cx + ux * rx; q[1] = cy + uy * ry; q[2] = cz + uz * rz;
                float nx = ux / rx, ny = uy / ry, nz = uz / rz, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                q[3] = nx / l; q[4] = ny / l; q[5] = nz / l;
            }
        }
        for (int i = 0; i < rings; i++) {
            for (int j = 0; j < segs; j++) {
                float[][] qs = {p[i * (segs + 1) + j], p[(i + 1) * (segs + 1) + j], p[(i + 1) * (segs + 1) + j + 1], p[i * (segs + 1) + j + 1]};
                int[] ord = {0, 1, 2, 0, 2, 3};
                for (int k : ord) {
                    float[] q = qs[k];
                    float t = sm((q[4] + 0.6f) / 1.6f);
                    b.colorf(bot[0] + (top[0] - bot[0]) * t, bot[1] + (top[1] - bot[1]) * t, bot[2] + (top[2] - bot[2]) * t);
                    b.vert(q[0], q[1], q[2], q[3], q[4], q[5], 0.5f, 0.5f);
                }
            }
        }
    }

    /** Penna piatta: striscia che parte da (ox,oy,oz) in direzione angolo ang nel piano XZ, si assottiglia e si solleva in punta. */
    private static void feather(MeshBuilder b, float ox, float oy, float oz, float ang, float len, float wid, float rise, float[] c0, float[] c1) {
        float dx = (float) Math.cos(ang), dz = (float) Math.sin(ang), px = -dz, pz = dx;
        int n = 4;
        float[][] l = new float[n + 1][3], r = new float[n + 1][3];
        for (int i = 0; i <= n; i++) {
            float t = i / (float) n, w = wid * (float) Math.sqrt(Math.max(0.02f, 1f - t * t * 0.9f)) * (0.55f + 0.45f * (1 - t * 0.3f));
            float cx = ox + dx * len * t, cz = oz + dz * len * t, cy = oy + rise * t * t;
            l[i][0] = cx + px * w; l[i][1] = cy; l[i][2] = cz + pz * w;
            r[i][0] = cx - px * w; r[i][1] = cy; r[i][2] = cz - pz * w;
        }
        for (int i = 0; i < n; i++) {
            float t0 = i / (float) n, t1 = (i + 1) / (float) n;
            float[][] q = {l[i], r[i], r[i + 1], l[i + 1]};
            float[] cc = {t0, t0, t1, t1};
            int[] ord = {0, 1, 2, 0, 2, 3};
            for (int k : ord) {
                float[] col = mix(c0, c1, cc[k], 1f);
                b.colorf(col[0], col[1], col[2]);
                b.vert(q[k][0], q[k][1], q[k][2], 0, 1, 0, 0.5f, 0.5f);
            }
        }
    }

    // ------------------------------------------------------------------ fotogramma

    private SkyfallScene skyScene;

    private boolean rehearsing;

    /** Spostamento dell'occhio (di lato, in su, in avanti) per non avere mai una parete tra la camera e il robot, e quello verso cui sta andando. */
    private final float[] eyeAdj = new float[3], eyeWant = new float[3];

    /** Quanto passa libera la vista dall'occhio al robot (metri dal terreno nel punto più stretto; negativo = coperta). */
    private float clearView(World3D w, float ex, float ey, float ez) {
        float hx = w.px + turnAt(w.pz), hy = w.py + 1.0f + bendAt(w.pz), hz = w.pz, best = 99f;
        for (int i = 0; i < 12; i++) {
            float t = i / 12.3f, z = ez + (hz - ez) * t, y = ey + (hy - ey) * t, x = ex + (hx - ex) * t, off = turnAt(z), b = bendAt(z), side = 0.9f * (1f - t) + 0.15f;
            for (int s = -1; s <= 1; s++) {
                float lx = x + s * side - off;
                if (t < 0.95f && w.touches(x + s * side * 0.6f - off, y - b, z, 0.12f)) best = Math.min(best, -1f);      // isole, colonne, pilastri
                if (Math.abs(lx) <= HALF) {                                    // sul sentiero: un gradone appena dietro al robot
                    if (s != 0 && t > 0.3f || hz - z < 0.35f) continue;
                    int h = vis(w, (int) Math.floor(lx + HALF), (int) Math.floor(z));
                    if (h > 0) best = Math.min(best, y - b - h + (t < 0.3f ? -1.4f + 5.8f * t : 0.35f));          // l'occhio sta ben staccato dai gradoni che ha sotto
                    continue;
                }
                best = Math.min(best, y - b - w.flank.y(lx, z));
            }
        }
        return best;
    }

    /** Velocità con cui si muovono le grandezze della camera (di lato, altezza dell'occhio, quota di riferimento, i tre scarti). */
    private final float[] camVel = new float[7];

    /** Insegue want senza strappi, partendo e fermandosi con dolcezza, in circa t secondi (molla smorzata, a 60 fotogrammi al secondo). */
    private float damp(float cur, float want, int slot, float t) {
        float o = 2f / t, dt = 1f / 60f, x = o * dt, ex = 1f / (1f + x + 0.48f * x * x + 0.235f * x * x * x), d = cur - want, tmp = (camVel[slot] + o * d) * dt;
        camVel[slot] = (camVel[slot] - o * tmp) * ex;
        return want + (d + tmp) * ex;
    }

    private float steady, steadyWant, steadyT, camRise;

    /**
     * Quota di riferimento della camera nei livelli aperti: ferma mentre si salta e si passa su gradini e massi, si sposta solo quando il robot
     * si è fermato davvero a un altro piano (o ne è lontano), e lo fa piano.
     */
    private AlpsArt alpsArt;
    private float slotK; private float[] slot;

    private float steadyBase(World3D w) {
        if (camEyeInit && (w.grip || w.cable >= 0)) { steadyWant = w.py + (w.grip ? 0.15f : -0.4f); steady = damp(steady, steadyWant, 2, 0.34f); steadyT = 0f; return steady; }
        float at = Math.max(-1f, w.py);
        if (!camEyeInit) { steady = steadyWant = Math.max(0f, w.groundY); steadyT = 0f; java.util.Arrays.fill(camVel, 0f); return steady; }
        float off = at - steadyWant;
        steadyT = w.onGround && Math.abs(off) > 0.6f ? steadyT + 1f / 60f : 0f;
        if (steadyT > 0.06f) { steadyWant = at; steadyT = 0f; }                      // è salito o sceso di piano
        if (off > 2.5f) steadyWant = at - 2.5f;                                         // oltre un salto normale: lo si accompagna
        if (off < -0.8f) steadyWant = at + 0.8f;
        float lag = Math.abs(steady - at);
        steady = damp(steady, steadyWant, 2, 0.40f - 0.20f * sm((lag - 1.4f) / 1.8f));      // più è indietro, più corre
        return steady;
    }

    private float hideT, holdT;

    /**
     * La camera sta ferma al suo posto. Solo se una parete copre il robot per più di un terzo di secondo si sposta, piano, dove lo si vede, e ci
     * resta almeno un secondo e mezzo; intanto la roccia davanti a lui si apre (covered).
     */
    private void seeHero(World3D w, float at, float here, float top, float eyeZ) {
        float base = camX + here + turnK * (eyeZ - at), plain = clearView(w, base, top + bendAt(eyeZ), eyeZ);
        boolean moved = eyeWant[0] != 0f || eyeWant[1] != 0f || eyeWant[2] != 0f;
        hideT = plain < 0.05f ? hideT + 1f / 60f : 0f;
        holdT -= 1f / 60f;
        if (moved && holdT <= 0f && plain > 0.7f) eyeWant[0] = eyeWant[1] = eyeWant[2] = 0f;
        else if (holdT <= 0f && (moved ? plain < 0.7f : hideT > 0.35f)) {
            float cost = 1e9f, sg = camX < 0 ? -1f : 1f, bx = 0, by = 0, bz = 0;
            for (int k = 0; k < 3; k++) for (int j = 0; j < 5; j++) for (int u = 0; u < 4; u++) {
                float dz = k * 1.2f, dx = -sg * j * 0.9f, dy = u * 1.3f, z = eyeZ + dz;
                float c = clearView(w, camX + dx + here + turnK * (z - at), top + dy + bendAt(z), z);
                float q = dz * 0.9f + j * 0.5f + u * 0.45f + (c < 0.4f ? 8f + 4f * (0.4f - Math.max(-3f, c)) : 0f);
                if (Math.abs(dx - eyeWant[0]) + Math.abs(dy - eyeWant[1]) + Math.abs(dz - eyeWant[2]) < 0.01f) q -= 1.5f;      // se il posto di prima va ancora bene non si muove
                if (q < cost) { cost = q; bx = dx; by = dy; bz = dz; }
            }
            if (bx != eyeWant[0] || by != eyeWant[1] || bz != eyeWant[2]) holdT = 1.5f;
            eyeWant[0] = bx; eyeWant[1] = by; eyeWant[2] = bz;
        }
        for (int i = 0; i < 3; i++) eyeAdj[i] = damp(eyeAdj[i], eyeWant[i], 3 + i, 0.8f);
        float z = eyeZ + eyeAdj[2], c = clearView(w, camX + eyeAdj[0] + here + turnK * (z - at), top + eyeAdj[1] + bendAt(z), z);
        // la roccia si apre solo quando il robot è davvero sparito dietro una parete o un'isola, e da quasi mezzo secondo
        int hid = c < 0.3f || covered > 0.01f ? hiddenParts(w, camX + eyeAdj[0] + here + turnK * (z - at), top + eyeAdj[1] + bendAt(z), z) : 0;
        goneT = hid >= 4 ? goneT + 1f / 60f : hid >= 3 && covered > 0.5f ? goneT : 0f;
        covered += ((goneT > 0.45f ? 1f : 0f) - covered) * 0.12f;
    }

    private float goneT;
    private static final float[][] BODY = {{0, 1.15f}, {0, 0.65f}, {0, 0.2f}, {-0.28f, 0.75f}, {0.28f, 0.75f}};

    /** Quante delle cinque parti del robot (testa, busto, piedi, braccia) non si vedono dall'occhio perché c'è di mezzo la montagna o un'isola. */
    private int hiddenParts(World3D w, float ex, float ey, float ez) {
        int n = 0;
        for (float[] p : BODY) {
            float hx = w.px + p[0] + turnAt(w.pz), hy = w.py + p[1] + bendAt(w.pz);
            for (int i = 1; i < 26; i++) {
                float u = i / 27f, z = ez + (w.pz - ez) * u, y = ey + (hy - ey) * u - bendAt(z), x = ex + (hx - ex) * u - turnAt(z);
                if (w.inRock(x, y, z) || w.touches(x, y, z, 0.02f)) { n++; break; }
            }
        }
        return n;
    }

    /** 1 = il robot è coperto anche dalla posizione migliore: la roccia davanti a lui si apre (Atmos.mood). */
    float covered;

    /**
     * Prova generale: disegna il livello tratto per tratto, da cima a fondo, senza far passare il tempo. Così vertici, immagini e modelli
     * arrivano sulla scheda grafica prima di cominciare; prima ci arrivavano la prima volta che entravano nell'inquadratura, e a ogni
     * oggetto nuovo il gioco si fermava un istante. at = punto raggiunto (0..1); restituisce il nuovo.
     */
    public float rehearse(World3D w, Gfx3D g, float aspect, float at) {
        if (w.sky != null || w.mini != null) { render(w, g, aspect); return 1f; }
        final float first = 0.6f, stride = 55f;
        if (at < first) {                                             // prima il terreno (il pezzo lungo), che fa avanzare la barra da sé
            build(w);
            return first;
        }
        float x = w.px, y = w.py, z = w.pz, gy = w.groundY, sh = w.shake;
        int step = Math.round((at - first) / (1f - first) * Math.max(1f, (float) Math.ceil(w.flagZ / stride)));
        w.pz = Math.min(w.flagZ, step * stride); w.px = 0; w.groundY = Math.max(0f, w.topAt(0, w.pz)); w.py = w.groundY;
        int h0 = w.hits.size();
        if (step == 0) for (int k = 0; k < 6; k++) w.hits.add(new float[] {0, 1f, w.pz + 3f, 0.05f, k, 0, 0, 1});            // anche gli effetti dei colpi
        rehearsing = true;
        try { render(w, g, aspect); } finally {
            rehearsing = false;
            while (w.hits.size() > h0) w.hits.remove(w.hits.size() - 1);
            w.px = x; w.py = y; w.pz = z; w.groundY = gy; w.shake = sh;
            camInit = false; camEyeInit = false; camEye = 0; java.util.Arrays.fill(eyeAdj, 0f); java.util.Arrays.fill(eyeWant, 0f); covered = hideT = holdT = goneT = 0f; lastEnemyT = -1f; liftT = -1f; turnK = Float.NaN;
        }
        return Math.min(1f, first + (1f - first) * (step + 1) / Math.max(1f, (float) Math.ceil(w.flagZ / stride)) + 1e-4f);
    }

    public void render(World3D w, Gfx3D g, float aspect) {
        if (w.mini != null) { w.mini.render(g, aspect); return; }      // i minigiochi hanno le loro scene
        if (w.sky != null) {                                          // caduta dal cielo: tutt'altra scena
            if (skyScene == null) skyScene = new SkyfallScene();
            skyScene.render(w, g, aspect);
            return;
        }
        if (builtFor != w.length) { cancelRestore(); build(w); }
        else if (anyFreed && restoreFreed(w, g)) { cancelRestore(); build(w); }   // si torna indietro dove il terreno era stato liberato

        // camera dietro le spalle: segue il giocatore, un po' meno di traverso, e l'altezza del terreno con dolcezza
        mazeK += (w.mazeView(w.pz) - mazeK) * 0.05f;        // nel labirinto la camera resta nel corridoio e sale sopra i muri
        float[] cv = caveAt(w.px, w.pz);
        caveK += ((cv != null ? 1f : 0f) - caveK) * 0.06f;           // in grotta la camera resta sotto la volta, nel corridoio
        float tx = w.px * (0.6f + 0.4f * mazeK), tz = w.pz;
        if (w.open) { float ax = Math.abs(w.px); tx = Math.signum(w.px) * (0.6f * Math.min(ax, 1.5f) + Math.max(0f, ax - 1.5f)); }       // fuori dal sentiero la camera gli va dietro
        if (w.twist != null) {                                       // preso dal tornado: il robot turbina, la camera resta sulla colonna
            if (!spun) { spun = true; spunZ = camInit ? camZ : tz; }
            spunZ += (w.twist.z - 1.5f - spunZ) * 0.12f;
            tx = 0.7f * w.twist.x; tz = spunZ;
        } else if (spun) {                                            // sputato fuori: torna da lui con calma
            spunZ += (tz - spunZ) * 0.16f;
            if (Math.abs(tz - spunZ) < 0.06f || w.state != World3D.PLAYING) spun = false; else tz = spunZ;
        }
        boolean inFork = false;
        float ftx = tx, sLo = -2.4f, sHi = 2.4f;                    // dove la camera guarda il terreno (nel bivio: solo il proprio ramo)
        for (float[] c : lvl.caves) {                                 // nel bivio la camera resta dalla parte del robot, mai dentro il costone
            if (w.pz < c[6] - 3f || w.pz > c[7] + 6.5f) continue;
            inFork = true;
            if (c[5] < 0) continue;                                   // galleria: la camera resta sul sentiero
            float wx = c[5] - HALF + 0.5f;
            int cs = caveSide(c);
            if (w.px < wx) sHi = wx - 0.5f - World3D.R - 0.02f; else sLo = wx + 0.5f + World3D.R + 0.02f;
            boolean inCaveSide = (w.px - wx) * cs > 0;
            // in grotta un po' verso la parete esterna: il costone resta di lato e si vede il fondo largo della caverna;
            // all'aperto oltre il sentiero, sul prato, staccata dal costone
            if (inCaveSide) ftx = cs < 0 ? Math.max(c[0] - 1.4f, Math.min(wx - 2.2f, w.px - 1.0f)) : Math.min(c[1] + 1.4f, Math.max(wx + 2.2f, w.px + 1.0f));
            else ftx = cs < 0 ? Math.max(wx + 3.2f, w.px + 1.2f) : Math.min(wx - 3.2f, w.px - 1.2f);
        }
        forkK += ((inFork ? 1f : 0f) - forkK) * 0.025f;
        // scarto laterale della camera nel bivio, filtrato a parte: entrando, cambiando ramo e uscendo scivola con calma, mai a scatti
        float fOff = inFork ? (ftx - tx) * (forkK * forkK * (3 - 2 * forkK)) : 0f;
        if (!camInit) forkOff = fOff;
        forkOff += (fOff - forkOff) * 0.035f;
        tx += forkOff;
        boolean wantBack = w.pz < w.camBackUntil && !w.boulderStuck();     // finita la fuga (masso incagliato) la camera torna dietro con calma
        if (!camInit) { camX = tx; camZ = tz; camY = w.groundY; camInit = true; backK = wantBack ? 1 : 0; }
        backK += ((wantBack ? 1f : 0f) - backK) * 0.035f;            // si gira con calma alla fine della fuga
        back = backK > 0.5f;
        if (w.open) camX = damp(camX, tx, 0, 0.28f); else camX += (tx - camX) * 0.25f;
        camZ = tz;
        // la camera sta sopra anche a ciò che c'è sotto di lei (6 m dietro il robot): niente terrazze che le passano attraverso
        int cp = Math.max(0, Math.min(CAM_NAMES.length - 1, camPreset));
        float cBack = CAM_BACK[cp];
        // fuori dal sentiero, con un'isola alta alle spalle, la camera si avvicina invece di salire a picco
        boolean aside = w.open && !back && Math.abs(w.px) > HALF + 0.6f;
        if (w.open) {
            float want = 0f;
            if (aside) for (float d = 1f; d <= cBack + 0.01f; d += 0.5f) if (w.topBelow(w.px + (camX - w.px) * d / cBack, w.pz - d, w.py + 9f) > steady + CAM_EYE[cp] - 0.3f) { want = cBack - Math.max(2.6f, d - 0.8f); break; }
            pull = camInit && camEyeInit ? damp(pull, Math.max(0f, want), 6, 0.6f) : 0f; cBack -= pull;
        }
        float over = w.open ? w.py + 2.6f : 1e6f, behind = Math.max(0f, w.topBelow(Math.max(sLo, Math.min(sHi, camX)), camZ + (back ? 16f : -cBack), over));
        // quota "di riferimento": il terreno più basso nei dintorni del robot (1,5 m avanti e indietro). Salendo su un muretto la camera
        // non si muove; su un rialzo appena più lungo sale con il robot (con calma), così si vede che si è saliti
        float base = 99f;
        for (float dz = -1.5f; dz <= 1.51f; dz += 0.5f) {
            float h = w.topAt(w.twist != null ? 0f : w.px, w.pz + dz);
            if (h > -500f) base = Math.min(base, h);
        }
        if (w.open) base = steadyBase(w);
        else base = base > 98f ? Math.max(0, w.groundY) : Math.max(0f, Math.min(base, w.groundY));
        if (inFork) base = Math.max(0f, w.groundY);                   // nel bivio (scalinate, terrazze): la quota del piano dove sta il robot, senza sbalzi
        float mf = w.mazeFloor(w.pz); if (mf >= 0f) base = mf;        // nel labirinto la quota è quella del suo pavimento: saltando da un muro all'altro la camera sta ferma
        if (w.slide != null && w.slide.phase == Slide.FALLING) base = Math.max(base, Math.min(w.slide.H, w.py));      // nella frana la camera scende con lui, non prima
        // lo sguardo segue il terreno del robot (non la struttura alle spalle); l'occhio invece sale quanto basta perché la
        // linea fino alla testa del robot passi sopra le terrazze rimaste dietro: si guarda giù oltre il bordo, il robot resta visibile
        if (w.open) camY = base; else camY += ((back ? Math.max(base, behind) : base) - camY) * 0.06f;
        float head = base + 1.0f, eye = base + CAM_EYE[cp] + 1.0f * forkK;   // nel bivio un po' più alta: si guarda giù nei vuoti
        if (!back) {
            for (float d = 0.5f; d <= cBack + 0.01f; d += 0.5f) {
                float sx = w.px + (camX - w.px) * d / cBack;
                float h = Math.max(0f, w.topBelow(Math.max(sLo, Math.min(sHi, sx)), w.pz - d, w.open ? w.py + 3.4f : 1e6f));   // il costone accanto non conta
                if (h >= base + 2.5f) eye = Math.max(eye, head + (h + 0.45f - head) * cBack / d);   // solo gli ostacoli alti fanno alzare l'occhio
            }
            eye = Math.min(eye, base + (aside ? CAM_EYE[cp] + 1.8f : Math.max(11f, CAM_EYE[cp] + 5f)));
            eye = eye + (base + 13f - eye) * mazeK;                         // nel labirinto: dall'alto, quasi a picco, come una mappa
            for (float[] c : lvl.caves)                                     // mai sopra la volta (col passaggio dolce dentro e fuori)
                if (w.pz - 6f > c[6] - 2f && w.pz - 6f < c[7] + 1f && w.px > c[0] - 0.5f && w.px < c[1] + 0.5f) {
                    float cap = Math.max(base + 2.4f, roofY(c, w.pz - 6f) - 1.1f);
                    float under = w.pz > c[3] ? 1f : 0f;                     // il robot è già uscito ma l'occhio, sei metri dietro, è ancora sotto la volta: resta basso finché non esce anche lui
                    eye += (Math.min(eye, cap) - eye) * Math.min(1f, Math.max(under, caveK * 1.5f));
                }
        }
        if (!camEyeInit) { camEye = eye; camRise = eye - base; camEyeInit = true; }
        if (w.open) { camRise = damp(camRise, eye - base, 1, 0.55f); camEye = base + camRise; }      // l'occhio si muove insieme alla quota di riferimento, non dopo
        else camEye += (eye - camEye) * (eye > camEye ? 0.18f : 0.06f);       // sale in fretta (mai coperto), scende con calma
        float lift = w.open ? 0f : Math.max(0, w.py - camY - 1.6f) * 0.35f * (1f - mazeK);          // un muretto o un salto normale non spostano la camera
        float bk = backK * backK * (3 - 2 * backK);
        float eyeY = back ? camY + 3.3f : camEye;
        // davanti al robot, più in alto, guardando indietro: si vede il masso che arriva e il robot che corre verso lo schermo
        // nella fuga la camera sta lontana e alta davanti al robot: gli ostacoli verso cui corre si vedono con 2-3 secondi d'anticipo
        float shk = w.shake * 0.1f * (float) Math.sin(w.time * 53f), shx = w.shake * 0.07f * (float) Math.sin(w.time * 41f + 1f);   // il masso che sfonda fa tremare la camera
        float skiUp = Levels3W.isSki(w.levelNo) ? 2.4f : 0f;           // discesa sugli sci: camera più alta e un poco più indietro
        float eyeZ = camZ - cBack - skiUp * 0.4f + 4.8f * mazeK + 21f * bk, lookZ = camZ + CAM_AHEAD[cp] - 1.6f * mazeK - 2.5f * bk;
        // la camera segue i dossi del terreno come tutto il resto (occhio e punto guardato, ognuno alla sua quota)
        Mat4.lookAt(view, camX * (1 - 0.6f * bk) + shx + turnAt(eyeZ), eyeY + lift + shk + 5.2f * bk + skiUp + bendAt(eyeZ), eyeZ,
                (camX * (0.9f + 0.1f * mazeK) + forkK * (w.px - camX) * 0.5f) * (1 - 0.6f * bk) + turnAt(lookZ), camY + CAM_LOOKY[cp] + lift - 0.3f * bk - mazeK - 0.7f * forkK + bendAt(lookZ), lookZ);
        if (heaven && hillsOn && !back) {
            // nelle curve la camera sta sulla tangente del sentiero nel punto del robot, non sulla corda tra dietro e davanti: con la corda
            // il robot, andando dritto, si spostava da solo di lato sullo schermo e sembrava spinto dal vento
            float at = spun ? camZ : w.pz, here = turnAt(at), sl = (turnAt(at + 2.5f) - turnAt(at - 2.5f)) / 5f;
            if (Float.isNaN(turnK) || Math.abs(sl - turnK) > 0.5f) turnK = sl;
            turnK += (sl - turnK) * (w.open ? 0.05f : 0.12f);
            float top = eyeY + lift, ex = camX;
            float[] sl0 = null; for (float[] q : w.slots) if (w.pz > q[0] - 0.4f && w.pz < q[1] + 0.3f) sl0 = q;
            slotK += ((sl0 != null ? sm((sl0[3] - 0.8f - w.py) / 2.6f) : 0f) - slotK) * 0.07f; if (sl0 != null) slot = sl0;
            if (w.open && slotK < 0.25f) {
                seeHero(w, at, here, top, eyeZ);
                ex += eyeAdj[0]; top += eyeAdj[1]; eyeZ += eyeAdj[2];
            }
            float lookY = camY + CAM_LOOKY[cp] + lift;
            if (slot != null && slotK > 0.002f) {      // in fondo alla fenditura: l'occhio passa sopra il varco, quasi a picco; dietro le spalle avrebbe la roccia
                float k = sm(slotK); eyeZ += (slot[0] + 0.25f - eyeZ) * k; top += (slot[3] + 3.4f - top) * k; ex += (0.5f * w.px - ex) * k; lookZ += (slot[0] + 2.1f - lookZ) * k; lookY += (slot[2] + 0.4f - lookY) * k;
            }
            float sk = hill[256] * turnK / (float) Math.sqrt(1f + turnK * turnK);       // curva vera: chi sta di lato gira col sentiero, e la camera con lui
            Mat4.lookAt(view, ex + shx + here + turnK * (eyeZ - at), top + shk + bendAt(eyeZ), eyeZ - sk * arm(ex),
                    camX * 0.95f + here + turnK * (lookZ - at), lookY + bendAt(lookZ), lookZ - sk * arm(camX) * 0.95f);
        }
        ski = Levels3W.isSki(w.levelNo);
        if (ski) {                                                    // discesa: il mondo si inclina attorno al robot, davanti la pista scende
            Mat4.translate(view, w.px, w.py, w.pz);
            Mat4.rotateX(view, SKI_SLOPE);
            Mat4.translate(view, -w.px, -w.py, -w.pz);
            Mat4.setIdentity(a2);                                     // e la camera guarda un poco più in basso, lungo la pista
            Mat4.rotateX(a2, SKI_PITCH);
            Mat4.mul(skiTmp, a2, view);
            System.arraycopy(skiTmp, 0, view, 0, 16);
        }
        nearZ = back ? w.pz - 60f : w.pz - 4f;
        farZ = back ? w.pz + 34f : w.pz + 120f;                       // tutto quello che c'è tra il robot e la camera va disegnato
        Mat4.perspective(proj, 58f, aspect, 0.3f, 400f);
        boolean dark = isle == 18 || dry == 24;
        float fk = 0.4f * caveK;                                      // in grotta la foschia è buio
        float fq = heaven ? skyDecor.gloom : 0f;
        g.begin(view, proj, fogR + (0.05f - fogR) * fk + (0.40f * hourK() - fogR) * fq, fogG + (0.055f - fogG) * fk + (0.42f * hourK() - fogG) * fq, fogB + (0.07f - fogB) * fk + (0.50f * hourK() - fogB) * fq, hazeNear(), hazeFar(),
                dark ? 0.97f : heaven ? 0.80f : 0.9f);                     // cielo: foschia più rada, sennò tutto sbianca   // in miniera si vedono le pareti più lontano
        // luce del mondo: più bassa e colorata di prima, così luci vicine, chiarori e particelle si leggono come nel rogo
        grade(g, 0.80f, 0.80f, 0.58f);                                   // estate: sottobosco fondo, sole che filtra
        if (heaven) { float q = skyDecor.gloom; grade(g, hour.light(0, q), hour.light(1, q), hour.light(2, q)); }                        // cielo: ore d'oro, le nuvole mostrano il volume
        else if (spring) grade(g, 0.84f, 0.70f, 0.74f);                   // primavera: alba rosata
        else if (autumn) grade(g, 0.94f, 0.72f, 0.50f);                   // autunno: sole basso
        if (hillsOn) g.bend(hill, hillZ0, hillK);
        if (aurora) grade(g, 0.27f, 0.40f, 0.63f);                        // notte polare
        if (fire) grade(g, 1.45f, 0.95f, 0.74f);
        if (isle == 14) grade(g, 0.74f, 0.80f, 0.62f);
        if (isle == 16) grade(g, 0.92f, 0.52f, 0.36f);
        if (isle == 18) grade(g, 0.17f, 0.27f, 0.50f);
        if (dry == 20) grade(g, 0.52f, 0.40f, 0.29f);                     // deserto: tramonto nella sabbia
        if (dry == 22) grade(g, 0.40f, 0.33f, 0.31f);                     // fabbrica: turno di notte
        if (dry == 24) grade(g, 1.18f, 1.02f, 0.88f);                     // miniera: la luce la fanno le lanterne
        if (caveK > 0.01f) g.grade(gR * (1 - 0.1f * caveK), gG * (1 - 0.08f * caveK), gB * (1 - 0.03f * caveK));   // dentro la grotta anche il robot sta in penombra
        g.time(w.time);
        fireLights(w, g);
        atmos.mood(w, g);
        if (heaven && skyFx.flash > 0.01f) g.grade(gR * (1f + 0.9f * skyFx.flash), gG * (1f + 1.0f * skyFx.flash), gB * (1f + 1.25f * skyFx.flash));     // il fulmine rischiara tutto

        g.backdrop(sky);
        if (heaven && skyDecor.gloom > 0.02f) {                          // la bufera copre anche il cielo: un velo di piombo davanti al fondale
            if (stormVeil == null) {
                MeshBuilder b = new MeshBuilder().color(74, 80, 98);
                b.quad(-620, -30, 0, 620, -30, 0, 620, 260, 0, -620, 260, 0, 0, 0, -1, 0, 0, 1, 1);
                stormVeil = b.build(-1, true, false); stormVeil.noBend = true; stormVeil.castShadow = false;
            }
            float vk = hourK() + 1.5f * skyFx.flash;
            Mat4.setIdentity(m); Mat4.translate(m, turnAt(eyeZ), bendAt(eyeZ), camZ + 130f);
            g.draw(stormVeil, m, vk, vk, vk, 0.94f * skyDecor.gloom, 1);
        }
        if (aurora) {
            for (int k = 0; k < 3; k++) {                  // tre tende che ondeggiano e pulsano lentamente
                float tt = w.time * (0.12f + 0.05f * k) + k * 2.1f;
                Mat4.setIdentity(m);
                Mat4.translate(m, camX * 0.3f + 50f * (float) Math.sin(tt) + (k - 1) * 90f, 2f + k * 4f, camZ + 262f + k * 6f);
                Mat4.scale(m, 1f + 0.18f * (float) Math.sin(tt * 1.7f + k), 0.7f + 0.12f * (float) Math.sin(tt * 1.3f + 1.0f + k), 1f);
                float a = 0.5f + 0.3f * (float) Math.sin(w.time * 0.5f + k * 1.9f);
                g.draw(curtain, m, 1, 1, 1, a, 1);
            }
        }
        Mat4.setIdentity(m);
        if (ski) {                                                    // le montagne lontane restano dritte (la pendenza è solo della pista)
            Mat4.translate(m, w.px, w.py, w.pz);
            Mat4.rotateX(m, -SKI_SLOPE);
            Mat4.translate(m, -w.px, -w.py - 14f, -w.pz);
        }
        Mat4.translate(m, camX * 0.3f, heaven ? -34f : 0f, camZ + (back ? -230f : 230f));
        if (aurora) Mat4.scale(m, 1f, 0.5f, 1f);          // montagne basse: lasciano vedere l'aurora tra gli alberi
        if (heaven) { hour.far(this, w, g, m); ridge.draw(g, ident, skyFx.flash, skyDecor.gloom, hour); }
        else g.draw(mountains, m, 1, 1, 1, 1, aurora ? 0.35f : isle == 18 || dry == 24 ? 0.15f : 1);
        // (le montagne sono già ritoccate nella texture)

        if (!heaven) g.draw(pitFloor, ident, 1, 1, 1, 1, isle == 18 ? 0.1f : jungle || spring ? 0.2f : fire || w.levelNo == 96 ? 1f : 0f);
        if (pitWater != null) {
            Mat4.setIdentity(m);
            Mat4.translate(m, 0.18f * (float) Math.sin(w.time * 0.7f), -0.7f + 0.03f * (float) Math.sin(w.time * 1.9f), 0.25f * (float) Math.sin(w.time * 0.5f));
            g.draw(pitWater, m, 1, 1, 1, jungle || spring ? 0.62f : 0.5f, isle == 18 ? 0.12f : jungle || spring ? 0.22f : 0.7f);
        }
        float vz0 = back ? camZ - 105f : camZ - 10f, vz1 = back ? camZ + 14f : camZ + 105f;
        for (int c = 0; c < nChunks; c++) {
            float cz0 = zBase + c * CH, cz1 = cz0 + CH;
            if (cz1 < vz0 || cz0 > vz1) continue;
            if (w.open) for (int k : w.wood ? PEEK_WOOD : PEEK_KINDS) if (land[k][c] != null) land[k][c].peek = cz0 < w.pz + 0.5f && cz1 > w.pz - 13f;      // solo la roccia vicina paga l'apertura
            boolean farChunk = back ? cz1 < camZ - 68f : cz0 > camZ + 68f;          // in lontananza erba, fiori e piccoli oggetti non si distinguono: non si disegnano
            for (int k = 0; k < K_N; k++) {
                if (farChunk && (k == K_TUFT || k == K_FERN || k == K_FLOWER || k == K_PROP || k == K_GLOW)) continue;
                if (ski && (k == K_TUFT || k == K_FERN || k == K_FLOWER || k == K_GLOW)) continue;      // pista battuta: solo neve
                if (k != K_RAY && k != K_TRAIL && land[k][c] != null) {
                    float tk = w.eden ? k == K_STONE || k == K_ROCK ? 0.80f : 1f : heaven && (k == K_STONE || k == K_ROCK) ? 0.72f : 1f, tb = w.eden ? k == K_STONE || k == K_ROCK ? 1.09f : 1f : heaven ? k == K_GRASS || k == K_BANK || k == K_TUFT ? 1.12f : 1.05f : 1f;       // pietra non bruciata, erba meno gialla            
                    if (fire) {                                          // rogo: massi di basalto, chiome che si leggono anche in ombra
                        float ft = k == 2 ? 0.42f : k == K_TRUNK ? 1.1f : k == K_CROWN || k == K_FIR ? 1.9f : k == K_BLOB ? 1.5f : 1f;
                        g.draw(land[k][c], ident, ft, ft * (k == 2 ? 0.88f : 0.92f), ft * (k == 2 ? 0.82f : 0.84f), 1, k == K_GLOW ? 0.7f : k == K_DIRT ? 0.3f : 0);
                        continue;
                    }
                    boolean dune = w.land > 0 && (k == K_GRASS || w.land == 1 && k == K_DIRT);      // sabbia asciutta al sole: color sabbia, non bianca
                    if (dune) tk *= 0.70f;
                    g.draw(land[k][c], ident, tk, dune ? tk * 0.95f : tk, tk * tb * (dune ? 0.86f : 1f), 1, k == K_GLOW ? w.wood ? 0f : 0.6f : fire && k == K_DIRT ? 0.45f : 0);
                }
            }
        }

        for (int c = 0; c < nChunks; c++) {
            float cz0 = zBase + c * CH;
            if (!ski && land[K_TRAIL][c] != null && cz0 + CH >= vz0 && cz0 <= vz1) { if (w.alp == 2) { } else if (w.alp > 0) g.draw(land[K_TRAIL][c], ident, 0.92f, 1.06f, 1.52f, 1, 0); else g.draw(land[K_TRAIL][c], ident, 1, 1, 1, 1, 0); }
        }
        freeBehind(w, g);
        earth.draw(w, g, ident);

        float near = nearZ, far = farZ;      // gli oggetti tra la camera e il robot finirebbero enormi in primo piano
        if (heaven) { crag.rafts(w, g, nearZ, farZ); crag.spans(w, g, ident, nearZ, farZ); }
        if (heaven) ridge.drawCumuli(g, ident, skyFx.flash, skyDecor.gloom, hour);                         // subito dopo la roccia: tutto il resto sta sul sentiero, davanti ai cumuli
        for (int z = Math.max(0, (int) near); z < Math.min(w.length, (int) far); z++) {
            for (int x = 0; x < W; x++) {
                if (!w.crate[z * W + x]) continue;
                if (w.crateN != null) {                                  // pila, da terra o sospesa: scende di un posto quando se ne rompe una
                    int k = z * W + x; float b = w.height[k] == World3D.PIT ? w.crateBase(k) : w.crateBase(k) + (w.crateBase(k) == 0 ? bumpAt(x - HALF + 0.5f, z + 0.5f) : 0f) - 0.03f;
                    for (int i = 0; i < w.crateCount(k); i++) { Mat4.setIdentity(m); Mat4.translate(m, x - HALF + 0.5f, b + i + w.crateDrop[k], z + 0.5f); drawIslandCrate(w, g, k); }
                    continue;
                }
                Mat4.setIdentity(m);
                Mat4.translate(m, x - HALF + 0.5f, bumpAt(x - HALF + 0.5f, z + 0.5f) - 0.03f, z + 0.5f);
                if (w.crateKind != null) { drawIslandCrate(w, g, z * W + x); continue; }
                g.draw(crate, m, 1, 1, 1, 1, fire ? 0.12f : spring || heaven ? 0.1f : autumn ? 0 : aurora ? 0.08f : 0.06f);
                if (crateStar != null) g.draw(crateStar, m, 1, 1, 1, 1, 0.92f);
            }
        }

        // traguardo: il portone si apre quando il livello è completato
        float open = sm(w.gateOpen) * 1.9f, gz = w.flagZ + 0.5f;
        Mat4.setIdentity(m);
        Mat4.translate(m, 0, 0, gz);
        g.draw(gateStone, m, 1, 1, 1, 1, 0);
        if (gateGold != null) g.draw(gateGold, m, 1, 1, 1, 1, w.wood ? 0f : 0.08f);
        Mat4.translate(m, 0, gateY, 0);
        g.draw(gateLight, m, 1, 1, 1, 1, 1);
        Mat4.setIdentity(m);
        Mat4.translate(m, -1.3f, gateY, gz);
        Mat4.rotateY(m, -open);
        g.draw(gateDoor, m, 1, 1, 1, 1, 0);
        Mat4.setIdentity(m);
        Mat4.translate(m, 1.3f, gateY, gz);
        Mat4.rotateY(m, (float) Math.PI + open);
        g.draw(gateDoor, m, 1, 1, 1, 1, 0);
        if (fire && open > 0.05f) {                    // dietro al portone che si apre non c'è altro che fuoco: la fine della vita del robot
            float up = Math.min(1f, open / 1.2f);
            for (int row = 0; row < 3; row++) {
                for (int i = -4; i <= 4; i++) {
                    float fl = 0.85f + 0.3f * (float) Math.sin(w.time * (7f + row * 2f + (i & 3)) + i * 1.7f + row);
                    Mat4.setIdentity(m);
                    Mat4.translate(m, i * 0.62f + 0.2f * row, gateY, gz + 0.25f + row * 0.7f);
                    Mat4.rotateY(m, w.time * 0.5f + i + row);
                    Mat4.scale(m, 1.5f * up, (3.2f + 0.9f * row) * fl * up, 1.5f * up);
                    g.draw(flame, m, 1f, 1f, 1f, 0.95f, 1f);
                }
            }
        }

        for (float[] c : w.gemsList) {
            if (c[2] < near || c[2] > far) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, c[0], c[1] + bumpAt(c[0], c[2]) + 0.06f * (float) Math.sin(w.time * 3f + c[2]), c[2]);
            Mat4.rotateY(m, w.time * 2.4f + c[2]);
            g.draw(gem, m, 1, 1, 1, 1, 0.45f);
        }
        for (float[] c : w.pops) {
            Mat4.setIdentity(m);
            Mat4.translate(m, c[0], c[1], c[2]);
            Mat4.rotateY(m, c[3] * 14f);
            Mat4.scale(m, 1.3f, 1.3f, 1.3f);
            g.draw(gem, m, 1, 1, 1, 1, 0.7f);
        }
        if (com.valeriodipaolo.platformgame.core.Debug.on) drawCoinBeacon(w, g);
        if (w.coin != null && w.coin[2] > near && w.coin[2] < far) {      // il gettone d'oro gira su se stesso
            Mat4.setIdentity(m);
            Mat4.translate(m, w.coin[0], w.coin[1] + 0.07f * (float) Math.sin(w.time * 3f), w.coin[2]);
            Mat4.rotateY(m, w.time * 2.2f);
            Mat4.rotateX(m, (float) Math.PI / 2);
            Mat4.scale(m, 1.25f, 1.25f, 1.25f);
            g.draw(coin, m, 1, 1, 1, 1, 0.12f);
        }
        if (w.coinPop != null) {
            float[] c = w.coinPop;
            float k = c[3] < 0.8f ? 1f : 1f - (c[3] - 0.8f) / 0.2f;
            Mat4.setIdentity(m);
            Mat4.translate(m, c[0], c[1], c[2]);
            Mat4.rotateY(m, c[3] * 16f);
            Mat4.rotateX(m, (float) Math.PI / 2);
            Mat4.scale(m, 1.5f * k, 1.5f * k, 1.5f * k);
            g.draw(coin, m, 1, 1, 1, 1, 0.35f);
        }
        if (w.coinFoe != null && !w.coinFoe.dead && w.coinFoe.z > near && w.coinFoe.z < far) {     // chi porta il gettone luccica ogni tanto
            Enemy3 e = w.coinFoe;
            float gl = (w.time + e.z0 * 0.37f) % 3.2f;
            if (gl < 0.4f) {
                float k = (float) Math.sin(Math.PI * gl / 0.4f) * 0.4f;
                Mat4.setIdentity(m);
                Mat4.translate(m, e.x, e.y + bumpAt(e.x, e.z) + 0.75f, e.z - 0.2f);
                Mat4.rotateY(m, w.time * 6f);
                Mat4.rotateX(m, (float) Math.PI / 2);
                Mat4.scale(m, k, k, k);
                g.draw(coin, m, 1, 1, 1, 1, 1f);
            }
        }

        enemyDt = lastEnemyT < 0 || w.time < lastEnemyT ? 0f : Math.min(0.1f, w.time - lastEnemyT);
        lastEnemyT = w.time;
        foes.blaze = fire;
        foes.s4().sky = heaven && !w.wood; foes.s4().ice = w.ice(); foes.s4().eden = w.eden;
        for (Enemy3 e : w.enemies) {
            if (e.dead || e.z < near || e.z > far) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, e.x, e.y + bumpAt(e.x, e.z), e.z);
            float yawE = e.alongZ ? (e.dir > 0 ? 0 : (float) Math.PI) : (e.dir > 0 ? (float) Math.PI / 2 : -(float) Math.PI / 2);
            // il verso disegnato ruota con calma verso quello di marcia (un mezzo giro in circa mezzo secondo)
            if (Float.isNaN(e.dyaw)) e.dyaw = yawE;
            else {
                float d = yawE - e.dyaw;
                while (d > Math.PI) d -= 2 * Math.PI;
                while (d < -Math.PI) d += 2 * Math.PI;
                float st = Math.min(1f, enemyDt * 6.5f);
                e.dyaw += d * st + Math.signum(d) * Math.min(Math.abs(d) * (1 - st), enemyDt * 2f);
            }
            yawE = e.dyaw;
            if (e.type == Enemy3.OWL || e.type == Enemy3.EAGLE || e.type == Enemy3.ANGEL) yawE = e.yaw;
            if (e.type == Enemy3.PLANT || (e.type == Enemy3.FROG && e.skin == 0)) yawE = e.yaw;   // trappola e rana guardano il robot
            if (e.type == Enemy3.SNOWMAN && e.skin == 0) yawE = e.face == 0 ? (float) Math.PI : e.face * (float) Math.PI / 2;
            Mat4.rotateY(m, yawE);
            if ((e.type == Enemy3.OWL || e.type == Enemy3.EAGLE) && !e.flung) { Mat4.translate(m, 0, 0.3f, 0); Mat4.rotateX(m, e.pitch); Mat4.rotateZ(m, e.bank); Mat4.translate(m, 0, -0.3f, 0); }
            if (e.flung) Mat4.rotateX(m, e.anim * 3f);
            if (e.flatTime > 0) Mat4.scale(m, 1.15f, 0.22f, 1.15f);
            if (e.type == Enemy3.SNAIL && e.dudT > 0) {               // colpo a vuoto sul guscio: barcolla e si riassesta, ma non si fa niente
                float u = 1f - e.dudT / 0.6f;
                Mat4.rotateZ(m, 0.2f * (1f - u) * (1f - u) * (float) Math.sin(u * 34f));
            }
            if (e.type == Enemy3.STAR && e.mode == 1 && heaven) continue;          // si è schiantata: resta il cratere
            if (e.type == Enemy3.EAGLE) eagle.draw(g, m, e);
            else if (e.type == Enemy3.ANGEL) { float k = Math.min(1f, (40f - (e.z - w.pz)) / 6f); if (k > 0.05f) { Mat4.scale(m, k, k, k); cherub.angel(g, m, e); } }      // da lontano è un puntino: compare crescendo
            else if (e.type == Enemy3.BELL && w.wood) wood.swing(g, w, e);
            else if (e.type == Enemy3.BELL) cherub.bell(g, w, e, bumpAt(0, e.z));
            else if (e.type != Enemy3.WHIRL || !w.open) { foes.critters.near = foes.arctic.near = Math.abs(e.z - w.pz) < 12f; foes.draw(g, m, e); }
        }

        for (Enemy3 e : w.enemies) {                                   // le liane dei ricci restano anche dopo la caduta
            if (e.type != Enemy3.CHESTNUT || e.skin != 0 || e.z < near || e.z > far) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, 0, e.y0 + bumpAt(0, e.z), e.z);
            foes.drawLiana(g, m);
        }
        for (float[] sh : w.shots) { if (sh.length > 8) { cherub.shot(g, sh, w.time); continue; } Mat4.setIdentity(m); foes.drawShot(g, m, sh); }
        drawRobot(w, g);
        drawLeaves(w, g);

        // ---- trasparenze: ombre, anelli, bandiera
        if (!w.open && w.topAt(w.px, w.pz) > -500 && w.state != World3D.DYING) {       // nei livelli aperti l'ombra la calcola lo shader (SkyFx.shades); niente ombra sopra il vuoto
            // ombra morbida, sempre della stessa misura e forza, adagiata su qualunque superficie: prato, roccia in pendenza, gradoni, isolotti, assi
            if (heroShade == null) heroShade = new Decal(10, Img.SHADOW);
            heroShade.lay(this, w, w.px, w.pz, 1.35f, 0f, w.groundY + 0.4f, 0.06f);
            Mat4.setIdentity(m);
            g.draw(heroShade.mesh, m, 1, 1, 1, 1, 1);
            g.draw(heroShade.mesh, m, 1, 1, 1, 0.45f, 1);
        }
        for (Enemy3 e : w.enemies) {
            if (e.dead || e.flung || e.z < near || e.z > far) continue;
            if (heaven && (e.type == Enemy3.EAGLE || e.type == Enemy3.ANGEL || e.type == Enemy3.BELL)) continue;      // la loro ombra la mette SkyFx.shades
            if (heaven && (Math.abs(e.x) > HALF + 0.4f || edgeField(e.x, e.z) < 0.05f)) continue;      // sospeso sulle nuvole: niente ombra a mezz'aria
            Mat4.setIdentity(m);
            boolean hop = e.type == Enemy3.ACORN || e.type == Enemy3.FROG;            // chi salta lascia l'ombra a terra, più piccola
            float sy = e.flies() ? 0 : hop ? e.baseY : e.y;
            float ss = 1.5f * (hop || e.flies() ? Math.max(0.5f, 1f - (e.y - sy) * 0.2f) : 1f);
            Mat4.translate(m, e.x, sy + bumpAt(e.x, e.z) + 0.03f, e.z);
            Mat4.scale(m, ss, 1, ss);
            g.draw(shadow, m, 1, 1, 1, 0.8f, 1);
        }
        fx.clear();
        if (fire) {                                                   // tutto il fuoco in un solo disegno, ordinato per distanza
            drawTreeFlames(w);
            addEmbers(w);
            foeFire(w);
            drawFireHazards(w, g);
        }
        if (w.alp > 0 && alpsArt != null) alpsArt.draw(w, g);
        if (heaven) { skyDecor.draw(w, g); drawSpringProps(w, g); skyFx.draw(w, g); if (rehearsing) skyFx.rehearse(w, g); }
        else for (int q = 0; q < w.enemies.size(); q++) {
            Enemy3 e = w.enemies.get(q);
            if (e.type == Enemy3.STAR && !e.dead && !e.flung && e.mode == 0 && e.z > w.pz - 6f && e.z < w.pz + 60f) meteorTrail(w, e, q);
        }
        if (heaven && !w.wood) gongBreath(w);
        boomFx(w);
        atmos.curtains(g, ident);
        atmos.add(w);                                                 // nebbie, fumi, neve, scintille: stessa mesh del fuoco
        if (fx.any()) {
            fx.build(view);
            g.draw(fx.mesh, ident, 1f, 1f, 1f, 1f, 1f);
        }
        if (!heaven && (spring || (!w.springs.isEmpty() && padDome != null))) drawSpringProps(w, g);
        if (jungle || dry != 0 || spring && !w.rafts.isEmpty()) drawIslandProps(w, g);
        if (dry != 0) drawDryProps(w, g);
        drawBooms(w, g);
        if (w.chase == 1) { drawHive(w, g); drawBees(w, g); }
        if (w.chase == 3) drawAvalanche(w, g);
        if (w.chase == 4) drawLavaFlood(w, g);
        for (int c = 0; c < nChunks; c++) {
            float cz0 = zBase + c * CH;
            if (!back && !fire && land[K_RAY][c] != null && cz0 + CH > camZ - 6f && cz0 < camZ + 60f) g.draw(land[K_RAY][c], ident, 1, 1, 1, dry != 0 || aurora ? 0.12f : 0.3f, 1);
        }
        if (w.spinning()) {                             // dieci anelli tenui, stessa estensione di prima
            for (int i = 0; i < 10; i++) {
                float wob = (float) Math.sin(w.time * 45f + i * 1.3f);
                float k = (0.62f + 0.14f * (float) Math.sin(Math.PI * (i + 0.5f) / 10f)) * (1f + 0.07f * wob);
                Mat4.setIdentity(m);
                Mat4.translate(m, w.px, w.py + bumpAt(w.px, w.pz) + 0.2f + i * 0.1f, w.pz);
                Mat4.scale(m, k, 1, k);
                g.draw(ring, m, 1, 1, 1, 0.45f, 1);
            }
        }
        if (w.djTime > 0) {
            float f = w.djTime / 0.3f, k = 1.3f - 0.7f * f;
            Mat4.setIdentity(m);
            Mat4.translate(m, w.djX, w.djY, w.djZ);
            Mat4.scale(m, k, 1, k);
            g.draw(ring, m, 1, 1, 1, f * 0.9f, 1);
        }
        drawWrecks(w, g);
        drawHits(w, g);                                // per ultimi: la scintilla della giravolta va sopra a tutto
        g.end();
    }

    private Decal heroShade;

    private static final float[][] PETAL_TINT = {{1f, 0.78f, 0.88f}, {1f, 0.9f, 0.95f}, {0.98f, 0.66f, 0.8f}, {1f, 0.96f, 0.98f}};
    private static final float[][] GOLD_TINT = {{1f, 0.88f, 0.4f}, {1f, 0.97f, 0.75f}, {1f, 0.8f, 0.35f}, {1f, 1f, 0.9f}};
    private static final float[][] LEAF_TINT = {{1f, 0.55f, 0.16f}, {1f, 0.86f, 0.2f}, {0.6f, 0.88f, 0.22f}, {0.9f, 0.34f, 0.12f}, {0.98f, 0.7f, 0.12f}};

    /** Foglie che cadono dagli alberi, portate dal vento: si ripetono ogni 34 m attorno al giocatore. */
    private final FoeEagle eagle = new FoeEagle();
    private final Cherub cherub = new Cherub();

    private void drawLeaves(World3D w, Gfx3D g) {
        if (fire || aurora) return;                                   // braci e neve stanno con le particelle (addEmbers, Atmos.snow)
        if (isle == 18) return;                                       // lucciole: Atmos.motes
        if (dry == 20) { drawDust(w, g); return; }
        if (dry != 0) return;
        if (heaven) return;                                            // quassù non cadono foglie
        final int n = spring ? 150 : autumn ? 190 : 90;
        final float span = 34f;
        for (int i = 0; i < n; i++) {
            float hx = hash(i, 1, 101), hy = hash(i, 2, 102), hz = hash(i, 3, 103), hs = hash(i, 4, 104), hv = hash(i, 5, 105);
            float fall = 0.7f + 0.9f * hv, cyc = 9f / fall;
            float t = (w.time + hy * cyc * 7f) / cyc;
            t -= (float) Math.floor(t);
            float zr = hz * span;
            float z = zr + span * (float) Math.floor((camZ - 4f - zr) / span + 1f);
            float x = (hx * 2f - 1f) * 9f + 2.6f * t + 0.7f * (float) Math.sin(w.time * 1.1f + hs * 6.283f);
            float y = groundAt(x, z) + 0.12f + 9f * (1f - t);
            Mat4.setIdentity(m);
            Mat4.translate(m, x, y, z);
            Mat4.rotateY(m, w.time * (1.2f + hs) + hs * 6.283f);
            Mat4.rotateX(m, 1.0f * (float) Math.sin(w.time * 2.4f + hx * 6f) + 1.2f);
            Mat4.rotateZ(m, w.time * 1.7f * hv + hz * 6.283f);
            float sz = (spring ? 0.1f : 0.15f) + (spring ? 0.07f : 0.11f) * hs;
            Mat4.scale(m, sz, sz, sz);
            float[] c = jungle ? JUNGLE_LEAF[(int) (hv * 4.999f)] : heaven ? GOLD_TINT[(int) (hv * 3.999f)] : spring ? PETAL_TINT[(int) (hv * 3.999f)] : LEAF_TINT[(int) (hv * 4.999f)];
            g.draw(leaf, m, c[0], c[1], c[2], 1, 0.15f);
        }
        if (spring && !w.winds.isEmpty()) petalGusts(w, g);
    }

    /** Petali portati di traverso dalle raffiche: strisciano piano, si alzano in volo quando la raffica arriva. Il cammino fatto cresce sempre con continuità. */
    private void petalGusts(World3D w, Gfx3D g) {
        final float span = 14f;
        for (float[] wd : w.winds) {
            if (wd[1] < camZ - 2f || wd[0] > camZ + 40f) continue;
            float per = wd[2], q = (w.time + wd[3]) / per, n = (float) Math.floor(q), ph = (q - n) * per, G = World3D.GUST, V = 11f, go = 2f * G / 3.14159f * V, k = World3D.gust(wd, w.time);
            float run = n * go + (ph < G ? G / 3.14159f * (1f - (float) Math.cos(Math.PI * ph / G)) * V : go) + 0.5f * w.time;
            float soon = ph > per - 0.9f ? 1f - (per - ph) / 0.9f : 0f;                                      // il preavviso: i petali a terra cominciano a fremere
            int cnt = (int) ((wd[1] - wd[0]) * 13f);
            for (int i = 0; i < cnt; i++) {
                float hx = hash(i, 1, 811), hy = hash(i, 2, 812), hz = hash(i, 3, 813), hv = hash(i, 4, 814), z = wd[0] + (wd[1] - wd[0]) * hz;
                if (z < camZ - 1f || z > camZ + 34f) continue;
                float x = (((hx * span + run * (0.75f + 0.5f * hv)) % span) + span) % span - span / 2; if (wd[4] < 0) x = -x;
                float lift = 0.10f + (0.12f * soon + k) * (0.25f + 2.6f * hy), y = groundAt(x, z) + lift + 0.12f * (float) Math.sin(w.time * 5f + hx * 9f) * (k + 0.3f * soon);
                Mat4.setIdentity(m); Mat4.translate(m, x, Math.max(-0.3f, y), z); Mat4.rotateY(m, w.time * (1f + 6f * k) * (hv - 0.5f) + hx * 6.28f); Mat4.rotateX(m, 1.3f + (k + soon) * (float) Math.sin(w.time * 7f + hz * 9f));
                float sz = (0.15f + 0.12f * hv) * (1f + 0.35f * k); Mat4.scale(m, sz * (1f + 0.9f * k), sz, sz); float[] c = PETAL_TINT[(int) (hv * 3.999f)]; g.draw(leaf, m, c[0], c[1], c[2], 1, 0.45f);
            }
        }
    }

    /** Braci che salgono dal bosco in fiamme, portate dal vento: si ripetono ogni 34 m attorno al giocatore. */
    private void addEmbers(World3D w) {
        final float span = 34f;
        for (int i = 0; i < 150; i++) {
            float hx = hash(i, 1, 201), hy = hash(i, 2, 202), hz = hash(i, 3, 203), hs = hash(i, 4, 204), hv = hash(i, 5, 205);
            float rise = 0.8f + 0.9f * hv, cyc = 9f / rise;
            float t = (w.time + hy * cyc * 7f) / cyc;
            t -= (float) Math.floor(t);
            float zr = hz * span;
            float z = zr + span * (float) Math.floor((camZ - 4f - zr) / span + 1f);
            float x = (hx * 2f - 1f) * 9f + 1.8f * t + 0.8f * (float) Math.sin(w.time * 1.3f + hs * 6.283f);
            float y = groundAt(x, z) + 0.2f + 9f * t;
            float sz = (0.15f + 0.12f * hs) * (1f - 0.5f * t), tw = 0.75f + 0.25f * (float) Math.sin(w.time * (6f + 5f * hv) + hs * 20f);
            fx.add(FireFx.SPARK, x, y, z, sz * 1.5f, sz * 1.5f, 0.5f, 0f, tw * Math.min(1f, (1f - t) * 3f));
        }
    }

    // ---- luci del fuoco: le quattro sorgenti che contano di più in questo fotogramma illuminano terreno, alberi e nemici
    private final float[] fireLight = new float[Gfx3D.LIGHTS * 4], lightCand = new float[(Gfx3D.LIGHTS + 1) * 4];

    /** Candidata: resta tra le migliori se conta (forza per vicinanza al punto guardato). La quinta serve per sfumare i cambi. */
    void lightAdd(World3D w, float x, float y, float z, float k) {
        float dx = x - w.px, dz = z - (w.pz + 5f), d2 = dx * dx + dz * dz;
        if (d2 > 900f || k <= 0.01f) return;
        float s = k * (1f - d2 / 900f);
        int n = Gfx3D.LIGHTS + 1, p = n;
        while (p > 0 && lightCand[(p - 1) * 4 + 3] < s) p--;
        if (p >= n) return;
        System.arraycopy(lightCand, p * 4, lightCand, (p + 1) * 4 - (p == n - 1 ? 4 : 0), (n - 1 - p) * 4);
        lightCand[p * 4] = x; lightCand[p * 4 + 1] = y; lightCand[p * 4 + 2] = z; lightCand[p * 4 + 3] = s;
    }

    private static float flick(float t, float seed) {
        return 0.86f + 0.09f * (float) Math.sin(t * 11f + seed * 7f) + 0.05f * (float) Math.sin(t * 23f + seed * 3f);
    }

    /** Da dove comincia e dove finisce la foschia: vicina, così ogni piano si stacca da quello dietro. */
    private float hazeNear() { return dry == 24 ? 16f : isle == 18 ? 11f : fire ? 9f : heaven ? 34f : dry == 20 ? 13f : dry == 22 ? 11f : jungle ? 10f : aurora ? 12f : autumn && !spring ? 11f : 13f; }
    private float hazeFar() { return dry == 24 ? 78f : isle == 18 ? 58f : fire ? 76f : heaven ? 150f : dry == 20 ? 88f : dry == 22 ? 84f : jungle ? 82f : aurora ? 90f : autumn && !spring ? 86f : 94f; }

    private void fireLights(World3D w, Gfx3D g) {
        java.util.Arrays.fill(lightCand, 0f);
        float t = w.time;
        if (fire && !Float.isNaN(w.fireZ)) {                            // il fronte: due luci larghe, ai lati della pista
            float k = Math.max(0f, 1f - Math.max(0f, w.pz - w.fireZ - 6f) / 16f);
            for (int s = -1; s <= 1; s += 2) lightAdd(w, s * 2.6f, fireGround(w, s * 2f, w.fireZ) + 1.7f, w.fireZ + 0.6f, 3.4f * k * flick(t, s));
        }
        for (float[] j : w.jets) {
            if (Math.abs(j[1] - w.pz) > 32f) continue;
            float pw = World3D.jetPower(j, t), warn = World3D.jetWarn(j, t);
            lightAdd(w, j[0], propY(w, j[0], j[1]) + 0.5f + 0.7f * pw, j[1] - 0.2f, (0.35f + 0.6f * warn + 2.4f * pw) * flick(t, j[1]));
        }
        for (float[] l : w.logs) {
            if (Math.abs(l[0] - w.pz) > 32f) continue;
            float[] lp = World3D.logPose(l, t);
            if (lp[3] < 0.5f) continue;
            lightAdd(w, lp[0], propY(w, Math.max(-2.4f, Math.min(l[3] - 0.3f, lp[0])), l[0]) + 1.1f + lp[1], l[0] - 0.2f, 1.9f * flick(t, l[0]));
        }
        for (Enemy3 e : w.enemies) {
            if (e.dead || Math.abs(e.z - w.pz) > 32f) continue;
            if (e.type == Enemy3.LAPILLO && e.mode != 0) lightAdd(w, e.x, e.y + 0.4f, e.z, 1.5f * flick(t, e.z));
            else if (e.type == Enemy3.SALAMANDER && e.mode != 0) lightAdd(w, e.x, e.y + 0.6f, e.z + (e.dir > 0 ? 1f : -1f), (e.mode == 2 ? 2.6f : 0.8f) * flick(t, e.z));
            else if (e.type == Enemy3.ACORN && e.skin == 12) lightAdd(w, e.x, e.y + 0.6f, e.z, 0.9f * flick(t, e.z));
        }
        if (heaven) { skyFx.lights(w); skyFx.flash = Math.max(skyFx.flash, skyDecor.distant(w)); }
        for (float[] l : atmos.lamps) if (Math.abs(l[2] - w.pz) < 32f) lightAdd(w, l[0], l[1], l[2], 2.2f * l[3] * atmos.lampPower(l, t));
        int zl = (int) Math.floor((w.pz - 4f) / 5f) * 5;                 // la lava rischiara da sotto le pareti e chi ci passa sopra
        if (fire) for (int z = zl; z < zl + 35; z += 5) {
            int n = 0; float sx = 0;
            for (int q = z; q < z + 5; q++) for (int x = 0; x < W; x++) if (q >= 0 && q < w.length && w.cell(x, q) == World3D.PIT) { n++; sx += x - HALF + 0.5f; }
            if (n > 5) lightAdd(w, sx / n, -1.5f, z + 2.5f, 1.2f + 0.9f * Math.min(1f, n / 15f));
        }
        for (float[] h : hot) if (Math.abs(h[2] - w.pz) < 32f) lightAdd(w, h[0], h[1] + 0.5f, h[2], 1.1f * h[3] * flick(t, h[2]));
        float cut = lightCand[Gfx3D.LIGHTS * 4 + 3];                     // sfuma verso zero chi sta per uscire: nessuno scatto quando cambiano
        for (int i = 0; i < Gfx3D.LIGHTS; i++) {
            System.arraycopy(lightCand, i * 4, fireLight, i * 4, 3);
            fireLight[i * 4 + 3] = Math.max(0f, lightCand[i * 4 + 3] - cut);
        }
        g.lights(fireLight);
    }

    /** Punti del bosco che bruciano ancora (ceppi, tronchi caduti, tizzoni): x, y, z, grandezza. */
    final java.util.ArrayList<float[]> hot = new java.util.ArrayList<float[]>();

    /** Il fuoco dei nemici: fiammelle sul tizzone e sul riccio, scia della bomba di lava, la vampata della salamandra. */
    private void foeFire(World3D w) {
        for (int q = 0; q < w.enemies.size(); q++) {
            Enemy3 e = w.enemies.get(q);
            if (e.dead || e.flung || e.z < w.pz - 6f || e.z > w.pz + 46f) continue;
            float y = e.y + bumpAt(e.x, e.z), t = w.time;
            boolean close = e.z - w.pz < 24f;
            if (e.skin == Enemy3.SKIN_EMBER) flames(t, e.x, y + 0.34f, e.z, 0.5f, 0.34f, close ? 5 : 2, 400 + q);
            else if (e.skin == Enemy3.SKIN_MAGMA) flames(t, e.x, y + 0.5f, e.z - (e.alongZ ? 0.12f * e.dir : 0f), 0.24f, 0.4f, close ? 4 : 1, 400 + q);
            else if (e.type == Enemy3.LAPILLO && e.mode != 0) {
                float per = e.lo > 0 ? e.lo : 2.6f, u = Math.max(0f, Math.min(1f, (e.t % per - (per - 0.9f)) / 0.9f)), vyD = 1f - 2f * u;   // sale: la scia sta sotto; scende: sopra
                for (int k = 0; k < (close ? 8 : 4); k++) {
                    float ag = (t / 0.42f + k / 8f) % 1f, h1 = hash(k, q, 141), h2 = hash(k, q, 142), sz = 0.95f * (1f - 0.5f * ag) * (0.75f + 0.4f * h1);
                    fx.add(FireFx.FLAME, e.x + (h1 - 0.5f) * 0.34f, y + 0.42f - vyD * ag * 1.5f, e.z + (h2 - 0.5f) * 0.34f, sz, sz * 1.35f, h1 + 0.07f * k, 0.12f + 0.7f * ag, 0.9f);
                }
                if (close) for (int k = 0; k < 3; k++) {
                    float ag = (t / 0.9f + k / 3f) % 1f, sz = 0.7f + 1.1f * ag;
                    fx.add(FireFx.SMOKE, e.x, y + 0.5f - vyD * (0.7f + ag * 1.5f), e.z, sz, sz, hash(k, q, 143), ag, 0.5f);
                }
            } else if (e.type == Enemy3.SALAMANDER) {
                float dx = e.alongZ ? 0 : e.dir, dz = e.alongZ ? e.dir : 0;
                if (e.mode == 2) for (int k = 0; k < (close ? 16 : 7); k++) {          // vampata: parte sottile dalla bocca e si gonfia lontano
                    float u = t / 0.34f + k / 16f + hash(k, q, 144), cyc = (float) Math.floor(u), ag = u - cyc, h1 = hash(k, (int) cyc, 145), h2 = hash(k, (int) cyc, 146);
                    float d = 0.8f + 1.65f * ag, sp = 0.5f * ag, sz = 0.36f + 0.85f * ag;
                    fx.add(FireFx.FLAME, e.x + dx * d + (h1 - 0.5f) * sp, y + 0.3f + 0.2f * ag + (h2 - 0.5f) * sp * 0.5f, e.z + dz * d + (dx != 0 ? (h2 - 0.5f) * sp : 0f), sz, sz * 1.15f, h1 + 0.05f * k, 0.12f + 0.6f * ag, 0.95f);
                }
                else if (e.mode == 1) for (int k = 0; k < 4; k++) {                      // si carica: sbuffi dalla bocca
                    float u = t / 0.3f + k / 4f, ag = u - (float) Math.floor(u), sz = 0.26f + 0.16f * ag;
                    fx.add(FireFx.FLAME, e.x + dx * (0.85f + 0.12f * ag), y + 0.34f + 0.3f * ag, e.z + dz * (0.85f + 0.12f * ag), sz, sz * 1.3f, hash(k, q, 147), ag, 0.85f);
                }
            }
        }
    }

    /** Le meteore: fuoco che si strappa all'indietro lungo la traiettoria, poi fumo che resta nell'aria, e scintille. */
    void meteorTrail(World3D w, Enemy3 e, int q) {
        if (w.eden) { Eden.comet(fx, w, e, q, e.y + bumpAt(e.x, e.z)); return; }
        if (w.ice()) {                                                       // il blocco di ghiaccio si lascia dietro polvere di neve
            float vx = e.lo != 0 ? e.lo : 3.2f, vy = e.hi != 0 ? e.hi : -4.6f, vl = (float) Math.sqrt(vx * vx + vy * vy), y = e.y + bumpAt(e.x, e.z);
            boolean close = e.z - w.pz < 26f;
            for (int k = 0; k < (close ? 9 : 4); k++) {
                float ag = (w.time / 0.8f + (k + hash(k, q, 151)) / (close ? 9f : 4f)) % 1f, d = 0.3f + 3.4f * ag, sz = 0.4f + 0.9f * ag;
                fx.add(FireFx.MIST, e.x - vx / vl * d + 0.2f * (hash(k, q, 152) - 0.5f), y - vy / vl * d, e.z + 0.2f * (hash(k, q, 153) - 0.5f), sz, sz, hash(k, q, 155), 0.25f + 0.6f * ag, 0.75f * (1f - ag));
            }
            return;
        }
        {
            float vx = e.lo != 0 ? e.lo : 3.2f, vy = e.hi != 0 ? e.hi : -4.6f, vl = (float) Math.sqrt(vx * vx + vy * vy), t = w.time, L = Math.max(1f, vl / 6f);      // più è veloce, più la scia è lunga
            vx /= vl; vy /= vl;
            boolean close = e.z - w.pz < 26f;
            float y = e.y + bumpAt(e.x, e.z);
            int nf = close ? 13 : 6;
            for (int k = 0; k < nf; k++) {
                float ag = (t / 0.38f + (k + hash(k, q, 151)) / nf) % 1f, h1 = hash(k, q, 152) - 0.5f, h2 = hash(k, q, 153) - 0.5f, d = 1.7f * L * ag, sz = 0.85f * (1f - 0.55f * ag) * (0.8f + 0.4f * (h1 + 0.5f));
                fx.add(FireFx.FLAME, e.x - vx * d + h1 * 0.25f, y - vy * d + h2 * 0.25f, e.z + h2 * 0.25f, sz, sz * 1.2f, h1 + 0.5f + 0.07f * k, 0.10f + 0.75f * ag, 0.92f);
            }
            for (int k = 0; k < (close ? 6 : 3); k++) {
                float ag = (t / 1.0f + k / (close ? 6f : 3f)) % 1f, d = L * (1.1f + 2.6f * ag), sz = 0.6f + 1.0f * ag;
                fx.add(FireFx.SMOKE, e.x - vx * d, y - vy * d + 0.3f * ag, e.z + 0.2f * (hash(k, q, 154) - 0.5f), sz, sz, hash(k, q, 155), ag, 0.55f);
            }
            if (close) for (int k = 0; k < 7; k++) {
                float ag = (t / 0.55f + hash(k, q, 156)) % 1f, h1 = hash(k, q, 157) - 0.5f, h2 = hash(k, q, 158) - 0.5f, d = 0.3f + 2.4f * L * ag;
                fx.add(FireFx.SPARK, e.x - vx * d + h1 * (0.3f + ag), y - vy * d + h2 * (0.3f + ag), e.z + h1 * h2, 0.10f, 0.10f, h1 + 0.5f, ag, 1f - ag);
            }
        }
    }

    /** Fiammelle che lambiscono un punto. */
    private void flames(float t, float x, float y, float z, float size, float spread, int n, int seed) {
        for (int k = 0; k < n; k++) {
            float life = 0.55f + 0.35f * hash(k, seed, 121), u = t / life + hash(k, seed, 122), cyc = (float) Math.floor(u), ag = u - cyc;
            float h1 = hash(k + seed * 7, (int) cyc, 123), h2 = hash(k + seed * 7, (int) cyc, 124), sz = size * (0.75f + 0.5f * h1) * (1f - 0.25f * ag);
            fx.add(FireFx.FLAME, x + (h1 - 0.5f) * spread, y + sz * 0.4f + ag * size * 0.9f, z + (h2 - 0.5f) * spread, sz, sz * 1.45f, h1 + 0.07f * k, ag, 0.92f);
        }
    }

    /** Muro di fuoco alle spalle, getti di fiamma a tempo e tronchi in fiamme che rotolano. */
    /**
     * Trampolino a molla per i mondi senza fiori (il ghiaccio dell'arcipelago): piatto d'acciaio, molla a spirale ben visibile,
     * piattaforma di ghiaccio con il bordo rosso e bianco, e sopra tre frecce luminose che indicano il lancio in alto e in avanti.
     */
    private void buildTrampoline() {
        MeshBuilder b = new MeshBuilder().color(70, 78, 90);
        b.cylinder(0, 0, 0.07f, 0, 0.62f, 0.6f, 18, true, true);                  // piatto di base
        b.color(196, 206, 218);
        for (int i = 0; i < 18; i++) {                                         // molla: spirale di sfere d'acciaio lucido
            double a = i * Math.PI * 2 / 6;
            float y = 0.08f + i * 0.0105f;
            b.ellipsoid((float) Math.cos(a) * 0.36f, y, (float) Math.sin(a) * 0.36f, 0.06f, 0.035f, 0.06f, 8, 5);
        }
        for (int k = 0; k < 12; k++) {                                         // fascia rossa e bianca sul bordo del piatto superiore
            double a0 = k * Math.PI / 6, a1 = (k + 1) * Math.PI / 6;
            if (k % 2 == 0) b.color(222, 46, 40); else b.color(245, 245, 245);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1), r = 0.625f;
            b.quad(c0 * r, 0.28f, s0 * r, c1 * r, 0.28f, s1 * r, c1 * r, 0.37f, s1 * r, c0 * r, 0.37f, s0 * r, (c0 + c1) / 2, 0, (s0 + s1) / 2, 0.5f, 0.5f, 0.5f, 0.5f);
        }
        b.color(150, 214, 245);                                                // piano di ghiaccio
        b.cylinder(0, 0.29f, 0.36f, 0, 0.6f, 0.6f, 24, true, true);
        padDome = b.wrap(0, 1.1f).build(Img.R3F_METAL, false, true);
        padDome.spec = 0.5f; padDome.shine = 40f;
        b = new MeshBuilder().color(255, 236, 90);                              // tre frecce gialle verso l'alto e in avanti
        for (int k = 0; k < 3; k++) {
            float z0 = -0.36f + k * 0.24f, y = 0.005f;
            b.quad(-0.32f, y, z0, -0.18f, y, z0, 0, y, z0 + 0.2f, 0, y, z0 + 0.34f, 0, 1, 0, 0.5f, 0.5f, 0.5f, 0.5f);
            b.quad(0, y, z0 + 0.34f, 0, y, z0 + 0.2f, 0.18f, y, z0, 0.32f, y, z0, 0, 1, 0, 0.5f, 0.5f, 0.5f, 0.5f);
        }
        padTop = b.build(-1, false, true);
    }

    /** Il soffio che solleva: scintille d'aria che salgono a spirale dai dischi di bronzo. */
    private void gongBreath(World3D w) {
        for (float[] sp : w.springs) {
            if (sp[1] < w.pz - 6f || sp[1] > w.pz + 45f) continue;
            float gy = propY(w, sp[0], sp[1]);
            for (int q = 0; q < 6; q++) {
                float u = w.time * 0.9f + hash(q, (int) sp[1], 131), ag = u - (float) Math.floor(u), an = 6.283f * hash(q, (int) Math.floor(u) + (int) (sp[0] * 3), 132) + 2.5f * ag, rr = 0.5f * (1f - 0.4f * ag);
                fx.add(FireFx.SPARK, sp[0] + rr * (float) Math.cos(an), gy + 0.3f + 1.6f * ag, sp[1] + rr * (float) Math.sin(an), 0.08f, 0.26f, hash(q, 5, 133), ag, 0.85f * (1f - ag));
            }
        }
    }

    /** Trampolino del cielo: un disco di bronzo lucidato, a cerchi sbalzati, appoggiato su un rocchio di calcare. */
    private void buildGong() {
        MeshBuilder b = new MeshBuilder().color(250, 244, 234);
        int mk = b.mark();
        b.cylinder(0, -0.03f, 0.15f, 0, 0.70f, 0.66f, 30, true, true);
        b.rough(mk, 0.03f, 2.6f, 9);
        padDome = b.build(Img.R3H_MARBLE, false, true);
        padDome.spec = 0.07f; padDome.shine = 14f;
        b = new MeshBuilder();
        final int seg = 48;
        float[][] pr = {{0f, 0.10f}, {0.09f, 0.095f}, {0.13f, 0.05f}, {0.22f, 0.045f}, {0.25f, 0.07f}, {0.29f, 0.07f}, {0.32f, 0.04f}, {0.45f, 0.045f}, {0.48f, 0.075f}, {0.53f, 0.075f}, {0.56f, 0.045f},
                {0.63f, 0.05f}, {0.67f, 0.08f}, {0.72f, 0.07f}, {0.74f, 0.02f}, {0.72f, -0.06f}};
        for (int i = 0; i + 1 < pr.length; i++) for (int j = 0; j < seg; j++) {
            float dr = pr[i + 1][0] - pr[i][0], dy = pr[i + 1][1] - pr[i][1], dl = (float) Math.sqrt(dr * dr + dy * dy) + 1e-6f, nr = -dy / dl, ny = dr / dl;
            float a0 = j * 6.2832f / seg, a1 = (j + 1) * 6.2832f / seg;
            float[][] q = {{pr[i][0], pr[i][1], a0}, {pr[i][0], pr[i][1], a1}, {pr[i + 1][0], pr[i + 1][1], a1}, {pr[i + 1][0], pr[i + 1][1], a0}};
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                float c = (float) Math.cos(q[k][2]), sn = (float) Math.sin(q[k][2]);
                float pat = vnoise(c * q[k][0] * 7f + 3f, sn * q[k][0] * 7f + 3f, 88), low = q[k][1] < 0.055f ? 0.62f : 1f;       // patina scura e verderame nei solchi
                b.colorf((0.86f - 0.30f * pat) * low, (0.60f - 0.10f * pat) * low, (0.27f + 0.10f * pat) * low);
                b.vert(c * q[k][0], q[k][1], sn * q[k][0], nr * c, ny, nr * sn, 0, 0);
            }
        }
        padTop = b.build(-1, false, true);
        padTop.spec = 1f; padTop.shine = 46f;
    }

    /** Fiori a molla (si schiacciano e rimbalzano quando ci si salta sopra) e rovi. */
    private void drawSpringProps(World3D w, Gfx3D g) {
        float near = w.pz - 8, far = w.pz + 70;
        for (int i = 0; i < w.springs.size(); i++) {
            float[] sp = w.springs.get(i);
            if (sp[1] < near || sp[1] > far) continue;
            // sul bordo di un rialzo il terreno disegnato si arrotonda verso il vuoto e la molla ci sprofondava dentro:
            // la molla sta sempre sul piano della sua casella
            float gy = propY(w, sp[0], sp[1]);
            float k = i == w.springIdx ? Math.max(0f, 1f - (w.time - w.springAt) / 0.35f) : 0f;       // appena lanciato: si schiaccia
            float sq = 1f - 0.45f * (float) Math.sin(Math.PI * (1f - k)) * (k > 0 ? 1 : 0);
            float bob = 1f + 0.05f * (float) Math.sin(w.time * 3f + sp[1]);
            Mat4.setIdentity(m);
            Mat4.translate(m, sp[0], gy, sp[1]);
            Mat4.scale(m, 1f, sq * bob, 1f);
            if (w.eden) g.draw(padDome, m, 1.35f, 1.22f, 1.0f, 1, 0.12f); else g.draw(padDome, m, 1, 1, 1, 1, 0.12f);
            Mat4.setIdentity(m);
            if (spring || heaven && !w.wood) {
                Mat4.translate(m, sp[0], gy + (heaven ? 0.20f * sq : 0.25f * sq * bob + 0.02f), sp[1]);
                Mat4.rotateY(m, w.time * 0.5f + sp[1]);
                float ps = (heaven ? 0.66f : 1f) * (1f + (heaven ? 0.03f : 0.08f) * (float) Math.sin(w.time * 4f + sp[1]));
                Mat4.scale(m, ps, 1, ps);
                if (w.eden) g.draw(padTop, m, 1.6f, 1.3f, 0.75f, 1, 0.35f); else g.draw(padTop, m, 1, 1, 1, 1, heaven ? 0.10f : 0.05f);
            } else if (w.wood) {
                Mat4.translate(m, sp[0], gy + 0.24f * sq * bob, sp[1]);
                g.draw(padTop, m, 1, 1, 1, 1, 0.06f);
            } else {                                       // trampolino: le frecce lampeggiano in sequenza dal basso in avanti
                Mat4.translate(m, sp[0], gy + 0.36f * sq * bob + 0.01f, sp[1]);
                g.draw(padTop, m, 1, 1, 1, 1, 0.55f + 0.45f * (float) Math.abs(Math.sin(w.time * 3f + sp[1])));
            }
        }
        if (thornMesh != null) for (float[] t : w.thorns) {
            if (t[1] < near || t[1] > far) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, t[0], propY(w, t[0], t[1]) - 0.02f, t[1]);
            Mat4.rotateY(m, t[0] * 5f + t[1] * 3f);
            float ts = 1.0f + 0.14f * hash((int) t[1], (int) (t[0] * 2f), 612);
            Mat4.scale(m, ts, ts, ts);
            g.draw(thornMesh[(int) (hash((int) (t[0] * 2f), (int) t[1], 611) * 2.99f)], m, 1, 1, 1, 1, 0f);
        }
    }

    /** Una singola ape alla posizione (x, y, z), con il muso verso (dx, dz) e le ali che battono. */
    private void drawBee(float x, float y, float z, float dx, float dz, float t, float size) {
        float yaw = (float) Math.atan2(dx, dz);
        Mat4.setIdentity(m);
        Mat4.translate(m, x, y, z);
        Mat4.rotateY(m, yaw);
        Mat4.rotateX(m, 1.25f);                                  // l'asse dell'ape passa da verticale a orizzontale, muso in avanti
        Mat4.scale(m, size, size, size);
        gfxBee.draw(beeBody, m, 1f, 1f, 1f, 1f, 0.15f);
        float flap = 0.35f + 0.65f * Math.abs((float) Math.sin(t * 38f));
        Mat4.scale(m, flap, 1f, 1f);
        gfxBee.draw(beeWings, m, 1f, 1f, 1f, 0.42f, 0.6f);
    }

    private Gfx3D gfxBee;

    /** Il ciliegio con il nido d'api: il nido pende sul sentiero finché il robot non lo supera, poi cade e si schianta a terra. */
    private void drawHive(World3D w, Gfx3D g) {
        if (Float.isNaN(w.hiveZ) || Math.abs(w.hiveZ - w.pz) > 70f) return;
        float z = w.hiveZ, gy = groundAt(0, z), gyT = groundAt(3.4f, z);
        Mat4.setIdentity(m);
        Mat4.translate(m, 3.4f, gyT - 0.1f, z);
        g.draw(hiveTree, m, 1, 1, 1, 1, 0);
        Mat4.setIdentity(m);
        Mat4.translate(m, 3.3f, gy + 5.8f, z);
        Mat4.rotateZ(m, (float) Math.PI / 2);
        g.draw(hiveBranch, m, 1, 1, 1, 1, 0);
        float hang = gy + 4.5f, y = hang, sx = 1f, sy = 1f, tilt = 0.06f * (float) Math.sin(w.time * 2f);
        boolean released = w.hiveAt >= 0;
        if (released) {
            float t = w.time - w.hiveAt, land = gy + 0.62f;
            y = Math.max(land, hang - 15f * t * t);
            if (y <= land) {                                       // schianto: si schiaccia e resta inclinato
                float k = Math.min(1f, (t - (float) Math.sqrt((hang - land) / 15f)) * 6f);
                sx = 1f + 0.18f * k; sy = 1f - 0.25f * k; tilt = 0.4f * k;
            } else tilt = 0.5f * (float) Math.sin(t * 9f);
        } else {
            Mat4.setIdentity(m);
            Mat4.translate(m, 0, hang + 0.95f, z);
            Mat4.scale(m, 1f, 1.2f, 1f);
            g.draw(hiveRope, m, 1, 1, 1, 1, 0);
        }
        Mat4.setIdentity(m);
        Mat4.translate(m, 0, y, z);
        Mat4.rotateZ(m, tilt);
        Mat4.scale(m, sx, sy, sx);
        g.draw(hiveMesh, m, 1, 1, 1, 1, 0);
        if (!released) {                                           // le api attorno al nido, ancora nervose
            gfxBee = g;
            for (int i = 0; i < 9; i++) {
                float t = w.time * (3f + 0.5f * i) + i * 2.1f, r = 0.9f + 0.1f * i;
                drawBee(r * (float) Math.cos(t), hang + 0.2f * (i % 4) + 0.2f * (float) Math.sin(t * 1.3f), z + r * 0.8f * (float) Math.sin(t),
                        -(float) Math.sin(t), (float) Math.cos(t) * 0.8f, w.time + i, 0.8f);
            }
        }
    }

    /** Lo sciame che insegue: una nuvola di api che vorticano attorno a fireZ, con le più coraggiose che arrivano fin quasi al robot. */
    private void drawBees(World3D w, Gfx3D g) {
        if (Float.isNaN(w.fireZ) || w.fireZ < camZ - 14f) return;
        gfxBee = g;
        float camPos = camZ - 6f, span = Math.max(1f, Math.min(14f, (w.pz - w.fireZ) - 2.4f));
        for (int i = 0; i < 150; i++) {
            float h1 = hash(i, 3, 11), h2 = hash(i, 7, 13), h3 = hash(i, 5, 17), h4 = hash(i, 9, 19);
            boolean scout = i >= 85;
            float depth = scout ? (float) Math.pow(h3, 1.7f) * span : -2.4f + h3 * 4.2f;        // massa compatta o api sparse davanti
            float spread = scout ? 2.3f : 4.2f;
            float bx = (h1 - 0.5f) * 2f * spread, by = 0.5f + h2 * (scout ? 2.6f : 3.6f);
            float rad = 0.35f + h4 * 0.6f, om = 2.5f + h4 * 3.5f, ph = i * 1.7f;
            float t = w.time * om + ph;
            float x = bx + rad * (float) Math.cos(t), z = w.fireZ + 1.2f + depth + rad * 0.8f * (float) Math.sin(t);
            float y = by + 0.3f * (float) Math.sin(t * 1.3f + ph);
            if (z < camPos + 0.8f) continue;                      // dietro la camera
            if (!w.carts.isEmpty() && z < camPos + 4.5f && Math.abs(x) < 1.6f && !scout) continue;   // nelle fughe la massa non copre il centro della visuale
            float gy = groundAt(Math.max(-2.4f, Math.min(2.4f, x)), Math.max(0f, z));
            drawBee(x, gy + y, z, -(float) Math.sin(t) * rad, (float) Math.cos(t) * rad * 0.8f, w.time + ph, scout ? 0.95f : 0.8f);
        }
    }

    private void drawFireHazards(World3D w, Gfx3D g) {
        float near = w.pz - 8, far = w.pz + 70;
        for (float[] l : w.logs) {
            if (l[0] < near || l[0] > far) continue;
            float gyp = groundAt(-2.45f, l[0]);
            for (int k = 0; k < 3; k++) {                  // pila di legna da cui esce il tronco
                Mat4.setIdentity(m);
                Mat4.translate(m, k < 2 ? -3.55f + k * 0.78f : -3.16f, gyp + (k < 2 ? 0.4f : 1.02f), l[0]);
                Mat4.rotateX(m, (float) Math.PI / 2);
                Mat4.rotateY(m, k * 1.7f);
                Mat4.scale(m, 0.95f, 1.0f + 0.1f * k, 0.95f);
                g.draw(logMesh, m, 0.8f, 0.7f, 0.62f, 1f, 0.15f);
            }
            float[] lp = World3D.logPose(l, w.time);
            if (lp[3] < 0.5f) continue;
            float gy = propY(w, Math.max(-2.4f, Math.min(l[3] - 0.3f, lp[0])), l[0]);   // cadendo la quota di partenza resta quella del bordo
            float sc = lp[2];
            Mat4.setIdentity(m);
            Mat4.translate(m, lp[0], gy + 0.42f * sc + lp[1], l[0]);
            Mat4.rotateX(m, (float) Math.PI / 2);
            Mat4.rotateY(m, lp[0] * 2.4f);
            Mat4.scale(m, sc, 1, sc);
            g.draw(logMesh, m, 1f, 0.85f, 0.7f, 1f, 0.3f);
            float ly = gy + 0.42f * sc + lp[1];
            for (int k = 0; k < 7; k++) {                                  // il fuoco avvolge il tronco e resta indietro mentre rotola
                float life = 0.5f + 0.3f * hash(k, 3, 71), u = w.time / life + hash(k, 5, 72) + l[0], cyc = (float) Math.floor(u), ag = u - cyc;
                float h1 = hash(k, (int) cyc, 73), h2 = hash(k, (int) cyc, 74), sz = (0.75f + 0.45f * h1) * sc;
                fx.add(FireFx.FLAME, lp[0] - 0.1f - 0.55f * ag, ly + 0.25f + 0.65f * ag, l[0] + (h2 - 0.5f) * 1.1f, sz, sz * 1.35f, h1 + 0.13f * k, ag, 0.9f);
            }
            if (lp[1] < -1.6f) for (int k = 0; k < 6; k++) {               // tocca la lava: fiammata
                float u = Math.min(1f, (-lp[1] - 1.6f) / (World3D.LOG_FALL - 1.6f)), h1 = hash(k, 7, 75), sz = 1.1f + 0.8f * h1;
                fx.add(FireFx.FLAME, lp[0] + (h1 - 0.5f) * 1.2f, gy - 2.6f + u * (1.2f + 1.6f * h1), l[0] + (hash(k, 8, 76) - 0.5f), sz, sz * 1.5f, h1, u * 0.9f, 1f);
            }
        }
        for (float[] j : w.jets) {
            if (j[1] < near || j[1] > far) continue;
            float pw = World3D.jetPower(j, w.time), warn = World3D.jetWarn(j, w.time);
            Mat4.setIdentity(m);                            // la bocca si vede sempre, e si accende prima del getto
            Mat4.translate(m, j[0], propY(w, j[0], j[1]) + 0.04f, j[1]);
            float vs = 1f + 0.12f * warn + 0.05f * (float) Math.sin(w.time * 5f + j[1]);
            Mat4.scale(m, vs, 1, vs);
            g.draw(vent, m, 1f, 1f - 0.2f * warn, 1f - 0.5f * warn, 1f, 0.9f + 0.1f * Math.max(warn, pw));
            if (hgtBase(pw, warn) <= 0) {                   // spento: due fiammelle basse sempre accese e braci che salgono, così la bocca non passa inosservata
                for (int k = 0; k < 2; k++) {
                    float fl = 0.8f + 0.3f * (float) Math.sin(w.time * (8f + k * 5f) + j[1] * 3f + k);
                    Mat4.setIdentity(m);
                    Mat4.translate(m, j[0] + (k - 0.5f) * 0.3f, propY(w, j[0], j[1]) + 0.02f, j[1] + (0.5f - k) * 0.2f);
                    Mat4.rotateY(m, k * 1.3f + w.time * 0.4f);
                    Mat4.scale(m, 0.5f, 0.28f * fl, 0.5f);
                    g.draw(flame, m, 1f, 1f, 1f, 0.75f, 1f);
                }
                float ph = (w.time * 0.9f + j[1] * 0.37f) % 1f;
                Mat4.setIdentity(m);
                Mat4.translate(m, j[0] + 0.25f * (float) Math.sin(w.time * 3f + j[1]), propY(w, j[0], j[1]) + 0.2f + ph * 1.1f, j[1]);
                Mat4.scale(m, 0.1f, 0.1f, 0.1f);
                g.draw(ember, m, 1f, 0.8f, 0.4f, 1f - ph, 1f);
            }
            float hgt = pw > 0 ? 2.5f * (0.45f + 0.55f * pw) : warn > 0 ? 0.25f + 0.45f * warn : 0f;
            if (hgt <= 0) continue;
            float gy = propY(w, j[0], j[1]);
            boolean full = pw > 0;
            boolean near30 = j[1] - w.pz < 26f;
            int np = full ? near30 ? 11 : 5 : near30 ? 4 : 2;
            for (int k = 0; k < np; k++) {                                 // colonna di fiamma: sbuffi che salgono dalla bocca e si allargano
                float life = full ? 0.42f + 0.2f * hash(k, 3, 81) : 0.5f, u = w.time / life + hash(k, 5, 82) + j[1] * 0.37f + j[0], cyc = (float) Math.floor(u), ag = u - cyc;
                float h1 = hash(k, (int) cyc, 83), h2 = hash(k, (int) cyc, 84), sz = (full ? 0.62f + 0.5f * ag + 0.3f * h1 : 0.45f + 0.2f * h1) * (near30 ? 1f : 1.3f);
                fx.add(FireFx.FLAME, j[0] + (h1 - 0.5f) * 0.28f * (1f + ag), gy + 0.18f + ag * hgt * 0.88f, j[1] + (h2 - 0.5f) * 0.28f * (1f + ag), sz, sz * 1.5f, h1 + 0.09f * k, ag * 0.85f,
                        full ? 0.95f : 0.45f + 0.45f * warn);
            }
            fx.add(FireFx.GLOW, j[0], gy + 0.07f, j[1], full ? 3.4f : 2f, full ? 3.4f : 2f, 0.3f, 0f, full ? 0.6f : 0.3f * warn);
        }
        if (!Float.isNaN(w.fireZ) && w.fireZ > camZ - 12f) chaseFire(w);
    }

    private final FireFx fx = new FireFx();
    final Atmos atmos = new Atmos(this, fx);
    private final Ridge ridge = new Ridge(this);
    private final Crag crag = new Crag(this);
    private Mesh stormVeil;
    final SkyFx skyFx = new SkyFx(this, fx);
    final SkyDecor skyDecor = new SkyDecor(this, fx, ridge);

    /**
     * Il fronte dell'incendio che insegue: una fascia di fiamme profonda qualche metro, alta sui fianchi (il bosco) e più bassa sulla
     * pista, dove non deve coprire il robot. Davanti lingue basse che si allungano, dietro terra bruciata con le braci, sopra il fumo.
     */
    private void chaseFire(World3D w) {
        float low = chaserLow(w), f = w.fireZ, eyeZ = -(view[8] * view[12] + view[9] * view[13] + view[10] * view[14]);
        float eyeX = -(view[0] * view[12] + view[1] * view[13] + view[2] * view[14]), eyeY = -(view[4] * view[12] + view[5] * view[13] + view[6] * view[14]);
        for (int i = 0; i < 10; i++) {                                      // terreno: bruciato dietro, arroventato sotto e davanti al fronte
            float x = (i % 5 - 2) * 3.1f, z = f - 1.6f - (i / 5) * 2.6f;
            fx.add(FireFx.SCORCH, x, fireGround(w, x, z) + 0.06f, z, 5f, 4.4f, hash(i, 1, 90), w.time * 0.35f, fireOnFloor(w, x, z) ? 0.8f : 0f);
            float zg = f + 0.8f + (i / 5) * 1.4f;
            fx.add(FireFx.GLOW, x, fireGround(w, x, zg) + 0.08f, zg, 6f, 5f, hash(i, 2, 90), 0f, 0.42f + 0.1f * (float) Math.sin(w.time * 9f + i));
        }
        for (int i = 0; i < 190; i++) {
            float life = 0.6f + 0.6f * hash(i, 1, 91), u = w.time / life + hash(i, 2, 91), cyc = (float) Math.floor(u), ag = u - cyc;
            int c = (int) cyc;
            float h1 = hash(i, c, 92), h2 = hash(i, c, 93), h3 = hash(i, c, 94);
            boolean side = i % 5 < 3;                                       // tre su cinque nel bosco ai lati, due sulla pista
            float x = side ? (h1 < 0.5f ? -1 : 1) * (2.3f + 6.2f * h2) : (h1 - 0.5f) * 5.4f;
            float back = side ? 3.8f * h3 : 2.4f * h3;
            float z = f + 0.45f - back - 0.9f * ag;                         // salendo resta indietro: il fronte avanza
            float tall = side ? 1.3f + 1.9f * hash(i, c, 95) * Math.min(1f, (Math.abs(x) - 2f) / 2.5f) : 0.75f + 0.5f * hash(i, c, 95);
            tall *= 1f - 0.6f * low;
            float sz = (side ? 1.9f + 1.0f * h2 : 1.15f + 0.55f * h3) * (1f - 0.3f * ag);
            float y = fireGround(w, x, z) + sz * 0.45f + ag * tall;
            float dx = x - eyeX, dy = y - eyeY, dz = z - eyeZ, dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            float str = Math.max(0f, Math.min(1f, (dist - 1.6f) / 2.6f));  // vicino alla camera svanisce: non acceca
            float t = (z - eyeZ) / Math.max(0.5f, w.pz - eyeZ);             // sulla linea tra camera e robot si fa trasparente
            if (t > 0.05f && t < 1f) {
                float lx = eyeX + (w.px - eyeX) * t - x, lyy = eyeY + (w.py + 0.7f - eyeY) * t - y, off = (float) Math.sqrt(lx * lx + lyy * lyy);
                str *= Math.max(0.04f, Math.min(1f, (off - 0.95f) / 1.1f));
            }
            fx.add(FireFx.FLAME, x, y, z, sz, sz * 1.5f, h1 + 0.031f * (i % 7), ag, str * 0.95f);
        }
        for (int i = 0; i < 26; i++) {                                      // lingue basse che corrono avanti sul terreno
            float life = 0.45f + 0.3f * hash(i, 1, 96), u = w.time / life + hash(i, 2, 96), cyc = (float) Math.floor(u), ag = u - cyc;
            float h1 = hash(i, (int) cyc, 97), h2 = hash(i, (int) cyc, 98), x = (h1 - 0.5f) * 9f, z = f + 0.2f + 1.3f * ag * (0.5f + h2);
            float sz = 0.55f + 0.4f * h2;
            fx.add(FireFx.FLAME, x, fireGround(w, x, z) + sz * 0.4f + 0.25f * ag, z, sz, sz * 1.25f, h1, ag, 0.85f);
        }
        for (int i = 0; i < 30; i++) {                                      // fumo sopra i fianchi
            float life = 1.8f + 1.2f * hash(i, 1, 99), u = w.time / life + hash(i, 2, 99), cyc = (float) Math.floor(u), ag = u - cyc;
            float h1 = hash(i, (int) cyc, 100), h2 = hash(i, (int) cyc, 101), x = (h1 < 0.5f ? -1 : 1) * (3f + 6f * h2), z = f - 1f - 3.5f * hash(i, (int) cyc, 102) - ag;
            float sz = 1.8f + 2.4f * ag, y = fireGround(w, x, z) + 2.6f + 3.4f * ag;
            float dz = z - eyeZ, dx = x - eyeX, dist = (float) Math.sqrt(dx * dx + dz * dz + (y - eyeY) * (y - eyeY));
            fx.add(FireFx.SMOKE, x + 0.5f * (float) Math.sin(w.time + i), y, z, sz, sz, h2, ag, 0.55f * Math.max(0f, Math.min(1f, (dist - 2.5f) / 3f)));
        }
        for (int i = 0; i < 44; i++) {                                      // faville sparate in avanti e in alto
            float life = 0.9f + 0.9f * hash(i, 1, 103), u = w.time / life + hash(i, 2, 103), cyc = (float) Math.floor(u), ag = u - cyc;
            float h1 = hash(i, (int) cyc, 104), h2 = hash(i, (int) cyc, 105), x = (h1 - 0.5f) * 11f + 0.5f * (float) Math.sin(w.time * 3f + i), z = f + ag * (1f + 3.5f * h2);
            float sz = 0.16f * (1f - 0.5f * ag);
            fx.add(FireFx.SPARK, x, fireGround(w, x, z) + 0.6f + ag * (1.5f + 2.5f * h1), z, sz * 1.6f, sz * 1.6f, 0.5f, 0f, 1f - ag);
        }
    }

    private boolean fireOnFloor(World3D w, float x, float z) {
        return Math.abs(x) > HALF || w.cell((int) Math.floor(x + World3D.HALF5), (int) Math.floor(z)) != World3D.PIT;
    }

    /** Da dove si alza il fuoco: il terreno, il piano dei blocchi rialzati o, nei burroni, la lava. */
    private float fireGround(World3D w, float x, float z) {
        z = Math.max(0f, z);
        if (Math.abs(x) > HALF) return groundAt(x, z);
        return fireOnFloor(w, x, z) ? propY(w, x, z) : -2.2f;
    }

    // ------------------------------------------------------------------ isola tropicale

    private Mesh[] crateKinds;
    private float gateY;
    private Mesh lily, lotus;
    private Mesh boomBall, boomRing, crusherBlock, crusherChain, crusherBeam, crusherPost, raftMesh, boulderMesh;

    private void buildBoom() {
        if (boomBall != null) return;
        MeshBuilder b = new MeshBuilder().color(255, 190, 70);
        b.ellipsoid(0, 0, 0, 1, 1, 1, 18, 12);
        boomBall = b.build(-1, true, false);
        b = new MeshBuilder().color(255, 240, 200);
        b.cylinder(0, -0.04f, 0.04f, 0, 1f, 0.82f, 24, true, false);
        boomRing = b.build(-1, true, false);
    }

    /** Casse dell'isola, usate in tutti i livelli: legno, dinamite (al posto della TNT), instabile, molla, ripartenza, rinforzata. */
    private void buildCrates() {
        crateKinds = new Mesh[6];
        int[] tex = {Img.R3J_CRATE, Img.R3J_TNT, Img.R3J_NITRO, Img.R3J_BOUNCE, Img.R3J_CHECK, Img.R3J_STEEL};
        for (int k = 0; k < 6; k++) {
            MeshBuilder b = new MeshBuilder();
            b.roundBox(0, 0.5f, 0, 0.94f, 0.94f, 0.94f, 0.07f, 63, 3);
            crateKinds[k] = b.build(tex[k], false, true);
            crateKinds[k].spec = k == 5 ? 0.35f : 0.15f; crateKinds[k].shine = k == 5 ? 30f : 18f;
        }
        dynamite = MineModels.dynamite();
        thunderCloud = MineModels.thunderCloud();
        iceSpikes = MineModels.iceSpikes(); lavaRock = MineModels.lavaRock(); lavaGlow = MineModels.lavaGlow(); bramble = MineModels.bramble();
        bolt = MineModels.bolt();
        dynSpark = MineModels.spark();
        springBox = CrateModels.spring();
        MeshBuilder cb = new MeshBuilder();
        mineCart(cb);
        cartMesh = cb.wrap(0, 1.3f).build(com.valeriodipaolo.platformgame.core.Img.R3F_METAL, false, true);
        cartMesh.spec = 0.35f; cartMesh.shine = 22f;
    }

    private void buildIsland() {
        buildBoom();
        MeshBuilder b = new MeshBuilder();                                          // pestello: blocco di pietra scolpita con la faccia di un idolo
        b.roundBox(0, 0.8f, 0, 0.98f, 1.6f, 0.98f, 0.08f);
        crusherBlock = b.build(dry == 22 ? Img.R3F_BLOCK : Img.R3J_TEMPLE, false, true);
        crusherBlock.spec = 0.1f; crusherBlock.shine = 12f;
        // il pestello non pende più da una fune che sale fino al cielo: scorre sotto una trave orizzontale che attraversa il sentiero
        // sopra la sua corsa (portale con due pilastri fuori dalle corsie), appeso a due catenelle sottili e corte
        b = new MeshBuilder().color(70, 66, 60);
        b.cylinder(0, 0, 1f, 0, 0.022f, 0.022f, 5, false, false);
        crusherChain = b.build(-1, false, true);
        b = new MeshBuilder();
        if (dry == 22) {                                                            // fabbrica: trave a doppia T d'acciaio
            b.color(92, 96, 102);
            b.box(0, 0.03f, 0, 6.1f, 0.06f, 0.34f); b.box(0, 0.32f, 0, 6.1f, 0.06f, 0.34f); b.box(0, 0.175f, 0, 6.1f, 0.26f, 0.07f);
        } else {                                                                    // tempio: tronco grezzo con la corteccia e le legature di liana
            final float[] bark = FoeModels.rgb(92, 64, 40), barkD = FoeModels.rgb(54, 38, 24), rope = FoeModels.rgb(150, 126, 76);
            FoeModels.loft(b, new float[][] {{-3.05f, 0.17f, 0}, {-1.5f, 0.19f, 0.01f}, {0f, 0.17f, -0.01f}, {1.5f, 0.18f, 0.01f}, {3.05f, 0.16f, 0}},
                    new float[] {0.17f, 0.18f, 0.17f, 0.18f, 0.16f}, new float[] {0.16f, 0.17f, 0.16f, 0.17f, 0.15f}, 0, 1, 0, 28, 1f, new FoeModels.Paint() {
                        @Override void col(float t, float an, float x, float y, float z, float[] o) {
                            float g = 0.5f + 0.5f * (float) Math.sin(an * 7f + (float) Math.sin(x * 3f) * 2f);     // solchi della corteccia lungo il tronco
                            FoeModels.mix(barkD, bark, 0.15f + 0.85f * g * g * (0.75f + 0.25f * (float) Math.sin(x * 23f)), o);
                        }
                    }, 4f, 1f);
            b.colorf(0.62f, 0.5f, 0.34f);                                           // le teste tagliate del tronco, più chiare con gli anelli
            b.ellipsoid(-3.06f, 0.17f, 0, 0.02f, 0.16f, 0.15f, 10, 6);
            b.ellipsoid(3.06f, 0.16f, 0, 0.02f, 0.15f, 0.14f, 10, 6);
            for (float x : new float[] {-2.2f, -0.8f, 0.8f, 2.2f}) {                 // legature: tre giri di liana per nodo
                for (int k = -1; k <= 1; k++) {
                    float[][] ring = new float[13][];
                    for (int q = 0; q <= 12; q++) { float an = q * 6.2832f / 12; ring[q] = new float[] {x + k * 0.045f, 0.17f + (float) Math.sin(an) * 0.19f, (float) Math.cos(an) * 0.18f}; }
                    float[] rr = new float[13]; java.util.Arrays.fill(rr, 0.022f);
                    FoeModels.tube(b, ring, rr, 5, FoeModels.flat(rope));
                }
            }
        }
        crusherBeam = b.wrap(0, 1.0f).build(com.valeriodipaolo.platformgame.core.Img.FOE_NUT, false, true);
        crusherBeam.spec = 0.08f; crusherBeam.shine = 10f;
        b = new MeshBuilder();
        b.color(dry == 22 ? 84 : 112, dry == 22 ? 88 : 104, dry == 22 ? 94 : 92);
        b.roundBox(0, 0.5f, 0, 0.36f, 1f, 0.36f, 0.05f);                            // pilastro di altezza 1, scalato in verticale
        crusherPost = b.build(dry == 22 ? -1 : Img.R3J_TEMPLE, false, true);         // nel tempio, di pietra scolpita come i blocchi
        b = new MeshBuilder();                                          // zattera: quattro tronchi legati
        for (int i = 0; i < 4; i++) {
            float x = -0.36f + i * 0.24f;
            b.colorf(0.62f + 0.06f * (i % 2), 0.44f, 0.26f);
            FoeModels.tube(b, new float[][] {{x, 0.08f, -0.46f}, {x, 0.1f, 0f}, {x, 0.08f, 0.46f}}, new float[] {0.12f, 0.13f, 0.12f}, 8, FoeModels.flat(new float[] {0.62f + 0.06f * (i % 2), 0.44f, 0.26f}));
        }
        b.colorf(0.86f, 0.78f, 0.5f);
        b.box(0, 0.2f, -0.28f, 0.9f, 0.05f, 0.08f);
        b.box(0, 0.2f, 0.28f, 0.9f, 0.05f, 0.08f);
        raftMesh = b.wrap(0, 1.4f).build(com.valeriodipaolo.platformgame.core.Img.FOE_NUT, false, true);
        raftMesh.spec = 0.05f; raftMesh.shine = 8f;
        b = new MeshBuilder();                                          // il masso del tempio: pietra sbozzata, bitorzoluta, con muschio nelle conche
        b.ellipsoid(0, 0, 0, 1, 1, 1, 44, 30);
        b.rough(0, 0.13f, 1.4f, 31);
        b.rough(0, 0.035f, 4.5f, 32);
        b.shadeByRelief(0.82f, 1.12f);
        boulderMesh = b.build(Img.R3_ROCK, false, true);
        boulderMesh.spec = 0.08f; boulderMesh.shine = 10f;
    }

    /** Palma: tronco ad arco a anelli e una corona di fronde che ricadono, fatte di foglioline. */
    private void palm(float x, float y, float z, float h, Random r) {
        lightAt(x, z, 1f);
        palm(mb(K_TRUNK, z), mb(K_FROND, z), lt, x, y, z, h, r);
    }

    static void palm(MeshBuilder tb, MeshBuilder pb, float[] lt, float x, float y, float z, float h, Random r) {
        float lean = (x > 0 ? 1 : -1) * (0.4f + 0.5f * r.nextFloat()), rz = (r.nextFloat() - 0.5f) * 0.8f;
        int n = Math.max(12, Math.round(h * 3.4f));                       // tronco vero: anelli delle vecchie foglie, piede svasato, corteccia grigia e fibrosa
        float[][] c = new float[n][];
        float[] rad = new float[n];
        for (int i = 0; i < n; i++) {
            float t = i / (float) (n - 1);
            c[i] = new float[] {x + lean * t * t * h * 0.35f, y + t * h, z + rz * t * t};
            rad[i] = (0.155f - 0.06f * t + 0.07f * (float) Math.exp(-t * h * 2.2f)) * (i % 2 == 0 ? 1.07f : 0.93f);
        }
        final float[] sun = {lt[0], lt[1], lt[2]}; final float y0 = y, hh = h; final int N = n;
        int mk = tb.mark();
        FoeModels.tube(tb, c, rad, 9, new FoeModels.Paint() {
            @Override void col(float t, float a, float px, float py, float pz, float[] o) {
                float q = (py - y0) / hh, k = (((int) (q * (N - 1) + 0.5f)) % 2 == 0 ? 1.45f : 1.0f) * (0.85f + 0.3f * vnoise(a * 2f, py * 3f, 37)) * (0.72f + 0.28f * Math.min(1f, q * 4f));
                o[0] = sun[0] * k; o[1] = sun[1] * k * 0.93f; o[2] = sun[2] * k * 0.84f;
            }
        });
        tb.wrap(mk, 0.9f);
        float[] top = c[n - 1];
        // chioma: fronde pennate vere (r3j_frond), ognuna una striscia curva lungo il rachide piegata a V verso il basso,
        // le foglioline pendono dai due lati; quelle giovani in alto più dritte, le vecchie in basso ricadono e sono più scure
        int fronds = 10 + r.nextInt(4);
        float rot = r.nextFloat() * 6.283f;
        for (int k = 0; k < fronds; k++) {
            float az = rot + k * 2.39996f, ca = (float) Math.cos(az), sa = (float) Math.sin(az);
            float age = k / (float) fronds;                                // 0 = giovane, in alto; 1 = vecchia, ricade
            float len = 2.0f + 0.7f * r.nextFloat(), up = 0.9f - 1.0f * age, droop = 0.9f + 1.1f * age;
            float tone = (1.05f - 0.35f * age) * (0.9f + 0.2f * r.nextFloat());
            int seg = 7;
            float[][] P = new float[seg + 1][];
            for (int i = 0; i <= seg; i++) {
                float t = i / (float) seg;
                P[i] = new float[] {top[0] + ca * len * t, top[1] + up * t * len * 0.6f - droop * t * t * len * 0.55f, top[2] + sa * len * t};
            }
            for (int i = 0; i < seg; i++) {
                float t0 = i / (float) seg, t1 = (i + 1) / (float) seg;
                float w0 = 0.55f * (1f - 0.55f * t0), w1 = 0.55f * (1f - 0.55f * t1);
                for (int sgn = -1; sgn <= 1; sgn += 2) {                   // due falde: le foglioline scendono dal rachide (V rovesciata)
                    float hx = -sa * sgn, hz = ca * sgn, fall = 0.55f;
                    float[] a0 = P[i], a1 = P[i + 1];
                    float[] b0 = {a0[0] + hx * w0, a0[1] - w0 * fall, a0[2] + hz * w0}, b1 = {a1[0] + hx * w1, a1[1] - w1 * fall, a1[2] + hz * w1};
                    float vA = 0.5f, vB = sgn < 0 ? 0.02f : 0.98f;
                    float nx = hx * 0.5f, ny = 0.85f, nz = hz * 0.5f;
                    float l0 = tone * lt[0] * 1.10f, g0 = tone * lt[1] * 0.98f, bl0 = tone * lt[2] * 1.15f;
                    float[][] q = {{a0[0], a0[1], a0[2], t0, vA, 1f}, {a1[0], a1[1], a1[2], t1, vA, 1f}, {b1[0], b1[1], b1[2], t1, vB, 0.78f},
                                   {a0[0], a0[1], a0[2], t0, vA, 1f}, {b1[0], b1[1], b1[2], t1, vB, 0.78f}, {b0[0], b0[1], b0[2], t0, vB, 0.78f}};
                    for (float[] v : q) {
                        pb.colorf(l0 * v[5], g0 * v[5], bl0 * v[5]);
                        pb.sway(0.25f + 0.75f * v[3]);
                        pb.vert(v[0], v[1], v[2], nx, ny, nz, v[3], v[4]);
                    }
                }
            }
        }
        pb.sway(0);
        // ciuffo di noci di cocco sotto la chioma
        tb.colorf(0.45f, 0.36f, 0.18f);
        for (int k = 0; k < 3; k++) {
            float a = rot + k * 2.1f;
            tb.ellipsoid(top[0] + (float) Math.cos(a) * 0.16f, top[1] - 0.12f, top[2] + (float) Math.sin(a) * 0.16f, 0.11f, 0.12f, 0.11f, 8, 6);
        }
    }

    private void drawIslandCrate(World3D w, Gfx3D g, int k) {
        int kind = w.crateKind[k];
        float t = w.crateT[k];
        if (kind == World3D.C_TNT) {                                    // dinamite: con la miccia spenta finché non la si accende saltandoci sopra
            Mat4.rotateY(m, 0.6f * ((k * 7) % 5 - 2) / 2f);
            boolean lit = t > 0;
            float sw = lit ? 1f + 0.12f * t / World3D.TNT_FUSE : 1f;
            float fl = lit && (float) Math.sin(t * (4f + 10f * t / World3D.TNT_FUSE) * 6.283f) > 0 ? 1f : 0f;
            Mat4.scale(m, sw, sw, sw);
            g.draw(dynamite, m, 1, 1, 1, 1, 0.08f + 0.55f * fl);
            if (lit) {
                float sp = 0.85f + 0.4f * (float) Math.sin(w.time * 47f + k * 3) * (float) Math.sin(w.time * 23f);
                Mat4.translate(m, MineModels.FUSE_X, MineModels.FUSE_Y - 0.12f * t / World3D.TNT_FUSE, MineModels.FUSE_Z);   // la miccia si accorcia
                Mat4.rotateY(m, w.time * 13f + k);
                Mat4.scale(m, sp, sp, sp);
                g.draw(dynSpark, m, 1, 1, 1, 1, 1f);
            }
            return;
        }
        if (kind == World3D.C_BOUNCE) {                                 // molla: si schiaccia e rimbalza quando ci si atterra
            float sq = 1f;
            if (t > 0 && w.time - t < 0.3f) sq = 1f - 0.35f * (float) Math.sin(Math.PI * (w.time - t) / 0.3f);
            Mat4.scale(m, 1f, sq, 1f);
            g.draw(springBox, m, 1, 1, 1, 1, 0.08f);
            return;
        }
        if (kind == World3D.C_NITRO && Levels3W.isRun(w.levelNo) && !heaven) {     // nelle fughe: l'ostacolo del tema, non la dinamite
            Mat4.rotateY(m, k * 1.3f);
            if (aurora) g.draw(iceSpikes, m, 1, 1, 1, 1, 0.08f);
            else if (fire) { g.draw(lavaRock, m, 1, 1, 1, 1, 0.55f); g.draw(lavaGlow, m, 1, 1, 1, 1, 0.75f + 0.25f * (float) Math.sin(w.time * 3f + k)); }
            else g.draw(bramble, m, 1, 1, 1, 1, 0);
            return;
        }
        if (kind == World3D.C_NITRO && !w.carts.isEmpty() && heaven && !w.wood) {           // in cielo: nuvoletta temporalesca che scarica fulmini
            Mat4.translate(m, 0, 0.04f * (float) Math.sin(w.time * 2f + k), 0);
            Mat4.rotateY(m, 0.6f * ((k * 7) % 5 - 2) / 2f);
            g.draw(thunderCloud, m, 1, 1, 1, 1, 0.05f);
            if ((float) Math.sin(w.time * 5.3f + k * 2.1f) > 0.55f && ((int) (w.time * 30f) % 3 != 0)) {
                Mat4.rotateY(m, k * 1.7f);
                g.draw(bolt, m, 1, 1, 1, 1, 1f);
            }
            return;
        }
        if (kind == World3D.C_NITRO && !w.carts.isEmpty()) {                     // miniera: fascio di dinamite con la miccia che sfrigola
            Mat4.rotateY(m, 0.6f * ((k * 7) % 5 - 2) / 2f + 0.03f * (float) Math.sin(w.time * 29f + k));
            g.draw(dynamite, m, 1, 1, 1, 1, 0.1f + 0.08f * (float) Math.sin(w.time * 9f + k));
            float fl = 0.75f + 0.35f * (float) Math.sin(w.time * 47f + k * 3) * (float) Math.sin(w.time * 23f);
            Mat4.translate(m, MineModels.FUSE_X, MineModels.FUSE_Y, MineModels.FUSE_Z);
            Mat4.rotateY(m, w.time * 13f + k);
            Mat4.scale(m, fl, fl, fl);
            g.draw(dynSpark, m, 1, 1, 1, 1, 1f);
            return;
        }
        if (kind == World3D.C_NITRO) {                                  // l'instabile saltella e trema da sola
            float j = (float) Math.max(0, Math.sin(w.time * 7f + k * 1.3f));
            Mat4.translate(m, 0, 0.08f * j * j * j, 0);
            Mat4.rotateY(m, 0.08f * (float) Math.sin(w.time * 31f + k));
            g.draw(crateKinds[kind], m, 1, 1, 1, 1, 0.35f + 0.25f * (float) Math.sin(w.time * 9f));
        } else if (kind == World3D.C_TNT && t > 0) {                    // accesa: lampeggia sempre più in fretta e si gonfia
            float rate = 4f + 10f * t / World3D.TNT_FUSE, fl = (float) Math.sin(t * rate * 6.283f) > 0 ? 1f : 0f, sw = 1f + 0.12f * t / World3D.TNT_FUSE;
            Mat4.scale(m, sw, sw, sw);
            g.draw(crateKinds[kind], m, 1, 1, 1, 1, 0.15f + 0.6f * fl);
        } else if (kind == World3D.C_BOUNCE && t > 0 && w.time - t < 0.3f) {
            float u = (w.time - t) / 0.3f, sq = 1f - 0.3f * (float) Math.sin(Math.PI * u);
            Mat4.scale(m, 1f + (1f - sq) * 0.5f, sq, 1f + (1f - sq) * 0.5f);
            g.draw(crateKinds[kind], m, 1, 1, 1, 1, 0.1f);
        } else if (kind == World3D.C_STEEL && t > 0 && w.time - t < 0.4f) {    // rinforzata colpita a vuoto: vibra come una lastra e manda un lampo metallico
            float u = (w.time - t) / 0.4f, d = (1f - u) * (1f - u), fl = 1f + 0.7f * d * d;
            Mat4.translate(m, 0.035f * d * (float) Math.sin(u * 70f), 0, 0.02f * d * (float) Math.cos(u * 55f));
            Mat4.scale(m, 1f + 0.05f * d, 1f - 0.08f * d * (float) Math.abs(Math.cos(u * 30f)), 1f + 0.05f * d);
            g.draw(crateKinds[kind], m, fl, fl, fl * 1.08f, 1, 0.08f + 0.55f * d * d);
        } else {
            g.draw(crateKinds[kind], m, 1, 1, 1, 1, kind == World3D.C_CHECK ? 0.25f : 0.08f);
        }
    }

    private Mesh[] splint;

    /** La cassa in pezzi, con lo stesso volo del 2D: nove assi che schizzano via girando, ricadono e, se c'è terra sotto, ci restano un attimo. */
    private void drawWrecks(World3D w, Gfx3D g) {
        if (w.wrecks.isEmpty()) return;
        if (splint == null) {
            splint = new Mesh[3];
            for (int i = 0; i < 3; i++) {
                MeshBuilder b = new MeshBuilder();
                if (i == 0) b.colorf(0.60f, 0.35f, 0.15f); else if (i == 1) b.colorf(0.46f, 0.25f, 0.10f); else b.colorf(0.62f, 0.65f, 0.70f);
                b.box(0, 0, 0, i == 2 ? 0.55f : 0.70f, 0.055f, i == 2 ? 0.12f : 0.20f);
                splint[i] = b.build(-1, false, true);
                splint[i].castShadow = false;
            }
        }
        for (float[] q : w.wrecks) {
            float t = q[3], end = Math.min(1f, (World3D.WRECK_LIFE - t) / 0.22f); int seed = (int) q[6];
            for (int i = 0; i < 9; i++) {
                float r1 = rnd01(seed, i), r2 = rnd01(seed + 9, i), r3 = rnd01(seed + 23, i), a = i * 0.698f + r1 * 0.6f, ox = (float) Math.cos(a) * 0.3f, oz = (float) Math.sin(a) * 0.3f, oy = (i % 3 - 1) * 0.3f, sp = 1.1f + 1.9f * r1;
                float up = 2.2f + 3.6f * r2, tt = t, floor = q[5] + 0.05f, y0 = q[1] + oy;
                if (q[5] > -50f) { float hit = (up + (float) Math.sqrt(Math.max(0f, up * up + 4f * 9f * (y0 - floor)))) / 18f; tt = Math.min(t, Math.max(0f, hit)); }      // a terra si ferma, sdraiata
                Mat4.setIdentity(m);
                Mat4.translate(m, q[0] + ox + ox / 0.3f * sp * tt, y0 + up * tt - 9f * tt * tt, q[2] + oz + oz / 0.3f * sp * tt);
                boolean down = tt < t; float turn = (r2 - 0.5f) * 22f * tt + r1 * 6f;
                Mat4.rotateY(m, turn * 0.6f + r3 * 6f);
                if (!down) { Mat4.rotateX(m, turn); Mat4.rotateZ(m, turn * 0.7f + r3); }
                float k = (0.95f + 0.35f * r3) * (0.25f + 0.75f * end);
                Mat4.scale(m, k, k, k);
                g.draw(splint[q[4] > 0 && i % 3 == 1 ? 2 : i & 1], m, 1, 1, 1, 1, 0.05f);
            }
        }
    }
    private static float rnd01(int a, int b) { int h = a * 374761393 + b * 668265263; h = (h ^ (h >> 13)) * 1274126177; return ((h ^ (h >> 16)) & 0xffff) / 65536f; }

    /** Quota della trave dei pestelli della riga z: subito sopra la corsa del più alto (in alto il blocco arriva a 3,1 + 1,6). */
    private static float crusherBeamY(World3D w, float z) {
        float f = 0;
        for (float[] o : w.crushers) if (o[1] == z) f = Math.max(f, w.floorAt((int) o[0], (int) o[1]));
        return f + 3.1f + 1.6f + 0.15f;
    }

    /** Un raggio laser lungo len centrato in (x, y, z): anima, alone e foschia, con un leggero tremolio. */
    private void laser(Gfx3D g, float x, float y, float z, float len, float on, float fl) {
        float sx = len / (W + 0.2f);
        Mat4.setIdentity(m); Mat4.translate(m, x, y, z); Mat4.scale(m, sx, 1, 1);
        g.draw(laserHalo, m, 1, 1, 1, 0.16f * on * fl, 1);
        Mat4.setIdentity(m); Mat4.translate(m, x, y, z); Mat4.scale(m, sx, fl, fl);
        g.draw(laserGlow, m, 1, 1, 1, 0.55f * on, 1);
        Mat4.setIdentity(m); Mat4.translate(m, x, y, z); Mat4.scale(m, sx, 1, 1);
        g.draw(laserBeam, m, 1, 1, 1, on, 1);
    }

    private void drawIslandProps(World3D w, Gfx3D g) {
        for (float[] c : w.crushers) {
            float z = c[1] + 0.5f;
            if (z < nearZ || z > farZ + (back ? 0 : 4)) continue;
            float floor = w.floorAt((int) c[0], (int) c[1]), bot = floor + World3D.crusherBottom(c, w.time), warn = World3D.crusherWarn(c, w.time);
            float x = c[0] - HALF + 0.5f + 0.03f * warn * (float) Math.sin(w.time * 60f);
            Mat4.setIdentity(m);
            Mat4.translate(m, x, bot, z);
            g.draw(crusherBlock, m, 1, 1, 1, 1, 0.05f + 0.25f * warn);
            float beam = crusherBeamY(w, c[1]);
            for (int sd = -1; sd <= 1; sd += 2) {                       // due catenelle corte fino alla trave
                Mat4.setIdentity(m);
                Mat4.translate(m, x + 0.28f * sd, bot + 1.6f, z);
                Mat4.scale(m, 1, Math.max(0.05f, beam - bot - 1.6f), 1);
                g.draw(crusherChain, m, 1, 1, 1, 1, 0);
            }
            boolean first = true;                                        // una trave per riga, anche con tre pestelli affiancati
            for (float[] o : w.crushers) { if (o == c) break; if (o[1] == c[1]) { first = false; break; } }
            if (first) {
                Mat4.setIdentity(m);
                Mat4.translate(m, 0, beam, z);
                g.draw(crusherBeam, m, 1, 1, 1, 1, 0);
                for (int sd = -1; sd <= 1; sd += 2) {
                    float px = sd * 2.85f, gy = w.floorAt(sd < 0 ? 0 : W - 1, (int) c[1]);
                    Mat4.setIdentity(m);
                    Mat4.translate(m, px, gy - 0.2f, z);
                    Mat4.scale(m, 1, beam + 0.55f - gy, 1);
                    g.draw(crusherPost, m, 1, 1, 1, 1, 0);
                }
            }
            Mat4.setIdentity(m);                                         // ombra che si stringe mentre il blocco scende
            Mat4.translate(m, x, propY(w, x, z) + 0.03f, z);
            float sc = 1.6f - 0.25f * Math.min(1f, (bot - floor) / 3.1f);
            Mat4.scale(m, sc, 1, sc);
            g.draw(shadow, m, 1, 1, 1, 0.9f, 1);
        }
        for (float[] r : w.rafts) {
            float z = r[1] + 0.5f;
            if (z < nearZ || z > farZ + 4) continue;
            float sink = World3D.raftSink(r, w.time);
            if (sink >= 0.999f) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, r[0] - HALF + 0.5f, -0.18f - 0.9f * sink + 0.04f * (float) Math.sin(w.time * 2f + z), z);
            Mat4.rotateZ(m, 0.04f * (float) Math.sin(w.time * 1.6f + z * 0.7f) + (r[2] >= 0 ? 0.1f * (float) Math.sin(w.time * 30f) * (1 - sink) : 0));
            if (spring) {                                              // ninfee: una foglia sola anche quando occupa quattro caselle
                float n = r.length > 6 ? r[6] : 1f; if (n == 0f) continue;
                if (lily == null) lily = LilyModels.leaf(); if (lotus == null) lotus = LilyModels.flower();
                float cx = r[0] - HALF + n / 2, cz = r[1] + n / 2, bob = 0.03f * (float) Math.sin(w.time * 1.8f + cz);
                Mat4.setIdentity(m); Mat4.translate(m, cx, -0.07f - 0.9f * sink + bob, cz); Mat4.rotateY(m, hash((int) r[0], (int) r[1], 77) * 6.283f); Mat4.rotateZ(m, 0.03f * (float) Math.sin(w.time * 1.3f + cz) + (r[2] >= 0 ? 0.05f * (float) Math.sin(w.time * 26f) * (1 - sink) : 0));
                Mat4.scale(m, n * 0.49f, n > 1 ? 1f : 0.8f, n * 0.49f); g.draw(lily, m, 1, 1, 1, 1, 0);
                if (n > 1 && ((int) r[1] / 4) % 2 == 0) { float a = 0.8f + 2f * ((int) r[1] % 3); Mat4.setIdentity(m); Mat4.translate(m, cx + 0.72f * (float) Math.cos(a), -0.02f - 0.9f * sink + bob, cz + 0.72f * (float) Math.sin(a)); Mat4.scale(m, 0.5f, 0.5f, 0.5f); g.draw(lotus, m, 1, 1, 1, 1, 0.12f); }
                continue;
            }
            if (dry == 22) { if (slab == null) { MeshBuilder q = new MeshBuilder(); q.color(150, 156, 168); q.roundBox(0, 0.06f, 0, 0.96f, 0.22f, 0.96f, 0.06f, 63, 2); q.color(236, 178, 40); q.box(0, 0.172f, -0.40f, 0.9f, 0.012f, 0.10f); q.box(0, 0.172f, 0.40f, 0.9f, 0.012f, 0.10f); q.color(90, 96, 108); for (int c = 0; c < 4; c++) q.box(c < 2 ? -0.34f : 0.34f, 0.178f, c % 2 == 0 ? -0.24f : 0.24f, 0.09f, 0.02f, 0.09f); slab = q.build(-1, false, true); slab.spec = 0.35f; slab.shine = 18f; } float ht = r[2] >= 0 ? Math.min(1f, (w.time - r[2]) / r[3]) : 0f; g.draw(slab, m, 1f + 0.9f * ht, 1f - 0.45f * ht, 1f - 0.7f * ht, 1, 0.55f * ht); continue; }      // lastra d'acciaio: si arroventa e va giù
            g.draw(raftMesh, m, 1, 1, 1, 1, isle == 18 ? 0.25f : 0);
        }
        if (w.chase == 2) { drawBoulder(w, g); drawBreakables(w, g); }

    }

    private Mesh slab;

    /** Esplosioni (casse TNT, ricci di castagno che cadono). */
    private Mesh shard;

    /** Ostacolo del tema che va in pezzi (ghiaccio, rovi): schegge che volano via e una nuvoletta, niente fiammata. */
    private void drawShatter(World3D w, Gfx3D g, float[] bm, boolean ice) {
        if (shard == null) {
            MeshBuilder b = new MeshBuilder();
            b.colorf(1f, 1f, 1f);
            b.bipyramid(0, 0, 0, 0.09f, 0.2f, 4);
            shard = b.build(-1, false, true);
            shard.spec = 0.9f;
            shard.shine = 60f;
        }
        if (snowPuff == null) { snowWall = MineModels.snowWall(); snowPuff = MineModels.snowPuff(); }
        float t = bm[2], u = t / 0.7f, base = bm.length > 3 ? bm[3] : 0f;
        for (int i = 0; i < 14; i++) {
            float a = i * 2.39996f, sp = 2.2f + 2.4f * hash(i, 7, 91), up = 3f + 4f * hash(i, 3, 92);
            float y = base + 0.5f + up * t - 9.8f * t * t;
            if (y < base) y = base;
            Mat4.setIdentity(m);
            Mat4.translate(m, bm[0] + (float) Math.cos(a) * sp * t, y, bm[1] + (float) Math.sin(a) * sp * t);
            Mat4.rotateY(m, a + t * 9f);
            Mat4.rotateX(m, t * 12f + i);
            float sc = 0.7f + 0.8f * hash(i, 5, 93);
            Mat4.scale(m, sc, sc, sc);
            if (ice) g.draw(shard, m, 0.78f, 0.93f, 1f, 1f, 0.35f);
            else g.draw(shard, m, i % 3 == 0 ? 0.3f : 0.42f, i % 3 == 0 ? 0.5f : 0.3f, 0.16f, 1f, 0f);
        }
        float r = 0.5f + 1.4f * (float) Math.sqrt(u);
        Mat4.setIdentity(m);
        Mat4.translate(m, bm[0], base + 0.5f, bm[1]);
        Mat4.scale(m, r, r * 0.6f, r);
        g.draw(snowPuff, m, ice ? 1f : 0.7f, ice ? 1f : 0.62f, ice ? 1f : 0.5f, 0.6f * (1f - u), ice ? 0.3f : 0f);
    }

    private void drawBooms(World3D w, Gfx3D g) {
        if (boomBall == null) return;
        boolean themed = Levels3W.isRun(w.levelNo) && !heaven && !fire;           // nelle corse di neve e di primavera l'ostacolo si rompe, non esplode
        for (float[] bm : w.booms) {
            if (themed && !(bm.length > 4 && bm[4] == 1)) { drawShatter(w, g, bm, aurora); continue; }                                    // esplosione: palla di fuoco che si gonfia e svanisce, anello d'urto a terra
            float u = bm[2] / 0.7f, r = (0.4f + 1.9f * (float) Math.sqrt(u)) * (bm.length > 4 && bm[4] == 1 ? 0.72f : 1f);   // il riccio scoppia più piccolo
            Mat4.setIdentity(m);
            Mat4.translate(m, bm[0], (bm.length > 3 ? bm[3] : 0f) + 0.08f, bm[1]);
            Mat4.scale(m, r * 1.3f, 1, r * 1.3f);
            g.draw(boomRing, m, 1, 1, 1, 0.22f * (1f - u) * (1f - u), 1);
        }
    }

    /** Lo scoppio: lingue di fuoco che si gonfiano verso l'esterno, fumo scuro che sale e scintille, nella stessa mesh del fuoco. */
    private void boomFx(World3D w) {
        boolean themed = Levels3W.isRun(w.levelNo) && !heaven && !fire;
        for (int q = 0; q < w.booms.size(); q++) {
            float[] bm = w.booms.get(q);
            if (themed && !(bm.length > 4 && bm[4] == 1)) continue;
            float u = Math.min(1f, bm[2] / 0.7f), e = 1f - (1f - u) * (1f - u), s = bm.length > 4 && bm[4] == 1 ? 0.72f : 1f, y0 = (bm.length > 3 ? bm[3] : 0f) + 0.45f; int sd = (int) (bm[0] * 13f + bm[1] * 7f);
            fx.add(FireFx.GLOW, bm[0], y0 - 0.35f, bm[1], 5.5f * s, 5.5f * s, 0.5f, 0f, 0.9f * (1f - u));
            for (int k = 0; k < 9; k++) {
                float a = 6.2832f * (k + hash(k, sd, 971)) / 9f, d = (0.2f + 1.25f * e) * (0.5f + 0.7f * hash(k, sd, 972)) * s, sz = (0.9f + 1.3f * e) * s;
                fx.add(FireFx.SMOKE, bm[0] + d * (float) Math.cos(a), y0 + 0.2f + 1.5f * e * hash(k, sd, 973), bm[1] + d * (float) Math.sin(a), sz, sz, hash(k, sd, 974), 0.15f + 0.8f * u, 0.95f * Math.min(1f, u * 4f) * (1f - u * 0.6f));
            }
            for (int k = 0; k < 16; k++) {
                float a = 6.2832f * (k + hash(k, sd, 975)) / 16f, d = (0.1f + 1.35f * e) * (0.25f + 0.9f * hash(k, sd, 976)) * s, sz = (0.8f + 1.1f * e) * s * (0.7f + 0.6f * hash(k, sd, 977));
                fx.add(FireFx.FLAME, bm[0] + d * (float) Math.cos(a), y0 + 1.1f * e * hash(k, sd, 978), bm[1] + d * (float) Math.sin(a), sz, sz * 1.15f, hash(k, sd, 979), 0.08f + 0.87f * u, 1f);
            }
            for (int k = 0; k < 14; k++) {
                float a = 6.2832f * hash(k, sd, 980), v = 1.6f + 2.4f * hash(k, sd, 981), t = bm[2];
                fx.add(FireFx.SPARK, bm[0] + v * t * 1.6f * (float) Math.cos(a), y0 + (2f + 4f * hash(k, sd, 982)) * t - 5f * t * t, bm[1] + v * t * 1.6f * (float) Math.sin(a), 0.22f, 0.22f, 0.5f, 0f, 1f - u);
            }
        }
    }

    /** Il masso del tempio: rotola alle spalle del robot (che lo vede arrivare, con la camera girata). */
    private Mesh snowWall, snowPuff, lavaSheet, beaconBall, beaconBeam;

    /** Debug: bagliore pulsante e colonna di luce alta dove si trova il gettone (dentro una cassa, addosso a un nemico, ovunque). */
    private void drawCoinBeacon(World3D w, Gfx3D g) {
        float[] c = w.debugCoinPos();
        if (c == null) return;
        if (beaconBall == null) {
            MeshBuilder b = new MeshBuilder();
            b.colorf(1f, 0.85f, 0.25f);
            b.ellipsoid(0, 0, 0, 1f, 1f, 1f, 14, 10);
            beaconBall = b.build(-1, true, false);
            b = new MeshBuilder();
            b.colorf(1f, 0.9f, 0.35f);
            b.cylinder(0, 0f, 1f, 0, 1f, 1f, 10, false, false);
            beaconBeam = b.build(-1, true, false);
        }
        float pul = 0.5f + 0.5f * (float) Math.sin(w.time * 6f);
        for (int k = 1; k <= 3; k++) {
            float r = 0.35f + 0.35f * k + 0.2f * pul;
            Mat4.setIdentity(m);
            Mat4.translate(m, c[0], c[1], c[2]);
            Mat4.scale(m, r, r, r);
            g.draw(beaconBall, m, 1, 1, 1, (0.28f + 0.2f * pul) / k, 1f);
        }
        Mat4.setIdentity(m);
        Mat4.translate(m, c[0], c[1], c[2]);
        Mat4.scale(m, 0.12f + 0.05f * pul, 40f, 0.12f + 0.05f * pul);
        g.draw(beaconBeam, m, 1, 1, 1, 0.35f + 0.25f * pul, 1f);
    }

    /**
     * Nelle fughe l'inseguitore, quando arriva tra la camera e il robot, si abbassa (0 = alto quanto deve, 1 = basso): un muro di
     * fiamme o di neve alto cinque metri davanti alla camera coprirebbe tutto il percorso proprio nel momento più pericoloso.
     */
    private float chaserLow(World3D w) {
        if (w.carts.isEmpty() || Float.isNaN(w.fireZ)) return 0f;
        float cam = w.pz - 6f;
        return Math.max(0f, Math.min(1f, (w.fireZ - (cam - 1.5f)) / 2.5f));
    }

    /** La valanga: un muro di neve che rotola (due strati sfasati) e sbuffi di polvere bianca sparati in avanti. */
    private void drawAvalanche(World3D w, Gfx3D g) {
        if (Float.isNaN(w.fireZ) || w.fireZ < w.pz - 40f) return;
        if (snowWall == null) { snowWall = MineModels.snowWall(); snowPuff = MineModels.snowPuff(); }
        float z = w.fireZ, gy = Math.max(0f, groundAt(0, Math.max(0f, z)));
        for (int layer = 0; layer < 2; layer++) {
            Mat4.setIdentity(m);
            Mat4.translate(m, layer * 0.6f - 0.3f, gy - 0.2f + 0.15f * (float) Math.sin(w.time * 5f + layer * 2f), z - layer * 0.8f);
            Mat4.rotateY(m, layer * 3.1f);
            float sc = 1f + 0.05f * (float) Math.sin(w.time * 7f + layer), low = chaserLow(w);
            Mat4.scale(m, sc, sc * (1f + 0.1f * layer) * (1f - 0.7f * low), sc);
            g.draw(snowWall, m, 1, 1, 1, 1, 0.25f);
        }
        for (int i = 0; i < 18; i++) {
            float h1 = hash(i, 2, 3), h2 = hash(i, 5, 7), h3 = hash(i, 11, 13);
            float u = (w.time * (0.8f + h3 * 0.6f) + h1) % 1f;
            float x = (h2 - 0.5f) * 7.5f, y = gy + 0.5f + (3.5f * h1 + u * 1.2f) * (1f - 0.7f * chaserLow(w)), pz = z + 0.6f + u * (2.5f + 2.5f * h3);
            Mat4.setIdentity(m);
            Mat4.translate(m, x, y, pz);
            float s2 = 0.35f + 0.6f * u;
            Mat4.scale(m, s2, s2, s2);
            Mat4.rotateY(m, h1 * 6.283f + u * 2f);                          // ogni sbuffo girato in modo diverso: non sembrano copie
            g.draw(snowPuff, m, 1, 1, 1, 0.26f * (1 - u) * (1 - u), 0.2f);       // polvere che si dissolve, non bolle
        }
    }

    /** La lava: una lingua incandescente che avanza dietro al robot (il muro di fiamme del tema la accompagna). */
    private void drawLavaFlood(World3D w, Gfx3D g) {
        if (Float.isNaN(w.fireZ) || w.fireZ < w.pz - 45f) return;
        if (lavaSheet == null) lavaSheet = MineModels.lavaSheet();
        Mat4.setIdentity(m);
        Mat4.translate(m, 0, Math.max(0f, groundAt(0, Math.max(0f, w.fireZ))) + 0.25f, w.fireZ);
        g.draw(lavaSheet, m, 1, 1, 1, 1, 0.85f + 0.15f * (float) Math.sin(w.time * 2.3f));
    }

    private void drawBoulder(World3D w, Gfx3D g) {
        if (Float.isNaN(w.fireZ) || w.fireZ < w.pz - 40f) return;
        float rad = 2.3f, z = w.fireZ - rad * 0.3f;
        float gy = Math.max(0f, groundAt(0, Math.max(0f, z)));
        if (!Float.isNaN(w.rampZ0) && z > w.rampZ0 - rad) gy = Math.max(Math.max(0f, w.rampY(z)), gy < 0 ? 0 : Math.min(gy, w.rampY(z) + 0.01f));   // sulla rampa sale senza scatti (e passa sopra le buche)
        Mat4.setIdentity(m);
        Mat4.translate(m, 0, gy + rad - 0.15f, z);
        Mat4.rotateX(m, w.fireZ / rad + (w.boulderStuck() ? 0.04f * (float) Math.sin(w.time * 30f) * Math.max(0, 1 - w.cineT) : 0));
        Mat4.scale(m, rad, rad, rad);
        g.draw(boulderMesh, m, 1, 1, 1, 1, 0.05f);
        Mat4.setIdentity(m);
        Mat4.translate(m, 0, gy + 0.05f, z);
        Mat4.scale(m, rad * 2.2f, 1, rad * 1.6f);
        g.draw(shadow, m, 1, 1, 1, 1, 1);
    }

    private static float hgtBase(float pw, float warn) { return pw > 0 ? 1f : warn > 0 ? 0.5f : 0f; }

    /** Il bosco che brucia: fiamme lungo i tronchi e tra i rami degli alberi vicini, ceppi e tizzoni accesi, fumo che deriva. */
    private void drawTreeFlames(World3D w) {
        for (int i = 0; i < trees.length; i++) {
            Tree t = trees[i];
            if (t.row > 1 || t.z < w.pz - 4 || t.z > w.pz + 62 || (i * 7 + (int) t.z) % 3 != 0) continue;
            float d = t.z - w.pz;
            int n = d < 14f ? 5 : d < 32f ? 3 : 2;
            for (int k = 0; k < n; k++) {                                // più fuochi a quote diverse, ognuno con il suo ritmo
                float life = 0.8f + 0.4f * hash(k, i, 131), u = w.time / life + hash(k, i, 132), cyc = (float) Math.floor(u), ag = u - cyc;
                float h1 = hash(k + i * 5, (int) cyc, 133), up = (k + 0.35f + 0.4f * h1) / n, a = hash(k, i, 134) * 6.283f;
                float r = 0.12f * t.h * (1f - 0.7f * up), sz = t.h * (0.30f - 0.12f * up) * (n == 2 ? 1.35f : 1f) * (1f - 0.2f * ag);
                fx.add(FireFx.FLAME, t.x + r * (float) Math.cos(a), t.y + t.h * (0.12f + 0.72f * up) + ag * t.h * 0.16f, t.z + r * (float) Math.sin(a) - 0.2f, sz, sz * 1.55f, h1 + 0.05f * k, ag, 0.9f);
            }
            if (d > 6f && d < 40f) {
                float u = w.time / 3.2f + hash(i, 1, 135), ag = u - (float) Math.floor(u), sz = 1.6f + 2.4f * ag;
                fx.add(FireFx.SMOKE, t.x + 0.6f * ag, t.y + t.h * (0.85f + 0.5f * ag), t.z, sz, sz, hash(i, (int) u, 136), ag, 0.42f);
            }
        }
        for (int i = 0; i < hot.size(); i++) {
            float[] h = hot.get(i);
            if (h[2] < w.pz - 5 || h[2] > w.pz + 42) continue;
            flames(w.time, h[0], h[1], h[2], h[3], h[3] * 0.7f, h[2] - w.pz < 20f ? 3 : 2, i);
        }
    }

    /** Pendenza della pista nella discesa sugli sci (radianti). */
    private static final float SKI_SLOPE = 0.3f, SKI_PITCH = 0.06f;
    private boolean ski;
    private Mesh skiPair, skiPoles;
    private final float[] skiTmp = new float[16];

    private Mesh pistePole;

    /** Paletti della pista ai due bordi, rossi e blu alternati, ogni otto metri: danno il senso della velocità. */
    private void drawPiste(World3D w, Gfx3D g) {
        if (pistePole == null) pistePole = SkiModels.pistePole();
        int z0 = (int) Math.floor((w.pz - 8f) / 8f), z1 = (int) Math.floor((w.pz + 90f) / 8f);
        for (int k = Math.max(0, z0); k <= z1; k++) {
            float z = k * 8f + 4f;
            if (z > w.flagZ - 4) break;
            for (int sd = -1; sd <= 1; sd += 2) {
                float x = sd * (HALF + 0.35f);
                Mat4.setIdentity(a2);
                Mat4.translate(a2, x, Math.max(0f, groundAt(sd * (HALF - 0.5f), z)), z);
                boolean red = ((k + (sd > 0 ? 1 : 0)) & 1) == 0;
                g.draw(pistePole, a2, red ? 1f : 0.25f, red ? 0.25f : 0.45f, red ? 0.2f : 1f, 1, 0.15f);
            }
        }
    }

    /** Sciatore: sci sotto i piedi, bastoncini in mano, il robot accucciato in avanti che si inclina in curva; spruzzi di neve. */
    private void drawSkier(World3D w, Gfx3D g, float baseY) {
        if (skiPair == null) { skiPair = SkiModels.skis(); skiPoles = SkiModels.poles(); }
        if (snowPuff == null) { snowWall = MineModels.snowWall(); snowPuff = MineModels.snowPuff(); }
        boolean air = !w.onGround;
        float carve = Math.max(-0.5f, Math.min(0.5f, w.vx * 0.09f));            // si gira con gli sci verso dove si sterza
        float lean = -w.vx * 0.07f;                                              // e si inclina dentro la curva
        float tuck = air ? 0.1f : 0.32f;
        float[] b = m;
        Mat4.setIdentity(b);
        Mat4.translate(b, w.px, baseY, w.pz);
        Mat4.rotateY(b, carve);
        if (w.state == World3D.DYING) Mat4.rotateX(b, -w.stateTime * 5f);
        Mat4.rotateZ(b, lean);
        System.arraycopy(b, 0, a2, 0, 16);
        if (air) Mat4.rotateX(a2, -0.12f + 0.02f * w.vy);                     // in volo le punte si alzano
        g.draw(skiPair, a2, 1, 1, 1, 1, 0);
        Mat4.translate(b, 0, -0.07f, 0);
        Mat4.rotateX(b, tuck);                                                   // accucciato, il peso in avanti
        if (w.spinning()) Mat4.rotateY(b, w.spinAngle);
        hero.still = true;
        hero.draw(g, b, w);
        g.draw(skiPoles, b, 1, 1, 1, 1, 0);
        if (!air && w.state == World3D.PLAYING) {                                // la neve che si alza dietro gli sci, di più in curva
            float sp = Math.abs(w.vz), k = Math.min(1f, sp / 12f) * (0.35f + Math.min(1f, Math.abs(w.vx) / 3f));
            for (int i = 0; i < 7; i++) {
                float u = ((w.time * 3.2f + i / 7f) % 1f);
                for (int sd = -1; sd <= 1; sd += 2) {
                    Mat4.setIdentity(a2);
                    Mat4.translate(a2, w.px + sd * 0.14f - w.vx * 0.05f * u + sd * u * 0.25f, baseY + 0.08f + u * 0.45f, w.pz - 0.7f - u * 1.6f);
                    float sc = (0.08f + u * 0.32f) * (0.6f + k);
                    Mat4.scale(a2, sc, sc, sc);
                    g.draw(snowPuff, a2, 1, 1, 1, 0.5f * (1 - u) * (0.3f + k), 0.25f);
                }
            }
        }
    }

    private void drawRobot(World3D w, Gfx3D g) {
        if (ski) drawPiste(w, g);                     // i paletti non lampeggiano col robot colpito
        boolean blink = w.state == World3D.PLAYING && w.vaultT < 0f && w.invuln > 0 && w.hurtT > 0.16f && !w.spinning() && ((int) (w.time * 14f) % 2 == 0);
        hero.flash = w.state == World3D.PLAYING && w.hurtT < 0.16f ? 1f - w.hurtT / 0.16f : 0f;   // lampo bianco del colpo subito
        if (blink) return;
        float[] b = m;
        boolean riding = cartMesh != null && w.inCart() && (w.state == World3D.PLAYING || w.state == World3D.WON) && !Levels3W.isRun(w.levelNo);   // nelle corse si va a piedi; a livello finito il carrello entra nel portone
        Mesh ride = cartMesh;
        float baseY = w.py + bumpAt(w.px, w.pz) - (w.onGround && w.quickAt(w.px, w.pz) ? 0.08f + 0.3f * w.sinkT : 0f);
        if (riding) {                                  // il carrello resta dritto sui binari: si inclina in curva, beccheggia in volo, sobbalza
            float lean = -0.045f * w.vx + 0.025f * (float) Math.sin(w.time * 11f), pitch = w.onGround ? 0.012f * (float) Math.sin(w.time * 17f) : -0.025f * w.vy;
            Mat4.setIdentity(a2);
            Mat4.translate(a2, w.px, baseY + (w.onGround ? 0.012f * (float) Math.abs(Math.sin(w.time * 13f)) : 0f), w.pz);
            Mat4.rotateZ(a2, lean);
            Mat4.rotateX(a2, pitch);
            g.draw(ride, a2, 1, 1, 1, 1, 0);
        }
        if (riding) { lastCartX = w.px; lastCartZ = w.pz; }
        else if (cartMesh != null && !Levels3W.isRun(w.levelNo)) {      // fuori dal tratto: il carrello resta sui binari dove lo si è lasciato
            for (float[] c : w.carts) {
                float cz = w.pz < c[0] ? c[0] + 0.5f : w.pz >= c[1] && c[1] - lastCartZ < 3f ? c[1] - 0.2f : Float.NaN;
                if (Float.isNaN(cz)) continue;
                float cx = w.pz < c[0] ? 0f : lastCartX;
                Mat4.setIdentity(a2);
                Mat4.translate(a2, cx, Math.max(0f, groundAt(cx, cz)), cz);
                g.draw(cartMesh, a2, 1, 1, 1, 1, 0);
            }
        }
        if (ski) { drawSkier(w, g, baseY); return; }
        Mat4.setIdentity(b);
        float lift = heroLift(w, riding);
        if (riding) {                                  // il robot sta dentro la vasca, con i piedi sul fondo, e si piega con il carrello
            System.arraycopy(a2, 0, b, 0, 16);
            Mat4.translate(b, 0, MineModels.RIDE, 0);
        } else Mat4.translate(b, w.px, baseY, w.pz);
        Mat4.rotateY(b, w.yaw + (w.spinning() ? w.spinAngle : 0) + (float) Math.atan(turnAt(w.pz + 0.5f) - turnAt(w.pz - 0.5f)) * (float) Math.cos(w.yaw));   // in curva guarda lungo il sentiero
        if (w.state == World3D.DYING) Mat4.rotateX(b, -w.stateTime * 5f);
        if (w.cable >= 0 || Math.abs(w.swing) > 0.01f) { Mat4.translate(b, 0, Alps.ARMS, 0); Mat4.rotateZ(b, w.swing); Mat4.translate(b, 0, -Alps.ARMS, 0); }
        if (w.vaultT >= 0f) { Mat4.translate(b, 0, 0.75f, 0); Mat4.rotateX(b, w.vaultAngle()); Mat4.translate(b, 0, -0.75f, 0); }      // la capriola sopra il gradino
        hero.still = riding;                          // nel carrello sta fermo, non corre
        noBend.g = g; noBend.lift = lift; swing(w.px, w.pz, sw); noBend.slide = turnAt(w.pz) + sw[0]; noBend.slideZ = sw[1];                 // il carrello segue i dossi vertice per vertice, il robot tutto intero
        hero.draw(noBend, b, w);
    }

    /**
     * Il robot non si piega con i dossi (vertice per vertice si inclinerebbe e si deformerebbe sui pendii): lo si alza tutto
     * intero. A terra sta alla quota del terreno sotto i piedi. In volo (salto, planata con la giravolta) non resta incollato al
     * terreno: la quota cambia con calma, ed è tenuta solo quel tanto che serve perché i piedi non entrino nel pendio e tocchino
     * terra giusti all'atterraggio (lo scarto concesso è l'altezza da terra).
     */
    private float heroLift(World3D w, boolean riding) {
        float here = bendAt(w.pz), dt = liftT < 0 || w.time < liftT ? 1f : Math.min(0.1f, w.time - liftT);
        liftT = w.time;
        if (riding || w.onGround || w.grip || w.cable >= 0 || dt >= 1f || w.state != World3D.PLAYING) { lift = here; return lift; }
        float ahead = bendAt(w.pz + w.vz * 0.35f);       // guarda un po' avanti: sale prima del pendio invece di sbatterci contro
        lift += (Math.max(here, ahead) - lift) * Math.min(1f, dt * 2.6f);
        float hgt = Math.max(0f, w.py - w.groundY);
        lift = Math.max(here - hgt, Math.min(here + hgt, lift));
        return lift;
    }

    private float lift, liftT = -1f;

    // ---- memoria della scheda grafica: i livelli lunghi (corse, sci, carrello) non devono accumulare tutto il terreno già percorso
    private boolean[] freed;
    private boolean anyFreed;

    /**
     * Il terreno ormai alle spalle, dove non si tornerà (oltre il punto di ripartenza e fuori da ogni inquadratura, anche quella
     * che guarda indietro), viene liberato dalla scheda grafica. Prima restava tutto caricato: nei livelli lunghi la memoria
     * cresceva fino a far chiudere il gioco.
     */
    /**
     * Terreno lontano alle spalle: oltre FREE_BEHIND metri dietro al robot, alla camera e al punto di ripartenza, i pezzi si tolgono
     * dalla scheda grafica (nei livelli lunghi la memoria finiva). Se poi si torna indietro di almeno qualche decina di metri, quei
     * pezzi si ricostruiscono in un filo a parte (restoreFreed) prima che entrino nell'inquadratura: prima si ricostruiva tutto il
     * livello in un colpo solo, nel mezzo del gioco, e il gioco si bloccava per qualche secondo.
     */
    private static final float FREE_BEHIND = 170f, RESTORE_AT = 150f, RESTORE_UPTO = 230f, PIN_KEEP = 64f;
    /** Da qui in avanti i pezzi appena ricostruiti restano, finché non si è tornati avanti di PIN_KEEP metri. */
    private float pinZ = Float.NEGATIVE_INFINITY;

    private void freeBehind(World3D w, Gfx3D g) {
        if (freed == null || rehearsing) return;
        float keep = Math.min(w.respawnZ(), Math.min(camZ, w.pz)) - FREE_BEHIND;
        if (keep >= pinZ + PIN_KEEP) pinZ = Float.NEGATIVE_INFINITY;
        for (int c = 0; c < nChunks; c++) {
            if (freed[c] || zBase + (c + 1) * CH >= keep || zBase + c * CH >= pinZ) continue;
            for (int k = 0; k < K_N; k++) if (land[k][c] != null) { g.release(land[k][c]); land[k][c] = null; }
            freed[c] = true;
            anyFreed = true;
        }
    }

    /** Pezzi da ricostruire solo questi (null = tutto il livello) e il builder che scarta gli altri. */
    private boolean[] only;
    private final MeshBuilder sink = new MeshBuilder();
    { sink.discard = true; }
    private Thread restoreThread;
    private volatile Scene3D restored;
    private volatile boolean restoreFailed;
    private int restoreFor = -1;

    private void cancelRestore() { restoreThread = null; restored = null; restoreFor = -1; restoreFailed = false; pinZ = Float.NEGATIVE_INFINITY; }

    /**
     * Si torna verso il terreno già liberato: lo si ricostruisce in un filo a parte, da una copia nuova del livello (la forma del
     * terreno non cambia giocando), solo per i pezzi che servono; quando è pronto, i pezzi entrano nella scena. Solo se un pezzo
     * liberato è già nell'inquadratura e il filo non ha finito si aspetta (succede ricominciando il livello da capo).
     */
    private boolean restoreFreed(World3D w, Gfx3D g) {
        float ref = Math.min(w.pz, camZ);
        boolean need = false;
        for (int c = 0; c < nChunks && !need; c++) if (freed[c] && zBase + (c + 1) * CH > ref - RESTORE_AT) need = true;
        if (!need) return false;
        if (restored == null && restoreThread == null) {
            final boolean[] set = new boolean[nChunks];
            for (int c = 0; c < nChunks; c++) set[c] = freed[c] && zBase + (c + 1) * CH > ref - RESTORE_UPTO;
            final int level = w.levelNo, len = w.length;
            final boolean oldVersion = !w.redesigned;                  // la copia deve essere la stessa versione (nuova o vecchia) del livello in gioco
            restoreFor = len;
            restoreFailed = false;
            Thread t = new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        com.valeriodipaolo.platformgame.core.MemorySave ms = new com.valeriodipaolo.platformgame.core.MemorySave();
                        if (oldVersion) ms.set(World3D.oldKey(level));
                        World3D copy = new World3D(ms, level);
                        Scene3D sc = new Scene3D();
                        sc.only = set;
                        if (copy.length == len) { sc.build(copy); restored = sc; } else restoreFailed = true;
                    } catch (Throwable e) { restoreFailed = true; }
                }
            }, "terreno");
            t.setPriority(Thread.MIN_PRIORITY);
            restoreThread = t;
            t.start();
        }
        // un pezzo liberato è già in vista: si aspetta il filo
        float vis0 = back ? camZ - 108f : camZ - 12f, vis1 = back ? camZ + 16f : camZ + 107f;
        boolean visible = false;
        for (int c = 0; c < nChunks && !visible; c++) { float cz0 = zBase + c * CH; if (freed[c] && cz0 + CH > vis0 && cz0 < vis1) visible = true; }
        if (visible && restored == null && restoreThread != null) {
            try { restoreThread.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        if (restoreFailed) { restoreFailed = false; restoreThread = null; if (visible) { releaseLand(g); return true; } return false; }   // ripiego: tutto da capo
        Scene3D r = restored;
        if (r == null || restoreFor != w.length) return false;
        for (int c = 0; c < nChunks; c++) {
            if (!freed[c] || r.only == null || !r.only[c]) continue;
            for (int k = 0; k < K_N; k++) land[k][c] = r.land[k][c];
            freed[c] = false;
            pinZ = Math.min(pinZ == Float.NEGATIVE_INFINITY ? Float.POSITIVE_INFINITY : pinZ, zBase + c * CH);
        }
        anyFreed = false;
        for (int c = 0; c < nChunks; c++) if (freed[c]) anyFreed = true;
        restored = null;
        restoreThread = null;
        return false;
    }

    private void releaseLand(Gfx3D g) {
        for (int k = 0; k < K_N; k++) for (int c = 0; c < nChunks; c++) if (land[k][c] != null) { g.release(land[k][c]); land[k][c] = null; }
    }
    private final NoBend noBend = new NoBend();

    /**
     * Disegna una cosa senza storcerla nelle curve: la mesh vi si posa tutta intera, girata come la strada nel punto (ax, az). Con lo stesso perno più cose restano accostate com'erano.
     * m = già spostata in (x, y, z), senza rotazione.
     */
    void rigid(Gfx3D g, Mesh q, float[] m, float x, float z, float ax, float az, float em) {
        if (!hillsOn) { g.draw(q, m, 1, 1, 1, 1, em); return; }
        float sl = hill[256] < 0.5f ? 0f : turnAt(az + 0.5f) - turnAt(az - 0.5f), co = 1f / (float) Math.sqrt(1f + sl * sl), dx = x - ax, dz = z - az; swing(ax, az, sw);
        float vx = ax + turnAt(az) + sw[0] + dx * co + dz * sl * co, vz = az + sw[1] - dx * sl * co + dz * co; boolean nb = q.noBend;
        Mat4.rotateY(m, (float) Math.atan(sl)); noBend.g = g; noBend.lift = bendAt(az) + 1e-4f; noBend.slide = vx - x; noBend.slideZ = vz - z; noBend.draw(q, m, 1, 1, 1, 1, em); q.noBend = nb; q.lift = q.slide = q.slideZ = 0f;
    }

    /** Inoltra il disegno con le mesh segnate come da non piegare sui dossi: le si alza tutte intere della quota data. */
    private static final class NoBend implements Gfx3D {
        Gfx3D g;
        float lift, slide, slideZ;
        @Override public void begin(float[] v, float[] p, float r, float gg, float b, float s, float e, float m) { g.begin(v, p, r, gg, b, s, e, m); }
        @Override public void backdrop(Mesh m) { g.backdrop(m); }
        @Override public void draw(Mesh m, float[] model, float r, float gg, float b, float a, float em) { if (m != null) { m.noBend = true; m.lift = lift; m.slide = slide; m.slideZ = slideZ; } g.draw(m, model, r, gg, b, a, em); }
        @Override public void time(float t) { g.time(t); }
        @Override public void grade(float r, float gg, float b) { g.grade(r, gg, b); }
        @Override public void bend(float[] hill, float z0, float k) { g.bend(hill, z0, k); }
        @Override public void lights(float[] l) { g.lights(l); }
        @Override public void mood(float[] m) { g.mood(m); }
        @Override public void end() { g.end(); }
        @Override public void release(Mesh m) { g.release(m); }
    }

    private final float[] a2 = new float[16];
    private float enemyDt, lastEnemyT = -1f;
    private float lastCartX, lastCartZ = -99f;

    /** Carrello da miniera: vasca d'acciaio svasata e arrugginita, bordo ribattuto, rinforzi, ruote con il bordino su due assi. */
    private static void mineCart(MeshBuilder b) { MineModels.cart(b); }

    private static float[] lerp3(float[] a, float[] b, float t) { return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t}; }

    /** Ruota con l'asse lungo x: disco di raggio r e spessore w. */
    private static void wheel(MeshBuilder b, float cx, float cy, float cz, float r, float w) {
        int n = 14;
        for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n;
            float y0 = cy + r * (float) Math.cos(a0), z0 = cz + r * (float) Math.sin(a0), y1 = cy + r * (float) Math.cos(a1), z1 = cz + r * (float) Math.sin(a1);
            float ny = (float) Math.cos((a0 + a1) / 2), nz = (float) Math.sin((a0 + a1) / 2);
            b.quad(cx - w, y0, z0, cx + w, y0, z0, cx + w, y1, z1, cx - w, y1, z1, 0, ny, nz, 0, 0, 1, 1);
            for (int s = -1; s <= 1; s += 2) {
                b.vert(cx + s * w, cy, cz, s, 0, 0, 0, 0); b.vert(cx + s * w, y0, z0, s, 0, 0, 0, 0); b.vert(cx + s * w, y1, z1, s, 0, 0, 0, 0);
            }
        }
    }

    /**
     * La galleria della miniera: armature di tronchi squadrati a mano con i saettoni, lanterne a petrolio appese a una catena,
     * tre binari d'acciaio su traversine di legno e massicciata, e ai lati il materiale di scavo: detriti, travi, barili,
     * casse, vagoncini abbandonati, vene di cristalli che brillano.
     */
    private void buildMine(World3D w, int z0, int z1, Random r) {
        float hx = HALF + 0.15f;
        for (int z = z0 + ((2 - z0) % 7 + 7) % 7; z < z1; z += 7) {
            lightAt(0, z, 1f);
            float k = 0.9f;
            MeshBuilder t = mb(K_TRUNK, z);
            for (int side = -1; side <= 1; side += 2) {                // ritti: tronchi squadrati, un po' storti
                float x = side * hx, y = groundAt(x, z);
                lightAt(x, z, 1f);
                t.colorf(0.82f * lt[0] * k, 0.78f * lt[1] * k, 0.76f * lt[2] * k);             // il colore è nella trama del legno
                int mk = t.mark();
                t.roundBox(x, y + 3.05f, z, 0.34f, 6.1f + 0.1f * r.nextFloat(), 0.34f, 0.06f, 63, 2);
                t.rough(mk, 0.035f, 2.5f, z * 3 + side);
                mk = t.mark();                                          // saettone tra ritto e cappello
                beam(t, x, y + 5.05f, z, x - side * 0.9f, 6.0f, z, 0.11f);
                t.rough(mk, 0.02f, 3f, z * 5 + side);
            }
            t.colorf(0.76f * lt[0] * k, 0.72f * lt[1] * k, 0.7f * lt[2] * k);
            int mk = t.mark();
            t.roundBox(0, 6.2f, z, hx * 2 + 0.7f, 0.36f, 0.38f, 0.06f, 63, 3);    // cappello: alto, il carrello col doppio salto ci passa sotto
            t.rough(mk, 0.04f, 2f, z * 7);
            // lanterna a petrolio appesa a una staffa sul ritto (fuori dalla traiettoria del carrello, anche in salto)
            int ls = (z / 7) % 2 == 0 ? -1 : 1;
            float lx = ls * (hx - 0.32f), ly = groundAt(ls * hx, z) + 4.95f;
            MeshBuilder p = mb(K_PROP, z);
            p.colorf(0.18f, 0.17f, 0.16f);
            p.box(ls * (hx - 0.17f), ly + 0.02f, z, 0.32f, 0.04f, 0.05f);                    // staffa
            for (int c = 0; c < 3; c++) p.box(lx, ly - 0.07f - c * 0.1f, z, 0.03f, 0.08f, 0.03f);
            p.colorf(0.22f, 0.2f, 0.18f);
            p.cylinder(lx, ly - 0.98f, ly - 0.92f, z, 0.11f, 0.11f, 10, true, true);          // base
            p.cylinder(lx, ly - 0.64f, ly - 0.6f, z, 0.07f, 0.12f, 10, true, true);           // cappello della lanterna
            for (int q = 0; q < 4; q++) { float a = q * 1.5708f + 0.4f; p.box(lx + 0.1f * (float) Math.cos(a), ly - 0.78f, z + 0.1f * (float) Math.sin(a), 0.015f, 0.3f, 0.015f); }
            MeshBuilder gl = mb(K_GLOW, z);
            gl.colorf(1f, 0.78f, 0.36f);
            gl.ellipsoid(lx, ly - 0.78f, z, 0.075f, 0.13f, 0.075f, 10, 7);                    // vetro acceso
            atmos.lamps.add(new float[] {lx, ly - 0.78f, z, 1.7f});
        }
        // pareti: massi sporgenti a varie altezze, che rompono le superfici lisce della roccia
        for (int side = -1; side <= 1; side += 2) for (float z = z0 + r.nextFloat(); z < z1; z += 1.4f + 2f * r.nextFloat()) {
            float d = 1.2f + 3.2f * r.nextFloat(), x = side * (HALF + d), y = groundAt(x, z) - 0.35f;
            lightAt(x, z, 1f);
            MeshBuilder rk = mb(K_ROCK, z);
            float sh = 1.2f + 0.4f * r.nextFloat();
            rk.colorf(sh * 0.62f * lt[0], sh * 0.53f * lt[1], sh * 0.46f * lt[2]);
            float sz = 0.35f + 0.7f * r.nextFloat();
            rk.rock(x, y, z, sz * (0.8f + 0.4f * r.nextFloat()), sz * (0.6f + 0.6f * r.nextFloat()), sz, r.nextInt(9999), 7, 5);
        }
        // vene di cristalli e di minerale nelle pareti
        for (int side = -1; side <= 1; side += 2) for (float z = z0 + r.nextFloat() * 6f; z < z1; z += 5f + 9f * r.nextFloat()) {
            float x = side * (HALF + 1.4f + r.nextFloat() * 1.5f), y = groundAt(x, z) + 0.3f + r.nextFloat() * 1.5f;
            MeshBuilder gl = mb(K_GLOW, z);
            boolean gold = r.nextFloat() < 0.3f;
            int nc = 3 + r.nextInt(4);
            for (int c = 0; c < nc; c++) {
                float h = 0.15f + 0.3f * r.nextFloat();
                if (gold) gl.colorf(1f, 0.8f, 0.35f); else gl.colorf(0.35f + 0.2f * r.nextFloat(), 0.75f, 1f);
                gl.quartz(x - side * 0.15f * r.nextFloat(), y + (r.nextFloat() - 0.3f) * 0.3f, z + (r.nextFloat() - 0.5f) * 0.5f, 0.04f + 0.05f * r.nextFloat(), h, r.nextInt(99));
            }
        }
        buildRails(w, z0, z1, r);
        // corsie esterne: pietrisco, travi accatastate, barili, casse e qualche vagoncino abbandonato
        // fuori dalle corsie, oltre i ritti delle armature: il carrello (largo fino a 1,55 m dal centro) non li sfiora mai
        for (int side = -1; side <= 1; side += 2) for (float z = z0 + r.nextFloat() * 4f; z < z1; z += 2.5f + 5f * r.nextFloat()) {
            float x = side * (HALF + 0.5f + 0.35f * r.nextFloat());
            float fz = ((z - 2f) % 7f + 7f) % 7f;
            if (Math.min(fz, 7f - fz) < 1.5f) continue;                  // lontano dai ritti delle armature
            float y = groundAt(x, z);
            lightAt(x, z, 1f);
            float u = r.nextFloat();
            if (u < 0.4f) {
                MeshBuilder rk = mb(K_ROCK, z);
                rk.colorf(0.56f * lt[0], 0.49f * lt[1], 0.43f * lt[2]);
                for (int q = 0; q < 3; q++) rk.rock(x + side * 0.25f * r.nextFloat(), y, z + (r.nextFloat() - 0.5f) * 0.8f, 0.12f + 0.2f * r.nextFloat(), 0.1f + 0.15f * r.nextFloat(), 0.12f + 0.2f * r.nextFloat(), r.nextInt(999), 7, 5);
            } else if (u < 0.6f) {                                      // barile
                MeshBuilder p = mb(K_PROP, z);
                p.colorf(0.42f * lt[0], 0.28f * lt[1], 0.16f * lt[2]);
                p.cylinder(x, y - 0.05f, y + 0.75f, z, 0.26f, 0.26f, 12, true, false);
                p.colorf(0.22f * lt[0], 0.2f * lt[1], 0.2f * lt[2]);
                p.cylinder(x, y + 0.15f, y + 0.2f, z, 0.275f, 0.275f, 12, false, false);
                p.cylinder(x, y + 0.55f, y + 0.6f, z, 0.275f, 0.275f, 12, false, false);
            } else if (u < 0.78f) {                                     // travi accatastate
                MeshBuilder t = mb(K_TRUNK, z);
                t.colorf(0.55f * lt[0], 0.4f * lt[1], 0.26f * lt[2]);
                for (int q = 0; q < 3; q++) { int mk = t.mark(); t.roundBox(x + (q - 1) * 0.15f * side, y + 0.1f + (q == 1 ? 0.2f : 0f), z, 0.18f, 0.18f, 1.6f, 0.03f, 63, 1); t.rough(mk, 0.015f, 4f, (int) z * 3 + q); }
            } else if (u < 0.92f) {                                     // cassa di dinamite
                MeshBuilder t = mb(K_TRUNK, z);
                t.colorf(0.7f * lt[0], 0.52f * lt[1], 0.32f * lt[2]);
                t.roundBox(x, y + 0.25f, z, 0.45f, 0.5f, 0.6f, 0.03f, 63, 1);
                MeshBuilder p = mb(K_PROP, z);
                p.colorf(0.75f * lt[0], 0.12f * lt[1], 0.08f * lt[2]);
                p.box(x - side * 0.235f, y + 0.3f, z, 0.01f, 0.14f, 0.3f);
            } else {                                                    // vagoncino abbandonato, parallelo ai binari, un po' storto e inclinato
                MeshBuilder p = mb(K_PROP, z);
                MeshBuilder cart = new MeshBuilder();
                mineCart(cart);
                p.colorf(1, 1, 1);
                float[] tm = new float[16];
                Mat4.setIdentity(tm);
                Mat4.translate(tm, side * (HALF + 0.75f), y - 0.3f, z);
                Mat4.rotateY(tm, 0.12f * side);
                Mat4.rotateZ(tm, 0.1f * side);
                p.append(cart, tm, 0.9f * Math.max(0.35f, lt[0]));
                z += 3f;
            }
        }
    }

    /** Binari: tre (corsie 1-3), traversine fitte su massicciata, monconi storti dove la rotaia è spezzata. Per tutti i livelli in carrello. */
    private void buildRails(World3D w, int z0, int z1, Random r) {
        if (w.wood) wood.trestles(w);
        for (float[] c : w.carts) {
            for (int z = Math.max(z0, (int) c[0]); z < Math.min(Math.min(z1, (int) c[1]), w.length); z++) for (int x = 1; x <= 3; x++) {
                boolean hole = w.height[z * W + x] == World3D.PIT;
                float cx = x - HALF + 0.5f, gy = lvl.wood ? Math.max(0, w.height[z * W + x]) + 0.04f : 0f;
                boolean deck = w.look != null && w.look[z * W + x] == World3D.LOOK_BRIDGE;
                lightAt(cx, z, 1f);
                if (hole) {                                             // binario spezzato: un moncone di rotaia storta sul bordo
                    if (w.height[(z - 1) * W + x] != World3D.PIT) {
                        MeshBuilder p = mb(K_PROP, z);
                        p.colorf(0.4f * lt[0], 0.36f * lt[1], 0.34f * lt[2]);
                        beam(p, cx - 0.25f, 0.1f, z, cx - 0.35f, -0.5f, z + 0.5f, 0.03f);
                        beam(p, cx + 0.25f, 0.1f, z, cx + 0.15f, 0.05f, z + 0.45f, 0.03f);
                    }
                    continue;
                }
                MeshBuilder rk = mb(K_ROCK, z);                         // massicciata di pietrisco
                float gr = 0.5f + 0.1f * r.nextFloat();
                rk.colorf(gr * lt[0], gr * 0.95f * lt[1], gr * 0.9f * lt[2]);
                if (!deck) rk.box(cx, gy + 0.03f, z + 0.5f, 0.92f, 0.08f, 1.0f);
                MeshBuilder t = mb(K_TRUNK, z);
                for (int q = 0; q < 2; q++) {                           // traversine
                    float zz = z + 0.25f + q * 0.5f + (r.nextFloat() - 0.5f) * 0.06f, tk = 0.42f + 0.12f * r.nextFloat();
                    t.colorf(tk * lt[0], tk * 0.76f * lt[1], tk * 0.54f * lt[2]);
                    t.box(cx + (r.nextFloat() - 0.5f) * 0.05f, gy + 0.1f, zz, 0.86f, 0.09f, 0.17f);
                }
                MeshBuilder p = mb(K_PROP, z);                          // rotaie: suola e fungo lucido
                for (int s2 = -1; s2 <= 1; s2 += 2) {
                    float rx = cx + s2 * 0.25f;
                    p.colorf(0.28f * lt[0], 0.22f * lt[1], 0.18f * lt[2]);
                    p.box(rx, gy + 0.17f, z + 0.5f, 0.08f, 0.05f, 1.0f);
                    p.colorf(0.33f * lt[0], 0.345f * lt[1], 0.37f * lt[2]);
                    p.box(rx, gy + 0.22f, z + 0.5f, 0.05f, 0.04f, 1.0f);
                }
            }
        }
    }

    /** Trave a sezione quadra da (x0,y0,z0) a (x1,y1,z1), lato 2h. */
    private static void beam(MeshBuilder b, float x0, float y0, float z0, float x1, float y1, float z1, float h) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= l; dy /= l; dz /= l;
        float ux = -dz, uy = 0, uz = dx;                                // primo lato: orizzontale, di traverso
        float ul = (float) Math.sqrt(ux * ux + uz * uz);
        if (ul < 1e-3f) { ux = 1; uz = 0; ul = 1; }
        ux /= ul; uz /= ul;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
        float[][] o = {{ux + vx, uy + vy, uz + vz}, {-ux + vx, -uy + vy, -uz + vz}, {-ux - vx, -uy - vy, -uz - vz}, {ux - vx, uy - vy, uz - vz}};
        for (int k = 0; k < 4; k++) {
            float[] a = o[k], c = o[(k + 1) % 4];
            float nx = a[0] + c[0], ny = a[1] + c[1], nz = a[2] + c[2], nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            b.quad(x0 + a[0] * h, y0 + a[1] * h, z0 + a[2] * h, x0 + c[0] * h, y0 + c[1] * h, z0 + c[2] * h, x1 + c[0] * h, y1 + c[1] * h, z1 + c[2] * h,
                    x1 + a[0] * h, y1 + a[1] * h, z1 + a[2] * h, nx / nl, ny / nl, nz / nl, 0, 0, 1, 1);
        }
    }


    // ------------------------------------------------------------------ deserto, fabbrica, miniera

    private Mesh dynamite, dynSpark, springBox, thunderCloud, bolt, iceSpikes, lavaRock, lavaGlow, bramble;
    private Mesh cartMesh, beltBase, chevron, laserBeam, laserGlow, laserHalo, laserLens, laserPost, quickPool, cactus, dustMote;

    /** Contorno dei mondi senza bosco: cactus e massi nel deserto, tubi e serbatoi in fabbrica, travi e lanterne in miniera, binari. */
    private void buildDry(World3D w, int z0, int z1) {
        Random r = new Random(4242 + dry);
        for (int side = -1; side <= 1; side += 2) {
            for (float z = z0; z < z1; z += 1.5f + 2.5f * r.nextFloat()) {
                float d = 0.6f + 9f * r.nextFloat() * r.nextFloat(), x = side * (HALF + d), y = groundAt(x, z);
                lightAt(x, z, 1f);
                if (dry == 20 || dry == 22) {
                    continue;                                            // deserto e fabbrica: arredo dedicato più sotto
                } else {
                    if (r.nextFloat() < 0.5f) mb(K_ROCK, z).rock(x, y, z, 0.4f + 0.5f * r.nextFloat(), 0.4f + 0.8f * r.nextFloat(), 0.4f + 0.5f * r.nextFloat(), r.nextInt(999), 9, 6);
                    else {                                              // cristallo che brilla nella roccia
                        MeshBuilder p = mb(K_GLOW, z);
                        p.colorf(0.45f, 0.8f, 1.0f);
                        p.quartz(x, y + 0.3f, z, 0.12f + 0.12f * r.nextFloat(), 0.35f + 0.3f * r.nextFloat(), r.nextInt(99));
                    }
                }
            }
        }
        if (dry == 20) buildDesert(w, z0, z1, r);
        if (dry == 22) buildFactory(w, z0, z1, r);
        if (dry == 24) buildMine(w, z0, z1, r);
        else for (float[] c : w.carts) {                               // binari semplici (negli altri mondi)
            for (int z = Math.max(z0, (int) c[0]); z < Math.min(Math.min(z1, (int) c[1]), w.length); z++) for (int x = 0; x < W; x++) {
                if (w.height[z * W + x] == World3D.PIT) continue;
                float cx = x - HALF + 0.5f, y = Math.max(0, w.height[z * W + x]);
                MeshBuilder p = mb(K_PROP, z);
                p.colorf(0.42f, 0.28f, 0.16f);
                p.box(cx, y + 0.03f, z + 0.5f, 0.8f, 0.06f, 0.16f);
                p.colorf(0.62f, 0.64f, 0.7f);
                p.box(cx - 0.24f, y + 0.08f, z + 0.5f, 0.06f, 0.06f, 1.0f);
                p.box(cx + 0.24f, y + 0.08f, z + 0.5f, 0.06f, 0.06f, 1.0f);
            }
        }
        // meshes dinamiche
        MeshBuilder b = new MeshBuilder();
        mineCart(b);
        cartMesh = b.wrap(0, 1.3f).build(com.valeriodipaolo.platformgame.core.Img.R3F_METAL, false, true);
        cartMesh.spec = 0.35f; cartMesh.shine = 22f;
        b = new MeshBuilder();
        b.quad(-0.5f, 0.02f, -0.5f, 0.5f, 0.02f, -0.5f, 0.5f, 0.02f, 0.5f, -0.5f, 0.02f, 0.5f, 0, 1, 0, 0, 0, 1, 1);
        beltBase = b.build(Img.R3F_BELT, false, true);
        b = new MeshBuilder().color(250, 200, 40);
        b.quad(-0.28f, 0.04f, -0.08f, 0f, 0.04f, 0.14f, 0.28f, 0.04f, -0.08f, 0f, 0.04f, 0.02f, 0, 1, 0, 0, 0, 1, 1);
        chevron = b.build(-1, false, true);
        // raggio laser: un'anima sottile quasi bianca, un alone rosso e una foschia larga e tenue (tre tubi lungo x, trasparenti)
        float bl = W + 0.2f;
        float[][] axis = {{-bl / 2, 0, 0}, {0, 0, 0}, {bl / 2, 0, 0}};
        b = new MeshBuilder();
        FoeModels.tube(b, axis, new float[] {0.014f, 0.014f, 0.014f}, 8, FoeModels.flat(new float[] {1f, 0.92f, 0.9f}));
        laserBeam = b.build(-1, true, false);
        b = new MeshBuilder();
        FoeModels.tube(b, axis, new float[] {0.045f, 0.045f, 0.045f}, 10, FoeModels.flat(new float[] {1f, 0.18f, 0.12f}));
        laserGlow = b.build(-1, true, false);
        b = new MeshBuilder();
        FoeModels.tube(b, axis, new float[] {0.11f, 0.11f, 0.11f}, 10, FoeModels.flat(new float[] {1f, 0.3f, 0.2f}));
        laserHalo = b.build(-1, true, false);
        // emettitore: colonna d'acciaio smussata su una piastra imbullonata, bande gialle e nere alla base, due finestrelle
        // da cui escono i raggi (rivolte verso +x: il pilastro di destra si disegna girato) e una spia in cima
        b = new MeshBuilder();
        b.colorf(0.34f, 0.35f, 0.38f);
        b.roundBox(0, 0.03f, 0, 0.46f, 0.06f, 0.46f, 0.02f);
        b.colorf(0.62f, 0.63f, 0.66f);
        for (int i = 0; i < 4; i++) b.cylinder((i % 2 == 0 ? -1 : 1) * 0.18f, 0.06f, 0.08f, (i < 2 ? -1 : 1) * 0.18f, 0.022f, 0.022f, 6, true, false);
        b.colorf(0.24f, 0.25f, 0.28f);
        b.roundBox(0, 0.68f, 0, 0.28f, 1.24f, 0.28f, 0.05f);
        for (int i = 0; i < 4; i++) {                                         // bande di pericolo
            if (i % 2 == 0) b.colorf(1f, 0.78f, 0.1f); else b.colorf(0.08f, 0.08f, 0.09f);
            b.box(0, 0.1f + i * 0.045f, 0, 0.295f, 0.045f, 0.295f);
        }
        b.colorf(0.16f, 0.16f, 0.18f);
        for (int k = 0; k < 2; k++) b.roundBox(0.13f, 0.3f + k * 0.3f, 0, 0.06f, 0.14f, 0.18f, 0.02f);   // alloggi delle lenti
        b.colorf(0.5f, 0.52f, 0.56f);
        b.roundBox(0, 1.33f, 0, 0.34f, 0.07f, 0.34f, 0.02f);                    // cappello
        b.colorf(0.12f, 0.12f, 0.14f);
        for (int k = 0; k < 5; k++) b.box(-0.141f, 0.85f + k * 0.07f, 0, 0.005f, 0.035f, 0.16f);   // feritoie di raffreddamento
        laserPost = b.wrap(0, 1.1f).build(com.valeriodipaolo.platformgame.core.Img.R3F_METAL, false, true);
        laserPost.spec = 0.45f; laserPost.shine = 30f;
        b = new MeshBuilder();
        b.colorf(1f, 0.25f, 0.18f);
        for (int k = 0; k < 2; k++) b.ellipsoid(0.165f, 0.3f + k * 0.3f, 0, 0.012f, 0.045f, 0.045f, 10, 6);
        b.ellipsoid(0, 1.39f, 0, 0.05f, 0.04f, 0.05f, 8, 5);
        laserLens = b.build(-1, false, true);
        b = new MeshBuilder();
        b.quad(-0.5f, 0, -0.5f, 0.5f, 0, -0.5f, 0.5f, 0, 0.5f, -0.5f, 0, 0.5f, 0, 1, 0, 0, 0, 1, 1);
        quickPool = b.build(Img.R3S_QUICK, false, true);
        b = new MeshBuilder();
        cactusAt(b, 0, 0, 0, 1f, new Random(5));
        cactus = b.build(-1, false, true);
        cactus.spec = 0.25f; cactus.shine = 22f;                               // la pelle cerosa del cactus
        b = new MeshBuilder().color(236, 210, 160);
        b.ellipsoid(0, 0, 0, 1, 1, 1, 6, 4);
        dustMote = b.build(-1, true, false);
    }

    private final java.util.List<float[]> stacks = new java.util.ArrayList<float[]>();

    private void buildDesert(World3D w, int z0, int z1, Random r) { DryDecor.desert(this, w, z0, z1, r); }

    private void buildFactory(World3D w, int z0, int z1, Random r) { stacks.clear(); DryDecor.factory(this, w, z0, z1, r, stacks); }

    /** Cactus a candelabro: fusto a coste e due bracci che salgono. */
    /**
     * Saguaro: fusto a costole profonde (scanalature scure, creste chiare punteggiate di spine), base un po' allargata, cima arrotondata con
     * qualche fiore, braccia che escono di lato e salgono curvando dolcemente.
     */
    private void cactusAt(MeshBuilder p, float x, float y, float z, float h, Random r) {
        float tone = 0.9f + 0.2f * r.nextFloat();
        ribbed(p, new float[][] {{x, y - 0.05f * h, z}, {x, y + 0.15f * h, z}, {x, y + 0.5f * h, z}, {x, y + 0.86f * h, z}, {x, y + h, z}},
                new float[] {0.25f * h, 0.215f * h, 0.2f * h, 0.185f * h, 0.11f * h}, tone, r);
        for (int s2 = -1; s2 <= 1; s2 += 2) {
            if (r.nextFloat() < 0.25f) continue;
            float hy = y + h * (0.32f + 0.2f * r.nextFloat()), ax = s2 * 0.4f * h, top = hy + (0.3f + 0.22f * r.nextFloat()) * h;
            ribbed(p, new float[][] {{x + s2 * 0.1f * h, hy, z}, {x + ax * 0.6f, hy + 0.02f * h, z}, {x + ax * 0.95f, hy + 0.1f * h, z},
                            {x + ax, hy + 0.25f * h, z}, {x + ax, top, z}, {x + ax, top + 0.07f * h, z}},
                    new float[] {0.11f * h, 0.11f * h, 0.105f * h, 0.1f * h, 0.095f * h, 0.05f * h}, tone, r);
        }
        if (r.nextFloat() < 0.6f) {                                    // fiori sulla cima
            for (int k = 0; k < 3; k++) {
                float a = r.nextFloat() * 6.28f;
                p.colorf(1.0f, 0.86f, 0.55f);
                p.ellipsoid(x + (float) Math.cos(a) * 0.07f * h, y + h * 0.99f, z + (float) Math.sin(a) * 0.07f * h, 0.035f * h, 0.022f * h, 0.035f * h, 6, 3);
                p.colorf(0.95f, 0.75f, 0.2f);
                p.ellipsoid(x + (float) Math.cos(a) * 0.07f * h, y + h * 1.005f, z + (float) Math.sin(a) * 0.07f * h, 0.012f * h, 0.012f * h, 0.012f * h, 4, 2);
            }
        }
    }

    /** Fusto a costole lungo una linea: raggio che ondeggia con l'angolo, colore scuro nelle scanalature e chiaro (spine) sulle creste. */
    static void ribbed(MeshBuilder p, float[][] c, float[] rad, float tone, Random r) { ribbed(p, c, rad, tone, r, null); }

    /** Come sopra; lt = tinta della luce della scena (null = nessuna). */
    static void ribbed(MeshBuilder p, float[][] c, float[] rad, float tone, Random r, float[] lt) {
        float lr = lt == null ? 1f : lt[0] * 1.55f, lg = lt == null ? 1f : lt[1] * 1.5f, lb = lt == null ? 1f : lt[2] * 1.5f;
        final int SEG = 24, RIBS = 12, n = c.length;
        float[][][] P = new float[n][SEG + 1][], N = new float[n][SEG + 1][];
        for (int i = 0; i < n; i++) {
            float[] a = c[Math.max(0, i - 1)], b = c[Math.min(n - 1, i + 1)];
            float tx = b[0] - a[0], ty = b[1] - a[1], tz = b[2] - a[2], tl = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            tx /= tl; ty /= tl; tz /= tl;
            float ux = 0, uz = 1, uy = 0;                                           // un asse perpendicolare: z, salvo se la linea va lungo z
            float sx = ty * uz - tz * uy, sy = tz * ux - tx * uz, sz = tx * uy - ty * ux, sl = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
            sx /= sl; sy /= sl; sz /= sl;
            float wx = ty * sz - tz * sy, wy = tz * sx - tx * sz, wz = tx * sy - ty * sx;
            for (int j = 0; j <= SEG; j++) {
                float an = 6.2832f * j / SEG, ca = (float) Math.cos(an), sa = (float) Math.sin(an);
                float rr = rad[i] * (1f + 0.09f * (float) Math.cos(an * RIBS));
                P[i][j] = new float[] {c[i][0] + (sx * ca + wx * sa) * rr, c[i][1] + (sy * ca + wy * sa) * rr, c[i][2] + (sz * ca + wz * sa) * rr, an};
                float nb = 0.30f * (float) Math.sin(an * RIBS);                   // normale inclinata sui fianchi delle costole
                float cn = (float) Math.cos(an + nb), sn = (float) Math.sin(an + nb);
                N[i][j] = new float[] {sx * cn + wx * sn, sy * cn + wy * sn, sz * cn + wz * sn};
            }
        }
        int[][] q = {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i < n - 1; i++) for (int j = 0; j < SEG; j++) for (int[] t : q) {
            float[] v = P[i + t[0]][j + t[1]], nn = N[i + t[0]][j + t[1]];
            float crest = 0.5f + 0.5f * (float) Math.cos(v[3] * RIBS);
            float spine = crest > 0.93f && ((int) (v[1] * 23f + j) & 3) == 0 ? 1f : 0f;     // file di spine chiare sulle creste
            float k = (0.76f + 0.24f * crest) * tone;
            // verde salvia polveroso (non verde plastica), chiazzato; al piede la scorza grigio-bruna, legnosa e screpolata
            float mot = 0.88f + 0.24f * vnoise(v[0] * 6f + v[2] * 4f, v[1] * 5f, 77);
            float cork = Math.max(0f, Math.min(1f, 1f - (v[1] - c[0][1]) / 0.45f));
            float gr = (0.30f + 0.06f * cork) * k * mot, gg = (0.375f - 0.07f * cork) * k * mot, gb = (0.265f + 0.00f * cork) * k * mot;
            p.colorf((gr + 0.26f * spine) * lr, (gg + 0.22f * spine) * lg, (gb + 0.16f * spine) * lb);
            p.vert(v[0], v[1], v[2], nn[0], nn[1], nn[2], 0, 0);
        }
        // calotta in cima
        float[] tp = c[n - 1];
        p.colorf(0.31f * tone * lr, 0.38f * tone * lg, 0.27f * tone * lb);
        p.ellipsoid(tp[0], tp[1], tp[2], rad[n - 1] * 1.05f, rad[n - 1] * 0.7f, rad[n - 1] * 1.05f, 10, 5);
    }

    private void drawDryProps(World3D w, Gfx3D g) {
        int z0 = (int) Math.max(0, nearZ), z1 = (int) Math.min(w.length - 1, farZ + 1);
        if (dry == 22 && dustMote != null) for (float[] st : stacks) {           // fumo grigio che sale dalle ciminiere e si allarga
            if (st[2] < nearZ || st[2] > farZ) continue;
            for (int i = 0; i < 5; i++) {
                float u = ((w.time * 0.18f + i / 5f + st[2] * 0.07f) % 1f + 1f) % 1f, rr = 0.5f + 1.6f * u;
                Mat4.setIdentity(m);
                Mat4.translate(m, st[0] + 0.8f * u * (float) Math.sin(i * 2.1f), st[1] + 0.4f + 5f * u, st[2] + 1.5f * u);
                Mat4.scale(m, rr, rr * 0.8f, rr);
                g.draw(dustMote, m, 0.45f, 0.44f, 0.43f, 0.55f * (1f - u), 0.1f);
            }
        }
        if (w.belt != null) for (int z = z0; z <= Math.min(z1, (int) w.pz + 45); z++) for (int x = 0; x < W; x++) {
            int d = w.belt[z * W + x];
            if (d == 0) continue;
            float cx = x - HALF + 0.5f, y = Math.max(0, w.height[z * W + x]);
            float ang = d == 1 ? 1.5708f : d == 2 ? -1.5708f : d == 3 ? 0f : 3.1416f;
            Mat4.setIdentity(m);
            Mat4.translate(m, cx, y, z + 0.5f);
            Mat4.rotateY(m, ang);
            g.draw(beltBase, m, 1, 1, 1, 1, 0.05f);
            for (int i = 0; i < 2; i++) {                                // frecce che scorrono nel verso del nastro
                float u = ((w.time * (d <= 2 ? World3D.BELT_SIDE : World3D.BELT_SPEED) * 0.9f + i * 0.5f) % 1f + 1f) % 1f;
                Mat4.setIdentity(m);
                Mat4.translate(m, cx, y, z + 0.5f);
                Mat4.rotateY(m, ang);
                Mat4.translate(m, 0, 0, -0.45f + 0.9f * u);
                g.draw(chevron, m, 1, 1, 1, 1, 0.6f);
            }
        }
        if (w.quick != null) for (int z = z0; z <= Math.min(z1, (int) w.pz + 45); z++) for (int x = 0; x < W; x++) {
            if (!w.quick[z * W + x]) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, x - HALF + 0.5f, 0.03f, z + 0.5f);
            Mat4.rotateY(m, ((x + z) % 4) * 1.5708f + w.time * 0.35f);               // la sabbia mobile gira lenta su se stessa
            float pul = 1.06f + 0.02f * (float) Math.sin(w.time * 2f + x + z);
            Mat4.scale(m, pul, 1, pul);
            g.draw(quickPool, m, 1, 1, 1, 1, 0.05f);
        }
        for (float[] l : w.lasers) {
            float z = l[0] + 0.5f;
            if (z < nearZ || z > farZ) continue;
            float base = Math.max(0, w.height[(int) l[0] * W + 2]);
            float on = World3D.laserOn(l, w.time);
            for (int sd = -1; sd <= 1; sd += 2) {
                Mat4.setIdentity(m);
                Mat4.translate(m, sd * (HALF + 0.2f), base, z);
                if (sd > 0) Mat4.rotateY(m, (float) Math.PI);                // le finestrelle guardano il sentiero
                g.draw(laserPost, m, 1, 1, 1, 1, 0.04f);
                g.draw(laserLens, m, 1, 1, 1, 1, 0.25f + 0.75f * on);
            }
            if (on <= 0) continue;
            float fl = 0.85f + 0.15f * (float) Math.sin(w.time * 47f + z) * (float) Math.sin(w.time * 13f);
            for (int k = 0; k < 2; k++) {                                // due raggi, alle ginocchia e alla vita
                float y = base + 0.3f + k * 0.3f;
                if (l[3] >= 0) {                                         // varco spento: il raggio è spezzato in due
                    float gx = l[3] - HALF + 0.5f;
                    float left = gx - 0.5f + HALF + 0.1f, right = HALF + 0.1f - (gx + 0.5f);
                    if (left > 0.05f) laser(g, -HALF - 0.1f + left / 2, y, z, left, on, fl);
                    if (right > 0.05f) laser(g, HALF + 0.1f - right / 2, y, z, right, on, fl);
                } else laser(g, 0, y, z, W + 0.2f, on, fl);
            }
        }
        if (dry == 20) for (float[] t : w.thorns) {                    // nel deserto le spine sono cactus
            if (t[1] < nearZ || t[1] > farZ) continue;
            Mat4.setIdentity(m);
            Mat4.translate(m, t[0], propY(w, t[0], t[1]), t[1]);
            Mat4.scale(m, 0.85f, 0.85f, 0.85f);
            g.draw(cactus, m, 1, 1, 1, 1, 0);
        }
    }

    /** Sabbia sollevata dal vento: sbuffi che strisciano di lato, molto più fitti e veloci durante le raffiche. */
    private void drawDust(World3D w, Gfx3D g) {
        float push = w.windPush(w.pz, w.time) / World3D.GUST_PUSH;
        for (int i = 0; i < 120; i++) {
            float hx = hash(i, 1, 501), hy = hash(i, 2, 502), hz = hash(i, 3, 503);
            float span = 24f, zr = hz * span, z = zr + span * (float) Math.floor((camZ - 2f - zr) / span + 1f);
            float spd = 0.6f + 9f * Math.abs(push);
            float xr = ((hx * 16f + w.time * spd * (push < 0 ? -1 : 1)) % 16f + 16f) % 16f - 8f;
            float y = 0.2f + 2.4f * hy;
            Mat4.setIdentity(m);
            Mat4.translate(m, xr, groundAt(Math.max(-2.4f, Math.min(2.4f, xr)), z) + y, z);
            float st = 0.04f + 0.2f * Math.abs(push);
            Mat4.scale(m, st * 0.5f + 0.010f, 0.010f, 0.010f);                    // granelli, non trattini
            g.draw(dustMote, m, 1, 1, 1, 0.22f + 0.20f * Math.abs(push), 1);
        }
    }
}
