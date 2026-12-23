/* Nuvole volumetriche per i livelli del cielo: marcia dei raggi in un campo di densita' (rumore perlin-worley), luce del sole attenuata
 * dentro la nuvola, diffusione multipla approssimata per ottave (Wrenninge) e luce del cielo. Scrive float RGBA grezzi (premoltiplicati).
 *
 *   nubi mare     W H out          mare di nuvole ripetibile (P x P metri), visto in obliquo dalla telecamera del gioco
 *   nubi cumulo   W H out seme     un cumulo isolato con trasparenza
 *   nubi panorama W H out          orizzonte: mare di nuvole, torri lontane, cielo (per i livelli 2D e la striscia in alto)
 */
#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <pthread.h>

#define N 128
#define P 240.0f                       /* periodo del mare, metri */
static float *shapeT, *detT;
static float SUN[3] = {0.86f, 0.36f, 0.10f};
static const float SUNC[3] = {1.0f, 0.70f, 0.43f}, SKYC[3] = {0.36f, 0.53f, 0.92f}, GNDC[3] = {0.62f, 0.52f, 0.56f};
static int mode; static unsigned SEED = 1;

static unsigned h3(int x, int y, int z, unsigned s) {
    unsigned h = (unsigned) x * 374761393u + (unsigned) y * 668265263u + (unsigned) z * 2147483647u + s * 1274126177u;
    h = (h ^ (h >> 13)) * 1274126177u; h ^= h >> 16; h *= 2246822519u; return h ^ (h >> 13);
}
static float r01(int x, int y, int z, unsigned s) { return (h3(x, y, z, s) & 0xFFFFFF) / 16777215.0f; }
static int md(int a, int n) { a %= n; return a < 0 ? a + n : a; }
static float clampf(float x, float a, float b) { return x < a ? a : x > b ? b : x; }
static float ss(float a, float b, float x) { x = clampf((x - a) / (b - a), 0, 1); return x * x * (3 - 2 * x); }

static float worley(float x, float y, float z, int per, unsigned s) {      /* 1 = centro del batuffolo */
    int ix = floorf(x), iy = floorf(y), iz = floorf(z); float best = 9;
    for (int k = -1; k <= 1; k++) for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) {
        int cx = md(ix + i, per), cy = md(iy + j, per), cz = md(iz + k, per);
        float dx = ix + i + r01(cx, cy, cz, s) - x, dy = iy + j + r01(cx, cy, cz, s + 1) - y, dz = iz + k + r01(cx, cy, cz, s + 2) - z;
        float d = dx * dx + dy * dy + dz * dz; if (d < best) best = d;
    }
    return 1 - fminf(1, sqrtf(best));
}
static float grad(int x, int y, int z, int per, unsigned s, float dx, float dy, float dz) {
    unsigned h = h3(md(x, per), md(y, per), md(z, per), s) & 15; float u = h < 8 ? dx : dy, v = h < 4 ? dy : (h == 12 || h == 14 ? dx : dz);
    return ((h & 1) ? -u : u) + ((h & 2) ? -v : v);
}
static float perlin(float x, float y, float z, int per, unsigned s) {
    int ix = floorf(x), iy = floorf(y), iz = floorf(z); float fx = x - ix, fy = y - iy, fz = z - iz;
    float u = fx * fx * fx * (fx * (fx * 6 - 15) + 10), v = fy * fy * fy * (fy * (fy * 6 - 15) + 10), w = fz * fz * fz * (fz * (fz * 6 - 15) + 10), r[2];
    for (int k = 0; k < 2; k++) {
        float a = grad(ix, iy, iz + k, per, s, fx, fy, fz - k), b = grad(ix + 1, iy, iz + k, per, s, fx - 1, fy, fz - k);
        float c = grad(ix, iy + 1, iz + k, per, s, fx, fy - 1, fz - k), d = grad(ix + 1, iy + 1, iz + k, per, s, fx - 1, fy - 1, fz - k);
        r[k] = (a + (b - a) * u) * (1 - v) + (c + (d - c) * u) * v;
    }
    return r[0] + (r[1] - r[0]) * w;
}
static float samp(const float *t, float x, float y, float z) {              /* coordinate in periodi */
    x = (x - floorf(x)) * N; y = (y - floorf(y)) * N; z = (z - floorf(z)) * N;
    int i = (int) x, j = (int) y, k = (int) z; float fx = x - i, fy = y - j, fz = z - k; i &= N - 1; j &= N - 1; k &= N - 1;
    int i1 = (i + 1) & (N - 1), j1 = (j + 1) & (N - 1), k1 = (k + 1) & (N - 1);
#define T(a, b, c) t[((c) * N + (b)) * N + (a)]
    float a = T(i, j, k) + (T(i1, j, k) - T(i, j, k)) * fx, b = T(i, j1, k) + (T(i1, j1, k) - T(i, j1, k)) * fx;
    float c = T(i, j, k1) + (T(i1, j, k1) - T(i, j, k1)) * fx, d = T(i, j1, k1) + (T(i1, j1, k1) - T(i, j1, k1)) * fx;
    a += (b - a) * fy; c += (d - c) * fy; return a + (c - a) * fz;
}
static void *fillT(void *q) {
    int id = (int) (long) q;
    for (int k = id; k < N; k += 2) for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
        float x = (float) i / N, y = (float) j / N, z = (float) k / N;
        float w = 0.60f * worley(x * 4, y * 4, z * 4, 4, 11) + 0.27f * worley(x * 9, y * 9, z * 9, 9, 23) + 0.13f * worley(x * 19, y * 19, z * 19, 19, 37);
        float p = 0.5f + 0.5f * (perlin(x * 4, y * 4, z * 4, 4, 5) + 0.5f * perlin(x * 8, y * 8, z * 8, 8, 6) + 0.25f * perlin(x * 16, y * 16, z * 16, 16, 7));
        shapeT[(k * N + j) * N + i] = 0.72f * w + 0.28f * p;
        detT[(k * N + j) * N + i] = 0.55f * worley(x * 7, y * 7, z * 7, 7, 51) + 0.30f * worley(x * 15, y * 15, z * 15, 15, 53) + 0.15f * worley(x * 31, y * 31, z * 31, 31, 57);
    }
    return 0;
}

/* altezza della superficie del mare di nuvole, periodica in P */
static float top(float x, float z) {
    float u = x / P, v = z / P;
    float a = perlin(u * 3 + 40, v * 3 + 40, 0.5f, 3, 71), b = perlin(u * 7 + 70, v * 7 + 70, 0.5f, 7, 73);
    float w = worley(u * 6 + 60, 0.5f, v * 6 + 60, 6, 77), w2 = worley(u * 13 + 130, 0.5f, v * 13 + 130, 13, 79);
    float t = -3.0f + 9.0f * a + 5.0f * b + 19.0f * w * w * clampf(0.75f + 1.3f * a, 0.15f, 1.6f) + 6.5f * w2 * w2;
    return t;
}
typedef struct { float x, y, z, r; } Ball;
static Ball balls[90]; static int nb;
static float rnd(int *s) { *s = *s * 1103515245 + 12345; return ((*s >> 8) & 0xFFFF) / 65535.0f; }
static void cumulus(int seed) {                                             /* torre di batuffoli: base piatta, cime a cavolfiore */
    int s = seed * 7919 + 13; nb = 0;
    float wide = 24 + 9 * rnd(&s), tall = 8 + 13 * rnd(&s), lean = (rnd(&s) - 0.5f) * 8;
    int cores = 5;
    for (int c = 0; c < cores; c++) {
        float cx = ((c + 0.5f) / cores * 2 - 1 + (rnd(&s) - 0.5f) * 0.3f) * wide * 0.8f, cz = (rnd(&s) * 2 - 1) * 7, h = tall * (0.45f + 0.65f * rnd(&s)) * (1 - 0.5f * fabsf(cx) / wide);
        int n = 18;
        for (int i = 0; i < n && nb < 90; i++) {
            float u = (float) i / n, r = (6.6f - 3.2f * u) * (0.65f + 0.6f * rnd(&s)), sp = (1 - 0.55f * u) * 8.5f;
            balls[nb++] = (Ball) {cx + (rnd(&s) * 2 - 1) * sp + lean * u, 2.5f + h * u + (rnd(&s) - 0.5f) * 3, cz + (rnd(&s) * 2 - 1) * sp * 0.8f, r};
        }
    }
}
static float blob(float x, float y, float z) {                              /* >0 dentro, in metri */
    float best = -30;
    for (int i = 0; i < nb; i++) {
        float dx = x - balls[i].x, dy = y - balls[i].y, dz = z - balls[i].z, d = balls[i].r - sqrtf(dx * dx + dy * dy + dz * dz);
        float k = 2.2f, h = clampf(0.5f + 0.5f * (d - best) / k, 0, 1); best = best + (d - best) * h + k * h * (1 - h);
    }
    return best;
}
static float dens(float x, float y, float z, int cheap) {
    float d;
    if (mode == 1 || mode == 3) {
        if (y < -3) return 0;
        d = blob(x, y, z);
        if (d < -6) return 0;
        d = fminf(d, (y + 1.0f) * 1.6f);                                    /* base piatta */
    } else {
        if (y > 26) return 0;
        d = top(x, z) - y;
        if (d < -7) return 0;
        if (d > 9) return 1;
    }
    float s = samp(shapeT, x / 48.0f, y / 48.0f, z / 48.0f);               /* 48 divide P: ripetibile */
    d += (s - 0.52f) * 13.0f;
    if (d < -1.5f) return 0;
    if (!cheap && d < 3.0f) { float e = samp(detT, x / 12.0f, y / 12.0f, z / 12.0f); d -= (0.62f - e) * 3.4f * (1 - clampf(d / 3.0f, 0, 1) * 0.7f); }
    return clampf(d / 1.7f, 0, 1);
}
static float hg(float c, float g) { float g2 = g * g; return (1 - g2) / powf(1 + g2 - 2 * g * c, 1.5f) * 0.25f; }

/* un raggio: colore premoltiplicato e opacita'; dist = distanza media della superficie */
static void march(const float *o, const float *dir, float t0, float t1, float step, float jit, float *out, float *dist) {
    const float SIG = 0.42f; float T = 1, c[3] = {0, 0, 0}, dsum = 0, wsum = 0;
    float mu = dir[0] * SUN[0] + dir[1] * SUN[1] + dir[2] * SUN[2];
    for (float t = t0 + jit * step; t < t1 && T > 0.004f;) {
        float x = o[0] + dir[0] * t, y = o[1] + dir[1] * t, z = o[2] + dir[2] * t, st = step * (1 + (t - t0) * 0.0012f);
        float d = dens(x, y, z, 0);
        if (d <= 0) { t += st * 1.6f; continue; }
        float od = 0, ls = 0.7f, q = 0.35f;                                  /* spessore verso il sole */
        for (int i = 0; i < 11; i++) { float p = q + ls * 0.5f; od += dens(x + SUN[0] * p, y + SUN[1] * p, z + SUN[2] * p, i > 4) * ls; q += ls; ls *= 1.42f; }
        od *= SIG;
        float up = 0, uq = 0.8f; for (int i = 0; i < 4; i++) { up += dens(x, y + uq, z, 1) * uq * 0.9f; uq *= 2.1f; }     /* quanto cielo vede */
        float sky = expf(-up * SIG * 0.36f), S = 0, a = 1, b = 1, g = 0.62f;
        for (int k = 0; k < 4; k++) { S += a * expf(-od * b) * (0.72f * hg(mu, g) + 0.28f * hg(mu, -0.25f * g)); a *= 0.52f; b *= 0.42f; g *= 0.55f; }
        float pw = 0.55f + 0.45f * (1 - expf(-d * SIG * 9 - od * 1.4f));     /* bordi sottili meno luminosi (effetto "polvere") */
        float sun = S * pw * 5.6f, dT = expf(-d * SIG * st), al = 1 - dT;
        for (int i = 0; i < 3; i++) c[i] += T * al * (SUNC[i] * sun + SKYC[i] * sky * 0.34f + GNDC[i] * 0.035f);
        dsum += t * T * al; wsum += T * al; T *= dT; t += st;
    }
    out[0] = c[0]; out[1] = c[1]; out[2] = c[2]; out[3] = 1 - T; *dist = wsum > 0 ? dsum / wsum : t1;
}

static int W, H; static float *img;
static void skycol(float el, float az, float *c) {                           /* cielo della sera: arancio all'orizzonte, blu in alto, alone dal lato del sole */
    float k = powf(clampf(el / 0.75f, 0, 1), 0.52f), s = 0.5f + 0.5f * cosf(az);
    float lo[3] = {0.93f, 0.60f + 0.06f * s, 0.42f}, mi[3] = {0.52f, 0.60f, 0.74f}, hi[3] = {0.10f, 0.22f, 0.50f};
    for (int i = 0; i < 3; i++) { float m = lo[i] + (mi[i] - lo[i]) * ss(0, 0.55f, k); c[i] = m + (hi[i] - m) * ss(0.40f, 1, k); c[i] += SUNC[i] * 0.35f * s * expf(-el * 5); }
}
static void *job(void *q) {
    int id = (int) (long) q;
    for (int j = id; j < H; j += 2) for (int i = 0; i < W; i++) {
        float acc[4] = {0, 0, 0, 0}; int SS_ = mode == 2 ? 1 : 1;
        for (int a = 0; a < SS_; a++) {
            float jit = r01(i, j, a, 99), o[3], d[3], out[4], dist;
            if (mode == 0) {
                /* il punto (x, z) del piano y=0 visto con la stessa inclinazione della camera */
                float x = (i + 0.5f) / W * P, z = (1 - (j + 0.5f) / H) * P, pitch = 0.52f;
                d[0] = 0; d[1] = -sinf(pitch); d[2] = cosf(pitch);
                float t = 30 / sinf(pitch);
                o[0] = x; o[1] = 30; o[2] = z - d[2] * t;
                march(o, d, 0, t * 2.4f, 0.75f, jit, out, &dist);
                out[3] = 1;
            } else if (mode == 1) {
                float u = ((i + 0.5f) / W * 2 - 1) * 40, v = (1 - (j + 0.5f) / H) * 40 - 7, pitch = 0.30f;
                d[0] = 0; d[1] = -sinf(pitch); d[2] = cosf(pitch);
                o[0] = u; o[1] = v * cosf(pitch) + 0 + sinf(pitch) * 45; o[2] = v * sinf(pitch) - cosf(pitch) * 45;
                march(o, d, 8, 86, 0.55f, jit, out, &dist);
            } else if (mode == 3) {                                          /* cumulo visto da chi ci cade sopra */
                float u = ((i + 0.5f) / W * 2 - 1) * 35, v = (1 - 2 * (j + 0.5f) / H) * 35, pitch = 1.13f;
                d[0] = 0; d[1] = -sinf(pitch); d[2] = cosf(pitch);
                o[0] = u; o[1] = 11 + v * cosf(pitch) + sinf(pitch) * 48; o[2] = v * sinf(pitch) - cosf(pitch) * 48;
                march(o, d, 8, 92, 0.55f, jit, out, &dist);
            } else {
                float az = ((i + 0.5f) / W * 2 - 1) * 3.14159265f, el = 0.50f - (j + 0.5f) / H * 0.86f, ce = cosf(el);
                /* si gira su un cerchio: il bordo destro combacia col sinistro */
                d[0] = ce * sinf(az); d[1] = sinf(el); d[2] = ce * cosf(az); o[0] = 120; o[1] = 19; o[2] = 120;
                float sk[3]; skycol(fmaxf(0, el), az - 1.1f, sk);
                out[0] = out[1] = out[2] = out[3] = 0; dist = 900;
                if (el < 0.10f) march(o, d, 6, 900, 1.6f, jit, out, &dist);
                float fogk = 1 - expf(-dist / 420.0f), hz[3]; skycol(0.0f, az - 1.1f, hz);
                for (int c = 0; c < 3; c++) { float cl = out[c] * (1 - fogk) + hz[c] * out[3] * fogk; out[c] = cl + sk[c] * (1 - out[3]); }
                out[3] = 1;
            }
            for (int c = 0; c < 4; c++) acc[c] += out[c] / SS_;
        }
        memcpy(img + (j * W + i) * 4, acc, 16);
    }
    return 0;
}
int main(int n, char **a) {
    mode = !strcmp(a[1], "mare") ? 0 : !strcmp(a[1], "cumulo") ? 1 : !strcmp(a[1], "alto") ? 3 : 2; W = atoi(a[2]); H = atoi(a[3]);
    if (n > 5) SEED = atoi(a[5]);
    float l = sqrtf(SUN[0] * SUN[0] + SUN[1] * SUN[1] + SUN[2] * SUN[2]); for (int i = 0; i < 3; i++) SUN[i] /= l;
    shapeT = malloc(N * N * N * 4); detT = malloc(N * N * N * 4); img = malloc((size_t) W * H * 16);
    pthread_t t[2]; for (long i = 0; i < 2; i++) pthread_create(t + i, 0, fillT, (void *) i); for (int i = 0; i < 2; i++) pthread_join(t[i], 0);
    int alto = mode == 3; if (alto) mode = 1;
    if (mode == 1) cumulus(SEED);
    if (alto) mode = 3;
    for (long i = 0; i < 2; i++) pthread_create(t + i, 0, job, (void *) i); for (int i = 0; i < 2; i++) pthread_join(t[i], 0);
    FILE *f = fopen(a[4], "wb"); fwrite(img, 16, (size_t) W * H, f); fclose(f); return 0;
}
