import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

/**
 * Ogni livello 3D si deve disegnare davvero: si costruisce la scena come sul telefono e se ne disegnano alcuni fotogrammi in più punti,
 * con un disegnatore finto che pretende dati della misura che il telefono copia (un array corto là è un'uscita dal gioco).
 */
public class CheckFrame implements Gfx3D {
    int draws, bad;
    static void need(boolean ok, String what) { if (!ok) throw new IllegalStateException(what); }
    @Override public void begin(float[] v, float[] p, float r, float g, float b, float s, float e, float m) { need(v.length >= 16 && p.length >= 16, "matrici corte"); }
    @Override public void backdrop(Mesh m) { need(m != null, "fondale mancante"); }
    @Override public void draw(Mesh m, float[] model, float r, float g, float b, float a, float em) {
        if (m == null || m.count == 0) return;
        draws++;
        need(model.length >= 16, "matrice corta");
        if (Float.isNaN(model[12] + model[13] + model[14] + model[0] + r + g + b + a)) bad++;
    }
    @Override public void time(float t) {}
    @Override public void grade(float r, float g, float b) {}
    @Override public void bend(float[] t, float z0, float k) { need(t.length >= 256, "tabella dei dossi corta"); }
    @Override public void lights(float[] l) { need(l.length >= LIGHTS * 4, "luci corte"); }
    @Override public void mood(float[] m) { need(m.length >= MOOD, "atmosfera corta: " + m.length + " numeri su " + MOOD); }
    @Override public void end() {}
    @Override public void release(Mesh m) {}

    public static void main(String[] a) {
        int fails = 0;
        for (int id : Levels.ORDER) {
            if (Levels.mini(id)) continue;      // i minigiochi li prova CheckMini
            if (a.length > 0 && Integer.parseInt(a[0]) != id) continue;
            if (!Levels.is3D(id)) continue;
            try {
                World3D w = new World3D(new MemorySave(), id);
                Scene3D sc = new Scene3D();
                CheckFrame g = new CheckFrame();
                for (float at = 0f; at < 1f; ) at = sc.rehearse(w, g, 2.2f, at);
                float[] zs = w.sky != null ? new float[] {0f} : new float[] {-1f, w.length * 0.35f, w.length * 0.7f};
                for (float z : zs) {
                    if (z > 0f) { w.pz = z; w.px = 0f; w.py = Math.max(0f, w.topAt(0f, z)) + 0.5f; }
                    for (int i = 0; i < (w.sky != null ? 300 : 40); i++) { w.setInput(0f, 0.4f, false, false); w.hp = 99; w.lives = 9; w.update(1f / 60f); if (i % 20 == 0) sc.render(w, g, 2.2f); }
                }
                need(g.draws > 100, "disegna solo " + g.draws + " pezzi");
                need(g.bad == 0, g.bad + " pezzi con posizione non valida");
            } catch (Throwable t) { fails++; System.out.println("FALLITO " + Levels.title(id) + " (" + id + "): " + t); if (a.length > 0) t.printStackTrace(System.out); }
        }
        System.out.println(fails == 0 ? "TUTTO OK" : fails + " FALLITI");
        System.exit(fails == 0 ? 0 : 1);
    }
}
