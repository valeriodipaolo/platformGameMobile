import com.valeriodipaolo.platformgame.core.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Strumento da PC: schermata iniziale, mappa della storia e abilità. Uso: StoryShot out.jpg [home | mappa:livelli finiti:livello del robot:secondi | avanti:... | abilita:... | vite:...] */
public class StoryShot {
    static final int W = 2340, H = 1080;
    public static void main(String[] a) throws Exception {
        for (int i = 0; i < Img.COUNT; i++) { String n = Img.NAMES[i]; if (!n.startsWith("map_") && !n.startsWith("heart") && !n.startsWith("hero") && !n.startsWith("life") && !n.startsWith("btn") && i != Img.GEM_FULL && i != Img.COIN && i != Img.SHADOW) continue;
            for (String x : new String[] {".png", ".jpg"}) { File f = new File("app/src/main/res/drawable-nodpi/" + n + x); if (f.exists()) Preview.imgs[i] = ImageIO.read(f); } }
        int n = a.length - 1, cols = n > 2 ? 2 : 1, rows = (n + cols - 1) / cols; BufferedImage out = new BufferedImage(W / 2 * cols, H / 2 * rows, 1); Graphics2D o = out.createGraphics(); o.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        for (int k = 0; k < n; k++) {
            String[] c = a[k + 1].split(":"); MemorySave m = new MemorySave(); Story s = new Story(m); int done = c.length > 1 ? Integer.parseInt(c[1]) : 0;
            for (int i = 0; i < done; i++) { String id = "s_l" + Levels.ORDER[i]; m.set(id + "_done"); if (i % 3 != 1) m.set(id + "_coin"); if (i % 4 != 2) m.set(id + "_gem"); }
            Board b = c[0].equals("home") ? new HomeBoard(s) : new StoryMap(s, c.length > 2 ? Integer.parseInt(c[2]) : 0, c[0].equals("avanti")); b.size(W, H);
            if (c[0].equals("abilita") || c[0].equals("vite")) { m.num("s_again", done / 4); m.num("s_spare", done / 9); b.tap(W - 200, 60); if (c[0].equals("vite")) { b.tap(W * 0.35f, 160); b.tap(W * 0.2f, 700); b.tap(W * 0.2f, 700); b.tap(W * 0.5f, 700); } else for (int i = 0; i < 3; i++) b.tap(W * 0.33f, 420); }
            float t = c.length > 3 ? Float.parseFloat(c[3]) : 0.5f; for (float u = 0; u < t; u += 1 / 60f) b.step(1 / 60f);
            BufferedImage im = new BufferedImage(W, H, 1); Graphics2D g = im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Preview.AwtPainter p = new Preview.AwtPainter(); p.g = g; b.draw(p); o.drawImage(im, k % cols * W / 2, k / cols * H / 2, W / 2, H / 2, null);
        }
        ImageIO.write(out, "jpg", new File(a[0]));
    }
}
