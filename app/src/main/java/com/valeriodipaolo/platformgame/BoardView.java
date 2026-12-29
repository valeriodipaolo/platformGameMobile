package com.valeriodipaolo.platformgame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Build;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;

import com.valeriodipaolo.platformgame.core.Board;
import com.valeriodipaolo.platformgame.core.Img;

import java.util.Collections;

/** Ospita una schermata fuori dai livelli (core.Board): la fa avanzare, la disegna e le passa i tocchi. */
final class BoardView extends View {
    interface Listener {
        void on(int what);
    }

    final Board board;
    private final AndroidPainter painter;
    private final Listener listener;
    private final int slop;
    private VelocityTracker speed;
    private float downX, downY, lastX;
    private boolean dragging;
    private long last;

    BoardView(Context ctx, Board board, Listener listener) {
        super(ctx);
        this.board = board;
        this.listener = listener;
        painter = new AndroidPainter(ctx);
        slop = ViewConfiguration.get(ctx).getScaledTouchSlop();
    }

    private int loaded = -1;

    /** I fondali vicini si aprono prima che servano: scorrendo la mappa non deve impuntarsi. */
    private void prepare(final int g) {
        if (g == loaded) return;
        loaded = g;
        Thread t = new Thread("fondali") {
            @Override
            public void run() {
                try {
                    for (int k : new int[] {g, g + 1, g - 1}) if (k >= 0 && k < 10) AndroidPainter.get(Img.MAP + k);
                } catch (RuntimeException | OutOfMemoryError ignored) {
                    // li caricherà il disegno
                }
            }
        };
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    boolean back() { return board.back(); }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        if (w > 0 && h > 0) board.size(w, h);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (Build.VERSION.SDK_INT >= 29) setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, r - l, b - t)));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (board.w <= 0) return;
        long now = System.nanoTime();
        if (last != 0L) board.step(Math.min(0.1f, (now - last) / 1e9f));
        last = now;
        prepare(board.near());
        painter.begin(canvas);
        board.draw(painter);
        postInvalidateOnAnimation();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (speed == null) speed = VelocityTracker.obtain();
        speed.addMovement(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = false;
                downX = lastX = e.getX(); downY = e.getY();
                break;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && Math.abs(e.getX() - downX) > slop) { dragging = true; lastX = e.getX(); }
                if (dragging) { board.drag(e.getX() - lastX); lastX = e.getX(); }
                break;
            case MotionEvent.ACTION_UP: {
                speed.computeCurrentVelocity(1000);
                float v = speed.getXVelocity();
                release();
                if (dragging) board.fling(v);
                else if (Math.abs(e.getY() - downY) < 4 * slop) { int k = board.tap(e.getX(), e.getY()); if (k != Board.NOTHING) listener.on(k); }
                break;
            }
            case MotionEvent.ACTION_CANCEL:
                release();
                break;
            default: break;
        }
        return true;
    }

    private void release() {
        if (speed != null) speed.recycle();
        speed = null;
    }
}
