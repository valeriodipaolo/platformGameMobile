package com.valeriodipaolo.platformgame.core;

/** Elenco delle immagini del gioco: l'indice è la posizione in NAMES (nome del file PNG senza estensione). */
public final class Img {
    private Img() {}

    public static final int SKY = 0, MOUNTAINS = 1, HILLS = 2;
    public static final int GRASS = 3, DIRT = 4, FRINGE = 5, BRICK = 6, BONUS = 7, USED = 8, STONE = 9;
    public static final int GEM = 10;           // pezzo di gemma, 6 fotogrammi: GEM .. GEM+5
    public static final int HERO_IDLE = 16;
    public static final int HERO_RUN = 17;      // 4 fotogrammi
    public static final int HERO_JUMP = 21;
    public static final int ENEMY = 22;         // 2 fotogrammi
    public static final int ENEMY_FLAT = 24;
    public static final int POLE = 25, POLE_TOP = 26, FLAG = 27;
    public static final int BTN_LEFT = 28, BTN_RIGHT = 29, BTN_JUMP = 30;
    public static final int BTN_SPIN = 31;
    public static final int BATTERY = 32, COIN = 33, GEM_FULL = 34, SPIN_FX = 35;
    public static final int HERO_SPIN = 36;     // 12 pose della giravolta: HERO_SPIN .. HERO_SPIN+11
    public static final int SPIN_POSES = 12;
    public static final int TEX_GRASS = 48, SHADOW = 49, JOY_BASE = 50, JOY_KNOB = 51;
    // texture realistiche del livello 3D (tools/gen_assets3d.py)
    public static final int R3_GRASS = 52, R3_FOREST = 53, R3_DIRT = 54, R3_ROCK = 55, R3_BARK = 56, R3_BRANCH = 57;
    public static final int R3_TUFT = 58, R3_FERN = 59, R3_FLOWERS = 60, R3_RAY = 61, R3_SKY = 62, R3_MOUNTAINS = 63;
    public static final int R3_WOOD = 64, R3_FIRTREE = 65, R3_LEAF = 66;
    // livelli d'autunno (tools/gen_autumn.py)
    public static final int AU_SKY = 67, AU_MOUNTAINS = 68, AU_HILLS = 69, AU_GRASS = 70, AU_GRASS_L = 71, AU_GRASS_R = 72;
    public static final int AU_DIRT = 73, AU_DIRT_L = 74, AU_DIRT_R = 75, AU_FRINGE = 76, AU_BRICK = 77, AU_BONUS = 78, AU_USED = 79, AU_STONE = 80;
    public static final int HOG = 81, CROW = 83, ACORN = 85, ACORN_FLAT = 87;      // ricci, corvo e ghianda: 2 fotogrammi ciascuno
    public static final int R3A_GRASS = 88, R3A_FOREST = 89, R3A_TUFT = 90, R3A_FLOWERS = 91, R3A_CROWN = 92, R3A_SKY = 93, R3A_MOUNTAINS = 94, R3A_TREE = 95, R3A_FOLIAGE = 96, GATE = 97, GATE_DOOR = 98;
    public static final int AR_SKY = 99, AR_MOUNTAINS = 100, AR_HILLS = 101, AR_GRASS = 102, AR_GRASS_L = 103, AR_GRASS_R = 104,
            AR_DIRT = 105, AR_DIRT_L = 106, AR_DIRT_R = 107, AR_FRINGE = 108, AR_BRICK = 109, AR_BONUS = 110, AR_USED = 111, AR_STONE = 112;
    public static final int R3B_GRASS = 113, R3B_FOREST = 114, R3B_TUFT = 115, R3B_FLOWERS = 116, R3B_BRANCH = 117, R3B_TREE = 118,
            R3B_SKY = 119, R3B_MOUNTAINS = 120, R3B_AURORA = 121, R3B_FLAKE = 122, R3B_ICE = 123;
    /** Texture dei nemici 3D (chiare: il colore lo danno i vertici). */
    public static final int FOE_FUR = 124, FOE_PLUME = 125, FOE_CARD = 126, FOE_NUT = 127, FOE_CAP = 128, FOE_CHITIN = 129;
    /** Dettagli dei livelli 3D e stoffa del personaggio. */
    public static final int R3_TRAIL = 130, R3_CLOTH = 131;
    // livelli con l'incendio (tools/gen_fire.py)
    public static final int FR_SKY = 132, FR_MOUNTAINS = 133, FR_HILLS = 134, FR_GRASS = 135, FR_GRASS_L = 136, FR_GRASS_R = 137,
            FR_DIRT = 138, FR_DIRT_L = 139, FR_DIRT_R = 140, FR_FRINGE = 141, FR_BRICK = 142, FR_BONUS = 143, FR_USED = 144, FR_STONE = 145;
    public static final int R3C_GRASS = 146, R3C_FOREST = 147, R3C_TUFT = 148, R3C_FLOWERS = 149, R3C_BRANCH = 150, R3C_TREE = 151,
            R3C_SKY = 152, R3C_MOUNTAINS = 153, R3C_LAVA = 154, R3C_EMBER = 155, R3C_FLAME = 156;
    public static final int FR_CRUMBLE = 157, FR_VENT = 158, R3C_VENT = 159;
    // livelli di primavera (tools/gen_spring.py)
    public static final int SP_SKY = 160, SP_MOUNTAINS = 161, SP_HILLS = 162, SP_GRASS = 163, SP_GRASS_L = 164, SP_GRASS_R = 165,
            SP_DIRT = 166, SP_DIRT_L = 167, SP_DIRT_R = 168, SP_FRINGE = 169, SP_BRICK = 170, SP_BONUS = 171, SP_USED = 172, SP_STONE = 173,
            SP_SPRING = 174, SP_THORN = 175, SP_WATER = 176, SP_PETAL = 177;
    public static final int R3D_GRASS = 178, R3D_FOREST = 179, R3D_TUFT = 180, R3D_FLOWERS = 181, R3D_CROWN = 182, R3D_TREE = 183,
            R3D_FOLIAGE = 184, R3D_SKY = 185, R3D_MOUNTAINS = 186, R3D_WATER = 187, R3D_SPRING = 188;
    // livelli del cielo (tools/gen_heaven.py)
    public static final int HV_SKY = 189, HV_MOUNTAINS = 190, HV_HILLS = 191, HV_GRASS = 192, HV_GRASS_L = 193, HV_GRASS_R = 194,
            HV_DIRT = 195, HV_DIRT_L = 196, HV_DIRT_R = 197, HV_FRINGE = 198, HV_BRICK = 199, HV_BONUS = 200, HV_USED = 201, HV_STONE = 202,
            HV_SPRING = 203, HV_CRUMBLE = 204, HV_SEA = 205, HV_SPARK = 206;
    public static final int R3H_CLOUD = 207, R3H_BODY = 208, R3H_SEA = 209, R3H_MARBLE = 210, R3H_SKY = 211, R3H_MOUNTAINS = 212, R3H_SPRING = 213;
    public static final int HV_STORM = 214, HV_STORM_C = 215, HV_WHIRL = 216, HV_WHIRL_B = 217, HV_BOLT = 218, HV_SUN = 219, HV_PAD = 220;
    public static final int FX_MOLE = 221, FX_MOUND = 222, FX_SNAIL = 223, FX_SHELL = 224, FX_CHESTNUT = 225, FX_OWL_0 = 226, FX_OWL_1 = 227, FX_PENGUIN = 228, FX_SNOWMAN = 229, FX_SNOWBALL = 230, FX_LAPILLO = 231, FX_SALA = 232, FX_SALA_B = 233, FX_BREATH = 234, FX_FROG = 235, FX_FROG_J = 236, FX_PLANT = 237, FX_PLANT_O = 238, FX_STAR = 239, FX_SUNNY = 240, FX_CATAPULT = 241, FX_CATAPULT_B = 242;
    public static final int FOE_SKIN = 243, FOE_SCALE = 244, FOE_SHELL = 245, FOE_SNOW = 246, FOE_DOWN = 247, FOE_EMBER = 248, FOE_PLASMA = 249, FOE_PETAL = 250, FOE_MAHOGANY = 251;
    public static final int HERO_METAL = 252, HERO_LEATHER = 253, FX_SLUG = 254;
    /** Ciclo di corsa fluido a 24 fotogrammi: i primi quattro sono HERO_RUN, gli altri venti seguono da HERO_RUN_X (hero_run_4 .. hero_run_23). */
    public static final int RUN_FRAMES = 24, HERO_RUN_X = 255;
    // isola tropicale (tools/gen_jungle.py)
    public static final int R3J_GRASS = 275, R3J_FOREST = 276, R3J_TUFT = 277, R3J_FLOWERS = 278, R3J_CROWN = 279, R3J_TREE = 280, R3J_FOLIAGE = 281,
            R3J_SKY = 282, R3J_MOUNTAINS = 283, R3J_SAND = 284, R3J_WATER = 285, R3J_TEMPLE = 286, R3J_DUSK = 287, R3J_NIGHT = 288,
            R3J_CRATE = 289, R3J_TNT = 290, R3J_NITRO = 291, R3J_BOUNCE = 292, R3J_CHECK = 293, R3J_FROND = 294;
    // deserto, fabbrica, miniera (tools/gen_worlds.py)
    public static final int R3S_SAND = 295, R3S_DUNE = 296, R3S_STONE = 297, R3S_QUICK = 298, R3S_SKY = 299, R3S_MOUNTAINS = 300, R3F_FLOOR = 301, R3F_PANEL = 302, R3F_BLOCK = 303, R3F_BELT = 304, R3F_SKY = 305, R3F_MOUNTAINS = 306, R3M_ROCK = 307, R3M_WALL = 308, R3M_BLOCK = 309, R3M_SKY = 310, R3M_MOUNTAINS = 311;
    /** Nemici realistici (tools/gen_foes_real.py): piumaggio dell'allocco, remiganti, piumino del pinguino. */
    public static final int FOE_OWL = 312, FOE_OWLWING = 313, FOE_PENGFUR = 314;
    /** Croce direzionale (comandi 3D "CROCE"), stesso stile dei pulsanti di salto e giravolta. */
    public static final int DPAD_UP = 315, DPAD_RIGHT = 316, DPAD_DOWN = 317, DPAD_LEFT = 318;
    public static final int FOE_FROG = 319, FOE_TRAP = 320;
    /**
     * Nemici di base 2D stilizzati, un animale per stagione (tools/gen_foes4.py): S2 + tema * 10 + posto, con posto 0-1 camminatore,
     * 2 camminatore schiacciato, 3-4 spinoso, 5-6 volatile, 7 saltatore a terra, 8 in aria, 9 schiacciato. S2_SN: tartaruga (0-2) e lumaca (3-5).
     */
    public static final int S2 = 321, S2_SN = 381;
    /** Casse di legno (stile isola) anche nel 2D: piena, aperta, rinforzata; e la rinforzata 3D. */
    public static final int CRATE2 = 387, CRATE2_USED = 388, CRATE2_STEEL = 389, R3J_STEEL = 390;
    /**
     * Skin senza zaino (con lo scialle): fermo, salto, 12 pose della giravolta e 24 di corsa, nello stesso ordine
     * (vedi skin()).
     */
    public static final int HERO_NP = R3J_STEEL + 1, NP_COUNT = 2 + 12 + 24;
    /** Trame del costume Nomade (tools/gen_nomad.py): sciarpa a righe con rombi, cotone indaco del turbante con un giro ricamato. */
    public static final int NM_SCARF = HERO_NP + NP_COUNT, NM_TURBAN = NM_SCARF + 1;
    public static final int R3S_OCEAN = NM_TURBAN + 1;
    public static final int R3M_TIMBER = R3S_OCEAN + 1;
    /** Mappe di rilievo (tools/gen_normals.py): una per trama opaca del 3D, stesso nome con "_n". */
    public static final int NORM_BASE = R3M_TIMBER + 1, NORM_COUNT = 60;
    /** Effetti dei colpi (tools/gen_fx.py): stellina in 4 rotazioni, anello d'urto, scintilla della giravolta. */
    public static final int HIT_STAR = NORM_BASE + NORM_COUNT, HIT_RING = HIT_STAR + 4, HIT_TWINKLE = HIT_RING + 1;
    public static final int HIT_CLINK = HIT_TWINKLE + 1, HIT_IMPACT = HIT_CLINK + 1, HIT_STREAK = HIT_IMPACT + 1, HIT_EMBER = HIT_STREAK + 1;
    /** Pendii del 2D (tools/gen_slopes.py), uno per mondo nell'ordine dei temi 0..5: salita verso destra, alta 1 + 0.29 (i ciuffi sopra). */
    public static final int SLOPE = HIT_EMBER + 1;
    /** Pelliccia della volpe (tools/gen_fur.py): pelle a fibre e otto sezioni del pelo dalla radice alla punta. */
    public static final int FUR_SKIN = SLOPE + 6, FUR_S0 = FUR_SKIN + 1;
    /** Sprite della volpe (HeroSprites -Dskin=2): fermo, salto, 12 pose della giravolta e 24 di corsa, come HERO_NP. */
    public static final int HERO_FX = FUR_S0 + 8;
    /** Grotta sotterranea del 2D (tools/gen_caves.py): casella di roccia viva e parete di fondo. */
    public static final int CAVE_ROCK = HERO_FX + NP_COUNT, CAVE_BG = CAVE_ROCK + 1;
    /** Le stesse per tema (tools/gen_caves.py): coppie roccia/fondo per autunno, inverno (ghiaccio), incendio (lava), primavera (muschio). */
    public static final int CAVE_THEMED = CAVE_BG + 1;
    /** Nuoto del protagonista (HeroSprites, otto fasi del ciclo di bracciate): robot, poi senza zaino, poi volpe. */
    public static final int HERO_SWIM = CAVE_THEMED + 8, SWIM_FRAMES = 8;
    /** Cresta sopra le nuvole (tools/gen_cresta.py) e cumuli volumetrici (tools/gen_nubi.py); poi i rilievi delle tre trame. */
    public static final int R3H_ROCK = HERO_SWIM + 3 * SWIM_FRAMES, R3H_TURF = R3H_ROCK + 1, R3H_SLOPE = R3H_ROCK + 2, R3H_CUMULI = R3H_ROCK + 3;
    public static final int R3S_CUMULI = R3H_CUMULI + 4, R3S_ISLES = R3S_CUMULI + 1, R3S_ISLE = R3S_CUMULI + 2, 
            /** Segni a terra del cielo (tools/gen_segni.py): cratere delle meteore, le sue braci, la bruciatura del fulmine. */
            R3H_CRATER = R3S_CUMULI + 3, R3H_EMBER = R3H_CRATER + 1, R3H_BURN = R3H_CRATER + 2, R3H_POOL = R3H_CRATER + 3,
            /** Le ore del cielo (tools/gen_ore.py): notte di stelle, luna piena, alba, catena di cime innevate. */
            R3H_NIGHT = R3H_CRATER + 4, R3H_MOON = R3H_NIGHT + 1, R3H_DAWN = R3H_NIGHT + 2, R3H_RANGE = R3H_NIGHT + 3,
            /** Livelli 2D del cielo (tools/gen_cielo2d_b.py e tools/preview/sprites/SkySprites.java). */
            SK_NIGHT = R3H_NIGHT + 4, SK_DAWN = SK_NIGHT + 1, SK_SNOW = SK_NIGHT + 2, SK_SNOW_SLOPE = SK_NIGHT + 3, SK_FALL = SK_NIGHT + 4, SK_MIST = SK_NIGHT + 5, SK_GLOW = SK_NIGHT + 6,
            SK_BRAZIER = SK_NIGHT + 7, SK_CRATER = SK_NIGHT + 8, SK_FLAME = SK_NIGHT + 9, SK_COLUMN = SK_NIGHT + 13, SK_ISLE = SK_NIGHT + 15, SK_ISLE_S = SK_NIGHT + 18, SK_UNDER = SK_NIGHT + 21,
            SK_EAGLE = SK_NIGHT + 24, SK_BALL = SK_NIGHT + 30, SK_TWISTER = SK_NIGHT + 34, SK_ICE = SK_NIGHT + 38, SK_ROCK = SK_NIGHT + 39, SK_TURF = SK_NIGHT + 40, SK_EDGE = SK_NIGHT + 41, SK_FAR = SK_NIGHT + 42, SK_SLOPE = SK_NIGHT + 45, SK_HILLS_N = SK_NIGHT + 52, SK_MOUNTAINS_N = SK_NIGHT + 53, R3H_SUNSET = SK_NIGHT + 54, R3H_SUN = SK_NIGHT + 55, /** Disegni delle prove 2D in coda al menu (Level.tall), al posto di quelli del cielo della storia. */
            T2 = SK_NIGHT + 56,
            /** Il paradiso (tools/gen_paradiso.py). */
            R3E_CLOUD = T2 + 12, R3E_MARBLE = R3E_CLOUD + 1, R3E_GOLD = R3E_CLOUD + 2, R3E_SKY = R3E_CLOUD + 3, R3E_RAINBOW = R3E_CLOUD + 4, R3E_SEA = R3E_CLOUD + 5, R3E_CUMULI = R3E_CLOUD + 6, R3E_IRIS = R3E_CLOUD + 7, R3E_BLOOM = R3E_CLOUD + 8, R3E_SUN = R3E_CLOUD + 9, /** L'estate nel bosco (tools/gen_estate.py), con i rilievi in coda. */
            R3W_TURF = R3E_CLOUD + 10, R3W_SLOPE = R3W_TURF + 1, R3W_ROCK = R3W_TURF + 2, R3W_SKY = R3W_TURF + 3, R3W_WOODS = R3W_TURF + 4, R3W_LEAVES = R3W_TURF + 8,
            /** Lo spruzzo di chi cade in acqua. */
            FX_SPLASH = R3W_TURF + 9,
            /** Nemici del 3D portati nel 2D a cartone (tools/gen_foes5.py). */
            FX_LOG = FX_SPLASH + 1, FX_BELL = FX_LOG + 1, FX_ANGEL = FX_LOG + 2, FX_ROSE = FX_LOG + 5, FX_TRAP = FX_LOG + 6, FX_BURST = FX_LOG + 7, FX_ROPE = FX_LOG + 8, FX_STEM = FX_LOG + 9,
            /** L'estate 2D rifatta con la grafica originale (tools/gen_estate_classica.py). */
            O2_LOG = FX_LOG + 10, O2_LOGEND = O2_LOG + 1, O2_BOARD = O2_LOG + 2, O2_POST = O2_LOG + 3, O2_ROCK = O2_LOG + 4, O2_RAFT = O2_LOG + 8, O2_CLIFF = O2_LOG + 9,
            /** Alberi del prato (chioma larga, chioma stretta, fusto) e assi di una cassa rotta (due di legno, una di ferro). */
            O2_CROWN = O2_LOG + 10, O2_TRUNK = O2_LOG + 12, CRATE_BIT = O2_LOG + 13,
            /** Segreti dell'autunno (tools/gen_segreti_autunno.py): mucchio di foglie, tre foglie sciolte, masso crepato. */
            FX_LEAVES = O2_LOG + 16, FX_LEAF = FX_LEAVES + 1, FX_BOULDER = FX_LEAVES + 4,
            /** Paesaggi dei temi nel menu (tools/gen_menu_temi.py), nell'ordine di Levels.GROUPS. */
            MENU = FX_LEAVES + 5,
            /** Bolla di carica dei livelli con l'acqua (tools/gen_segreti_autunno.py). */
            FX_CHARGE = MENU + 10,
            /** Il sottosuolo dei livelli 2D d'autunno (tools/gen_sottosuolo.py, disegnato da Under2D). */
            U2_FAR = MENU + 11, U2_ROOTS = U2_FAR + 1, U2_MASS = U2_FAR + 2, U2_FLOOR = U2_FAR + 3, U2_CEIL = U2_FAR + 4, U2_WALL = U2_FAR + 5, U2_BRIDGE = U2_FAR + 6, U2_GLOW = U2_FAR + 7, U2_STALA = U2_FAR + 8, U2_STALAG = U2_FAR + 9, U2_SLOPE = U2_FAR + 10, U2_WEB = U2_FAR + 11, U2_RAY = U2_FAR + 12,
            U2_SEASONS = U2_FAR + 13,      // le stesse prime undici, per estate, inverno, primavera e fuoco
            /** Lastra di ghiaccio sottile (tools/gen_ghiaccio.py). */
            AR_CRUMBLE = U2_SEASONS + 44,
            /** Minigiochi 2D (tools/gen_minigiochi.py). */
            MG_APPLE = AR_CRUMBLE + 1, MG_PEAR = MG_APPLE + 1, MG_PEACH = MG_APPLE + 2, MG_CONE = MG_APPLE + 3, MG_BALL = MG_APPLE + 4, MG_QUEEN = MG_APPLE + 5,
            MG_STING = MG_APPLE + 7, MG_NUT = MG_APPLE + 8, MG_HIVE = MG_APPLE + 9, MG_BASKET = MG_APPLE + 10, MG_FLOWER = MG_APPLE + 11, MG_RING = MG_APPLE + 12, MG_FIR = MG_APPLE + 13, MG_HORNET = MG_APPLE + 14,
            /** Sostegno delle campane nel cielo 2D (tools/gen_puleggia.py). */
            BELL_HOOK = MG_APPLE + 16,
            /** Orlo e crepe delle nuvole che cedono, nel cielo 3D (tools/gen_crepe.py). */
            R3E_CREPE = BELL_HOOK + 1,
            /** La pietra dei livelli 2D, un atlante per tema, e le lastre di marmo che cedono (tools/gen_pareti2d.py, disegnate da Walls2D). */
            W2_WALLS = BELL_HOOK + 2, W2_CRUMBLE = W2_WALLS + 6, W2_CHERRY = W2_CRUMBLE + 1, CH_CROWN = W2_CHERRY + 1, CH_HOLLOW = CH_CROWN + 2, CH_PUFF = CH_HOLLOW + 1, CH_CLOCK = CH_PUFF + 1,
            W_BASE = CH_CLOCK + 1, W_STEP = 19, NE_GROUND = W_BASE + 4 * W_STEP, IS_PALM = NE_GROUND + 4,
            MO_FIR = IS_PALM + 1, NE_FIR = MO_FIR + 1, NE_ICICLE = MO_FIR + 2, MO_ROCK = MO_FIR + 3, DE_CACTUS = MO_FIR + 4, FA_LAMP = MO_FIR + 5,
            NE_CRUMBLE = FA_LAMP + 1, NE_THORN = NE_CRUMBLE + 1, NE_HILLS = NE_CRUMBLE + 2,
            MO_DEN = NE_HILLS + 1,
            IS_PRESS = MO_DEN + 1, FA_PRESS = IS_PRESS + 1, FA_BELT = IS_PRESS + 2, FA_ROLLER = IS_PRESS + 3, FA_MAGNET = IS_PRESS + 4, DE_QUICK = IS_PRESS + 5, IS_VINE = IS_PRESS + 6,
            DE_PRESS = IS_VINE + 1, W_BACK = IS_VINE + 2,
            MG_CHEST = W_BACK + 3, MG_WORM = MG_CHEST + 1, MG_WORM_SEG = MG_CHEST + 2, MG_BARREL = MG_CHEST + 3, MG_SKULL = MG_CHEST + 4, MG_BOT = MG_CHEST + 5,
            MO_BACK = MG_BOT + 3, MO_RIM = MO_BACK + 4, MO_TIMBER = MO_BACK + 5, MO_LANTERN = MO_BACK + 6, MO_ROOT = MO_BACK + 7, MO_CRYSTALS = MO_BACK + 8, MO_SHROOMS = MO_BACK + 9, MO_NUTS = MO_BACK + 10, MO_BED = MO_BACK + 11, MO_SHELF = MO_BACK + 12,
            /** L'ago di ghiaccio che cade e resta piantato, la lastra sottile che si sfonda. */
            NE_NEEDLE = MO_SHELF + 1, NE_THIN = MO_SHELF + 2,
            MO_NEST = NE_THIN + 1,
            NE_RIM = MO_NEST + 1, MO_SHADE = MO_NEST + 2,
            /** Le chiome delle querce in autunno. */
            AU_CROWN = MO_SHADE + 1,
            /** Punti vita, e la mappa della storia: dieci fondali in fila, i posti dei livelli, i pulsanti (tools/gen_mappa.py). */
            HEART = AU_CROWN + 2, HEART_OFF = HEART + 1, MAP = HEART + 2, MAP_OPEN = MAP + 10, MAP_DONE = MAP_OPEN + 1, MAP_LOCK = MAP_OPEN + 2, MAP_MINI = MAP_OPEN + 3, MAP_GLOW = MAP_OPEN + 4, MAP_CLOUD = MAP_OPEN + 5, LIFE = MAP_OPEN + 6, LIFE_EXTRA = MAP_OPEN + 7,
            R3F_METAL = LIFE_EXTRA + 1, COUNT = R3F_METAL + 2;
    /** I pezzi dei mondi aggiunti (temi 6 isola, 7 deserto, 8 fabbrica, 9 montagna), nell'ordine in cui stanno in NAMES. */
    public static final int L_SKY = 0, L_MOUNTAINS = 1, L_HILLS = 2, L_GROUND = 3, L_WALLS = 4, L_SLOPE = 5, L_FRINGE = 6, L_CRUMBLE = 7, L_THORN = 8, L_FOES = 9;
    static int world(int theme, int k) { return W_BASE + (theme - 6) * W_STEP + k; }

    private static final int[] T2_OF = {HV_SKY, HV_MOUNTAINS, HV_HILLS, HV_FRINGE, HV_BRICK, HV_STONE, HV_SPRING, HV_CRUMBLE, HV_BOLT, HV_STORM, HV_STORM_C, HV_SEA};

    /** L'immagine che nelle prove 2D prende il posto di img. */
    public static int trial(int img) { for (int i = 0; i < T2_OF.length; i++) if (T2_OF[i] == img) return T2 + i; return img; }


    /** Casella di roccia della grotta per il tema del livello 2D (0 estate .. 5 cielo). */
    public static int caveRock(int theme) { int k = caveIdx(theme); return k < 0 ? CAVE_ROCK : CAVE_THEMED + 2 * k; }

    /** Parete di fondo della grotta per il tema del livello 2D. */
    public static int caveBg(int theme) { if (theme >= 6 && theme <= 8) return W_BACK + theme - 6; int k = caveIdx(theme); return k < 0 ? CAVE_BG : CAVE_THEMED + 2 * k + 1; }

    private static int caveIdx(int theme) { return theme == 1 ? 0 : theme == 2 ? 1 : theme == 3 ? 2 : theme == 4 ? 3 : -1; }


    private static int[] normalOf;

    /** La mappa di rilievo della trama img, o -1 se non ne ha. */
    public static int normalOf(int img) {
        if (normalOf == null) {
            int[] t = new int[COUNT];
            java.util.Arrays.fill(t, -1);
            for (int i = NORM_BASE; i < NORM_BASE + NORM_COUNT; i++) {
                String base = NAMES[i].substring(0, NAMES[i].length() - 2);
                for (int j = 0; j < NORM_BASE; j++) if (NAMES[j].equals(base)) { t[j] = i; break; }
            }
            t[R3H_ROCK] = R3H_CUMULI + 1; t[R3H_TURF] = R3H_CUMULI + 2; t[R3H_SLOPE] = R3H_CUMULI + 3;
            for (int i = 0; i < 3; i++) t[R3W_TURF + i] = R3W_TURF + 5 + i;
            t[R3F_METAL] = R3F_METAL + 1;
            normalOf = t;
        }
        return img < 0 || img >= COUNT ? -1 : normalOf[img];
    }

    /** L'immagine del protagonista img nella skin scelta: per la skin senza zaino, la stessa posa del gruppo HERO_NP. */
    public static int skin(int img, int skin) {
        if (skin != 1 && skin != 2) return img;
        int g = skin == 2 ? HERO_FX : HERO_NP;               // la volpe ha il suo gruppo, nello stesso ordine
        if (img == HERO_IDLE) return g;
        if (img == HERO_JUMP) return g + 1;
        if (img >= HERO_SPIN && img < HERO_SPIN + SPIN_POSES) return g + 2 + (img - HERO_SPIN);
        if (img >= HERO_RUN && img < HERO_RUN + 4) return g + 14 + (img - HERO_RUN);
        if (img >= HERO_RUN_X && img < HERO_RUN_X + RUN_FRAMES - 4) return g + 18 + (img - HERO_RUN_X);
        if (img >= HERO_SWIM && img < HERO_SWIM + SWIM_FRAMES) return img + (skin == 2 ? 2 : 1) * SWIM_FRAMES;
        return img;
    }

    /** Fotogramma j (0..23) del ciclo di corsa. */
    public static int runFrame(int j) {
        return j < 4 ? HERO_RUN + j : HERO_RUN_X + (j - 4);
    }


    public static final String[] NAMES = {
        "bg_sky", "bg_mountains", "bg_hills",
        "tile_grass", "tile_dirt", "grass_fringe", "tile_brick", "tile_bonus", "tile_used", "tile_stone",
        "gem_0", "gem_1", "gem_2", "gem_3", "gem_4", "gem_5",
        "hero_idle", "hero_run_0", "hero_run_1", "hero_run_2", "hero_run_3", "hero_jump",
        "enemy_0", "enemy_1", "enemy_flat",
        "pole", "pole_top", "flag",
        "btn_left", "btn_right", "btn_jump", "btn_spin",
        "battery", "coin", "gem_full", "spin_fx",
        "hero_spin_0", "hero_spin_1", "hero_spin_2", "hero_spin_3", "hero_spin_4", "hero_spin_5",
        "hero_spin_6", "hero_spin_7", "hero_spin_8", "hero_spin_9", "hero_spin_10", "hero_spin_11",
        "tex_grass", "shadow", "joy_base", "joy_knob",
        "r3_grass", "r3_forest", "r3_dirt", "r3_rock", "r3_bark", "r3_branch",
        "r3_tuft", "r3_fern", "r3_flowers", "r3_ray", "r3_sky", "r3_mountains",
        "r3_wood", "r3_firtree", "r3_leaf",
        "au_sky", "au_mountains", "au_hills", "au_grass", "au_grass_l", "au_grass_r", "au_dirt", "au_dirt_l", "au_dirt_r",
        "au_fringe", "au_brick", "au_bonus", "au_used", "au_stone",
        "hog_0", "hog_1", "crow_0", "crow_1", "acorn_0", "acorn_1", "acorn_flat",
        "r3a_grass", "r3a_forest", "r3a_tuft", "r3a_flowers", "r3a_crown", "r3a_sky", "r3a_mountains", "r3a_tree", "r3a_foliage", "gate", "gate_door",
        "ar_sky", "ar_mountains", "ar_hills", "ar_grass", "ar_grass_l", "ar_grass_r", "ar_dirt", "ar_dirt_l", "ar_dirt_r", "ar_fringe",
        "ar_brick", "ar_bonus", "ar_used", "ar_stone",
        "r3b_grass", "r3b_forest", "r3b_tuft", "r3b_flowers", "r3b_branch", "r3b_tree", "r3b_sky", "r3b_mountains", "r3b_aurora", "r3b_flake", "r3b_ice",
        "foe_fur", "foe_plume", "foe_card", "foe_nut", "foe_cap", "foe_chitin",
        "r3_trail", "r3_cloth",
        "fr_sky", "fr_mountains", "fr_hills", "fr_grass", "fr_grass_l", "fr_grass_r", "fr_dirt", "fr_dirt_l", "fr_dirt_r", "fr_fringe",
        "fr_brick", "fr_bonus", "fr_used", "fr_stone",
        "r3c_grass", "r3c_forest", "r3c_tuft", "r3c_flowers", "r3c_branch", "r3c_tree", "r3c_sky", "r3c_mountains", "r3c_lava", "r3c_ember", "r3c_flame",
        "fr_crumble", "fr_vent", "r3c_vent",
        "sp_sky", "sp_mountains", "sp_hills", "sp_grass", "sp_grass_l", "sp_grass_r", "sp_dirt", "sp_dirt_l", "sp_dirt_r", "sp_fringe",
        "sp_brick", "sp_bonus", "sp_used", "sp_stone", "sp_spring", "sp_thorn", "sp_water", "sp_petal",
        "r3d_grass", "r3d_forest", "r3d_tuft", "r3d_flowers", "r3d_crown", "r3d_tree", "r3d_foliage", "r3d_sky", "r3d_mountains", "r3d_water", "r3d_spring",
        "hv_sky", "hv_mountains", "hv_hills", "hv_grass", "hv_grass_l", "hv_grass_r", "hv_dirt", "hv_dirt_l", "hv_dirt_r", "hv_fringe",
        "hv_brick", "hv_bonus", "hv_used", "hv_stone", "hv_spring", "hv_crumble", "hv_sea", "hv_spark",
        "r3h_cloud", "r3h_body", "r3h_sea", "r3h_marble", "r3h_sky", "r3h_mountains", "r3h_spring", "hv_storm", "hv_storm_c", "hv_whirl", "hv_whirl_b", "hv_bolt", "hv_sun", "hv_pad",
        "fx_mole", "fx_mound", "fx_snail", "fx_shell", "fx_chestnut", "fx_owl_0", "fx_owl_1", "fx_penguin", "fx_snowman", "fx_snowball", "fx_lapillo", "fx_sala", "fx_sala_b", "fx_breath", "fx_frog", "fx_frog_j", "fx_plant", "fx_plant_o", "fx_star", "fx_sunny", "fx_catapult", "fx_catapult_b",
        "foe_skin", "foe_scale", "foe_shell", "foe_snow", "foe_down", "foe_ember", "foe_plasma", "foe_petal", "foe_mahogany",
        "hero_metal", "hero_leather", "fx_slug",
        "hero_run_4", "hero_run_5", "hero_run_6", "hero_run_7", "hero_run_8", "hero_run_9", "hero_run_10", "hero_run_11", "hero_run_12", "hero_run_13", "hero_run_14", "hero_run_15", "hero_run_16", "hero_run_17", "hero_run_18", "hero_run_19", "hero_run_20", "hero_run_21", "hero_run_22", "hero_run_23",
        "r3j_grass", "r3j_forest", "r3j_tuft", "r3j_flowers", "r3j_crown", "r3j_tree", "r3j_foliage", "r3j_sky", "r3j_mountains", "r3j_sand",
        "r3j_water", "r3j_temple", "r3j_dusk", "r3j_night", "r3j_crate", "r3j_tnt", "r3j_nitro", "r3j_bounce", "r3j_check", "r3j_frond",
        "r3s_sand", "r3s_dune", "r3s_stone", "r3s_quick", "r3s_sky", "r3s_mountains", "r3f_floor", "r3f_panel", "r3f_block", "r3f_belt", "r3f_sky", "r3f_mountains", "r3m_rock", "r3m_wall", "r3m_block", "r3m_sky", "r3m_mountains",
        "foe_owl", "foe_owlwing", "foe_pengfur", "dpad_up", "dpad_right", "dpad_down", "dpad_left", "foe_frog", "foe_trap",
        "s2_0_0", "s2_0_1", "s2_0_2", "s2_0_3", "s2_0_4", "s2_0_5", "s2_0_6", "s2_0_7", "s2_0_8", "s2_0_9",
        "s2_1_0", "s2_1_1", "s2_1_2", "s2_1_3", "s2_1_4", "s2_1_5", "s2_1_6", "s2_1_7", "s2_1_8", "s2_1_9",
        "s2_2_0", "s2_2_1", "s2_2_2", "s2_2_3", "s2_2_4", "s2_2_5", "s2_2_6", "s2_2_7", "s2_2_8", "s2_2_9",
        "s2_3_0", "s2_3_1", "s2_3_2", "s2_3_3", "s2_3_4", "s2_3_5", "s2_3_6", "s2_3_7", "s2_3_8", "s2_3_9",
        "s2_4_0", "s2_4_1", "s2_4_2", "s2_4_3", "s2_4_4", "s2_4_5", "s2_4_6", "s2_4_7", "s2_4_8", "s2_4_9",
        "s2_5_0", "s2_5_1", "s2_5_2", "s2_5_3", "s2_5_4", "s2_5_5", "s2_5_6", "s2_5_7", "s2_5_8", "s2_5_9",
        "s2_sn_0", "s2_sn_1", "s2_sn_2", "s2_sn_3", "s2_sn_4", "s2_sn_5",
        "crate2d", "crate2d_used", "crate2d_steel", "r3j_steel",
        "heronp_idle", "heronp_jump", "heronp_spin_0", "heronp_spin_1", "heronp_spin_2", "heronp_spin_3", "heronp_spin_4", "heronp_spin_5", "heronp_spin_6", "heronp_spin_7", "heronp_spin_8", "heronp_spin_9", "heronp_spin_10", "heronp_spin_11", "heronp_run_0", "heronp_run_1", "heronp_run_2", "heronp_run_3", "heronp_run_4", "heronp_run_5", "heronp_run_6", "heronp_run_7", "heronp_run_8", "heronp_run_9", "heronp_run_10", "heronp_run_11", "heronp_run_12", "heronp_run_13", "heronp_run_14", "heronp_run_15", "heronp_run_16", "heronp_run_17", "heronp_run_18", "heronp_run_19", "heronp_run_20", "heronp_run_21", "heronp_run_22", "heronp_run_23", "nm_scarf", "nm_turban", "r3s_ocean", "r3m_timber",
        "r3_rock_n", "r3_bark_n", "r3_wood_n", "r3h_marble_n", "r3j_temple_n", "r3j_crate_n", "r3j_tnt_n", "r3j_nitro_n", "r3j_bounce_n", "r3j_check_n", "r3s_stone_n", "r3f_floor_n", "r3f_panel_n", "r3f_block_n", "r3m_rock_n", "r3m_wall_n", "r3m_block_n", "r3m_timber_n", "r3j_steel_n", "r3_grass_n", "r3_forest_n", "r3_dirt_n", "r3a_grass_n", "r3a_forest_n", "r3a_foliage_n", "r3b_grass_n", "r3b_forest_n", "r3b_ice_n", "r3c_grass_n", "r3c_forest_n", "r3d_grass_n", "r3d_forest_n", "r3d_foliage_n", "r3j_grass_n", "r3j_forest_n", "r3j_foliage_n", "r3j_sand_n", "r3s_sand_n", "r3s_dune_n", "r3s_quick_n", "r3f_belt_n", "r3h_cloud_n", "foe_fur_n", "foe_plume_n", "foe_nut_n", "foe_cap_n", "foe_chitin_n", "foe_skin_n", "foe_scale_n", "foe_shell_n", "foe_snow_n", "foe_down_n", "foe_petal_n", "foe_mahogany_n", "foe_owl_n", "foe_owlwing_n", "foe_pengfur_n", "foe_frog_n", "foe_trap_n", "r3h_body_n", "hit_star0", "hit_star1", "hit_star2", "hit_star3", "hit_ring", "hit_twinkle", "hit_clink", "hit_impact", "hit_streak", "hit_ember", "slope_su", "slope_au", "slope_ar", "slope_fr", "slope_sp", "slope_hv", "fur_skin", "fur_s0", "fur_s1", "fur_s2", "fur_s3", "fur_s4", "fur_s5", "fur_s6", "fur_s7", "herofx_idle", "herofx_jump", "herofx_spin_0", "herofx_spin_1", "herofx_spin_2", "herofx_spin_3", "herofx_spin_4", "herofx_spin_5", "herofx_spin_6", "herofx_spin_7", "herofx_spin_8", "herofx_spin_9", "herofx_spin_10", "herofx_spin_11", "herofx_run_0", "herofx_run_1", "herofx_run_2", "herofx_run_3", "herofx_run_4", "herofx_run_5", "herofx_run_6", "herofx_run_7", "herofx_run_8", "herofx_run_9", "herofx_run_10", "herofx_run_11", "herofx_run_12", "herofx_run_13", "herofx_run_14", "herofx_run_15", "herofx_run_16", "herofx_run_17", "herofx_run_18", "herofx_run_19", "herofx_run_20", "herofx_run_21", "herofx_run_22", "herofx_run_23", "cave_rock", "cave_bg", "cave_rock_au", "cave_bg_au", "cave_rock_ar", "cave_bg_ar", "cave_rock_fr", "cave_bg_fr", "cave_rock_sp", "cave_bg_sp",
        "hero_swim_0", "hero_swim_1", "hero_swim_2", "hero_swim_3", "hero_swim_4", "hero_swim_5", "hero_swim_6", "hero_swim_7",
        "heronp_swim_0", "heronp_swim_1", "heronp_swim_2", "heronp_swim_3", "heronp_swim_4", "heronp_swim_5", "heronp_swim_6", "heronp_swim_7",
        "herofx_swim_0", "herofx_swim_1", "herofx_swim_2", "herofx_swim_3", "herofx_swim_4", "herofx_swim_5", "herofx_swim_6", "herofx_swim_7",
        "r3h_rock", "r3h_turf", "r3h_slope", "r3h_cumuli", "r3h_rock_n", "r3h_turf_n", "r3h_slope_n", "r3s_cumuli", "r3s_isles", "r3s_isle", "r3h_crater", "r3h_ember", "r3h_burn", "r3h_pool", "r3h_night", "r3h_moon", "r3h_dawn", "r3h_range",
        "sk_night", "sk_dawn", "sk_snow", "sk_snow_slope", "sk_fall", "sk_mist", "sk_glow", "sk_brazier", "sk_crater", "sk_flame_0", "sk_flame_1", "sk_flame_2", "sk_flame_3", "sk_column_0", "sk_column_1", "sk_isle_0", "sk_isle_1", "sk_isle_2", "sk_isle_s0", "sk_isle_s1", "sk_isle_s2", "sk_under_0", "sk_under_1", "sk_under_2", "sk_eagle_0", "sk_eagle_1", "sk_eagle_2", "sk_eagle_3", "sk_eagle_4", "sk_eagle_5", "sk_ball_0", "sk_ball_1", "sk_ball_2", "sk_ball_3", "sk_twister_0", "sk_twister_1", "sk_twister_2", "sk_twister_3", "sk_ice", "sk_rock", "sk_turf", "sk_edge", "sk_far_0", "sk_far_1", "sk_far_2", "sk_slope", "sk_far_3", "sk_far_4", "sk_far_5", "sk_far_6", "sk_far_7", "sk_far_8", "sk_hills_n", "sk_mountains_n", "r3h_sunset", "r3h_sun",
        "t2_sky", "t2_mountains", "t2_hills", "t2_fringe", "t2_brick", "t2_stone", "t2_spring", "t2_crumble", "t2_bolt", "t2_storm", "t2_storm_c", "t2_sea",
        "r3e_cloud", "r3e_marble", "r3e_gold", "r3e_sky", "r3e_rainbow", "r3e_sea", "r3e_cumuli", "r3e_iris", "r3e_bloom", "r3e_sun",
        "r3w_turf", "r3w_slope", "r3w_rock", "r3w_sky", "r3w_woods", "r3w_turf_n", "r3w_slope_n", "r3w_rock_n", "r3w_leaves",
        "fx_splash",
        "fx_log", "fx_bell", "fx_angel_0", "fx_angel_1", "fx_angel_2", "fx_rose", "fx_trap", "fx_burst", "fx_rope", "fx_stem",
        "o2_log", "o2_logend", "o2_board", "o2_post", "o2_rock_a", "o2_rock_b", "o2_rock_c", "o2_rock_d", "o2_raft", "o2_cliff", "o2_crown_a", "o2_crown_b", "o2_trunk", "crate_bit_0", "crate_bit_1", "crate_bit_2",
        "fx_leaves", "fx_leaf_0", "fx_leaf_1", "fx_leaf_2", "fx_boulder",
        "menu_0", "menu_1", "menu_2", "menu_3", "menu_4", "menu_5", "menu_6", "menu_7", "menu_8", "menu_9",
        "fx_charge",
        "u2_far", "u2_roots", "u2_mass", "u2_floor", "u2_ceil", "u2_wall", "u2_bridge", "u2_glow", "u2_stala", "u2_stalag", "u2_slope", "u2_web", "u2_ray", "u2_far_su", "u2_roots_su", "u2_mass_su", "u2_floor_su", "u2_ceil_su", "u2_wall_su", "u2_bridge_su", "u2_glow_su", "u2_stala_su", "u2_stalag_su", "u2_slope_su", "u2_far_wi", "u2_roots_wi", "u2_mass_wi", "u2_floor_wi", "u2_ceil_wi", "u2_wall_wi", "u2_bridge_wi", "u2_glow_wi", "u2_stala_wi", "u2_stalag_wi", "u2_slope_wi", "u2_far_sp", "u2_roots_sp", "u2_mass_sp", "u2_floor_sp", "u2_ceil_sp", "u2_wall_sp", "u2_bridge_sp", "u2_glow_sp", "u2_stala_sp", "u2_stalag_sp", "u2_slope_sp", "u2_far_fr", "u2_roots_fr", "u2_mass_fr", "u2_floor_fr", "u2_ceil_fr", "u2_wall_fr", "u2_bridge_fr", "u2_glow_fr", "u2_stala_fr", "u2_stalag_fr", "u2_slope_fr", "ar_crumble",
        "mg_apple", "mg_pear", "mg_peach", "mg_cone", "mg_ball", "mg_queen_0", "mg_queen_1", "mg_sting", "mg_nut", "mg_hive", "mg_basket", "mg_flower", "mg_ring", "mg_fir", "mg_hornet_0", "mg_hornet_1",
        "fx_puleggia", "r3e_crepe",
        "w2_su", "w2_au", "w2_ar", "w2_fr", "w2_sp", "w2_hv", "w2_crumble",
        "w2_ci", "ch_crown_a", "ch_crown_b", "ch_hollow", "ch_puff", "ch_clock",
        "is_sky", "is_mountains", "is_hills", "is_ground", "is_walls", "is_slope", "is_fringe", "is_crumble", "is_thorn", "s2_6_0", "s2_6_1", "s2_6_2", "s2_6_3", "s2_6_4", "s2_6_5", "s2_6_6", "s2_6_7", "s2_6_8", "s2_6_9", "de_sky", "de_mountains", "de_hills", "de_ground", "de_walls", "de_slope", "de_fringe", "de_crumble", "de_thorn", "s2_7_0", "s2_7_1", "s2_7_2", "s2_7_3", "s2_7_4", "s2_7_5", "s2_7_6", "s2_7_7", "s2_7_8", "s2_7_9", "fa_sky", "fa_mountains", "fa_hills", "fa_ground", "fa_walls", "fa_slope", "fa_fringe", "fa_crumble", "fa_thorn", "s2_8_0", "s2_8_1", "s2_8_2", "s2_8_3", "s2_8_4", "s2_8_5", "s2_8_6", "s2_8_7", "s2_8_8", "s2_8_9", "bg_sky", "mo_mountains", "mo_hills", "mo_ground", "mo_walls", "mo_slope", "mo_fringe", "mo_crumble", "mo_thorn", "s2_9_0", "s2_9_1", "s2_9_2", "s2_9_3", "s2_9_4", "s2_9_5", "s2_9_6", "s2_9_7", "s2_9_8", "s2_9_9", "ne_ground", "ne_walls", "ne_slope", "ne_fringe", "is_palm", "mo_fir", "ne_fir", "ne_icicle", "mo_rock", "de_cactus", "fa_lamp", "ne_crumble", "ne_thorn", "ne_hills", "mo_den", "is_press", "fa_press", "fa_belt", "fa_roller", "fa_magnet", "de_quick", "is_vine", "de_press", "is_back", "de_back", "fa_back", "mg_chest", "mg_worm", "mg_worm_seg", "mg_barrel", "mg_skull", "mg_bot_ok", "mg_bot_bad", "mg_bot_off", "mo_back_earth", "mo_back_mine", "mo_back_crystal", "mo_back_ice", "mo_rim", "mo_timber", "mo_lantern", "mo_root", "mo_crystals", "mo_shrooms", "mo_nuts", "mo_bed", "mo_shelf", "ne_needle", "ne_thin", "mo_nest", "ne_rim", "mo_shade", "au_crown_a", "au_crown_b",
        "heart", "heart_off", "map_0", "map_1", "map_2", "map_3", "map_4", "map_5", "map_6", "map_7", "map_8", "map_9", "map_open", "map_done", "map_lock", "map_mini", "map_glow", "map_cloud", "life", "life_extra", "r3f_metal", "r3f_metal_n"
    };

    /** L'immagine del sottosuolo (una delle U2_) nella serie della stagione th. */
    public static int u2(int th, int img) { return th == 1 || img >= U2_WEB ? img : U2_SEASONS + 11 * (th == 0 ? 0 : th == 2 ? 1 : th == 4 ? 2 : 3) + img - U2_FAR; }
}
