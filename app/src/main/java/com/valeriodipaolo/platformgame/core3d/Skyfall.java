package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Caduta dal cielo: il robot si lancia da altissimo e precipita verso un'isola in mezzo al mare. In caduta libera si sposta in
 * ogni direzione con la levetta; il primo tasto apre le braccia e frena (si scende più piano, si ha tempo di spostarsi), il
 * secondo fa la giravolta che abbatte le aquile. La discesa è disegnata a mano, a capitoli, ognuno con la sua idea: le isole a zig-zag, la
 * gola, le aquile, l'isola col pozzo, la tromba d'aria da scendere a spirale, le meteore che tagliano il cielo, i girotondi degli angioletti, le
 * giostre di massi, la corrente che sostiene, e un ultimo tratto che mescola tutto. Vicino all'isola si apre il paracadute; toccare terra è la vittoria. Logica pura: la disegna SkyfallScene.
 */
public final class Skyfall {
    /** La caduta della storia, dal paradiso all'isola; e la prova in coda al menu. */
    public static final int LEVEL = 48, TRIAL = 56;
    public static boolean is(int id) { return id == LEVEL || id == TRIAL; }
    /** Quota di partenza, raggio della cima piatta dell'isola, quota della cima, raggio entro cui ci si muove, quota del paracadute. */
    public final float top;
    public static final float ISLE_R = 16f, ISLE_Y = 3f, FIELD_R = 17f, CHUTE_Y = 55f;
    /** Raggio entro cui le gemme vengono attirate dal robot. */
    static final float MAGNET = 3.6f;
    static final float H_SPEED = 14f, FALL = 19f, BRAKE = 9f, CHUTE_FALL = 4.2f, R = 0.45f;
    /** Strati di nuvole (solo scenografia: ci si passa attraverso): stanno tra un capitolo e l'altro. */
    public final List<Float> clouds = new ArrayList<>();

    public float x, y, z, vx, vy = -FALL, vz, time, spinT, spinCool, spinAngle, chuteT = -1f, invuln, deadT = -1f, landT;
    public boolean landed, braking;
    /** Colpi presi (li conta World3D, che toglie i punti vita) e giravolte andate a segno. */
    public int hits, kills;
    public float checkpointY;
    public final List<Float> checkpoints = new ArrayList<>();
    /**
     * Isolotti sospesi {x, y, z, raggio, seme}: ellissoidi schiacciati (alti poco più di metà del raggio). Quelli delle giostre hanno in più {centro x, centro z, raggio del giro, velocità, fase}.
     * Chi ci sbatte li manda in frantumi e perde un punto vita. Quello col seme GIANT è l'isola col pozzo: un foro da parte a parte, largo HOLE volte il raggio, e dentro il gettone.
     */
    static final int GIANT = 77;
    static final float HOLE = 0.36f;
    /** Pezzi delle isole andate in frantumi: {x, y, z, velocità x y z, grandezza, seme, età}. */
    public final List<float[]> shards = new ArrayList<>();
    /** Quando e dove si è rotta l'ultima isola (per lo sbuffo di polvere): {x, y, z, raggio, istante}. */
    public float[] crash;
    public final List<float[]> rocks = new ArrayList<>();
    /** Tromba d'aria: {x, z, quota alta, quota bassa}. Tira a sé e fa girare; nel cuore si prende un colpo e si viene sbattuti fuori. */
    public final List<float[]> vortexes = new ArrayList<>();
    static final float SUCK_R = 13f, CORE_R = 2.5f;
    /** Corrente: {x, z, raggio, quota alta, quota bassa}. Dentro si scende piano. */
    public final List<float[]> drafts = new ArrayList<>();
    /**
     * Meteore: {quota del robot a cui partono, direzione, dove tagliano la strada x e z, secondi di volo (-1 = ferma), x, y, z}. Entrano di lato, da fuori
     * campo, e arrivano nel punto quando ci arriva chi cade senza frenare.
     */
    public final List<float[]> meteors = new ArrayList<>();
    static final float METEOR_T = 3.6f, METEOR_V = 15f, METEOR_FALL = 9.5f;
    /** Aquile (tipo CROW), angioletti in girotondo (ANGEL) e soli (SUNNY): girano in tondo attorno a (x0, z0) col raggio reach. */
    public final List<Enemy3> foes = new ArrayList<>();
    /** Gemme {x, y, z, presa (0/1)}. */
    public final List<float[]> gems = new ArrayList<>();
    public float[] coin;
    public int gemsTaken;
    public boolean coinTaken;
    /** Per i test: un pilota automatico insegue le gemme e scansa le rocce. */
    public boolean autopilot;
    private final Random rnd;
    private boolean prevSpin;

    public Skyfall() { this(LEVEL); }

    public Skyfall(int id) { this(id, 4848); }

    private Skyfall(int id, long seed) {
        rnd = new Random(seed);
        top = id == TRIAL ? 1970f : 1300f;
        y = checkpointY = top;
        if (id == TRIAL) build(); else first();
    }

    // ------------------------------------------------------------------ il percorso

    /** Cursore: la quota a cui comincia il prossimo pezzo. */
    private float at;

    private void checkpoint(boolean deck) {
        checkpoints.add(at);
        if (deck) clouds.add(at - 14f);
        at -= 34f;
    }

    private void build() {
        at = top - 62f;
        // 1. le colonne: si impara a spostarsi, con un isolotto sotto ogni colonna
        float[][] col = {{-5f, 3f}, {5.5f, -4f}, {6f, 6f}, {-4f, -6f}};
        for (float[] c : col) { gemColumn(c[0], c[1], at, 5, 4.5f); rock(c[0], at - 36f, c[1], 3.4f); at -= 46f; }
        checkpoint(true);
        // 2. le isole a zig-zag: grandi, una di qua e una di là
        for (int i = 0; i < 4; i++) { float sd = i % 2 == 0 ? 1f : -1f; rock(sd * 5f, at, 2.5f * (float) Math.sin(i * 1.9f), 6.0f); gemColumn(-sd * 6.5f, -2.5f * (float) Math.sin(i * 1.9f), at + 3f, 3, 4f); at -= 29f; }
        at -= 8f;
        // 3. la gola: due pareti di massi, il varco serpeggia
        float high = at;
        for (int i = 0; i < 17; i++) { float y = high - i * 9.5f; float[] c = gorge((high - y) / 160f); for (int k = -1; k <= 1; k += 2) { float a = 0.5f * (float) Math.sin(i * 0.7f); rock(c[0] + k * 8.6f * (float) Math.cos(a), y - (k > 0 ? 3f : 0f), c[1] + k * 8.6f * (float) Math.sin(a), 4.3f + 0.7f * (float) Math.sin(i * 2.3f + k)); } }
        for (int i = 0; i < 16; i++) { float[] c = gorge((i * 10f + 2f) / 160f); gem(c[0], high - i * 10f - 2f, c[1]); }
        at = high - 168f;
        checkpoint(true);
        // 4. le aquile: girano larghe, ognuna alla sua quota
        for (int i = 0; i < 5; i++) { hawk(at - i * 20f, 3.5f + 2.6f * i % 9f, i % 2 == 0 ? 1 : -1); }
        diagonal(-7f, 5f, 6f, -5f, at - 4f, 44f, 5); diagonal(7f, 4f, -5f, -6f, at - 58f, 44f, 5);
        at -= 118f;
        // 5. l'isola col pozzo: sembra solo un ostacolo
        well(1.5f, at, -1f, 7f);
        at -= 40f;
        checkpoint(false);
        // 6. la tromba d'aria: le gemme le girano attorno, nel verso in cui trascina
        vortexes.add(new float[] {0f, 0f, at, at - 200f});
        for (int i = 0; i < 20; i++) { double a = 0.6 + i * 0.56; gem(7.2f * (float) Math.cos(a), at - 8f - i * 9.4f, 7.2f * (float) Math.sin(a)); }
        for (int i = 0; i < 6; i++) orbit(0f, at - 22f - i * 30f, 0f, 1.7f, 13.5f, 0.55f, i * 2.1f);
        at -= 226f;
        checkpoint(false);
        // 7. le meteore
        float[][] mt = {{5f, 3f, 0.3f}, {-5f, -3f, 2.6f}, {4f, -5f, 1.2f}, {-6f, 4f, 4.0f}, {6f, 0f, 5.4f}, {0f, 5f, 3.3f}, {-4f, -6f, 0.9f}};
        for (int i = 0; i < mt.length; i++) meteor(at + 58f - i * 19f, mt[i][2], mt[i][0], mt[i][1]);
        gemColumn(-5f, -2f, at, 4, 5f); gemColumn(4f, 5f, at - 38f, 4, 5f); gemColumn(-2f, 5.5f, at - 78f, 4, 5f); rock(-5f, at - 34f, -2f, 3.6f); rock(4.5f, at - 72f, 5f, 3.6f);
        at -= 122f;
        checkpoint(true);
        // 8. i girotondi degli angioletti, e i soli in giostra tra l'uno e l'altro
        for (int i = 0; i < 4; i++) {
            float sd = i % 2 == 0 ? 1f : -1f, y = at - i * 44f, cx = sd * 3f, cz = 2f * (float) Math.sin(i * 2.2f);
            dance(cx, y, cz, 5, 4.2f, 0.7f * sd); gemColumn(cx, cz, y + 6f, 4, 4.5f);
            foe(Enemy3.SUNNY, -sd * 4f, y - 22f, 0f, 4.6f, 1.9f * sd); if (i > 0) foe(Enemy3.SUNNY, -sd * 4f, y - 26f, 0f, 4.6f, -1.7f * sd);
        }
        at -= 196f;
        checkpoint(true);
        // 9. le giostre: anelli di massi che girano, si passa dal buco
        float[][] ho = {{0f, 0f}, {4.5f, 2f}, {-4f, -3f}};
        for (int i = 0; i < ho.length; i++) { for (int k = 0; k < 7; k++) orbit(ho[i][0], at, ho[i][1], 3.1f, 8.6f, i % 2 == 0 ? 0.5f : -0.6f, k * 0.8976f); gemColumn(ho[i][0], ho[i][1], at + 9f, 4, 4.5f); at -= 40f; }
        // 10. la corrente: l'aria sostiene, si gira piano raccogliendo gemme
        drafts.add(new float[] {0f, 0f, 8f, at, at - 84f});
        for (int i = 0; i < 15; i++) { double a = -1.0 - i * 0.62; gem(5.2f * (float) Math.cos(a), at - 6f - i * 5.2f, 5.2f * (float) Math.sin(a)); }
        at -= 100f;
        checkpoint(false);
        // 11. tutto insieme
        for (int i = 0; i < 6; i++) {
            float sd = i % 2 == 0 ? 1f : -1f, z = 4f * (float) Math.sin(i * 2.4f);
            rock(sd * 4f, at, z, 4.6f); rock(sd * 11.5f, at - 7f, -z, 3.6f);
            if (i % 2 == 1) hawk(at - 13f, 5f, (int) sd); else if (i > 0) meteor(at + 56f, i * 1.3f, sd * 5f, -z);
            gemColumn(-sd * 6f, -z * 0.6f, at + 3f, 3, 4.5f);
            at -= 31f;
        }
        gemColumn(0, 0, CHUTE_Y + 20f, 3, 4f);                       // le ultime, sopra il bersaglio
        clouds.add(150f);
        if (at < CHUTE_Y + 24f || at > CHUTE_Y + 90f) throw new IllegalStateException("la discesa finisce a " + at);
    }

    /** Il centro del varco nella gola, con u da 0 a 1. */
    private static float[] gorge(float u) { return new float[] {6f * (float) Math.sin(u * 7.2f), 4.5f * (float) Math.sin(u * 5.1f + 0.8f)}; }

    private void rock(float x, float y, float z, float r) { rocks.add(new float[] {x, y, z, r, 100 + rnd.nextInt(900)}); }

    private void orbit(float cx, float y, float cz, float r, float R, float w, float ph) { rocks.add(new float[] {cx + R * (float) Math.cos(ph), y, cz + R * (float) Math.sin(ph), r, 100 + rnd.nextInt(900), cx, cz, R, w, ph}); }

    private void hawk(float y, float rad, int dir) { foe(Enemy3.CROW, 0, y, 0, rad, 6.2f / rad * dir).skin = Enemy3.SKIN_HAWK; }

    private void meteor(float from, float ang, float x, float z) { meteors.add(new float[] {from, ang, x, z, -1f, 0f, -999f, 0f}); }

    private void gem(float x, float y, float z) { gems.add(new float[] {x, y, z, 0}); }

    private void gemColumn(float gx, float gz, float top, int count, float step) { for (int i = 0; i < count; i++) gem(gx, top - i * step, gz); }

    private void diagonal(float x0, float z0, float x1, float z1, float y, float h, int n) { for (int i = 0; i < n; i++) { float t = i / (n - 1f); gem(x0 + (x1 - x0) * t, y - h * t, z0 + (z1 - z0) * t); } }

    /** Girotondo di angioletti: tutti alla stessa quota, si tengono alla stessa distanza; si passa dal buco in mezzo o di fuori, mai in mezzo a loro. */
    private void dance(float cx, float y, float cz, int n, float rad, float w) {
        float ph = rnd.nextFloat() * 6.28f;
        for (int i = 0; i < n; i++) { Enemy3 e = foe(Enemy3.ANGEL, cx, y, cz, rad, w); e.t = ph + i * 6.2832f / n; e.anim = i * 0.7f; e.mode = 3; }
    }

    /** L'isola col pozzo: dall'alto sembra solo la più grande di tutte, ma ha un foro da parte a parte da cui sale un luccichio. Dentro c'è il gettone. */
    private void well(float x, float y, float z, float r) { rocks.add(new float[] {x, y, z, r, GIANT}); coin = new float[] {x, y - 0.5f, z}; }

    // ------------------------------------------------------------------ la discesa della storia

    private static final int COLUMN = 0, DIAGONAL = 1, ROCKS = 2, DANCE = 3, HAWKS = 4, RING = 5, HELIX = 6;
    private static final int[] EASY = {COLUMN, ROCKS, DIAGONAL, HAWKS, COLUMN, DANCE, ROCKS, RING};
    private static final int[] MID = {ROCKS, HAWKS, HELIX, DANCE, RING, DIAGONAL, ROCKS, HAWKS};
    private static final int[] HARD = {DANCE, ROCKS, HAWKS, RING, HELIX, DANCE, HAWKS, ROCKS};

    private void first() {
        clouds.addAll(java.util.Arrays.asList(1120f, 790f, 450f, 175f));
        float y = top - 50f;
        int n = 0;
        boolean coinDone = false;
        float nextCp = top - 220f;
        while (y > CHUTE_Y + 45f) {
            if (y < nextCp) {                                         // quota di ripartenza: un tratto sgombro
                checkpoints.add(y);
                gemsOn = true;
                column(rnd.nextFloat() * 8f - 4f, rnd.nextFloat() * 8f - 4f, y - 6f, 2, 4f);
                y -= 34f;
                nextCp -= 220f;
                continue;
            }
            int stage = y > top * 0.66f ? 0 : y > top * 0.33f ? 1 : 2;
            if (!coinDone && y < top * 0.55f) { y -= bigRock(y) + 34f; coinDone = true; continue; }
            int kind = stage == 0 ? EASY[n % EASY.length] : stage == 1 ? MID[n % MID.length] : HARD[n % HARD.length];
            gemsOn = kind == COLUMN || kind == HELIX || n % 2 == 0;       // le gemme solo in un tratto ogni due (più le colonne e le eliche)
            float h;
            switch (kind) {
                case COLUMN: { float[] p = spot(10f); column(p[0], p[1], y, 3, 6f); h = 20f; break; }
                case DIAGONAL: h = slant(y); break;
                case ROCKS: h = rockField(y, 2 + stage); break;
                case DANCE: h = dances(y, stage); break;
                case HAWKS: h = hawks(y, 2 + stage); break;
                case RING: h = ring(y); break;
                default: h = helix(y); break;
            }
            n++;
            y -= h + (stage == 0 ? 30f : stage == 1 ? 25f : 20f) + rnd.nextFloat() * 6f;
        }
        gemsOn = true;
        column(0, 0, CHUTE_Y + 20f, 3, 4f);                       // le ultime, sopra il bersaglio
    }

    private float[] spot(float r) {
        double a = rnd.nextFloat() * 2 * Math.PI;
        float d = (float) Math.sqrt(rnd.nextFloat()) * r;
        return new float[] {(float) Math.cos(a) * d, (float) Math.sin(a) * d};
    }

    private boolean gemsOn = true;

    private void column(float gx, float gz, float top, int count, float step) {
        if (!gemsOn) return;
        for (int i = 0; i < count; i++) gems.add(new float[] {gx, top - i * step, gz, 0});
    }

    private float slant(float y) {
        float[] a = spot(10f);
        double ang = rnd.nextFloat() * 2 * Math.PI;
        float bx = a[0] + (float) Math.cos(ang) * 9f, bz = a[1] + (float) Math.sin(ang) * 9f;
        float d = (float) Math.sqrt(bx * bx + bz * bz);
        if (d > FIELD_R - 3f) { bx *= (FIELD_R - 3f) / d; bz *= (FIELD_R - 3f) / d; }
        if (!gemsOn) return 30f;
        for (int i = 0; i < 4; i++) {
            float t = i / 3f;
            gems.add(new float[] {a[0] + (bx - a[0]) * t, y - t * 30f, a[1] + (bz - a[1]) * t, 0});
        }
        return 30f;
    }

    private boolean freeFor(float rx, float rz, float r) {
        if (Math.hypot(rx, rz) > FIELD_R - 1f) return false;
        return true;
    }

    private float rockField(float y, int count) {
        List<float[]> placed = new ArrayList<>();
        {                                                              // una roccia sempre sulla verticale del centro: chi sta fermo la prende
            float[] p = spot(2.5f), rock = {p[0], y - rnd.nextFloat() * 6f, p[1], 2.6f + rnd.nextFloat() * 0.8f, rnd.nextInt(1000)};
            placed.add(rock);
            rocks.add(rock);
        }
        for (int k = 0, tries = 0; k < count && tries < 200; tries++) {
            float[] p = spot(FIELD_R - 2f);
            float r = 2.2f + rnd.nextFloat() * 1.6f;
            boolean ok = freeFor(p[0], p[1], r);
            for (float[] q : placed) if (Math.hypot(q[0] - p[0], q[2] - p[1]) < q[3] + r + 2.5f) ok = false;
            if (!ok) continue;
            float[] rock = {p[0], y - rnd.nextFloat() * 10f, p[1], r, rnd.nextInt(1000)};
            placed.add(rock);
            rocks.add(rock);
            k++;
        }
        float[] best = openSpot(placed, 12f);                          // le gemme nel varco più largo
        column(best[0], best[1], y + 3f, 3, 5f);
        return 16f;
    }

    /** Il punto (dentro il raggio r) più lontano dalle rocce date. */
    private float[] openSpot(List<float[]> rs, float r) {
        float[] best = {0, 0};
        float bd = -1;
        for (int i = 0; i < 60; i++) {
            float[] p = spot(r);
            float d = 99f;
            for (float[] q : rs) d = Math.min(d, (float) Math.hypot(q[0] - p[0], q[2] - p[1]) - q[3]);
            if (d > bd) { bd = d; best = p; }
        }
        return best;
    }

    /** Uno o due girotondi, che girano uno all'opposto dell'altro; le gemme scendono nel buco. */
    private float dances(float y, int stage) {
        for (int i = 0; i < (stage == 0 ? 1 : 2); i++) {
            float[] p = spot(4f); float q = y - i * 17f;
            dance(p[0], q, p[1], stage < 2 ? 5 : 6, stage < 2 ? 3.9f : 4.3f, (0.65f + 0.1f * stage) * (i == 0 ? 1f : -1f));
            column(p[0], p[1], q + 4f, 3, 4f);
        }
        return stage == 0 ? 10f : 27f;
    }

    private float hawks(float y, int count) {
        for (int i = 0; i < count; i++) {
            float rad = 1.5f + i * 3.5f + rnd.nextFloat() * 1.5f;
            foe(Enemy3.CROW, 0, y - i * 5f, 0, rad, (5.5f + rnd.nextFloat() * 1.5f) / rad * (i % 2 == 0 ? 1 : -1)).skin = Enemy3.SKIN_HAWK;
        }
        slant(y + 4f);
        return 5f * count + 6f;
    }

    private float ring(float y) {
        int n = 7;
        float rad = 7.5f, ph = rnd.nextFloat() * 6.28f;
        for (int i = 0; i < n; i++) {
            double a = ph + 2 * Math.PI * i / n;
            rocks.add(new float[] {(float) Math.cos(a) * rad, y - (i % 2) * 2f, (float) Math.sin(a) * rad, 2.6f, rnd.nextInt(1000)});
        }
        column(0, 0, y + 8f, 4, 4f);                               // dritti nel buco in mezzo
        return 14f;
    }

    private float helix(float y) {
        float cx = rnd.nextFloat() * 6f - 3f, cz = rnd.nextFloat() * 6f - 3f;
        for (int i = 0; i < 3; i++) rocks.add(new float[] {cx, y - 4f - i * 11f, cz, 1.9f, rnd.nextInt(1000)});    // pilastro di rocce
        float ph = rnd.nextFloat() * 6.28f, dir = rnd.nextBoolean() ? 1 : -1;
        for (int i = 0; i < 4; i++) {                                 // mezzo giro attorno al pilastro, facile da seguire
            double a = ph + dir * Math.PI * i / 3;
            gems.add(new float[] {cx + (float) Math.cos(a) * 3.3f, y - i * 9f, cz + (float) Math.sin(a) * 3.3f, 0});
        }
        return 36f;
    }

    /** Il gettone: dentro il pozzo dell'isola più grande. */
    private float bigRock(float y) {
        float[] p = spot(5f);
        well(p[0], y, p[1], 6.2f);
        return 18f;
    }

    private Enemy3 foe(int type, float cx, float cy, float cz, float rad, float angSpeed) {
        Enemy3 e = new Enemy3(cx, cz, false, -99, 99);
        e.type = type;
        e.x0 = cx;
        e.z0 = cz;
        e.y = cy;
        e.reach = rad;
        e.sx = angSpeed;
        e.t = rnd.nextFloat() * 6.28f;
        foes.add(e);
        return e;
    }

    // ------------------------------------------------------------------ passo di gioco

    /** jx, jy: levetta; brake: primo tasto tenuto; spin: secondo tasto tenuto. */
    public void step(float dt, float jx, float jy, boolean brake, boolean spin) {
        time += dt;
        if (autopilot) { float[] a = autoInput(); jx = a[0]; jy = a[1]; brake = a[2] > 0; spin = a[3] > 0; }
        boolean spinTap = spin && !prevSpin;
        prevSpin = spin;
        for (Enemy3 e : foes) {
            e.anim += dt;
            e.hopT += dt;
            if (e.dead) { if (e.flung) { e.vy -= 20f * dt; e.y += e.vy * dt; e.x += e.vx * dt; e.z += e.vz * dt; } continue; }
            e.t += e.sx * dt;
            float nx = e.x0 + (float) Math.cos(e.t) * e.reach, nz = e.z0 + (float) Math.sin(e.t) * e.reach;
            e.vx = (nx - e.x) / Math.max(1e-4f, dt);
            e.vz = (nz - e.z) / Math.max(1e-4f, dt);
            e.yaw = (float) Math.atan2(e.vx, e.vz);
            e.x = nx;
            e.z = nz;
        }
        for (int i = shards.size() - 1; i >= 0; i--) {
            float[] q = shards.get(i); q[4] -= 17f * dt; q[0] += q[3] * dt; q[1] += q[4] * dt; q[2] += q[5] * dt;
            if ((q[8] += dt) > 2.2f) shards.remove(i);
        }
        for (float[] q : rocks) if (q.length > 5) { float a = q[9] + q[8] * time; q[0] = q[5] + q[7] * (float) Math.cos(a); q[2] = q[6] + q[7] * (float) Math.sin(a); }
        for (float[] q : meteors) {
            if (q[4] < 0f) { if (y < q[0] && y > q[0] - 30f && deadT < 0f) { q[4] = 0f; q[6] = q[0] - (FALL - METEOR_FALL) * METEOR_T; } else continue; }
            q[4] += dt; q[6] -= METEOR_FALL * dt;
            float d = METEOR_V * (q[4] - METEOR_T);
            q[5] = q[2] + d * (float) Math.cos(q[1]); q[7] = q[3] + d * (float) Math.sin(q[1]);
        }
        if (landed) { landT += dt; vx *= 0.9f; vz *= 0.9f; return; }
        if (deadT >= 0) {                                              // precipita girando, poi si riparte dalla quota di ripartenza
            deadT += dt;
            y += vy * dt;
            if (deadT > 1.3f) respawn();
            return;
        }
        if (invuln > 0) invuln -= dt;
        boolean chute = chuteT >= 0;
        float l = (float) Math.sqrt(jx * jx + jy * jy);
        if (l > 1) { jx /= l; jy /= l; }
        float hs = chute ? 6f : H_SPEED;
        float k = Math.min(1f, (chute ? 6f : 16f) * dt);               // risposta pronta: si va subito dove si spinge, e lasciando ci si ferma
        vx += (jx * hs - vx) * k;
        vz += (jy * hs - vz) * k;
        braking = brake && !chute;
        float ty = chute ? -CHUTE_FALL : braking ? -BRAKE : -FALL, lift = 3.2f;
        if (!chute) for (float[] q : drafts) if (y < q[3] && y > q[4] && Math.hypot(x - q[0], z - q[1]) < q[2]) { ty = braking ? -4.5f : -7f; lift = 5f; }
        float sx = 0f, sz = 0f;
        for (float[] q : vortexes) {                                    // tira verso il centro e trascina in tondo
            if (y > q[2] + 8f || y < q[3]) continue;
            float dx = q[0] - x, dz = q[1] - z, d = (float) Math.hypot(dx, dz), p = Math.max(0f, 1f - d / SUCK_R);
            if (d > 1e-3f) { sx += (dx / d * 8f - dz / d * -7f) * p; sz += (dz / d * 8f + dx / d * -7f) * p; }
        }
        vy += (ty - vy) * Math.min(1f, (chute ? 2.2f : lift) * dt);
        if (spinTap && spinCool <= 0 && !chute) { spinT = 0.55f; spinCool = 0.85f; }
        if (spinT > 0) { spinT -= dt; spinAngle += 22f * dt; } else spinAngle = 0;
        if (spinCool > 0) spinCool -= dt;
        x += (vx + sx) * dt;
        z += (vz + sz) * dt;
        y += vy * dt;
        float d = (float) Math.hypot(x, z);
        if (d > FIELD_R) {                                             // aria "densa" ai bordi: si resta sopra l'isola
            float nx = x / d, nz = z / d, out = vx * nx + vz * nz;
            x = nx * FIELD_R;
            z = nz * FIELD_R;
            if (out > 0) { vx -= nx * out; vz -= nz * out; }
        }
        if (y < CHUTE_Y && chuteT < 0) chuteT = 0;
        if (chuteT >= 0) chuteT += dt;
        for (float cp : checkpoints) if (y < cp - 2f && cp < checkpointY) checkpointY = cp;
        collide();
        pickups(dt);
        if (y <= ISLE_Y) { y = ISLE_Y; landed = true; vy = 0; landT = 0; }
    }

    public boolean spinning() { return spinT > 0; }

    private void collide() {
        for (int i = rocks.size() - 1; i >= 0; i--) {
            float[] r = rocks.get(i);
            float dx = x - r[0], dz = z - r[2], dy = y + 0.6f - r[1], h = (float) Math.sqrt(dx * dx + dz * dz);
            float rh = r[3] + R, rv = r[3] * 0.55f + 0.7f, q = (dx * dx + dz * dz) / (rh * rh) + dy * dy / (rv * rv);
            if (q >= 1f) continue;
            float mouth = HOLE * r[3];
            if (r[4] == GIANT && h < mouth) {                         // nel pozzo: le pareti lo tengono dentro, senza fargli male
                float in = mouth - R - 0.15f;
                if (h > in) { x = r[0] + dx / h * in; z = r[2] + dz / h * in; vx *= 0.5f; vz *= 0.5f; }
                continue;
            }
            smash(r); rocks.remove(i);
            if (h < 1e-3f) { dx = 1; h = 1; }
            vx += dx / h * 5f; vz += dz / h * 5f; vy = Math.max(vy, -5f);      // la botta lo frena, poi riprende a cadere in mezzo ai pezzi
            hit();
        }
        for (Enemy3 e : foes) {
            if (e.dead) continue;
            float dx = x - e.x, dz = z - e.z, dy = y + 0.6f - e.y;
            if (dx * dx + dz * dz + dy * dy >= 1.05f * 1.05f) continue;
            if (spinning() && e.type != Enemy3.SUNNY) {                // la giravolta abbatte aquile e angioletti
                e.dead = true;
                e.flung = true;
                e.vx = dx < 0 ? 4f : -4f;
                e.vy = 4f;
                e.vz = dz < 0 ? 4f : -4f;
                kills++;
            } else hit();
        }
        for (float[] q : meteors) {
            if (q[4] < 0f) continue;
            float dx = x - q[5], dz = z - q[7], dy = y + 0.6f - q[6];
            if (dx * dx + dz * dz + dy * dy < 1.7f * 1.7f) hit();
        }
        for (float[] q : vortexes) {
            float dx = x - q[0], dz = z - q[1], d = (float) Math.hypot(dx, dz);
            if (y > q[2] || y < q[3] || d > CORE_R) continue;
            hit();
            if (d < 1e-3f) { dx = 1f; d = 1f; }
            x = q[0] + dx / d * (CORE_R + 0.1f); z = q[1] + dz / d * (CORE_R + 0.1f);
            vx = dx / d * 26f; vz = dz / d * 26f;                      // sputato fuori
        }
    }

    /** L'isola va in frantumi: i pezzi schizzano di lato e cadono con lui. */
    private void smash(float[] r) {
        crash = new float[] {r[0], r[1], r[2], r[3], time};
        int n = r[4] == GIANT ? 26 : 15;
        for (int i = 0; i < n; i++) {
            double a = 6.2832 * (i + 0.6 * hash(i + 3)) / n; float d = r[3] * (0.35f + 0.55f * hash(i + 40)), sp = 5f + 8f * hash(i + 80), ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            shards.add(new float[] {r[0] + ca * d, r[1] + r[3] * 0.4f * (hash(i + 120) - 0.5f), r[2] + sa * d, ca * sp, -9f - 7f * hash(i + 160), sa * sp, r[3] * (0.14f + 0.17f * hash(i + 200)) * (n > 20 ? 0.62f : 1f), r[4] + i * 7, 0f});
        }
    }

    private static float hash(int i) { float h = (float) Math.sin(i * 127.1f + 311.7f) * 43758.5453f; return h - (float) Math.floor(h); }

    private void hit() {
        if (invuln > 0 || deadT >= 0) return;
        hits++;
        invuln = 1.5f;
    }

    /** Chiamato da World3D quando finiscono i punti vita. */
    public void die() {
        deadT = 0;
        vx = vz = 0;
        vy = -8f;
    }

    private void respawn() {
        deadT = -1f;
        x = 0;
        z = 0;
        y = checkpointY;
        vx = vz = 0;
        vy = -FALL * 0.5f;
        invuln = 3f;
        chuteT = -1f;
        for (float[] q : meteors) if (q[0] <= checkpointY) q[4] = -1f;
    }

    private void pickups(float dt) {
        for (float[] g : gems) {                                       // calamita: le gemme vicine volano verso il robot
            if (g[3] != 0) continue;
            float dx = x - g[0], dz = z - g[2], dy = y + 0.6f - g[1], h2 = dx * dx + dz * dz;
            if (h2 < MAGNET * MAGNET && dy < 5f && dy > -3f) {
                float h = (float) Math.sqrt(h2) + 1e-3f, pull = Math.min(h, 36f * dt);
                g[0] += dx / h * pull;
                g[2] += dz / h * pull;
                g[1] += Math.signum(dy) * Math.min(Math.abs(dy), 0.5f);
            }
            if (h2 < 1.8f * 1.8f && Math.abs(dy) < 2.4f) { g[3] = 1; gemsTaken++; }
        }
        if (coin != null && !coinTaken) {
            float dx = x - coin[0], dz = z - coin[2], dy = y + 0.6f - coin[1];
            if (dx * dx + dz * dz < 1.9f * 1.9f && Math.abs(dy) < 2f) coinTaken = true;
        }
    }

    // ------------------------------------------------------------------ pilota automatico (test)

    private float[] autoInput() {
        float[] r = new float[4];
        float[] tgt = null;
        float best = 1e9f;
        for (float[] g : gems) {
            if (g[3] != 0 || g[1] > y + 0.5f || g[1] < y - 45f) continue;
            float dh = (float) Math.hypot(g[0] - x, g[2] - z), t = (y - g[1]) / BRAKE;
            if (dh > 7f * t + 1.5f) continue;                       // irraggiungibile anche frenando
            float score = (y - g[1]) + dh * 0.5f;
            if (score < best) { best = score; tgt = g; }
        }
        float sx = 0, sz = 0;
        if (tgt != null) {
            sx = tgt[0] - x; sz = tgt[2] - z;
            float dh = (float) Math.hypot(sx, sz), t = (y - tgt[1]) / FALL;
            if (dh > 6.5f * t) r[2] = 1;
        }
        for (float[] rk : rocks) {                                   // scansa le rocce che stanno per arrivare
            float dy = y - rk[1];
            if (dy < -2f || dy > 22f) continue;
            float dx = x - rk[0], dz = z - rk[2], h = (float) Math.hypot(dx, dz);
            if (h < rk[3] + 2.2f) { float w = (rk[3] + 2.2f - h) * 3f; sx += dx / Math.max(0.1f, h) * w; sz += dz / Math.max(0.1f, h) * w; r[2] = 1; }
        }
        for (Enemy3 e : foes) {
            if (e.dead || e.type == Enemy3.SUNNY) continue;
            float dy = y - e.y;
            if (dy < -1f || dy > 8f) continue;
            if (Math.hypot(x - e.x, z - e.z) < 2.5f) r[3] = 1;
        }
        float l = (float) Math.hypot(sx, sz);
        if (l > 0.3f) { r[0] = sx / l; r[1] = sz / l; }
        return r;
    }
}
