package com.valeriodipaolo.platformgame.core;

/**
 * La mappa della storia: la strada attraversa i dieci temi, il robot cammina da un livello all'altro. Si tocca un livello aperto per andarci, GIOCA per entrare;
 * trascinando si guarda in giro. I temi non ancora raggiunti stanno sotto le nuvole. Da qui si apre anche il pannello dove si spendono gettoni e gemme.
 */
public final class StoryMap extends Board {
    private final Story story;
    /** Dov'è il robot, in livelli (3,5 = a metà fra il quarto e il quinto), dove sta andando, e quello scelto. */
    private float pos;
    private int goal;
    public int chosen;
    private float scroll, speed, phase, wait;
    private boolean left, follow = true, placed;
    /** Il tema appena raggiunto: le sue nuvole si aprono. */
    private int fresh = -1;
    private String note;
    private float noteT = 9f;
    /** Il pannello delle abilità, e cosa si sta per comprare (-1 niente). */
    private boolean shop;
    private int asked = -1;
    /** La pagina del pannello: 0 abilità (gettoni), 1 vite (gemme). */
    private int page;
    private final float[] q = new float[2], q2 = new float[2];

    /** at = livello su cui sta il robot; onward = l'ha appena finito, e prosegue verso il successivo. */
    public StoryMap(Story story, int at, boolean onward) {
        this.story = story; at = Math.max(0, Math.min(Levels.ORDER.length - 1, at)); while (at > 0 && !story.open(at)) at--;
        pos = goal = chosen = at;
        if (onward && at + 1 < Levels.ORDER.length && story.open(at + 1)) {
            goal = chosen = at + 1; wait = 0.7f; int g = StoryRoad.groupOf(at + 1); if (g != StoryRoad.groupOf(at) && !story.done(Levels.ORDER[at + 1])) fresh = g;
        } else if (onward && at == Levels.ORDER.length - 1) say("Hai finito la storia!");
    }

    private void say(String s) { note = s; noteT = 0f; }
    private float s() { return h / 12f; }
    private float max() { return StoryRoad.WIDE * Levels.GROUPS.length * h - w; }
    private void clamp() { scroll = Math.max(0f, Math.min(max(), scroll)); }
    private float robotX() { StoryRoad.at((int) pos, pos - (int) pos, q); return q[0] * h; }

    @Override public void size(float w, float h) { super.size(w, h); if (!placed) { placed = true; scroll = robotX() - w / 2; } clamp(); }

    @Override public void step(float dt) {
        super.step(dt); noteT += dt; dt = Math.min(dt, 0.05f);
        if (wait > 0f) { wait -= dt; return; }
        if (pos != goal) {
            float left0 = Math.abs(goal - pos), want = Math.max(0.42f, left0 > 2f ? left0 * 0.22f : 0f), go = want * dt; int i = (int) Math.floor(pos); float u = pos - i;      // sempre lo stesso passo, dovunque la curva vada
            if (goal < pos && u == 0f) { i--; u = 1f; }
            StoryRoad.at(i, u, q); StoryRoad.at(i, u + (goal > pos ? 0.02f : -0.02f), q2); float v = (float) Math.hypot(q2[0] - q[0], q2[1] - q[1]) / 0.02f, d = go / Math.max(0.05f, v);
            left = q2[0] < q[0]; float was = pos; pos = goal > pos ? Math.min(goal, pos + d) : Math.max(goal, pos - d);
            if (goal > was && Math.floor(pos) > Math.floor(was)) pos = (float) Math.floor(pos); else if (goal < was && Math.ceil(pos) < Math.ceil(was)) pos = (float) Math.ceil(pos);      // si passa esattamente dai livelli
            phase += dt * Math.min(2.2f, 1.35f * want / 0.42f); follow = true;
        } else phase = 0f;
        if (follow && w > 0) { float t = robotX() - w / 2; scroll += (t - scroll) * Math.min(1f, 5f * dt); clamp(); }
        else if (Math.abs(speed) > 1f) { scroll += speed * dt; speed *= (float) Math.exp(-3.2f * dt); clamp(); }
    }

    @Override public void drag(float dx) { if (shop) return; follow = false; speed = 0f; scroll -= dx; clamp(); }
    @Override public void fling(float v) { if (!shop) speed = -v; }

    // ------------------------------------------------------------------ disegno

    private float bar() { return 1.35f * s(); }
    private float cardW() { return Math.min(w * 0.62f, 17f * s()); }
    private float cardH() { return 1.85f * s(); }
    private float cardX() { return (w - cardW()) / 2; }
    private float cardY() { return h - cardH() - 0.3f * s(); }
    private float playW() { return 3.6f * s(); }
    private float skillW() { return 3.9f * s(); }
    private float edge() { return w * 0.03f; }

    @Override public void draw(Painter p) {
        float s = s(), span = StoryRoad.WIDE * h; int n = Levels.GROUPS.length;
        for (int g = 0; g < n; g++) { float x = g * span - scroll; if (x < w && x + span > 0) p.image(Img.MAP + g, x, 0, span + 1f, h, false, 1f); }
        float node = 0.092f * h; int here = Math.round(pos);
        for (int i = 0; i < Levels.ORDER.length; i++) {
            float x = StoryRoad.X[i] * h - scroll, y = StoryRoad.Y[i] * h; if (x < -node * 2 || x > w + node * 2) continue;
            node(p, s, i, x, y, node);
        }
        for (int g = 1; g < n; g++) clouds(p, g, g * span - scroll, span);
        StoryRoad.at((int) pos, pos - (int) pos, q);
        hero(p, q[0] * h - scroll, q[1] * h - 0.028f * h, 0.135f * h, pos == goal || wait > 0f ? -1f : phase, left);
        top(p, s);
        card(p, s);
        if (noteT < 2.4f && note != null) {
            float a = Math.min(1f, (2.4f - noteT) * 3f), nw = note.length() * 0.30f * s + 1.2f * s; int al = (int) (a * 230) << 24;
            p.rect((w - nw) / 2, 1.75f * s, nw, 1.0f * s, al | 0x102030); p.text(note, w / 2, 2.43f * s, 0.5f * s, Painter.ALIGN_CENTER, (int) (a * 255) << 24 | 0xFFE082);
        }
        if (shop) shop(p, s);
    }

    private void node(Painter p, float s, int i, float x, float y, float d) {
        int id = Levels.ORDER[i]; boolean open = story.open(i), done = story.done(id);
        if (Levels.mini(id)) { float z = d * 1.62f; p.image(Img.MAP_MINI, x - z / 2, y - z / 2, z, z, false, open ? 1f : 0.65f); }
        if (open && !done) { float z = d * (1.9f + 0.22f * (float) Math.sin(time * 3.6f)); p.image(Img.MAP_GLOW, x - z / 2, y - z / 2, z, z, false, 0.85f); }
        p.image(done ? Img.MAP_DONE : open ? Img.MAP_OPEN : Img.MAP_LOCK, x - d / 2, y - d / 2, d, d, false, 1f);
        if (!open) return;
        p.text(Integer.toString(i + 1), x, y + 0.13f * s, 0.46f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        float z = 0.40f * s, by = y + d * 0.50f;                                                  // quello che si è trovato
        p.rect(x - z - 0.09f * s, by, 2 * z + 0.18f * s, z + 0.08f * s, 0xA0101C28);
        p.image(Img.GEM_FULL, x - z - 0.02f * s, by + 0.04f * s, z, z, false, story.gem(id) ? 1f : 0.22f);
        p.image(Img.COIN, x + 0.02f * s, by + 0.04f * s, z, z, false, story.coin(id) ? 1f : 0.22f);
    }

    /** Le nuvole sopra un tema non ancora raggiunto. */
    private void clouds(Painter p, int g, float x, float span) {
        float a = story.open(StoryRoad.first(g)) ? g == fresh ? Math.max(0f, 1f - Math.max(0f, time - 0.4f) / 1.8f) : 0f : 1f, m = 0.16f * h;
        if (a <= 0f || x - m > w || x + span < 0) return;
        float part = (1f - a) * 0.9f * h;
        float soft = 0.03f * h, x0 = x - 0.12f * h;                                                     // foschia: comincia piano, senza un bordo
        if (g == 1 || story.open(StoryRoad.first(g - 1)) && !(g - 1 == fresh && time < 2.2f)) { for (int i = 0; i < 12; i++) p.rect(Math.round(x0 + i * soft), 0, Math.round(x0 + (i + 1) * soft) - Math.round(x0 + i * soft), h, (int) (a * 150 * (i + 0.5f) / 12f) << 24 | 0xDDE8F6); x0 = Math.round(x0 + 12 * soft); } else x0 = x;
        float x1 = Math.max(0, x0), x2 = Math.min(w, g + 1 < Levels.GROUPS.length ? x + span : x + span + 2f); if (x2 > x1) p.rect(x1, 0, x2 - x1, h, (int) (a * 150) << 24 | 0xDDE8F6);
        for (int row = 0; row < 6; row++) for (int k = 0; k < 9; k++) {
            float r1 = rnd(g * 91 + row * 17 + k), r2 = rnd(g * 37 + row * 29 + k * 3 + 5), z = (0.46f + 0.20f * r2) * h, zh = z * 300f / 520f;
            float cx = x + (k + 0.45f + 0.5f * r1 + 0.03f * (float) Math.sin(time * 0.35f + r1 * 6.3f)) / 9f * span + 0.05f * h, cy = (row + 0.4f * r2) / 5.4f * h; cx += (cx < x + span / 2 ? -1f : 1f) * part; cy += (cy < h / 2 ? -0.5f : 0.5f) * part;
            if (cx + z / 2 < 0 || cx - z / 2 > w) continue; p.image(Img.MAP_CLOUD, cx - z / 2, cy - zh / 2, z, zh, r1 > 0.5f, a);
        }
    }
    private static float rnd(int i) { float f = (float) Math.sin(i * 127.1f + 3.7f) * 43758.547f; return f - (float) Math.floor(f); }

    private float titleW() { return 7.0f * s(); }
    private float mid() { return w * 0.455f; }
    private void top(Painter p, float s) {
        p.rect(0, 0, w, bar(), 0xD80A1826); p.rect(0, bar(), w, 0.05f * s, 0xFFFFE082);
        button(p, edge(), 0.2f * s, 2.9f * s, 0.95f * s, s, "MENU", 0.42f, 0xFF37474F, 0xFFFFFFFF);
        int g = view(), n = Levels.GROUPS[g].length, k = 0; for (int id : Levels.GROUPS[g]) if (story.done(id)) k++;
        boolean known = story.open(StoryRoad.first(g));
        float mid = mid(), tw = titleW();
        p.text(known ? Levels.GROUP_NAMES[g] + "  " + k + "/" + n : "???", mid, 0.92f * s, 0.62f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
        if (g > 0) button(p, mid - tw / 2 - 0.55f * s, 0.2f * s, 1.1f * s, 0.95f * s, s, "\u2039", 0.8f, 0xFF1F5F8B, 0xFFFFFFFF);
        if (g < Levels.GROUPS.length - 1) button(p, mid + tw / 2 - 0.55f * s, 0.2f * s, 1.1f * s, 0.95f * s, s, "\u203A", 0.8f, 0xFF1F5F8B, 0xFFFFFFFF);
        float bx = w - edge() - skillW(); boolean can = false; for (int c = 0; c < 2; c++) can |= story.affordable(c) || story.reachable(c); can |= story.reachable(Story.SPARE);
        button(p, bx, 0.2f * s, skillW(), 0.95f * s, s, "POTENZIA", 0.46f, can && Math.sin(time * 5f) > -0.2f ? 0xFFD9822B : 0xFF2E7D32, 0xFFFFFFFF);
        float cx = Hearts.count(p, bx - 0.4f * s, 0.29f * s, s, Img.COIN, story.purse(), 0xFFFFF3C4); Hearts.count(p, cx - 0.3f * s, 0.29f * s, s, Img.GEM_FULL, story.gems(), 0xFFBFF7F0);
        cx = Hearts.count(p, edge() + 5.0f * s, 0.29f * s, s, Img.HEART, story.hearts(), 0xFFFFFFFF); Hearts.count(p, edge() + 6.7f * s, 0.29f * s, s, Img.LIFE, story.lives(), 0xFFFFFFFF);
    }
    @Override public int near() { return view(); }
    /** Il tema al centro dello schermo. */
    private int view() { return StoryRoad.group((scroll + w / 2) / h); }

    private void card(Painter p, float s) {
        int id = Levels.ORDER[chosen]; float x = cardX(), y = cardY(), cw = cardW(), ch = cardH();
        panel(p, x, y, cw, ch, s);
        String name = Levels.NAMES[id].replace(" (3D)", ""); float room = cw - playW() - 1.0f * s, ts = Math.min(0.66f * s, room / (0.56f * (name.length() + 4)));
        p.text((chosen + 1) + ".  " + name, x + 0.45f * s, y + 0.85f * s, ts, Painter.ALIGN_LEFT, 0xFFFFFFFF);
        p.text(Levels.mini(id) ? "Minigioco" : Levels.is3D(id) ? "Livello 3D" : "Livello 2D", x + 0.45f * s, y + 1.47f * s, 0.42f * s, Painter.ALIGN_LEFT, 0xFF9FD8FF);
        float z = 0.62f * s, ix = x + 3.9f * s, iy = y + 1.0f * s; boolean gem = story.gem(id), coin = story.coin(id);
        p.image(Img.GEM_FULL, ix, iy, z, z, false, gem ? 1f : 0.3f); p.text(gem ? "presa" : "manca", ix + 0.72f * s, y + 1.47f * s, 0.38f * s, Painter.ALIGN_LEFT, gem ? 0xFF9CFFF0 : 0xFF8FA3B2);
        p.image(Img.COIN, ix + 2.35f * s, iy, z, z, false, coin ? 1f : 0.3f); p.text(coin ? "preso" : "manca", ix + 3.07f * s, y + 1.47f * s, 0.38f * s, Painter.ALIGN_LEFT, coin ? 0xFFFFE9A0 : 0xFF8FA3B2);
        button(p, x + cw - playW() - 0.25f * s, y + 0.27f * s, playW(), ch - 0.54f * s, s, "GIOCA", 0.72f, 0xFF2E7D32, 0xFFFFFFFF);
    }

    // ------------------------------------------------------------------ abilità

    private float px() { return (w - pw()) / 2; }
    private float pw() { return Math.min(w * 0.92f, 23f * s()); }
    private float py() { return 1.0f * s(); }
    private float ph() { return 10.2f * s(); }
    private float rowY(int k) { return py() + (1.75f + 4.1f * k) * s(); }
    private float cellX(int i) { return px() + 5.0f * s() + i * (cellW() + 0.3f * s()); }
    private float cellW() { return (pw() - 5.5f * s() - 0.6f * s()) / 3f; }
    private float cellH() { return 3.75f * s(); }

    private float tabX(int i) { return px() + 0.4f * s() + i * 5.2f * s(); }
    private float gemW() { return (pw() - 1.6f * s()) / 3f; }
    private float gemX(int i) { return px() + 0.4f * s() + i * (gemW() + 0.4f * s()); }
    private float gemH() { return ph() - 2.15f * s(); }
    private static final String[] TABS = {"ABILIT\u00C0", "VITE"}, GEM_NAMES = {"Punti vita", "Vite", "Vite extra"};
    private static final String[] GEM_WHAT = {"I colpi e le cadute che reggi prima di perdere una vita. Tornano pieni a ogni livello e a ogni vita.", "Quante volte puoi riprendere dall'ultimo punto sicuro. Tornano tutte a ogni livello.", "Si usano finite le altre, e una volta usate non tornano. Si pagano con le gemme riprese rigiocando i livelli."};

    private void shop(Painter p, float s) {
        p.rect(0, 0, w, h, 0xA0081018); panel(p, px(), py(), pw(), ph(), s);
        for (int i = 0; i < 2; i++) button(p, tabX(i), py() + 0.35f * s, 4.9f * s, 1.05f * s, s, TABS[i], 0.56f, page == i ? 0xFF2E7D32 : 0xFF263845, page == i ? 0xFFFFFFFF : 0xFF9FB4C4);
        button(p, px() + pw() - 3.0f * s, py() + 0.4f * s, 2.6f * s, 0.95f * s, s, "CHIUDI", 0.42f, 0xFF37474F, 0xFFFFFFFF);
        float cx = px() + pw() - 3.4f * s, ty = py() + 1.05f * s;
        if (page == 0) p.text(story.purse() + (story.purse() == 1 ? " gettone" : " gettoni"), cx, ty, 0.55f * s, Painter.ALIGN_RIGHT, 0xFFFFF3C4);
        else { p.text(story.gems() + (story.gems() == 1 ? " gemma" : " gemme"), cx, ty - 0.22f * s, 0.5f * s, Painter.ALIGN_RIGHT, 0xFFBFF7F0); p.text(story.again() + (story.again() == 1 ? " ripresa" : " riprese"), cx, ty + 0.36f * s, 0.42f * s, Painter.ALIGN_RIGHT, 0xFFFFE082); gems(p, s); return; }
        for (int k = 0; k < 2; k++) {
            float y = rowY(k), z = 2.0f * s; int have = story.level(k);
            p.image(k == Story.SPIN ? Img.BTN_SPIN : Img.BTN_JUMP, px() + 1.45f * s, y + 0.35f * s, z, z, false, have > 0 ? 1f : 0.45f);
            p.text(Story.NAMES[k], px() + 2.45f * s, y + 3.05f * s, 0.52f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
            for (int i = 0; i < Story.COST[k].length; i++) {
                float x = cellX(i), cw = cellW(), ch = cellH(); boolean own = i < have, next = i == have, can = next && story.affordable(k);
                p.rect(x, y, cw, ch, own ? 0xFF6FCF80 : can ? 0xFFFFC93C : 0xFF4A5A68); p.rect(x + 0.05f * s, y + 0.05f * s, cw - 0.1f * s, ch - 0.1f * s, own ? 0xFF1B4A2B : 0xFF1A2C3C);
                p.text("Livello " + (i + 1), x + cw / 2, y + 0.72f * s, 0.46f * s, Painter.ALIGN_CENTER, own ? 0xFFC8F0CB : next ? 0xFFFFFFFF : 0xFF8FA3B2);
                String[] t = lines(Story.WHAT[k][i], (int) (cw / (0.222f * s))); for (int j = 0; j < t.length; j++) p.text(t[j], x + cw / 2, y + (1.27f + 0.47f * j) * s, 0.37f * s, Painter.ALIGN_CENTER, own || next ? 0xFFD5ECFA : 0xFF7C8E9C);
                float by = y + ch - 1.05f * s;
                if (own) p.text("Presa", x + cw / 2, by + 0.65f * s, 0.42f * s, Painter.ALIGN_CENTER, 0xFF9CFF8A);
                else if (can && asked == k) button(p, x + 0.3f * s, by, cw - 0.6f * s, 0.82f * s, s, "CONFERMA", 0.42f, 0xFFD9822B, 0xFFFFFFFF);
                else if (can) { button(p, x + 0.3f * s, by, cw - 0.6f * s, 0.82f * s, s, "COMPRA:  " + Story.COST[k][i] + "        ", 0.42f, 0xFF2E7D32, 0xFFFFFFFF); p.image(Img.COIN, x + cw / 2 + (Story.COST[k][i] > 9 ? 1.18f : 1.08f) * s, by + 0.14f * s, 0.54f * s, 0.54f * s, false, 1f); }
                else { p.text(Integer.toString(Story.COST[k][i]), x + cw / 2 - 0.12f * s, by + 0.65f * s, 0.5f * s, Painter.ALIGN_RIGHT, 0xFFB9A978); p.image(Img.COIN, x + cw / 2 + 0.05f * s, by + 0.17f * s, 0.56f * s, 0.56f * s, false, 0.55f); }
            }
        }
    }
    /** La pagina delle gemme: punti vita, vite, vite extra. */
    private void gems(Painter p, float s) {
        for (int k = 0; k < 3; k++) {
            float x = gemX(k), y = py() + 1.75f * s, cw = gemW(), ch = gemH(), z = 1.9f * s; boolean can = story.reachable(k); int have = k == Story.HEARTS ? story.hearts() : k == Story.LIVES ? story.lives() : story.spare(), cost = story.next(k);
            p.rect(x, y, cw, ch, can ? 0xFFFFC93C : 0xFF4A5A68); p.rect(x + 0.05f * s, y + 0.05f * s, cw - 0.1f * s, ch - 0.1f * s, 0xFF1A2C3C);
            p.image(k == Story.HEARTS ? Img.HEART : k == Story.LIVES ? Img.LIFE : Img.LIFE_EXTRA, x + cw / 2 - z - 0.1f * s, y + 0.4f * s, z, z, false, 1f);
            p.text(Integer.toString(have), x + cw / 2 + 0.35f * s, y + 1.95f * s, 1.6f * s, Painter.ALIGN_LEFT, k == Story.SPARE ? 0xFFFFE082 : 0xFFFFFFFF);
            p.text(GEM_NAMES[k], x + cw / 2, y + 3.05f * s, 0.6f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
            String[] t = lines(GEM_WHAT[k], (int) (cw / (0.215f * s))); for (int j = 0; j < t.length; j++) p.text(t[j], x + cw / 2, y + (3.75f + 0.5f * j) * s, 0.39f * s, Painter.ALIGN_CENTER, 0xFFD5ECFA);
            float by = y + ch - 1.45f * s; String b = asked == 10 + k ? "CONFERMA" : "+1   PER   " + cost + (k == Story.SPARE ? " RIPRESA" : cost == 1 ? " GEMMA" : " GEMME");
            button(p, x + 0.35f * s, by, cw - 0.7f * s, 1.1f * s, s, b, 0.44f, !can ? 0xFF33424F : asked == 10 + k ? 0xFFD9822B : 0xFF2E7D32, can ? 0xFFFFFFFF : 0xFF8FA3B2);
        }
    }
    /** Va a capo fra le parole ogni n lettere circa. */
    private static String[] lines(String t, int n) {
        java.util.List<String> l = new java.util.ArrayList<String>(); String c = "";
        for (String word : t.split(" ")) { if (c.length() > 0 && c.length() + 1 + word.length() > n) { l.add(c); c = word; } else c = c.length() == 0 ? word : c + " " + word; }
        l.add(c); return l.toArray(new String[0]);
    }

    // ------------------------------------------------------------------ tocchi

    @Override public int tap(float x, float y) {
        float s = s(), m = 0.15f * s;
        if (shop) { shopTap(x, y, m); return NOTHING; }
        if (y < bar() + 0.1f * s) {
            if (x < edge() + 3.1f * s) return HOME;
            if (x > w - edge() - skillW() - 0.2f * s) { shop = true; asked = -1; return NOTHING; }
            float mid = mid(), tw = titleW(); int g = view();
            if (Math.abs(x - (mid - tw / 2)) < 1.1f * s && g > 0) look(g - 1); else if (Math.abs(x - (mid + tw / 2)) < 1.1f * s && g < Levels.GROUPS.length - 1) look(g + 1);
            return NOTHING;
        }
        if (in(x, y, cardX(), cardY(), cardW(), cardH(), 0f)) return x > cardX() + cardW() - playW() - 0.5f * s ? PLAY : NOTHING;
        int hit = -1; float best = 0.075f * h;
        for (int i = 0; i < Levels.ORDER.length; i++) { float d = (float) Math.hypot(StoryRoad.X[i] * h - scroll - x, StoryRoad.Y[i] * h + 0.01f * h - y); if (d < best) { best = d; hit = i; } }
        if (hit < 0) return NOTHING;
        if (!story.open(hit)) { say("Prima si finisce il livello " + (story.here() + 1)); return NOTHING; }
        if (hit == chosen && pos == hit) return PLAY;
        chosen = goal = hit; wait = 0f; follow = true; return NOTHING;
    }
    private void look(int g) { follow = false; speed = 0f; scroll = (g + 0.5f) * StoryRoad.WIDE * h - w / 2; clamp(); }

    private void shopTap(float x, float y, float m) {
        for (int i = 0; i < 2; i++) if (in(x, y, tabX(i), py() + 0.35f * s(), 4.9f * s(), 1.05f * s(), m)) { page = i; asked = -1; return; }
        if (page == 1) for (int k = 0; k < 3; k++) {
            if (!in(x, y, gemX(k), py() + 1.75f * s(), gemW(), gemH(), 0f)) continue;
            if (!story.reachable(k)) asked = -1; else if (asked == 10 + k) { story.trade(k); asked = -1; } else asked = 10 + k;
            return;
        }
        if (page == 0) for (int k = 0; k < 2; k++) for (int i = 0; i < Story.COST[k].length; i++) {
            if (!in(x, y, cellX(i), rowY(k), cellW(), cellH(), 0f)) continue;
            if (i != story.level(k) || !story.affordable(k)) asked = -1; else if (asked == k) { story.buy(k); asked = -1; } else asked = k;
            return;
        }
        asked = -1;
        if (!in(x, y, px(), py(), pw(), ph(), m) || in(x, y, px() + pw() - 3.0f * s(), py() + 0.4f * s(), 2.6f * s(), 0.95f * s(), m)) shop = false;
    }

    @Override public boolean back() { if (!shop) return false; shop = false; return true; }
}
