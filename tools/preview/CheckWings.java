import com.valeriodipaolo.platformgame.core.*;
import java.lang.reflect.*;

/** Chi vola: ci si cade sopra e si rimbalza, anche prendendolo di striscio e in qualunque momento del suo volo; e l'angelo non resta mai piantato. */
public class CheckWings {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }

    public static void main(String[] a) throws Exception {
        for (int type : new int[] {Enemy.EAGLE, Enemy.ANGEL}) {
            int n = 0, hit = 0; String why = "";
            float half = type == Enemy.EAGLE ? 0.95f : 0.6f;                       // mezza larghezza di quello che si vede
            for (int mode = 0; mode < (type == Enemy.EAGLE ? 3 : 2); mode++) for (float off = -half; off <= half + 0.01f; off += half / 6) for (float v : new float[] {2f, 8f, 16f, 22f}) {
                Game g = new Game(new MemorySave(), 60); g.enemies.clear(); g.shards.clear(); g.viewW = 27.3f;
                Enemy e = new Enemy(9f, 18f, type, 4f, 14f); e.active = true; g.enemies.add(e);
                for (int i = 0; i < 3; i++) { g.player.x = 9f; g.player.y = 10f; g.player.vy = 0; g.update(1 / 60f); }
                e.mode = mode; e.t = 0.05f;
                if (mode == 2) { set(e, "ax", e.x + e.w / 2); set(e, "bx", e.x + e.w / 2); set(e, "ay", e.y); set(e, "by", e.y + 4f); }
                Body p = g.player; p.y = e.y - p.h - 0.7f; p.vy = v; boolean done = false;
                for (int i = 0; i < 40 && !done; i++) { p.x = e.x + e.w / 2 + off - p.w / 2; p.vx = 0; g.setInput(false, false, false, false); g.update(1 / 60f); if (e.flatTime > 0) done = true; if (p.y > e.y + e.h + 0.6f) break; }
                n++; if (done && p.vy < 0 && g.hp == g.maxHp) hit++; else why = " [modo " + mode + " scarto " + off + " velocità " + v + "]";
            }
            ok(hit == n, (type == Enemy.EAGLE ? "aquila" : "angelo") + ": ci si rimbalza sopra " + hit + " volte su " + n + why);
        }
        // il robot arriva, si ferma, supera l'angelo, torna, se ne va: mai fermo per più di un secondo
        for (int id : Levels.ORDER) {
            if (Levels.is3D(id) || Levels.mini(id)) continue;
            Game g0 = new Game(new MemorySave(), id);
            for (int k = 0; k < g0.enemies.size(); k++) if (g0.enemies.get(k).type == Enemy.ANGEL) {
                Game g = new Game(new MemorySave(), id); Enemy e = g.enemies.get(k); float x0 = e.x; g.viewW = 27.3f; for (Enemy q : g.enemies) q.active = q == e; g.invuln = 1e9f;
                float still = 0, worst = 0, px = e.x, at = 0;
                for (int i = 0; i < 60 * 40; i++) {
                    float t = i / 60f, dx = t < 8 ? -12f + 1.5f * t : t < 14 ? 0.5f : t < 22 ? 3f + (t - 14) : t < 30 ? 11f - 2f * (t - 22) : 25f;
                    g.player.x = x0 + dx; g.player.y = e.y0 - 0.4f; g.player.vy = 0; g.hp = 3; g.invuln = 9f; g.setInput(false, false, false, false); g.update(1 / 60f);
                    if (e.dead || e.flatTime > 0 || e.flung || g.state != Game.PLAYING) break;
                    if (Math.abs(e.x - px) < 0.004f) still += 1 / 60f; else still = 0; px = e.x; if (still > worst) { worst = still; at = t; }
                }
                ok(worst < 1f, "livello " + id + ": angelo di colonna " + (int) x0 + " mai fermo più di " + worst + " s (al secondo " + at + ")");
            }
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        System.exit(bad == 0 ? 0 : 1);
    }
    static void set(Enemy e, String n, float v) throws Exception { Field f = Enemy.class.getDeclaredField(n); f.setAccessible(true); f.setFloat(e, v); }
}
