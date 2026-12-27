package android.opengl;
import android.graphics.Bitmap;
public class GLUtils { public static void texImage2D(int t, int l, Bitmap b, int x) { GLES20.op("texImageRes", b.name, b.getWidth(), b.getHeight()); } }
