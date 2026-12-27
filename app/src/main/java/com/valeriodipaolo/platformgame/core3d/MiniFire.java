package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;
import com.valeriodipaolo.platformgame.core.Painter;

import java.util.ArrayList;
import java.util.List;

/**
 * Pompiere (fuoco): una radura con gli ultimi alberi verdi. Dal bosco che brucia arrivano folate di tizzoni: dove cadono nasce un fuoco, che cresce, si
 * allarga e alla lunga prende gli alberi. La giravolta spruzza l'acqua del serbatoio tutt'intorno; il serbatoio si riempie nello stagno. Dopo cinque
 * folate arriva la pioggia: il livello è superato se resta in piedi almeno la metà degli alberi più uno. Le gemme sono nelle casse, sei a folata, che si rompono
 * saltandoci sopra (gratis) o girando (con l'acqua). Il gettone è dentro il ceppo che fuma, ai margini: bagnandolo tre volte si apre.
 */
public final class MiniFire extends Mini3 {
    static final float ARENA = 13.2f, POND = 2.3f, SPRAY = 3.2f;
    static final int TREES = 8, GOAL = 5, TANK = 5, PER_WAVE = 6;
    private static final int[] WAVE = {4, 6, 8, 10, 12};
    /** Fuochi {x, z, grandezza 0..1, tempo da quando è grande, seme}; tizzoni {x, z, secondi che mancano, seme}; alberi {x, z, calore 0..1 (>= 1 perso), altezza}. */
    final List<float[]> fires = new ArrayList<float[]>(), embers = new ArrayList<float[]>(), trees = new ArrayList<float[]>();
    static final float EMBER_T = 2.0f;
    /** Casse {x, z, quota, girata di}: arrivano dall'alto e si posano. */
    final List<float[]> crates = new ArrayList<float[]>();
    final float[] stump = {-9.4f, 8.2f, 0f, 9f};                           // x, z, quante volte bagnato, quanto fa
    float x, z = -4.5f, h, vx, vz, vh, yaw, runPhase, hitT = 9f, water = TANK, rainT = -1f, dryT = 9f, fillT = 9f, sprayT = 9f, coinT = -1f;
    boolean ground = true;
    private int wave = -1, toFall;
    private float nextT = 0.6f, pause = 0.8f;
    private final FireScene scene = new FireScene(this);

    MiniFire(World3D w) {
        super(w);
        for (int i = 0; i < TREES; i++) { double a = Math.PI * 2 * (i + 0.5) / TREES; float r = 9.0f + 1.3f * (i % 2); trees.add(new float[] {r * (float) Math.sin(a), r * (float) Math.cos(a), 0f, 5.2f + 0.9f * hash(i + 5)}); }
        w.gemTotal = PER_WAVE * WAVE.length;
        put();
    }

    private void put() { w.px = x; w.pz = z; w.py = h; w.vx = vx; w.vz = vz; w.vy = vh; }
    int alive() { int n = 0; for (float[] t : trees) if (t[2] < 1f) n++; return n; }
    @Override void idle(float dt) { put(); if (w.state == World3D.WON && rainT >= 0f) rainT += dt; }
    @Override void again() { x = 0f; z = -3f; h = 0f; vx = vz = vh = 0f; ground = true; }
    /** Quanta acqua ha la giravolta in corso. */
    private boolean wet;
    @Override void spun() {
        wet = water >= 1f;
        for (int i = crates.size() - 1; i >= 0; i--) if (crates.get(i)[2] < 0.6f && Math.hypot(crates.get(i)[0] - x, crates.get(i)[1] - z) < 1.9f) open(i);
        if (!wet) { dryT = 0f; if (!fires.isEmpty()) w.showToast("Serbatoio vuoto: corri allo stagno!"); return; }
        water -= 1f; sprayT = 0f;
        for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * i / 6; burst(x + 1.5f * (float) Math.cos(a), h + 0.7f, z + 1.5f * (float) Math.sin(a), 4); }
        if (Math.hypot(stump[0] - x, stump[1] - z) < SPRAY + 0.6f && stump[2] < 3f) { stump[2]++; stump[3] = 0f; if (stump[2] == 3f) { coinT = 0f; burst(stump[0], 0.8f, stump[1], 2); } }
    }

    private void open(int i) { float[] c = crates.remove(i); burst(c[0], 0.6f, c[1], 2); gem(c[0], 0.9f, c[1], 6); }

    @Override void step(float dt) {
        hitT += dt; dryT += dt; fillT += dt; sprayT += dt; stump[3] += dt;
        // ---- il robot
        float tx = joyX * 7.2f, tz = joyY * 7.2f, ac = (ground ? 62f : 40f) * dt;
        vx += clamp(tx - vx, -ac, ac); vz += clamp(tz - vz, -ac, ac);
        if (jumpHit && ground) { vh = 9.4f; ground = false; }
        if (!ground) { vh -= (vh > 0f && jump ? 21f : 34f) * dt; h += vh * dt;
            if (vh < 0f && h < 1.0f && h > 0.45f) for (int i = crates.size() - 1; i >= 0; i--) if (crates.get(i)[2] < 0.3f && Math.hypot(crates.get(i)[0] - x, crates.get(i)[1] - z) < 0.95f) { open(i); vh = 7.6f; break; }      // saltarci sopra la rompe, e si rimbalza
            if (h <= 0f) { h = 0f; ground = true; land(); } }
        x += vx * dt; z += vz * dt;
        float r = (float) Math.hypot(x, z);
        if (r > ARENA) { x *= ARENA / r; z *= ARENA / r; }
        for (float[] t : trees) solid(t[0], t[1], 0.75f);
        for (float[] c : crates) { if (c[2] > 0f) c[2] = Math.max(0f, c[2] - 9f * dt); if (h < 0.75f && c[2] < 1.4f) solid(c[0], c[1], 0.85f); }
        solid(stump[0], stump[1], 0.95f);
        if (Math.hypot(vx, vz) > 0.4f) { float want = (float) Math.atan2(vx, vz), d = want - yaw; while (d > Math.PI) d -= 2 * Math.PI; while (d < -Math.PI) d += 2 * Math.PI; yaw += d * Math.min(1f, 16f * dt); runPhase += Math.hypot(vx, vz) * dt; }
        if (Math.hypot(x, z) < POND + 0.35f && ground && water < TANK) { water = Math.min(TANK, water + 7f * dt); fillT = 0f; if (water >= TANK) w.showToast("Serbatoio pieno!"); }
        // ---- le folate
        if (rainT < 0f) {
            if (toFall > 0 && (nextT -= dt) <= 0f) { toFall--; nextT = 0.95f - 0.07f * wave; ember(); }
            if (toFall == 0 && embers.isEmpty() && fires.isEmpty() && (pause -= dt) <= 0f) {
                if (wave + 1 < WAVE.length) { wave++; toFall = WAVE[wave]; supply(); nextT = 0.4f; pause = 1.4f; w.showToast(wave == 0 ? "Arrivano i tizzoni!" : wave == WAVE.length - 1 ? "L'ultima folata!" : "Un'altra folata!"); }
                else { rainT = 0f; w.showToast(crates.isEmpty() ? "Radura salva! E finalmente piove" : "Radura salva! Prendi le ultime casse"); }
            }
        } else if ((rainT += dt) > 3.4f && (crates.isEmpty() && (coinT < 0f || w.coinOwned) || rainT > 20f)) w.miniWin();
        for (int i = embers.size() - 1; i >= 0; i--) { float[] e = embers.get(i); if ((e[2] -= dt) <= 0f) { embers.remove(i); light(e[0], e[1], 0.22f); burst(e[0], 0.3f, e[1], 0); } }
        // ---- i fuochi
        for (int i = fires.size() - 1; i >= 0; i--) {
            float[] f = fires.get(i); float d = (float) Math.hypot(f[0] - x, f[1] - z);
            f[2] = Math.min(1f, f[2] + 0.115f * dt);
            if (spinning() && wet && d < SPRAY) { f[2] -= 2.6f * dt; if (f[2] <= 0f) { fires.remove(i); burst(f[0], 0.4f, f[1], 3); w.score += 50; continue; } }
            if (f[2] >= 1f && (f[3] += dt) > 3.0f) { f[3] = 0f; double a = rnd.nextFloat() * Math.PI * 2; light(f[0] + 2.0f * (float) Math.cos(a), f[1] + 2.0f * (float) Math.sin(a), 0.15f); }
            if (d < 0.35f + 0.45f * f[2] && h < 0.25f + 0.75f * f[2] && !spinning() && w.invuln <= 0f) { hitT = 0f; w.miniHurt(); float k = 8f / Math.max(0.2f, d); vx = (x - f[0]) * k; vz = (z - f[1]) * k; burst(x, h + 0.7f, z, 1); }
        }
        for (float[] t : trees) {
            if (t[2] >= 1f) continue;
            float heat = 0f; for (float[] f : fires) if (Math.hypot(f[0] - t[0], f[1] - t[1]) < 2.1f) heat = Math.max(heat, f[2]);
            if (spinning() && wet && Math.hypot(t[0] - x, t[1] - z) < SPRAY + 0.4f) t[2] = Math.max(0f, t[2] - 2f * dt);
            t[2] = heat > 0.35f ? t[2] + 0.17f * heat * dt : Math.max(0f, t[2] - 0.12f * dt);
            if (t[2] >= 1f) { t[2] = 1f; w.shake = 0.3f; w.showToast("Un albero ha preso fuoco!"); if (alive() < GOAL) { w.miniLose(); return; } }
        }
        if (coinT >= 0f && !w.coinOwned && (coinT += dt) > 0.4f && Math.hypot(stump[0] - x, stump[1] - z) < 1.7f) { w.miniCoin(); burst(stump[0], 1.4f, stump[1], 5); }
        put();
    }

    private void solid(float sx, float sz, float r) { float dx = x - sx, dz = z - sz, d = (float) Math.hypot(dx, dz); if (d < r && d > 1e-3f) { x = sx + dx / d * r; z = sz + dz / d * r; } }

    /** Atterrando su un fuoco ancora piccolo lo si schiaccia. */
    private void land() { for (int i = fires.size() - 1; i >= 0; i--) { float[] f = fires.get(i); if (f[2] < 0.45f && Math.hypot(f[0] - x, f[1] - z) < 0.95f) { fires.remove(i); burst(f[0], 0.3f, f[1], 3); } } }

    private boolean free(float ax, float az, float gap) {
        if (Math.hypot(ax, az) > ARENA - 0.8f || Math.hypot(ax, az) < POND + 1.0f || Math.hypot(ax - stump[0], az - stump[1]) < 1.8f) return false;
        for (float[] f : fires) if (Math.hypot(f[0] - ax, f[1] - az) < gap) return false;
        for (float[] f : embers) if (Math.hypot(f[0] - ax, f[1] - az) < gap) return false;
        for (float[] t : trees) if (Math.hypot(t[0] - ax, t[1] - az) < 1.05f) return false;
        for (float[] c : crates) if (Math.hypot(c[0] - ax, c[1] - az) < 1.4f) return false;
        return true;
    }

    private void light(float ax, float az, float size) { if (fires.size() < 15 && free(ax, az, 1.3f)) fires.add(new float[] {ax, az, size, 0f, rnd.nextInt(999)}); }

    /** Le casse della folata, sparse nella radura e lontane tra loro. */
    private void supply() {
        for (int n = 0, i = 0; n < PER_WAVE && i < 4000; i++) {
            float a = rnd.nextFloat() * 6.283f, r = 3.8f + 7.8f * (float) Math.sqrt(rnd.nextFloat()), ax = r * (float) Math.cos(a), az = r * (float) Math.sin(a);
            boolean ok = i > 3000 || free(ax, az, 1.6f) && Math.hypot(ax - x, az - z) > 1.8f;
            for (float[] c : crates) if (i <= 2000 && Math.hypot(c[0] - ax, c[1] - az) < 3.4f) ok = false;
            for (float[] t : trees) if (Math.hypot(t[0] - ax, t[1] - az) < 1.8f) ok = false;
            if (ok) { crates.add(new float[] {ax, az, 7f + 2f * n, rnd.nextFloat() * 1.5f}); n++; }
        }
    }

    private void ember() {
        for (int i = 0; i < 40; i++) {
            float a = rnd.nextFloat() * 6.283f, r = 3.6f + 8.4f * rnd.nextFloat(), ax = r * (float) Math.cos(a), az = r * (float) Math.sin(a);
            if (free(ax, az, 2.6f) && Math.hypot(ax - x, az - z) > 2.5f) { embers.add(new float[] {ax, az, EMBER_T, rnd.nextInt(999)}); return; }
        }
    }

    @Override public String[] rules() { return new String[] {"Spegni i fuochi: devono salvarsi almeno " + GOAL + " alberi.", "La giravolta spruzza l'acqua; il serbatoio si riempie nello stagno.", "Nelle casse ci sono le gemme: saltaci sopra per romperle."}; }
    @Override public String status() { return rainT >= 0f ? "PIOVE!" : "FOLATA " + (Math.max(0, wave) + 1) + " DI " + WAVE.length; }
    @Override public String summary() { return "Alberi salvati: " + alive() + " su " + TREES + "   Gemme: " + w.gems + "/" + w.gemTotal; }
    @Override public String lostText() { return "TROPPI ALBERI PERSI"; }

    @Override public void hud(Painter p, float sw, float sh) {
        map(p, sw, sh / 12f); counter(p, sw, sh / 12f, Img.MG_FIR, alive() + "/" + TREES, false);
        float s = sh / 12f, k = 0.5f * s, x0 = sw / 2 - TANK * k * 0.6f, y = 1.35f * s;
        p.text("ACQUA", x0 - 0.2f * s, y + 0.36f * s, 0.36f * s, Painter.ALIGN_RIGHT, water < 1f && (int) (time * 5f) % 2 == 0 ? 0xFFFF8A80 : 0xFFB3E5FC);
        for (int i = 0; i < TANK; i++) { float bx = x0 + i * k * 1.2f, f = clamp(water - i, 0f, 1f); p.rect(bx - 0.03f * s, y - 0.03f * s, k + 0.06f * s, k * 0.8f + 0.06f * s, 0xB0000000); p.rect(bx, y, k, k * 0.8f, 0xFF24323C); if (f > 0.02f) p.rect(bx, y, k * f, k * 0.8f, 0xFF29B6F6); }
    }

    /** La mappa della radura: quello che brucia alle spalle si vede solo qui. */
    private void map(Painter p, float sw, float s) {
        float sz = 2.9f * s, cx = sw * 0.94f - sz / 2, cy = 3.35f * s, k = sz / (2f * ARENA + 1.5f), d = 0.2f * s;
        for (int i = 0; i < 12; i++) { float u = (i + 0.5f) / 6f - 1f, wd = (float) Math.sqrt(1f - u * u) * sz / 2; p.rect(cx - wd, cy + u * sz / 2 - sz / 24, 2 * wd, sz / 12 + 1, 0x9014301C); }
        p.rect(cx - 1.9f * k, cy - 1.9f * k, 3.8f * k, 3.8f * k, 0xFF29B6F6);
        for (float[] t : trees) p.rect(cx + t[0] * k - d / 2, cy - t[1] * k - d / 2, d, d, t[2] >= 1f ? 0xFF5D4037 : t[2] > 0.2f && (int) (time * 6f) % 2 == 0 ? 0xFFFFEB3B : 0xFF66BB6A);
        for (float[] c : crates) { p.rect(cx + c[0] * k - d * 0.45f, cy - c[1] * k - d * 0.45f, d * 0.9f, d * 0.9f, 0xFFB07A3B); p.rect(cx + c[0] * k - d * 0.2f, cy - c[1] * k - d * 0.2f, d * 0.4f, d * 0.4f, 0xFF40E0D0); }
        for (float[] f : fires) { float e = d * (0.7f + 0.8f * f[2]); p.rect(cx + f[0] * k - e / 2, cy - f[1] * k - e / 2, e, e, 0xFFFF6D00); }
        for (float[] f : embers) if ((int) (time * 8f) % 2 == 0) p.rect(cx + f[0] * k - d * 0.4f, cy - f[1] * k - d * 0.4f, d * 0.8f, d * 0.8f, 0xFFFFC107);
        p.rect(cx + x * k - d * 0.75f, cy - z * k - d * 0.75f, d * 1.5f, d * 1.5f, 0xFF000000); p.rect(cx + x * k - d * 0.55f, cy - z * k - d * 0.55f, d * 1.1f, d * 1.1f, 0xFFFFFFFF);
    }

    @Override void render(Gfx3D g, float aspect) { scene.render(g, aspect); }
}
