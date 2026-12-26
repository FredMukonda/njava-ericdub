package njava.ericdub.sci;

import java.util.Arrays;

/** The loops over dates of the Kalman filter and smoother of the dynamic factor models (SKF and FIS of Grocer), in Java for speed. */
final class Kalman {
    private Kalman() { }

    /** c = a * b, with a (r x k), b (k x c), column by column; zeros of b are skipped. */
    private static void mul(double[] a, double[] b, double[] z, int r, int k, int c) {
        Arrays.fill(z, 0, r * c, 0); int[] at = new int[k];
        for (int j = 0; j < c; j++) {
            int f = 0, o = j * r, h = j * k, u = 0; for (int l = 0; l < k; l++) if (b[l + h] != 0) at[f++] = l;
            for (; u + 3 < f; u += 4) { // four columns of a at a time
                int q0 = at[u] * r, q1 = at[u + 1] * r, q2 = at[u + 2] * r, q3 = at[u + 3] * r; double t0 = b[at[u] + h], t1 = b[at[u + 1] + h], t2 = b[at[u + 2] + h], t3 = b[at[u + 3] + h];
                for (int i = 0; i < r; i++) z[o + i] += a[q0 + i] * t0 + a[q1 + i] * t1 + a[q2 + i] * t2 + a[q3 + i] * t3;
            }
            for (; u < f; u++) { int q = at[u] * r; double t = b[at[u] + h]; for (int i = 0; i < r; i++) z[o + i] += a[q + i] * t; }
        }
    }
    /** T * S for a symmetric S, from S * T' because T has many zeros. */
    private static void left(double[] tt, double[] S, double[] z, int m) {
        double[] y = new double[m * m]; mul(S, tt, y, m, m, m); System.arraycopy(t(y, m, m), 0, z, 0, m * m);
    }
    private static double[] t(double[] a, int r, int c) {
        double[] z = new double[r * c]; for (int j = 0; j < c; j++) for (int i = 0; i < r; i++) z[j + i * c] = a[i + j * r]; return z;
    }
    /** z = (a + a') / 2 in place. */
    private static void even(double[] a, int n) {
        for (int j = 0; j < n; j++) for (int i = 0; i < j; i++) a[i + j * n] = a[j + i * n] = 0.5 * (a[i + j * n] + a[j + i * n]);
    }
    private static void put(double[] from, double[] to, int at) { System.arraycopy(from, 0, to, at * from.length, from.length); }
    private static double[] take(Num from, int n, int at) { return Arrays.copyOfRange(from.re, n * at, n * (at + 1)); }
    private static Num cube(double[] a, int m, int n) { Num z = new Num(m, m * n, a); z.nd = new int[]{m, m, n}; return z; }

    /** [Am, Pm, AmU, PmU, loglik, KZ] of (Y, Z, R, T, Q, A_0, P_0). */
    static Val[] filter(Num Y, Num Z, Num R, Num T, Num Q, Num A0, Num P0) {
        int n = Z.r, m = Z.c, nobs = Y.c, mm = m * m;
        double[] am = new double[m * nobs], amu = new double[m * (nobs + 1)], pm = new double[Math.multiplyExact(mm, nobs)], pmu = new double[Math.multiplyExact(mm, nobs + 1)];
        double[] au = A0.re.clone(), pu = P0.re.clone(), tt = t(T.re, m, m), w = new double[mm], a = new double[m], p = new double[mm], kz = new double[mm];
        put(au, amu, 0); put(pu, pmu, 0); double like = 0;
        for (int s = 0; s < nobs; s++) {
            mul(T.re, au, a, m, m, 1); left(tt, pu, w, m); mul(w, tt, p, m, m, m);
            for (int i = 0; i < mm; i++) p[i] += Q.re[i]; even(p, m);
            int[] ix = new int[n]; int k = 0; for (int i = 0; i < n; i++) if (!Double.isNaN(Y.re[i + s * n])) ix[k++] = i;
            if (k == 0) { au = a.clone(); pu = p.clone(); if (s == nobs - 1) Arrays.fill(kz, 0); }
            else {
                double[] z = new double[k * m], zt; for (int j = 0; j < m; j++) for (int i = 0; i < k; i++) z[i + j * k] = Z.re[ix[i] + j * n]; zt = t(z, k, m);
                double[] pz = new double[m * k], zpz = new double[k * k], pzf = new double[m * k], v = new double[k], fv = new double[k];
                mul(p, zt, pz, m, m, k); mul(z, pz, zpz, k, m, k); even(zpz, k);
                for (int j = 0; j < k; j++) for (int i = 0; i < k; i++) zpz[i + j * k] += R.re[ix[i] + ix[j] * n];
                Num f = Lin.inv(new Num(k, k, zpz)); mul(pz, f.re, pzf, m, k, k); mul(z, a, v, k, m, 1);
                for (int i = 0; i < k; i++) v[i] = Y.re[ix[i] + s * n] - v[i];
                au = new double[m]; mul(pzf, v, au, m, k, 1); for (int i = 0; i < m; i++) au[i] += a[i];
                pu = new double[mm]; mul(pzf, t(pz, m, k), pu, m, k, m); for (int i = 0; i < mm; i++) pu[i] = p[i] - pu[i]; even(pu, m);
                mul(f.re, v, fv, k, k, 1); double q = 0; for (int i = 0; i < k; i++) q += v[i] * fv[i];
                like += 0.5 * (Math.log(Lin.det(f)[0]) - q);
                if (s == nobs - 1) mul(pzf, z, kz, m, k, m);
            }
            put(a, am, s); put(p, pm, s); put(au, amu, s + 1); put(pu, pmu, s + 1);
        }
        return new Val[]{new Num(m, nobs, am), cube(pm, m, nobs), new Num(m, nobs + 1, amu), cube(pmu, m, nobs + 1), new Num(like), new Num(m, m, kz)};
    }

    /** The transpose of lsq(P, T * PU), P symmetric: by Cholesky when P is far from singular. */
    private static double[] gain(double[] P, double[] tt, double[] PU, int m) {
        double[] b = new double[m * m], l = P.clone(); left(tt, PU, b, m); double lo = Double.MAX_VALUE, hi = 0; boolean ok = true;
        for (int j = 0; j < m && ok; j++) {
            double d = l[j + j * m]; if (!(d > 0)) { ok = false; break; } lo = Math.min(lo, d); hi = Math.max(hi, P[j + j * m]); d = Math.sqrt(d);
            for (int i = j; i < m; i++) l[i + j * m] /= d;
            for (int c = j + 1; c < m; c++) { double x = l[c + j * m]; if (x != 0) for (int i = c; i < m; i++) l[i + c * m] -= l[i + j * m] * x; }
        }
        if (!ok || lo < 1e-10 * hi) return t(Ops.mul(Lin.pinv(new Num(m, m, P), -1), new Num(m, m, b)).re, m, m);
        for (int c = 0; c < m; c++) {
            int o = c * m;
            for (int k = 0; k < m; k++) { double x = b[o + k] /= l[k + k * m]; if (x != 0) for (int i = k + 1; i < m; i++) b[o + i] -= x * l[i + k * m]; }
            for (int k = m - 1; k >= 0; k--) { double x = b[o + k]; for (int i = k + 1; i < m; i++) x -= l[i + k * m] * b[o + i]; b[o + k] = x / l[k + k * m]; }
        }
        return t(b, m, m);
    }

    /** [AmT, PmT, PmT_1] of (T, KZ, Am, Pm, AmU, PmU). */
    static Val[] smoother(Num T, Num KZ, Num Am, Num Pm, Num AmU, Num PmU) {
        int m = Am.r, nobs = Am.c, mm = m * m; double[] tt = t(T.re, m, m), at = new double[m * (nobs + 1)], pt = new double[mm * (nobs + 1)], p1 = new double[mm * nobs];
        double[] a = take(AmU, m, nobs), p = take(PmU, mm, nobs), w = new double[mm], x = new double[mm], q = new double[mm]; put(a, at, nobs); put(p, pt, nobs);
        for (int i = 0; i < mm; i++) x[i] = -KZ.re[i]; for (int i = 0; i < m; i++) x[i * (m + 1)] += 1;
        double[] pu = take(PmU, mm, nobs - 1), one = new double[mm]; mul(x, T.re, w, m, m, m); mul(w, pu, one, m, m, m); put(one, p1, nobs - 1);
        double[] j2 = gain(take(Pm, mm, nobs - 1), tt, pu, m);
        for (int s = nobs - 1; s >= 0; s--) { // the dates s + 1 of the program of Grocer
            double[] j1 = j2, au = take(AmU, m, s), ta = new double[m], d = new double[m], pmu = take(PmU, mm, s), pm = take(Pm, mm, s), j1t = t(j1, m, m);
            mul(T.re, au, ta, m, m, 1); for (int i = 0; i < m; i++) ta[i] = a[i] - ta[i]; mul(j1, ta, d, m, m, 1); a = new double[m]; for (int i = 0; i < m; i++) a[i] = au[i] + d[i];
            for (int i = 0; i < mm; i++) x[i] = p[i] - pm[i]; mul(j1, x, w, m, m, m); mul(w, j1t, q, m, m, m); p = new double[mm]; for (int i = 0; i < mm; i++) p[i] = pmu[i] + q[i];
            put(a, at, s); put(p, pt, s); if (s == 0) break;
            j2 = gain(take(Pm, mm, s - 1), tt, take(PmU, mm, s - 1), m);
            left(tt, pmu, w, m); for (int i = 0; i < mm; i++) x[i] = one[i] - w[i]; mul(j1, x, w, m, m, m); for (int i = 0; i < mm; i++) w[i] += pmu[i];
            one = new double[mm]; mul(w, t(j2, m, m), one, m, m, m); put(one, p1, s - 1);
        }
        return new Val[]{new Num(m, nobs + 1, at), cube(pt, m, nobs + 1), cube(p1, m, nobs)};
    }

    /**
     * [f, z, fz]: the filter of the qualitative Markov-switching models from the second date on.
     * x (dates x quantiles * variables), px (quantiles x variables x states), pz (states x states), power (by date).
     */
    static Val[] switching(Num x, Num px, Num pz, Num power, Num f0, Num z0, Num fz0, int nq, int nv, int ns) {
        int nf = x.r; double[] f = f0.re.clone(), z = z0.re.clone(), fz = fz0.re.clone(), w = new double[ns * ns], like = new double[nf * ns], p = new double[nf]; Arrays.fill(like, 1);
        for (int s = 0; s < ns; s++) for (int v = 0; v < nv; v++) { // the probability of what is observed in each state, one column at a time
            Arrays.fill(p, 0); for (int q = 0; q < nq; q++) { double b = px.re[q + nq * (v + nv * s)]; int o = (q + v * nq) * nf; for (int t = 0; t < nf; t++) p[t] += x.re[o + t] * b; }
            int o = s * nf; for (int t = 0; t < nf; t++) like[o + t] *= p[t] == 0 ? 1 : p[t];
        }
        for (int t = 1; t < nf; t++) {
            double e = power.re[t], sum = 0; if (t == 1 || e != power.re[t - 1]) for (int i = 0; i < w.length; i++) w[i] = e == 1 ? pz.re[i] : Math.pow(pz.re[i], e);
            for (int s = 0; s < ns; s++) {
                double a = 0; for (int k = 0; k < ns; k++) a += w[s + k * ns] * z[k + (t - 1) * ns];
                fz[s + t * ns] = a; sum += z[s + t * ns] = a * like[t + s * nf];
            }
            f[t] = sum; for (int s = 0; s < ns; s++) z[s + t * ns] /= sum;
        }
        return new Val[]{new Num(f0.r, f0.c, f), new Num(ns, nf, z), new Num(ns, nf, fz)};
    }
}
