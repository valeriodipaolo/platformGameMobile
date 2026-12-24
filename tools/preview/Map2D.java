import com.valeriodipaolo.platformgame.core.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Strumento da PC: la pianta intera di un livello 2D (Map2D res out.png livello [px per casella] [x0 x1]) oppure, con -Dat=x,y,sec;..., inquadrature di gioco. */
public class Map2D {
    public static void main(String[] a) throws Exception {
        for (int i = 0; i < Img.COUNT; i++) Preview.imgs[i] = ImageIO.read(new File(a[0], Img.NAMES[i] + ".png"));
        int id = Integer.parseInt(a[2]);
        Renderer r = new Renderer();
        if (System.getProperty("at") != null) {
            String[] q = System.getProperty("at").split(";"); int n = q.length, W = 800, H = 360;
            BufferedImage o = new BufferedImage(W * 2, H * ((n + 1) / 2), BufferedImage.TYPE_INT_RGB);
            for (int i = 0; i < n; i++) {
                String[] p = q[i].split(",");
                Game g = new Game(new MemorySave(), id); g.viewW = 26.7f; g.player.x = Float.parseFloat(p[0]); g.player.y = Float.parseFloat(p[1]);
                for (Enemy e : g.enemies) e.active = true;
                float sec = Float.parseFloat(p[2]);
                for (float t = 0; t < sec; t += 1 / 60f) { g.setInput(false, false, false, false); g.hp = 3; g.invuln = 0; g.update(1 / 60f); }
                BufferedImage b = new BufferedImage(W * 2, H * 2, BufferedImage.TYPE_INT_RGB);
                Preview.AwtPainter ap = new Preview.AwtPainter(); ap.g = b.createGraphics(); ap.g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                r.draw(g, ap, W * 2, H * 2);
                Graphics2D og = o.createGraphics(); og.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC); og.drawImage(b, (i % 2) * W, (i / 2) * H, W, H, null);
            }
            ImageIO.write(o, a[1].endsWith("jpg") ? "jpg" : "png", new File(a[1]));
            return;
        }
        int s = a.length > 3 ? Integer.parseInt(a[3]) : 16;
        Game g = new Game(new MemorySave(), id);
        Level lv = g.level;
        int x0 = a.length > 4 ? Integer.parseInt(a[4]) : 0, x1 = a.length > 5 ? Integer.parseInt(a[5]) : lv.w;
        BufferedImage o = new BufferedImage((x1 - x0) * s, lv.h * s, BufferedImage.TYPE_INT_RGB);
        Graphics2D og = o.createGraphics();
        for (int y = 0; y < lv.h; y += 12) for (int x = x0; x < x1; x += 24) {
            BufferedImage b = new BufferedImage(24 * s, 12 * s, BufferedImage.TYPE_INT_RGB);
            Preview.AwtPainter p = new Preview.AwtPainter(); p.g = b.createGraphics(); p.g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.camX = x; g.camY = Math.min(y, lv.h - 12); g.player.x = -50; g.player.y = 0;
            Map2D.plain = true;
            r.draw(g, p, 24 * s, 12 * s);
            int cut = (int) ((y - g.camY) * s);
            og.drawImage(b, (x - x0) * s, y * s, (x - x0 + 24) * s, (y + 12) * s - cut, 0, cut, 24 * s, 12 * s, null);
        }
        ImageIO.write(o, "png", new File(a[1]));
    }
    static boolean plain;
}
