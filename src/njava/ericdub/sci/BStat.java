package njava.ericdub.sci;

import org.hipparchus.special.Gamma;

/** Built-in functions for probability distributions and random numbers. */
final class BStat extends B {
    private BStat() {}
    interface D { double[] f(double... v); }
    /** Applies a function to arguments of one size; single numbers are used for every element. */
    static Num[] over(Val[] a, int from, int to, int outs, D f) {
        Num[] x = new Num[to - from]; Num big = null; int k = 1; for (int i = from; i < to; i++) { x[i - from] = Ops.num(a[i]); if (x[i - from].re.length != 1 && (big == null || big.re.length == 1)) big = x[i - from]; } if (big == null) big = x[0]; k = big.re.length;
        for (Num n : x) if (n.re.length != k && n.re.length != 1) throw new SciError("Incompatible input arguments: Same size expected.", 60);
        Num[] z = new Num[outs]; for (int o = 0; o < outs; o++) z[o] = new Num(big.r, big.c);
        double[] v = new double[x.length]; for (int i = 0; i < k; i++) { for (int j = 0; j < v.length; j++) v[j] = x[j].re[x[j].re.length == 1 ? 0 : i]; double[] r = f.f(v); for (int o = 0; o < outs; o++) z[o].re[i] = r[o]; } return z;
    }
    private static final double INF = Double.POSITIVE_INFINITY;
    static double solve(Fun.Cdf F, double p, double q, double lo, double hi) { return Fun.inverse(F, p, q, lo, hi); }
    /** A distribution function that falls with its parameter, solved for the parameter. */
    static double falling(Fun.Cdf F, double p, double q, double lo, double hi) { return Fun.inverse(x -> { double[] v = F.f(x); return new double[]{v[1], v[0]}; }, q, p, lo, hi); }
    static double[] ncF(double f, double m, double n, double lam) {
        if (f <= 0) return new double[]{0, 1}; double p = 0, h = lam / 2; int c = (int) h; double d = m * f + n, x = m * f / d, y = n / d;
        for (int s = 0; s < 2; s++) for (int j = s == 0 ? c : c - 1; j >= 0; j += s == 0 ? 1 : -1) { double w = Math.exp(-h + (h > 0 ? j * Math.log(h) : j == 0 ? 0 : -INF) - Gamma.logGamma(j + 1)); p += w * Fun.betCdf(x, y, m / 2 + j, n / 2)[0]; if (w < 1e-17 && j > c || w < 1e-17 && s == 1) break; } return new double[]{p, 1 - p};
    }
    static void cdf(String name, java.util.Map<String, Object[]> m) {
        f(name, (e, a, n) -> {
            String k = s(a[0]); Object[] o = m.get(k); if (o == null) o = m.get(k.toUpperCase(java.util.Locale.ROOT)); if (o == null) for (String q : m.keySet()) if (q.equalsIgnoreCase(k)) o = m.get(q); if (o == null) throw new SciError(name + ": Wrong value for input argument #1: '" + k + "' is not one of " + m.keySet() + ".", 36);
            int need = (Integer) o[0]; if (a.length - 1 != need) throw new SciError(name + ": Wrong number of input arguments: " + (need + 1) + " expected.", 77);
            for (int i = 1; i < a.length; i++) if (a[i].isEmpty()) return r(Num.EMPTY(), Num.EMPTY());
            return over(a, 1, a.length, (Integer) o[1], (D) o[2]);
        });
    }
    static Object[] o(int in, int out, D f) { return new Object[]{in, out, f}; }
    static double one(double v) { return v; }

    static void load() {
        cdf("cdfnor", java.util.Map.of("PQ", o(3, 2, v -> Fun.normCdf((v[0] - v[1]) / v[2])), "X", o(4, 1, v -> new double[]{v[0] + v[1] * Fun.normInv(v[2], v[3])}),
            "Mean", o(4, 1, v -> new double[]{v[3] - v[0] * Fun.normInv(v[1], v[2])}), "Std", o(4, 1, v -> new double[]{(v[2] - v[3]) / Fun.normInv(v[0], v[1])})));
        cdf("cdft", java.util.Map.of("PQ", o(2, 2, v -> Fun.tCdf(v[0], v[1])), "T", o(3, 1, v -> new double[]{solve(t -> Fun.tCdf(t, v[0]), v[1], v[2], -INF, INF)}), "Df", o(3, 1, v -> new double[]{v[2] > 0 ? solve(d -> Fun.tCdf(v[2], d), v[0], v[1], 1e-10, INF) : falling(d -> Fun.tCdf(v[2], d), v[0], v[1], 1e-10, INF)})));
        cdf("cdfchi", java.util.Map.of("PQ", o(2, 2, v -> Fun.chiCdf(v[0], v[1])), "X", o(3, 1, v -> new double[]{solve(x -> Fun.chiCdf(x, v[0]), v[1], v[2], 0, INF)}), "Df", o(3, 1, v -> new double[]{falling(d -> Fun.chiCdf(v[2], d), v[0], v[1], 1e-10, INF)})));
        cdf("cdff", java.util.Map.of("PQ", o(3, 2, v -> Fun.fCdf(v[0], v[1], v[2])), "F", o(4, 1, v -> new double[]{solve(x -> Fun.fCdf(x, v[0], v[1]), v[2], v[3], 0, INF)})));
        cdf("cdfgam", java.util.Map.of("PQ", o(3, 2, v -> Fun.gamCdf(v[0] * v[2], v[1])), "X", o(4, 1, v -> new double[]{solve(x -> Fun.gamCdf(x * v[1], v[0]), v[2], v[3], 0, INF)}), "Shape", o(4, 1, v -> new double[]{falling(s -> Fun.gamCdf(v[3] * v[0], s), v[1], v[2], 1e-10, INF)}), "Rate", o(4, 1, v -> new double[]{solve(t -> Fun.gamCdf(v[2] * t, v[3]), v[0], v[1], 0, INF)})));
        cdf("cdfbet", java.util.Map.of("PQ", o(4, 2, v -> Fun.betCdf(v[0], v[1], v[2], v[3])), "XY", o(4, 2, v -> { double x = solve(t -> Fun.betCdf(t, 1 - t, v[0], v[1]), v[2], v[3], 0, 1); return new double[]{x, 1 - x}; })));
        cdf("cdfbin", java.util.Map.of("PQ", o(4, 2, v -> v[0] >= v[1] ? new double[]{1, 0} : Fun.betCdf(v[3], v[2], v[1] - v[0], v[0] + 1))));
        cdf("cdfpoi", java.util.Map.of("PQ", o(2, 2, v -> { double[] g = Fun.gamCdf(v[1], v[0] + 1); return new double[]{g[1], g[0]}; })));
        cdf("cdfnbn", java.util.Map.of("PQ", o(4, 2, v -> Fun.betCdf(v[2], v[3], v[1], v[0] + 1))));
        cdf("cdffnc", java.util.Map.of("PQ", o(4, 2, v -> ncF(v[0], v[1], v[2], v[3])), "F", o(5, 1, v -> new double[]{solve(x -> ncF(x, v[0], v[1], v[2]), v[3], v[4], 0, INF)})));
        cdf("cdfchn", java.util.Map.of("PQ", o(3, 2, v -> { double p = 0; for (int j = 0; j < 2000 + v[2]; j++) { double w = Math.exp(-v[2] / 2 + (v[2] > 0 ? j * Math.log(v[2] / 2) : j == 0 ? 0 : -INF) - Gamma.logGamma(j + 1)); p += w * Fun.chiCdf(v[0], v[1] + 2 * j)[0]; if (j > v[2] / 2 && w < 1e-17) break; } return new double[]{p, 1 - p}; })));

        f("grand", (e, a, n) -> {
            Random g = e.rnd; int k = 0; while (k < a.length && !(a[k] instanceof Str)) k++; if (k == a.length) throw new SciError("grand: the name of the distribution is missing", 999); String t = s(a[k]); Val[] p = java.util.Arrays.copyOfRange(a, k + 1, a.length);
            switch (t) {
                case "setsd": g.seed(d(p, 0)); return r(); case "getsd": { double[] s = g.state(); return r(Num.col(s)); } case "setgen": case "phr2sd": case "initgn": case "advnst": return r(new Str("mt")); case "getgen": return r(new Str("mt")); case "setcgn": return r();
                default:
            }
            if (t.equals("mn")) {
                int c = i(a, 0); Num mu = Ops.num(p[0]), v = Ops.num(p[1]); int q = mu.re.length; Num R = v.re.length == 0 ? v : Lin.chol(v), z = new Num(q, c);
                for (int j = 0; j < c; j++) { double[] w = new double[q]; for (int i = 0; i < q; i++) w[i] = g.normal(); for (int i = 0; i < q; i++) { double s = 0; for (int h = 0; h <= i; h++) s += R.re[h + i * q] * w[h]; z.re[i + j * q] = s + mu.re[i]; } } return r(z);
            }
            if (t.equals("prm")) {
                int c = i(a, 0); Num v = Ops.num(p[0]); int q = v.re.length; boolean row = v.r == 1 && v.c > 1; Num z = new Num(q, c);
                for (int j = 0; j < c; j++) { double[] w = v.re.clone(); for (int i = 0; i < q; i++) { int h = (int) g.integer(i, q - 1); double x = w[h]; w[h] = w[i]; w[i] = x; } System.arraycopy(w, 0, z.re, j * q, q); } return r(row ? z.t() : z);
            }
            if (t.equals("mul")) {
                int c = i(a, 0); int nb = i(p, 0); double[] P = Ops.num(p[1]).re; int q = P.length + 1; Num z = new Num(q, c);
                for (int j = 0; j < c; j++) { int left = nb; double s = 1; for (int i = 0; i < q - 1; i++) { int x = left <= 0 ? 0 : g.binomial(left, P[i] / s); z.re[i + j * q] = x; left -= x; s -= P[i]; } z.re[q - 1 + j * q] = left; } return r(z);
            }
            int[] d; if (k == 1) d = ((Arr) a[0]).dims(); else { d = new int[k]; for (int i = 0; i < k; i++) d[i] = Math.max(0, i(a, i)); } int m = 1; for (int q : d) m *= q; double[] z = new double[m];
            Num A = p.length > 0 ? Ops.num(p[0]) : null, C = p.length > 1 ? Ops.num(p[1]) : null;
            for (int i = 0; i < m; i++) {
                double x = A == null ? 0 : A.re.length == 0 ? bad() : A.re[A.re.length == 1 ? 0 : i], y = C == null ? 0 : C.re.length == 0 ? bad() : C.re[C.re.length == 1 ? 0 : i];
                z[i] = switch (t) {
                    case "nor" -> x + y * g.normal(); case "def" -> g.unit(); case "unf" -> x + (y - x) * g.unit(); case "uin" -> g.integer(x, y); case "lgi" -> g.bits(); case "exp" -> x * g.expo(); case "gam" -> g.gamma(x) / y; case "chi" -> g.chi2(x); case "bet" -> g.beta(x, y); case "bin" -> g.binomial((int) x, y); case "poi" -> g.poisson(x);
                    case "f" -> { double u = g.chi2(x) / x, w = g.chi2(y) / y; yield u / w; } case "nbn" -> g.poisson(g.gamma(x) * (1 - y) / y); case "geom" -> x == 1 ? 1 : Math.floor(1 + Math.log(g.unit()) / Math.log1p(-x));
                    case "nch" -> { double s = x > 1 ? g.chi2(x - 1) : 0, w = g.normal() + Math.sqrt(y); yield s + w * w; }
                    default -> throw new SciError("grand: '" + t + "' is not the name of a distribution", 36);
                };
            }
            if (m == 0) return r(Num.EMPTY()); return r(new Num(m, 1, z).dims(d));
        });
        f("rand", (e, a, n) -> {
            Random g = e.rnd; int k = a.length; boolean nor = e.normalRand;
            if (k > 0 && a[0] instanceof Str s && s.s.length == 1) { switch (s.s[0]) { case "seed": if (k > 1) { g.randSeed(i(a, 1)); return r(); } return r(n(g.randSeed())); case "normal": case "gaussian": case "n": e.normalRand = true; return r(); case "uniform": case "u": e.normalRand = false; return r(); case "info": return r(new Str(nor ? "normal" : "uniform")); default: } }
            if (k > 0 && a[k - 1] instanceof Str s) { nor = s.s[0].startsWith("n") || s.s[0].startsWith("g"); k--; }
            Num z = fill(dimsOf(java.util.Arrays.copyOf(a, k)), 0); for (int i = 0; i < z.re.length; i++) z.re[i] = nor ? g.randn() : g.rand(); return r(z);
        });
        v("cdfnormal", a -> Fun.map(Ops.num(a[0]), x -> Fun.normCdf(x)[0]));
    }
    private static double bad() { throw new SciError("grand: a parameter is an empty matrix", 999); }
}
