package com.valeriodipaolo.platformgame.core;

/** Memoria permanente dei collezionabili ottenuti (chiave presente = ottenuto). */
public interface Save {
    boolean has(String key);

    void set(String key);

    void clear(String key);

    /** Un numero salvato (0 se non c'è). */
    int num(String key);

    void num(String key, int value);

    /** Con quanti punti vita e quante vite si comincia ogni livello. */
    int maxHp();

    int maxLives();

    /** Le vite extra comprate: si usano finite le altre, e non tornano. */
    int spare();

    void useSpare();

    /** Comincia (o ricomincia) una partita. */
    void begin();

    /** Il livello ("l12") è stato finito. */
    void won(String level);
}
