import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.Levels3N;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Strumento da PC: la schermata di scelta dei livelli a vari punti dello scorrimento. Uso: MenuShot out.jpg 0 0.5 1 */
public class MenuShot {
    public static void main(String[] a) throws Exception {
        int W = 2340, H = 1080; BufferedImage out = new BufferedImage(W / 2, H / 2 * (a.length - 1), 1);
        for (int i = 0; i < Img.COUNT; i++) if (Img.NAMES[i].startsWith("menu_") || i == Img.SKY || i == Img.GEM_FULL || i == Img.COIN)
            for (String x : new String[] {".png", ".jpg"}) { File f = new File("app/src/main/res/drawable-nodpi/" + Img.NAMES[i] + x); if (f.exists()) Preview.imgs[i] = ImageIO.read(f); }
        MenuBoard b = new MenuBoard(); b.w = W; b.h = H;
        MenuBoard.State st = new MenuBoard.State() {
            public boolean has(String k) { return k.hashCode() % 3 == 0; }
            public boolean two(int id) { return com.valeriodipaolo.platformgame.core.Levels.choice(id); }
            public boolean old(int id) { return id == 37; }
        };
        for (int k = 1; k < a.length; k++) {
            BufferedImage im = new BufferedImage(W, H, 1); Graphics2D g = im.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Preview.AwtPainter p = new Preview.AwtPainter(); p.g = g; b.scroll = Float.parseFloat(a[k]) * b.maxScroll(); b.draw(p, st);
            Graphics2D o = out.createGraphics(); o.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); o.drawImage(im, 0, (k - 1) * H / 2, W / 2, H / 2, null);
        }
        ImageIO.write(out, "jpg", new File(a[0]));
    }
}
