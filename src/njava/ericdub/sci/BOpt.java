package njava.ericdub.sci;

import java.util.ArrayList;
import java.util.Arrays;

/** Built-in functions for minimisation, equations and integrals. */
final class BOpt extends B {
    private BOpt() {}
    interface F { double f(double[] x, double[] g); }

    /** The result of a minimisation. */
    static final class Out { double f; double[] x, g; int calls, iter; String why = ""; }

    /**
     * Minimises f from x0 with quasi-Newton (BFGS) steps and a line search; bounds are kept by holding the variables that
     * push against them fixed.
     */
    static Out min(F fun, double[] x0, double[] lo, double[] hi, int maxCalls, int maxIter, double epsg, double epsf, double[] epsx, double df0) {
        int n = x0.length; Out o = new Out(); double[] x = x0.clone(); if (lo != null) for (int i = 0; i < n; i++) x[i] = Math.min(hi[i], Math.max(lo[i], x[i]));
        double[] g = new double[n]; double f = fun.f(x, g); o.calls = 1; if (Double.isNaN(f) || Double.isInfinite(f)) { o.f = f; o.x = x; o.g = g; o.why = "the function cannot be computed at the starting point"; return o; }
        double[][] H = null; double[] bx = x, bg = g; int bad = 0; double[] past = new double[20]; Arrays.fill(past, Double.MAX_VALUE);
        while (o.iter < maxIter && o.calls < maxCalls) {
            boolean[] fix = new boolean[n]; double gn = 0; for (int i = 0; i < n; i++) { if (lo != null && (x[i] <= lo[i] && g[i] > 0 || x[i] >= hi[i] && g[i] < 0)) fix[i] = true; else gn += g[i] * g[i]; } gn = Math.sqrt(gn);
            if (gn <= epsg) { o.why = "the gradient is small"; break; }
            if (H == null) { double s = 1 / gn; if (df0 > 0) s = Math.min(s, 2 * df0 / (gn * gn)); H = new double[n][n]; for (int i = 0; i < n; i++) H[i][i] = s; }
            double[] d = new double[n]; double sl = 0; for (int i = 0; i < n; i++) if (!fix[i]) { double s = 0; for (int j = 0; j < n; j++) if (!fix[j]) s -= H[i][j] * g[j]; d[i] = s; sl += s * g[i]; }
            if (!(sl < 0)) { if (bad++ > 2) { o.why = "no direction lowers the function"; break; } H = null; continue; }
            double top = Double.POSITIVE_INFINITY; if (lo != null) for (int i = 0; i < n; i++) if (d[i] != 0) top = Math.min(top, d[i] > 0 ? (hi[i] - x[i]) / d[i] : (lo[i] - x[i]) / d[i]);
            double t = Math.min(1, top), a = 0, fa = f, sa = sl, b = Double.NaN, fb = 0, sb = 0; double[] y = null, gy = null; double fy = 0; boolean ok = false, fine = false;
            double[] best = null, bestG = null; double bestF = f;
            for (int k = 0; k < 40 && o.calls < maxCalls; k++) {
                y = new double[n]; for (int i = 0; i < n; i++) { y[i] = x[i] + t * d[i]; if (lo != null) y[i] = Math.min(hi[i], Math.max(lo[i], y[i])); } gy = new double[n]; fy = fun.f(y, gy); o.calls++;
                boolean fin = !(Double.isNaN(fy) || Double.isInfinite(fy)); if (fin) for (double v : gy) if (Double.isNaN(v) || Double.isInfinite(v)) fin = false; double s = 0; for (int i = 0; i < n; i++) s += gy[i] * d[i];
                if (fin && fy < bestF) { bestF = fy; best = y; bestG = gy; }
                if (!fin) { b = t; fb = Double.POSITIVE_INFINITY; sb = 0; t = a + 0.1 * (t - a); if (t - a < 1e-16 * Math.max(1, a) || t < 1e-20) break; continue; }
                if (fy > f + 1e-4 * t * sl || fy >= fa && k > 0 && a > 0) { b = t; fb = fy; sb = s; }
                else if (Math.abs(s) <= 0.9 * -sl || t >= top && s < 0) { ok = true; break; }
                else if (s >= 0) { b = t; fb = fy; sb = s; }
                else { a = t; fa = fy; sa = s; }
                double w;
                if (Double.isNaN(b)) { w = Math.min(top, 3 * t); if (w <= t) { ok = true; break; } }
                else if (Double.isInfinite(fb)) w = a + 0.3 * (b - a);
                else { double u = b - a, th = 3 * (fa - fb) / u + sa + sb, di = th * th - sa * sb; w = di >= 0 ? b - u * (sb + Math.sqrt(di) - th) / (sb - sa + 2 * Math.sqrt(di)) : a + u / 2; if (Double.isNaN(w) || w < a + 0.05 * u) w = a + 0.05 * u; if (w > b - 0.05 * u) w = b - 0.05 * u; }
                double mv = 0; for (int i = 0; i < n; i++) mv = Math.max(mv, Math.abs((w - a) * d[i]) / Math.max(epsx == null ? 1e-15 : epsx[i], 1e-15 * Math.max(1e-300, Math.abs(x[i])))); if (mv < 1e-1) { fine = true; break; } t = w;
            }
            if (!ok) { if (best == null) { if (bad++ > 1) { o.why = "the step became too small"; break; } H = null; if (fine && bad > 1) break; continue; } y = best; gy = bestG; fy = bestF; }
            double[] s = new double[n], q = new double[n]; double sq = 0; for (int i = 0; i < n; i++) { s[i] = y[i] - x[i]; q[i] = gy[i] - g[i]; sq += s[i] * q[i]; } double dec = f - fy;
            double ss = 0, qq = 0; for (int i = 0; i < n; i++) { ss += s[i] * s[i]; qq += q[i] * q[i]; }
            if (o.iter == 0 && sq > 0) for (int i = 0; i < n; i++) { Arrays.fill(H[i], 0); H[i][i] = sq / qq; }
            if (sq > 1e-14 * Math.sqrt(ss * qq)) { double[] hq = new double[n]; double qhq = 0; for (int i = 0; i < n; i++) { double v = 0; for (int j = 0; j < n; j++) v += H[i][j] * q[j]; hq[i] = v; qhq += v * q[i]; } double c = (1 + qhq / sq) / sq; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) H[i][j] += c * s[i] * s[j] - (hq[i] * s[j] + s[i] * hq[j]) / sq; }
            x = y; g = gy; f = fy; o.iter++;
            // twenty steps that change the first ten digits of nothing: only rounding is left
            if (past[o.iter % 20] - f <= 1e-10 * Math.abs(f)) { o.why = "the function no longer falls"; break; } past[o.iter % 20] = f;
            if (dec <= epsf) { if (bad++ >= 1) { o.why = "the function no longer falls"; break; } if (dec <= 1e-13 * (1 + Math.abs(f))) H = null; } else bad = 0;
        }
        o.f = f; o.x = x; o.g = g; return o;
    }
    /** The gradient by central differences. */
    static double[] slope(java.util.function.ToDoubleFunction<double[]> f, double[] x) {
        double[] g = new double[x.length]; for (int i = 0; i < x.length; i++) { double h = Math.cbrt(Math.ulp(1.0)) * Math.max(1, Math.abs(x[i])); double[] y = x.clone(); y[i] = x[i] + h; double p = f.applyAsDouble(y); y[i] = x[i] - h; g[i] = (p - f.applyAsDouble(y)) / (2 * h); } return g;
    }
    /** A function argument: a function, its name, or a list with extra arguments. */
    static Object[] fun(Engine e, Val v) {
        Val h = v; Val[] x = new Val[0]; if (v instanceof Lst l) { h = l.v.get(0); x = l.v.subList(1, l.v.size()).toArray(x); }
        if (h instanceof Str s) { Val q = e.look(s.s[0]); h = q instanceof Fn ? q : e.function(s.s[0]); if (h == null) throw new SciError("Undefined variable: " + s.s[0], 4); }
        return new Object[]{h, x};
    }
    static Val[] join(Val[] a, Val[] b) { Val[] c = Arrays.copyOf(a, a.length + b.length); System.arraycopy(b, 0, c, a.length, b.length); return c; }

    static void load() {
        f("optim", (e, a, n) -> {
            Object[] h = fun(e, a[0]); Fn fn = (Fn) h[0]; Val[] ex = (Val[]) h[1]; int k = 1; Num lo = null, hi = null;
            if (is(a, 1, "b")) { lo = Ops.num(a[2]); hi = Ops.num(a[3]); k = 4; }
            Num x0 = Ops.num(a[k++]); String alg = "qn"; if (k < a.length && a[k] instanceof Str s && !s.s[0].equals("ar")) { alg = s.s[0]; k++; }
            int nap = 100, it = 100; double eg = Math.ulp(1.0), ef = 0; double[] ep = null; double df0 = 1; while (k < a.length && a[k] instanceof Num q && !(k + 1 < a.length && false)) { if (q.re.length == 1) df0 = q.re[0]; k++; }
            if (is(a, k, "ar")) { k++; ArrayList<Num> p = new ArrayList<>(); while (k < a.length && a[k] instanceof Num q) { p.add(q); k++; } if (p.size() > 0 && p.get(0).re.length > 0) nap = (int) p.get(0).re[0]; if (p.size() > 1 && p.get(1).re.length > 0) it = (int) p.get(1).re[0]; if (p.size() > 2 && p.get(2).re.length > 0) eg = p.get(2).re[0]; if (p.size() > 3 && p.get(3).re.length > 0) ef = p.get(3).re[0]; if (p.size() > 4 && p.get(4).re.length == x0.re.length) ep = p.get(4).re; }
            F f = (x, g) -> {
                Num X = new Num(x0.r, x0.c, x.clone()); Val[] r = e.call(fn, join(new Val[]{X, n(4)}, ex), 3); double ind = r.length > 2 && r[2] instanceof Num q && q.re.length > 0 ? q.re[0] : 4; Num v = Ops.num(r[0]); if (v.im != null) return Double.NaN; double y = v.re.length == 0 ? Double.NaN : v.re[0]; if (ind <= 0) return Double.NaN;
                Num G = Ops.num(r[1]); if (G.im != null) return Double.NaN; if (G.re.length != g.length) throw new SciError("optim: the gradient has " + G.re.length + " elements, but there are " + g.length + " parameters"); System.arraycopy(G.re, 0, g, 0, g.length); return y;
            };
            double[] l = lo == null ? null : lo.re.length == 1 ? Num.fill(x0.r, x0.c, lo.re[0]).re : lo.re, u = hi == null ? null : hi.re.length == 1 ? Num.fill(x0.r, x0.c, hi.re[0]).re : hi.re;
            Out o = min(f, x0.re, l, u, Math.max(nap, 1), Math.max(it, 1), eg, ef, ep, df0); e.lastOptim = o;
            return r(n(o.f), new Num(x0.r, x0.c, o.x), new Num(x0.r, x0.c, o.g), Num.EMPTY(), n(o.iter), n(o.calls), n(1));
        });
        f("NDcost", (e, a, n) -> { Object[] h = fun(e, a[2]); Fn fn = (Fn) h[0]; Val[] ex = join((Val[]) h[1], Arrays.copyOfRange(a, 3, a.length)); Num x = Ops.num(a[0]); java.util.function.ToDoubleFunction<double[]> q = y -> Ops.num(e.call1(fn, join(new Val[]{new Num(x.r, x.c, y.clone())}, ex))).re[0]; return r(n(q.applyAsDouble(x.re)), new Num(x.r, x.c, slope(q, x.re)), a[1]); });
        f("numderivative", (e, a, n) -> {
            Object[] h = fun(e, a[0]); Fn fn = (Fn) h[0]; Val[] ex = (Val[]) h[1]; Num x = Ops.num(a[1]); int m = x.re.length; Double hh = a.length > 2 && !a[2].isEmpty() ? d(a, 2) : null; int ord = a.length > 3 && !a[3].isEmpty() ? i(a, 3) : 2; Num J = null;
            for (int j = 0; j < m; j++) { double s = hh != null ? hh : (ord == 1 ? Math.sqrt(Math.ulp(1.0)) : ord == 2 ? Math.cbrt(Math.ulp(1.0)) : Math.pow(Math.ulp(1.0), 0.2)) * Math.max(Math.abs(x.re[j]), 1); int[] at = ord == 1 ? new int[]{1, 0} : ord == 2 ? new int[]{1, -1} : new int[]{-2, -1, 1, 2}; double[] w = ord == 1 ? new double[]{1, -1} : ord == 2 ? new double[]{0.5, -0.5} : new double[]{1 / 12., -8 / 12., 8 / 12., -1 / 12.};
                for (int q = 0; q < at.length; q++) { double[] y = x.re.clone(); y[j] += at[q] * s; Num v = Ops.num(e.call1(fn, join(new Val[]{new Num(x.r, x.c, y)}, ex))); if (J == null) J = new Num(v.re.length, m); for (int i = 0; i < v.re.length; i++) J.re[i + j * J.r] += w[q] * v.re[i] / s; } }
            if (n < 2) return r(J); int k = J.r; Num H = new Num(k, m * m); double[] s = new double[m]; for (int j = 0; j < m; j++) s[j] = Math.pow(Math.ulp(1.0), 0.25) * Math.max(Math.abs(x.re[j]), 1);
            for (int p = 0; p < m; p++) for (int q = 0; q < m; q++) for (int c = 0; c < 4; c++) { double[] y = x.re.clone(); y[p] += (c < 2 ? 1 : -1) * s[p]; y[q] += (c % 2 == 0 ? 1 : -1) * s[q]; Num v = Ops.num(e.call1(fn, join(new Val[]{new Num(x.r, x.c, y)}, ex))); for (int i = 0; i < k; i++) H.re[i + (p * m + q) * k] += ((c == 0 || c == 3) ? 1 : -1) * v.re[i] / (4 * s[p] * s[q]); } return r(J, H);
        });
        f("fsolve", (e, a, n) -> {
            Object[] h = fun(e, a[1]); Fn fn = (Fn) h[0]; Val[] ex = (Val[]) h[1]; Num x0 = Ops.num(a[0]); int m = x0.re.length; java.util.function.Function<double[], double[]> g = y -> Ops.num(e.call1(fn, join(new Val[]{new Num(x0.r, x0.c, y.clone())}, ex))).re.clone();
            double[] x = x0.re.clone(), f = g.apply(x); double lam = 0; int info = 4; double nf = BLin.norm(Num.col(f), null);
            for (int it = 0; it < 200; it++) { if (nf < 1e-13) { info = 1; break; } Num J = new Num(m, m); for (int j = 0; j < m; j++) { double s = 1.5e-8 * Math.max(1, Math.abs(x[j])); double[] y = x.clone(); y[j] += s; double[] q = g.apply(y); for (int i = 0; i < m; i++) J.re[i + j * m] = (q[i] - f[i]) / s; } boolean step = false;
                for (int t = 0; t < 30; t++) { Num A = Ops.mul(Lin.mt(J), J), b = Ops.mul(Lin.mt(J), Num.col(f.clone())); Num d; try { d = lam == 0 ? Lin.solve(J, Num.col(f.clone())) : null; } catch (SciError z) { d = null; } if (d == null) { double l = lam == 0 ? 1e-6 : lam; for (int i = 0; i < m; i++) A.re[i + i * m] += l * Math.max(1e-12, A.re[i + i * m]); d = Lin.solve(A, b); } double[] y = x.clone(); for (int i = 0; i < m; i++) y[i] -= d.re[i]; double[] q = g.apply(y); double nq = 0; for (double v : q) nq += v * v; nq = Math.sqrt(nq); if (nq < nf) { double ch = 0; for (int i = 0; i < m; i++) ch = Math.max(ch, Math.abs(y[i] - x[i]) / Math.max(1e-10, Math.abs(y[i]))); x = y; f = q; nf = nq; lam = lam < 1e-9 ? 0 : lam / 10; step = ch > 1e-14; info = 1; break; } lam = lam == 0 ? 1e-6 : lam * 10; } if (!step) break; }
            return r(new Num(x0.r, x0.c, x), new Num(x0.r, x0.c, f), n(nf < 1e-6 ? 1 : info));
        });
        f("intg", (e, a, n) -> {
            Object[] h = fun(e, a[2]); Fn fn = (Fn) h[0]; Val[] ex = (Val[]) h[1]; double lo = d(a, 0), hi = d(a, 1); java.util.function.DoubleUnaryOperator g = x -> Ops.num(e.call1(fn, join(new Val[]{n(x)}, ex))).re[0];
            java.util.function.DoubleUnaryOperator q = g; if (Double.isInfinite(lo) || Double.isInfinite(hi)) { double L = lo, H = hi; if (Double.isInfinite(L) && Double.isInfinite(H)) { q = t -> g.applyAsDouble(t / (1 - t * t)) * (1 + t * t) / ((1 - t * t) * (1 - t * t)); lo = -1; hi = 1; } else if (Double.isInfinite(H)) { q = t -> g.applyAsDouble(L + t / (1 - t)) / ((1 - t) * (1 - t)); lo = 0; hi = 1; } else { q = t -> g.applyAsDouble(H - (1 - t) / t) / (t * t); lo = 0; hi = 1; } }
            double[] er = new double[1]; return r(n(gk(q, lo, hi, 1e-13, 1e-9, 0, er)), n(er[0]));
        }); also("intg", "integrate0");
        f("linpro", (e, a, n) -> { // least p'x with C x <= b, the first me rows held as equalities
            double[] p = Ops.num(a[0]).re; Num C = Ops.num(a[1]); double[] b = Ops.num(a[2]).re; double[] lo = a.length > 3 ? Ops.num(a[3]).re : new double[0], hi = a.length > 4 ? Ops.num(a[4]).re : new double[0]; int me = a.length > 5 && a[5] instanceof Num q && q.re.length > 0 ? (int) q.re[0] : 0;
            var f = new org.hipparchus.optim.linear.LinearObjectiveFunction(p, 0); var cs = new ArrayList<org.hipparchus.optim.linear.LinearConstraint>();
            for (int i = 0; i < C.r; i++) { double[] w = new double[C.c]; for (int j = 0; j < C.c; j++) w[j] = C.re[i + j * C.r]; cs.add(new org.hipparchus.optim.linear.LinearConstraint(w, i < me ? org.hipparchus.optim.linear.Relationship.EQ : org.hipparchus.optim.linear.Relationship.LEQ, b[i])); }
            for (int j = 0; j < p.length; j++) for (int s = 0; s < 2; s++) { double[] v = s == 0 ? lo : hi; if (v.length > j && Math.abs(v[j]) < 1e30) { double[] w = new double[p.length]; w[j] = 1; cs.add(new org.hipparchus.optim.linear.LinearConstraint(w, s == 0 ? org.hipparchus.optim.linear.Relationship.GEQ : org.hipparchus.optim.linear.Relationship.LEQ, v[j])); } }
            try { var s = new org.hipparchus.optim.linear.SimplexSolver().optimize(new org.hipparchus.optim.MaxIter(1000000), f, new org.hipparchus.optim.linear.LinearConstraintSet(cs), org.hipparchus.optim.nonlinear.scalar.GoalType.MINIMIZE, new org.hipparchus.optim.linear.NonNegativeConstraint(false)); double[] x = s.getPoint(); return r(Num.col(x), n < 2 ? Num.EMPTY() : prices(p, C, b, lo, hi, me, x), n(s.getValue())); } catch (org.hipparchus.exception.MathRuntimeException x) { throw new SciError("linpro: " + x.getMessage()); }
        });
    }
    /** The multipliers of a linear programme at its solution: those of the bounds, then those of the rows; p + C'm + bounds = 0. */
    private static Num prices(double[] p, Num C, double[] b, double[] lo, double[] hi, int me, double[] x) {
        int n = p.length, m = C.r; java.util.ArrayList<Integer> rows = new java.util.ArrayList<>(), free = new java.util.ArrayList<>();
        for (int i = 0; i < m; i++) { double v = -b[i]; for (int j = 0; j < n; j++) v += C.re[i + j * m] * x[j]; if (i < me || Math.abs(v) < 1e-8 * (1 + Math.abs(b[i]))) rows.add(i); }
        for (int j = 0; j < n; j++) if (!(lo.length > j && x[j] <= lo[j] + 1e-9 || hi.length > j && x[j] >= hi[j] - 1e-9)) free.add(j);
        double[] l = new double[n + m]; int k = rows.size(), f = free.size();
        if (k > 0 && f > 0) { Num A = new Num(f, k), y = new Num(f, 1); for (int i = 0; i < f; i++) { y.re[i] = -p[free.get(i)]; for (int j = 0; j < k; j++) A.re[i + j * f] = C.re[rows.get(j) + free.get(i) * m]; } Num z = Ops.num(Engine.BUILT.get("lsq").body.call(null, new Val[]{A, y}, 1)[0]); for (int j = 0; j < k; j++) l[n + rows.get(j)] = z.re[j]; }
        for (int j = 0; j < n; j++) { double v = -p[j]; for (int i = 0; i < m; i++) v -= C.re[i + j * m] * l[n + i]; if (!free.contains(j)) l[j] = v; } return Num.col(l);
    }
    private static final double[] XK = {0.991455371120812639206854697526329, 0.949107912342758524526189684047851, 0.864864423359769072789712788640926, 0.741531185599394439863864773280788, 0.586087235467691130294144991693013, 0.405845151377397166906606412076961, 0.207784955007898467600689403773245, 0},
        WK = {0.022935322010529224963732008058970, 0.063092092629978553290700663189204, 0.104790010322250183839876322541518, 0.140653259715525918745189590510238, 0.169004726639267902826583426598550, 0.190350578064785409913256402421014, 0.204432940075298892414161999234649, 0.209482141084727828012999174891714}, WG = {0.129484966168869693270611432679082, 0.279705391489276667901467771423780, 0.381830050505118944950369775488975, 0.417959183673469387755102040816327};
    static double gk(java.util.function.DoubleUnaryOperator f, double a, double b, double ea, double er, int d, double[] err) {
        double c = (a + b) / 2, h = (b - a) / 2, k = 0, g = 0; for (int i = 0; i < 8; i++) { double v = i == 7 ? f.applyAsDouble(c) : f.applyAsDouble(c - h * XK[i]) + f.applyAsDouble(c + h * XK[i]); if (!Double.isFinite(v)) v = 0; k += WK[i] * v; if (i % 2 == 1) g += WG[i / 2] * v; } k *= h; g *= h; double q = Math.abs(k - g);
        if (d > 40 || q <= Math.max(ea, er * Math.abs(k)) || h == 0) { err[0] += q; return k; } return gk(f, a, c, ea / 2, er, d + 1, err) + gk(f, c, b, ea / 2, er, d + 1, err);
    }
}
