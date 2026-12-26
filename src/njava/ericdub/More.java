package njava.ericdub;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.ToDoubleFunction;

import org.hipparchus.distribution.continuous.ChiSquaredDistribution;
import org.hipparchus.distribution.continuous.FDistribution;
import org.hipparchus.distribution.continuous.NormalDistribution;
import org.hipparchus.distribution.continuous.TDistribution;
import org.hipparchus.special.Gamma;

import njava.Out;

/** The estimators and tests that ÉricDub adds to those of Grocer. They are reached through {@link EricDub}. */
final class More {
    private More() {}
    static final int SEED = 20261226;

    // ---- the sample of a regression, found by Grocer's own rules for names, bounds and missing values

    record Sample(double[] y, double[][] x, String yname, String[] names, String from, String to) {
        int n() { return y.length; }
        int k() { return x[0].length; }
        String span() { return from == null ? "" : from + " to " + to; }
        /** The column of the constant, or -1. */
        int constant() { for (int j = 0; j < k(); j++) { boolean c = x[0][j] != 0; for (int i = 1; c && i < n(); i++) c = x[i][j] == x[0][j]; if (c) return j; } return -1; }
        Sample without(int c) { if (c < 0) return this; double[][] z = new double[n()][k() - 1]; String[] m = new String[k() - 1]; for (int j = 0, l = 0; j < k(); j++) if (j != c) { for (int i = 0; i < n(); i++) z[i][l] = x[i][j]; m[l++] = names[j]; } return new Sample(y, z, yname, m, from, to); }
    }
    static Sample sample(Object y, Object... x) {
        x = EricDub.whole(x);
        Object[] a = new Object[x.length + 2]; a[0] = y; System.arraycopy(x, 0, a, 1, x.length); a[a.length - 1] = "noprint";
        Res r = EricDub.call("ols", a); String[] b = r.has("prests") && r.get("prests").java().equals(true) ? r.words("bounds") : new String[0];
        return new Sample(r.vec("y"), r.matrix("x"), r.text("namey"), r.words("namex"), b.length < 2 ? null : b[0], b.length < 2 ? null : b[b.length - 1]);
    }
    /** A single variable over the same dates. */
    static double[] column(Object v) { return sample(v, "const").y; }

    // ---- small matrix tools

    static double[][] inverse(double[][] a) {
        int n = a.length; double[][] m = new double[n][2 * n]; double[] d = new double[n];
        for (int i = 0; i < n; i++) { d[i] = a[i][i] > 0 ? Math.sqrt(a[i][i]) : 1; }
        for (int i = 0; i < n; i++) { for (int j = 0; j < n; j++) m[i][j] = a[i][j] / d[i] / d[j]; m[i][n + i] = 1; }
        for (int c = 0; c < n; c++) {
            int p = c; for (int i = c + 1; i < n; i++) if (Math.abs(m[i][c]) > Math.abs(m[p][c])) p = i;
            if (Math.abs(m[p][c]) < 1e-13) throw new IllegalArgumentException("the regressors are collinear");
            double[] t = m[p]; m[p] = m[c]; m[c] = t; double v = 1 / t[c]; for (int j = c; j < 2 * n; j++) t[j] *= v;
            for (int i = 0; i < n; i++) if (i != c && m[i][c] != 0) { double f = m[i][c]; for (int j = c; j < 2 * n; j++) m[i][j] -= f * t[j]; }
        }
        double[][] r = new double[n][n]; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) r[i][j] = m[i][n + j] / d[i] / d[j]; return r;
    }
    static double[][] mul(double[][] a, double[][] b) { double[][] r = new double[a.length][b[0].length]; for (int i = 0; i < a.length; i++) for (int k = 0; k < b.length; k++) { double v = a[i][k]; if (v != 0) for (int j = 0; j < r[i].length; j++) r[i][j] += v * b[k][j]; } return r; }
    static double[] mul(double[][] a, double[] b) { double[] r = new double[a.length]; for (int i = 0; i < r.length; i++) for (int j = 0; j < b.length; j++) r[i] += a[i][j] * b[j]; return r; }
    static double[][] cross(double[][] x) { int k = x[0].length; double[][] r = new double[k][k]; for (double[] v : x) for (int i = 0; i < k; i++) for (int j = i; j < k; j++) r[i][j] += v[i] * v[j]; for (int i = 0; i < k; i++) for (int j = 0; j < i; j++) r[i][j] = r[j][i]; return r; }
    static double[] cross(double[][] x, double[] y) { double[] r = new double[x[0].length]; for (int i = 0; i < y.length; i++) for (int j = 0; j < r.length; j++) r[j] += x[i][j] * y[i]; return r; }
    static double quad(double[] v, double[][] a) { double s = 0; for (int i = 0; i < v.length; i++) for (int j = 0; j < v.length; j++) s += v[i] * a[i][j] * v[j]; return s; }

    record Fit(double[] b, double[] e, double ssr, double[][] xx) {
        double s2() { return ssr / (e.length - b.length); }
        double[][] cov() { double[][] c = new double[b.length][b.length]; for (int i = 0; i < b.length; i++) for (int j = 0; j < b.length; j++) c[i][j] = xx[i][j] * s2(); return c; }
    }
    static Fit fit(double[] y, double[][] x) {
        double[][] i = inverse(cross(x)); double[] b = mul(i, cross(x, y)), e = new double[y.length]; double s = 0;
        for (int t = 0; t < e.length; t++) { double f = 0; for (int j = 0; j < b.length; j++) f += x[t][j] * b[j]; e[t] = y[t] - f; s += e[t] * e[t]; }
        return new Fit(b, e, s, i);
    }
    /** Sum of squares of the residuals from moments only: y'y - g'b, solved without an inverse. */
    private static double[] ldl(double[][] a, double[] g, double[] w) { // overwrites a and g; w receives the diagonal; gives the solution
        int n = g.length;
        for (int j = 0; j < n; j++) {
            double d = a[j][j]; for (int k = 0; k < j; k++) d -= a[j][k] * a[j][k] * w[k]; w[j] = d;
            for (int i = j + 1; i < n; i++) { double s = a[i][j]; for (int k = 0; k < j; k++) s -= a[i][k] * a[j][k] * w[k]; a[i][j] = s / d; }
        }
        for (int i = 0; i < n; i++) for (int k = 0; k < i; k++) g[i] -= a[i][k] * g[k];
        return g;
    }
    static double ptail(double t, double df) { return Double.isNaN(t) ? Double.NaN : 2 * (1 - new TDistribution(df).cumulativeProbability(Math.abs(t))); }
    static double pnorm(double z) { return Double.isNaN(z) ? Double.NaN : 2 * (1 - new NormalDistribution().cumulativeProbability(Math.abs(z))); }
    static double pchi(double c, double df) { return 1 - new ChiSquaredDistribution(df).cumulativeProbability(Math.max(0, c)); }
    static double pf(double f, double a, double b) { return 1 - new FDistribution(a, b).cumulativeProbability(Math.max(0, f)); }
    static double[] sorted(double[] a) { double[] b = a.clone(); Arrays.sort(b); return b; }
    static double quantile(double[] sorted, double p) { double h = p * (sorted.length - 1); int i = (int) h; return i + 1 >= sorted.length ? sorted[sorted.length - 1] : sorted[i] + (h - i) * (sorted[i + 1] - sorted[i]); }
    /** The share of the draws above the value. */
    static double above(double[] sorted, double v) { int i = Arrays.binarySearch(sorted, v); if (i < 0) i = -i - 1; return (sorted.length - i) / (double) sorted.length; }

    // ---- results and reports

    static Res results(Map<String, Object> m) {
        Object[] a = new Object[m.size() + 1]; String[] n = new String[a.length]; n[0] = "results"; int i = 1;
        for (var e : m.entrySet()) { n[i] = e.getKey(); a[i++] = e.getValue() instanceof Res r ? r.get() : e.getValue(); } a[0] = n; return EricDub.call("tlist", a);
    }
    static Map<String, Object> start(String method, Sample s) { Map<String, Object> m = new LinkedHashMap<>(); m.put("meth", method); if (s != null) { m.put("namey", s.yname); m.put("namex", s.names); m.put("nobs", s.n()); } return m; }
    static final class Report {
        private final StringBuilder b = new StringBuilder();
        Report(String title) { b.append(Out.title(title)).append('\n'); }
        Report kv(String k, Object v) { if (!"".equals(v)) b.append(Out.kv(k, v instanceof Double d ? Out.f(d, 4) : String.valueOf(v))).append('\n'); return this; }
        Report section(String t) { b.append(Out.section(t)).append('\n'); return this; }
        Report table(String[] h, List<String[]> rows) { boolean[] r = new boolean[h.length]; Arrays.fill(r, true); r[0] = false; b.append(Out.table(h, rows.toArray(new String[0][]), r, 1)).append('\n'); return this; }
        Report say(String t) { b.append(Out.reading(t)).append('\n'); return this; }
        Report line(String t) { b.append(t).append('\n'); return this; }
        void print() { EricDub.print(Out.fit(b.toString().stripTrailing() + "\n" + Out.end())); }
    }
    static String f(double v) { return Double.isNaN(v) ? "." : Out.f(v, 4); }
    static List<String[]> coefs(String[] n, double[] b, double[] se, double df) { List<String[]> r = new ArrayList<>(); for (int i = 0; i < b.length; i++) { double t = b[i] / se[i], p = df > 0 ? ptail(t, df) : pnorm(t); r.add(new String[]{n[i], f(b[i]), f(se[i]), Out.f(t, 3), Out.f(p, 3), Out.stars(p).strip()}); } return r; }
    static final String[] COEF = {"", "Coef.", "Std.Err.", "t-ratio", "Prob.", ""};
    static double[] se(double[][] v) { double[] s = new double[v.length]; for (int i = 0; i < s.length; i++) s[i] = Math.sqrt(v[i][i]); return s; }
    private static void put(Map<String, Object> m, double[] b, double[][] v, double df) { double[] s = se(v), t = new double[b.length], p = new double[b.length]; for (int i = 0; i < b.length; i++) { t[i] = b[i] / s[i]; p[i] = df > 0 ? ptail(t[i], df) : pnorm(t[i]); } m.put("beta", b); m.put("se", s); m.put("tstat", t); m.put("pvalue", p); m.put("vcovar", v); }

    // ---- standard errors that stay right when the variance is not constant

    static Res olsRobust(String type, Object y, Object... x) {
        Sample s = sample(y, x); Fit r = fit(s.y, s.x); int n = s.n(), k = s.k(); String t = type.strip(); double[][] m = new double[k][k]; double df = n - k; String how;
        if (t.toUpperCase().matches("HC[0-4]")) {
            int h = t.charAt(2) - '0'; double[] w = new double[n];
            for (int i = 0; i < n; i++) { double l = quad(s.x[i], r.xx); double e2 = r.e[i] * r.e[i]; w[i] = switch (h) { case 0 -> e2; case 1 -> e2 * n / (n - k); case 2 -> e2 / (1 - l); case 3 -> e2 / ((1 - l) * (1 - l)); default -> e2 / Math.pow(1 - l, Math.min(4, n * l / k)); }; }
            for (int i = 0; i < n; i++) for (int a = 0; a < k; a++) for (int b = 0; b < k; b++) m[a][b] += w[i] * s.x[i][a] * s.x[i][b]; how = t.toUpperCase();
        } else if (t.startsWith("cluster=")) {
            double[] g = column(t.substring(8).strip()); if (g.length != n) throw new IllegalArgumentException("the variable of the clusters has " + g.length + " values and the regression " + n);
            Map<Double, double[]> sum = new LinkedHashMap<>(); for (int i = 0; i < n; i++) { double[] u = sum.computeIfAbsent(g[i], z -> new double[k]); for (int a = 0; a < k; a++) u[a] += s.x[i][a] * r.e[i]; }
            int G = sum.size(); if (G < 2) throw new IllegalArgumentException("at least 2 clusters are needed"); double c = G / (G - 1.0) * (n - 1.0) / (n - k);
            for (double[] u : sum.values()) for (int a = 0; a < k; a++) for (int b = 0; b < k; b++) m[a][b] += c * u[a] * u[b]; df = G - 1; how = "clustered by " + t.substring(8).strip() + ", " + G + " clusters";
        } else throw new IllegalArgumentException("the first argument is HC0, HC1, HC2, HC3, HC4 or cluster=name");
        double[][] v = mul(mul(r.xx, m), r.xx); double[] s0 = se(r.cov()), s1 = se(v); List<String[]> rows = new ArrayList<>(); double d = df;
        for (int i = 0; i < k; i++) { double z = r.b[i] / s1[i]; rows.add(new String[]{s.names[i], f(r.b[i]), f(s0[i]), f(s1[i]), Out.f(z, 3), Out.f(ptail(z, d), 3), Out.stars(ptail(z, d)).strip()}); }
        new Report("OLS with robust standard errors").kv("Dependent", s.yname).kv("Sample", s.span()).kv("Observations", n).kv("Std. errors", how).table(new String[]{"", "Coef.", "OLS s.e.", "Robust", "t-ratio", "Prob.", ""}, rows).print();
        Map<String, Object> o = start("ols, " + how, s); put(o, r.b, v, d); o.put("se_ols", s0); o.put("resid", r.e); return results(o);
    }

    static Res wildBootstrap(String coef, int draws, Object y, Object... x) {
        Sample s = sample(y, x); int c = Arrays.asList(s.names).indexOf(coef); if (c < 0) throw new IllegalArgumentException("there is no regressor called " + coef + "; there are: " + String.join(", ", s.names));
        double t0 = tHc(s.y, s.x, c); Sample z = s.without(c); Fit r = z.k() == 0 ? new Fit(new double[0], s.y, 0, null) : fit(s.y, z.x); Random g = new Random(SEED); int over = 0; double[] ys = new double[s.n()], ts = new double[draws];
        double[][] xx = inverse(cross(s.x)); double[] h = new double[s.n()]; for (int i = 0; i < h.length; i++) h[i] = quad(s.x[i], xx);
        for (int d = 0; d < draws; d++) { for (int i = 0; i < ys.length; i++) ys[i] = s.y[i] - r.e[i] + (g.nextBoolean() ? r.e[i] : -r.e[i]); ts[d] = tHc(ys, s.x, c, xx); if (Math.abs(ts[d]) >= Math.abs(t0)) over++; }
        double p = (over + 1.0) / (draws + 1), pa = ptail(t0, s.n() - s.k()); double[] q = sorted(ts);
        new Report("Wild bootstrap of a t test").kv("Dependent", s.yname).kv("Null hypothesis", "the coefficient of " + coef + " is 0").kv("Observations", s.n()).kv("Draws", draws).section("Test")
            .kv("t (HC1)", t0).kv("p, Student", pa).kv("p, bootstrap", p).kv("2.5% and 97.5%", f(quantile(q, .025)) + "  " + f(quantile(q, .975))).say(p < .05 ? "The coefficient differs from zero at the 5% level." : "The coefficient does not differ from zero at the 5% level.").print();
        Map<String, Object> m = start("wild bootstrap", s); m.put("tstat", t0); m.put("pvalue", pa); m.put("pboot", p); m.put("draws", ts); return results(m);
    }
    private static double tHc(double[] y, double[][] x, int c) { return tHc(y, x, c, inverse(cross(x))); }
    private static double tHc(double[] y, double[][] x, int c, double[][] xx) {
        int n = y.length, k = xx.length; double[] b = mul(xx, cross(x, y)); double v = 0; for (int i = 0; i < n; i++) { double e = y[i], a = 0; for (int j = 0; j < k; j++) { e -= x[i][j] * b[j]; a += xx[c][j] * x[i][j]; } v += a * a * e * e; } return b[c] / Math.sqrt(v * n / (n - k));
    }

    // ---- cointegration in one equation

    static Res ardl(int p, int q, int kase, Object y, Object... x) {
        if (kase < 1 || kase > 5) throw new IllegalArgumentException("the case is 1 (no constant), 2 (constant in the relation), 3 (free constant), 4 (trend in the relation) or 5 (free trend)");
        if (p < 1 || q < 0) throw new IllegalArgumentException("the ARDL needs at least 1 lag of the dependent variable"); Sample s = sample(y, x); int n = s.n(), k = s.k(); if (s.constant() >= 0) throw new IllegalArgumentException("leave out const: the case chooses the constant and the trend");
        int L = Math.max(p, q), bp = 0; int[] bq = null; double best = Double.POSITIVE_INFINITY; List<int[]> all = new ArrayList<>(); grid(all, new int[k], 0, q);
        for (int i = 1; i <= p; i++) for (int[] j : all) { double[][] z = uecm(s, i, j, kase, L); if (n - L <= z[0].length + 2) continue; Fit f = fit(dy(s, L), z); double a = (n - L) * Math.log(f.ssr / (n - L)) + 2 * z[0].length; if (a < best - 1e-10) { best = a; bp = i; bq = j; } }
        if (bq == null) throw new IllegalArgumentException("too many lags for " + n + " observations");
        Map<String, Object> m = bounds(s, bp, bq, kase, Math.max(bp, Arrays.stream(bq).max().orElse(0))); return results(m);
    }
    private static void grid(List<int[]> o, int[] a, int i, int q) { if (i == a.length) { o.add(a.clone()); if (o.size() > 20000) throw new IllegalArgumentException("too many combinations of lags; choose a smaller number of lags"); return; } for (a[i] = 0; a[i] <= q; a[i]++) grid(o, a, i + 1, q); a[i] = 0; }
    private static double[] dy(Sample s, int L) { double[] d = new double[s.n() - L]; for (int t = L; t < s.n(); t++) d[t - L] = s.y[t] - s.y[t - 1]; return d; }
    /** Columns: tested terms first (y-1, x-1 and the restricted constant or trend), then the free constant and trend, then differences. An x with no lag enters by its current value. */
    private static double[][] uecm(Sample s, int p, int[] q, int kase, int L) {
        int k = s.k(), c = 1 + k + (kase == 1 ? 0 : kase <= 3 ? 1 : 2) + p - 1; for (int v : q) c += v; double[][] z = new double[s.n() - L][c];
        for (int t = L; t < s.n(); t++) { double[] r = z[t - L]; int j = 0; r[j++] = s.y[t - 1]; for (int i = 0; i < k; i++) r[j++] = s.x[q[i] == 0 ? t : t - 1][i];
            if (kase == 2 || kase == 3) r[j++] = 1; else if (kase >= 4) { r[j++] = t + 1; r[j++] = 1; }
            for (int i = 1; i < p; i++) r[j++] = s.y[t - i] - s.y[t - i - 1]; for (int i = 0; i < k; i++) for (int l = 0; l < q[i]; l++) r[j++] = s.x[t - l][i] - s.x[t - l - 1][i]; }
        return z;
    }
    private static Map<String, Object> bounds(Sample s, int p, int[] q, int kase, int L) {
        int k = s.k(), n = s.n() - L; double[][] z = uecm(s, p, q, kase, L); Fit f = fit(dy(s, L), z); List<String> nm = new ArrayList<>(); nm.add(s.yname + "(-1)"); for (int i = 0; i < k; i++) nm.add(s.names[i] + (q[i] == 0 ? "" : "(-1)"));
        if (kase == 2 || kase == 3) nm.add("constant"); else if (kase >= 4) { nm.add("trend"); nm.add("constant"); } for (int i = 1; i < p; i++) nm.add("d " + s.yname + "(-" + i + ")"); for (int i = 0; i < k; i++) for (int l = 0; l < q[i]; l++) nm.add("d " + s.names[i] + (l == 0 ? "" : "(-" + l + ")"));
        int g = 1 + k + (kase == 2 || kase == 4 ? 1 : 0); double[][] v = f.cov(), sub = new double[g][g]; double[] b = Arrays.copyOf(f.b, g); for (int i = 0; i < g; i++) for (int j = 0; j < g; j++) sub[i][j] = v[i][j];
        double F = quad(b, inverse(sub)) / g, t = f.b[0] / Math.sqrt(v[0][0]); double[][] d0 = nullBounds(n, k, kase, false), d1 = nullBounds(n, k, kase, true);
        double lo = above(d0[0], F), hi = above(d1[0], F); boolean tt = kase == 1 || kase == 3 || kase == 5; String[] lr = new String[g - 1]; double[] lb = new double[g - 1], ls = new double[g - 1];
        for (int i = 1; i < g; i++) { lr[i - 1] = i <= k ? s.names[i - 1] : kase == 2 ? "constant" : "trend"; lb[i - 1] = -f.b[i] / f.b[0]; double a = -1 / f.b[0], c = f.b[i] / (f.b[0] * f.b[0]); ls[i - 1] = Math.sqrt(a * a * v[i][i] + c * c * v[0][0] + 2 * a * c * v[0][i]); }
        String order = p + "," + Arrays.toString(q).replaceAll("[\\[\\] ]", ""); Report r = new Report("ARDL bounds test for a long-run relation").kv("Dependent", s.yname).kv("Model", "ARDL(" + order + "), chosen by the AIC").kv("Observations", n).kv("Case", kase + ", " + new String[]{"no constant", "constant in the relation", "free constant", "trend in the relation", "free constant and trend"}[kase - 1]);
        r.section("Error correction form").table(COEF, coefs(nm.toArray(new String[0]), f.b, se(v), n - f.b.length)).section("Long-run relation").table(COEF, coefs(lr, lb, ls, n - f.b.length)).section("Test: no relation in levels"); List<String[]> rows = new ArrayList<>();
        double[][] cv = new double[3][tt ? 4 : 2]; double[] lev = {.10, .05, .01}; for (int i = 0; i < 3; i++) { cv[i][0] = quantile(d0[0], 1 - lev[i]); cv[i][1] = quantile(d1[0], 1 - lev[i]); if (tt) { cv[i][2] = quantile(d0[1], lev[i]); cv[i][3] = quantile(d1[1], lev[i]); } }
        for (int i = 0; i < 3; i++) { String[] o = new String[tt ? 5 : 3]; o[0] = (int) Math.round(100 * lev[i]) + "%"; for (int j = 0; j < o.length - 1; j++) o[j + 1] = Out.f(cv[i][j], 2); rows.add(o); }
        String[] h = tt ? new String[]{"level", "F, I(0)", "F, I(1)", "t, I(0)", "t, I(1)"} : new String[]{"level", "F, I(0)", "F, I(1)"}; r.kv("F statistic", F).kv("p between", f(lo) + " and " + f(hi)); if (tt) r.kv("t statistic", t);
        r.table(h, rows).say(hi < .05 ? "F is above the upper bound at 5%: there is a long-run relation." : lo > .05 ? "F is below the lower bound at 5%: no sign of a long-run relation." : "F lies between the bounds at 5%: the answer depends on the order of integration of the regressors.").line("Bounds simulated for " + n + " observations and " + k + " regressor" + (k > 1 ? "s" : "") + " (20,000 draws).").print();
        Map<String, Object> m = start("ardl bounds", s); m.put("order", order); m.put("f", F); m.put("pvalue_i0", lo); m.put("pvalue_i1", hi); m.put("t", t); m.put("critical", cv); m.put("longrun_names", lr); m.put("longrun", lb); m.put("longrun_se", ls); m.put("namecoef", nm.toArray(new String[0])); put(m, f.b, v, n - f.b.length); m.put("resid", f.e); return m;
    }
    /** Sorted draws of the F and t statistics when y is a random walk with no link to the regressors. */
    static double[][] nullBounds(int n, int k, int kase, boolean unit) {
        int R = 20000, det = kase == 1 ? 0 : kase <= 3 ? 1 : 2, tested = 1 + k + (kase == 2 || kase == 4 ? 1 : 0), c = 1 + k + det; double[] F = new double[R], T = new double[R]; Random[] seeds = new Random[R]; for (int i = 0; i < R; i++) seeds[i] = null;
        java.util.stream.IntStream.range(0, R).parallel().forEach(r -> {
            java.util.SplittableRandom g = new java.util.SplittableRandom(SEED * 31L + r * 7919L + k * 13L); double[] w = new double[k], z = new double[c]; double y = 0; double[][] a = new double[c][c]; double[] h = new double[c]; double yy = 0; // order: free terms first, tested last, y-1 the very last
            for (int t = 0; t < n; t++) {
                int j = 0; if (kase == 3) z[j++] = 1; else if (kase == 4) z[j++] = 1; else if (kase == 5) { z[j++] = 1; z[j++] = (t + 1.0) / n; } if (kase == 2) z[j++] = 1; else if (kase == 4) z[j++] = (t + 1.0) / n; for (int i = 0; i < k; i++) z[j++] = w[i]; z[j] = y;
                double e = g.nextGaussian(); for (int u = 0; u < c; u++) { h[u] += z[u] * e; for (int v = 0; v <= u; v++) a[u][v] += z[u] * z[v]; } yy += e * e; y += e; for (int i = 0; i < k; i++) w[i] = (unit ? w[i] : 0) + g.nextGaussian();
            }
            double[] d = new double[c]; ldl(a, h, d); double all = yy, s = 0; for (int u = 0; u < c; u++) { double v = h[u] * h[u] / d[u]; all -= v; if (u >= c - tested) s += v; }
            double s2 = all / (n - c); F[r] = s / tested / s2; T[r] = h[c - 1] / Math.sqrt(d[c - 1] * s2); });
        return new double[][]{sorted(F), sorted(T)};
    }

    /** Long-run covariance with Bartlett weights: the whole one and the one-sided one (current and future of the second index). */
    static double[][][] longRun(double[][] u, int bw) {
        int n = u.length, k = u[0].length; double[][] o = new double[k][k], l = new double[k][k], g0 = new double[k][k];
        for (int h = 0; h <= bw; h++) { double w = 1 - h / (bw + 1.0); for (int i = 0; i < k; i++) for (int j = 0; j < k; j++) { double s = 0; for (int t = h; t < n; t++) s += u[t - h][i] * u[t][j]; s /= n; if (h == 0) g0[i][j] = s; l[i][j] += w * s; o[i][j] += w * s; if (h > 0) o[j][i] += w * s; } }
        return new double[][][]{o, l, g0};
    }
    static int bandwidth(int n) { return (int) Math.floor(4 * Math.pow(n / 100.0, 2 / 9.0)); }

    static Res cointreg(String kind, int a, int b, Object y, Object... x) {
        Sample s = sample(y, x); int n = s.n(), k = s.k(); List<Integer> st = new ArrayList<>(), de = new ArrayList<>(); // deterministic terms: constant or exact trend
        for (int j = 0; j < k; j++) { boolean lin = true; for (int i = 2; lin && i < n; i++) lin = Math.abs(s.x[i][j] - 2 * s.x[i - 1][j] + s.x[i - 2][j]) < 1e-9 * (1 + Math.abs(s.x[i][j])); (lin ? de : st).add(j); }
        int m = st.size(); if (m == 0) throw new IllegalArgumentException("no regressor changes over time"); Fit f = fit(s.y, s.x); double[] beta; double[][] v; int used, bw; double lrv; String more;
        if (kind.equals("dols")) {
            int lead = a, lag = b; used = n - 1 - lead - lag; if (used <= k + m * (lead + lag + 1) + 1) throw new IllegalArgumentException("too many leads and lags for " + n + " observations"); double[][] z = new double[used][k + m * (lead + lag + 1)]; double[] w = new double[used];
            for (int i = 0; i < used; i++) { int t = i + lag + 1; w[i] = s.y[t]; System.arraycopy(s.x[t], 0, z[i], 0, k); int c = k; for (int j : st) for (int l = -lag; l <= lead; l++) z[i][c++] = s.x[t + l][j] - s.x[t + l - 1][j]; }
            Fit d = fit(w, z); beta = Arrays.copyOf(d.b, k); bw = bandwidth(used); double[][] e = new double[used][1]; for (int i = 0; i < used; i++) e[i][0] = d.e[i]; lrv = longRun(e, bw)[0][0][0] * used / (used - z[0].length); v = new double[k][k]; for (int i = 0; i < k; i++) for (int j = 0; j < k; j++) v[i][j] = lrv * d.xx[i][j]; more = lead + " leads and " + lag + " lags";
        } else {
            used = n - 1; bw = a >= 0 ? a : bandwidth(used); double[][] u = new double[used][m + 1]; double[][] dt = new double[n][de.size()]; for (int i = 0; i < n; i++) for (int j = 0; j < de.size(); j++) dt[i][j] = s.x[i][de.get(j)];
            for (int c = 0; c < m; c++) { double[] w = new double[n]; for (int i = 0; i < n; i++) w[i] = s.x[i][st.get(c)]; if (!de.isEmpty()) w = fit(w, dt).e; for (int i = 0; i < used; i++) u[i][c + 1] = w[i + 1] - w[i]; } for (int i = 0; i < used; i++) u[i][0] = f.e[i + 1];
            double[][][] lr = longRun(u, bw); double[][] o = lr[0], l = lr[1], g0 = lr[2], o22 = new double[m][m]; double[] o21 = new double[m]; for (int i = 0; i < m; i++) { o21[i] = o[i + 1][0]; for (int j = 0; j < m; j++) o22[i][j] = o[i + 1][j + 1]; } double[] g = mul(inverse(o22), o21); double w12 = o[0][0]; for (int i = 0; i < m; i++) w12 -= o21[i] * g[i];
            double[] ys = new double[used]; double[][] xs = new double[used][]; for (int i = 0; i < used; i++) { ys[i] = s.y[i + 1]; for (int c = 0; c < m; c++) ys[i] -= g[c] * u[i][c + 1]; xs[i] = s.x[i + 1].clone(); }
            if (kind.equals("fmols")) { double[] bias = new double[k]; for (int c = 0; c < m; c++) { double t = l[c + 1][0]; for (int j = 0; j < m; j++) t -= l[c + 1][j + 1] * g[j]; bias[st.get(c)] = used * t; } double[][] i = inverse(cross(xs)); double[] h = cross(xs, ys); for (int j = 0; j < k; j++) h[j] -= bias[j]; beta = mul(i, h); v = i; }
            else { double[][] l2 = new double[m + 1][m]; for (int i = 0; i <= m; i++) for (int j = 0; j < m; j++) l2[i][j] = l[j + 1][i]; double[][] c = mul(inverse(g0), l2); for (int i = 0; i < used; i++) for (int j = 0; j < m; j++) { double t = 0; for (int h = 0; h <= m; h++) t += c[h][j] * u[i][h]; xs[i][st.get(j)] -= t; ys[i] -= f.b[st.get(j)] * t; } v = inverse(cross(xs)); beta = mul(v, cross(xs, ys)); }
            lrv = w12 * used / (used - k); v = v.clone(); for (int i = 0; i < k; i++) { v[i] = v[i].clone(); for (int j = 0; j < k; j++) v[i][j] *= lrv; } more = null;
        }
        double[] e = new double[n]; for (int i = 0; i < n; i++) { e[i] = s.y[i]; for (int j = 0; j < k; j++) e[i] -= s.x[i][j] * beta[j]; }
        Report r = new Report("Long-run relation, " + switch (kind) { case "dols" -> "dynamic OLS"; case "fmols" -> "fully modified OLS"; default -> "canonical cointegrating regression"; }).kv("Dependent", s.yname).kv("Sample", s.span()).kv("Observations", used); if (more != null) r.kv("Differences", more); r.kv("Bandwidth", bw + " (Bartlett weights)").kv("Long-run s.e.", Math.sqrt(lrv)).table(COEF, coefs(s.names, beta, se(v), 0)).print();
        Map<String, Object> o = start(kind, s); put(o, beta, v, 0); o.put("resid", e); o.put("beta_ols", f.b); o.put("lrvar", lrv); o.put("bandwidth", bw); return results(o);
    }

    static Res todaYamamoto(int p, int dmax, Object... names) {
        names = EricDub.whole(names); int g = names.length; if (g < 2) throw new IllegalArgumentException("give at least two variables"); Sample s = sample(names[0], Arrays.copyOfRange(names, 1, g)); if (s.k() != g - 1) throw new IllegalArgumentException("each argument must be one variable, without const"); int n = s.n(), L = p + dmax, T = n - L; if (T <= 1 + g * L) throw new IllegalArgumentException("too many lags for " + n + " observations"); double[][] w = new double[n][g]; for (int i = 0; i < n; i++) { w[i][0] = s.y[i]; System.arraycopy(s.x[i], 0, w[i], 1, g - 1); }
        String[] nm = new String[g]; nm[0] = s.yname; System.arraycopy(s.names, 0, nm, 1, g - 1); double[][] z = new double[T][1 + g * L]; for (int t = L; t < n; t++) { z[t - L][0] = 1; for (int l = 1; l <= L; l++) for (int j = 0; j < g; j++) z[t - L][1 + (l - 1) * g + j] = w[t - l][j]; }
        double[][] W = new double[g][g], P = new double[g][g]; List<String[]> rows = new ArrayList<>();
        for (int e = 0; e < g; e++) { double[] y = new double[T]; for (int t = 0; t < T; t++) y[t] = w[t + L][e]; Fit f = fit(y, z); double[][] v = f.cov(); for (int c = 0; c < g; c++) if (c != e) { double[] b = new double[p]; double[][] q = new double[p][p]; for (int i = 0; i < p; i++) { b[i] = f.b[1 + i * g + c]; for (int j = 0; j < p; j++) q[i][j] = v[1 + i * g + c][1 + j * g + c]; } W[c][e] = quad(b, inverse(q)); P[c][e] = pchi(W[c][e], p); rows.add(new String[]{nm[c] + " -> " + nm[e], Out.f(W[c][e], 3), "" + p, Out.f(P[c][e], 3), Out.stars(P[c][e]).strip()}); } }
        new Report("Causality in levels, Toda and Yamamoto").kv("VAR", p + " lags tested, " + dmax + " added for the unit roots").kv("Observations", T).table(new String[]{"direction", "Wald", "df", "Prob.", ""}, rows).say("A small probability means that the past of the first variable helps to predict the second.").print();
        Map<String, Object> m = start("toda-yamamoto", null); m.put("names", nm); m.put("wald", W); m.put("pvalue", P); m.put("nobs", T); return results(m);
    }

    // ---- breaks and regimes

    static Res zivotAndrews(String model, int lags, Object y) {
        String mo = model.toLowerCase(); if (!List.of("level", "trend", "both").contains(mo)) throw new IllegalArgumentException("the break is in the level, in the trend or both"); Sample s = sample(y, "const"); double[] w = s.y; int n = w.length; if (n < 20 + 2 * Math.max(0, lags)) throw new IllegalArgumentException("the series is too short");
        int L = lags; if (L < 0) { int max = (int) Math.floor(12 * Math.pow(n / 100.0, .25)); double best = Double.POSITIVE_INFINITY; L = 0; for (int l = 0; l <= max; l++) { int T = n - 1 - max; double[] d = new double[T]; double[][] z = new double[T][3 + l]; for (int t = max + 1; t < n; t++) { double[] r = z[t - max - 1]; d[t - max - 1] = w[t] - w[t - 1]; r[0] = 1; r[1] = t; r[2] = w[t - 1]; for (int j = 1; j <= l; j++) r[2 + j] = w[t - j] - w[t - j - 1]; } double a = T * Math.log(fit(d, z).ssr / T) + 2 * (3 + l); if (a < best) { best = a; L = l; } } }
        int a = (int) (.15 * n), b = n - a; double min = Double.POSITIVE_INFINITY; int at = 0; double[] path = new double[b - a]; for (int c = a; c < b; c++) { double t = zaStat(w, c, mo, L); path[c - a] = t; if (t < min) { min = t; at = c; } }
        int R = 4000; double[] q = new double[R]; int kk = at; java.util.stream.IntStream.range(0, R).parallel().forEach(r -> { java.util.SplittableRandom g = new java.util.SplittableRandom(SEED + 104729L * r); double[] v = new double[n]; for (int t = 1; t < n; t++) v[t] = v[t - 1] + g.nextGaussian(); q[r] = zaFast(v, a, b, mo); });
        double[] o = sorted(q); double p = 1 - above(o, min); double[] cv = {quantile(o, .01), quantile(o, .05), quantile(o, .10)}; String when = s.from == null ? "observation " + (at + 1) : date(s, at);
        new Report("Unit root test with one break, Zivot and Andrews").kv("Series", s.yname).kv("Sample", s.span()).kv("Observations", n).kv("Break in", mo.equals("both") ? "level and trend" : "the " + mo).kv("Lags", L).section("Test").kv("Smallest t", min).kv("Prob.", p).kv("Break starts at", when).kv("Critical values", "1% " + Out.f(cv[0], 2) + "   5% " + Out.f(cv[1], 2) + "   10% " + Out.f(cv[2], 2))
            .say(p < .05 ? "The unit root is rejected at 5%: the series is stationary around a line with one break." : "The unit root is not rejected at 5%, even with one break.").line("Critical values simulated for " + n + " observations (4,000 draws).").print();
        Map<String, Object> m = start("zivot-andrews", null); m.put("namey", s.yname); m.put("nobs", n); m.put("tstat", min); m.put("pvalue", p); m.put("lags", L); m.put("break", kk + 1); m.put("break_date", when); m.put("critical", cv); m.put("path", path); return results(m);
    }
    static String date(Sample s, int i) { return EricDub.call("num2date", EricDub.eval("date2num('" + s.from + "')+" + i), EricDub.eval("date2fq('" + s.from + "')")).words()[0].strip(); }
    /** The break is in the observations with index c and later. */
    private static double zaStat(double[] w, int c, String mo, int L) {
        int n = w.length, T = n - 1 - L, k = (mo.equals("both") ? 5 : 4) + L; double[] d = new double[T]; double[][] z = new double[T][k];
        for (int t = L + 1; t < n; t++) { double[] r = z[t - L - 1]; int j = 0; d[t - L - 1] = w[t] - w[t - 1]; r[j++] = w[t - 1]; r[j++] = 1; r[j++] = t; if (!mo.equals("trend")) r[j++] = t >= c ? 1 : 0; if (!mo.equals("level")) r[j++] = t >= c ? t - c + 1 : 0; for (int l = 1; l <= L; l++) r[j++] = w[t - l] - w[t - l - 1]; } Fit f = fit(d, z); return f.b[0] / Math.sqrt(f.xx[0][0] * f.s2());
    }
    private static double zaFast(double[] w, int a, int b, String mo) { // the same with no lags, from running sums
        int n = w.length, k = mo.equals("both") ? 5 : 4; double[] sy = new double[n + 1], syt = new double[n + 1], sd = new double[n + 1], sdt = new double[n + 1]; double yy = 0, dd = 0, dy = 0;
        for (int t = n - 1; t >= 1; t--) { double y = w[t - 1], d = w[t] - y; sy[t] = sy[t + 1] + y; syt[t] = syt[t + 1] + y * t; sd[t] = sd[t + 1] + d; sdt[t] = sdt[t + 1] + d * t; yy += y * y; dd += d * d; dy += d * y; }
        double N = n - 1, S1 = N * n / 2, S2 = N * n * (2 * N + 1) / 6, best = Double.POSITIVE_INFINITY; double[][] m = new double[k][k]; double[] h = new double[k], g = new double[k];
        for (int c = a; c < b; c++) { double r = n - c, u1 = r * (r + 1) / 2, u2 = r * (r + 1) * (2 * r + 1) / 6; int j = 0; m[0][0] = N; m[1][0] = S1; m[1][1] = S2; h[0] = sd[1]; h[1] = sdt[1]; j = 2; boolean lv = !mo.equals("trend"), tr = !mo.equals("level"); double tu = u1 + r * (c - 1);
            if (lv) { m[j][0] = r; m[j][1] = tu; m[j][j] = r; h[j] = sd[c]; j++; } if (tr) { m[j][0] = u1; m[j][1] = u2 + u1 * (c - 1); if (lv) m[j][2] = u1; m[j][j] = u2; h[j] = sdt[c] - (c - 1) * sd[c]; j++; }
            m[j][0] = sy[1]; m[j][1] = syt[1]; int i = 2; if (lv) m[j][i++] = sy[c]; if (tr) m[j][i++] = syt[c] - (c - 1) * sy[c]; m[j][j] = yy; h[j] = dy;
            ldl(m, h, g); double s = dd; for (int l = 0; l < k; l++) s -= h[l] * h[l] / g[l]; best = Math.min(best, h[k - 1] / Math.sqrt(g[k - 1] * s / (N - k))); }
        return best;
    }

    static Res baiPerron(int max, double trim, Object y, Object... x) {
        Sample s = sample(y, x); int n = s.n(), k = s.k(), h = Math.max(k + 1, (int) Math.floor(trim * n)); int M = Math.min(max, n / h - 1); if (M < 1) throw new IllegalArgumentException("too few observations for one break with this trimming"); double[][] seg = new double[n][n];
        for (int i = 0; i + h <= n; i++) { double[][] a = new double[k][k]; double[] g = new double[k]; double yy = 0, w[] = new double[k]; for (int t = i; t < n; t++) { double[] v = s.x[t]; for (int p = 0; p < k; p++) { g[p] += v[p] * s.y[t]; for (int q = 0; q <= p; q++) a[p][q] += v[p] * v[q]; } yy += s.y[t] * s.y[t]; if (t - i + 1 >= h) { double[][] c = new double[k][]; for (int p = 0; p < k; p++) c[p] = a[p].clone(); double[] b = g.clone(); ldl(c, b, w); double r = yy; for (int p = 0; p < k; p++) if (w[p] > 1e-12 * Math.abs(a[p][p])) r -= b[p] * b[p] / w[p]; seg[i][t] = r; } } }
        double[][] D = new double[M + 1][n]; int[][] from = new int[M + 1][n]; for (double[] d : D) Arrays.fill(d, Double.POSITIVE_INFINITY); for (int t = h - 1; t < n; t++) D[0][t] = seg[0][t];
        for (int m = 1; m <= M; m++) for (int t = (m + 1) * h - 1; t < n; t++) for (int c = m * h; c <= t - h + 1; c++) { double v = D[m - 1][c - 1] + seg[c][t]; if (v < D[m][t]) { D[m][t] = v; from[m][t] = c; } }
        int[][] br = new int[M + 1][]; double[] ssr = new double[M + 1], bic = new double[M + 1], lwz = new double[M + 1], sup = new double[M + 1], ps = new double[M + 1]; double[] dist = supF(k, h / (double) n); int nb = 0, nl = 0, nt = 0; boolean go = true;
        for (int m = 0; m <= M; m++) { ssr[m] = D[m][n - 1]; br[m] = new int[m]; int t = n - 1; for (int j = m; j >= 1; j--) { br[m][j - 1] = from[j][t]; t = from[j][t] - 1; } int c = (m + 1) * k + m; bic[m] = Math.log(ssr[m] / n) + c * Math.log(n) / n; lwz[m] = Math.log(ssr[m] / (n - c)) + c * .299 * Math.pow(Math.log(n), 2.1) / n; if (bic[m] < bic[nb]) nb = m; if (lwz[m] < lwz[nl]) nl = m; }
        for (int m = 1; m <= M; m++) { // one more break in any of the segments found with m - 1 breaks
            double w = 0; int a = 0; for (int j = 0; j < m; j++) { int e = j < m - 1 ? br[m - 1][j] : n; for (int c = a + h; c <= e - h; c++) { double r1 = seg[a][c - 1] + seg[c][e - 1]; w = Math.max(w, (seg[a][e - 1] - r1) / (r1 / (e - a - 2 * k))); } a = e; } sup[m] = w; ps[m] = 1 - Math.pow(1 - above(dist, w), m); if (go && ps[m] < .05) nt = m; else go = false; }
        List<String[]> rows = new ArrayList<>(); for (int m = 0; m <= M; m++) rows.add(new String[]{"" + m, f(ssr[m]), Out.f(bic[m], 3), Out.f(lwz[m], 3), m == 0 ? "" : Out.f(sup[m], 2), m == 0 ? "" : Out.f(ps[m], 3)});
        Report r = new Report("Several breaks at unknown dates, Bai and Perron").kv("Dependent", s.yname).kv("Sample", s.span()).kv("Observations", n).kv("Shortest regime", h + " observations").table(new String[]{"breaks", "SSR", "BIC", "LWZ", "sup F", "Prob."}, rows).kv("Breaks chosen", "BIC " + nb + ", LWZ " + nl + ", test " + nt).line("sup F tests m breaks against m - 1; probabilities simulated (10,000 draws).");
        int m = nt; String[] when = new String[m]; double[][] B = new double[m + 1][k], S = new double[m + 1][k]; int a = 0; for (int j = 0; j <= m; j++) { int e = j < m ? br[m][j] : n; if (j < m) when[j] = s.from == null ? "" + (e + 1) : date(s, e); Fit f = fit(Arrays.copyOfRange(s.y, a, e), Arrays.copyOfRange(s.x, a, e)); B[j] = f.b; S[j] = se(f.cov()); r.section("Regime " + (j + 1) + ", " + (s.from == null ? (a + 1) + " to " + e : date(s, a) + " to " + date(s, e - 1))).table(COEF, coefs(s.names, B[j], S[j], e - a - k)); a = e; }
        r.print(); Map<String, Object> o = start("bai-perron", s); o.put("nbreaks", nt); o.put("nbreaks_bic", nb); o.put("nbreaks_lwz", nl); int[] z = br[nt]; double[] at = new double[z.length]; for (int i = 0; i < at.length; i++) at[i] = z[i] + 1; o.put("breaks", at); o.put("break_dates", when); o.put("ssr", ssr); o.put("bic", bic); o.put("lwz", lwz); o.put("supf", sup); o.put("pvalue", ps); o.put("beta", B); o.put("se", S);
        double[][] all = new double[M][M]; for (int i = 1; i <= M; i++) for (int j = 0; j < i; j++) all[i - 1][j] = br[i][j] + 1; o.put("all_breaks", all); return results(o);
    }
    /** Draws of the largest Wald statistic for one break in k coefficients. */
    static double[] supF(int k, double trim) {
        int R = 10000, N = 1000; double[] q = new double[R]; java.util.stream.IntStream.range(0, R).parallel().forEach(r -> { java.util.SplittableRandom g = new java.util.SplittableRandom(SEED + 15485863L * r); double[][] w = new double[k][N + 1]; double sd = 1 / Math.sqrt(N); for (double[] v : w) for (int i = 1; i <= N; i++) v[i] = v[i - 1] + sd * g.nextGaussian(); double m = 0; for (int i = (int) Math.ceil(trim * N); i <= N * (1 - trim); i++) { double l = i / (double) N, s = 0; for (double[] v : w) { double d = v[i] - l * v[N]; s += d * d; } m = Math.max(m, s / (l * (1 - l))); } q[r] = m; }); return sorted(q);
    }

    static Res threshold(Object by, double trim, int draws, Object y, Object... x) {
        Sample s = sample(y, x); double[] q = column(by); int n = s.n(), k = s.k(); if (q.length != n) throw new IllegalArgumentException("the threshold variable has " + q.length + " values and the regression " + n); double[] u = sorted(q); int lo = Math.max((int) Math.ceil(trim * n), k + 1); List<Double> cand = new ArrayList<>(); for (int i = lo; i <= n - lo; i++) if (u[i - 1] < u[i] && (cand.isEmpty() || cand.get(cand.size() - 1) != u[i - 1])) cand.add(u[i - 1]); if (cand.isEmpty()) throw new IllegalArgumentException("too few different values of the threshold variable");
        Fit f0 = fit(s.y, s.x); double best = Double.POSITIVE_INFINITY, g = 0; List<double[][]> inv = new ArrayList<>(); double[] path = new double[cand.size()];
        for (double c : cand) { double[][] z = split(s.x, q, c); double[][] xx = inverse(cross(z)); inv.add(xx); double r = ssr(s.y, z, xx); path[cand.indexOf(c)] = r; if (r < best) { best = r; g = c; } }
        double F = n * (f0.ssr - best) / best; double[] fs = new double[draws]; Random rnd = new Random(SEED); double[][] eps = new double[draws][n]; for (double[] e : eps) for (int i = 0; i < n; i++) e[i] = f0.e[i] * rnd.nextGaussian();
        java.util.stream.IntStream.range(0, draws).parallel().forEach(d -> { double r0 = ssr(eps[d], s.x, f0.xx), m = Double.POSITIVE_INFINITY; for (int i = 0; i < inv.size(); i++) m = Math.min(m, ssrSplit(eps[d], s.x, q, cand.get(i), inv.get(i))); fs[d] = n * (r0 - m) / m; }); double p = (Arrays.stream(fs).filter(v -> v >= F).count() + 1.0) / (draws + 1);
        double ci0 = Double.NaN, ci1 = Double.NaN; for (int i = 0; i < path.length; i++) if (n * (path[i] - best) / best <= 7.35) { if (Double.isNaN(ci0)) ci0 = cand.get(i); ci1 = cand.get(i); }
        String nq = by instanceof String t ? t : "the variable"; Report r = new Report("Threshold regression").kv("Dependent", s.yname).kv("Sample", s.span()).kv("Observations", n).kv("Regimes set by", nq).kv("Threshold", g).kv("95% interval", f(ci0) + "  " + f(ci1)).kv("SSR", f(best) + " (one regime " + f(f0.ssr) + ")").section("Test: one regime only").kv("F", F).kv("Prob. (bootstrap)", p);
        double[][] B = new double[2][], S = new double[2][]; for (int j = 0; j < 2; j++) { List<Integer> in = new ArrayList<>(); for (int i = 0; i < n; i++) if ((q[i] <= g) == (j == 0)) in.add(i); double[] w = new double[in.size()]; double[][] z = new double[w.length][]; for (int i = 0; i < w.length; i++) { w[i] = s.y[in.get(i)]; z[i] = s.x[in.get(i)]; } Fit f = fit(w, z); double[][] m = new double[k][k]; for (int i = 0; i < w.length; i++) for (int a = 0; a < k; a++) for (int b = 0; b < k; b++) m[a][b] += z[i][a] * z[i][b] * f.e[i] * f.e[i] * w.length / (w.length - k); B[j] = f.b; S[j] = se(mul(mul(f.xx, m), f.xx)); r.section((j == 0 ? "At or below" : "Above") + " the threshold, " + w.length + " observations").table(COEF, coefs(s.names, B[j], S[j], w.length - k)); }
        r.say(p < .05 ? "One regime is rejected at the 5% level." : "One regime is not rejected at the 5% level.").print(); Map<String, Object> o = start("threshold", s); o.put("threshold", g); o.put("interval", new double[]{ci0, ci1}); o.put("f", F); o.put("pvalue", p); o.put("beta", B); o.put("se", S); o.put("ssr", best); return results(o);
    }
    private static double[][] split(double[][] x, double[] q, double c) { int k = x[0].length; double[][] z = new double[x.length][2 * k]; for (int i = 0; i < x.length; i++) System.arraycopy(x[i], 0, z[i], q[i] <= c ? 0 : k, k); return z; }
    private static double ssr(double[] y, double[][] x, double[][] xx) { double s = 0; for (double v : y) s += v * v; return s - quad(cross(x, y), xx); }
    private static double ssrSplit(double[] y, double[][] x, double[] q, double c, double[][] xx) { int k = x[0].length; double[] g = new double[2 * k]; double s = 0; for (int i = 0; i < y.length; i++) { s += y[i] * y[i]; int o = q[i] <= c ? 0 : k; for (int j = 0; j < k; j++) g[o + j] += x[i][j] * y[i]; } return s - quad(g, xx); }

    // ---- volatility

    static Res volatility(String kind, String law, Object y, Object... x) {
        String kd = kind.toLowerCase(), lw = law.toLowerCase(); if (!List.of("garch", "gjr", "egarch").contains(kd)) throw new IllegalArgumentException("the model is garch, gjr or egarch"); if (!List.of("normal", "t").contains(lw)) throw new IllegalArgumentException("the errors are normal or t");
        Sample s = sample(y, x); int n = s.n(), k = s.k(); boolean eg = kd.equals("egarch"), gj = kd.equals("gjr"), st = lw.equals("t"); Fit f0 = fit(s.y, s.x); double v0 = f0.ssr / n, sy = Math.sqrt(v0); int m = eg || gj ? 4 : 3, np = k + m + (st ? 1 : 0); double[] sx = new double[k]; for (int j = 0; j < k; j++) { for (double[] r : s.x) sx[j] += r[j] * r[j]; sx[j] = Math.sqrt(sx[j] / n); }
        double[] scale = new double[np]; for (int j = 0; j < k; j++) scale[j] = .1 * sy / sx[j]; scale[k] = eg ? .1 : .05 * v0; for (int j = k + 1; j < np; j++) scale[j] = .05; if (st) scale[np - 1] = 2; double back = v0;
        ToDoubleFunction<double[]> like = p -> { double[] l = terms(p, s, k, kd, st, back, null); double t = 0; if (l == null) return 1e10; for (double v : l) t -= v; return Double.isFinite(t) ? t : 1e10; };
        double[] best = null; double fb = Double.POSITIVE_INFINITY; double[][] starts = eg ? new double[][]{{.1, 0, .95}, {.2, -.1, .85}, {.3, 0, .6}} : gj ? new double[][]{{.05, .05, .88}, {.03, .15, .75}, {.1, 0, .5}} : new double[][]{{.05, .9}, {.1, .8}, {.2, .4}};
        for (double[] w : starts) { double[] p = new double[np]; System.arraycopy(f0.b, 0, p, 0, k); double pers = eg ? w[2] : gj ? w[0] + w[1] / 2 + w[2] : w[0] + w[1]; p[k] = eg ? Math.log(v0) * (1 - w[2]) : v0 * (1 - pers); System.arraycopy(w, 0, p, k + 1, w.length); if (st) p[np - 1] = 8; double last = Double.POSITIVE_INFINITY; for (int r = 0; r < 40; r++) { p = simplex(like, p, scale); double v = like.applyAsDouble(p); if (last - v < 1e-9) break; last = v; } double v = like.applyAsDouble(p); if (v < fb) { fb = v; best = p; } }
        double[] h = new double[n], p = best; terms(p, s, k, kd, st, back, h); double[][] H = hessian(like, p, scale), G = new double[np][np]; double[] st0 = new double[np]; for (int j = 0; j < np; j++) st0[j] = Math.max(1e-5 * Math.abs(p[j]), 1e-5 * scale[j]); double[][] up = new double[np][], dn = new double[np][];
        for (int j = 0; j < np; j++) { double[] a = p.clone(), b = p.clone(); a[j] += st0[j]; b[j] -= st0[j]; up[j] = terms(a, s, k, kd, st, back, null); dn[j] = terms(b, s, k, kd, st, back, null); }
        boolean ok = true; for (int j = 0; j < np; j++) ok &= up[j] != null && dn[j] != null; double[][] V; try { if (!ok) throw new IllegalArgumentException(); for (int t = 0; t < n; t++) for (int a = 0; a < np; a++) for (int b = 0; b < np; b++) G[a][b] += (up[a][t] - dn[a][t]) / (2 * st0[a]) * (up[b][t] - dn[b][t]) / (2 * st0[b]); double[][] I = inverse(H); V = mul(mul(I, G), I); } catch (IllegalArgumentException e) { V = new double[np][np]; for (double[] v : V) Arrays.fill(v, Double.NaN); }
        String[] nm = new String[np]; System.arraycopy(s.names, 0, nm, 0, k); nm[k] = "omega"; nm[k + 1] = "alpha"; if (m == 4) nm[k + 2] = "gamma"; nm[k + m - 1] = "beta"; if (st) nm[np - 1] = "degrees of freedom"; double[] sd = new double[n], z = new double[n]; for (int t = 0; t < n; t++) { sd[t] = Math.sqrt(h[t]); double e = s.y[t]; for (int j = 0; j < k; j++) e -= s.x[t][j] * p[j]; z[t] = e / sd[t]; }
        double pers = eg ? p[k + 3] : gj ? p[k + 1] + p[k + 2] / 2 + p[k + 3] : p[k + 1] + p[k + 2]; List<String[]> all = coefs(nm, p, se(V), 0);
        Report r = new Report((eg ? "EGARCH" : gj ? "GJR-GARCH" : "GARCH") + "(1,1) with " + (st ? "Student" : "normal") + " errors").kv("Dependent", s.yname).kv("Sample", s.span()).kv("Observations", n).kv("Log-likelihood", -fb).kv("AIC, BIC", f(2 * fb + 2 * np) + "  " + f(2 * fb + np * Math.log(n))).section("Mean").table(COEF, all.subList(0, k)).section("Variance").table(COEF, all.subList(k, np)).kv("Persistence", pers);
        if (m == 4) { double t = p[k + 2] / Math.sqrt(V[k + 2][k + 2]); boolean sig = pnorm(t) < .05, neg = eg ? p[k + 2] < 0 : p[k + 2] > 0; r.say(!sig ? "No sign that bad news and good news move the variance differently." : neg ? "Bad news raises the variance more than good news of the same size." : "Good news raises the variance more than bad news of the same size."); } r.line("Standard errors are robust to the law of the errors (Bollerslev and Wooldridge).").print();
        Map<String, Object> o = start(kd + ", " + lw, s); o.put("namecoef", nm); put(o, p, V, 0); o.put("llike", -fb); o.put("aic", 2 * fb + 2 * np); o.put("bic", 2 * fb + np * Math.log(n)); o.put("volatility", sd); o.put("stdresid", z); o.put("persistence", pers); return results(o);
    }
    private static double[] terms(double[] p, Sample s, int k, String kd, boolean st, double back, double[] keep) {
        int n = s.n(); boolean eg = kd.equals("egarch"), gj = kd.equals("gjr"); double w = p[k], a = p[k + 1], g = eg || gj ? p[k + 2] : 0, b = p[k + (eg || gj ? 3 : 2)], nu = st ? p[p.length - 1] : 0; if (eg ? Math.abs(b) >= .99999 : w <= 0 || a < 0 || a + g < 0 || b < 0 || a + g / 2 + b >= .999999) return null; if (st && (nu <= 2.01 || nu > 500)) return null;
        double[] l = new double[n]; double h = 0, e = 0, c = st ? Gamma.logGamma((nu + 1) / 2) - Gamma.logGamma(nu / 2) - .5 * Math.log(Math.PI * (nu - 2)) : -.5 * Math.log(2 * Math.PI), E = Math.sqrt(2 / Math.PI), lb = Math.log(back);
        for (int t = 0; t < n; t++) { if (eg) h = Math.exp(t == 0 ? w + b * lb : w + a * (Math.abs(e) / Math.sqrt(h) - E) + g * e / Math.sqrt(h) + b * Math.log(h)); else h = t == 0 ? w + (a + g / 2 + b) * back : w + (a + (e < 0 ? g : 0)) * e * e + b * h; if (!(h > 1e-300) || h > 1e300) return null; e = s.y[t]; for (int j = 0; j < k; j++) e -= s.x[t][j] * p[j]; double z2 = e * e / h; l[t] = c - .5 * Math.log(h) - (st ? (nu + 1) / 2 * Math.log1p(z2 / (nu - 2)) : z2 / 2); if (keep != null) keep[t] = h; }
        return l;
    }
    /** Nelder and Mead's search. */
    static double[] simplex(ToDoubleFunction<double[]> f, double[] x0, double[] step) {
        int n = x0.length; double[][] s = new double[n + 1][]; double[] v = new double[n + 1]; for (int i = 0; i <= n; i++) { s[i] = x0.clone(); if (i > 0) { s[i][i - 1] += step[i - 1]; if (f.applyAsDouble(s[i]) >= 1e10) s[i][i - 1] = x0[i - 1] - step[i - 1]; } v[i] = f.applyAsDouble(s[i]); }
        double al = 1, ga = 1 + 2.0 / n, rh = .75 - 1 / (2.0 * n), si = 1 - 1.0 / n;
        for (int it = 0; it < 600 * n; it++) { Integer[] o = new Integer[n + 1]; for (int i = 0; i <= n; i++) o[i] = i; Arrays.sort(o, (a, b) -> Double.compare(v[a], v[b])); int lo = o[0], hi = o[n], nh = o[n - 1]; if (v[hi] - v[lo] < 1e-11 * (1 + Math.abs(v[lo]))) return s[lo]; double[] c = new double[n]; for (int i = 0; i <= n; i++) if (i != hi) for (int j = 0; j < n; j++) c[j] += s[i][j] / n;
            double[] r = mix(c, s[hi], -al); double fr = f.applyAsDouble(r); if (fr < v[lo]) { double[] e = mix(c, s[hi], -ga); double fe = f.applyAsDouble(e); if (fe < fr) { s[hi] = e; v[hi] = fe; } else { s[hi] = r; v[hi] = fr; } } else if (fr < v[nh]) { s[hi] = r; v[hi] = fr; }
            else { double[] q = fr < v[hi] ? mix(c, s[hi], -rh) : mix(c, s[hi], rh); double fq = f.applyAsDouble(q); if (fq < Math.min(fr, v[hi])) { s[hi] = q; v[hi] = fq; } else for (int i = 0; i <= n; i++) if (i != lo) { s[i] = mix(s[lo], s[i], si); v[i] = f.applyAsDouble(s[i]); } } }
        int b = 0; for (int i = 1; i <= n; i++) if (v[i] < v[b]) b = i; return s[b];
    }
    private static double[] mix(double[] c, double[] x, double w) { double[] r = new double[c.length]; for (int i = 0; i < r.length; i++) r[i] = c[i] + w * (x[i] - c[i]); return r; }
    static double[][] hessian(ToDoubleFunction<double[]> f, double[] p, double[] scale) {
        int n = p.length; double[][] h = new double[n][n]; double[] d = new double[n]; for (int i = 0; i < n; i++) d[i] = Math.max(1e-3 * scale[i], 1e-4 * Math.abs(p[i])); double f0 = f.applyAsDouble(p);
        for (int i = 0; i < n; i++) for (int j = i; j < n; j++) { double[] a = p.clone(); double v; if (i == j) { a[i] += d[i]; double u = f.applyAsDouble(a); a[i] -= 2 * d[i]; v = (u - 2 * f0 + f.applyAsDouble(a)) / (d[i] * d[i]); } else { a[i] += d[i]; a[j] += d[j]; double pp = f.applyAsDouble(a); a[j] -= 2 * d[j]; double pm = f.applyAsDouble(a); a[i] -= 2 * d[i]; double mm = f.applyAsDouble(a); a[j] += 2 * d[j]; v = (pp - pm - f.applyAsDouble(a) + mm) / (4 * d[i] * d[j]); } h[i][j] = h[j][i] = v; } return h;
    }

    // ---- choice of variables by penalty

    static Res elasticNet(double alpha, int folds, Object y, Object... x) {
        if (!(alpha > 0 && alpha <= 1)) throw new IllegalArgumentException("alpha goes from just above 0 (ridge) to 1 (lasso)"); Sample s0 = sample(y, x); Sample s = s0.without(s0.constant()); int n = s.n(), k = s.k(); if (folds < 2 || folds > n / 2) throw new IllegalArgumentException("use between 2 and " + n / 2 + " folds"); int[] all = new int[n]; for (int i = 0; i < n; i++) all[i] = i; Std z = std(s, all); double top = 0; for (int j = 0; j < k; j++) { double c = 0; for (int i = 0; i < n; i++) c += z.x[i][j] * z.y[i]; top = Math.max(top, Math.abs(c) / n / alpha); }
        int L = 100; double[] lam = new double[L]; double lo = n > k ? 1e-4 : 1e-2; for (int i = 0; i < L; i++) lam[i] = top * Math.pow(lo, i / (L - 1.0)); double[][] cv = new double[folds][L];
        for (int g = 0; g < folds; g++) { int a = (int) ((long) g * n / folds), b = (int) ((long) (g + 1) * n / folds); int[] in = new int[n - (b - a)]; for (int i = 0, j = 0; i < n; i++) if (i < a || i >= b) in[j++] = i; Std w = std(s, in); double[] c = new double[k]; for (int l = 0; l < L; l++) { descend(w, c, alpha, lam[l]); double[] o = back(w, c); double e = 0; for (int i = a; i < b; i++) { double r = s.y[i] - o[k]; for (int j = 0; j < k; j++) r -= s.x[i][j] * o[j]; e += r * r; } cv[g][l] = e / (b - a); } }
        double[] mean = new double[L], sd = new double[L]; int best = 0; for (int l = 0; l < L; l++) { for (double[] c : cv) mean[l] += c[l] / folds; for (double[] c : cv) sd[l] += Math.pow(c[l] - mean[l], 2); sd[l] = Math.sqrt(sd[l] / (folds - 1) / folds); if (mean[l] < mean[best]) best = l; } int one = best; while (one > 0 && mean[one - 1] <= mean[best] + sd[best]) one--;
        double[] c = new double[k], b1 = null, b2; for (int l = 0; l <= best; l++) { descend(z, c, alpha, lam[l]); if (l == one) b1 = back(z, c); } b2 = back(z, c); double[] ols = null; if (n > k + 1) try { double[][] w = new double[n][k + 1]; for (int i = 0; i < n; i++) { System.arraycopy(s.x[i], 0, w[i], 0, k); w[i][k] = 1; } ols = fit(s.y, w).b; } catch (IllegalArgumentException e) { ols = null; }
        String[] nm = Arrays.copyOf(s.names, k + 1); nm[k] = "constant"; List<String[]> rows = new ArrayList<>(); int in = 0; for (int j = 0; j <= k; j++) { rows.add(new String[]{nm[j], ols == null ? "." : f(ols[j]), b2[j] == 0 ? "-" : f(b2[j]), b1[j] == 0 ? "-" : f(b1[j])}); if (j < k && b2[j] != 0) in++; }
        new Report(alpha == 1 ? "Lasso" : "Elastic net").kv("Dependent", s.yname).kv("Sample", s.span()).kv("Observations", n).kv("alpha", alpha).kv("Folds", folds + " blocks of neighbouring observations").kv("Penalty", f(lam[best]) + " (best), " + f(lam[one]) + " (one s.e. rule)").kv("Forecast error", f(Math.sqrt(mean[best])) + ", " + f(Math.sqrt(mean[one]))).table(new String[]{"", "OLS", "best", "1 s.e."}, rows).say(in + " of " + k + " regressors stay in the model.").print();
        Map<String, Object> m = start("elastic net", s); m.put("namecoef", nm); m.put("beta", b2); m.put("beta_1se", b1); m.put("lambda", lam[best]); m.put("lambda_1se", lam[one]); m.put("lambdas", lam); m.put("cv", mean); m.put("cv_se", sd); return results(m);
    }
    private record Std(double[][] x, double[] y, double[] mx, double[] sx, double my) {}
    private static Std std(Sample s, int[] in) { int k = s.k(), n = in.length; double[] m = new double[k], d = new double[k], y = new double[n]; double my = 0; for (int i : in) { my += s.y[i] / n; for (int j = 0; j < k; j++) m[j] += s.x[i][j] / n; } for (int i : in) for (int j = 0; j < k; j++) d[j] += Math.pow(s.x[i][j] - m[j], 2) / n; double[][] x = new double[n][k]; for (int j = 0; j < k; j++) d[j] = d[j] > 1e-24 * (1 + m[j] * m[j]) ? Math.sqrt(d[j]) : 0; for (int r = 0; r < n; r++) { y[r] = s.y[in[r]] - my; for (int j = 0; j < k; j++) x[r][j] = d[j] == 0 ? 0 : (s.x[in[r]][j] - m[j]) / d[j]; } return new Std(x, y, m, d, my); }
    private static void descend(Std z, double[] b, double alpha, double lam) {
        int n = z.y.length, k = b.length; double[] r = z.y.clone(); for (int j = 0; j < k; j++) if (b[j] != 0) for (int i = 0; i < n; i++) r[i] -= z.x[i][j] * b[j]; double sy = 0; for (double v : z.y) sy += v * v / n; sy = Math.sqrt(sy);
        for (int it = 0; it < 20000; it++) { double mv = 0; for (int j = 0; j < k; j++) { if (z.sx[j] == 0) continue; double c = b[j]; for (int i = 0; i < n; i++) c += z.x[i][j] * r[i] / n; double w = Math.signum(c) * Math.max(0, Math.abs(c) - lam * alpha) / (1 + lam * (1 - alpha)), d = w - b[j]; if (d != 0) { for (int i = 0; i < n; i++) r[i] -= z.x[i][j] * d; b[j] = w; mv = Math.max(mv, Math.abs(d)); } } if (mv < 1e-9 * sy) break; }
    }
    private static double[] back(Std z, double[] b) { int k = b.length; double[] o = new double[k + 1]; o[k] = z.my; for (int j = 0; j < k; j++) if (z.sx[j] > 0) { o[j] = b[j] / z.sx[j]; o[k] -= o[j] * z.mx[j]; } return o; }
}
