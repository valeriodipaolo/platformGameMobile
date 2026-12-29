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
    static long key(World3D w) {
        boolean wide = w.open; float q = wide ? Math.abs(w.px) > 3.2f ? 0.8f : 1.35f : 1.7f; long a = (long) Math.floor(w.px * q) + 64 + (q < 1f ? 64 : 0), b = (long) Math.floor(w.pz * q), c = (long) Math.floor(w.py * 1.4f) + 32, v = w.onGround ? 0 : w.vy > 5 ? 1 : w.vy > -2 ? 2 : 3, t = 0;
        if (!w.rafts.isEmpty() && w.onGround) for (float[] r : w.rafts) if (Math.abs(r[1] + 0.5f - w.pz) < 0.6f && Math.abs(r[0] - 2 - w.px) < 0.6f && r[2] >= 0) t = 1 + (long) ((w.time - r[2]) * 4);
        for (float[] d : w.sights) if ((d[0] == FERRY || d[0] == LIFT) && w.pz > d[3] - 5f && w.pz < (d[0] == FERRY ? d[8] : d[3]) + 5f) t = 32 + (long) ((w.time % (d[0] == FERRY ? d[9] : 8.7266f)) * (d[0] == FERRY ? 1.4f : 3f));      // cabine e montacarichi: conta anche quando
        return (t & 0xFFFF) << 40 | a << 32 | b << 16 | c << 4 | v;
    }

    static void explore(int id, boolean single) throws Exception {
        Charge.off = single;
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); w.crushers.clear(); w.lasers.clear();
        if (w.crateKind != null) for (int k = 0; k < w.crateKind.length; k++) if (w.crateKind[k] != World3D.C_BOUNCE) w.crateKind[k] = World3D.C_STEEL;
        int cc = w.coinCrate; w.coinCrate = -1; float[] coin = w.coin; w.coin = null;
        List<float[]> gems = new ArrayList<float[]>(w.gemsList); w.gemsList.clear(); boolean[] got = new boolean[gems.size()]; boolean gotCoin = cc >= 0 || coin == null, gate = false; float far = 0;
        for (int i = 0; i < 20; i++) w.update(1 / 60f);
        ArrayDeque<Object[]> q = new ArrayDeque<Object[]>(); Set<Long> seen = new HashSet<Long>(); q.add(save(w)); seen.add(key(w)); int n = 0;
        float[][] dirs = {{0, 1}, {0.7f, 0.7f}, {-0.7f, 0.7f}, {1, 0}, {-1, 0}, {0, -1}, {0, 0}, {0.35f, 1f}, {-0.35f, 1f}};
        while (!q.isEmpty() && n < 1500000) {
            Object[] s = q.poll(); n++;
            for (float[] d : dirs) for (int j = 0; j < 2; j++) {
                load(w, s);
                if (j == 1 && !w.onGround && (single ? w.vy < 0f : w.vy > 4f)) continue;
                for (int i = 0; i < 9 && w.state == World3D.PLAYING; i++) {
                    w.setInput(d[0], d[1], j == 1 && (i > 0 || !w.onGround && w.vy > 0), false); w.hp = 3; w.update(1 / 60f);
                    for (int k = 0; k < got.length; k++) if (!got[k]) { float[] g = gems.get(k); if (Math.abs(g[0] - w.px) < 0.62f && Math.abs(g[2] - w.pz) < 0.62f && g[1] > w.py - 0.2f && g[1] < w.py + 1.5f) got[k] = true; }
                    if (coin != null && Math.abs(coin[0] - w.px) < 0.62f && Math.abs(coin[2] - w.pz) < 0.62f && coin[1] > w.py - 0.2f && coin[1] < w.py + 1.5f) gotCoin = true;
                    if (w.onGround && w.pz > w.flagZ - 2f) gate = true;
                    if (w.onGround) far = Math.max(far, w.pz);
                }
                if (w.state != World3D.PLAYING || w.pz > w.flagZ - 1.5f || Math.abs(w.px) > 13f) continue;
                if (seen.add(key(w))) q.add(save(w));
            }
        }
        StringBuilder m = new StringBuilder(); int miss = 0; for (int k = 0; k < got.length; k++) if (!got[k]) { miss++; m.append(String.format(" (%.1f %.1f %.1f)", gems.get(k)[0], gems.get(k)[1], gems.get(k)[2])); }
        String t = "livello " + id + (single ? " col salto singolo" : " col doppio salto") + ": ";
        ok(gate, t + "il portone si raggiunge (posti " + n + ", riga più lontana " + (int) far + " su " + (int) w.flagZ + ")");
        ok(miss == 0, t + "gemme " + (got.length - miss) + " su " + got.length + m); ok(gotCoin, t + "il gettone");
    }
    public static void main(String[] a) throws Exception {
        for (int id : a.length > 0 ? new int[] {Integer.parseInt(a[0])} : new int[] {76, 78, 80, 82, 84, 88, 91, 96}) {
            Charge.off = false; World3D w = new World3D(new MemorySave(), id); ok(w.gemTotal >= 100, "livello " + id + ": gemme " + w.gemTotal + ", nemici " + w.enemies.size() + ", lungo " + w.length);
            explore(id, true); if (a.length > 1) explore(id, false);
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); System.exit(bad == 0 ? 0 : 1);
    }
}
