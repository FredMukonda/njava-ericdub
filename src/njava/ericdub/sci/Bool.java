package njava.ericdub.sci;

/** True or false. */
public final class Bool extends Arr {
    public final boolean[] b;
    public Bool(int r, int c) { this(r, c, new boolean[r * c]); }
    public Bool(int r, int c, boolean[] b) { this.r = r; this.c = c; this.b = b; }
    public Bool(boolean v) { this(1, 1, new boolean[]{v}); }
    Arr make(int r, int c) { return new Bool(r, c); }
    void put(int i, Arr a, int j) { b[i] = ((Bool) a).b[j]; }
    Arr copy() { Bool x = new Bool(r, c, b.clone()); x.nd = nd; return x; }
    public int type() { return 4; }
    public String typeName() { return "boolean"; }
    @Override public String toString() { return Fmt.show(this); }
}
