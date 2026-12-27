#!/usr/bin/env python3
"""Esegue con OpenGL ES vero (Mesa) le chiamate del GlRenderer dell'app registrate da tools/phone (PhoneDump): quello che si vede è quello che fa il telefono.
Controlla anche che ogni programma, quando disegna, abbia ricevuto nel fotogramma tutte le uniform che usa.
Uso: EGL_PLATFORM=surfaceless python3 tools/phone_replay.py file.bin prefisso   ->  prefisso0.png, prefisso1.png, ..."""
import ctypes, os, struct, sys
import numpy as np
from PIL import Image
sys.argv, ARGS = sys.argv[:1], sys.argv[1:]
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from glreplay import gl, make_context

F, V = ctypes.c_float, ctypes.c_void_p
d = open(ARGS[0], "rb").read(); W, H = struct.unpack_from(">ii", d, 0); p = 8
make_context(W, H)
names, ids, loc, src, setv, need, prog, shots, missing = {}, {0: 0}, {}, {}, set(), {}, [0], 0, {}
MAYBE = {"uMx", "uMy", "uMz", "uLift", "uSlide", "uSlideZ", "uFire"}      # servono solo a certe mesh o quando c'è fuoco: chi disegna lo dice con uBend e uFireOn


def num(x): return F(x) if isinstance(x, float) else x


while True:
    k = d[p]; p += 1
    if k == 255: break
    if k == 0:
        i = d[p]; n = struct.unpack_from(">i", d, p + 1)[0]; names[i] = d[p + 5:p + 5 + n].decode(); p += 5 + n; continue
    a = []; c = d[p]; p += 1
    for _ in range(c):
        t = d[p]; p += 1
        if t == 105: a.append(struct.unpack_from(">i", d, p)[0]); p += 4
        elif t == 102: a.append(struct.unpack_from(">f", d, p)[0]); p += 4
        else:
            n = struct.unpack_from(">i", d, p)[0]; b = d[p + 4:p + 4 + n]; p += 4 + n; a.append(b.decode() if t == 115 else b)
    o = names[k]
    if o[0] == "U" and o.startswith("Uniform") or o in ("um4", "u4v"):
        pr, nm, l = loc[a[0]]; setv.add((pr, nm))
        if pr != prog[0]: missing[("uniform %s di un altro programma" % nm, pr)] = 1
        if l < 0: continue
        if o == "um4": gl.glUniformMatrix4fv(l, a[1], 0, a[2])
        elif o == "u4v": gl.glUniform4fv(l, a[1], a[2])
        else: getattr(gl, "gl" + o)(l, *[num(x) for x in a[1:]])
    elif o == "DrawArrays":
        for nm in need.get(prog[0], ()):
            if nm not in MAYBE and (prog[0], nm) not in setv: missing[(nm, prog[0])] = missing.get((nm, prog[0]), 0) + 1
        gl.glDrawArrays(*a)
    elif o == "VertexAttribPointer": gl.glVertexAttribPointer(a[0], a[1], a[2], a[3], a[4], V(a[5]))
    elif o == "gen": x = ctypes.c_uint(); getattr(gl, "glGen" + a[0])(1, ctypes.byref(x)); ids[a[1]] = x.value
    elif o == "del": x = ctypes.c_uint(ids[a[1]]); getattr(gl, "glDelete" + a[0])(1, ctypes.byref(x))
    elif o == "createShader": ids[a[1]] = gl.glCreateShader(a[0])
    elif o == "createProgram": ids[a[0]] = gl.glCreateProgram()
    elif o == "shaderSource": gl.glShaderSource(ids[a[0]], 1, ctypes.byref(ctypes.c_char_p(a[1].encode())), None)
    elif o == "compile":
        gl.glCompileShader(ids[a[0]]); ok = ctypes.c_int(); gl.glGetShaderiv(ids[a[0]], 0x8B81, ctypes.byref(ok))
        if not ok.value: log = ctypes.create_string_buffer(4096); gl.glGetShaderInfoLog(ids[a[0]], 4096, None, log); raise SystemExit("FALLITO shader:\n" + log.value.decode())
    elif o == "attach": gl.glAttachShader(ids[a[0]], ids[a[1]])
    elif o == "bindAttrib": gl.glBindAttribLocation(ids[a[0]], a[1], a[2].encode())
    elif o == "link":
        q = ids[a[0]]; gl.glLinkProgram(q); ok = ctypes.c_int(); gl.glGetProgramiv(q, 0x8B82, ctypes.byref(ok))
        if not ok.value: raise SystemExit("FALLITO link")
        n = ctypes.c_int(); gl.glGetProgramiv(q, 0x8B86, ctypes.byref(n)); L = []
        for i in range(n.value):
            b = ctypes.create_string_buffer(128); z, ty = ctypes.c_int(), ctypes.c_uint(); gl.glGetActiveUniform(q, i, 128, None, ctypes.byref(z), ctypes.byref(ty), b); L.append(b.value.decode().split("[")[0])
        need[a[0]] = L
    elif o == "uniform": loc[a[2]] = (a[0], a[1], gl.glGetUniformLocation(ids[a[0]], a[1].encode()))
    elif o == "UseProgram": prog[0] = a[0]; gl.glUseProgram(ids[a[0]])
    elif o == "bufferData": gl.glBufferData(0x8892, a[0], a[1] or None, 0x88E4)
    elif o == "bufferSub": gl.glBufferSubData(0x8892, a[0], len(a[1]), a[1])
    elif o == "texImage": gl.glTexImage2D(0x0DE1, 0, 0x1908, a[0], a[1], 0, 0x1908, 0x1401, a[2] or None)
    elif o == "texImageRes":
        im = Image.open(a[0]).convert("RGBA")
        if im.size != (a[1], a[2]): im = im.resize((a[1], a[2]), Image.BILINEAR)
        x = np.asarray(im).astype(np.float32); x[..., :3] *= x[..., 3:4] / 255.0
        gl.glTexImage2D(0x0DE1, 0, 0x1908, a[1], a[2], 0, 0x1908, 0x1401, x.astype(np.uint8).tobytes())
    elif o in ("BindBuffer", "BindTexture", "BindFramebuffer", "BindRenderbuffer"): getattr(gl, "gl" + o)(a[0], ids[a[1]])
    elif o == "FramebufferTexture2D": gl.glFramebufferTexture2D(a[0], a[1], a[2], ids[a[3]], a[4])
    elif o == "FramebufferRenderbuffer": gl.glFramebufferRenderbuffer(a[0], a[1], a[2], ids[a[3]])
    elif o == "frame": setv.clear()
    elif o == "shot":
        b = (ctypes.c_ubyte * (W * H * 4))(); gl.glBindFramebuffer(0x8D40, 0); gl.glReadPixels(0, 0, W, H, 0x1908, 0x1401, b)
        Image.frombuffer("RGBA", (W, H), bytes(b), "raw", "RGBA", 0, -1).convert("RGB").save("%s%d.png" % (ARGS[1], shots)); shots += 1
    else: getattr(gl, "gl" + o)(*[num(x) for x in a])
missing = {k: n for k, n in missing.items() if k[0] != "uLightMVP" or n > 1}      # il fondale, disegnato per primo, le ombre non le usa
for (nm, q), n in missing.items(): print("FALLITO programma %d: disegna %d volte senza aver ricevuto %s" % (q, n, nm))
print("TUTTO OK" if not missing else "FALLITI", shots, "fotogrammi")
sys.exit(1 if missing else 0)
