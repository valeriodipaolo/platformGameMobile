package com.valeriodipaolo.platformgame.core;

/** Memoria permanente dei collezionabili ottenuti (chiave presente = ottenuto). */
public interface Save {
    boolean has(String key);

    void set(String key);

    void clear(String key);

    /** Comincia (o ricomincia) una partita. */
    void begin();

    /** Il livello ("l12") è stato finito. */
    void won(String level);
}
