import com.valeriodipaolo.platformgame.core.*; import com.valeriodipaolo.platformgame.core3d.*;
import java.util.*;
/**
 * Reach livello: per ogni ramo del tratto speciale, visita le caselle raggiungibili dall'ingresso. Camminare (avanti, di lato, un
 * gradino su o giù) è libero; un salto oltre un vuoto vale solo se la simulazione trova un comando che ci arriva da fermo.
 * Stampa se si arriva in fondo, se si prende il gettone e le gemme irraggiungibili.
 */
public class CheckBranch {
  static int LV; static java.util.Map<String, Boolean> cache = new java.util.HashMap<>();
  static float cx(int l) { return l - World3D.HALF5 + 0.5f; }
  static boolean hop(int la, int za, int lb, int zb) {
    String key = la + "," + za + ">" + lb + "," + zb;
    if (cache.containsKey(key)) return cache.get(key);
    boolean ok = false;
    search:
    for (float jy : new float[] {0.25f, 0.35f, 0.5f, 0.7f, 1f}) for (float hold : new float[] {0.05f, 0.12f, 0.2f, 0.3f, 0.45f, 0.6f}) {
      World3D w = new World3D(new MemorySave(), LV); w.enemies.clear();
      w.px = cx(la); w.pz = za + 0.5f; w.py = Math.max(0, w.cell(la, za)); w.vy = 0;
      for (int k = 0; k < 20; k++) { w.setInput(0, 0, false, false); w.update(1f / 60f); }
      float t = 0; int air = 0, lives = (-w.deaths);
      for (int f = 0; f < 400; f++) {
        t += 1f / 60f;
        w.setInput(Math.max(-1, Math.min(1, (cx(lb) - w.px) * 2.5f)), jy, t < hold, false); w.update(1f / 60f);
        if ((-w.deaths) < lives) break;
        if (!w.onGround) air++;
        if (air > 3 && w.onGround) break;
      }
      for (int k = 0; k < 30; k++) { w.setInput(0, 0, false, false); w.update(1f / 60f); }
      if ((-w.deaths) == lives && World3D.xi5(w.px) == lb && (int) Math.floor(w.pz) == zb && Math.abs(w.py - Math.max(0, w.cell(lb, zb))) < 0.05f) { ok = true; break search; }
    }
    cache.put(key, ok);
    return ok;
  }
  static int fails = 0;
  static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) fails++; }
  public static void main(String[] a) {
    for (int id = 2; id <= 48; id++) {
      if (!Levels.is3D(id)) continue;
      World3D w = new World3D(new MemorySave(), id);
      if (!w.caves.isEmpty()) { cache.clear(); level(id); }
      if (!w.passages.isEmpty()) { cache.clear(); passage(id); }
    }
    System.out.println(fails == 0 ? "TUTTO OK" : fails + " controlli falliti");
    System.exit(fails == 0 ? 0 : 1);
  }
  /** Percorso a cielo aperto (Passages3D): tutte e cinque le corsie, dall'ingresso all'uscita. */
  static void passage(int id) {
    LV = id;
    World3D w = new World3D(new MemorySave(), LV);
    float[] pa = w.passages.get(0); int z0 = (int) pa[0], z1 = (int) pa[1];
    boolean[][] seen = new boolean[5][w.length];
    ArrayDeque<int[]> q = new ArrayDeque<>();
    for (int l = 0; l < 5; l++) if (w.cell(l, z0 - 1) != World3D.PIT) { seen[l][z0 - 1] = true; q.add(new int[] {l, z0 - 1}); }
    int hops = 0;
    while (!q.isEmpty()) {
      int[] p = q.poll(); int l = p[0], z = p[1], h = w.cell(l, z);
      List<int[]> nb = new ArrayList<>();
      int[][] walk = {{l, z + 1}, {l, z - 1}, {l - 1, z}, {l + 1, z}};
      for (int[] n : walk) { if (n[0] < 0 || n[0] > 4 || n[1] < z0 - 1 || n[1] > z1 + 1) continue; int hn = w.cell(n[0], n[1]); if (hn != World3D.PIT && hn <= h + 1) nb.add(n); }
      for (int dz = 2; dz <= 4; dz++) for (int ln = Math.max(0, l - 1); ln <= Math.min(4, l + 1); ln++) {
        int zn = z + dz; if (zn > z1 + 1 || seen[ln][zn]) continue;
        int hn = w.cell(ln, zn); if (hn == World3D.PIT || hn > h + 1) continue;
        boolean between = false; for (int k = 1; k < dz; k++) if (w.cell(l, z + k) == World3D.PIT || w.cell(ln, z + k) == World3D.PIT) between = true;
        if (!between) continue;
        hops++;
        if (hop(l, z, ln, zn)) nb.add(new int[] {ln, zn});
      }
      for (int ln = Math.max(0, l - 1); ln <= Math.min(4, l + 1); ln++) { if (ln == l) continue; int zn = z + 1; if (zn > z1 + 1 || seen[ln][zn]) continue; int hn = w.cell(ln, zn);
        if (hn != World3D.PIT && hn <= h + 1 && w.cell(l, zn) == World3D.PIT && w.cell(ln, z) == World3D.PIT && hop(l, z, ln, zn)) nb.add(new int[] {ln, zn}); }
      for (int[] n : nb) if (!seen[n[0]][n[1]]) { seen[n[0]][n[1]] = true; q.add(n); }
    }
    boolean end = false; for (int l = 0; l < 5; l++) if (seen[l][z1 - 1]) end = true;
    int lost = 0; StringBuilder lg = new StringBuilder();
    for (float[] g : w.gemsList) { int gl = World3D.xi5(g[0]), gz = (int) Math.floor(g[2]); if (gz < z0 || gz >= z1) continue; if (!seen[gl][gz]) { lost++; lg.append(" ").append(gl).append(",").append(gz); } }
    int cratesLost = 0;
    for (int z = z0; z < z1; z++) for (int l = 0; l < 5; l++) if (w.crate[z * w.W + l] && !seen[l][z]) cratesLost++;
    ok(end, "livello " + LV + " percorso " + z0 + "-" + z1 + ": si arriva in fondo saltando da fermo (" + hops + " salti provati)");
    ok(lost == 0 && cratesLost == 0, "livello " + LV + " percorso: tutte le gemme e le casse raggiungibili" + lg + (cratesLost > 0 ? " casse " + cratesLost : ""));
  }

  static void level(int id) {
    LV = id;
    World3D w = new World3D(new MemorySave(), LV);
    float[] c = w.caves.get(0); int z0 = (int) c[6], z1 = (int) c[7], side = c.length > 8 ? (int) c[8] : -1;
    List<int[]> branches = new ArrayList<>();
    if (side == 0) branches.add(new int[] {0, 1, 2, 3, 4});
    else { branches.add(side < 0 ? new int[] {0, 1} : new int[] {3, 4}); branches.add(side < 0 ? new int[] {3, 4} : new int[] {0, 1}); }
    for (int bi = 0; bi < branches.size(); bi++) {
      int[] lanes = branches.get(bi);
      Set<Integer> L = new HashSet<>(); for (int l : lanes) L.add(l);
      boolean[][] seen = new boolean[5][w.length];
      ArrayDeque<int[]> q = new ArrayDeque<>();
      for (int l : lanes) if (w.cell(l, z0 - 1) != World3D.PIT) { seen[l][z0 - 1] = true; q.add(new int[] {l, z0 - 1}); }
      int hops = 0;
      while (!q.isEmpty()) {
        int[] p = q.poll(); int l = p[0], z = p[1], h = w.cell(l, z);
        List<int[]> nb = new ArrayList<>();
        // camminare: avanti, indietro, di lato, gradino di uno
        int[][] walk = {{l, z + 1}, {l, z - 1}, {l - 1, z}, {l + 1, z}};
        for (int[] n : walk) { if (!L.contains(n[0]) || n[1] < z0 - 1 || n[1] > z1 + 2) continue; int hn = w.cell(n[0], n[1]); if (hn != World3D.PIT && hn <= h + 1) nb.add(n); }
        // salti: verso le caselle piene entro quattro righe avanti (o una indietro), nella stessa corsia o accanto
        for (int dz = 2; dz <= 4; dz++) for (int ln : lanes) {
          int zn = z + dz; if (zn > z1 + 2 || Math.abs(ln - l) > 1) continue;
          int hn = w.cell(ln, zn); if (hn == World3D.PIT || hn > h + 1 || seen[ln][zn]) continue;
          boolean between = false; for (int k = 1; k < dz; k++) if (w.cell(l, z + k) == World3D.PIT || w.cell(ln, z + k) == World3D.PIT) between = true;
          if (!between) continue;
          hops++;
          if (hop(l, z, ln, zn)) nb.add(new int[] {ln, zn});
        }
        // pietre di lato: a una riga in diagonale con il vuoto in mezzo
        for (int ln : lanes) { if (Math.abs(ln - l) != 1) continue; int zn = z + 1; if (zn > z1 + 2 || seen[ln][zn]) continue; int hn = w.cell(ln, zn);
          if (hn != World3D.PIT && hn <= h + 1 && w.cell(l, zn) == World3D.PIT && w.cell(ln, z) == World3D.PIT && hop(l, z, ln, zn)) nb.add(new int[] {ln, zn}); }
        for (int[] n : nb) if (!seen[n[0]][n[1]]) { seen[n[0]][n[1]] = true; q.add(n); }
      }
      boolean end = false; for (int l : lanes) if (seen[l][z1 + 1]) end = true;
      int lost = 0; StringBuilder lg = new StringBuilder();
      for (float[] g : w.gemsList) { int gl = World3D.xi5(g[0]), gz = (int) Math.floor(g[2]); if (gz < z0 || gz >= z1 || !L.contains(gl)) continue; if (!seen[gl][gz]) { lost++; lg.append(" ").append(gl).append(",").append(gz); } }
      String coin = "";
      if (w.coin != null && w.inCave(w.coin[0], w.coin[2])) { int cl = World3D.xi5(w.coin[0]), cz = (int) Math.floor(w.coin[2]); if (L.contains(cl)) coin = seen[cl][cz] ? " gettone raggiungibile" : " GETTONE IRRAGGIUNGIBILE"; }
      String br = "livello " + LV + " " + (side == 0 ? "galleria" : bi == 0 ? "grotta" : "terrazze");
      ok(end, br + ": si arriva in fondo saltando da fermo (" + hops + " salti provati)");
      ok(lost == 0, br + ": tutte le gemme raggiungibili" + lg);
      if (!coin.isEmpty()) ok(coin.contains("raggiungibile") && !coin.contains("IRR"), br + ": il gettone in cima si raggiunge");
    }
    // il gettone dall'uscita: dalle caselle di prato dopo la cima, senza la grotta, non si deve poter salire
    if (w.coin != null && w.inCave(w.coin[0], w.coin[2])) {
      int cl = World3D.xi5(w.coin[0]), cz = (int) Math.floor(w.coin[2]);
      int ez = cz + 2; while (w.cell(cl, ez) != 0 && ez < z1) ez++;
      ok(!hop(cl, ez, cl, ez - 1), "livello " + LV + ": dall'uscita della grotta non si risale al gettone");
      // il costone non si scavalca: più alto del salto più alto da entrambi i lati
      int wl = (int) c[5], bad = 0;
      if (wl >= 0) for (int z = z0; z < z1; z++) { int hw = w.cell(wl, z); for (int l = 0; l < 5; l++) { int h = w.cell(l, z); if (l != wl && h != World3D.PIT && h + 4.2f + 0.5f > hw) bad++; } }
      ok(bad == 0, "livello " + LV + ": il costone è più alto di qualunque salto (" + bad + " punti bassi)");
    }
  }
}
