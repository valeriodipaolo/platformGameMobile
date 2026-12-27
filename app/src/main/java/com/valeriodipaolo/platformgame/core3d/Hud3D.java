package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Controls;
import com.valeriodipaolo.platformgame.core.Img;
import com.valeriodipaolo.platformgame.core.Painter;

/** Scritte, pulsanti e joystick sopra la scena 3D. */
public final class Hud3D {
    private static final int WHITE = 0xFFFFFFFF;

    /** Raggio del joystick in pixel. */
    public static float joyRadius(float sw, float sh) { return 0.17f * sh; }
    public static float joyHomeX(float sw, float sh) { return 0.05f * sw + joyRadius(sw, sh); }
    public static float joyHomeY(float sw, float sh) { return sh - 0.07f * sh - joyRadius(sw, sh); }


    /**
     * joyActive: un dito sta usando il joystick, con centro (joyCx, joyCy) e spostamento (joyDx, joyDy) da -1 a 1.
     * error: messaggio da mostrare se la grafica 3D non parte.
     */
    public void draw(World3D w, Painter p, float sw, float sh, boolean joyActive, float joyCx, float joyCy,
                     float joyDx, float joyDy, String error) {
        float s = sh / 12f;
        if (w.loading < 1f && error == null) {      // caricamento: titolo del livello e barra, finché tutto è pronto sulla scheda grafica
            p.rect(0, 0, sw, sh, 0xFF14161C);
            p.text(com.valeriodipaolo.platformgame.core.Levels.title(w.levelNo), sw / 2, sh * 0.46f, 0.75f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
            float bw = 0.36f * sw, bh = 0.16f * s, bx = (sw - bw) / 2, by = sh * 0.56f;
            p.rect(bx, by, bw, bh, 0xFF343842);
            p.rect(bx, by, bw * Math.max(0.03f, Math.min(1f, w.loading)), bh, 0xFFFFC94D);
            p.text("Caricamento", sw / 2, by + 0.95f * s, 0.38f * s, Painter.ALIGN_CENTER, 0xFF9AA0AC);
            return;
        }
        float fd = w.fade();                        // dissolvenza nel buio del portone
        if (fd > 0) p.rect(0, 0, sw, sh, ((int) (fd * 255) << 24));
        float m = 0.06f * sw, ts = 0.5f * s, base = 0.95f * s;
        int ci = w.mini != null ? w.mini.icon() : Img.GEM + 3;
        float ih = 0.78f * s / Math.max(1f, p.aspect(ci));
        p.image(ci, m, 0.34f * s + (0.78f * s - ih) / 2, 0.78f * s, ih, false, 1);
        p.text(w.mini != null ? w.mini.count() : w.gems + "/" + w.gemTotal, m + 0.9f * s, base, ts, Painter.ALIGN_LEFT, WHITE);
        float ix = m, iy = 1.3f * s, isz = 0.85f * s;
        p.image(Img.COIN, ix, iy, isz, isz, false, w.coinOwned ? 1f : 0.35f);
        p.image(Img.GEM_FULL, ix + isz * 1.25f, iy, isz, isz, false, w.gemOwned ? 1f : 0.4f);
        p.text(com.valeriodipaolo.platformgame.core.Levels.title(w.levelNo), sw / 2, base - 0.52f * s, 0.3f * s, Painter.ALIGN_CENTER, 0xFFFFE082);   // numero e nome del livello
        p.text(w.mini != null ? w.mini.status() : "PUNTI " + w.score, sw / 2, base, ts, Painter.ALIGN_CENTER, WHITE);
        if (com.valeriodipaolo.platformgame.core.Debug.on) {
            int cs = w.debugCoinState();
            p.text("DEBUG  ·  gemme saltate: " + w.debugSkipped() + "  ·  gettone: " + (cs == 2 ? "preso" : cs == 1 ? "SALTATO" : "davanti"),
                    sw / 2, base + 0.7f * ts, 0.6f * ts, Painter.ALIGN_CENTER, cs == 1 ? 0xFFFF5252 : 0xFFFFEB3B);
        }
        float hr = com.valeriodipaolo.platformgame.core.Pause.hudRight(sw, s);      // più a destra c'è il tasto pausa
        p.text("VITE " + w.lives, hr, base, ts, Painter.ALIGN_RIGHT, WHITE);
        float pip = 0.36f * s, gap = 0.12f * s, py = base + 0.22f * s;
        for (int i = 0; i < World3D.MAX_HP; i++) {
            float px = hr - (World3D.MAX_HP - i) * pip - (World3D.MAX_HP - 1 - i) * gap;
            p.rect(px - 0.04f * s, py - 0.04f * s, pip + 0.08f * s, pip + 0.08f * s, 0xB0000000);
            p.rect(px, py, pip, pip, i < w.hp ? 0xFFE53935 : 0xFF4A4A4A);
        }
        if (!Float.isNaN(w.fireZ)) {               // il fuoco è alle spalle: bagliore rosso in basso quando si avvicina
            float d = w.pz - w.fireZ;
            if (d < 20f) {
                float k = (float) Math.pow(1f - Math.max(0f, d) / 20f, 1.5f);
                int c = w.chase;                       // 0 fuoco, 1 api, 2 masso, 3 valanga, 4 lava
                int glow = c == 1 ? 0xE0A800 : c == 2 ? 0x6A5A44 : c == 3 ? 0xCFE8FF : c == 4 ? 0xFF3A00 : 0xFF4A10;
                String warn = c == 1 ? "API!" : c == 2 ? "IL MASSO!" : c == 3 ? "VALANGA!" : c == 4 ? "LAVA!" : "FUOCO!";
                int txt = c == 1 ? 0xFFF176 : c == 3 ? 0xFFFFFF : 0xFFD54F;
                for (int i = 0; i < 28; i++) { float q = 1f - i / 28f; p.rect(0, sh - (i + 1) * 0.055f * s, sw, 0.056f * s, ((int) (k * 135 * q * q) << 24) | glow); }   // sfumatura continua, senza gradini
                if (d < 12f) p.text(warn, sw / 2, sh - 0.6f * s, 0.55f * s, Painter.ALIGN_CENTER, ((int) (k * 255) << 24) | txt);
            }
        }
        if (w.toast != null && w.toastTime > 0) {
            int a = (int) (255 * Math.min(1f, w.toastTime * 2.5f));
            p.text(w.toast, sw / 2, 2.6f * s, 0.7f * s, Painter.ALIGN_CENTER, (a << 24) | 0xFFE082);
        }

        // fuga: quando l'inseguitore si avvicina, i bordi dello schermo si arrossano (più forte quanto più è vicino)
        if (!w.carts.isEmpty() && !Float.isNaN(w.fireZ) && w.state == World3D.PLAYING) {
            float chaseGap = w.pz - w.fireZ, k = Math.max(0f, Math.min(1f, (8.5f - chaseGap) / 5.5f));
            if (k > 0) {
                float pulse = 0.75f + 0.25f * (float) Math.sin(w.time * 9f);
                for (int i = 0; i < 6; i++) {
                    int a = (int) (k * pulse * (110 - i * 17));
                    if (a <= 0) continue;
                    float t = (i + 1) * 0.035f * sh;
                    int c = (a << 24) | 0xC01010;
                    p.rect(0, sh - t, sw, t, c); p.rect(0, 0, 0.4f * t, sh, c); p.rect(sw - 0.4f * t, 0, 0.4f * t, sh, c);
                }
            }
        }

        // joystick: compare dove si appoggia il dito, altrimenti resta nella posizione di riposo
        float jr = joyRadius(sw, sh);
        float cx = joyHomeX(sw, sh), cy = joyHomeY(sw, sh);           // il joystick resta fermo nella sua posizione
        boolean sky = w.theme == 12 && !w.wood || w.levelNo == 71;                       // sulle nuvole i comandi bianchi non si vedrebbero: fondo scuro
        if (sky && !w.inCart()) p.image(Img.HV_PAD, cx - jr * 1.05f, cy - jr * 1.05f, 2.1f * jr, 2.1f * jr, false, 1);
        boolean steer = w.inCart() && w.state == World3D.PLAYING;   // sul carrello o di corsa: si sterza soltanto, con destra e sinistra come nel 2D
        float bs0 = Controls.size(sw, sh), bty0 = Controls.btnY(sw, sh);
        if (steer) {
            if (sky) for (float bxx : new float[] {Controls.leftX(sw, sh), Controls.rightX(sw, sh)}) p.image(Img.HV_PAD, bxx - 0.1f * bs0, bty0 - 0.1f * bs0, 1.2f * bs0, 1.2f * bs0, false, 1);
            p.image(Img.BTN_LEFT, Controls.leftX(sw, sh), bty0, bs0, bs0, false, joyActive && joyDx < -0.3f ? 1f : 0.8f);
            p.image(Img.BTN_RIGHT, Controls.rightX(sw, sh), bty0, bs0, bs0, false, joyActive && joyDx > 0.3f ? 1f : 0.8f);
        } else {
            p.image(Img.JOY_BASE, cx - jr, cy - jr, 2 * jr, 2 * jr, false, joyActive ? 1f : 0.7f);
            float kr = jr * 0.46f;
            p.image(Img.JOY_KNOB, cx + (joyActive ? joyDx : 0) * jr * 0.75f - kr, cy + (joyActive ? joyDy : 0) * jr * 0.75f - kr,
                    2 * kr, 2 * kr, false, 1);
        }

        float bs = Controls.size(sw, sh), bty = Controls.btnY(sw, sh);
        if (sky) for (float bxx : new float[] {Controls.jumpX(sw, sh), com.valeriodipaolo.platformgame.core.Charge.spins(w.charge) || w.swim ? Controls.spinX(sw, sh) : -9 * bs}) p.image(Img.HV_PAD, bxx - 0.1f * bs, bty - 0.1f * bs, 1.2f * bs, 1.2f * bs, false, 1);
        if (w.mini == null || w.mini.jumps()) p.image(Img.BTN_JUMP, Controls.jumpX(sw, sh), bty, bs, bs, false, 1);
        if (com.valeriodipaolo.platformgame.core.Charge.spins(w.charge) || w.swim) p.image(Img.BTN_SPIN, Controls.spinX(sw, sh), bty, bs, bs, false, w.spinning() || w.spinCool > 0 ? 0.45f : 1f);      // senza energia la giravolta non c'è, e nemmeno il suo bottone (a nuoto serve a salire)

        if (w.mini != null) { w.mini.hud(p, sw, sh); w.mini.panel(p, sw, sh, com.valeriodipaolo.platformgame.core.Levels.NAMES[w.levelNo].replace(" (3D)", "")); }
        if (w.sky != null) skyHud(w, p, sw, sh, s);
        if (w.state == World3D.GAME_OVER || (w.state == World3D.WON && w.stateTime > 1.4f)) {
            p.rect(0, 0, sw, sh, 0x99000000);
            boolean won = w.state == World3D.WON;
            p.text(won ? "LIVELLO COMPLETATO!" : w.mini != null ? w.mini.lostText() : "PARTITA FINITA", sw / 2, 3.3f * s, 1.1f * s, Painter.ALIGN_CENTER, WHITE);
            p.text(w.mini != null ? w.mini.summary() : "Punti: " + w.score + "   Gemme: " + w.gems + "/" + w.gemTotal, sw / 2, 4.6f * s, 0.6f * s, Painter.ALIGN_CENTER, WHITE);
            if (won) {
                float sz = 1.1f * s, step = 3.6f * s, y0 = 5.3f * s;
                int[] icons = {Img.COIN, Img.GEM_FULL};
                boolean[] owned = {w.coinOwned, w.gemOwned};
                String[] names = {"Gettone d'oro", w.mini != null ? "Gemma" : "Gemma " + w.gems + "/" + w.gemTotal};
                for (int i = 0; i < 2; i++) {
                    float x = sw / 2 + (i - 0.5f) * step;
                    p.image(icons[i], x - sz / 2, y0, sz, sz, false, owned[i] ? 1f : 0.25f);
                    p.text(names[i], x, y0 + sz + 0.55f * s, 0.4f * s, Painter.ALIGN_CENTER, owned[i] ? WHITE : 0xFF9E9E9E);
                }
            }
            if (w.stateTime > 1.2f) {
                if (won) com.valeriodipaolo.platformgame.core.EndButtons.draw(p, sw, s, w.levelNo);   // ricomincia o vai avanti
                else p.text("Tocca lo schermo per riprovare", sw / 2, 9.4f * s, 0.5f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
            }
        }
        if (error != null) {
            p.rect(0, sh * 0.4f, sw, sh * 0.2f, 0xCC000000);
            p.text(error, sw / 2, sh * 0.52f, 0.4f * s, Painter.ALIGN_CENTER, 0xFFFF8A80);
        }
    }

    // ------------------------------------------------------------------ caduta dal cielo

    /** Altimetro a destra (con le quote di ripartenza e il paracadute), nomi dei tasti: FRENO e GIRAVOLTA. */
    private static void skyHud(World3D w, Painter p, float sw, float sh, float s) {
        Skyfall k = w.sky;
        if (w.state == World3D.PLAYING) {
            float bs = Controls.size(sw, sh), bty = Controls.btnY(sw, sh), ly = bty - 0.18f * s;
            p.text("FRENO", Controls.jumpX(sw, sh) + bs / 2, ly, 0.42f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
            p.text("GIRAVOLTA", Controls.spinX(sw, sh) + bs / 2, ly, 0.42f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
        }
        float x = sw - 0.035f * sw, top = 2.3f * s, bot = sh - 3.4f * s, bw = 0.22f * s;
        p.rect(x - bw / 2, top, bw, bot - top, 0x80102030);
        for (float cp : k.checkpoints) {
            float yy = bot - (bot - top) * cp / k.top;
            p.rect(x - bw, yy - 0.03f * s, bw * 2, 0.06f * s, cp >= k.checkpointY - 1f ? 0xFF80DEEA : 0x9080DEEA);
        }
        float cy = bot - (bot - top) * Skyfall.CHUTE_Y / k.top;
        p.rect(x - bw, cy - 0.03f * s, bw * 2, 0.06f * s, 0xFFFF8A65);
        float ry = bot - (bot - top) * Math.max(0f, Math.min(1f, k.y / k.top));
        p.rect(x - bw * 1.4f, ry - 0.1f * s, bw * 2.8f, 0.2f * s, 0xFFFFE082);
        p.text((int) Math.max(0, k.y) + " m", x - bw * 2f, ry + 0.15f * s, 0.36f * s, Painter.ALIGN_RIGHT, WHITE);
        if (k.chuteT >= 0 && k.chuteT < 1.5f && !k.landed) p.text("PARACADUTE!", sw / 2, 3.6f * s, 0.7f * s, Painter.ALIGN_CENTER, 0xFFFFE082);
        if (k.time < 3f) p.text("Giù verso l'isola! Chi sbatte sulle isole le rompe, ma si fa male", sw / 2, 3.6f * s, 0.5f * s, Painter.ALIGN_CENTER, 0xFFFFFFFF);
    }
}
