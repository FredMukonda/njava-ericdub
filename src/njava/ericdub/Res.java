package njava.ericdub;

import java.util.List;

import njava.ericdub.sci.Session;

/**
 * What a function of ÉricDub gives back: a number, a matrix, text, a time series, or a set of results with names,
 * such as the coefficients ("beta") and the t statistics ("tstat") of a regression.
 */
public final class Res implements java.util.function.Supplier<Object> {
    private final Object v;
    Res(Object v) { this.v = v; }
    /** The value as the engine holds it. */
    @Override public Object get() { return v; }

    /** The names of the results. */
    public List<String> fields() { return Session.fields(v); }
    public boolean has(String name) { return fields().contains(name); }
    /** One of the named results: r.get("beta"). */
    public Res get(String name) { return new Res(Session.field(v, name)); }
    /** An item of a list, counted from 1. */
    public Res item(int i) { return new Res(Session.item(v, i)); }

    /** The number itself: r.num("rsqr"). */
    public double num(String name) { return get(name).num(); }
    public double num() { double[] d = Session.numbers(v); if (d.length != 1) throw new IllegalStateException("there are " + d.length + " numbers here: use vec() or matrix()"); return d[0]; }
    /** All the numbers, column after column: r.vec("beta"). */
    public double[] vec(String name) { return get(name).vec(); }
    public double[] vec() { return Session.numbers(v); }
    /** The matrix, row by row: r.matrix("vcovar"). */
    public double[][] matrix(String name) { return get(name).matrix(); }
    public double[][] matrix() { return Session.matrix(v); }
    /** Text: r.words("namex"). */
    public String[] words(String name) { return get(name).words(); }
    public String[] words() { return Session.words(v); }
    public String text() { return String.join(" ", words()); }
    public String text(String name) { return String.join(" ", words(name)); }
    /** A plain Java value: Double, String, Boolean or an array. */
    public Object java() { return Session.java(v); }

    /** Prints the value. */
    public Res show() { if (v != null) { boolean r = Session.type(v).equals("results"); String[] f = fields().toArray(new String[0]); EricDub.print(r || f.length > 0 && !own() ? listing(f) : EricDub.session().display(v)); } return this; }
    /** Prints one of the named results. */
    public Res show(String name) { EricDub.print(name); get(name).show(); return this; }

    /** Whether the engine has its own way to show this kind of value. */
    private boolean own() { return Session.source("%" + Session.type(v) + "_p") != null; }
    private String listing(String[] f) {
        StringBuilder b = new StringBuilder("a set of results (" + Session.type(v) + ")\n"); int w = 0; for (String s : f) w = Math.max(w, s.length());
        for (String s : f) { Object x = Session.field(v, s); Object j = Session.java(x); b.append(String.format("%-" + w + "s  %s%n", s, j instanceof Double || j instanceof String || j instanceof Boolean ? (j instanceof Double d ? String.format("%.6g", d) : j) : Session.kind(x))); }
        return b.toString().stripTrailing();
    }
    @Override public String toString() {
        if (v == null) return "nothing"; List<String> f = fields();
        if (Session.type(v).equals("ts") || f.isEmpty()) return Session.size(v) > 60 && f.isEmpty() ? Session.kind(v) : Session.text(v);
        return "results (" + (f.contains("meth") ? text("meth") : Session.type(v)) + "): " + String.join(", ", f);
    }
}
