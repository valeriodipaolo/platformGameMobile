package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Save;

import java.util.ArrayList;
import java.util.List;

/**
 * Stato e regole del livello 3D a corridoio. Unità: caselle e secondi; x di traverso (da -2,5 a 2,5),
 * y in alto, z in avanti. Il terreno è una griglia di colonne larga W caselle.
 */
public final class World3D {
    public static final int PLAYING = 0, DYING = 1, WON = 2, GAME_OVER = 3;
    /** Larghezza standard del sentiero (corsie) nei livelli 3D; il labirinto ne usa una sua, più ampia. */
    public static final int W5 = 5;
    /** Larghezza del sentiero di questo livello (corsie) e sua metà: di solito 5, il labirinto è più largo. */
    public int W = W5;
    public float HALF = W5 / 2f;
    public static final float HALF5 = W5 / 2f;

    /** Corsia della x (sentiero standard largo cinque). */
    public static int xi5(float x) { return (int) Math.floor(x + HALF5); }

    /** Imposta la larghezza del sentiero: va fatto prima di allocare le caselle del livello. */
    public void setWidth(int w) { W = w; HALF = w / 2f; }
    public static final int PIT = -99;
    public static final float R = 0.3f, PLAYER_H = 1.25f;
    /** Animazioni scattanti: dopo il salto il robot torna a terra più in fretta. */
    public static boolean fastFall;
    private static final float FAST_FALL_G = 1.6f;

    private static final float STEP = 1f / 120f;
    private static final float MAX_SPEED = 7f, ACCEL = 70f, FRICTION = 70f, AIR_ACCEL = 62f, AIR_FRICTION = 48f;          // in aria si comanda quasi come a terra: ci si gira e si torna indietro, lasciando la levetta si cade dritti
    private static final float JUMP_V = 10.5f, AIR_JUMP_V = 9.5f, GRAVITY = 45f, GRAVITY_HOLD = 24f, MAX_FALL = 18f;
    private static final float GLIDE_FALL = 1.6f;
    public static final float SPIN_MIN = 0.4f, SPIN_MAX = 1.3f, SPIN_COOLDOWN = 0.4f;
    private static final float SPIN_RATE = 19f, SPIN_REACH = 0.4f, ENEMY_SPEED = 1.6f, INVULN = 2f;

    public final Save save;
    /** 2 = bosco d'estate, 4 = bosco d'autunno. */
    public final int levelNo;
    /** Tema grafico (2, 4, 6, 8, 10, 12): i livelli della seconda serie (14..24) hanno lo stesso aspetto delle controparti. */
    public int theme;
    private final int baseTheme;
    /** Il tema del livello nella storia, anche quando si disegna con gli strumenti di un altro. */
    public int ownTheme() { return baseTheme; }
    public final String id;
    public int length;
    /** Altezza di ogni colonna [z * W + x]: PIT = vuoto, 0 = prato, 1 o più = blocchi di pietra impilati. */
    public int[] height;
    /** Casse bonus ancora intere, per casella. */
    public boolean[] crate;
    // ---- isola tropicale (livelli 35-37)
    /** Tipo di ogni cassa (null = tutte normali, come nei livelli di prima): legno, esplosiva a tempo, instabile, a molla, ripartenza. */
    public byte[] crateKind;
    public static final byte C_WOOD = 0, C_TNT = 1, C_NITRO = 2, C_BOUNCE = 3, C_CHECK = 4, C_STEEL = 5;

    /** L'energia (vedi core.Charge): 1 piena, 0 niente; quanto fa che è cambiata; si è cominciato senza. */
    public float charge = 1f, chargeT = 9f;
    public boolean drained;
    /** La frana, le conche d'acqua, le caselle fatte di terra e prato (non di pietra). */
    Slide slide;
    public final List<Pool> pools = new ArrayList<Pool>();
    boolean[] earth;
    /** Quota del sentiero a ogni confine di riga, dove il terreno sale e scende in pendio; null = tutto in piano. */
    float[] grade;
    boolean earthAt(int x, int z) { return earth != null && x >= 0 && x < W && z >= 0 && z < length && earth[z * W + x]; }
    void setCharge(float c) { if (Math.abs(c - charge) > 1e-3f) { charge = c; chargeT = 0f; } }
    void sparkle(float x, float y, float z) { fx(x, y, z, FX_COIN, y - 0.3f); }
    /** Il suolo gli manca sotto i piedi. */
    void dropFrom() { onGround = false; vy = Math.min(vy, 0f); coyote = jumpBuffer = 0f; airJumps = 0; }
    boolean swimming() { for (Pool p : pools) if (p.swims(pz, py)) return true; return false; }
    /** In acqua. */
    public boolean swim;
    /**
     * Estate con le casse (Crates3D): quante casse ha la pila di ogni casella (0 = una) e su che quota poggia (GROUND = sul terreno; sul vuoto si può
     * tenerla sospesa a qualunque altezza). null negli altri livelli: una cassa sola, per terra. crateDrop: quanto manca alla pila per scendere al suo posto.
     */
    public byte[] crateN, crateB;
    public float[] crateDrop;
    public static final byte GROUND = -128;
    /** Le stanze di casse da attraversare, per le prove (CheckCrates): {x, z, quota della cima, ...}, e il modo (0 rimbalzo lasciato andare, 1 tenuto) in testa. */
    public final List<float[]> crateRoutes = new ArrayList<float[]>();
    /** Le figure di casse mettono le gemme che indicano il salto? Solo mentre si impara (livello 2); prizes: le poche che premiano una scelta. */
    boolean guide;
    public final List<float[]> prizes = new ArrayList<float[]>();
    /** Rinforzate da segnare quando ci sono i tipi delle casse {x0, x1, z0, z1}. */
    public final List<int[]> steels = new ArrayList<int[]>();
    private boolean[] cpCrate; private byte[] cpN;

    /** Si comincia a impilare: da qui le pile hanno altezza, quota e tornano com'erano se si cade. */
    public void stackable() { crateN = new byte[crate.length]; crateB = new byte[crate.length]; java.util.Arrays.fill(crateB, GROUND); crateDrop = new float[crate.length]; }
    public int crateBase(int k) { return crateB == null ? 0 : crateB[k] != GROUND ? crateB[k] : Math.max(0, height[k]); }
    public int crateCount(int k) { return !crate[k] ? 0 : crateN == null ? 1 : Math.max(1, crateN[k]); }
    /** Il robot, coi piedi a quella quota, passa tutto sotto la pila sospesa? */
    private boolean beneath(int cx, int cz, float feet) {
        if (crateN == null || cx < 0 || cx >= W || cz < 0 || cz >= length) return false;
        int k = cz * W + cx;
        return crate[k] && height[k] == PIT && feet + PLAYER_H <= crateBase(k) + 0.02f;
    }

    /** Esplosiva accesa: secondi dall'accensione (0 = spenta). Cassa a molla: istante dell'ultimo rimbalzo. */
    public float[] crateT;
    public static final float TNT_FUSE = 3f, BOOM_R = 1.75f;
    /** Esplosioni in corso: {x, z, età}. */
    public final List<float[]> booms = new ArrayList<float[]>();
    /**
     * Masso del tempio che distrugge: per ogni casella abbattibile l'altezza originale (0 = non abbattibile) e la quota del
     * pavimento su cui resta quando il masso la travolge. I detriti {x, y, z, vx, vy, vz, angolo, velocità angolare, vita, misura}
     * volano via e rimbalzano; i pestelli travolti si ricordano per rimetterli se il robot riparte da più indietro.
     */
    public byte[] breakH, breakFloor;
    /**
     * Rampa a tutta larghezza (il tempio): tra rampZ0 e rampZ1 il pavimento sale senza gradini da rampH0 a rampH1. Le caselle della
     * rampa tengono in height la quota intera più bassa; quella vera, continua, la dà rampY.
     */
    public float rampZ0 = Float.NaN, rampZ1, rampH0, rampH1;
    /**
     * Il masso si incaglia quando il suo filo arriva a boulderStop (tra due pilastri che non riesce a sfondare); da lì parte la breve
     * scena in cui la camera torna dietro al robot: per CINE secondi il giocatore non ha i comandi.
     */
    public float boulderStop = Float.NaN, cineT = -1f;
    public static final float CINE = 1.9f;
    public boolean[] rampCell;
    public final List<float[]> debris = new ArrayList<float[]>();
    private final List<float[]> smashedCrushers = new ArrayList<float[]>();
    private int smashedTo;
    public float shake;
    /** Raggio dello scoppio del riccio di castagno. */
    static final float BURR_R = 1.75f;
    /** Pestelli di pietra del tempio: {colonna 0..4, z, periodo, fase}. */
    public final List<float[]> crushers = new ArrayList<float[]>();
    /** Zattere sul fiume: {colonna, z, istante in cui qualcuno ci è salito (-1 = mai), periodo di riemersione}. */
    public final List<float[]> rafts = new ArrayList<float[]>();
    int[] raftIdx;
    /** La camera guarda il robot da davanti (fuga dal masso) finché pz < camBackUntil. */
    public float camBackUntil = -1f;
    private float bounceBoost;      // dopo un rimbalzo (molla, cassa, nemico): sale come un salto tenuto premuto, alto quanto un salto vero
    // ---- deserto, fabbrica, miniera (livelli 38-40)
    /** Nastri trasportatori: direzione per casella (0 nessuno, 1 verso destra, 2 sinistra, 3 avanti, 4 indietro). */
    public byte[] belt;
    public static final float BELT_SPEED = 3.4f;
    /** I nastri che spingono di lato vanno più piano: a 3,4 m/s portavano il robot giù dal bordo prima di poter reagire. */
    public static final float BELT_SIDE = 1.6f;
    /** Barriere laser: {z, periodo, fase, colonna spenta (-1 nessuna)}; accese nella prima metà del periodo, all'altezza delle ginocchia. */
    public final List<float[]> lasers = new ArrayList<float[]>();
    /** Sabbie mobili per casella: rallentano, il salto è più corto, e chi ci resta troppo affonda. */
    public boolean[] quick;
    public float sinkT;
    public static final float SINK_TIME = 3.0f;
    /** Cielo: pareti di roccia che salgono di fianco al sentiero {z0, z1, lato (-1 sinistra, +1 destra), altezza}. Solo grafica. */
    public final List<float[]> cliffs = new ArrayList<float[]>();
    /** Cielo: andamento del percorso deciso dal livello, a nodi {z, quota} e {z, scarto di lato} (null = generato). Solo grafica. */
    public float[][] relief, turns;
    /** Accanto ai tratti rialzati niente corridoi: o la montagna si appoggia al sentiero, o c'è il vuoto (Ridge). */
    boolean sheer;
    /** Cielo: quanto è cupo il tempo lungo il percorso, a nodi {z, 0..1} (null = sereno). Solo grafica. */
    public float[][] weather;
    /** Cielo: aspetto speciale di una casella di terreno (LOOK_*), null = nessuna. */
    public byte[] look;
    public static final byte LOOK_BRIDGE = 1;
    /** Cielo: scenografia attorno al percorso {tipo (SkyDecor), x, y, z, grandezza, giro}. */
    public final List<float[]> sights = new ArrayList<float[]>();
    /** Cielo: si può uscire dal sentiero. I fianchi della cresta e le cose che ci stanno sopra sono terreno vero, e oltre si cade. */
    public boolean open;
    /** Il cielo della storia: il paradiso (Eden), non le prove in coda al menu. */
    public boolean eden;
    /** L'estate rifatta (Wood): bosco e lago, con le regole dei livelli aperti del cielo. */
    public boolean wood;
    /** Il bosco sul lago in versione montagna (Wood): 1 pascoli e abeti, 2 neve; il lago resta in fondo alla valle, sempre più giù man mano che il sentiero sale (relief). */
    public int alp;
    /** Lo stesso bosco portato altrove (Wood): 1 isola di sabbia e palme, 2 canyon del deserto. */
    public int land;
    /** I ponti di questo livello non cedono. */
    boolean firm;
    Flank flank;
    SkyProps props;
    /** Ora del giorno dei livelli del cielo (SkyHour) e quanta neve c'è lungo la strada: coppie {z, 0..1}. */
    int hour;
    /** Nel livello della vetta dall'alto cade ghiaccio, non fuoco. */
    boolean ice() { return hour == SkyHour.DAWN; }
    float[][] snow;
    /** Cielo: correnti che salgono {x, z, raggio, quota fin dove portano}. */
    public final List<float[]> drafts = new ArrayList<float[]>();
    /** Ponti di corda che cedono sotto i piedi. */
    public final List<Span> spans = new ArrayList<Span>();
    /** Punti in cui, attraversando un ponte, cade un gruppo di assi (z di inizio). */
    final List<Integer> bridgeHoles = new ArrayList<Integer>();
    /** Raffiche di vento: {z0, z1, periodo, fase, verso (+1 destra, -1 sinistra)}. */
    public final List<float[]> winds = new ArrayList<float[]>();
    public static final float GUST = 1.7f, GUST_PUSH = 1.3f;     // raffica leggera: sposta di poco, si corregge senza fatica
    /** Tratti in carrello: {z0, z1}; il carrello corre da solo, si sterza e si salta. */
    public final List<float[]> carts = new ArrayList<float[]>();
    /** Tratti a labirinto {z0, z1}: muri alti, la camera sale e segue il robot nel corridoio. */
    public final List<float[]> mazes = new ArrayList<float[]>();
    /** Grotte (sezioni sotto una volta di roccia): {x0, x1, z0, z1, tipo 0 = roccia, corsia del costone che regge la volta, inizio e fine del bivio}. */
    public final List<float[]> caves = new ArrayList<float[]>();
    /** Tratti speciali a cielo aperto (Passages3D): {z0, z1}. */
    public final List<float[]> passages = new ArrayList<float[]>();
    /** Quota della volta delle grotte per ogni passo (NaN fuori dalle grotte), o null se il livello non ne ha. */
    public float[] caveRoof;

    /** Il punto (x, z) è dentro una grotta? */
    public boolean inCave(float x, float z) {
        for (float[] c : caves) if (x >= c[0] && x <= c[1] && z >= c[2] && z <= c[3]) return true;
        return false;
    }
    /** Velocità del carrello: parte da CART_SPEED e cresce fino a CART_SPEED + CART_RAMP alla fine del tratto. */
    public static final float CART_SPEED = 10f, CART_RAMP = 3f, CART_X = 1.05f;
    public int flagZ;
    /** Portone di fine livello: si apre (0..1) da solo all'arrivo. */
    public float gateOpen;
    private boolean sealed;
    public final List<float[]> gemsList = new ArrayList<float[]>();
    public final List<Enemy3> enemies = new ArrayList<Enemy3>();
    /** Gemme che escono dalle casse rotte: {x, y, z, età}. */
    public final List<float[]> pops = new ArrayList<float[]>();
    /** Colpi a segno, per l'effetto visivo: {x, y, z, età, tipo (FX_STOMP dall'alto, FX_SPIN giravolta), quota del suolo, dx, dz}. */
    public final List<float[]> hits = new ArrayList<float[]>();
    public static final int FX_STOMP = 0, FX_SPIN = 1, FX_GEM = 2, FX_COIN = 3, FX_HURT = 4, FX_DUD = 5;
    /** Secondi dal colpo subito (per il bordo rosso dello schermo). */
    public float hurtT = 99f;
    public static final float FX_LIFE = 0.7f;

    void fx(float x, float y, float z, int kind, float ground) {
        float dx = x - px, dz = z - pz, l = (float) Math.sqrt(dx * dx + dz * dz);
        if (l < 1e-3f) { dx = (float) Math.sin(yaw); dz = (float) Math.cos(yaw); l = 1; }
        hits.add(new float[] {x, y, z, 0, kind, ground, dx / l, dz / l});     // direzione del colpo (dal robot verso il bersaglio)
        if (kind == FX_SPIN) {
            int lv = com.valeriodipaolo.platformgame.core.Fx.spin;
            hitStop = Math.max(hitStop, com.valeriodipaolo.platformgame.core.Fx.hitStop(lv));
            shake = Math.max(shake, com.valeriodipaolo.platformgame.core.Fx.shake(lv));
        }
    }
    /**
     * Gettone d'oro segreto, uno per livello: in un punto nascosto o difficile {x, y, z} (coin), dentro una cassa qualunque
     * (coinCrate = indice della casella, -1 nessuna) oppure addosso a un nemico (coinFoeIdx = indice in enemies, al caricamento coinFoe).
     */
    public float[] coin;
    public int coinCrate = -1, coinFoeIdx = -1;
    public Enemy3 coinFoe;
    /** Gettone che schizza fuori appena trovato: {x, y, z, età}, oppure null. */
    public float[] coinPop;
    /**
     * Incendio (livello 8): muro di fuoco che insegue da dietro, getti di fiamma a tempo {x, z, periodo, fase} e tronchi in fiamme
     * che rotolano di traverso {z, periodo, fase}. fireZones = {{z, velocità}, ...}: vale la zona più avanzata raggiunta.
     */
    public float fireStart = Float.NaN, fireZ = Float.NaN;
    public float[][] fireZones = new float[0][];
    /** Cosa insegue da dietro: 0 = muro di fuoco, 1 = sciame di api (livello 11). */
    public int chase;
    /** Nido d'api appeso al ciliegio alla riga hiveZ (NaN = nessuno): quando il robot lo supera cade e parte lo sciame; hiveAt = istante del distacco. */
    public float hiveZ = Float.NaN, hiveAt = -1f;
    public final List<float[]> jets = new ArrayList<float[]>();
    public final List<float[]> logs = new ArrayList<float[]>();
    /** Fiori a molla {x, z} (lanciano in alto chi ci salta sopra) e cespugli di rovi {x, z} (pungono); livelli di primavera. */
    public final List<float[]> springs = new ArrayList<float[]>();
    public final List<float[]> thorns = new ArrayList<float[]>();
    static final float THORN_R = 0.45f;
    private static final float SPRING_V = 15.5f, SPRING_H = 10f;
    float springDx, springDz;
    /** Ultimo lancio da un fiore a molla: indice nella lista e istante, per l'animazione. */
    public int springIdx = -1;
    public float springAt = -9f;
    float springBoost;

    public float px, py, pz, vx, vy, vz, yaw, runPhase;
    public boolean onGround;
    public int state, score, hp, gems, gemTotal;
    /** Come nel 2D (core.Game): quante cadute. */
    public int deaths;
    /** I massimi con cui comincia ogni livello (vedi Save), e le vite rimaste; le vite extra stanno nel salvataggio. */
    public int maxHp = 1, maxLives = 1, lives;
    public int spare() { return save.spare(); }
    /** Finiti i punti vita se ne va una vita: prima quelle del livello, poi quelle extra. Se ne restano si continua coi punti vita pieni. */
    private boolean another() {
        if (lives >= com.valeriodipaolo.platformgame.core.Story.ENDLESS) { hp = maxHp; return true; }
        if (lives > 0) lives--; else save.useSpare();
        if (lives + save.spare() <= 0) return false;
        hp = maxHp; return true;
    }
    public boolean coinOwned, gemOwned;
    public String toast;
    public float toastTime, invuln, stateTime, time, spinT, spinCool, spinAngle, djTime, djX, djY, djZ;
    /** Caricamento della scena, 0..1 (1 = si gioca): lo aggiorna chi disegna, l'interfaccia ne mostra la barra. */
    public volatile float loading = 1f;
    /** Altezza del terreno sotto il giocatore (per l'ombra e la camera). */
    public float groundY;

    float joyX, joyY, acc, jumpBuffer, coyote, cpX, cpZ;
    /** Fine dell'ultimo tratto in carrello già percorso: sceso dal carrello non si torna indietro (si risalirebbe a bordo). */
    float cartWall = -1e9f;
    boolean jump, jumpWas, spin, spinWas, spinActive;
    int airJumps;
    /** A che punto sono le due abilità (vedi core.Charge). */
    private int spinLv = 2, jumpLv = 2;

    public World3D(Save save) {
        this(save, 2);
    }

    public World3D(Save save, int levelNo) {
        this.save = save;
        this.levelNo = levelNo;
        this.baseTheme = this.theme = Wood.has(levelNo) ? 2 : levelNo == 71 ? 6 : levelNo == 76 || levelNo == 78 ? 10 : levelNo == 73 ? 8 : levelNo == 74 ? 12 : levelNo == 96 ? 22 : levelNo >= 64 ? 4 : levelNo > 37 ? Levels3W.theme(levelNo) : levelNo > 34 ? Levels3J.theme(levelNo) : levelNo > 24 ? Levels3C.theme(levelNo) : levelNo > 12 ? levelNo - 12 : levelNo;
        this.id = "l" + levelNo;
        newGame();
    }

    /** Chiave salvata "l<id>_old": per quel livello si gioca la versione vecchia (vedi Levels3N). */
    public static final String OLD_KEY_PREFIX = "old_l";

    public static String oldKey(int id) { return OLD_KEY_PREFIX + id; }

    /** Estate con le casse: si gioca la versione nuova. */
    boolean crated() { return com.valeriodipaolo.platformgame.core.Levels.crates(levelNo); }

    private boolean oldVersion() { return save.has(oldKey(levelNo)) || Boolean.getBoolean("rj.old"); }

    /** Tonfo nel lago appena fatto: {x, z, istante}, o null. */
    public float[] splash;

    /** Il livello caricato è la versione riprogettata (Levels3N). */
    public boolean redesigned;

    /** Caduta dal cielo: al posto del percorso la discesa verso l'isola (vedi Skyfall e SkyfallScene). */
    public Skyfall sky;


    /** Quanto terreno nasconde il bordo da cui si scende, per ogni metro di dislivello (la telecamera sta dietro e in alto), e quanto fosso si deve vedere. */
    static final float HIDES = 1.25f, SEEN = 1f;
    /**
     * Regola: scendendo da una piattaforma alta a una più bassa non c'è mai in mezzo un fosso che il bordo nasconde alla telecamera. Dove capita, la
     * piattaforma di sotto si allunga fino ai piedi di quella di sopra e ci si lascia cadere. I salti lunghi, dove il vuoto si vede, restano.
     */
    void noHiddenPits() {
        laid = new boolean[length * W];
        for (int z = 1; z < length - 1; z++) for (int x = 0; x < W; x++) {
            int high = height[(z - 1) * W + x]; if (high == PIT || high > 90 || height[z * W + x] != PIT || raftAt(x, z)) continue;
            // dove si atterra: la prima riga con del terreno (la corsia più vicina), oppure dritto davanti
            int e = z, q = -1; boolean raft = false;
            for (; e < length && q < 0 && !raft; e++) { for (int c = 0; c < W; c++) raft |= raftAt(c, e); for (int d = 0; d < W && q < 0; d++) for (int c = x - d; c <= x + d && q < 0; c += Math.max(1, 2 * d)) if (c >= 0 && c < W && height[e * W + c] != PIT && height[e * W + c] < 90) q = c; }
            e--; if (raft) continue;
            if (q >= 0 && hidden(high, height[e * W + q], e - z)) {
                int low = height[e * W + q], rows = Math.max(e - z, (int) Math.ceil(HIDES * (high - low)));
                for (int i = 0; i < rows; i++) { lay(x, z + i, low, e * W + q); if (z + i < e) for (int c = Math.min(x, q); c <= Math.max(x, q); c++) lay(c, z + i, low, e * W + q); }
                continue;
            }
            e = z; while (e < length && height[e * W + x] == PIT && !raftAt(x, e)) e++;
            if (e < length && height[e * W + x] != PIT && hidden(high, height[e * W + x], e - z)) for (int i = z; i < e; i++) lay(x, i, height[e * W + x], e * W + x);
        }
        for (int z = 1; z < length - 1; z++) for (int x = 1; x < W - 1; x++) {                  // niente fessure larghe una corsia accanto al terreno aggiunto
            int k = z * W + x; if (height[k] != PIT || height[k - 1] == PIT || height[k + 1] == PIT || !laid[k - 1] && !laid[k + 1]) continue;
            lay(x, z, Math.min(height[k - 1], height[k + 1]), height[k - 1] < height[k + 1] ? k - 1 : k + 1);
        }
    }
    private boolean[] laid;
    private static boolean hidden(int high, int low, int n) { return low < high && n - HIDES * (high - low) < SEEN; }
    private void lay(int x, int z, int h, int like) { if (z >= length) return; int k = z * W + x; if (height[k] != PIT || raftAt(x, z)) return; height[k] = h; laid[k] = true; if (look != null) look[k] = look[like]; }

    public void newGame() {
        deaths = 0; save.begin(); hp = maxHp = save.maxHp(); lives = maxLives = save.maxLives();
        if (com.valeriodipaolo.platformgame.core.Levels.mini(levelNo)) { newMini(); return; }
        if (Skyfall.is(levelNo)) { newFall(); return; }
        score = 0;
        gems = 0;
        sealed = false;
        crateKind = null; crateT = null; crateN = null; crateB = null; crateDrop = null; crateRoutes.clear(); wrecks.clear(); booms.clear(); petals.clear(); shots.clear(); crushers.clear(); rafts.clear(); breakH = null; breakFloor = null; rampCell = null; rampZ0 = Float.NaN; boulderStop = Float.NaN; cineT = -1f; debris.clear(); smashedCrushers.clear(); smashedTo = 0; shake = 0; raftIdx = null; raftSides = null; camBackUntil = -1f;
        firm = false;
        wood = Wood.has(levelNo); alp = Wood.alp(levelNo); land = Wood.land(levelNo);
        theme = wood ? 12 : baseTheme;
        eden = !wood && theme == 12 && !com.valeriodipaolo.platformgame.core.Levels.trial(levelNo);
        open = false; flank = null; props = null; spans.clear(); bridgeHoles.clear(); drafts.clear(); twist = null; sheer = false; cliffs.clear(); sights.clear(); relief = turns = weather = null; look = null; hour = eden ? SkyHour.EDEN : wood ? alp == 1 ? SkyHour.DAWN : alp == 2 ? SkyHour.SUNSET : SkyHour.SUMMER : SkyHour.DAY; snow = null;
        loose.clear(); slots.clear(); climbs.clear(); cables.clear(); stones.clear(); holes.clear(); balls.clear(); fills.clear(); filled = 0; ballAt = -1; ballState = 0; grip = false; cable = -1; mantT = gripCool = 0f;
        belt = null; lasers.clear(); quick = null; sinkT = 0; winds.clear(); gustK = 1f; carts.clear(); mazes.clear(); crateMaze = null; caves.clear(); passages.clear(); caveRoof = null; autoZ = Float.NaN;
        slide = null; pools.clear(); earth = null; grade = null; swim = false;
        coin = null; coinCrate = -1; coinFoeIdx = -1; coinFoe = null; coinPop = null;
        setWidth(levelNo == 26 ? Levels3C.MAZE_W : W5);                 // il labirinto è largo, gli altri livelli hanno cinque corsie
        // le versioni vecchie esistono solo per i livelli non ancora decisi (nel menu dal 35 in poi); rj.old le sceglie negli strumenti di prova
        redesigned = wood || Levels3N.has(levelNo) && (Levels3N.decided(levelNo) || !oldVersion());
        if (redesigned) Levels3N.build(this, levelNo);
        else if (levelNo > 37) Levels3W.build(this, levelNo); else if (levelNo > 34) Levels3J.build(this, levelNo); else if (levelNo > 24) Levels3C.build(this, levelNo); else Levels3B.build(this, levelNo);
        if (!rafts.isEmpty()) {                          // prima delle rifiniture: le zattere a galla contano come terreno
            raftIdx = new int[length * W];
            java.util.Arrays.fill(raftIdx, -1);
            for (int i = 0; i < rafts.size(); i++) raftIdx[(int) rafts.get(i)[1] * W + (int) rafts.get(i)[0]] = i;
        }
        noHiddenPits();
        if (!redesigned) LevelFix.apply(this);
        groundLogs();
        if (theme == 12) for (Enemy3 e : enemies) if (e.type == Enemy3.STORM) {      // temporali: alti sopra il sentiero, il fulmine scende fin qui
            float g = 0f;
            for (float q = e.lo; q <= e.hi + 0.01f; q += 0.5f) g = Math.max(g, e.alongZ ? topAt(e.x, q) : topAt(q, e.z));     // il terreno più alto della sua ronda
            e.baseY = e.y = g + STORM_H;
        }
        for (Enemy3 e : enemies) if (e.type == Enemy3.BELL) {                       // il perno sta sopra il punto più alto che la bocca sorvola
            float g = 0f;
            for (float q = -2f; q <= 2f; q += 1f) for (float d = -0.7f; d <= 0.7f; d += 0.7f) g = Math.max(g, topAt(q, e.z + d) + (q == 0 ? 0f : -BELL_L * (1f - (float) Math.sqrt(1f - q * q / (BELL_L * BELL_L)))));
            e.x0 = 0; e.y0 = g + BELL_L + 0.32f; e.y = e.baseY = g + 0.32f; e.ez = Float.NaN;
        } else if (e.type == Enemy3.ANGEL) { e.y = e.y0 = Math.max(0f, topAt(0, e.z)) + ANGEL_UP; e.yaw = (float) Math.PI; e.t = 1f; }
        if (theme == 12) {                               // il terreno attorno al sentiero, com'è disegnato
            flank = new Flank(this);
            props = new SkyProps(this);
            open = eden || wood || redesigned && Levels3N.openSides(levelNo);
            if (open) winds.clear();                      // niente vento che sposta il robot: sembrava di scivolare
            buildSpans();
            if (open && !wood) for (int i = enemies.size() - 1; i >= 0; i--) {
                Enemy3 e = enemies.get(i);
                if (e.type == Enemy3.WHIRL && e.reach == 0f) e.reach = 0.62f;                       // mulinelli dei tracciati di prima: tornado più piccoli
                boolean narrow = e.type == Enemy3.WHIRL && e.alongZ && (topAt(-1, e.z) < -500f || topAt(1, e.z) < -500f);
                if (e.type != Enemy3.CROW && !narrow) continue;
                // il falco che andava avanti e indietro, e il tornado su una passerella dove non si può scansare: al loro posto un'aquila
                float g = topAt(0, e.z);
                enemies.remove(i);
                if (g > -500f) { float sd = i % 2 == 0 ? 8f : -8f; Enemy3 q = new Enemy3(sd, e.z, true, e.z, e.z); q.type = Enemy3.EAGLE; q.y = q.baseY = q.y0 = Math.max(0f, g) + 6.5f; q.x = sd + 6f; enemies.add(i, q); }
            }
        }
        gateOpen = 0;
        sealed = true;
        noSidePaths();
        gemsOffThorns();
        if (crateKind == null) crateKind = new byte[crate.length];      // le casse dell'isola in tutti i livelli: si rompono anche saltandoci sopra
        if (redesigned) Levels3N.finish(this, levelNo);   // versione nuova: casse rinforzate, gettone e tratti speciali li decide il livello
        else {
            reinforce();
            Coins3D.place(this);                         // prima dei tratti speciali: lì il gettone resta dov'è (e il suo nemico pure)
            Branches3D.apply(this);                      // tratti speciali: percorsi, il bivio del livello 2, la galleria del 18
        }
        noHiddenPits();                                  // anche dopo i tratti speciali
        if (open) { flatSpots(); fromHigh(); }
        if (coinFoeIdx < 0) for (int i = enemies.size() - 1; i > 0; i--) for (int j = 0; j < i; j++) {      // due uguali sullo stesso posto: uno di troppo
            Enemy3 p = enemies.get(i), q = enemies.get(j); if (p.type == q.type && p.type != Enemy3.EAGLE && Math.abs(p.x - q.x) < 0.8f && Math.abs(p.z - q.z) < 0.8f && Math.abs(p.y - q.y) < 1f) { enemies.remove(i); break; }
        }
        if (levelNo >= 75 && coin != null) gemsList.removeIf(g -> Math.hypot(Math.hypot(g[0] - coin[0], g[2] - coin[2]), g[1] - coin[1]) < 4f);      // niente gemme che portino al gettone
        seasonSkins();
        if (coinFoeIdx >= 0 && coinFoeIdx < enemies.size()) coinFoe = enemies.get(coinFoeIdx);
        gemsList.removeIf(g -> g[2] < 1.5f + 0.6f && g[1] < 2.5f);     // niente gemme dietro (o sotto) il punto di partenza: si parte e si va avanti
        for (float[] d : drafts) gemsList.removeIf(g -> Math.hypot(g[0] - d[0], g[2] - d[1]) < d[2] + 0.4f);      // regola: nelle correnti d'aria che salgono mai gemme
        charge = com.valeriodipaolo.platformgame.core.Charge.start(); chargeT = 9f; drained = charge < 1f;
        gemTotal = gemsList.size() + loose.size();
        stranded = open && !wood && mini == null && sky == null && props != null ? new Stranded(this) : null; strandT = sinkIn = 0f;
        for (int k = 0; k < crate.length; k++) if (crate[k] && !(!com.valeriodipaolo.platformgame.core.Charge.spins(charge) && pools.isEmpty() && crateKind != null && crateKind[k] == C_STEEL) && (k != coinCrate || crateCount(k) > 1) && (crateKind == null || crateKind[k] != C_BOUNCE) && !hazardOnly(k)) gemTotal += crateCount(k) - (k == coinCrate ? 1 : 0);
        cpCrate = null; saveCrates();
        for (Pool p : pools) p.reset(charge < 1f); if (slide != null) slide.reset();
        if (crateKind != null) crateT = new float[crate.length];
        coinOwned = gemOwned = false;
        pops.clear();
        hits.clear();
        toast = null;
        toastTime = 0;
        cpX = 0;
        cpZ = 1.5f;
        fireZ = fireStart;
        hp = maxHp;
        invuln = 0;
        place();
    }

    /** Un percorso finto, piatto (per chi interroga il terreno: test, anteprime), e tutti gli azzeramenti di una partita nuova. */
    private void flatPath() {
        score = 0;
        gems = 0;
        hp = maxHp;
        coinOwned = gemOwned = false;
        toast = null;
        toastTime = 0;
        setWidth(W5);
        length = 40;
        height = new int[length * W];
        crate = new boolean[length * W];
        crateKind = new byte[length * W];
        gemsList.clear(); enemies.clear(); jets.clear(); logs.clear(); springs.clear(); thorns.clear(); carts.clear(); mazes.clear();
        fireStart = fireZ = Float.NaN;
        autoZ = Float.NaN;
        flagZ = length - 2;
        state = PLAYING;
        stateTime = 0;
        px = 0; pz = 0; py = 0;
    }

    /** Il minigioco in corso (vedi Mini3), o null. */
    public Mini3 mini;

    private void newMini() {
        flatPath();
        hits.clear(); shake = 0f; invuln = 0f; charge = 1f; drained = false;
        gemTotal = 1;
        Mini3 old = mini;
        mini = Mini3.of(this);
        if (old != null) mini.adopt(old);
    }

    private void stepMini(float dt) {
        if (shake > 0f) shake = Math.max(0f, shake - 1.6f * dt);
        if (state == DYING && stateTime > 1.6f) {
            if (hp > 0 || another()) { state = PLAYING; stateTime = 0f; invuln = 2.5f; mini.again(); } else { state = GAME_OVER; stateTime = 0f; }
        }
        mini.tick(dt, joyX, joyY, jump, spin, jump && !jumpWas, spin && !spinWas);
        spinActive = mini.spinning();
    }

    /** Per i minigiochi: la gemma, il gettone, il colpo subito, la fine. */
    void miniGem() { if (gemOwned) return; gemOwned = true; fullGem(); score += 1000; }
    private void fullGem() { boolean had = save.has(id + "_gem"); save.set(id + "_gem"); showToast(had && com.valeriodipaolo.platformgame.core.Story.on ? "Gemma ripresa: vale per le vite extra" : "Gemma completa!"); }
    void miniCoin() { if (coinOwned) return; coinOwned = true; save.set(id + "_coin"); score += 1000; showToast("Gettone d'oro trovato!"); }
    void miniWin() { if (state != PLAYING) return; state = WON; stateTime = 0f; save.won(id); }
    void miniLose() { if (state != PLAYING) return; state = GAME_OVER; stateTime = 0f; }
    void miniHurt() {
        if (invuln > 0f || state != PLAYING) return;
        hurtT = 0f; invuln = 1.6f; shake = 0.4f;
        if (--hp <= 0) { deaths++; state = DYING; stateTime = 0f; }
    }

    private void newFall() {
        flatPath();
        sky = new Skyfall(levelNo);
        gemTotal = sky.gems.size();
        px = sky.x; py = sky.y; pz = sky.z;
    }

    private void stepFall(float dt) {
        Skyfall s = sky;
        if (state != PLAYING) { s.step(dt, 0, 0, false, false); return; }
        int h0 = s.hits;
        s.step(dt, joyX, joyY, jump, spin);
        px = s.x; py = s.y; pz = s.z;
        vx = s.vx; vy = s.vy; vz = s.vz;
        invuln = s.invuln;
        if (s.hits > h0) {
            hp--;
            if (hp <= 0) {
                hp = 0; deaths++;
                if (another()) s.die(); else { state = GAME_OVER; stateTime = 0; }
            }
        }
        gems = s.gemsTaken;
        score = gems * 100 + s.kills * 200 + (coinOwned ? 2000 : 0);
        if (!gemOwned && gems >= gemTotal) {
            gemOwned = true;
            fullGem();
            score += 1000;
        }
        if (s.coinTaken && !coinOwned) {
            coinOwned = true;
            save.set(id + "_coin");
            toast = "Gettone d'oro trovato!";
            toastTime = 2f;
        }
        if (s.landed && s.landT > 1.0f) { state = WON; stateTime = 0; save.won(id); }
    }

    /** Per gli strumenti di prova: il robot fermo in (x, y, z), pieno di vita, senza salti in sospeso. */
    public void put(float x, float y, float z) {
        px = x; py = y; pz = z; vx = vy = vz = 0f; onGround = false; state = PLAYING; stateTime = 0f; hp = maxHp;
        jumpBuffer = coyote = springBoost = bounceBoost = 0f; spinActive = false; spinT = spinCool = 0f; airJumps = 0; jumpWas = spinWas = false; swim = false; cpX = x; cpZ = z;
    }

    private void place() {
        restoreCrates();
        px = cpX;
        pz = cpZ;
        cartWall = -1e9f;
        for (float[] c : carts) if (cpZ >= c[1]) cartWall = Math.max(cartWall, c[1]);
        py = Math.max(0, topAt(px, pz)) + 0.01f;
        vx = vy = vz = 0;
        yaw = 0;
        onGround = false;
        state = PLAYING;
        stateTime = 0;
        jumpBuffer = coyote = 0;
        springBoost = 0;
        spinActive = false;
        spinT = spinCool = 0;
        airJumps = 1;
        djTime = 0;
        groundY = py;
        twist = null; if (alp > 0) Alps.reset(this);
        for (Span s : spans) if (s.za > cpZ) s.reset();                   // dopo una caduta si riparte da prima del ponte, e lo si ritrova intero; mai in altri casi
    }

    /** Il tornado che si è preso il robot, da quanto tempo, e a che punto del giro. */
    Enemy3 twist;
    float twistT, twistA;

    /** joyX: -1 sinistra .. 1 destra; joyY: -1 indietro .. 1 avanti. */
    public void setInput(float joyX, float joyY, boolean jump, boolean spin) {
        if (cineLocked()) { joyX = 0; joyY = 0; jump = false; spin = false; }
        float l = (float) Math.sqrt(joyX * joyX + joyY * joyY);
        if (l > 1) { joyX /= l; joyY /= l; }
        this.joyX = joyX;
        this.joyY = joyY;
        this.jump = jump;
        this.spin = spin;
    }

    /** La camera guarda il robot da davanti (fuga dal masso): i comandi vanno girati. Mai nella caduta. */
    public boolean camFacing() {
        return mini == null && sky == null && pz < camBackUntil;
    }

    public boolean spinning() {
        if (sky != null) return sky.spinning();
        return spinActive;
    }

    /** Tocco a fine partita: dopo la sconfitta ricomincia il livello. Restituisce true se ha ricominciato. */
    public boolean tapRestart() {
        if (overAndReady()) {
            newGame();
            return true;
        }
        return false;
    }

    /** Finite le vite: si può scegliere se riprovare o uscire. */
    public boolean overAndReady() { return state == GAME_OVER && stateTime > 1.2f; }

    public boolean wonAndReady() {
        return state == WON && stateTime > 1.6f;
    }

    // ------------------------------------------------------------------ terreno

    /** Altezza della colonna (cassa compresa); fuori dai lati c'è un muro, oltre la fine il prato continua. */
    public int cell(int xi, int zi) {
        if (xi < 0 || xi >= W || zi < 0) return 99;
        if (sealed && zi == flagZ && (gateOpen < 0.6f || xi == 0 || xi == W - 1)) return 99;      // portone chiuso e pilastri: muro altissimo
        if (zi >= length) return 0;
        int h = height[zi * W + xi];
        if (slide != null && slide.phase < Slide.FALLING && zi >= slide.z0 && zi < slide.z1) return slide.H;
        if (crateN != null && crate[zi * W + xi]) return crateBase(zi * W + xi) + crateCount(zi * W + xi);
        if (h == 0 && crate[zi * W + xi]) return 1;
        if (h == PIT && raftIdx != null && raftIdx[zi * W + xi] >= 0 && raftSink(rafts.get(raftIdx[zi * W + xi]), time) < 0.5f) return 0;
        return h == PIT && filled != 0 ? Alps.filled(this, xi, zi) : h;
    }

    public int xi(float x) { return (int) Math.floor(x + HALF); }
    static int zi(float z) { return (int) Math.floor(z); }

    /**
     * Buca di una casella chiusa tutt'intorno (come la nicchia del gettone): l'impronta dei piedi è più larga della buca, quindi
     * camminandoci sopra si resterebbe appoggiati ai bordi. Se il centro del robot è sopra la buca, lo si accompagna verso il suo
     * centro e ci cade dentro. Solo per buche con il fondo (non i burroni) circondate su tutti i lati da bordi alti almeno quanto
     * i piedi: così non si scivola dai gradini né giù dal ciglio dei burroni.
     */
    private void pocket(float dt) {
        int cx = xi(px), cz = zi(pz);
        if (cx < 0 || cx >= W || cz < 1 || cz >= length - 1) return;
        int h = cell(cx, cz);
        if (h == PIT || h >= 99 || isRamp(cx, cz) || h > py - 0.9f) return;
        int[][] nb = {{cx - 1, cz}, {cx + 1, cz}, {cx, cz - 1}, {cx, cz + 1}};
        for (int[] n : nb) {
            int hn = n[0] < 0 || n[0] >= W ? 99 : cell(n[0], n[1]);
            if (hn == PIT || hn < py - 0.05f) return;
        }
        float tx = cx - HALF + 0.5f, tz = cz + 0.5f, step = 6f * dt;
        px += Math.max(-step, Math.min(step, tx - px));
        pz += Math.max(-step, Math.min(step, tz - pz));
    }

    // ------------------------------------------------------------------ debug

    /** Debug: gemme lasciate indietro (a terra e nelle casse ancora intere alle spalle del robot). */
    public int debugSkipped() {
        float lim = pz - com.valeriodipaolo.platformgame.core.Debug.BEHIND;
        int n = 0;
        // l'HUD gira sul thread della vista mentre il gioco raccoglie le gemme sul suo: niente iteratore (lanciava
        // ConcurrentModificationException), si scorre per indice e una gemma tolta a metà conteggio non fa danni
        List<float[]> gl = gemsList;
        for (int i = 0; i < gl.size(); i++) {
            float[] g;
            try { g = gl.get(i); } catch (IndexOutOfBoundsException e) { break; }
            if (g != null && g[2] < lim) n++;
        }
        if (crate == null) return n;                                  // in carrello (miniere) non c'è la griglia delle casse
        for (int k = 0; k < crate.length; k++) {
            if (!crate[k] || k == coinCrate || (crateKind != null && crateKind[k] == C_BOUNCE) || hazardOnly(k)) continue;
            if (k / W + 0.5f < lim) n++;
        }
        return n;
    }

    /** Debug: dov'è il gettone {x, y, z}, o null se preso o perso. */
    public float[] debugCoinPos() {
        if (coinOwned) return null;
        if (coinPop != null) return new float[] {coinPop[0], coinPop[1], coinPop[2]};
        if (coin != null) return coin.clone();
        if (coinCrate >= 0 && crate != null) return crate[coinCrate] ? new float[] {coinCrate % W - HALF + 0.5f, 0.6f, coinCrate / W + 0.5f} : null;
        if (coinFoe != null) return coinFoe.dead ? null : new float[] {coinFoe.x, coinFoe.y + 0.5f, coinFoe.z};
        return null;
    }

    /** Debug: 0 il gettone è ancora davanti, 1 saltato (alle spalle o perso), 2 preso. */
    public int debugCoinState() {
        if (coinOwned) return 2;
        float[] c = debugCoinPos();
        if (c == null) return 1;
        return c[2] < pz - com.valeriodipaolo.platformgame.core.Debug.BEHIND ? 1 : 0;
    }

    /** Quota della rampa al punto z (fuori dalla rampa: la quota del suo estremo più vicino). */
    public float rampY(float z) {
        if (grade != null) { float q = Math.max(0f, Math.min(grade.length - 1.001f, z)); int i = (int) q; return grade[i] + (grade[i + 1] - grade[i]) * (q - i); }
        float u = (z - rampZ0) / (rampZ1 - rampZ0);
        return rampH0 + (rampH1 - rampH0) * Math.max(0f, Math.min(1f, u));
    }

    /** Trasforma le righe [z0, z1) in rampa (le buche restano buche). */
    public void makeRamp(int z0, int z1, float h0, float h1) {
        rampZ0 = z0; rampZ1 = z1; rampH0 = h0; rampH1 = h1;
        if (rampCell == null) rampCell = new boolean[height.length];
        for (int z = z0; z < z1; z++) for (int x = 0; x < W; x++) {
            int i = z * W + x;
            if (height[i] != 0) continue;                    // buche e ostacoli restano quello che sono
            rampCell[i] = true;
            height[i] = (int) Math.floor(rampY(z) + 1e-4f);
        }
    }

    /** Quota del pavimento al centro della casella (sulla rampa quella continua). */
    public float floorAt(int cx, int cz) {
        if (isRamp(cx, cz)) return rampY(cz + 0.5f);
        return Math.max(0, height[cz * W + cx]);
    }

    /** È una casella di rampa? */
    public boolean isRamp(int cx, int cz) {
        if (grade != null) return cz >= 0 && cz < length && Math.abs(grade[cz + 1] - grade[cz]) > 1e-4f && earthAt(cx, cz) && !(slide != null && slide.hollow(cz));
        return rampCell != null && cx >= 0 && cx < W && cz >= 0 && cz < length && rampCell[cz * W + cx];
    }

    /** Quota della superficie della casella (cx, cz) nel punto z: continua sulla rampa, a gradino altrove. */
    private float surface(int cx, int cz, float z) {
        int h = cell(cx, cz);
        if (h != PIT && h != 99 && isRamp(cx, cz)) return rampY(Math.max(cz, Math.min(cz + 1f, z)));
        return h;
    }

    /**
     * Quota su cui poggiano i piedi: la più alta sotto l'impronta tra quelle non più alte di poco dei piedi. Accostati a un muro
     * (l'ingombro contro i muri è più stretto dell'impronta) il muro non conta: si resta sul pavimento.
     */
    public float footAt(float x, float z, float feet) {
        float best = PIT;
        for (int cz = zi(z - R); cz <= zi(z + R); cz++) {
            for (int cx = xi(x - R); cx <= xi(x + R); cx++) {
                int c = cell(cx, cz);
                if (c == 99 || c == PIT || open && gone(cx, cz, z)) continue;
                float h = surface(cx, cz, z);
                if (h > best && h <= feet + 0.6f) best = h;
            }
        }
        if (open) best = Math.max(best, outside(x, z, feet + 0.6f));
        if (ballState == 1) best = Math.max(best, Alps.ballTop(this, x, z, feet));
        if (!loose.isEmpty()) best = Math.max(best, Loose.top(this, x, z, feet));
        return best == PIT ? -1000f : best;
    }

    private Stranded stranded;
    private float strandT;
    /** Da quanto il robot sta affondando in una nuvola da cui non si torna (secondi), 0 = no. */
    public float sinkIn;
    static final float SINK_IN = 0.75f;

    /** Pendenza massima su cui si sta in piedi: la legge chi interroga i fianchi. */
    private final float[] grad = new float[2];

    /** Quota di quello che c'è fuori dalle caselle in (x, z), tra ciò che non è più alto di max: fianco della cresta e oggetti; PIT se niente. */
    private float outside(float x, float z, float max) {
        float best = PIT;
        if (Math.abs(x) > HALF && z > 0f) {
            float y = flank.y(x, z);
            if (y > (wood ? Wood.lake(this, z) - Wood.WADE : Flank.LOWEST) && y > best && y <= max && flank.solid(x, z) && flank.slope(x, z, grad) < Flank.STEEP) best = y;
        }
        for (Solid s : props.near(z)) {
            float y = s.top(x, z, REST);
            if (y == y && y > best && y <= max - 0.2f) best = y;
        }
        return best;
    }

    /** Fuori dalle caselle il passo in (x, z) è chiuso? Pareti troppo ripide, oggetti più alti dei piedi, la partenza e il tempio. */
    private boolean walled(float x, float z, float feet) {
        if (Math.abs(x) > HALF) {
            if (z < 0.4f || z > flagZ - 0.9f) return true;
            float y = flank.y(x, z);
            if (y > feet + 0.05f && (y > feet + 0.6f || flank.slope(x, z, grad) > Flank.STEEP && y > (Math.abs(px) > HALF ? flank.y(px, pz) : 0f) + 1e-4f)) return true;
        }
        if (rockSide(x, z) > feet + 0.80f && rockSide(x, z) > rockSide(px, pz) + 1e-4f) return true;      // il corpo ha un suo spessore: non entra nella parete con mezza spalla
        for (Solid s : props.near(z)) {
            float y = s.top(x, z, R_WALL);
            if (y != y && s.kind != Solid.ISLE || y == y && y <= feet + 0.36f) continue;
            float in = s.depth(x, z, feet + 0.36f, feet + PLAYER_H, R_WALL, dir);
            if (in > 0f && in > s.depth(px, pz, feet + 0.36f, feet + PLAYER_H, R_WALL, dir) - 1e-4f) return true;      // se è già a contatto può solo allontanarsi
        }
        return false;
    }

    /** Di quanto il piede può sporgere dall'orlo di un oggetto e reggersi ancora; più del raggio del corpo, così sull'orlo ci si appoggia sempre. */
    private static final float REST = 0.28f, BODY = 0.30f;
    private final float[] dir = new float[2];
    private Solid[] raftSides;

    /** Quota del fianco disegnato in (x, z); molto bassa sul sentiero e dove il terreno è ritagliato sul vuoto. */
    private float side(float x, float z) { return Math.abs(x) > HALF && flank.solid(x, z) ? flank.y(x, z) : -99f; }

    /** La roccia più alta che toccherebbe il corpo sui quattro lati. */
    private float rockSide(float x, float z) {
        float r = 0.24f;
        return Math.max(Math.max(side(x + r, z), side(x - r, z)), Math.max(side(x, z + r), side(x, z - r)));
    }

    /**
     * In volo, mai dentro la roccia: chi è entrato di lato in un'isola, una zolla, un pilone o nel bordo del sentiero viene accompagnato fuori
     * subito, e chi ci sale da sotto ci batte la testa.
     */
    private void expel(float dt) {
        for (Solid s : props.near(pz)) {
            float y = s.top(px, pz, REST);
            if (y == y && y <= py + 0.40f) continue;                              // ci si sta per appoggiare
            shove(s, dt);
        }
        if (raftSides == null) { raftSides = new Solid[rafts.size()]; for (int i = 0; i < raftSides.length; i++) raftSides[i] = SkyProps.raft(this, rafts.get(i)); }
        for (int i = 0; i < raftSides.length; i++) {
            if (Math.abs(raftSides[i].z - pz) > 1.6f || py > -0.6f) continue;
            float[] r = rafts.get(i);
            if (r[2] >= 0f && time - r[2] >= 0.55f && time - r[2] < r[3]) continue;      // precipitata; quella che risale scosta già chi c'è sotto
            shove(raftSides[i], dt);
        }
        float e = side(px + BODY, pz) - py, o = side(px - BODY, pz) - py, n = side(px, pz + BODY) - py, u = side(px, pz - BODY) - py, lim = 0.8f;      // le pareti dei fianchi affacciate sul vuoto
        if (e > lim != o > lim) px += (e > lim ? -4f : 4f) * dt;
        if (n > lim != u > lim) pz += (n > lim ? -4f : 4f) * dt;
        for (int k = 0; k < 4; k++) {
            float ox = k == 0 ? BODY : k == 1 ? -BODY : 0f, oz = k == 2 ? BODY : k == 3 ? -BODY : 0f;
            int cx = xi(px + ox), cz = zi(pz + oz);
            if (cx < 0 || cx >= W || spanAt(cx, cz) != null || isRamp(cx, cz)) continue;
            int h = cell(cx, cz);
            if (h == PIT || h <= py + 0.6f || beneath(cx, cz, py)) continue;
            px -= Math.signum(ox) * 3f * dt; pz -= Math.signum(oz) * 3f * dt;
        }
    }

    /** Il busto, in (x, z), è dentro la roccia? */
    private boolean sunk(float x, float z) {
        for (int i = 0; i < 5; i++) {
            float ax = i == 4 ? x : x + (i == 0 ? 0.17f : i == 1 ? -0.17f : 0f), az = i == 4 ? z : z + (i == 2 ? 0.17f : i == 3 ? -0.17f : 0f);
            if (inRock(ax, py + 0.55f, az) || inRock(ax, py + 0.95f, az) || inSolid(ax, py + 0.55f, az) || inSolid(ax, py + 0.95f, az)) return true;
        }
        return false;
    }

    /** Ultima parola, in volo: il passo che porterebbe il corpo nella roccia non si fa; se la roccia gli è venuta addosso, esce dalla parte più vicina. */
    private void keepOut(float ox, float oz, float dt) {
        if (!sunk(px, pz)) return;
        if (!sunk(ox, pz)) { px = ox; vx = 0f; return; }
        if (!sunk(px, oz)) { pz = oz; vz = 0f; return; }
        if (!sunk(ox, oz)) { px = ox; pz = oz; return; }
        for (float r = 0.12f; r < 0.9f; r += 0.12f) for (int i = 0; i < 12; i++) {
            float a = i * 0.5236f, c = (float) Math.cos(a), q = (float) Math.sin(a);
            if (sunk(px + r * c, pz + r * q)) continue;
            float k = Math.min(r, 9f * dt);
            px += c * k; pz += q * k;
            return;
        }
    }

    /** Sotto il bordo di una casella del sentiero? */
    private boolean rocky(float x, float z) {
        int cx = xi(x), cz = zi(z);
        if (cx < 0 || cx >= W || isRamp(cx, cz) || spanAt(cx, cz) != null) return false;
        int h = cell(cx, cz);
        return h != PIT && h > py + 0.6f;
    }

    private void shove(Solid s, float dt) {
        float d = s.depth(px, pz, py + 0.05f, py + PLAYER_H, BODY, dir);
        if (d <= 0f) return;
        if (d > BODY && vy > 0f) vy = 0f;                                         // ci batte la testa
        float k = Math.min(d, 9f * dt), into = vx * dir[0] + vz * dir[1];
        px += dir[0] * k; pz += dir[1] * k;
        if (into < 0f) { vx -= dir[0] * into; vz -= dir[1] * into; }
    }

    /** Un ponte per ogni gruppo di righe con caselle LOOK_BRIDGE. */
    private void buildSpans() {
        if (look == null) return;
        for (int z = 1; z < length - 1; z++) {
            int x0 = W, x1 = -1;
            for (int x = 0; x < W; x++) if (look[z * W + x] == LOOK_BRIDGE && look[(z - 1) * W + x] != LOOK_BRIDGE) { x0 = Math.min(x0, x); x1 = Math.max(x1, x); }
            if (x1 < 0) continue;
            int e = z;
            while (e + 1 < length && look[(e + 1) * W + x0] == LOOK_BRIDGE) e++;
            int n = 0;
            int[] h = new int[bridgeHoles.size()];
            for (int q : bridgeHoles) if (q > z && q < e) h[n++] = q;
            Span s = new Span(x0 - HALF, x1 + 1 - HALF, z, e + 1, java.util.Arrays.copyOf(h, n)); s.firm = firm;
            s.run = !carts.isEmpty();
            spans.add(s);
            z = e;
        }
    }

    /** Il ponte che passa in (x, z), o null. */
    private Span spanAt(int cx, int cz) {
        if (look == null || spans.isEmpty() || cx < 0 || cx >= W || cz < 0 || cz >= length || look[cz * W + cx] != LOOK_BRIDGE) return null;
        for (Span s : spans) if (cz >= s.za - 0.01f && cz < s.zb) return s;
        return null;
    }

    /** Lì il ponte ha perso le assi? */
    private boolean gone(int cx, int cz, float z) {
        Span s = spanAt(cx, cz);
        return s != null && !s.holds(z, time);
    }

    private void stepSpans() {
        for (Span s : spans) {
            boolean on = onGround && spanAt(xi(px), zi(pz)) == s;
            s.step(time, px, pz, on);
        }
    }

    /** Quota più alta sotto l'impronta del giocatore; molto negativa se sotto c'è solo vuoto. */
    public float topAt(float x, float z) {
        float best = PIT;
        for (int cz = zi(z - R); cz <= zi(z + R); cz++) {
            for (int cx = xi(x - R); cx <= xi(x + R); cx++) {
                int c = cell(cx, cz);
                if (c == 99 || c == PIT || open && gone(cx, cz, z)) continue;
                float h = surface(cx, cz, z);
                if (h > best) best = h;
            }
        }
        if (open && Math.abs(x) > HALF) best = Math.max(best, outside(x, z, 1e6f));
        return best == PIT ? -1000f : best;
    }

    /**
     * Ingombro del robot contro muri e blocchi: un po' più stretto del raggio con cui poggia i piedi, così nei varchi larghi una
     * casella si passa anche senza essere perfettamente centrati (una leggera compenetrazione con lo spigolo non si nota).
     */
    public static final float R_WALL = 0.2f;
    /** Di quanto, al massimo, il robot viene accompagnato di lato verso un varco quando sbatte contro il suo spigolo. */
    static final float NUDGE = 0.4f, NUDGE_SPEED = 4f;

    boolean blocked(float x, float z, float feet) {
        final float R = R_WALL;
        if (slide != null && slide.blocks(this, z, R)) return true;
        for (int cz = zi(z - R); cz <= zi(z + R); cz++) {
            for (int cx = xi(x - R); cx <= xi(x + R); cx++) {
                if (open && (cx < 0 || cx >= W)) continue;          // oltre il bordo non c'è un muro: ci pensa walled
                int h = cell(cx, cz);
                if (h == PIT) continue;
                if (h != 99 && isRamp(cx, cz)) { if (rampY(Math.min(cz + 1f, z + R)) > feet + 0.3f) return true; continue; }   // la rampa si sale camminando
                if (h > feet + 0.05f && !beneath(cx, cz, feet)) return true;
            }
        }
        return open && walled(x, z, feet) || !loose.isEmpty() && Loose.blocks(this, x, z, feet);
    }

    /**
     * Il robot sbatte contro lo spigolo di un varco: se spostandolo di poco di lato (sull'altro asse) il passo sarebbe libero, lo si
     * accompagna verso il varco invece di fermarlo. Restituisce lo spostamento laterale di questo fotogramma (0 se non c'è varco).
     */
    private float slide(float x, float z, boolean alongZ, float dt) {
        float feet = py;
        for (float off = 0.05f; off <= NUDGE + 1e-4f; off += 0.05f) {
            for (int sgn = -1; sgn <= 1; sgn += 2) {
                float o = off * sgn;
                boolean free = alongZ ? !blocked(x + o, z, feet) && !blocked(px + o, pz, feet) : !blocked(x, z + o, feet) && !blocked(px, pz + o, feet);
                if (free) return Math.signum(o) * Math.min(off, NUDGE_SPEED * dt);
            }
        }
        return 0;
    }

    // ------------------------------------------------------------------ aggiornamento

    /** Durante la scena del masso incagliato i comandi sono tolti al giocatore. */
    public boolean cineLocked() { return cineT >= 0 && cineT < CINE; }

    /** Il masso si è incagliato: la camera può tornare dietro al robot. */
    public boolean boulderStuck() { return cineT >= 0; }

    /** Fermo-immagine dopo un colpo di giravolta (si scala prima di tutto il resto). */
    float hitStop;

    public void update(float dt) {
        if (hitStop > 0) { hitStop -= Math.min(dt, 0.05f); return; }
        acc += Math.min(dt, 0.05f);
        while (acc >= STEP) {
            step(STEP);
            acc -= STEP;
        }
    }

    /** Dove si riparte dopo una caduta (ultimo punto di controllo). */
    public float respawnZ() { return cpZ; }

    /** Corse (carrello, a piedi, sci): da qui in poi il robot va da solo fino dentro il portone, al centro, con il carrello o gli sci. */
    public float autoZ = Float.NaN;

    /** Il giocatore non comanda più: arrivo automatico al portone. */
    public boolean autoFinish() { return !Float.isNaN(autoZ) && pz >= autoZ && (state == PLAYING || state == WON); }

    /** I massi che viaggiano fanno il loro passo, e chi ci sta sopra lo fa con loro. */
    private void ride() {
        Solid on = null;
        if (onGround) for (Solid s : props.near(pz)) if (s.track != null) { float y = s.top(px, pz, REST); if (y == y && Math.abs(y - py) < 0.06f) on = s; }
        for (Solid s : props.trips) {
            float x = s.x, z = s.z, y = s.dy;
            SkyProps.move(s, time);
            if (s != on) continue;
            if (!blocked(px + s.x - x, pz + s.z - z, py + s.dy - y)) { px += s.x - x; pz += s.z - z; }
            py += s.dy - y;
        }
    }

    private void step(float dt) {
        if (autoFinish()) { joyX = Math.max(-1f, Math.min(1f, -px * 1.4f)); joyY = 1f; jump = false; spin = false; }   // si mette in mezzo e tira dritto
        time += dt;
        if (props != null) for (Solid s : props.lifts) s.dy = SkyProps.lift(s.amp, s.z, time);
        if (props != null && !props.trips.isEmpty()) ride();
        stateTime += dt;
        if (toastTime > 0) toastTime -= dt;
        if (invuln > 0) invuln -= dt;
        if (djTime > 0) djTime -= dt;
        for (int i = pops.size() - 1; i >= 0; i--) {
            float[] p = pops.get(i);
            p[1] += 2.2f * dt;
            p[3] += dt;
            if (p[3] > 0.6f) pops.remove(i);
        }
        hurtT += dt;
        for (int i = hits.size() - 1; i >= 0; i--) {
            float[] h = hits.get(i);
            h[3] += dt;
            if (h[3] > FX_LIFE) hits.remove(i);
        }
        if (mini != null) {
            stepMini(dt);
            jumpWas = jump;
            spinWas = spin;
            return;
        }
        if (sky != null) {
            stepFall(dt);
            jumpWas = jump;
            spinWas = spin;
            return;
        }
        if (coinPop != null) {
            coinPop[1] += 1.6f * dt;
            if ((coinPop[3] += dt) > 1.0f) coinPop = null;
        }
        if (state == PLAYING) {
            swim = !pools.isEmpty() && swimming();
            if (twist != null) stepTwist(dt); else stepPlayer(dt);
            if (slide != null) slide.step(this, dt);
            if (!loose.isEmpty() && state == PLAYING) Loose.step(this, dt);
            if (alp > 0 && state == PLAYING) { Alps.ball(this, dt); Alps.stones(this); }
            for (Pool p : pools) p.step(this);
            chargeT += dt;
            stepFire(dt);
            if (!debris.isEmpty() || shake > 0) stepDebris(dt);
            stepIsland(dt);
            stepEnemies(dt); stepShots(dt);
            pickups();
            stepGate(dt);
        } else if (state == DYING) {
            if (!debris.isEmpty() || shake > 0) stepDebris(dt);
            vy -= 30f * dt;
            py += vy * dt;
            stepEnemies(dt);
            if (stateTime > 1.6f) {
                if (hp > 0 || another()) {
                    place();
                    invuln = 2.5f;
                    if (!Float.isNaN(fireZ)) fireZ = Math.min(fireZ, cpZ - 14f);
                    if (breakH != null) unsmash();
                } else {
                    state = GAME_OVER;
                    stateTime = 0;
                }
            }
        } else if (state == WON) {
            vy = Math.max(-MAX_FALL, vy - GRAVITY * dt);
            py += vy * dt;
            if (stateTime < 1.2f) { pz += vz * dt; yaw = 0; runPhase += vz * dt * 2.1f; }
            float g = footAt(px, pz, py);
            if (py <= g) { py = g; vy = 0; onGround = true; }
        }
        jumpWas = jump;
        spinWas = spin;
    }

    /** Nella casella (colonna, riga) c'è una zattera o una nuvoletta che cede? Nella mappa delle quote è un buco. */
    boolean raftAt(int xi, int zi) { return raftIdx != null && raftIdx[zi * W + xi] >= 0; }
    /** Zattera: 0 a galla, poi affonda (0..1 durante 0,9 s dopo che ci si è saliti), 1 sott'acqua; riemerge dopo il suo periodo. */
    public static float raftSink(float[] r, float t) {
        if (r[2] < 0) return 0;
        float a = t - r[2], d = r.length > 5 ? r[5] : 0.55f;
        if (a < d) return 0;
        if (a < d + 0.4f) return (a - d) / 0.4f;
        if (a < r[3]) return 1;
        if (a < r[3] + 0.5f) return 1 - (a - r[3]) / 0.5f;
        r[2] = -1;
        return 0;
    }

    /** Le esplosive (dinamite) sono solo ostacoli, in tutti i livelli: farle scoppiare non dà gemme e non contano nel totale. */
    private boolean hazardOnly(int k) {
        return crateKind != null && (crateKind[k] == C_TNT || crateKind[k] == C_NITRO);
    }

    /** Una cassa di legno ogni tre diventa rinforzata: ci si sale sopra senza romperla, la apre solo la giravolta. */
    /** Per i livelli nuovi che riprendono un tracciato vecchio (Levels3N): stesso rinforzo delle casse della versione vecchia. */
    void reinforceLikeOld() { reinforce(); }

    private void reinforce() {
        int n = 0;
        for (int k = 0; k < crate.length; k++) if (crate[k] && crateKind[k] == C_WOOD && n++ % 3 == 2) crateKind[k] = C_STEEL;
    }

    /** Velocità del carrello alla riga z: il ritmo cresce man mano che si avanza. */
    public float cartSpeed(float z) {
        for (float[] c : carts) if (z >= c[0] && z < c[1]) return CART_SPEED + CART_RAMP * Math.max(0f, Math.min(1f, (z - c[0]) / (c[1] - c[0])));
        return CART_SPEED;
    }

    public boolean inCart() {
        if (mini != null) return mini.steers();
        for (float[] c : carts) if (pz >= c[0] && pz < c[1] && c[1] > cartWall) return true;
        return false;
    }

    public boolean quickAt(float x, float z) {
        if (quick == null) return false;
        int xi = xi(x), zi = zi(z);
        return xi >= 0 && xi < W && zi >= 0 && zi < length && quick[zi * W + xi];
    }

    /** Laser: 1 acceso, 0 spento; nell'ultimo mezzo secondo prima di accendersi lampeggia (valori tra 0 e 1). */
    public static float laserOn(float[] l, float t) {
        float per = l[1], ph = ((t + l[2]) % per + per) % per, on = per * 0.5f;
        if (ph < on) return 1f;
        if (ph > per - 0.5f) return 0.5f * ((int) (ph * 12) % 2);
        return 0f;
    }

    /** Raffica: 0..1 (sale e scende in GUST secondi); prima c'è un preavviso che si legge nella sabbia che si alza. */
    public static float gust(float[] wd, float t) {
        float per = wd[2], ph = ((t + wd[3]) % per + per) % per;
        return ph < GUST ? (float) Math.sin(Math.PI * ph / GUST) : 0f;
    }

    /** Quanto spingono le raffiche in questo livello. */
    public float gustK = 1f;
    /** Sopravento, sulla stessa riga, c'è una siepe (o una pila) più alta del robot: lì dietro la raffica non arriva. */
    public boolean sheltered(float dir) {
        int z = Math.max(0, Math.min(length - 1, zi(pz)));
        for (int x = xi(px) + (dir > 0 ? -1 : 1); x >= 0 && x < W; x += dir > 0 ? -1 : 1) if (cell(x, z) != PIT && cell(x, z) > py + 0.9f) return true;
        return false;
    }

    public float windPush(float z, float t) {
        float p = 0;
        for (float[] wd : winds) if (z >= wd[0] && z < wd[1]) p += wd[4] * GUST_PUSH * gustK * gust(wd, t);
        return p;
    }

    /** Quota della faccia inferiore del pestello: in alto fermo, cade di colpo, resta giù, risale piano. */
    public static float crusherBottom(float[] c, float t) {
        float per = c[2], ph = ((t + c[3]) % per + per) % per, up = per * 0.5f;
        if (ph < up) return 3.1f;
        ph -= up;
        if (ph < 0.18f) return 3.1f * (1 - ph / 0.18f);
        ph -= 0.18f;
        if (ph < 0.55f) return 0f;
        ph -= 0.55f;
        return Math.min(3.1f, 3.1f * ph / Math.max(0.2f, per - up - 0.73f));
    }

    /** Il pestello sta per cadere (tremolio d'avviso nell'ultimo mezzo secondo in alto). */
    public static float crusherWarn(float[] c, float t) {
        float per = c[2], ph = ((t + c[3]) % per + per) % per, up = per * 0.5f;
        return ph < up && ph > up - 0.5f ? (ph - (up - 0.5f)) / 0.5f : 0f;
    }

    /** Quanto è acceso un getto (0..1), e quanto manca all'accensione (avviso). */
    public static float jetPower(float[] j, float t) {
        float per = j[2], ph = (t + j[3]) % per, on = per * 0.4f;
        if (ph < on) return Math.min(1f, Math.min(ph / 0.12f, (on - ph) / 0.2f + 0.3f));
        return 0f;
    }

    public static float jetWarn(float[] j, float t) {
        float per = j[2], ph = (t + j[3]) % per, left = per - ph;
        return left < 1.0f ? 1f - left / 1.0f : 0f;
    }

    /**
     * I tronchi rotolano solo dove c'è terreno. Tra la pila a sinistra e il sentiero, se c'è il vuoto (i ponti sulla lava), si mette
     * una lingua di terra larga una riga; poi il tronco arriva alla prima casella vuota e lì cade. Prima attraversavano la lava in aria.
     */
    private void groundLogs() {
        for (int i = 0; i < logs.size(); i++) {
            float[] l = logs.get(i);
            int z = (int) Math.floor(l[0]), first = 0;
            while (first < W && cell(first, z) == PIT) first++;
            if (first == W) continue;
            for (int x = 0; x < first; x++) height[z * W + x] = cell(first, z);
            int edge = first;
            while (edge < W && cell(edge, z) != PIT) edge++;
            logs.set(i, new float[] {l[0], l[1], l[2], edge - HALF + 0.05f});
        }
    }

    /** Velocità di rotolamento dei tronchi (m/s), partenza dalla pila a sinistra e bordo della fossa a destra. */
    public static final float LOG_SPEED = 2.4f, LOG_X0 = -3.2f, LOG_EDGE = 1.55f, LOG_FALL = 3.4f;

    /**
     * Posa di un tronco al tempo t: {x, scarto in quota, scala, visibile (0/1), pericoloso (0/1)}. Il tronco esce dalla pila di legna a
     * sinistra, rotola sul sentiero, arriva alla fossa di lava a destra, ci cade dentro e scompare; poi attende il ciclo successivo.
     */
    public static float[] logPose(float[] l, float t) {
        float ph = (t + l[2]) % l[1], x = LOG_X0 + LOG_SPEED * ph, tEdge = ((l.length > 3 ? l[3] : LOG_EDGE) - LOG_X0) / LOG_SPEED;
        float dy = 0, sc = Math.min(1f, 0.35f + ph / 0.35f);
        boolean solid = ph < tEdge, vis = true;
        if (ph >= tEdge) {
            float tau = ph - tEdge;
            dy = -9f * tau * tau;
            if (dy < -LOG_FALL) vis = false;
        }
        return new float[] {x, dy, sc, vis ? 1f : 0f, solid ? 1f : 0f};
    }

    /** Il davanti del masso rispetto alla linea che uccide (il masso ha raggio 2,3 ed è disegnato poco dietro). */
    public static final float BOULDER_FRONT = 1.4f;

    /** Rende abbattibili dal masso tutte le caselle più alte del pavimento della loro riga. */
    public void makeBreakable(int z0, int z1) {
        if (breakH == null) { breakH = new byte[height.length]; breakFloor = new byte[height.length]; }
        for (int z = Math.max(0, z0); z < Math.min(length, z1); z++) {
            int floor = 99;                                   // pavimento: la casella più bassa della riga (il varco nei muri)
            for (int x = 0; x < W; x++) { int h = height[z * W + x]; if (h != PIT) floor = Math.min(floor, Math.max(0, h)); }
            if (floor == 99) continue;
            for (int x = 0; x < W; x++) {
                int i = z * W + x, h = height[i];
                if (h != PIT && h > floor && h < 99) { breakH[i] = (byte) h; breakFloor[i] = (byte) floor; }
            }
        }
    }

    /** Il masso travolge tutto quello che ha davanti fino a front: muri e colonne crollano in detriti, pestelli e nemici volano via. */
    private void smash(float front) {
        int to = (int) Math.floor(front);
        for (int z = Math.max(0, smashedTo); z <= Math.min(length - 1, to); z++) {
            for (int x = 0; x < W; x++) {
                int i = z * W + x;
                if (breakH == null || breakH[i] == 0 || height[i] <= breakFloor[i]) continue;
                int h = height[i], f = breakFloor[i];
                height[i] = f;
                for (int k = 0; k < (h - f) * 3; k++) spawnDebris(x - HALF + 0.5f, f + 0.4f + k * 0.33f, z + 0.5f, 1f);
                shake = Math.max(shake, 0.6f);
            }
            for (int c = crushers.size() - 1; c >= 0; c--) {
                float[] cr = crushers.get(c);
                if ((int) cr[1] != z) continue;
                crushers.remove(c);
                smashedCrushers.add(cr);
                float f = floorAt((int) cr[0], (int) cr[1]);
                for (int k = 0; k < 6; k++) spawnDebris(cr[0] - HALF + 0.5f, f + 3.2f + k * 0.25f, cr[1] + 0.5f, 1.2f);
                shake = Math.max(shake, 0.8f);
            }
        }
        smashedTo = Math.max(smashedTo, to + 1);
        for (Enemy3 e : enemies) {
            if (e.dead || e.z > front) continue;
            if (e == coinFoe) coinFoe = null;                   // travolto dal masso: il gettone che aveva addosso è perso
            e.dead = true; e.flung = true; e.vy = 9f; e.vz = 7f; e.vx = e.x >= 0 ? 3f : -3f;
        }
    }

    private float rnd = 0.5f;

    private float rnd() { rnd = (rnd * 9301f + 0.49297f) % 1f; return rnd; }

    private void spawnDebris(float x, float y, float z, float size) {
        if (debris.size() > 160) debris.remove(0);
        float a = rnd() * 6.283f;
        debris.add(new float[] {x + (rnd() - 0.5f) * 0.7f, y, z + (rnd() - 0.5f) * 0.4f,
                (float) Math.cos(a) * (1.5f + 3f * rnd()), 3f + 5f * rnd(), 5f + 6f * rnd(), rnd() * 6.283f, (rnd() - 0.5f) * 14f, 2.2f + rnd(), size * (0.18f + 0.22f * rnd())});
    }

    /** Detriti: gravità, rimbalzo smorzato sul terreno, e svaniscono. */
    private void stepDebris(float dt) {
        shake = Math.max(0, shake - dt * 1.8f);
        for (int i = debris.size() - 1; i >= 0; i--) {
            float[] d = debris.get(i);
            d[8] -= dt;
            if (d[8] <= 0) { debris.remove(i); continue; }
            d[4] -= 25f * dt;
            d[0] += d[3] * dt; d[1] += d[4] * dt; d[2] += d[5] * dt; d[6] += d[7] * dt;
            int xi = Math.max(0, Math.min(W - 1, xi(d[0]))), zi = Math.max(0, Math.min(length - 1, zi(d[2])));
            float g = Math.abs(d[0]) < HALF ? Math.max(0, height[zi * W + xi]) : 0f;
            if (height[zi * W + xi] == PIT && Math.abs(d[0]) < HALF) g = -50f;
            if (d[1] < g + d[9] * 0.5f && d[4] < 0) { d[1] = g + d[9] * 0.5f; d[4] *= -0.35f; d[3] *= 0.6f; d[5] *= 0.6f; d[7] *= 0.6f; }
        }
    }

    /** Il robot riparte da più indietro: muri, colonne e pestelli davanti al masso tornano al loro posto. */
    private void unsmash() {
        int from = Float.isNaN(fireZ) ? 0 : (int) Math.floor(fireZ + BOULDER_FRONT) + 1;
        for (int z = Math.max(0, from); z < length; z++) for (int x = 0; x < W; x++) {
            int i = z * W + x;
            if (breakH[i] != 0) height[i] = breakH[i];
        }
        for (int c = smashedCrushers.size() - 1; c >= 0; c--) {
            float[] cr = smashedCrushers.get(c);
            if (cr[1] >= from) { crushers.add(cr); smashedCrushers.remove(c); }
        }
        smashedTo = Math.min(smashedTo, from);
        debris.clear();
    }

    private void stepFire(float dt) {
        if (!Float.isNaN(hiveZ) && hiveAt < 0 && pz >= hiveZ + 1.5f) {      // il nido cade: lo sciame esce e inizia l'inseguimento
            hiveAt = time;
            fireZ = hiveZ - 3f;
        }
        if (!Float.isNaN(fireZ)) {
            float speed = 0, gap = 1e9f;
            for (float[] z : fireZones) if (pz >= z[0]) { speed = z[1]; gap = z.length > 2 ? z[2] : 1e9f; }
            if (cineT >= 0) speed = 0;                                   // incagliato: non si muove più
            fireZ += speed * dt;
            if (gap < 1e8f && cineT < 0) fireZ = Math.max(fireZ, pz - gap);   // il fuoco non resta mai troppo indietro
            if (chase == 2 && !Float.isNaN(boulderStop) && fireZ >= boulderStop) {
                fireZ = boulderStop;
                if (cineT < 0) { cineT = 0; shake = 1.2f; for (int k = 0; k < 14; k++) spawnDebris((k % 5) - HALF + 0.5f, 1f + k * 0.3f, boulderStop + BOULDER_FRONT + 0.3f, 1.1f); }
            }
            if (cineT >= 0) { cineT += dt; if (cineLocked()) { joyX = 0; joyY = 0; jump = false; spin = false; } }
            if (chase == 2) smash(fireZ + BOULDER_FRONT);
            if (pz < fireZ + 0.2f) { die(); return; }
        }
        // rovi: il rovo punge dentro la sua casella (prima 0,62 m dal centro, più largo della casella: nelle corsie libere tra due
        // file di rovi bastava non essere perfettamente centrati per farsi pungere di continuo, senza capire da cosa)
        for (float[] t : thorns) {
            if (Math.abs(t[1] - pz) > 2f) continue;
            if (Math.abs(px - t[0]) < THORN_R && Math.abs(pz - t[1]) < THORN_R && py < topAt(t[0], t[1]) + 0.55f) hurtFrom(t[0], topAt(t[0], t[1]) + 0.15f, t[1]);
        }
        for (float[] j : jets) {
            if (Math.abs(j[1] - pz) > 3f) continue;
            if (jetPower(j, time) > 0.5f && Math.abs(px - j[0]) < 0.5f && Math.abs(pz - j[1]) < 0.5f && py < topAt(j[0], j[1]) + 2.4f) hurtFrom(j[0], py + 0.35f, j[1]);
        }
        for (float[] l : logs) {
            if (Math.abs(l[0] - pz) > 3f) continue;
            float[] lp = logPose(l, time);
            if (lp[4] > 0.5f && Math.abs(px - lp[0]) < 0.75f && Math.abs(pz - l[0]) < 0.65f && py < topAt(Math.max(-2.4f, Math.min(2.4f, lp[0])), l[0]) + 0.85f) hurtFrom(lp[0], py + 0.5f, l[0]);
        }
    }

    /** Verso dell'ultimo comando laterale (0 = nessuno): la calamita di corsia non tira mai dalla parte opposta. */
    private float lastSide;

    /** Durata della capriola con cui, nelle corse, si finisce sopra un gradino preso in pieno; vaultT = da quanto dura (-1 = niente capriola). */
    public static final float VAULT = 0.62f;
    public float vaultT = -1f;
    /** Le azioni della montagna (Alps): pannelli di ferri, cavi, pietre che cadono, palle di neve e crepacci che riempiono. */
    public final java.util.List<float[]> climbs = new java.util.ArrayList<float[]>(), cables = new java.util.ArrayList<float[]>(), holes = new java.util.ArrayList<float[]>(), stones = new java.util.ArrayList<float[]>(), balls = new java.util.ArrayList<float[]>(), fills = new java.util.ArrayList<float[]>();
    /** Casse libere, fuori dalle caselle della strada (Loose). */
    public final java.util.List<float[]> loose = new java.util.ArrayList<float[]>();
    void bounceOff() { vy = JUMP_V; bounceBoost = com.valeriodipaolo.platformgame.core.Fx.bounce3D(); onGround = false; coyote = jumpBuffer = 0; airJumps = com.valeriodipaolo.platformgame.core.Charge.doubles(charge) ? 1 : 0; fx(px, py, pz, FX_STOMP, py - 0.02f); }
    void looseGem(float x, float y, float z, float ground) { wrecks.add(new float[] {x, y, z, 0f, 0f, ground, (int) (x * 31 + z * 17)}); if (wrecks.size() > 8) wrecks.remove(0); gems++; score += 200; pops.add(new float[] {x, y + 0.3f, z, 0}); checkGem(); }
    /** Fenditure strette fra due pareti alte, dove si scende: {z0, z1, fondo, ciglio}. Lì la camera guarda dall'alto. */
    public final java.util.List<float[]> slots = new java.util.ArrayList<float[]>();
    public boolean grip;
    public int gripIdx, cable = -1, ballAt = -1, ballState, filled;
    public float gripCool, mantT, mantY, mantTop, mantZ, swing, ballX, ballY, ballZ, ballR, ballVx, ballVy, ballVz, ballT, ballRoll, ballTilt, fillT;
    private float vaultY, vaultZ, vaultTop, vaultEnd;

    /** Quanto è girato in avanti il robot durante la capriola (radianti). */
    public float vaultAngle() {
        if (vaultT < 0f) return 0f;
        float u = Math.max(0f, Math.min(1f, (vaultT / VAULT - 0.12f) / 0.82f));
        return 6.2832f * u * u * (3f - 2f * u);
    }

    /**
     * Nelle corse un gradino preso in pieno non ferma la corsa: il robot inciampa, perde un punto vita, rotola sopra lo spigolo e riparte dal
     * livello più alto. Se ha toccato solo lo spigolo di fianco, lo scansa. Falso = niente gradino davanti (o sta già cadendo troppo in basso).
     */
    private boolean vault(float nz) {
        float edge = (float) Math.floor(nz + R_WALL), end = edge + 0.8f, top = groundUnder(px, end, py + 7f);
        if (top != top || top < py + 0.05f) { float d = slide(px, nz, true, 1f); if (d == 0f) return false; px += d; pz = nz; return true; }
        float below = groundUnder(px, pz, py + 0.1f);
        if (!onGround && below != below && py < top - 1.4f) return false;
        hurtFrom(px, py + 0.4f, nz + 0.5f);
        if (state != PLAYING) return true;
        vaultT = 0f; vaultY = py; vaultZ = pz; vaultTop = top; vaultEnd = end; spinActive = false; onGround = false;
        return true;
    }

    private void stepVault(float dt) {
        vaultT += dt;
        float u = Math.min(1f, vaultT / VAULT), a = Math.min(1f, u / 0.5f), b = Math.max(0f, Math.min(1f, (u - 0.22f) / 0.78f)), oy = py;
        py = vaultY + (vaultTop - vaultY) * (float) Math.sin(1.5708f * a) + 0.85f * (float) Math.sin(3.1416f * Math.max(0f, (u - 0.12f) / 0.88f));
        pz = vaultZ + (vaultEnd - vaultZ) * b;
        vy = (py - oy) / Math.max(1e-3f, dt); vx = 0f; vz = cartSpeed(pz) * 0.5f; onGround = false; jumpBuffer = coyote = 0f; springBoost = bounceBoost = 0f;
        if (u < 1f) return;
        vaultT = -1f; py = groundY = vaultTop; vy = 0f; onGround = true; vz = cartSpeed(pz) * 0.75f;
        invuln = 0.7f;                                                      // poco: il gradino dopo, se lo si prende in pieno, costa di nuovo
        fx(px, py, pz, FX_STOMP, py);
    }

    private void stepPlayer(float dt) {
        if (vaultT >= 0f) { stepVault(dt); return; }
        if (alp > 0 && Alps.step(this, dt)) return;
        if (sinkIn > 0f) {                                       // la nuvola cede piano sotto i piedi: si vede perché si perde la vita
            sinkIn += dt; py -= 1.5f * dt; vx = vz = vy = 0f; onGround = spinActive = false;
            if (sinkIn > SINK_IN) { sinkIn = 0f; die(); }
            return;
        }
        spinLv = com.valeriodipaolo.platformgame.core.Charge.spin(charge, false); jumpLv = com.valeriodipaolo.platformgame.core.Charge.jump(charge, false);
        // giravolta: un tocco dura almeno SPIN_MIN, tenendo premuto continua fino a SPIN_MAX
        if (spinActive) {
            spinT += dt;
            spinAngle += SPIN_RATE * dt;
            if (spinT >= com.valeriodipaolo.platformgame.core.Charge.lasts(spinLv, SPIN_MAX) || (spinT >= SPIN_MIN && !spin)) {
                spinActive = false;
                spinCool = SPIN_COOLDOWN;
            }
        } else if (spinCool > 0) {
            spinCool -= dt;
        } else if (spin && !spinWas && !com.valeriodipaolo.platformgame.core.Charge.spins(charge) && !swim) {      // senza energia non c'è né giravolta né bottone: non succede niente
        } else if (spin && !spinWas) {
            spinActive = true;
            spinT = 0;
            spinAngle = 0;
        }

        // movimento: la velocità insegue quella chiesta dal joystick; in aria quasi altrettanto in fretta
        float max = spinActive ? MAX_SPEED * 1.2f : MAX_SPEED;
        boolean cart = inCart();
        boolean inQuick = onGround && quickAt(px, pz);
        if (swim) max = 3.7f;
        if (inQuick) max *= 0.38f;                         // sabbie mobili: si arranca
        boolean steering = joyX != 0 || joyY != 0;
        float tx = joyX * max, tz = joyY * max;
        if (cart) { tx = joyX * 6f; tz = cartSpeed(pz); steering = true; }     // il carrello va da solo: si sterza tra i binari
        boolean flung = springBoost > 0 && !onGround;            // lanciato dal fiore: tiene la spinta fino all'atterraggio, sterzando di poco
        if (flung) { tx = springDx + joyX * 6f; tz = springDz + joyY * 3f; steering = true; }
        float rate = onGround ? (steering ? ACCEL : FRICTION) : (steering ? AIR_ACCEL : AIR_FRICTION);
        float dx = tx - vx, dz = tz - vz;
        float dl = (float) Math.sqrt(dx * dx + dz * dz), stepV = rate * dt;
        if (dl <= stepV) { vx = tx; vz = tz; } else { vx += dx / dl * stepV; vz += dz / dl * stepV; }

        // calamita di corsia: a terra, senza comando laterale, il robot scivola piano al centro della sua corsia. Tutto il gioco
        // è fatto a caselle di un metro: così si atterra e si corre in mezzo alla corsia senza dover centrare col pollice.
        // È una spinta a parte (non tocca vx: il robot non si volta) e da fermo non riporta mai indietro: dopo un tocco leggero a
        // destra il robot tornava a sinistra girandosi, come se i comandi avessero un'inerzia al contrario
        float lanePull = 0f;
        if (joyX != 0) lastSide = Math.signum(joyX);
        boolean running = Math.abs(vz) > 2f && joyY != 0;
        if (running && joyX == 0 && Math.abs(vx) < 0.3f) lastSide = 0f;
        boolean pushedX = false;                                       // nastri di traverso e vento: la spinta laterale è il gioco, niente calamita
        if (belt != null) { int b = belt[Math.max(0, Math.min(length - 1, zi(pz))) * W + Math.max(0, Math.min(W - 1, xi(px)))]; pushedX = b == 1 || b == 2; }
        for (float[] wd : winds) if (pz >= wd[0] - 1f && pz < wd[1] + 1f) pushedX = true;
        if (onGround && joyX == 0 && Math.abs(vx) < 0.3f && !pushedX && !cart && !flung && sky == null && !spinActive && !open) {
            float cxL = (float) Math.floor(px + HALF) + 0.5f - HALF, d = cxL - px;
            int hc = cell(xi(px), zi(pz));                             // mai verso il centro di una casella vuota o di altra quota
            float maxPull = running ? 1.4f : 1.8f;
            if (Math.abs(d) > 0.01f && d * lastSide >= 0 && hc != PIT && hc < 90 && Math.abs(hc - py) < 0.3f) lanePull = Math.max(-maxPull, Math.min(maxPull, d * 8f));
        }

        // il robot si gira verso dove va, anche in aria
        float sp = (float) Math.sqrt(vx * vx + vz * vz);
        if (sp > 0.5f && (onGround || !flung && joyX != 0 || !flung && joyY != 0)) {
            float want = (float) Math.atan2(vx, vz) * (cart ? 0.35f : 1f), d = want - yaw;      // in carrello guarda avanti, si piega appena
            while (d > Math.PI) d -= 2 * Math.PI;
            while (d < -Math.PI) d += 2 * Math.PI;
            yaw += d * Math.min(1f, 16f * dt);
        }

        boolean press = jump && !jumpWas;
        jumpBuffer = press ? 0.2f : jumpBuffer - dt;
        coyote = onGround ? 0.14f : coyote - dt;
        if (onGround) airJumps = com.valeriodipaolo.platformgame.core.Charge.doubles(charge) ? 1 : 0;
        else if (!com.valeriodipaolo.platformgame.core.Charge.doubles(charge)) airJumps = 0;
        // un trampolino davanti: il carrello fa un saltello più corto e ci arriva sopra, non lo scavalca mai finendo in acqua
        float pad = wood && cart && springBoost <= 0 ? padAhead(9.5f) : 99f;
        if (swim) {                                       // a bracciate: il salto spinge in su, e con la testa fuori è il balzo che porta a riva
            Pool q = null; for (Pool p : pools) if (p.covers(pz)) q = p;
            if ((jumpBuffer > 0 || jump) && q.headOut(py)) { vy = JUMP_V * 0.98f; jumpBuffer = coyote = 0; airJumps = 0; onGround = false; }
        } else if (jumpBuffer > 0 && coyote > 0) {
            vy = inQuick ? JUMP_V * 0.72f : JUMP_V;
            if (pad < 99f) vy = Math.min(vy, 0.46f * GRAVITY_HOLD * Math.max(0f, pad - 0.2f) / cartSpeed(pz));
            jumpBuffer = coyote = 0;
            onGround = false;
        } else if (press && !onGround && airJumps > 0 && (jumpLv > 1 || vy > 0f) && pad > 90f && !(springBoost > 0 && vy > AIR_JUMP_V) && !(vy < 0 && py - footAt(px, pz, py) < 0.45f)) {
            // doppio salto: sempre, salendo o cadendo, anche dopo essere caduti da un bordo. Solo a un palmo da terra il tocco aspetta
            // l'atterraggio e diventa un salto pieno (jumpBuffer), invece di sprecare il doppio
            vy = AIR_JUMP_V;
            airJumps--;
            jumpBuffer = 0;
            djX = px; djY = py; djZ = pz;
            djTime = 0.3f;
        }

        if (swim) {
            float want = jump ? 3.6f : -1.9f;
            if (vy <= 4f) vy += Math.max(-(vy < want - 2f ? 40f : 9f) * dt, Math.min((vy < -3f ? 45f : 13f) * dt, want - vy)); else vy -= GRAVITY_HOLD * dt;
        } else if (spinActive && spinLv > 1 && !onGround && vy <= 0) {     // planata
            if (vy < -GLIDE_FALL) vy = Math.min(-GLIDE_FALL, vy + 40f * dt);
            else vy = Math.max(-GLIDE_FALL, vy - GRAVITY * dt);
        } else {
            vy = Math.max(-MAX_FALL * (fastFall ? 1.3f : 1f), vy - ((vy > 0 && (jump || springBoost > 0 || bounceBoost > 0)) ? GRAVITY_HOLD : GRAVITY * (fastFall && vy <= 0 ? FAST_FALL_G : 1f)) * dt);
        }

        // correnti ascensionali: dentro la colonna si sale, e il doppio salto torna sempre disponibile
        for (float[] d : drafts) {
            if (!inDraft(d, px, pz) || py > d[3] || py < -5.5f || onGround && Math.abs(px) <= HALF) continue;      // sul sentiero non strappa via: ci si salta dentro
            if (spinActive && py > -3.5f) vy = Math.max(-6.5f, vy - 90f * dt);            // con la giravolta si fende l'aria e si scende: così si sceglie la quota
            else vy = Math.min(9f, vy + 100f * dt);
            airJumps = 1; onGround = false;
        }

        // spinte esterne: il nastro sotto i piedi e le raffiche di vento
        float ex = 0, ez = 0;
        if (onGround && belt != null) {
            int bi = Math.max(0, Math.min(length - 1, zi(pz))) * W + Math.max(0, Math.min(W - 1, xi(px)));
            switch (belt[bi]) { case 1: ex = BELT_SIDE; break; case 2: ex = -BELT_SIDE; break; case 3: ez = BELT_SPEED; break; case 4: ez = -BELT_SPEED; break; default: break; }
        }
        float gp = windPush(pz, time); if (gustK > 1f && gp != 0f && sheltered(gp)) gp = 0f;
        ex += gp + lanePull + suckX;
        ez += suckZ;
        // spostamento: un asse alla volta, fermandosi contro blocchi e casse più alti dei piedi
        float nx = px + (vx + ex) * dt;
        if (cart && (!open || wood && onGround && Math.abs(px) <= CART_X + 0.02f) && Math.abs(nx) > CART_X) { nx = Math.signum(nx) * CART_X; vx = 0; }   // il carrello resta sui tre binari centrali
        if (!blocked(nx, pz, py)) px = nx;
        else if (Math.abs(vx) > 0.5f && !cart) { float d = slide(nx, pz, false, dt); if (d != 0) pz += d; else vx = 0; }
        else vx = 0;
        float nz = pz + (vz + ez) * dt;
        if (!cart) for (float[] c : carts) if (pz >= c[1]) cartWall = Math.max(cartWall, c[1]);
        if (nz < pz && nz < cartWall + 0.35f && pz >= cartWall) { nz = pz; vz = 0; }   // muro invisibile alle spalle
        if (!blocked(px, nz, py)) pz = nz;
        else if (cart && open && !wood && vault(nz)) { if (vaultT >= 0f || state != PLAYING) return; }
        else if (Math.abs(vz) > 0.5f && !cart) { float d = slide(px, nz, true, dt); if (d != 0) px += d; else vz = 0; }
        else vz = 0;

        if (crateN != null && vy > 0) headCrate(vy * dt);
        py += vy * dt;
        float g = footAt(px, pz, py);
        boolean wasGround = onGround;
        onGround = false;
        if (wasGround && vy <= 0 && py > g && py - g < (open && (Math.abs(px) > HALF || py != Math.round(py)) ? 0.28f : 0.12f)) py = g;     // in discesa sulla rampa i piedi restano attaccati
        float vyIn = vy;
        if (py <= g && vy <= 0 && py > g - 0.6f) {
            py = g;
            vy = 0;
            onGround = true;
        }
        if (open && !onGround) {
            float ox = px, oz = pz;
            expel(dt);
            if (Math.abs(px) > HALF) tumble(dt);
            if (rocky(px, pz)) { if (!rocky(px, oz)) pz = oz; else if (!rocky(ox, pz)) px = ox; else { px = ox; pz = oz; } }      // la spinta non lo infila sotto il sentiero
            keepOut(ox, oz, dt);
        }
        if (g > -500f) groundY = g;
        if (onGround && !cart) pocket(dt);
        if (open && onGround) for (Solid s : props.near(pz)) if (s.hot && s.top(px, pz, 0.1f) == py) hurtFrom(s.x, py - 0.4f, s.z);
        if (!spans.isEmpty()) stepSpans();
        if (!onGround && quick != null) sinkT = Math.max(0, sinkT - dt * 3f);
        if (springBoost > 0) springBoost -= dt;
        if (bounceBoost > 0) bounceBoost -= dt;
        if (onGround) {                                  // fiore a molla: rimbalzo alto
            if (crateKind != null && (crateN != null || g >= 1f && g < 1.5f)) landCrate(!wasGround, vyIn);
            if (quick != null) {
                if (quickAt(px, pz)) { if ((sinkT += dt) > SINK_TIME) { sinkT = 0; die(); return; } }
                else sinkT = Math.max(0, sinkT - dt * 3f);
            }
            if (raftIdx != null) {                           // salire su una zattera la fa affondare poco dopo
                int rc = raftIdx[Math.max(0, Math.min(length - 1, zi(pz))) * W + Math.max(0, Math.min(W - 1, xi(px)))];
                if (rc >= 0 && rafts.get(rc)[2] < 0) { float[] r0 = rafts.get(rc); r0[2] = time; if (r0.length > 4) for (float[] q : rafts) if (q.length > 4 && q[4] == r0[4]) q[2] = time; }      // la ninfea larga va giù tutta insieme
            }
            for (int i = 0; i < springs.size(); i++) {
                float[] sp2 = springs.get(i);
                if (Math.abs(sp2[1] - pz) > 0.8f || Math.abs(sp2[0] - px) > 0.62f || Math.abs(sp2[1] - pz) > 0.62f) continue;
                vy = SPRING_V;
                springDx = (float) Math.sin(yaw) * SPRING_H;              // il fiore lancia in avanti, verso dove guarda il robot
                springDz = (float) Math.cos(yaw) * SPRING_H;
                vx = springDx;
                vz = springDz;
                onGround = false;
                coyote = jumpBuffer = 0;
                airJumps = 1;
                springBoost = 1.2f;
                fx(px, py, pz, FX_STOMP, py);
                springIdx = i;
                springAt = time;
                break;
            }
        }
        if (onGround && sp > 0.3f) runPhase += sp * dt * 2.1f;

        if (onGround && (g == 0 || open || earthAt(xi(px), zi(pz)) && g == Math.round(g)) && (!open || Math.abs(px) < HALF - 0.2f && spanAt(xi(px), zi(pz)) == null)) updateCheckpoint();
        if (wood && alp == 0 && py < Wood.lake(this, pz) - 0.1f && vy < -3f && splash == null) splash = new float[] {px, pz, time};      // tonfo nel lago
        if (py < (alp > 0 ? Math.max(Wood.lake(this, pz) - 1.1f, -11f) : wood ? Wood.lake(this, pz) - 1.1f : -6f)) die();
        // caduto di fianco a una zona alta, dove non c'è modo di tornare sul sentiero: la nuvola non regge
        if (stranded != null && onGround && Math.abs(px) > HALF && state == PLAYING && stranded.stuck(px, pz, py)) { if ((strandT += dt) > 0.3f) { strandT = 0f; sinkIn = 0.001f; } } else strandT = 0f;
        if (splash != null && time - splash[2] > 1.2f) splash = null;
    }

    /** Troppo ripido per starci in piedi: la roccia lo respinge a valle mentre scende, fino a un ripiano o nelle nuvole. */
    private void tumble(float dt) {
        float y = flank.y(px, pz);
        if (py >= y || y < -14f || !flank.solid(px, pz)) return;
        float k = flank.slope(px, pz, grad);
        if (k < 0.2f) return;
        float push = Math.min(12f * dt, (y - py) / k), gx = grad[0] / k, gz = grad[1] / k;
        px -= gx * push; pz -= gz * push;
        float up = vx * gx + vz * gz;
        if (up > 0f) { vx -= gx * up; vz -= gz * up; }                 // la spinta contro la parete si perde
        vy = Math.max(vy, -9f);
    }

    /** Ultimo punto di prato sicuro: niente vuoto né ostacoli nelle caselle attorno. */
    private void updateCheckpoint() {
        if (pz < cpZ + 2f) return;
        if (slide != null && (slide.phase == Slide.TREMOR || slide.phase == Slide.IDLE && pz > slide.z0 - 1f)) return;
        int here = open || earth != null ? cell(xi(px), zi(pz)) : 0;            // in cielo anche i ripiani alti sono punti di ripartenza, se sono in piano
        if (here >= 90 || here == PIT || here != Math.round(py)) return;
        for (int cz = zi(pz) - 1; cz <= zi(pz) + 1; cz++) {
            for (int cx = xi(px) - 1; cx <= xi(px) + 1; cx++) {
                if (cx < 0 || cx >= W) continue;
                if (cell(cx, cz) != here || crateN != null && cz >= 0 && cz < length && crate[cz * W + cx]) return;      // le casse non sono terreno: si rompono
            }
        }
        for (float[] t : thorns) if (Math.abs(t[1] - pz) < 3.5f) return;
        for (float[] t : springs) if (Math.abs(t[1] - pz) < 2.5f) return;
        if (inCart()) {                                  // in carrello si riparte lanciati: davanti serve un bel tratto sgombro
            for (int cz = zi(pz) - 1; cz <= zi(pz) + 12 && cz < length; cz++) for (int cx = 0; cx < W; cx++) {
                if (cell(cx, cz) == PIT || (crate != null && crate[cz * W + cx])) return;
            }
            for (Enemy3 e : enemies) if (!e.dead && e.z > pz - 2f && e.z < pz + 14f) return;
            for (float[] l : logs) if (l[0] > pz - 2f && l[0] < pz + 14f) return;
            for (float[] j : jets) if (j[1] > pz - 2f && j[1] < pz + 14f) return;
            cpX = 0;
            cpZ = pz;
            return;
        }
        cpX = px;
        cpZ = pz;
        saveCrates();
    }

    public static final float ENEMY_R = 0.42f;

    /**
     * true se il nemico, spostato in (x, z), entrerebbe in un blocco, in una cassa o nel muro laterale, oppure (se cammina)
     * resterebbe senza terra sotto i piedi. Il corvo vola: lo ostacola solo ciò che è più alto della sua quota più bassa.
     */
    public boolean enemyBlocked(Enemy3 e, float x, float z) {
        float floor = Float.isNaN(e.floor) ? (e.type == Enemy3.ACORN ? e.baseY : e.y) : e.floor;
        float feet = e.type == Enemy3.CROW ? 1e9f : e.flies() ? e.baseY - 0.75f : floor;      // il corvo sale sopra le terrazze: lo ferma solo il muro
        for (int cz = zi(z - ENEMY_R); cz <= zi(z + ENEMY_R); cz++) {
            for (int cx = xi(x - ENEMY_R); cx <= xi(x + ENEMY_R); cx++) {
                int h = cell(cx, cz);
                if (h == 99) return true;
                if (h != PIT && h > feet + 0.05f) return true;
            }
        }
        if (!e.flies()) {                                   // tutto il corpo sul terreno, non solo il centro: niente zampe sospese sul vuoto
            for (int q = 0; q < 5; q++) {
                float qx = x + (q == 1 ? 0.3f : q == 2 ? -0.3f : 0f), qz = z + (q == 3 ? 0.3f : q == 4 ? -0.3f : 0f);
                int hc = cell(xi(qx), zi(qz));
                if (hc == PIT || hc < floor - 0.05f) return true;
            }
        }
        return false;
    }

    /** Tra il pinguino e il robot (lungo z) c'è terreno continuo e almeno un metro e mezzo di pista? */
    private boolean slideClear(Enemy3 e, float dzp) {
        float d = Math.signum(dzp), len = Math.abs(dzp);
        if (crated()) {                                      // lanciato, le casse le sfonda: contano solo il ghiaccio e il vuoto
            for (float s = 0.5f; s < Math.max(1.5f, len); s += 0.5f) {
                int cx = xi(e.x), cz = zi(e.z + d * s);
                if (cz < 0 || cz >= length || height[cz * W + cx] == PIT || Math.abs(height[cz * W + cx] - e.y) > 0.3f) return false;
            }
            return true;
        }
        if (enemyBlocked(e, e.x, e.z + d * 1.5f)) return false;
        for (float s = 0.5f; s < len; s += 0.5f) {
            int h = cell(xi(e.x), zi(e.z + d * s));
            if (h == PIT || h == 99 || Math.abs(h - e.y) > 0.3f) return false;
        }
        return true;
    }

    /** Fa avanzare solo i nemici (serve ai controlli automatici). */
    public void advanceEnemies(float dt) {
        stepEnemies(dt);
    }

    /** Quanto tirano i tornado in questo momento (m/s). */
    private float suckX, suckZ;
    /** Tornado: fin dove si sente, quanto tira al massimo, raggio della colonna che si porta via il robot. */
    static final float SUCK_R = 6.0f, SUCK = 4.6f, CORE = 0.95f;

    /**
     * Tornado: percorre il suo tratto serpeggiando, sale sopra gli ostacoli, non lo si può colpire. Aspira chi gli sta vicino (correndo
     * se ne esce sempre) e chi finisce nella colonna viene sollevato, fatto girare e scagliato indietro.
     */
    private void stepWhirl(Enemy3 e, float dt) {
        if (Float.isNaN(e.floor)) { e.floor = 0; e.t = Math.max(0f, topAt(e.x, e.z)); }
        float sd = steer(e, dt);
        if (e.alongZ) {
            e.z += sd * 1.55f * dt;
            e.x = e.x0 + 1.55f * (float) Math.sin(e.anim * 0.75f + e.z0);
            if (e.z > e.hi) e.dir = -1; else if (e.z < e.lo) e.dir = 1;
        } else {
            e.x += sd * 1.45f * dt;
            if (e.x > e.hi) e.dir = -1; else if (e.x < e.lo) e.dir = 1;
        }
        // segue la forma larga del terreno, non i singoli sassi: media di un ampio tratto, inseguita con dolcezza (il piede dell'imbuto affonda)
        float sum = 0f; int cnt = 0;
        for (int i = -3; i <= 3; i++) for (int k = -1; k <= 1; k++) { float g = topAt(k * 1.5f, e.z + i * 1.1f); if (g > -500f && g < 90f) { sum += Math.max(0f, g); cnt++; } }
        float gnd = cnt == 0 ? e.t : sum / cnt, o = 2.2f;
        e.vy += (o * o * (gnd - e.t) - 2f * o * e.vy) * dt;
        e.t += e.vy * dt;
        e.y = e.t;
        if (state != PLAYING || twist != null) return;
        float dx = e.x - px, dz = e.z - pz, d = (float) Math.sqrt(dx * dx + dz * dz);
        float gone = behind(e.z - pz);                                 // ormai alle spalle si è dissolto: non si vede e non tira
        if (gone <= 0f) return;
        float size = e.reach, R0 = SUCK_R * (0.35f + 0.65f * size);
        if (d > R0 || py > e.y + 7f || py < e.y - 2f) return;
        float k = 1f - d / R0, p = gone * SUCK * (0.4f + 0.6f * size) * k * (float) Math.sqrt(k) * (invuln > 0 ? 0.25f : 1f), l = Math.max(0.2f, d);
        suckX += p * (dx + 0.45f * dz) / l; suckZ += p * (dz - 0.45f * dx) / l;      // verso il centro, girandogli attorno
        if (d < CORE * (0.3f + 0.7f * size) && invuln <= 0) {
            hurtFrom(e.x, py + 0.6f, e.z);
            if (state == PLAYING) { twist = e; twistT = 0; twistA = (float) Math.atan2(-dz, -dx); onGround = false; spinActive = false; }
        }
    }

    /** Quanto resta di un tornado che sta a dz metri dal robot lungo il sentiero (negativo = alle spalle): 1 intero, 0 dissolto. */
    static float behind(float dz) { return Math.max(0f, Math.min(1f, (dz + 4.2f) / 2.6f)); }

    /** Il robot è dentro il tornado: gira, sale, e viene sputato indietro su terreno buono. */
    private void stepTwist(float dt) {
        Enemy3 e = twist;
        twistT += dt;
        invuln = Math.max(invuln, 0.2f);
        twistA -= dt * (7f + 7f * twistT);
        yaw += dt * 14f;
        float up = Math.max(0f, py - e.y) / e.reach, r = Math.min(0.4f + 4f * twistT, e.reach * (0.52f + 0.17f * up + 0.036f * up * up) + 0.35f);       // appena fuori dalla colonna: lo si vede girare
        px = e.x + r * (float) Math.cos(twistA); pz = e.z + r * (float) Math.sin(twistA);
        py += (1.5f + 4.2f * twistT) * dt * 1.25f;
        vx = vz = 0; vy = 0;
        if (twistT < 1.05f) return;
        int q = zi(e.z) - 4;
        while (q > 2 && !(cell(2, q) != PIT && cell(1, q) != PIT && cell(3, q) != PIT && cell(2, q) < 90)) q--;
        float t = 0.62f;
        springDx = Math.max(-8f, Math.min(8f, -px / t)); springDz = Math.max(-13f, Math.min(-2f, (q + 0.5f - pz) / t));
        vx = springDx; vz = springDz; vy = 3f;
        springBoost = 0.6f; airJumps = 1;
        invuln = Math.max(invuln, 2.2f);
        twist = null;
    }

    /**
     * Aquila: gira larga in quota sopra il suo tratto; quando il robot arriva gli si porta davanti, prende la mira e piomba in picchiata
     * lungo una curva che passa proprio dove sta lui, poi risale alle sue spalle e torna a girare. Vola sempre in avanti, inclinandosi
     * nelle virate; al passaggio più basso la si può colpire.
     */
    private void stepEagle(Enemy3 e, float dt) {
        e.t += dt;
        float dzp = pz - e.z0;
        if (Float.isNaN(e.floor)) { e.floor = 0; e.vx = 6f; e.vz = 0; e.vy = 0; e.y = e.baseY; }
        float ox = e.vx, oz = e.vz;
        if (e.mode == 2) {                                               // picchiata: parabola da S, per T (il robot), a X
            float s0 = e.t / DIVE, u = Math.min(1f, s0 < 0.25f ? 2f * s0 * s0 : s0 - 0.125f), dx = e.ex - e.sx, dz = e.ez - e.sz, l = Math.max(0.5f, (float) Math.sqrt(dx * dx + dz * dz));
            float xx = e.ex + Math.signum(e.x0) * 5f, xz = e.ez + dz / l * 9f, xy = e.ey + 6f;          // esce dalla parte aperta, da cui è venuta: mai contro la parete
            float cx = 2 * e.ex - (e.sx + xx) / 2, cy = 2 * e.ey - (e.sy + xy) / 2, cz = 2 * e.ez - (e.sz + xz) / 2, a = 1 - u;
            float x = a * a * e.sx + 2 * a * u * cx + u * u * xx, y = a * a * e.sy + 2 * a * u * cy + u * u * xy, z = a * a * e.sz + 2 * a * u * cz + u * u * xz;
            // quanto deve stare più in alto della parabola per scavalcare quello che c'è adesso e poco più avanti: cresce e cala con dolcezza
            float need = 0f;
            for (int i = 0; i <= 4; i++) {
                float v = Math.min(1f, u + i * 0.034f), b = 1 - v, x1 = b * b * e.sx + 2 * b * v * cx + v * v * xx, y1 = b * b * e.sy + 2 * b * v * cy + v * v * xy, z1 = b * b * e.sz + 2 * b * v * cz + v * v * xz;
                need = Math.max(need, (1f - 0.15f * i) * (clearance(x1, z1, v < 0.62f ? 0.25f : 0.9f) - y1));
            }
            float o = need > e.floor ? 14f : 5f;
            e.floor += (need - e.floor) * Math.min(1f, o * dt);
            y += e.floor;
            e.vx = (x - e.x) / dt; e.vy = (y - e.y) / dt; e.vz = (z - e.z) / dt;
            e.x = x; e.y = y; e.z = z;
            if (u >= 1f) { e.mode = 3; e.t = 0; e.floor = 0f; }
        } else {
            float tx, ty, tz, sp = 7f, turn = 2.0f;
            if (e.mode == 1) {                                           // si porta davanti al robot, alta, dalla parte in cui già sta
                tx = px + Math.signum(e.x0) * 2.6f; ty = Math.max(0f, groundY) + 5.2f; tz = pz + 10f; sp = 12f; turn = 4.5f;
                float d = Math.abs(tz - e.z) + Math.abs(tx - e.x);
                if (d < 3f || e.t > 1.5f) {
                    if (e.z > pz + 4f && e.y > py + 2.2f) {
                        if (e.hopT < HOVER) { e.hopT += dt; hover(e, dt); return; }      // si ferma a battere le ali sopra di lui: ecco, sta per scendere
                        e.hopT = 0f;
                        float lead = DIVE * 0.625f;
                        e.mode = 2; e.t = 0; e.floor = 0f;
                        e.sx = e.x; e.sy = e.y; e.sz = e.z;
                        e.ex = px + Math.max(-3f, Math.min(3f, vx)) * lead * 0.7f; e.ez = pz + Math.max(-2f, Math.min(7f, vz)) * lead * 0.9f;
                        float g = Math.abs(px) > HALF ? groundUnder(e.ex, e.ez, py + 1.2f) : topAt(Math.max(-HALF, Math.min(HALF, e.ex)), e.ez); if (g != g) g = -1000f;      // fuori strada si mira alla quota di lui, non a quella della strada
                        e.ey = (g < -500f ? py : Math.max(Math.abs(px) > HALF ? -9f : Math.max(0f, g), Math.max(g, py - 0.5f))) + 0.45f;
                        if (!Float.isNaN(e.ey) && blocked(e)) { e.mode = 3; e.t = 0; e.grace = 1.2f; }      // da qui non arriverebbe a toccarlo: meglio non provarci che passare a vuoto sopra la sua testa
                        return;
                    }
                    if (e.t > 2.6f) { e.mode = 3; e.t = 0; }
                }
            } else {
                // da lontano viene incontro al robot e gli gira davanti, dove la si vede; poi non lo lascia finché non ha superato il suo punto
                float cz = Math.min(flagZ - 17f, Math.max(e.z0 - 30f, Math.min(e.z0 + 4f, pz + 16f))), base = Math.max(0f, groundY), cx = over(-6f, cz) > base + 4f ? over(6f, cz) > base + 4f ? 0f : 3.5f : over(6f, cz) > base + 4f ? -3.5f : e.x0 * 0.45f, an = (float) Math.atan2(e.z - cz, e.x - cx) + 0.75f, r = 5.5f;
                tx = cx + r * (float) Math.cos(an); tz = cz + r * (float) Math.sin(an); ty = Math.max(0f, groundY) + 5.4f + 0.5f * (float) Math.sin(e.anim * 0.8f);
                if (Math.abs(e.z - cz) > 14f) sp = 11f;
                e.grace = e.z > pz + 4f && e.z < pz + 26f ? e.grace + dt : e.grace;
                if (e.mode == 3 && e.t > 1.3f) { e.mode = 0; e.t = 0; }
                if (e.mode == 0 && e.t > 0.5f && e.grace > 2.5f && dzp > -13f && dzp < 6f && pz < flagZ - 14f && state == PLAYING) { e.mode = 1; e.t = 0; e.hopT = 0f; }
            }
            float wall = -9f;                                         // guarda un secondo e mezzo avanti: la quota la decide il punto più alto della strada, non il sasso che ha sotto
            for (int i = 0; i <= 6; i++) wall = Math.max(wall, over(e.x + e.vx * 0.25f * i, e.z + e.vz * 0.25f * i) + 2.0f);
            e.floor += (wall - e.floor) * Math.min(1f, (wall > e.floor ? 6f : 0.7f) * dt);
            wall = e.floor;
            ty = Math.max(ty, wall);
            float dx = tx - e.x, dy = ty - e.y, dz = tz - e.z, l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
            if (wall > e.y) { dy *= 1f + 1.5f * Math.min(1f, (wall - e.y) / 1.5f); turn = Math.max(turn, 2f + 3f * Math.min(1f, (wall - e.y) / 1.5f)); }
            float k = Math.min(1f, turn * dt);
            e.vx += (dx / l * sp - e.vx) * k; e.vy += (dy / l * sp - e.vy) * k; e.vz += (dz / l * sp - e.vz) * k;
            e.x += e.vx * dt; e.y += e.vy * dt; e.z += e.vz * dt;
            float low = over(e.x, e.z) + 0.9f;
            if (e.y < low) { e.vy += (Math.min(9f, 2f + 5f * (low - e.y)) - e.vy) * Math.min(1f, 12f * dt); }
        }
        float hs = (float) Math.sqrt(e.vx * e.vx + e.vz * e.vz), was = (float) Math.atan2(ox, oz), is = (float) Math.atan2(e.vx, e.vz), dy = is - e.yaw;
        while (dy > Math.PI) dy -= 2 * Math.PI;
        while (dy < -Math.PI) dy += 2 * Math.PI;
        float k = Math.min(1f, 9f * dt);
        e.yaw += dy * k;
        float rate = is - was;
        while (rate > Math.PI) rate -= 2 * Math.PI;
        while (rate < -Math.PI) rate += 2 * Math.PI;
        e.bank += (Math.max(-1.1f, Math.min(1.1f, -rate / dt * 0.32f)) - e.bank) * Math.min(1f, 5f * dt);
        e.pitch += (Math.max(-0.8f, Math.min(1.0f, (float) Math.atan2(-e.vy, hs))) - e.pitch) * k;
        if (state == PLAYING && e.mode == 2) touch(e, true);
    }

    /** La picchiata appena decisa passerebbe troppo alta sopra il robot, per via di un gradino o di una parete lì accanto? */
    private boolean blocked(Enemy3 e) {
        float dx = e.ex - e.sx, dz = e.ez - e.sz, l = Math.max(0.5f, (float) Math.sqrt(dx * dx + dz * dz)), xx = e.ex + Math.signum(e.x0) * 5f, xz = e.ez + dz / l * 9f, xy = e.ey + 6f;
        float cx = 2 * e.ex - (e.sx + xx) / 2, cy = 2 * e.ey - (e.sy + xy) / 2, cz = 2 * e.ez - (e.sz + xz) / 2;
        float lift = 0f;                                      // la stessa picchiata di stepEagle, provata in anticipo
        for (float t = 0f; t < 1.2f * DIVE; t += 1f / 60f) {
            float s0 = t / DIVE, u = Math.min(1f, s0 < 0.25f ? 2f * s0 * s0 : s0 - 0.125f), need = 0f, a = 1 - u;
            for (int i = 0; i <= 4; i++) {
                float v = Math.min(1f, u + i * 0.034f), b = 1 - v, x1 = b * b * e.sx + 2 * b * v * cx + v * v * xx, y1 = b * b * e.sy + 2 * b * v * cy + v * v * xy, z1 = b * b * e.sz + 2 * b * v * cz + v * v * xz;
                need = Math.max(need, (1f - 0.15f * i) * (clearance(x1, z1, v < 0.62f ? 0.25f : 0.9f) - y1));
            }
            lift += (need - lift) * Math.min(1f, (need > lift ? 14f : 5f) / 60f);
            float x = a * a * e.sx + 2 * a * u * cx + u * u * xx - e.ex, y = a * a * e.sy + 2 * a * u * cy + u * u * xy + lift, z = a * a * e.sz + 2 * a * u * cz + u * u * xz - e.ez;
            if (Math.abs(x) < 0.68f && Math.abs(z) < 0.68f && y > py - 0.5f && y < py + PLAYER_H - 0.1f) return false;      // lo tocca (touch)
        }
        return true;
    }

    /** Quota minima per chi vola radente in (x, z): il punto più alto sotto le ali, più un margine. */
    private float clearance(float x, float z, float gap) {
        if (Math.abs(x) > HALF + 0.4f && Math.abs(px) <= HALF) return over(x, z) + gap;
        if (Math.abs(x) > HALF + 0.4f) {                                 // robot fuori strada: la superficie vera di isole e fianchi, non l'ingombro largo che serve a chi plana
            float best = -9f;
            for (int k = 0; k < 5; k++) { float qx = x + (k == 1 ? 0.6f : k == 2 ? -0.6f : 0f), qz = z + (k == 3 ? 0.6f : k == 4 ? -0.6f : 0f); if (Math.abs(qx) > HALF) best = Math.max(best, flank.y(qx, qz)); else { int h = cell(xi(qx), zi(qz)); if (h != PIT && h < 90) best = Math.max(best, h); } }
            for (Solid s : props.near(z)) { float t = s.top(x, z, 0.4f); if (t == t) best = Math.max(best, t); }
            return best + gap;
        }
        float m = -9f;
        for (int q = -1; q <= 1; q++) for (int r = -1; r <= 1; r++) { float g = topAt(Math.max(-HALF + 0.3f, Math.min(HALF - 0.3f, x + q * 0.7f)), z + r * 0.6f); if (g > -500f) m = Math.max(m, g + (q == 0 && r == 0 ? gap : Math.min(gap, 0.02f))); }
        return m;
    }

    /** Quanto resta ferma in aria prima della picchiata. */
    static final float HOVER = 0.75f;

    /** Frena, si impenna rivolta al robot e batte le ali sul posto. */
    private void hover(Enemy3 e, float dt) {
        float k = Math.min(1f, 6f * dt);
        e.vx += (px + Math.signum(e.x0) * 1.6f - e.x - e.vx) * k; e.vz += ((pz + 8.5f - e.z) * 1.5f - e.vz) * k; e.vy += ((Math.max(Math.max(0f, groundY) + 4.6f, over(e.x, e.z) + 1.6f) - e.y) * 2f - e.vy) * k;
        e.x += e.vx * dt; e.y += e.vy * dt; e.z += e.vz * dt;
        float d = (float) Math.atan2(px - e.x, pz - e.z) - e.yaw;
        while (d > Math.PI) d -= 2 * Math.PI;
        while (d < -Math.PI) d += 2 * Math.PI;
        e.yaw += d * k; e.bank -= e.bank * k; e.pitch += (-0.55f - e.pitch) * k;
    }

    /** La cosa più alta attorno a (x, z), per chi vola: caselle, fianchi della cresta, oggetti, isole sospese. */
    float over(float x, float z) {
        float best = z > flagZ - 3.5f ? 11f : -9f;                       // il tempio con il suo muro
        for (int k = 0; k < 5; k++) {
            float qx = x + (k == 1 ? 1.2f : k == 2 ? -1.2f : 0f), qz = z + (k == 3 ? 1.2f : k == 4 ? -1.2f : 0f);
            if (Math.abs(qx) > HALF) best = Math.max(best, flank.y(qx, qz));
            else { int h = cell(xi(qx), zi(qz)); if (h != PIT && h < 90) best = Math.max(best, h); }
        }
        for (Solid s : props.near(z)) { float t = s.top(x, z, 1.3f); if (t == t) best = Math.max(best, t); }
        for (float[] d : sights) if (d[0] == SkyDecor.ISLE && Math.abs(d[3] - z) < 1.2f * d[4] + 1.3f && Math.abs(d[1] - x) < 1.2f * d[4] + 1.3f) best = Math.max(best, d[2] + 0.75f * d[4] + 0.4f);
        return best;
    }

    /** Per i controlli: cima delle rocce-ascensore adesso, {x, y, z}. */
    /** Quanti massi viaggiano nel livello, e dove sarà l'i-esimo tra dt secondi: {x, quota della cima, z, grandezza}. Per gli strumenti di prova. */
    public int trips() { return props == null ? 0 : props.trips.size(); }
    public float[] tripAt(int i, float dt) { float[] d = props.trips.get(i).track, o = new float[4]; SkyProps.travel(d, time + dt, o); o[1] += SkyKit.TOP * d[4]; o[3] = d[4]; return o; }

    public List<float[]> liftTops() { List<float[]> l = new ArrayList<float[]>(); if (props != null) for (Solid s : props.lifts) l.add(new float[] {s.x, s.top(s.x, s.z, 0f), s.z}); return l; }

    /** Per i controlli: il punto è dentro la montagna o dentro un blocco? */
    public boolean inRock(float x, float y, float z) {
        if (Math.abs(x) > HALF) return y < flank.y(x, z) - 0.05f && flank.solid(x, z);
        if (spanAt(xi(x), zi(z)) != null) return false;                     // sotto le assi del ponte c'è aria
        int h = cell(xi(x), zi(z));
        return h != PIT && h < 90 && y < h - 0.05f;
    }

    /** Per i controlli: quel punto è dentro un oggetto, un'isola o una zolla? */
    public boolean inSolid(float x, float y, float z) {
        for (Solid s : props.near(z)) if (s.depth(x, z, y, y + 0.01f, 0f, dir) > 0f) return true;
        if (y < 0.1f) for (int i = 0; i < rafts.size(); i++) {
            float[] r = rafts.get(i);
            if (Math.abs(r[1] + 0.5f - z) < 1.4f && raftSink(r, time) <= 0f && (raftSides != null ? raftSides[i] : SkyProps.raft(this, r)).depth(x, z, y, y + 0.01f, 0f, dir) > 0f) return true;
        }
        return false;
    }

    /** Durata della picchiata dell'aquila: a metà passa dove ha mirato. */
    static final float DIVE = 1.35f;

    private void stepEnemies(float dt) {
        suckX = suckZ = 0f;
        for (Enemy3 e : enemies) {
            if (e.dead) continue;
            if (e.flatTime > 0) {
                e.flatTime -= dt;
                if (e.flatTime <= 0) e.dead = true;
                continue;
            }
            if (e.flung) {
                e.vy -= GRAVITY * dt;
                e.x += e.vx * dt;
                e.y += e.vy * dt;
                e.z += e.vz * dt;
                e.anim += dt * 3;
                if (e.y < -6) e.dead = true;
                continue;
            }
            if (Math.abs(e.z - pz) > (e.type == Enemy3.EAGLE ? 95 : 45)) continue;
            e.anim += dt;
            if (e.type == Enemy3.EAGLE) { stepEagle(e, dt); continue; }
            if (e.type == Enemy3.ANGEL) { stepAngel(e, dt); continue; }
            if (e.type == Enemy3.BELL) { stepBell(e, dt); continue; }
            if (e.type == Enemy3.WHIRL && open) { stepWhirl(e, dt); continue; }
            float speed = e.type == Enemy3.HOG ? ENEMY_SPEED * 0.8f : e.type == Enemy3.CROW ? ENEMY_SPEED * 2.7f : e.type == Enemy3.WHIRL ? ENEMY_SPEED * 1.7f
                    : e.type == Enemy3.STORM ? ENEMY_SPEED * 0.7f : e.type == Enemy3.SNAIL ? (e.mode == 1 ? 0f : ENEMY_SPEED * (e.mode == 2 ? 0.65f : 0.4f)) : e.type == Enemy3.PENGUIN ? (e.alongZ ? ENEMY_SPEED * 0.6f : ENEMY_SPEED * 2.3f)
                    : e.type == Enemy3.SALAMANDER ? (e.mode == 0 ? ENEMY_SPEED * 0.8f : 0f) : e.skin == Enemy3.SKIN_CRAB ? ENEMY_SPEED * 1.8f : ENEMY_SPEED;
            if (e.type >= Enemy3.MOLE && stepNew3(e, dt)) continue;
            if (e.type == Enemy3.ACORN && e.skin == 0) {        // scoiattolo dal vero: una raffica di balzi bassi e svelti, poi si ferma ritto a guardarsi intorno
                e.hopT += dt;
                float t = e.hopT % Enemy3.SQ_CYCLE;
                if (t < Enemy3.SQ_RUN) {
                    float u = (t % 0.3f) / 0.3f;
                    e.y = e.baseY + 0.28f * 4f * u * (1f - u);
                    speed = ENEMY_SPEED * 1.7f;
                } else {
                    e.y = e.baseY;
                    speed = 0;
                }
            } else if (e.type == Enemy3.ACORN) {                // rana, cavalletta, lepre, brace: aspettano ferme, poi balzano in avanti
                e.hopT += dt;
                float t = e.hopT % 0.85f;                       // balzi ravvicinati e rapidi
                if (t < 0.25f) {
                    e.y = e.baseY;
                    speed = 0;
                } else {
                    float u = (t - 0.25f) / 0.6f;
                    e.y = e.baseY + 1.5f * 4f * u * (1f - u);
                    speed = ENEMY_SPEED * 2.1f;
                }
            } else if (e.type == Enemy3.CROW) {
                // vola bassa rispetto a ciò che ha sotto: segue il profilo del terreno (anche le terrazze davanti a sé) senza attraversarlo
                float ax = e.alongZ ? e.x : e.x + e.dir * 2.0f, az = e.alongZ ? e.z + e.dir * 2.0f : e.z;   // guarda avanti: comincia a salire prima del gradino
                float gnd = Math.max(topAt(e.x, e.z), topAt(Math.max(-HALF, Math.min(HALF, ax)), az));
                for (int q = 0; q < 4; q++) {                                 // tutto il corpo, non solo il centro: niente ali dentro un gradino accanto
                    float qx = e.x + (q == 0 ? 0.5f : q == 1 ? -0.5f : 0f), qz = e.z + (q == 2 ? 0.5f : q == 3 ? -0.5f : 0f);
                    gnd = Math.max(gnd, topAt(Math.max(-HALF, Math.min(HALF, qx)), qz));
                }
                // sopra il vuoto non c'è terreno da seguire: tiene la quota che aveva (prima scendeva al livello zero e, accanto a
                // un ponte rialzato, passava sotto il robot)
                boolean overVoid = gnd <= PIT + 1;
                if (Float.isNaN(e.floor)) e.t = overVoid ? 0f : Math.max(0f, gnd);
                if (overVoid) gnd = e.t;
                gnd = Math.max(0f, gnd);
                // sale e scende con una virata (prima saliva di colpo: sopra un muro sembrava teletrasportarsi)
                e.t = gnd > e.t ? Math.min(gnd, e.t + 6f * dt) : Math.max(gnd, e.t - 3f * dt);
                // sale e scende in picchiata fino all'altezza del robot (e poco sopra la sua testa), poi risale
                float mid = Math.max(1.0f, Math.min(e.baseY, 1.7f) * 0.65f), amp = mid - 0.55f;   // nel punto più basso il corpo resta sopra il terreno
                // la quota dipende da dove si trova nel suo giro, come nel 2D: alto agli estremi, dove si volta, e in picchiata nel mezzo
                float at = e.alongZ ? e.z : e.x, span = e.hi - e.lo;
                if (span < 1.5f) e.y = e.t + mid + amp * (float) Math.sin(e.anim * 2.7f);
                else e.y = e.t + mid + amp * (float) Math.cos(6.28319f * Math.max(1, Math.round(span / 5.6f)) * Math.max(0f, Math.min(1f, (at - e.lo) / span)));
            } else if (e.type == Enemy3.STORM) {                // la nuvola vaga lenta, poi si ferma, si carica e scaglia un fulmine verso il basso
                e.hopT += dt;
                e.y = e.baseY + 0.2f * (float) Math.sin(e.anim * 1.8f);
                int ph = Enemy3.stormPhase(e.hopT);
                if (ph != 0) speed = 0;
                if (ph == 2 && e.mode != 2 && Math.abs(e.z - pz) < 16f) shake = Math.max(shake, 0.22f * (1f - Math.abs(e.z - pz) / 22f));
                e.mode = ph;
            }
            if (Float.isNaN(e.floor)) e.floor = e.type == Enemy3.ACORN ? e.baseY : e.y;
            float nx = e.x, nz = e.z, sd = steer(e, dt);
            if (e.alongZ) nz += sd * speed * dt; else nx += sd * speed * dt;
            if (enemyBlocked(e, nx, nz)) {
                if (Math.signum(sd) == Math.signum(e.dir)) e.dir = -e.dir;   // un blocco, una cassa, un muro o il bordo di un burrone: si ferma e si gira
                e.sdir = 0;
            } else {
                e.x = nx;
                e.z = nz;
            }
            if (e.alongZ) {
                if (e.z > e.hi) { e.z = e.hi; e.dir = -1; } else if (e.z < e.lo) { e.z = e.lo; e.dir = 1; }
            } else {
                if (e.x > e.hi) { e.x = e.hi; e.dir = -1; } else if (e.x < e.lo) { e.x = e.lo; e.dir = 1; }
            }
            if (state != PLAYING) continue;
            if (e.type == Enemy3.STORM) {                         // la nuvola è vapore: non la si colpisce e non ferisce; il fulmine sì, e lo scoppio a terra
                float c = e.hopT % Enemy3.STORM_CYCLE - Enemy3.STORM_HIT;
                float dx = e.x - px, dz = e.z - pz;
                if (c >= 0f && c < 0.35f && dx * dx + dz * dz < Enemy3.BLAST_R * Enemy3.BLAST_R && py < e.y) hurtFrom(px, py + 3f, pz);
                continue;
            }
            boolean snail = e.type == Enemy3.SNAIL;
            if (e.grace > 0) e.grace -= dt;
            if (e.dudT > 0) e.dudT -= dt;
            if (e.hitT > 0) e.hitT -= dt;
            float ax = Math.abs(e.x - px), az = Math.abs(e.z - pz);
            boolean big = e.skin == Enemy3.SKIN_TORTOISE;                // la tartaruga è grossa: più alta, e più facile da prendere dall'alto
            float tall = big ? 0.9f : e.type == Enemy3.PENGUIN || e.skin == Enemy3.SKIN_PENGUIN ? 0.95f : e.skin == Enemy3.SKIN_ICE || e.skin == Enemy3.SKIN_HARE ? 0.75f : 0.6f;      // le bestie grandi si toccano da più in alto
            boolean vertical = py < e.y + tall && py + PLAYER_H > e.y;
            boolean spinNear = spinActive && !unbeatable(e) && ax < 0.75f + SPIN_REACH && az < 0.75f + SPIN_REACH && vertical;
            if (spinNear && snail && e.mode == 0 && !(vy < 0 && py > e.y + 0.25f)) {      // la giravolta contro il guscio non fa male né a lei né al robot
                if (e.dudT <= 0) {                                    // e lo fa vedere: colpo a vuoto, il robot rimbalza indietro dal guscio
                    float dx = px - e.x, dz = pz - e.z, l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz));
                    fx(e.x + dx / l * 0.55f, Math.max(e.y, py) + 0.55f, e.z + dz / l * 0.55f, FX_DUD, py);
                    vx = dx / l * 6.5f; vz = dz / l * 6.5f;
                    if (onGround) { vy = 4f; onGround = false; }
                    e.dudT = 0.6f;
                }
                continue;
            }
            if (snail && e.mode == 1 && !spinNear) {              // chiusa nel guscio è innocua, ma ci si può rimbalzare sopra quante volte si vuole
                float reach = big ? 1.0f : 0.75f;
                if (ax < reach && az < reach && vertical && vy < 0 && py > e.y + (big ? 0.4f : 0.25f)) {
                    e.t = 4f; e.hitT = 0.7f;                         // resta chiusa ancora un po', e lo si vede (l'effetto del colpo sul guscio)
                    if (!big) fx(e.x, py, e.z, FX_STOMP, e.y);
                    vy = JUMP_V; bounceBoost = com.valeriodipaolo.platformgame.core.Fx.bounce3D();
                    airJumps = 1;
                }
                continue;
            }
            if (spinNear && !(snail && e.mode == 0)) {   // la lumaca col guscio è invulnerabile; chiusa nel guscio la giravolta la uccide
                if (e.grace > 0) continue;
                e.flung = true;                       // la giravolta lo fa volare via
                fx(e.x, Math.max(e.y, py) + 0.7f, e.z, FX_SPIN, py);
                float l = Math.max(0.01f, (float) Math.sqrt((e.x - px) * (e.x - px) + (e.z - pz) * (e.z - pz)));
                e.vx = (e.x - px) / l * 6f;
                e.vz = (e.z - pz) / l * 6f + 3f;
                e.vy = 8f;
                score += 100;
            } else if (big && ax < 1.0f && az < 1.0f && vertical && vy < 0 && py > e.y + 0.4f && stompable3(e)) {
                if (e.mode < 2) { e.mode = 1; e.t = 4f; e.hitT = 0.7f; } else { e.flatTime = 0.45f; fx(e.x, py, e.z, FX_STOMP, e.y); }   // sul guscio grande si atterra anche di striscio
                vy = JUMP_V; bounceBoost = com.valeriodipaolo.platformgame.core.Fx.bounce3D();
                airJumps = 1;
            } else if (ax < (big ? 0.85f : 0.75f) && az < (big ? 0.85f : 0.75f) && vertical) {
                if (stompable3(e) && vy < 0 && py > e.y + 0.25f) {     // schiacciato dall'alto (il riccio punge)
                    if (snail && e.mode < 2) { e.mode = 1; e.t = 4f; e.hitT = 0.7f; } else e.flatTime = 0.45f;
                    if (!big) fx(e.x, py, e.z, FX_STOMP, e.y);       // la tartaruga ha già il suo effetto
                    vy = JUMP_V; bounceBoost = com.valeriodipaolo.platformgame.core.Fx.bounce3D();                               // rimbalzo come un salto singolo (più alto tenendo premuto)
                    airJumps = 1;
                    score += snail && e.mode == 1 ? 0 : 100;
                } else if (!(snail && e.grace > 0)) {
                    hurtFrom(e.x, e.y + 0.4f, e.z);
                }
            } else if (e.type == Enemy3.SALAMANDER && e.mode == 2 && flameHits(e)) {
                hurtFrom(e.x, py + 0.6f, e.z);           // il getto di fuoco davanti alla salamandra
            }
        }
    }

    /** Lista dei proiettili (palle di neve): {x, y, z, vx, vy, vz}. */
    public final List<float[]> shots = new ArrayList<float[]>();

    /** Stelle cadenti e soli: non li batte niente, si schivano e basta (lo stesso nel 2D). */
    static boolean unbeatable(Enemy3 e) { return e.type == Enemy3.STAR || e.type == Enemy3.SUNNY; }

    private boolean stompable3(Enemy3 e) {
        switch (e.type) {
            case Enemy3.HOG: case Enemy3.WHIRL: case Enemy3.CHESTNUT: case Enemy3.LAPILLO: case Enemy3.STAR: case Enemy3.SUNNY: return false;
            case Enemy3.PLANT: return e.mode != 2;
            case Enemy3.SNAIL: return true;
            default: return true;
        }
    }

    /** true se il getto di fuoco della salamandra (due caselle davanti al muso) tocca il giocatore. */
    public boolean flameHits(Enemy3 e) {
        float fx = e.alongZ ? 0 : e.dir, fz = e.alongZ ? e.dir : 0;
        float cx = e.x + fx * 1.2f, cz = e.z + fz * 1.2f;
        return Math.abs(px - cx) < (fx != 0 ? 1.15f : 0.6f) && Math.abs(pz - cz) < (fz != 0 ? 1.15f : 0.6f) && py < e.y + 1.0f && py + PLAYER_H > e.y;
    }

    /** Nemico innocuo al contatto: si può schiacciare o far volare con la giravolta, ma toccarlo non ferisce. */
    private void touchSoft(Enemy3 e) {
        float ax = Math.abs(e.x - px), az = Math.abs(e.z - pz);
        boolean vertical = py < e.y + 1.5f && py + PLAYER_H > e.y;
        if (spinActive && !unbeatable(e) && ax < 0.75f + SPIN_REACH && az < 0.75f + SPIN_REACH && vertical) {
            e.flung = true;
            fx(e.x, Math.max(e.y, py) + 0.7f, e.z, FX_SPIN, py);
            float l = Math.max(0.01f, (float) Math.sqrt((e.x - px) * (e.x - px) + (e.z - pz) * (e.z - pz)));
            e.vx = (e.x - px) / l * 6f;
            e.vz = (e.z - pz) / l * 6f + 3f;
            e.vy = 8f;
            score += 100;
        } else if (ax < 0.7f && az < 0.7f && vy < 0 && py > e.y + 1.2f && py < e.y + 1.9f) {
            e.flatTime = 0.45f;
            fx(e.x, py, e.z, FX_STOMP, e.y);
            vy = JUMP_V; bounceBoost = com.valeriodipaolo.platformgame.core.Fx.bounce3D();                               // rimbalzo come un salto singolo (più alto tenendo premuto)
            airJumps = 1;
            score += 100;
        }
    }

    private void touch(Enemy3 e, boolean stompable) {
        float ax = Math.abs(e.x - px), az = Math.abs(e.z - pz);
        boolean vertical = py < e.y + 0.6f && py + PLAYER_H > e.y;
        if (spinActive && !unbeatable(e) && ax < 0.75f + SPIN_REACH && az < 0.75f + SPIN_REACH && vertical) {
            e.flung = true;
            fx(e.x, Math.max(e.y, py) + 0.7f, e.z, FX_SPIN, py);
            float l = Math.max(0.01f, (float) Math.sqrt((e.x - px) * (e.x - px) + (e.z - pz) * (e.z - pz)));
            e.vx = (e.x - px) / l * 6f;
            e.vz = (e.z - pz) / l * 6f + 3f;
            e.vy = 8f;
            score += 100;
        } else if (ax < 0.75f && az < 0.75f && vertical) {
            if (stompable && vy < 0 && py > e.y + 0.25f) {
                e.flatTime = 0.45f;
                fx(e.x, py, e.z, FX_STOMP, e.y);
                vy = JUMP_V; bounceBoost = com.valeriodipaolo.platformgame.core.Fx.bounce3D();                               // rimbalzo come un salto singolo (più alto tenendo premuto)
                airJumps = 1;
                score += 100;
            } else {
                hurtFrom(e.x, e.y + 0.4f, e.z);
            }
        }
    }

    /**
     * Comportamento dei nemici nuovi. Restituisce true se il nemico si muove da sé e il passo generico va saltato; i camminatori
     * (lumaca, pinguino, salamandra) restituiscono false e usano il pattugliamento comune.
     */
    /** Terreno su cui si schianta una meteora: il corridoio, o la spalla della cresta accanto; -999 = sotto c'è il vuoto. */
    float starFloor(float x, float z) {
        float ax = Math.abs(x);
        if (ax <= HALF) { float g = topAt(x, z); return g < -500f ? -999f : g; }
        int xi = x < 0 ? 0 : W - 1, zi = (int) Math.floor(z);
        for (int q = zi - 2; q <= zi + 2; q++) if (cell(xi, q) == PIT) return -999f;
        return ax < HALF + 1.2f ? 0f : -0.9f * (ax - HALF - 1.2f);
    }

    /** Quota della superficie nel punto (x, z), non più alta di max; NaN sul vuoto. Per ciò che si stende a terra: ombre, crateri, bruciature. */
    public float groundUnder(float x, float z, float max) {
        float best = Float.NaN;
        int cx = xi(x), cz = zi(z);
        if (cx >= 0 && cx < W && cz >= 0) {
            int h = cell(cx, cz);
            if (h != PIT && h < 90 && !(open && gone(cx, cz, z))) { float y = surface(cx, cz, z); if (y <= max) best = y; }
        } else if (flank != null && z > 0f) {
            float y = flank.y(x, z);
            if (y > -5f && y <= max && flank.solid(x, z)) best = y;
        } else if (flank == null) best = 0f;
        if (props != null) for (Solid s : props.near(z)) { float y = s.top(x, z, 0f); if (y == y && y <= max && !(best >= y)) best = y; }
        return best;
    }

    /** Come topAt, ma non più in alto di max: per la camera un'isola che sta sopra la testa del robot non è terreno. */
    public float topBelow(float x, float z, float max) {
        if (!open || Math.abs(x) <= HALF) return topAt(x, z);               // sul sentiero non ci sono isole sospese: vale la casella
        float y = groundUnder(x, z, max);
        return y != y ? -1000f : y;
    }

    /** Un'isola tocca il punto, allargata di grow? Colonne, massi e muretti non contano: coprono poco e per un attimo. */
    boolean touches(float x, float y, float z, float grow) {
        for (Solid s : props.near(z)) if (s.kind == Solid.ISLE && s.depth(x, z, y - grow, y + grow, grow, dir) > 0f) return true;
        return false;
    }

    /** Dentro la corrente ascensionale d = {x, z, mezza larghezza, cima, mezza lunghezza}? */
    public static boolean inDraft(float[] d, float x, float z) { float a = (x - d[0]) / d[2], b = (z - d[1]) / d[4]; return a * a * a * a + b * b * b * b < 1f; }

    /** È in piano attorno a (x, z)? */
    private boolean level(float x, float z) {
        float c = groundUnder(x, z, 1e6f);
        if (c != c) return false;
        for (int i = 0; i < 12; i++) { float a = i * 0.5236f, r = i % 2 == 0 ? 1.15f : 0.7f, y = groundUnder(x + r * (float) Math.cos(a), z + r * (float) Math.sin(a), 1e6f); if (y != y || Math.abs(y - c) > 0.12f) return false; }
        return true;
    }

    /** Le meteore cadono dove c'è un pezzo di terreno in piano: il cratere non si spezza sui gradini. Le sposta di poco, dritte com'erano. */
    private void flatSpots() {
        float[] o = new float[3];
        for (Enemy3 e : enemies) {
            if (e.type != Enemy3.STAR || !starSpot(e, o) || Math.abs(o[0]) < HALF && level(o[0], e.z0)) continue;
            float bx = e.x0, bz = e.z0, hx = o[0], best = 1e9f, fx = bx, fz = bz;
            for (float dz = -4.5f; dz <= 4.51f; dz += 0.5f) for (float x = -1.5f; x <= 1.51f; x += 0.5f) {
                float cost = Math.abs(dz) + 0.5f * Math.abs(x - hx);
                if (cost >= best || !level(x, bz + dz)) continue;
                boolean near = false;
                for (Enemy3 q : enemies) if (q != e && q.type == Enemy3.STAR && Math.abs(q.z0 - bz - dz) < 2.2f) near = true;
                if (near) continue;
                float vx = e.lo != 0 ? e.lo : 3.2f, vy = e.hi != 0 ? e.hi : -4.6f;
                best = cost; fz = bz + dz; fx = x - vx * (e.y0 - groundUnder(x, fz, 1e6f) - 0.15f) / -vy;
            }
            e.x = e.x0 = fx; e.z = e.z0 = fz;
        }
    }

    /** Le meteore partono da così in alto che non si vedono comparire: stesso cratere, discesa più ripida e veloce. */
    private void fromHigh() {
        float[] o = new float[3], p = new float[3];
        for (Enemy3 e : enemies) {
            if (e.type != Enemy3.STAR || !starSpot(e, o)) continue;
            float x0 = e.x0, y0 = e.y0, lo = e.lo, hi = e.hi, up = 27f + 6f * Scene3D.hash(Math.round(e.z0 * 2f), 3, 402), vy = -9.5f, sg = lo > 0 ? 1f : lo < 0 ? -1f : x0 > 0 ? -1f : 1f;
            boolean ok = false;
            for (float k = 0.46f; k > 0.02f && !ok; k -= 0.08f) {                    // se per strada c'è una parete o un'isola, più dritta
                e.hi = vy; e.lo = sg * k * -vy; e.y0 = o[1] + 0.15f + up; e.x0 = o[0] - e.lo * up / -vy;
                ok = starSpot(e, p) && Math.abs(p[0] - o[0]) < 0.12f;
                for (float t = 0.1f; ok && t < 0.9f; t += 0.02f) { float x = e.x0 + (o[0] - e.x0) * t, y = e.y0 + (o[1] - e.y0) * t; if (over(x, e.z0) + 0.3f > y) ok = false; }
            }
            if (!ok) { e.x0 = x0; e.y0 = y0; e.lo = lo; e.hi = hi; }
            e.x = e.x0; e.y = e.y0;
            e.y += e.hi * 3f * Scene3D.hash(Math.round(e.z0 * 2f), 4, 402); e.x += (e.y - e.y0) / e.hi * e.lo;      // non cadono tutte insieme
            if (e.y < o[1] + 1f) { e.x = e.x0; e.y = e.y0; }
        }
    }

    /** Il punto fisso in cui cade ogni volta quella meteora: out = {x, quota, secondi di volo}; false se finisce nel vuoto. */
    public boolean starSpot(Enemy3 e, float[] out) {
        float vx = e.lo != 0 ? e.lo : 3.2f, vy = e.hi != 0 ? e.hi : -4.6f;
        for (float t = 0; t < 5f; t += 0.02f) {
            float x = e.x0 + vx * t, y = e.y0 + vy * t;
            if (y < -4f) return false;
            float g = starFloor(x, e.z0);
            if (y <= g + 0.15f) { out[0] = x; out[1] = g; out[2] = t; return true; }
        }
        return false;
    }

    /** Dove e fra quanto si schianterà la meteora: out = {x, secondi}; false se finisce nel vuoto. */
    public boolean starHit(Enemy3 e, float[] out) {
        float vx = e.lo != 0 ? e.lo : 3.2f, vy = e.hi != 0 ? e.hi : -4.6f;
        for (float t = 0; t < 4f; t += 0.04f) {
            float x = e.x + vx * t, y = e.y + vy * t;
            if (y < -4f) return false;
            float g = starFloor(x, e.z);
            if (y <= g + 0.15f) { out[0] = x; out[1] = t; return Math.abs(x) < HALF + 1.5f; }
        }
        return false;
    }

    /** Quanto stanno alti i temporali sopra il terreno, nei livelli del cielo. */
    static final float STORM_H = 6.5f;

    /** Pianta carnivora: distanza a cui scatta e lunghezza massima del morso. */
    static final float PLANT_RANGE = 2.6f, PLANT_REACH = 1.9f;

    /** C'è un blocco più alto di y sulla linea tra (x0, z0) e (x1, z1)? (un muro tra un nemico e il robot: niente morsi attraverso) */
    boolean wallBetween(float x0, float z0, float x1, float z1, float y) {
        int n = 1 + (int) (Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0)) / 0.25f);
        for (int i = 1; i < n; i++) {
            float t = i / (float) n, x = x0 + (x1 - x0) * t, z = z0 + (z1 - z0) * t;
            int h = cell(xi(x), zi(z));
            if (h != PIT && h > y) return true;
        }
        return false;
    }

    /** Ruota l'angolo a verso b di al più step radianti. */
    /** Tempo che un nemico impiega a girarsi da tutta velocità in un verso a tutta velocità nell'altro. */
    static final float TURN_TIME = 0.5f;

    /** Direzione morbida del nemico: insegue dir, così rallenta, si ferma e riparte nell'altro verso. */
    static float steer(Enemy3 e, float dt) {
        if (Float.isNaN(e.sdir)) e.sdir = e.dir;
        float step = 2f / TURN_TIME * dt;
        e.sdir += Math.max(-step, Math.min(step, e.dir - e.sdir));
        return e.sdir;
    }

    static float turnTo(float a, float b, float step) {
        float d = b - a;
        while (d > Math.PI) d -= 2 * Math.PI;
        while (d < -Math.PI) d += 2 * Math.PI;
        return a + Math.max(-step, Math.min(step, d));
    }

    private boolean stepNew3(Enemy3 e, float dt) {
        e.t += dt;
        float dxp = px - e.x, dzp = pz - e.z;
        float floorY = Float.isNaN(e.floor) ? e.y : e.floor;
        switch (e.type) {
            case Enemy3.CHESTNUT: {                            // riccio di castagno appeso a un ramo: quando passi sotto trema, cade e scoppia
                if (Float.isNaN(e.floor)) { e.floor = Math.max(0, topAt(e.x, e.z)); e.y0 = e.y; }
                boolean burr = e.skin == 0;                    // il masso (miniera) invece rotola come prima
                if (e.mode == 0) {
                    e.y = e.y0;
                    if (burr ? (dzp > -4.2f && dzp < 0.8f && Math.abs(dxp) < 2.6f) : (Math.abs(dzp) < 4.2f && dzp > -1f && Math.abs(dxp) < 2.2f)) { e.mode = 1; e.t = 0; }
                } else if (e.mode == 1) {
                    if (e.t > (burr ? 0.3f : 0.45f)) { e.mode = 2; e.vy = 0; }
                } else if (e.mode == 2) {
                    e.vy -= GRAVITY * (burr ? 1f : 0.8f) * dt;
                    e.y += e.vy * dt;
                    if (e.y <= e.floor + 0.3f) {
                        e.y = e.floor + 0.3f;
                        if (burr) {                            // a terra scoppia: chi è nel raggio si fa male
                            booms.add(new float[] {e.x, e.z, 0, e.floor, 1});      // 1: scoppio di riccio, ferisce mentre si allarga
                            e.dead = true;
                            e.flung = false;
                            return true;
                        }
                        e.mode = 3; e.t = 0; e.dir = dzp >= 0 ? 1 : -1;
                    }
                } else {
                    float nz = e.z + e.dir * 4.2f * dt;
                    float h = topAt(e.x, nz);
                    if (h < e.floor - 0.05f || h > e.floor + 0.05f) e.dir = -e.dir; else e.z = nz;
                    if (e.t > 3.2f) { e.dead = true; return true; }
                }
                if (state == PLAYING && !burr) touch(e, false);          // il riccio fa male solo scoppiando
                return true;
            }
            case Enemy3.OWL: {
                // sospeso davanti al robot, rivolto verso di lui, ondeggia di lato. Se il robot è a tiro piomba su di lui con
                // una curva (prima scende ripido, poi si raddrizza radente), lo sorvola, risale in una larga virata di lato e
                // torna al posto. Di spalle solo durante la virata, e allora non vede.
                if (Float.isNaN(e.floor)) { e.floor = 0; e.x0 = e.x; e.z0 = (e.lo + e.hi) * 0.5f; e.z = e.z0; e.yaw = (float) Math.PI; }
                float homeX = Math.max(-1.8f, Math.min(1.8f, e.x0 + 1.4f * (float) Math.sin(e.anim * 0.9f)));
                float ox = e.x, oy = e.y, oz = e.z;
                if (e.mode == 0) {
                    e.x += (homeX - e.x) * Math.min(1f, 2f * dt);
                    e.z += (e.z0 - e.z) * Math.min(1f, 2f * dt);
                    e.y += (e.baseY + 0.25f * (float) Math.sin(e.anim * 2.2f) - e.y) * Math.min(1f, 4f * dt);
                    boolean sees = dzp < -1.2f && dzp > -8f && Math.abs(dxp) < 2.8f;
                    if (sees && e.t > 1.6f) {                  // una picchiata ogni tanto, non a raffica
                        e.mode = 1; e.t = 0;
                        e.sx = e.x; e.sy = e.y; e.sz = e.z;
                        e.ex = px; e.ey = Math.max(0, topAt(px, pz)) + 0.7f; e.ez = pz - 0.4f;     // punta poco davanti al robot: spostandosi di lato la si schiva
                    }
                } else if (e.mode == 1) {                      // picchiata: 0,7 s
                    float u = Math.min(1f, e.t / 0.85f), uh = u * (2 - u), uv = 1 - (1 - u) * (1 - u) * (1 - u);
                    e.x = e.sx + (e.ex - e.sx) * uh; e.z = e.sz + (e.ez - e.sz) * uh; e.y = e.sy + (e.ey - e.sy) * uv;
                    if (u >= 1f) {
                        e.mode = 2; e.t = 0;
                        e.sx = e.x; e.sy = e.y; e.sz = e.z;
                        float side = e.x > 0 ? -1 : 1;
                        e.ex = e.x + side * 2.6f; e.ey = e.baseY + 1.2f; e.ez = e.z - 3.2f;     // vertice della virata: di lato e alto
                    }
                } else if (e.mode == 2) {                      // sorvola e risale virando: 0,8 s
                    float u = Math.min(1f, e.t / 0.8f), us = u * u * (3 - 2 * u);
                    e.x = e.sx + (e.ex - e.sx) * us; e.z = e.sz + (e.ez - e.sz) * (float) Math.sin(u * 1.5708f); e.y = e.sy + (e.ey - e.sy) * us;
                    if (u >= 1f) { e.mode = 3; e.t = 0; e.sx = e.x; e.sy = e.y; e.sz = e.z; }
                } else {                                       // ritorno al posto con un arco: 1,2 s
                    float u = Math.min(1f, e.t / 1.2f), us = u * u * (3 - 2 * u);
                    float cxp = (e.sx + homeX) * 0.5f + (e.sx > homeX ? 1.2f : -1.2f);
                    float a1 = 1 - us;
                    e.x = a1 * a1 * e.sx + 2 * a1 * us * cxp + us * us * homeX;
                    e.z = e.sz + (e.z0 - e.sz) * us;
                    e.y = e.sy + (e.baseY - e.sy) * us;
                    if (u >= 1f) { e.mode = 0; e.t = 0; }
                }
                // orientamento morbido nel verso del moto (in attesa: verso il robot); inclinazione e rollio dalla virata
                float vxs = (e.x - ox) / Math.max(dt, 1e-4f), vys = (e.y - oy) / Math.max(dt, 1e-4f), vzs = (e.z - oz) / Math.max(dt, 1e-4f);
                float hs = (float) Math.sqrt(vxs * vxs + vzs * vzs);
                float wantYaw = e.mode == 0 || hs < 0.8f ? (float) Math.PI : (float) Math.atan2(vxs, vzs);
                float dyaw = wantYaw - e.yaw;
                while (dyaw > Math.PI) dyaw -= 2 * Math.PI;
                while (dyaw < -Math.PI) dyaw += 2 * Math.PI;
                float k = Math.min(1f, 6f * dt);
                e.yaw += dyaw * k;
                e.bank += (Math.max(-0.7f, Math.min(0.7f, -dyaw * 1.2f)) - e.bank) * k;
                e.pitch += ((hs > 0.8f ? Math.max(-0.9f, Math.min(0.6f, (float) Math.atan2(-vys, hs))) : 0f) - e.pitch) * k;
                if (state == PLAYING) touch(e, true);
                return true;
            }
            case Enemy3.PENGUIN: {                             // lungo il sentiero: zampetta su e giù, quando vede il robot si butta sulla pancia
                if (!e.alongZ) return false;                   // di traverso: va avanti e indietro come sempre
                if (e.mode == 0) {
                    // si butta solo se il robot è raggiungibile scivolando (stesso lastrone, niente vuoto in mezzo) e dopo una pausa:
                    // prima vedeva il robot al di là di un fosso, scivolava, si fermava subito sul bordo, tornava indietro e
                    // ripartiva, tremando avanti e indietro sul bordo
                    if (e.t > 1.6f && Math.abs(dxp) < 1.3f && Math.abs(dzp) < 7.5f && slideClear(e, dzp)) { e.dir = dzp > 0 ? 1 : -1; e.mode = 1; e.t = 0; }
                    else if (e.z < e.lo - 0.05f || e.z > e.hi + 0.05f) {   // dopo una scivolata fuori ronda torna indietro a piedi
                        e.dir = e.z < e.lo ? 1 : -1;
                        e.z += e.dir * ENEMY_SPEED * 0.6f * dt;
                        if (state == PLAYING) touch(e, true);
                        return true;
                    }
                    return false;                              // ronda normale tra lo e hi
                }
                if (e.mode == 1) {                             // scivolata lunga e dritta, anche oltre la sua ronda: si ferma solo contro un ostacolo
                    float nz = e.z + e.dir * ENEMY_SPEED * 4.6f * dt;
                    if (crated()) for (int cx = xi(e.x - ENEMY_R); cx <= xi(e.x + ENEMY_R); cx++) {        // le casse che ha davanti, fino a due di pila, vanno in pezzi
                        int cz = zi(nz + e.dir * ENEMY_R);
                        if (cx < 0 || cx >= W || cz < 0 || cz >= length) continue;
                        int k = cz * W + cx;
                        if (height[k] != PIT && Math.abs(height[k] - e.y) < 0.3f) for (int q = 0; q < 2 && crate[k] && k != coinCrate; q++) breakCrate(k);
                    }
                    if (e.t > 2.2f || enemyBlocked(e, e.x, nz) || nz < 0.5f || nz > length - 0.5f) { e.mode = 2; e.t = 0; }
                    else e.z = nz;
                } else if (e.t > 0.7f) {                       // rialzato: torna alla sua ronda camminando
                    e.mode = 0; e.t = 0;
                    e.dir = e.z > (e.lo + e.hi) * 0.5f ? -1 : 1;
                }
                if (state == PLAYING) touch(e, true);
                return true;
            }
            case Enemy3.SNOWMAN: {
                if (Float.isNaN(e.floor)) {
                    e.floor = e.y;
                    if (e.skin == 0) e.face = e.x < -0.6f ? 1 : e.x > 0.6f ? -1 : 0;   // ai lati guarda verso il centro, in mezzo verso il robot che arriva
                }
                if (e.skin != 0) {                             // totem: si volta e tira noci di cocco ogni 2,3 s
                    e.dir = dzp >= 0 ? 1 : -1;
                    if (Math.abs(dzp) < 11f && dzp > -2f && e.t > 2.3f) {
                        e.t = 0;
                        float l = Math.max(0.5f, (float) Math.sqrt(dxp * dxp + dzp * dzp));
                        shots.add(new float[] {e.x, e.y + 1.3f, e.z, dxp / l * 5.5f, 3.2f, dzp / l * 5.5f, e.skin});
                    }
                    if (state == PLAYING) touch(e, true);
                    return true;
                }
                // pupazzo: fermo, guarda sempre dalla stessa parte; se il robot entra nella sua linea di tiro carica il braccio
                // (0,7 s, si vede) e tira dritto davanti a sé. Colpito mentre carica, il tiro salta (e lui va in pezzi).
                e.dir = -1;
                boolean inLine = e.face == 0 ? (dzp < -1f && dzp > -11f && Math.abs(dxp) < 2.6f)
                        : (dxp * e.face > 0.5f && dxp * e.face < 6.5f && Math.abs(dzp) < 1.4f);
                if (e.mode == 0) {
                    if (inLine && e.t > 1.4f) { e.mode = 1; e.t = 0; }
                } else if (e.t > 0.7f) {
                    e.mode = 0; e.t = 0;
                    float dist = e.face == 0 ? Math.max(1.5f, -dzp) : Math.max(1f, Math.abs(dxp));
                    float sp = 7.5f, tt = dist / sp, h = e.y + 1.35f - (py + 0.7f);
                    float vyt = (0.5f * 14f * tt * tt - h) / tt;                     // arriva all'altezza del petto del robot
                    float vx = e.face == 0 ? Math.max(-1.5f, Math.min(1.5f, dxp / tt)) : e.face * sp;
                    float vz = e.face == 0 ? -sp : 0f;
                    float hx = e.face == 0 ? 0.25f : e.face * 0.35f, hz = e.face == 0 ? -0.3f : 0f;
                    shots.add(new float[] {e.x + hx, e.y + 1.35f, e.z + hz, vx, vyt, vz, 0, enemies.indexOf(e)});
                }
                if (state == PLAYING) {
                    touchSoft(e);                              // toccarlo non fa male: fanno male solo le palle di neve
                    if (e.flatTime > 0 || e.flung) {           // colpito: il tiro in preparazione non parte, le palle in volo si sbriciolano
                        e.mode = 0;
                        int id = enemies.indexOf(e);
                        for (int i = shots.size() - 1; i >= 0; i--) if (shots.get(i).length > 7 && shots.get(i)[7] == id) shots.remove(i);
                    }
                }
                return true;
            }
            case Enemy3.LAPILLO: {                             // schizza dalla lava (o dal bordo) ritmicamente: nascosto, poi un balzo
                float per = e.lo > 0 ? e.lo : 2.6f, hgt = e.hi > 0 ? e.hi : 3f;
                if (Float.isNaN(e.floor)) e.floor = e.y;
                float c = e.t % per, d = 0.9f;
                if (c < per - d) { e.mode = 0; e.y = e.baseY - 3f; return true; }
                float u = (c - (per - d)) / d;
                e.mode = 1;
                e.y = e.baseY + hgt * 4f * u * (1f - u) - 0.3f;
                if (state == PLAYING && e.y > e.baseY - 0.2f) touch(e, false);
                return true;
            }
            case Enemy3.FROG: {                                // balza verso il giocatore quando è vicino
                if (Float.isNaN(e.floor)) { e.floor = e.y; e.y0 = e.y; }
                if (e.mode == 0) {
                    e.y = e.y0;
                    e.yaw = turnTo(e.yaw, (float) Math.atan2(dxp, dzp), 5f * dt);     // si gira verso il robot: salta sempre di fronte
                    if (e.t > 1.4f && Math.abs(dzp) < 8f && Math.abs(dxp) < 3f) {
                        e.mode = 1; e.t = 0;
                        float l = Math.max(0.5f, (float) Math.sqrt(dxp * dxp + dzp * dzp));
                        e.vx = (float) Math.sin(e.yaw) * 3.6f; e.vz = (float) Math.cos(e.yaw) * 3.6f; e.dir = dzp >= 0 ? 1 : -1;
                    }
                } else {
                    float u = e.t / 0.7f;
                    if (u >= 1f) { e.mode = 0; e.t = 0; e.y = e.y0; }
                    else {
                        float nx = e.x + e.vx * dt, nz = e.z + e.vz * dt;
                        if (!enemyBlocked(e, nx, nz)) { e.x = nx; e.z = nz; }
                        e.y = e.y0 + 1.6f * 4f * u * (1f - u);
                    }
                }
                if (state == PLAYING) touch(e, true);
                return true;
            }
            case Enemy3.PLANT: {                               // a bocca aperta aspetta; se il robot si avvicina trema un attimo e scatta a mordere
                float dist = (float) Math.sqrt(dxp * dxp + dzp * dzp);
                e.dir = dzp >= 0 ? 1 : -1;
                if (e.mode == 0) {
                    e.reach = Math.max(0f, e.reach - 4f * dt);
                    e.yaw = turnTo(e.yaw, (float) Math.atan2(dxp, dzp), 6f * dt);
                    if (e.t > 0.7f && dist < PLANT_RANGE && Math.abs(py - e.y) < 1.6f && !wallBetween(e.x, e.z, px, pz, e.y + 0.8f)) { e.mode = 1; e.t = 0; }
                } else if (e.mode == 1) {                      // freme e prende la mira: poi non corregge più
                    e.yaw = turnTo(e.yaw, (float) Math.atan2(dxp, dzp), 10f * dt);
                    if (e.t > 0.32f) { e.mode = 2; e.t = 0; e.hopT = Math.min(PLANT_REACH, dist + 0.4f); }
                } else {
                    float u = e.t / 0.6f;                      // la testa si allunga verso il robot, schiocca, torna indietro
                    e.reach = e.hopT * (u < 0.35f ? (1f - (1f - u / 0.35f) * (1f - u / 0.35f)) : u < 0.55f ? 1f : Math.max(0f, 1f - (u - 0.55f) / 0.45f));
                    if (state == PLAYING && u < 0.6f) {
                        float hx = e.x + (float) Math.sin(e.yaw) * e.reach, hz = e.z + (float) Math.cos(e.yaw) * e.reach;
                        boolean head = py < e.y + 1.4f && py + PLAYER_H > e.y + 0.3f;
                        if (spinActive && head && Math.abs(hx - px) < 0.55f + SPIN_REACH && Math.abs(hz - pz) < 0.55f + SPIN_REACH) {
                            e.flung = true;                    // la giravolta stende anche la testa allungata verso il robot
                            float l = Math.max(0.01f, (float) Math.sqrt((e.x - px) * (e.x - px) + (e.z - pz) * (e.z - pz)));
                            e.vx = (e.x - px) / l * 6f;
                            e.vz = (e.z - pz) / l * 6f + 3f;
                            e.vy = 8f;
                            e.reach = 0;
                            score += 100;
                            return true;
                        }
                        if (Math.abs(hx - px) < 0.55f && Math.abs(hz - pz) < 0.55f && head && !wallBetween(e.x, e.z, px, pz, e.y + 0.8f)) hurtFrom(hx, py + 1.2f, hz);
                    }
                    if (u >= 1f) { e.mode = 0; e.t = 0; e.reach = 0; }
                }
                if (state == PLAYING) touch(e, e.mode != 2);
                return true;
            }
            case Enemy3.STAR: {                                // stella cadente: attraversa il corridoio in diagonale e riparte
                if (e.mode == 1) {                             // si è schiantata: lo scoppio ferisce solo all'inizio, poi il cratere si spegne e ne cade un'altra
                    e.t += dt;
                    float dx = e.x - px, dz = e.z - pz;
                    if (state == PLAYING && e.t < 0.22f && dx * dx + dz * dz < 1.15f * 1.15f && py < e.y + 1.5f && py > e.y - 1.2f) hurtFrom(e.x, e.y + 0.2f, e.z);
                    if (e.t > 1.6f) { e.mode = 0; e.t = 0; e.x = e.x0; e.y = e.y0; e.z = e.z0; }
                    return true;
                }
                e.x += (e.lo != 0 ? e.lo : 3.2f) * dt; e.y += (e.hi != 0 ? e.hi : -4.6f) * dt;
                float sg = starFloor(e.x, e.z);
                if (e.y <= sg + 0.15f) {
                    e.y = sg; e.mode = 1; e.t = 0;
                    if (Math.abs(e.z - pz) < 16f) shake = Math.max(shake, 0.25f * (1f - Math.abs(e.z - pz) / 22f));
                } else if (e.y < -9f) { e.x = e.x0; e.y = e.y0; e.z = e.z0; }       // nel vuoto: la inghiottono le nuvole
                if (state == PLAYING) touch(e, false);
                return true;
            }
            case Enemy3.SUNNY: {                               // solleone: gira attorno al suo centro nel piano della sezione
                float r = e.hi > 0 ? e.hi : 1.6f, wv = e.lo != 0 ? e.lo : 2.2f;
                e.x = e.x0 + r * (float) Math.cos(e.t * wv);
                if (e.alongZ) { e.z = e.z0 + r * (float) Math.sin(e.t * wv); e.y = e.y0 + 0.12f * (float) Math.sin(e.t * 2.3f); }      // giostra in orizzontale
                else e.y = e.y0 + r * (float) Math.sin(e.t * wv) * 0.8f;
                if (state == PLAYING) touch(e, false);
                return true;
            }
            case Enemy3.SALAMANDER: {                          // cammina, si gonfia (avviso), sputa fuoco davanti a sé: lo stesso ciclo del 2D
                float c = e.t % 3.0f;
                e.mode = c < 2.0f ? 0 : c < 2.4f ? 1 : 2;
                return false;
            }
            case Enemy3.SNAIL: {                               // nel guscio resta fermo e innocuo
                if (e.mode == 1) { e.t -= 2 * dt; if (e.t <= 0) e.mode = 0; }
                return false;
            }
            default: return false;
        }
    }

    // ------------------------------------------------------------------ il paradiso: angioletti e campane

    /** Quanto l'angioletto tende l'arco prima di scoccare: il preavviso. */
    static final float AIM = 0.95f;
    /** Quota dei piedi sopra il terreno, velocità del bocciolo, tipo nello slot 6 di shots. */
    static final float ANGEL_UP = 0.55f, ROSE_V = 8.5f;
    static final int ROSE = 30;
    /** Campana: altezza, raggio della bocca, distanza della bocca dal perno, ampiezza (radianti), periodo (s). */
    static final float BELL_H = 1.15f, BELL_R = 0.72f, BELL_L = 4.6f, BELL_A = 0.80f, BELL_T = 3.6f;

    /** Boccioli scoppiati in petali: {x, y, z, età}. */
    public final List<float[]> petals = new ArrayList<float[]>();

    static float bellPhase(Enemy3 e, float dt) { return (e.t + dt) * 6.28319f / BELL_T + e.hopT; }

    /** Angolo della campana tra dt secondi (positivo = verso destra). */
    public static float bellAngle(Enemy3 e, float dt) { return Float.isNaN(e.ez) ? BELL_A * (float) Math.sin(bellPhase(e, dt)) : e.ez; }

    private void stepBell(Enemy3 e, float dt) {
        e.t += dt;
        // di corsa non si può aspettare: la campana va a tempo col robot, e quando lui arriva è sempre dalla stessa parte (hopT 0 = destra)
        e.ez = inCart() ? (e.hopT < 1f ? 1f : -1f) * 0.22f + 0.62f * (float) Math.sin(Math.min(24f, e.z - pz) * 0.20f) * (e.hopT < 1f ? 1f : -1f) : Float.NaN;
        float an = bellAngle(e, 0f), sa = (float) Math.sin(an), ca = (float) Math.cos(an);
        e.x = e.x0 + BELL_L * sa; e.y = e.y0 - BELL_L * ca;
        if (state != PLAYING || Math.abs(pz - e.z) > BELL_R * 0.80f + 0.20f) return;
        for (float h = 0.25f; h < 1.1f; h += 0.4f) {                                // il robot è un cilindro: tre quote contro l'asse della campana
            float dx = px - e.x, dy = py + h - e.y, u = Math.max(0f, Math.min(BELL_H * 0.9f, -dx * sa + dy * ca)), r = BELL_R * (u < 0.35f ? 0.86f : 0.62f) + 0.20f;
            dx += u * sa; dy -= u * ca;
            if (dx * dx + dy * dy < r * r) { hurtFrom(e.x - 0.5f * sa, e.y + 0.5f, e.z); return; }
        }
    }

    /**
     * L'angioletto vola davanti al robot, sempre alla stessa distanza finché ha spazio, e gli tira boccioli: tende l'arco per quasi un secondo,
     * poi scocca dritto dove il robot è in quel momento. In fondo al suo tratto non scappa più: lo si prende con un salto o una giravolta, o
     * rimandandogli il bocciolo. Toccarlo non fa male. mode: 0 vola, 1 mira, 2 ride (ha fatto centro).
     */
    private void stepAngel(Enemy3 e, float dt) {
        e.t += dt;
        float ahead = e.z - pz;
        boolean passed = ahead < -0.8f;
        // dove vuole stare: qualche metro davanti, ondeggiando
        float tz = passed ? e.z : Math.max(e.lo, Math.min(e.hi, pz + (inCart() ? 10f : 7.8f))), sp = (inCart() ? 4f + cartSpeed(pz) : 7.6f) * dt, dz = Math.max(-sp, Math.min(sp, (tz - e.z) * Math.min(1f, 4f * dt))), tx = 1.35f * (float) Math.sin(e.anim * 0.8f + e.z0);
        e.z += dz;
        float ox = e.x;
        e.x += (tx - e.x) * Math.min(1f, 2f * dt);
        e.bank += (-(e.x - ox) / Math.max(1e-3f, dt) * 0.10f - e.bank) * Math.min(1f, 5f * dt);
        e.pitch += (-Math.max(-1f, Math.min(1f, dz / Math.max(1e-3f, dt) / 7f)) * 0.35f - e.pitch) * Math.min(1f, 5f * dt);
        float g = -1000f;
        for (float q = -1.6f; q <= 1.6f; q += 0.8f) for (float d = -0.4f; d <= 0.4f; d += 0.4f) g = Math.max(g, topAt(Math.max(-HALF + 0.01f, Math.min(HALF - 0.01f, e.x + d)), e.z + q));
        float ty = (g < -500f ? e.y0 - ANGEL_UP : Math.max(0f, g)) + ANGEL_UP;                                            // sul vuoto tiene la quota che aveva
        e.y0 += Math.max(-4f * dt, Math.min(9f * dt, ty - e.y0));
        e.y = e.y0 + 0.09f * (float) Math.sin(e.anim * 2.3f);
        e.yaw = turnTo(e.yaw, (float) Math.atan2(px - e.x, pz - e.z), 7f * dt);
        boolean sees = state == PLAYING && ahead > 3.2f && ahead < 15f && Math.abs(py - e.y) < 6f;
        if (e.mode == 2 && e.t > 1.3f) { e.mode = 0; e.t = 0.6f; }
        else if (e.mode == 0 && sees && e.t > 1.7f) { e.mode = 1; e.t = 0f; }
        else if (e.mode == 1 && !sees) { e.mode = 0; e.t = 1f; }
        else if (e.mode == 1 && e.t >= AIM) {
            e.mode = 0; e.t = 0f;
            float sx = e.x, sy = e.y + 0.78f, sz = e.z - 0.45f, v = inCart() ? cartSpeed(pz) : 0f, tm = (sz - pz) / (ROSE_V + v), dx = (v > 0f ? wrongSide(e, pz + v * tm) : px) - sx, dy = py + 0.62f - sy, d = pz + v * tm - sz, l = (float) Math.sqrt(dx * dx + dy * dy + d * d);
            shots.add(new float[] {sx, sy, sz, dx / l * ROSE_V, dy / l * ROSE_V, d / l * ROSE_V, ROSE, enemies.indexOf(e), 0});
        }
        if (state == PLAYING) touchSoft(e);
        if (e.flatTime > 0 || e.flung) petals.add(new float[] {e.x, e.y + 0.6f, e.z, 0});
    }

    /** Di corsa l'angioletto tira dalla parte opposta alle gemme (attorno alla riga z): chi le segue non viene mai preso. */
    private float wrongSide(Enemy3 e, float z) {
        float best = 9f, x = 0f;
        for (float[] g : gemsList) if (Math.abs(g[2] - z) < best) { best = Math.abs(g[2] - z); x = g[0]; }
        return x > 0.3f ? -0.75f : x < -0.3f ? 0.75f : e.x > 0 ? 1.9f : -1.9f;
    }

    /** Un bocciolo in volo: dritto, senza peso. La giravolta lo rimanda a chi l'ha tirato. false = finito. */
    private boolean stepRose(float[] s, float dt) {
        s[0] += s[3] * dt; s[1] += s[4] * dt; s[2] += s[5] * dt;
        Enemy3 from = enemies.get((int) s[7]);
        if (s[8] > 0) {                                                             // rimandato: insegue l'angioletto
            s[8] += dt;
            float dx = from.x - s[0], dy = from.y + 0.6f - s[1], dz = from.z - s[2], l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (from.dead || from.flung || from.flatTime > 0 || s[8] > 3f) { petals.add(new float[] {s[0], s[1], s[2], 0}); return false; }
            if (l < 0.6f) {
                from.flung = true; from.vx = s[3] * 0.25f; from.vz = s[5] * 0.35f; from.vy = 7f; score += 100;
                petals.add(new float[] {from.x, from.y + 0.6f, from.z, 0});
                return false;
            }
            float v = ROSE_V * 1.7f;
            s[3] = dx / l * v; s[4] = dy / l * v; s[5] = dz / l * v;
            return true;
        }
        float dx = s[0] - px, dz = s[2] - pz, dy = s[1] - (py + 0.62f);
        if (spinActive && dx * dx + dz * dz < 1.5f * 1.5f && Math.abs(dy) < 1.1f) { s[8] = 0.01f; fx(s[0], s[1], s[2], FX_SPIN, py); return true; }
        boolean hit = state == PLAYING && Math.abs(dx) < 0.50f && Math.abs(dz) < 0.50f && Math.abs(dy) < 0.78f;
        if (hit) { if (invuln <= 0 && from.mode == 0 && !from.dead) { from.mode = 2; from.t = 0; } hurtFrom(s[0], s[1], s[2]); }
        if (hit || s[1] < topAt(s[0], s[2]) + 0.05f || Math.abs(s[2] - pz) > 22f || s[2] < pz - 3.5f || s[1] < -4f) { petals.add(new float[] {s[0], s[1], s[2], 0}); return false; }
        return true;
    }

    private void stepShots(float dt) {
        for (int i = petals.size() - 1; i >= 0; i--) if ((petals.get(i)[3] += dt) > 1.6f) petals.remove(i);
        for (int i = shots.size() - 1; i >= 0; i--) {
            float[] s = shots.get(i);
            if (s.length > 8) { if (!stepRose(s, dt)) shots.remove(i); continue; }
            s[4] -= 14f * dt;
            s[0] += s[3] * dt; s[1] += s[4] * dt; s[2] += s[5] * dt;
            float top = topAt(s[0], s[2]);
            boolean hit = state == PLAYING && Math.abs(s[0] - px) < 0.55f && Math.abs(s[2] - pz) < 0.55f && s[1] > py - 0.15f && s[1] < py + PLAYER_H + 0.15f;
            if (hit) hurtFrom(s[0], s[1], s[2]);
            int cx = xi(s[0]), cz = zi(s[2]);
            boolean box = s[6] == 0 && s[1] < top && crated() && cx >= 0 && cx < W && cz >= 0 && cz < length && crate[cz * W + cx];
            if (box && cz * W + cx != coinCrate && (crateKind == null || crateKind[cz * W + cx] != C_STEEL)) breakCrate(cz * W + cx);      // la palla di neve si spende sulla cassa, e la cassa pure
            if (hit || box || s[1] < Math.max(0, top) - 0.1f || Math.abs(s[2] - pz) > 30f) shots.remove(i);
        }
    }

    /**
     * Nemici del posto giusto: i nemici di base (ghianda, riccio, scarabeo, corvo) prendono l'aspetto della stagione, con lo
     * stesso comportamento. D'estate e in primavera la ghianda (frutto d'autunno) diventa una rana che saltella; d'inverno
     * una lepre bianca, il riccio un riccio di ghiaccio, lo scarabeo un pinguino; nell'incendio una brace che salta, un
     * riccio di lava, il corvo un pipistrello.
     */
    /**
     * Le strutture alte (3 blocchi o più) vanno da un bordo all'altro: se una colonna laterale resta più bassa della vicina
     * alta, la si alza alla stessa quota, così non si può girare attorno alla struttura camminando ai lati.
     */
    /** Labirinto di casse, alte due (righe da-a), o null. */
    float[] crateMaze;

    /**
     * Quanto la camera sta dall'alto: 1 fra le siepi di pietra, mezzo fra le casse. Conta dov'è il robot, non da quanto è uscito: finché
     * il muro d'uscita gli sta alle spalle la camera resta alta, sennò lo coprirebbe.
     */
    float mazeView(float z) {
        float k = 0f;
        for (float[] m : mazes) k = Math.max(k, mazeView(z, m, 2.6f, 6.2f));
        if (slide != null && slide.phase >= Slide.FALLING && z > slide.z0 - 1f && z < slide.z1 + 2f) k = Math.max(k, 0.4f * Math.min(1f, (slide.z1 + 2f - z) / 5f));
        for (Pool p : pools) if (p.covers(z)) k = Math.max(k, 0.3f);
        return crateMaze == null ? k : Math.max(k, 0.55f * mazeView(z, crateMaze, 1.6f, 5.2f));
    }
    /** Quota del pavimento del labirinto in cui (o appena fuori dal quale) si trova z, o -1. */
    float mazeFloor(float z) {
        for (int i = -1; i < mazes.size(); i++) {
            float[] m = i < 0 ? crateMaze : mazes.get(i);
            if (m == null || z < m[0] - 1.5f || z > m[1] + 4f) continue;
            int lo = 99; for (int q = Math.max(0, (int) m[0]); q < Math.min(length, (int) m[1]); q++) for (int x = 0; x < W; x++) { int h = height[q * W + x]; if (h >= 0 && h < lo) lo = h; }
            if (lo < 99) return lo;
        }
        return -1f;
    }
    private static float mazeView(float z, float[] m, float full, float none) {
        if (z < m[0]) return 0f;
        float t = Math.max(0f, Math.min(1f, (none - (z - m[1])) / (none - full)));
        return t * t * (3 - 2 * t);
    }

    public boolean inMaze(float z) {
        for (float[] m : mazes) if (z >= m[0] && z <= m[1]) return true;
        return false;
    }

    /** Gemme in basso sulle corsie laterali della riga z: quel passaggio è voluto, non va riempito (le gemme finirebbero sepolte). */
    private boolean gemsBeside(int z, int h) {
        for (float[] g : gemsList) if ((int) Math.floor(g[2]) == z && Math.abs(g[0]) > HALF - 1f && g[1] < h) return true;
        return false;
    }

    private void noSidePaths() {
        for (int z = 0; z < length; z++) {
            if (inMaze(z + 0.5f)) continue;                     // nel labirinto i corridoi laterali sono voluti
            int h = height[z * W + 1];
            if (h == PIT || h < 3) continue;
            boolean flat = true;
            for (int x = 1; x < W - 1; x++) if (height[z * W + x] != h) flat = false;
            int l = height[z * W], r = height[z * W + W - 1];
            // solo il "balcone": tutto il centro alla stessa quota e entrambi i lati più bassi (le corsie a zig-zag restano)
            if (flat && (l == PIT || l < h) && (r == PIT || r < h) && !gemsBeside(z, h)) { height[z * W] = h; height[z * W + W - 1] = h; }
        }
    }

    private void seasonSkins() {
        for (Enemy3 e : enemies) {
            if (e.skin != 0) continue;
            switch (wood ? 2 : theme) {
                case 2:                                        // estate: cavalletta, istrice, calabrone, tartaruga
                    if (land > 0) { if (e.type == Enemy3.CROW) e.skin = Enemy3.SKIN_VULTURE; break; }
                    if (alp > 0) { e.skin = e.type == Enemy3.ACORN ? Enemy3.SKIN_HARE : e.type == Enemy3.HOG ? alp == 2 ? Enemy3.SKIN_ICE : Enemy3.SKIN_PORCUPINE : e.type == Enemy3.BEETLE ? Enemy3.SKIN_MOUSE : 0; break; }      // in montagna: lepre, istrice, marmotta, gracchio
                    if (e.type == Enemy3.ACORN) e.skin = Enemy3.SKIN_HOPPER;
                    else if (e.type == Enemy3.HOG) e.skin = Enemy3.SKIN_PORCUPINE;
                    else if (e.type == Enemy3.CROW) e.skin = Enemy3.SKIN_WASP;
                    else if (e.type == Enemy3.SNAIL) e.skin = Enemy3.SKIN_TORTOISE;
                    break;
                case 4:                                        // autunno: il topo selvatico al posto dello scarabeo
                    if (e.type == Enemy3.BEETLE) e.skin = Enemy3.SKIN_MOUSE;
                    break;
                case 10:                                       // primavera: rana, processionaria, rondine
                    if (e.type == Enemy3.ACORN) e.skin = Enemy3.SKIN_FROG;
                    else if (e.type == Enemy3.HOG) e.skin = Enemy3.SKIN_CATERPILLAR;
                    else if (e.type == Enemy3.CROW) e.skin = Enemy3.SKIN_SWALLOW;
                    break;
                case 12:                                       // cielo: il falco al posto del corvo
                    if (e.type == Enemy3.CROW) e.skin = Enemy3.SKIN_HAWK;
                    break;
                case 6:
                    if (e.type == Enemy3.ACORN) e.skin = Enemy3.SKIN_HARE;
                    else if (e.type == Enemy3.HOG) e.skin = Enemy3.SKIN_ICE;
                    else if (e.type == Enemy3.BEETLE) e.skin = Enemy3.SKIN_PENGUIN;
                    else if (e.type == Enemy3.CROW) e.skin = Enemy3.SKIN_MAGPIE;
                    break;
                case 8:
                    if (e.type == Enemy3.ACORN) e.skin = Enemy3.SKIN_EMBER;
                    else if (e.type == Enemy3.HOG) e.skin = Enemy3.SKIN_MAGMA;
                    else if (e.type == Enemy3.CROW) e.skin = Enemy3.SKIN_BAT;
                    break;
                default: break;
            }
        }
    }

    /**
     * Una gemma sopra (o attaccata a) un rovo non si può prendere senza farsi male: la si sposta sulla colonna libera più vicina
     * alla stessa z, alla stessa altezza dal terreno. Se tutta la fila è spinosa, la si alza a mezz'aria: si prende saltando.
     */
    private void gemsOffThorns() {
        if (thorns.isEmpty()) return;
        for (float[] g : gemsList) {
            if (!nearThorn(g[0], g[2])) continue;
            float lift = g[1] - Math.max(0, topAt(g[0], g[2]));
            float best = Float.MAX_VALUE, bx = g[0], bz = g[2];
            float[] dzs = {0, 0.5f, -0.5f, 1f, -1f, 1.5f, -1.5f, 2f, -2f};
            for (float dz : dzs) {                                   // stessa riga se possibile, poi poco avanti o indietro
                float z = g[2] + dz;
                for (int xi = 0; xi < W; xi++) {
                    float x = xi - HALF + 0.5f;
                    int c = cell(xi, (int) Math.floor(z));
                    if (c == PIT || c < 0 || nearThorn(x, z) || Math.abs(topAt(x, z) - topAt(g[0], g[2])) > 1.01f) continue;
                    float d = Math.abs(x - g[0]) + Math.abs(dz) * 1.5f;
                    if (d < best) { best = d; bx = x; bz = z; }
                }
                if (best < 1.6f) break;
            }
            if (best < Float.MAX_VALUE) { g[0] = bx; g[2] = bz; g[1] = Math.max(0, topAt(bx, bz)) + Math.max(0.5f, lift); }
            else g[1] = Math.max(0, topAt(g[0], g[2])) + 1.9f;
        }
    }

    /** In questo punto chi raccoglie una gemma toccherebbe un rovo? (raggio di raccolta 0,65 + raggio del rovo 0,62) */
    private boolean nearThorn(float x, float z) {
        for (float[] t : thorns) { float dx = t[0] - x, dz = t[1] - z; if (dx * dx + dz * dz < 1.15f * 1.15f) return true; }   // raccolta 0,65 + rovo 0,45, con margine
        return false;
    }

    /** C'è un trampolino davanti, sulla corsia, entro d metri? Quanto manca, o 99. */
    private float padAhead(float d) {
        for (float[] s : springs) if (s[1] > pz - 0.3f && s[1] < pz + d && Math.abs(s[0] - px) < 0.62f) return s[1] - pz;
        return 99f;
    }

    private void pickups() {
        // in carrello, lanciati da un trampolino, le gemme si prendono anche passando un po' di lato o un po' più in alto
        float ease = wood && !onGround && time - springAt < 2.2f && inCart() ? 1f : 0f, side = 0.65f + 0.75f * ease, ahead = 0.65f + 0.35f * ease;
        for (int i = gemsList.size() - 1; i >= 0; i--) {
            float[] g = gemsList.get(i);
            if (Math.abs(g[0] - px) < side && Math.abs(g[2] - pz) < ahead && g[1] > py - 0.4f - 1.1f * ease && g[1] < py + PLAYER_H + 0.3f + 0.7f * ease) {
                gemsList.remove(i);
                fx(g[0], g[1] + 0.35f, g[2], FX_GEM, g[1]);
                gems++;
                score += 50;
                checkGem();
            }
        }
        if (coin != null && Math.abs(coin[0] - px) < 0.7f && Math.abs(coin[2] - pz) < 0.7f
                && coin[1] > py - 0.45f && coin[1] < py + PLAYER_H + 0.35f) {
            gotCoin(coin[0], coin[1], coin[2]);
            coin = null;
        }
        if (coinFoe != null && (coinFoe.flung || coinFoe.flatTime > 0)) {      // il nemico che aveva addosso il gettone: eliminato
            gotCoin(coinFoe.x, Math.max(coinFoe.y, 0) + 0.8f, coinFoe.z);
            coinFoe = null;
        } else if (coinFoe != null && coinFoe.dead) coinFoe = null;
        if (spinActive) {                             // la giravolta rompe le casse vicine
            float m = R + SPIN_REACH;
            for (int cz = zi(pz - m); cz <= zi(pz + m); cz++) {
                for (int cx = xi(px - m); cx <= xi(px + m); cx++) {
                    if (cx < 0 || cx >= W || cz < 0 || cz >= length) continue;
                    int k = cz * W + cx;
                    if (crate[k] && crateN != null) {                       // pila: la giravolta apre una cassa alla volta, da terra, e quelle sopra scendono
                        int b = crateBase(k);
                        if (py > b + crateCount(k) + 0.2f || py + PLAYER_H < b || crateDrop[k] > 0.35f) continue;
                        fx(k % W - HALF + 0.5f, b + 0.7f, k / W + 0.5f, FX_SPIN, b);
                        breakCrate(k);
                        continue;
                    }
                    if (crate[k] && py < 1.2f) {
                        byte kind = crateKind == null ? C_WOOD : crateKind[k];
                        if (kind == C_BOUNCE && k != coinCrate) continue;      // la cassa a molla non si rompe, tranne quella del gettone
                        if (kind == C_TNT || kind == C_NITRO) { explode(k); continue; }    // la giravolta su una cassa esplosiva: scoppia subito
                        fx(k % W - HALF + 0.5f, 0.7f, k / W + 0.5f, FX_SPIN, 0);
                        breakCrate(k);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ isola tropicale

    /** Gettone d'oro trovato: schizza in alto e vale per il record anche se poi si ricomincia. */
    private void gotCoin(float x, float y, float z) {
        coinPop = new float[] {x, y, z, 0};
        fx(x, y + 0.2f, z, FX_COIN, y);
        if (coinOwned) return;
        coinOwned = true;
        save.set(id + "_coin");
        score += 1000;
        showToast("Gettone d'oro trovato!");
    }

    /** Cassa rotta (salto o giravolta): gemma, punti, e se è di ripartenza si riparte da qui. */
    /** Le casse rotte, come nel 2D: le assi schizzano via e cadono. {x, y, z del centro, età, rinforzata?, quota su cui si fermano, seme}. */
    public final List<float[]> wrecks = new ArrayList<float[]>();
    public static final float WRECK_LIFE = 0.9f;

    void breakCrate(int k) {
        wrecks.add(new float[] {k % W - HALF + 0.5f, crateBase(k) + crateCount(k) - 0.5f, k / W + 0.5f, 0f, crateKind != null && crateKind[k] == C_STEEL ? 1f : 0f, height[k] == PIT ? -99f : height[k], k * 7 + crateCount(k)});
        if (wrecks.size() > 8) wrecks.remove(0);
        float cx = k % W - HALF + 0.5f, cz = k / W + 0.5f, up = crateBase(k) + 0.8f;
        if (crateN != null && crateN[k] > 1) { crateN[k]--; crateDrop[k] = 1f; }
        else {
            crate[k] = false;
            if (k == coinCrate) { gotCoin(cx, up, cz); return; }      // la cassa del gettone: niente gemma
        }
        gems++;
        score += 200;
        pops.add(new float[] {cx, up, cz, 0});
        if (crateKind != null && crateKind[k] == C_CHECK) {
            cpX = cx; cpZ = cz;
            if (!Float.isNaN(fireZ)) fireZ = Math.min(fireZ, cz - 14f);
            showToast("Si riparte da qui!");
        }
        checkGem();
    }

    /** Esplosione di una cassa: rompe le vicine (le esplosive scoppiano a catena), ferisce il robot e i nemici nel raggio. */
    private void explode(int k) {
        if (!crate[k]) return;
        crate[k] = false;
        float cx = k % W - HALF + 0.5f, cz = k / W + 0.5f;
        if (k == coinCrate) gotCoin(cx, 0.8f, cz);
        else if (!hazardOnly(k)) { gems++; checkGem(); }
        booms.add(new float[] {cx, cz, 0});
        float dx = px - cx, dz = pz - cz;
        if (dx * dx + dz * dz < BOOM_R * BOOM_R && py < 2.2f) hurtFrom(cx, py + 0.5f, cz);     // la botta dalla parte della cassa esplosa
        for (Enemy3 e : enemies) {
            float ex = e.x - cx, ez = e.z - cz;
            if (!e.dead && !unbeatable(e) && ex * ex + ez * ez < BOOM_R * BOOM_R) { e.dead = true; e.flung = true; e.vy = 6f; score += 100; }
        }
        int kx = k % W, kz = k / W;
        for (int z = kz - 1; z <= kz + 1; z++) for (int x = kx - 1; x <= kx + 1; x++) {
            if (x < 0 || x >= W || z < 0 || z >= length) continue;
            int j = z * W + x;
            if (!crate[j] || crateKind[j] == C_BOUNCE) continue;
            if (crateKind[j] == C_TNT || crateKind[j] == C_NITRO) { if (crateT[j] <= 0 || crateT[j] < TNT_FUSE - 0.15f) crateT[j] = TNT_FUSE - 0.15f; }   // a catena, con un attimo di ritardo
            else breakCrate(j);
        }
    }

    /** Testata da sotto a una cassa sospesa: il legno si rompe, la rinforzata no; in ogni caso ci si ferma lì. */
    private void headCrate(float up) {
        for (int cz = zi(pz - R_WALL); cz <= zi(pz + R_WALL); cz++) for (int cx = xi(px - R_WALL); cx <= xi(px + R_WALL); cx++) {
            if (!beneath(cx, cz, py)) continue;
            int k = cz * W + cx; float b = crateBase(k);
            if (py + PLAYER_H + up < b) continue;
            vy = -1f;
            if (crateKind[k] == C_STEEL) { crateT[k] = time; continue; }
            fx(cx - HALF + 0.5f, b + 0.4f, cz + 0.5f, FX_STOMP, b);
            breakCrate(k);
        }
    }

    /** Si ricorda come stanno le casse. Quelle rotte davanti al robot contano ancora come intere: cadendo tornano, e la strada non resta interrotta. */
    private void saveCrates() {
        if (crateN == null) return;
        if (cpCrate == null || cpCrate.length != crate.length) { cpCrate = crate.clone(); cpN = crateN.clone(); return; }
        int e = Math.min(crate.length, Math.max(0, (zi(pz) + 1) * W));
        System.arraycopy(crate, 0, cpCrate, 0, e); System.arraycopy(crateN, 0, cpN, 0, e);
    }
    /** Dopo una caduta le casse prese dopo l'ultimo punto sicuro tornano al loro posto, e le loro gemme si tolgono dal conto. */
    private void restoreCrates() {
        if (crateN == null || cpCrate == null) return;
        for (int k = 0; k < crate.length; k++) {
            if (!cpCrate[k] || k == coinCrate && coinOwned && !crate[k]) continue;
            int was = crateCount(k); crate[k] = true; crateN[k] = cpN[k];
            gems -= crateCount(k) - was;
        }
        java.util.Arrays.fill(crateDrop, 0f);
    }

    /** Il robot è atterrato sopra una cassa: la rompe (legno, ripartenza), ci rimbalza (molla), la accende (TNT) o la fa scoppiare. */
    private void landCrate(boolean landed, float vyIn) {
        int best = -1; float bd = 9;
        for (int cz = zi(pz - R); cz <= zi(pz + R); cz++) for (int cx = xi(px - R); cx <= xi(px + R); cx++) {
            if (cx < 0 || cx >= W || cz < 0 || cz >= length) continue;
            int k = cz * W + cx;
            if (!crate[k] || (crateN != null ? Math.abs(crateBase(k) + crateCount(k) - py) > 0.05f : height[k] != 0)) continue;
            float d = Math.abs(cx - HALF + 0.5f - px) + Math.abs(cz + 0.5f - pz);
            if (d < bd) { bd = d; best = k; }
        }
        if (best < 0) return;
        switch (crateKind[best]) {
            case C_STEEL:                                  // rinforzata: regge come un blocco, saltandoci sopra non si apre
                if (!landed || vyIn > -5f) return;         // ci si sta sopra o ci si posa piano: niente
                fx(px, py + 0.02f, pz, FX_DUD, py - 0.02f);   // colpo a vuoto: scintille sotto i piedi, la cassa vibra (il robot ci resta sopra)
                crateT[best] = time;
                return;
            case C_BOUNCE:
                vy = 12.5f; crateT[best] = time; bounceBoost = 0.6f;     // stessa altezza che si tenga premuto il salto o no
                break;
            case C_TNT:
                if (crateT[best] <= 0) crateT[best] = 0.001f;
                vy = JUMP_V; bounceBoost = com.valeriodipaolo.platformgame.core.Fx.bounce3D();
                break;
            case C_NITRO:
                explode(best);
                return;
            default:
                fx(best % W - HALF + 0.5f, py, best / W + 0.5f, FX_STOMP, py - 0.02f);   // effetto solo se la cassa si rompe davvero
                breakCrate(best);
                vy = JUMP_V; bounceBoost = com.valeriodipaolo.platformgame.core.Fx.bounce3D();                                 // rimbalzo come un salto singolo
                break;
        }
        onGround = false;
        coyote = jumpBuffer = 0;
        airJumps = 1;
    }

    private void stepIsland(float dt) {
        for (int i = booms.size() - 1; i >= 0; i--) {
            float[] bm = booms.get(i);
            if ((bm[2] += dt) > 0.7f) { booms.remove(i); continue; }
            // riccio: l'onda parte piccola e si allarga in 0,3 s fino a BURR_R; ferisce solo chi è a terra dentro l'onda in quel momento
            if (bm.length > 4 && bm[4] == 1 && bm[2] < 0.22f && state == PLAYING) {
                float r = 0.6f + (BURR_R - 0.6f) * bm[2] / 0.22f, dx = px - bm[0], dz = pz - bm[1];
                if (dx * dx + dz * dz < r * r && py < bm[3] + 0.5f) hurtFrom(bm[0], bm[3] + 0.2f, bm[1]);
            }
        }
        for (int i = wrecks.size() - 1; i >= 0; i--) if ((wrecks.get(i)[3] += dt) > WRECK_LIFE) wrecks.remove(i);
        if (crateDrop != null) { int a = Math.max(0, zi(pz) - 30) * W, b = Math.min(length, zi(pz) + 30) * W; for (int k = a; k < b; k++) if (crateDrop[k] > 0f) crateDrop[k] = Math.max(0f, crateDrop[k] - 8f * dt); }
        if (crateKind != null) {
            boolean cart = inCart();
            int z0 = Math.max(0, zi(pz) - 30), z1 = Math.min(length - 1, zi(pz) + 30);
            for (int k = z0 * W; k < (z1 + 1) * W; k++) {
                if (!crate[k]) continue;
                if (crateKind[k] == C_TNT || crateKind[k] == C_NITRO) {
                    if (crateT[k] > 0 && (crateT[k] += dt) >= TNT_FUSE) explode(k);
                }
                if (crateKind[k] == C_NITRO && crate[k]) {      // l'instabile scoppia anche solo sfiorandola di lato
                    float dx = Math.abs(k % W - HALF + 0.5f - px), dz = Math.abs(k / W + 0.5f - pz);
                    float mx = cart ? 0.5f + R - 0.07f : 0.5f + R + 0.04f;     // in carrello conta solo l'urto vero: cambiare binario accanto non la fa scoppiare
                    if (dx < mx && dz < 0.5f + R + 0.04f && py < 0.98f) explode(k);
                }
            }
        }
        for (float[] l : lasers) {                           // barriera laser accesa: ferisce chi la attraversa senza saltarla
            if (laserOn(l, time) < 1f || Math.abs(l[0] + 0.5f - pz) > 0.5f + R * 0.6f || py > 0.85f) continue;
            if (l[3] >= 0 && xi(px) == (int) l[3]) continue;
            hurtFrom(px, py + 0.45f, l[0] + 0.5f);
        }
        for (float[] c : crushers) {                         // pestello: schiaccia chi è sotto quando cade
            if (Math.abs(c[1] + 0.5f - pz) > 1.5f) continue;
            float bx = c[0] - HALF + 0.5f, bz = c[1] + 0.5f, bot = floorAt((int) c[0], (int) c[1]) + crusherBottom(c, time);
            float ox = 0.5f + R - 0.05f - Math.abs(px - bx), oz = 0.5f + R - 0.05f - Math.abs(pz - bz);
            if (ox <= 0 || oz <= 0 || bot >= py + PLAYER_H - 0.1f) continue;
            boolean falling = crusherBottom(c, time) < crusherBottom(c, time - 0.03f) - 1e-4f;
            if (falling && bot > py + 0.3f) hurtFrom(bx, py + 2f, bz);            // fa male solo piombando dall'alto sulla testa
            else if (ox < oz) px += Math.signum(px - bx == 0 ? 1 : px - bx) * ox;   // fermo o in risalita è un blocco di pietra: ci si sbatte contro
            else pz += Math.signum(pz - bz == 0 ? -1 : pz - bz) * oz;
        }
    }

    private void checkGem() {
        if (gems >= gemTotal && !gemOwned) {
            gemOwned = true;
            fullGem();
            score += 1000;
        }
    }

    void showToast(String s) {
        toast = s;
        toastTime = 2.6f;
    }

    /** Colpo subito da qualcosa che sta in (x, y, z): nemico, ostacolo, esplosione. La botta compare dalla sua parte. */
    void hurtFrom(float x, float y, float z) {
        hsx = x; hsy = y; hsz = z; hsOn = true;
        hurt();
        hsOn = false;
    }

    private float hsx, hsy, hsz;
    private boolean hsOn;

    private void hurt() {
        if (invuln > 0 || state != PLAYING) return;
        hurtT = 0;                                          // colpo subito: botta nel punto dell'urto, il robot lampeggia bianco, fermo-immagine
        float hx = px, hy = py + 0.75f, hz = pz, bd = hsOn ? -1f : 9f;   // il punto dell'urto: tra il robot e chi l'ha colpito
        if (hsOn) {                                         // si sa da dove: sul bordo del robot, dalla sua parte
            float dx = hsx - px, dy = hsy - (py + 0.75f), dz = hsz - pz, l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
            hx = px + dx / l * 0.45f; hy = Math.max(py + 0.1f, Math.min(py + 1.25f, py + 0.75f + dy / l * 0.6f)); hz = pz + dz / l * 0.45f;
        }
        for (Enemy3 e : enemies) {
            if (e.dead || e.flung) continue;
            float dx = e.x - px, dz = e.z - pz, d = dx * dx + dz * dz;
            if (d < bd) {
                bd = d; float l = Math.max(0.01f, (float) Math.sqrt(d));
                hx = px + dx / l * 0.42f; hz = pz + dz / l * 0.42f;
                hy = Math.max(py + 0.3f, Math.min(py + 1.1f, e.y + 0.4f));
            }
        }
        fx(hx, hy, hz, FX_HURT, py);
        int hl = com.valeriodipaolo.platformgame.core.Fx.hurt;
        hitStop = Math.max(hitStop, com.valeriodipaolo.platformgame.core.Fx.hurtStop(hl));
        shake = Math.max(shake, com.valeriodipaolo.platformgame.core.Fx.hurtShake(hl));
        hp--;
        if (hp <= 0) {
            die();
        } else {
            invuln = INVULN;
            vy = 6f;
            vz = -4f;
            vx = 0;
            onGround = false;
        }
    }

    void die() {
        if (state != PLAYING) return;
        vaultT = -1f;
        state = DYING;
        stateTime = 0;
        hp = Math.max(0, hp - 1);                           // una caduta costa come un colpo
        deaths++;
        vx = vz = 0;
        vy = 9f;
    }

    private void stepGate(float dt) {
        if (pz > flagZ - 30f && gateOpen < 1f) gateOpen = Math.min(1f, gateOpen + dt * 0.8f);      // si apre già quando lo si vede da lontano
        if (state == PLAYING && gateOpen > 0.6f && pz >= flagZ + 3.4f) win();
    }

    /**
     * Dissolvenza nel buio del portone (0..1): cresce mentre il robot attraversa la soglia e a livello finito copre tutto,
     * come nel 2D dove il robot sparisce nell'oscurità.
     */
    public float fade() {
        if (mini != null) return 0f;
        if (sky != null) return state == WON ? Math.min(0.6f, stateTime) : 0f;
        if (state == WON) return Math.min(1f, 0.8f + stateTime / 0.6f * 0.2f);
        if (state != PLAYING || gateOpen < 0.6f) return 0f;
        float u = (pz - (flagZ + 0.2f)) / 3.2f;
        return u <= 0 ? 0f : Math.min(0.8f, u * u * (3 - 2 * u) * 0.8f);
    }

    private void win() {
        state = WON;
        stateTime = 0;
        save.won(id);
        score += 500;
        vx = 0;
        vz = inCart() ? Math.max(2.5f, cartSpeed(pz)) : 2.5f;      // continua nel buio: a piedi camminando, nelle corse alla stessa velocità
        spinActive = false;
    }
}
