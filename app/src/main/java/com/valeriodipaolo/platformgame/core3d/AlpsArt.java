package com.valeriodipaolo.platformgame.core3d;

import com.valeriodipaolo.platformgame.core.Img;
import java.util.Random;

/** I disegni delle azioni della montagna: staffe di ferro e cordini, lastre di ghiaccio, cavi coi tralicci e la carrucola, pietre, palla di neve, crepacci riempiti. */
final class AlpsArt {
    private final Scene3D s;
    private final float[] m = new float[16];
    private Mesh ball, stone, pebble, pulley, plug;
    AlpsArt(Scene3D s) { this.s = s; }

    void build(World3D w) {
        for (int i = 0; i < w.climbs.size(); i++) if (w.climbs.get(i)[5] == Alps.ICE) ice(w.climbs.get(i), i); else iron(w.climbs.get(i), i);
        for (float[] c : w.cables) cable(w, c);
        for (float[] f : w.fills) lips(w, f);
    }

    private void bar(MeshBuilder b, float x0, float y0, float z0, float x1, float y1, float z1, float r) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (l < 1e-4f) return; dx /= l; dy /= l; dz /= l;
        float ax = Math.abs(dy) > 0.9f ? 1f : 0f, ay = Math.abs(dy) > 0.9f ? 0f : 1f, ux = ay * dz, uy = -ax * dz, uz = ax * dy - ay * dx, ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= ul; uy /= ul; uz /= ul;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux; final int n = 6;
        for (int i = 0; i < n; i++) {
            float a = 6.2832f * i / n, c = 6.2832f * (i + 1) / n, ca = (float) Math.cos(a), sa = (float) Math.sin(a), cc = (float) Math.cos(c), sc = (float) Math.sin(c);
            float nx = ux * ca + vx * sa, ny = uy * ca + vy * sa, nz = uz * ca + vz * sa, ox = ux * cc + vx * sc, oy = uy * cc + vy * sc, oz = uz * cc + vz * sc;
            b.vert(x0 + nx * r, y0 + ny * r, z0 + nz * r, nx, ny, nz, 0, 0); b.vert(x1 + nx * r, y1 + ny * r, z1 + nz * r, nx, ny, nz, 0, 1); b.vert(x1 + ox * r, y1 + oy * r, z1 + oz * r, ox, oy, oz, 1, 1);
            b.vert(x0 + nx * r, y0 + ny * r, z0 + nz * r, nx, ny, nz, 0, 0); b.vert(x1 + ox * r, y1 + oy * r, z1 + oz * r, ox, oy, oz, 1, 1); b.vert(x0 + ox * r, y0 + oy * r, z0 + oz * r, ox, oy, oz, 1, 0);
        }
    }

    /** Staffe a U infisse nella roccia, lucide dove passano le mani, e ai lati il cordino d'acciaio coi fittoni. */
    private void iron(float[] c, int seed) {
        Random r = new Random(311 + seed * 17); MeshBuilder b = s.mb(Scene3D.K_PROP, c[4] - 0.3f); float z = c[4] - 0.03f, out = 0.17f, wd = c[1] - c[0] + 0.5f; int cols = Math.max(1, Math.round(wd / 0.95f)); float cw = wd / cols;
        for (int k = 0; k < cols; k++) for (float y = c[2] + 0.05f + 0.19f * (k & 1); y < c[3] + 0.12f; y += 0.40f) {
            float x = c[0] - 0.25f + cw * (k + 0.5f) + 0.05f * (r.nextFloat() - 0.5f), h = 0.27f + 0.03f * r.nextFloat(), t = 0.03f * (r.nextFloat() - 0.5f), l = 0.82f + 0.2f * r.nextFloat();
            b.colorf(0.42f * l, 0.30f * l, 0.24f * l); bar(b, x - h, y, z + 0.08f, x - h, y, z - out, 0.032f); bar(b, x + h, y + t, z + 0.08f, x + h, y + t, z - out, 0.032f);
            b.colorf(0.92f * l, 0.60f * l, 0.24f * l); bar(b, x - h - 0.02f, y, z - out, x + h + 0.02f, y + t, z - out, 0.045f);
        }
        for (int sd = -1; sd <= 1; sd += 2) {
            float x = sd < 0 ? c[0] - 0.40f : c[1] + 0.40f, py = c[2] - 0.5f; if (Math.abs(x) > 2.75f) continue;
            while (py < c[3]) { float ny = Math.min(c[3] + 0.05f, py + 1.5f); b.colorf(0.66f, 0.70f, 0.76f); bar(b, x, py, z - 0.10f, x + 0.03f * sd, (py + ny) / 2, z - 0.05f, 0.02f); bar(b, x + 0.03f * sd, (py + ny) / 2, z - 0.05f, x, ny, z - 0.10f, 0.02f); b.colorf(0.30f, 0.27f, 0.27f); bar(b, x, ny, z + 0.06f, x, ny, z - 0.14f, 0.04f); py = ny + 0.001f; }
        }
        MeshBuilder p = s.mb(Scene3D.K_PROP, c[4] - 0.3f); float mx = c[1] + 0.05f < 2.0f ? c[1] + 0.85f : c[0] - 0.85f, my = Math.max(0.9f, c[2] + 0.7f);                    // il segnavia bianco e rosso dei sentieri di montagna
        if (Math.abs(mx) < 2.3f) for (int k = 0; k < 3; k++) { if (k == 1) p.colorf(1.0f, 0.98f, 0.94f); else p.colorf(0.86f, 0.13f, 0.12f); p.box(mx, my + 0.13f * (k - 1), z - 0.005f, 0.42f, 0.13f, 0.05f); }
    }

    /** Lastra di ghiaccio azzurra coi bordi irregolari e le tacche scavate dai ramponi. */
    private void ice(float[] c, int seed) {
        Random r = new Random(701 + seed * 13); MeshBuilder b = s.mb(Scene3D.K_PROP, c[4] - 0.3f); float x0 = c[0] - 0.34f, x1 = c[1] + 0.34f, z = c[4] - 0.05f; int nx = Math.max(3, Math.round((x1 - x0) / 0.42f)), ny = Math.max(3, Math.round((c[3] - c[2] + 0.5f) / 0.42f)); float[][][] p = new float[nx + 1][ny + 1][];
        for (int i = 0; i <= nx; i++) for (int j = 0; j <= ny; j++) { boolean e = i == 0 || i == nx || j == 0 || j == ny; p[i][j] = new float[] {x0 + (x1 - x0) * i / nx + (r.nextFloat() - 0.5f) * 0.16f, c[2] - 0.3f + (c[3] - c[2] + 0.5f) * j / ny + (r.nextFloat() - 0.5f) * 0.2f - (j == 0 ? 0.35f * r.nextFloat() : 0f), z - (e ? -0.05f : 0.05f + 0.13f * r.nextFloat())}; }
        for (int i = 0; i < nx; i++) for (int j = 0; j < ny; j++) for (int[] t : new int[][] {{0, 0, 1, 1, 1, 0}, {0, 0, 0, 1, 1, 1}}) {
            float[] a = p[i + t[0]][j + t[1]], q = p[i + t[2]][j + t[3]], o = p[i + t[4]][j + t[5]]; float ux = q[0] - a[0], uy = q[1] - a[1], uz = q[2] - a[2], vx = o[0] - a[0], vy = o[1] - a[1], vz = o[2] - a[2], x = uy * vz - uz * vy, y = uz * vx - ux * vz, zz = ux * vy - uy * vx, l = (float) Math.sqrt(x * x + y * y + zz * zz); if (zz > 0) l = -l; float k = 0.86f + 0.28f * r.nextFloat();
            b.colorf(0.50f * k, 0.78f * k, 0.98f * k); for (float[] v : new float[][] {a, q, o}) b.vert(v[0], v[1], v[2], x / l, y / l, zz / l, 0, 0);
        }
        b.colorf(0.16f, 0.36f, 0.56f); for (float y = c[2] + 0.1f; y < c[3] + 0.1f; y += 0.42f) for (float x = c[0] + 0.1f + 0.3f * r.nextFloat(); x < c[1] + 0.2f; x += 0.75f) b.ellipsoid(x, y + 0.08f * r.nextFloat(), z - 0.15f, 0.12f, 0.055f, 0.04f, 7, 5);
    }

    private void cable(World3D w, float[] c) {
        final int n = 26; MeshBuilder b; float px = c[0], py = Alps.cableY(c, c[2]), pz = c[2];
        for (int i = 1; i <= n; i++) { float z = c[2] + (c[5] - c[2]) * i / n, x = Alps.cableX(c, z), y = Alps.cableY(c, z); b = s.mb(Scene3D.K_PROP, z); b.colorf(0.20f, 0.20f, 0.23f); bar(b, px, py + 0.16f, pz, x, y + 0.16f, z, 0.034f); px = x; py = y; pz = z; }
        for (int e = 0; e < 2; e++) {                                         // cavalletto di legno e ferro, col peso di pietra
            float x = c[e * 3], y = c[e * 3 + 1] + 0.16f, z = c[e * 3 + 2] + (e == 0 ? -0.15f : 0.15f), g = w.topAt(Math.max(-2.4f, Math.min(2.4f, x)), z + (e == 0 ? -0.5f : 0.5f)); if (g < -100f) continue;
            b = s.mb(Scene3D.K_TRUNK, z); b.colorf(1.05f, 0.86f, 0.66f); float zz = z + (e == 0 ? -0.35f : 0.35f);
            for (int sd = -1; sd <= 1; sd += 2) bar(b, x + sd * 0.62f, g - 0.3f, zz, x + sd * 0.10f, y + 0.25f, zz, 0.085f); bar(b, x - 0.42f, g + 0.95f, zz, x + 0.42f, g + 0.95f, zz, 0.06f);
            b = s.mb(Scene3D.K_PROP, z); b.colorf(0.82f, 0.22f, 0.14f); b.ellipsoid(x, y + 0.02f, zz, 0.14f, 0.14f, 0.14f, 9, 7); b.colorf(0.20f, 0.20f, 0.23f); bar(b, x, y, z, x, y, zz, 0.034f);
        }
    }

    /** I labbri azzurri del crepaccio da riempire. */
    private void lips(World3D w, float[] f) {
        Random r = new Random((long) f[2] * 7 + 5);
        for (float x = f[0] - w.HALF; x < f[1] + 1 - w.HALF - 0.05f; x += 0.5f) for (int sd = 0; sd < 2; sd++) {
            float z = sd == 0 ? f[2] + 0.02f : f[3] + 0.98f; MeshBuilder b = s.mb(Scene3D.K_PROP, z);
            for (int k = 0; k < 7; k++) { float h = 0.75f, y = f[4] - 0.25f - k * h, d = 0.86f - 0.12f * k, q = d * (0.85f + 0.3f * r.nextFloat()); b.colorf(0.50f * q, 0.66f * q + 0.02f, 0.78f * q + 0.05f); b.box(x + 0.25f, y - h / 2, z + (sd == 0 ? 0.04f : -0.04f), 0.52f, h + 0.02f, 0.05f + 0.14f * r.nextFloat()); }
        }
    }

    void draw(World3D w, Gfx3D g) {
        if (ball == null) make(); float t = w.time;
        if (w.ballState == 1) { float r = w.ballR; put(w.ballX, w.ballY, w.ballZ, 0f, w.ballRoll, -w.ballTilt); Mat4.scale(m, r, r, r); g.draw(ball, m, 1f, 1f, 1f, 1, 0.10f);
            float sp = Math.abs(w.ballVx) + Math.abs(w.ballVz); if (sp > 1f) for (int i = 0; i < 6; i++) { float u = (t * 2.2f + i / 6f) % 1f; put(w.ballX + r * 0.8f * (float) Math.sin(i * 2.4f), w.ballY - r + 0.25f * u + 0.08f, w.ballZ - r * 0.5f + 0.3f * (float) Math.cos(i * 1.7f), 0, 0, 0); float q = 0.12f * (1f - u); Mat4.scale(m, q, q, q); g.draw(ball, m, 1, 1, 1, 1, 0.15f); } }
        for (int i = 0; i < w.fills.size(); i++) if ((w.filled & 1 << i) != 0) {
            float[] f = w.fills.get(i); if (Math.abs(f[2] - w.pz) > 90f) continue; float a = Math.min(1f, (t - w.fillT) * 3f); if (Float.isNaN(a) || a < 0f) a = 1f;
            for (int x = (int) f[0]; x <= f[1]; x++) for (int z = (int) f[2]; z <= f[3]; z++) { put(x + 0.5f - w.HALF, f[4] - 0.45f - 0.6f * (1f - a), z + 0.5f, 0, 0, 0); g.draw(plug, m, 1, 1, 1, 1, 0.05f); }
        }
        for (float[] q : w.stones) {
            if (q[1] < w.pz - 12f || q[1] > w.pz + 60f) continue; float y = Alps.stoneY(q, t), at = (t + q[5]) % q[4];
            if (y == y) { put(q[0], y, q[1] - 0.1f, 0f, t * 7f, t * 3f); g.draw(stone, m, 1, 1, 1, 1, 0); }
            else if (at < Alps.WARN) for (int i = 0; i < 6; i++) { float u = at / Alps.WARN * 1.5f - i * 0.12f; if (u < 0f || u > 1f) continue; put(q[0] + 0.34f * (float) Math.sin(i * 2.1f), q[2] - 5f * u * u - 0.2f, q[1] - 0.12f - 0.25f * u, 0, t * 9f, i); g.draw(pebble, m, 1, 1, 1, 1, 0); }
        }
        if (w.cable >= 0) {
            float[] c = w.cables.get(w.cable); float y = Alps.cableY(c, w.pz); put(w.px, y, w.pz, 0f, 0f, w.swing * 0.8f); g.draw(pulley, m, 1, 1, 1, 1, 0);
            put(w.px, y + 0.16f, w.pz, 0, 0, 0); for (int i = 0; i < 4; i++) { float u = (t * 5f + i * 0.25f) % 1f; put(w.px + 0.1f * (float) Math.sin(i * 9f + Math.floor(t * 5f)), y + 0.12f - 0.5f * u * u, w.pz - 0.6f * u, 0, 0, 0); float q = 0.035f * (1f - u); Mat4.scale(m, q, q, q); g.draw(ball, m, 1f, 0.75f, 0.3f, 1, 1f); }
        }
        for (float[] c : w.cables) if ((w.cable < 0 || w.cables.get(w.cable) != c) && c[2] > w.pz - 20f && c[2] < w.pz + 80f) { put(c[0], Alps.cableY(c, c[2]), c[2] + 0.12f, 0, 0, 0.06f * (float) Math.sin(t * 2f + c[0])); g.draw(pulley, m, 1, 1, 1, 1, 0); }
    }

    private void put(float x, float y, float z, float ry, float rx, float rz) { Mat4.setIdentity(m); Mat4.translate(m, x, y, z); if (rz != 0f) Mat4.rotateZ(m, rz); if (ry != 0f) Mat4.rotateY(m, ry); if (rx != 0f) Mat4.rotateX(m, rx); }

    private void make() {
        MeshBuilder b = new MeshBuilder(); b.colorf(1f, 1f, 1f); int k = b.mark(); b.ellipsoid(0, 0, 0, 1f, 1f, 1f, 26, 18); b.rough(k, 0.10f, 2.3f, 9); ball = b.build(Img.R3B_GRASS, false, true);
        b = new MeshBuilder(); b.colorf(0.80f, 0.78f, 0.80f); b.rock(0, 0, 0, 0.38f, 0.34f, 0.36f, 5, 10, 7); stone = b.build(Img.R3H_ROCK, false, true);
        b = new MeshBuilder(); b.colorf(0.72f, 0.70f, 0.72f); b.rock(0, 0, 0, 0.07f, 0.06f, 0.07f, 8, 6, 4); pebble = b.build(Img.R3H_ROCK, false, true);
        b = new MeshBuilder(); b.colorf(0.30f, 0.31f, 0.35f); b.box(0, 0.19f, 0, 0.09f, 0.20f, 0.30f); b.colorf(0.82f, 0.22f, 0.14f); b.box(0, 0.23f, 0, 0.12f, 0.09f, 0.20f); b.colorf(0.30f, 0.31f, 0.35f); bar(b, 0, 0.12f, 0, 0, 0.0f, 0, 0.03f); b.colorf(0.92f, 0.62f, 0.26f); bar(b, -0.34f, 0.0f, 0, 0.34f, 0.0f, 0, 0.042f); pulley = b.build(-1, false, true);
        b = new MeshBuilder(); b.colorf(1f, 1f, 1f); k = b.mark(); b.roundBox(0, 0, 0, 1.06f, 0.94f, 1.06f, 0.10f, 63, 3); b.rough(k, 0.04f, 2.6f, 4); plug = b.build(Img.R3B_GRASS, false, true);
    }
}
