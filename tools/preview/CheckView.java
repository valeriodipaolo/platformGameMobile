import com.valeriodipaolo.platformgame.core.*;
import java.lang.reflect.*;

/**
 * Telecamera del cielo 2D (Level.classic): le casse sospese si vedono per intero già quando si sta per saltarci, il segreto si vede quando ci si passa accanto;
 * e in tutti i livelli 2D non c'è mai una gemma dentro una corrente d'aria.
 */
public class CheckView {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }

    static boolean well(Level lv, int x) { for (float[] d : lv.drafts) if (x > d[0] - 4 && x < d[1] + 3.6f) return true; for (float[] d : lv.climbs) if (x > d[0] - 6 && x < d[1] + 1) return true; return false; }

    public static void main(String[] a) throws Exception {
        for (int id : Levels.ORDER) {
            if (Levels.is3D(id) || Levels.mini(id)) continue;
            Game g = new Game(new MemorySave(), id); Level lv = g.level; if (lv.drafts.isEmpty()) continue; int in = 0;
            for (float[] c : g.shards) for (float[] d : lv.drafts) if (c[0] + 0.86f > d[0] && c[0] + 0.14f < d[1] && c[1] > d[2] - 1.5f) in++;
            ok(in == 0, "livello " + id + ": gemme nelle correnti d'aria " + in);
        }
        for (int id : new int[] {11, 23, 33}) {
        Game g = new Game(new MemorySave(), id); Level lv = g.level; Method m = Game.class.getDeclaredMethod("framePath", Level.class); m.setAccessible(true); float[] f = (float[]) m.invoke(null, lv);
        StringBuilder sb = new StringBuilder(); int n = 0;
        for (int x = 0; x < lv.w; x++) for (int y = 0; y < lv.h; y++) {
            if (!Level.crate(lv.get(x, y))) continue;
            int q = y; while (Level.crate(lv.get(x, q))) q++; if (lv.get(x, q) != Level.EMPTY && lv.get(x, q) != Level.CLOUD) continue;
            boolean shaft = false; for (float[] d : lv.drafts) if (x > d[0] - 6 && x < d[1] + 6) shaft = true; for (float[] d : lv.climbs) if (x > d[0] - 1 && x < d[1] + 1) shaft = true; if (shaft) continue;      // nei pozzi del vento si sale col quadro
            n++;
            for (int k = 3; k <= 9; k += 3) if (x - k > 0 && !well(lv, x - k) && (y + 1 > f[x - k] + 12.05f || y < f[x - k] - 0.45f)) { sb.append(String.format(" (%d,%d da %d: quadro %.1f-%.1f)", x, y, x - k, f[x - k], f[x - k] + 12)); break; }
        }
        ok(sb.length() == 0, "livello " + id + ": " + n + " casse sospese tutte nel quadro prima di saltarci" + (sb.length() == 0 ? "" : ", tranne" + sb));
        // dove si sale: a ogni ripiano il quadro si assesta coi piedi a due terzi, e un salto non lo muove
        for (float[] v : lv.climbs) for (int y = 2; y < lv.h - 1; y++) for (int x = (int) v[0] + 2; x < v[1] - 1; x += 3) if ((lv.get(x, y) == Level.CLOUD || lv.get(x, y) == Level.STONE) && lv.get(x, y - 1) == Level.EMPTY && lv.get(x, y - 2) == Level.EMPTY) {
            Game q = new Game(new MemorySave(), id); q.enemies.clear(); q.level.movers.clear();
            for (int i = 0; i < 900; i++) { q.player.x = x; q.player.vx = 0; if (i < 100) { q.player.y = y - q.player.h - 0.02f; q.player.vy = 0; } q.setInput(false, false, false, false); q.update(1 / 60f); }
            float feet = q.player.y + q.player.h - q.camY, c0 = q.camY, mv = 0; for (int i = 0; i < 60; i++) { q.setInput(false, false, i < 25, false); q.update(1 / 60f); mv = Math.max(mv, Math.abs(q.camY - c0)); }
            if (q.camY > 0.1f && q.camY < lv.h - 12.1f && (feet < 7.5f || feet > 9.5f) || mv > 0.1f) ok(false, "livello " + id + ": salita, ripiano " + x + "," + y + " piedi alla riga " + feet + ", il salto muove il quadro di " + mv);
        }
        }
        Game g;
        // la giostra: in fondo al giro si vedono la mensola e la parete del gettone, coi piedi lontani dai bordi del quadro
        for (float[] at : new float[][] {{230f, 19.9f}, {226.5f, 18.4f}, {220.6f, 19.95f}}) {
            g = new Game(new MemorySave(), 11); g.enemies.clear(); g.viewW = 26.7f; float feet = 0;
            for (int i = 0; i < 1200; i++) {                         // tenuto fermo lì (sulla giostra: finché passa una nuvola)
                Body p = g.player; p.x = at[0]; p.y = at[1] - p.h - 0.05f; p.vy = 0f; p.vx = 0f; g.setInput(false, false, false, false); g.update(1 / 60f); feet = p.y + p.h - g.camY;
            }
            Field cf = Game.class.getDeclaredField("camFeet"); cf.setAccessible(true);
            ok(g.camY <= 17f && g.camY + 8.8f >= 20f && feet > 3f && feet < 11f, String.format("livello 11: da (%.1f, %.1f) il quadro va dalla riga %.1f alla %.1f, i piedi stanno alla %.1f", at[0], at[1], g.camY, g.camY + 12, feet));
        }
        // un giro vero sulla nuvola: quando passa vicino alla mensola, questa e la parete sono nel quadro; il robot non esce mai
        g = new Game(new MemorySave(), 11); g.enemies.clear(); g.viewW = 26.7f; int near = 0, seen = 0, out = 0; float speed = 0, pc = -1; g.player.x = g.moverPos[4] + 1.4f; g.player.y = g.moverPos[5] - g.player.h - 0.05f;
        for (int i = 0; i < 1900; i++) {
            g.setInput(false, false, false, false); g.update(1 / 60f); if (i < 120) { pc = g.camY; continue; } float feet = g.player.y + g.player.h - g.camY; if (feet < 1.3f || feet > 11.3f) out++;
            speed = Math.max(speed, Math.abs(g.camY - pc) * 60f); pc = g.camY; if (g.ride < 0) out += 100;
            if (g.player.x < 230f && g.player.y + g.player.h > 17.6f) { near++; if (g.camY < 16.8f && g.camY + 8.8f > 20f) seen++; }      // sopra i pulsanti, che cominciano alla riga 8,8 dello schermo
        }
        ok(near > 100 && seen == near && out == 0, "livello 11: girando con la giostra l'ingresso del gettone si vede " + seen + " fotogrammi su " + near + ", robot fuori quadro " + out + ", quadro a " + speed + " caselle al secondo");
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        System.exit(bad == 0 ? 0 : 1);
    }
}
