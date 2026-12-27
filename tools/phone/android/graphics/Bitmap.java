package android.graphics;
/** Solo il nome e la misura: i pixel li legge tools/phone_replay.py. */
public class Bitmap {
    public final String name; final int w, h;
    public Bitmap(String name, int w, int h) { this.name = name; this.w = w; this.h = h; }
    public int getWidth() { return w; } public int getHeight() { return h; } public void recycle() { }
    public static Bitmap createScaledBitmap(Bitmap b, int w, int h, boolean f) { return new Bitmap(b.name, w, h); }
}
