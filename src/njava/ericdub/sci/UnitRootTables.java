package njava.ericdub.sci;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.SplittableRandom;
import java.util.stream.IntStream;

/**
 * Simulates the distributions of the Dickey-Fuller tests (with 0 to 3 deterministic terms) and of the
 * cointegration test in an error correction equation (1 to 12 variables), and writes them as response
 * surfaces quantile = a + b/T + c/T^2 + d/T^3. The tables of ÉricDub come from this program; the published
 * tables that Grocer uses are not part of the package, because their authors ask for a written consent.
 */
public final class UnitRootTables {
    private UnitRootTables() {}
    private static final int[] SIZES = {25, 30, 35, 40, 50, 60, 80, 100, 150, 250, 500, 1000};
    private static final int VARS = 12;

    /** The 221 probabilities of the tables. */
    static double[] probs() {
        double[] p = new double[221]; int n = 0;
        for (double v : new double[]{0.0001, 0.0002, 0.0005}) p[n++] = v;
        for (int i = 1; i < 10; i++) p[n++] = i / 1000.0;
        for (int i = 2; i <= 198; i++) p[n++] = i * 5 / 1000.0;
        for (int i = 991; i < 1000; i++) p[n++] = i / 1000.0;
        for (double v : new double[]{0.9995, 0.9998, 0.9999}) p[n++] = v;
        return p;
    }

    /** One draw: for each deterministic part d and number of variables k, the t statistic; then T(rho-1) for k = 1. */
    private static void draw(SplittableRandom g, int T, double[][] det, double[] x, double[] m, float[][] out, int at) {
        int nx = 2 * (VARS - 1), w = 3 + nx + 2; // deterministic terms, (level, difference) of each x, lagged y, change of y
        for (int j = 0; j < VARS; j++) {
            int lev = j == 0 ? 3 + nx : 3 + 2 * (j - 1), dif = lev + 1; double s = 0;
            for (int t = 0; t < T; t++) { double e = g.nextGaussian(); x[lev * T + t] = s; x[dif * T + t] = e; s += e; }
        }
        for (int d = 0; d < 3; d++) System.arraycopy(det[d], 0, x, d * T, T);
        double[] c = new double[w * w];
        for (int i = 0; i < w; i++) for (int j = 0; j <= i; j++) { double s = 0; int a = i * T, b = j * T; for (int t = 0; t < T; t++) s += x[a + t] * x[b + t]; c[i * w + j] = s; }
        for (int d = 0; d < 4; d++) {
            // the d deterministic terms are swept out one after the other; the others wait
            if (d > 0) sweep(c, w, d - 1, d);
            System.arraycopy(c, 0, m, 0, c.length); int h = d;
            for (int k = 1; k <= VARS; k++) {
                if (k > 1) { sweep(m, w, 3 + 2 * (k - 2), 3 + 2 * (k - 2) + 1); sweep(m, w, 4 + 2 * (k - 2), 4 + 2 * (k - 2) + 1); }
                int y = w - 2, z = w - 1; double yy = m[y * w + y], zy = m[z * w + y], zz = m[z * w + z]; int df = T - (d + 2 * k - 1);
                double b = zy / yy, rss = zz - b * zy;
                out[d * VARS + k - 1][at] = (float) (df < 1 ? 0 : b / Math.sqrt(rss / df / yy));
                if (k == 1) out[4 * VARS + d][at] = (float) (T * b);
            }
        }
    }
    private static void sweep(double[] c, int w, int p, int from) {
        double q = c[p * w + p]; if (!(q > 0)) return;
        for (int i = Math.max(p + 1, from); i < w; i++) { double f = c[i * w + p] / q; if (f != 0) for (int j = Math.max(p + 1, from); j <= i; j++) c[i * w + j] -= f * c[j * w + p]; }
    }

    /** Quantiles [size][case][probability]. */
    static double[][][] simulate(int draws, long seed) {
        double[] p = probs(); double[][][] q = new double[SIZES.length][4 * VARS + 4][];
        for (int s = 0; s < SIZES.length; s++) {
            int T = SIZES[s], parts = 64, each = draws / parts; float[][] out = new float[4 * VARS + 4][each * parts]; double[][] det = new double[3][T];
            for (int t = 0; t < T; t++) { double u = (2.0 * t - T + 1) / T; det[0][t] = 1; det[1][t] = u; det[2][t] = u * u; }
            SplittableRandom g0 = new SplittableRandom(seed + s); SplittableRandom[] g = new SplittableRandom[parts]; for (int i = 0; i < parts; i++) g[i] = g0.split();
            IntStream.range(0, parts).parallel().forEach(i -> { int w = 3 + 2 * (VARS - 1) + 2; double[] x = new double[w * T], m = new double[w * w]; for (int r = 0; r < each; r++) draw(g[i], T, det, x, m, out, i * each + r); });
            double[][] qs = q[s]; IntStream.range(0, out.length).parallel().forEach(i -> { Arrays.sort(out[i]); qs[i] = new double[p.length]; for (int j = 0; j < p.length; j++) { double at = p[j] * (each * parts) - 0.5; int lo = (int) Math.floor(at); double f = at - lo; qs[i][j] = out[i][lo] * (1 - f) + out[i][lo + 1] * f; } });
        }
        return q;
    }

    /** Least squares of the quantiles on powers of 1/n, larger samples having more weight: the coefficients and the residual error. */
    private static double[] fit(double[] n, double[] y) {
        int c = 4; Num x = new Num(n.length, c), z = new Num(n.length, 1);
        for (int i = 0; i < n.length; i++) { double w = Math.sqrt(n[i]); for (int j = 0; j < c; j++) x.re[i + j * n.length] = w * Math.pow(1 / n[i], j); z.re[i] = w * y[i]; }
        double[] b = Lin.solve(x, z).re, r = Arrays.copyOf(b, c + 1); double s = 0;
        for (int i = 0; i < n.length; i++) { double e = y[i]; for (int j = 0; j < c; j++) e -= b[j] * Math.pow(1 / n[i], j); s += e * e; }
        r[c] = Math.sqrt(s / (n.length - c)); return r;
    }
    private static void line(StringBuilder b, String name, int r, int c, double[] v) { b.append(name).append("|D|").append(r).append('x').append(c).append('|'); for (int i = 0; i < v.length; i++) b.append(i > 0 ? " " : "").append(Double.isNaN(v[i]) ? "Nan" : String.valueOf((float) v[i])); b.append('\n'); }

    /** Writes all the tables in a folder. */
    public static void write(Path dir, int draws, long seed) throws IOException {
        double[] p = probs(); double[][][] q = simulate(draws, seed); String[] det = {"nc", "c", "ct", "ctt"}; Files.createDirectories(dir.resolve("dbecm"));
        double[] pn = Arrays.copyOf(p, 442); for (int i = 0; i < 221; i++) pn[221 + i] = Fun.normInv(p[i], 1 - p[i]);
        StringBuilder b = new StringBuilder("ericdub-data 1\ndf_probs|D|221x2|"); for (int i = 0; i < 442; i++) b.append(i > 0 ? " " : "").append(pn[i]); Files.writeString(dir.resolve("df_probs.dat"), b.append('\n'));
        double[] n = new double[SIZES.length]; for (int s = 0; s < n.length; s++) n[s] = SIZES[s];
        b = new StringBuilder("ericdub-data 1\n");
        for (int z = 0; z < 2; z++) for (int d = 0; d < 4; d++) {
            double[] v = new double[222 * 5]; double[] head = {1, 4, d + 1, 20, Double.NaN}; for (int j = 0; j < 5; j++) v[222 * j] = head[j];
            for (int i = 0; i < 221; i++) { double[] y = new double[n.length]; for (int s = 0; s < n.length; s++) y[s] = q[s][z == 0 ? d * VARS : 4 * VARS + d][i]; double[] f = fit(n, y); for (int j = 0; j < 5; j++) v[222 * j + 1 + i] = f[j]; }
            smooth(v, p); line(b, z == 0 ? "df" + det[d] : "dfa" + det[d], 222, 5, v);
        }
        Files.writeString(dir.resolve("df_tables.dat"), b);
        for (int k = 1; k <= VARS; k++) for (int d = 0; d < 4; d++) {
            double[][] th = new double[5][222]; int h = d + 2 * k - 1, first = 0; while (SIZES[first] - h < 12) first++; int m = SIZES.length - first;
            for (int i = 0; i < 221; i++) { double[] y = new double[m], a = new double[m]; for (int s = 0; s < m; s++) { y[s] = q[first + s][d * VARS + k - 1][i]; a[s] = SIZES[first + s] - h; } double[] f = fit(a, y); for (int j = 0; j < 4; j++) th[j][i + 1] = f[j]; }
            b = new StringBuilder("ericdub-data 1\n"); for (int j = 0; j < 5; j++) line(b, "theta_" + j, 222, 1, th[j]); double[] pp = new double[222]; System.arraycopy(p, 0, pp, 1, 221); line(b, "p", 222, 1, pp);
            Files.writeString(dir.resolve("dbecm/ecm" + k + det[d] + ".dat"), b);
        }
        double[] ip = new double[48], ik = new double[48], it = new double[48]; for (int i = 0; i < 48; i++) { ip[i] = i % 4; ik[i] = i / 4 + 1; it[i] = 6; }
        b = new StringBuilder("ericdub-data 1\n"); line(b, "index_p", 48, 1, ip); line(b, "index_k", 48, 1, ik); line(b, "index_Ta", 48, 1, it); Files.writeString(dir.resolve("dbecm/ecm_index_Ta.dat"), b);
    }
    /** The weights (standard errors of the quantiles) are averaged over neighbours. */
    private static void smooth(double[] v, double[] p) {
        double[] w = Arrays.copyOfRange(v, 222 * 4 + 1, 222 * 5); for (int i = 0; i < 221; i++) { double s = 0; int c = 0; for (int j = Math.max(0, i - 4); j <= Math.min(220, i + 4); j++) { s += w[j] * w[j]; c++; } v[222 * 4 + 1 + i] = Math.sqrt(s / c); }
    }
    public static void main(String[] a) throws IOException { write(Path.of(a[0]), a.length > 1 ? Integer.parseInt(a[1]) : 1000000, 20261226L); }
}
