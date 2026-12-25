import com.valeriodipaolo.platformgame.core.MemorySave;
import com.valeriodipaolo.platformgame.core3d.World3D;

/** Un tocco leggero di lato e poi via il dito: il robot non deve tornare indietro né voltarsi dalla parte opposta. */
public class CheckTap {
    /** La versione vecchia del livello 2: un prato piano e largo, dove si misura solo il comando. */
    static World3D old() { MemorySave m = new MemorySave(); m.set(World3D.oldKey(2)); return new World3D(m, 2); }

    public static void main(String[] a) {
        int bad = 0;
        for (int dir = -1; dir <= 1; dir += 2) for (float force : new float[] {0.2f, 0.5f, 1f}) for (int frames = 1; frames <= 20; frames++) {
            World3D w = old();
            for (int i = 0; i < 30; i++) { w.setInput(0, 0, false, false); w.update(1f / 60f); }
            float best = w.px, back = 0; boolean turned = false;
            for (int i = 0; i < 90; i++) {
                w.setInput(i < frames ? dir * force : 0, 0, false, false); w.update(1f / 60f);
                best = dir > 0 ? Math.max(best, w.px) : Math.min(best, w.px);
                back = Math.max(back, Math.abs(best - w.px));
                if (Math.sin(w.yaw) * dir < -0.05f) turned = true;
            }
            if (back > 0.03f || turned) { bad++; System.out.println("FALLITO tocco " + dir + " forza " + force + " per " + frames + " fotogrammi: indietro di " + back + (turned ? ", si volta" : "")); }
        }
        // e correndo dritto fuori centro, la calamita riporta in mezzo alla corsia
        World3D w = old(); w.px = 0.3f;
        for (int i = 0; i < 60; i++) { w.setInput(0, 1, false, false); w.update(1f / 60f); }
        if (Math.abs(w.px) > 0.08f) { bad++; System.out.println("FALLITO correndo dritto non si centra: x " + w.px); }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        if (bad > 0) System.exit(1);
    }
}
