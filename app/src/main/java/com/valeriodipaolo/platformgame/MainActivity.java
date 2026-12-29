package com.valeriodipaolo.platformgame;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import com.valeriodipaolo.platformgame.core.Board;
import com.valeriodipaolo.platformgame.core.Debug;
import com.valeriodipaolo.platformgame.core.HomeBoard;
import com.valeriodipaolo.platformgame.core.Skin;
import com.valeriodipaolo.platformgame.core.Story;
import com.valeriodipaolo.platformgame.core.StoryMap;

public class MainActivity extends Activity {
    private FrameLayout root;
    private View current;
    private Story story;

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
        Debug.on = prefs().getBoolean("debug", false);
        Skin.hero = Math.max(0, Math.min(Skin.COUNT - 1, prefs().getInt("skin", 0)));
        story = new Story(new AndroidSave(this));
        showHome();
        CrashLog.showIfAny(this);
    }

    private void show(View v) {
        root.removeAllViews();
        current = v;
        root.addView(v, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        hideSystemBars();
    }

    private android.content.SharedPreferences prefs() { return getSharedPreferences("platformgame", MODE_PRIVATE); }

    /** La prima schermata: storia o livelli liberi. */
    private void showHome() {
        CrashLog.where = "inizio";
        Story.on = false;
        show(new BoardView(this, new HomeBoard(story), new BoardView.Listener() {
            @Override
            public void on(int what) {
                if (what == Board.STORY) showMap(prefs().getInt("s_at", story.here()), false);
                else if (what == Board.FREE) showMenu();
                else prefs().edit().putInt("skin", Skin.hero).putBoolean("debug", Debug.on).apply();
            }
        }));
    }

    /** La mappa della storia, col robot sul livello in quella posizione; onward = l'ha appena finito e va avanti. */
    private void showMap(int slot, boolean onward) {
        CrashLog.where = "mappa";
        Story.on = true;
        story.load();
        final StoryMap map = new StoryMap(story, slot, onward);
        prefs().edit().putInt("s_at", map.chosen).apply();
        show(new BoardView(this, map, new BoardView.Listener() {
            @Override
            public void on(int what) {
                if (what == Board.HOME) showHome();
                else if (what == Board.PLAY) startLevel(map.chosen);
            }
        }));
    }

    /** I livelli liberi. */
    private void showMenu() {
        CrashLog.where = "menu";
        Story.on = false;
        show(new MenuView(this, new MenuView.Listener() {
            @Override
            public void onLevel(int level) {
                startLevel(level);
            }

            @Override
            public void onHome() {
                showHome();
            }
        }));
    }

    /**
     * Si parte dalla posizione nell'ordine di gioco (core.Levels). Nei livelli liberi, finito uno si passa al successivo e dopo l'ultimo si torna al menu; nella
     * storia si torna sempre alla mappa.
     */
    private void startLevel(final int slot) {
        final int level = com.valeriodipaolo.platformgame.core.Levels.ORDER[slot];
        final boolean tale = Story.on;
        prefs().edit().putInt(tale ? "s_at" : "last_level", tale ? slot : level).apply();
        CrashLog.where = (tale ? "storia, " : "") + "livello " + (slot + 1) + " (id " + level + "), appena iniziato";
        Runnable next = new Runnable() {
            @Override
            public void run() {
                if (tale) showMap(slot, true);
                else if (slot + 1 < com.valeriodipaolo.platformgame.core.Levels.ORDER.length) startLevel(slot + 1); else showMenu();
            }
        };
        Runnable again = new Runnable() {                // "ricomincia": lo stesso livello da capo
            @Override
            public void run() {
                startLevel(slot);
            }
        };
        Runnable menu = new Runnable() {                 // dalla pausa "esci", o finiti i punti vita
            @Override
            public void run() {
                if (tale) showMap(slot, false); else showMenu();
            }
        };
        com.valeriodipaolo.platformgame.core.Save save = tale ? story.run() : new AndroidSave(this);
        if (!com.valeriodipaolo.platformgame.core.Levels.is3D(level)) show(new GameView(this, save, level, next, again, menu));
        else show(new Level3DView(this, save, level, next, again, menu));
        leave = menu;
    }
    /** Dove si torna uscendo dal livello in corso. */
    private Runnable leave;

    /** Il tasto indietro durante la partita apre la pausa (e a pannello aperto torna un passo indietro); a livello finito o in caricamento riporta alla mappa o al menu, da lì all'inizio, e dall'inizio chiude il gioco. */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (current instanceof BoardView) {
            if (((BoardView) current).back()) return;
            if (((BoardView) current).board instanceof HomeBoard) super.onBackPressed(); else showHome();
        } else if (current instanceof MenuView) showHome();
        else if (current instanceof GameView && ((GameView) current).back()) return;
        else if (current instanceof Level3DView && ((Level3DView) current).back()) return;
        else if (leave != null) leave.run(); else showHome();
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
