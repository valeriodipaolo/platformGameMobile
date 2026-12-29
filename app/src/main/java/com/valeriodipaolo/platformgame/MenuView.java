package com.valeriodipaolo.platformgame;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.OverScroller;

import com.valeriodipaolo.platformgame.core.Charge;
import com.valeriodipaolo.platformgame.core.Debug;
import com.valeriodipaolo.platformgame.core.Levels;
import com.valeriodipaolo.platformgame.core.MenuBoard;
import com.valeriodipaolo.platformgame.core.Skin;
import com.valeriodipaolo.platformgame.core3d.Levels3N;
import com.valeriodipaolo.platformgame.core3d.World3D;

/** Schermata iniziale: scelta del livello. Posizioni e disegno sono in core.MenuBoard, qui il tocco e lo scorrimento. */
final class MenuView extends View {
    interface Listener {
        void onLevel(int level);

        void onHome();
    }

    private final AndroidPainter painter;
    private final Listener listener;
    private final SharedPreferences prefs;
    private final MenuBoard board = new MenuBoard();
    private final OverScroller fling;
    private final int slop;
    private VelocityTracker speed;
    private float downY, lastY;
    private boolean dragging;

    private final MenuBoard.State state = new MenuBoard.State() {
        @Override public boolean has(String key) { return prefs.getBoolean(key, false); }
        @Override public boolean two(int id) { return Levels.choice(id); }
        @Override public boolean old(int id) { return Levels.OLD[id]; }
    };

    MenuView(Context ctx, Listener listener) {
        super(ctx);
        this.listener = listener;
        prefs = ctx.getSharedPreferences("platformgame", Context.MODE_PRIVATE);
        Debug.on = prefs.getBoolean("debug", false);
        Charge.off = prefs.getBoolean("energy_off", false);
        for (int id = 1; id < Levels.OLD.length; id++) Levels.OLD[id] = prefs.getBoolean("old3_l" + id, false);
        Skin.hero = Math.max(0, Math.min(Skin.COUNT - 1, prefs.getInt("skin", 0)));
        painter = new AndroidPainter(ctx);
        fling = new OverScroller(ctx);
        slop = ViewConfiguration.get(ctx).getScaledTouchSlop();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        board.w = w;
        board.h = h;
        int last = prefs.getInt("last_level", 0);                       // si riapre sul tema dell'ultimo livello giocato
        for (int i = 0; i < Levels.ORDER.length; i++) if (Levels.ORDER[i] == last) board.show(i);
        board.clamp();
    }

    @Override
    public void computeScroll() {
        if (fling.computeScrollOffset()) {
            board.scroll = fling.getCurrY();
            board.clamp();
            postInvalidateOnAnimation();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        painter.begin(canvas);
        board.draw(painter, state);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (speed == null) speed = VelocityTracker.obtain();
        speed.addMovement(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = !fling.isFinished();                          // toccare mentre scorre lo ferma, non apre un livello
                fling.forceFinished(true);
                downY = lastY = e.getY();
                break;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && Math.abs(e.getY() - downY) > slop) { dragging = true; lastY = e.getY(); }
                if (dragging) { board.scroll += lastY - e.getY(); board.clamp(); lastY = e.getY(); invalidate(); }
                break;
            case MotionEvent.ACTION_UP: {
                speed.computeCurrentVelocity(1000);
                int v = -Math.round(speed.getYVelocity());
                release();                                               // prima del tocco: aprire un livello toglie questa vista, e Android le manda subito un ACTION_CANCEL
                if (dragging) {
                    fling.fling(0, Math.round(board.scroll), 0, v, 0, 0, 0, Math.round(board.maxScroll()));
                    postInvalidateOnAnimation();
                } else tap(e.getX(), e.getY());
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

    private void tap(float x, float y) {
        int[] hit = board.at(x, y, state);
        int id = Levels.ORDER[hit[1]];
        switch (hit[0]) {
            case MenuBoard.HOME:
                listener.onHome();
                return;
            case MenuBoard.DEBUG:
                Debug.on = !Debug.on;
                prefs.edit().putBoolean("debug", Debug.on).apply();
                break;
            case MenuBoard.ENERGY:
                Charge.off = !Charge.off;
                prefs.edit().putBoolean("energy_off", Charge.off).apply();
                break;
            case MenuBoard.SKIN:
                Skin.hero = (Skin.hero + 1) % Skin.COUNT;
                prefs.edit().putInt("skin", Skin.hero).apply();
                break;
            case MenuBoard.VERSION:
                Levels.OLD[id] = !Levels.OLD[id];
                prefs.edit().putBoolean("old3_l" + id, Levels.OLD[id]).apply();
                break;
            case MenuBoard.LEVEL:
                listener.onLevel(hit[1]);
                return;
            default: return;
        }
        invalidate();
    }
}
