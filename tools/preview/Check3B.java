import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

/** Robot 3D per i livelli 14..24: sceglie la corsia più libera davanti a sé, salta i burroni corti, usa i fiori a molla per quelli lunghi. Non conta i colpi dei nemici (ha punti vita infiniti), ma le cadute. */
public class Check3B {
    static int fails;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) fails++; }
    static int W = World3D.W5;
    static float HALF = World3D.HALF5;
    static int xi(float x) { return (int) Math.floor(x + HALF); }
    static int zi(float z) { return (int) Math.floor(z); }

    static int base; static boolean rel;
    static boolean blocked(World3D w, int c, int z) {
        if (z < 0 || z >= w.length) return false;
        int h = w.cell(c, z);
        if (h == 99) return true;
        if (h == World3D.PIT) return false;
        if (h - base >= 1) return true;
        if (rel && w.quickAt(c - HALF + 0.5f, z + 0.5f)) return true;      // le sabbie mobili si evitano, se si può
        if (w.crate[z * W + c]) return true;
        for (float[] t : w.thorns) if (xi(t[0]) == c && zi(t[1]) == z) return true;
        return false;
    }

    static int pitRun(World3D w, int c, int z) { int n = 0; while (z + n < w.length && w.cell(c, z + n) == World3D.PIT) n++; return n; }

    /** distanza libera (in caselle) davanti alla colonna c. */
    static float freeRun(World3D w, int c, float pz) {
        int z0 = zi(pz) + 1;
        for (int z = z0; z < z0 + 14; z++) {
            if (blocked(w, c, z)) return z - z0;
            if (w.cell(c, z) == World3D.PIT && (w.cell(c, z - 1) != World3D.PIT || z == z0)) {
                int zs = z; while (zs > 0 && w.cell(c, zs - 1) == World3D.PIT) zs--;
                int run = (z - zs) + pitRun(w, c, z);
                boolean spring = false;
                for (float[] q : w.springs) if (xi(q[0]) == c && zi(q[1]) >= zs - 3 && zi(q[1]) < zs) spring = true;
                if (run > 5 && !spring) return z - z0;
            }
        }
        return 14;
    }

    static float mazeTime;

    /** Nel labirinto: centro della prossima casella sulla strada più breve verso l'uscita (ricerca in ampiezza), null se fuori. */
    static float[] mazeStep(World3D b) {
        float[] m = null;
        for (float[] q : b.mazes) if (b.pz >= q[0] - 0.5f && b.pz < q[1]) m = q;
        if (m == null) return null;
        int z0 = (int) m[0] - 1, z1 = (int) m[1], sx = xi(b.px), sz = zi(b.pz);
        int n = (z1 - z0 + 1) * W;
        int[] prev = new int[n];
        java.util.Arrays.fill(prev, -2);
        java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<Integer>();
        int s = (sz - z0) * W + sx;
        if (s < 0 || s >= n) return null;
        prev[s] = -1; q.add(s);
        int goal = -1;
        while (!q.isEmpty()) {
            int u = q.poll(), ux = u % W, uz = u / W + z0;
            if (uz >= z1) { goal = u; break; }
            int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] e : d) {
                int vx = ux + e[0], vz = uz + e[1];
                if (vx < 0 || vx >= W || vz < z0 || vz > z1) continue;
                int h = b.cell(vx, vz);
                if (h == World3D.PIT || h >= 1) continue;
                int v = (vz - z0) * W + vx;
                if (prev[v] != -2) continue;
                prev[v] = u; q.add(v);
            }
        }
        if (goal < 0) return null;
        int step = goal;
        while (prev[step] != s && prev[step] >= 0) step = prev[step];
        if (step == s) return new float[] {sx - HALF + 0.5f, z1 + 1f};
        return new float[] {step % W - HALF + 0.5f, step / W + z0 + 0.5f};
    }

    static void run(int id) {
        rel = id > 24;            // la terza serie ha piani rialzati: gli ostacoli si misurano rispetto al piano su cui si corre
        World3D b = new World3D(new MemorySave(), id);
        W = b.W; HALF = b.HALF;
        int lives0 = b.lives;
        float stuck = 0, lastZ = b.pz, lastX = b.px, jt = 0, time = 0;
        mazeTime = 0;
        int cur = 2;
        boolean won = false;
        for (time = 0; time < 700; time += 1f / 60f) {
            b.hp = 99; b.invuln = 5f;
            // i bivi e le gallerie hanno il loro controllo (CheckBranch, salto per salto): qui si salta al prato dopo
            if (b.state == World3D.PLAYING) for (float[] c : b.caves) if (b.pz > c[6] - 2f && b.pz < c[7]) {
                b.px = 0f; b.pz = c[7] + 0.5f; b.py = Math.max(0, b.cell(2, (int) c[7])); b.vy = 0; lastZ = b.pz;
            }
            if (b.state == World3D.PLAYING) for (float[] c : b.passages) if (b.pz > c[0] - 2f && b.pz < c[1]) {     // anche i percorsi (CheckBranch)
                b.px = 0f; b.pz = c[1] + 0.5f; b.py = Math.max(0, b.cell(2, (int) c[1])); b.vy = 0; lastZ = b.pz;
            }
            if (b.state == World3D.PLAYING) {
                int bh = b.cell(xi(b.px), zi(b.pz)); base = bh == World3D.PIT || !rel ? 0 : bh;
                int best = -1; float bs = -1e9f;
                for (int c = 0; c < W; c++) {
                    // come un giocatore: non taglia di traverso sopra un vuoto accanto a sé per cambiare corsia
                    boolean across = false;
                    int me = xi(b.px);
                    for (int k = Math.min(c, me); k <= Math.max(c, me); k++) if (k != me && (b.cell(k, zi(b.pz)) == World3D.PIT || b.cell(k, zi(b.pz + 0.6f)) == World3D.PIT)) across = true;
                    if (across && b.cell(me, zi(b.pz)) != World3D.PIT) { if (c == cur) cur = me; continue; }
                    float fr = freeRun(b, c, b.pz);
                    float s = fr - 0.4f * Math.abs(c - cur) + (c == cur ? 0.6f : 0);
                    // un fiore a molla davanti attira (molto, se davanti c'è un muro alto da bordo a bordo)
                    for (float[] q : b.springs) if (xi(q[0]) == c && q[1] - b.pz > 0 && q[1] - b.pz < 8) s += fr < 10 ? 2f : 0.3f;
                    // una cassa a molla davanti attira: è l'unico modo di passare un muro alto o un fiume largo
                    if (b.crateKind != null) for (int z = zi(b.pz) + 1; z <= zi(b.pz) + 6 && z < b.length; z++) if (b.crate[z * W + c] && b.crateKind[z * W + c] == World3D.C_BOUNCE) s += 6f;
                    if (s > bs) { bs = s; best = c; }
                }
                if (best >= 0) cur = best;
            }
            float tx = cur - HALF + 0.5f;
            float jx = Math.max(-1f, Math.min(1f, (tx - b.px) * 2.5f));
            float[] mw = b.state == World3D.PLAYING ? mazeStep(b) : null;     // nel labirinto: la strada più breve verso l'uscita
            if (mw != null) {
                jx = Math.max(-1f, Math.min(1f, (mw[0] - b.px) * 3f));
                float jy = Math.max(-1f, Math.min(1f, (mw[1] - b.pz) * 3f));
                b.setInput(jx, jy, false, false);
                int lv0m = b.lives;
                b.update(1f / 60f);
                mazeTime += 1f / 60f;
                if (b.state == World3D.WON) { won = true; break; }
                if (Math.abs(b.pz - lastZ) < 0.005f && Math.abs(b.px - lastX) < 0.005f) { stuck += 1f / 60f; if (stuck > 6f) { System.out.printf("     bloccato nel labirinto a x %.2f z %.2f%n", b.px, b.pz); break; } } else { stuck = 0; lastZ = b.pz; lastX = b.px; }
                continue;
            }
            boolean jump = false;
            if (b.state == World3D.PLAYING) {
                boolean pit = b.cell(xi(b.px), zi(b.pz + 0.45f)) == World3D.PIT && b.cell(xi(b.px), zi(b.pz)) != World3D.PIT;
                boolean thorn = false;
                for (float[] q : b.thorns) if (Math.abs(q[0] - b.px) < 0.9f && q[1] - b.pz > 0 && q[1] - b.pz < 1.0f) thorn = true;
                boolean pad = false;
                for (float[] q : b.springs) if (q[1] - b.pz > -0.6f && q[1] - b.pz < 2.5f && Math.abs(q[0] - b.px) < 2.6f) pad = true;
                float ahead = b.topAt(b.px, b.pz + 0.65f);
                boolean step = ahead > b.py + 0.3f && ahead <= b.py + 1.7f;
                if (b.onGround && (pit || thorn || step) && !pad && jt <= 0) { int pl = pit ? pitRun(b, xi(b.px), zi(b.pz + 0.45f)) : 9; jt = pit && pl <= 1 ? 0.2f : pit && pl <= 2 ? (rel ? 0.12f : 0.33f) : 0.6f;
                    if (rel && step && !pit && b.crateKind != null && b.crate[Math.min(b.length - 1, zi(b.pz + 0.95f)) * W + xi(b.px)]) jt = 0.15f; }
                if (jt > 0) { jump = true; jt -= 1f / 60f; }
            }
            float fwd = 1f;                                  // davanti a una cassa a molla rallenta, per atterrarci sopra
            if (rel && b.crateKind != null) for (int z = zi(b.pz); z <= zi(b.pz) + 2 && z < b.length; z++) { int k = z * W + xi(b.px); if (k >= 0 && k < b.crate.length && b.crate[k] && b.crateKind[k] == World3D.C_BOUNCE && b.time - b.crateT[k] > 0.5f) fwd = 0.3f; }
            // in volo, in discesa sopra un isolotto che finisce subito: frena per atterrarci (come farebbe un giocatore)
            if (!rel && !b.onGround && b.vy < 0 && b.cell(xi(b.px), zi(b.pz)) != World3D.PIT && b.cell(xi(b.px), zi(b.pz + 1.2f)) == World3D.PIT
                    && b.py - Math.max(0, b.topAt(b.px, b.pz)) < 2.5f) fwd = 0f;
            b.setInput(jx, fwd, jump, false);
            if (System.getProperty("tr") != null && b.pz > Float.parseFloat(System.getProperty("tr")) && b.pz < Float.parseFloat(System.getProperty("tr")) + 20 && ((int) (time * 60)) % 6 == 0) System.out.printf("z %.2f x %.2f cur %d y %.2f og %b jt %.2f%n", b.pz, b.px, cur, b.py, b.onGround, jt);
            int lv0 = b.lives;
            b.update(1f / 60f);
            if (b.lives < lv0 && System.getProperty("dbg") != null) { System.out.printf("MORTE z %.2f x %.2f py %.2f%n", b.pz, b.px, b.py); for (int z = (int) b.pz + 10; z >= (int) b.pz - 4; z--) { StringBuilder sb = new StringBuilder(); for (int c = 0; c < 5; c++) { int h = b.cell(c, z); sb.append(h == World3D.PIT ? '~' : b.crate[z * 5 + c] ? 'C' : h > 0 ? (char) ('0' + h) : '.'); } System.out.println("  " + z + " " + sb + (z == (int) b.pz ? " <" : "")); } if (lv0 - b.lives > 0 && lives0 - b.lives >= 3) { System.out.println("... fermo"); break; } }
            if (b.state == World3D.WON) { won = true; break; }
            if (Math.abs(b.pz - lastZ) < 0.005f && b.state == World3D.PLAYING) { stuck += 1f / 60f; if (stuck > 6f) break; } else { stuck = 0; lastZ = b.pz; }
        }
        if (mazeTime > 0) System.out.printf("     tempo nei labirinti: %.1f s%n", mazeTime);
        System.out.println("     livello " + id + ": lunghezza " + b.length + ", morti " + (lives0 - b.lives) + ", z finale " + b.pz + ", vinto " + won + ", t " + time + ", nemici " + b.enemies.size());
        ok(won, "il robot automatico completa il livello " + id);
        ok(lives0 - b.lives <= 2, "al massimo 2 cadute sul livello " + id + ": " + (lives0 - b.lives));
    }

    /** Calcetto: partite intere col pilota automatico; finiscono, il pallone resta nel campo, segnano entrambe le squadre. */
    static void soccer() {
        int gr = 0, gm = 0, ends = 0, steals = 0, saves = 0;
        boolean inside = true, sane = true;
        for (int k = 0; k < 4; k++) {
            Soccer s = new Soccer(k * 101 + 7);
            s.autopilot = true;
            for (int i = 0; i < 120 * 420 && s.phase != Soccer.END; i++) {
                s.step(1f / 120f, 0, 0, false, false);
                if (Float.isNaN(s.bx + s.by + s.bz)) sane = false;
                if (Math.abs(s.bx) > Soccer.HX + 0.01f || Math.abs(s.bz) > Soccer.HZ + Soccer.GD + 0.01f || s.by < 0) inside = false;
                for (Soccer.P q : s.p) if (Math.abs(q.x) > Soccer.HX || Math.abs(q.z) > Soccer.HZ || Float.isNaN(q.x)) inside = false;
            }
            if (s.phase == Soccer.END) ends++;
            gr += s.goalsR; gm += s.goalsM;
            steals += s.steals[1]; saves += s.saves[0] + s.saves[1];
        }
        ok(sane && inside, "calcetto: pallone e giocatori sempre dentro il campo recintato");
        ok(ends == 4, "calcetto: le partite finiscono (tempo o golden gol): " + ends + "/4");
        ok(gr >= 3 && gm >= 2, "calcetto: segnano sia i robot (" + gr + ") sia le scimmie (" + gm + ")");
        ok(steals > 0 && saves > 4, "calcetto: le scimmie contrastano (" + steals + ") e i portieri parano (" + saves + ")");
        // dentro il mondo 3D: la partita decide vittoria o sconfitta, tre gol danno la gemma
        World3D w = new World3D(new MemorySave(), Soccer.LEVEL);
        w.soccer.autopilot = true;
        for (int i = 0; i < 60 * 420 && w.state == World3D.PLAYING; i++) { w.setInput(0, 0, false, false); w.update(1f / 60f); }
        ok(w.state == World3D.WON || w.state == World3D.GAME_OVER, "calcetto: a fine partita vittoria o sconfitta (stato " + w.state + ")");
        ok(w.gemOwned == (w.soccer.goalsR >= 3) && w.gems == Math.min(3, w.soccer.goalsR), "calcetto: la gemma vale tre gol");
        // il giocatore: col pallone il primo tasto tira verso la porta, in difesa fa la scivolata
        Soccer s = new Soccer(3);
        for (int i = 0; i < 200; i++) s.step(1f / 120f, 0, 0, false, false);
        boolean att = s.attacking();
        for (int i = 0; i < 60; i++) s.step(1f / 120f, 0, 1, true, false);         // tenuto mezzo secondo: tiro
        float charge = s.charge;
        s.step(1f / 120f, 0, 1, false, false);
        ok(att && charge > 0.3f && s.owner < 0 && s.bvz > 10f, "calcetto: tenendo premuto il primo tasto si carica il tiro verso la porta (carica " + charge + ")");
        // il tiro va sempre in porta; la levetta sceglie il palo (destra = palo destro, sinistra = sinistro)
        boolean onTarget = true;
        float[] side = new float[2];
        float[][] dirs = {{0.4f, 1f}, {-0.4f, 1f}, {1f, 0.1f}, {-1f, 0f}, {0f, 1f}, {0.8f, -0.6f}};
        for (int k = 0; k < dirs.length; k++) {
            float[] dv = dirs[k];
            for (float sx0 : new float[] {0f, 6f, -6f}) {
                Soccer t = new Soccer(3);
                for (int i = 0; i < 200; i++) t.step(1f / 120f, 0, 0, false, false);
                Soccer.P c = t.controlled();
                c.x = sx0; c.z = 2f; c.yaw = 0;
                for (int i = 0; i < 30; i++) { c.x = sx0; c.z = 2f; t.step(1f / 120f, dv[0], dv[1], true, false); }
                t.step(1f / 120f, dv[0], dv[1], false, false);
                float tl = (Soccer.HZ + 0.4f - t.bz) / t.bvz, cx = t.bx + t.bvx * tl;
                if (t.bvz <= 0 || Math.abs(cx) > Soccer.GW) onTarget = false;
                if (sx0 == 0f && k < 2) side[k] = cx;
            }
        }
        ok(onTarget && side[0] > 0.3f && side[1] < -0.3f, "calcetto: ogni tiro va nello specchio della porta, la levetta sceglie il palo (" + side[0] + ", " + side[1] + ")");
        Soccer q = new Soccer(3);
        for (int i = 0; i < 200; i++) q.step(1f / 120f, 0, 0, false, false);
        int kicker = q.owner;
        q.step(1f / 120f, 0, 0, true, false);
        q.step(1f / 120f, 0, 0, true, false);
        q.step(1f / 120f, 0, 0, false, false);                                       // un tocco: passaggio a un compagno
        int got = -1;
        for (int i = 0; i < 240 && got < 0; i++) { q.step(1f / 120f, 0, 0, false, false); if (q.owner >= 0) got = q.owner; }
        ok(q.passes[0] == 1 && q.shots[0] == 0 && got >= 0 && got < Soccer.N && got != kicker, "calcetto: un tocco del primo tasto passa la palla a un compagno (" + got + ")");
        // il portiere rinvia subito e le scimmie non gli strappano la palla; in difesa il secondo tasto cambia robot
        int stolen = 0, holds = 0;
        for (int k = 0; k < 3; k++) {
            Soccer m = new Soccer(k * 31 + 2);
            m.autopilot = true;
            int prev = -1;
            for (int i = 0; i < 120 * 200 && m.phase != Soccer.END; i++) {
                m.step(1f / 120f, 0, 0, false, false);
                if (prev == 0 && m.owner >= Soccer.N) stolen++;
                if (prev != 0 && m.owner == 0) holds++;
                prev = m.owner;
            }
        }
        ok(holds > 5 && stolen == 0, "calcetto: il portiere rinvia, nessuna scimmia gli ruba la palla (" + holds + " prese)");
        // cambio automatico pronto: in difesa si guida (quasi) sempre il robot più vicino al pallone
        Soccer d = new Soccer(9);
        int frames = 0, near = 0;
        for (int i = 0; i < 120 * 60; i++) {
            d.step(1f / 120f, 0, 0, false, false);
            if (d.phase != Soccer.PLAY || d.owner < Soccer.N) continue;
            frames++;
            float best = 1e9f, mine = 0;
            for (int k = 1; k < Soccer.N; k++) { float dd = (float) Math.hypot(d.p[k].x - d.bx, d.p[k].z - d.bz); if (d.p[k].state != Soccer.DOWN) best = Math.min(best, dd); if (k == d.ctrl) mine = dd; }
            if (mine <= best + 1.6f) near++;
        }
        ok(frames > 100 && near > frames * 0.85f, "calcetto: in difesa si guida il robot vicino al pallone (" + near + "/" + frames + ")");
        // il portiere dei robot con la palla: aspetta il tasto (il gioco va avanti), la levetta dà la direzione del passaggio
        Soccer kp = new Soccer(4);
        boolean held = false;
        for (int i = 0; i < 120 * 120 && !held; i++) { kp.step(1f / 120f, 0, 0, false, false); held = kp.owner == 0 && kp.p[0].stT > 0.5f; }
        float clk = kp.clock;
        int tgt = 1;
        for (int i = 2; i < Soccer.N; i++) if (kp.p[i].x > kp.p[tgt].x) tgt = i;      // il compagno più a destra
        float dx = kp.p[tgt].x - kp.p[0].x, dz = kp.p[tgt].z - kp.p[0].z, dl = (float) Math.hypot(dx, dz);
        for (int i = 0; i < 120; i++) kp.step(1f / 120f, dx / dl, dz / dl, false, false);
        boolean waits = kp.owner == 0 && kp.clock < clk - 0.5f;
        dx = kp.p[tgt].x - kp.p[0].x; dz = kp.p[tgt].z - kp.p[0].z; dl = (float) Math.hypot(dx, dz);
        kp.step(1f / 120f, dx / dl, dz / dl, true, false);
        kp.step(1f / 120f, dx / dl, dz / dl, true, false);
        kp.step(1f / 120f, dx / dl, dz / dl, false, false);
        float cos = (kp.bvx * dx + kp.bvz * dz) / ((float) Math.hypot(kp.bvx, kp.bvz) * dl);
        ok(held && waits && kp.owner < 0 && cos > 0.9f, "calcetto: il portiere aspetta il tasto e passa nella direzione della levetta (" + cos + ")");
        // tiro tenuto senza palla: il robot corre da solo verso il pallone
        Soccer sk = new Soccer(6);
        for (int i = 0; i < 200; i++) sk.step(1f / 120f, 0, 0, false, false);
        sk.owner = -1; sk.bx = sk.controlled().x + 6f; sk.bz = sk.controlled().z - 4f; sk.bvx = sk.bvz = 0;
        float d0 = (float) Math.hypot(sk.controlled().x - sk.bx, sk.controlled().z - sk.bz);
        for (int i = 0; i < 60 && sk.owner < 0; i++) sk.step(1f / 120f, 0, 0, true, false);
        float d1 = sk.owner >= 0 ? 0 : (float) Math.hypot(sk.controlled().x - sk.bx, sk.controlled().z - sk.bz);
        ok(d1 < d0 - 2f, "calcetto: tenendo premuto il tiro senza palla il robot corre verso il pallone (" + d0 + " -> " + d1 + ")");
        // robot prudenti: quando attaccano, i due di dietro (1 e 3) restano nella propria metà
        Soccer df = new Soccer(8);
        df.autopilot = true;
        int attN = 0, back = 0;
        for (int i = 0; i < 120 * 120; i++) {
            df.step(1f / 120f, 0, 0, false, false);
            if (df.phase != Soccer.PLAY || df.owner < 1 || df.owner >= Soccer.N) continue;
            for (int k : new int[] {1, 3}) {
                if (k == df.owner || k == df.ctrl) continue;                       // chi porta palla o è guidato va dove vuole
                attN++;
                if (df.p[k].z < 1.5f) back++;
            }
        }
        ok(attN > 200 && back > attN * 0.9f, "calcetto: in attacco due robot restano sempre dietro (" + back + "/" + attN + ")");
        // il portiere non si sposta a spinte
        Soccer ps = new Soccer(2);
        for (int i = 0; i < 200; i++) ps.step(1f / 120f, 0, 0, false, false);
        float gz0 = ps.p[0].z;
        for (int i = 0; i < 120; i++) { ps.p[Soccer.N + 4].x = ps.p[0].x; ps.p[Soccer.N + 4].z = ps.p[0].z + 0.5f; ps.step(1f / 120f, 0, 0, false, false); }
        ok(Math.abs(ps.p[0].z - gz0) < 0.4f, "calcetto: il portiere non viene spinto in porta (z " + ps.p[0].z + " da " + gz0 + ")");
        // il tiro si carica anche senza palla: si tiene premuto, si raggiunge il pallone, si lascia e parte il tiro
        Soccer v = new Soccer(5);
        for (int i = 0; i < 200; i++) v.step(1f / 120f, 0, 0, false, false);
        v.step(1f / 120f, 0, 0, false, false);
        for (int i = 0; i < 20; i++) v.step(1f / 120f, 0, 0, false, true);             // dribbling, poi la si perde apposta: si allontana il pallone
        v.owner = -1; v.bx = v.controlled().x; v.bz = v.controlled().z + 3f; v.bvx = v.bvz = 0;
        float chg = 0;
        for (int i = 0; i < 120 && v.owner != v.ctrl; i++) { v.step(1f / 120f, 0, 1, true, false); chg = v.charge; }
        for (int i = 0; i < 30; i++) { v.step(1f / 120f, 0, 1, true, false); chg = v.charge; }
        v.step(1f / 120f, 0, 1, false, false);
        ok(chg > 0.2f && v.shots[0] >= 1, "calcetto: il tiro si carica anche prima di arrivare sul pallone (carica " + chg + ")");
    }

    /** Caduta dal cielo: si atterra sull'isola, le gemme si prendono, nessuna dentro le rocce, il gettone vuole il freno. */
    static void skyfall() {
        World3D w = new World3D(new MemorySave(), Skyfall.LEVEL);
        for (int i = 0; i < 60 * 300 && w.state == World3D.PLAYING; i++) { w.setInput(0, 0, false, false); w.update(1f / 60f); }
        ok(w.sky.hits > 0, "caduta: chi non si sposta mai qualcosa prende (" + w.sky.hits + " colpi)");
        World3D p = new World3D(new MemorySave(), Skyfall.LEVEL);
        p.sky.autopilot = true;
        for (int i = 0; i < 60 * 300 && p.state == World3D.PLAYING; i++) { p.setInput(0, 0, false, false); p.update(1f / 60f); }
        ok(p.state == World3D.WON && p.gems == p.gemTotal && p.gemTotal <= 70, "caduta: inseguendo le gemme se ne prendono " + p.gems + "/" + p.gemTotal);
        boolean inside = false;
        for (float[] g : p.sky.gems) for (float[] r : p.sky.rocks) {
            float dx = g[0] - r[0], dz = g[2] - r[2], dy = g[1] - r[1], rh = r[3] + 0.6f, rv = r[3] * 0.55f + 0.8f;
            if ((dx * dx + dz * dz) / (rh * rh) + dy * dy / (rv * rv) < 1f) inside = true;
        }
        ok(!inside && p.sky.checkpoints.size() >= 3, "caduta: nessuna gemma dentro le rocce, " + p.sky.checkpoints.size() + " quote di ripartenza");
        float[] rk = null;
        for (float[] r : p.sky.rocks) if (r[4] == 77) rk = r;
        boolean withBrake = false, without = false;
        for (int brake = 0; brake < 2; brake++) {
            Skyfall s = new Skyfall();
            s.rocks.removeIf(r -> r[4] != 77);
            s.foes.clear();
            s.x = rk[0] + rk[3] + 1.3f; s.z = rk[2]; s.y = rk[1] + 25f;
            float bottom = rk[1] - rk[3] * 0.55f;
            for (int i = 0; i < 600 && !s.coinTaken && s.y > s.coin[1] - 3f; i++) {
                float jx = 0, jy = 0;
                if (s.y < bottom + 0.3f) { float dx = s.coin[0] - s.x, dz = s.coin[2] - s.z, l = (float) Math.hypot(dx, dz); if (l > 0.05f) { jx = dx / l; jy = dz / l; } }
                s.step(1f / 60f, jx, jy, brake == 1 && s.y < bottom + 12f, false);
            }
            if (brake == 1) withBrake = s.coinTaken; else without = s.coinTaken;
        }
        ok(withBrake && !w.coinOwned, "caduta: il gettone sotto il grande isolotto si prende infilandosi sotto (cadendo dritti no)");
        World3D c = new World3D(new MemorySave(), Skyfall.LEVEL);
        boolean flipped = false;
        for (int i = 0; i < 240; i++) { c.setInput(0, -1, false, false); c.update(1f / 60f); if (c.camFacing()) flipped = true; }
        World3D m = new World3D(new MemorySave(), Soccer.LEVEL);
        for (int i = 0; i < 600; i++) { m.setInput(0, -1, false, false); m.update(1f / 60f); if (m.camFacing()) flipped = true; }
        ok(!flipped && c.sky.z < -5f, "caduta e calcetto: i comandi non si girano mai (levetta indietro: z " + c.sky.z + ")");
    }

    public static void main(String[] a) {
        for (int id : new int[] {2, 4, 6, 8, 10, 12}) {                // i primi livelli 3D: il robot solo sulle versioni nuove
            if (!com.valeriodipaolo.platformgame.core3d.Levels3N.has(id) || Boolean.getBoolean("rj.old")) continue;
            if (a.length > 0 && !a[0].equals("" + id)) continue;
            run(id);
        }
        for (int id : new int[] {14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 35, 36, 37, 38, 39, 40}) {
            if (a.length > 0 && !a[0].equals("" + id)) continue;
            if (id == 20 && !Boolean.getBoolean("rj.old")) continue;         // il 20 nuovo è una corsa: lo prova CheckRogo
            run(id);
        }
        if (a.length == 0 || a[0].equals("47")) soccer();
        if (a.length == 0 || a[0].equals("48")) skyfall();
        System.out.println(fails == 0 ? "TUTTO OK" : fails + " FALLITI");
    }
}
