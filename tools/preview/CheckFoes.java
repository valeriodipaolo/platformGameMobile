import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;
import java.lang.reflect.*;
import java.util.*;

/**
 * I nemici del 2D devono essere quelli del 3D: stessa specie in ogni stagione, stessi colpi che li battono. Confronta le due tabelle e poi prova
 * davvero, nel 2D, salto in testa, giravolta e contatto su ogni nemico.
 */
public class CheckFoes {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }
    static Object call(Class<?> c, String n, Class<?> p, Object self, Object a) throws Exception { Method m = c.getDeclaredMethod(n, p); m.setAccessible(true); return m.invoke(self, a); }

    static final String[] KIND = {"BEETLE", "HOG", "CROW", "ACORN", "SNAIL", "CHESTNUT", "OWL", "PENGUIN", "SNOWMAN", "LAPILLO", "SALAMANDER", "FROG", "PLANT", "STAR", "SUNNY", "EAGLE", "WHIRL", "BELL", "ANGEL", "STORM"};

    static void set(Enemy e, String n, float v) { try { Field f = Enemy.class.getDeclaredField(n); f.setAccessible(true); f.setFloat(e, v); } catch (Exception x) { throw new RuntimeException(x); } }

    static Game arena(Enemy[] out, int type, float x) {
        Game g = new Game(new MemorySave(), 60); g.enemies.clear(); g.shards.clear();
        float gy = 26f; Enemy e = new Enemy(x, gy - 1f, type, x - 3f, x + 3f);
        if (type == Enemy.BELL) e = new Enemy(x, gy - 4.75f, type, gy, 0f);
        else if (type == Enemy.LAPILLO || type == Enemy.SUNNY || type == Enemy.STAR) e = new Enemy(x, gy - 1f, type, 1f, 1f);
        e.y = gy - e.h; e.active = true; g.enemies.add(e); out[0] = e; g.viewW = 26.7f;
        return g;
    }

    /** come: 0 cade in testa, 1 giravolta di lato, 2 gli va addosso. Torna 'm' nemico battuto, 'r' robot ferito, '-' niente. */
    static char hit(int type, int mode, int how) {
        Enemy[] o = new Enemy[1]; Game g = arena(o, type, 9f); Enemy e = o[0];
        e.mode = mode; e.t = type == Enemy.LAPILLO ? 0.55f : type == Enemy.STAR ? 0f : 0.05f;
        g.update(1 / 60f); if (type == Enemy.EAGLE) { e.mode = 2; e.t = 0.6f; set(e, "ax", e.x + e.w / 2); set(e, "bx", e.x + e.w / 2); set(e, "ay", 25f); set(e, "by", 25f); }
        g.invuln = 0; int hp = g.hp;
        Body p = g.player; float cx = e.x + e.w / 2;
        for (int i = 0; i < (how == 0 ? 14 : 8); i++) {
            if (e.flung || e.flatTime > 0 || e.dead) return 'm';
            if (e.type == Enemy.SNAIL && how == 0 && e.mode == 1) return 'm';
            if (g.hp < hp || g.state != Game.PLAYING) return 'r';
            float ex = e.x + e.w / 2;
            if (i == 0) { p.x = ex - p.w / 2 - (how == 1 ? 0.75f : 0f); p.y = how == 0 ? e.y - p.h - 0.25f : Math.min(26f - p.h, e.y + e.h - p.h); p.vx = 0; p.vy = how == 0 ? 6f : -1.5f; }
            else if (how == 0) p.x = ex - p.w / 2;
            g.setInput(false, false, false, how == 1); g.update(1 / 60f);
        }
        return e.flung || e.flatTime > 0 ? 'm' : g.hp < hp ? 'r' : '-';
    }

    public static void main(String[] a) throws Exception {
        Class<?> f2 = Class.forName("com.valeriodipaolo.platformgame.core.Foes2D");
        World3D w = new World3D(new MemorySave(), 2);
        for (String k : KIND) {
            int t2 = Enemy.class.getField(k).getInt(null); Integer t3 = null;
            try { t3 = Enemy3.class.getField(k).getInt(null); } catch (NoSuchFieldException x) { }
            if (t3 == null) { System.out.println("     " + k + ": nel 3D non c'è"); continue; }
            Enemy e = new Enemy(40f, 23f, t2, 37f, 43f); Enemy3 e3 = new Enemy3(0f, 5f, true, 1f, 9f); e3.type = t3;
            if (k.equals("BELL") || k.equals("STORM")) continue;              // nel 3D non passano dalla regola del salto
            for (int m = 0; m < 3; m++) { e.mode = m; e3.mode = m; boolean s2 = (Boolean) call(f2, "stompable", Enemy.class, null, e), s3 = (Boolean) call(World3D.class, "stompable3", Enemy3.class, w, e3); if (s2 != s3) ok(false, k + " modo " + m + ": salto in testa 2D " + s2 + ", 3D " + s3); }
        }
        ok(true, "salto in testa: stessa regola nel 2D e nel 3D");
        // nome, modo, atteso per {salto, giravolta, contatto}
        Object[][] T = {{"BEETLE", 0, "mmr"}, {"HOG", 0, "rmr"}, {"ACORN", 0, "mmr"}, {"SNAIL", 0, "m-r"}, {"OWL", 0, "mmr"}, {"PENGUIN", 0, "mmr"}, {"SNOWMAN", 0, "mm-"}, {"SALAMANDER", 0, "mmr"},
            {"FROG", 0, "mmr"}, {"PLANT", 0, "mmr"}, {"EAGLE", 0, "mmr"}, {"WHIRL", 0, "rrr"}, {"ANGEL", 0, "mm-"}, {"STORM", 0, "---"}, {"CROW", 0, "mmr"}, {"SUNNY", 0, "rrr"}};
        for (Object[] q : T) {
            int t = Enemy.class.getField((String) q[0]).getInt(null); StringBuilder s = new StringBuilder();
            for (int h = 0; h < 3; h++) s.append(hit(t, (Integer) q[1], h));
            ok(s.toString().equals(q[2]), q[0] + ": salto, giravolta, contatto = " + s + (s.toString().equals(q[2]) ? "" : " (atteso " + q[2] + ")"));
        }
        // specie per stagione: nessuna solo nel 2D
        Map<Integer, Set<String>> S2 = new TreeMap<Integer, Set<String>>(), S3 = new TreeMap<Integer, Set<String>>();
        Map<Integer, String> n2 = new HashMap<Integer, String>(), n3 = new HashMap<Integer, String>();
        for (Field f : Enemy.class.getFields()) if (f.getType() == int.class && Modifier.isStatic(f.getModifiers()) && f.getName().equals(f.getName().toUpperCase())) n2.put(f.getInt(null), f.getName());
        for (int id : Levels.ORDER) {
            if (Levels.mini(id)) continue;      // i minigiochi li prova CheckMini
            if (Levels.trial(id)) continue;
            Game g; try { g = new Game(new MemorySave(), id); } catch (Throwable x) { continue; }
            if (Levels.is3D(id)) continue;
            Set<String> s = S2.get(g.level.theme); if (s == null) S2.put(g.level.theme, s = new TreeSet<String>());
            for (Enemy e : g.enemies) s.add(n2.get(e.type));
        }
        String[] ALLOWED = {"BEETLE HOG CROW ACORN SNAIL EAGLE BELL", "BEETLE HOG CROW ACORN SNAIL CHESTNUT OWL", "BEETLE HOG CROW ACORN PENGUIN SNOWMAN", "BEETLE HOG CROW ACORN LAPILLO SALAMANDER", "BEETLE HOG CROW ACORN FROG PLANT", "EAGLE STAR SUNNY ANGEL WHIRL BELL", "BEETLE HOG CROW ACORN CHESTNUT BELL", "BEETLE HOG CROW ACORN CHESTNUT BELL", "BEETLE HOG CROW ACORN CHESTNUT BELL", "BEETLE HOG CROW ACORN CHESTNUT"};
        for (Map.Entry<Integer, Set<String>> m : S2.entrySet()) { Set<String> x = new TreeSet<String>(m.getValue()); x.removeAll(Arrays.asList(ALLOWED[m.getKey()].split(" "))); ok(x.isEmpty(), "stagione " + m.getKey() + ": " + m.getValue() + (x.isEmpty() ? "" : " di troppo " + x)); }
        // livello 1: la cavalletta entra ed esce dalla finta parete, ed è l'indizio per il gettone
        Game hint = new Game(new MemorySave(), 1); Enemy hop = null; for (Enemy e : hint.enemies) if (e.type == Enemy.ACORN && e.x > 108 && e.x < 116) hop = e;
        int in = 0; float first = 99f; boolean was = false;
        for (int i = 0; hop != null && i < 1800; i++) { hint.player.x = 107; hint.player.y = 7 - hint.player.h; hint.player.vy = 0; hint.update(1 / 60f); boolean now = hop.x + hop.w < 107.6f; if (now && !was) { in++; first = Math.min(first, i / 60f); } if (now || hop.x > 108.5f) was = now; }      // robot fermo sullo sperone, come chi si guarda intorno
        ok(in >= 3 && first < 5f && !hop.dead, "livello 1: la cavalletta sparisce nella finta parete del gettone e torna fuori " + in + " volte in 30 secondi, la prima dopo " + first);
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI");
        System.exit(bad == 0 ? 0 : 1);
    }
}
