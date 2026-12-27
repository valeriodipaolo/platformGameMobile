import com.valeriodipaolo.platformgame.core.*;
import java.awt.*; import java.awt.image.*; import java.io.File; import javax.imageio.ImageIO;

/** La pausa: tasto, scelte, conferme, conti. Con un nome di file disegna anche come si vede (chiusa, aperta, domanda). */
public class CheckPause {
    static int bad;
    static void ok(boolean c, String m) { System.out.println((c ? "OK   " : "FALLITO ") + m); if (!c) bad++; }
    static final float W = 2460, H = 1080, S = H / 12f;
    static float row(int i) { return (6.55f + 1.72f * (i - 1) + 0.7f) * S; }

    public static void main(String[] a) throws Exception {
        MemorySave s = new MemorySave(); int n = 0; for (int id : Levels.ORDER) if (!Levels.trial(id)) n++;
        Pause p = new Pause(); float bx = W * 0.94f - 0.6f * S, by = 0.9f * S, x = W * 0.2f; long t = 1_000_000_000L, sec = 1_000_000_000L;
        ok(Pause.onButton(bx, by, W, H) && !Pause.onButton(W * 0.94f, 6 * S, W, H) && !Pause.onButton(W * 0.8f, by, W, H), "il tasto è in alto a destra e non copre i comandi");
        p.open(s); ok(p.open, "si apre"); ok(p.tap(x, row(1), W, H, t) == Pause.RESUME && !p.open, "riprendi toglie la pausa, senza domande");
        for (int k : new int[] {Pause.RESTART, Pause.EXIT}) {
            p.open(s); boolean q = p.tap(x, row(k), W, H, t) == Pause.NONE && p.open;
            ok(q && p.tap(x, row(2), W, H, t + sec / 10) == Pause.NONE, "scelta " + k + ": chiede conferma, e un doppio tocco non conferma");
            ok(p.tap(x, row(3), W, H, t + sec) == Pause.NONE && p.open, "scelta " + k + ": no torna alle scelte");
            p.tap(x, row(k), W, H, t + 2 * sec); ok(p.tap(x, row(2), W, H, t + 3 * sec) == k, "scelta " + k + ": sì la esegue");
        }
        p.open(s); p.tap(x, row(3), W, H, t); p.back(); ok(p.open, "indietro dalla domanda torna alle scelte"); p.back(); ok(!p.open, "indietro dalle scelte riprende");
        p.open(s); ok(p.tap(W * 0.75f, row(2), W, H, t) == Pause.NONE && p.tap(bx, by, W, H, t) == Pause.RESUME, "a destra non si sceglie niente; il tasto riprende");
        if (a.length > 0) {
            for (int id : new int[] {1, 2, 13, 3, 5, 9}) s.set("l" + id + "_gem"); for (int id : new int[] {1, 13, 49}) s.set("l" + id + "_coin");
            Class<?> P = Class.forName("Preview"); BufferedImage[] im = (BufferedImage[]) P.getField("imgs").get(null); File r = new File("app/src/main/res/drawable-nodpi");
            for (int i = 0; i < Img.COUNT; i++) { if (Img.NAMES[i].startsWith("r3") || Img.NAMES[i].startsWith("foe_") || Img.NAMES[i].startsWith("fur")) continue; File q = new File(r, Img.NAMES[i] + ".png"); if (!q.exists()) q = new File(r, Img.NAMES[i] + ".jpg"); if (q.exists()) im[i] = ImageIO.read(q); }
            BufferedImage out = new BufferedImage(1640, 1080, 1); Graphics2D og = out.createGraphics(); og.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            for (int k = 0; k < 3; k++) {
                Game g = new Game(s, 11); g.viewW = W / S; for (int i = 0; i < 60; i++) { g.setInput(false, i > 20, false, false); g.update(1 / 60f); }
                BufferedImage b = new BufferedImage((int) W, (int) H, 1); Graphics2D bg = b.createGraphics(); bg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); bg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                Object q = Class.forName("Preview$AwtPainter").getDeclaredConstructor().newInstance(); q.getClass().getField("g").set(q, bg); new Renderer().draw(g, (Painter) q, W, H);
                Pause z = new Pause(); if (k > 0) z.open(s); if (k > 1) z.tap(x, row(2), W, H, t); z.draw((Painter) q, W, H);
                og.drawImage(b, k == 0 ? 0 : (k - 1) * 820, k == 0 ? 0 : 720, k == 0 ? 1640 : 820, k == 0 ? 720 : 360, null);
            }
            ImageIO.write(out, "png", new File(a[0]));
        }
        System.out.println(bad == 0 ? "TUTTO OK" : bad + " FALLITI"); System.exit(bad == 0 ? 0 : 1);
    }
}
