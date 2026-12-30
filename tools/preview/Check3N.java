import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;
import java.lang.reflect.*;
import java.util.*;

/**
 * I livelli 3D nuovi: come CheckField nel 2D, un esploratore prova tutte le mosse da ogni posto in cui riesce ad arrivare, con le regole vere e senza nemici. Prima col solo salto singolo
 * (energia spenta): il portone si deve raggiungere, e anche tutte le gemme e il gettone; quello che manca lo riprova col doppio salto.
 */
public class Check3N {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }
    static final List<Field> F = new ArrayList<Field>();
    static { for (Field f : World3D.class.getDeclaredFields()) if (!Modifier.isStatic(f.getModifiers()) && f.getType().isPrimitive() && !Modifier.isFinal(f.getModifiers())) { f.setAccessible(true); F.add(f); } }
    static Object[] save(World3D w) throws Exception { Object[] o = new Object[F.size() + 1]; for (int i = 0; i < F.size(); i++) o[i] = F.get(i).get(w); float[] r = new float[w.rafts.size()]; for (int i = 0; i < r.length; i++) r[i] = w.rafts.get(i)[2]; o[F.size()] = r; return o; }
    static void load(World3D w, Object[] o) throws Exception { for (int i = 0; i < F.size(); i++) F.get(i).set(w, o[i]); float[] r = (float[]) o[F.size()]; for (int i = 0; i < r.length; i++) w.rafts.get(i)[2] = r[i]; }
    static final float FERRY = kind("FERRY"), LIFT = kind("LIFT");
    static float kind(String n) { try { Field f = Class.forName("com.valeriodipaolo.platformgame.core3d.SkyDecor").getDeclaredField(n); f.setAccessible(true); return f.getFloat(null); } catch (Exception e) { throw new RuntimeException(e); } }
    /** Per guardare un tratto da vicino: -Dfine=1.5 passi più fitti, -Dfrom=230 si parte da quella riga. */
    static final float FINE = Float.parseFloat(System.getProperty("fine", "1")), FROM = Float.parseFloat(System.getProperty("from", "0"));
    static long key(World3D w) {
        boolean wide = w.open; float q = wide ? Math.abs(w.px) > 13f ? 0.8f : Math.abs(w.px) > 3.2f && w.alp == 0 ? 0.8f : w.alp > 0 ? 1.7f * FINE : 1.35f : 1.7f; long a = (long) Math.floor(w.px * q) + 64 + (q < 1f ? 64 : 0), b = (long) Math.floor(w.pz * q), c = (long) Math.floor(w.py * 1.4f * FINE) + 32, v = w.onGround ? 0 : w.vy > 5 ? 1 : w.vy > -2 ? 2 : 3, t = 0;
        if (!w.rafts.isEmpty() && w.onGround) for (float[] r : w.rafts) if (Math.abs(r[1] + 0.5f - w.pz) < 0.6f && Math.abs(r[0] - 2 - w.px) < 0.6f && r[2] >= 0) t = 1 + (long) ((w.time - r[2]) * 4);
        for (float[] d : w.sights) if ((d[0] == FERRY || d[0] == LIFT) && w.pz > d[3] - 5f && w.pz < (d[0] == FERRY ? d[8] : d[3]) + 5f) t = 32 + (long) ((w.time % (d[0] == FERRY ? d[9] : 8.7266f)) * (d[0] == FERRY ? 1.4f : 3f));      // cabine e montacarichi: conta anche quando
        return (t & 0xFFFF) << 40 | a << 32 | b << 16 | c << 4 | v;
    }

    /** Le palle di neve si portano davvero dove servono, camminandoci dietro. */
    static void push(int id) throws Exception {
        Charge.off = true; int n = new World3D(new MemorySave(), id).balls.size();
        for (int i = 0; i < n; i++) {
            World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); float[] b = w.balls.get(i); for (int k = 0; k < 3; k++) w.update(1 / 60f);
            w.px = b[0]; w.pz = b[1] - 1.4f; w.py = Math.max(0f, w.topAt(w.px, w.pz)); int was = w.filled; boolean done = false; float edge = b.length > 3 ? b[4] : 1e9f; w.ballX = b[0]; boolean steel0 = steel(w, b[1], b[1] + 24f); int f = 0;
            for (; f < 60 * 14 && !done; f++) {
                float jx = Math.max(-1f, Math.min(1f, (w.ballX - w.px) * 2f)); w.setInput(Math.abs(jx) < 0.1f ? 0f : jx * 0.5f, 1f, false, false); w.hp = 3; w.update(1 / 60f); if (w.state != World3D.PLAYING) break;
                done = b.length > 3 ? w.ballAt == i && w.ballState == 1 && w.ballZ > edge - 0.35f : w.filled != was || w.ballAt == i && w.ballZ > b[1] + 9f && !steel(w, b[1], b[1] + 24f) && steel0;
            }
            ok(done, "livello " + id + ": la palla " + (i + 1) + " arriva dove serve (" + String.format("%.1f %.1f r %.2f", w.ballX, w.ballZ, w.ballR) + ", " + f / 60 + " s)");
        }
    }
    static boolean steel(World3D w, float a, float b) { for (int z = (int) a; z <= b; z++) { int x = w.xi(w.ballX); if (w.crate[z * w.W + x] && w.crateKind[z * w.W + x] == World3D.C_STEEL) return true; } return false; }

    static void explore(int id, boolean single) throws Exception {
        Charge.off = single;
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); w.crushers.clear(); w.lasers.clear(); int nl = w.loose.size(); boolean[] box = new boolean[nl]; List<float[]> loose = new ArrayList<float[]>(w.loose);
        if (w.crateKind != null) for (int k = 0; k < w.crateKind.length; k++) if (w.crateKind[k] != World3D.C_BOUNCE) w.crateKind[k] = World3D.C_STEEL;
        if (!w.balls.isEmpty()) {                                  // la palla di neve: crepacci già riempiti, sbarramenti già sfondati, la palla già accostata al suo gradino
            w.filled = -1; for (int[] q : w.steels) for (int z = q[2]; z <= q[3]; z++) for (int x = q[0]; x <= q[1]; x++) w.crate[z * w.W + x] = false;
            for (int z = 0; z < w.length; z++) { boolean all = true; for (int x = 0; x < w.W; x++) all &= w.crate[z * w.W + x] && w.crateKind[z * w.W + x] == World3D.C_STEEL && w.crateN[z * w.W + x] >= 3; if (all) for (int x = 0; x < w.W; x++) w.crate[z * w.W + x] = false; }
            for (float[] b : w.balls) if (b.length > 3) { b[0] = b[3]; b[1] = b[4]; b[2] = 0.95f; }
        }
        int cc = w.coinCrate; w.coinCrate = -1; float[] coin = w.coin; w.coin = null;
        List<float[]> gems = new ArrayList<float[]>(w.gemsList); w.gemsList.clear(); boolean[] got = new boolean[gems.size()]; boolean gotCoin = cc >= 0 || coin == null, gate = false; float far = 0;
        if (FROM > 0f) { w.pz = FROM; w.px = 0f; w.py = w.topAt(0f, FROM) + 0.1f; }
        for (int i = 0; i < 20; i++) w.update(1 / 60f);
        ArrayDeque<Object[]> q = new ArrayDeque<Object[]>(); Set<Long> seen = new HashSet<Long>(); q.add(save(w)); seen.add(key(w)); int n = 0;
        float[][] dirs = {{0, 1}, {0.7f, 0.7f}, {-0.7f, 0.7f}, {1, 0}, {-1, 0}, {0, -1}, {0, 0}, {0.35f, 1f}, {-0.35f, 1f}};
        while (!q.isEmpty() && n < 1500000) {
            Object[] s = q.poll(); n++;
            for (float[] d : dirs) for (int j = 0; j < 3; j++) {
                load(w, s); if (j == 2 && !w.grip) continue; int len = j == 2 ? 17 : 9;       // sul ghiaccio si sale piano: anche passi più lunghi
                if (j == 1 && !w.onGround && (single ? w.vy < 0f : w.vy > 4f)) continue;
                for (int i = 0; i < len && w.state == World3D.PLAYING; i++) {
                    w.setInput(d[0], d[1], j == 1 && (i > 0 || !w.onGround && w.vy > 0), false); w.hp = 3; w.update(1 / 60f);
                    for (int k = 0; k < got.length; k++) if (!got[k]) { float[] g = gems.get(k); if (Math.abs(g[0] - w.px) < 0.62f && Math.abs(g[2] - w.pz) < 0.62f && g[1] > w.py - 0.2f && g[1] < w.py + 1.5f) got[k] = true; }
                    if (coin != null && Math.abs(coin[0] - w.px) < 0.62f && Math.abs(coin[2] - w.pz) < 0.62f && coin[1] > w.py - 0.2f && coin[1] < w.py + 1.5f) gotCoin = true;
                    for (int k = 0; k < nl; k++) if (!box[k]) { float[] c = loose.get(k); if (c[3] == 0f || Math.abs(c[0] - w.px) < 1.1f && Math.abs(c[2] - w.pz) < 1.1f && w.py < c[1] + 2.6f && w.py > c[1] - 1.6f) box[k] = true; c[3] = 1f; }
                    if (w.onGround && w.pz > w.flagZ - 2f) gate = true;
                    if (w.onGround && w.pz > far) { far = w.pz; if (Boolean.getBoolean("far") && far > 232) System.out.println(w.px + " " + w.py + " " + w.pz); }
                }
                if (w.state != World3D.PLAYING || w.pz > w.flagZ - 1.5f || Math.abs(w.px) > 13f) continue;
                if (seen.add(key(w))) q.add(save(w));
            }
        }
        StringBuilder m = new StringBuilder(); int miss = 0; for (int k = 0; k < got.length; k++) if (!got[k]) { miss++; m.append(String.format(" (%.1f %.1f %.1f)", gems.get(k)[0], gems.get(k)[1], gems.get(k)[2])); }
        String t = "livello " + id + (single ? " col salto singolo" : " col doppio salto") + ": ";
        ok(gate, t + "il portone si raggiunge (posti " + n + ", riga più lontana " + (int) far + " su " + (int) w.flagZ + ")");
        int far1 = 0; for (int k = 0; k < nl; k++) if (!box[k]) { far1++; m.append(String.format(" cassa(%.1f %.1f %.1f)", loose.get(k)[0], loose.get(k)[1], loose.get(k)[2])); } if (nl > 0) ok(far1 == 0, t + "casse fuori strada " + (nl - far1) + " su " + nl);
        ok(miss == 0, t + "gemme " + (got.length - miss) + " su " + got.length + m); ok(gotCoin, t + "il gettone");
    }
    public static void main(String[] a) throws Exception {
        for (int id : a.length > 0 ? new int[] {Integer.parseInt(a[0])} : new int[] {76, 78, 80, 82, 84, 88, 91, 96}) {
            Charge.off = false; World3D w = new World3D(new MemorySave(), id); ok(w.gemTotal >= 100, "livello " + id + ": gemme " + w.gemTotal + ", nemici " + w.enemies.size() + ", lungo " + w.length);
            if (!w.balls.isEmpty()) push(id); explore(id, true); if (a.length > 1) explore(id, false);
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); System.exit(bad == 0 ? 0 : 1);
    }
}
