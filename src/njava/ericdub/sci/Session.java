package njava.ericdub.sci;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

import org.knowm.xchart.XYChart;

/** One workspace of the engine as the Java classes of the package see it: values go in and come out as Java objects. */
public final class Session {
    private final Engine e = new Engine();
    private final BiConsumer<String, XYChart> charts;
    private static final Map<String, String> TEXTS = new java.util.concurrent.ConcurrentHashMap<>();

    /** home: the folder that holds data and param; charts: receives every chart that a command has drawn. */
    public Session(String home, BiConsumer<String, XYChart> charts) {
        this.charts = charts; e.home = home; e.warn = true;
        e.addSource(Session::source);
        e.eval("global GROCERDIR; GROCERDIR='" + home.replace("'", "''") + "';");
    }
    /** The text of a function of Grocer, or null. */
    public static String source(String name) {
        if (!name.matches("[%\\w#!$?]+")) return null;
        String s = TEXTS.computeIfAbsent(name, n -> {
            try (InputStream i = Session.class.getResourceAsStream("/njava/ericdub/grocer/" + n + ".sci")) { return i == null ? "" : Engine.read(i); }
            catch (IOException x) { throw new UncheckedIOException(x); }
        });
        return s.isEmpty() ? null : s;
    }

    public void out(PrintStream p) { e.out = p == null ? new PrintStream(java.io.OutputStream.nullOutputStream()) : p; }
    private PrintStream before;
    public void quiet(boolean q) { if (q && before == null) { before = e.out; out(null); } else if (!q && before != null) { e.out = before; before = null; } }
    public void seed(long s) { int k = (int) (s & 0x7fffffff); e.rnd.randSeed(k); e.rnd.seed(k); }
    public void stop() { e.stop = true; }

    private <T> T guard(java.util.function.Supplier<T> s) {
        e.stop = false;
        try { return s.get(); }
        catch (SciError x) { String t = Engine.trace(x).strip(); throw new IllegalArgumentException(x.getMessage() + (t.isEmpty() ? "" : "\n" + t)); }
        finally { e.frame = e.base; e.depth = 0; draw(); }
    }
    private void draw() {
        List<H> l = new ArrayList<>(e.pen.touched); e.pen.touched.clear();
        if (charts != null) for (H f : l) if (!f.kids.isEmpty()) { Num z = f.p.get("axes_size") instanceof Num n && n.re.length == 2 ? n : null; int w = z == null ? 720 : (int) z.re[0], h = z == null ? 500 : (int) z.re[1]; charts.accept(Scene.title(f), new Scene.Chart(f, w < 100 ? 720 : w, h < 100 ? 500 : h)); }
    }

    public void run(String text) { guard(() -> { e.eval(text); return null; }); }
    /** What the console shows for a value: a time series with its dates, for example. */
    public String display(Object v) {
        if (!(v instanceof Lst l) || l.kind == 15 || l.typeName().equals("results")) return text(v);
        Fn p = e.function("%" + l.typeName() + "_p"); if (p == null) return text(v);
        PrintStream was = e.out; java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream(); e.out = new PrintStream(b, true, java.nio.charset.StandardCharsets.UTF_8);
        try { return guard(() -> { e.call(p, new Val[]{l}, 0); return b.toString(java.nio.charset.StandardCharsets.UTF_8).replace("\r", "").stripTrailing(); }); } finally { e.out = was; }
    }
    /** Calls a function and returns its outputs. */
    public Object[] call(String name, int nout, Object... args) {
        return guard(() -> { Val[] a = new Val[args.length]; for (int i = 0; i < a.length; i++) a[i] = val(args[i]); Val[] r = e.call(name, nout, a); Object[] o = new Object[r.length]; for (int i = 0; i < o.length; i++) o[i] = r[i]; return o; });
    }
    public Object eval(String text) { return guard(() -> { e.eval("ericdub_value=(" + text + "\n);"); Val v = e.get("ericdub_value"); e.set("ericdub_value", null); return v; }); }
    public Object get(String name) { Val v = e.base.vars.get(name); if (v == null) throw new IllegalArgumentException("there is no variable called " + name + " in the workspace; it holds: " + String.join(" ", e.names())); return v; }
    public boolean has(String name) { return e.base.vars.containsKey(name); }
    public void set(String name, Object v) { if (!name.matches("[A-Za-z_%#][\\w#]*")) throw new IllegalArgumentException("not a name for a variable: " + name); e.set(name, val(v)); }
    public List<String> names() { return e.names(); }

    // ---- Java to workspace
    static Val val(Object o) {
        if (o == null) return Num.EMPTY();
        if (o instanceof Val v) return v;
        if (o instanceof java.util.function.Supplier<?> s) return val(s.get());
        if (o instanceof Boolean b) return new Bool(b);
        if (o instanceof Number n) return new Num(n.doubleValue());
        if (o instanceof String s) return new Str(s);
        if (o instanceof double[] v) return Num.col(v.clone());
        if (o instanceof int[] v) return Num.col(java.util.Arrays.stream(v).asDoubleStream().toArray());
        if (o instanceof double[][] v) return v.length == 0 ? Num.EMPTY() : Num.of(v);
        if (o instanceof String[] v) return v.length == 0 ? Num.EMPTY() : Str.col(v.clone());
        if (o instanceof String[][] v) { if (v.length == 0) return Num.EMPTY(); String[] s = new String[v.length * v[0].length]; for (int i = 0; i < v.length; i++) for (int j = 0; j < v[0].length; j++) s[i + j * v.length] = v[i][j]; return new Str(v.length, v[0].length, s); }
        if (o instanceof boolean[] v) { Bool b = new Bool(v.length, 1, v.clone()); return b; }
        if (o instanceof List<?> l) { Val[] v = new Val[l.size()]; for (int i = 0; i < v.length; i++) v[i] = val(l.get(i)); return Lst.list(v); }
        if (o instanceof Object[] l) return val(java.util.Arrays.asList(l));
        throw new IllegalArgumentException("ÉricDub cannot use a value of type " + o.getClass().getSimpleName() + ": give numbers, text, arrays, lists, a table with use(...) or a result");
    }

    // ---- workspace to Java
    /** Double, String, Boolean, arrays, or the value itself for results and functions. */
    public static Object java(Object v) {
        if (v instanceof Num n) { if (n.re.length == 1 && n.im == null) return n.re[0]; return n.r == 1 || n.c == 1 ? n.re.clone() : rows(n); }
        if (v instanceof Str s) return s.s.length == 1 ? s.s[0] : s.s.clone();
        if (v instanceof Bool b) return b.b.length == 1 ? (Object) b.b[0] : b.b.clone();
        return v;
    }
    public static double[] numbers(Object v) {
        if (v instanceof Num n) return n.re.clone();
        if (v instanceof Lst l && l.get("series") instanceof Num n) return n.re.clone();
        if (v instanceof Bool b) { double[] d = new double[b.b.length]; for (int i = 0; i < d.length; i++) d[i] = b.b[i] ? 1 : 0; return d; }
        if (v instanceof Str s) { double[] d = new double[s.s.length]; try { for (int i = 0; i < d.length; i++) d[i] = Double.parseDouble(s.s[i].trim()); return d; } catch (NumberFormatException x) { /* told below */ } }
        throw new IllegalArgumentException("this is not made of numbers: " + kind(v));
    }
    public static double[][] matrix(Object v) {
        if (v instanceof Lst l && l.get("series") instanceof Num n) return rows(n);
        if (v instanceof Num n) return rows(n);
        throw new IllegalArgumentException("this is not a matrix: " + kind(v));
    }
    private static double[][] rows(Num n) { double[][] a = new double[n.r][n.c]; for (int i = 0; i < n.r; i++) for (int j = 0; j < n.c; j++) a[i][j] = n.re[i + j * n.r]; return a; }
    public static String[] words(Object v) { if (v instanceof Str s) return s.s.clone(); if (v instanceof Num || v instanceof Bool) return Fmt.string((Val) v).s.clone(); throw new IllegalArgumentException("this is not text: " + kind(v)); }
    public static List<String> fields(Object v) { ArrayList<String> a = new ArrayList<>(); if (v instanceof Lst l && l.names() != null) for (int i = 1; i < l.names().s.length; i++) a.add(l.names().s[i]); return a; }
    public static Object field(Object v, String n) {
        if (!(v instanceof Lst l)) throw new IllegalArgumentException("this value has no parts: " + kind(v));
        Val x = l.get(n); if (x == null && l.field(n) < 0) throw new IllegalArgumentException("there is no \"" + n + "\" in this result; it holds: " + String.join(", ", fields(v))); return x;
    }
    public static Object item(Object v, int i) { if (v instanceof Lst l && i >= 1 && i <= l.v.size()) return l.v.get(i - 1); throw new IllegalArgumentException("there is no item " + i + " here"); }
    public static int size(Object v) { return v instanceof Val x ? x.size() : 0; }
    public static String type(Object v) { return v instanceof Lst l ? l.typeName() : v instanceof Val x ? x.typeName() : "nothing"; }
    public static String kind(Object v) { if (v == null) return "nothing"; if (v instanceof Arr a) return a.rows() + " x " + a.cols() + " " + (a instanceof Num ? "numbers" : a instanceof Str ? "text" : "values"); return type(v); }
    /** The value as the console of the matrix language writes it. */
    public static String text(Object v) { return v == null ? "" : Fmt.show((Val) v).stripTrailing(); }
    /** The columns of a table of numbers with the dates of a time series, if there are any: date texts by name. */
    public Map<String, double[]> series() {
        Map<String, double[]> m = new LinkedHashMap<>(); for (String n : e.names()) if (e.base.vars.get(n) instanceof Lst l && l.typeName().equals("ts") && l.get("series") instanceof Num s) m.put(n, s.re.clone()); return m;
    }
    /** A chart that shows a figure already drawn, or null. */
    public XYChart chart() { H f = e.pen.fig; return f == null || f.kids.isEmpty() ? null : new Scene.Chart(f, 720, 500); }
    /** Saves the current figure as png or svg-free bitmap. */
    public void save(String path) { H f = e.pen.fig; if (f == null || f.kids.isEmpty()) throw new IllegalStateException("nothing has been drawn yet"); BPlot.save(f, path); }
}
