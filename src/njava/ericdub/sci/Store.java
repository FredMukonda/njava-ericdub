package njava.ericdub.sci;

import java.util.LinkedHashMap;
import java.util.Map;

/** Reads and writes saved variables as plain text: one line per value, lists followed by their items. */
final class Store {
    private Store() {}
    static final String HEAD = "ericdub-data 1";

    static String text(Map<String, Val> m) { StringBuilder b = new StringBuilder(HEAD).append('\n'); for (var q : m.entrySet()) put(b, q.getKey(), q.getValue()); return b.toString(); }
    private static String num(double v) { if (v == Math.rint(v) && Math.abs(v) < 1e15) return Long.toString((long) v); return Double.isNaN(v) ? "NaN" : Double.isInfinite(v) ? (v > 0 ? "Inf" : "-Inf") : Double.toString(v); }
    private static void put(StringBuilder b, String n, Val v) {
        b.append(n).append('|'); if (v == null || v instanceof Fn) { b.append("N||\n"); return; }
        if (v instanceof Lst l) { b.append('L').append(l.kind).append('|').append(l.v.size()).append("|\n"); for (int i = 0; i < l.v.size(); i++) put(b, Integer.toString(i + 1), l.v.get(i)); return; }
        Arr a = (Arr) v; b.append(a instanceof Num x ? (x.im == null ? "D" : "C") : a instanceof Str ? "S" : a instanceof Bool ? "B" : a instanceof Int i ? "I" + i.kind : "P" + ((Poly) a).var).append('|'); int[] d = a.dims(); for (int i = 0; i < d.length; i++) b.append(i > 0 ? "x" : "").append(d[i]); b.append('|');
        for (int i = 0; i < a.size(); i++) { if (i > 0) b.append(a instanceof Str ? '\t' : a instanceof Poly ? ';' : ' '); if (a instanceof Num x) b.append(num(x.re[i])); else if (a instanceof Str s) b.append(esc(s.s[i])); else if (a instanceof Bool t) b.append(t.b[i] ? 1 : 0); else if (a instanceof Int k) b.append(k.v[i]); else { double[] p = ((Poly) a).p[i]; for (int j = 0; j < p.length; j++) b.append(j > 0 ? " " : "").append(num(p[j])); } }
        if (a instanceof Num x && x.im != null) for (double w : x.im) b.append(' ').append(num(w)); b.append('\n');
    }
    private static String esc(String s) { return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t"); }
    private static String un(String s) { if (s.indexOf('\\') < 0) return s; StringBuilder b = new StringBuilder(); for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c != '\\' || i + 1 == s.length()) { b.append(c); continue; } c = s.charAt(++i); b.append(c == 'n' ? '\n' : c == 'r' ? '\r' : c == 't' ? '\t' : c); } return b.toString(); }

    private static final class In { String[] l; int p; }
    static Map<String, Val> read(String t, String f) {
        if (!t.startsWith(HEAD)) throw new SciError("load: " + f + " is not an EricDub data file" + (t.startsWith("\ufffdHDF") || t.contains("HDF") ? ". It was saved by Scilab: write its variables to csv files there and read those with NJava's Data.read" : ""), 999);
        In in = new In(); in.l = t.split("\r?\n"); in.p = 1; Map<String, Val> m = new LinkedHashMap<>(); while (in.p < in.l.length) { String s = in.l[in.p]; if (s.isEmpty()) { in.p++; continue; } String n = s.substring(0, s.indexOf('|')); Val v = get(in); if (v != null) m.put(n, v.share()); } return m;
    }
    private static Val get(In in) {
        String s = in.l[in.p++]; int i = s.indexOf('|'), j = s.indexOf('|', i + 1), k = s.indexOf('|', j + 1); String t = s.substring(i + 1, j), d = s.substring(j + 1, k), v = s.substring(k + 1);
        if (t.equals("N")) return null; if (t.charAt(0) == 'L') { Lst l = new Lst(Integer.parseInt(t.substring(1)), java.util.List.of()); int n = Integer.parseInt(d); for (int q = 0; q < n; q++) { Val x = get(in); if (x != null) x.shared = true; l.v.add(x); } return l; }
        String[] ds = d.split("x"); int[] di = new int[ds.length]; int n = 1; for (int q = 0; q < di.length; q++) { di[q] = Integer.parseInt(ds[q]); n *= di[q]; } Arr a;
        switch (t.charAt(0)) {
            case 'S': { String[] q = v.split("\t", -1); Str x = new Str(n, 1); for (int u = 0; u < n; u++) x.s[u] = un(q[u]); a = x; break; }
            case 'P': { Poly x = new Poly(t.substring(1), n, 1); String[] q = v.split(";"); for (int u = 0; u < n; u++) x.p[u] = nums(q[u]); a = x; break; }
            default: { double[] q = n == 0 ? new double[0] : nums(v); if (t.charAt(0) == 'D') a = new Num(n, 1, q); else if (t.charAt(0) == 'C') a = new Num(n, 1, java.util.Arrays.copyOf(q, n), java.util.Arrays.copyOfRange(q, n, 2 * n)); else if (t.charAt(0) == 'B') { Bool x = new Bool(n, 1); for (int u = 0; u < n; u++) x.b[u] = q[u] != 0; a = x; } else { Int x = new Int(Integer.parseInt(t.substring(1)), n, 1); for (int u = 0; u < n; u++) x.v[u] = (long) q[u]; a = x; } }
        }
        return a.dims(di);
    }
    private static double[] nums(String v) { String[] q = v.split(" "); double[] d = new double[q.length]; for (int i = 0; i < d.length; i++) d[i] = q[i].equalsIgnoreCase("nan") ? Double.NaN : q[i].equals("Inf") ? Double.POSITIVE_INFINITY : q[i].equals("-Inf") ? Double.NEGATIVE_INFINITY : Double.parseDouble(q[i]); return d; }
}
