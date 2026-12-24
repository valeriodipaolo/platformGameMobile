package com.valeriodipaolo.platformgame.core3d;

/** Chi disegna la scena 3D: OpenGL sul telefono, un disegnatore software sul PC per le anteprime. */
public interface Gfx3D {
    /** Direzione verso la luce (normalizzata) e intensità, uguali per tutti i disegnatori. */
    float LX = 0.37f, LY = 0.82f, LZ = -0.44f;
    float AMBIENT = 0.46f, DIFFUSE = 0.64f;
    /** Illuminazione fisica approssimata (spazio lineare): sole caldo, cielo azzurro sopra, terra verde sotto. */
    float SUN_R = 2.4f, SUN_G = 2.1f, SUN_B = 1.7f;
    float SKY_R = 0.25f, SKY_G = 0.34f, SKY_B = 0.50f;
    float GND_R = 0.09f, GND_G = 0.11f, GND_B = 0.06f;

    void begin(float[] view, float[] proj, float fogR, float fogG, float fogB, float fogStart, float fogEnd, float fogMax);

    /** Sfondo a tutto schermo (mesh già in coordinate dello schermo, da -1 a 1), senza profondità. */
    void backdrop(Mesh m);

    /** emissive: 0 = illuminato normalmente, 1 = colore pieno come se emettesse luce. */
    void draw(Mesh m, float[] model, float r, float g, float b, float a, float emissive);

    /** Tempo di gioco in secondi: serve al vento che muove l'erba e le foglie. */
    void time(float t);

    /** Colore con cui si moltiplica la luce di tutto il paesaggio (1,1,1 = nessuna correzione). */
    void grade(float r, float g, float b);

    /**
     * Dossi del terreno: tutta la scena (tranne gli sfondi) si alza e si abbassa con la quota h(z), interpolata tra 128 campioni
     * a passo costante a partire da z0 (k = campioni per metro). Solo grafica: il gioco resta in piano.
     */
    void bend(float[] table, float z0, float k);

    /**
     * Luci di fuoco: LIGHTS sorgenti {x, y, z, forza} nello spazio del mondo (forza 0 = spenta). Illuminano gli oggetti opachi di
     * arancio, più forte da vicino. Si chiama dopo begin(), che le spegne tutte.
     */
    void lights(float[] l);

    int LIGHTS = 4;

    /**
     * Atmosfera del mondo, 24 numeri (si chiama dopo begin(), che la azzera): 0-2 colore della foschia in alto e 3 quanto conta;
     * 4-6 colore delle luci vicine e 7 chiarore che arriva dai lati; 8-10 colore di nebbie, fumi e polveri e 11 quanto sono
     * schiarite le ombre; 12-14 colore di scintille, lucciole e fiocchi e 15 quanto il bordo dei personaggi prende il colore delle luci; 16 quota
     * (rispetto all'occhio) sotto cui tutto affonda nelle nuvole, 17 quanto in fretta per metro, 18 quanto (0 = niente nuvole basse), 19 quota dell'occhio.
     */
    void mood(float[] m);

    /** 20-22 = dove sta il robot nello spazio della camera, 23 = quota del mondo sopra cui la roccia tra la camera e lui si apre (Mesh.peek). */
    int MOOD = 44;
    /** 24-39 = quattro ombre a macchia (robot, nuvole, aquila) nello spazio della camera, con il raggio; 40-43 quanto sono scure. */
    float[] CALM = java.util.Arrays.copyOf(new float[] {0, 0, 0, 0, 1f, 0.36f, 0.085f, 0, 0.6f, 0.6f, 0.6f, 0, 1f, 0.34f, 0.06f, 0, 0, 0, 0, 0, 0, 0, 1, 1e6f}, MOOD);

    void end();

    /** La mesh non servirà più: libera la sua memoria sulla scheda grafica (e i vertici, se ancora in memoria). */
    void release(Mesh m);
}
