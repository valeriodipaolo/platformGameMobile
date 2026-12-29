package com.valeriodipaolo.platformgame.core;

/** La prima schermata: storia o livelli liberi, l'aspetto del protagonista. Dietro scorre piano la mappa. */
public final class HomeBoard extends Board {
    private final Story story;
    /** Si sta chiedendo conferma per ricominciare la storia. */
    private boolean asking;

    public HomeBoard(Story story) { this.story = story; }

    private float s() { return h / 12f; }
    private float bx() { return w * 0.42f; }
    private float bw() { return w * 0.50f; }
    private float by(int i) { return (4.5f + 2.65f * i) * s(); }
    private float bh() { return 2.2f * s(); }
    private float sy() { return 10.25f * s(); }
    private float sh() { return 1.05f * s(); }
    private float sw() { return (bw() - 0.8f * s()) / 3f; }
    private float sx(int i) { return bx() + i * (sw() + 0.4f * s()); }

    @Override public void draw(Painter p) {
        float s = s(), span = StoryRoad.WIDE * h, off = (time * 0.018f * h) % (span * Levels.GROUPS.length);
        for (int k = (int) (off / span); k * span < off + w; k++) p.image(Img.MAP + k % Levels.GROUPS.length, k * span - off, 0, span + 1f, h, false, 1f);
        p.rect(0, 0, w, h, 0x8C081420);
        p.text("ROBO JUMP", bx() + bw() / 2, 2.75f * s, 2.0f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        p.rect(bx() + bw() * 0.2f, 3.35f * s, bw() * 0.6f, 0.08f * s, 0xFFFFC93C);
        hero(p, w * 0.21f, 10.6f * s, 7.4f * s, -1f, false);
        int n = story.count(), here = story.here();
        button(p, bx(), by(0), bw(), bh(), s, "", 0f, 0xFF2E7D32, 0);
        p.text("STORIA", bx() + bw() / 2, by(0) + 1.15f * s, 0.95f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        p.text(n == 0 ? "Un livello dopo l'altro, dalla mappa" : n >= Levels.ORDER.length ? "Finita! Restano gemme e gettoni da trovare" : "Livello " + (here + 1) + "  \u00B7  " + Levels.GROUP_NAMES[StoryRoad.groupOf(here)], bx() + bw() / 2, by(0) + 1.78f * s, 0.44f * s, Painter.ALIGN_CENTER, 0xFFC8F0CB);
        button(p, bx(), by(1), bw(), bh(), s, "", 0f, 0xFF1F5F8B, 0);
        p.text("LIVELLI", bx() + bw() / 2, by(1) + 1.15f * s, 0.95f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        p.text("Si gioca quello che si vuole", bx() + bw() / 2, by(1) + 1.78f * s, 0.44f * s, Painter.ALIGN_CENTER, 0xFFC4E3F6);
        if (asking) {
            p.text("Cancellare livelli, gettoni e abilit\u00E0 della storia?", bx(), sy() - 0.18f * s, 0.42f * s, Painter.ALIGN_LEFT, 0xFFFFE082);
            button(p, sx(0), sy(), sw(), sh(), s, "S\u00CC, CANCELLA", 0.38f, 0xFFB23B2E, 0xFFFFFFFF);
            button(p, sx(1), sy(), sw(), sh(), s, "NO", 0.38f, 0xFF37474F, 0xFFFFFFFF);
            return;
        }
        button(p, sx(0), sy(), sw(), sh(), s, "Aspetto: " + Skin.NAMES[Skin.hero], 0.36f, 0xFF2E2A50, 0xFFFFFFFF);
        button(p, sx(1), sy(), sw(), sh(), s, Debug.on ? "Debug acceso" : "Debug spento", 0.36f, Debug.on ? 0xFFC4511F : 0xFF37474F, 0xFFFFFFFF);
        if (n > 0 || story.level(Story.SPIN) + story.level(Story.JUMP) > 0) button(p, sx(2), sy(), sw(), sh(), s, "Storia da capo", 0.36f, 0xFF37474F, 0xFFFFFFFF);
    }

    @Override public int near() { return (int) (time * 0.018f / StoryRoad.WIDE) % Levels.GROUPS.length; }

    @Override public int tap(float x, float y) {
        float m = 0.15f * s();
        if (asking) { if (in(x, y, sx(0), sy(), sw(), sh(), m)) story.reset(); asking = false; return NOTHING; }
        for (int i = 0; i < 2; i++) if (in(x, y, bx(), by(i), bw(), bh(), m)) return i == 0 ? STORY : FREE;
        if (in(x, y, sx(0), sy(), sw(), sh(), m)) { Skin.hero = (Skin.hero + 1) % Skin.COUNT; return SETTINGS; }
        if (in(x, y, sx(1), sy(), sw(), sh(), m)) { Debug.on = !Debug.on; return SETTINGS; }
        if (in(x, y, sx(2), sy(), sw(), sh(), m) && (story.count() > 0 || story.level(Story.SPIN) + story.level(Story.JUMP) > 0)) asking = true;
        return NOTHING;
    }

    @Override public boolean back() { if (!asking) return false; asking = false; return true; }
}
