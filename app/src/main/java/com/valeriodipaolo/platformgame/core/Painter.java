package com.valeriodipaolo.platformgame.core;

/** Superficie di disegno: la logica di disegno non dipende da Android. Coordinate in pixel dello schermo. */
public interface Painter {
    int ALIGN_LEFT = 0, ALIGN_CENTER = 1, ALIGN_RIGHT = 2;

    /** Rapporto larghezza/altezza dell'immagine. */
    float aspect(int img);

    void image(int img, float x, float y, float w, float h, boolean flipX, float alpha);

    /** Il riquadro (i, j) di un'immagine divisa in n colonne e m righe uguali: per i disegni ripetibili larghi più caselle. */
    void cell(int img, int i, int j, int n, int m, float x, float y, float w, float h, boolean flipX);

    /**
     * Il pezzo (u0, v0)-(u1, v1) di un'immagine su un parallelogramma dai fianchi verticali: il lato sinistro comincia in (x0, y0), il destro in
     * (x1, y1), l'altezza è h. Serve per i terreni che salgono e scendono.
     */
    void quad(int img, float u0, float v0, float u1, float v1, float x0, float y0, float x1, float y1, float h, float alpha);

    /** Immagine girata di deg gradi attorno al suo punto (px, py) (frazioni di larghezza e altezza), che va a cadere in (x, y). */
    void sprite(int img, float x, float y, float w, float h, float px, float py, float deg, boolean flipX, float alpha);

    void rect(float x, float y, float w, float h, int argb);

    /** y è la linea di base del testo. */
    void text(String s, float x, float y, float size, int align, int argb);
}
