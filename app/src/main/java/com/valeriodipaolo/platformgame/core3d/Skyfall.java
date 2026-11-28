package com.valeriodipaolo.platformgame.core3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Caduta dal cielo: il robot si lancia da altissimo e precipita verso un'isola in mezzo al mare. In caduta libera si sposta in
 * ogni direzione con la levetta; il primo tasto apre le braccia e frena (si scende più piano, si ha tempo di spostarsi), il
 * secondo fa la giravolta che abbatte falchi e nuvole temporalesche. Lungo la discesa: isolotti di roccia sospesi da evitare,
 * nuvole che scaricano fulmini verso il basso, falchi che girano in tondo, e le gemme in colonne, diagonali ed eliche da
 * inseguire. Vicino all'isola si apre il paracadute; toccare terra è la vittoria. Logica pura: la disegna SkyfallScene.
 */
public final class Skyfall {
    public static final int LEVEL = 48;
    /** Quota di partenza, raggio della cima piatta dell'isola, quota della cima, raggio entro cui ci si muove, quota del paracadute. */
    public static final float TOP = 1300f, ISLE_R = 16f, ISLE_Y = 3f, FIELD_R = 17f, CHUTE_Y = 55f;
    /** Raggio entro cui le gemme vengono attirate dal robot. */
    static final float MAGNET = 3.6f;
    static final float H_SPEED = 14f, FALL = 19f, BRAKE = 9f, CHUTE_FALL = 4.2f, R = 0.45f, BOLT = 14f;
    /** Strati di nuvole (solo scenografia: ci si passa attraverso). */
    public static final float[] CLOUDS = {1120f, 790f, 450f, 175f};

    public float x, y = TOP, z, vx, vy = -FALL, vz, time, spinT, spinCool, spinAngle, chuteT = -1f, invuln, deadT = -1f, landT;
    public boolean landed, braking;
    /** Colpi presi (li conta World3D, che toglie i punti vita) e giravolte andate a segno. */
    public int hits, kills;
    public float checkpointY = TOP;
    public final List<Float> checkpoints = new ArrayList<>();
    /** Isolotti sospesi {x, y, z, raggio, seme}: ellissoidi schiacciati (alti poco più di metà del raggio). */
    public final List<float[]> rocks = new ArrayList<>();
    /** Falchi (tipo CROW, aspetto HAWK) e nuvole temporalesche (STORM): girano in tondo attorno a (x0, z0) col raggio reach. */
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

    public Skyfall() { this(4848); }

    public Skyfall(long seed) {
        rnd = new Random(seed);
        build();
    }

    // ------------------------------------------------------------------ il percorso

    private static final int COLUMN = 0, DIAGONAL = 1, ROCKS = 2, STORMS = 3, HAWKS = 4, RING = 5, HELIX = 6;
    private static final int[] EASY = {COLUMN, ROCKS, DIAGONAL, HAWKS, COLUMN, STORMS, ROCKS, RING};
    private static final int[] MID = {ROCKS, HAWKS, HELIX, STORMS, RING, DIAGONAL, ROCKS, HAWKS};
    private static final int[] HARD = {STORMS, ROCKS, HAWKS, RING, HELIX, STORMS, HAWKS, ROCKS};

    private void build() {
        float y = TOP - 50f;
        int n = 0;
        boolean coinDone = false;
        float nextCp = TOP - 220f;
        while (y > CHUTE_Y + 45f) {
            if (y < nextCp) {                                         // quota di ripartenza: un tratto sgombro
                checkpoints.add(y);
                gemsOn = true;
                gemColumn(rnd.nextFloat() * 8f - 4f, rnd.nextFloat() * 8f - 4f, y - 6f, 2, 4f);
                y -= 34f;
                nextCp -= 220f;
                continue;
            }
            int stage = y > TOP * 0.66f ? 0 : y > TOP * 0.33f ? 1 : 2;
            if (!coinDone && y < TOP * 0.55f) { y -= bigRock(y) + 34f; coinDone = true; continue; }
            int kind = stage == 0 ? EASY[n % EASY.length] : stage == 1 ? MID[n % MID.length] : HARD[n % HARD.length];
            gemsOn = kind == COLUMN || kind == HELIX || n % 2 == 0;       // le gemme solo in un tratto ogni due (più le colonne e le eliche)
            float h;
            switch (kind) {
                case COLUMN: { float[] p = spot(10f); gemColumn(p[0], p[1], y, 3, 6f); h = 20f; break; }
                case DIAGONAL: h = diagonal(y); break;
                case ROCKS: h = rockField(y, 2 + stage); break;
                case STORMS: h = storms(y, 2 + stage); break;
                case HAWKS: h = hawks(y, 2 + stage); break;
                case RING: h = ring(y); break;
                default: h = helix(y); break;
            }
            n++;
            y -= h + (stage == 0 ? 30f : stage == 1 ? 25f : 20f) + rnd.nextFloat() * 6f;
        }
        gemsOn = true;
        gemColumn(0, 0, CHUTE_Y + 20f, 3, 4f);                       // le ultime, sopra il bersaglio
    }

    private float[] spot(float r) {
        double a = rnd.nextFloat() * 2 * Math.PI;
        float d = (float) Math.sqrt(rnd.nextFloat()) * r;
        return new float[] {(float) Math.cos(a) * d, (float) Math.sin(a) * d};
    }

    private boolean gemsOn = true;

    private void gemColumn(float gx, float gz, float top, int count, float step) {
        if (!gemsOn) return;
        for (int i = 0; i < count; i++) gems.add(new float[] {gx, top - i * step, gz, 0});
    }

    private float diagonal(float y) {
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
        gemColumn(best[0], best[1], y + 3f, 3, 5f);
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

    private float storms(float y, int count) {
        float r0 = 1.2f + rnd.nextFloat() * 1.2f;                     // la prima gira stretta attorno al centro
        for (int i = 0; i < count; i++) {
            Enemy3 e = foe(Enemy3.STORM, 0, y - i * 2f, 0, r0 + i * 4.2f, (0.35f + rnd.nextFloat() * 0.25f) * (i % 2 == 0 ? 1 : -1));
            e.hopT = rnd.nextFloat() * 3.6f;
        }
        double ga = rnd.nextFloat() * 2 * Math.PI;                     // le gemme in mezzo tra due giri di nuvole
        float gr = r0 + 2.1f;
        gemColumn((float) Math.cos(ga) * gr, (float) Math.sin(ga) * gr, y + 2f, 3, 5f);
        return BOLT + 4f;
    }

    private float hawks(float y, int count) {
        for (int i = 0; i < count; i++) {
            float rad = 1.5f + i * 3.5f + rnd.nextFloat() * 1.5f;
            foe(Enemy3.CROW, 0, y - i * 5f, 0, rad, (5.5f + rnd.nextFloat() * 1.5f) / rad * (i % 2 == 0 ? 1 : -1)).skin = Enemy3.SKIN_HAWK;
        }
        diagonal(y + 4f);
        return 5f * count + 6f;
    }

    private float ring(float y) {
        int n = 7;
        float rad = 7.5f, ph = rnd.nextFloat() * 6.28f;
        for (int i = 0; i < n; i++) {
            double a = ph + 2 * Math.PI * i / n;
            rocks.add(new float[] {(float) Math.cos(a) * rad, y - (i % 2) * 2f, (float) Math.sin(a) * rad, 2.6f, rnd.nextInt(1000)});
        }
        gemColumn(0, 0, y + 8f, 4, 4f);                               // dritti nel buco in mezzo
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

    /** Il gettone: sotto un isolotto enorme, nel suo centro. Ci si arriva solo frenando subito dopo averlo scavalcato di lato. */
    private float bigRock(float y) {
        float[] p = spot(5f);
        float r = 5.2f;
        rocks.add(new float[] {p[0], y, p[1], r, 77});
        coin = new float[] {p[0], y - r * 0.55f - 7f, p[1]};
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
        float ty = chute ? -CHUTE_FALL : braking ? -BRAKE : -FALL;
        vy += (ty - vy) * Math.min(1f, (chute ? 2.2f : 3.2f) * dt);
        if (spinTap && spinCool <= 0 && !chute) { spinT = 0.55f; spinCool = 0.85f; }
        if (spinT > 0) { spinT -= dt; spinAngle += 22f * dt; } else spinAngle = 0;
        if (spinCool > 0) spinCool -= dt;
        x += vx * dt;
        z += vz * dt;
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
        for (float[] r : rocks) {
            float dx = x - r[0], dz = z - r[2], dy = y + 0.6f - r[1];
            float rh = r[3] + R, rv = r[3] * 0.55f + 0.7f;
            float q = (dx * dx + dz * dz) / (rh * rh) + dy * dy / (rv * rv);
            if (q < 1f) {
                float h = (float) Math.sqrt(dx * dx + dz * dz);
                if (h < 1e-3f) { dx = 1; dz = 0; h = 1; }
                float need = rh * (float) Math.sqrt(Math.max(0f, 1f - dy * dy / (rv * rv))) + 0.05f;
                x = r[0] + dx / h * need;
                z = r[2] + dz / h * need;
                vx = dx / h * 2.5f;
                vz = dz / h * 2.5f;
                hit();
            }
        }
        for (Enemy3 e : foes) {
            if (e.dead) continue;
            float dx = x - e.x, dz = z - e.z, dy = y + 0.6f - e.y;
            boolean storm = e.type == Enemy3.STORM;
            float body = storm ? 1.5f : 0.95f;
            if (dx * dx + dz * dz + dy * dy < body * body) {
                if (spinning()) {                                     // la giravolta li abbatte
                    e.dead = true;
                    e.flung = true;
                    e.vx = dx < 0 ? 4f : -4f;
                    e.vy = 4f;
                    e.vz = dz < 0 ? 4f : -4f;
                    kills++;
                } else hit();
            } else if (storm && Enemy3.stormPhase(e.hopT) == 2 && dx * dx + dz * dz < 1.0f && y < e.y && y > e.y - BOLT) {
                hit();                                                 // fulmine verso il basso
            }
        }
    }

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
            if (dx * dx + dz * dz < 1.4f * 1.4f && Math.abs(dy) < 2f) coinTaken = true;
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
            if (e.dead) continue;
            float dy = y - e.y;
            if (dy < -1f || dy > 8f) continue;
            if (Math.hypot(x - e.x, z - e.z) < 2.5f) r[3] = 1;
        }
        float l = (float) Math.hypot(sx, sz);
        if (l > 0.3f) { r[0] = sx / l; r[1] = sz / l; }
        return r;
    }
}
