package android.opengl;
import java.io.*;
import java.nio.*;
import java.util.*;
/** Non disegna: scrive ogni chiamata in un file. Generato una volta, si allunga a mano se GlRenderer usa altre funzioni. */
public class GLES20 {
    public static final int GL_ARRAY_BUFFER = 0x8892;
    public static final int GL_BLEND = 0xBE2;
    public static final int GL_CLAMP_TO_EDGE = 0x812F;
    public static final int GL_COLOR_ATTACHMENT0 = 0x8CE0;
    public static final int GL_COLOR_BUFFER_BIT = 0x4000;
    public static final int GL_COMPILE_STATUS = 0x8B81;
    public static final int GL_CULL_FACE = 0xB44;
    public static final int GL_DEPTH_ATTACHMENT = 0x8D00;
    public static final int GL_DEPTH_BUFFER_BIT = 0x100;
    public static final int GL_DEPTH_COMPONENT16 = 0x81A5;
    public static final int GL_DEPTH_TEST = 0xB71;
    public static final int GL_DYNAMIC_DRAW = 0x88E8;
    public static final int GL_EXTENSIONS = 0x1F03;
    public static final int GL_FLOAT = 0x1406;
    public static final int GL_FRAGMENT_SHADER = 0x8B30;
    public static final int GL_FRAMEBUFFER = 0x8D40;
    public static final int GL_FRAMEBUFFER_COMPLETE = 0x8CD5;
    public static final int GL_HIGH_FLOAT = 0x8DF2;
    public static final int GL_LEQUAL = 0x203;
    public static final int GL_LINEAR = 0x2601;
    public static final int GL_LINEAR_MIPMAP_LINEAR = 0x2703;
    public static final int GL_LINK_STATUS = 0x8B82;
    public static final int GL_NEAREST = 0x2600;
    public static final int GL_ONE = 0x1;
    public static final int GL_ONE_MINUS_SRC_ALPHA = 0x303;
    public static final int GL_RENDERBUFFER = 0x8D41;
    public static final int GL_REPEAT = 0x2901;
    public static final int GL_RGBA = 0x1908;
    public static final int GL_STATIC_DRAW = 0x88E4;
    public static final int GL_TEXTURE0 = 0x84C0;
    public static final int GL_TEXTURE1 = 0x84C1;
    public static final int GL_TEXTURE2 = 0x84C2;
    public static final int GL_TEXTURE_2D = 0xDE1;
    public static final int GL_TEXTURE_MAG_FILTER = 0x2800;
    public static final int GL_TEXTURE_MIN_FILTER = 0x2801;
    public static final int GL_TEXTURE_WRAP_S = 0x2802;
    public static final int GL_TEXTURE_WRAP_T = 0x2803;
    public static final int GL_TRIANGLES = 0x4;
    public static final int GL_UNSIGNED_BYTE = 0x1401;
    public static final int GL_VERTEX_SHADER = 0x8B31;
    public static boolean rec;
    private static DataOutputStream out; private static final Map<String, Integer> OPS = new HashMap<String, Integer>(); private static int next = 1;
    public static void open(String f, int w, int h) throws IOException { out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(f), 1 << 20)); out.writeInt(w); out.writeInt(h); }
    public static void close() throws IOException { out.writeByte(255); out.close(); }
    static void str(String s) throws IOException { byte[] b = s.getBytes("UTF-8"); out.writeInt(b.length); out.write(b); }
    public static void op(String name, Object... a) {
        try {
            Integer k = OPS.get(name); if (k == null) { OPS.put(name, k = OPS.size() + 1); out.writeByte(0); out.writeByte(k); str(name); }
            out.writeByte(k); out.writeByte(a.length);
            for (Object v : a) {
                if (v instanceof Integer) { out.writeByte('i'); out.writeInt((Integer) v); } else if (v instanceof Boolean) { out.writeByte('i'); out.writeInt((Boolean) v ? 1 : 0); }
                else if (v instanceof Float) { out.writeByte('f'); out.writeFloat((Float) v); } else if (v instanceof String) { out.writeByte('s'); str((String) v); }
                else { byte[] b = (byte[]) v; out.writeByte('b'); out.writeInt(b.length); out.write(b); }
            }
        } catch (IOException e) { throw new RuntimeException(e); }
    }
    private static void live(String name, Object... a) { if (rec) op(name, a); }
    private static byte[] bytes(float[] v, int at, int n) { ByteBuffer b = ByteBuffer.allocate(n * 4).order(ByteOrder.LITTLE_ENDIAN); for (int i = 0; i < n; i++) b.putFloat(v[at + i]); return b.array(); }
    private static byte[] bytes(Buffer d, int size) {
        if (d == null) return new byte[0]; ByteBuffer b = ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
        if (d instanceof FloatBuffer) { FloatBuffer f = ((FloatBuffer) d).duplicate(); for (int i = 0; i < size / 4; i++) b.putFloat(f.get()); } else { ByteBuffer q = ((ByteBuffer) d).duplicate(); for (int i = 0; i < size; i++) b.put(q.get()); }
        return b.array();
    }
    private static void gen(String k, int n, int[] ids, int o) { for (int i = 0; i < n; i++) { ids[o + i] = next++; op("gen", k, ids[o + i]); } }
    public static void glGenBuffers(int n, int[] i, int o) { gen("Buffers", n, i, o); } public static void glGenTextures(int n, int[] i, int o) { gen("Textures", n, i, o); }
    public static void glGenFramebuffers(int n, int[] i, int o) { gen("Framebuffers", n, i, o); } public static void glGenRenderbuffers(int n, int[] i, int o) { gen("Renderbuffers", n, i, o); }
    private static void del(String k, int n, int[] ids, int o) { for (int i = 0; i < n; i++) if (ids[o + i] != 0) op("del", k, ids[o + i]); }
    public static void glDeleteBuffers(int n, int[] i, int o) { del("Buffers", n, i, o); } public static void glDeleteTextures(int n, int[] i, int o) { del("Textures", n, i, o); }
    public static void glDeleteFramebuffers(int n, int[] i, int o) { del("Framebuffers", n, i, o); } public static void glDeleteRenderbuffers(int n, int[] i, int o) { del("Renderbuffers", n, i, o); }
    public static int glCreateShader(int t) { op("createShader", t, next); return next++; } public static int glCreateProgram() { op("createProgram", next); return next++; }
    public static void glShaderSource(int s, String src) { op("shaderSource", s, src); } public static void glCompileShader(int s) { op("compile", s); } public static void glAttachShader(int p, int s) { op("attach", p, s); }
    public static void glBindAttribLocation(int p, int i, String n) { op("bindAttrib", p, i, n); } public static void glLinkProgram(int p) { op("link", p); }
    public static int glGetUniformLocation(int p, String n) { op("uniform", p, n, next); return next++; }
    public static void glGetProgramiv(int p, int k, int[] o, int i) { o[i] = 1; } public static void glGetShaderiv(int p, int k, int[] o, int i) { o[i] = 1; }
    public static String glGetProgramInfoLog(int p) { return ""; } public static String glGetShaderInfoLog(int p) { return ""; }
    public static void glGetShaderPrecisionFormat(int a, int b, int[] r, int i, int[] p, int j) { r[i] = r[i + 1] = 127; p[j] = 23; }
    public static String glGetString(int k) { return "GL_OES_standard_derivatives GL_OES_depth24"; } public static int glCheckFramebufferStatus(int t) { return GL_FRAMEBUFFER_COMPLETE; }
    public static void glBufferData(int t, int size, Buffer d, int u) { op("bufferData", size, bytes(d, size)); } public static void glBufferSubData(int t, int o, int size, Buffer d) { op("bufferSub", o, bytes(d, size)); }
    public static void glTexImage2D(int t, int l, int f, int w, int h, int b, int g, int ty, Buffer d) { op("texImage", w, h, bytes(d, d == null ? 0 : w * h * 4)); }
    public static void glUniformMatrix4fv(int l, int n, boolean t, float[] v, int o) { live("um4", l, n, bytes(v, o, n * 16)); } public static void glUniform4fv(int l, int n, float[] v, int o) { live("u4v", l, n, bytes(v, o, n * 4)); }
    public static void glUniform1f(int l, float a) { live("Uniform1f", l, a); }
    public static void glUniform1i(int l, int a) { live("Uniform1i", l, a); }
    public static void glUniform2f(int l, float a, float b) { live("Uniform2f", l, a, b); }
    public static void glUniform3f(int l, float a, float b, float c) { live("Uniform3f", l, a, b, c); }
    public static void glUniform4f(int l, float a, float b, float c, float d) { live("Uniform4f", l, a, b, c, d); }
    public static void glDrawArrays(int m, int f, int n) { live("DrawArrays", m, f, n); }
    public static void glClear(int m) { live("Clear", m); }
    public static void glClearColor(float r, float g, float b, float a) { op("ClearColor", r, g, b, a); }
    public static void glVertexAttribPointer(int i, int s, int t, boolean n, int st, int o) { live("VertexAttribPointer", i, s, t, n, st, o); }
    public static void glUseProgram(int p) { op("UseProgram", p); }
    public static void glActiveTexture(int t) { op("ActiveTexture", t); }
    public static void glBindBuffer(int t, int b) { op("BindBuffer", t, b); }
    public static void glBindTexture(int t, int b) { op("BindTexture", t, b); }
    public static void glBindFramebuffer(int t, int b) { op("BindFramebuffer", t, b); }
    public static void glBindRenderbuffer(int t, int b) { op("BindRenderbuffer", t, b); }
    public static void glRenderbufferStorage(int t, int f, int w, int h) { op("RenderbufferStorage", t, f, w, h); }
    public static void glFramebufferTexture2D(int t, int a, int x, int b, int l) { op("FramebufferTexture2D", t, a, x, b, l); }
    public static void glFramebufferRenderbuffer(int t, int a, int x, int b) { op("FramebufferRenderbuffer", t, a, x, b); }
    public static void glTexParameteri(int t, int p, int v) { op("TexParameteri", t, p, v); }
    public static void glGenerateMipmap(int t) { op("GenerateMipmap", t); }
    public static void glViewport(int x, int y, int w, int h) { op("Viewport", x, y, w, h); }
    public static void glEnable(int c) { op("Enable", c); }
    public static void glDisable(int c) { op("Disable", c); }
    public static void glEnableVertexAttribArray(int i) { op("EnableVertexAttribArray", i); }
    public static void glDisableVertexAttribArray(int i) { op("DisableVertexAttribArray", i); }
    public static void glDepthMask(boolean m) { op("DepthMask", m); }
    public static void glDepthFunc(int f) { op("DepthFunc", f); }
    public static void glBlendFunc(int a, int b) { op("BlendFunc", a, b); }
}
