package com.valeriodipaolo.platformgame.core;

public final class Enemy extends Body {
    /** Scarabeo, riccio (non si schiaccia: si travolge con la giravolta), corvo (vola a onde), ghianda (salta). */
    public static final int BEETLE = 0, HOG = 1, CROW = 2, ACORN = 3, STORM = 4, WHIRL = 5;
    /**
     * Nemici della seconda serie di livelli (due per livello): lumaca (estate), riccio di castagna e gufo (autunno), pinguino e
     * pupazzo di neve (inverno), lapillo e salamandra (incendio), rana e pianta carnivora (primavera), stella cadente e solleone (cielo).
     */
    public static final int MOLE = 6 /* tolta dal gioco: non usare */, SNAIL = 7, CHESTNUT = 8, OWL = 9, PENGUIN = 10, SNOWMAN = 11, LAPILLO = 12, SALAMANDER = 13,
            FROG = 14, PLANT = 15, STAR = 16, SUNNY = 17,
            /** Cielo: aquila che gira in quota e piomba, tornado che attira e non si batte. */
            EAGLE = 18, TWISTER = 19,
            /** Come nel 3D: tronco (o campana) che dondola appeso, angioletto dispettoso che tira boccioli. */
            BELL = 20, ANGEL = 21;
    /** Quota del terreno inseguita da chi vola; pianta carnivora: quanto è allungata la testa e verso dove (0 = in su). */
    public float floor = Float.NaN, reach, aim;
    /** Inclinazione del corpo in gradi: chi cammina segue il pendio, chi vola e chi salta la direzione in cui va. */
    public float tilt;
    /** Stato e cronometro del comportamento, e punto di partenza. */
    public int mode;
    /** Lumaca appena uscita dal guscio: per un attimo non subisce né fa danno (evita che la stessa giravolta la uccida subito). */
    public float grace;
    /** Pausa tra due effetti di «colpo a vuoto» sullo stesso nemico. */
    public float dudT;
    public float t, x0, y0;

    public final int type;
    public boolean active, dead;
    /** Maggiore di zero mentre resta schiacciato a terra prima di sparire. */
    public float flatTime;
    /** Colpito da sotto: vola via ribaltato senza urtare nulla. */
    public boolean flung;
    public float dir = -1;
    /** Direzione "morbida" (-1..1) che insegue dir: il nemico rallenta, si gira e riparte invece di invertire di colpo. */
    public float sdir = Float.NaN;
    public float anim;
    /** Nuvola temporalesca (STORM) e mulinello (WHIRL, non si schiaccia: si travolge con la giravolta). */
    /** Corvo: quota media e tratto di volo. Ghianda: tempo al prossimo salto. */
    public float baseY, lo, hi, hop;
    /** Meteora dei mondi alti: dove cade (NaN = la vecchia stella che attraversa il cielo). */
    public float spotX = Float.NaN, spotY;
    /** Aquila: da dove parte e dove mira la picchiata. */
    float ax, ay, bx, by;

    /** Quanto ingrandire il disegno (e il corpo) di ogni specie, perché accanto al robot, alto 1,2, stiano tutte in scala: i piccoli non troppo piccoli, l'aquila non enorme. */
    public static float size(int type) {
        switch (type) {
            case BEETLE: case HOG: case FROG: return 1.3f;
            case ACORN: case SNAIL: return 1.35f;
            case CROW: case PLANT: return 1.2f;
            case PENGUIN: case SNOWMAN: return 1.15f;
            case CHESTNUT: case LAPILLO: case WHIRL: return 1.1f;
            case EAGLE: return 0.86f;
            default: return 1f;
        }
    }

    /** Il riccio di castagno sta appeso sotto un blocco. */
    boolean held;

    public Enemy(float tx, float ty) {
        this(tx, ty, BEETLE, 0, 0);
    }

    public Enemy(float tx, float ty, int type, float lo, float hi) {
        this.type = type;
        this.lo = lo;
        this.hi = hi;
        switch (type) {
            case HOG: w = 0.95f; h = 0.6f; break;
            case CROW: w = 0.8f; h = 0.6f; break;
            case ACORN: w = 0.7f; h = 0.8f; break;
            case STORM: w = 1.1f; h = 0.8f; break;
            case WHIRL: w = 0.9f; h = 1.1f; break;
            case SNAIL: w = 0.9f; h = 0.65f; break;
            case CHESTNUT: w = 0.8f; h = 0.8f; break;
            case OWL: w = 0.9f; h = 0.8f; break;
            case PENGUIN: w = 0.8f; h = 0.9f; break;
            case SNOWMAN: w = 0.9f; h = 1.3f; break;
            case LAPILLO: w = 0.7f; h = 0.7f; break;
            case SALAMANDER: w = 1.1f; h = 0.6f; break;
            case FROG: w = 0.8f; h = 0.6f; break;
            case PLANT: w = 0.8f; h = 0.8f; break;
            case STAR: w = 0.7f; h = 0.7f; break;
            case EAGLE: w = 2.0f; h = 1.15f; break;      // quanto la si vede: ali comprese
            case TWISTER: w = 1.0f; h = 3.0f; break;
            case SUNNY: w = 0.9f; h = 0.9f; break;
            case BELL: w = 1.3f; h = 1.2f; break;
            case ANGEL: w = 0.8f; h = 1.0f; break;
            default: w = 0.8f; h = 0.66f; break;
        }
        w *= size(type); h *= size(type);
        x = tx + (1 - w) / 2;
        y = ty + 1 - h;
        if (type == CROW || type == STORM) {
            baseY = ty - h / 2;
            y = baseY;
            x = tx;
        }
        if (type == CHESTNUT || type == OWL || type == LAPILLO || type == STAR || type == SUNNY || type == EAGLE || type == BELL || type == ANGEL) {     // sospesi: la quota è quella indicata
            baseY = ty;
            y = ty;
            x = tx;
        }
        x0 = x;
        y0 = y;
        t = (tx * 0.37f) % 3f;                 // sfasati tra loro
        hop = 0.6f;
    }
}
