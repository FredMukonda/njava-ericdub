package njava.ericdub.sci;

import java.util.ArrayList;
import java.util.List;

/** A list (15) or a typed list whose first item holds its type name and the names of its fields (16, 17). */
public final class Lst extends Val {
    final int kind;
    /** The items; an item may be null when it was never given. */
    public final ArrayList<Val> v;
    public Lst(int kind, List<Val> v) { this.kind = kind; this.v = new ArrayList<>(v); for (Val x : v) if (x != null) x.shared = true; }
    public static Lst list(Val... v) { return new Lst(15, java.util.Arrays.asList(v)); }
    public static Lst typed(int kind, String[] names, Val... items) {
        ArrayList<Val> a = new ArrayList<>(); a.add(Str.row(names)); a.addAll(java.util.Arrays.asList(items));
        return new Lst(kind, a);
    }
    Lst copy() { return new Lst(kind, v); }
    public int rows() { return v.size(); }
    public int cols() { return 1; }
    public int type() { return kind; }
    Str names() { return kind != 15 && !v.isEmpty() && v.get(0) instanceof Str s ? s : null; }
    /** The type name: the short name used for operators, or "list". */
    public String typeName() { Str s = names(); return s == null || s.size() == 0 ? "list" : s.s[0]; }
    /** Position of a field, or -1. */
    public int field(String n) {
        Str s = names(); if (s == null) return -1;
        for (int i = 1; i < s.s.length; i++) if (s.s[i].equals(n)) return i;
        return -1;
    }
    /** A field by its name, or null. */
    public Val get(String n) { int i = field(n); return i < 0 || i >= v.size() ? null : v.get(i); }
    @Override public String toString() { return Fmt.show(this); }
}
