package com.valeriodipaolo.platformgame;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;

import com.valeriodipaolo.platformgame.core.Img;
import com.valeriodipaolo.platformgame.core.Painter;

/** Disegna le immagini del gioco su un Canvas Android. */
final class AndroidPainter implements Painter {
    private static final Bitmap[] cache = new Bitmap[Img.COUNT];
    /** Quando è servita l'ultima volta ogni immagine, quanti byte ci sono in memoria, e oltre quanti si lasciano andare quelle ferme da un po' (i temi giocati prima). */
    private static final long[] seen = new long[Img.COUNT];
    private static long held;
    private static final long LIMIT = 110L << 20, IDLE = 20000L;
    private static Resources res;
    private static String pkg;
    private final Paint imagePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint fillPaint = new Paint();
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF dst = new RectF();
    private Canvas canvas;

    AndroidPainter(Context ctx) {
        init(ctx);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
    }

    static synchronized void init(Context ctx) {
        if (res == null) { res = ctx.getResources(); pkg = ctx.getPackageName(); }
    }

    /**
     * Un'immagine del gioco, decodificata la prima volta che serve e poi tenuta. Prima si caricavano tutte all'avvio (oltre 200 MB
     * decodificati): nei livelli più pesanti la memoria finiva e il gioco si chiudeva. Ora si carica solo quello che si usa.
     */
    static synchronized Bitmap get(int img) {
        Bitmap b = cache[img];
        if (b == null) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inScaled = false;
            int id = res.getIdentifier(Img.NAMES[img], "drawable", pkg);
            b = BitmapFactory.decodeResource(res, id, opts);
            if (b == null) throw new IllegalStateException("Immagine mancante: " + Img.NAMES[img]);
            cache[img] = b; held += b.getByteCount(); seen[img] = SystemClock.uptimeMillis();
            if (held > LIMIT) tidy();
        }
        seen[img] = SystemClock.uptimeMillis();
        return b;
    }

    /** I temi 2D sono dieci e ognuno ha i suoi fondali: quelli che non si vedono da venti secondi si lasciano al garbage collector (si ricaricano se servono). */
    private static void tidy() {
        long now = SystemClock.uptimeMillis();
        for (int i = 0; i < cache.length; i++) if (cache[i] != null && seen[i] != 0L && now - seen[i] > IDLE) { held -= cache[i].getByteCount(); cache[i] = null; }
    }

    /** Lascia andare un'immagine già passata alla scheda grafica (se servirà di nuovo, si ricaricherà). */
    static synchronized void release(int img) {
        if (cache[img] != null) held -= cache[img].getByteCount();
        cache[img] = null;
    }

    void begin(Canvas c) {
        canvas = c;
    }

    @Override
    public float aspect(int img) {
        Bitmap b = get(img);
        return b.getWidth() / (float) b.getHeight();
    }

    @Override
    public void image(int img, float x, float y, float w, float h, boolean flipX, float alpha) {
        imagePaint.setAlpha(Math.max(0, Math.min(255, Math.round(alpha * 255f))));
        dst.set(x, y, x + w, y + h);
        if (flipX) {
            canvas.save();
            canvas.scale(-1f, 1f, x + w / 2f, y + h / 2f);
            canvas.drawBitmap(get(img), null, dst, imagePaint);
            canvas.restore();
        } else {
            canvas.drawBitmap(get(img), null, dst, imagePaint);
        }
    }

    private final android.graphics.Rect src = new android.graphics.Rect();

    @Override
    public void cell(int img, int i, int j, int n, int m, float x, float y, float w, float h, boolean flipX) {
        Bitmap b = get(img);
        imagePaint.setAlpha(255);
        src.set(b.getWidth() * i / n, b.getHeight() * j / m, b.getWidth() * (i + 1) / n, b.getHeight() * (j + 1) / m);
        dst.set(x, y, x + w, y + h);
        if (flipX) { canvas.save(); canvas.scale(-1f, 1f, x + w / 2f, y + h / 2f); }
        canvas.drawBitmap(b, src, dst, imagePaint);
        if (flipX) canvas.restore();
    }

    @Override
    public void quad(int img, float u0, float v0, float u1, float v1, float x0, float y0, float x1, float y1, float h, float alpha) {
        Bitmap b = get(img);
        int bw = b.getWidth(), bh = b.getHeight();
        imagePaint.setAlpha(Math.max(0, Math.min(255, Math.round(alpha * 255f))));
        src.set(Math.round(u0 * bw), Math.round(v0 * bh), Math.round(u1 * bw), Math.round(v1 * bh));
        if (y0 == y1) { dst.set(x0, y0, x1, y0 + h); canvas.drawBitmap(b, src, dst, imagePaint); return; }
        canvas.save();
        canvas.translate(x0, y0);
        canvas.skew(0f, (y1 - y0) / (x1 - x0));
        dst.set(0, 0, x1 - x0, h);
        canvas.drawBitmap(b, src, dst, imagePaint);
        canvas.restore();
    }

    @Override
    public void sprite(int img, float x, float y, float w, float h, float px, float py, float deg, boolean flipX, float alpha) {
        imagePaint.setAlpha(Math.max(0, Math.min(255, Math.round(alpha * 255f))));
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(deg);
        if (flipX) canvas.scale(-1f, 1f);
        dst.set(-px * w, -py * h, (1f - px) * w, (1f - py) * h);
        canvas.drawBitmap(get(img), null, dst, imagePaint);
        canvas.restore();
    }

    @Override
    public void rect(float x, float y, float w, float h, int argb) {
        fillPaint.setColor(argb);
        canvas.drawRect(x, y, x + w, y + h, fillPaint);
    }

    @Override
    public void text(String s, float x, float y, float size, int align, int argb) {
        textPaint.setTextSize(size);
        textPaint.setTextAlign(align == ALIGN_CENTER ? Paint.Align.CENTER
                : align == ALIGN_RIGHT ? Paint.Align.RIGHT : Paint.Align.LEFT);
        textPaint.setColor(0xA0000000);
        canvas.drawText(s, x + size * 0.06f, y + size * 0.06f, textPaint);
        textPaint.setColor(argb);
        canvas.drawText(s, x, y, textPaint);
    }
}
