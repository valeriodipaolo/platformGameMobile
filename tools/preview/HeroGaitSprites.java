import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Strumento da PC: i 24 fotogrammi del ciclo di corsa 2D per ognuno degli stili di passo 1..4 (Gait), ricavati dal modello 3D con lo
 * stesso stile, come HeroSprites per lo stile originale. Nomi hero_run_s<stile>_<fotogramma>; tools/fit_hero.py li riduce a 112x144.
 * Uso: HeroGaitSprites res outDir
 */
public class HeroGaitSprites {
    static final int W = 448, H = 576;

    public static void main(String[] a) throws Exception {
        String res = a[0], out = a[1];
        for (int i = 0; i < Img.COUNT; i++) { File f = new File(res, Img.NAMES[i] + ".png"); if (f.exists()) Preview.imgs[i] = ImageIO.read(f); }
        for (int st = 1; st < Gait.COUNT; st++) {
            for (int j = 0; j < Img.RUN_FRAMES; j++) {
                World3D w = new World3D(new MemorySave());
                HeroModel hm = new HeroModel();
            hm.skin = Integer.getInteger("skin", 0);
            hm.shawlLen = 0.5f; hm.shawlLift = 0.75f;            // nello sprite i lembi devono restare dentro il riquadro
                hm.style = st;
                w.time = 3.1f + j * 0.07f;
                w.onGround = true;
                w.vz = 5f;
                w.runPhase = j * 2f * (float) Math.PI / 24f / (HeroModel.phaseScale() * HeroModel.RUN_CADENCE * Gait.P[st][Gait.CAD]);
                Soft3D g = new Soft3D(W, H, Preview.imgs);
                float[] view = new float[16], proj = new float[16], m = Mat4.identity();
                float dist = 14f, ext = 1.5f;
                Mat4.lookAt(view, 0, 0.9f, -dist, 0, 0.73f, 0);
                Mat4.perspective(proj, 2f * (float) Math.toDegrees(Math.atan(ext / 2f / dist)), W / (float) H, 0.2f, 50f);
                g.begin(view, proj, 0f, 0f, 0f, 1000f, 2000f, 0f);
                Mat4.rotateY(m, (float) Math.PI * 0.5f);
                hm.draw(g, m, w);           // la prima chiamata assesta l'animazione (le pose si inseguono dolcemente)
                g.end();
                g = new Soft3D(W, H, Preview.imgs);
                g.begin(view, proj, 0f, 0f, 0f, 1000f, 2000f, 0f);
                hm.draw(g, m, w);
                g.end();
                BufferedImage col = g.image();
                BufferedImage o = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < H; y++) for (int x = 0; x < W; x++)
                    o.setRGB(x, y, g.covered(x, y) ? (0xFF000000 | (col.getRGB(x, y) & 0xFFFFFF)) : 0);
                ImageIO.write(o, "png", new File(out, (hm.skin == 1 ? "heronp_run_s" : "hero_run_s") + st + "_" + j + ".png"));
            }
            System.out.println("stile " + st + " ok");
        }
    }
}
