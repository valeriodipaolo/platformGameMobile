package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.*;
import java.lang.reflect.Method;

/** Montagna 3D, spuntoni con le casse di fianco alla strada: le curve non li stirano, e la camera al suo posto normale non sta mai dentro la montagna. */
public class CheckSides {
    public static void main(String[] a) throws Exception {
        int bad = 0;
        for (int id : new int[] {80, 82, 84}) {
            World3D w = new World3D(new MemorySave(), id); Scene3D s = new Scene3D(); Method b = Scene3D.class.getDeclaredMethod("build", World3D.class), cv = Scene3D.class.getDeclaredMethod("clearView", World3D.class, float.class, float.class, float.class); b.setAccessible(true); cv.setAccessible(true); b.invoke(s, w);
            float worst = 0f; int n = 0, hid = 0; String where = ""; float[] o0 = new float[2], o1 = new float[2];
            for (float[] q : w.loose) {
                s.swing(q[5], q[6] - 0.5f, o0); s.swing(q[5], q[6] + 0.5f, o1); worst = Math.max(worst, Math.abs(o1[1] - o0[1]));
                for (float dx = -1.8f; dx < 2f; dx += 0.9f) for (float dz = -1.8f; dz < 2f; dz += 0.9f) {
                    float x = q[5] + dx, z = q[6] + dz, g = w.groundUnder(x, z, q[4] + 1f); if (!(g > q[4] - 1.5f)) continue;
                    float ax = Math.abs(x), cx = Math.signum(x) * (0.6f * Math.min(ax, 1.5f) + Math.max(0f, ax - 1.5f)), ez = z - 6.2f, sl = (s.turnAt(z + 2.5f) - s.turnAt(z - 2.5f)) / 5f; w.px = x; w.pz = z; w.py = g; n++;
                    if (!((Float) cv.invoke(s, w, cx + s.turnAt(z) + sl * (ez - z), g + 6f + s.bendAt(ez), ez) > 0f)) { hid++; if (hid < 4) where += String.format(" (%.1f %.1f %.1f)", x, g, z); }
                }
            }
            boolean ok = worst < 0.2f && hid == 0; if (!ok) bad++;
            System.out.println((ok ? "OK   " : "FALLITO ") + "livello " + (Levels.slot(id) + 1) + ": curve accanto alle casse, stiramento massimo " + Math.round(worst * 100) + "%; vista coperta in " + hid + " posti su " + n + where);
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); if (bad > 0) System.exit(1);
    }
}
