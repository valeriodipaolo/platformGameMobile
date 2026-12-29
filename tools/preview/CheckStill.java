import com.valeriodipaolo.platformgame.core.*;

/** Il quadro fermo (Level.still): saltando da qualunque punto e ricadendoci non si muove di un pelo, e camminando per il livello si sposta solo quando si cambia piano. */
public class CheckStill {
    private static boolean stand(Level l, int x, int y) { char c = l.get(x, y); return (c == Level.GROUND || c == Level.STONE || c == Level.CLOUD) && l.get(x, y - 1) == Level.EMPTY && l.get(x, y - 2) == Level.EMPTY; }

    public static void main(String[] a) throws Exception {
        int bad = 0;
        for (int id : new int[] {75, 77, 79, 81, 83, 86, 87, 90, 92, 94, 95, 98, 99, 100, 101, 102, 103, 104, 105}) {
            Level l0 = new Game(new MemorySave(), id).level; int spots = 0, moved = 0; String at = ""; Game g = new Game(new MemorySave(), id); g.enemies.clear(); g.level.thorns.clear(); g.level.jets.clear(); g.level.gusts.clear(); g.level.presses.clear(); g.level.tides.clear(); g.level.rollers.clear(); g.level.beams.clear(); g.level.belts.clear(); g.level.ropes.clear();
            for (int x = 3; x < l0.flagX - 1; x += 3) for (int y = 2; y < l0.h; y++) {
                char c = l0.get(x, y); if (c != Level.GROUND && c != Level.STONE && c != Level.CLOUD || l0.get(x, y - 1) != Level.EMPTY || l0.get(x, y - 2) != Level.EMPTY || l0.get(x, y - 3) != Level.EMPTY || l0.get(x + 1, y) != c || l0.get(x + 1, y - 1) != Level.EMPTY) continue;
                Body p = g.player; p.x = x + 0.3f; p.y = y - p.h; p.vx = p.vy = 0; for (int i = 0; i < 150; i++) { g.setInput(false, false, false, false); g.update(1 / 60f); } if (g.state != Game.PLAYING || Math.abs(p.y + p.h - y) > 0.1f) { g.newLife(); continue; }
                float c0 = g.camY, m = 0f; for (int i = 0; i < 80; i++) { g.setInput(false, false, i > 2 && i < 30, false); g.update(1 / 60f); m = Math.max(m, Math.abs(g.camY - c0)); }
                spots++; if (y - c0 > 2.5f && Math.abs(p.y + p.h - y) < 0.1f && m > 0.02f) { moved++; if (moved < 6) at += " (" + x + "," + y + ")"; } float r = y - c0; if (r < 1.5f || r > 11.6f) { bad++; System.out.println("FALLITO livello " + id + ": in (" + x + ", " + y + ") il robot sta alla riga " + r + " del quadro"); }
            }
            System.out.println((moved * 100 <= spots ? "OK   " : "FALLITO ") + "livello " + id + ": quadro fermo saltando in " + (spots - moved) + " punti su " + spots + at); if (moved * 100 > spots) bad++;      // uno su cento: rompere di testa una cassa che chiude la salita apre la strada, e il quadro la mostra
        }
        // da ogni posto in cui si può stare: quattro secondi di corsa, a destra e a sinistra, saltando gli ostacoli. Il quadro non parte in un verso per tornare subito indietro (si tollera una corsa su cinquanta: chi cade in un pozzo e ne salta fuori al volo)
        for (int id : a.length > 0 ? new int[] {Integer.parseInt(a[0])} : new int[] {75, 77, 79, 81, 83, 86, 87, 90, 92, 94, 95, 98, 99, 100, 101, 102, 103, 104, 105}) {
            Game g = new Game(new MemorySave(), id); g.enemies.clear(); g.viewW = 27f; Level lv = g.level; Body p = g.player; int runs = 0, back = 0, still = 0; String at = "";
            for (int x = 3; x < lv.flagX - 2; x += 5) for (int y = 2; y < lv.h; y++) for (int way = -1; way <= 1; way += 2) for (int hop = 0; hop < 2; hop++) {
                if (!stand(lv, x, y)) continue; p.x = x + 0.3f; p.y = y - p.h; p.vx = p.vy = 0; for (int i = 0; i < 130; i++) { g.setInput(false, false, false, false); g.update(1 / 60f); } if (g.state != Game.PLAYING || Math.abs(p.y + p.h - y) > 0.1f) { g.newLife(); continue; }
                float cy = g.camY, dir = 0f, run = 0f, from = 0f; int hold = 0, lastPan = -999; boolean moved = false, bad1 = false; runs++;
                for (int i = 0; i < 240 && g.state == Game.PLAYING && p.x > 2 && p.x < lv.flagX - 2; i++) {
                    if (p.onGround && (hop == 1 && i % 50 == 5 || lv.solid((int) Math.floor(p.x + p.w / 2 + way * 0.7f), (int) Math.floor(p.y + p.h - 0.3f)))) hold = 30; hold--;
                    g.setInput(way < 0, way > 0, hold > 0, false); g.hp = 3; g.update(1 / 60f); if (g.state != Game.PLAYING) break;
                    float v = g.camY - cy; cy = g.camY; if (Math.abs(v) < 0.002f) continue; moved = true; float d = Math.signum(v);
                    if (dir != 0f && d != dir) { if (i - lastPan < 45 && run > 0.4f && Math.abs(p.y + p.h - from) < 4f) bad1 = true; run = 0f; } run += Math.abs(v); if (dir == 0f || d != dir) from = p.y + p.h; dir = d; lastPan = i;
                }
                if (!moved) still++; if (bad1) { back++; if (back < 9) at += " (" + x + "," + y + (way > 0 ? " a destra" : " a sinistra") + (hop == 1 ? " saltando" : "") + ")"; }
                if (g.state != Game.PLAYING) g.newLife();
            }
            System.out.println((back * 50 <= runs ? "OK   " : "FALLITO ") + "livello " + id + ": " + runs + " corse, quadro mai mosso in " + still + ", su e giù in " + back + at); if (back * 50 > runs) bad++;
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); System.exit(bad == 0 ? 0 : 1);
    }
}
