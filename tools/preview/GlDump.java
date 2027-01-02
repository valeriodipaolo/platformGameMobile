import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

import java.io.*;
import java.util.IdentityHashMap;

/**
 * Strumento da PC: registra tutto quello che la scena 3D disegna in un fotogramma (mesh, matrici, colori) in un file, insieme agli
 * shader del telefono; tools/glreplay.py lo ridisegna con OpenGL ES vero (Mesa), così l'anteprima è identica al telefono.
 * Uso: GlDump outFile livello z [x] [personaggio]
 */
public class GlDump implements Gfx3D {
    private final DataOutputStream out;
    private final IdentityHashMap<Mesh, Integer> ids = new IdentityHashMap<Mesh, Integer>();

    private final IdentityHashMap<Mesh, Integer> vers = new IdentityHashMap<Mesh, Integer>();
    private int nextId;

    GlDump(DataOutputStream out) { this.out = out; }

    static void str(DataOutputStream o, String s) throws IOException {
        byte[] b = s.getBytes("UTF-8");
        o.writeInt(b.length);
        o.write(b);
    }

    private int mesh(Mesh m) {
        Integer id = ids.get(m);
        if (id != null && !(m.dynamic && m.version != vers.get(m))) return id;      // mesh che cambiano (stoffe, fuoco): si registrano di nuovo
        id = nextId++;
        vers.put(m, m.version);
        ids.put(m, id);
        try {
            out.writeByte(1);
            out.writeInt(id);
            out.writeInt(m.drawCount());
            str(out, m.tex < 0 ? "" : Img.NAMES[m.tex]);
            out.writeByte((m.blend ? (m.overlay ? 2 : 1) : 0) | (m.noBend ? 4 : 0) | (m.peek ? 8 : 0));
            out.writeByte(m.cutout ? 1 : 0);
            out.writeByte(m.fog ? Math.max(1, Math.round(m.fogK * 100)) : 0);   // nebbia: 0 = no, altrimenti percentuale
            out.writeByte(m.castShadow ? 1 : 0);
            out.writeFloat(m.snow);
            out.writeFloat(m.cx); out.writeFloat(m.cy); out.writeFloat(m.cz); out.writeFloat(m.radius);
            out.writeFloat(m.spec);
            out.writeFloat(m.shine);
            int n = m.v == null ? 0 : Math.min(m.v.length, m.drawCount() * Mesh.STRIDE);
            out.writeInt(n);
            for (int i = 0; i < n; i++) out.writeFloat(m.v[i]);
        } catch (IOException e) { throw new RuntimeException(e); }
        return id;
    }

    private void floats(float[] a) throws IOException { for (int i = 0; i < 16; i++) out.writeFloat(a[i]); }

    /** Camera ravvicinata facoltativa (-Dcam=ex,ey,ez,tx,ty,tz): per guardare da vicino un nemico o un oggetto. */
    /** Prova del programma ridotto: solo le superfici piene, con lo shader ridotto (true) o con quello completo (ref): le due immagini devono coincidere. */
    static final String ONLY_SOLID = System.getProperty("solid");
    static float[] CAM;
    static Scene3D SCENE;          // per alzare la camera ravvicinata sui dossi del terreno, come tutto il resto

    private float[] VIEW;
    @Override public void begin(float[] view, float[] proj, float fr, float fg, float fb, float fs, float fe, float fm) {
        if (CAM != null) {
            view = new float[16]; proj = new float[16];
            float be = SCENE != null ? SCENE.bendAt(CAM[2]) : 0f, bt = SCENE != null ? SCENE.bendAt(CAM[5]) : 0f;
            float te = SCENE != null ? SCENE.turnAt(CAM[2]) : 0f, tt = SCENE != null ? SCENE.turnAt(CAM[5]) : 0f;      // nelle coordinate del livello, senza curve e dossi
            Mat4.lookAt(view, CAM[0] + te, CAM[1] + be, CAM[2], CAM[3] + tt, CAM[4] + bt, CAM[5]);
            Mat4.perspective(proj, 28f, 1280f / 576f, 0.1f, 400f);
        }
        try { out.writeByte(2); floats(view); floats(proj); out.writeFloat(fr); out.writeFloat(fg); out.writeFloat(fb); out.writeFloat(fs); out.writeFloat(fe); out.writeFloat(fm);
              float[] l = new float[16]; GlShaders.lightMatrix(view, l); floats(l); VIEW = view.clone(); }
        catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void backdrop(Mesh m) {
        if (ONLY_SOLID != null) return;
        int id = mesh(m);
        try { out.writeByte(3); out.writeInt(id); } catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void draw(Mesh m, float[] model, float r, float g, float b, float a, float em) {
        if (ONLY_SOLID != null && !(ONLY_SOLID.startsWith("cloud") ? GlShaders.isCloud(m) : GlShaders.isSolid(m))) return;      // true o cloud = programma ridotto come sul telefono; full o cloudfull = le stesse mesh col completo
        if (m == null || m.count == 0) return;
        int id = mesh(m);
        if (m.noBend && (m.lift != 0f || m.slide != 0f)) { model = model.clone(); model[13] += m.lift; model[12] += m.slide; model[14] += m.slideZ; }   // anteprima: il robot alzato sui dossi (anche nell'ombra)
        try { out.writeByte(4); out.writeInt(id); floats(model); out.writeFloat(r); out.writeFloat(g); out.writeFloat(b); out.writeFloat(a); out.writeFloat(em); }
        catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void time(float t) { try { out.writeByte(5); out.writeFloat(t); } catch (IOException e) { throw new RuntimeException(e); } }

    @Override public void grade(float r, float g, float b) {
        try { out.writeByte(6); out.writeFloat(r); out.writeFloat(g); out.writeFloat(b); } catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void bend(float[] h, float z0, float k) {
        try { out.writeByte(10); out.writeFloat(z0); out.writeFloat(k); for (int i = 0; i < 257; i++) out.writeFloat(i < h.length ? h[i] : 0f);
              float[] v = VIEW, l = new float[16]; float ez = -(v[8] * v[12] + v[9] * v[13] + v[10] * v[14]); int q = Math.max(0, Math.min(127, Math.round((ez - z0) * k)));
              GlShaders.lightMatrix(v, l, h[128 + q], h[q]); floats(l); } catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void mood(float[] m) {
        try { out.writeByte(12); for (int i = 0; i < MOOD; i++) out.writeFloat(m[i]); } catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void lights(float[] l) {
        try { out.writeByte(11); for (int i = 0; i < 16; i++) out.writeFloat(l[i]); } catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void release(Mesh m) {}
    @Override public void end() { try { out.writeByte(7); } catch (IOException e) { throw new RuntimeException(e); } }

    public static void main(String[] a) throws Exception {
        int id = Integer.parseInt(a[1]);
        float z = Float.parseFloat(a[2]), x = a.length > 3 ? Float.parseFloat(a[3]) : 0f;

        com.valeriodipaolo.platformgame.core.Skin.hero = Integer.getInteger("skin", 0);
        String cam = System.getProperty("cam");
        if (cam != null) { String[] p = cam.split(","); CAM = new float[6]; for (int i = 0; i < 6; i++) CAM[i] = Float.parseFloat(p[i]); }
        World3D w = new World3D(new MemorySave(), id);
        Scene3D sc = new Scene3D(); Scene3D.camPreset = Integer.getInteger("preset", 3);
        SCENE = sc;
        w.px = x; w.pz = z; w.py = Math.max(0, w.topAt(x, z)) + 0.01f; if (System.getProperty("py") != null) w.py = Float.parseFloat(System.getProperty("py"));
        if (w.sky != null && System.getProperty("fy") != null) { float fy = Float.parseFloat(System.getProperty("fy")); float fs = Float.parseFloat(System.getProperty("fsec", "1")); w.sky.x = x; w.sky.z = z; w.sky.y = fy + fs * 19f; for (float t = 0; t < fs; t += 1 / 60f) { w.sky.invuln = 0.02f; w.sky.step(1 / 60f, 0, 0, false, false); w.sky.x = x; w.sky.z = z; } w.sky.invuln = 0; }
        int upd = Integer.getInteger("upd", 40);
        com.valeriodipaolo.platformgame.core.Debug.on = Boolean.getBoolean("debug");
        if (System.getProperty("firez") != null) w.fireZ = Float.parseFloat(System.getProperty("firez"));
        float fw = Float.parseFloat(System.getProperty("fwd", "0.6"));
        if (System.getProperty("snap") != null) for (Span q : w.spans) { q.t0 = 0f; q.snap = Float.parseFloat(System.getProperty("snap")); }      // ponti che crollano a quell'istante
        String script = System.getProperty("script");              // comandi a tratti: da-a:x,y,salto,giravolta;... (fotogrammi; salto e giravolta 1 = premuti un fotogramma sì e otto no)
        for (int i = 0; i < upd; i++) {
            if (script == null) w.setInput(0, i > 25 ? fw : 0f, false, false);
            else {
                float jx = 0, jy = 0; boolean j = false, sp = false;
                for (String q : script.split(";")) { String[] h = q.split(":"), t = h[0].split("-"), v = h[1].split(","); if (i < Integer.parseInt(t[0]) || i >= Integer.parseInt(t[1])) continue; jx = Float.parseFloat(v[0]); jy = Float.parseFloat(v[1]); j = v[2].equals("1") && i % 40 < 20; sp = v[3].equals("1") && i % 90 < 80; }
                w.setInput(jx, jy, j, sp);
            }
            w.hp = 99; w.update(1f / 60f);
        }
        // anteprima dell'effetto di un colpo: -Dfx=tipo:età:distanza (0 dall'alto, 1 giravolta) davanti al robot
        int fxl = Integer.getInteger("fxl", 2);
        com.valeriodipaolo.platformgame.core.Fx.jump = com.valeriodipaolo.platformgame.core.Fx.spin = com.valeriodipaolo.platformgame.core.Fx.pick = com.valeriodipaolo.platformgame.core.Fx.hurt = com.valeriodipaolo.platformgame.core.Fx.dud = fxl;
        String fxp = System.getProperty("fx");
        if (fxp != null) {
            String[] f = fxp.split(":");
            float d = f.length > 2 ? Float.parseFloat(f[2]) : 1.5f;
            int kind = Integer.parseInt(f[0]);
            boolean top = f.length > 3 && f[3].equals("top");          // colpo a vuoto sopra la cassa: all'altezza dei piedi
            w.hits.add(new float[] {w.px, top ? w.py + 0.02f : w.py + (kind == 1 ? 0.7f : 0.9f), w.pz + d, Float.parseFloat(f[1]), kind, w.py, 0.7f, 0.7f});
        }
        if (System.getProperty("hurt") != null) { w.hurtT = Float.parseFloat(System.getProperty("hurt")); w.vz = -4f; }   // robot colpito da tanto
        if (Boolean.getBoolean("clean")) {                         // primo piano del protagonista: via gemme, nemici e casse intorno
            w.gemsList.clear(); w.enemies.clear();
            if (w.crate != null) java.util.Arrays.fill(w.crate, false);
        }
        if (System.getProperty("open") != null) w.gateOpen = 1f;
        if (System.getProperty("hcam") != null) {                  // inquadra da vicino il protagonista: angolo, distanza, altezza
            String[] f = System.getProperty("hcam").split(",");
            float an = Float.parseFloat(f[0]), dd = Float.parseFloat(f[1]), hh = Float.parseFloat(f[2]);
            float th = f.length > 3 ? Float.parseFloat(f[3]) : 0.62f;          // quarto valore facoltativo: altezza del punto guardato
            CAM = new float[] {w.px + dd * (float) Math.sin(an), w.py + hh, w.pz + dd * (float) Math.cos(an), w.px, w.py + th, w.pz};
        }
        if (System.getProperty("fcam") != null) {                  // camera libera: occhio x,y,z e punto guardato x,y,z
            String[] f = System.getProperty("fcam").split(",");
            CAM = new float[6];
            for (int i = 0; i < 6; i++) CAM[i] = Float.parseFloat(f[i]);
        }
        if (System.getProperty("focus") != null) {                 // inquadra da vicino il primo nemico con quell'aspetto
            int sk = Integer.getInteger("focus");
            for (Enemy3 e : w.enemies) if (e.skin == sk) { float h = e.y + 0.3f; CAM = new float[] {e.x + 1.1f, h + 0.5f, e.z - 2.0f, e.x, h, e.z}; break; }
        }
        if (System.getProperty("foe") != null) {                   // tipo:aspetto[:distanza] = inquadra, dove si trova adesso, il nemico di quel tipo più vicino
            String[] f = System.getProperty("foe").split(":"); int ty = Integer.parseInt(f[0]), sk = Integer.parseInt(f[1]); float dd = f.length > 2 ? Float.parseFloat(f[2]) : 1f, bd = 1e9f;
            for (Enemy3 e : w.enemies) if (e.type == ty && e.skin == sk && Math.abs(e.z - w.pz) < bd) { bd = Math.abs(e.z - w.pz); CAM = new float[] {e.x + 1.3f * dd, e.y + 0.45f + 0.75f * dd, e.z - 2.0f * dd, e.x, e.y + 0.45f, e.z}; }
        }
        if (System.getProperty("preach") != null) for (Enemy3 e : w.enemies) if (e.type == Enemy3.PLANT) { e.mode = 2; e.t = Float.parseFloat(System.getProperty("pt", "0.15")); e.reach = Float.parseFloat(System.getProperty("preach")); e.yaw = -1.2f; }
        if (System.getProperty("ftype") != null) {                 // inquadra il k-esimo nemico di quel tipo (fd: distanza)
            int ty = Integer.getInteger("ftype"), k = Integer.getInteger("fidx", 0);
            float fd = Float.parseFloat(System.getProperty("fd", "1"));
            for (Enemy3 e : w.enemies) if (e.type == ty && !e.dead && k-- == 0) { float h = e.y + 0.3f; { float sd = Float.parseFloat(System.getProperty("fside", "0")); CAM = new float[] {e.x + (1.1f + 1.4f * sd) * fd, h + 0.5f * fd, e.z - 2.0f * (1f - sd) * fd, e.x, h, e.z}; } break; }
        }
        if (System.getProperty("foes") != null) for (Enemy3 e : w.enemies) System.out.println("nemico " + e.type + " " + e.x + " " + e.y + " " + e.z + " modo " + e.mode);
        DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[0]), 1 << 20));
        o.writeInt(0x474C4431);
        str(o, GlShaders.VERTEX);
        str(o, "true".equals(ONLY_SOLID) ? GlShaders.solid(GlShaders.FRAGMENT_NM) : "cloud".equals(ONLY_SOLID) ? GlShaders.cloud(GlShaders.FRAGMENT_NM) : GlShaders.FRAGMENT_NM);
        for (String sh : new String[] {GlShaders.SHADOW_VERTEX, GlShaders.SHADOW_FRAGMENT, GlShaders.POST_VERTEX, GlShaders.BRIGHT_FRAGMENT, GlShaders.BLUR_FRAGMENT, GlShaders.COMPOSITE_FRAGMENT}) str(o, sh);
        o.writeInt(GlShaders.SHADOW_SIZE);
        o.writeFloat(GlShaders.SHADOW_RADIUS);
        o.writeFloat(Gfx3D.LX); o.writeFloat(Gfx3D.LY); o.writeFloat(Gfx3D.LZ);
        GlDump d = new GlDump(o);
        if (Boolean.getBoolean("rehearse")) for (float at = 0f; at < 1f; ) at = sc.rehearse(w, d, 1280f / 576f, at);      // come sul telefono
        sc.render(w, d, 1280f / 576f);       // un primo giro prepara le mesh (alcune nascono al primo disegno)
        for (int i = Integer.getInteger("warm", 0); i > 0; i--) sc.render(w, d, 1280f / 576f);   // la camera si assesta (si scarta)
        o.writeByte(9);                      // 9 = da qui inizia il fotogramma da mostrare
        sc.render(w, d, 1280f / 576f);
        o.writeByte(0);
        o.close();
    }
}
