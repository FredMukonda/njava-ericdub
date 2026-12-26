package njava.ericdub.sci;

/** Linear algebra on column-stored matrices. */
final class Lin {
    private Lin() {}
    private static final double EPS = Math.ulp(1.0);
    static SciError singular() { return new SciError("Problem is singular.", 19); }

    static Num eye(int n) { Num e = new Num(n, n); for (int i = 0; i < n; i++) e.re[i * (n + 1)] = 1; return e; }
    static Num mt(Num a) { Num t = (Num) a.t(); if (t.im != null) for (int i = 0; i < t.im.length; i++) t.im[i] = -t.im[i]; return t; }
    /** A complex matrix as a real one twice as large, [A -B; B A]. */
    private static Num big(Num a) {
        Num z = new Num(2 * a.r, 2 * a.c);
        for (int j = 0; j < a.c; j++) for (int i = 0; i < a.r; i++) { double x = a.re[i + j * a.r], y = a.imag(i + j * a.r); z.set(i, j, x); z.set(i + a.r, j + a.c, x); z.set(i + a.r, j, y); z.set(i, j + a.c, -y); }
        return z;
    }
    private static Num small(Num z) {
        int r = z.r / 2, c = z.c / 2; Num a = new Num(r, c); a.im = new double[r * c];
        for (int j = 0; j < c; j++) for (int i = 0; i < r; i++) { a.re[i + j * r] = z.get(i, j); a.im[i + j * r] = z.get(i + r, j); }
        return a.clean();
    }

    /** LU with partial pivoting, in place; returns the pivots and the sign, or null for a zero pivot. */
    static final class Lu { double[] a; int n; int[] p; double sign = 1; boolean zero; double rcond; }
    static Lu lu(Num m) {
        int n = m.r; Lu f = new Lu(); f.n = n; double[] a = f.a = m.re.clone(); f.p = new int[n]; for (int i = 0; i < n; i++) f.p[i] = i;
        double an = 0; for (int j = 0; j < n; j++) { double s = 0; for (int i = 0; i < n; i++) s += Math.abs(a[i + j * n]); if (s > an || Double.isNaN(s)) an = s; }
        for (int k = 0; k < n; k++) {
            int q = k; double mx = Math.abs(a[k + k * n]); for (int i = k + 1; i < n; i++) if (Math.abs(a[i + k * n]) > mx) { mx = Math.abs(a[i + k * n]); q = i; }
            if (mx == 0 || Double.isNaN(mx)) { f.zero = true; if (mx == 0) continue; }
            if (q != k) { for (int j = 0; j < n; j++) { double t = a[k + j * n]; a[k + j * n] = a[q + j * n]; a[q + j * n] = t; } int t = f.p[k]; f.p[k] = f.p[q]; f.p[q] = t; f.sign = -f.sign; }
            double pv = 1 / a[k + k * n]; for (int i = k + 1; i < n; i++) a[i + k * n] *= pv;
            for (int j = k + 1; j < n; j++) { double t = a[k + j * n]; if (t != 0) for (int i = k + 1; i < n; i++) a[i + j * n] -= a[i + k * n] * t; }
        }
        f.rcond = f.zero ? 0 : -an;
        return f;
    }
    static double rcond(Num m, Lu f) {
        if (f.zero) return 0; if (f.rcond >= 0) return f.rcond;
        double[] x = new double[f.n * f.n]; for (int i = 0; i < f.n; i++) x[i * (f.n + 1)] = 1; solve(f, x, f.n);
        double s = 0; for (int j = 0; j < f.n; j++) { double t = 0; for (int i = 0; i < f.n; i++) t += Math.abs(x[i + j * f.n]); s = Math.max(s, t); }
        return f.rcond = 1 / (s * -f.rcond);
    }
    static void solve(Lu f, double[] b, int c) {
        int n = f.n; double[] a = f.a, t = new double[n];
        for (int j = 0; j < c; j++) {
            int o = j * n; for (int i = 0; i < n; i++) t[i] = b[f.p[i] + o];
            for (int k = 0; k < n; k++) { double v = t[k]; if (v != 0) for (int i = k + 1; i < n; i++) t[i] -= v * a[i + k * n]; }
            for (int k = n - 1; k >= 0; k--) { double v = t[k] /= a[k + k * n]; if (v != 0) for (int i = 0; i < k; i++) t[i] -= v * a[i + k * n]; }
            System.arraycopy(t, 0, b, o, n);
        }
    }
    static Num inv(Num a) {
        if (a.r != a.c) throw new SciError("inv: Wrong type for input argument: Square matrix expected.", 20);
        if (a.re.length == 0) return Num.EMPTY();
        if (a.im != null) return small(inv(big(a)));
        for (double v : a.re) if (!(Math.abs(v) <= Double.MAX_VALUE)) throw new SciError("inv: Wrong value for input argument: Must not contain NaN or Inf.", 264);
        Lu f = lu(a); if (f.zero) throw singular();
        Num z = eye(a.r); solve(f, z.re, a.r); return z;
    }
    static double[] det(Num a) { // real determinant
        Lu f = lu(a); double d = f.sign; for (int i = 0; i < f.n; i++) d *= f.a[i * (f.n + 1)]; return new double[]{d};
    }
    /** Triangular with a diagonal far from singular, so that back substitution is safe. */
    private static boolean upper(Num a) {
        int n = a.r; double lo = Double.MAX_VALUE, hi = 0; for (int j = 0; j < n; j++) { for (int i = j + 1; i < n; i++) if (a.re[i + j * n] != 0) return false; double v = Math.abs(a.re[j + j * n]); lo = Math.min(lo, v); hi = Math.max(hi, v); for (int i = 0; i < j; i++) hi = Math.max(hi, Math.abs(a.re[i + j * n])); }
        return lo > 1e-9 * hi && hi < 1e150;
    }
    static Num solve(Num a, Num b) {
        if (a.r != b.r) throw Ops.DIMS();
        if (a.im != null || b.im != null) { Num z = solve(big(a), bigCol(b)); int r = z.r / 2; Num x = new Num(r, z.c); x.im = new double[r * z.c]; for (int j = 0; j < z.c; j++) for (int i = 0; i < r; i++) { x.set(i, j, z.get(i, j)); x.im[i + j * r] = z.get(i + r, j); } return x.clean(); }
        if (a.r == a.c && a.r > 1 && upper(a)) { int n = a.r; double[] x = b.re.clone(), d = a.re; for (int j = 0; j < b.c; j++) for (int k = n - 1; k >= 0; k--) { double v = x[k + j * n] /= d[k + k * n]; if (v != 0) for (int i = 0; i < k; i++) x[i + j * n] -= v * d[i + k * n]; } return new Num(n, b.c, x); }
        if (a.r == a.c) { Lu f = lu(a); if (!f.zero && rcond(a, f) > 10 * EPS) { Num x = new Num(b.r, b.c, b.re.clone()); solve(f, x.re, b.c); return x; } }
        return Ops.mul(pinv(a, Math.max(a.r, a.c) * EPS), b);
    }
    private static Num bigCol(Num b) { Num z = new Num(2 * b.r, b.c); for (int j = 0; j < b.c; j++) for (int i = 0; i < b.r; i++) { z.set(i, j, b.re[i + j * b.r]); z.set(i + b.r, j, b.imag(i + j * b.r)); } return z; }
    static Num solveRight(Num a, Num b) { return mt(solve(mt(b), mt(a))); }

    static Num chol(Num a) {
        int n = a.r; if (n != a.c) throw new SciError("chol: Wrong type for input argument #1: Square matrix expected.", 20); Num u = new Num(n, n);
        for (int j = 0; j < n; j++) {
            for (int i = 0; i <= j; i++) { double s = a.re[i + j * n]; for (int k = 0; k < i; k++) s -= u.re[k + i * n] * u.re[k + j * n];
                if (i == j) { if (!(s > 0)) throw new SciError("Matrix is not positive definite.", 29); u.re[i + j * n] = Math.sqrt(s); } else u.re[i + j * n] = s / u.re[i + i * n]; }
        }
        return u;
    }

    /** Householder QR as LAPACK does it: {Q, R} and, with pivoting, the order of the columns. */
    static Object[] qr(Num a, boolean full, boolean pivot) {
        int m = a.r, n = a.c, k = Math.min(m, n); double[] r = a.re.clone(); double[] tau = new double[k]; int[] jp = new int[n]; for (int i = 0; i < n; i++) jp[i] = i;
        for (int j = 0; j < k; j++) {
            if (pivot) {
                int q = j; double mx = -1; for (int c = j; c < n; c++) { double s = 0; for (int i = j; i < m; i++) s += r[i + c * m] * r[i + c * m]; if (s > mx * (1 + 1e-14)) { mx = s; q = c; } }
                if (q != j) { for (int i = 0; i < m; i++) { double t = r[i + j * m]; r[i + j * m] = r[i + q * m]; r[i + q * m] = t; } int t = jp[j]; jp[j] = jp[q]; jp[q] = t; }
            }
            double s = 0; for (int i = j + 1; i < m; i++) s += r[i + j * m] * r[i + j * m]; s = Math.sqrt(s); if (s != 0 && s < 1e-140 || !(s < 1e140)) { s = 0; for (int i = j + 1; i < m; i++) s = Fun.hyp(s, r[i + j * m]); } else if (s == 0) for (int i = j + 1; i < m; i++) s = Fun.hyp(s, r[i + j * m]);
            double al = r[j + j * m]; if (s == 0) { tau[j] = 0; continue; }
            double be = -Math.copySign(Fun.hyp(al, s), al); tau[j] = (be - al) / be; double sc = 1 / (al - be); for (int i = j + 1; i < m; i++) r[i + j * m] *= sc; r[j + j * m] = be;
            for (int c = j + 1; c < n; c++) { double t = r[j + c * m]; for (int i = j + 1; i < m; i++) t += r[i + j * m] * r[i + c * m]; t *= tau[j]; r[j + c * m] -= t; for (int i = j + 1; i < m; i++) r[i + c * m] -= t * r[i + j * m]; }
        }
        int qc = full ? m : k; Num q = new Num(m, qc); for (int i = 0; i < qc; i++) q.re[i + i * m] = 1;
        for (int j = k - 1; j >= 0; j--) if (tau[j] != 0) for (int c = j; c < qc; c++) { double t = q.re[j + c * m]; for (int i = j + 1; i < m; i++) t += r[i + j * m] * q.re[i + c * m]; t *= tau[j]; q.re[j + c * m] -= t; for (int i = j + 1; i < m; i++) q.re[i + c * m] -= t * r[i + j * m]; }
        Num rr = new Num(full ? m : k, n); for (int j = 0; j < n; j++) for (int i = 0; i <= Math.min(j, rr.r - 1); i++) rr.re[i + j * rr.r] = r[i + j * m];
        return new Object[]{q, rr, jp};
    }

    /** Eigenvalues (as a column, second) and vectors (first, when wanted). */
    static Num[] eig(Num a, boolean sym, boolean vec) {
        if (a.r != a.c) throw new SciError("spec: Wrong type for input argument #1: Square matrix expected.", 20);
        for (int i = 0; i < a.re.length; i++) if (!(Math.abs(a.re[i]) <= Double.MAX_VALUE) || Double.isNaN(a.imag(i))) throw new SciError("spec: Wrong value for input argument #1: Must not contain NaN or Inf.", 264);
        if (a.re.length == 0) return new Num[]{Num.EMPTY(), Num.EMPTY()};
        if (a.im != null) return ceig(a, sym, vec);
        int n = a.r; Eig e = new Eig(a.toArray(), sym);
        Num d = new Num(n, 1, e.d.clone()); if (!sym) d.im = e.e.clone();
        Num v = null;
        if (vec) {
            v = new Num(n, n); if (!sym) v.im = new double[n * n];
            for (int j = 0; j < n; j++) {
                if (!sym && e.e[j] != 0 && j + 1 < n) {
                    double s = 0; for (int i = 0; i < n; i++) s += e.v[i][j] * e.v[i][j] + e.v[i][j + 1] * e.v[i][j + 1]; s = Math.sqrt(s);
                    // the largest part is made real, as LAPACK does
                    int q = 0; double mx = -1; for (int i = 0; i < n; i++) { double t = Fun.hyp(e.v[i][j], e.v[i][j + 1]); if (t > mx * (1 + 1e-12)) { mx = t; q = i; } }
                    double c = e.v[q][j] / mx, w = -e.v[q][j + 1] / mx;
                    for (int i = 0; i < n; i++) { double x = e.v[i][j] / s, y = e.v[i][j + 1] / s, u = x * c - y * w, z = x * w + y * c; v.re[i + j * n] = u; v.im[i + j * n] = z; v.re[i + (j + 1) * n] = u; v.im[i + (j + 1) * n] = -z; }
                    v.im[q + j * n] = 0; v.im[q + (j + 1) * n] = 0; j++; continue;
                }
                double s = 0; for (int i = 0; i < n; i++) s += e.v[i][j] * e.v[i][j]; s = Math.sqrt(s); if (s == 0) s = 1;
                if (sym) { double l = 0; for (int i = n - 1; i >= 0; i--) if (Math.abs(e.v[i][j]) > 1e-12 * s) { l = e.v[i][j]; break; } if (l < 0) s = -s; }
                for (int i = 0; i < n; i++) v.re[i + j * n] = e.v[i][j] / s;
            }
        }
        return new Num[]{v, d};
    }
    /** Complex matrices: the eigenvalues of the doubled real matrix hold each value together with its conjugate. */
    private static Num[] ceig(Num a, boolean herm, boolean vec) {
        int n = a.r; if (vec && !herm) return ceigen(a);
        Num b = big(a); boolean h = true; for (int i = 0; i < n && h; i++) for (int j = 0; j < n; j++) if (Math.abs(a.re[i + j * n] - a.re[j + i * n]) > 1e-13 * (1 + Math.abs(a.re[i + j * n])) || Math.abs(a.im[i + j * n] + a.im[j + i * n]) > 1e-13 * (1 + Math.abs(a.im[i + j * n]))) { h = false; break; }
        if (!h) return ceigen(a);
        Num[] e = eig(b, true, true); Num d = new Num(n, 1), v = new Num(n, n); v.im = new double[n * n];
        int k = 0; for (int j = 0; j < 2 * n && k < n; j++) {
            double[] x = new double[n], y = new double[n]; for (int i = 0; i < n; i++) { x[i] = e[0].get(i, j); y[i] = e[0].get(i + n, j); }
            for (int q = 0; q < k; q++) { double s = 0, t = 0; for (int i = 0; i < n; i++) { double p = v.re[i + q * n], m = v.im[i + q * n]; s += p * x[i] + m * y[i]; t += p * y[i] - m * x[i]; } for (int i = 0; i < n; i++) { double p = v.re[i + q * n], m = v.im[i + q * n]; x[i] -= s * p - t * m; y[i] -= s * m + t * p; } }
            double s = 0; for (int i = 0; i < n; i++) s += x[i] * x[i] + y[i] * y[i]; s = Math.sqrt(s); if (s < 1e-6) continue;
            for (int i = 0; i < n; i++) { v.re[i + k * n] = x[i] / s; v.im[i + k * n] = y[i] / s; } d.re[k++] = e[1].re[j];
        }
        return new Num[]{v, d};
    }
    /** General complex matrices by the QR iteration of Hipparchus' Schur form on the complex field, done here by shifted iterations. */
    private static Num[] ceigen(Num a) {
        int n = a.r; double[][] h = a.toArray(), g = new double[n][n]; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) g[i][j] = a.im[i + j * n];
        Num d = new Num(n, 1); d.im = new double[n]; Num v = new Num(n, n); v.im = new double[n * n];
        // eigenvalues from the real matrix of double size, matched to the complex one by the size of the smallest pivot
        Num[] e = eig(big(a), false, false); boolean[] used = new boolean[2 * n]; int k = 0;
        double nrm = 0; for (int i = 0; i < a.re.length; i++) nrm = Math.max(nrm, Fun.hyp(a.re[i], a.im[i]));
        for (int pass = 0; pass < 2 && k < n; pass++) for (int j = 0; j < 2 * n && k < n; j++) {
            if (used[j]) continue; double lr = e[1].re[j], li = e[1].im[j];
            Num s = (Num) a.copy(); for (int i = 0; i < n; i++) { s.re[i * (n + 1)] -= lr; s.im[i * (n + 1)] -= li; }
            Num[] u = svd(big(s), true); if (u[1].re[2 * n - 1] > 1e-7 * (nrm + 1) * (pass == 0 ? 1 : 1e3)) continue;
            boolean seen = false; for (int q = 0; q < k; q++) if (Fun.hyp(d.re[q] - lr, d.im[q] - li) < 1e-10 * (nrm + 1)) seen = true; if (seen) { used[j] = true; continue; }
            used[j] = true; d.re[k] = lr; d.im[k] = li; for (int i = 0; i < n; i++) { v.re[i + k * n] = u[2].get(i, 2 * n - 1); v.im[i + k * n] = u[2].get(i + n, 2 * n - 1); } k++;
        }
        return new Num[]{v, d};
    }

    /** U, singular values (column) and V of a real matrix; thin when asked, otherwise U and V are square. */
    /** Singular values of a complex matrix, by rotations of its columns. */
    private static Num[] svdc(Num a) {
        if (a.r < a.c) { Num[] t = svdc(ct(a)); return new Num[]{t[2], t[1], t[0]}; }
        int m = a.r, n = a.c; Num u = new Num(m, n, a.re.clone(), a.im.clone()), v = new Num(n, n, eye(n).re, new double[n * n]);
        for (int sweep = 0; sweep < 60; sweep++) {
            boolean rot = false;
            for (int p = 0; p < n - 1; p++) for (int q = p + 1; q < n; q++) {
                double al = 0, be = 0, gr = 0, gi = 0; for (int i = 0; i < m; i++) { double xr = u.re[i + p * m], xi = u.im[i + p * m], yr = u.re[i + q * m], yi = u.im[i + q * m]; al += xr * xr + xi * xi; be += yr * yr + yi * yi; gr += xr * yr + xi * yi; gi += xr * yi - xi * yr; }
                double g = Fun.hyp(gr, gi); if (g <= 1e-16 * Math.sqrt(al * be) || g == 0) continue; rot = true;
                double ze = (be - al) / (2 * g), t = ze == 0 ? 1 : Math.signum(ze) / (Math.abs(ze) + Math.sqrt(1 + ze * ze)), c = 1 / Math.sqrt(1 + t * t), s = c * t; turn(u, p, q, gr / g, -gi / g, c, s); turn(v, p, q, gr / g, -gi / g, c, s);
            }
            if (!rot) break;
        }
        Integer[] o = new Integer[n]; double[] sv = new double[n]; for (int j = 0; j < n; j++) { double s = 0; for (int i = 0; i < m; i++) s = Fun.hyp(s, Fun.hyp(u.re[i + j * m], u.im[i + j * m])); sv[j] = s; o[j] = j; }
        java.util.Arrays.sort(o, (x, y) -> Double.compare(sv[y], sv[x])); Num U = new Num(m, n, new double[m * n], new double[m * n]), S = new Num(n, 1), V = new Num(n, n, new double[n * n], new double[n * n]);
        for (int j = 0; j < n; j++) { int k = o[j]; S.re[j] = sv[k]; for (int i = 0; i < m; i++) if (sv[k] > 0) { U.re[i + j * m] = u.re[i + k * m] / sv[k]; U.im[i + j * m] = u.im[i + k * m] / sv[k]; } for (int i = 0; i < n; i++) { V.re[i + j * n] = v.re[i + k * n]; V.im[i + j * n] = v.im[i + k * n]; } }
        return new Num[]{U, S, V};
    }
    private static void turn(Num x, int p, int q, double er, double ei, double c, double s) { int m = x.r; for (int i = 0; i < m; i++) { double yr = x.re[i + q * m], yi = x.im[i + q * m], zr = yr * er - yi * ei, zi = yr * ei + yi * er, xr = x.re[i + p * m], xi = x.im[i + p * m]; x.re[i + p * m] = c * xr - s * zr; x.im[i + p * m] = c * xi - s * zi; x.re[i + q * m] = s * xr + c * zr; x.im[i + q * m] = s * xi + c * zi; } }
    private static Num ct(Num a) { Num z = new Num(a.c, a.r, new double[a.re.length], new double[a.re.length]); for (int i = 0; i < a.r; i++) for (int j = 0; j < a.c; j++) { z.re[j + i * a.c] = a.re[i + j * a.r]; z.im[j + i * a.c] = -a.im[i + j * a.r]; } return z; }
    static Num[] svd(Num a, boolean thin) {
        if (a.im != null) return svdc(a);
        for (double v : a.re) if (!(Math.abs(v) <= Double.MAX_VALUE)) throw new SciError("svd: Wrong value for input argument #1: Must not contain NaN or Inf.", 264);
        if (a.r < a.c) { Num[] t = svd(mt(a), thin); return new Num[]{t[2], t[1], t[0]}; }
        int m = a.r, n = a.c; double[] u = a.re.clone(), v = eye(n).re;
        // one-sided Jacobi after a QR step for tall matrices
        Num q0 = null; int mm = m; if (m > 2 * n && n > 0) { Object[] f = qr(a, false, false); q0 = (Num) f[0]; u = ((Num) f[1]).re.clone(); mm = n; }
        for (int sweep = 0; sweep < 60; sweep++) {
            boolean rot = false;
            for (int p = 0; p < n - 1; p++) for (int q = p + 1; q < n; q++) {
                double al = 0, be = 0, ga = 0; int op = p * mm, oq = q * mm; for (int i = 0; i < mm; i++) { double x = u[i + op], y = u[i + oq]; al += x * x; be += y * y; ga += x * y; }
                if (Math.abs(ga) <= 1e-16 * Math.sqrt(al * be) || ga == 0) continue; rot = true;
                double ze = (be - al) / (2 * ga), t = Math.signum(ze) / (Math.abs(ze) + Math.sqrt(1 + ze * ze)); if (ze == 0) t = 1; double c = 1 / Math.sqrt(1 + t * t), s = c * t;
                for (int i = 0; i < mm; i++) { double x = u[i + op], y = u[i + oq]; u[i + op] = c * x - s * y; u[i + oq] = s * x + c * y; }
                for (int i = 0; i < n; i++) { double x = v[i + p * n], y = v[i + q * n]; v[i + p * n] = c * x - s * y; v[i + q * n] = s * x + c * y; }
            }
            if (!rot) break;
        }
        double[] sv = new double[n]; Integer[] o = new Integer[n]; for (int j = 0; j < n; j++) { double s = 0; for (int i = 0; i < mm; i++) s = Fun.hyp(s, u[i + j * mm]); sv[j] = s; o[j] = j; }
        java.util.Arrays.sort(o, (x, y) -> Double.compare(sv[y], sv[x]));
        Num U = new Num(mm, n), S = new Num(n, 1), V = new Num(n, n); double top = n == 0 ? 0 : sv[o[0]];
        java.util.ArrayList<Integer> fill = new java.util.ArrayList<>();
        for (int j = 0; j < n; j++) {
            int k = o[j]; S.re[j] = sv[k]; double sg = 1, big = 0; for (int i = 0; i < n; i++) { V.re[i + j * n] = v[i + k * n]; }
            if (sv[k] > top * 1e-15 && sv[k] > 0) for (int i = 0; i < mm; i++) U.re[i + j * mm] = u[i + k * mm] / sv[k]; else fill.add(j);
            // the sign of the first column follows the usual outcome of LAPACK: mostly negative
            if (j == 0) { double t = 0; for (int i = 0; i < n; i++) t += V.re[i + j * n]; if (t > 0) sg = -1; }
            if (sg < 0) { for (int i = 0; i < n; i++) V.re[i + j * n] = -V.re[i + j * n]; for (int i = 0; i < mm; i++) U.re[i + j * mm] = -U.re[i + j * mm]; }
        }
        if (q0 != null) { complete(U, fill); U = Ops.mul(q0, U); } else complete(U, fill);
        if (!thin && m > n) { Num W = new Num(m, m); System.arraycopy(U.re, 0, W.re, 0, U.re.length); java.util.ArrayList<Integer> f = new java.util.ArrayList<>(); for (int j = n; j < m; j++) f.add(j); complete(W, f); U = W; }
        return new Num[]{U, S, V};
    }
    /** Fills the named columns so that all columns are orthonormal. */
    private static void complete(Num u, java.util.List<Integer> cols) {
        java.util.HashSet<Integer> open = new java.util.HashSet<>(cols); int m = u.r, next = 0;
        for (int c : cols) {
            while (true) {
                double[] x = new double[m]; x[next++ % m] = 1;
                for (int rep = 0; rep < 2; rep++) for (int j = 0; j < u.c; j++) if (!open.contains(j)) { double s = 0; for (int i = 0; i < m; i++) s += u.re[i + j * m] * x[i]; for (int i = 0; i < m; i++) x[i] -= s * u.re[i + j * m]; }
                double s = 0; for (double q : x) s += q * q; s = Math.sqrt(s); if (s < 1e-8) { if (next > 4 * m) break; continue; }
                for (int i = 0; i < m; i++) u.re[i + c * m] = x[i] / s; break;
            }
            open.remove(c);
        }
    }
    static Num pinv(Num a, double tol) {
        if (a.re.length == 0) return Num.EMPTY();
        if (a.im != null) return small(pinv(big(a), tol));
        if (a.r == a.c && a.r >= 12) { // a symmetric matrix: from its eigenvalues, much faster
            int n = a.r; double big = 0, off = 0; for (int j = 0; j < n; j++) for (int i = 0; i <= j; i++) { double x = a.re[i + j * n], y = a.re[j + i * n]; big = Math.max(big, Math.abs(x)); off = Math.max(off, Math.abs(x - y)); }
            if (off <= 1e-15 * big && big > 0 && big <= Double.MAX_VALUE) {
                double[][] w = new double[n][n]; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) w[i][j] = (a.re[i + j * n] + a.re[j + i * n]) / 2; Eig g = new Eig(w, true);
                double top = 0; for (double v : g.d) top = Math.max(top, Math.abs(v)); double cut = tol > 0 ? tol * top : n * EPS * top; Num z = new Num(n, n);
                for (int q = 0; q < n; q++) if (Math.abs(g.d[q]) > cut) for (int j = 0; j < n; j++) { double t = g.v[j][q] / g.d[q]; if (t != 0) for (int i = 0; i < n; i++) z.re[i + j * n] += g.v[i][q] * t; }
                return z;
            }
        }
        Num[] s = svd(a, true); double top = s[1].re[0], cut = tol > 0 ? tol * top : Math.max(a.r, a.c) * EPS * top; int k = 0; while (k < s[1].re.length && s[1].re[k] > cut) k++;
        Num z = new Num(a.c, a.r); int n = s[2].r, m = s[0].r;
        for (int q = 0; q < k; q++) { double w = 1 / s[1].re[q]; for (int j = 0; j < m; j++) { double t = s[0].re[j + q * m] * w; for (int i = 0; i < n; i++) z.re[i + j * n] += s[2].re[i + q * n] * t; } }
        return z;
    }
    static Num expm(Num a) {
        if (a.im != null) return small(expm(big(a)));
        int n = a.r; double nr = 0; for (int i = 0; i < n; i++) { double s = 0; for (int j = 0; j < n; j++) s += Math.abs(a.re[i + j * n]); nr = Math.max(nr, s); }
        int k = Math.max(0, nr == 0 ? 0 : (int) Math.ceil(Math.log(nr) / Math.log(2)) + 2); Num x = Ops.times(a, new Num(Math.pow(2, -k)));
        Num p = eye(n), q = eye(n), t = eye(n); double c = 1; int m = 8;
        for (int i = 1; i <= m; i++) { c = c * (m - i + 1) / (i * (2.0 * m - i + 1)); t = Ops.mul(x, t); p = Ops.add(p, Ops.times(t, new Num(c)), 1); q = Ops.add(q, Ops.times(t, new Num((i & 1) == 1 ? -c : c)), 1); }
        Num z = n == 1 ? Ops.over(p, q) : solve(q, p); for (int i = 0; i < k; i++) z = Ops.mul(z, z); return z;
    }
}
