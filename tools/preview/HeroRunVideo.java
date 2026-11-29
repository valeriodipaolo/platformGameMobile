import com.valeriodipaolo.platformgame.core.*;
import com.valeriodipaolo.platformgame.core3d.*;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Strumento da PC: fotogrammi di un video del protagonista che corre di profilo alla velocità reale del livello 3D (7 al secondo), su un
 * terreno a strisce che scorre, per giudicare ritmo e scivolamento del piede. Due righe: in alto lo stile 0, in basso lo stile scelto.
 * Con "passo" come quinto argomento il terreno scorre alla velocità che corrisponde alla falcata di ogni stile (il piede a terra non
 * scivola), mentre il ritmo dei passi resta quello del gioco.
 * Uso: HeroRunVideo res outDir stile [secondi] [passo]   (poi: ffmpeg -r 30 -i outDir/f%03d.png video.mp4)
 */
public class HeroRunVideo {
    static final int W = 640, H = 300, FPS = 30;

    public static void main(String[] a) throws Exception {
        String res = a[0], out = a[1];
        int st = Integer.parseInt(a[2]);
        float secs = a.length > 3 ? Float.parseFloat(a[3]) : 3f, speed = 7f;
        for (int i = 0; i < Img.COUNT; i++) { File f = new File(res, Img.NAMES[i] + ".png"); if (f.exists()) Preview.imgs[i] = ImageIO.read(f); }
        MeshBuilder gb = new MeshBuilder();
        for (int i = -40; i < 40; i++) {                      // strisce di mezzo metro, per vedere se il piede a terra scivola
            if ((i & 1) == 0) gb.color(70, 96, 52); else gb.color(112, 140, 80);
            float z0 = i * 0.5f, z1 = z0 + 0.5f;
            gb.quad(-1.5f, 0, z0, 1.5f, 0, z0, 1.5f, 0, z1, -1.5f, 0, z1, 0, 1, 0, 0, 0, 1, 1);
        }
        final Mesh gmesh = gb.build(-1, false, true);
        boolean match = a.length > 4 && a[4].equals("passo");
        float[] ground = {speed, speed};
        if (match) for (int r = 0; r < 2; r++) {
            // gamba rigida lunga 0.365 che oscilla di A radianti: in ogni appoggio il piede va da +L sin A a -L sin A, due appoggi per ciclo
            float[] gp = Gait.P[r == 0 ? 0 : st];
            float amp = 1.55f * 1.3f * 0.95f * gp[Gait.LEG], reach = 0.365f * (float) Math.sin(Math.min(amp, Math.PI / 2));
            float cycle = 2f * (float) Math.PI / (2.1f * HeroModel.phaseScale() * HeroModel.RUN_CADENCE * gp[Gait.CAD]);   // metri per ciclo
            ground[r] = speed * 4f * reach / cycle;
            System.out.println("riga " + r + ": terreno a " + ground[r] + " al secondo");
        }
        HeroModel[] hm = {new HeroModel(), new HeroModel()};
        hm[0].style = 0; hm[1].style = st;
        World3D w = new World3D(new MemorySave());
        w.onGround = true; w.vz = speed;
        int n = (int) (secs * FPS);
        for (int f = 0; f < n; f++) {
            float dt = 1f / FPS;
            w.time = 3f + f * dt;
            w.runPhase += speed * dt * 2.1f;
            BufferedImage frame = new BufferedImage(W, H * 2, BufferedImage.TYPE_INT_RGB);
            for (int row = 0; row < 2; row++) {
                Soft3D g = new Soft3D(W, H, Preview.imgs);
                float[] view = new float[16], proj = new float[16];
                Mat4.lookAt(view, -9f, 1.9f, 0, 0, 0.55f, 0);
                Mat4.perspective(proj, 14f, W / (float) H, 0.2f, 60f);
                g.begin(view, proj, 0.82f, 0.86f, 0.9f, 1000f, 2000f, 0f);
                float[] gm = Mat4.identity();
                float scroll = (w.time * ground[row]) % 1f;
                Mat4.translate(gm, 0, 0, -scroll);
                g.draw(gmesh, gm, 1, 1, 1, 1, 0);
                float[] m = Mat4.identity();
                hm[row].draw(g, m, w);
                g.end();
                BufferedImage img = g.image();
                for (int y = 0; y < H; y++) for (int x = 0; x < W; x++)
                    frame.setRGB(x, row * H + y, g.covered(x, y) ? img.getRGB(x, y) : 0xFFCFDCE8);
            }
            java.awt.Graphics2D gr = frame.createGraphics();
            gr.setColor(java.awt.Color.DARK_GRAY);
            gr.drawString("Originale", 10, 20);
            gr.drawString(Gait.NAMES[st], 10, H + 20);
            ImageIO.write(frame, "png", new File(out, String.format("f%03d.png", f)));
        }
        System.out.println(n + " fotogrammi");
    }
}
