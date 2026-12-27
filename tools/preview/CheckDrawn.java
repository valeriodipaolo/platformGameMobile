import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

import java.util.*;

/**
 * Ogni pericolo deve essere disegnato dove colpisce. Per ogni rovo, getto, molla e nemico dei livelli 3D si disegna la scena da
 * vicino e si cerca un oggetto disegnato in quella casella alla quota del suo piano: se manca, il giocatore verrebbe colpito da
 * qualcosa che non vede (è successo con i rovi e le fiamme sui gradini, disegnati dentro la pietra).
 */
public class CheckDrawn implements Gfx3D {
    final List<float[]> at = new ArrayList<float[]>();
    @Override public void begin(float[] v, float[] p, float r, float g, float b, float s, float e, float m) { at.clear(); }
    @Override public void backdrop(Mesh m) {}
    @Override public void draw(Mesh m, float[] t, float r, float g, float b, float a, float em) {
        if (m == null || m.count == 0 || (m.blend && em < 0.85f)) return;   // solidi o luminosi (le bocche dei getti): ombre e aloni non bastano
        at.add(new float[] {t[12], t[13], t[14]});
    }
    @Override public void time(float t) {}
    @Override public void grade(float r, float g, float b) {}
    @Override public void bend(float[] h, float z0, float k) {}
    @Override public void lights(float[] l) {}
    @Override public void mood(float[] m) {}
    @Override public void end() {}
    @Override public void release(Mesh m) {}

    /** Qualcosa di disegnato entro 35 cm (in pianta) da (x, z) e non più basso di floor? */
    boolean seen(float x, float z, float floor) {
        for (float[] q : at) if (Math.abs(q[0] - x) < 0.35f && Math.abs(q[2] - z) < 0.35f && q[1] > floor - 0.12f) return true;
        return false;
    }

    public static void main(String[] a) {
        int bad = 0, n = 0;
        for (int id : Levels.ORDER) {
            if (Levels.mini(id)) continue;      // i minigiochi li prova CheckMini
            if (!Levels3N.has(id)) continue;
            World3D w = new World3D(new MemorySave(), id);
            Scene3D sc = new Scene3D();
            CheckDrawn g = new CheckDrawn();
            List<float[]> want = new ArrayList<float[]>();             // x, z, tipo
            for (float[] t : w.thorns) want.add(new float[] {t[0], t[1], 0});
            for (float[] j : w.jets) want.add(new float[] {j[0], j[1], 1});
            for (float[] s : w.springs) want.add(new float[] {s[0], s[1], 2});
            Collections.sort(want, (p, q) -> Float.compare(p[1], q[1]));
            float last = -99;
            for (float[] q : want) {
                int h = w.cell((int) Math.floor(q[0] + w.W / 2f), (int) Math.floor(q[1]));
                if (h == World3D.PIT || h >= 90) continue;
                if (q[1] - last > 6f) {                                // ci si mette pochi metri prima e si disegna
                    last = q[1];
                    w.pz = Math.max(2f, q[1] - 4f); w.px = 0; w.py = Math.max(0, w.topAt(0, w.pz));
                    for (int i = 0; i < 3; i++) sc.render(w, g, 2.2f);
                }
                n++;
                if (!g.seen(q[0], q[1], h)) { bad++; System.out.println("FALLITO livello " + id + ": " + new String[] {"rovo", "getto", "molla"}[(int) q[2]] + " invisibile a x " + q[0] + " z " + q[1] + " (piano " + h + ")"); }
            }
        }
        // i tronchi: finché rotolano hanno terreno sotto
        for (int id : Levels.ORDER) {
            if (Levels.mini(id)) continue;      // i minigiochi li prova CheckMini
            if (!Levels.is3D(id)) continue;
            World3D w = new World3D(new MemorySave(), id);
            for (float[] l : w.logs) for (float t = 0; t < l[1]; t += 0.02f) {
                float[] p = World3D.logPose(l, t - l[2] + l[1]);
                if (p[4] < 0.5f || p[0] < -w.W / 2f || p[0] > w.W / 2f) continue;
                n++;
                if (w.cell((int) Math.floor(p[0] - 0.1f + w.W / 2f), (int) Math.floor(l[0])) == World3D.PIT) { bad++; System.out.println("FALLITO livello " + id + ": tronco sul vuoto a z " + l[0] + " x " + p[0]); break; }
            }
        }
        System.out.println(bad == 0 ? "TUTTO OK (" + n + " pericoli controllati)" : bad + " FALLITI su " + n);
        if (bad > 0) System.exit(1);
    }
}
