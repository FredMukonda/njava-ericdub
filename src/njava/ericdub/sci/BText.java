package njava.ericdub.sci;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Built-in functions for text. */
final class BText extends B {
    private BText() {}
    interface S1 { String f(String s); }
    static Val each(Val v, S1 g) {
        if (v instanceof Arr a && a.size() == 0) return Num.EMPTY();
        Str s = str(v), z = new Str(s.r, s.c); z.nd = s.nd; for (int i = 0; i < z.s.length; i++) z.s[i] = g.f(s.s[i]); return z;
    }
    static Str str(Val v) { if (v instanceof Str s) return s; if (v instanceof Arr a && a.size() == 0) return new Str(0, 0); throw new SciError("Wrong type for an input argument: text expected, not " + v.typeName() + ".", 246); }
    /** Text split at its line ends, as a column. */
    static Str lines(String t) { if (t.endsWith("\n")) t = t.substring(0, t.length() - 1); return Str.col(t.split("\n", -1)); }
    static String join(Val v, String sep) { return String.join(sep, str(v).s); }
    /** A pattern written /.../ or plainly. */
    static Pattern re(String p) {
        int f = 0; if (p.length() > 1 && p.charAt(0) == '/') { int k = p.lastIndexOf('/'); if (k > 0) { String o = p.substring(k + 1); if (o.contains("i")) f |= Pattern.CASE_INSENSITIVE; if (o.contains("s")) f |= Pattern.DOTALL; if (o.contains("m")) f |= Pattern.MULTILINE; if (o.contains("x")) f |= Pattern.COMMENTS; p = p.substring(1, k); } }
        return Pattern.compile(p, f);
    }
    private static final Pattern NUMBER = Pattern.compile("[-+]?(\\d+\\.?\\d*|\\.\\d+)([eEdD][-+]?\\d+)?");
    static boolean isNumber(String s) {
        s = s.trim(); if (s.isEmpty()) return false; if (NUMBER.matcher(s).matches()) return true;
        return s.matches("[-+]?%(pi|e|eps|inf|nan|i)") || s.matches("(?i)[-+]?(nan|inf)");
    }
    static double value(String s) { return Double.parseDouble(s.replaceAll("[dD]", "e")); }
    /** The value of a text such as "1+2" or of a table of them. */
    static Val evstr(Engine e, Val v) {
        if (!(v instanceof Str s)) return v; if (s.s.length == 0) return Num.EMPTY();
        if (s.s.length == 1) {
            String q = s.s[0].trim(); if (q.isEmpty()) return Num.EMPTY(); if (NUMBER.matcher(q).matches()) return new Num(value(q));
            Ast.Ex x = Parser.expression(s.s[0]); if (x != null) { Val r = e.value(x); r.shared = true; return r; }
        }
        StringBuilder b = new StringBuilder("["); for (int i = 0; i < s.r; i++) { if (i > 0) b.append(";\n"); for (int j = 0; j < s.c; j++) b.append(j > 0 ? "," : "").append(s.s[i + j * s.r]); } b.append("]");
        Ast.Ex x = Parser.expression(b.toString()); if (x == null) throw new SciError("evstr: the text is not a formula", 2); return e.value(x);
    }
    static String part(String s, Num at) { StringBuilder b = new StringBuilder(); for (double d : at.re) { int k = (int) d; b.append(k >= 1 && k <= s.length() ? s.charAt(k - 1) : ' '); } return b.toString(); }

    static void load() {
        v("string", a -> a[0] instanceof Lst || a[0] instanceof Fn ? new Str(a[0].toString()) : ((Arr) a[0]).size() == 0 ? (a[0] instanceof Str ? a[0] : new Str("")).size() == 0 ? Num.EMPTY() : Num.EMPTY() : Fmt.string(a[0]));
        f("evstr", (e, a, n) -> {
            if (n < 2) return r(evstr(e, a[0]));
            Frame f = e.frame; int d = e.depth; try { return r(evstr(e, a[0]), n(0)); } catch (SciError x) { e.frame = f; e.depth = d; e.lastError = x.getMessage(); e.lastErrorNumber = x.number; return r(Num.EMPTY(), n(x.number)); }
        });
        f("execstr", (e, a, n) -> {
            String t = join(a[0], "\n"); boolean c = is(a, 1, "errcatch"); if (!c) { e.execHere(t); return r(n(0)); }
            Frame f = e.frame; int d = e.depth;
            try { e.execHere(t); return r(n(0)); } catch (SciError x) { e.frame = f; e.depth = d; e.lastError = x.getMessage(); e.lastErrorNumber = x.number; return r(n(x.number == 0 ? 999 : x.number)); }
        });
        f("deff", (e, a, n) -> { String t = "function " + s(a[0]) + "\n" + (a.length > 1 ? join(a[1], "\n") : "") + "\nendfunction\n"; e.execHere(t); return r(); });
        v("part", a -> {
            if (a[1] instanceof Poly) throw new SciError("part: give the positions as numbers"); Num at = a[1] instanceof Colon ? null : Ops.num(a[1]);
            return each(a[0], s -> at == null ? s : part(s, at));
        });
        v("ascii", a -> { if (a[0] instanceof Str s) { String t = String.join("", s.s); Num z = new Num(t.isEmpty() ? 0 : 1, t.length()); for (int i = 0; i < t.length(); i++) z.re[i] = t.charAt(i); return z; } StringBuilder b = new StringBuilder(); for (double d : Ops.num(a[0]).re) b.append((char) (int) d); return new Str(b.toString()); });
        v("convstr", a -> { boolean u = a.length > 1 && s(a[1]).equalsIgnoreCase("u"); return each(a[0], s -> u ? s.toUpperCase(Locale.ROOT) : s.toLowerCase(Locale.ROOT)); });
        v("tolower", a -> each(a[0], s -> s.toLowerCase(Locale.ROOT))); v("toupper", a -> each(a[0], s -> s.toUpperCase(Locale.ROOT)));
        v("emptystr", a -> { if (a.length == 0) return new Str(""); if (a.length == 1) { Arr x = (Arr) a[0]; if (x.size() == 0) return Num.EMPTY(); return new Str(x.r, x.c); } int p = i(a, 0), q = i(a, 1); return p <= 0 || q <= 0 ? Num.EMPTY() : new Str(p, q); });
        v("gettext", a -> a[0]); also("gettext", "_");
        v("stripblanks", a -> {
            boolean tab = truth(a, 1); int side = a.length > 2 ? i(a, 2) : 0;
            return each(a[0], s -> { int i = 0, j = s.length(); if (side <= 0) while (i < j && (s.charAt(i) == ' ' || tab && s.charAt(i) == '\t')) i++; if (side >= 0) while (j > i && (s.charAt(j - 1) == ' ' || tab && s.charAt(j - 1) == '\t')) j--; return s.substring(i, j); });
        });
        v("strsubst", a -> {
            String p = s(a[1]), q = s(a[2]);
            if (is(a, 3, "r") || is(a, 3, "regexp")) { Pattern x = re(p); return each(a[0], s -> x.matcher(s).replaceFirst(q.replaceAll("\\\\(\\d)", "\\$$1"))); }
            return each(a[0], s -> p.isEmpty() ? s : s.replace(p, q));
        });
        f("strindex", (e, a, n) -> {
            String s = join(a[0], ""); Str p = str(a[1]); boolean rx = is(a, 2, "r") || is(a, 2, "regexp"); ArrayList<int[]> h = new ArrayList<>();
            for (int k = 0; k < p.s.length; k++) { if (p.s[k].isEmpty()) throw new SciError("strindex: Wrong size for input argument #2: Non-empty string expected.", 999); if (rx) { Matcher m = re(p.s[k]).matcher(s); while (m.find()) if (m.end() > m.start()) h.add(new int[]{m.start() + 1, k + 1}); } else for (int i = s.indexOf(p.s[k]); i >= 0; i = s.indexOf(p.s[k], i + 1)) h.add(new int[]{i + 1, k + 1}); }
            h.sort((x, y) -> x[0] != y[0] ? x[0] - y[0] : x[1] - y[1]); Num z = new Num(h.isEmpty() ? 0 : 1, h.size()), w = new Num(z.r, z.c); for (int i = 0; i < h.size(); i++) { z.re[i] = h.get(i)[0]; w.re[i] = h.get(i)[1]; } return r(z, w);
        });
        v("strcat", a -> {
            if (a[0].isEmpty()) return Num.EMPTY(); Str s = str(a[0]);
            if (a.length > 2 && !(is(a, 2, "r") || is(a, 2, "c"))) { StringBuilder b = new StringBuilder(); for (Val q : a) b.append(join(q, "")); return new Str(b.toString()); }
            String sep = a.length > 1 && !a[1].isEmpty() ? s(a[1]) : ""; if (a.length < 3) return new Str(String.join(sep, s.s));
            if (is(a, 2, "r")) { Str z = new Str(1, s.c); for (int j = 0; j < s.c; j++) z.s[j] = String.join(sep, java.util.Arrays.copyOfRange(s.s, j * s.r, (j + 1) * s.r)); return z; }
            Str z = new Str(s.r, 1); for (int i = 0; i < s.r; i++) { StringBuilder b = new StringBuilder(); for (int j = 0; j < s.c; j++) b.append(j > 0 ? sep : "").append(s.s[i + j * s.r]); z.s[i] = b.toString(); } return z;
        });
        v("tokens", a -> {
            String s = s(a[0]), d = a.length > 1 ? join(a[1], "") : " \t"; ArrayList<String> o = new ArrayList<>(); StringBuilder b = new StringBuilder();
            for (char c : s.toCharArray()) if (d.indexOf(c) >= 0) { if (b.length() > 0) o.add(b.toString()); b.setLength(0); } else b.append(c); if (b.length() > 0) o.add(b.toString()); return o.isEmpty() ? Num.EMPTY() : Str.col(o.toArray(new String[0]));
        });
        f("strsplit", (e, a, n) -> {
            String s = s(a[0]); if (a.length == 1) { String[] o = new String[s.length()]; for (int i = 0; i < o.length; i++) o[i] = s.substring(i, i + 1); return r(o.length == 0 ? new Str("") : Str.col(o)); }
            ArrayList<String> o = new ArrayList<>(), m = new ArrayList<>(); int lim = a.length > 2 ? i(a, 2) : Integer.MAX_VALUE;
            if (a[1] instanceof Str d) {
                int from = 0; if (d.s.length == 1 && d.s[0].length() > 1 && d.s[0].startsWith("/") && d.s[0].lastIndexOf('/') > 0) { Matcher x = re(d.s[0]).matcher(s); while (o.size() < lim && x.find()) { o.add(s.substring(from, x.start())); m.add(x.group()); from = x.end(); } }
                else while (o.size() < lim) { int best = -1; String w = ""; for (String q : d.s) { int k = q.isEmpty() ? -1 : s.indexOf(q, from); if (k >= 0 && (best < 0 || k < best)) { best = k; w = q; } } if (best < 0) break; o.add(s.substring(from, best)); m.add(w); from = best + w.length(); }
                o.add(s.substring(from));
            } else { int from = 0; for (double q : Ops.num(a[1]).re) { o.add(s.substring(from, (int) q)); from = (int) q; } o.add(s.substring(from)); }
            return r(Str.col(o.toArray(new String[0])), m.isEmpty() ? Num.EMPTY() : Str.col(m.toArray(new String[0])));
        });
        f("grep", (e, a, n) -> {
            Str s = str(a[0]), p = str(a[1]); boolean rx = is(a, 2, "r"); ArrayList<Double> z = new ArrayList<>(), w = new ArrayList<>();
            for (int i = 0; i < s.s.length; i++) for (int k = 0; k < p.s.length; k++) if (rx ? re(p.s[k]).matcher(s.s[i]).find() : s.s[i].contains(p.s[k])) { z.add(i + 1.0); w.add(k + 1.0); break; }
            return r(Num.row(z.stream().mapToDouble(x -> x).toArray()), Num.row(w.stream().mapToDouble(x -> x).toArray()));
        });
        f("regexp", (e, a, n) -> {
            String s = s(a[0]); Matcher m = re(s(a[1])).matcher(s); boolean once = is(a, 2, "o"); ArrayList<Double> b = new ArrayList<>(), c = new ArrayList<>(); ArrayList<String> t = new ArrayList<>(), g = new ArrayList<>(); int gc = m.groupCount();
            while (m.find()) { b.add(m.start() + 1.0); c.add((double) m.end()); t.add(m.group()); for (int i = 1; i <= gc; i++) g.add(m.group(i) == null ? "" : m.group(i)); if (once) break; }
            Str f = new Str(t.size(), Math.max(1, gc)); if (gc > 0) for (int i = 0; i < t.size(); i++) for (int j = 0; j < gc; j++) f.s[i + j * t.size()] = g.get(i * gc + j);
            return r(Num.row(b.stream().mapToDouble(x -> x).toArray()), Num.row(c.stream().mapToDouble(x -> x).toArray()), t.isEmpty() ? new Str("") : Str.col(t.toArray(new String[0])), f);
        });
        v("isnum", a -> { Str s = str(a[0]); Bool z = new Bool(s.r, s.c); for (int i = 0; i < z.b.length; i++) z.b[i] = isNumber(s.s[i]); return z; });
        f("strtod", (e, a, n) -> {
            Str s = str(a[0]); if (s.s.length == 0) return r(Num.EMPTY(), new Str("")); Num z = new Num(s.r, s.c); Str w = new Str(s.r, s.c); boolean com = is(a, 1, ",");
            for (int i = 0; i < z.re.length; i++) { String t = com ? s.s[i].replace(',', '.') : s.s[i]; String u = t.stripLeading(); Matcher m = NUMBER.matcher(u); if (m.lookingAt()) { z.re[i] = value(m.group()); w.s[i] = u.substring(m.end()); } else if (u.matches("(?i)[-+]?inf.*")) z.re[i] = u.startsWith("-") ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY; else { z.re[i] = Double.NaN; w.s[i] = s.s[i]; } } return r(z, w);
        });
        v("strcmp", a -> { Str x = str(a[0]), y = str(a[1]); Num z = new Num(x.r, x.c); for (int i = 0; i < z.re.length; i++) z.re[i] = Integer.signum(x.s[i].compareTo(y.s[y.s.length == 1 ? 0 : i])); return z; });
        v("strcmpi", a -> { Str x = str(a[0]), y = str(a[1]); Num z = new Num(x.r, x.c); for (int i = 0; i < z.re.length; i++) z.re[i] = Integer.signum(x.s[i].compareToIgnoreCase(y.s[y.s.length == 1 ? 0 : i])); return z; });
        v("strncpy", a -> each(a[0], s -> s.substring(0, Math.min(s.length(), i(a, 1))))); v("strrev", a -> each(a[0], s -> new StringBuilder(s).reverse().toString()));
        v("startsWith", a -> new Bool(s(a[0]).startsWith(s(a[1])))); v("endsWith", a -> new Bool(s(a[0]).endsWith(s(a[1]))));
        v("justify", a -> { Str s = str(a[0]), z = new Str(s.r, s.c); String h = s(a[1]); for (int j = 0; j < s.c; j++) { int w = 0; for (int i = 0; i < s.r; i++) w = Math.max(w, s.s[i + j * s.r].length()); for (int i = 0; i < s.r; i++) { String t = s.s[i + j * s.r].trim(); int g = w - t.length(), l = h.equals("l") ? 0 : h.equals("r") ? g : g / 2; z.s[i + j * s.r] = " ".repeat(l) + t + " ".repeat(g - l); } } return z; });
        v("msprintf", a -> lines(Fmt.printf("msprintf", s(a[0]), java.util.Arrays.copyOfRange(a, 1, a.length))));
        also("msprintf", "sprintf");
        v("lstcat", a -> { ArrayList<Val> o = new ArrayList<>(); for (Val x : a) if (x instanceof Lst l && l.kind == 15) o.addAll(l.v); else o.add(x); return new Lst(15, o); });
        v("sci2exp", a -> new Str(exp(a[0])));
        v("pathconvert", a -> each(a[0], s -> { String t = s.replace('\\', '/'); boolean end = a.length < 2 || Ops.truth(a[1]); return end && !t.endsWith("/") ? t + "/" : !end && t.endsWith("/") ? t.substring(0, t.length() - 1) : t; }));
        f("fileparts", (e, a, n) -> { String s = s(a[0]).replace('\\', '/'); int k = s.lastIndexOf('/'), d = s.lastIndexOf('.'); if (d < k + 1) d = s.length(); String p = s.substring(0, k + 1), f = s.substring(k + 1, d), x = s.substring(d); if (a.length > 1) return r(new Str(is(a, 1, "path") ? p : is(a, 1, "fname") ? f : x)); return r(new Str(p), new Str(f), new Str(x)); });
        v("basename", a -> each(a[0], s -> { s = s.replace('\\', '/'); s = s.substring(s.lastIndexOf('/') + 1); int d = s.lastIndexOf('.'); return d > 0 ? s.substring(0, d) : s; }));
        v("getlongpathname", a -> a[0]); also("getlongpathname", "getshortpathname");
    }
    /** A value written as a formula. */
    static String exp(Val v) {
        if (v instanceof Lst l) { StringBuilder b = new StringBuilder(l.kind == 15 ? "list(" : l.kind == 16 ? "tlist(" : "mlist("); for (int i = 0; i < l.v.size(); i++) b.append(i > 0 ? "," : "").append(l.v.get(i) == null ? "" : exp(l.v.get(i))); return b.append(')').toString(); }
        if (v instanceof Fn f) return f.name; Arr a = (Arr) v; if (a.size() == 0) return "[]"; Str s = Fmt.string(a); StringBuilder b = new StringBuilder(); boolean many = a.size() > 1; if (many) b.append('[');
        for (int i = 0; i < a.r; i++) { if (i > 0) b.append(';'); for (int j = 0; j < a.c; j++) { String t = s.s[i + j * a.r]; b.append(j > 0 ? "," : "").append(a instanceof Str ? "\"" + t.replace("\"", "\"\"") + "\"" : a instanceof Bool ? (t.equals("T") ? "%t" : "%f") : t.replace("Nan", "%nan").replace("Inf", "%inf")); } }
        return b.append(many ? "]" : "").toString();
    }
}
