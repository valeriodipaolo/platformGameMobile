package com.valeriodipaolo.platformgame.core;

/** I ricci di castagno appesi sotto una cassa cadono quando la cassa si rompe; quelli sotto la pietra restano su finché non passa il robot. */
public class CheckBurr {
    public static void main(String[] a) {
        int bad = 0, seen = 0;
        for (int id : new int[] {3, 15, 31}) {
            int n = new Game(new MemorySave(), id).enemies.size();
            for (int i = 0; i < n; i++) {
                Game g = new Game(new MemorySave(), id); Enemy e = g.enemies.get(i);
                if (e.type != Enemy.CHESTNUT) continue;
                int x = (int) Math.floor(e.x + e.w / 2), y = (int) Math.floor(e.baseY - 0.3f);
                if (!g.level.solid(x, y)) { System.out.println("FALLITO livello " + id + ": riccio appeso al nulla a " + e.x + ", " + e.baseY); bad++; continue; }
                if (!Level.crate(g.level.get(x, y))) continue;
                seen++;
                g.player.x = e.x + 6f; g.player.y = e.baseY - 3f;          // lontano abbastanza da non farlo cadere da solo
                for (int k = 0; k < 5; k++) Foes2D.step(g, e, 1f / 60f);
                boolean still = Math.abs(e.y - e.baseY) < 0.01f;
                g.level.set(x, y, Level.EMPTY);
                for (int k = 0; k < 90 && !e.dead; k++) Foes2D.step(g, e, 1f / 60f);
                if (!still || !e.dead) { System.out.println("FALLITO livello " + id + ": riccio a " + e.x + " fermo prima " + still + ", caduto " + e.dead); bad++; }
            }
        }
        System.out.println(bad == 0 && seen > 0 ? "TUTTO OK (" + seen + " ricci sotto le casse)" : bad + " FALLITI, " + seen + " visti");
    }
}
