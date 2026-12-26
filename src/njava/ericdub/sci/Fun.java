package njava.ericdub.sci;

import org.hipparchus.special.Beta;
import org.hipparchus.special.Erf;
import org.hipparchus.special.Gamma;

/** Mathematical functions of numbers. */
final class Fun {
    private Fun() {}
    interface F1 { double f(double x); }
    interface R1 { double[] f(double re, double im); }
    static Num map(Num a, F1 f) { Num z = new Num(a.r, a.c); z.nd = a.nd; for (int i = 0; i < z.re.length; i++) z.re[i] = f.f(a.re[i]); return z; }
    static Num cmap(Num a, R1 f) { Num z = new Num(a.r, a.c); z.nd = a.nd; z.im = new double[z.re.length]; for (int i = 0; i < z.re.length; i++) { double[] o = f.f(a.re[i], a.imag(i)); z.re[i] = o[0]; z.im[i] = o[1]; } return z; }
    static Num log(Num a) {
        boolean c = a.im != null; if (!c) for (double v : a.re) if (v < 0) { c = true; break; }
        return c ? cmap(a, (x, y) -> new double[]{Math.log(Math.hypot(x, y)), Math.atan2(y, x)}).clean() : map(a, Math::log);
    }
    static Num sqrt(Num a) {
        boolean c = a.im != null; if (!c) for (double v : a.re) if (v < 0) { c = true; break; }
        return c ? cmap(a, Fun::csqrt).clean() : map(a, Math::sqrt);
    }
    static double hyp(double a, double b) { double s = a * a + b * b; return s > 1e-280 && s < 1e280 ? Math.sqrt(s) : Math.hypot(a, b); }
    static double[] csqrt(double x, double y) {
        if (y == 0) return x >= 0 ? new double[]{Math.sqrt(x), 0} : new double[]{0, Math.sqrt(-x)};
        double m = Math.hypot(x, y), a = Math.sqrt((m + Math.abs(x)) / 2), b = y / (2 * a); return x >= 0 ? new double[]{a, b} : new double[]{Math.abs(b), Math.copySign(a, y)};
    }
    static Num exp(Num a) { return a.im == null ? map(a, Math::exp) : cmap(a, (x, y) -> new double[]{Math.exp(x) * Math.cos(y), Math.exp(x) * Math.sin(y)}).clean(); }
    static Num abs(Num a) { if (a.im == null) return map(a, Math::abs); Num z = new Num(a.r, a.c); for (int i = 0; i < z.re.length; i++) z.re[i] = Math.hypot(a.re[i], a.im[i]); return z; }
    static double round(double x) { return Math.signum(x) * Math.floor(Math.abs(x) + 0.5); }
    static double fix(double x) { return x < 0 ? Math.ceil(x) : Math.floor(x); }
    static double gamma(double x) { if (x == Math.rint(x) && x > 0 && x < 171) { double p = 1; for (int i = 2; i < x; i++) p *= i; return p; } if (x > 0) return x > 20 ? Math.exp(lgamma(x)) : Gamma.gamma(x); if (x == Math.rint(x)) return Double.NaN; return Math.PI / (Math.sin(Math.PI * x) * gamma(1 - x)); }
    static double lgamma(double x) { if (Double.isNaN(x)) return x; if (x > 0) return x == Double.POSITIVE_INFINITY ? x : Gamma.logGamma(x); if (x == Math.rint(x)) return Double.POSITIVE_INFINITY; return Math.log(Math.PI / Math.abs(Math.sin(Math.PI * x))) - lgamma(1 - x); }
    static double digamma(double x) { return Gamma.digamma(x); }
    static double erf(double x) { return Erf.erf(x); }
    static double erfc(double x) { return Erf.erfc(x); }

    // ---- distribution functions: {lower, upper}
    static double[] normCdf(double z) { if (Double.isNaN(z)) return new double[]{z, z}; return new double[]{0.5 * Erf.erfc(-z / Math.sqrt(2)), 0.5 * Erf.erfc(z / Math.sqrt(2))}; }
    /** Regularized incomplete gamma P and Q with shape a at x. */
    static double[] gamCdf(double x, double a) {
        if (Double.isNaN(x + a)) return new double[]{Double.NaN, Double.NaN};
        if (x <= 0) return new double[]{0, 1}; if (x == Double.POSITIVE_INFINITY) return new double[]{1, 0};
        double lead = Math.exp(-x + a * Math.log(x) - lgamma(a));
        if (x < a + 1) { double s = 1 / a, t = s, n = a; for (int i = 0; i < 100000; i++) { n++; t *= x / n; s += t; if (Math.abs(t) < Math.abs(s) * 1e-17) break; } double p = s * lead; return new double[]{p, 1 - p}; }
        double b = x + 1 - a, c = 1e300, d = 1 / b, h = d;
        for (int i = 1; i < 100000; i++) { double an = -i * (i - a); b += 2; d = an * d + b; if (Math.abs(d) < 1e-300) d = 1e-300; c = b + an / c; if (Math.abs(c) < 1e-300) c = 1e-300; d = 1 / d; double e = d * c; h *= e; if (Math.abs(e - 1) < 1e-16) break; }
        double q = h * lead; return new double[]{1 - q, q};
    }
    /** Regularized incomplete beta at x (y = 1 - x). */
    static double[] betCdf(double x, double y, double a, double b) {
        if (Double.isNaN(x + a + b)) return new double[]{Double.NaN, Double.NaN};
        if (x <= 0) return new double[]{0, 1}; if (y <= 0) return new double[]{1, 0};
        double lead = Math.exp(a * Math.log(x) + b * Math.log(y) + lgamma(a + b) - lgamma(a) - lgamma(b));
        if (x < (a + 1) / (a + b + 2)) { double p = lead * cf(x, a, b) / a; return new double[]{p, 1 - p}; }
        double q = lead * cf(y, b, a) / b; return new double[]{1 - q, q};
    }
    private static double cf(double x, double a, double b) {
        double qab = a + b, qap = a + 1, qam = a - 1, c = 1, d = 1 - qab * x / qap; if (Math.abs(d) < 1e-300) d = 1e-300; d = 1 / d; double h = d;
        for (int m = 1; m < 100000; m++) {
            int m2 = 2 * m; double aa = m * (b - m) * x / ((qam + m2) * (a + m2)); d = 1 + aa * d; if (Math.abs(d) < 1e-300) d = 1e-300; c = 1 + aa / c; if (Math.abs(c) < 1e-300) c = 1e-300; d = 1 / d; h *= d * c;
            aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2)); d = 1 + aa * d; if (Math.abs(d) < 1e-300) d = 1e-300; c = 1 + aa / c; if (Math.abs(c) < 1e-300) c = 1e-300; d = 1 / d; double e = d * c; h *= e; if (Math.abs(e - 1) < 1e-16) break;
        }
        return h;
    }
    static double[] tCdf(double t, double n) {
        if (Double.isInfinite(n)) return normCdf(t); if (Double.isInfinite(t)) return t > 0 ? new double[]{1, 0} : new double[]{0, 1};
        double w = n + t * t; double[] b = betCdf(n / w, t * t / w, n / 2, 0.5); double tail = b[0] / 2; return t > 0 ? new double[]{1 - tail, tail} : new double[]{tail, 1 - tail};
    }
    static double[] fCdf(double f, double m, double n) { if (f <= 0) return new double[]{0, 1}; if (Double.isInfinite(f)) return new double[]{1, 0}; double d = m * f + n; return betCdf(m * f / d, n / d, m / 2, n / 2); }
    static double[] chiCdf(double x, double n) { return gamCdf(x / 2, n / 2); }

    interface Cdf { double[] f(double x); }
    /** The point where a distribution function reaches p (upper tail q). */
    static double inverse(Cdf F, double p, double q, double lo, double hi) {
        if (Double.isNaN(p + q)) return Double.NaN; if (p <= 0) return lo; if (q <= 0) return hi;
        boolean up = p > 0.5; double a = Math.max(lo, -1), b = Math.min(hi, 1);
        java.util.function.DoubleUnaryOperator g = x -> { double[] v = F.f(x); return up ? q - v[1] : v[0] - p; };
        if (lo == Double.NEGATIVE_INFINITY) while (g.applyAsDouble(a) > 0) { b = a; a *= 2; if (a < -1e300) return lo; }
        if (hi == Double.POSITIVE_INFINITY) while (g.applyAsDouble(b) < 0) { a = b; b *= 2; if (b > 1e300) return hi; }
        double fa = g.applyAsDouble(a), fb = g.applyAsDouble(b); if (fa == 0) return a; if (fb == 0) return b;
        // Brent
        double c = a, fc = fa, d = b - a, e = d;
        for (int i = 0; i < 500; i++) {
            if ((fb > 0) == (fc > 0)) { c = a; fc = fa; d = e = b - a; }
            if (Math.abs(fc) < Math.abs(fb)) { a = b; b = c; c = a; fa = fb; fb = fc; fc = fa; }
            double tol = 2 * Math.ulp(b) + 1e-300, m = (c - b) / 2; if (Math.abs(m) <= tol || fb == 0) return b;
            if (Math.abs(e) >= tol && Math.abs(fa) > Math.abs(fb)) {
                double s = fb / fa, pp, qq; if (a == c) { pp = 2 * m * s; qq = 1 - s; } else { double u = fa / fc, r = fb / fc; pp = s * (2 * m * u * (u - r) - (b - a) * (r - 1)); qq = (u - 1) * (r - 1) * (s - 1); }
                if (pp > 0) qq = -qq; pp = Math.abs(pp);
                if (2 * pp < Math.min(3 * m * qq - Math.abs(tol * qq), Math.abs(e * qq))) { e = d; d = pp / qq; } else { d = m; e = m; }
            } else { d = m; e = m; }
            a = b; fa = fb; b += Math.abs(d) > tol ? d : (m > 0 ? tol : -tol); fb = g.applyAsDouble(b);
        }
        return b;
    }
    static double normInv(double p, double q) {
        double x = inverse(Fun::normCdf, p, q, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY); return x;
    }
}
