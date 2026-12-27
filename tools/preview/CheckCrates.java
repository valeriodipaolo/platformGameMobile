import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;
import java.util.*;

/**
 * L'estate con le casse, 3D: un robot di prova attraversa ogni stanza di cassa in cassa come farebbe una persona (stacca presto o tardi, mira un po' storto,
 * aggiusta in aria); poi cade apposta a metà e guarda se la stanza torna intera; infine controlla gemme, nemici, e che nessuna gemma stia dentro una cassa.
 */
public class CheckCrates {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }
    static int count(World3D w) { int n = 0; for (int k = 0; k < w.crate.length; k++) n += w.crateCount(k); return n; }

    /** Percorre la stanza r; restituisce null se arriva di là, altrimenti cosa è successo. */
    static final Set<String> taken = new HashSet<String>();
    static String key(float[] g) { return g[0] + " " + g[1] + " " + g[2]; }
    static String cross(int id, float[] r, float side, float off, boolean second) {
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear();
        int m = (r.length - 1) / 3, z0 = (int) r[2]; boolean hold = r[0] == 1;
        while (w.cell(2, z0) != 0 || w.crate[z0 * w.W + 2]) z0--;                                  // l'ultima riga di terra prima della stanza
        int z1 = (int) r[2 + 3 * (m - 1)] + 1; while (w.cell(2, z1) == World3D.PIT || w.crate[z1 * w.W + 2]) z1++;
        float bank = w.cell(2, z1);
        w.px = 0; w.pz = z0 - 3f; w.py = 0; int k = 0; boolean press = false, jumped = false; int age = 0, dbl = 0; float top = 0;
        StringBuilder b = new StringBuilder(); List<float[]> all = new ArrayList<float[]>(w.gemsList);
        for (int i = 0; i < 2400; i++) {
            if (w.gemsList.size() < all.size()) { for (float[] g : all) if (!w.gemsList.contains(g)) taken.add(key(g)); all = new ArrayList<float[]>(w.gemsList); }
            float tx = k < m ? r[1 + 3 * k] + side : 0, tz = k < m ? r[2 + 3 * k] + off * 0.5f : z1 + 1.2f, ty = k < m ? r[3 + 3 * k] : bank;
            float dx = tx - w.px, dz = tz - w.pz, d = (float) Math.hypot(dx, dz);
            boolean J = false; float jx, jz;
            if (w.onGround && !jumped && k == 0 && w.pz < z0 + 1) { jx = Math.max(-1, Math.min(1, dx)); jz = 1; if (w.pz > z0 + 1 - 0.2f - 0.5f * off) { J = true; jumped = true; age = 0; } }
            else {
                float g = Math.min(1f, d / 0.8f); jx = d < 0.1f ? 0 : dx / d * g; jz = d < 0.1f ? 0 : dz / d * g; age++;
                J = hold && jumped || jumped && k == 0 && age < 30;
                if (w.onGround) { J = !press; age = 0; jx = d < 0.1f ? 0 : dx / d; jz = d < 0.1f ? 0 : dz / d; }          // sulla rinforzata: si riparte
                else if (w.vy < -0.5f && dbl == 0 && second && 7f * (float) ((w.vy + Math.sqrt(Math.max(0, w.vy * w.vy + 90f * (w.py - ty)))) / 45f) < d - 0.7f) { J = !press; if (J) dbl = 1; }        // corto: doppio salto
            }
            if (log && i % 4 == 0) System.out.println(String.format("%d k%d px %.2f pz %.2f py %.2f vy %.1f J%b meta %.1f %.1f %.1f", i, k, w.px, w.pz, w.py, w.vy, J, tx, tz, ty));
            float v0 = w.vy; press = J; w.setInput(jx, jz, J, false); w.update(1 / 60f);
            if (w.state != World3D.PLAYING) return b + " caduto a z " + Math.round(w.pz) + " verso " + k;
            if (w.pz > z1 + 0.2f && w.onGround) return k >= m - 1 ? null : b + " a terra dopo " + k;
            if (v0 <= 0 && w.vy > 5f && dbl != 1 || w.onGround && k > 0 || w.onGround && k == 0 && jumped && age > 5) {        // toccata una cassa
                for (int t = m - 1; t >= k; t--) if (Math.hypot(w.px - r[1 + 3 * t], w.pz - r[2 + 3 * t]) < 1.9f) { k = t + 1; b.append(" " + t); dbl = 0; break; }
            }
            if (dbl == 1) dbl = 2; if (w.onGround) dbl = 0;
            if (w.vy > 9f && v0 <= 0) dbl = dbl == 2 && !w.onGround ? 2 : 0;
        }
        return b + " fermo a z " + w.pz;
    }

    /**
     * Quanto è facile una stanza: qui il robot gioca come chi la vede per la prima volta. A ogni rimbalzo sceglie dove andare sbagliando di quasi una casella,
     * dà al comando una spinta giusta solo a occhio (fino a un quarto in più o in meno) e la tiene fino all'atterraggio, senza aggiustare in volo; se si accorge
     * di essere corto il doppio salto gli viene una volta su due. Percentuale di traversate riuscite su cento.
     */
    static int ease(int id, float[] r) { int ok = 0; for (int n = 0; n < 100; n++) if (novice(id, r, new Random(n * 31L + id))) ok++; return ok; }

    static boolean novice(int id, float[] r, Random q) {
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); int m = (r.length - 1) / 3, z0 = (int) r[2];
        while (w.cell(2, z0) != 0 || w.crate[z0 * w.W + 2]) z0--;
        int z1 = (int) r[2 + 3 * (m - 1)] + 1; while (w.cell(2, z1) == World3D.PIT || w.crate[z1 * w.W + 2]) z1++;
        w.px = 0; w.pz = z0 - 1.8f; w.py = 0; w.setInput(0, 0, false, false); for (int i = 0; i < 12; i++) w.update(1 / 60f);
        float jx = 0, jz = 0; int hold = 0; boolean air = false, saved = false, was = false; float tz = 0, ty = 0;
        for (int i = 0; i < 1500; i++) {
            boolean J = false;
            if (!air && w.onGround || w.vy > 9f && !was || w.onGround && i > 30) {                          // si parte, o si è appena rimbalzato: si decide il prossimo salto
                if (w.pz > z1 && w.onGround) return true;
                if (!air && w.pz < z0 + 0.1f + 0.5f * q.nextFloat()) { w.setInput(0, 1, false, false); w.update(1 / 60f); continue; }
                float tx = 0; tz = z1 + 1f; ty = 0;
                for (int t = 0; t < m; t++) if (r[2 + 3 * t] > w.pz + 1.6f) { tx = r[1 + 3 * t]; tz = r[2 + 3 * t]; ty = r[3 + 3 * t]; break; }
                tx += (q.nextFloat() * 2 - 1) * 0.8f; float dz = tz + (q.nextFloat() * 2 - 1) * 0.8f - w.pz, dx = tx - w.px, d = (float) Math.hypot(dx, dz);
                boolean longer = d > 3.3f || ty > w.py + 0.5f; hold = longer ? 60 : 0; float push = Math.min(1f, d / (longer ? 4.8f : 3.6f) * (0.75f + 0.5f * q.nextFloat()));
                jx = dx / d * push; jz = dz / d * push; J = w.onGround; saved = q.nextBoolean(); air = true;
            } else if (hold-- > 0) J = true;
            if (air && saved && w.vy < -2f) { float left = (float) ((w.vy + Math.sqrt(Math.max(0, w.vy * w.vy + 90f * (w.py - ty)))) / 45f); if (w.pz + left * jz * 7f < tz - 1.3f) { if (was) J = false; else { J = true; saved = false; hold = 0; } } }
            was = w.vy > 9f && !w.onGround; boolean press = J; w.setInput(jx, jz, press, false); w.update(1 / 60f);
            if (w.state != World3D.PLAYING) return false;
        }
        return false;
    }
    /** Le casse sospese lungo i sentieri: si parte da terra (primo punto), si rimbalza su ognuna e si torna a terra (ultimo punto). */
    static boolean trail(int id, float... at) {
        World3D w = new World3D(new MemorySave(), id); w.enemies.clear(); int k = 1, m = at.length / 2;
        w.px = at[0]; w.pz = at[1]; w.py = 0; for (int i = 0; i < 10; i++) { w.setInput(0, 0, false, false); w.update(1 / 60f); }
        for (int i = 0; i < 600; i++) {
            float dx = at[2 * k] - w.px, dz = at[2 * k + 1] - w.pz, d = (float) Math.hypot(dx, dz), g = Math.min(1f, d / 0.8f), v = w.vy;
            w.setInput(d < 0.1f ? 0 : dx / d * g, d < 0.1f ? 0 : dz / d * g, k == 1, false); w.update(1 / 60f);
            if (w.state != World3D.PLAYING) return false;
            if (k < m - 1 && v < -2f && w.vy > 5f) k++;
            if (k == m - 1 && w.onGround && Math.abs(at[2 * k + 1] - w.pz) < 1f) return true;
        }
        return false;
    }
    static final float[][] TRAILS = {{4, 0, 24, 0, 28, 0, 31, 0, 35}, {4, 0, 157.5f, -2, 161, 0, 165}, {4, 0, 159.5f, 2, 163, 0, 166.5f}, {4, -1, 228, 2, 231, 2, 235, 1, 239},
            {16, -1, 248, 1, 251, 1, 254, 1, 257.5f}, {16, 1, 259, -1, 262, -1, 265, -1, 268.5f}};
    static boolean log;
    public static void main(String[] a) {
        for (float[] t : TRAILS) ok(trail((int) t[0], Arrays.copyOfRange(t, 1, t.length)), "livello " + (int) t[0] + ": le casse sospese lungo il sentiero a z " + t[2]);
        for (int id : a.length > 0 ? new int[] {Integer.parseInt(a[0])} : new int[] {2, 14, 57, 58, 4, 16, 26}) {
            World3D w = new World3D(new MemorySave(), id); int total = count(w), foes = w.enemies.size();
            ok(total >= 60 && w.gemTotal >= 100, "livello " + id + ": " + total + " casse, " + w.gemTotal + " gemme, " + foes + " nemici, lungo " + w.length);
            int worst = 100, sum = 0, rooms = 0;
            for (float[] r : w.crateRoutes) {
                int n = 0, good = 0; String why = "";
                for (float side : new float[] {-0.4f, 0f, 0.4f}) for (float off : new float[] {-0.6f, 0f, 0.6f}) { String s = cross(id, r, side, off, true); n++; if (s == null) good++; else why = " [mira " + side + ", " + off + ":" + s + "]"; }
                int e = ease(id, r); worst = Math.min(worst, e); sum += e; rooms++;
                ok(good >= n * 0.75f && e >= (id == 58 ? 85 : 95), "livello " + id + ": stanza alla riga " + (int) r[2] + (r[0] == 1 ? " (tenendo premuto)" : "") + " attraversata " + good + " volte su " + n + ", giocando male " + e + "%" + why);
            }
            System.out.println("     livello " + id + ": " + rooms + " percorsi sul vuoto, facilità media " + (rooms == 0 ? 100 : sum / rooms) + "%, il più difficile " + worst + "%");
            // cade a metà della prima stanza: le casse tornano, il conto delle gemme anche
            for (float[] r : w.crateRoutes) {
                World3D g = new World3D(new MemorySave(), id); g.enemies.clear(); g.gemsList.clear(); int z0 = (int) r[2]; while (g.cell(2, z0) != 0 || g.crate[z0 * g.W + 2]) z0--;
                g.px = r[1]; g.pz = z0 - 2.5f; g.py = 0; int n0 = count(g), least = n0; boolean fell = false; float z = 0;
                for (int i = 0; i < 1500; i++) { boolean go = !fell && g.pz < r[2] - 0.2f; if (g.state != World3D.PLAYING) fell = true; g.setInput(!fell && least < n0 ? 1f : 0, go ? 1 : 0, !fell && g.pz > z0 + 0.6f && g.pz < z0 + 2f, false); g.update(1 / 60f); least = Math.min(least, count(g)); if (fell && g.state == World3D.PLAYING && g.onGround) break; }
                ok(fell && least < n0 && count(g) == n0 && g.gems == 0, "livello " + id + ": caduto nella stanza alla riga " + (int) r[2] + ", le casse tornano (" + n0 + ", " + least + ", " + count(g) + "; gemme " + g.gems + "), si riparte da " + Math.round(g.pz));
            }
            StringBuilder un = new StringBuilder(); int air = 0, got = 0;      // le gemme sospese nelle stanze: le prende chi passa di cassa in cassa
            for (float[] g : w.gemsList) for (float[] r : w.crateRoutes) if (g[2] > r[2] - 4f && g[2] < r[r.length - 2] + 2f) { air++; if (taken.contains(key(g))) got++; else un.append(String.format(" (%.1f %.1f %.1f)", g[0], g[1], g[2])); break; }
            ok(got >= air * 0.8f, "livello " + id + ": gemme delle stanze prese passando " + got + " su " + air + un);
            int in = 0; for (float[] g : w.gemsList) { int x = (int) Math.floor(g[0] + w.HALF), z = (int) Math.floor(g[2]); if (x >= 0 && x < w.W && z >= 0 && z < w.length && w.crate[z * w.W + x]) { int k = z * w.W + x; if (g[1] > w.crateBase(k) - 0.2f && g[1] < w.crateBase(k) + w.crateCount(k) + 0.3f) { in++; System.out.println("     gemma nella cassa " + Arrays.toString(g)); } } }
            ok(in == 0, "livello " + id + ": nessuna gemma dentro le casse");
            // le gemme sopra le casse insegnano il salto: solo nel livello 2 (id 2). Altrove la cassa ha già la sua dentro
            int above = 0; for (float[] g : w.gemsList) { int x = (int) Math.floor(g[0] + w.HALF), k = (int) Math.floor(g[2]) * w.W + x; if (x >= 0 && x < w.W && k >= 0 && k < w.crate.length && w.crate[k]) above++; }
            ok(id == 2 ? above <= 6 : above == 0, "livello " + id + ": gemme sopra le casse: " + above);
            for (Enemy3 e : w.enemies) if (!e.flies()) { int x = (int) Math.floor(e.x + w.HALF), z = (int) Math.floor(e.z); if (x >= 0 && x < w.W && w.crate[z * w.W + x]) ok(false, "livello " + id + ": nemico " + e.type + " dentro una cassa a z " + e.z); }
        }
        {   // il 44: due strade, sopra e sotto, e niente fuoco alle spalle: si torna sempre indietro a fare l'altra
            Game g = new Game(new MemorySave(), 7); boolean in = Float.isNaN(g.fireX) && g.level.deep; int up = 0;
            for (int s = 0; s < 60 * 60; s++) { g.player.x = 60f; g.player.y = 8.7f; g.invuln = 9f; g.setInput(false, false, false); g.update(1f / 60f); if (g.state == Game.PLAYING) up++; }
            ok(in && up == 3600, "livello 44: niente muro di fuoco, si può restare e tornare indietro quanto si vuole");
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); System.exit(bad == 0 ? 0 : 1);
    }
}
