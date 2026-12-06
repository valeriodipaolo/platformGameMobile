package com.valeriodipaolo.platformgame.core;

/** Aspetto del protagonista, scelto dal menu e uguale nei livelli 2D e 3D: 0 = il robot viandante con lo zaino, 1 = il nomade
 * (turbante, sciarpa a righe al vento, mantello, guanti e pantaloni; niente zaino né antenna), 2 = la volpe antropomorfa con la pelliccia. */
public final class Skin {
    private Skin() {}

    public static final int COUNT = 3;
    public static final String[] NAMES = {"Viandante", "Nomade", "Volpe"};

    public static volatile int hero;
}
