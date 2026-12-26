package njava.ericdub.sci;

/**
 * Random numbers identical, draw by draw, to those of Scilab's grand (Mersenne twister and the RANLIB algorithms of
 * Ahrens, Dieter, Cheng, Kachitvichyanukul and Schmeiser) and rand, so that simulations can be repeated and compared.
 */
public final class Random {
    private static final int N = 624, M = 397;
    private final int[] mt = new int[N];
    private int mti;
    public Random() { seed(5489); }
    public void seed(double s) {
        mt[0] = (int) (long) s;
        for (mti = 1; mti < N; mti++) mt[mti] = 1812433253 * (mt[mti - 1] ^ (mt[mti - 1] >>> 30)) + mti;
        aa = aaa = 0; oldP = muprev = muold = -1e37; oldN = Integer.MIN_VALUE;
    }
    void state(double[] st) { mti = (int) st[0]; for (int i = 0; i < N; i++) mt[i] = (int) (long) st[i + 1]; }
    double[] state() { double[] s = new double[N + 1]; s[0] = mti; for (int i = 0; i < N; i++) s[i + 1] = mt[i] & 0xffffffffL; return s; }
    long bits() {
        if (mti >= N) {
            for (int k = 0; k < N; k++) { int y = (mt[k] & 0x80000000) | (mt[(k + 1) % N] & 0x7fffffff); mt[k] = mt[(k + M) % N] ^ (y >>> 1) ^ ((y & 1) != 0 ? 0x9908b0df : 0); }
            mti = 0;
        }
        int y = mt[mti++]; y ^= y >>> 11; y ^= (y << 7) & 0x9d2c5680; y ^= (y << 15) & 0xefc60000; y ^= y >>> 18;
        return y & 0xffffffffL;
    }
    /** Uniform on [0, 1). */
    public double unit() { return bits() * 2.3283064365386963e-10; }
    double integer(double a, double b) {
        double n = b - a + 1; if (n == 1) return a;
        double r = 4294967296.0, q = Math.floor(r / n) * n; double x;
        do x = bits(); while (x >= q);
        return a + x % n;
    }

    private static final double[] A = {0.0, .3917609E-1f, .7841241E-1f, .1177699f, .1573107f, .1970991f, .2372021f, .2776904f, .3186394f, .3601299f, .4022501f, .4450965f, .4887764f, .5334097f, .5791322f, .6260990f, .6744898f, .7245144f,
        .7764218f, .8305109f, .8871466f, .9467818f, 1.009990f, 1.077516f, 1.150349f, 1.229859f, 1.318011f, 1.417797f, 1.534121f, 1.675940f, 1.862732f, 2.153875f};
    private static final double[] D = {0, 0, 0, 0, 0, .2636843f, .2425085f, .2255674f, .2116342f, .1999243f, .1899108f, .1812252f, .1736014f, .1668419f, .1607967f, .1553497f, .1504094f, .1459026f, .1417700f, .1379632f, .1344418f, .1311722f,
        .1281260f, .1252791f, .1226109f, .1201036f, .1177417f, .1155119f, .1134023f, .1114027f, .1095039f};
    private static final double[] T = {.7673828E-3f, .2306870E-2f, .3860618E-2f, .5438454E-2f, .7050699E-2f, .8708396E-2f, .1042357E-1f, .1220953E-1f, .1408125E-1f, .1605579E-1f, .1815290E-1f, .2039573E-1f, .2281177E-1f, .2543407E-1f,
        .2830296E-1f, .3146822E-1f, .3499233E-1f, .3895483E-1f, .4345878E-1f, .4864035E-1f, .5468334E-1f, .6184222E-1f, .7047983E-1f, .8113195E-1f, .9462444E-1f, .1123001f, .1364980f, .1716886f, .2276241f, .3304980f, .5847031f};
    private static final double[] H = {.3920617E-1f, .3932705E-1f, .3950999E-1f, .3975703E-1f, .4007093E-1f, .4045533E-1f, .4091481E-1f, .4145507E-1f, .4208311E-1f, .4280748E-1f, .4363863E-1f, .4458932E-1f, .4567523E-1f, .4691571E-1f,
        .4833487E-1f, .4996298E-1f, .5183859E-1f, .5401138E-1f, .5654656E-1f, .5953130E-1f, .6308489E-1f, .6737503E-1f, .7264544E-1f, .7926471E-1f, .8781922E-1f, .9930398E-1f, .1155599f, .1404344f, .1836142f, .2790016f, .7010474f};
    /** Standard normal. */
    public double normal() {
        double u = 1.0 - unit(), s = u > 0.5 ? 1 : 0, y; u = u + u - s; u = 32 * u; int i = (int) u; if (i == 32) i = 31;
        if (i != 0) {
            double ustar = u - i, aa = A[i - 1];
            while (true) {
                if (ustar > T[i - 1]) { y = aa + (ustar - T[i - 1]) * H[i - 1]; break; }
                u = unit(); double w = u * (A[i] - aa), tt = (0.5 * w + aa) * w; boolean done = false;
                while (true) { if (ustar > tt) { done = true; break; } u = unit(); if (ustar < u) break; tt = u; ustar = unit(); }
                if (done) { y = aa + w; break; }
                ustar = unit();
            }
        } else {
            i = 6; double aa = A[31];
            while (true) { u = u + u; if (u >= 1) break; aa += D[i - 1]; i++; }
            u -= 1;
            while (true) {
                double w = u * D[i - 1], tt = (0.5 * w + aa) * w; boolean done = false;
                while (true) { double us = unit(); if (us > tt) { done = true; break; } u = unit(); if (us < u) break; tt = u; }
                if (done) { y = aa + w; break; }
                u = unit();
            }
        }
        return s == 1 ? -y : y;
    }
    private static final double[] Q = {0.69314718246459960938, 0.93337368965148925781, 0.98887777328491210938, 0.99849587678909301758, 0.99982929229736328125, 0.99998331069946289062, 0.99999862909317016602, 0.99999988079071044922};
    /** Exponential with mean one. */
    public double expo() {
        double a = 0, u = unit(); if (u == 0) u = unit();
        while (true) { u += u; if (u >= 1) break; a += Q[0]; }
        u -= 1; if (u <= Q[0]) return a + u;
        int i = 1; double umin = unit(); do { umin = Math.min(umin, unit()); i++; } while (u > Q[i - 1]);
        return a + umin * Q[0];
    }
    private double aa = 0, aaa = 0, s2, s, d, q0, b, si, c;
    /** Gamma with shape a and scale one. */
    public double gamma(double a) {
        if (a != aa) {
            if (a < 1) {
                double b0 = 1.0 + 0.3678794 * a;
                while (true) {
                    double p = b0 * unit();
                    if (p < 1) { double g = Math.exp(Math.log(p) / a); if (expo() >= g) return g; }
                    else { double g = -Math.log((b0 - p) / a); if (expo() >= (1 - a) * Math.log(g)) return g; }
                }
            }
            aa = a; s2 = a - 0.5; s = Math.sqrt(s2); d = 5.65685415267944335938 - 12.0 * s;
        }
        double t = normal(), x = s + 0.5 * t; if (t >= 0) return x * x;
        double u = unit(); if (d * u <= t * t * t) return x * x;
        if (a != aaa) {
            aaa = a; double r = 1 / a;
            q0 = ((((((2.4239999765995890E-4 * r + 2.4510998628102243E-4) * r - 7.388000085484236E-5) * r + 1.44121004268527031E-3) * r + 8.01191013306379318E-3) * r + 2.083148062229156494E-2) * r + 4.166669026017189026E-2) * r;
            if (a <= 3.686) { b = 0.46299999952316284180 + s + 0.17800000309944152832 * s2; si = 1.23500001430511474609; c = 0.19499999284744262695 / s - 7.900000363588333130E-2 + 1.5999999642372131348E-1 * s; }
            else if (a <= 13.022) { b = 1.65400004386901855469 + 7.60000012814998627E-3 * s2; si = 1.67999994754791259766 / s + 0.27500000596046447754; c = 6.199999898672103882E-2 / s + 2.400000020861625671E-2; }
            else { b = 1.76999998092651367188; si = 0.75; c = 0.15150000154972076416 / s; }
        }
        if (x > 0 && Math.log(1 - u) <= quot(t)) return x * x;
        while (true) {
            double e = expo(); u = unit(); u += u - 1; t = b + Math.copySign(si * e, u); if (t < -0.7187449) continue;
            double q = quot(t); if (q <= 0) continue;
            if (q >= 15) { double z = q + e - 0.5 * t * t; if (z <= 87.49823 && c * Math.abs(u) > Math.exp(z)) continue; }
            else { double w = q > 0.5 ? Math.exp(q) - 1 : ((((1.029300037771463394E-2 * q + 4.077529907226562500E-2) * q + 0.16682900488376617432) * q + 0.49998968839645385742) * q + 1) * q; if (c * Math.abs(u) > w * Math.exp(e - 0.5 * t * t)) continue; }
            x = s + 0.5 * t; return x * x;
        }
    }
    private double quot(double t) {
        double v = t / (s + s);
        if (Math.abs(v) > 0.25) return q0 - s * t + 0.25 * t * t + (s2 + s2) * Math.log(1 + v);
        return q0 + 0.5 * t * t * ((((((0.12337949872016906738 * v - 0.13671770691871643066) * v + 0.14236569404602050781) * v - 0.16629210114479064941) * v + 0.20000620186328887939) * v - 0.25000301003456115723) * v + 0.33333331346511840820) * v;
    }
    private static final double EXPMAX = 87.498222998046875, HUGE = 1e38, TINY = 1e-37;
    /** Beta. */
    public double beta(double p, double q) {
        if (Math.min(p, q) > 1) {
            double a = Math.min(p, q), b = Math.max(p, q), al = a + b, be = Math.sqrt((al - 2) / (2 * a * b - al)), ga = a + 1 / be;
            while (true) {
                double u1 = unit(), u2 = unit(), v = be * Math.log(u1 / (1 - u1)), w = v > EXPMAX ? HUGE : Math.exp(v);
                if (w > HUGE / a) w = HUGE; else if (w != HUGE) w *= a;
                double z = u1 * u1 * u2, r = ga * v - 1.3862943649291992188, s = a + r - w;
                if (!(s + 2.6094379425048828125 >= 5 * z)) { double t = Math.log(z); if (!(s > t)) { if (al / (b + w) < TINY) continue; if (r + al * Math.log(al / (b + w)) < t) continue; } }
                return p == a ? w / (b + w) : b / (b + w);
            }
        }
        double a = Math.max(p, q), b = Math.min(p, q), al = a + b, be = 1 / b, de = 1 + a - b;
        double k1 = de * (1.3888900168240070343E-2 + 4.1666701436042785645E-2 * b) / (a * be - 0.77777802944183349609), k2 = 0.25 + (0.5 + 0.25 / de) * b, w;
        while (true) {
            double u1 = unit(), u2 = unit(), z; boolean quick = false;
            if (u1 < 0.5) { double y = u1 * u2; z = u1 * y; if (0.25 * u2 + z - y >= k1) continue; }
            else { z = u1 * u1 * u2; if (z <= 0.25) quick = true; else if (z >= k2) continue; }
            double v = be * Math.log(u1 / (1 - u1));
            if (a > 1) { w = v > EXPMAX ? HUGE : Math.exp(v); w = w > HUGE / a ? HUGE : w * a; } else if (v <= EXPMAX) w = a * Math.exp(v); else { w = v + Math.log(a); w = w > EXPMAX ? HUGE : Math.exp(w); }
            if (quick) break;
            if (al / (b + w) < TINY) continue;
            if (al * (Math.log(al / (b + w)) + v) - 1.3862943649291992188 >= Math.log(z)) break;
        }
        return p == a ? w / (b + w) : b / (b + w);
    }
    public double chi2(double df) { return 2 * gamma(df / 2); }

    private double oldP = -1e37; private int oldN = Integer.MIN_VALUE; private double p, q, xnp, ffm, fm, xnpq, p1, xm, xl, xr, cc, xll, xlr, p2, p3, p4, qn, r, g; private int m;
    /** Binomial. */
    public int binomial(int n, double pp) {
        boolean set = false; if (pp != oldP) { oldP = pp; p = Math.min(pp, 1 - pp); q = 1 - p; set = true; }
        if (set || n != oldN) {
            xnp = n * p; oldN = n;
            if (xnp < 30) { qn = Math.pow(q, n); r = p / q; g = r * (n + 1); }
            else {
                ffm = xnp + p; m = (int) ffm; fm = m; xnpq = xnp * q; p1 = (int) (2.195 * Math.sqrt(xnpq) - 4.6 * q) + 0.5; xm = fm + 0.5; xl = xm - p1; xr = xm + p1; cc = 0.134 + 20.5 / (15.3 + fm);
                double al = (ffm - xl) / (ffm - xl * p); xll = al * (1 + 0.5 * al); al = (xr - ffm) / (xr * q); xlr = al * (1 + 0.5 * al); p2 = p1 * (1 + cc + cc); p3 = p2 + cc / xll; p4 = p3 + cc / xlr;
            }
        }
        int ix;
        if (xnp < 30) {
            outer: while (true) { ix = 0; double f = qn, u = unit(); while (true) { if (u < f) break outer; if (ix > 110) continue outer; u -= f; ix++; f *= g / ix - r; } }
        } else while (true) {
            double u = unit() * p4, v = unit();
            if (u <= p1) { ix = (int) (xm - p1 * v + u); break; }
            if (u <= p2) { double x = xl + (u - p1) / cc; v = v * cc + 1 - Math.abs(xm - x) / p1; if (v > 1 || v <= 0) continue; ix = (int) x; }
            else if (u <= p3) { ix = (int) (xl + Math.log(v) / xll); if (ix < 0) continue; v *= (u - p2) * xll; }
            else { ix = (int) (xr - Math.log(v) / xlr); if (ix > n) continue; v *= (u - p3) * xlr; }
            int k = Math.abs(ix - m);
            if (!(k > 20 && k < xnpq / 2 - 1)) {
                double f = 1, r = p / q, g = (n + 1) * r; if (m < ix) for (int i = m + 1; i <= ix; i++) f *= g / i - r; else for (int i = ix + 1; i <= m; i++) f /= g / i - r;
                if (v <= f) break; continue;
            }
            double am = k / xnpq * ((k * (k / 3.0 + 0.625) + 0.1666666666666) / xnpq + 0.5), yn = -((double) k * k / (2 * xnpq)), alv = Math.log(v);
            if (alv < yn - am) break; if (alv > yn + am) continue;
            double x1 = ix + 1.0, f1 = fm + 1, z = n + 1 - fm, w = n - ix + 1.0;
            if (alv <= xm * Math.log(f1 / x1) + (n - m + 0.5) * Math.log(z / w) + (ix - m) * Math.log(w * p / (x1 * q)) + st(f1) + st(z) + st(x1) + st(w)) break;
        }
        return oldP > 0.5 ? n - ix : ix;
    }
    private static double st(double x) { double y = x * x; return (13860.0 - (462.0 - (132.0 - (99.0 - 140.0 / y) / y) / y) / y) / x / 166320.0; }

    private static final double[] FACT = {1, 1, 2, 6, 24, 120, 720, 5040, 40320, 362880};
    private double muprev = -1e37, muold = -1e37, ps, pd, om, b1, b2, c0, c1, c2, c3, pc; private int ll;
    private double px, py, fx, fy;
    private void poisF(double mu, int k, double dif) {
        if (k < 10) { px = -mu; py = Math.pow(mu, k) / FACT[k]; }
        else {
            double fk = k, del = 8.333333E-2 / fk; del -= 4.8 * del * del * del; double v = dif / fk;
            if (Math.abs(v) > 0.25) px = fk * Math.log(1 + v) - dif - del;
            else px = fk * v * v * (((((((0.125006 * v - 0.1384794) * v + 0.1421878) * v - 0.1661269) * v + 0.2000118) * v - 0.2500068) * v + 0.3333333) * v - 0.5) - del;
            py = 0.3989423 / Math.sqrt(fk);
        }
        double x = (0.5 - dif) / ps, xx = x * x; fx = -0.5 * xx; fy = om * (((c3 * xx + c2) * xx + c1) * xx + c0);
    }
    /** Poisson. */
    public int poisson(double mu) {
        if (mu < 10) {
            muprev = -1e37; double p = Math.exp(-mu), q = p, p0 = p;
            while (true) { double u = unit(); if (u <= p0) return 0; double pk = p, qk = q; for (int k = 1; k <= 35; k++) { pk = pk * mu / k; qk += pk; if (u <= qk) return k; } }
        }
        if (mu != muprev) { muprev = mu; ps = Math.sqrt(mu); pd = 6 * mu * mu; ll = (int) (mu - 1.1484); }
        double g = mu + ps * normal(), u = 0, dif = 0; int k = 0;
        if (g >= 0) { k = (int) g; if (k >= ll) return k; dif = mu - k; u = unit(); if (pd * u >= dif * dif * dif) return k; }
        if (mu != muold) { muold = mu; om = 0.3989423 / ps; b1 = 4.166667E-2 / mu; b2 = 0.3 * b1 * b1; c3 = 0.1428571 * b1 * b2; c2 = b2 - 15 * c3; c1 = b1 - 6 * b2 + 45 * c3; c0 = 1 - b1 + 3 * b2 - 15 * c3; pc = 0.1069 / mu; }
        if (g >= 0) { poisF(mu, k, dif); if (fy - u * fy <= py * Math.exp(px - fx)) return k; }
        while (true) {
            double e = expo(); u = unit(); u += u - 1; double t = 1.8 + Math.copySign(e, u); if (t <= -0.6744) continue;
            k = (int) (mu + ps * t); poisF(mu, k, mu - k); if (pc * Math.abs(u) <= py * Math.exp(px + e) - fy * Math.exp(fx + e)) return k;
        }
    }

    // ---- rand
    private int iy = 0; boolean randNormal = false; private double spare; private boolean hasSpare = false;
    void randSeed(int s) { iy = s; hasSpare = false; }
    int randSeed() { return iy; }
    double rand() { iy = iy * 843314861 + 453816693; if (iy < 0) iy = (iy + 1073741824) + 1073741824; return iy * (0.5 / 1073741824.0); }
    private boolean pair; private double kept;
    double randn() {
        if (pair) { pair = false; return kept; }
        while (true) { double a = 2 * rand() - 1, b = 2 * rand() - 1, t = a * a + b * b; if (t > 1) continue; t = Math.sqrt(-2 * Math.log(t) / t); kept = b * t; pair = true; return a * t; }
    }
}
