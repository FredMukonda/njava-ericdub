package njava.ericdub.sci;

/** Whole numbers with a fixed width: kind 1, 2, 4, 8 bytes, plus 10 when unsigned. */
public final class Int extends Arr {
    public final long[] v;
    final int kind;
    public Int(int kind, int r, int c) { this(kind, r, c, new long[r * c]); }
    public Int(int kind, int r, int c, long[] v) { this.kind = kind; this.r = r; this.c = c; this.v = v; }
    static long wrap(int kind, double d) {
        long x = Double.isNaN(d) ? 0 : (long) d;
        return wrap(kind, x);
    }
    static long wrap(int kind, long x) {
        return switch (kind) {
            case 1 -> (byte) x; case 2 -> (short) x; case 4 -> (int) x; case 11 -> x & 0xff; case 12 -> x & 0xffff; case 14 -> x & 0xffffffffL;
            default -> x;
        };
    }
    static Int from(int kind, Val a) {
        if (a instanceof Int i && i.kind == kind) return i;
        Num n = Ops.num(a);
        Int x = new Int(kind, n.r, n.c); x.nd = n.nd;
        for (int i = 0; i < x.v.length; i++) x.v[i] = wrap(kind, n.re[i]);
        return x;
    }
    Num toNum() { Num n = new Num(r, c); n.nd = nd; for (int i = 0; i < v.length; i++) n.re[i] = v[i]; return n; }
    Arr make(int r, int c) { return new Int(kind, r, c); }
    void put(int i, Arr a, int j) { v[i] = ((Int) a).v[j]; }
    Arr copy() { Int x = new Int(kind, r, c, v.clone()); x.nd = nd; return x; }
    public int type() { return 8; }
    public String typeName() { return (kind > 10 ? "uint" : "int") + (kind % 10) * 8; }
    @Override public String toString() { return Fmt.show(this); }
}
