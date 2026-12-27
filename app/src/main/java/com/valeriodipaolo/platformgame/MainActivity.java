package com.valeriodipaolo.platformgame;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private FrameLayout root;
    private View current;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CrashLog.install(this);                          // un errore che chiude il gioco viene salvato e mostrato al riavvio
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= 28) {      // disegna anche nella zona della tacca
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(lp);
        }
        root = new FrameLayout(this);
        setContentView(root);
        showMenu();
        CrashLog.showIfAny(this);
    }

    private void show(View v) {
        root.removeAllViews();
        current = v;
        root.addView(v, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        hideSystemBars();
    }

    private void showMenu() {
        CrashLog.where = "menu";
        show(new MenuView(this, new MenuView.Listener() {
            @Override
            public void onLevel(int level) {
                startLevel(level);
            }
        }));
    }

    /** Si parte dalla posizione nell'ordine di gioco (core.Levels). Finito un livello si passa al successivo; dopo l'ultimo si torna al menu. */
    private void startLevel(final int slot) {
        final int level = com.valeriodipaolo.platformgame.core.Levels.ORDER[slot];
        getSharedPreferences("platformgame", MODE_PRIVATE).edit().putInt("last_level", level).apply();
        CrashLog.where = "livello " + (slot + 1) + " (id " + level + "), appena iniziato";
        Runnable next = new Runnable() {
            @Override
            public void run() {
                if (slot + 1 < com.valeriodipaolo.platformgame.core.Levels.ORDER.length) startLevel(slot + 1); else showMenu();
            }
        };
        Runnable again = new Runnable() {                // livello completato e "ricomincia": lo stesso livello da capo
            @Override
            public void run() {
                startLevel(slot);
            }
        };
        Runnable menu = new Runnable() {                 // dalla pausa, "esci"
            @Override
            public void run() {
                showMenu();
            }
        };
        if (!com.valeriodipaolo.platformgame.core.Levels.is3D(level)) show(new GameView(this, level, next, again, menu));
        else show(new Level3DView(this, level, next, again, menu));
    }

    /** Il tasto indietro durante la partita apre la pausa (e a pannello aperto torna un passo indietro); a livello finito o in caricamento riporta al menu; dal menu chiude il gioco. */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (current instanceof MenuView) super.onBackPressed();
        else if (current instanceof GameView && ((GameView) current).back()) return;
        else if (current instanceof Level3DView && ((Level3DView) current).back()) return;
        else showMenu();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (current instanceof Level3DView) ((Level3DView) current).pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (current instanceof Level3DView) ((Level3DView) current).resume();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
}
