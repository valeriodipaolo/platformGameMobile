package com.valeriodipaolo.platformgame.core;

/**
 * I nemici del 2D si comportano come quelli del 3D (World3D.stepEnemies e stepNew3): stessi tempi, stessi avvisi, stessi colpi che li battono.
 * Cambiano solo le misure: qui il robot corre a 8 caselle al secondo invece di 7 e le distanze lungo la strada sono di un quarto più larghe (K).
 * Se si cambia un comportamento da una parte va cambiato anche dall'altra; CheckFoes confronta le regole.
 */
final class Foes2D {
    private Foes2D() {}

    static final float K = 1.25f, SPEED = 1.6f * K;
    /** Scoppio del riccio di castagna; piccola pausa dell'aquila prima della picchiata. */
    static final float BURR_R = 1.75f;
    /** Tronco che dondola: distanza dal perno, ampiezza, periodo, raggio (come World3D.BELL_*). */
    static final float LOG_L = 4.6f, LOG_A = 0.80f, LOG_T = 3.6f, LOG_R = 0.72f, LOG_H = 1.15f;
    static final float AIM = 0.95f, ROSE_V = 8.5f * K;

    /** Schiacciato saltandogli in testa. */
    static boolean stompable(Enemy e) {
        switch (e.type) {
            case Enemy.HOG: case Enemy.WHIRL: case Enemy.TWISTER: case Enemy.CHESTNUT: case Enemy.LAPILLO: case Enemy.STAR: case Enemy.SUNNY: case Enemy.STORM: case Enemy.BELL: return false;
            case Enemy.PLANT: return e.mode != 2;
            default: return true;
        }
    }

    /** Battuto dalla giravolta. */
    static boolean spinnable(Enemy e) {
        switch (e.type) {
            case Enemy.WHIRL: case Enemy.TWISTER: case Enemy.CHESTNUT: case Enemy.STORM: case Enemy.BELL: case Enemy.STAR: case Enemy.SUNNY: return false;      // stelle e soli non li batte niente: si schivano
            default: return true;
        }
    }

    /** Toccarlo non fa male: feriscono solo i suoi colpi (palle di neve, boccioli, fulmini, scoppio del riccio), o in quel momento è nascosto. */
    static boolean soft(Enemy e) {
        switch (e.type) {
            case Enemy.SNOWMAN: case Enemy.ANGEL: case Enemy.STORM: case Enemy.CHESTNUT: return true;
            case Enemy.LAPILLO: return e.mode == 0;
            case Enemy.STAR: return e.mode == 1;
            default: return false;
        }
    }

    /**
     * Dove andrà a schiantarsi la stella: out = {x, riga, secondi che mancano (0 = appena caduta)}. Si calcola ogni volta, perché le casse su cui cade si rompono e
     * la volta dopo arriva più in basso. false = finisce nel vuoto.
     */
    static boolean starSpot(Level lv, Enemy e, float[] out) {
        boolean set = !Float.isNaN(e.spotX);
        float x = set ? e.spotX : e.x0 + e.w / 2, y = set ? e.spotY - 0.4f : e.y0 + e.h, dt = 0.02f, vx = e.lo, vy = e.hi;
        if (set) x -= vx * 0.4f / vy;
        for (int i = 0; i < 400 && y < lv.h; i++, x += vx * dt, y += vy * dt) {
            if (y < 0.5f) continue;
            float g = under(lv, x, y);
            if (g > y) continue;
            out[0] = x; out[1] = g; out[2] = e.mode == 1 ? 0f : Math.max(0f, (g - e.y - e.h) / vy);
            return true;
        }
        return false;
    }

    /** Riga del terreno sotto (x, dalla quota y in giù); 1000 = vuoto. */
    static float under(Level lv, float x, float y) {
        int tx = (int) Math.floor(x);
        for (int ty = Math.max(0, (int) Math.floor(y)); ty < lv.h; ty++) {
            if (lv.slope(tx, ty)) return lv.slopeTop(tx, ty, x);
            if (lv.solid(tx, ty) || lv.get(tx, ty) == Level.CLOUD || lv.get(tx, ty) == Level.FAKE_GROUND) return ty;
        }
        return 1000f;
    }

    /** Da x0 a x1, alla quota dei piedi foot, si passa camminando? (niente muri, niente vuoti) */
    static boolean clear(Level lv, float x0, float x1, float foot) {
        float s = x1 > x0 ? 0.5f : -0.5f;
        for (float x = x0; (x1 - x) * s > 0; x += s) {
            float g = under(lv, x, foot - 1.2f);
            if (g > foot + 1.1f || g < foot - 1.1f) return false;
        }
        return true;
    }

    /** Dove ricade un balzo lungo d c'è terreno, più o meno alla stessa altezza, e niente muri in mezzo? */
    static boolean landing(Level lv, Enemy e, float d) {
        float x = e.x + e.w / 2, foot = e.y + e.h;
        for (float q = 0.5f; q < d + 0.45f; q += 0.5f) {
            float g = under(lv, x + e.dir * q, foot - 1.4f);
            if (g < foot - 1.3f || q > d - 0.6f && g > foot + 1.3f) return false;
        }
        return true;
    }

    /** In un balzo lungo d e alto h la testa passa? (niente soffitti in mezzo: sotto una volta bassa si va a balzi piccoli) */
    static boolean headroom(Level lv, Enemy e, float d, float h) {
        for (float q = 0.1f; q <= d; q += 0.1f) {
            float u = q / d, x = e.x + e.dir * q; int top = (int) Math.floor(e.y - 4f * h * u * (1f - u) + 0.02f);
            if (lv.solid((int) Math.floor(x + 0.02f), top) || lv.solid((int) Math.floor(x + e.w - 0.02f), top)) return false;
        }
        return true;
    }

    private static void keep(Enemy e) { if (e.hi > e.lo) { if (e.x > e.hi) e.dir = -1; else if (e.x < e.lo) e.dir = 1; } }

    /** Un balzo: parte con la spinta che serve per salire di h in un volo lungo T secondi, e vola con la gravità di quel balzo. */
    private static void fly(Game g, Enemy e, float speed, float h, float T, float dt) {
        e.vx = e.onGround ? 0f : e.dir * speed;
        e.vy = Math.min(22f, e.vy + 8f * h / (T * T) * dt);
        e.move(g.level, dt);
        if (e.hitWall) { e.dir = -e.dir; e.sdir = e.dir; }
        if (e.y > g.level.h + 2) e.dead = true;
    }
    private static void leap(Enemy e, float h, float T) { e.vy = -4f * h / T; e.onGround = false; }

    /** Un passo del nemico; false se il suo movimento resta quello di Game (chi cammina). */
    static boolean step(Game g, Enemy e, float dt) {
        Level lv = g.level;
        Body p = g.player;
        float pcx = p.x + p.w / 2, pcy = p.y + p.h / 2, foot = p.y + p.h, ecx = e.x + e.w / 2, dx = pcx - ecx, ad = Math.abs(dx);
        boolean on = g.state == Game.PLAYING;
        switch (e.type) {
            case Enemy.BEETLE: case Enemy.HOG:
                e.anim += dt;
                g.walk(e, e.type == Enemy.HOG ? SPEED * 0.8f : SPEED, dt, true);
                return true;
            case Enemy.CROW: {
                // va e viene planando: rallenta e si gira in alto, agli estremi, e fra l'uno e l'altro scende in picchiata fino alle gambe del robot.
                // Agli estremi ci si passa sotto, in mezzo si salta: il ritmo lo decide la strada, non un orologio
                e.anim += dt; e.t += dt;
                if (e.hi - e.lo < 2f) { e.lo = e.x0 - 3f; e.hi = e.x0 + 3f; }
                float R = e.hi - e.lo, T = R / 4.6f + 0.5f, c = (e.t + Math.max(0f, Math.min(1f, (e.x0 - e.lo) / R)) * T) % (2f * T) / T, u = c < 1f ? c : 2f - c;
                float q = u - 0.09f * (float) Math.sin(6.28319f * u), ox = e.x, oy = e.y;
                int n = Math.max(1, Math.round(R / 7f));
                e.dir = c < 1f ? 1 : -1; e.x = e.lo + R * q;
                float su = Math.min(u, 1f - u) * T;                      // secondi dall'estremo più vicino: lì si volta con calma
                e.sdir = (c < 1f) == (u < 0.5f) ? e.dir * Math.min(1f, su / 0.25f) : e.dir;
                float gnd = 1000f, from = e.baseY - 0.5f;
                for (float k = -0.6f; k <= 2.6f; k += 0.8f) gnd = Math.min(gnd, under(lv, Math.max(e.lo, Math.min(e.hi + e.w, ecx + (k < 0.7f ? k : k * e.dir))), from));      // guarda avanti, ma solo dentro il suo giro
                if (Float.isNaN(e.floor)) e.floor = gnd > 900f ? e.baseY + 2.4f : gnd;
                if (gnd > 900f) gnd = e.floor;                          // sul vuoto tiene la quota che aveva
                e.floor = gnd < e.floor ? Math.max(gnd, e.floor - 6f * dt) : Math.min(gnd, e.floor + 3f * dt);
                float dip = 0.5f - 0.5f * (float) Math.cos(6.28319f * n * q);
                e.y = e.floor - (2.0f - 1.7f * dip) - 0.05f * (float) Math.sin(e.anim * 8f) - e.h;
                e.vx = (e.x - ox) / Math.max(1e-4f, dt); e.vy = (e.y - oy) / Math.max(1e-4f, dt);
                return true;
            }
            case Enemy.ACORN: {
                e.anim += dt;
                if (lv.theme == 1) {                               // scoiattolo: una raffica di balzi bassi e svelti, poi si ferma ritto
                    e.t += dt;
                    hops(g, e, e.t % 2.6f < 1.5f, 0f, dt, QUICK);
                } else hops(g, e, true, 0.25f, dt, LONG);           // cavalletta, lepre, brace, rana: ferma un attimo, poi un balzo in avanti
                return true;
            }
            case Enemy.STORM: {                               // vaga lenta, si ferma, si carica, scaglia il fulmine; è vapore: non la si colpisce e non ferisce
                e.anim += dt; e.hop += dt;
                if (Game.stormPhase(e.hop) == 0) { e.x += Game.steer(e, dt) * SPEED * 0.7f * dt; if (e.x > e.hi) { e.x = e.hi; e.dir = -1; } else if (e.x < e.lo) { e.x = e.lo; e.dir = 1; } }
                e.y = e.baseY + 0.2f * (float) Math.sin(e.anim * 1.8f);
                float c = e.hop % 3.6f - 3.0f;
                if (on && c >= 0f && c < 0.35f && ad < 0.95f && foot > e.y + e.h && p.y < g.boltBottom(e)) g.hurtFrom(pcx, p.y - 2f);
                return true;
            }
            case Enemy.CHESTNUT:                              // trema quando passi sotto, cade e scoppia: ferisce solo lo scoppio, a chi è a terra lì vicino
                e.anim += dt; e.t += dt;
                if (e.mode < 2) {                             // rotta la cassa a cui sta appeso non può restare a mezz'aria: cade subito
                    boolean held = lv.solid((int) Math.floor(ecx), (int) Math.floor(e.baseY - 0.3f));
                    if (held) e.held = true; else if (e.held) { e.mode = 2; e.vy = 0; }
                }
                if (e.mode == 0 && e == g.coinFoe) return true;      // quello sopra il masso crepato non si stacca da solo: bisogna rompergli la cassa
                if (e.mode == 0 && foot > under(lv, ecx, e.y0 + 0.9f) + 2f) return true;      // il robot è sotto quel prato, in galleria
                if (e.mode == 0) { if (dx > -4.2f * K && dx < 0.8f * K && p.y > e.y || dx < 4.2f * K && dx > 0f && p.vx < -1f && p.y > e.y) { e.mode = 1; e.t = 0; } }
                else if (e.mode == 1) { if (e.t > 0.3f) { e.mode = 2; e.vy = 0; } }
                else {
                    e.vy += 45f * dt; e.y += e.vy * dt;
                    float gnd = under(lv, ecx, e.y0 + 0.9f);
                    if (e.y + e.h >= gnd) { g.booms.add(new float[] {ecx, gnd, 0f}); e.dead = true; if (e == g.coinFoe) g.split(); }
                    else if (e.y > lv.h + 2) e.dead = true;
                }
                return true;
            case Enemy.OWL: {                                 // ondeggia al suo posto; se il robot è a tiro piomba dove lui sta, lo sorvola, risale e torna
                e.anim += dt; e.t += dt;
                float mid = e.hi > e.lo ? (e.lo + e.hi) / 2 : e.x0, home = mid + 1.4f * K * (float) Math.sin(e.anim * 0.9f), ox = e.x;
                if (e.mode == 0) {
                    e.x += (home - e.x) * Math.min(1f, 2f * dt); e.y += (e.baseY + 0.25f * (float) Math.sin(e.anim * 2.2f) - e.y) * Math.min(1f, 4f * dt);
                    e.dir = dx >= 0 ? 1 : -1;
                    if (on && e.t > 1.6f && ad > 1.2f && ad < 8f * K && p.y > e.baseY + 0.8f && foot < e.baseY + 9f) {
                        e.mode = 1; e.t = 0; e.ax = e.x; e.ay = e.y; e.bx = p.x - (pcx - ecx >= 0 ? -0.2f : 0.2f); e.by = p.y + 0.15f;
                        float gnd = under(lv, pcx, p.y); if (gnd < 900f) e.by = Math.min(gnd - 0.7f - e.h * 0.5f, e.by + 0.6f);
                    }
                } else if (e.mode == 1) {
                    float u = Math.min(1f, e.t / 0.85f), uh = u * (2 - u), v = 1 - u;
                    e.x = e.ax + (e.bx - e.ax) * uh; e.y = e.ay + (e.by - e.ay) * (1 - v * v * v);
                    if (u >= 1f) { e.mode = 2; e.t = 0; float s = e.bx >= e.ax ? 1f : -1f; e.ax = e.x; e.ay = e.y; e.bx = e.x + s * 3.2f * K; e.by = e.baseY - 1.2f; }
                } else if (e.mode == 2) {
                    float u = Math.min(1f, e.t / 0.8f), us = u * u * (3 - 2 * u);
                    e.x = e.ax + (e.bx - e.ax) * (float) Math.sin(u * 1.5708f); e.y = e.ay + (e.by - e.ay) * us;
                    if (u >= 1f) { e.mode = 3; e.t = 0; e.ax = e.x; e.ay = e.y; }
                } else {
                    float u = Math.min(1f, e.t / 1.2f), us = u * u * (3 - 2 * u);
                    e.x = e.ax + (home - e.ax) * us; e.y = e.ay + (e.baseY - e.ay) * us;
                    if (u >= 1f) { e.mode = 0; e.t = 0; }
                }
                if (e.mode != 0 && Math.abs(e.x - ox) > 0.002f) e.dir = e.x > ox ? 1 : -1;
                e.sdir = e.dir;
                return true;
            }
            case Enemy.PENGUIN: {                             // zampetta su e giù; se vede il robot si butta sulla pancia e scivola dritto, poi si rialza e torna
                e.anim += dt; e.t += dt;
                float ef = e.y + e.h;
                if (e.mode == 0) {
                    if (on && e.t > 1.6f && ad < 7.5f * K && Math.abs(foot - ef) < 1.3f && clear(lv, ecx, pcx, ef)) { e.dir = dx > 0 ? 1 : -1; e.sdir = e.dir; e.mode = 1; e.t = 0; }
                    else g.walk(e, SPEED * 0.6f, dt, true);
                } else if (e.mode == 1) {
                    if (g.crash((int) Math.floor(ecx + e.dir * 0.95f), (int) Math.floor(ef - 0.3f), true)) e.t = Math.min(e.t, 1.6f);      // lanciato sulla pancia sfonda le casse, anche le rinforzate
                    if (e.t > 2.2f || !clear(lv, ecx, ecx + e.dir * 0.9f, ef)) { e.mode = 2; e.t = 0; }
                    else { e.sdir = e.dir; e.vx = e.dir * SPEED * 4.6f; e.vy = Math.min(22f, e.vy + 75f * dt); e.move(lv, dt); if (e.hitWall) { e.mode = 2; e.t = 0; } }
                } else { e.vx = 0; e.vy = Math.min(22f, e.vy + 75f * dt); e.move(lv, dt); if (e.t > 0.7f) { e.mode = 0; e.t = 0; if (e.hi > e.lo) e.dir = e.x > (e.lo + e.hi) / 2 ? -1 : 1; } }
                if (e.y > lv.h + 2) e.dead = true;
                return true;
            }
            case Enemy.SNOWMAN:                               // fermo: carica il braccio (si vede), poi tira una palla dritta al petto; toccarlo non fa male
                e.anim += dt; e.t += dt;
                g.walk(e, 0, dt, false);
                e.dir = dx >= 0 ? 1 : -1; e.sdir = e.dir;
                if (e.mode == 0) { if (on && ad > 1f && ad < 11f && e.t > 1.4f && Math.abs(foot - e.y - e.h) < 5f) { e.mode = 1; e.t = 0; } }
                else if (e.t > 0.7f) {
                    e.mode = 0; e.t = 0;
                    float sp = 7.5f * K, tt = Math.max(1f, ad) / sp, h = pcy - (e.y - 0.05f);
                    g.shots.add(new float[] {ecx + e.dir * 0.35f, e.y - 0.05f, e.dir * sp, (h - 0.5f * 14f * tt * tt) / tt, 0f, g.enemies.indexOf(e)});
                }
                return true;
            case Enemy.LAPILLO: {                             // nascosto, poi un balzo svelto fuori dalla lava
                e.anim += dt; e.t += dt;
                float per = e.lo > 0 ? e.lo : 2.6f, hgt = e.hi > 0 ? e.hi : 3f, c = e.t % per, u = (c - (per - 0.9f)) / 0.9f;
                e.mode = u >= 0f ? 1 : 0;
                e.y = u < 0f ? e.baseY + 3f : e.baseY - hgt * 4f * u * (1f - u) + 0.3f;
                if (u >= 0f && Levels2N.has(g.levelNo) && Levels.crates(g.levelNo)) g.crash((int) Math.floor(ecx), (int) Math.floor(e.y + 0.2f), false);      // brucia la cassa di legno che ha sopra; il ferro no
                return true;
            }
            case Enemy.SALAMANDER: {
                e.anim += dt; e.t += dt;
                float c = e.t % 3.0f;
                e.mode = c < 2.0f ? 0 : c < 2.4f ? 1 : 2;          // cammina, si gonfia (avviso), sputa fuoco
                g.walk(e, e.mode == 0 ? SPEED * 0.8f : 0, dt, true);
                return true;
            }
            case Enemy.FROG: {                                // si gira verso il robot e, se è vicino, gli balza incontro
                e.anim += dt; e.t += dt;
                if (e.onGround && e.mode == 1 && Levels2N.has(g.levelNo) && Levels.crates(g.levelNo) && (g.crash((int) Math.floor(ecx), (int) Math.floor(e.y + e.h + 0.3f), false)
                        || g.crash((int) Math.floor(ecx + e.dir * 0.4f), (int) Math.floor(e.y + e.h + 0.3f), false))) { e.t = 0; leap(e, 1.1f, 0.5f); }      // atterra sulla cassa: la sfonda e ci rimbalza, come il robot
                if (e.onGround) {
                    if (e.mode == 1) { e.mode = 0; e.t = 0; }
                    e.dir = dx >= 0 ? 1 : -1; e.sdir = e.dir;
                    if (on && e.t > 1.4f && ad < 8f * K && Math.abs(foot - e.y - e.h) < 5f && landing(lv, e, 3.1f)) { e.mode = 1; e.t = 0; leap(e, 1.6f, 0.7f); }
                }
                fly(g, e, 3.6f * K, 1.6f, 0.7f, dt);
                return true;
            }
            case Enemy.PLANT: {                               // aspetta a bocca aperta; se il robot si avvicina freme, prende la mira e scatta a mordere verso di lui
                e.anim += dt; e.t += dt;
                float bx = ecx, by = e.y + 0.2f, qx = pcx - bx, qy = Math.min(0.25f, pcy - by), dist = (float) Math.sqrt(qx * qx + qy * qy);
                if (e.mode == 0) {
                    e.reach = Math.max(0f, e.reach - 4f * dt); e.dir = dx >= 0 ? 1 : -1; e.sdir = e.dir;
                    if (on && e.t > 0.7f && dist < 2.6f * K && Math.abs(pcy - by) < 2.6f && clearLine(lv, bx, by, pcx, pcy)) { e.mode = 1; e.t = 0; }
                } else if (e.mode == 1) {
                    e.aim = (float) Math.atan2(qx, -qy);
                    if (e.t > 0.32f) { e.mode = 2; e.t = 0; e.hop = Math.min(1.9f * K, dist + 0.4f); }
                } else {
                    float u = e.t / 0.6f;
                    e.reach = e.hop * (u < 0.35f ? 1f - (1f - u / 0.35f) * (1f - u / 0.35f) : u < 0.55f ? 1f : Math.max(0f, 1f - (u - 0.55f) / 0.45f));
                    float hx = bx + (float) Math.sin(e.aim) * e.reach, hy = by - (float) Math.cos(e.aim) * e.reach;
                    if (on && u < 0.6f && !e.flung) {
                        float ex = Math.max(0f, Math.abs(hx - pcx) - p.w / 2), ey = Math.max(0f, Math.abs(hy - pcy) - p.h / 2);
                        if (g.spinning() && ex < 0.75f && ey < 0.6f) { g.fling(e); return true; }      // la giravolta stende anche la testa allungata
                        if (ex < 0.34f && ey < 0.34f) g.hurtFrom(hx, hy);
                    }
                    if (u >= 1f) { e.mode = 0; e.t = 0; e.reach = 0; }
                }
                return true;
            }
            case Enemy.STAR: {                                // cade in diagonale sempre sulla stessa scia, si schianta, scoppia, e dopo un po' ne arriva un'altra
                e.anim += dt; e.t += dt;
                if (e.mode == 1) {
                    if (on && e.t < 0.22f && Math.abs(pcx - ecx) < 1.15f && foot > e.y + e.h - 1.5f && p.y < e.y + e.h + 0.3f) g.hurtFrom(ecx, e.y + e.h);
                    if (e.t > 1.6f) { e.mode = 0; e.t = 0; e.x = e.x0; e.y = e.y0; }
                    return true;
                }
                e.x += e.lo * dt; e.y += e.hi * dt;
                boolean fixed = !Float.isNaN(e.spotX);      // cade sempre lì; se la cassa che aveva sotto non c'è più, arriva fino a quello che c'è dopo
                boolean crash = fixed ? e.y + e.h >= e.spotY && under(lv, e.x + e.w / 2, e.y + e.h - 0.5f) <= e.y + e.h : e.y > 0.5f && under(lv, e.x + e.w / 2, e.y) <= e.y + e.h;
                if (crash) { if (Levels2N.has(g.levelNo) && Levels.crates(g.levelNo)) { int sy = (int) under(lv, e.x + e.w / 2, e.y); for (int k = -1; k <= 1; k++) g.crash((int) Math.floor(e.x + e.w / 2) + k, sy, true); }      // la stella sfonda quello su cui cade, ferro compreso
                    e.mode = 1; e.t = 0; e.y = under(lv, e.x + e.w / 2, fixed ? e.y + e.h - 0.5f : e.y) - e.h; }
                else if (e.y > lv.h + 1) { e.x = e.x0; e.y = e.y0; }
                return true;
            }
            case Enemy.SUNNY:
                e.anim += dt; e.t += dt;
                e.x = e.x0 + e.hi * (float) Math.cos(e.anim * e.lo); e.y = e.y0 + 0.8f * e.hi * (float) Math.sin(e.anim * e.lo);
                return true;
            case Enemy.WHIRL:                                 // tornado: non si batte, si salta o si aggira
                e.anim += dt;
                g.walk(e, SPEED * 0.95f, dt, true);
                return true;
            case Enemy.BELL: {                                // tronco (o campana) appeso che dondola: si passa quando è dall'altra parte
                e.anim += dt; e.t += dt;
                float a = logAngle(e), sa = (float) Math.sin(a), ca = (float) Math.cos(a), mx = e.x0 + LOG_L * sa, my = e.y0 + LOG_L * ca;
                e.x = mx - e.w / 2; e.y = my - LOG_H / 2 - e.h / 2;
                if (!on) return true;
                for (float h = 0.2f; h < p.h; h += 0.4f) {
                    float qx = pcx - mx, qy = my - (foot - h), u = Math.max(0f, Math.min(LOG_H * 0.9f, -qx * sa + qy * ca)), r = LOG_R * (u < 0.35f ? 0.86f : 0.62f) + 0.2f;
                    float zx = qx + u * sa, zy = qy - u * ca;
                    if (zx * zx + zy * zy < r * r) { g.hurtFrom(mx, my - 0.5f); break; }
                }
                return true;
            }
            case Enemy.ANGEL: {                               // sta sempre qualche metro davanti, tende l'arco (si vede), tira un bocciolo; la giravolta lo rimanda
                e.anim += dt; e.t += dt;
                // sta a qualche metro dal robot, dalla parte in cui si trova, e non è mai fermo: ondeggia avanti e indietro. Se il robot se ne va, fa la sua ronda
                // (prima, superato, restava piantato dov'era: sembrava rotto)
                float ahead = ecx - pcx, dist = Math.abs(ahead), side = ahead >= 0f ? 1f : -1f, sway = 1.7f * (float) Math.sin(e.anim * 1.1f + e.x0), want, sp = 7.6f * K * dt;
                boolean busy = dist < 15f && Math.abs(foot - e.y - e.h) < 9f;
                if (busy) want = pcx + side * 6.6f * K - e.w / 2 + sway; else want = (e.lo + e.hi) / 2f + (e.hi - e.lo) / 2f * (float) Math.sin(e.anim * 0.55f + e.x0);
                if (busy) { if (want > e.hi) want = e.hi - 1.7f + sway; else if (want < e.lo) want = e.lo + 1.7f + sway; }
                e.x += Math.max(-sp, Math.min(sp, (want - e.x) * Math.min(1f, 4f * dt)));
                float gnd = under(lv, e.x + e.w / 2, e.baseY - 3f);
                if (gnd < 900f) e.floor = Float.isNaN(e.floor) ? gnd : e.floor + Math.max(-9f * dt, Math.min(4f * dt, gnd - e.floor)); else if (Float.isNaN(e.floor)) e.floor = e.baseY + 1f;
                e.y = e.floor - 0.55f - e.h - 0.09f * (float) Math.sin(e.anim * 2.3f);
                e.dir = dx >= 0 ? 1 : -1; e.sdir = e.dir;
                boolean sees = on && dist > 2.4f * K && dist < 14f && Math.abs(foot - e.y - e.h) < 6f;
                if (e.mode == 2 && e.t > 1.3f) { e.mode = 0; e.t = 0.6f; }
                else if (e.mode == 0 && sees && e.t > 1.7f) { e.mode = 1; e.t = 0f; }
                else if (e.mode == 1 && !sees) { e.mode = 0; e.t = 1f; }
                else if (e.mode == 1 && e.t >= AIM) {
                    e.mode = 0; e.t = 0f;
                    float sx = e.x, sy = e.y + 0.45f, qx = pcx - sx, qy = pcy - sy, l = (float) Math.sqrt(qx * qx + qy * qy);
                    g.shots.add(new float[] {sx, sy, qx / l * ROSE_V, qy / l * ROSE_V, 1f, g.enemies.indexOf(e), 0f});
                }
                return true;
            }
            default: return false;
        }
    }

    /** Balzi {lunghezza, altezza, secondi}, dal più lungo: si fa il primo che ricade sul sicuro. */
    private static final float[][] LONG = {{2.5f, 1.5f, 0.6f}, {1.7f, 1.0f, 0.5f}, {0.9f, 0.55f, 0.38f}}, QUICK = {{1.1f, 0.28f, 0.3f}, {0.6f, 0.2f, 0.24f}};

    /**
     * Chi si muove a balzi. Guarda dove ricadrebbe e accorcia il balzo se serve; se davanti non c'è posto si gira con calma, e se non c'è neanche dietro
     * saltella sul posto. (Prima provava solo il balzo lungo e, in uno spazio stretto, si girava di continuo senza partire mai.)
     */
    private static void hops(Game g, Enemy e, boolean go, float rest, float dt, float[][] size) {
        if (e.onGround) {
            e.vx = 0f;
            Game.steer(e, dt);
            e.hop -= dt;
            if (e.hop <= 0f && go) {
                boolean out = e.hi > e.lo && (e.x > e.hi && e.dir > 0 || e.x < e.lo && e.dir < 0);
                float[] b = null;
                if (!out) for (float[] q : size) if (landing(g.level, e, q[0]) && headroom(g.level, e, q[0], q[1])) { b = q; break; }
                if (b != null) { e.mode = 0; e.hop = rest; e.reach = b[0] / b[2]; e.ax = b[1]; e.ay = b[2]; leap(e, b[1], b[2]); }
                else if (e.mode == 0) { e.mode = 1; e.dir = -e.dir; e.hop = 0.55f; }
                else { e.mode = 0; e.hop = 1.1f; e.reach = 0f; e.ax = 0.5f; e.ay = 0.36f; leap(e, 0.5f, 0.36f); }
            }
        } else e.sdir = e.dir;
        if (e.ay <= 0f) { e.ax = 1.5f; e.ay = 0.6f; }
        fly(g, e, e.reach, e.ax, e.ay, dt);
    }

    /** L'inclinazione del corpo, cambiata un poco alla volta. */
    static void lean(Level lv, Enemy e, float dt) {
        float to = 0f;
        if (e.type == Enemy.CROW) to = (float) Math.toDegrees(Math.atan2(e.vy, Math.max(2.5f, Math.abs(e.vx)))) * 0.8f * Math.signum(e.vx);
        else if (e.type == Enemy.ACORN || e.type == Enemy.FROG) { if (!e.onGround) to = Math.max(-28f, Math.min(28f, e.vy * 2.6f)) * e.dir; }
        else if (e.onGround && e.type != Enemy.SNOWMAN && e.type != Enemy.PLANT) {
            float a = under(lv, e.x + e.w * 0.15f, e.y - 0.6f), b = under(lv, e.x + e.w * 0.85f, e.y - 0.6f);
            if (Math.abs(a - b) < e.w * 0.8f) to = (float) Math.toDegrees(Math.atan2(b - a, e.w * 0.7f));
        }
        e.tilt += (to - e.tilt) * Math.min(1f, 12f * dt);
    }

    static float logAngle(Enemy e) { return LOG_A * (float) Math.sin(e.t * 6.28319f / LOG_T + e.hi * 3.14159f); }

    static boolean clearLine(Level lv, float x0, float y0, float x1, float y1) {
        int n = 1 + (int) (Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) / 0.25f);
        for (int i = 1; i < n; i++) { float t = i / (float) n; if (lv.solid((int) Math.floor(x0 + (x1 - x0) * t), (int) Math.floor(y0 + (y1 - y0) * t))) return false; }
        return true;
    }

    /** Palle di neve (tipo 0: pesano) e boccioli (tipo 1: dritti; la giravolta li rimanda a chi li ha tirati). false = finito. */
    static boolean shot(Game g, float[] q, float dt) {
        Body p = g.player; Level lv = g.level;
        int type = (int) q[4];
        Enemy from = q[5] >= 0 && q[5] < g.enemies.size() ? g.enemies.get((int) q[5]) : null;
        boolean gone = from == null || from.dead || from.flung || from.flatTime > 0;
        if (type == 0 && gone) return false;                       // colpito il pupazzo, le palle in volo si sbriciolano
        if (type == 0) q[3] += 14f * dt;
        if (type == 1 && q[6] > 0f) {                              // rimandato: insegue l'angioletto
            q[6] += dt;
            if (gone || q[6] > 3f) return false;
            float dx = from.x + from.w / 2 - q[0], dy = from.y + from.h / 2 - q[1], l = (float) Math.sqrt(dx * dx + dy * dy);
            if (l < 0.6f) { g.fling(from); return false; }
            q[2] = dx / l * ROSE_V * 1.7f; q[3] = dy / l * ROSE_V * 1.7f;
        }
        q[0] += q[2] * dt; q[1] += q[3] * dt;
        if (type == 1 && q[6] > 0f) return true;
        if (type == 0 && g.crash((int) Math.floor(q[0]), (int) Math.floor(q[1]), false)) return false;      // la palla di neve porta via la cassa che la ferma
        if (lv.solid((int) Math.floor(q[0]), (int) Math.floor(q[1])) || q[1] > lv.h + 2 || q[1] < -6f || Math.abs(q[0] - p.x) > 30f) return false;
        if (g.state != Game.PLAYING) return true;
        float dx = Math.abs(q[0] - p.x - p.w / 2), dy = Math.abs(q[1] - p.y - p.h / 2);
        if (type == 1 && g.spinning() && dx < 1.5f && dy < 1.3f) { q[6] = 0.01f; g.ping(q[0], q[1]); return true; }
        if (dx < p.w / 2 + 0.25f && dy < p.h / 2 + 0.2f) { if (type == 1 && from != null && g.invuln <= 0 && from.mode == 0) { from.mode = 2; from.t = 0; } g.hurtFrom(q[0], q[1]); return false; }
        return true;
    }

    /** Lo scoppio del riccio: l'onda si allarga in due decimi e ferisce chi è a terra lì dentro. false = finito. */
    static boolean boom(Game g, float[] b, float dt) {
        if ((b[2] += dt) > 0.7f) return false;
        Body p = g.player;
        if (b[2] < 0.22f && g.state == Game.PLAYING && Math.abs(p.x + p.w / 2 - b[0]) < 0.6f + (BURR_R - 0.6f) * b[2] / 0.22f && p.y + p.h > b[1] - 0.5f && p.y < b[1]) g.hurtFrom(b[0], b[1] - 0.2f);
        return true;
    }
}
