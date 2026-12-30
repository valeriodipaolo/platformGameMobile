package com.valeriodipaolo.platformgame.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Salvataggio in memoria, per i test e lo strumento di anteprima sul PC. */
public final class MemorySave implements Save {
    private final Set<String> keys = new HashSet<String>();
    private final Map<String, Integer> nums = new HashMap<String, Integer>();

    @Override
    public boolean has(String key) { return keys.contains(key); }

    @Override
    public void set(String key) { keys.add(key); }

    @Override
    public void clear(String key) { keys.remove(key); }

    @Override
    public int num(String key) { Integer n = nums.get(key); return n == null ? 0 : n; }

    @Override
    public void num(String key, int value) { nums.put(key, value); }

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
