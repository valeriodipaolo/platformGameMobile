package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/** Stato e regole del gioco. Unità: caselle e secondi. */
public final class Game {
    public static final int PLAYING = 0, DYING = 1, WON = 2, GAME_OVER = 3;

    private static final float STEP = 1f / 120f;
    // Comandi: accelerazione e frenata molto rapide, così il personaggio parte e si ferma quando lo vuoi tu.
    private static final float MAX_SPEED = 8f, ACCEL = 110f, FRICTION = 110f;
    // In aria si comanda come a terra: ci si gira, si torna indietro, lasciando la direzione si cade dritti.
    private static final float AIR_ACCEL = 95f, AIR_FRICTION = 70f;
    // Salto: tenendo premuto sale a circa 5 caselle, con un tocco breve a circa 2,5.
    private static final float JUMP_V = 19.5f, GRAVITY = 75f, GRAVITY_HOLD = 38f, MAX_FALL = 22f;
    // Doppio salto: una seconda pressione in aria, salendo o cadendo; anch'esso più alto tenendo premuto.
    private static final float AIR_JUMP_V = 17.5f;
    // Planata: con la giravolta in aria si scende lentamente.
    private static final float GLIDE_FALL = 2.5f;
    private static final float INVULN = 2f;
    private static final float ENEMY_SPEED = 2.0f;
    public static final float BUMP_TIME = 0.18f;
    /**
     * Giravolta: un tocco dura almeno SPIN_MIN secondi, tenendo premuto continua fino a SPIN_MAX; poi serve
     * SPIN_COOLDOWN prima di rifarla. In aria fa planare.
     */
    public static final float SPIN_MIN = 0.4f, SPIN_MAX = 1.3f, SPIN_COOLDOWN = 0.4f;
    private static final float SPIN_SPEED = 1.35f, SPIN_REACH = 0.3f, SPIN_RATE = 19f;

    public final Save save;
    /** Numero del livello 2D in corso: 1 (prato) o 3 (autunno). */
    public final int levelNo;
    public Level level;
    public final Body player = new Body();
    public final List<Enemy> enemies = new ArrayList<Enemy>();
    /** Pezzi di gemma ancora da raccogliere: {x, y} della casella. */
    public final List<float[]> shards = new ArrayList<float[]>();
    /** Oggetti che schizzano fuori dalle casse: {x, y, vy, età, tipo (0 gemma, 1 gettone d'oro)}. */
    public final List<float[]> pops = new ArrayList<float[]>();
    /** Colpi a segno, per l'effetto visivo (come nel 3D): {x, y, età, tipo (FX_STOMP dall'alto o da sotto, FX_SPIN giravolta), direzione x}. */
    public final List<float[]> hits = new ArrayList<float[]>();
    public static final int FX_STOMP = 0, FX_SPIN = 1, FX_GEM = 2, FX_COIN = 3, FX_HURT = 4, FX_DUD = 5;
    /** Secondi dal colpo subito (per il bordo rosso dello schermo). */
    public float hurtT = 99f;
    /** Dopo un rimbalzo su cassa o nemico: sale come un salto tenuto premuto. */
    private float bounceBoost;
    public static final float FX_LIFE = 0.7f;

    void fx(float x, float y, int kind) {
        hits.add(new float[] {x, y, 0, kind, facing});
        if (kind == FX_SPIN) hitStop = Math.max(hitStop, Fx.hitStop(Fx.spin));
    }
    /** Gettone d'oro ancora da prendere in un punto del livello {x, y}, oppure null; coinFoe = il nemico che lo porta addosso. */
    public float[] coin;
    public Enemy coinFoe;
    /** Apertura del portone di fine livello (0..1): si apre da solo all'arrivo. */
    public float gateOpen;
    /** Varcata la soglia del portone: i comandi non contano più e il personaggio entra da solo, camminando. */
    public boolean entering;
    private static final float ENTER_SPEED = 3.2f;
    /** Posizione del muro di fuoco (NaN = nessun fuoco in questo livello). */
    public float fireX = Float.NaN;
    /** Piattaforme che crollano: {x, y, tempo trascorso da quando ci si sta sopra}; e quelle già crollate, da rimettere alla ripartenza. */
    private final List<float[]> crumbling = new ArrayList<float[]>();
    private final List<int[]> collapsed = new ArrayList<int[]>();
    public static final float CRUMBLE_DELAY = 0.55f;
    /** Lancio dei fiori a molla (caselle/s verso l'alto) e ultima molla usata, per l'animazione: posizione e secondi trascorsi. */
    private static final float SPRING_V = 24.5f, SPRING_VX = 11f;
    /**
     * Nuoto: si va piano (la metà della corsa); il salto in acqua non serve, si sale solo con la giravolta (SWIM_RISE finché gira) e,
     * se la testa è già fuori, la giravolta fa il balzo sulla riva (SWIM_LEAP). Lasciato andare, si affonda piano.
     */
    private static final float SWIM_SPEED = 3.1f, SWIM_ACCEL = 14f, SWIM_FRICTION = 6f, SWIM_RISE = 5.2f, SWIM_LEAP = 13.5f, SWIM_SINK = 2.6f;
    /** Il robot è in acqua (per la posa e per il disegno). */
    public boolean swimming;
    public int springTx = -1, springTy = -1;
    public float springAge = 9f;
    private float springBoost;
    public int bumpTx = -1, bumpTy = -1;
    public float bumpAge;

    public int state, score, hp;
    /** Quante volte si è caduti (o si è finiti i punti vita) in questa partita. */
    public int deaths;
    /** I massimi con cui comincia ogni livello (vedi Save), e le vite rimaste; le vite extra stanno nel salvataggio. */
    public int maxHp = 1, maxLives = 1, lives;
    public int spare() { return save.spare(); }
    /** Finiti i punti vita se ne va una vita: prima quelle del livello, poi quelle extra. Se ne restano si continua coi punti vita pieni. */
    private boolean another() {
        if (lives >= Story.ENDLESS) { hp = maxHp; return true; }
        if (lives > 0) lives--; else save.useSpare();
        if (lives + save.spare() <= 0) return false;
        hp = maxHp; return true;
    }
    /** Pezzi di gemma presi in questa partita, e quanti ce ne sono in tutto (monete sparse più casse bonus). */
    public int gems, gemTotal;
    /**
     * Collezionabili ottenuti in questa partita: si azzerano quando si ricomincia il livello (non quando si perde una vita
     * e si riparte dal punto sicuro). Il record di quelli mai ottenuti resta in {@link #save}.
     */
    public boolean coinOwned, gemOwned;
    public String toast;
    public float toastTime;
    /** Secondi di invulnerabilità rimasti dopo un colpo (o dopo la ricomparsa). */
    public float invuln;
    public float stateTime, time, camX, camY, runPhase, spinT, spinCool, spinAngle, swimPhase;
    /** Ultimo doppio salto: posizione dei piedi e secondi rimasti per l'effetto grafico. */
    public float djX, djY, djTime;
    public float viewW = 20;
    public int facing = 1;

    private boolean left, right, jump, jumpWas, spin, spinWas;
    private float jumpBuffer, coyote, acc, checkpointX, checkpointY;
    private boolean spinActive;
    private int airJumps;
    /** A che punto sono le due abilità (vedi Charge). */
    private int spinLv = 2, jumpLv = 2;

    public Game() {
        this(new MemorySave(), 1);
    }

    public Game(Save save) {
        this(save, 1);
    }

    public Game(Save save, int levelNo) {
        this.save = save;
        this.levelNo = levelNo;
        newGame();
    }

    public void newGame() {
        score = 0;
        gems = 0;
        deaths = 0;
        save.begin(); maxHp = save.maxHp(); lives = maxLives = save.maxLives();
        loadLevel();
    }

    /**
     * Chi vola deve incrociare la strada: il suo giro è il tratto di terreno più lungo, senza burroni né salti di quota, attorno a dove l'ha messo il
     * livello (prima diversi volavano sopra i burroni o oltre i muri, dove nessuno li incontra).
     */
    private static void onPath(Level lv, float[] e) {
        int a = (int) Math.max(1, Math.min(e[3], e[0]) - 6), b = (int) Math.min(lv.w - 2, Math.max(e[4], e[0]) + 6), best = 0, b0 = 0, b1 = 0;
        for (int x = a, s = a; x <= b; x++) {
            float g = Foes2D.under(lv, x + 0.5f, e[1] - 0.5f), p = Foes2D.under(lv, x - 0.5f, e[1] - 0.5f);
            if (g > 900f || g < 1.5f) { s = x + 1; continue; }
            if (p > 900f || Math.abs(g - p) > 1.05f) s = x;
            int len = Math.min(13, x - s), in = Math.min(x, (int) Math.max(e[4], e[0])) - Math.max(s, (int) Math.min(e[3], e[0]));
            if (len >= 5 && len * 2 + in > best) { best = len * 2 + in; b1 = x; b0 = x - len; }
        }
        if (best > 0) { e[3] = b0 + 0.3f; e[4] = b1 - 0.3f; e[0] = Math.max(e[3], Math.min(e[4], e[0])); }
    }

    /** In ogni stagione solo le specie che ci sono anche nel 3D: in primavera niente lumache, in cielo aquile e angioletti (niente temporali né gabbiani), d'estate niente talpe,
     *  pesci, sciami e pigne. false = da togliere. */
    private static boolean sameAs3D(Level lv, float[] e) {
        int t = (int) e[2];
        if (lv.theme == 4 && t == Enemy.SNAIL) e[2] = Enemy.BEETLE;
        if (lv.theme == 0 && (t == Enemy.LAPILLO || t == Enemy.SUNNY || t == Enemy.CHESTNUT)) return false;
        if (lv.theme == 0 && t == Enemy.MOLE) { e[2] = Enemy.BEETLE; e[3] = e[4] = 0; }
        if (lv.theme != 5) return true;
        if (t == Enemy.CROW) { e[2] = Enemy.EAGLE; e[1] -= 1.5f; }
        else if (t == Enemy.STORM || t == Enemy.BEETLE) { float r = 9f; e[2] = Enemy.ANGEL; if (e[4] <= e[3]) { e[3] = e[0] - r; e[4] = e[0] + r; } }
        return true;
    }

    /** Il minigioco in corso, o null nei livelli normali. */
    public Mini mini;

    private void loadLevel() {
        mini = Mini.of(this);
        boolean crated = Levels.crates(levelNo);      // estate e autunno con le casse
        level = mini != null ? mini.level() : FieldLevels.has(levelNo) ? FieldLevels.build(levelNo, crated) : LevelsCharge.has(levelNo) ? LevelsCharge.build(levelNo) : crated && Levels2N.has(levelNo) ? Levels2N.build(levelNo) : levelNo > 24 ? LevelsC.build(levelNo) : levelNo > 12 ? LevelsB.build(levelNo) : levelNo == 11 ? LevelEleven.build() : levelNo == 9 ? LevelNine.build() : levelNo == 7 ? LevelSeven.build() : levelNo == 5 ? LevelFive.build() : levelNo == 3 ? LevelThree.build() : LevelOne.build();
        boolean fresh = crated && Levels2N.has(levelNo), plain = mini != null || level.field || LevelsCharge.has(levelNo) || fresh;      // già finiti così come sono
        if (!plain) Coins2D.place(level, levelNo);
        if (!plain) Caves2D.apply(level, levelNo);                         // sezioni in grotta (sotto la superficie; il gettone di una sfida va dopo)
        if (!plain && !level.tall && !Boolean.getBoolean("noSections")) Sections2D.apply(level, levelNo);      // crepacci, laghi, stagni, nuvole (noSections: solo per gli strumenti da PC)
        if (mini == null && !level.tall && !LevelsCharge.has(levelNo) && !fresh) level.addRelief(levelNo * 7919L + 3);                // salite e discese nei tratti sgombri (dopo il gettone: certi nascondigli cercano le piramidi)
        if (mini == null) level.sealEnd();
        if (!level.tall) for (int y = 1; y < level.h; y++) for (int x = 1; x < level.w - 1; x++) {      // un pendio che finisce contro un gradino lascia una buca a punta: si riempie
            char c = level.get(x, y);
            if ((c == Level.SLOPE_DN && level.get(x + 1, y) == Level.GROUND || c == Level.SLOPE_UP && level.get(x - 1, y) == Level.GROUND) && !level.solid(x, y - 1)) level.set(x, y, Level.GROUND);
        }
        if (crated && !level.field && !fresh) Crates2D.apply(level, levelNo);
        gateOpen = 0;
        entering = false;
        enemies.clear();
        for (int i = level.enemies.size() - 1; i >= 0; i--) { float[] e = level.enemies.get(i); if (e.length > 2 && !sameAs3D(level, e)) level.enemies.remove(i); }
        if (!level.tall) for (float[] e : level.enemies) if (e.length > 2 && e[2] == Enemy.CROW) onPath(level, e);
        for (float[] e : level.enemies) {
            enemies.add(e.length > 2 ? new Enemy(e[0], e[1], (int) e[2], e[3], e[4]) : new Enemy(e[0], e[1]));
            Enemy last = enemies.get(enemies.size() - 1);
            if (level.tall && last.type == Enemy.STAR) {          // meteora vera: parte da fuori schermo e cade sempre nello stesso punto
                last.spotX = e[0]; last.spotY = e[1];
                last.y0 = last.y = e[1] - 15f; last.x0 = last.x = e[0] - last.w / 2 - last.lo * (15f - last.h) / last.hi;
                last.t = (e[0] * 0.41f) % 2.2f; last.mode = 1; if (last.t < 0.5f) last.t = 0.5f;
            }
        }
        for (float[] d : level.drafts) level.shards.removeIf(c -> c[0] + 0.5f > d[0] - 0.4f && c[0] + 0.5f < d[1] + 0.4f && c[1] > d[2] - 2f);      // regola: nelle correnti d'aria che salgono mai gemme
        shards.clear();
        for (float[] c : level.shards) shards.add(new float[] {c[0], c[1]});
        charge = mini != null ? 1f : Charge.start(); drained = charge < 1f; chargeT = 9f;
        boolean spins = Charge.spins(charge) || !level.sparks.isEmpty();         // chi è senza energia e non trova bolle non può girare
        gemTotal = shards.size();
        sparks.clear(); if (drained) for (float[] q : level.sparks) sparks.add(new float[] {q[0], q[1], -1f});
        leaves.clear(); rubble = null; cracked = level.cracked;
        for (float[] m : level.leaves) { leaves.add(new float[] {m[0], m[1], m[2], -1f, 9f}); if (m[2] == 0f && spins) gemTotal++; }
        for (int y = 0; y < level.h; y++) {
            for (int x = 0; x < level.w; x++) if (level.get(x, y) == Level.BONUS || level.get(x, y) == Level.STEEL && spins) gemTotal++;      // senza giravolta le rinforzate non si aprono
        }
        if (mini != null) gemTotal = mini.goal();
        moverPos = new float[level.movers.size() * 2]; sunk = new float[level.movers.size()];
        ride = -1;
        moveRocks();
        coin = level.coin == null ? null : new float[] {level.coin[0], level.coin[1]};
        coinFoe = level.coinFoe >= 0 && level.coinFoe < enemies.size() ? enemies.get(level.coinFoe) : null;
        coinCrate = level.coinCrate == null ? null : level.coinCrate.clone();
        if (coinCrate != null) gemTotal--;               // come nel 3D: quella cassa dà il gettone, non la gemma
        island = 0; room = null;
        if (level.crateRooms || level.crated) saveRoom(1e9f);
        coinOwned = gemOwned = false;      // ricominciando il livello si riparte da zero
        pops.clear();
        hits.clear();
        toast = null;
        toastTime = 0;
        bumpTx = bumpTy = -1;
        player.w = 0.62f;
        player.h = 1.2f;
        checkpointX = level.startX;
        checkpointY = level.startY;
        fireX = level.fireStart;
        crumbling.clear();
        collapsed.clear();
        shots.clear(); booms.clear(); wrecks.clear(); falling.clear();
        springBoost = 0;
        springAge = 9f;
        place(level.startX, level.startY);
        hp = maxHp;
        invuln = 0;
    }

    /** Si parte sempre col robot sul lato sinistro dello schermo, anche quando il livello comincia più indietro: al centro, si capirebbe che lì c'è qualcosa. */
    private static final float START_LEFT = 3f;
    private boolean startHold;

    private void place(float x, float y) {
        player.x = x;
        player.y = y;
        player.vx = player.vy = 0;
        player.onGround = false;
        facing = 1;
        state = PLAYING;
        stateTime = 0;
        jumpBuffer = coyote = 0;
        springBoost = 0;
        spinActive = false;
        spinT = spinCool = 0;
        airJumps = 1;
        djTime = 0;
        camX = mini != null ? (level.w - viewW) / 2 : Math.max(0, Math.min(x - viewW * 0.4f, level.w - viewW));
        startHold = mini == null && x == level.startX && x > 6f; if (startHold) camX = Math.max(0f, x - START_LEFT);
        camY = level.tall ? Math.max(0f, Math.min(level.h - 12f, y + player.h - 8f)) : 0;
        if (level.classic) { if (frame == null) frame = framePath(level); camV = 0f; camFeet = y + player.h; camY = camBase = frameAt(x + player.w / 2); }
        if (level.still) { frameTo = Float.NaN; stepStill(0f); }
        ride = -1; hang = -1; hangOff = 0f; splash = null;
        fallFrom = y;
    }

    /** Per gli strumenti di prova: gli aghi non cadono, si segna solo quali si staccherebbero (stato -1). */
    public boolean probing;
    public float thinT = 9f, thinX, thinY;

    private void stepNeedles(float dt) {
        Body p = player; float cx = p.x + p.w / 2; thinT += dt;
        for (float[] q : level.needles) {
            if (q[4] == 0f) {
                q[6] = q[1]; if (Math.abs(cx - q[0] - 1f) > 1f + q[3] || p.y + p.h < q[1] || p.y > q[1] + q[2] + 9f) continue;
                int f = needleFloor((int) q[0], (int) q[1]); if (p.y + p.h > f + 1.5f + (q[3] > 1f ? 0f : 0f)) continue;      // sotto un altro pavimento non lo si disturba
                if (probing) { q[4] = -1f; continue; } q[4] = 1f; q[5] = q[3] > 1f ? 0.28f : 0.45f;
            } else if (q[4] == 1f) { if ((q[5] -= dt) <= 0f) { q[4] = 2f; q[5] = 0f; } }
            else if (q[4] == 2f) {
                q[5] = Math.min(24f, q[5] + 58f * dt); q[6] += q[5] * dt; float tip = q[6] + q[2]; int fy = (int) Math.floor(tip - 0.9f);
                if (p.x + p.w > q[0] + 0.35f && p.x < q[0] + 1.65f && p.y + p.h > q[6] + 0.8f && p.y < tip) hurtFrom(q[0] + 1f, p.y);
                for (Enemy e : enemies) if (!e.dead && e.active && e.x + e.w > q[0] + 0.2f && e.x < q[0] + 1.8f && e.y + e.h > q[6] + 0.8f && e.y < tip) { e.dead = true; e.flung = true; e.vy = -9f; e.vx = e.x + e.w / 2 > q[0] + 1f ? 4f : -4f; score += 100; }
                boolean hit = false; for (int x = (int) q[0]; x < q[0] + 2; x++) { char c = level.get(x, fy); if (c == Level.THIN) { shatter(x, fy); q[5] *= 0.55f; } else if (level.solid(x, fy)) hit = true; }
                if (hit) plant(q, fy); else if (q[6] > level.h + 2) q[4] = 3f;
            } else if (q[4] == 3f) q[5] += dt;
        }
    }
    private int needleFloor(int x, int y) { int f = y; while (f < level.h && level.solid(x, f)) f++; while (f < level.h && (!level.solid(x, f) || level.get(x, f) == Level.THIN)) f++; return f; }
    private void plant(float[] q, int fy) {
        int top = fy - (int) q[2] + 1; q[6] = top; q[4] = 3f; q[5] = 0f; for (int x = (int) q[0]; x < q[0] + 2; x++) if (level.get(x, top) == Level.EMPTY) level.set(x, top, Level.CLOUD);
    }
    /** La lastra va in pezzi tutta insieme. */
    private void shatter(int x, int y) {
        thinT = 0f; thinX = x; thinY = y; java.util.ArrayDeque<int[]> open = new java.util.ArrayDeque<int[]>(); open.add(new int[] {x, y});
        while (!open.isEmpty()) { int[] c = open.poll(); if (level.get(c[0], c[1]) != Level.THIN) continue; level.set(c[0], c[1], Level.EMPTY); level.broken.add(c); open.add(new int[] {c[0] + 1, c[1]}); open.add(new int[] {c[0] - 1, c[1]}); open.add(new int[] {c[0], c[1] + 1}); open.add(new int[] {c[0], c[1] - 1}); }
    }
    /** Per gli strumenti di prova: l'ago cade subito fino in fondo. */
    public void fell(float[] q) { int x = (int) q[0], y = (int) q[1]; while (y < level.h && level.solid(x, y)) y++; for (; y < level.h; y++) { if (level.get(x, y) == Level.THIN) shatter(x, y); else if (level.solid(x, y)) { plant(q, y); return; } } q[4] = 3f; q[6] = 99f; }
    private void resetNeedles() { for (float[] q : level.needles) { if (q[4] == 3f) for (int x = (int) q[0]; x < q[0] + 2; x++) if (level.get(x, (int) q[6]) == Level.CLOUD) level.set(x, (int) q[6], Level.EMPTY); q[4] = q[5] = 0f; q[6] = q[1]; } for (int[] c : level.broken) level.set(c[0], c[1], Level.THIN); level.broken.clear(); }

    /** Per gli strumenti di prova: vivo e fermo, dovunque lo si metta. */
    public void newLife() { entering = false; if (!level.needles.isEmpty()) resetNeedles(); if (room != null) restoreRoom(); hp = maxHp; place(checkpointX, checkpointY); for (int[] c : collapsed) level.set(c[0], c[1], Level.CRUMBLE); collapsed.clear(); crumbling.clear(); fallFrom = 1e9f; }

    /** Dopo una caduta si riparte dall'ultimo punto sicuro coi punti vita rimasti, tenendo gemme e nemici già eliminati. */
    private void respawn() {
        place(checkpointX, checkpointY);       // alla quota del punto sicuro, non a quella della partenza: su un rialzo si finirebbe dentro il terreno
        invuln = 2.5f; hurtT = 99f;
        if (mini != null) mini.again();
        if (room != null) restoreRoom();
        for (int[] c : collapsed) level.set(c[0], c[1], Level.CRUMBLE);      // i ponti crollati si ricostruiscono
        collapsed.clear();
        crumbling.clear();
        if (!Float.isNaN(fireX)) fireX = Math.min(fireX, checkpointX - 12f);
    }

    public void setInput(boolean left, boolean right, boolean jump) {
        setInput(left, right, jump, false);
    }

    public void setInput(boolean left, boolean right, boolean jump, boolean spin) {
        this.left = left;
        this.right = right;
        this.jump = jump;
        this.spin = spin;
    }

    /** Tocco sullo schermo: dopo la sconfitta ricomincia il livello (a livello completato decide chi ospita il gioco). */
    public void tap() {
        if (overAndReady()) newGame();
    }

    /** Finite le vite: si può scegliere se riprovare o uscire. */
    public boolean overAndReady() { return state == GAME_OVER && stateTime > 1.2f; }

    public boolean spinning() {
        return spinActive;
    }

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

    private void step(float dt) {
        time += dt;
        stateTime += dt;
        if (toastTime > 0) toastTime -= dt;
        if (djTime > 0) djTime -= dt;
        if (invuln > 0) invuln -= dt;
        if (bumpTx >= 0) {
            bumpAge += dt;
            if (bumpAge >= BUMP_TIME) bumpTx = bumpTy = -1;
        }
        hurtT += dt;
        if (splash != null && (splash[2] += dt) > 1f) splash = null;
        for (int i = hits.size() - 1; i >= 0; i--) {
            float[] h = hits.get(i);
            h[2] += dt;
            if (h[2] > FX_LIFE) hits.remove(i);
        }
        for (int i = pops.size() - 1; i >= 0; i--) {
            float[] p = pops.get(i);
            p[2] += 40f * dt;
            p[1] += p[2] * dt;
            p[3] += dt;
            if (p[3] > (p[4] == 1 ? 0.8f : 0.5f)) pops.remove(i);
        }

        if (!level.movers.isEmpty()) ridden();
        if (mini != null) stepWrecks(dt);
        if (mini != null && state == PLAYING) {
            mini.shown += dt;
            if (!mini.waiting) { mini.clock += dt; stepPlayer(dt); if (state == PLAYING) mini.step(dt); }
            else if (mini.shown > 0.4f && (jump && !jumpWas || spin && !spinWas || left || right)) mini.waiting = false;      // il cartello se ne va, quel tocco non fa altro
        } else if (state == PLAYING) {
            stepPlayer(dt);
            stepFire(dt);
            updateCheckpoint();
            stepEnemies(dt);
            pickups();
            stepGate(dt);
        } else if (state == DYING) {
            player.vy += 60f * dt;
            player.y += player.vy * dt;
            if (mini == null) stepEnemies(dt);
            if (stateTime > 1.8f) {
                if (hp > 0 || another()) {
                    respawn();
                } else {
                    state = GAME_OVER;
                    stateTime = 0;
                }
            }
        } else if (state == WON) {
            float target = level.flagBaseY - player.h;
            if (player.y < target) player.y = Math.min(target, player.y + 6f * dt);
        }
        jumpWas = jump;
        spinWas = spin;

        if (mini != null) { camX = (level.w - viewW) / 2; camY = 0f; return; }      // tutto il campo in una schermata, sempre ferma
        float target = player.x + player.w / 2 - viewW * 0.4f;
        if (startHold) { if (target > level.startX - START_LEFT || player.x < level.startX - 1.5f || state != PLAYING) startHold = false; else target = level.startX - START_LEFT; }
        camX += (target - camX) * Math.min(1f, 10f * dt);
        // in verticale: all'aperto la camera sta ferma; sotto la superficie inquadra la grotta intera
        // (sotto la superficie la grotta sta tutta in un'inquadratura: la camera resta ferma, non segue i salti)
        float ty = level.underground(player.x + player.w / 2) && player.y + player.h > level.surfaceH + 0.2f ? level.h - 12f : 0f;
        if (level.underground(player.x + player.w / 2) && level.sectionKind(player.x + player.w / 2) == Level.SEC_FOLLOW)
            ty = Math.max(0f, Math.min(level.h - 12f, player.y + player.h - 8.5f));    // a nuoto la camera segue piano il robot (sul pelo dell'acqua resta su)
        if (level.classic) { stepFrame(dt); camX = Math.max(0, Math.min(camX, level.w - viewW)); return; }
        if (level.tall) {                                               // ferma finché può: si muove quando cambia l'appoggio o il robot sta per uscire dal quadro
            float feet = player.y + player.h;
            if (player.onGround || camAim < 0f) camAim = feet - 8f;
            else { if (feet - camAim > 9.4f) camAim = feet - 9.4f; if (feet - camAim < 3.4f) camAim = feet - 3.4f; }
            ty = Math.max(0f, Math.min(level.h - 12f, camAim));
        }
        camY += (ty - camY) * Math.min(1f, (level.tall ? 5f : 6f) * dt);
        if (level.tall) camY = Math.max(0f, Math.max(Math.min(camY, player.y - 0.9f), Math.min(level.h - 12f, player.y + player.h - 11.4f)));
        camX = Math.max(0, Math.min(camX, level.w - viewW));
    }

    /** Jet attivo (acceso) al tempo t: fase 0..1 del ciclo; acceso nel primo 40%, avviso negli ultimi secondi. */
    public static float jetPower(float[] j, float t) {
        float per = j[2], ph = (t + j[3]) % per, on = per * 0.4f;
        if (ph < on) return Math.min(1f, Math.min(ph / 0.12f, (on - ph) / 0.2f + 0.3f));
        return 0f;
    }

    /** 0..1: quanto manca all'accensione (avviso con braci), solo negli ultimi 0,7 s prima. */
    public static float jetWarn(float[] j, float t) {
        float per = j[2], ph = (t + j[3]) % per, left = per - ph;
        return left < 1.0f ? 1f - left / 1.0f : 0f;
    }

    /** Muro di fuoco, getti di fiamma e piattaforme che crollano. */
    private void stepFire(float dt) {
        Body p = player;
        if (!Float.isNaN(fireX)) {
            float speed = 0, gap = 1e9f;
            for (float[] z : level.fireZones) if (p.x >= z[0]) { speed = z[1]; gap = z.length > 2 ? z[2] : 1e9f; }
            boolean sheltered = level.deep && p.y + p.h > level.surfaceH + 0.5f;                 // sottoterra il fuoco non arriva
            if (sheltered) { speed = 0f; gap = 1e9f; fireX = Math.min(fireX, p.x - 11f); }
            fireX += speed * dt;
            if (gap < 1e8f) fireX = Math.max(fireX, p.x - gap);          // il fuoco non resta mai troppo indietro
            if (p.x + p.w * 0.5f < fireX) { die(); return; }
        }
        for (float[] t : level.thorns) {                              // rovi: pungono chi li tocca
            if (Math.abs(t[0] - p.x) > 2f) continue;
            if (p.x + p.w > t[0] + 0.1f && p.x < t[0] + 0.9f && p.y + p.h > t[1] + 0.3f && p.y < t[1] + 1f) hurtFrom(t[0] + 0.5f, t[1] + 0.7f);
        }
        for (float[] j : level.jets) {
            if (Math.abs(j[0] - p.x) > 3f) continue;
            if (jetPower(j, time) > 0.5f && p.x + p.w > j[0] + 0.2f && p.x < j[0] + 0.8f && p.y + p.h > j[1] - 2.7f && p.y < j[1]) hurtFrom(j[0] + 0.5f, p.y + p.h * 0.7f);
        }
        // piattaforme che crollano: chi ci sta sopra le fa cedere dopo un attimo
        if (p.onGround) {
            int fy = (int) Math.floor(p.y + p.h + 0.02f);
            for (int tx = (int) Math.floor(p.x); tx <= (int) Math.floor(p.x + p.w - 0.001f); tx++) {
                if (level.get(tx, fy) != Level.CRUMBLE) continue;
                boolean known = false;
                for (float[] c : crumbling) if ((int) c[0] == tx && (int) c[1] == fy) known = true;
                if (!known) crumbling.add(new float[] {tx, fy, 0});
            }
        }
        for (int i = crumbling.size() - 1; i >= 0; i--) {
            float[] c = crumbling.get(i);
            c[2] += dt;
            if (c[2] >= CRUMBLE_DELAY) {
                level.set((int) c[0], (int) c[1], Level.EMPTY);
                collapsed.add(new int[] {(int) c[0], (int) c[1]});
                crumbling.remove(i);
            }
        }
    }

    /** Tempo trascorso (secondi) da quando la piattaforma è stata toccata, oppure -1 se intatta. */
    public float crumbleAge(int tx, int ty) {
        for (float[] c : crumbling) if ((int) c[0] == tx && (int) c[1] == ty) return c[2];
        return -1f;
    }

    /** Dove sta adesso ogni masso che viaggia (x, y a coppie), e su quale sta il robot (-1 = nessuno). */
    public float[] moverPos = new float[0];
    public int ride = -1;
    /** Per i semi di soffione: da quanti secondi portano il robot (lasciati, risalgono dov'erano). */
    public float[] sunk = new float[0];
    private float camAim = -1f, fallFrom;
    private final float[] spot = new float[2];

    /** Liana a cui il robot è appeso (-1 = nessuna), pausa prima di poterne prendere un'altra, tonfo nel fiume {x, y, secondi}. */
    public int hang = -1;
    private float hangOff;
    public float[] splash;

    /** Angolo della liana r al tempo t (0 = a piombo). */
    public static float ropeAngle(float[] r, float t) { return r[3] * (float) Math.sin(6.2832f * (t / r[4] + r[5])); }

    /** Passando accanto al nodo in fondo a una liana ci si aggrappa da soli. */
    private void grab() {
        Body p = player;
        for (int i = 0; i < level.ropes.size(); i++) {
            float[] r = level.ropes.get(i);
            float a = ropeAngle(r, time), kx = r[0] + r[2] * (float) Math.sin(a), ky = r[1] + r[2] * (float) Math.cos(a);
            if (Math.abs(p.x + p.w / 2 - kx) > 0.75f || p.y > ky + 0.35f || p.y + p.h < ky - 0.1f || p.onGround) continue;
            hang = i; spinActive = false; springBoost = bounceBoost = 0f; p.vx = p.vy = 0f; airJumps = 1; jumpBuffer = 0f; jumpWas = jump;
            swing();
            return;
        }
    }

    /** Saltando sotto una gru magnetica ci si resta attaccati. */
    static final int MAGNET = 1000;
    private void stick() {
        Body p = player; if (p.onGround) return;
        for (int i = 0; i < level.magnets.size(); i++) {
            float[] m = level.magnets.get(i); float x = Sky2D.crane(m, time), y = m[2] + m[5];
            if (Math.abs(p.x + p.w / 2 - x) > 0.95f || p.y < y - 0.3f || p.y > y + 1.5f) continue;
            hang = MAGNET + i; spinActive = false; springBoost = bounceBoost = 0f; p.vx = p.vy = 0f; airJumps = 1; jumpBuffer = 0f; jumpWas = jump; swing(); return;
        }
    }
    private void ride(float[] m) {
        Body p = player; float x = Sky2D.crane(m, time), y = m[2] + m[5] + 0.12f, v = (Sky2D.crane(m, time + 0.02f) - x) / 0.02f;
        p.x += (x - p.w / 2 - p.x) * 0.35f; p.y += (y - p.y) * 0.35f; p.onGround = false; fallFrom = p.y; if (right != left) facing = right ? 1 : -1;
        if (jump && !jumpWas) { float dir = (right ? 1 : 0) - (left ? 1 : 0); p.vx = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, v + dir * 6f)); p.vy = -9f; hang = -1; hangOff = 0.55f; airJumps = 1; jumpBuffer = coyote = 0f; }
    }

    /** Appesi: si va con la liana; il salto lascia la presa con la spinta che la liana ha in quel momento. */
    private void swing() {
        if (hang >= MAGNET) { ride(level.magnets.get(hang - MAGNET)); return; }
        Body p = player;
        float[] r = level.ropes.get(hang);
        float a = ropeAngle(r, time), va = r[3] * 6.2832f / r[4] * (float) Math.cos(6.2832f * (time / r[4] + r[5]));
        p.x = r[0] + r[2] * (float) Math.sin(a) - p.w / 2; p.y = r[1] + r[2] * (float) Math.cos(a) - 0.25f; p.onGround = false; fallFrom = p.y;
        if (right != left) facing = right ? 1 : -1;
        if (jump && !jumpWas) {
            float dir = (right ? 1 : 0) - (left ? 1 : 0);
            p.vx = Math.max(-SPRING_VX, Math.min(SPRING_VX, va * r[2] * (float) Math.cos(a) * 1.15f + dir * 4f));
            p.vy = -JUMP_V * 0.92f; springBoost = 0.45f; hang = -1; hangOff = 0.45f; airJumps = 1; jumpBuffer = coyote = 0f;
        }
    }

    private void moveRocks() {
        for (int i = 0; i < level.movers.size(); i++) { Sky2D.at(level.movers.get(i), time, spot); if (sunk[i] > 0f) { float[] m = level.movers.get(i); spot[0] += m[5] * sunk[i]; spot[1] += m[6] * sunk[i]; } moverPos[i * 2] = spot[0]; moverPos[i * 2 + 1] = spot[1]; }
    }

    /** Sono nati appoggi nuovi (MiniClimb): si allunga la tabella delle posizioni. */
    void regrow() { moverPos = java.util.Arrays.copyOf(moverPos, level.movers.size() * 2); sunk = new float[level.movers.size()]; for (int i = 0; i < level.movers.size(); i++) { Sky2D.at(level.movers.get(i), time, spot); moverPos[i * 2] = spot[0]; moverPos[i * 2 + 1] = spot[1]; } }

    /** I massi fanno il loro passo; chi ci sta sopra lo fa con loro, se non c'è roccia in mezzo. */
    private void ridden() {
        for (int i = 0; i < sunk.length; i++) if (level.movers.get(i)[0] == Sky2D.SEED) sunk[i] = i == ride ? Math.min(level.movers.get(i)[7], sunk[i] + STEP) : Math.max(0f, sunk[i] - 1.6f * STEP);
        float ox = ride >= 0 ? moverPos[ride * 2] : 0f, oy = ride >= 0 ? moverPos[ride * 2 + 1] : 0f;
        moveRocks();
        if (ride < 0) return;
        float dx = moverPos[ride * 2] - ox, dy = moverPos[ride * 2 + 1] - oy;
        Body p = player;
        int ty0 = (int) Math.floor(p.y + dy), ty1 = (int) Math.floor(p.y + dy + p.h - 0.01f), tx = (int) Math.floor(dx > 0 ? p.x + dx + p.w : p.x + dx);
        boolean wall = false;
        for (int y = ty0; y <= ty1; y++) if (level.solid(tx, y)) wall = true;
        if (!wall) p.x += dx;
        p.y += dy;
    }

    /** Arriva con i piedi su un masso che viaggia? Da sotto e di lato ci si passa. */
    private void landRocks(float before) {
        Body p = player;
        int on = -1;
        for (int i = 0; i < level.movers.size(); i++) {
            float x = moverPos[i * 2], y = moverPos[i * 2 + 1], w = level.movers.get(i)[3];
            if (p.vy < 0f || p.x + p.w < x + 0.1f || p.x > x + w - 0.1f) continue;
            if (before <= y + 0.14f && p.y + p.h >= y - 0.002f) { p.y = y - p.h; p.vy = 0f; p.onGround = true; on = i; break; }
        }
        ride = on;
    }

    /** C'è acqua in quel punto? Quella ferma del livello o quella della marea. */
    boolean wet(float x, float y) {
        if (level.water((int) Math.floor(x), (int) Math.floor(y))) return true;
        for (float[] t : level.tides) if (x >= t[0] && x <= t[1] && y > Sky2D.tide(t, time)) return true;
        return false;
    }
    private boolean mired() { Body p = player; int x = (int) Math.floor(p.x + p.w / 2); return level.get(x, (int) Math.floor(p.y + p.h - 0.12f)) == Level.QUICK; }

    /** Presse: chi ci sta sotto quando picchiano perde un colpo; di lato sono un muro, sopra ci si sta. */
    private void stepPresses(float dt) {
        Body p = player;
        for (float[] q : level.presses) {
            float x0 = q[0], x1 = q[0] + q[1], bot = Sky2D.press(q, time), top = bot - q[6];
            if (p.x + p.w <= x0 + 0.04f || p.x >= x1 - 0.04f || p.y >= bot || p.y + p.h <= top) continue;
            float in = bot - p.y;                                       // quanto il fondo è entrato nella testa
            if (p.y + p.h - top < 0.5f && p.vy >= 0f) { p.y = top - p.h; p.vy = 0f; p.onGround = true; continue; }
            if (Sky2D.slamming(q, time) && in < 2.2f) { hurtFrom((x0 + x1) / 2, bot); }
            if (in < 0.45f && !p.onGround && p.vy < 0f) { p.y = bot; p.vy = 0f; continue; }      // capocciata
            boolean l = p.x + p.w / 2 < (x0 + x1) / 2; p.x = l ? x0 + 0.03f - p.w : x1 - 0.03f; if (l ? p.vx > 0 : p.vx < 0) p.vx = 0f;
        }
        for (float[] q : level.rollers) { float u = Sky2D.roll(q, time); if (u < 0f) continue; float cx = q[0] + (q[1] - q[0]) * u, cy = q[2] - Sky2D.ROLL, dx = Math.max(0f, Math.abs(p.x + p.w / 2 - cx) - p.w * 0.4f), dy = Math.max(0f, Math.max(p.y + 0.15f - cy, cy - p.y - p.h + 0.05f)); if (dx * dx + dy * dy < 0.72f && Math.min(u, 1f - u) * Math.abs(q[1] - q[0]) > 1f) hurtFrom(cx, cy); }
        for (float[] b : level.beams) if (Sky2D.beam(b, time) == 1f && p.x + p.w > b[0] + 0.32f && p.x < b[0] + 0.68f && p.y + p.h > b[1] && p.y < b[2]) hurtFrom(b[0] + 0.5f, p.y + p.h / 2);
    }

    /** Nei camini: 0 = no, altrimenti da che parte è la parete a cui ci si tiene; wallT = ancora per quanto si può spingersi via, kickT = appena spinti (la levetta verso la stessa parete non conta). */
    public int cling;
    private int wallSide;
    private float wallT, kickT;
    private void flue(float dt, float dir) {
        Body p = player; cling = 0; wallT -= dt; if (kickT > 0f) kickT -= dt; if (p.onGround || swimming) { wallT = 0f; return; }
        float mid = p.y + p.h * 0.45f, cx = p.x + p.w / 2;
        for (int[] q : level.flues) if (cx > q[0] - 0.1f && cx < q[1] + 1.1f && mid > q[2] && mid < q[3] + 1f)
            for (int d = -1; d <= 1; d += 2) { int tx = (int) Math.floor(d > 0 ? p.x + p.w + 0.10f : p.x - 0.10f); if (dir != -d && kickT <= 0f && level.solid(tx, (int) Math.floor(mid))) { wallSide = d; wallT = 0.13f; if (p.vy > 0f) { cling = d; p.vy = Math.min(p.vy, 2.6f); if (p.vy < 1f) p.vy = 1f; facing = -d; } } }
        if (wallT > 0f && jumpBuffer > 0f) { p.vy = -17.5f; p.vx = -wallSide * MAX_SPEED; facing = -wallSide; jumpBuffer = coyote = wallT = 0f; kickT = 0.18f; cling = 0; fallFrom = p.y; fx(cx + wallSide * 0.3f, p.y + p.h * 0.7f, FX_STOMP); }
    }

    private void stepPlayer(float dt) {
        Body p = player;
        if (entering) { left = false; right = true; jump = false; spin = false; spinActive = false; }   // entra da solo nel portone

        spinLv = Charge.spin(charge, mini != null); jumpLv = Charge.jump(charge, mini != null);
        // giravolta: parte con un tocco, dura almeno SPIN_MIN e continua finché si tiene premuto (al massimo SPIN_MAX)
        if (spinActive) {
            spinT += dt;
            spinAngle += SPIN_RATE * dt;
            if (spinT >= Charge.lasts(spinLv, SPIN_MAX) || (spinT >= SPIN_MIN && !spin)) {
                spinActive = false;
                spinCool = SPIN_COOLDOWN;
            }
        } else if (spinCool > 0) {
            spinCool -= dt;
        } else if (spin && !spinWas && !Charge.spins(charge) && !swimming) {      // senza energia non c'è né giravolta né bottone: non succede niente
        } else if (spin && !spinWas) {
            spinActive = true;
            spinT = 0;
            spinAngle = 0;
        }
        if (hangOff > 0f) hangOff -= dt;
        if (hang >= 0) { swing(); return; }
        if (!level.ropes.isEmpty() && hangOff <= 0f) grab();
        if (hang < 0 && !level.magnets.isEmpty() && hangOff <= 0f) stick();
        if (hang >= 0) return;
        boolean inWater = wet(p.x + p.w / 2, p.y + p.h * 0.55f);
        swimming = inWater;
        float maxSpeed = spinActive ? MAX_SPEED * SPIN_SPEED : MAX_SPEED;
        if (inWater) maxSpeed = SWIM_SPEED;
        boolean flung = springBoost > 0 && !p.onGround;               // lanciato dal fiore: tiene la velocità fino all'atterraggio
        if (flung) maxSpeed = Math.max(maxSpeed, SPRING_VX);
        if (entering) maxSpeed = ENTER_SPEED;                     // camminando, non di corsa

        float dir = (right ? 1 : 0) - (left ? 1 : 0); if (kickT > 0f && dir == wallSide) dir = 0;
        if (dir != 0) {
            float a = inWater ? SWIM_ACCEL : p.onGround ? ACCEL : AIR_ACCEL;
            if (dir * p.vx < 0) a *= p.onGround ? 2f : 1.5f;      // inversione più reattiva
            p.vx += dir * a * dt;
            if (!flung) facing = dir > 0 ? 1 : -1;
        } else if (!flung) {
            float f = (inWater ? SWIM_FRICTION : p.onGround ? FRICTION : AIR_FRICTION) * dt;
            if (Math.abs(p.vx) <= f) p.vx = 0; else p.vx -= Math.signum(p.vx) * f;
        }
        boolean mud = !inWater && mired();
        if (mud) maxSpeed *= 0.42f;
        p.vx = Math.max(-maxSpeed, Math.min(maxSpeed, p.vx));

        // salto: un po' di tolleranza se si preme poco prima di toccare terra o poco dopo il bordo
        boolean press = jump && !jumpWas;
        jumpBuffer = press ? 0.2f : jumpBuffer - dt;
        coyote = p.onGround ? 0.14f : coyote - dt;
        if (p.onGround || inWater) airJumps = 1;
        if (!Charge.doubles(charge) || mini != null && mini.hops()) airJumps = 0;
        if (!level.flues.isEmpty()) { flue(dt, (right ? 1 : 0) - (left ? 1 : 0)); if (kickT == 0.18f) press = false; }
        if (inWater) {                                          // a nuoto il salto non c'è: si sale con la giravolta
            boolean out = !wet(p.x + p.w / 2, p.y + 0.15f);
            if (jump && out) p.vy = -SWIM_LEAP;                          // anche col salto: a testa fuori è il balzo sulla riva, sotto è una bracciata in su
            else if (jump && p.vy > -SWIM_RISE) p.vy = Math.max(-SWIM_RISE, p.vy - 40f * dt);
            jumpBuffer = coyote = 0;
            swimPhase += dt * (0.8f + 0.9f * Math.abs(p.vx) / SWIM_SPEED + (spinActive ? 0.8f : 0f));   // bracciate più svelte se si va
            if (spinActive) {
                boolean headOut = !wet(p.x + p.w / 2, p.y + 0.15f);
                if (headOut && spinT < 0.25f) { p.vy = -SWIM_LEAP; spinT = 9f; }      // testa fuori: un balzo sulla riva
                else p.vy = Math.min(p.vy, -SWIM_RISE);
            }
        } else if (jumpBuffer > 0 && coyote > 0) {
            p.vy = Math.min(p.vy, mini != null && mini.hops() ? -11f : -JUMP_V);              // appena lanciati dal fiore a molla il salto non deve frenare la spinta
            jumpBuffer = coyote = 0;
        } else if (press && !p.onGround && airJumps > 0 && p.vy > -AIR_JUMP_V && (jumpLv > 1 || p.vy < 0)
                && !(p.vy > 0 && level.solid((int) Math.floor(p.x + p.w / 2), (int) Math.floor(p.y + p.h + 0.5f)))) {   // salendo più veloci (molla) il doppio salto resta da parte
            // doppio salto: sempre, salendo o cadendo; solo a mezzo passo da terra il tocco aspetta l'atterraggio e diventa un salto pieno
            p.vy = -AIR_JUMP_V;
            airJumps--;
            jumpBuffer = 0;
            djX = p.x + p.w / 2;
            djY = p.y + p.h;
            djTime = 0.3f;
        }

        if (inWater) {                                             // in acqua si sale piano e si affonda piano
            if (!spinActive) p.vy = Math.min(SWIM_SINK, p.vy + (p.vy < 0 ? 15f : 9f) * dt);
        } else if (spinActive && spinLv > 1 && !p.onGround && p.vy >= 0) {              // planata
            if (p.vy > GLIDE_FALL) p.vy = Math.max(GLIDE_FALL, p.vy - 60f * dt);
            else p.vy = Math.min(GLIDE_FALL, p.vy + GRAVITY * dt);
        } else {
            // tenendo premuto si sale più in alto
            p.vy = Math.min(MAX_FALL, p.vy + ((p.vy < 0 && (jump || springBoost > 0 || bounceBoost > 0)) ? GRAVITY_HOLD : GRAVITY) * dt);
            if (bounceBoost > 0) bounceBoost -= dt;
        }

        if (mud) {                                                      // nelle sabbie si scende piano; ogni salto è una spinta, e dal bordo ci si tira fuori
            if (press) p.vy = -10.5f; else p.vy = Math.min(p.vy + 30f * dt, 1.15f); if (p.vy < 0f) p.vy = Math.min(0f, p.vy + 14f * dt); airJumps = 1; p.onGround = false; fallFrom = p.y;
            int qx = (int) Math.floor(p.x + p.w / 2), qf = (int) Math.floor(p.y + p.h + 0.05f);
            if (level.get(qx, (int) Math.floor(p.y + 0.25f)) == Level.QUICK && (level.get(qx, qf) == Level.QUICK || level.solid(qx, qf))) { die(); return; }      // dove sotto è vuoto ci si passa attraverso
        }

        blown = false;
        for (float[] d : level.drafts) {                                // corrente: solleva, e con la giravolta si scende
            float cx = p.x + p.w / 2;
            if (cx < d[0] || cx > d[1] || p.y + p.h < d[2] || p.y > d[3]) continue;
            if (spinActive) p.vy = Math.min(7f, p.vy + 120f * dt); else p.vy = Math.max(-11f, p.vy - 150f * dt);
            airJumps = 1; p.onGround = false; fallFrom = p.y; blown = true;
        }
        boolean wasGround = p.onGround;
        float fallV = p.vy;
        float drift = 0;                                               // la corrente del torrente trascina chi nuota
        if (inWater) for (float[] cu : level.currents) if (p.x + p.w / 2 >= cu[0] && p.x + p.w / 2 < cu[1] + 1) drift = cu[2];
        for (Enemy e : enemies) if (e.type == Enemy.TWISTER && !e.dead) {      // il tornado tira a sé
            float ex = e.x + e.w / 2 - p.x - p.w / 2, ey = e.y + e.h - p.y - p.h;
            if (Math.abs(ex) < 6f && Math.abs(ex) > 0.3f && ey > -2f && ey < 5f) drift += Math.signum(ex) * 3.4f * (1f - Math.abs(ex) / 6f);
        }
        for (float[] b : level.belts) if (p.onGround && p.x + p.w / 2 >= b[0] && p.x + p.w / 2 < b[1] + 1 && Math.abs(p.y + p.h - b[2]) < 0.06f) drift += b[3];
        for (float[] u : level.gusts) if (p.x + p.w / 2 >= u[0] && p.x + p.w / 2 < u[1]) drift += u[4] * Sky2D.gust(u, time) * (p.onGround ? 0.55f : 1f);
        p.vx += drift;
        float before = p.y + p.h;
        p.move(level, dt);
        p.vx -= drift;
        if (!level.movers.isEmpty()) landRocks(before);
        if (!level.presses.isEmpty() || !level.beams.isEmpty()) stepPresses(dt);
        if (!level.needles.isEmpty()) stepNeedles(dt);
        for (float[] r : level.rivers) if (p.x + p.w / 2 >= r[0] && p.x + p.w / 2 < r[1] && p.y + p.h > r[2] + 0.55f) { splash = new float[] {p.x + p.w / 2, r[2], 0f}; die(); return; }
        if (level.tall) { if (p.onGround || p.vy < 0f) fallFrom = p.y; else if (p.y - fallFrom > 24f) die(); }
        if (p.headTx >= 0) {                                        // capocciata: il colpo sotto la cassa (sulla rinforzata, a vuoto)
            char hc = level.get(p.headTx, p.headTy);
            if (hitBlock(p.headTx, p.headTy)) fx(p.headTx + 0.5f, p.headTy + 1f, FX_STOMP);
            else if (hc == Level.STEEL) fx(p.headTx + 0.5f, p.headTy + 1f, FX_DUD);
        }
        if (p.onGround && !wasGround && fallV > 2f) {                 // atterrando sopra una cassa la si apre e si rimbalza
            int fy = (int) Math.floor(p.y + p.h + 0.02f);
            boolean opened = false, steel = false;
            for (int tx = (int) Math.floor(p.x); tx <= (int) Math.floor(p.x + p.w - 0.001f); tx++) {
                char c = level.get(tx, fy);
                if (c == Level.BONUS || (c == Level.STEEL && spinActive)) { hitBlock(tx, fy); opened = true; fx(tx + 0.5f, fy, FX_STOMP); }
                else if (c == Level.STEEL && !steel && fallV > 5f) { hitBlock(tx, fy); fx(p.x + p.w / 2, fy, FX_DUD); steel = true; }     // rinforzata: resta chiusa, scintille (il robot ci resta sopra)
            }
            if (opened) { p.vy = -JUMP_V; bounceBoost = Fx.bounce2D(); p.onGround = false; airJumps = 1; coyote = 0; }     // rimbalzo alto quanto un salto vero
        }
        if (spinActive) {                                           // la giravolta apre le casse che tocca, anche le rinforzate e il mattoncino segreto
            for (int ty = (int) Math.floor(p.y - SPIN_REACH); ty <= (int) Math.floor(p.y + p.h + SPIN_REACH); ty++)
                for (int tx = (int) Math.floor(p.x - SPIN_REACH); tx <= (int) Math.floor(p.x + p.w + SPIN_REACH); tx++) {
                    char c = level.get(tx, ty);
                    if ((c == Level.STEEL || c == Level.BONUS || c == Level.SECRET) && hitBlock(tx, ty)) fx(tx + 0.5f, ty + 0.5f, FX_SPIN);     // anche il mattoncino col gettone
                }
        }
        if (springBoost > 0) springBoost -= dt;
        springAge += dt;
        if (p.onGround) {                                           // fiore a molla: rimbalzo alto, tenendo la salita lenta come con il salto premuto
            int fy = (int) Math.floor(p.y + p.h + 0.02f);
            for (int tx = (int) Math.floor(p.x); tx <= (int) Math.floor(p.x + p.w - 0.001f); tx++) {
                if (level.get(tx, fy) != Level.SPRING) continue;
                p.vy = -SPRING_V;
                p.vx = facing * SPRING_VX;                                 // il fiore lancia in avanti, nella direzione in cui guarda il robot
                p.onGround = false;
                coyote = jumpBuffer = 0;
                airJumps = 1;
                springBoost = 1.2f;
                springTx = tx;
                springTy = fy;
                springAge = 0;
                fx(tx + 0.5f, fy, FX_STOMP);
                break;
            }
        }
        if (p.onGround && Math.abs(p.vx) > 0.3f) runPhase += Math.abs(p.vx) * dt * 1.0f;
        if (p.y > level.h + 1 || p.y > level.surfaceH + 1 && !level.underground(p.x + p.w / 2)) die();   // il burrone; sotto le grotte si va giù
    }

    /** Ricorda l'ultimo punto di terreno solido e largo, lontano dai burroni, da cui ripartire. */
    private void updateCheckpoint() {
        Body p = player;
        if ((level.crateRooms || level.crated) && p.onGround && p.x > checkpointX + 2f) {      // la rinforzata sospesa è un punto sicuro: chi ci arriva riparte da lì
            int c = (int) Math.floor(p.x + p.w / 2), y = (int) Math.floor(p.y + p.h + 0.01f);
            if (level.get(c, y) == Level.STEEL && !level.solid(c, y + 1)) {
                while (level.get(c - 1, y) == Level.STEEL) c--;
                if (c > island) { island = c; checkpointX = c + 0.7f; checkpointY = p.y; saveRoom(p.x + 1f); }
                return;
            }
        }
        if (level.crateRooms) {                                 // ci si salva solo mettendo piede su un isolotto nuovo: lì si ricorda anche come stanno le casse
            int c = (int) Math.floor(p.x + p.w / 2), y = (int) Math.floor(p.y + p.h + 0.01f);
            if (!p.onGround || level.get(c, y) != Level.GROUND) return;
            while (c > 0 && level.get(c - 1, y) == Level.GROUND) c--;
            if (c <= island) return;
            island = c; checkpointX = c + 1.2f; checkpointY = p.y; saveRoom(1e9f);
            return;
        }
        if (!p.onGround || ride >= 0 || (level.steep || p.x <= checkpointX + 2f) && !(level.tall && p.y < checkpointY - 1.5f)) return;      // dove si sale conta solo la quota
        int fx = (int) Math.floor(p.x + p.w / 2), row = (int) Math.floor(p.y + p.h + 0.01f);
        for (int dx = -2; dx <= 2; dx++) {
            if (!level.solid(fx + dx, row) || level.solid(fx + dx, row - 1) || level.crated && Level.crate(level.get(fx + dx, row)) || level.get(fx + dx, row) == Level.CRUMBLE || level.get(fx + dx, row) == Level.SPRING) return;
        }
        for (float[] t : level.thorns) if (Math.abs(t[0] - p.x) < 3.5f) return;       // mai vicino ai rovi
        checkpointX = p.x;
        checkpointY = p.y;
        if (level.crated) saveRoom(p.x + 1f);
    }

    /** Colpo subito da un nemico: toglie un punto vita; a zero si perde una vita. */
    /** Colpo subito da qualcosa che sta in (x, y): la botta compare dalla sua parte. */
    void hurtFrom(float x, float y) {
        hsx = x; hsy = y; hsOn = true;
        hurt();
        hsOn = false;
    }

    /**
     * Un pungiglione a segno costa sempre un punto vita, anche girando o mentre si lampeggia per il colpo di prima. Resta solo la tregua di quando
     * si riparte dopo aver perso una vita, e due pungiglioni arrivati insieme contano per uno.
     */
    void stung(float x, float y) {
        if (invuln > 0f && hurtT < 9f && hurtT > 0.3f) invuln = 0f;
        hurtFrom(x, y);
    }

    private float hsx, hsy;
    private boolean hsOn;

    private void hurt() {
        if (invuln > 0 || state != PLAYING || entering) return;
        hurtT = 0;                                          // colpo subito: botta nel punto dell'urto, fermo-immagine
        float hx = player.x + player.w / 2, hy = player.y + player.h * 0.45f, bd = hsOn ? -1f : 9f;
        if (hsOn) {                                         // si sa da dove: sul bordo del robot, dalla sua parte
            float cx = player.x + player.w / 2, cy = player.y + player.h / 2, dx = hsx - cx, dy = hsy - cy, l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dy * dy));
            hx = cx + dx / l * 0.45f; hy = cy + dy / l * 0.45f;
        }
        for (Enemy e : enemies) {                           // il punto dell'urto: tra il robot e il nemico più vicino
            if (e.dead || e.flung) continue;
            float dx = e.x + e.w / 2 - (player.x + player.w / 2), dy = e.y + e.h / 2 - (player.y + player.h / 2), d = dx * dx + dy * dy;
            if (d < bd) {
                bd = d; float l = Math.max(0.01f, (float) Math.sqrt(d));
                hx = player.x + player.w / 2 + dx / l * 0.45f; hy = player.y + player.h / 2 + dy / l * 0.45f;
            }
        }
        if (hang >= 0) { hang = -1; hangOff = 0.6f; }
        fx(hx, hy, FX_HURT);
        hitStop = Math.max(hitStop, Fx.hurtStop(Fx.hurt));
        hp--;
        if (hp <= 0) {
            die();
        } else {
            invuln = INVULN;
            player.vy = -10f;
            player.vx = -facing * 5f;
        }
    }

    // ------------------------------------------------------------------ debug

    /** Debug: gemme lasciate indietro (pezzi a terra e casse non aperte alle spalle del robot). */
    public int debugSkipped() {
        float lim = player.x - Debug.BEHIND;
        int n = 0;
        for (float[] c : shards) if (c[0] < lim) n++;
        for (float[] m : leaves) if (m[2] == 0f && m[3] < 0f && m[0] < lim) n++;
        for (int y = 0; y < level.h; y++) for (int x = 0; x < Math.min(level.w, (int) lim); x++) {
            char c = level.get(x, y);
            if (c == Level.BONUS || c == Level.STEEL) n++;
        }
        return n;
    }

    /** Debug: dov'è il gettone ({x, y} al centro), o null se è già stato preso. */
    public float[] debugCoinPos() {
        if (coinOwned) return null;
        if (coin != null) return new float[] {coin[0] + 0.5f, coin[1] + 0.5f};
        if (coinCrate != null) return new float[] {coinCrate[0] + 0.5f, coinCrate[1] + 0.5f};
        for (float[] m : leaves) if (m[2] == 1f) return m[3] < 0f ? new float[] {m[0], m[1] - 0.5f} : null;
        if (coinFoe != null) return coinFoe.dead ? null : new float[] {coinFoe.x + coinFoe.w / 2, coinFoe.y + coinFoe.h / 2};
        for (int y = 0; y < level.h; y++) for (int x = 0; x < level.w; x++) if (level.get(x, y) == Level.SECRET) return new float[] {x + 0.5f, y + 0.5f};
        return null;
    }

    /** Debug: stato del gettone: 0 ancora davanti, 1 saltato (alle spalle o perso), 2 preso. */
    public int debugCoinState() {
        if (coinOwned) return 2;
        float[] c = debugCoinPos();
        if (c == null) return 1;
        return c[0] < player.x - Debug.BEHIND ? 1 : 0;
    }

    /**
     * L'inquadratura in altezza dei livelli di campagna. È decisa colonna per colonna guardando il terreno e quello che c'è sopra (chiome, gemme): cambia solo,
     * e piano, andando avanti nel livello. Saltare, salire su un albero o ricadere non la muove; si sposta, con calma, solo se il posto dove ci si ferma
     * resterebbe troppo vicino al bordo dello schermo.
     */
    private float[] frame;
    /** Riga dello schermo (su 12) dove sta il terreno: di solito e, dove c'è da vedere in alto, al massimo. Più in su di FEET_TOP non ci si ferma. */
    private static final float GROUND_ROW = 10.2f, GROUND_LOW = 11.2f, FEET_TOP = 4.2f;

    static float[] framePath(Level lv) {
        int w = lv.w; float[] g = new float[w], top = new float[w], f = new float[w];
        float last = lv.h - 2f;
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < lv.h; y++) if (lv.get(x, y) == Level.GROUND || lv.slope(x, y)) { last = lv.slope(x, y) ? lv.slopeTop(x, y, x + 0.5f) : y; break; }      // sull'acqua vale la riva
            g[x] = last; top[x] = 1000f;
        }
        if (lv.ramps) for (int x = 1; x < w; x++) {
            if (lv.get(x, lv.h - 1) == Level.GROUND) continue;
            int a = x - 1, z = x; while (z < w && lv.get(z, lv.h - 1) != Level.GROUND) z++;
            if (z < w) { int e = g[z] > g[a] ? 7 : 0; float ga = g[a]; for (int k = Math.max(0, x - e); k < z; k++) g[k] = Math.max(k < x ? g[k] : -9f, ga + (g[z] - ga) * Math.min(1f, (k + e - a) / (float) (z - a))); }      // scendendo si guarda un po' più avanti
            x = z;
        }
        for (float[] q : lv.shards) { int x = Math.max(0, Math.min(w - 1, (int) q[0])); top[x] = Math.min(top[x], q[1]); }
        for (int x = 0; x < w; x++) {
            float m = 0f, t = 1000f; int n = 0;
            for (int k = x - 5; k <= x + 9; k++) { m += g[Math.max(0, Math.min(w - 1, k))]; n++; }
            for (int k = Math.max(0, x - 9); k <= Math.min(w - 1, x + 13); k++) t = Math.min(t, top[k]);
            m /= n; f[x] = Math.min(m - GROUND_ROW, Math.max(m - GROUND_LOW, t - 0.4f));
        }
        if (lv.theme == 5) hung(lv, f);
        for (int pass = 0; pass < 3; pass++) {
            float[] o = new float[w];
            for (int x = 0; x < w; x++) { float m = 0f; for (int k = x - 4; k <= x + 4; k++) m += f[Math.max(0, Math.min(w - 1, k))]; o[x] = m / 9f; }
            for (int x = 0; x < w; x++) f[x] = Math.max(0f, Math.min(lv.h - 12f, Math.max(g[x] - GROUND_LOW, Math.min(g[x] - 5.5f, o[x]))));      // il terreno resta sempre nel quadro
        }
        float[] o = new float[w];                                       // un'ultima lisciata: niente spigoli dove comincia un gradino
        for (int pass = 0; pass < 2; pass++) { for (int x = 0; x < w; x++) { float m = 0f; for (int k = x - 3; k <= x + 3; k++) m += f[Math.max(0, Math.min(w - 1, k))]; o[x] = m / 7f; } System.arraycopy(o, 0, f, 0, w); }
        for (int c = 1; c < w; c++) if (g[c - 1] - g[c] > 5f)            // ai piedi di una rupe si guarda ancora il prato: si sale solo quando ci si arriva in cima
            for (int x = c - 1; x > c - 34 && x >= 0 && Math.abs(g[x] - g[c - 1]) < 0.6f; x--) f[x] = Math.max(f[x], Math.min(lv.h - 12f, g[c - 1] - GROUND_LOW));
        if (lv.theme == 5) for (int c = 1; c < w; c++) if (g[c - 1] - g[c] > 5f)      // e arrivati in cima (col vento) si guarda subito avanti, non il pozzo da cui si è usciti
            for (int x = c; x < Math.min(w, c + 14) && Math.abs(g[x] - g[c]) < 0.6f; x++) f[x] = Math.min(f[x], f[Math.min(w - 1, c + 13)]);
        return f;
    }
    /**
     * In cielo la strada passa anche sotto la riga del terreno: le casse sospese, e le nuvole che raccolgono chi cade, devono stare tutte nel quadro già da
     * prima di saltarci (prima si vedevano solo le file in alto). Si scende quanto serve, finché resta nel quadro anche quello che sta più su.
     */
    private static void hung(Level lv, float[] f) {
        int w = lv.w; float[] low = new float[w], high = new float[w];
        java.util.Arrays.fill(low, -1f); java.util.Arrays.fill(high, 1000f);
        for (int x = 0; x < w; x++) for (int y = 0; y < lv.h; y++) {
            char c = lv.get(x, y);
            if (Level.crate(c) && high[x] > 999f) high[x] = y;
            if (c == Level.CLOUD) low[x] = Math.max(low[x], y + 0.6f);
            if (!Level.crate(c)) continue;
            int q = y; while (Level.crate(lv.get(x, q))) q++;
            if (lv.get(x, q) == Level.EMPTY || lv.get(x, q) == Level.CLOUD) low[x] = Math.max(low[x], y + 1.2f);
        }
        for (float[] m : lv.movers) if (m[0] == Sky2D.LINE) for (int x = Math.max(0, (int) Math.min(m[1], m[5])); x < Math.min(w, (int) (Math.max(m[1], m[5]) + m[3])); x++) low[x] = Math.max(low[x], Math.max(m[2], m[6]) + 0.7f);
        for (int x = 0; x < w; x++) {
            float l = -1f, t = 1000f;
            for (int k = Math.max(0, x - 2); k <= Math.min(w - 1, x + 13); k++) { l = Math.max(l, low[k]); t = Math.min(t, high[k]); }
            if (l > 0f) f[x] = Math.max(f[x], Math.min(l - 12f, t - 0.4f));
        }
    }

    private float frameAt(float x) { x = Math.max(0f, Math.min(level.w - 1.001f, x - 0.5f)); int i = (int) x; return frame[i] + (frame[Math.min(level.w - 1, i + 1)] - frame[i]) * (x - i); }

    private boolean climbing(float mid) { if (level.follow) return true; for (float[] v : level.climbs) if (mid > v[0] && mid < v[1]) return true; return false; }

    /** A che riga del quadro stanno i piedi, dove il quadro segue il robot: in basso quando la strada sale, più in alto quando scende, così si vede dove si va. */
    float feetRow(float x) { return 8.4f - Math.max(0f, Math.min(2f, 0.4f * (frameAt(x + 9f) - frameAt(x - 1f)))); }

    /**
     * Il quadro fermo. Sta su uno dei piani del livello (Level.frames) e da lì non si muove finché il robot, quando si appoggia, resta comodamente dentro: né i salti, né i gradini, né le casse lo
     * spostano. Se ci si appoggia troppo vicino all'orlo, o si cade fuori, passa al piano giusto con un movimento solo.
     */
    private void stepStill(float dt) {
        float feet = player.y + player.h, r = feet - frameTo; boolean on = player.onGround || ride >= 0 || hang >= 0, first = Float.isNaN(frameTo);
        aloft = on || r > -0.6f ? 0f : player.vy > 0f ? aloft : aloft + dt; panned += dt;          // un salto oltre l'orlo alto non sposta niente: conta dove si atterra (o se si resta lassù, di rimbalzo in rimbalzo)
        boolean floors = level.frames != null; float hi = floors ? 2.4f : 3.0f, lo = floors ? 11.5f : 10.95f, goal = feet;
        boolean chimney = false; if (!on) for (int[] q : level.flues) if (player.x + player.w / 2 > q[0] - 1f && player.x + player.w / 2 < q[1] + 2f && feet > q[2] - 1f && feet < q[3] + 1f) chimney = true;
        boolean go = first || on && (r < hi || r > lo) || aloft > 0.75f || chimney && r < 4.6f;      // nel camino si sale senza mai posarsi: il quadro passa al piano di sopra quando il robot è in alto
        // salite e discese a ripiani (Level.wells): appena ci si appoggia, o si rimbalza, se il ripiano dopo, dalla parte in cui si sta andando, è fuori dal quadro, il quadro si sposta una volta e lo mostra
        boolean touch = on || player.vy < -12f && fell > 3f; fell = player.vy;
        if (touch && !first) {
            if (Math.abs(feet - stood) > 1.2f) { int h = feet < stood ? -1 : 1; steps = h == heading ? steps + 1 : 1; heading = h; stood = feet; rest = 0f; }
            rest += dt; boolean sure = steps > 1 || on && rest > 0.3f;      // chi scavalca il pozzo toccando un ripiano e riparte non sta salendo né scendendo
            boolean well = false; float cx = player.x + player.w / 2; for (int[] q : level.wells) if (cx > q[0] - 0.5f && cx < q[1] + 1.5f && feet > q[2] - 0.5f && feet < q[3] + 0.5f) well = true;
            if (!well) { steps = 0; heading = 0; }
            float to = Float.NaN;
            if (well && sure && heading < 0 && perch(feet, -1, frameTo + 2.2f)) to = feet - 8f; else if (well && sure && heading > 0 && perch(feet, 1, frameTo + 11.2f)) to = feet - 5f;
            if (floors) {
                boolean odd = true; for (int f : level.frames) if (Math.abs(f - frameTo) < 0.1f) odd = false;
                for (int f : level.frames) if (to == to ? Math.abs(to - f) < 2.1f : odd && on && Math.abs(feet - f - 8f) < 1.1f) { to = f; break; }      // usciti dal pozzo su un piano del livello: il suo quadro
            }
            if (to == to) { to = Math.max(0f, Math.min(level.h - 12f, (float) Math.floor(to))); if (Math.abs(to - frameTo) > 0.1f) { panDir = Math.signum(to - frameTo); panned = 0f; frameTo = to; } go = false; }
        } else if (first) { stood = feet; heading = steps = 0; rest = 0f; }
        if (!go && !on && player.vy > 0f && r > lo + 0.4f) {              // cade fuori dal quadro: si guarda subito dove andrà a finire; se sotto non c'è niente il quadro resta dov'è
            int c = (int) Math.floor(player.x + player.w / 2), y = (int) Math.floor(feet + 0.2f); while (y < level.h && !level.solid(c, y) && level.get(c, y) != Level.CLOUD && level.get(c, y) != Level.CRUMBLE && !level.slope(c, y)) y++;
            for (float[] t : level.tides) if (c >= t[0] && c < t[1]) y = Math.min(y, Math.max((int) feet, (int) Math.ceil(t[2]) + 1));
            if (y < level.h) { go = true; goal = Math.min(y, feet + 3f); }
        }
        if (go) {
            float best = Float.NaN, bd = 1e9f, want = first || floors ? 8f : r > 6f || chimney ? 8.9f : 6.6f;      // chi scende si ritrova in basso nel quadro, chi sale in alto: così il passo dopo, da una parte o dall'altra, non lo sposta
            if (floors) { for (int f : level.frames) { float d = Math.abs(goal - f - 8f); if (d < bd) { bd = d; best = f; } } }
            else for (int f = Math.floorMod((int) level.startY + 1 - 8, 4); f <= level.h - 12 + 3; f += 4) { float c = Math.max(0, Math.min(level.h - 12, f)), d = Math.abs(goal - c - want); if (d < bd) { bd = d; best = c; } }
            boolean back = !first && panned < 1.1f && (best - frameTo) * panDir < 0f && r > 1.0f && r < 11.8f;      // appena arrivato non torna indietro: prima si vede dove ci si ferma
            if (first) { camY = frameTo = best; panned = 9f; }
            else if (best != frameTo && !back) { panDir = Math.signum(best - frameTo); panned = 0f; frameTo = best; }
        }
        float k = !on && player.vy > 12f ? 9f : 6.5f; camV += (k * k * (frameTo - camY) - 2f * k * camV) * dt; camY += camV * dt;
        if (Math.abs(frameTo - camY) < 0.004f && Math.abs(camV) < 0.05f) { camY = frameTo; camV = 0f; }
        if (go || on) camY = Math.max(camY, feet - 12.4f);                // nel vuoto senza fondo non lo si accompagna
        camY = Math.max(0f, Math.min(level.h - 12f, camY));
    }
    /** C'è un posto dove stare, a portata di salto dalla parte dir (-1 sopra, 1 sotto), oltre la riga limit del livello (cioè fuori dal quadro)? */
    private boolean perch(float feet, int dir, float limit) {
        int cx = (int) Math.floor(player.x + player.w / 2), fy = Math.round(feet);
        for (int k = 2; k <= 6; k++) {
            int y = fy + dir * k; if (dir < 0 ? y >= limit : y <= limit) continue; if (y < 1 || y >= level.h) return false;
            for (int x = cx - 5; x <= cx + 5; x++) {
                if (!stand(x, y) || level.solid(x, y - 1) || level.solid(x, y - 2)) continue;
                int q = dir < 0 ? cx : x; boolean open = true; for (int v = Math.min(y, fy) - 1; v < Math.max(y, fy) - 1 && open; v++) if (level.solid(q, v)) open = false;      // sopra la testa (o sotto l'orlo) si passa davvero
                if (open) return true;
            }
        }
        return false;
    }
    private boolean stand(int x, int y) { char c = level.get(x, y); return level.solid(x, y) || c == Level.CLOUD; }
    private float frameTo = Float.NaN, aloft, panned, panDir, stood, fell, rest; private int heading, steps;

    private void stepFrame(float dt) {
        if (level.still) { stepStill(dt); return; }
        float base = frameAt(player.x + player.w / 2), feet = player.y + player.h, step = base - camBase, k = 3.4f;
        camBase = base;
        if (Math.abs(step) < 6f * dt) camY += step;                     // andando avanti segue il tracciato; un salto del tracciato (una rupe) lo raccorda la molla
        if (blown) { camFeet = feet; k = 8f; }                           // portato dal vento: il quadro sale con lui
        else if (player.onGround || ride >= 0 || hang >= 0) camFeet = feet;    // conta dove si è appoggiato, non dove sta saltando
        else if (player.vy > 0f && feet - camY > GROUND_LOW + 0.25f) { camFeet = Math.max(camFeet, feet + 1f); k = 8f; }      // cade sotto il bordo: si scende con lui
        float down = base, mid = player.x + player.w / 2;
        for (float[] v : level.views) if (mid > v[0] && mid < v[1]) down = Math.max(down, base + (v[4] - base) * Math.max(0f, Math.min(1f, (camFeet - v[2]) / (v[3] - v[2]))));
        float want = Math.min(Math.max(down, camFeet - GROUND_LOW), camFeet - FEET_TOP);
        if (climbing(mid)) {                                              // dove si sale e si scende il quadro sta dietro al robot
            if (!player.onGround && ride < 0 && hang < 0 && !blown) {
                if (feet > camFeet + 0.3f) camFeet = feet + 0.4f + 0.16f * Math.max(0f, player.vy);         // cade: si scende con lui, subito
                else if (feet < camFeet - (airJumps == 0 ? 3.2f : 4.8f)) camFeet = feet + (airJumps == 0 ? 3.2f : 4.8f);      // doppio salto, o di rimbalzo in rimbalzo senza mai posarsi: si sale con lui (il salto semplice non muove niente)
                else if (player.vy >= 0f) {                               // sta per posarsi su un ripiano più alto: si parte già adesso
                    float y = Foes2D.under(level, mid, feet - 0.05f);
                    if (y < camFeet - 0.9f && y - feet < 2.5f) camFeet = y;
                }
            }
            want = camFeet - feetRow(mid); k = Math.max(k, 7.5f);
        }
        if (feet - camY < 0f) want = Math.min(want, feet);              // tutto fuori dall'alto: si sale quel che basta
        camV += (k * k * (want - camY) - 2f * k * camV) * dt;            // molla smorzata: parte e si ferma senza strappi
        if (k < 5f) camV = Math.max(-5f, Math.min(5f, camV));
        camY = Math.max(0f, Math.min(level.h - 12f, Math.max(camY + camV * dt, feet - 11.8f)));
    }
    private float camBase, camFeet, camV;
    /** È dentro una corrente che lo solleva. */
    private boolean blown;

    /** Casse rotte {x, y, secondi, rinforzata?}: le assi volano via. Casse che scendono di un posto {colonna, riga, quanto manca}. */
    public final List<float[]> wrecks = new ArrayList<float[]>(), falling = new ArrayList<float[]>();
    static final float WRECK_LIFE = 0.75f;

    /** La cassa va in pezzi, come nel 3D: sparisce, e quelle che ci stavano sopra scendono al suo posto. */
    private void smash(int tx, int ty, boolean steel) {
        wrecks.add(new float[] {tx + 0.5f, ty + 0.5f, 0f, steel ? 1f : 0f});
        int y = ty;
        for (char a = level.get(tx, y - 1); Level.crate(a); a = level.get(tx, y - 1)) {
            level.set(tx, y, a); y--;
            if (coinCrate != null && coinCrate[0] == tx && coinCrate[1] == y) coinCrate[1] = y + 1;
            falling.add(new float[] {tx, y + 1, 1f});
        }
        level.set(tx, y, Level.EMPTY);
    }

    private void stepWrecks(float dt) {
        for (int i = wrecks.size() - 1; i >= 0; i--) if ((wrecks.get(i)[2] += dt) > WRECK_LIFE) wrecks.remove(i);
        for (int i = falling.size() - 1; i >= 0; i--) if ((falling.get(i)[2] -= 9f * dt) <= 0f) falling.remove(i);
    }

    /** La cassa col gettone: scende anche lei quando si rompono quelle sotto. Ogni tanto manda un luccichio. */
    public int[] coinCrate;

    private void openCrate(int tx, int ty, char c) {
        boolean gold = coinCrate != null && coinCrate[0] == tx && coinCrate[1] == ty;
        if (gold) coinCrate = null;
        smash(tx, ty, c == Level.STEEL);
        if (gold) { pops.add(new float[] {tx, ty - 1, -14f, 0, 1}); gotCoin(); return; }
        gems++;
        score += 200;
        pops.add(new float[] {tx, ty - 0.35f, -11f, 0, 0});
        checkGem();
    }

    /** La stanza com'era arrivando sull'ultimo isolotto. */
    private char[] room;
    private int[] roomCoin;
    private int island;

    /** Le casse prese davanti al robot (oltre la colonna to) contano ancora come intere: se si cade tornano, e la strada non resta interrotta. */
    private void saveRoom(float to) {
        if (room == null) room = new char[level.w * level.h];
        roomCoin = coinCrate == null ? null : coinCrate.clone();
        for (int y = 0; y < level.h; y++) for (int x = 0; x < level.w; x++) { int k = y * level.w + x; char c = level.get(x, y); if (x <= to || !Level.crate(room[k])) room[k] = c; }
    }
    private void restoreRoom() {
        int back = 0;
        for (int y = 0; y < level.h; y++) for (int x = 0; x < level.w; x++) {
            char was = level.get(x, y), c = room[y * level.w + x]; boolean gone = was == Level.EMPTY || Level.crate(was);
            if (!gone || c != Level.EMPTY && !Level.crate(c)) continue;                    // solo le casse
            if (Level.crate(c)) back++; if (Level.crate(was)) back--;
            level.set(x, y, c);
        }
        gems -= back;
        if (!coinOwned && roomCoin != null) coinCrate = roomCoin.clone();
        falling.clear(); wrecks.clear();
    }

    /** Quanto è ancora più in alto del suo posto la cassa in (tx, ty). */
    float fallOf(int tx, int ty) {
        if (mini != null) return mini.lift(); float m = 0f; for (float[] f : falling) if (f[0] == tx && f[1] == ty) m = Math.max(m, f[2]); return m; }

    /** Casella colpita da sotto con la testa. */
    /** Colpisce la casella; true se si è aperta (cassa, rinforzata o mattoncino col gettone). */
    public boolean hitBlock(int tx, int ty) {
        if (mini != null) return mini.hit(tx, ty);
        char c = level.get(tx, ty);
        if (c != Level.BONUS && c != Level.BRICK && c != Level.SECRET && c != Level.STEEL) return false;
        if (c == Level.STEEL && !spinActive) return false;   // rinforzata: la capocciata non basta (sta a chi gioca capire come aprirla)
        if (c == Level.SECRET) {                       // saltella solo la casella che si apre; i mattoncini restano fermi
            bumpTx = tx;
            bumpTy = ty;
            bumpAge = 0;
        }
        if (c == Level.BONUS || c == Level.STEEL) {
            openCrate(tx, ty, c);
        } else if (c == Level.SECRET) {
            level.set(tx, ty, Level.USED);
            pops.add(new float[] {tx, ty - 1, -14f, 0, 1});
            gotCoin();
        }
        for (Enemy e : enemies) {                          // chi sta sopra la casella colpita vola via
            if (e.dead || e.flung || e.flatTime > 0 || e.type == Enemy.STAR || e.type == Enemy.SUNNY || (e.type == Enemy.SNAIL && e.mode < 2)) continue;
            if (Math.abs(e.y + e.h - ty) < 0.1f && e.x + e.w > tx && e.x < tx + 1) {
                e.flung = true;
                e.vy = -11f;
                e.vx = e.dir * 2f;
                score += 100;
            }
        }
        return c != Level.BRICK;
    }

    /** Una cassa sfondata da un nemico (il pinguino lanciato, la palla di neve): la gemma va comunque al robot. */
    boolean crash(int tx, int ty, boolean steel) {
        char c = level.get(tx, ty);
        if (!(c == Level.BONUS || steel && c == Level.STEEL)) return false;
        if (c == Level.STEEL && !Charge.spins(charge) && level.sparks.isEmpty() && !(coinCrate != null && coinCrate[0] == tx && coinCrate[1] == ty)) gemTotal++;      // senza energia non era nel conto
        openCrate(tx, ty, c); fx(tx + 0.5f, ty + 0.5f, FX_SPIN); return true;
    }

    private void stepEnemies(float dt) {
        stepWrecks(dt);
        stepLeaves(dt);
        stepSparks(dt);
        for (Enemy e : enemies) {
            if (e.dead) continue;
            if (e.flatTime > 0) {
                e.flatTime -= dt;
                if (e.flatTime <= 0) e.dead = true;
                continue;
            }
            if (e.flung) {
                e.vy += GRAVITY * dt;
                e.x += e.vx * dt;
                e.y += e.vy * dt;
                if (e.y > level.h + 2) e.dead = true;
                continue;
            }
            if (!e.active) {
                if (e.x < camX + viewW + 1.5f) e.active = true; else continue;
            }
            if (!Foes2D.step(this, e, dt)) stepNew(e, dt);          // movimenti uguali a quelli del 3D
            Foes2D.lean(level, e, dt);
            if (e.dead || e.flung) continue;

            if (state != PLAYING) continue;
            if (e.type == Enemy.BELL || e.type == Enemy.CHESTNUT || e.type == Enemy.STORM) continue;      // colpiscono da sé (Foes2D)
            if (e.type == Enemy.LAPILLO && e.mode == 0 || e.type == Enemy.STAR && e.mode == 1) continue;
            boolean snail = e.type == Enemy.SNAIL;
            if (e.grace > 0) e.grace -= dt;
            if (e.dudT > 0) e.dudT -= dt;
            // la lumaca col guscio è invulnerabile alla giravolta; chiusa nel guscio (dopo il salto in testa) la giravolta la uccide
            if (snail && e.mode == 0 && spinActive && touches(player, e, SPIN_REACH) && !(player.vy > 0 && player.y + player.h - e.y < 0.75f)) {      // la giravolta contro il guscio non fa male né a lei né al robot
                if (e.dudT <= 0) {                                  // colpo a vuoto: scintille sul guscio e il robot rimbalza indietro
                    float side = player.x + player.w / 2 < e.x + e.w / 2 ? -1f : 1f;
                    fx(e.x + e.w / 2 + side * e.w * 0.45f, e.y + e.h * 0.45f, FX_DUD);
                    player.vx = side * 7f;
                    if (player.onGround) { player.vy = -6f; player.onGround = false; }
                    e.dudT = 0.6f;
                }
                continue;
            }
            boolean spinHit = spinActive && Foes2D.spinnable(e) && !(snail && e.mode == 0) && touches(player, e, SPIN_REACH);
            if (spinHit) {                             // saltata in testa e poi travolta nel guscio: muore con due colpi                      // la trottola travolge i nemici
                if (e.grace <= 0) {
                    e.flung = true;
                    fx(e.x + e.w / 2, e.y + e.h * 0.4f, FX_SPIN);
                    e.vy = -11f;
                    e.vx = facing * 5f;
                    score += 100;
                }
            } else if (player.overlaps(e)) {
                // chi vola si può prendere anche di striscio: basta arrivarci coi piedi più in alto della sua metà
                float deep = player.y + player.h - e.y; boolean wing = e.type == Enemy.EAGLE || e.type == Enemy.ANGEL || e.type == Enemy.CROW || e.type == Enemy.OWL;
                if (Foes2D.stompable(e) && (player.vy > 0 && deep < 0.75f || wing && player.vy > -3f && deep < e.h * 0.8f)) {
                    if (snail && e.mode < 2) { e.mode = 1; e.t = 4f; } else e.flatTime = 0.45f;     // la lumaca si chiude nel guscio
                    fx(e.x + e.w / 2, e.y, FX_STOMP);
                    player.vy = -JUMP_V; bounceBoost = Fx.bounce2D();   // rimbalzo alto quanto un salto vero, anche senza tenere premuto
                    airJumps = 1;                       // rimbalzando su un nemico si può rifare il doppio salto
                    score += snail && e.mode == 1 ? 0 : 100;
                } else if (!(snail && (e.mode == 1 || e.grace > 0)) && !Foes2D.soft(e)) {
                    hurtFrom(e.x + e.w / 2, e.y + e.h / 2);
                }
            } else if (e.type == Enemy.SALAMANDER && e.mode == 2) {              // la fiammata: due caselle davanti al muso
                float fx0 = e.dir > 0 ? e.x + e.w : e.x - 2.2f;
                if (player.x + player.w > fx0 && player.x < fx0 + 2.2f && player.y + player.h > e.y - 0.3f && player.y < e.y + e.h) hurtFrom(e.x + e.w / 2, player.y + player.h / 2);
            }
        }
        if (coinFoe != null && (coinFoe.flung || coinFoe.flatTime > 0)) {      // il nemico che aveva addosso il gettone: eliminato, il gettone schizza fuori
            pops.add(new float[] {coinFoe.x + coinFoe.w / 2 - 0.5f, coinFoe.y - 0.6f, -14f, 0, 1});
            coinFoe = null;
            gotCoin();
        } else if (coinFoe != null && coinFoe.dead) coinFoe = null;
        for (int i = shots.size() - 1; i >= 0; i--) if (!Foes2D.shot(this, shots.get(i), dt)) shots.remove(i);
        for (int i = booms.size() - 1; i >= 0; i--) if (!Foes2D.boom(this, booms.get(i), dt)) booms.remove(i);
    }

    /** Lo fa volare via (giravolta, bocciolo rimandato). */
    void fling(Enemy e) { e.flung = true; e.vy = -11f; e.vx = facing * 5f; score += 100; fx(e.x + e.w / 2, e.y + e.h * 0.4f, FX_SPIN); }
    void ping(float x, float y) { fx(x, y, FX_SPIN); }

    /** Scoppi dei ricci di castagna {x, riga del terreno, secondi}. */
    public final List<float[]> booms = new ArrayList<float[]>();

    /** Proiettili in volo: {x, y, vx, vy, tipo (0 palla di neve, 1 bocciolo), chi l'ha tirato, da quanto è stato rimandato}. */
    public final List<float[]> shots = new ArrayList<float[]>();

    private boolean edgeAhead(Enemy e) {
        return e.onGround && !groundAhead(e);
    }

    /** Tempo che un nemico impiega a girarsi (da tutta velocità in un verso a tutta velocità nell'altro). */
    private static final float TURN_TIME = 0.5f;

    /** Aggiorna la direzione morbida del nemico verso quella voluta e la restituisce. */
    static float steer(Enemy e, float dt) {
        if (Float.isNaN(e.sdir)) e.sdir = e.dir;
        float step = 2f / TURN_TIME * dt;
        e.sdir += Math.max(-step, Math.min(step, e.dir - e.sdir));
        return e.sdir;
    }

    void walk(Enemy e, float speed, float dt, boolean keepOnLedge) {
        e.vx = steer(e, dt) * speed;
        e.vy = Math.min(MAX_FALL, e.vy + GRAVITY * dt);
        e.move(level, dt);
        if (e.hitWall) { if (e.dir * e.vx >= 0) e.dir = -e.dir; e.sdir = 0; }
        else if (keepOnLedge && edgeAhead(e)) { if (Math.signum(e.sdir) == Math.signum(e.dir)) e.dir = -e.dir; e.sdir = 0; }      // sul bordo si ferma subito, poi si gira
        if (e.hi > e.lo) { if (e.x > e.hi) e.dir = -1; else if (e.x < e.lo) e.dir = 1; }
        if (e.y > level.h + 2) e.dead = true;
    }

    /** Comportamento dei nemici della seconda serie. */
    private void stepNew(Enemy e, float dt) {
        float pcx = player.x + player.w / 2, ecx = e.x + e.w / 2, dx = pcx - ecx;
        e.anim += dt;
        e.t += dt;
        switch (e.type) {
            case Enemy.SNAIL:
                if (e.mode == 1) {                           // chiusa nel guscio: ferma e innocua; se non la si travolge in tempo, riesce (il cronometro qui scende)
                    e.t -= 2 * dt;
                    if (e.t <= 0) { e.mode = 0; e.t = 0; }
                    walk(e, 0, dt, false);
                } else walk(e, Foes2D.SPEED * (e.mode == 2 ? 0.65f : 0.4f), dt, true);      // senza guscio è più svelta e vulnerabile
                break;
            case Enemy.EAGLE: eagle(e, dt); break;
            case Enemy.TWISTER:
                walk(e, 2.3f + 1.1f * (float) Math.sin(e.anim * 1.3f), dt, true);
                break;
            default: break;
        }
    }

    /** L'aquila: gira larga in quota; se sotto passa il robot si ferma ad ali aperte (l'avviso), piomba dove lui era, risale dall'altra parte. */
    private void eagle(Enemy e, float dt) {
        float px = player.x + player.w / 2, py = player.y + player.h / 2, cx = e.x + e.w / 2, tx = e.x0 + 3.4f * (float) Math.cos(e.anim * 0.8f), ty = e.y0 + 0.6f * (float) Math.sin(e.anim * 1.6f), ox = e.x;
        if (e.mode == 0) {
            float k = Math.min(1f, 2.2f * dt);
            float top = camY + 1.5f; int tc = (int) Math.floor(cx);          // plana sempre dentro il quadro, mai sopra il bordo (ma nemmeno dentro la roccia)
            if (level.classic && top > ty && !level.solid(tc, (int) top) && !level.solid(tc, (int) (top + e.h)) && !level.solid(tc - 1, (int) (top + e.h)) && !level.solid(tc + 1, (int) (top + e.h))) ty = top;
            e.x += (tx - e.x) * k; e.y += (ty - e.y) * k;
            if (Math.abs(e.x - ox) > 0.0005f) e.dir = e.x > ox ? 1 : -1;
            if (e.y < camY + 0.2f || e.y > camY + 10.5f || cx < camX + 0.8f || cx > camX + viewW - 0.8f) e.t = Math.min(e.t, 1.4f);      // si butta solo se la si vede da almeno un secondo
            if (e.t > 2.4f && Math.abs(px - cx) < 7.5f && py > e.y + 1.5f && py < e.y + 11f && state == PLAYING) { e.mode = 1; e.t = 0f; }
        } else if (e.mode == 1) {
            e.dir = px > cx ? 1 : -1;
            e.y -= 0.5f * dt;
            if (e.t > 0.7f) { e.mode = 2; e.t = 0f; e.ax = cx; e.ay = e.y; e.bx = px; e.by = py; }
        } else if (e.mode == 2) {
            float u = Math.min(1f, e.t / 1.35f);
            e.x = e.ax + 2f * (e.bx - e.ax) * u - e.w / 2;
            e.y = e.ay + (e.by - e.ay) * (float) Math.sin(Math.PI * u) - e.h / 2 * (float) Math.sin(Math.PI * u);
            if (Math.abs(e.x - ox) > 0.0005f) e.dir = e.x > ox ? 1 : -1;
            if (u >= 1f) { e.mode = 0; e.t = 0f; }
        }
    }

    /** Ciclo della nuvola temporalesca: 0 vaga, 1 si carica (avviso), 2 fulmine. */
    public static int stormPhase(float t) {
        float c = t % 3.6f;
        return c < 2.2f ? 0 : c < 3.0f ? 1 : 2;
    }

    /** Davanti ai piedi del nemico c'è ancora terreno (piano o in pendio, anche appena più in basso: una discesa si percorre)? */
    private boolean groundAhead(Enemy e) {
        int fx = (int) Math.floor(e.x + e.w / 2 + e.dir * 0.6f), fy = (int) Math.floor(e.y + e.h + 0.1f);
        // a metà di un pendio in discesa la casella piana che segue sta una riga più giù: non è un bordo (prima la lumaca
        // restava ferma lì, girandosi di continuo tra il bordo finto e il limite del suo tratto)
        boolean onSlope = level.slope((int) Math.floor(e.x + e.w / 2), (int) Math.floor(e.y + e.h - 0.02f));
        return level.ground(fx, fy) || level.get(fx, fy) == Level.CLOUD || level.slope(fx, fy - 1) || level.slope(fx, fy + 1) || onSlope && level.ground(fx, fy + 1);
    }

    /** Riga (in caselle) fin dove arriva il fulmine di una nuvola: la prima casella solida sotto di lei. */
    public float boltBottom(Enemy e) {
        int tx = (int) Math.floor(e.x + e.w / 2);
        int ty = Math.max(0, (int) Math.floor(e.y + e.h));
        while (ty < level.h && !level.ground(tx, ty)) ty++;
        return ty;
    }

    private static boolean touches(Body a, Body b, float m) {
        return a.x - m < b.x + b.w && a.x + a.w + m > b.x && a.y - m < b.y + b.h && a.y + a.h + m > b.y;
    }

    /** La batteria (vedi Charge): 1 carica, 0 scarica; quanto fa che è cambiata; le bolle di carica {x, y, istante in cui è stata presa o -1}. */
    public float charge = 1f, chargeT = 9f;
    public boolean drained;
    public final List<float[]> sparks = new ArrayList<float[]>();

    private void stepSparks(float dt) {
        chargeT += dt;
        int n = 0; Body p = player;
        for (float[] q : sparks) {
            if (q[2] >= 0f) { n++; continue; }
            if (Math.abs(p.x + p.w / 2 - q[0]) > 0.95f || Math.abs(p.y + p.h / 2 - q[1]) > 1.15f || state != PLAYING) continue;
            q[2] = time; n++; charge = n / (float) sparks.size(); chargeT = 0f;
            fx(q[0], q[1], FX_COIN);
            showToast(n == sparks.size() ? "Batteria carica!" : "Energia " + n + "/" + sparks.size());
        }
    }

    /** I mucchi di foglie: {centro, riga del terreno, contenuto, tempo da quando si è disperso (-1 = intero), tempo dall'ultimo fruscio}. */
    public final List<float[]> leaves = new ArrayList<float[]>();
    public static final float LEAF_LIFE = 1.7f;
    /** Il masso crepato ancora intero, o null; i suoi pezzi quando si spacca: {x, y, tempo}. */
    public int[] cracked;
    public float[] rubble;

    /** Passandoci dentro, anche saltando, le foglie frusciano soltanto; le fa volare via solo la giravolta. */
    private void stepLeaves(float dt) {
        Body p = player;
        if (rubble != null && (rubble[2] += dt) > 1.6f) rubble = null;
        for (float[] m : leaves) {
            m[4] += dt;
            if (m[3] >= 0f) { m[3] += dt; continue; }
            float reach = spinActive ? 1.35f : 0.95f, foot = p.y + p.h;
            if (state != PLAYING || Math.abs(p.x + p.w / 2 - m[0]) > reach || foot < m[1] - 1.1f || foot > m[1] + 0.3f) continue;
            if ((Math.abs(p.vx) > 0.5f || Math.abs(p.vy) > 5f) && m[4] > 0.45f) m[4] = 0f;
            if (!spinActive) continue;
            m[3] = 0f;
            fx(m[0], m[1] - 0.5f, FX_SPIN);
            if (m[2] == 1f) { pops.add(new float[] {m[0] - 0.5f, m[1] - 1.4f, -14f, 0, 1}); gotCoin(); }
            else { gems++; score += 50; pops.add(new float[] {m[0] - 0.5f, m[1] - 1.35f, -11f, 0, 0}); checkGem(); }
        }
    }

    /** Il riccio è scoppiato sul masso crepato: si spacca, e il gettone che c'era dentro schizza fuori. */
    void split() {
        if (cracked == null) return;
        int x = cracked[0], y = cracked[1];
        for (int i = 0; i < 4; i++) level.set(x + i % 2, y + i / 2, Level.EMPTY);
        rubble = new float[] {x + 1f, y + 1f, 0f};
        cracked = null; coinFoe = null;
        pops.add(new float[] {x + 0.5f, y - 0.4f, -14f, 0, 1});
        gotCoin();
    }

    private void pickups() {
        Body p = player;
        for (int i = shards.size() - 1; i >= 0; i--) {
            float[] c = shards.get(i);
            if (p.x < c[0] + 0.8f && p.x + p.w > c[0] + 0.2f && p.y < c[1] + 0.8f && p.y + p.h > c[1] + 0.2f) {
                shards.remove(i);
                fx(c[0] + 0.5f, c[1] + 0.5f, FX_GEM);
                gems++;
                score += 50;
                checkGem();
            }
        }
        if (coin != null && p.x < coin[0] + 0.85f && p.x + p.w > coin[0] + 0.15f && p.y < coin[1] + 0.85f && p.y + p.h > coin[1] + 0.15f) {
            pops.add(new float[] {coin[0], coin[1], -9f, 0, 1});
            fx(coin[0] + 0.5f, coin[1] + 0.5f, FX_COIN);
            coin = null;
            gotCoin();
        }
    }

    /** Gettone d'oro trovato: vale per il record anche se poi si ricomincia. */
    /** Per i minigiochi: n punti in più nel conto della gemma; la cassa che va in pezzi; il salto appena premuto; il tasto della giravolta giù. */
    void count(int n) { gems += n; score += 50 * n; checkGem(); }
    void shatter(int tx, int ty, boolean steel) { wrecks.add(new float[] {tx + 0.5f, ty + 0.5f, 0f, steel ? 1f : 0f}); }
    void lose() { if (state != PLAYING) return; state = GAME_OVER; stateTime = 0; player.vx = player.vy = 0; }
    /** Rimbalzo in testa a qualcuno, alto quanto un salto vero. */
    void bounce() { player.vy = -JUMP_V; bounceBoost = Fx.bounce2D(); airJumps = 1; }
    boolean pressed() { return jump && !jumpWas; }

    void gotCoin() {
        if (coinOwned) return;
        coinOwned = true;
        save.set(level.id + "_coin");
        score += 1000;
        showToast("Gettone d'oro trovato!");
    }

    /** Con l'ultimo pezzo di gemma si ottiene la gemma completa. */
    private void checkGem() {
        if (gems >= gemTotal && !gemOwned) {
            gemOwned = true;
            boolean had = save.has(level.id + "_gem");
            save.set(level.id + "_gem");
            score += 1000;
            showToast(had && Story.on ? "Gemma ripresa: vale per le vite extra" : "Gemma completa!");
        }
    }

    void showToast(String s) {
        toast = s;
        toastTime = 2.6f;
    }

    void die() {
        if (state != PLAYING || entering) return;
        state = DYING;
        stateTime = 0;
        hp = Math.max(0, hp - 1);                           // una caduta costa come un colpo
        deaths++;
        player.vx = 0;
        player.vy = -15f;
    }

    /** Portone: si apre da solo all'avvicinarsi; il livello finisce qualche passo dopo l'ingresso. */
    private void stepGate(float dt) {
        float fx = level.flagX;
        if (level.tall && Math.abs(player.y + player.h - level.flagBaseY) > 4.5f) return;      // sotto (o sopra) il tempio, ma non davanti
        if (player.x > fx - 6f && gateOpen < 1f) {
            gateOpen = Math.min(1f, gateOpen + dt);
            if (gateOpen > 0.6f) for (int y = level.flagBaseY - 3; y < level.flagBaseY; y++) if (level.get(level.flagX, y) == Level.DOOR) level.set(level.flagX, y, Level.EMPTY);
        }
        if (player.y + player.h < level.flagBaseY - 3.05f) return;      // nella stanza segreta sopra il portone: il livello non finisce
        // varcata la soglia (il bordo dell'arco), il personaggio prosegue da solo dentro il portone
        if (state == PLAYING && gateOpen > 0.6f && !entering && player.x + player.w / 2 >= fx - 0.45f) entering = true;
        if (state == PLAYING && gateOpen > 0.6f && player.x + player.w / 2 >= fx + 1.5f) win();      // il robot entra nel varco e sparisce nell'oscurità del portone
    }

    void win() {
        state = WON;
        stateTime = 0;
        save.won(level.id);
        score += 1000;
        player.vx = player.vy = 0;
        facing = 1;
    }
}
