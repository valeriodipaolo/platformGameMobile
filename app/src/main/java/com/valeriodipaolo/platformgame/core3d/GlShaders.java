package com.valeriodipaolo.platformgame.core3d;

import static com.valeriodipaolo.platformgame.core3d.Gfx3D.*;

/** Shader OpenGL ES 2.0 del gioco: li usa il telefono (GlRenderer) e lo strumento da PC che riproduce i fotogrammi con la stessa grafica. */
public final class GlShaders {
    private GlShaders() {}

    /** Lato della mappa delle ombre (pixel), mezza ampiezza dell'area coperta e mezza profondità (metri). */
    public static final int SHADOW_SIZE = 2048;
    public static final float SHADOW_RADIUS = 28f, SHADOW_DEPTH = 50f, SHADOW_AHEAD = 13f;

    static final String HP = "#ifdef GL_FRAGMENT_PRECISION_HIGH\n#define HP highp\n#else\n#define HP mediump\n#endif\n";

    /** Fili d'erba e foglie che ondeggiano (uguale nella scena e nelle ombre). */
    static final String SWAY =
            "  float gust = 0.55 + 0.45 * sin(uTime * 0.45 + aPos.z * 0.11);\n"   // raffiche che corrono lungo il corridoio
            + "  float sw = aSway * gust;\n"
            + "  p.x += sw * 0.16 * (sin(uTime * 1.9 + aPos.z * 0.8 + aPos.x * 0.5) * 0.5 + 0.8);\n"
            + "  p.z += sw * 0.06 * cos(uTime * 1.4 + aPos.x * 0.7);\n";

    public static final String VERTEX =
            "uniform mat4 uMVP;\n"
            + "uniform mat4 uMV;\n"
            + "uniform vec4 uTint;\n"
            + "uniform vec3 uFog;\n"                       // inizio, 1/ampiezza, massimo
            + "uniform float uTime;\n"
            + "attribute float aSway;\n"
            + "attribute vec3 aPos;\n"
            + "attribute vec3 aNormal;\n"
            + "attribute vec2 aUV;\n"
            + "attribute vec3 aColor;\n"
            + "varying vec2 vUV;\n"
            + "varying vec3 vCol;\n"
            + "varying vec3 vN;\n"
            + "varying vec3 vP;\n"
            + "varying float vFog;\n"
            + "uniform mat4 uLightMVP;\n"
            + "varying highp vec3 vSh;\n"
            // dossi del terreno: quota h(z) dalla tabella uHill (Catmull-Rom), aggiunta in verticale; la normale si piega con la pendenza
            + "uniform float uBend;\n"
            + "uniform float uLift;\n"
            + "uniform vec4 uHill[32];\n"
            + "uniform vec4 uTurn[32];\n"                  // curve: di quanto il sentiero si sposta di lato, stessa tabella lungo z
            + "uniform vec4 uMx;\n"
            + "uniform vec4 uSideClip;\n"                 // il +x del mondo in coordinate di clip e di vista
            + "uniform vec3 uSideVv;\n"
            + "uniform float uSlide;\n"
            + "varying highp float vWY;\n"
            + "varying highp vec2 vWP;\n"
            + "uniform vec4 uZClip;\n"                    // il +z del mondo in coordinate di clip
            + "uniform float uSlideZ;\n"
            + "uniform vec3 uHillK;\n"                    // z0, campioni per metro, curva vera (1) o solo scorrimento di lato (0)
            + "uniform vec4 uMy;\n"                       // righe y e z della matrice del modello
            + "uniform vec4 uMz;\n"
            + "uniform vec4 uUpClip;\n"                   // l'alto del mondo in coordinate di clip e di vista
            + "uniform vec3 uUpVv;\n"
            + "uniform vec3 uZV;\n"
            + "float hs(int i) {\n"
            + "  int j = int(clamp(float(i), 0.0, 127.0));\n"
            + "  int q = j / 4;\n"
            + "  int r = j - q * 4;\n"
            + "  vec4 c = uHill[q];\n"
            + "  return r == 0 ? c.x : r == 1 ? c.y : r == 2 ? c.z : c.w;\n"
            + "}\n"
            + "float ts(int i) {\n"
            + "  int j = int(clamp(float(i), 0.0, 127.0));\n"
            + "  int q = j / 4;\n"
            + "  int r = j - q * 4;\n"
            + "  vec4 c = uTurn[q];\n"
            + "  return r == 0 ? c.x : r == 1 ? c.y : r == 2 ? c.z : c.w;\n"
            + "}\n"
            + "void main() {\n"
            + "  vec3 p = aPos;\n"
            + "  vWY = uBend > 0.5 ? dot(uMy, vec4(aPos, 1.0)) : aPos.y;\n"
            + "  vWP = uBend > 0.5 ? vec2(dot(uMx, vec4(aPos, 1.0)), dot(uMz, vec4(aPos, 1.0))) : aPos.xz;\n"
            + SWAY
            + "  vec4 vp = uMV * vec4(p, 1.0);\n"
            + "  vec3 nv = (uMV * vec4(aNormal, 0.0)).xyz;\n"
            + "  vec4 clip = uMVP * vec4(p, 1.0);\n"
            + "  if (uBend > 1.5) {\n"                                      // mesh rigida (il robot): alzata tutta intera
            + "    vp.xyz += uUpVv * uLift + uSideVv * uSlide + uZV * uSlideZ;\n"
            + "    clip += uUpClip * uLift + uSideClip * uSlide + uZClip * uSlideZ;\n"
            + "  } else if (uBend > 0.5) {\n"
            + "    float s = (dot(uMz, vec4(p, 1.0)) - uHillK.x) * uHillK.y;\n"
            + "    float fi = floor(s), t = s - fi;\n"
            + "    int i = int(fi);\n"
            + "    float a = hs(i - 1), b = hs(i), c = hs(i + 1), d = hs(i + 2);\n"
            + "    float h = b + 0.5 * t * (c - a + t * (2.0 * a - 5.0 * b + 4.0 * c - d + t * (3.0 * (b - c) + d - a)));\n"
            + "    float dh = 0.5 * (c - a + t * (2.0 * (2.0 * a - 5.0 * b + 4.0 * c - d) + 3.0 * t * (3.0 * (b - c) + d - a))) * uHillK.y;\n"
            + "    vp.xyz += uUpVv * h;\n"
            + "    clip += uUpClip * h;\n"
            + "    nv -= uZV * (dh * dot(uMy.xyz, aNormal));\n"
            + "    a = ts(i - 1); b = ts(i); c = ts(i + 1); d = ts(i + 2);\n"
            + "    h = b + 0.5 * t * (c - a + t * (2.0 * a - 5.0 * b + 4.0 * c - d + t * (3.0 * (b - c) + d - a)));\n"
            + "    dh = 0.5 * (c - a + t * (2.0 * (2.0 * a - 5.0 * b + 4.0 * c - d) + 3.0 * t * (3.0 * (b - c) + d - a))) * uHillK.y;\n"
            // curva vera: le righe del sentiero girano con lui e restano perpendicolari (prima scorrevano solo di lato, e le casse in curva diventavano rombi)
            + "    if (uHillK.z > 0.5) {\n"
            + "      float wx = dot(uMx, vec4(p, 1.0)), ax = abs(wx), xe = sign(wx) * (min(ax, 3.0) + 5.0 * (1.0 - exp(-max(ax - 3.0, 0.0) / 5.0)));\n"
            + "      float co = inversesqrt(1.0 + dh * dh), si = dh * co, dz = -xe * si;\n"
            + "      h += xe * (co - 1.0);\n"
            + "      vp.xyz += uSideVv * h + uZV * dz;\n"
            + "      clip += uSideClip * h + uZClip * dz;\n"
            + "      float nx = dot(uMx.xyz, aNormal), nz = dot(uMz.xyz, aNormal);\n"
            + "      nv += uSideVv * (nx * (co - 1.0) + nz * si) + uZV * (nz * (co - 1.0) - nx * si);\n"
            + "    } else {\n"
            + "      vp.xyz += uSideVv * h;\n"
            + "      clip += uSideClip * h;\n"
            + "      nv -= uZV * (dh * dot(uMx.xyz, aNormal));\n"
            + "    }\n"
            + "  }\n"
            + "  vP = vp.xyz;\n"
            + "  vN = nv;\n"
            + "  vCol = aColor * uTint.rgb;\n"
            + "  vFog = clamp((-vp.z - uFog.x) * uFog.y, 0.0, uFog.z);\n"
            + "  vUV = aUV;\n"
            + "  vSh = (uLightMVP * vec4(p + aNormal * 0.06, 1.0)).xyz * 0.5 + 0.5;\n"   // spostato lungo la normale: niente acne
            + "  gl_Position = clip;\n"
            + "}\n";

    /**
     * La roccia che sta tra la camera e il robot, più in alto dei suoi piedi, si apre attorno a lui con una retinatura: una parete non lo
     * nasconde mai. uMood[5] = robot nello spazio della camera, e quota sopra cui si apre.
     */
    static final String PEEK =
            "  if (uPeek > 0.5 && uAlpha < 0.995 && fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) >= uAlpha) discard;\n"      // chi sta svanendo
            + "  if (uPeek > 0.5 && vWY > uMood[5].w) {\n"
            + "    HP vec3 rb = uMood[5].xyz;\n"
            + "    HP float q = dot(vP, rb) / dot(rb, rb);\n"
            + "    float keep = max(smoothstep(0.95, 1.55, length(vP - rb * q) / max(q, 0.05)), smoothstep(0.80, 0.93, q));\n"
            + "    HP float dt = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));\n"
            + "    if (dt >= keep) discard;\n"
            + "  }\n";

    // Le texture arrivano da Android con il colore già moltiplicato per la trasparenza.
    // Oggetti opachi: luce in spazio lineare (sole, cielo, terra, riflesso, bordo luminoso), foschia, tono filmico.
    public static final String FRAGMENT =
            HP
            + "precision mediump float;\n"
            + "uniform sampler2D uTex;\n"
            + "uniform sampler2D uShadow;\n"
            + "uniform float uShadowOn;\n"
            + "varying HP vec3 vSh;\n"
            + "varying HP float vWY;\n"                    // quota nel mondo prima dei dossi: precisa anche a mezza precisione, la trama non trema
            + "varying HP vec2 vWP;\n"
            + "varying HP vec2 vUV;\n"                     // coordinate texture precise: niente strisce lontano dall'inizio
            + "uniform vec3 uFogColor;\n"
            + "uniform vec3 uLightV;\n"                     // verso il sole, nello spazio della camera
            + "uniform vec3 uUpV;\n"                        // l'alto, nello spazio della camera
            + "uniform vec2 uSpec;\n"                       // forza e durezza del riflesso
            + "uniform float uOpaque;\n"
            + "uniform float uCut;\n"
            + "uniform float uEmissive;\n"
            + "uniform float uAlpha;\n"
            + "uniform vec3 uGrade;\n"
            + "uniform vec4 uFire[4];\n"                 // luci di fuoco nello spazio della camera: posizione e forza
            + "uniform float uFireOn;\n"
            + "uniform vec4 uMood[11];\n"                 // atmosfera (Gfx3D.mood): foschia in alto, luci, nebbie e ombre, scintille e bordi
            + "uniform HP float uClock;\n"               // secondi: fa scorrere la lava
            + "uniform float uPeek;\n"
            + "uniform float uSnow;\n"
            + "varying vec3 vCol;\n"
            + "varying vec3 vN;\n"
            + "varying vec3 vP;\n"
            + "varying float vFog;\n"
            + "HP float depthAt(HP vec2 uv) { HP vec2 e = texture2D(uShadow, uv).rg; return e.x + e.y / 255.0; }\n"
            // quattro confronti mescolati come un filtro bilineare: bordo morbido, niente scalini
            + "float sunLight(float nl) {\n"
            + "  if (uShadowOn < 0.5) return 1.0;\n"
            + "  HP vec2 st = vSh.xy * " + SHADOW_SIZE + ".0 - 0.5;\n"
            + "  HP vec2 b = floor(st);\n"
            + "  vec2 f = st - b;\n"
            + "  b = (b + 0.5) / " + SHADOW_SIZE + ".0;\n"
            + "  HP float o = 1.0 / " + SHADOW_SIZE + ".0;\n"
            + "  HP float d = vSh.z - 0.0006 - 0.0016 * (1.0 - nl);\n"
            + "  float s00 = step(d, depthAt(b)), s10 = step(d, depthAt(b + vec2(o, 0.0)));\n"
            + "  float s01 = step(d, depthAt(b + vec2(0.0, o))), s11 = step(d, depthAt(b + vec2(o, o)));\n"
            + "  float s = mix(mix(s00, s10, f.x), mix(s01, s11, f.x), f.y);\n"
            + "  vec2 q = abs(vSh.xy * 2.0 - 1.0);\n"
            + "  return mix(s, 1.0, smoothstep(0.8, 1.0, max(max(q.x, q.y), abs(vSh.z * 2.0 - 1.0))));\n"
            + "}\n"
            // fuoco (FireFx): rumore a valori, senza seni né tabelle, uguale su tutte le schede grafiche
            + "HP float fh(HP vec2 p) { p = fract(p * vec2(0.1031, 0.1130)); p += dot(p, p.yx + 33.33); return fract((p.x + p.y) * p.x); }\n"
            + "float fnoise(HP vec2 p) {\n"
            + "  HP vec2 i = floor(p); vec2 f = p - i; f = f * f * (3.0 - 2.0 * f);\n"
            + "  return mix(mix(fh(i), fh(i + vec2(1.0, 0.0)), f.x), mix(fh(i + vec2(0.0, 1.0)), fh(i + vec2(1.0, 1.0)), f.x), f.y);\n"
            + "}\n"
            + "float fn3(HP vec3 p) {\n"
            + "  HP vec3 i = floor(p); vec3 f = p - i; f = f * f * (3.0 - 2.0 * f);\n"
            + "  HP vec2 a = i.xy + i.z * vec2(37.0, 17.0) + 311.0, b = a + vec2(37.0, 17.0);\n"
            + "  vec4 l = vec4(fh(a), fh(a + vec2(1.0, 0.0)), fh(a + vec2(0.0, 1.0)), fh(a + 1.0));\n"
            + "  vec4 h = vec4(fh(b), fh(b + vec2(1.0, 0.0)), fh(b + vec2(0.0, 1.0)), fh(b + 1.0));\n"
            + "  l = mix(l, h, f.z);\n"
            + "  return mix(mix(l.x, l.y, f.x), mix(l.z, l.w, f.x), f.y);\n"
            + "}\n"
            // crosta di magma (nemici del rogo): il colore del vertice è la posizione nel modello; rosso-verde-blu = roccia, w = calore
            + "vec4 crustAt(HP vec3 p) {\n"
            + "  float m = fn3(p * 2.3 + 7.0), n = fn3(p + (m - 0.5) * 0.5), g = fn3(p * 8.5);\n"
            + "  float r = abs(n - 0.5) + (m - 0.5) * 0.05, r2 = abs(m - 0.5);\n"
            + "  float heat = 1.0 - smoothstep(0.0, 0.075, r);\n"                      // spaccature larghe
            + "  heat = max(heat, 0.75 * (1.0 - smoothstep(0.0, 0.035, r2)) * (1.0 - smoothstep(0.08, 0.2, r)));\n"   // crepe sottili che partono da quelle
            + "  heat = max(heat, smoothstep(0.70, 0.80, n) * (0.7 + 0.5 * g));\n"       // chiazze dove la crosta manca
            + "  vec3 rock = mix(vec3(0.10, 0.08, 0.075), vec3(0.32, 0.25, 0.22), g * 0.65 + m * 0.35) * smoothstep(0.0, 0.2, r + 0.03);\n"
            + "  return vec4(rock, heat);\n"
            + "}\n"
            + "vec4 fireAt(vec2 q, float seed, float age, float kk) {\n"
            + "  float type = floor(kk * 0.5) * 2.0, k = kk - type;\n"
            + "  HP vec2 o = vec2(seed * 91.0, seed * 57.0);\n"
            + "  if (type > 13.0) {\n"                                       // petalo o coriandolo: volteggia mostrando ora la faccia ora il taglio
            + "    float w = seed * 40.0 + age * 9.0, sw = sin(w), cw = cos(w), fl = 0.35 + 0.65 * abs(sin(w * 1.3 + seed * 9.0));\n"
            + "    vec2 e = vec2(q.x * cw - q.y * sw, (q.x * sw + q.y * cw) * 1.45 / fl);\n"
            + "    float a = smoothstep(0.0, 0.14, 0.78 - length(e) - 0.22 * max(0.0, e.x)) * k, g = fract(seed * 7.3);\n"
            + "    vec3 c = g < 0.42 ? vec3(1.0, 0.62, 0.74) : g < 0.66 ? vec3(1.0, 0.97, 0.94) : g < 0.86 ? vec3(1.0, 0.80, 0.34) : vec3(0.74, 0.70, 1.0);\n"
            + "    return vec4(c * (0.70 + 0.34 * fl) * a, a);\n"
            + "  }\n"
            + "  if (type > 11.0) {\n"                                       // banco di nebbia, polvere o fumo basso: soffice, sfilacciato, si apre e si dissolve
            + "    HP vec2 p = o + q * 1.15 + vec2(age * 0.9, 0.0);\n"
            + "    float n = fnoise(p) * 0.55 + fnoise(p * 2.4) * 0.3 + fnoise(p * 5.3) * 0.15;\n"
            + "    float a = smoothstep(0.02, 0.85, 1.0 - length(q) + (n - 0.5) * 0.9) * k * smoothstep(0.0, 0.25, age) * (1.0 - smoothstep(0.7, 1.0, age));\n"
            + "    return vec4(uMood[2].rgb * (0.72 + 0.56 * n) * a, a);\n"
            + "  }\n"
            + "  if (type > 9.0) {\n"                                        // fiocco di fuliggine o cenere: scaglia irregolare che rotola, dal nero al grigio
            + "    float w = seed * 40.0 + age * 14.0, sw = sin(w), cw = cos(w);\n"
            + "    vec2 e = vec2(q.x * cw - q.y * sw, (q.x * sw + q.y * cw) * (1.3 + 1.5 * abs(sin(w * 0.7))));\n"
            + "    float a = smoothstep(0.0, 0.25, 0.72 - length(e) + (fnoise(o + e * 2.6) - 0.5) * 0.7) * k;\n"
            + "    float g = fract(seed * 7.3);\n"
            + "    return vec4(mix(vec3(0.012), vec3(0.58, 0.54, 0.51), g * g) * a, a);\n"
            + "  }\n"
            + "  if (type > 7.0) {\n"                                        // scintilla: nocciolo incandescente e alone morbido
            + "    float r = max(0.0, 1.0 - length(q)), a = r * r * k;\n"
            + "    return vec4(uMood[3].rgb * a + (uMood[3].rgb * 0.45 + 0.42) * smoothstep(0.55, 0.85, r) * k, a * 0.3);\n"
            + "  }\n"
            + "  if (type > 3.0) {\n"                                        // a terra: bagliore sul terreno, o terra bruciata con le braci
            + "    float r = 1.0 - min(1.0, length(q)), g = fnoise(o + q * 2.5) * 0.6 + fnoise(o + q * 7.0) * 0.4;\n"
            + "    if (type < 5.0) { float a = r * r * k * (0.75 + 0.5 * g); return vec4(vec3(1.0, 0.36, 0.07) * a, a * 0.25); }\n"
            + "    float a = smoothstep(0.05, 0.5, r + (g - 0.5) * 0.5) * k;\n"
            + "    float e = smoothstep(0.62, 0.8, fnoise(o + q * 9.0 + age)) * a;\n"
            + "    return vec4(vec3(0.035, 0.022, 0.018) * a + vec3(1.0, 0.33, 0.05) * e, a);\n"
            + "  }\n"
            + "  if (dot(q, q) > 1.25) return vec4(0.0);\n"                  // angoli del riquadro: inutile calcolare
            + "  HP vec2 p = o + vec2(q.x * 2.0, q.y * 0.95 - age * 2.6);\n"
            + "  float n = fnoise(p * 1.3) * 0.46 + fnoise(p * 2.9) * 0.32 + fnoise(p * 6.3) * 0.22;\n"
            + "  if (type > 1.0) {\n"                                        // fumo: scuro, arrossato da sotto finché è giovane
            + "    float r = 1.0 - length(q) + (n - 0.5) * 0.9;\n"
            + "    float a = smoothstep(0.08, 0.8, r) * k * smoothstep(0.0, 0.2, age) * (1.0 - age);\n"
            + "    vec3 c = mix(vec3(0.30, 0.11, 0.05), vec3(0.075, 0.065, 0.065), smoothstep(0.0, 0.5, age + q.y * 0.25));\n"
            + "    return vec4(c * (0.7 + 0.6 * n) * a, a);\n"
            + "  }\n"
            + "  float up = q.y * 0.5 + 0.5;\n"
            + "  float x = q.x + (n - 0.5) * 1.3 * up;\n"                    // la punta si torce, la base resta ferma
            + "  float body = 1.0 - length(vec2(x * (1.05 + 0.55 * up), q.y * 0.98));\n"
            + "  float h = body * 1.45 + (n - 0.5) * (1.5 + 1.5 * up) - age * age * 0.7 - up * 0.10;\n"
            + "  float a = smoothstep(0.02, 0.62, h) * k * smoothstep(0.0, 0.15, age) * (1.0 - smoothstep(0.6, 1.0, age));\n"
            + "  vec2 b = 1.0 - smoothstep(0.62, 0.98, abs(q)); a *= b.x * b.y;\n"   // mai tagliata dal bordo del riquadro
            + "  float t = h * (1.1 - 0.7 * age);\n"
            + "  vec3 c = mix(vec3(0.42, 0.045, 0.008), vec3(0.98, 0.30, 0.035), smoothstep(0.05, 0.42, t));\n"
            + "  c = mix(c, vec3(1.0, 0.66, 0.16), smoothstep(0.42, 0.95, t));\n"
            + "  c = mix(c, vec3(1.0, 0.93, 0.66), smoothstep(1.0, 1.6, t));\n"
            + "  return vec4(c * a, a * 0.5);\n"                            // un po' additivo: dove si sovrappongono si scaldano
            + "}\n"
            // lava: placche di crosta scura che si muovono piano, crepe incandescenti e zone dove il magma è scoperto
            + "vec3 lavaAt(HP vec2 p, HP float t) {\n"
            + "  HP vec2 q = p * 0.62 + vec2(0.0, t * 0.05);\n"
            + "  vec2 w = vec2(fnoise(q * 0.8 + t * 0.035), fnoise(q * 0.8 + 17.3 - t * 0.03)) - 0.5;\n"
            + "  float a = abs(fnoise(q * 1.7 + w * 1.9) * 2.0 - 1.0), b = abs(fnoise(q * 3.9 - w * 2.6 + 5.1) * 2.0 - 1.0);\n"
            + "  float open = smoothstep(0.52, 0.80, fnoise(q * 0.55 + w * 1.4 + vec2(t * 0.03, 9.7)));\n"
            + "  float grain = fnoise(p * 7.0 + w * 3.0);\n"
            + "  float heat = max(1.0 - smoothstep(0.0, 0.34, a * 0.75 + b * 0.25), open * (0.50 + 0.42 * fnoise(p * 2.1 + w * 4.0 + vec2(0.0, t * 0.12)) + 0.10 * grain));\n"
            + "  heat = clamp(heat + 0.10 + 0.06 * sin(t * 1.3 + a * 9.0), 0.0, 1.2);\n"
            + "  vec3 c = mix(vec3(0.13, 0.035, 0.02) * (0.6 + 0.8 * grain), vec3(0.72, 0.12, 0.015), smoothstep(0.08, 0.42, heat));\n"
            + "  c = mix(c, vec3(1.0, 0.42, 0.05), smoothstep(0.38, 0.72, heat));\n"
            + "  return mix(c, vec3(1.0, 0.82, 0.36), smoothstep(0.78, 1.12, heat));\n"
            + "}\n"
            // cortina ai lati del percorso: uv = metri lungo il sentiero e in altezza; r = seme, g = altezza, b = 0 muro di fuoco e fumo, 1 nebbia
            + "vec4 curtainAt(HP vec2 uv, vec3 v, HP float t) {\n"
            + "  float h = uv.y / v.g;\n"
            + "  if (v.b > 0.5) {\n"
            + "    HP vec2 p = vec2(uv.x * 0.11 + v.r * 31.0 - t * 0.05, uv.y * 0.24 + t * 0.02);\n"
            + "    float n = fnoise(p) * 0.5 + fnoise(p * 2.3 + 5.0) * 0.32 + fnoise(p * 5.1) * 0.18;\n"
            + "    float a = smoothstep(0.42, 0.85, n + 0.10 - h * 0.30) * (1.0 - smoothstep(0.35, 1.0, h)) * smoothstep(0.0, 0.3, h);\n"
            + "    return vec4(uMood[2].rgb * (0.8 + 0.4 * n) * a, a) * 0.55;\n"
            + "  }\n"
            + "  HP vec2 s = vec2(uv.x * 0.17 + v.r * 13.0 + t * 0.03, uv.y * 0.15 - t * 0.34);\n"
            + "  float sn = fnoise(s) * 0.55 + fnoise(s * 2.3 + 3.0) * 0.3 + fnoise(s * 5.7) * 0.15;\n"
            + "  float tall = 0.24 + 0.52 * fnoise(vec2(uv.x * 0.13 + v.r * 9.0, t * 0.22));\n"          // il fuoco cresce e cala lungo il fronte
            + "  HP vec2 p = vec2(uv.x * 0.62 + v.r * 37.0, uv.y * 0.46 - t * 2.3);\n"
            + "  float n = fnoise(p) * 0.46 + fnoise(p * 2.2 + 1.7) * 0.32 + fnoise(p * 4.9) * 0.22;\n"
            + "  float heat = (1.0 - h / tall) * 0.95 + (n - 0.5) * 1.7;\n"
            + "  float a = smoothstep(0.03, 0.55, heat);\n"
            + "  vec3 c = mix(vec3(0.46, 0.05, 0.008), vec3(0.98, 0.31, 0.035), smoothstep(0.05, 0.5, heat));\n"
            + "  c = mix(c, vec3(1.0, 0.70, 0.2), smoothstep(0.55, 1.1, heat));\n"
            + "  float sa = smoothstep(0.26, 0.60, sn + 0.10) * smoothstep(0.02, 0.2, h) * (1.0 - smoothstep(0.6, 1.0, h + (sn - 0.5) * 0.5));\n"
            + "  vec3 sc = mix(vec3(0.025, 0.022, 0.022), vec3(0.23, 0.215, 0.21), smoothstep(0.35, 0.75, sn));\n"
            + "  sc += vec3(0.62, 0.16, 0.03) * sn * exp(-max(0.0, h - tall * 0.55) * 7.0);\n"          // il fumo è arrossato da sotto
            + "  return vec4(mix(sc * sa, c, a), max(sa, a * 0.8));\n"
            + "}\n"
            // mare aperto: increspature di quattro taglie, le più fini solo da vicino
            + "float seaH(HP vec2 p, HP float d) {\n"
            + "  HP float t = uClock;\n"
            + "  HP vec2 q = vec2(p.x * 0.8 - p.y * 0.6, p.x * 0.6 + p.y * 0.8), s = vec2(p.x * 0.34 + p.y * 0.94, p.y * 0.34 - p.x * 0.94);\n"      // ogni taglia girata per conto suo: niente quadretti
            + "  float h = fnoise(p * 0.016 + t * 0.02) * 5.0 + fnoise(q * vec2(0.055, 0.075) + vec2(t * 0.10, -t * 0.07)) * 1.7;\n"
            + "  h += (fnoise(s * vec2(0.19, 0.25) - vec2(t * 0.22, t * 0.16)) + 0.6 * fnoise(q * 0.37 + t * 0.2)) * 0.45 * (1.0 - smoothstep(160.0, 700.0, d));\n"
            + "  h += fnoise(q * vec2(0.75, 0.62) + vec2(t * 0.5, t * 0.35)) * 0.16 * (1.0 - smoothstep(40.0, 180.0, d));\n"
            + "  return h;\n"
            + "}\n"
            + "float blob(HP vec4 b) {\n"
            + "  HP vec3 d = b.xyz - vP;\n"
            + "  HP float h = dot(d, uUpV);\n"
            + "  return step(-0.22, h) * (1.0 - smoothstep(0.30, 1.0, length(d - uUpV * h) / max(b.w, 0.01)));\n"
            + "}\n"
            + "void main() {\n"
            + PEEK
            + "  if (uSpec.x < -7.5) {\n"                                    // lago: increspature fini, cielo e bosco riflessi, fondo verde chiaro a riva; vCol.r = profondità
            + "    HP vec2 p = vWP; HP float t = uClock; float d = length(vP), e = 0.10 + d * 0.006, near = 1.0 - smoothstep(12.0, 60.0, d);\n"
            + "    HP vec2 q1 = p * vec2(0.42, 0.62) + vec2(t * 0.16, t * 0.11), q2 = vec2(p.x * 0.8 - p.y * 0.6, p.x * 0.6 + p.y * 0.8) * 1.45 - vec2(t * 0.22, -t * 0.17), q3 = vec2(p.x * 0.34 + p.y * 0.94, p.y * 0.34 - p.x * 0.94) * 3.9 + vec2(t * 0.45, t * 0.38);\n"
            + "    vec2 g = vec2(fnoise(q1 + vec2(0.35, 0.0)) - fnoise(q1 - vec2(0.35, 0.0)), fnoise(q1 + vec2(0.0, 0.35)) - fnoise(q1 - vec2(0.0, 0.35))) * mix(0.09, 0.24, near);\n"
            + "    g += vec2(fnoise(q2 + vec2(0.3, 0.0)) - fnoise(q2 - vec2(0.3, 0.0)), fnoise(q2 + vec2(0.0, 0.3)) - fnoise(q2 - vec2(0.0, 0.3))) * 0.22 * (0.12 + 0.88 * near);\n"
            + "    g += vec2(fnoise(q3 + vec2(0.3, 0.0)) - fnoise(q3 - vec2(0.3, 0.0)), fnoise(q3 + vec2(0.0, 0.3)) - fnoise(q3 - vec2(0.0, 0.3))) * 0.16 * near;\n"
            + "    vec3 xv = vec3(1.0, 0.0, 0.0), zv = cross(xv, uUpV), n = normalize(uUpV - (xv * g.x + zv * g.y) * 0.9), v = -normalize(vP);\n"
            + "    float nv = max(dot(n, v), 0.0), fr = 0.04 + 0.96 * pow(1.0 - nv, 3.6);\n"
            + "    vec3 r = reflect(-v, n);\n"
            + "    float up = dot(r, uUpV), tl = 0.17 + 0.16 * fnoise(vec2(r.x * 5.0 + p.y * 0.012, 3.0)) + 0.10 * abs(r.x);\n"
            + "    vec3 sky = mix(vec3(0.86, 0.93, 0.98), vec3(0.34, 0.60, 0.90), smoothstep(0.1, 0.8, up));\n"
            + "    vec3 refl = mix(uSpec.y > 0.5 ? vec3(0.42, 0.66, 0.78) : vec3(0.17, 0.29, 0.16), sky, smoothstep(tl - 0.07, tl + 0.09, up));\n"
            + "    float dp = vCol.r, w1 = fnoise(p * 0.21 + 5.0);\n"
            + "    vec3 body = mix(vec3(0.36, 0.50, 0.30), vec3(0.12, 0.42, 0.40), smoothstep(0.0, 0.35, dp)); body = mix(body, vec3(0.05, 0.27, 0.32), smoothstep(0.25, 0.95, dp + (w1 - 0.5) * 0.2));\n"
            + "    if (uSpec.y > 0.5) { body = mix(vec3(0.46, 0.86, 0.74), vec3(0.06, 0.62, 0.68), smoothstep(0.0, 0.45, dp)); body = mix(body, vec3(0.01, 0.34, 0.56), smoothstep(0.40, 1.05, dp + (w1 - 0.5) * 0.35)); }\n"      // laguna: turchese
            + "    float ca = abs(fnoise(q2 * 1.3) - 0.5) + abs(fnoise(q3 * 0.8 + 7.0) - 0.5);\n"
            + "    body += vec3(0.30, 0.34, 0.20) * smoothstep(0.16, 0.0, ca) * (1.0 - smoothstep(0.0, 0.40, dp)) * near;\n"      // la rete di luce sul fondale basso
            + "    float sh = mix(0.62, 1.0, sunLight(0.8));\n"
            + "    vec3 c = mix(body * sh, refl, fr);\n"
            + "    float sp = max(dot(n, normalize(v + uLightV)), 0.0);\n"
            + "    c += vec3(1.0, 0.95, 0.80) * (pow(sp, 260.0) * 1.3 + pow(sp, 30.0) * 0.10) * sh;\n"
            + "    float fo = smoothstep(0.075, 0.0, dp + (fnoise(p * 1.9 + vec2(t * 0.25, 0.0)) - 0.5) * 0.09 + 0.02 * sin(t * 1.1 + p.y * 0.7));\n"
            + "    c = mix(c, vec3(0.93, 0.97, 0.97), fo * 0.55 * near);\n"
            + "    gl_FragColor = vec4(mix(c, uFogColor, vFog), 1.0);\n"
            + "    return;\n"
            + "  }\n"
            + "  if (uSpec.x < -6.5) {\n"                                    // tornado: nastri di polvere e vapore che si avvitano; vUV.x = altezza del nastro, vUV.y = lungo il giro
            + "    HP float y = vUV.y * 9.0 - uClock * 2.2;\n"
            + "    HP float x = vUV.x * 2.2 + vCol.g * 31.0;\n"
            + "    float a1 = fnoise(vec2(x * 2.2, y * 0.55)), a2 = fnoise(vec2(x * 6.0 + 7.0, y * 1.1)), a3 = fnoise(vec2(x * 13.0 + 3.0, y * 1.6));\n"
            + "    float n = a1 * 0.45 + a2 * 0.33 + a3 * 0.22;\n"
            + "    float edge = min(vUV.x, 1.0 - vUV.x) * 2.0, tip = min(1.0, min(vUV.y * 6.0, (0.80 - vUV.y) * 5.0));\n"
            + "    float a = smoothstep(0.05, 0.55, edge + (n - 0.5) * 1.1) * smoothstep(0.20, 0.52, n) * tip * 0.94 * uAlpha;\n"
            + "    float lit = 0.5 + 0.5 * dot(normalize(vN), uLightV);\n"
            + "    vec3 c = mix(vec3(0.17, 0.145, 0.13), vec3(0.80, 0.71, 0.63), smoothstep(0.30, 0.72, n) * (0.35 + 0.65 * lit)) * vCol.b;\n"
            + "    if (vCol.r < 0.5) { c = mix(vec3(0.30, 0.55, 0.74), vec3(0.96, 0.99, 1.0), smoothstep(0.44, 0.74, a1 * 0.7 + a2 * 0.3)); a *= smoothstep(0.34, 0.66, a1 * 0.6 + a2 * 0.4); }\n"      // corrente ascensionale: aria azzurra con le creste bianche
            + "    c *= clamp(dot(uMood[2].rgb, vec3(0.66)), 0.0, 1.0);\n"
            + "    gl_FragColor = vec4(mix(c * a, uFogColor * a, vFog * 0.6), a);\n"
            + "    return;\n"
            + "  }\n"
            + "  if (uSpec.x < -5.5) {\n"                                    // cascata: fili d'acqua che corrono sempre più veloci, bordi sfilacciati, in fondo solo vapore
            + "    HP float y = vUV.y * vCol.r * 10.0, run = sqrt(y + 0.4) * 2.6 - uClock * 3.4;\n"
            + "    HP float x = vUV.x * vCol.b * 3.0 + vCol.g * 31.0;\n"
            + "    float a1 = fnoise(vec2(x * 2.6, run)), a2 = fnoise(vec2(x * 6.5 + 7.0, run * 1.7)), a3 = fnoise(vec2(x * 0.9 + 3.0, run * 0.55));\n"
            + "    float n = a1 * 0.45 + a2 * 0.30 + a3 * 0.25;\n"
            + "    float edge = min(vUV.x, 1.0 - vUV.x) * 2.0;\n"
            + "    float a = smoothstep(0.0, 0.45, edge + (n - 0.5) * 0.9) * smoothstep(0.22 + 0.25 * vUV.y, 0.72, n + 0.12) * (1.0 - smoothstep(0.62, 1.0, vUV.y + (a3 - 0.5) * 0.25));\n"
            + "    float gl = (1.0 - smoothstep(0.5, 3.2, y)) * smoothstep(0.0, 0.30, edge + (a1 - 0.5) * 0.5);\n"
            + "    a = max(a, gl * 0.80);\n"
            + "    vec3 c = mix(uMood[2].rgb * vec3(0.78, 0.86, 0.95), vec3(0.98, 0.98, 0.97), smoothstep(0.42, 0.75, n));\n"
            + "    c = mix(c, mix(vec3(0.13, 0.24, 0.27), vec3(0.93, 0.97, 0.98), smoothstep(0.44, 0.68, a2 * 0.6 + a1 * 0.4)), gl);\n"
            + "    c *= clamp(dot(uMood[2].rgb, vec3(0.72)), 0.0, 1.0);\n"      // di notte l'acqua non brilla da sola
            + "    gl_FragColor = vec4(mix(c * a, uFogColor * a, vFog), a) * 0.94;\n"
            + "    return;\n"
            + "  }\n"
            + "  if (uSpec.x < -4.5) {\n"
            + "    vec4 k = texture2D(uTex, vUV);\n"
            + "    k.rgb /= max(k.a, 0.01);\n"
            + "    float wet = clamp(k.a * 2.0 - 1.0, 0.0, 1.0);\n"
            + "    HP vec2 p = (vUV - 0.5) * uSpec.y;\n"
            + "    HP float d = length(vP), e = 0.35 + d * 0.004;\n"
            + "    float h0 = seaH(p, d), hx = seaH(p + vec2(e, 0.0), d), hz = seaH(p + vec2(0.0, e), d);\n"
            + "    vec3 zv = cross(vec3(1.0, 0.0, 0.0), uUpV);\n"
            + "    vec3 n = normalize(uUpV + (vec3(1.0, 0.0, 0.0) * (h0 - hx) + zv * (h0 - hz)) * (0.95 / e));\n"
            + "    vec3 v = -normalize(vP);\n"
            + "    float sh = mix(0.66, 1.0, smoothstep(0.36, 0.58, fnoise(p * 0.0075 + vec2(uClock * 0.006, 3.0))));\n"      // ombre delle nuvole sul mare
            + "    float fr = 0.05 + 0.95 * pow(1.0 - max(dot(n, v), 0.0), 4.0);\n"
            + "    float sp = max(dot(n, normalize(v + uLightV)), 0.0);\n"
            + "    vec3 w = k.rgb * (0.80 + 0.9 * (dot(n, uUpV) - 0.75)) + vec3(0.62, 0.66, 0.78) * (fr + 0.05);\n"
            + "    w += vec3(1.0, 0.80, 0.55) * (pow(sp, 9.0) * 0.20 + pow(sp, 70.0) * 0.8);\n"                             // scia dorata del sole
            + "    vec3 c = mix(k.rgb, w, wet) * sh;\n"
            + "    float ed = uOpaque > 0.5 ? 1.0 : 1.0 - smoothstep(0.37, 0.49, length(vUV - 0.5));\n"      // la laguna sfuma nel mare aperto
            + "    gl_FragColor = vec4(mix(c, uFogColor, 0.75 * (1.0 - exp(-d * 0.00055))) * ed, ed);\n"
            + "    return;\n"
            + "  }\n"
            + "  if (uSpec.x < -3.5) {\n"                                    // nuvole volumetriche già illuminate: mare (opaco) e cumuli (trasparenti)
            + "    vec4 k = texture2D(uTex, vUV, -0.7);\n"
            + "    float f = 1.0 - exp(-length(vP) * uSpec.y);\n"
            + "    if (uOpaque > 0.5) {\n"
            + "      vec3 k2 = texture2D(uTex, vUV * 0.63 + vec2(0.31, 0.57), -0.7).rgb;\n"
            + "      k.rgb = mix(k.rgb, k2, smoothstep(0.35, 0.65, fnoise(vUV * 1.7)));\n"
            + "      float wide = texture2D(uTex, vUV * 0.13 + vec2(0.37 + uClock * 0.0004, 0.13)).g;\n"      // grandi zone in luce e in ombra: la ripetizione non si nota
            + "      gl_FragColor = vec4(mix(k.rgb * vCol * mix(vec3(0.50, 0.54, 0.66), vec3(0.95, 0.90, 0.86), smoothstep(0.45, 0.95, wide)), uFogColor, f), 1.0);\n"
            + "      return;\n"
            + "    }\n"
            + "    float a = k.a * uAlpha;\n"
            + "    if (a < 0.004) discard;\n"
            + "    gl_FragColor = vec4(mix(k.rgb * vCol * uAlpha, uFogColor * a, f), a);\n"
            + "    return;\n"
            + "  }\n"
            + "  if (uSpec.x < -2.5) {\n"
            + "    vec4 k = curtainAt(vUV, vCol, uClock);\n"
            + "    gl_FragColor = vec4(mix(k.rgb, uFogColor * k.a, vFog * 0.45), k.a);\n"
            + "    return;\n"
            + "  }\n"
            + "  if (uSpec.x < -1.5) {\n"
            + "    gl_FragColor = vec4(mix(lavaAt(vUV, uClock), uFogColor, vFog * 0.6), 1.0);\n"
            + "    return;\n"
            + "  }\n"
            + "  if (uSpec.x < -0.5) {\n"
            + "    vec4 f = fireAt(vUV, vCol.r, vCol.g, vCol.b) * uAlpha;\n"
            + "    if (f.a < 0.004 && f.r < 0.004) discard;\n"
            + "    gl_FragColor = f;\n"
            + "    return;\n"
            + "  }\n"
            // vapore (le nuvole del paradiso): la trama è un rilievo (rosso e verde = pendenza, blu = altezza) proiettato dai tre assi, a due taglie;
            // la luce entra nella nuvola, quindi le ombre sono morbide e celesti, i bordi in controluce d'argento
            + "  if (uSpec.y > 350.0 && uSpec.y < 450.0) {\n"
            + "    vec3 n = normalize(vN), xv = vec3(1.0, 0.0, 0.0), zv = cross(xv, uUpV), w = vec3(abs(n.x), abs(dot(n, uUpV)), abs(dot(n, zv)));\n"
            + "    w = w * w * w; w /= w.x + w.y + w.z + 0.001;\n"
            + "    HP vec2 ta = vec2(vUV.y, vWY), tb = vUV, tc = vec2(vUV.x, vWY);\n"
            + "    vec3 a = texture2D(uTex, ta * 0.115).rgb, b = texture2D(uTex, tb * 0.115).rgb, c = texture2D(uTex, tc * 0.115).rgb;\n"
            + "    vec3 a2 = texture2D(uTex, ta * 0.37 + 0.3).rgb, b2 = texture2D(uTex, tb * 0.37 + 0.3).rgb, c2 = texture2D(uTex, tc * 0.37 + 0.3).rgb;\n"
            + "    vec2 pa = a.rg + 0.35 * a2.rg - 0.675, pb = b.rg + 0.35 * b2.rg - 0.675, pc = c.rg + 0.35 * c2.rg - 0.675;\n"
            + "    vec3 bump = (zv * pa.x + uUpV * pa.y) * w.x + (xv * pb.x + zv * pb.y) * w.y + (xv * pc.x + uUpV * pc.y) * w.z;\n"
            + "    float h = dot(w, vec3(a.b, b.b, c.b)) * 0.62 + dot(w, vec3(a2.b, b2.b, c2.b)) * 0.38, far = 1.0 - smoothstep(25.0, 90.0, -vP.z), rough = uSpec.x * (0.4 + 0.6 * far);\n"
            + "    n = normalize(n + bump * 2.6 * rough);\n"
            + "    vec3 v = -normalize(vP);\n"
            + "    float sh = mix(0.60, 1.0, sunLight(0.6)), l = clamp(dot(n, uLightV) * 0.62 + 0.40, 0.0, 1.0), up = dot(n, uUpV) * 0.5 + 0.5;\n"
            + "    float vl = dot(vCol, vec3(0.3, 0.5, 0.2)), q = (0.70 * l * sh + 0.26 * up) * mix(0.95, 0.42 + 0.85 * h, rough) * vl;\n"
            + "    vec3 k = mix(vec3(0.36, 0.47, 0.70), vec3(0.72, 0.80, 0.94), smoothstep(0.05, 0.55, q));\n"
            + "    k = mix(k, vec3(0.965, 0.970, 0.975), smoothstep(0.50, 1.08, q));\n"
            + "    k += vec3(0.12, 0.10, 0.07) * pow(1.0 - max(dot(n, v), 0.0), 3.0) * sh;\n"
            + "    up = smoothstep(0.05, 0.45, dot(normalize(vN), uUpV));\n"
            + "    k *= mix(vec3(1.0), vec3(0.50, 0.58, 0.74), clamp(up * (uMood[10].x * blob(uMood[6]) * 1.25 + uMood[10].y * blob(uMood[7]) + uMood[10].z * blob(uMood[8]) + uMood[10].w * blob(uMood[9])), 0.0, 1.0));\n"
            + "    if (uMood[4].z > 0.0) {\n"
            + "      float lo = (uMood[4].x - dot(vP, uUpV)) * uMood[4].y + (h - 0.5) * 0.9;\n"
            + "      k = mix(k, uMood[2].rgb, smoothstep(0.0, 1.0, lo) * uMood[4].z);\n"
            + "    }\n"
            + "    gl_FragColor = vec4(mix(min(k, vec3(1.0)), uFogColor, vFog), 1.0);\n"
            + "    return;\n"
            + "  }\n"
            + "  vec4 t;\n"
            + "  vec3 n = normalize(vN), tw = vec3(0.0);\n"
            + "  HP vec2 ta = vec2(0.0), tb = ta, tc = ta;\n"
            + "  if (uSpec.y > 500.0) {\n"                                  // roccia scoscesa: trama proiettata dai tre assi (uv = x e z nel mondo), mai stirata
            + "    HP float wy = vWY;\n"
            + "    float ny = dot(n, uUpV);\n"
            + "    tw = vec3(abs(n.x), max(ny, 0.0), sqrt(max(0.0, 1.0 - n.x * n.x - ny * ny)));\n"
            + "    tw = tw * tw * tw; tw /= tw.x + tw.y + tw.z + 0.001;\n"
            + "    ta = vec2(vUV.y, -wy) * 0.21; tb = vUV * 0.21; tc = vec2(vUV.x, -wy) * 0.21;\n"
            + "    t = texture2D(uTex, ta) * tw.x + texture2D(uTex, tb) * tw.y + texture2D(uTex, tc) * tw.z;\n"
            + "    float st = fnoise(vec2((vUV.x + vUV.y) * 0.42, wy * 0.16)) * 0.6 + fnoise(vec2((vUV.x - vUV.y) * 1.3 + 9.0, wy * 0.45)) * 0.4;\n"      // colature, strati, zone chiare e scure: la trama non si ripete
            + "    t.rgb *= mix(mix(vec3(0.62, 0.60, 0.60), vec3(1.22, 1.17, 1.10), smoothstep(0.25, 0.75, st)), vec3(1.0), smoothstep(0.55, 0.85, ny));\n"
            + "    float l = dot(t.rgb, vec3(0.3, 0.6, 0.1));\n"
            + "    t = vec4(mix(l * vec3(1.02, 0.95, 0.88), t.rgb, smoothstep(0.50, 0.85, ny + (0.45 - l) * 0.5)), 1.0);\n"     // l'erba tiene solo dove non è ripido
            + "  } else t = texture2D(uTex, vUV);\n"
            + "  if (uOpaque < 0.5) {\n"                     // trasparenze semplici: ombre, anelli, bandiera
            + "    float l = mix(0.6 + 0.4 * max(dot(n, uLightV), 0.0), 1.0, uEmissive);\n"
            + "    float a = t.a * uAlpha;\n"
            + "    if (a < 0.01) discard;\n"
            + "    vec3 rgb = t.rgb * vCol * l * uAlpha;\n"
            + "    gl_FragColor = vec4(mix(rgb, uFogColor * a, vFog), a);\n"
            + "    return;\n"
            + "  }\n"
            + "  if (uCut > 0.5 && t.a < 0.45) discard;\n"
            + "//NM\n"
            + "  vec3 tex = t.a > 0.001 ? t.rgb / t.a : t.rgb, vc = vCol;\n"
            + "  if (uSnow > 0.01) {\n"                                       // neve: si posa dove la superficie guarda in su, a chiazze finché è poca
            + "    float n1 = fnoise(vWP * 0.55 + 3.0), n2 = fnoise(vWP * 2.1 + vWY), n3 = fnoise(vWP * 7.0 + vWY * 3.0);\n"
            + "    float up = dot(normalize(vN), uUpV) * 0.6 + dot(n, uUpV) * 0.2;\n"
            + "    float sn = smoothstep(0.42, 0.56, up + (n1 * 0.55 + n2 * 0.30 + n3 * 0.15 - 0.5) * 0.75 + (uSnow - 1.0) * 1.1);\n"
            + "    n = normalize(mix(n, normalize(vN) + uUpV * 0.2 + vec3(n2 - 0.5, 0.0, n1 - 0.5) * 0.5 + vec3(n3 - 0.5, 0.0, 0.5 - n3) * 0.22, sn * 0.9));\n"
            + "    tex = mix(tex, vec3(0.72, 0.77, 0.87) * (0.86 + 0.14 * n3 + 0.10 * n2), sn);\n"
            + "    vc = mix(vc, vec3(clamp(dot(vc, vec3(0.34)) + 0.06, 0.40, 1.0)), sn);\n"
            + "  }\n"
            + "  vec3 srgb = min(tex * vc, vec3(1.0));\n"
            + "  float em = uEmissive, heat = 0.0;\n"
            + "  if (uSpec.y < -99.0) { vec4 k = crustAt(vCol * (-uSpec.y - 100.0)); srgb = k.rgb; heat = k.a * em * 2.5; em = 0.0; }\n"
            + "  vec3 alb = srgb * srgb;\n"
            // cristallo (CRYSTAL): riflette cielo, orizzonte e sole, e dentro si vedono le facce di dietro, accese dove la luce esce verso chi guarda
            + "  if (uSpec.y > 250.0 && uSpec.y < 300.0) {\n"
            + "    vec3 g = -normalize(vP), rr = reflect(-g, n), q = refract(-g, n, 0.60);\n"
            + "    float nv = max(dot(n, g), 0.0), fr = 0.05 + 0.95 * pow(1.0 - nv, 4.0), up = dot(rr, uUpV), ls = mix(0.35, 1.0, sunLight(0.7));\n"
            + "    vec3 env = mix(vec3(0.05, 0.07, 0.05), vec3(0.42, 0.62, 0.90), smoothstep(-0.10, 0.45, up)) + vec3(0.85, 0.82, 0.70) * smoothstep(0.22, 0.0, abs(up - 0.06)) * 0.55;\n"
            + "    env += vec3(1.0, 0.95, 0.82) * (pow(max(dot(rr, uLightV), 0.0), 90.0) * 5.0 + pow(max(dot(rr, uLightV), 0.0), 9.0) * 0.45) * ls;\n"
            + "    vec3 k1 = normalize(vec3(0.62, 0.35, 0.70)), k2 = normalize(vec3(-0.80, 0.28, 0.53)), k3 = normalize(vec3(0.15, -0.90, 0.40));\n"
            + "    vec2 u = vUV;\n"
            + "    float f1 = step(0.0, sin(dot(q, k1) * 9.0 + (u.x - u.y) * 4.5)), f2 = step(0.0, sin(dot(q, k2) * 7.0 + (u.x + 0.4 * u.y) * 6.0 + 1.0)), f3 = step(0.0, sin(dot(q, k3) * 8.0 + (u.y * 1.2 + u.x * 0.5) * 7.0 + 2.0));\n"      // le facce in fondo, a spigoli netti
            + "    float in1 = 0.05 + 0.26 * f1 * f2 + 0.20 * f3 * (1.0 - f1) + 0.12 * f2 + 0.42 * f1 * f3 * (1.0 - f2);\n"
            + "    float glow = pow(max(dot(q, -uLightV) * 0.5 + 0.5, 0.0), 4.0), ed = smoothstep(0.045, 0.0, min(min(u.x, u.y), 1.0 - u.x - u.y));\n"
            + "    vec3 c = alb * in1 * (0.55 + 0.75 * ls) + alb * glow * 0.40 * ls * (0.4 + 0.6 * f1) + vec3(0.25, 0.75, 0.72) * ed * 0.16;\n"
            + "    c = mix(c, env, fr * 0.80 + 0.04) + vec3(1.0, 0.97, 0.9) * pow(max(dot(n, normalize(uLightV + g)), 0.0), 120.0) * 2.5 * ls;\n"
            + "    c = mix(c, uFogColor * uFogColor, vFog); c = (c * (2.51 * c + 0.03)) / (c * (2.43 * c + 0.59) + 0.14);\n"
            + "    gl_FragColor = vec4(sqrt(clamp(c, 0.0, 1.0)), 1.0);\n"
            + "    return;\n"
            + "  }\n"
            + "  vec3 v = -normalize(vP);\n"
            + "  float nl = max(dot(n, uLightV), 0.0);\n"
            + "  float hemi = dot(n, uUpV) * 0.5 + 0.5;\n"
            + "  vec3 amb = mix(vec3(" + GND_R + ", " + GND_G + ", " + GND_B + "), vec3(" + SKY_R + ", " + SKY_G + ", " + SKY_B + "), hemi);\n"
            + "  vec3 sun = vec3(" + SUN_R + ", " + SUN_G + ", " + SUN_B + ");\n"
            + "  float sh = nl > 0.0 ? sunLight(nl) : 1.0;\n"
            + "  nl *= mix(sh, 1.0, uMood[2].w);\n"               // dove la luce rimbalza ovunque le ombre sono meno nere
            + "  float lum = dot(srgb, vec3(0.299, 0.587, 0.114));\n"
            + "  float cav = smoothstep(0.03, 0.4, lum);\n"                 // le parti scure della trama sono incavi: prendono meno luce dal cielo
            + "  vec3 c = alb * (sun * (nl * 0.95) + amb * (1.95 * (0.60 + 0.40 * cav))) * uGrade;\n"
            + "  if (uCut > 0.5) c += alb * sun * 0.3 * max(-dot(n, uLightV), 0.0) * sunLight(0.5) * uGrade;\n"   // foglie in controluce
            + "  if (uSpec.x > 0.0) {\n"
            + "    vec3 h = normalize(uLightV + v);\n"
            + "    float fres = pow(1.0 - max(dot(n, v), 0.0), 3.0);\n"
            + "    float gloss = smoothstep(0.1, 0.55, lum);\n"               // lucido solo dove la superficie è liscia e chiara, opaco nelle crepe
            + "    c += sun * uSpec.x * gloss * pow(max(dot(n, h), 0.0), min(abs(uSpec.y), 200.0) * (0.5 + gloss)) * nl;\n"
            + "    c += vec3(" + SKY_R + ", " + SKY_G + ", " + SKY_B + ") * fres * gloss * 1.4 * max(0.0, uSpec.x - 0.35) / 0.65;\n"
            + "  }\n"
            // luce di contorno (solo i personaggi: durezza del riflesso negativa): il bordo controluce si accende del colore del cielo e
            // del sole, la sagoma si stacca dal fondo anche quando il personaggio è piccolo sullo schermo
            + "  if (uSpec.y < 0.0) {\n"
            + "    float rim = pow(1.0 - max(dot(n, v), 0.0), 3.4);\n"
            + "    vec3 rc = mix((vec3(" + SKY_R + ", " + SKY_G + ", " + SKY_B + ") * 0.55 + sun * 0.35) * 0.55, uMood[1].rgb * 0.95, uMood[3].w);\n"     // il bordo è acceso dalla luce del posto
            + "    c += rc * rim * 0.75 * (0.35 + 0.65 * hemi);\n"
            + "  }\n"
            // ombre morbide sotto il robot, le nuvole e l'aquila: calcolate nel punto stesso, quindi seguono qualunque superficie (gradoni, rocce, assi, isole)
            + "  if (uMood[10].x + uMood[10].y + uMood[10].z + uMood[10].w > 0.0) {\n"
            + "    float up = smoothstep(0.05, 0.45, dot(n, uUpV));\n"
            + "    c *= 1.0 - uMood[10].x * up * blob(uMood[6]);\n"
            + "    c *= 1.0 - uMood[10].y * up * blob(uMood[7]);\n"
            + "    c *= 1.0 - uMood[10].z * up * blob(uMood[8]);\n"
            + "    c *= 1.0 - uMood[10].w * up * blob(uMood[9]);\n"
            + "  }\n"
            + "  c += alb * uMood[1].rgb * (uMood[1].w * abs(n.x) * (0.6 + 0.4 * hemi));\n"     // chiarore dai lati: il bosco in fiamme, l'aurora, il tramonto
            + "  if (uFireOn > 0.5) {\n"
            + "    for (int i = 0; i < 4; i++) {\n"
            + "      HP vec3 d = uFire[i].xyz - vP;\n"
            + "      HP float q = dot(d, d);\n"
            + "      float at = uFire[i].w / (1.0 + 0.16 * q) * (1.0 - smoothstep(90.0, 260.0, q));\n"
            + "      float fl = max(dot(n, d * inversesqrt(q + 0.01)), 0.0);\n"
            + "      c += (alb + 0.012) * uMood[1].rgb * at * (0.16 + 0.84 * fl);\n"
            + "    }\n"
            + "  }\n"
            + "  if (uMood[4].z > 0.0) {\n"                                 // chi sta in basso affonda nelle nuvole, con un orlo sfilacciato
            + "    float lo = (uMood[4].x - dot(vP, uUpV)) * uMood[4].y + (fnoise(vUV * 1.4 + uClock * 0.05) - 0.5) * 0.7;\n"
            + "    c = mix(c, uMood[2].rgb * uMood[2].rgb, smoothstep(0.0, 1.0, lo) * uMood[4].z);\n"
            + "  }\n"
            + "  vec3 fogc = uFogColor * uFogColor;\n"
            + "  fogc = mix(fogc, uMood[0].rgb * uMood[0].rgb, uMood[0].w * smoothstep(-5.0, 3.5, dot(vP, uUpV)));\n"   // in alto la foschia cambia colore
            + "  c = mix(c, fogc, vFog);\n"
            + "  c = (c * (2.51 * c + 0.03)) / (c * (2.43 * c + 0.59) + 0.14);\n"
            + "  c = sqrt(clamp(c, 0.0, 1.0));\n"
            + "  c = mix(vec3(dot(c, vec3(0.299, 0.587, 0.114))), c, 0.9);\n"
            + "  c = mix(c, srgb, em);\n"
            + "  if (uSpec.y < 0.0) {\n"                              // personaggi: un colore oltre 1 arde di luce propria (crepe, occhi, punte)
            + "    float mx = uSpec.y < -99.0 ? 0.0 : max(vCol.r, max(vCol.g, vCol.b));\n"
            + "    c = mix(c, vCol / max(mx, 1.0), smoothstep(1.0, 1.6, mx) * (1.0 - vFog));\n"
            + "    vec3 lava = mix(vec3(0.85, 0.13, 0.01), vec3(1.0, 0.52, 0.07), smoothstep(0.25, 0.75, heat));\n"
            + "    c = mix(c, mix(lava, vec3(1.0, 0.88, 0.5), smoothstep(0.8, 1.25, heat)), smoothstep(0.05, 0.45, heat) * (1.0 - vFog));\n"
            + "  }\n"
            + "  gl_FragColor = vec4(c, 1.0);\n"
            + "}\n";

    /**
     * Come FRAGMENT, con le mappe di rilievo: la normale si piega secondo la mappa della trama. Il riferimento tangente si ricava
     * per ogni punto dalle derivate di posizione e coordinate texture (niente dati in più nei vertici), quindi va bene per qualunque
     * modo di stendere la trama. Serve GL_OES_standard_derivatives: senza, si usa FRAGMENT. Il rilievo sfuma con la distanza.
     */
    public static final String FRAGMENT_NM = "#extension GL_OES_standard_derivatives : enable\n" + FRAGMENT
            .replace("uniform sampler2D uShadow;\n", "uniform sampler2D uShadow;\nuniform sampler2D uNorm;\nuniform float uNM;\n")
            .replace("varying vec3 vP;\n", "varying HP vec3 vP;\n")
            // derivate piccolissime vicino alla camera: a mezza precisione (molti telefoni) i prodotti andrebbero a zero e la
            // normale diventerebbe NaN (nero). Si riportano a grandezza 1 prima dei conti: il risultato non cambia
            .replace("void main() {\n", "vec3 bumped(vec3 N, HP vec3 p, HP vec2 uv) {\n"
                    + "  HP vec3 dp1 = dFdx(p), dp2 = dFdy(p);\n"
                    + "  HP vec2 du1 = dFdx(uv), du2 = dFdy(uv);\n"
                    + "  HP vec3 ap = max(abs(dp1), abs(dp2));\n"
                    + "  HP vec2 au = max(abs(du1), abs(du2));\n"
                    + "  HP float sp = max(max(ap.x, ap.y), ap.z), su = max(au.x, au.y);\n"
                    + "  if (sp <= 0.0 || su <= 0.0) return N;\n"
                    + "  vec3 e1 = vec3(dp1 / sp), e2 = vec3(dp2 / sp);\n"
                    + "  vec2 w1 = vec2(du1 / su), w2 = vec2(du2 / su);\n"
                    + "  vec3 q2 = cross(e2, N), q1 = cross(N, e1);\n"
                    + "  vec3 T = q2 * w1.x + q1 * w2.x, B = q2 * w1.y + q1 * w2.y;\n"
                    + "  float tb = max(dot(T, T), dot(B, B));\n"
                    + "  if (tb < 1e-4) return N;\n"
                    + "  float k = inversesqrt(tb);\n"
                    + "  vec3 m = texture2D(uNorm, uv).xyz * 2.0 - 1.0;\n"
                    + "  return normalize(T * (k * m.x) + B * (k * m.y) + N * m.z);\n"
                    + "}\n"
                    + "void main() {\n")
            .replace("//NM\n", "  if (uNM > 0.5) {\n"
                    + "    vec3 bn = uSpec.y > 500.0 ? bumped(n, vP, ta) * tw.x + bumped(n, vP, tb) * tw.y + bumped(n, vP, tc) * tw.z + n * 0.001 : bumped(n, vP, vUV);\n"
                    + "    n = normalize(mix(bn, n, smoothstep(18.0, 40.0, -vP.z)));\n"
                    + "  }\n");


    /**
     * Lo stesso shader senza i rami che servono solo a fuoco, nuvole, acqua e trasparenze, e senza "discard": con quello nel programma
     * molti telefoni non possono scartare in anticipo i punti coperti e li calcolano tutti. Terreno, rocce e personaggi (quasi tutto lo
     * schermo) si disegnano con questo.
     */
    public static String solid(String f) { return strip(f).replace(PEEK, ""); }

    private static String strip(String f) {
        int a = f.indexOf("  if (uSpec.x < -7.5)"), b = f.indexOf("  vec4 t;\n  vec3 n");
        f = f.substring(0, a) + f.substring(b);
        a = f.indexOf("  if (uOpaque < 0.5) {"); b = f.indexOf("  if (uCut > 0.5 && t.a");
        return f.substring(0, a) + f.substring(f.indexOf('\n', b) + 1);
    }

    /** Il ridotto per la roccia vicina alla camera: quello con l'apertura attorno al robot (PEEK); solid lo toglie. */
    public static String solidPeek(String f) { return strip(f); }

    /** Solo il ramo del vapore: le nuvole del paradiso, che riempiono lo schermo, senza tutto il resto e senza "discard". */
    public static String cloud(String f) {
        String s = f.replace(PEEK, ""), k = "  if (uSpec.y > 350.0 && uSpec.y < 450.0) {\n";
        int a = s.indexOf("  if (uSpec.x < -7.5)"), v = s.indexOf(k), b = s.indexOf("    return;\n  }\n  vec4 t;\n  vec3 n");
        return s.substring(0, a) + s.substring(v + k.length(), b) + "}\n";
    }

    /** La mesh è vapore (Eden.VAPOR)? La sua trama è un rilievo, non un colore: col programma ridotto si vedrebbe a strisce viola e gialle (è successo fino al 27 dicembre). */
    public static boolean isCloud(Mesh m) { return !m.blend && !m.cutout && m.spec > -0.5f && m.shine > 350f && m.shine < 450f; }

    /** Valore di Mesh.shine delle gemme. */
    static final float CRYSTAL = 270f;

    /** La mesh si può disegnare col programma ridotto? */
    public static boolean isSolid(Mesh m) { return !m.blend && !m.cutout && m.spec > -0.5f && !isCloud(m); }

    // ---- ombre: profondità vista dal sole, scritta in due canali (OpenGL ES 2 non garantisce le texture di profondità)
    public static final String SHADOW_VERTEX =
            "uniform mat4 uMVP;\n"
            + "uniform float uTime;\n"
            + "attribute vec3 aPos;\n"
            + "attribute vec2 aUV;\n"
            + "attribute float aSway;\n"
            + "varying vec2 vUV;\n"
            + "void main() {\n"
            + "  vec3 p = aPos;\n"
            + SWAY
            + "  vUV = aUV;\n"
            + "  gl_Position = uMVP * vec4(p, 1.0);\n"
            + "}\n";

    public static final String SHADOW_FRAGMENT =
            HP
            + "precision HP float;\n"
            + "uniform sampler2D uTex;\n"
            + "uniform float uCut;\n"
            + "varying vec2 vUV;\n"
            + "void main() {\n"
            + "  if (uCut > 0.5 && texture2D(uTex, vUV).a < 0.45) discard;\n"
            + "  HP vec2 e = fract(gl_FragCoord.z * vec2(1.0, 255.0));\n"
            + "  e.x -= e.y / 255.0;\n"
            + "  gl_FragColor = vec4(e, 0.0, 1.0);\n"
            + "}\n";

    // ---- dopo la scena: bagliore delle luci forti, correzione colore filmica, vignettatura
    public static final String POST_VERTEX =
            "attribute vec2 aPos;\n"
            + "varying vec2 vUV;\n"
            + "void main() { vUV = aPos * 0.5 + 0.5; gl_Position = vec4(aPos, 0.0, 1.0); }\n";

    /** Rimpicciolisce l'immagine tenendo solo le parti più luminose. */
    public static final String BRIGHT_FRAGMENT =
            "precision mediump float;\n"
            + "uniform sampler2D uTex;\n"
            + "uniform vec2 uTexel;\n"
            + "varying vec2 vUV;\n"
            + "void main() {\n"
            + "  vec3 c = (texture2D(uTex, vUV + uTexel * vec2(-1.0, -1.0)).rgb + texture2D(uTex, vUV + uTexel * vec2(1.0, -1.0)).rgb\n"
            + "      + texture2D(uTex, vUV + uTexel * vec2(-1.0, 1.0)).rgb + texture2D(uTex, vUV + uTexel * vec2(1.0, 1.0)).rgb) * 0.25;\n"
            + "  float l = max(c.r, max(c.g, c.b));\n"
            + "  gl_FragColor = vec4(c * smoothstep(0.66, 1.0, l), 1.0);\n"
            + "}\n";

    /** Sfocatura gaussiana in una direzione (5 letture grazie al filtro lineare). */
    public static final String BLUR_FRAGMENT =
            "precision mediump float;\n"
            + "uniform sampler2D uTex;\n"
            + "uniform vec2 uTexel;\n"
            + "varying vec2 vUV;\n"
            + "void main() {\n"
            + "  vec3 c = texture2D(uTex, vUV).rgb * 0.2270;\n"
            + "  c += (texture2D(uTex, vUV + uTexel * 1.3846).rgb + texture2D(uTex, vUV - uTexel * 1.3846).rgb) * 0.3162;\n"
            + "  c += (texture2D(uTex, vUV + uTexel * 3.2308).rgb + texture2D(uTex, vUV - uTexel * 3.2308).rgb) * 0.0703;\n"
            + "  gl_FragColor = vec4(c, 1.0);\n"
            + "}\n";

    public static final String COMPOSITE_FRAGMENT =
            "precision mediump float;\n"
            + "uniform sampler2D uTex;\n"
            + "uniform sampler2D uBloom;\n"
            + "uniform vec2 uTexel;\n"
            + "varying vec2 vUV;\n"
            + "void main() {\n"
            // bordi lisciati (FXAA leggero): l'erba e le foglie ritagliate non sfarfallano più a scalini
            + "  vec3 L = vec3(0.299, 0.587, 0.114);\n"
            + "  vec3 cm = texture2D(uTex, vUV).rgb;\n"
            + "  float lnw = dot(texture2D(uTex, vUV + uTexel * vec2(-1.0, 1.0)).rgb, L), lne = dot(texture2D(uTex, vUV + uTexel * vec2(1.0, 1.0)).rgb, L);\n"
            + "  float lsw = dot(texture2D(uTex, vUV + uTexel * vec2(-1.0, -1.0)).rgb, L), lse = dot(texture2D(uTex, vUV + uTexel * vec2(1.0, -1.0)).rgb, L);\n"
            + "  float lm = dot(cm, L);\n"
            + "  float lmin = min(lm, min(min(lnw, lne), min(lsw, lse))), lmax = max(lm, max(max(lnw, lne), max(lsw, lse)));\n"
            + "  vec3 c = cm;\n"
            + "  if (lmax - lmin > max(0.06, lmax * 0.12)) {\n"
            + "    vec2 dir = vec2(-((lnw + lne) - (lsw + lse)), (lnw + lsw) - (lne + lse));\n"
            + "    float red = max((lnw + lne + lsw + lse) * 0.03125, 0.008);\n"
            + "    dir = clamp(dir / (min(abs(dir.x), abs(dir.y)) + red), -4.0, 4.0) * uTexel;\n"
            + "    vec3 a = 0.5 * (texture2D(uTex, vUV - dir * 0.1667).rgb + texture2D(uTex, vUV + dir * 0.1667).rgb);\n"
            + "    vec3 b2 = a * 0.5 + 0.25 * (texture2D(uTex, vUV - dir * 0.5).rgb + texture2D(uTex, vUV + dir * 0.5).rgb);\n"
            + "    float lb = dot(b2, L);\n"
            + "    c = (lb < lmin || lb > lmax) ? a : b2;\n"
            + "  }\n"
            + "  vec3 b = texture2D(uBloom, vUV).rgb;\n"
            + "  c = 1.0 - (1.0 - c) * (1.0 - b * 0.55);\n"                       // bagliore sommato "a schermo": niente bianco bruciato
            + "  float l = dot(c, vec3(0.2126, 0.7152, 0.0722));\n"
            + "  float green = clamp((c.g - max(c.r, c.b)) * 3.0, 0.0, 1.0);\n"
            + "  c = mix(vec3(l), c, 0.86 - 0.2 * green);\n"                         // colori meno da cartone, soprattutto il verde acido
            + "  c = mix(c, c * c * (3.0 - 2.0 * c), 0.24);\n"                       // un po' di contrasto filmico
            + "  c *= mix(vec3(0.94, 0.98, 1.07), vec3(1.03, 1.0, 0.95), smoothstep(0.05, 0.85, l));\n"   // ombre fredde, luci calde
            + "  vec2 q = vUV - 0.5;\n"
            + "  c *= mix(0.80, 1.0, smoothstep(0.86, 0.30, length(q * vec2(1.0, 0.85))));\n"
            + "  gl_FragColor = vec4(c, 1.0);\n"
            + "}\n";

    /**
     * Matrice del sole per le ombre: proiezione parallela centrata davanti alla camera, agganciata alla griglia dei pixel della
     * mappa così le ombre non tremolano quando la camera si muove.
     */
    public static void lightMatrix(float[] view, float[] out) { lightMatrix(view, out, 0f, 0f); }

    /** offX, offY = di quanto curve e dossi spostano la telecamera: le ombre si calcolano sul mondo diritto. */
    public static void lightMatrix(float[] view, float[] out, float offX, float offY) {
        float tx = view[12], ty = view[13], tz = view[14];
        float ex = -(view[0] * tx + view[1] * ty + view[2] * tz);
        float ey = -(view[4] * tx + view[5] * ty + view[6] * tz);
        float ez = -(view[8] * tx + view[9] * ty + view[10] * tz);
        ex -= offX; ey -= offY;
        float fx = -view[2], fz = -view[10];
        if (offX != 0f) { fx = 0f; fz = fz < 0 ? -1f : 1f; }
        float fl = (float) Math.sqrt(fx * fx + fz * fz);
        if (fl > 1e-4f) { fx /= fl; fz /= fl; }
        float cx = ex + fx * SHADOW_AHEAD, cy = ey - 2f, cz = ez + fz * SHADOW_AHEAD;
        float dx = -LX, dy = -LY, dz = -LZ;                                    // direzione dei raggi
        float rx = dz, ry = 0, rz = -dx;                                       // destra = raggio x alto
        float rl = (float) Math.sqrt(rx * rx + rz * rz);
        rx /= rl; rz /= rl;
        float ux = ry * dz - rz * dy, uy = rz * dx - rx * dz, uz = rx * dy - ry * dx;   // alto = destra x raggio
        float px = rx * cx + ry * cy + rz * cz, py = ux * cx + uy * cy + uz * cz, pz = dx * cx + dy * cy + dz * cz;
        float texel = 2f * SHADOW_RADIUS / SHADOW_SIZE;
        px = (float) Math.floor(px / texel) * texel;
        py = (float) Math.floor(py / texel) * texel;
        float k = 1f / SHADOW_RADIUS, kd = 1f / SHADOW_DEPTH;
        out[0] = rx * k; out[4] = ry * k; out[8] = rz * k; out[12] = -px * k;
        out[1] = ux * k; out[5] = uy * k; out[9] = uz * k; out[13] = -py * k;
        out[2] = dx * kd; out[6] = dy * kd; out[10] = dz * kd; out[14] = -pz * kd;
        out[3] = 0; out[7] = 0; out[11] = 0; out[15] = 1;
    }

    /** La mesh, messa dove dice model, può gettare ombra dentro l'area coperta dalla matrice del sole? */
    public static boolean inShadowArea(float[] light, float[] model, Mesh m) {
        if (m.radius < 0) return true;
        float x = model[0] * m.cx + model[4] * m.cy + model[8] * m.cz + model[12];
        float y = model[1] * m.cx + model[5] * m.cy + model[9] * m.cz + model[13];
        float z = model[2] * m.cx + model[6] * m.cy + model[10] * m.cz + model[14];
        float sc = Math.max(Math.abs(model[0]) + Math.abs(model[1]) + Math.abs(model[2]), Math.max(Math.abs(model[4]) + Math.abs(model[5]) + Math.abs(model[6]),
                Math.abs(model[8]) + Math.abs(model[9]) + Math.abs(model[10])));
        float r = m.radius * sc / SHADOW_RADIUS;
        float lx = light[0] * x + light[4] * y + light[8] * z + light[12];
        float ly = light[1] * x + light[5] * y + light[9] * z + light[13];
        return lx > -1f - r && lx < 1f + r && ly > -1f - r && ly < 1f + r;
    }
}
