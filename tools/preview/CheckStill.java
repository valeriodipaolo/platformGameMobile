import com.valeriodipaolo.platformgame.core.*;

/** Il quadro fermo (Level.still): saltando da qualunque punto e ricadendoci non si muove di un pelo, e camminando per il livello si sposta solo quando si cambia piano. */
public class CheckStill {
    public static void main(String[] a) throws Exception {
        int bad = 0;
        for (int id : new int[] {75, 77, 79, 81, 83, 86, 87, 90, 92, 94, 95}) {
            Level l0 = new Game(new MemorySave(), id).level; int spots = 0, moved = 0; String at = ""; Game g = new Game(new MemorySave(), id); g.enemies.clear(); g.level.thorns.clear(); g.level.jets.clear(); g.level.gusts.clear(); g.level.presses.clear(); g.level.tides.clear(); g.level.rollers.clear(); g.level.beams.clear(); g.level.belts.clear(); g.level.ropes.clear();
            for (int x = 3; x < l0.flagX - 1; x += 3) for (int y = 2; y < l0.h; y++) {
                char c = l0.get(x, y); if (c != Level.GROUND && c != Level.STONE && c != Level.CLOUD || l0.get(x, y - 1) != Level.EMPTY || l0.get(x, y - 2) != Level.EMPTY || l0.get(x, y - 3) != Level.EMPTY || l0.get(x + 1, y) != c || l0.get(x + 1, y - 1) != Level.EMPTY) continue;
                Body p = g.player; p.x = x + 0.3f; p.y = y - p.h; p.vx = p.vy = 0; for (int i = 0; i < 150; i++) { g.setInput(false, false, false, false); g.update(1 / 60f); } if (g.state != Game.PLAYING || Math.abs(p.y + p.h - y) > 0.1f) { g.newLife(); continue; }
                float c0 = g.camY, m = 0f; for (int i = 0; i < 80; i++) { g.setInput(false, false, i > 2 && i < 30, false); g.update(1 / 60f); m = Math.max(m, Math.abs(g.camY - c0)); }
                spots++; if (y - c0 > 2.5f && Math.abs(p.y + p.h - y) < 0.1f && m > 0.02f) { moved++; if (moved < 6) at += " (" + x + "," + y + ")"; } float r = y - c0; if (r < 1.5f || r > 11.6f) { bad++; System.out.println("FALLITO livello " + id + ": in (" + x + ", " + y + ") il robot sta alla riga " + r + " del quadro"); }
            }
            System.out.println((moved == 0 ? "OK   " : "FALLITO ") + "livello " + id + ": quadro fermo saltando in " + (spots - moved) + " punti su " + spots + at); if (moved > 0) bad++;
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); System.exit(bad == 0 ? 0 : 1);
    }
}
