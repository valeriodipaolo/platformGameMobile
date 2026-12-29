package com.valeriodipaolo.platformgame.core3d;

/**
 * Le azioni della montagna: arrampicarsi sui ferri infissi nella parete, scorrere appesi a un cavo, spingere una palla di neve che cresce. Qui ci sono solo le regole; i disegni stanno in AlpsArt.
 * Tutto si comanda con la levetta e il salto, quindi funziona anche a energia spenta.
 */
final class Alps {
    private Alps() {}

    /** Pannello di appigli: {x0, x1, y0, y1, faccia della parete z, tipo}. */
    static final int IRON = 0, ICE = 1;
    static final float HANDS = 1.05f, UP = 3.1f, SIDE = 3.3f, MANTLE = 0.34f;
    /** Cavo: {x0, y0, z0, x1, y1, z1}: le quote sono quelle delle mani. */
    static final float ARMS = 1.42f, FAST = 10f, SLOW = 5.5f, SAG = 0.045f;
    /** Palla di neve: {x, z, raggio di partenza, x e z dove serve (per i controlli; assente = in un crepaccio o contro uno sbarramento)}. */
    static final float GROW = 0.035f, R_MAX = 1.08f, PUSH = 4.2f;

    static float face(float[] c) { return c[4] - World3D.R_WALL - 0.03f; }

    /** Il pannello che le mani toccano, coi piedi alla quota py; -1 = nessuno. */
    static int panel(World3D w, float x, float py, float z, float reach) {
        float h = py + HANDS;
        for (int i = 0; i < w.climbs.size(); i++) { float[] c = w.climbs.get(i); if (Math.abs(z - face(c)) < 0.30f && x >= c[0] - reach && x <= c[1] + reach && h >= c[2] - 0.05f && h <= c[3] + 0.05f) return i; }
        return -1;
    }

    static float cableY(float[] c, float z) { float u = (z - c[2]) / (c[5] - c[2]), l = c[5] - c[2]; return c[1] + (c[4] - c[1]) * u - SAG * l * 4f * u * (1f - u); }
    static float cableX(float[] c, float z) { return c[0] + (c[3] - c[0]) * (z - c[2]) / (c[5] - c[2]); }

    static void reset(World3D w) { w.grip = false; w.mantT = 0f; w.cable = -1; w.gripCool = 0f; w.swing = 0f; if (w.ballState == 1 || w.ballState == 2) respawn(w); }

    /** true = questo fotogramma il robot è appeso, e il resto del movimento non conta. */
    static boolean step(World3D w, float dt) {
        if (w.gripCool > 0f) w.gripCool -= dt;
        if (w.swing != 0f && w.cable < 0) w.swing *= Math.max(0f, 1f - 5f * dt);
        boolean press = w.jump && !w.jumpWas;
        if (w.mantT > 0f) {                                                   // si tira su oltre il bordo
            w.mantT = Math.max(0f, w.mantT - dt);
            float u = 1f - w.mantT / MANTLE, a = Math.min(1f, u / 0.6f), b = Math.max(0f, (u - 0.45f) / 0.55f);
            w.py = w.mantY + (w.mantTop - w.mantY) * (1f - (1f - a) * (1f - a)); w.pz = w.mantZ + (0.62f) * b; w.vx = w.vy = 0f; w.vz = 1f; w.runPhase += 5f * dt;
            if (w.mantT <= 0f) { w.py = w.groundY = w.mantTop; w.onGround = true; w.vz = 2f; w.vy = 0f; if (press) w.jumpBuffer = 0.2f; }
            return true;
        }
        if (w.cable >= 0) { slide(w, dt, press); return true; }
        if (w.grip) { climb(w, dt, press); return w.grip || w.mantT > 0f; }
        if (w.gripCool > 0f) return false;
        if (w.onGround ? w.joyY > 0.5f && Math.abs(w.joyX) < w.joyY : w.joyY > -0.3f && w.vy < (w.jump ? 2.5f : 8f)) {
            int i = panel(w, w.px, w.py, w.pz, 0.18f);
            if (i >= 0 && (!w.onGround || w.climbs.get(i)[3] > w.py + 1.6f)) {
                float[] c = w.climbs.get(i); w.grip = true; w.gripIdx = i; w.onGround = false; w.vx = w.vy = w.vz = 0f; w.springBoost = 0f; w.px = Math.max(c[0], Math.min(c[1], w.px)); w.yaw = 0f; w.spinActive = false;
                climb(w, dt, false); return true;
            }
        }
        if (!w.onGround && w.vy < 5f) for (int i = 0; i < w.cables.size(); i++) {
            float[] c = w.cables.get(i); if (w.pz < c[2] - 0.35f || w.pz > c[5] - 1.2f) continue;
            float z = Math.max(c[2], w.pz), dy = cableY(c, z) - w.py;
            if (Math.abs(cableX(c, z) - w.px) > 0.62f || dy < 0.75f || dy > 1.95f) continue;
            w.cable = i; w.pz = z; w.swing = Math.max(-0.5f, Math.min(0.5f, w.vx * 0.09f)); w.vz = Math.max(4.5f, w.vz); w.vy = 0f; w.springBoost = 0f; w.spinActive = false; w.fx(w.px, w.py + ARMS, w.pz, World3D.FX_DUD, w.py);
            return true;
        }
        return false;
    }

    private static void climb(World3D w, float dt, boolean press) {
        if (press) {                                                          // slancio: su, o di lato, da un appiglio all'altro; tirando indietro ci si stacca
            boolean off = w.joyY < -0.55f; w.grip = false; w.gripCool = off ? 0.6f : 0.16f; w.vy = off ? 4f : 10.5f; w.vx = w.joyX * 6.2f; w.vz = off ? -4.5f : 0f; w.jumpBuffer = w.coyote = 0f;
            w.airJumps = com.valeriodipaolo.platformgame.core.Charge.doubles(w.charge) ? 1 : 0; w.fx(w.px, w.py, w.pz, World3D.FX_STOMP, w.py); return;
        }
        float[] c = w.climbs.get(w.gripIdx); w.pz += (face(c) - w.pz) * Math.min(1f, 20f * dt); w.yaw *= Math.max(0f, 1f - 14f * dt);
        w.vx = w.joyX * SIDE; w.vy = w.joyY * UP - (c[5] == ICE ? 1.15f : 0f); w.vz = 0f; w.onGround = false;       // il ghiaccio scivola: fermi si scende piano
        float nx = w.px + w.vx * dt, ny = w.py + w.vy * dt; boolean moved = false;
        if (panel(w, nx, w.py, face(c), 0f) >= 0 && !w.blocked(nx, w.pz, w.py)) { moved = Math.abs(w.vx) > 0.4f; w.px = nx; } else w.vx = 0f;
        int cx = w.xi(w.px), cz = World3D.zi(c[4] + 0.05f), top = cx >= 0 && cx < w.W ? w.cell(cx, cz) : 99;
        if (w.vy > 0f && top < 90 && top != World3D.PIT && ny + 1.2f >= top && c[3] >= top - 0.15f) { w.grip = false; w.mantT = MANTLE; w.mantY = w.py; w.mantTop = top; w.mantZ = w.pz; w.vx = 0f; return; }
        int p = panel(w, w.px, ny, face(c), 0.02f);
        if (p >= 0) { moved |= Math.abs(w.vy) > 0.4f; w.py = ny; w.gripIdx = p; }
        else if (w.vy < 0f && c[5] == ICE) { w.grip = false; w.gripCool = 0.3f; return; }                              // scivolato fin sotto il ghiaccio
        else w.vy = 0f;
        float g = w.footAt(w.px, w.pz, w.py);
        if (w.vy < 0f && g > -500f && w.py <= g + 0.02f) { w.py = g; w.vy = 0f; w.grip = false; w.gripCool = 0.25f; w.onGround = true; return; }
        if (moved) w.runPhase += (Math.abs(w.vx) + Math.abs(w.vy)) * 1.25f * dt;
    }

    private static void slide(World3D w, float dt, boolean press) {
        float[] c = w.cables.get(w.cable); float slope = (c[1] - c[4]) / (c[5] - c[2]), want = Math.max(4.5f, (w.joyY < -0.3f ? SLOW : FAST) + 9f * slope);
        w.vz += (want - w.vz) * Math.min(1f, 1.7f * dt); w.pz += w.vz * dt;
        w.swing += (w.joyX * 0.42f + 0.05f * (float) Math.sin(w.time * 4.3f) - w.swing) * Math.min(1f, 6f * dt); w.px += (cableX(c, w.pz) - w.px) * Math.min(1f, 16f * dt);
        float y = cableY(c, w.pz) - ARMS; w.vy = 0f; w.py += (y - w.py) * Math.min(1f, 22f * dt); w.vx = 0f; w.onGround = false; w.yaw *= Math.max(0f, 1f - 10f * dt); w.groundY = w.groundY < w.py - 3f ? w.py - 1f : w.groundY;
        if (!press && w.pz < c[5]) return;
        boolean drop = press && w.joyY < -0.55f; w.cable = -1; w.gripCool = 0.22f; w.vy = drop ? 0f : press ? 10f : 5.5f; w.vx = w.joyX * 6.5f; w.springBoost = 0.75f; w.springDx = 0f; w.springDz = w.vz * 0.86f; w.jumpBuffer = w.coyote = 0f;
        w.airJumps = com.valeriodipaolo.platformgame.core.Charge.doubles(w.charge) ? 1 : 0;
    }

    // ------------------------------------------------------------------ pietre che cadono lungo la parete

    /** Pietra: {x, faccia z, quota da cui cade, quota in fondo, periodo, fase}. Prima di cadere fa piovere sassolini. */
    static final float WARN = 0.9f, DROP = 7.5f;
    /** Quota della pietra; NaN se adesso non c'è. */
    static float stoneY(float[] s, float time) { float t = (time + s[5]) % s[4] - WARN; if (t < 0f) return Float.NaN; float y = s[2] - (t < 0.25f ? 2f * DROP * t * t : DROP * (t - 0.125f)); return y < s[3] - 0.2f ? Float.NaN : y; }
    static void stones(World3D w) {
        for (float[] s : w.stones) {
            if (Math.abs(s[1] - w.pz) > 1.2f) continue; float y = stoneY(s, w.time); if (y != y || Math.abs(s[0] - w.px) > 0.62f || y < w.py - 0.2f || y > w.py + 1.45f || w.invuln > 0f) continue;
            w.hurtFrom(s[0], y, s[1]); if (w.grip) { w.grip = false; w.gripCool = 0.30f; w.vy = -1f; w.vx = 0f; }
        }
    }

    // ------------------------------------------------------------------ la palla di neve

    static void respawn(World3D w) { if (w.ballAt < 0 || w.ballAt >= w.balls.size()) { w.ballState = 0; return; } float[] b = w.balls.get(w.ballAt); w.ballX = b[0]; w.ballZ = b[1]; w.ballR = b[2]; w.ballVx = w.ballVz = w.ballVy = 0f; w.ballState = 1; w.ballT = 0f; w.ballY = Math.max(0f, w.topAt(b[0], b[1])) + b[2]; }

    private static boolean free(World3D w, float x, float z) {
        float r = 0.72f * w.ballR, feet = w.ballY - w.ballR; if (Math.abs(x) > w.HALF - 0.55f * w.ballR) return false;
        for (int cz = World3D.zi(z - r); cz <= World3D.zi(z + r); cz++) for (int cx = Math.max(0, w.xi(x - r)); cx <= Math.min(w.W - 1, w.xi(x + r)); cx++) {
            int h = w.cell(cx, cz); if (h == World3D.PIT || h <= feet + 0.25f) continue;
            int k = cz * w.W + cx;
            if (cz >= 0 && cz < w.length && w.crate[k] && w.ballR > 0.55f && w.coinCrate != k) { for (int q = 0; q < 6 && w.crate[k]; q++) w.breakCrate(k); w.shake = Math.max(w.shake, 0.25f); if (w.cell(cx, cz) <= feet + 0.25f) continue; }
            return false;
        }
        return true;
    }

    private static float floor(World3D w, float x, float z) { int h = w.cell(w.xi(x), World3D.zi(z)); return h == World3D.PIT || h > 90 ? -1000f : h; }

    static void ball(World3D w, float dt) {
        int next = -1; for (int i = 0; i < w.balls.size(); i++) if (w.pz > w.balls.get(i)[1] - 9f) next = i;                 // la più vicina già raggiunta
        if (next > w.ballAt) { w.ballAt = next; respawn(w); }
        if (w.ballState == 0) return;
        if (w.ballState == 2) { if ((w.ballT += dt) > 1.1f) respawn(w); return; }
        if (w.ballState == 3) return;                                                                                          // ha riempito il suo crepaccio
        float r = w.ballR, top = w.ballY + 0.94f * r, dx = w.ballX - w.px, dz = w.ballZ - w.pz, d = (float) Math.sqrt(dx * dx + dz * dz), min = 0.26f + 0.88f * r;
        if (d < min && w.py < top - 0.32f && w.py + World3D.PLAYER_H > w.ballY - r && !w.grip && w.cable < 0) {                 // la spinge col corpo
            if (d < 0.02f) { dz = 1f; dx = 0f; d = 1f; }
            float nx = dx / d, nz = dz / d; if (Math.abs(nx) < 0.62f && Math.abs(w.joyX) < 0.6f) { nx *= 0.25f; nz = Math.signum(nz); } else if (Math.abs(nz) < 0.62f && Math.abs(w.joyY) < 0.6f) { nz *= 0.25f; nx = Math.signum(nx); }
            float push = w.joyX * nx + w.joyY * nz; if (push > 0.15f && w.onGround) { w.ballVx = nx * PUSH * push; w.ballVz = nz * PUSH * push; if (nz > 0.9f && Math.abs(w.joyX) < 0.3f) w.px += dx * Math.min(1f, 3f * dt); }
            float pen = min - d, bx = w.ballX + dx / d * pen, bz = w.ballZ + dz / d * pen;
            if (free(w, bx, w.ballZ)) w.ballX = bx; if (free(w, w.ballX, bz)) w.ballZ = bz;
            dx = w.ballX - w.px; dz = w.ballZ - w.pz; d = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz));
            if (d < min) { float ox = w.px - dx / d * (min - d), oz = w.pz - dz / d * (min - d); if (!w.blocked(ox, w.pz, w.py)) w.px = ox; if (!w.blocked(w.px, oz, w.py)) w.pz = oz; float in = w.vx * dx / d + w.vz * dz / d - PUSH * Math.max(0f, push); if (in > 0f) { w.vx -= in * dx / d; w.vz -= in * dz / d; } }
        } else { float f = Math.max(0f, 1f - (r > 0.9f ? 2.2f : 3.2f) * dt); w.ballVx *= f; w.ballVz *= f; }
        float mx = w.ballVx * dt, mz = w.ballVz * dt;
        if (free(w, w.ballX + mx, w.ballZ)) w.ballX += mx; else w.ballVx = 0f;
        if (free(w, w.ballX, w.ballZ + mz)) w.ballZ += mz; else w.ballVz = 0f;
        float go = (float) Math.sqrt(mx * mx + mz * mz); if (go > 1e-4f) { w.ballR = Math.min(R_MAX, r + GROW * go); w.ballY += w.ballR - r; } w.ballRoll += mz / r; w.ballTilt += mx / r;
        w.ballVy -= 30f * dt; w.ballY += w.ballVy * dt; float g = floor(w, w.ballX, w.ballZ);
        if (g > -500f && w.ballY - w.ballR <= g && w.ballY - w.ballR > g - 0.8f) { if (w.ballVy < -6f) w.shake = Math.max(w.shake, 0.3f); w.ballY = g + w.ballR; w.ballVy = 0f; }
        else if (g < -500f) {
            for (int i = 0; i < w.fills.size(); i++) {
                float[] f = w.fills.get(i); if ((w.filled & 1 << i) != 0 || w.ballX < f[0] - w.HALF || w.ballX > f[1] + 1 - w.HALF || w.ballZ < f[2] || w.ballZ > f[3] + 1) continue;
                w.ballVx = w.ballVz = 0f; w.ballZ += ((f[2] + f[3] + 1) * 0.5f - w.ballZ) * Math.min(1f, 9f * dt);
                if (w.ballY < f[4] - 0.35f * w.ballR) { w.filled |= 1 << i; w.fillT = w.time; w.ballState = 3; w.shake = 0.6f; w.fx(w.ballX, f[4], w.ballZ, World3D.FX_STOMP, f[4]); }
                return;
            }
            if (w.ballY < -7f) { w.ballState = 2; w.ballT = 0f; }
        }
        float sp = Math.max(Math.abs(w.ballVx), Math.abs(w.ballVz));
        if (sp > 1.5f) for (Enemy3 e : w.enemies) if (!e.dead && !e.flung && Math.abs(e.x - w.ballX) < w.ballR + 0.45f && Math.abs(e.z - w.ballZ) < w.ballR + 0.45f && Math.abs(e.y + 0.5f - w.ballY) < w.ballR + 0.7f) { e.flung = true; e.vx = w.ballVx * 1.4f; e.vz = w.ballVz * 1.4f + 3f; e.vy = 8f; w.score += 100; w.fx(e.x, e.y + 0.7f, e.z, World3D.FX_SPIN, e.y); }
    }

    /** La cima della palla, se il robot ci sta sopra; altrimenti -1000. */
    static float ballTop(World3D w, float x, float z, float feet) {
        if (w.ballState != 1) return -1000f; float dx = x - w.ballX, dz = z - w.ballZ, r = w.ballR, q = 0.74f * r; if (dx * dx + dz * dz > q * q) return -1000f;
        float top = w.ballY + 0.94f * r; return top <= feet + 0.34f ? top : -1000f;
    }

    /** Il crepaccio della casella è già stato riempito? Restituisce la quota, o PIT. */
    static int filled(World3D w, int x, int z) { for (int i = 0; i < w.fills.size(); i++) { float[] f = w.fills.get(i); if ((w.filled & 1 << i) != 0 && x >= f[0] && x <= f[1] && z >= f[2] && z <= f[3]) return (int) f[4]; } return World3D.PIT; }
}
