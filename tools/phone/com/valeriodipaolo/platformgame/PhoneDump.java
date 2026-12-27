package com.valeriodipaolo.platformgame;
import android.opengl.GLES20;
import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

/**
 * Fa girare sul PC il vero GlRenderer dell'app (non una sua copia, come fa GlDump): le chiamate OpenGL finiscono in un file che tools/phone_replay.py esegue.
 * Uso: PhoneDump file livello z x larghezza altezza comandi fotogramma...   (comandi: da-a:x,y;... ; fotogrammi da fotografare)
 */
public class PhoneDump {
    public static void main(String[] a) throws Exception {
        int id = Integer.parseInt(a[1]), W = Integer.parseInt(a[4]), H = Integer.parseInt(a[5]); String[] script = a[6].split(";");
        int[] shot = new int[a.length - 7]; for (int i = 0; i < shot.length; i++) shot[i] = Integer.parseInt(a[7 + i]);
        GLES20.open(a[0], W, H);
        World3D w = new World3D(new MemorySave(), id); Level3DView v = new Level3DView(); GlRenderer r = new GlRenderer(w, v);
        w.px = Float.parseFloat(a[3]); w.pz = Float.parseFloat(a[2]); w.py = Math.max(0, w.topAt(w.px, w.pz)) + 0.01f;
        r.onSurfaceCreated(null, null); r.onSurfaceChanged(null, W, H);
        while (w.loading < 1f) r.onDrawFrame(null);                      // la prova generale, come durante il caricamento
        int[] n = {0};
        v.go = () -> { float x = 0, y = 0; for (String s : script) { String[] q = s.split(":"); if (q.length < 2) continue; String[] t = q[0].split("-"), c = q[1].split(","); if (n[0] >= Integer.parseInt(t[0]) && n[0] < Integer.parseInt(t[1])) { x = Float.parseFloat(c[0]); y = Float.parseFloat(c[1]); } }
            w.hp = 3; w.setInput(x, y, false, false); w.update(1 / 60f); };
        for (int i = 0, last = shot[shot.length - 1]; i <= last; i++) {
            n[0] = i; boolean rec = false; for (int s : shot) if (s == i) rec = true;
            GLES20.rec = rec; if (rec) GLES20.op("frame"); r.onDrawFrame(null); if (rec) GLES20.op("shot"); GLES20.rec = false;
        }
        GLES20.close();
        System.out.printf("robot %.2f %.2f %.2f%n", w.px, w.py, w.pz);
    }
}
