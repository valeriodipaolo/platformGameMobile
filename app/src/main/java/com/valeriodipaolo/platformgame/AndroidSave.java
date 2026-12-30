package com.valeriodipaolo.platformgame;

import android.content.Context;
import android.content.SharedPreferences;

import com.valeriodipaolo.platformgame.core.Save;
import com.valeriodipaolo.platformgame.core.Story;

/** Salva i collezionabili nelle preferenze dell'app: restano anche dopo aver chiuso il gioco. */
final class AndroidSave implements Save {
    private final SharedPreferences prefs;

    AndroidSave(Context ctx) {
        prefs = ctx.getSharedPreferences("platformgame", Context.MODE_PRIVATE);
    }

    @Override
    public boolean has(String key) { return prefs.getBoolean(key, false); }

    @Override
    public void set(String key) { prefs.edit().putBoolean(key, true).apply(); }

    @Override
    public void clear(String key) { prefs.edit().remove(key).apply(); }

    @Override
    public int num(String key) { return prefs.getInt(key, 0); }

    @Override
    public void num(String key, int value) { prefs.edit().putInt(key, value).apply(); }

    @Override
    public int maxHp() { return Story.BASE_HP; }

    @Override
    public int maxLives() { return Story.BASE_LIVES; }

    @Override
    public int spare() { return 0; }

    @Override
    public void useSpare() { }

    @Override
    public void begin() { }

    @Override
    public void won(String level) { }
}
