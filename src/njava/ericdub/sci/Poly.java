package njava.ericdub.sci;

/** Polynomials in one variable; p[i][k] is the coefficient of power k of element i. */
public final class Poly extends Arr {
    final double[][] p;
    String var;
    Poly(String var, int r, int c) { this.var = var; this.r = r; this.c = c; p = new double[r * c][]; for (int i = 0; i < p.length; i++) p[i] = new double[]{0}; }
    static Poly of(String var, double... co) { Poly q = new Poly(var, 1, 1); q.p[0] = trim(co); return q; }
    static double[] trim(double[] a) { int n = a.length; while (n > 1 && a[n - 1] == 0) n--; return n == a.length ? a : java.util.Arrays.copyOf(a, n); }
    static Poly from(Val v, String var) {
        if (v instanceof Poly q) return q;
        Num n = Ops.num(v); Poly q = new Poly(var, n.r, n.c);
        for (int i = 0; i < n.re.length; i++) q.p[i] = new double[]{n.re[i]};
        return q;
    }
    static double[] mul(double[] a, double[] b) {
        double[] z = new double[a.length + b.length - 1];
        for (int i = 0; i < a.length; i++) if (a[i] != 0) for (int j = 0; j < b.length; j++) z[i + j] += a[i] * b[j];
        return trim(z);
    }
    static double[] add(double[] a, double[] b, double s) {
        double[] z = new double[Math.max(a.length, b.length)];
        for (int i = 0; i < z.length; i++) z[i] = (i < a.length ? a[i] : 0) + s * (i < b.length ? b[i] : 0);
        return trim(z);
    }
    /** Value at x by Horner's rule. */
    static double at(double[] a, double x) { double y = 0; for (int k = a.length - 1; k >= 0; k--) y = y * x + a[k]; return y; }
    int degree() { int d = 0; for (double[] a : p) d = Math.max(d, a.length - 1); return d; }
    Arr make(int r, int c) { return new Poly(var, r, c); }
    void put(int i, Arr a, int j) { p[i] = ((Poly) a).p[j]; }
    Arr copy() { Poly q = new Poly(var, r, c); System.arraycopy(p, 0, q.p, 0, p.length); q.nd = nd; return q; }
    public int type() { return 2; }
    public String typeName() { return "polynomial"; }
    @Override public String toString() { return Fmt.show(this); }
}
