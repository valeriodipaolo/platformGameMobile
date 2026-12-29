package com.valeriodipaolo.platformgame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.opengl.GLSurfaceView;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import com.valeriodipaolo.platformgame.core.Controls;
import com.valeriodipaolo.platformgame.core3d.Hud3D;
import com.valeriodipaolo.platformgame.core3d.World3D;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

/** Schermata del livello 3D: sotto la scena OpenGL, sopra scritte, pulsanti e joystick. */
final class Level3DView extends FrameLayout {
    private final World3D world;
    private final GLSurfaceView gl;
    private final GlRenderer renderer;
    private final Runnable onExit;
    /** Levetta precisa: sotto questo angolo dall'asse la direzione è pura; oltre, un filo di obliquo fino alla diagonale. */
    private static final float OBLIQUE_DEG = 32f;

    // comandi: scritti dal thread dei tocchi, letti dal thread grafico
    private volatile float joyX, joyY;
    /** Ultima direzione chiesta e quando: serve a riconoscere il rimbalzo del pollice al rilascio. */
    private float flipX, flipY;
    private long flipAt;
    private volatile boolean inJump, inSpin, tapped, exited;
    private volatile float tapX, tapY, viewW = 1, viewH = 1;
    private final Runnable onRestart, onMenu;
    private final Hud touch;
    final com.valeriodipaolo.platformgame.core.Pause pause = new com.valeriodipaolo.platformgame.core.Pause();
    private final com.valeriodipaolo.platformgame.core.Save save;
    private int whereN;
    private final AtomicBoolean latchJump = new AtomicBoolean(), latchSpin = new AtomicBoolean();

    Level3DView(Context ctx, com.valeriodipaolo.platformgame.core.Save save, int levelNo, Runnable onExit, Runnable onRestart, Runnable onMenu) {
        super(ctx);
        this.onExit = onExit;
        this.onRestart = onRestart;
        this.onMenu = onMenu;
        this.save = save;
        com.valeriodipaolo.platformgame.core3d.World3D.fastFall = true;     // dopo il salto si torna a terra in fretta
        world = new World3D(save, levelNo);
        gl = new GLSurfaceView(ctx);
        gl.setEGLContextClientVersion(2);
        gl.setEGLConfigChooser(8, 8, 8, 0, 24, 0);
        gl.setPreserveEGLContextOnPause(true);
        AndroidPainter.init(ctx);
        renderer = new GlRenderer(world, this);
        // ritmo dello schermo: il passo di gioco si arrotonda ai suoi multipli (niente strappi). Sugli schermi a 90/120 Hz si chiede
        // 60 Hz: il 3D non ci sta a 120 e saltare un fotogramma ogni tanto si vede di più di un ritmo costante a 60
        float hz = 60f;
        try {
            if (ctx instanceof android.app.Activity) {
                android.view.Window win = ((android.app.Activity) ctx).getWindow();
                android.view.Display d = ((android.app.Activity) ctx).getWindowManager().getDefaultDisplay();
                hz = d.getRefreshRate();
                if (hz > 61f) {
                    android.view.WindowManager.LayoutParams lp = win.getAttributes();
                    lp.preferredRefreshRate = 60f;
                    win.setAttributes(lp);
                }
            }
        } catch (RuntimeException e) { hz = 60f; }
        renderer.refresh = 1f / Math.max(30f, Math.min(144f, hz));
        gl.setRenderer(renderer);
        addView(gl, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        touch = new Hud(ctx);
        addView(touch, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        setKeepScreenOn(true);
    }

    /** Il tasto indietro del telefono: apre la pausa, o torna un passo indietro nel pannello. false = qui non c'è niente da fermare. */
    boolean back() {
        if (pause.open) pause.back();
        else if (pause.allowed && world.loading >= 1f) { touch.letGo(); pause.open(save); }
        else return false;
        return true;
    }

    void pause() {
        gl.onPause();
    }

    void resume() {
        gl.onResume();
    }

    /** Chiamato dal thread grafico a ogni fotogramma: applica i comandi e fa avanzare la partita. */
    void step(World3D w, float dt) {
        if (tapped) {
            tapped = false;
            if (w.wonAndReady()) {                       // due pulsanti: ricomincia o livello successivo
                int b = com.valeriodipaolo.platformgame.core.EndButtons.hit(tapX, tapY, viewW, viewH);
                if (!exited && b != com.valeriodipaolo.platformgame.core.EndButtons.NONE) {
                    exited = true;
                    post(b == com.valeriodipaolo.platformgame.core.EndButtons.NEXT ? onExit : onRestart);
                }
            } else if (w.overAndReady()) {               // finiti i punti vita: riprova o esci
                int b = com.valeriodipaolo.platformgame.core.EndButtons.hit(tapX, tapY, viewW, viewH);
                if (b == com.valeriodipaolo.platformgame.core.EndButtons.RESTART) w.tapRestart();
                else if (b == com.valeriodipaolo.platformgame.core.EndButtons.NEXT && !exited) { exited = true; post(onMenu); }
            }
        }
        boolean j = latchJump.getAndSet(false), s = latchSpin.getAndSet(false);
        boolean facing = w.camFacing();                  // fuga dal masso: la camera guarda il robot da davanti, i comandi si girano con lei
        w.setInput(facing ? -joyX : joyX, facing ? -joyY : joyY, inJump || j, inSpin || s);
        if (!pause.open) w.update(dt);
        pause.allowed = w.loading >= 1f && w.state != World3D.WON && w.state != World3D.GAME_OVER;
        if (++whereN % 30 == 0) CrashLog.where = "livello 3D id " + w.levelNo + ", z " + Math.round(w.pz) + " di " + Math.round(w.flagZ) + ", stato " + w.state
                + (w.inCart() ? ", in corsa/carrello" : "") + (w.autoFinish() ? ", arrivo automatico" : "");
    }

    /** Livello trasparente sopra la scena: disegna l'interfaccia e riceve i tocchi. */
    private final class Hud extends View {
        private final AndroidPainter painter;
        private final Hud3D hud = new Hud3D();
        private int joyId = -1;
        private float joyCx, joyCy, joyDx, joyDy;
        private boolean prevJump, prevSpin;
        /** Dopo la pausa le dita ancora appoggiate non comandano: si riparte dal prossimo tocco. */
        private boolean lifted0 = true;

        Hud(Context ctx) {
            super(ctx);
            painter = new AndroidPainter(ctx);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            if (Build.VERSION.SDK_INT >= 29) {
                setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, r - l, b - t)));
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            painter.begin(canvas);
            hud.draw(world, painter, getWidth(), getHeight(), joyId != -1 || world.inCart(), joyCx, joyCy, joyDx, joyDy, renderer.error);
            if (world.loading >= 1f) pause.draw(painter, getWidth(), getHeight());
            postInvalidateOnAnimation();
        }

        /** Lascia tutti i comandi; le dita ancora giù non contano fino al prossimo tocco. */
        private void letGo() {
            joyId = -1; joyDx = joyDy = 0; joyX = joyY = 0;
            inJump = inSpin = prevJump = prevSpin = false;
            latchJump.set(false); latchSpin.set(false);
            lifted0 = false;
        }

        /** La pausa: il tasto, il pannello, e le dita rimaste giù quando si riprende. true = il tocco non riguarda il gioco. */
        private boolean paused(MotionEvent e, int action) {
            boolean down = action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN;
            if (action == MotionEvent.ACTION_DOWN) lifted0 = true;
            float x = e.getX(e.getActionIndex()), y = e.getY(e.getActionIndex());
            if (!pause.open && !(down && pause.allowed && com.valeriodipaolo.platformgame.core.Pause.onButton(x, y, getWidth(), getHeight()))) return !lifted0;
            letGo();
            if (!pause.open) { pause.open(save); return true; }
            if (!down) return true;
            int k = pause.tap(x, y, getWidth(), getHeight(), System.nanoTime());
            if (exited) return true;
            if (k == com.valeriodipaolo.platformgame.core.Pause.RESTART) { exited = true; post(onRestart); }
            else if (k == com.valeriodipaolo.platformgame.core.Pause.EXIT) { exited = true; post(onMenu); }
            return true;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int action = e.getActionMasked();
            if (paused(e, action)) return true;
            float w = getWidth(), h = getHeight(), radius = Hud3D.joyRadius(w, h);
            if (action == MotionEvent.ACTION_CANCEL) {
                joyId = -1;
                joyDx = joyDy = 0;
                joyX = joyY = 0;
                inJump = inSpin = false;
                prevJump = prevSpin = false;
                return true;
            }
            int idx = e.getActionIndex();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                if (action == MotionEvent.ACTION_DOWN) {
                    tapX = e.getX(); tapY = e.getY(); viewW = getWidth(); viewH = getHeight();
                    tapped = true;
                    requestUnbufferedDispatch(e);
                }
                // metà sinistra: il joystick nasce dove si appoggia il dito
                if (e.getX(idx) < w * 0.5f && joyId == -1) {
                    // joystick fisso: si prende se il tocco cade vicino, in una zona ampia attorno al disegno
                    float hx = Hud3D.joyHomeX(w, h), hy = Hud3D.joyHomeY(w, h);
                    float ddx = e.getX(idx) - hx, ddy = e.getY(idx) - hy;
                    if (Math.sqrt(ddx * ddx + ddy * ddy) <= radius * 2.1f) {
                        joyId = e.getPointerId(idx);
                        joyCx = hx;
                        joyCy = hy;
                    }
                }
            }
            int lifted = (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) ? idx : -1;
            if (lifted != -1 && e.getPointerId(lifted) == joyId) { joyId = -1; }
            if (world.inCart()) {                            // sul carrello o di corsa: solo destra/sinistra (come nel 2D), salto e giravolta
                boolean l = false, r = false, j = false, sp = false;
                for (int i = 0; i < e.getPointerCount(); i++) {
                    if (i == lifted) continue;
                    int zone = Controls.zone(e.getX(i), e.getY(i), w, h);
                    if (zone == Controls.LEFT) l = true; else if (zone == Controls.RIGHT) r = true;
                    else if (zone == Controls.JUMP) j = true; else if (zone == Controls.SPIN) sp = true;
                }
                joyId = -1;
                joyX = (r ? 1f : 0f) - (l ? 1f : 0f);
                joyY = 0;
                joyDx = joyX; joyDy = 0;
                inJump = j; inSpin = sp;
                return true;
            }

            boolean j = false, s = false;
            float dx = 0, dy = 0;
            for (int i = 0; i < e.getPointerCount(); i++) {
                if (i == lifted) continue;
                if (e.getPointerId(i) == joyId) {
                    dx = (e.getX(i) - joyCx) / radius;
                    dy = (e.getY(i) - joyCy) / radius;
                    float len = (float) Math.sqrt(dx * dx + dy * dy);
                    if (len > 1f) {                  // se il dito esce dal cerchio conta solo la direzione
                        dx /= len;
                        dy /= len;
                    }
                } else if (e.getX(i) >= w * 0.5f) {
                    int zone = Controls.zone(e.getX(i), e.getY(i), w, h);
                    if (zone == Controls.JUMP) j = true;
                    else if (zone == Controls.SPIN) s = true;
                }
            }
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            // staccandosi dal vetro il pollice rotola e il punto di contatto può passare di poco oltre il centro: un'inversione
            // conta solo se è decisa (oltre un terzo della corsa), altrimenti si sta fermi
            boolean flips = len < 0.34f && dx * joyX - dy * joyY < 0f;
            if (joyX == 0 && joyY == 0 && len < 0.34f && System.nanoTime() - flipAt < 250_000_000L && dx * flipX - dy * flipY < 0f) flips = true;
            if (joyX != 0 || joyY != 0) { flipX = joyX; flipY = joyY; flipAt = System.nanoTime(); }
            joyDx = dx;
            joyDy = dy;
            // zona morta piccola e piena velocità già a poco più di metà corsa: risposta pronta
            if (flips || len < 0.12f) {
                joyX = joyY = 0;
            } else {
                // levetta "come una croce": nel 90% dei casi conta solo l'asse più vicino, a piena velocità (avanti, indietro,
                // destra, sinistra puri: niente derive). Solo vicino alla diagonale (oltre 32° dall'asse) entra un filo di
                // obliquo, che cresce fino alla diagonale piena a 45°: serve per i salti in diagonale, non per camminare storti.
                float ax = Math.abs(dx), ay = Math.abs(dy);
                float minor = Math.min(ax, ay), major = Math.max(ax, ay);
                float angle = (float) Math.toDegrees(Math.atan2(minor, major));      // 0 = asse puro, 45 = diagonale
                float mag = Math.min(1f, (len - 0.12f) / 0.23f);                     // piena velocità già a un terzo della corsa
                float side = angle < OBLIQUE_DEG ? 0f : 0.35f + 0.65f * (angle - OBLIQUE_DEG) / (45f - OBLIQUE_DEG);
                float mx = ax >= ay ? 1f : side, my = ax >= ay ? side : 1f;
                float ml = (float) Math.sqrt(mx * mx + my * my);
                joyX = Math.signum(dx) * mx / ml * mag;
                joyY = -Math.signum(dy) * my / ml * mag;
                joyDx = dx;
                joyDy = dy;
            }
            inJump = j;
            inSpin = s;
            if (j && !prevJump) latchJump.set(true);
            if (s && !prevSpin) latchSpin.set(true);
            prevJump = j;
            prevSpin = s;
            return true;
        }
    }
}
