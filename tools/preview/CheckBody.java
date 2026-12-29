import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;
import java.util.*;

/**
 * Salti a caso attorno a ogni isola, zolla e bordo dei livelli del cielo, sterzando in aria di continuo: il corpo del robot non deve
 * finire dentro la roccia (si tollerano tre casi su duemila: una zolla che risorge proprio addosso a chi sta precipitando), e chi arriva sull'orlo ci deve restare sopra invece di sprofondare.
 */
public class CheckBody {
    static int bad = 0;
    static void ok(boolean c, String s) { System.out.println((c ? "OK   " : "FALLITO ") + s); if (!c) bad++; }
    static boolean in(World3D w, float x, float y, float z) { return w.inSolid(x, y, z) || w.inRock(x, y, z); }

    public static void main(String[] a) {
        for (int id : new int[] {57, 58, 12, 24, 34, 80, 82, 84, 88, 91}) {
            World3D w = new World3D(new MemorySave(), id);
            w.enemies.clear();
            w.update(1 / 60f);
            List<float[]> at = new ArrayList<float[]>();                            // {x, cima, z, raggio}
            for (float[] d : w.sights) if (d[0] == 7 && Math.abs(d[1]) < 9f) at.add(new float[] {d[1], d[2] + 0.5f * d[4], d[3], d[4]});
            for (float[] d : w.liftTops()) at.add(new float[] {d[0], d[1], d[2], 1.7f});
            for (float[] r : w.rafts) at.add(new float[] {r[0] - 2f, 0f, r[1] + 0.5f, 0.75f});
            for (int z = 4; z < Math.min(w.length - 6, w.flagZ); z += 3) for (int s = -1; s <= 1; s += 2) { int h = w.height[z * w.W + (s < 0 ? 0 : 4)]; if (h != World3D.PIT && h < 90) at.add(new float[] {s * 2.5f, h, z + 0.5f, 0.5f}); }
            Random r = new Random(7);
            long frames = 0; int deep = 0, tries = 0, sunk = 0; Map<String, Integer> where = new TreeMap<String, Integer>();
            for (float[] p : at) for (int k = 0; k < 40; k++) {
                double an = r.nextDouble() * 6.283, di = p[3] + 0.3 + 2.4 * r.nextDouble();
                w.lives = 5; w.hp = 3; w.state = World3D.PLAYING;
                w.px = p[0] + (float) (di * Math.cos(an)); w.pz = p[2] + (float) (di * Math.sin(an)); w.py = p[1] - 2.2f + 4.5f * r.nextFloat();
                boolean free = true;
                for (int q = 0; q < 9 && free; q++) { float ox = q == 8 ? 0 : 0.35f * (float) Math.cos(q * 0.785), oz = q == 8 ? 0 : 0.35f * (float) Math.sin(q * 0.785); for (float h = 0.05f; h < 1.3f; h += 0.3f) if (in(w, w.px + ox, w.py + h, w.pz + oz)) free = false; }
                if (!free) continue;
                w.vy = -4f + 12f * r.nextFloat(); w.vx = w.vz = 0; w.onGround = false;
                tries++;
                float jx = 0, jy = 0; int run = 0; boolean jump = false;
                for (int f = 0; f < 80 && w.state == World3D.PLAYING && w.py > Math.max(-3f, p[1] - 4.5f); f++) {
                    if (f % 14 == 0) {                                                     // punta verso la piattaforma, o cambia idea
                        double t = r.nextDouble() < 0.75 ? Math.atan2(p[2] - w.pz, p[0] - w.px) + 0.9 * (r.nextDouble() - 0.5) : r.nextDouble() * 6.283;
                        jx = (float) Math.cos(t); jy = (float) Math.sin(t); jump = r.nextInt(4) == 0;
                    }
                    w.setInput(jx, jy, jump, false); w.update(1 / 60f); w.hp = 3; frames++;
                    boolean hit = false;
                    for (int q = 0; q < 8 && !hit; q++) { float ox = 0.15f * (float) Math.cos(q * 0.785), oz = 0.15f * (float) Math.sin(q * 0.785); if (in(w, w.px + ox, w.py + 0.55f, w.pz + oz) || in(w, w.px + ox, w.py + 0.95f, w.pz + oz)) hit = true; }
                    run = hit ? run + 1 : 0;
                    if (hit) deep++;
                    if (run == 4) { sunk++; String s = String.format("z %3.0f x %4.1f y %4.1f (piattaforma %.1f %.1f %.1f)", w.pz, w.px, w.py, p[0], p[1], p[2]); where.put(s, 1); }
                }
            }
            int n = 0;
            for (String s : where.keySet()) if (n++ < 12) System.out.println("     dentro: " + s);
            ok(sunk * 1000 <= tries * 2.2f, "livello " + id + ": " + tries + " salti attorno a " + at.size() + " piattaforme, corpo dentro la roccia " + sunk + " volte (" + deep + " fotogrammi su " + frames + ")");
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " falliti");
        if (bad > 0) System.exit(1);
    }
}
