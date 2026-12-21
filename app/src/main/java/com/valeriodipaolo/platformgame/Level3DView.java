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
import com.valeriodipaolo.platformgame.core3d.Scene3D;
import com.valeriodipaolo.platformgame.core3d.World3D;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

/** Schermata del livello 3D: sotto la scena OpenGL, sopra scritte, pulsanti e joystick. */
final class Level3DView extends FrameLayout {
    private final World3D world;
    private final GLSurfaceView gl;
    private final GlRenderer renderer;
    private final Runnable onExit;
    /** Schema di movimento (1..5, vedi MenuView): fisso = joystick sempre nello stesso punto; 4 direzioni = niente diagonali. */

    /** Comandi digitali: la levetta dà solo otto direzioni, sempre a piena velocità (niente pressione intermedia). */
    private final boolean digital;
    /** Croce direzionale: quattro bracci (le diagonali solo negli angoli), tutto o niente. */
    private final boolean dpad;
    /** Levetta precisa: sotto questo angolo dall'asse la direzione è pura; oltre, un filo di obliquo fino alla diagonale. */
    private static final float OBLIQUE_DEG = 32f;

    // comandi: scritti dal thread dei tocchi, letti dal thread grafico
    private volatile float joyX, joyY;
    /** Ultima direzione chiesta e quando: serve a riconoscere il rimbalzo del pollice al rilascio. */
    private float flipX, flipY;
    private long flipAt;
    private volatile boolean inJump, inSpin, tapped, exited;
    private volatile float tapX, tapY, viewW = 1, viewH = 1;
    private final Runnable onRestart;
    private int whereN;
    private final AtomicBoolean latchJump = new AtomicBoolean(), latchSpin = new AtomicBoolean();

    Level3DView(Context ctx, int levelNo, Runnable onExit, Runnable onRestart) {
        super(ctx);
        this.onExit = onExit;
        this.onRestart = onRestart;
        com.valeriodipaolo.platformgame.core3d.World3D.fastFall = true;     // dopo il salto si torna a terra in fretta
        int mode = ctx.getSharedPreferences("platformgame", Context.MODE_PRIVATE).getInt("ctrlmode", 0);
        digital = mode == 1;
        dpad = mode == 2;
        world = new World3D(new AndroidSave(ctx), levelNo);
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
        addView(new Hud(ctx), new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        setKeepScreenOn(true);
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
            } else {
                w.tapRestart();
            }
        }
        boolean j = latchJump.getAndSet(false), s = latchSpin.getAndSet(false);
        boolean facing = w.camFacing();                  // fuga dal masso: la camera guarda il robot da davanti, i comandi si girano con lei
        w.setInput(facing ? -joyX : joyX, facing ? -joyY : joyY, inJump || j, inSpin || s);
        w.update(dt);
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

        private final Context prefsCtx;

        Hud(Context ctx) {
            super(ctx);
            prefsCtx = ctx;
            painter = new AndroidPainter(ctx);
            Scene3D.camPreset = ctx.getSharedPreferences("robojump", Context.MODE_PRIVATE).getInt("camPreset", 0);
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
            hud.dpad = dpad;
            hud.draw(world, painter, getWidth(), getHeight(), dpad || joyId != -1 || world.inCart(), joyCx, joyCy, joyDx, joyDy, renderer.error);
            postInvalidateOnAnimation();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int action = e.getActionMasked();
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
                float[] cb = Hud3D.camButton(w, h);                   // pulsante dell'inquadratura: cambia camera, non muove il robot
                float tx0 = e.getX(idx), ty0 = e.getY(idx), pad = 0.3f * cb[3];
                if (tx0 > cb[0] - pad && tx0 < cb[0] + cb[2] + pad && ty0 > cb[1] - pad && ty0 < cb[1] + cb[3] + pad) {
                    Scene3D.camPreset = (Scene3D.camPreset + 1) % Scene3D.CAM_NAMES.length;
                    Hud3D.camChanged = System.nanoTime();
                    prefsCtx.getSharedPreferences("robojump", Context.MODE_PRIVATE).edit().putInt("camPreset", Scene3D.camPreset).apply();
                    return true;
                }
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
            boolean[] cross = new boolean[4];
            for (int i = 0; i < e.getPointerCount(); i++) {
                if (i == lifted) continue;
                if (dpad && e.getX(i) < w * 0.5f) {           // croce: si cammina solo con il dito sopra un pulsante
                    int m = Hud3D.crossButtons(e.getX(i), e.getY(i), w, h);      // un dito tra due pulsanti li preme entrambi
                    for (int k = 0; k < 4; k++) if ((m & (1 << k)) != 0) cross[k] = true;
                    continue;
                }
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
            boolean flips = !dpad && !digital && len < 0.34f && dx * joyX - dy * joyY < 0f;
            if (joyX == 0 && joyY == 0 && !dpad && !digital && len < 0.34f && System.nanoTime() - flipAt < 250_000_000L && dx * flipX - dy * flipY < 0f) flips = true;
            if (joyX != 0 || joyY != 0) { flipX = joyX; flipY = joyY; flipAt = System.nanoTime(); }
            joyDx = dx;
            joyDy = dy;
            // zona morta piccola e piena velocità già a poco più di metà corsa: risposta pronta
            if (dpad) {
                // croce: direzione pura del pulsante sotto il dito (due dita su due pulsanti = diagonale); fuori dai pulsanti fermo
                joyX = (cross[3] ? 1f : 0f) - (cross[2] ? 1f : 0f);
                joyY = (cross[0] ? 1f : 0f) - (cross[1] ? 1f : 0f);
                float jl = (float) Math.sqrt(joyX * joyX + joyY * joyY);
                if (jl > 1f) { joyX /= jl; joyY /= jl; }
                joyDx = joyX;
                joyDy = -joyY;
            } else if (flips || len < (digital ? 0.3f : 0.12f)) {
                joyX = joyY = 0;
            } else if (digital) {
                // otto direzioni, tutto o niente: l'angolo si arrotonda al multiplo di 45° più vicino e la velocità è sempre piena
                double ang = Math.round(Math.atan2(-dy, dx) / (Math.PI / 4)) * (Math.PI / 4);
                joyX = (float) Math.cos(ang);
                joyY = (float) Math.sin(ang);
                if (Math.abs(joyX) < 1e-3f) joyX = 0;
                if (Math.abs(joyY) < 1e-3f) joyY = 0;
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
