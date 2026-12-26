package njava.ericdub.sci;

import java.util.Arrays;

/** Real or complex numbers. */
public final class Num extends Arr {
    /** Real parts, column by column. */
    public final double[] re;
    /** Imaginary parts, or null for real numbers. */
    public double[] im;
    /** The identity of any size, as eye() without a size gives. */
    boolean unit;

    public Num(int r, int c) { this(r, c, new double[Math.multiplyExact(r, c)]); }
    public Num(int r, int c, double[] re) { this.r = r; this.c = c; this.re = re; }
    public Num(int r, int c, double[] re, double[] im) { this(r, c, re); this.im = im; }
    public Num(double v) { this(1, 1, new double[]{v}); }

    public static final Num EMPTY() { return new Num(0, 0); }
    public static Num col(double... v) { return new Num(v.length, v.length == 0 ? 0 : 1, v); }
    public static Num row(double... v) { return new Num(v.length == 0 ? 0 : 1, v.length, v); }
    /** From rows, as matrices are typed in Java. */
    public static Num of(double[][] a) {
        int r = a.length, c = r == 0 ? 0 : a[0].length;
        Num m = new Num(r, c);
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) m.re[i + j * r] = a[i][j];
        return m;
    }
    public double get(int i, int j) { return re[i + j * r]; }
    public void set(int i, int j, double v) { re[i + j * r] = v; }
    public double[][] toArray() {
        double[][] a = new double[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) a[i][j] = re[i + j * r];
        return a;
    }
    /** Drops the imaginary part when it is exactly zero. */
    Num clean() {
        if (im != null) { boolean z = true; for (double v : im) if (v != 0) { z = false; break; } if (z) im = null; }
        return this;
    }
    double imag(int i) { return im == null ? 0 : im[i]; }

    Arr make(int r, int c) { Num m = new Num(r, c); if (im != null) m.im = new double[r * c]; return m; }
    void put(int i, Arr s, int j) {
        Num n = (Num) s; re[i] = n.re[j];
        if (n.im != null) { if (im == null) im = new double[re.length]; im[i] = n.im[j]; } else if (im != null) im[i] = 0;
    }
    Arr copy() { Num m = new Num(r, c, re.clone(), im == null ? null : im.clone()); m.nd = nd; return m; }
    @Override Arr t() {
        Num a = new Num(c, r);
        for (int j = 0; j < c; j++) for (int i = 0; i < r; i++) a.re[j + i * c] = re[i + j * r];
        if (im != null) { a.im = new double[re.length]; for (int j = 0; j < c; j++) for (int i = 0; i < r; i++) a.im[j + i * c] = im[i + j * r]; }
        return a;
    }
    @Override Arr reshape(int r, int c) {
        if ((long) r * c != size()) throw new SciError("matrix: the new size " + r + "x" + c + " does not hold " + size() + " elements.");
        return new Num(r, c, re.clone(), im == null ? null : im.clone());
    }
    public int type() { return 1; }
    public String typeName() { return nd != null ? "hypermat" : "constant"; }
    @Override public String toString() { return Fmt.show(this); }
    static Num fill(int r, int c, double v) { Num m = new Num(r, c); Arrays.fill(m.re, v); return m; }
}
