package com.valeriodipaolo.platformgame.core;

import java.util.ArrayList;
import java.util.List;

/** Griglia di caselle del livello più le posizioni iniziali di monete e nemici. Riga 0 in alto. */
public final class Level {
    public static final char EMPTY = '.', GROUND = '#', BRICK = 'B', BONUS = '?', USED = 'U', STONE = 'S';
    /** Mattoncino identico agli altri, ma colpito da sotto rivela l'oggetto segreto. */
    public static final char SECRET = 'H';
    /** Piattaforma che crolla poco dopo essere stata toccata (livello dell'incendio). */
    public static final char CRUMBLE = 'C', DOOR = 'D';
    /** Fiore a molla: chi ci atterra sopra viene lanciato in alto (livello di primavera). */
    public static final char SPRING = 'P';
    /** Finta parete: si disegna come la pietra, davanti al robot, ma ci si passa attraverso (nasconde il gettone d'oro). */
    public static final char FAKE = 'F';
    /** Finto prato: si disegna come il terreno, davanti al robot, ma non regge niente (ci si cade dentro: ingresso segreto di una grotta). */
    public static final char FAKE_GROUND = 'G';
    /** Acqua: ci si nuota dentro (non regge e non fa male). */
    public static final char WATER = 'W';
    /** Nuvola: regge chi ci arriva da sopra, da sotto e di lato ci si passa. */
    public static final char CLOUD = 'L';
    /** Cassa rinforzata: come la cassa bonus, ma una capocciata non basta; si rompe solo con la giravolta. */
    public static boolean crate(char c) { return c == BONUS || c == STEEL; }
    /** Estate con le casse (Crates2D): cadendo, le casse prese dopo l'ultimo punto sicuro tornano. */
    public boolean crated;
    /** Livello di casse: chi cade ritrova la stanza com'era quando è arrivato sull'isolotto. */
    public boolean crateRooms;
    /** Percorsi delle stanze, provati da CheckField: {colonna, riga della cima, come: 0 rimbalzo lasciato andare, 1 tenendo premuto}. */
    public final java.util.List<float[]> routes = new java.util.ArrayList<float[]>();
    public static final char STEEL = 'R';
    /** Pendii a 45 gradi: il terreno sale verso destra (SLOPE_UP) o scende (SLOPE_DN) dentro la casella; sotto c'è sempre terreno. */
    public static final char SLOPE_UP = '/', SLOPE_DN = '\\';
    /** Pendii dolci, mezza casella di salita per colonna: salita bassa e alta, discesa alta e bassa (campagna d'estate). */
    public static final char SLOPE_U1 = 'a', SLOPE_U2 = 'b', SLOPE_D1 = 'c', SLOPE_D2 = 'd';
    /** Roccia viva delle grotte. */
    public static final char ROCK = 'K';
    /** Solido ma non disegnato: la roccia che pende sotto le isole del cielo (la si vede nel disegno dell'isola). */
    public static final char UNDER = 'X';

    public int w;
    public int h;
    private char[] t;
    /** Altezza della parte all'aperto (le prime righe): sotto c'è il sottosuolo, che esiste solo tra underX0 e underX1. */
    public int surfaceH;
    public int underX0 = -1, underX1 = -2;
    /** Sottosuolo aperto in cima (lago, crepaccio, stagno): sopra la superficie si vede il cielo, la roccia di fondo comincia sotto. */
    public boolean underOpen;
    /** Il sottosuolo è disegnato da Under2D (terra e sassi, radici, funghi). */
    public boolean deep;
    public String id = "l1";
    /** 0 = prato d'estate, 1 = autunno, 2 = aurora boreale, 3 = incendio, 4 = primavera. */
    public int theme;
    public float startX = 3, startY = 8;
    /**
     * Gettone d'oro segreto, uno per livello, nascosto in uno di questi modi: a terra o in aria in un punto nascosto o difficile
     * {x, y} (coin), dentro un mattoncino qualunque (casella SECRET), oppure addosso a un nemico: coinFoe = indice in enemies.
     */
    public float[] coin;
    public int coinFoe = -1;
    /** Colonna dell'asta del traguardo. */
    public int flagX;
    /** Riga del terreno su cui poggia l'asta (l'asta non è un ostacolo). */
    public int flagBaseY;
    /** Pezzi di gemma sparsi nel livello: {x, y}. */
    public final List<float[]> shards = new ArrayList<float[]>();
    /** Nemici: {x, y} (scarabeo) oppure {x, y, tipo, da, a} con il tratto percorso. */
    public final List<float[]> enemies = new ArrayList<float[]>();

    /**
     * Muro di fuoco che insegue il giocatore: parte da fireStart (NaN = nessun fuoco) e avanza alla velocità della zona
     * più avanzata raggiunta: fireZones = {{x, velocità in caselle al secondo}, ...} (velocità 0 = il fuoco si ferma).
     */
    public float fireStart = Float.NaN;
    public float[][] fireZones = new float[0][];
    /** Getti di fiamma a tempo: {x, riga del terreno, periodo, fase}. Il getto è acceso il 40% del periodo, preceduto da un avviso. */
    public final List<float[]> jets = new ArrayList<float[]>();
    /** Cespugli di rovi che pungono: {x, riga della casella libera su cui poggiano}. */
    public final List<float[]> thorns = new ArrayList<float[]>();
    /** Riquadri con la parete di fondo della grotta dietro (gallerie nelle colline, crepacci): {x0, y0, x1, y1} compresi. */
    public final List<int[]> darkRects = new ArrayList<int[]>();
    /** Tratti speciali (Sections2D, Caves2D): {x0, x1, tipo}. Il rilievo non li tocca; i robot di prova li saltano. */
    public final List<int[]> sections = new ArrayList<int[]>();
    /** Correnti dell'acqua (torrente): {x0, x1, velocità in caselle al secondo}, positiva verso destra. */
    public final List<float[]> currents = new ArrayList<float[]>();

    /** Mondo alto (livelli del cielo): la camera segue anche in verticale, le isole stanno a tutte le quote. Vedi Sky2D. */
    public boolean tall;
    /** Dove scendendo c'è qualcosa da vedere: {da colonna, a colonna, da che riga dei piedi, a che riga, riga in cima al quadro quando si è laggiù}. */
    public final List<float[]> views = new ArrayList<float[]>();
    /** Dove si sale in verticale {da colonna, a colonna}: a ogni ripiano il quadro si alza e lascia vedere quello dopo (i salti non lo muovono). */
    public final List<float[]> climbs = new ArrayList<float[]>();
    /** Sul vuoto fra due terre a quote diverse il quadro sale o scende un po' per colonna, invece di restare alla quota di prima fino all'altra sponda. */
    public boolean ramps;
    /** Livello tutto in verticale: il quadro segue il robot dall'inizio alla fine, come in una salita (climbs). */
    public boolean follow;
    /** Ora del giorno (Sky2D.DAY, NIGHT, DAWN) e tempo lungo la strada: coppie {x, 0..1}. */
    public int hour;
    public float[][] weather;
    /** Livello che sale invece di andare avanti: il tempo cambia con la quota (righe dal basso), non con la strada. */
    public boolean steep;
    /** Massi che viaggiano, correnti {x0, x1, cima, fondo}, cose disegnate, roccia sotto le isole {x, riga, larghezza, altezza, specchio}. */
    public final List<float[]> movers = new ArrayList<float[]>(), drafts = new ArrayList<float[]>(), decor = new ArrayList<float[]>(), under = new ArrayList<float[]>();
    /** Le superfici su cui si sta, nell'ordine in cui il livello le propone {prima colonna, ultima, riga a sinistra, riga a destra}: per gli strumenti di prova. */
    public final List<int[]> isles = new ArrayList<int[]>();

    /** Campagna d'estate (FieldLevels, Classic2D): mondo alto anche lui, ma con terreno vero, liane, fiumi e disegni suoi. */
    public boolean field;
    /** Percorso da campagna disegnato con la grafica originale dei 2D (Classic2D): stesso cielo, stessi monti, stessa terra. */
    public boolean classic;
    /** Sabbie mobili: ci si affonda piano, a ogni salto si guadagna un po'; con la testa sotto è finita. */
    public static final char QUICK = 'Q';
    /** Maree {da x, a x, riga con l'acqua bassa, riga con l'acqua alta, periodo, fase}: dove il pelo dell'acqua è più in alto si nuota. */
    public final List<float[]> tides = new ArrayList<float[]>();
    /** Raffiche {da x, a x, periodo, fase, spinta in caselle al secondo}: soffiano per metà del periodo, col segno del verso. */
    public final List<float[]> gusts = new ArrayList<float[]>();
    /** Nastri trasportatori {prima colonna, ultima, riga, velocità}: trascinano chi ci sta sopra. */
    public final List<float[]> belts = new ArrayList<float[]>();
    /** Gru magnetiche {da x, a x, riga della rotaia, periodo, fase, lunghezza del cavo}: chi ci salta sotto resta attaccato e viaggia; il salto stacca. */
    public final List<float[]> magnets = new ArrayList<float[]>();
    /** Presse e pestelli {colonna, larghezza, riga del fondo in alto, riga del fondo in basso, periodo, fase, altezza del blocco}. */
    public final List<float[]> presses = new ArrayList<float[]>();
    /** Raggi {x, riga in alto, riga in basso, periodo, fase} accesi per metà del tempo. */
    public final List<float[]> beams = new ArrayList<float[]>();
    /** Atlante delle pareti (Walls2D) quando non è quello della stagione: il legno del ciliegio. -1 = la pietra solita. */
    public int walls = -1;
    /** In montagna: da questa riga in su c'è la neve (-1 = da nessuna parte). */
    public int snow = -1;
    /** Quadri fissi: la riga in cima al quadro, per ogni piano del livello. Il quadro sta fermo su uno di questi e passa a un altro solo quando si cambia piano. null = uno ogni quattro righe. */
    public int[] frames;
    /** Il quadro non insegue il robot: sta fermo, e si sposta (una volta sola) quando si va ad appoggiarsi troppo in alto o troppo in basso. */
    public boolean still;
    /** Massi che rotolano {colonna da cui partono, colonna d'arrivo, riga del pavimento, velocità, periodo, fase}. */
    public final List<float[]> rollers = new ArrayList<float[]>();
    /** Aghi di ghiaccio, larghi due: {colonna, riga del soffitto, lunghezza, da quante colonne di distanza si staccano, stato (0 appeso, 1 trema, 2 cade, 3 piantato), tempo o velocità, riga della cima}. Piantati, ci si sale sopra. */
    public final List<float[]> needles = new ArrayList<float[]>();
    /** Ghiaccio sottile: regge il robot, ma un ago che ci cade sopra lo sfonda. */
    public static final char THIN = 'I';
    /** Pozzi e scale di ripiani: {x0, x1, y0, y1}. Lì il quadro accompagna chi sale o scende, un ripiano alla volta. */
    public final List<int[]> wells = new ArrayList<int[]>();
    /** Camini: fra le colonne x0 e x1, dalla riga y0 alla y1, le pareti hanno i ferri: {x0, x1, y0, y1}. Ci si tiene, si scivola piano, e saltando ci si dà la spinta verso l'altra parete. */
    public final List<int[]> flues = new ArrayList<int[]>();
    /** Bollicine che salgono da un punto sott'acqua: {x, y}. */
    public final List<float[]> bubbles = new ArrayList<float[]>();
    public final List<int[]> broken = new ArrayList<int[]>();
    private byte[] inner;
    private boolean rock(int x, int y) { char c = get(x, y); return c == GROUND || c == STONE || c == FAKE_GROUND || c == FAKE || slope(x, y); }
    /** Dentro la montagna: 0 = all'aperto, altrimenti il tipo di parete di fondo (hollows). Conta solo dove c'è un tetto sopra, o roccia da tutte e due le parti (i pozzi). */
    public int inner(int x, int y) {
        if (x < 0 || y < 0 || x >= w || y >= h) return 0;
        if (inner == null) {
            inner = new byte[w * h];
            for (int pass = 0; pass < 2; pass++) for (int[] q : hollows) if (q.length > 4) for (int i = Math.max(0, q[0]); i <= Math.min(w - 1, q[2]); i++) for (int j = Math.max(0, q[1]); j <= Math.min(h - 1, q[3]); j++) {
                boolean in = false; for (int k = j - 1; k >= 0 && k > j - 16 && !in; k--) in = rock(i, k);
                if (!in) { int l = 1, r = 1; while (l < 8 && !rock(i - l, j)) l++; while (r < 8 && !rock(i + r, j)) r++; in = l + r <= 7; }
                if (!in) in = j > 0 && inner[(j - 1) * w + i] > 0;                                             // sotto la bocca di un pozzo
                if (!in) for (float[] t : tides) if (i >= t[0] && i < t[1] && j >= Math.floor(t[2])) in = true;      // sott'acqua
                if (in) inner[j * w + i] = (byte) q[4];
            }
        }
        return inner[y * w + x];
    }
    /** Vani dentro il legno {x0, y0, x1, y1} compresi: dietro si vede la parete interna. */
    public final List<int[]> hollows = new ArrayList<int[]>();
    /** Massi {colonna, riga in cima, larghezza, altezza}; pali e telai di legno {x, riga in alto, riga in basso}. */
    /** La cassa che nasconde il gettone {colonna, riga}, o null. */
    public int[] coinCrate;
    /** Mucchi di foglie secche {centro, riga del terreno, 0 = gemma, 1 = gettone}: si disperdono con la giravolta. */
    public final List<float[]> leaves = new ArrayList<float[]>();
    /** Masso crepato, due per due {colonna, riga in alto}: lo spacca solo il riccio di castagno che gli scoppia sopra (coinFoe), e dentro c'è il gettone. */
    public int[] cracked;
    /** Bolle di energia nell'acqua {x, y}: ci sono solo per chi è senza. */
    public final List<float[]> sparks = new ArrayList<float[]>();
    /** Salti con le gemme sulla traiettoria {colonna del bordo, riga}: li prova CheckField. */
    public final java.util.List<float[]> leaps = new java.util.ArrayList<float[]>();
    public final java.util.List<int[]> boulders = new java.util.ArrayList<int[]>();
    public final java.util.List<float[]> posts = new java.util.ArrayList<float[]>();
    /** Fiumi e stagni in cui si cade {x0, x1, pelo dell'acqua}; liane {x, y del ramo, lunghezza, ampiezza in radianti, periodo, fase}. */
    public final List<float[]> rivers = new ArrayList<float[]>(), ropes = new ArrayList<float[]>();
    /** Passerelle {x, riga, caselle, disegno}: chi ci arriva da sotto ci passa. */
    public final List<int[]> decks = new ArrayList<int[]>();

    public boolean water(int x, int y) { return get(x, y) == WATER; }

    /** Tipi di tratto speciale: grotta a inquadratura fissa, tratto con la camera che segue in verticale (acqua, crepacci), altro. */
    public static final int SEC_FIXED = 0, SEC_FOLLOW = 1, SEC_OPEN = 2;
    /** Che tratto è (quarto valore di sections): ognuno compare in un solo livello. */
    public static final int D_CAVE = 1, D_CREVASSE = 2, D_LAKE = 3, D_CRUMBLE = 4, D_PILLARS = 5, D_STREAM = 6, D_WELL = 7, D_POND = 8, D_SPRINGS = 9;

    /** Tipo del tratto speciale che contiene la colonna x, o -1. */
    public int sectionKind(float x) {
        for (int[] s : sections) if (x >= s[0] && x < s[1] + 1) return s[2];
        return -1;
    }

    /** La colonna x sta in un tratto speciale? */
    public boolean inSection(int x) {
        for (int[] s : sections) if (x >= s[0] - 2 && x <= s[1] + 2) return true;
        return false;
    }

    public Level(int w, int h) {
        this.w = w;
        this.h = h;
        t = new char[w * h];
        java.util.Arrays.fill(t, EMPTY);
        surfaceH = h;
    }

    /** Apre n colonne di prato (dalla riga row in giù) alla colonna c: tutto quello che sta a destra slitta. */
    void insert(int c, int n, int row) {
        char[] q = new char[(w + n) * h];
        for (int y = 0; y < h; y++) {
            System.arraycopy(t, y * w, q, y * (w + n), c); System.arraycopy(t, y * w + c, q, y * (w + n) + c + n, w - c);
            for (int x = c; x < c + n; x++) q[y * (w + n) + x] = y >= row && y < surfaceH ? GROUND : EMPTY;
        }
        t = q; w += n;
        if (flagX >= c) flagX += n;
        if (coin != null && coin[0] >= c) coin[0] += n;
        for (float[] s : shards) if (s[0] >= c - 0.5f) s[0] += n;
        for (float[] e : enemies) if (e[0] >= c) { e[0] += n; if (e.length > 4 && e[4] > e[3]) { e[3] += n; e[4] += n; } }
        for (float[] s : thorns) if (s[0] >= c) s[0] += n;
        for (int[] s : darkRects) if (s[0] >= c) { s[0] += n; s[2] += n; }
        for (int[] s : sections) if (s[0] >= c) { s[0] += n; s[1] += n; }
        if (underX0 >= c) { underX0 += n; underX1 += n; }
        for (float[] r : routes) for (int i = 1; i < r.length; i += 2) if (r[i] >= c) r[i] += n;
    }

    /** Aggiunge righe sotto (vuote): il sottosuolo delle sezioni in grotta. */
    public void growDown(int rows) {
        char[] n = new char[w * (h + rows)];
        java.util.Arrays.fill(n, EMPTY);
        System.arraycopy(t, 0, n, 0, t.length);
        t = n;
        h += rows;
        deep = !tall;
    }

    /** La colonna x ha un sottosuolo percorribile (una grotta)? Altrove cadere sotto la superficie è un burrone. */
    public boolean underground(float x) {
        return x >= underX0 && x < underX1 + 1;
    }

    public char get(int x, int y) {
        if (x < 0 || x >= w) return STONE;       // muri invisibili ai bordi
        if (y < 0 || y >= h) return EMPTY;       // sopra: cielo; sotto: precipizio
        return t[y * w + x];
    }

    public void set(int x, int y, char c) {
        if (x >= 0 && x < w && y >= 0 && y < h) t[y * w + x] = c;
    }

    /**
     * Chiude il fine livello: un muro altissimo che comincia esattamente dove comincia il portone (largo tre caselle, da flagX - 1) e va fino
     * al bordo, sopra il portone (non si scavalca con il salto) e, dopo il portone, giù fino a terra; battenti chiusi (casella DOOR).
     */
    public void sealEnd() {
        if (tall) {                                             // in cielo il muro oltre il portone c'è ma non si vede: niente torri di pietra
            for (int y = 0; y < flagBaseY; y++) for (int x = flagX - 1; x < w; x++) if (y < flagBaseY - 3 || x > flagX + 1) set(x, y, classic ? STONE : UNDER);
            for (int y = flagBaseY - 3; y < flagBaseY; y++) set(flagX, y, DOOR);
            return;
        }
        for (int y = 0; y <= flagBaseY - 4; y++) for (int x = Math.max(0, flagX - 1); x < w; x++) if (get(x, y) != FAKE_GROUND) set(x, y, STONE);      // (una stanza segreta nella torre resta)
        for (int y = flagBaseY - 3; y < flagBaseY; y++) {
            set(flagX, y, DOOR);
            for (int x = flagX + 2; x < w; x++) set(x, y, STONE);
        }
    }

    public boolean solid(int x, int y) {
        char c = get(x, y);
        return c != EMPTY && c != FAKE && c != FAKE_GROUND && c != SLOPE_UP && c != SLOPE_DN && c != WATER && c != QUICK && c != CLOUD && (c < SLOPE_U1 || c > SLOPE_D2);
    }

    public boolean slope(int x, int y) {
        char c = get(x, y);
        return c == SLOPE_UP || c == SLOPE_DN || c >= SLOPE_U1 && c <= SLOPE_D2;
    }

    /** Ci si può stare sopra: casella solida o pendio (per chi cerca il terreno: nemici, nuvole, corvi). */
    public boolean ground(int x, int y) {
        return solid(x, y) || slope(x, y);
    }

    /** Cima della colonna di terra piena fino in fondo (senza pendii sopra), o -1. */
    private int fullTop(int x) {
        if (get(x, h - 1) != GROUND) return -1;
        int g = h - 1;
        while (g - 1 >= 0 && get(x, g - 1) == GROUND) g--;
        return g - 1 >= 0 && get(x, g - 1) != EMPTY ? -1 : g;
    }

    /** Cima di una colonna di terra piena fino in fondo, pendio compreso (la riga del pendio se c'è), o -1. */
    private int colTop(int x) {
        if (x < 0 || x >= w || get(x, h - 1) != GROUND) return -1;
        int g = h - 1;
        while (g - 1 >= 0 && get(x, g - 1) == GROUND) g--;
        if (g - 1 >= 0 && slope(x, g - 1)) return g - 2 < 0 || get(x, g - 2) == EMPTY ? g - 1 : -1;
        return g - 1 >= 0 && get(x, g - 1) != EMPTY ? -1 : g;
    }

    /**
     * Le scalinate a gradini stretti (pendio, uno o due passi in piano, pendio un gradino più su) diventano una rampa unica: il
     * pendio di sotto si accosta a quello di sopra e il tratto piano in mezzo scende alla quota di sotto. Così non restano
     * zig-zag d'erba agli angoli. Si lavora dalla cima della scalinata in giù, finché non cambia più nulla.
     */
    private void smoothStairs(int x0, int x1, java.util.List<float[]> fixed, float[] dy) {
        for (int pass = 0; pass < 6; pass++) {
            boolean changed = false;
            for (int dir = 1; dir >= -1; dir -= 2) {                  // salite (il gradino alto è a destra), poi discese (a sinistra)
                char sl = dir > 0 ? SLOPE_UP : SLOPE_DN;
                for (int i = 0; i <= x1 - x0; i++) {
                    int x = dir > 0 ? x1 - i : x0 + i;                 // dalla cima in giù
                    int r = colTop(x);
                    if (r < 0 || get(x, r) != sl || underground(x) || inSection(x)) continue;
                    for (int k = 1; k <= 2; k++) {
                        int nx = x + dir * (k + 1);
                        boolean ok = colTop(nx) == r - 1 && get(nx, r - 1) == sl && !underground(nx) && !inSection(nx);
                        for (int m = 1; m <= k && ok; m++) ok = colTop(x + dir * m) == r && get(x + dir * m, r) == GROUND;
                        for (int m = 0; m <= k + 1 && ok; m++) ok = !nearFixed(fixed, x + dir * m);
                        if (!ok) continue;
                        set(x, r, EMPTY); dy[x] += 0.5f;
                        for (int m = 1; m < k; m++) { set(x + dir * m, r, EMPTY); dy[x + dir * m] += 1f; }
                        set(x + dir * k, r, sl); dy[x + dir * k] += 0.5f;
                        changed = true;
                        break;
                    }
                }
            }
            if (!changed) break;
        }
    }

    private static boolean nearFixed(java.util.List<float[]> fixed, int x) {
        for (float[] f : fixed) if (Math.abs((int) Math.floor(f[0]) - x) <= 1) return true;
        return false;
    }

    /** Quota (riga, in caselle, verso il basso) della superficie del pendio in (tx, ty) alla x data; NaN se lì non c'è un pendio. */
    public float slopeTop(int tx, int ty, float x) {
        char c = get(tx, ty);
        float f = Math.max(0f, Math.min(1f, x - tx));
        if (c == SLOPE_UP) return ty + 1f - f;
        if (c == SLOPE_DN) return ty + f;
        if (c == SLOPE_U1) return ty + 1f - 0.5f * f;
        if (c == SLOPE_U2) return ty + 0.5f - 0.5f * f;
        if (c == SLOPE_D1) return ty + 0.5f * f;
        if (c == SLOPE_D2) return ty + 0.5f + 0.5f * f;
        return Float.NaN;
    }

    /**
     * Salite e discese: nei tratti di terreno pieno e sgombro (niente sopra per sei righe, nessun nemico, gemma, getto, rovo o gettone
     * vicino, lontano dalla partenza e dal portone) alza ogni tanto un poggio o scava una conca, con pendii a 45 gradi ai due lati.
     * Sempre uguale per lo stesso livello. Lascia anche dei tratti dritti: un dosso ogni tanto, non un'ondulazione continua.
     */
    public void addRelief(long seed) {
        if (Boolean.getBoolean("noRelief")) return;            // solo per le prove da PC: confronto col livello originale
        int[] top = new int[w], clr = new int[w];
        boolean[] ok = new boolean[w];
        for (int x = 0; x < w; x++) {
            int g = h - 1;                                    // cima del terreno pieno fino in fondo
            if (get(x, g) != GROUND) { top[x] = -1; continue; }
            while (g - 1 >= 0 && get(x, g - 1) == GROUND) g--;
            top[x] = g;
            int c = 0;                                        // righe libere sopra il terreno (fino a 6)
            while (c < 6 && g - 1 - c >= 0 && get(x, g - 1 - c) == EMPTY) c++;
            clr[x] = c;
            ok[x] = g >= 8 && h - g >= 2 && c >= 2;           // almeno due righe libere: una conca ci sta sempre
        }
        int lo = (int) startX + 5, hi = flagX - 10;
        for (int x = 0; x < w; x++) if (x < lo || x > hi || underground(x) || underground(x - 3) || underground(x + 3) || inSection(x - 2) || inSection(x + 2)) ok[x] = false;   // sopra le grotte e nei tratti speciali niente pendii
        for (float[] e : enemies) {                           // dove nasce un nemico il terreno resta com'è (i pendii li sa percorrere)
            int ex = (int) Math.floor(e[0]);
            for (int x = Math.max(0, ex - 1); x <= Math.min(w - 1, ex + 2); x++) ok[x] = false;
        }
        java.util.List<float[]> fixed = new java.util.ArrayList<float[]>(jets);
        fixed.addAll(thorns);
        for (float[] sp : fixed) for (int x = (int) Math.floor(sp[0]) - 1; x <= (int) Math.floor(sp[0]) + 1; x++) if (x >= 0 && x < w) ok[x] = false;
        float[] dy = new float[w];                            // di quanto cambia la quota del terreno in ogni colonna (per spostare le gemme)
        // i gradini di terra alti una casella diventano pendii: le scalinate diventano rampe, la collina a scalini una collina vera
        int[] t0s = new int[w];
        for (int c = 0; c < w; c++) t0s[c] = fullTop(c);
        for (int c = Math.max(1, lo - 4); c < Math.min(w - 2, hi + 4); c++) {
            int t0 = t0s[c], t1 = t0s[c + 1];
            if (t0 < 0 || t1 < 0 || nearFixed(fixed, c) || nearFixed(fixed, c + 1)) continue;
            // dalla parte bassa ci si arriva in piano (o da un altro gradino che diventa pendio), non da un muro o da un burrone
            boolean lowUp = t0s[c - 1] == t0 || t0s[c - 1] == t0 + 1, lowDn = c + 2 < w && (t0s[c + 2] == t1 || t0s[c + 2] == t1 + 1);
            if (t1 == t0 - 1 && lowUp && get(c, t0 - 1) == EMPTY && get(c, t0 - 2) == EMPTY && get(c, t0 - 3) == EMPTY) {
                set(c, t0 - 1, SLOPE_UP);                    // salita: sopra la colonna bassa, accanto al gradino
                dy[c] = -0.5f;
            } else if (t1 == t0 + 1 && lowDn && get(c + 1, t1 - 1) == EMPTY && get(c + 1, t1 - 2) == EMPTY && get(c + 1, t1 - 3) == EMPTY) {
                set(c + 1, t1 - 1, SLOPE_DN);                // discesa: sopra la colonna bassa dopo il gradino
                dy[c + 1] = -0.5f;
            }
        }
        for (int c = 0; c < w; c++) if (fullTop(c) < 0) ok[c] = false;     // le colonne dei nuovi pendii non si toccano più
        java.util.Random r = new java.util.Random(seed);
        int x = lo;
        while (x < hi) {
            if (!ok[x]) { x++; continue; }
            int e = x;                                        // tratto dritto e sgombro: stessa quota
            while (e + 1 < w && ok[e + 1] && top[e + 1] == top[x]) e++;
            int len = e - x + 1;
            if (len < 10) { x = e + 1; continue; }       // tre colonne dritte ai due lati: mai un pendio sul ciglio di un burrone o di un gradino
            int hgt = len >= 16 && r.nextFloat() < 0.4f ? 2 : 1;
            int room = len - 6;                               // spazio utile, tolti i tre margini per parte
            if (room < 2 * hgt + 2) hgt = 1;
            int flat = 2 + r.nextInt(Math.max(1, Math.min(8, room - 2 * hgt - 1)));
            int a = x + 3 + r.nextInt(Math.max(1, room - 2 * hgt - flat + 1));      // da dove comincia
            int b = a + 2 * hgt + flat - 1;                                       // ultima colonna del dosso
            if (b > e - 3) { x = e + 1; continue; }
            int minClr = 6;
            for (int c = a; c <= b; c++) minClr = Math.min(minClr, clr[c]);
            boolean canHill = minClr >= 5, canValley = h - top[x] >= hgt + 1;     // il poggio non deve far sbattere sotto un blocco; sotto la conca resta terra
            if (!canHill && !canValley) { x = e + 1; continue; }
            boolean valley = canValley && (!canHill || r.nextFloat() < 0.45f);
            int t = top[x];
            for (int k = 0; k < hgt; k++) {
                if (!valley) {                                // poggio: si sale, si sta su, si scende
                    set(a + k, t - 1 - k, SLOPE_UP);
                    for (int y = t - k; y < t; y++) set(a + k, y, GROUND);
                    set(b - k, t - 1 - k, SLOPE_DN);
                    for (int y = t - k; y < t; y++) set(b - k, y, GROUND);
                    dy[a + k] = dy[b - k] = -(k + 0.5f);
                } else {                                      // conca: si scende, si sta giù, si risale
                    for (int y = t; y <= t + k; y++) { set(a + k, y, EMPTY); set(b - k, y, EMPTY); }
                    set(a + k, t + k, SLOPE_DN);
                    set(b - k, t + k, SLOPE_UP);
                    dy[a + k] = dy[b - k] = k + 0.5f;
                }
            }
            for (int c = a + hgt; c <= b - hgt; c++) {
                if (!valley) for (int y = t - hgt; y < t; y++) set(c, y, GROUND);
                else for (int y = t; y < t + hgt; y++) set(c, y, EMPTY);
                dy[c] = valley ? hgt : -hgt;
            }
            for (int c = a; c <= b; c++) top[c] = -1;
            x = b + 3 + r.nextInt(8);                         // poi un tratto dritto
        }
        smoothStairs(Math.max(2, lo - 4), Math.min(w - 4, hi + 4), fixed, dy);
        // le gemme e il gettone appoggiati vicino al terreno seguono la nuova quota
        java.util.List<float[]> items = new java.util.ArrayList<float[]>(shards);
        if (coin != null && coinFoe < 0) items.add(coin);
        for (float[] it : items) {
            int c = (int) Math.floor(it[0]);
            if (c < 0 || c >= w || dy[c] == 0) continue;
            int g = h - 1;
            while (g - 1 >= 0 && get(c, g - 1) != EMPTY) g--;
            float orig = g - dy[c];                           // quota di prima del terreno in quella colonna
            if (it[1] > orig - 4.5f && it[1] < orig + 0.5f) it[1] += dy[c];
        }
    }
}
