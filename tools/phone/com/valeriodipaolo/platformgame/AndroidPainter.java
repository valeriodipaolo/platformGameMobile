package com.valeriodipaolo.platformgame;
import android.graphics.Bitmap;
import com.valeriodipaolo.platformgame.core.Img;
import java.io.File;
import javax.imageio.*;
import javax.imageio.stream.*;
final class AndroidPainter {
    static Bitmap get(int img) {
        try {
            File f = new File("app/src/main/res/drawable-nodpi/" + Img.NAMES[img] + ".png"); if (!f.exists()) f = new File(f.getPath().replace(".png", ".jpg"));
            try (ImageInputStream in = ImageIO.createImageInputStream(f)) { ImageReader r = ImageIO.getImageReaders(in).next(); r.setInput(in); return new Bitmap(f.getPath(), r.getWidth(0), r.getHeight(0)); }
        } catch (Exception e) { throw new RuntimeException(Img.NAMES[img], e); }
    }
    static void release(int img) { }
}
