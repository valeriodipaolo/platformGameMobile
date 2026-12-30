import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.World3D;

/** La modalità storia: livelli in fila, salvataggio solo a fine livello, punti vita dalle gemme, abilità comprate coi gettoni e il loro effetto nel 2D e nel 3D. */
public class CheckStory {
    static int bad;
    static void ok(boolean c, String s) { System.out.println((c ? "OK   " : "FALLITO ") + s); if (!c) bad++; }

    /** Altezza massima, tempo in aria e durata della giravolta con: salto, secondo tocco all'istante again, giravolta tenuta dal fotogramma spin. */
    static float[] jump2(int again, int spin) {
        Game g = new Game(new MemorySave(), 1); g.enemies.clear(); for (int i = 0; i < 60; i++) { g.setInput(false, false, false, false); g.update(1 / 60f); }
        float y0 = g.player.y, up = 0; int air = 0, sp = 0;
        for (int i = 0; i < 400; i++) { g.setInput(false, false, i < (again == 18 ? 14 : 18) || again > 0 && i >= again && i < again + 18, spin > 0 && i >= spin); g.update(1 / 60f); up = Math.max(up, y0 - g.player.y); if (g.spinning()) sp++; if (i > 3 && g.player.onGround) { if (air == 0) air = i; if (spin == 0 || !g.spinning() && sp > 0) break; } }
        return new float[] {up, air, sp};
    }
    static float[] jump3(int again, int spin) {
        World3D w = new World3D(new MemorySave(), 2); w.enemies.clear(); for (int i = 0; i < 60; i++) { w.setInput(0, 0, false, false); w.update(1 / 60f); }
        float y0 = w.py, up = 0; int air = 0, sp = 0;
        for (int i = 0; i < 400; i++) { w.setInput(0, 0, i < (again == 18 ? 14 : 18) || again > 0 && i >= again && i < again + 18, spin > 0 && i >= spin); w.update(1 / 60f); up = Math.max(up, w.py - y0); if (w.spinning()) sp++; if (i > 3 && w.onGround) { if (air == 0) air = i; if (spin == 0 || !w.spinning() && sp > 0) break; } }
        return new float[] {up, air, sp};
    }

    public static void main(String[] a) {
        MemorySave m = new MemorySave(); Story s = new Story(m); s.load(); Debug.on = true;       // il debug non deve cambiare niente
        ok(s.open(0) && !s.open(1) && s.here() == 0 && s.hearts() == 3 && s.lives() == 3 && s.purse() == 0 && s.gems() == 0 && !s.affordable(0) && !s.affordable(1) && !s.reachable(0) && !s.reachable(1) && !s.reachable(2), "si comincia dal primo livello, con 3 vite e 3 punti vita e niente da spendere");
        Save r = s.run(); r.begin(); r.set("l1_coin"); r.set("l1_gem"); ok(r.has("l1_coin") && !s.coin(1) && !s.open(1), "quello preso in un livello non finito non è salvato");
        r.begin(); ok(!r.has("l1_coin"), "ricominciando si riparte da zero"); r.set("l1_gem"); r.won("l1"); ok(s.done(1) && s.gem(1) && !s.coin(1) && s.open(1) && !s.open(2), "finito il livello si salva tutto e si apre il successivo");
        ok(s.gems() == 1 && s.again() == 0 && s.hearts() == 3, "la gemma si può spendere, da sola non cambia niente");
        r = s.run(); r.begin(); r.set("l1_gem"); r.begin(); r.won("l1"); ok(s.again() == 0, "ripresa ma non finito: non conta"); r.begin(); r.set("l1_gem"); r.won("l1"); ok(s.gems() == 1 && s.again() == 1, "rigiocando il livello la gemma ripresa conta a parte");
        ok(s.trade(Story.SPARE) && s.spare() == 1 && s.again() == 0 && s.gems() == 1 && !s.trade(Story.SPARE), "la gemma ripresa compra una vita extra"); ok(s.trade(Story.HEARTS) && s.hearts() == 4 && s.gems() == 0 && !s.trade(Story.HEARTS) && !s.trade(Story.LIVES), "la prima gemma compra un punto vita");
        String ph = "", pl = ""; for (int i = 0; i < 7; i++) { ph += Story.price(0, i) + " "; pl += Story.price(1, i) + " "; } ok(ph.equals("1 2 3 4 5 6 7 ") && pl.equals("2 2 4 6 10 16 26 "), "prezzi: punti vita " + ph + ", vite " + pl);
        MemorySave mg = new MemorySave(); Story sg = new Story(mg); for (int i = 0; i < 14; i++) mg.set("s_l" + Levels.ORDER[i] + "_gem"); ok(sg.trade(1) && sg.trade(1) && sg.trade(1) && sg.lives() == 6 && sg.gems() == 6 && sg.trade(0) && sg.trade(0) && sg.trade(0) && sg.gems() == 0 && sg.hearts() == 6, "14 gemme: 3 vite e 3 punti vita in più");
        MemorySave old = new MemorySave(); for (String k : new String[] {"s_skill0_1", "s_skill0_2", "s_free0_1", "s_free0_2", "s_l1_coin", "s_l1_done", "s_l2_done", "s_l4_done"}) old.set(k); Story so = new Story(old); ok(so.level(0) == 0 && so.purse() == 1 && so.done(1), "le abilità regalate dalla prima versione si ricomprano, i livelli finiti restano");
        boolean row = true; MemorySave m2 = new MemorySave(); Story s2 = new Story(m2); for (int i = 0; i < Levels.ORDER.length; i++) { row &= s2.here() == i && s2.open(i) && (i + 1 == Levels.ORDER.length || !s2.open(i + 1)); s2.run().won("l" + Levels.ORDER[i]); } ok(row && s2.count() == Levels.ORDER.length, "tutti i " + Levels.ORDER.length + " livelli sono obbligatori, minigiochi compresi");

        int all = 0; for (int[] c : Story.COST) for (int k : c) all += k; ok(all <= Levels.ORDER.length, "le abilità costano in tutto " + all + " gettoni su " + Levels.ORDER.length);
        for (int i = 0; i < 12; i++) m.set("s_l" + Levels.ORDER[i] + "_coin"); ok(s.purse() == 12 && s.buy(Story.SPIN) && s.purse() == 11 && s.buy(Story.JUMP) && s.purse() == 1 && !s.buy(Story.SPIN) && !s.buy(Story.JUMP) && Story.spin == 1 && Story.jump == 1, "si compra finché bastano i gettoni");
        s.reset(); ok(s.count() == 0 && s.purse() == 0 && Story.spin == 0 && Story.jump == 0 && s.hearts() == 3 && s.gems() == 0 && s.again() == 0 && s.spare() == 0, "da capo: niente livelli, gettoni, gemme, abilità");

        Story.on = false; float[] f2 = jump2(18, 0), f3 = jump3(18, 0), g2 = jump2(0, 20), g3 = jump3(0, 20), l2 = jump2(33, 0), l3 = jump3(28, 0);
        for (int lv = 0; lv <= 3; lv++) {
            Story.on = true; Story.spin = lv; Story.jump = Math.min(2, lv);
            float[] u2 = jump2(18, 0), u3 = jump3(18, 0), d2 = jump2(33, 0), d3 = jump3(28, 0), p2 = jump2(0, 20), p3 = jump3(0, 20), n2 = jump2(0, 0), n3 = jump3(0, 0);
            if (lv < 3) ok(lv == 0 ? u2[0] < n2[0] + 0.1f && u3[0] < n3[0] + 0.1f : u2[0] > n2[0] + 1.5f && u3[0] > n3[0] + 1f, "doppio salto " + lv + ", salendo: 2D " + u2[0] + " 3D " + u3[0] + " (singolo " + n2[0] + ", " + n3[0] + ")");
            if (lv < 3) ok(lv < 2 ? d2[1] < n2[1] + 25 && d2[0] < n2[0] + 0.1f && d3[0] < n3[0] + 0.1f && d3[1] < n3[1] + 25 : Math.abs(d2[1] - l2[1]) < 2 && Math.abs(d3[1] - l3[1]) < 2, "doppio salto " + lv + ", scendendo: in aria 2D " + d2[1] + " 3D " + d3[1] + " (libero " + l2[1] + ", " + l3[1] + ")");
            ok(lv == 0 ? p2[2] == 0 && p3[2] == 0 : lv == 1 ? Math.abs(p2[1] - n2[1]) < 3 && Math.abs(p3[1] - n3[1]) < 3 && p2[2] > 60 : lv == 2 ? p2[1] == g2[1] && p3[1] == g3[1] && p2[2] == g2[2] : p2[2] > g2[2] * 1.8f && p3[2] > g3[2] * 1.8f, "giravolta " + lv + ": in aria 2D " + p2[1] + " 3D " + p3[1] + ", dura " + p2[2] + " e " + p3[2] + " fotogrammi");
        }
        Story.spin = Story.jump = 0; MemorySave k = new MemorySave(); Story sk = new Story(k); k.num("s_spare", 1);
        Game g = new Game(sk.run(), 1); g.enemies.clear(); ok(g.hp == 3 && g.lives == 3 && g.spare() == 1, "2D: 3 vite, 3 punti vita, 1 vita extra"); String log = "";
        for (int n = 0; n < 40 && g.state != Game.GAME_OVER; n++) { g.player.y = 30; g.state = Game.PLAYING; g.invuln = 0; for (int i = 0; i < 150 && g.state != Game.GAME_OVER; i++) g.update(1 / 60f); log += g.lives + "+" + g.spare() + "/" + g.hp + " "; }
        ok(g.deaths == 12 && g.state == Game.GAME_OVER && sk.spare() == 0 && log.startsWith("3+1/2 3+1/1 2+1/3 "), "2D: dodici cadute, poi è finita: " + log); for (int i = 0; i < 90; i++) g.update(1 / 60f); g.tap(); ok(g.lives == 3 && g.hp == 3 && g.spare() == 0, "riprovando tornano le vite, non quella extra");
        Story.on = false; Game fg = new Game(new MemorySave(), 1); fg.enemies.clear(); World3D fw = new World3D(new MemorySave(), 2); fw.enemies.clear();
        for (int n = 0; n < 40; n++) { fg.player.y = 30; fg.invuln = 0; fw.py = -30f; fw.invuln = 0; for (int i = 0; i < 150; i++) { fg.update(1 / 60f); fw.update(1 / 60f); } } ok(fg.state == Game.PLAYING && fw.state == World3D.PLAYING && fg.deaths >= 39 && fw.deaths >= 39, "livelli singoli: vite infinite (" + fg.deaths + " e " + fw.deaths + " cadute)"); Story.on = true;
        k.num("s_spare", 1); World3D w = new World3D(sk.run(), 2); w.enemies.clear(); ok(w.hp == 3 && w.lives == 3 && w.spare() == 1, "3D: lo stesso"); int falls = 0;
        for (int n = 0; n < 40 && w.state != World3D.GAME_OVER; n++) { w.py = -30f; w.invuln = 0; for (int i = 0; i < 150 && w.state != World3D.GAME_OVER; i++) w.update(1 / 60f); } ok(w.deaths == 12 && w.state == World3D.GAME_OVER && sk.spare() == 0, "3D: dodici cadute (" + w.deaths + "), poi è finita");
        for (int id : Levels.ORDER) { boolean fine = true; try { if (Levels.is3D(id)) { World3D v = new World3D(new Story(new MemorySave()).run(), id); for (int i = 0; i < 30; i++) v.update(1 / 60f); fine = v.hp == 3 && v.gemTotal > 0; } else { Game v = new Game(new Story(new MemorySave()).run(), id); for (int i = 0; i < 30; i++) v.update(1 / 60f); fine = v.hp == 3 && v.gemTotal > 0; } } catch (RuntimeException e) { fine = false; System.out.println(e); } if (!fine) ok(false, "livello " + id + " nella storia senza abilità"); }

        // la mappa: si cammina, i livelli chiusi non si aprono
        Story.on = true; MemorySave z = new MemorySave(); Story t = new Story(z); StoryMap b = new StoryMap(t, 0, false); b.size(2340, 1080);
        ok(b.tap(StoryRoad.X[3] * 1080, StoryRoad.Y[3] * 1080) == Board.NOTHING && b.chosen == 0, "un livello chiuso non si sceglie"); ok(b.tap(StoryRoad.X[0] * 1080, StoryRoad.Y[0] * 1080) == Board.PLAY, "toccando quello su cui si sta si gioca");
        t.run().won("l" + Levels.ORDER[0]); b = new StoryMap(t, 0, true); b.size(2340, 1080); for (int i = 0; i < 300; i++) b.step(1 / 60f); ok(b.chosen == 1 && b.tap(StoryRoad.X[1] * 1080, StoryRoad.Y[1] * 1080) == Board.PLAY, "finito un livello il robot va al successivo");
        for (int id : Levels.ORDER) t.run().won("l" + id); b = new StoryMap(t, 0, false); b.size(2340, 1080); b.tap(StoryRoad.X[6] * 1080, StoryRoad.Y[6] * 1080); int n = 0; while (n < 3000 && b.tap(StoryRoad.X[6] * 1080, StoryRoad.Y[6] * 1080) != Board.PLAY) { for (int i = 0; i < 10; i++) b.step(1 / 60f); n += 10; } ok(n < 900, "da un capo all'altro dell'estate in " + n / 60f + " secondi");
        Story.on = false;
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " falliti"); if (bad > 0) System.exit(1);
    }
}
