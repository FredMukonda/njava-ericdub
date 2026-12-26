package njava.ericdub.sci;

import java.util.Arrays;

/** Text. */
public final class Str extends Arr {
    public final String[] s;
    public Str(int r, int c) { this(r, c, new String[r * c]); Arrays.fill(s, ""); }
    public Str(int r, int c, String[] s) { this.r = r; this.c = c; this.s = s; }
    public Str(String v) { this(1, 1, new String[]{v}); }
    public static Str col(String... v) { return new Str(v.length, 1, v); }
    public static Str row(String... v) { return new Str(1, v.length, v); }
    Arr make(int r, int c) { return new Str(r, c); }
    void put(int i, Arr a, int j) { s[i] = ((Str) a).s[j]; }
    Arr copy() { Str x = new Str(r, c, s.clone()); x.nd = nd; return x; }
    public int type() { return 10; }
    public String typeName() { return "string"; }
    @Override public String toString() { return Fmt.show(this); }
}
