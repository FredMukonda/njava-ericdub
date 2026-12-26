package njava.ericdub.sci;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Turns values into text: single numbers, whole tables, and printf patterns. */
final class Fmt {
    private Fmt() {}
    /** The width of numbers, as set by format(). */
    static final ThreadLocal<int[]> WIDTH = ThreadLocal.withInitial(() -> new int[]{10});

    /** A number in the short form used everywhere in reports: at most 10 characters wide. */
    static String num(double v) { return num(v, WIDTH.get()[0]); }
    static String num(double v, int w) {
        if (Double.isNaN(v)) return "Nan"; if (Double.isInfinite(v)) return v > 0 ? "Inf" : "-Inf"; if (v == 0) return "0";
        double a = Math.abs(v); int ni = a < 1 ? 1 : (int) Math.floor(Math.log10(a) + 1e-15) + 1;
        if (a == Math.rint(a) && a <= Math.pow(10, w - 2)) return String.format(Locale.ROOT, "%.0f", v);
        int dec = w - 2 - ni;
        if (dec >= 0 && a >= Math.pow(10, -(w - 3)) * (1 - 1e-12)) {
            String s = String.format(Locale.ROOT, "%." + dec + "f", v);
            if (s.indexOf('.') >= 0) { int e = s.length(); while (s.charAt(e - 1) == '0') e--; if (s.charAt(e - 1) == '.') e--; s = s.substring(0, e); }
            return s;
        }
        return exp(v, w);
    }
    private static String exp(double v, int w) {
        double a = Math.abs(v); int x = (int) Math.floor(Math.log10(a)); int d = w - 7 - (Math.abs(x) >= 100 ? 1 : 0);
        String s = String.format(Locale.ROOT, "%." + Math.max(0, d) + "e", v).replace('e', 'D'); return s;
    }
    static String cplx(double a, double b) {
        if (b == 0) return num(a); String s = num(Math.abs(b));
        return (a == 0 ? "" : num(a)) + (b < 0 ? "-" : a == 0 ? "" : "+") + "%i" + (s.equals("1") ? "" : "*" + s);
    }
    static String poly(double[] p, String var) {
        StringBuilder b = new StringBuilder(); for (int k = 0; k < p.length; k++) if (p[k] != 0) { double c = p[k]; String s = num(Math.abs(c)); b.append(c < 0 ? "-" : b.length() > 0 ? "+" : ""); if (k == 0) b.append(s); else { if (!s.equals("1")) b.append(s).append('*'); b.append(var); if (k > 1) b.append('^').append(k); } }
        return b.length() == 0 ? "0" : b.toString();
    }

    /** The text of each element. */
    static Str string(Val v) {
        Arr a = (Arr) v; Str z = new Str(a.r, a.c); z.nd = a.nd;
        for (int i = 0; i < z.s.length; i++) z.s[i] = v instanceof Num n ? (n.im == null ? num(n.re[i]) : cplx(n.re[i], n.im[i])) : v instanceof Bool b ? (b.b[i] ? "T" : "F") : v instanceof Int k ? Long.toString(k.v[i]) : v instanceof Str s ? s.s[i] : poly(((Poly) v).p[i], ((Poly) v).var);
        return z;
    }

    /** A value laid out as a table. */
    static String show(Val v) {
        if (v == null) return "    (nothing)\n";
        if (v instanceof Lst l) {
            StringBuilder b = new StringBuilder(); if (l.v.isEmpty()) return "      ()\n";
            for (int i = 0; i < l.v.size(); i++) { String nm = l.names() != null ? (i == 0 ? "type and fields" : i < l.names().s.length ? l.names().s[i] : "item " + (i + 1)) : "(" + (i + 1) + ")"; String t = show(l.v.get(i)); b.append("       ").append(nm).append("\n\n"); for (String q : t.split("\n", -1)) if (!q.isEmpty()) b.append("  ").append(q).append('\n'); b.append('\n'); }
            return b.toString();
        }
        if (v instanceof H || v instanceof H.Many) return "  a part of a drawing\n";
        if (v instanceof Fn f) return "  function " + f.name + "\n";
        if (v instanceof Colon) return "  :\n";
        Arr a = (Arr) v; if (a.size() == 0) return "    []\n";
        if (a.nd != null) {
            StringBuilder b = new StringBuilder(); int p = a.nd[0] * a.nd[1], n = a.size() / p;
            for (int k = 0; k < n; k++) { int[] at = new int[p]; for (int i = 0; i < p; i++) at[i] = i + k * p; StringBuilder ix = new StringBuilder("(:,:"); int q = k; for (int j = 2; j < a.nd.length; j++) { ix.append(',').append(q % a.nd[j] + 1); q /= a.nd[j]; } b.append(ix).append(")\n\n").append(show(a.take(at, a.nd[0], a.nd[1]))).append(k + 1 < n ? "\n" : ""); }
            return b.toString();
        }
        String[] s = new String[a.size()]; Str t = string(a); boolean str = a instanceof Str, bo = a instanceof Bool;
        for (int i = 0; i < s.length; i++) {
            s[i] = str ? "\"" + t.s[i] + "\"" : t.s[i];
            if (a instanceof Num n && n.im == null) { if (s[i].matches("-?\\d+")) s[i] += "."; if (!s[i].startsWith("-")) s[i] = " " + s[i]; }
            else if (a instanceof Num && s[i].matches("-?\\d+")) s[i] += ".";
        }
        int gap = str ? 2 : bo ? 1 : 2; int[] w = new int[a.c]; for (int j = 0; j < a.c; j++) for (int i = 0; i < a.r; i++) w[j] = Math.max(w[j], s[i + j * a.r].length());
        StringBuilder b = new StringBuilder(); int from = 0; boolean parts = false;
        while (from < a.c) {
            int to = from, len = 0; while (to < a.c && (to == from || len + gap + w[to] <= 78)) { len += gap + w[to]; to++; }
            if (to < a.c || parts) { parts = true; b.append("         column ").append(from + 1).append(to - from > 1 ? " to " + to : "").append("\n\n"); }
            for (int i = 0; i < a.r; i++) { StringBuilder q = new StringBuilder(); for (int j = from; j < to; j++) { q.append(" ".repeat(gap)).append(s[i + j * a.r]); q.append(" ".repeat(w[j] - s[i + j * a.r].length())); } b.append(q.toString().stripTrailing()).append('\n'); }
            from = to; if (from < a.c) b.append('\n');
        }
        return b.toString();
    }

    static String escapes(String s) {
        if (s.indexOf('\\') < 0) return s; StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c != '\\' || i + 1 >= s.length()) { b.append(c); continue; } char d = s.charAt(++i); switch (d) { case 'n': b.append('\n'); break; case 't': b.append('\t'); break; case 'r': b.append('\r'); break; case '\\': b.append('\\'); break; default: b.append('\\').append(d); } }
        return b.toString();
    }
    private record Part(String text, String flags, int width, int prec, char conv) {}
    /** C's printf over the rows of the arguments. */
    static String printf(String fn, String pat, Val[] args) {
        String f = escapes(pat); ArrayList<Part> ps = new ArrayList<>(); StringBuilder lit = new StringBuilder(); int nc = 0; ArrayList<Integer> star = new ArrayList<>();
        for (int i = 0; i < f.length(); i++) {
            char c = f.charAt(i); if (c != '%') { lit.append(c); continue; } if (i + 1 < f.length() && f.charAt(i + 1) == '%') { lit.append('%'); i++; continue; }
            int j = i + 1; while (j < f.length() && "-+ #0".indexOf(f.charAt(j)) >= 0) j++; String fl = f.substring(i + 1, j); int k = j; while (k < f.length() && Character.isDigit(f.charAt(k))) k++; int w = k > j ? Integer.parseInt(f.substring(j, k)) : -1; int pr = -1;
            if (k < f.length() && f.charAt(k) == '.') { int q = ++k; while (k < f.length() && Character.isDigit(f.charAt(k))) k++; pr = k > q ? Integer.parseInt(f.substring(q, k)) : 0; }
            while (k < f.length() && (f.charAt(k) == 'l' || f.charAt(k) == 'h')) k++;
            if (k >= f.length()) { lit.append(f.substring(i)); break; }
            if (lit.length() > 0) { ps.add(new Part(lit.toString(), null, 0, 0, '\0')); lit.setLength(0); }
            ps.add(new Part(null, fl, w, pr, f.charAt(k))); nc++; i = k;
        }
        if (lit.length() > 0) ps.add(new Part(lit.toString(), null, 0, 0, '\0'));
        ArrayList<Object[]> cols = new ArrayList<>(); int rows = args.length == 0 ? 1 : Integer.MAX_VALUE;
        for (Val v : args) { Arr a = (Arr) v; if (a.size() == 0) { rows = 0; cols.add(new Object[0]); continue; } rows = Math.min(rows, a.r); for (int j = 0; j < a.c; j++) { Object[] o = new Object[a.r]; for (int i = 0; i < a.r; i++) { int q = i + j * a.r; o[i] = a instanceof Str s ? s.s[q] : a instanceof Bool b ? (b.b[q] ? "T" : "F") : Ops.num(a).re[q]; } cols.add(o); } }
        if (cols.size() < nc) { if (args.length == 0 || true) throw new SciError(fn + ": Wrong number of input arguments: data doesn't fit with format.", 999); }
        if (cols.isEmpty() || nc == 0) rows = 1;
        StringBuilder b = new StringBuilder(); if (rows == Integer.MAX_VALUE) rows = 1;
        for (int r = 0; r < rows; r++) { int c = 0; for (Part p : ps) if (p.text != null) b.append(p.text); else b.append(one(p, cols.get(c++)[r])); }
        return b.toString();
    }
    private static String pad(String s, Part p, boolean zero) { int w = p.width; if (s.length() >= w) return s; if (p.flags.indexOf('-') >= 0) return s + " ".repeat(w - s.length()); if (zero && p.flags.indexOf('0') >= 0) { int k = s.startsWith("-") || s.startsWith("+") ? 1 : 0; return s.substring(0, k) + "0".repeat(w - s.length()) + s.substring(k); } return " ".repeat(w - s.length()) + s; }
    private static String one(Part p, Object v) {
        char c = p.conv;
        if (c == 's' || c == 'c' || v instanceof String) { String s = v instanceof String t ? t : num((Double) v); if (p.prec >= 0 && c == 's' && s.length() > p.prec) s = s.substring(0, p.prec); return pad(s, p, false); }
        double x = (Double) v; if (Double.isNaN(x) || Double.isInfinite(x)) return pad(num(x), p, false);
        String s;
        switch (c) {
            case 'd': case 'i': case 'u': s = Long.toString((long) x); break;
            case 'f': case 'F': s = new java.math.BigDecimal(x).setScale(p.prec < 0 ? 6 : p.prec, java.math.RoundingMode.HALF_EVEN).toPlainString(); if (x < 0 && !s.startsWith("-")) s = "-" + s; break;
            case 'e': case 'E': s = String.format(Locale.ROOT, "%." + (p.prec < 0 ? 6 : p.prec) + "e", new java.math.BigDecimal(x)); if (x == 0) s = String.format(Locale.ROOT, "%." + (p.prec < 0 ? 6 : p.prec) + "e", 0.0); if (c == 'E') s = s.toUpperCase(Locale.ROOT); break;
            case 'g': case 'G': s = general(x, p.prec < 0 ? 6 : Math.max(1, p.prec), p.flags.indexOf('#') >= 0); if (c == 'G') s = s.toUpperCase(Locale.ROOT); break;
            case 'x': s = Long.toHexString((long) x); break; case 'o': s = Long.toOctalString((long) x); break;
            default: throw new SciError("printf: unknown conversion %" + c);
        }
        if (!s.startsWith("-")) { if (p.flags.indexOf('+') >= 0) s = "+" + s; else if (p.flags.indexOf(' ') >= 0) s = " " + s; }
        return pad(s, p, true);
    }
    static String general(double x, int p, boolean keep) {
        if (x == 0) return "0"; String e = String.format(Locale.ROOT, "%." + (p - 1) + "e", new java.math.BigDecimal(x)); int k = e.indexOf('e'), q = Integer.parseInt(e.substring(k + 1)); String s;
        if (q < -4 || q >= p) { String m = e.substring(0, k); if (!keep) m = strip(m); return m + e.substring(k); }
        s = new java.math.BigDecimal(x).setScale(p - 1 - q, java.math.RoundingMode.HALF_EVEN).toPlainString(); return keep ? s : strip(s);
    }
    private static String strip(String s) { if (s.indexOf('.') < 0) return s; int e = s.length(); while (s.charAt(e - 1) == '0') e--; if (s.charAt(e - 1) == '.') e--; return s.substring(0, e); }

    /** One Fortran edit list such as (3(f8.3,1x),a) applied to the rows of a matrix. */
    static List<String> fortran(Arr a, String f) {
        ArrayList<String> items = new ArrayList<>(); expand(f.trim().replaceAll("^\\(|\\)$", ""), items); ArrayList<String> out = new ArrayList<>();
        for (int i = 0; i < a.r; i++) {
            StringBuilder b = new StringBuilder(); int j = 0;
            while (true) {
                boolean used = false;
                for (String t : items) {
                    char c = Character.toLowerCase(t.charAt(0));
                    if (c == '\'' || c == '"') { b.append(t, 1, t.length() - 1); continue; }
                    if (t.matches("(?i)\\d*x")) { b.append(" ".repeat(t.length() == 1 ? 1 : Integer.parseInt(t.substring(0, t.length() - 1)))); continue; }
                    if (t.equals("/")) { out.add(b.toString()); b.setLength(0); continue; }
                    if (j >= a.c) break; int q = i + j++ * a.r; used = true;
                    if (c == 'a') { String s = ((Str) a).s[q]; if (t.length() > 1) { int w = Integer.parseInt(t.substring(1)); s = s.length() > w ? s.substring(0, w) : " ".repeat(w - s.length()) + s; } b.append(s); continue; }
                    double x = Ops.num(a).re[q]; String[] wd = t.substring(1).split("\\."); int w = Integer.parseInt(wd[0]), d = wd.length > 1 ? Integer.parseInt(wd[1].replaceAll("[eE].*", "")) : 0; String s;
                    if (Double.isNaN(x) || Double.isInfinite(x)) s = Double.isNaN(x) ? "NaN" : x > 0 ? "Infinity" : "-Infinity"; else if (c == 'i') s = Long.toString((long) x); else if (c == 'f') s = String.format(Locale.ROOT, "%." + d + "f", x);
                    else { int e = x == 0 ? 0 : (int) Math.floor(Math.log10(Math.abs(x))) + 1; s = String.format(Locale.ROOT, "%." + d + "f", x / Math.pow(10, e)) + "E" + (e < 0 ? "-" : "+") + String.format("%02d", Math.abs(e)); }
                    b.append(s.length() > w ? "*".repeat(w) : " ".repeat(w - s.length()) + s);
                }
                if (j >= a.c || !used) break; out.add(b.toString()); b.setLength(0);
            }
            out.add(b.toString());
        }
        return out;
    }
    private static void expand(String f, List<String> o) {
        int i = 0; while (i < f.length()) {
            char c = f.charAt(i); if (c == ',' || c == ' ') { i++; continue; } if (c == '\'' || c == '"') { int e = f.indexOf(c, i + 1); o.add(f.substring(i, e + 1)); i = e + 1; continue; } if (c == '/') { o.add("/"); i++; continue; }
            int k = i; while (k < f.length() && Character.isDigit(f.charAt(k))) k++; int n = k > i ? Integer.parseInt(f.substring(i, k)) : 1;
            if (k < f.length() && f.charAt(k) == '(') { int d = 0, e = k; do { if (f.charAt(e) == '(') d++; else if (f.charAt(e) == ')') d--; e++; } while (d > 0); for (int q = 0; q < n; q++) expand(f.substring(k + 1, e - 1), o); i = e; continue; }
            if (k < f.length() && Character.toLowerCase(f.charAt(k)) == 'x') { o.add(n + "x"); i = k + 1; continue; }
            int e = k; while (e < f.length() && f.charAt(e) != ',' && f.charAt(e) != '/' && f.charAt(e) != ')') e++; for (int q = 0; q < n; q++) o.add(f.substring(k, e).trim()); i = e;
        }
    }
}
