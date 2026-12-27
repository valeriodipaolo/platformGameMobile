package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Painter;

import java.util.Random;

/**
 * Tre cose sempre distinte: l'obiettivo, che fa superare il livello; le gemme, da raccogliere una per una; il gettone, nascosto in un punto segreto.
 * Un minigioco 3D: regole, percorso e scena suoi, con i comandi di sempre. World3D gli passa i comandi e tiene vite, gemma e gettone; Scene3D gli lascia
 * tutto il disegno. Prima di cominciare c'è un cartello con le istruzioni: si parte toccando un comando qualunque.
 */
public abstract class Mini3 {
    protected final World3D w;
    final Random rnd = new Random();
    public boolean waiting = true;
    /** Da quanto si vede il cartello; tempo di gioco vero; tempo che scorre sempre (animazioni). */
    public float shown, clock, time;
    /** Comandi di questo passo; jumpHit e spinHit = appena premuti. */
    float joyX, joyY;
    boolean jump, spin, jumpHit, spinHit;
    /** Giravolta: secondi trascorsi (-1 = ferma), pausa, angolo. */
    float spinT = -1f, spinCool, spinAngle;
    static final float SPIN_T = 0.55f;

    Mini3(World3D w) { this.w = w; }

    static Mini3 of(World3D w) {
        switch (w.levelNo) {
            case 71: return new MiniRace(w);
            case 73: return new MiniFire(w);
            case 74: return new MiniFlight(w);
            default: return null;
        }
    }

    final void tick(float dt, float jx, float jy, boolean j, boolean s, boolean jh, boolean sh) {
        time += dt;
        for (int i = bursts.size() - 1; i >= 0; i--) if ((bursts.get(i)[3] += dt) > 1f) bursts.remove(i);
        if (w.state != World3D.PLAYING) { joyX = joyY = 0f; jump = spin = jumpHit = spinHit = false; idle(dt); return; }
        if (waiting) {
            shown += dt; idle(dt);
            if (shown > 0.4f && (jh || sh || Math.abs(jx) + Math.abs(jy) > 0.3f)) waiting = false;
            return;
        }
        joyX = jx; joyY = jy; jump = j; spin = s; jumpHit = jh; spinHit = sh;
        clock += dt;
        if (spinT >= 0f) { spinT += dt; spinAngle += 19f * dt; if (spinT > SPIN_T) { spinT = -1f; spinCool = 0.35f; } }
        else if (spinCool > 0f) spinCool -= dt;
        else if (sh && spins()) { spinT = 0f; spinAngle = 0f; spun(); }
        step(dt);
    }

    /** Lampi e schegge: {x, y, z, età, tipo (0 scintille, 1 botta, 2 cassa in pezzi, 3 neve, 4 acqua, 5 oro, 6 gemma che esce dalla cassa), seme}, nelle coordinate della scena. */
    final java.util.List<float[]> bursts = new java.util.ArrayList<float[]>();
    void burst(float x, float y, float z, int kind) { bursts.add(new float[] {x, y, z, 0f, kind, rnd.nextInt(9999)}); }

    abstract void step(float dt);
    /** Quello che si muove anche col cartello su o a partita finita. */
    void idle(float dt) { }
    /** Si può girare adesso? E: è partita la giravolta. */
    boolean spins() { return true; }
    void spun() { }
    /** Si riparte dopo aver perso una vita. */
    void again() { }
    abstract void render(Gfx3D g, float aspect);

    public boolean spinning() { return spinT >= 0f; }
    /** Solo destra e sinistra (due pulsanti) invece della levetta. */
    public boolean steers() { return false; }
    /** C'è il tasto del salto? */
    public boolean jumps() { return true; }
    public abstract String[] rules();
    /** In alto al centro; il conto in alto a sinistra e la sua immagine; la riga di fine partita. */
    public abstract String status();
    public String count() { return w.gems + "/" + w.gemTotal; }
    public int icon() { return com.valeriodipaolo.platformgame.core.Img.GEM + 3; }
    public abstract String summary();
    /** Il titolo quando il livello non è superato. */
    public String lostText() { return "PARTITA FINITA"; }
    void adopt(Mini3 old) { }
    /** Quello che serve in più sullo schermo. */
    public void hud(Painter p, float sw, float sh) { }

    /** Una gemma in più nel conto; con l'ultima si ha la gemma del livello. */
    final void gem(float x, float y, float z, int kind) {
        burst(x, y, z, kind); w.score += 50;
        if (++w.gems == w.gemTotal) { w.miniGem(); w.showToast("Gemma completa!"); }
    }

    /** Il conto dell'obiettivo, accanto a quello delle gemme. */
    static void counter(Painter p, float sw, float s, int img, String text, boolean done) {
        float x = 0.06f * sw + 3.35f * s, h = 0.8f * s / Math.max(1f, p.aspect(img)), wd = h * p.aspect(img);
        p.image(img, x + 0.41f * s - wd / 2, 0.73f * s - h / 2, wd, h, false, 1f);
        p.text(text, x + 0.95f * s, 0.95f * s, 0.5f * s, Painter.ALIGN_LEFT, done ? 0xFF9CFF8A : 0xFFFFFFFF);
    }

    static float clamp(float v, float a, float b) { return v < a ? a : v > b ? b : v; }
    static float smooth(float t) { t = clamp(t, 0f, 1f); return t * t * (3f - 2f * t); }
    static float hash(int i) { int h = i * 374761393 + 668265263; h = (h ^ (h >>> 13)) * 1274126177; return ((h ^ (h >>> 16)) & 0xFFFF) / 65536f; }

    /** Cartello con le istruzioni, uguale a quello dei minigiochi 2D. */
    public final void panel(Painter p, float sw, float sh, String title) {
        if (!waiting) return;
        float s = sh / 12f, wd = 15.5f * s, h = 5.3f * s, x = (sw - wd) / 2, y = 2.75f * s;
        int a = (int) (235 * Math.min(1f, shown * 5f));
        p.rect(x - 0.08f * s, y - 0.08f * s, wd + 0.16f * s, h + 0.16f * s, a << 24 | 0xFFE082);
        p.rect(x, y, wd, h, a << 24 | 0x14283A);
        p.text(title, sw / 2, y + 0.98f * s, 0.8f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
        String[] r = rules();
        for (int i = 0; i < r.length; i++) p.text(r[i], sw / 2, y + (1.85f + 0.68f * i) * s, 0.45f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        float k = 0.6f + 0.4f * (float) Math.sin(shown * 5f);
        p.text("Tocca un comando per cominciare", sw / 2, y + h - 0.32f * s, 0.42f * s, Painter.ALIGN_CENTER, (int) (255 * k) << 24 | 0xB9F6CA);
    }
}
