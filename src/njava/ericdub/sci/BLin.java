package njava.ericdub.sci;

/** Built-in functions for matrices. */
final class BLin extends B {
    private BLin() {}
    static double max(double[] v) { double m = 0; for (double x : v) if (x > m || Double.isNaN(x)) m = x; return m; }
    static double min(double[] v) { double m = Double.POSITIVE_INFINITY; for (double x : v) m = Math.min(m, x); return m; }
    static double norm(Num a, Val p) {
        if (a.re.length == 0) return 0; Num b = Fun.abs(a); double k = p == null ? 2 : p instanceof Str s ? (s.s[0].startsWith("f") ? -2 : s.s[0].startsWith("i") ? Double.POSITIVE_INFINITY : 2) : Ops.num(p).re[0];
        for (double v : b.re) if (!(Math.abs(v) <= Double.MAX_VALUE)) throw new SciError("norm: Wrong value for argument #1: Must not contain NaN or Inf.", 264);
        if (a.vec() || k == -2) { if (k == 1) { double s = 0; for (double v : b.re) s += v; return s; } if (k == Double.POSITIVE_INFINITY) return max(b.re); if (Math.abs(k) == 2) { double m = max(b.re), s = 0; if (m == 0) return 0; for (double v : b.re) s += v / m * (v / m); return m * Math.sqrt(s); } double s = 0; for (double v : b.re) s += Math.pow(v, k); return Math.pow(s, 1 / k); }
        if (k == 1) return max(reduce(b, 1, BMath::sum).re); if (k == Double.POSITIVE_INFINITY) return max(reduce(b, 2, BMath::sum).re); return max(Lin.svd(a, true)[1].re);
    }
    /** Eigenvalues, with a real result for symmetric matrices. */
    static Num[] spec(Num a, boolean vec) {
        boolean sym = a.r == a.c; for (int j = 0; j < a.c && sym; j++) for (int i = 0; i <= j && sym; i++) if (a.get(i, j) != a.get(j, i) || a.imag(i + j * a.r) != -a.imag(j + i * a.r)) sym = false;
        Num[] e = Lin.eig(a, sym, vec); if (sym) { if (e[1].im != null) e[1].clean(); if (e[0] != null && e[0].im != null) e[0].clean(); } return e;
    }
    static Num diag(Num d) { int n = d.re.length; Num z = new Num(n, n); if (d.im != null) z.im = new double[n * n]; for (int i = 0; i < n; i++) { z.re[i + i * n] = d.re[i]; if (d.im != null) z.im[i + i * n] = d.im[i]; } return z; }
    static Num blocks(Val[] a) { int r = 0, c = 0; for (Val v : a) { r += v.rows(); c += v.cols(); } Num z = new Num(r, c); r = c = 0; for (Val v : a) { Num x = Ops.num(v); for (int j = 0; j < x.c; j++) for (int i = 0; i < x.r; i++) z.re[r + i + (c + j) * z.r] = x.re[i + j * x.r]; r += x.r; c += x.c; } return z; }
    static int rank(Num a, double tol) { if (a.re.length == 0) return 0; double[] s = Lin.svd(a, true)[1].re; double t = tol >= 0 ? tol : Math.max(a.r, a.c) * max(s) * Math.ulp(1.0); int k = 0; for (double v : s) if (v > t) k++; return k; }
    static Num cols(Num a, int from, int to) { Num z = new Num(a.r, Math.max(0, to - from)); System.arraycopy(a.re, from * a.r, z.re, 0, z.re.length); if (a.im != null) { z.im = new double[z.re.length]; System.arraycopy(a.im, from * a.r, z.im, 0, z.re.length); } return z; }
    /** Solves the Lyapunov equation written with Kronecker products. */
    static Num lyap(Num a, Num c, boolean disc) {
        int n = a.r; Num at = Lin.mt(a), I = Lin.eye(n), k = disc ? Ops.add(Ops.kron(at, at), Lin.eye(n * n), -1) : Ops.add(Ops.kron(I, at), Ops.kron(at, I), 1); return (Num) Lin.solve(k, new Num(n * n, 1, c.re.clone())).reshape(n, n);
    }

    static void load() {
        f("inv", (e, a, n) -> r(a[0].isEmpty() ? a[0] : Lin.inv(Ops.num(a[0]))));
        f("det", (e, a, n) -> { double[] d = Lin.det(Ops.num(a[0])); Num z = d.length > 1 && d[1] != 0 ? new Num(1, 1, new double[]{d[0]}, new double[]{d[1]}) : new Num(d[0]); return n < 2 ? r(z) : r(n(Math.floor(Math.log10(Math.abs(d[0])))), n(d[0] / Math.pow(10, Math.floor(Math.log10(Math.abs(d[0])))))); });
        f("spec", (e, a, n) -> {
            Num x = Ops.num(a[0]); if (x.r != x.c) throw new SciError("spec: Wrong type for input argument #1: Square matrix expected.", 20); if (x.re.length == 0) return r(Num.EMPTY(), Num.EMPTY());
            if (a.length > 1) { // A v = l B v
                Num b = Ops.num(a[1]); Num[] q = spec(Lin.solve(b, x), true); if (n < 2) return r(q[1]);
                Num den = new Num(q[1].re.length, 1); java.util.Arrays.fill(den.re, 1); return r(q[1], den, q[0]);
            }
            Num[] q = spec(x, n > 1); return n < 2 ? r(q[1]) : r(q[0], diag(q[1]));
        });
        f("svd", (e, a, n) -> {
            Num x = Ops.num(a[0]); if (x.re.length == 0) return r(Num.EMPTY(), Num.EMPTY(), Num.EMPTY()); boolean thin = a.length > 1 && a[1] instanceof Str; Num[] q = Lin.svd(x, thin || n < 2); if (n < 2) return r(q[1]);
            int k = q[1].re.length; Num s = thin ? new Num(k, k) : new Num(x.r, x.c); for (int i = 0; i < k; i++) s.re[i + i * s.r] = q[1].re[i]; if (n < 4) return r(q[0], s, q[2]);
            return r(q[0], s, q[2], n(rank(x, a.length > 1 && !thin ? d(a, 1) : -1)));
        });
        f("qr", (e, a, n) -> {
            Num x = Ops.num(a[0]); boolean thin = is(a, 1, "e"); if (x.re.length == 0) return r(Num.EMPTY(), Num.EMPTY(), Num.EMPTY()); Object[] q = Lin.qr(x, !thin, n > 2); if (n < 3) return r((Num) q[0], (Num) q[1]);
            int[] p = (int[]) q[2]; Num E = new Num(p.length, p.length); for (int j = 0; j < p.length; j++) E.re[p[j] + j * p.length] = 1; if (n < 4) return r((Num) q[0], (Num) q[1], E);
            Num R = (Num) q[1]; double t = a.length > 1 && !thin ? d(a, 1) : Math.ulp(1.0) * Math.abs(R.re[0]) * Math.max(R.r, R.c); int k = 0; for (int i = 0; i < Math.min(R.r, R.c); i++) if (Math.abs(R.re[i + i * R.r]) > t) k = i + 1; return r((Num) q[0], R, n(k), E);
        });
        v("chol", a -> a[0].isEmpty() ? Num.EMPTY() : Lin.chol(Ops.num(a[0])));
        f("lu", (e, a, n) -> {
            Num x = Ops.num(a[0]); int m = x.r, k = Math.min(m, x.c); double[] w = x.re.clone(); int[] p = new int[m]; for (int i = 0; i < m; i++) p[i] = i;
            for (int j = 0; j < k; j++) { int b = j; for (int i = j + 1; i < m; i++) if (Math.abs(w[i + j * m]) > Math.abs(w[b + j * m])) b = i; if (b != j) { for (int c = 0; c < x.c; c++) { double t = w[j + c * m]; w[j + c * m] = w[b + c * m]; w[b + c * m] = t; } int t = p[j]; p[j] = p[b]; p[b] = t; } if (w[j + j * m] == 0) continue; for (int i = j + 1; i < m; i++) { double f = w[i + j * m] /= w[j + j * m]; for (int c = j + 1; c < x.c; c++) w[i + c * m] -= f * w[j + c * m]; } }
            Num L = new Num(m, k), U = new Num(k, x.c), E = new Num(m, m); for (int j = 0; j < k; j++) for (int i = j; i < m; i++) L.re[i + j * m] = i == j ? 1 : w[i + j * m]; for (int j = 0; j < x.c; j++) for (int i = 0; i <= Math.min(j, k - 1); i++) U.re[i + j * k] = w[i + j * m]; for (int i = 0; i < m; i++) E.re[i + p[i] * m] = 1;
            return n > 2 ? r(L, U, E) : r(Ops.mul(Lin.mt(E), L), U);
        });
        v("pinv", a -> a[0].isEmpty() ? Num.EMPTY() : Lin.pinv(Ops.num(a[0]), a.length > 1 ? d(a, 1) : -1));
        v("rank", a -> n(rank(Ops.num(a[0]), a.length > 1 ? d(a, 1) : -1)));
        v("norm", a -> n(norm(Ops.num(a[0]), a.length > 1 ? a[1] : null)));
        v("cond", a -> { double[] s = Lin.svd(Ops.num(a[0]), true)[1].re; double m = min(s); return n(s.length == 0 ? 1 : m == 0 ? Double.POSITIVE_INFINITY : max(s) / m); });
        v("rcond", a -> { Num x = Ops.num(a[0]); if (x.re.length == 0) return Num.EMPTY(); return n(Lin.rcond(x, Lin.lu(x))); });
        v("expm", a -> Lin.expm(Ops.num(a[0])));
        v("trace", a -> { Num x = Ops.num(a[0]); if (x.r != x.c) throw new SciError("trace: Wrong size for input argument #1: A square matrix expected.", 20); double s = 0, t = 0; for (int i = 0; i < x.r; i++) { s += x.re[i + i * x.r]; t += x.imag(i + i * x.r); } return t == 0 ? n(s) : new Num(1, 1, new double[]{s}, new double[]{t}); });
        f("orth", (e, a, n) -> { Num x = Ops.num(a[0]); Num[] s = Lin.svd(x, false); return r(cols(s[0], 0, rank(x, -1))); });
        f("kernel", (e, a, n) -> { Num x = Ops.num(a[0]); Num[] s = Lin.svd(x, false); return r(cols(s[2], rank(x, a.length > 1 ? d(a, 1) : -1), x.c)); });
        f("bdiag", (e, a, n) -> { Num x = Ops.num(a[0]); Num[] q = spec(x, true); return r(diag(q[1]), q[0]); }); // a full diagonal form: the use with a very large bound
        v("sysdiag", BLin::blocks); also("sysdiag", "blockdiag");
        f("switching_forward", (e, a, n) -> Kalman.switching(Ops.num(a[0]), Ops.num(a[1]), Ops.num(a[2]), Ops.num(a[3]), Ops.num(a[4]), Ops.num(a[5]), Ops.num(a[6]), (int) d(a, 7), (int) d(a, 8), (int) d(a, 9)));
        f("kalman_forward", (e, a, n) -> Kalman.filter(Ops.num(a[0]), Ops.num(a[1]), Ops.num(a[2]), Ops.num(a[3]), Ops.num(a[4]), Ops.num(a[5]), Ops.num(a[6])));
        f("kalman_backward", (e, a, n) -> Kalman.smoother(Ops.num(a[0]), Ops.num(a[1]), Ops.num(a[2]), Ops.num(a[3]), Ops.num(a[4]), Ops.num(a[5])));
        v("lsq", a -> Ops.mul(Lin.pinv(Ops.num(a[0]), -1), Ops.num(a[1])));
        v("lyap", a -> lyap(Ops.num(a[0]), Ops.num(a[1]), is(a, 2, "d")));
        v("linsolve", a -> Ops.neg(Lin.solve(Ops.num(a[0]), Ops.num(a[1]))));
        f("lufact", (e, a, n) -> r(a[0], n(rank(Ops.num(a[0]), -1)))); v("lusolve", a -> Lin.solve(Ops.num(a[0]), Ops.num(a[1]))); f("ludel", (e, a, n) -> r());
        f("schur", (e, a, n) -> { Num x = Ops.num(a[0]); for (int j = 0; j < x.c; j++) for (int i = 0; i < j; i++) if (x.get(i, j) != x.get(j, i)) throw new SciError("schur: only symmetric matrices are supported"); Num[] q = spec(x, true); return n < 2 ? r(diag(q[1])) : r(q[0], diag(q[1])); });
        v("sqrtm", a -> { Num[] q = spec(Ops.num(a[0]), true); return Ops.mul(Ops.mul(q[0], diag(Fun.sqrt(q[1]))), Lin.inv(q[0])).clean(); });
        v("logm", a -> { Num[] q = spec(Ops.num(a[0]), true); return Ops.mul(Ops.mul(q[0], diag(Fun.log(q[1]))), Lin.inv(q[0])).clean(); });
    }
}
