package com.valeriodipaolo.platformgame.core;

/** Aspetto del protagonista, scelto dal menu e uguale nei livelli 2D e 3D: 0 = con lo zaino, 1 = senza zaino (né coperta né lanterna). */
public final class Skin {
    private Skin() {}

    public static final int COUNT = 2;
    public static final String[] NAMES = {"Con zaino", "Senza zaino"};

    public static volatile int hero;
}
