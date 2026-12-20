package com.valeriodipaolo.platformgame;

import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;

import com.valeriodipaolo.platformgame.core.Img;
import com.valeriodipaolo.platformgame.core.Levels;
import com.valeriodipaolo.platformgame.core.Painter;

/** Schermata iniziale: scelta del livello. */
final class MenuView extends View {
    interface Listener {
        void onLevel(int level);
    }

    private final AndroidPainter painter;
    private final Listener listener;
    private final android.content.SharedPreferences prefs;


    MenuView(Context ctx, Listener listener) {
        super(ctx);
        this.listener = listener;
        prefs = ctx.getSharedPreferences("platformgame", Context.MODE_PRIVATE);
        ctrl = Math.max(0, Math.min(2, prefs.getInt("ctrlmode", 0)));
        com.valeriodipaolo.platformgame.core.Debug.on = prefs.getBoolean("debug", false);
        com.valeriodipaolo.platformgame.core.Skin.hero = Math.max(0, Math.min(com.valeriodipaolo.platformgame.core.Skin.COUNT - 1, prefs.getInt("skin", 0)));
        painter = new AndroidPainter(ctx);
    }

    private static final int LEVELS = Levels.ORDER.length, PER_ROW = 15;

    private float btnW() { return getWidth() * 0.0595f; }
    private float btnH() { return getHeight() * 0.15f; }
    private float btnY(int i) { return getHeight() * (0.15f + 0.165f * (i / PER_ROW)); }
    private float btnX(int i) { return getWidth() * 0.5f + (i % PER_ROW - PER_ROW / 2f) * (btnW() + getWidth() * 0.0055f) + getWidth() * 0.003f; }

    /** In basso: i comandi dei livelli 3D (levetta analogica, levetta digitale, croce direzionale). */
    private int ctrl;
    private float heroW() { return getHeight() * 0.11f; }
    private float heroY() { return getHeight() * 0.87f; }
    private float ctrlW() { return getWidth() * 0.1f; }
    private float ctrlX(int i) { return getWidth() * (0.44f + 0.106f * i); }
    private float ctrlY() { return getHeight() * 0.885f; }
    private static final String[] CTRL = {"PRECISO", "DIGITALE", "CROCE"};

    /**
     * Selettore dell'aspetto del protagonista, in basso a sinistra (con o senza zaino, per tutti i livelli; un tocco = il successivo).
     */
    private float gaitW() { return getWidth() * 0.09f; }
    private float gaitX(int i) { return getWidth() * 0.03f + i * (gaitW() + getWidth() * 0.007f); }
    private float gaitY(int i) { return ctrlY(); }

    /** Selettore di debug, in basso a destra: gemme saltate, gettone saltato e bagliore sul gettone. */
    private float dbgW() { return getWidth() * 0.1f; }
    private float dbgX() { return getWidth() * 0.97f - dbgW(); }
    private static final String[] CTRL_HINT = {"come una croce, con un filo di obliquo per i salti in diagonale", "levetta a otto direzioni, sempre a piena velocità", "croce direzionale, sempre a piena velocità"};

    /** Versione vecchia scelta per il livello (solo per i livelli 3D riprogettati, vedi Levels3N). */
    private boolean isOld(int id) { return prefs.getBoolean(com.valeriodipaolo.platformgame.core3d.World3D.OLD_KEY_PREFIX + id, false); }

    /** Inizio della targhetta NUOVO/VECCHIO, in frazione dell'altezza del pulsante. */
    private static float badgeTop() { return 0.76f; }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight(), s = h / 12f;
        painter.begin(canvas);
        float sw = Math.max(w, h * painter.aspect(Img.SKY));
        painter.image(Img.SKY, (w - sw) / 2, 0, sw, sw / painter.aspect(Img.SKY), false, 1);
        float mh = h * 0.55f, mw = mh * painter.aspect(Img.MOUNTAINS);
        for (float x = (w - mw) / 2 - mw; x < w; x += mw) painter.image(Img.MOUNTAINS, x, h - mh, mw + 1, mh, false, 1);
        painter.rect(0, 0, w, h, 0x55000000);
        painter.text("ROBO JUMP", w / 2, 1.25f * s, 1.0f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        String[] subById = Levels.NAMES;
        for (int i = 0; i < LEVELS; i++) {
            float x = btnX(i), y = btnY(i);
            boolean green = !Levels.seasonal(Levels.ORDER[i]);          // mondi senza stagione, in coda: verdi
            painter.rect(x, y, btnW(), btnH(), green ? 0xCC14482A : 0xCC14324A);
            painter.rect(x, y, btnW(), 0.08f * s, green ? 0xFF66BB6A : 0xFF4FC3F7);
            String key = "l" + Levels.ORDER[i];                         // gemma e gettone recuperati: icone piene, altrimenti appena accennate
            float ic = 0.34f * s, iy = y + 0.12f * s, cx = x + btnW() / 2;
            painter.image(Img.GEM_FULL, cx - ic - 0.04f * s, iy, ic, ic, false, prefs.getBoolean(key + "_gem", false) ? 1f : 0.18f);
            painter.image(Img.COIN, cx + 0.04f * s, iy, ic, ic, false, prefs.getBoolean(key + "_coin", false) ? 1f : 0.18f);
            int id = Levels.ORDER[i];
            boolean two = com.valeriodipaolo.platformgame.core3d.Levels3N.has(id) && !com.valeriodipaolo.platformgame.core3d.Levels3N.decided(id);
            painter.text("LIVELLO " + (i + 1), x + btnW() / 2, y + btnH() * (two ? 0.5f : 0.58f), 0.22f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
            painter.text(subById[id], x + btnW() / 2, y + btnH() * (two ? 0.68f : 0.8f), 0.15f * s, Painter.ALIGN_CENTER, green ? 0xFFC8E6C9 : 0xFFB3E5FC);
            if (two) {                                                  // selettore della versione: tocco sulla targhetta = cambia, non avvia
                boolean old = isOld(id);
                float by = y + btnH() * badgeTop(), bh = btnH() * (0.97f - badgeTop());
                painter.rect(x + btnW() * 0.06f, by, btnW() * 0.88f, bh, old ? 0xFF6D6D6D : 0xFF43A047);
                painter.text(old ? "VECCHIO" : "NUOVO", x + btnW() / 2, by + bh * 0.74f, 0.17f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
            }
        }
        painter.text("Comandi 3D: " + CTRL_HINT[ctrl], w / 2, heroY() - h * 0.015f, 0.3f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        boolean dbg = com.valeriodipaolo.platformgame.core.Debug.on;
        painter.rect(dbgX(), ctrlY(), dbgW(), heroW() * 0.7f, dbg ? 0xFFFF7043 : 0xCC3A2414);
        painter.text(dbg ? "DEBUG ON" : "DEBUG OFF", dbgX() + dbgW() / 2, ctrlY() + heroW() * 0.47f, 0.3f * s, Painter.ALIGN_CENTER, dbg ? 0xFF1A0E05 : 0xFFFFCCBC);
        {
            float gy = gaitY(0);
            painter.rect(gaitX(0), gy, gaitW(), heroW() * 0.7f, 0xCC2E2A50);
            painter.text("ASPETTO", gaitX(0) + gaitW() / 2, gy + heroW() * 0.28f, 0.22f * s, Painter.ALIGN_CENTER, 0xFFB39DDB);
            painter.text(com.valeriodipaolo.platformgame.core.Skin.NAMES[com.valeriodipaolo.platformgame.core.Skin.hero], gaitX(0) + gaitW() / 2, gy + heroW() * 0.58f, 0.27f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        }
        for (int i = 0; i < 3; i++) {
            boolean on = i == ctrl;
            painter.rect(ctrlX(i), ctrlY(), ctrlW(), heroW() * 0.7f, on ? 0xFF4FC3F7 : 0xCC14324A);
            painter.text(CTRL[i], ctrlX(i) + ctrlW() / 2, ctrlY() + heroW() * 0.47f, 0.3f * s, Painter.ALIGN_CENTER, on ? 0xFF0B2233 : 0xFFFFFFFF);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_UP) {
            if (e.getX() >= dbgX() && e.getX() <= dbgX() + dbgW() && e.getY() >= ctrlY() - heroW() * 0.1f && e.getY() <= ctrlY() + heroW() * 0.8f) {
                boolean v = !com.valeriodipaolo.platformgame.core.Debug.on;
                com.valeriodipaolo.platformgame.core.Debug.on = v;
                prefs.edit().putBoolean("debug", v).apply();
                invalidate();
                return true;
            }
            if (e.getX() >= gaitX(0) && e.getX() <= gaitX(0) + gaitW() && e.getY() >= ctrlY() - heroW() * 0.1f && e.getY() <= ctrlY() + heroW() * 0.8f) {
                com.valeriodipaolo.platformgame.core.Skin.hero = (com.valeriodipaolo.platformgame.core.Skin.hero + 1) % com.valeriodipaolo.platformgame.core.Skin.COUNT;
                prefs.edit().putInt("skin", com.valeriodipaolo.platformgame.core.Skin.hero).apply();
                invalidate();
                return true;
            }
            for (int i = 0; i < 3; i++) {
                if (e.getX() >= ctrlX(i) && e.getX() <= ctrlX(i) + ctrlW() && e.getY() >= ctrlY() - heroW() * 0.1f && e.getY() <= ctrlY() + heroW() * 0.8f) {
                    ctrl = i;
                    prefs.edit().putInt("ctrlmode", i).apply();
                    invalidate();
                    return true;
                }
            }
            for (int i = 0; i < LEVELS; i++) {
                if (e.getX() >= btnX(i) && e.getX() <= btnX(i) + btnW() && e.getY() >= btnY(i) && e.getY() <= btnY(i) + btnH()) {
                    int id = Levels.ORDER[i];
                    if (com.valeriodipaolo.platformgame.core3d.Levels3N.has(id) && !com.valeriodipaolo.platformgame.core3d.Levels3N.decided(id) && e.getY() >= btnY(i) + btnH() * (badgeTop() - 0.06f)) {
                        prefs.edit().putBoolean(com.valeriodipaolo.platformgame.core3d.World3D.OLD_KEY_PREFIX + id, !isOld(id)).apply();
                        invalidate();
                        return true;
                    }
                    listener.onLevel(i);
                }
            }
        }
        return true;
    }
}
