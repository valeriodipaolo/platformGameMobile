import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;
import java.lang.reflect.*;
import java.util.*;

/** Cielo 3D: chi cade di fianco o torna sul sentiero o perde la vita, mai vivo e bloccato. E stelle e soli non li batte niente, nel 2D e nel 3D; dove cade una stella è sempre segnato. */
public class CheckStranded {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }

    /** Lasciato cadere lì e lasciato fermo: 1 = affonda e perde la vita, 0 = resta in piedi, -1 = non sta fermo lì (scivola, cade). */
    static int drop(World3D w, float x, float z, float y) {
        w.enemies.clear(); w.px = x; w.pz = z; w.py = y + 0.1f; w.vx = w.vz = w.vy = 0f; w.hp = 3; w.state = World3D.PLAYING; int l = (-w.deaths); boolean stood = false;
        for (int i = 0; i < 110; i++) { w.setInput(0, 0, false, false); w.update(1 / 60f); if (w.sinkIn > 0f) stood = true; if ((-w.deaths) < l) { int r = stood ? 1 : -1; for (int k = 0; k < 160 && w.state != World3D.PLAYING; k++) w.update(1 / 60f); return r; } }
        return w.onGround ? 0 : -1;
    }

    public static void main(String[] a) throws Exception {
        Method st = null; Field f = World3D.class.getDeclaredField("stranded"); f.setAccessible(true);
        for (int id : Levels.ORDER) {
            if (!Levels.is3D(id) || Levels.mini(id) || Levels.trial(id)) continue;
            World3D w = new World3D(new MemorySave(), id); Object s = f.get(w); if (s == null) continue;
            if (st == null) { st = s.getClass().getDeclaredMethod("stuck", float.class, float.class, float.class); st.setAccessible(true); }
            int in = 0, dies = 0, out = 0, wrong = 0; StringBuilder where = new StringBuilder(); int lastZ = -99; Random r = new Random(5);
            for (float z = 3f; z < w.length - 10; z += 1f) for (float x = -8.5f; x <= 8.6f; x += 1f) {
                if (Math.abs(x) < w.HALF + 0.3f) continue; float y = w.groundUnder(x, z, 1e6f); if (y != y || y < -4f) continue;
                boolean stuck = (Boolean) st.invoke(s, x, z, y); if (!stuck && r.nextInt(40) > 0) continue; if (stuck && r.nextInt(3) > 0) continue;
                int d = drop(w, x, z, y); if (d < 0) continue;
                if (stuck) { in++; if (d == 1) dies++; if (z > lastZ + 8) { where.append(" ").append((int) z); } lastZ = (int) z; } else { out++; if (d == 1) wrong++; }
            }
            ok(dies >= in * 0.95f, "livello " + (Levels.slot(id) + 1) + " [" + id + "]: caduto dove non si torna, perde la vita " + dies + " volte su " + in + (in > 0 ? " (righe" + where + ")" : "") + "; altrove resta in piedi " + (out - wrong) + " su " + out);
            boolean gems = true; for (float[] g : w.gemsList) if (Math.abs(g[0]) > w.HALF && (Boolean) st.invoke(s, g[0], g[2], g[1] - 0.9f)) gems = false;
            ok(gems, "livello " + (Levels.slot(id) + 1) + ": nessuna gemma dove la nuvola non regge");
        }
        for (int type : new int[] {Enemy.STAR, Enemy.SUNNY}) {
            Game g = new Game(new MemorySave(), 60); g.enemies.clear(); g.viewW = 27f; Enemy e = new Enemy(9f, 24.5f, type, 1f, 1f); e.active = true; g.enemies.add(e); g.player.x = 9f; g.player.y = 24.6f;
            for (int i = 0; i < 40; i++) { g.hp = 3; g.player.x = e.x; g.setInput(false, false, false, i % 20 < 12); g.update(1 / 60f); }
            ok(!e.flung && !e.dead && e.flatTime <= 0, (type == Enemy.STAR ? "stella" : "sole") + " 2D: la giravolta non lo batte");
        }
        for (int id : new int[] {24, 23, 43}) if (Levels.is3D(id)) {
            World3D w = new World3D(new MemorySave(), id); int n = 0, alive = 0;
            for (Enemy3 e : new ArrayList<Enemy3>(w.enemies)) if (e.type == Enemy3.STAR || e.type == Enemy3.SUNNY) {
                n++; for (int i = 0; i < 90; i++) { w.px = e.x + 0.3f; w.pz = e.z; w.py = e.y; w.vy = 0; w.hp = 3; w.invuln = 5f; w.state = World3D.PLAYING; w.setInput(0, 0, false, i % 20 < 12); w.update(1 / 60f); }
                if (!e.flung && !e.dead && e.flatTime <= 0) alive++;
            }
            ok(alive == n, "livello " + (Levels.slot(id) + 1) + " 3D: stelle e soli ancora lì dopo la giravolta " + alive + " su " + n);
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        System.exit(bad == 0 ? 0 : 1);
    }
}
