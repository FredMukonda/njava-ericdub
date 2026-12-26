package njava.ericdub.sci;

/** Eigenvalues and eigenvectors of a real square matrix, after the public domain JAMA library (EISPACK algorithms). */
final class Eig {
    final int n; final double[] d, e; final double[][] v; private double[][] H; private double[] ort;
    Eig(double[][] A, boolean sym) {
        n = A.length; v = new double[n][n]; d = new double[n]; e = new double[n];
        if (sym) { for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) v[i][j] = A[i][j]; tred2(); tql2(); }
        else { H = new double[n][n]; ort = new double[n]; for (int i = 0; i < n; i++) H[i] = A[i].clone(); orthes(); hqr2(); }
    }
    private void tred2() {
        for (int j = 0; j < n; j++) d[j] = v[n - 1][j];
        for (int i = n - 1; i > 0; i--) {
            double scale = 0, h = 0; for (int k = 0; k < i; k++) scale += Math.abs(d[k]);
            if (scale == 0) { e[i] = d[i - 1]; for (int j = 0; j < i; j++) { d[j] = v[i - 1][j]; v[i][j] = 0; v[j][i] = 0; } }
            else {
                for (int k = 0; k < i; k++) { d[k] /= scale; h += d[k] * d[k]; }
                double f = d[i - 1], g = Math.sqrt(h); if (f > 0) g = -g; e[i] = scale * g; h -= f * g; d[i - 1] = f - g; for (int j = 0; j < i; j++) e[j] = 0;
                for (int j = 0; j < i; j++) { f = d[j]; v[j][i] = f; g = e[j] + v[j][j] * f; for (int k = j + 1; k <= i - 1; k++) { g += v[k][j] * d[k]; e[k] += v[k][j] * f; } e[j] = g; }
                f = 0; for (int j = 0; j < i; j++) { e[j] /= h; f += e[j] * d[j]; } double hh = f / (h + h); for (int j = 0; j < i; j++) e[j] -= hh * d[j];
                for (int j = 0; j < i; j++) { f = d[j]; g = e[j]; for (int k = j; k <= i - 1; k++) v[k][j] -= f * e[k] + g * d[k]; d[j] = v[i - 1][j]; v[i][j] = 0; }
            }
            d[i] = h;
        }
        for (int i = 0; i < n - 1; i++) {
            v[n - 1][i] = v[i][i]; v[i][i] = 1; double h = d[i + 1];
            if (h != 0) { for (int k = 0; k <= i; k++) d[k] = v[k][i + 1] / h; for (int j = 0; j <= i; j++) { double g = 0; for (int k = 0; k <= i; k++) g += v[k][i + 1] * v[k][j]; for (int k = 0; k <= i; k++) v[k][j] -= g * d[k]; } }
            for (int k = 0; k <= i; k++) v[k][i + 1] = 0;
        }
        for (int j = 0; j < n; j++) { d[j] = v[n - 1][j]; v[n - 1][j] = 0; } v[n - 1][n - 1] = 1; e[0] = 0;
    }
    private void tql2() {
        for (int i = 1; i < n; i++) e[i - 1] = e[i]; e[n - 1] = 0; double f = 0, tst1 = 0, eps = Math.pow(2, -52);
        for (int l = 0; l < n; l++) {
            tst1 = Math.max(tst1, Math.abs(d[l]) + Math.abs(e[l])); int m = l; while (m < n) { if (Math.abs(e[m]) <= eps * tst1) break; m++; }
            if (m > l) do {
                double g = d[l], p = (d[l + 1] - g) / (2 * e[l]), r = Fun.hyp(p, 1); if (p < 0) r = -r; d[l] = e[l] / (p + r); d[l + 1] = e[l] * (p + r); double dl1 = d[l + 1], h = g - d[l]; for (int i = l + 2; i < n; i++) d[i] -= h; f += h;
                p = d[m]; double c = 1, c2 = c, c3 = c, el1 = e[l + 1], s = 0, s2 = 0;
                for (int i = m - 1; i >= l; i--) { c3 = c2; c2 = c; s2 = s; g = c * e[i]; h = c * p; r = Fun.hyp(p, e[i]); e[i + 1] = s * r; s = e[i] / r; c = p / r; p = c * d[i] - s * g; d[i + 1] = h + s * (c * g + s * d[i]); for (int k = 0; k < n; k++) { h = v[k][i + 1]; v[k][i + 1] = s * v[k][i] + c * h; v[k][i] = c * v[k][i] - s * h; } }
                p = -s * s2 * c3 * el1 * e[l] / dl1; e[l] = s * p; d[l] = c * p;
            } while (Math.abs(e[l]) > eps * tst1);
            d[l] += f; e[l] = 0;
        }
        for (int i = 0; i < n - 1; i++) { int k = i; double p = d[i]; for (int j = i + 1; j < n; j++) if (d[j] < p) { k = j; p = d[j]; } if (k != i) { d[k] = d[i]; d[i] = p; for (int j = 0; j < n; j++) { p = v[j][i]; v[j][i] = v[j][k]; v[j][k] = p; } } }
    }
    private void orthes() {
        int low = 0, high = n - 1;
        for (int m = low + 1; m <= high - 1; m++) {
            double scale = 0; for (int i = m; i <= high; i++) scale += Math.abs(H[i][m - 1]);
            if (scale != 0) {
                double h = 0; for (int i = high; i >= m; i--) { ort[i] = H[i][m - 1] / scale; h += ort[i] * ort[i]; } double g = Math.sqrt(h); if (ort[m] > 0) g = -g; h -= ort[m] * g; ort[m] -= g;
                for (int j = m; j < n; j++) { double f = 0; for (int i = high; i >= m; i--) f += ort[i] * H[i][j]; f /= h; for (int i = m; i <= high; i++) H[i][j] -= f * ort[i]; }
                for (int i = 0; i <= high; i++) { double f = 0; for (int j = high; j >= m; j--) f += ort[j] * H[i][j]; f /= h; for (int j = m; j <= high; j++) H[i][j] -= f * ort[j]; }
                ort[m] = scale * ort[m]; H[m][m - 1] = scale * g;
            }
        }
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) v[i][j] = i == j ? 1 : 0;
        for (int m = high - 1; m >= low + 1; m--) if (H[m][m - 1] != 0) { for (int i = m + 1; i <= high; i++) ort[i] = H[i][m - 1]; for (int j = m; j <= high; j++) { double g = 0; for (int i = m; i <= high; i++) g += ort[i] * v[i][j]; g = (g / ort[m]) / H[m][m - 1]; for (int i = m; i <= high; i++) v[i][j] += g * ort[i]; } }
    }
    private double cr, ci;
    private void cdiv(double xr, double xi, double yr, double yi) { double r, q; if (Math.abs(yr) > Math.abs(yi)) { r = yi / yr; q = yr + r * yi; cr = (xr + r * xi) / q; ci = (xi - r * xr) / q; } else { r = yr / yi; q = yi + r * yr; cr = (r * xr + xi) / q; ci = (r * xi - xr) / q; } }
    private void hqr2() {
        int nn = n, n1 = nn - 1, low = 0, high = nn - 1; double eps = Math.pow(2, -52), exshift = 0, p = 0, q = 0, r = 0, s = 0, z = 0, t, w, x, y, norm = 0;
        for (int i = 0; i < nn; i++) for (int j = Math.max(i - 1, 0); j < nn; j++) norm += Math.abs(H[i][j]);
        int iter = 0;
        while (n1 >= low) {
            int l = n1; while (l > low) { s = Math.abs(H[l - 1][l - 1]) + Math.abs(H[l][l]); if (s == 0) s = norm; if (Math.abs(H[l][l - 1]) < eps * s) break; l--; }
            if (l == n1) { H[n1][n1] += exshift; d[n1] = H[n1][n1]; e[n1] = 0; n1--; iter = 0; }
            else if (l == n1 - 1) {
                w = H[n1][n1 - 1] * H[n1 - 1][n1]; p = (H[n1 - 1][n1 - 1] - H[n1][n1]) / 2; q = p * p + w; z = Math.sqrt(Math.abs(q)); H[n1][n1] += exshift; H[n1 - 1][n1 - 1] += exshift; x = H[n1][n1];
                if (q >= 0) {
                    z = p >= 0 ? p + z : p - z; d[n1 - 1] = x + z; d[n1] = d[n1 - 1]; if (z != 0) d[n1] = x - w / z; e[n1 - 1] = 0; e[n1] = 0; x = H[n1][n1 - 1]; s = Math.abs(x) + Math.abs(z); p = x / s; q = z / s; r = Math.sqrt(p * p + q * q); p /= r; q /= r;
                    for (int j = n1 - 1; j < nn; j++) { z = H[n1 - 1][j]; H[n1 - 1][j] = q * z + p * H[n1][j]; H[n1][j] = q * H[n1][j] - p * z; }
                    for (int i = 0; i <= n1; i++) { z = H[i][n1 - 1]; H[i][n1 - 1] = q * z + p * H[i][n1]; H[i][n1] = q * H[i][n1] - p * z; }
                    for (int i = low; i <= high; i++) { z = v[i][n1 - 1]; v[i][n1 - 1] = q * z + p * v[i][n1]; v[i][n1] = q * v[i][n1] - p * z; }
                } else { d[n1 - 1] = x + p; d[n1] = x + p; e[n1 - 1] = z; e[n1] = -z; }
                n1 -= 2; iter = 0;
            } else {
                x = H[n1][n1]; y = 0; w = 0; if (l < n1) { y = H[n1 - 1][n1 - 1]; w = H[n1][n1 - 1] * H[n1 - 1][n1]; }
                if (iter == 10) { exshift += x; for (int i = low; i <= n1; i++) H[i][i] -= x; s = Math.abs(H[n1][n1 - 1]) + Math.abs(H[n1 - 1][n1 - 2]); x = y = 0.75 * s; w = -0.4375 * s * s; }
                if (iter == 30) { s = (y - x) / 2; s = s * s + w; if (s > 0) { s = Math.sqrt(s); if (y < x) s = -s; s = x - w / ((y - x) / 2 + s); for (int i = low; i <= n1; i++) H[i][i] -= s; exshift += s; x = y = w = 0.964; } }
                iter++; if (iter > 10000) throw new SciError("spec: Convergence problem.", 24);
                int m = n1 - 2; while (m >= l) { z = H[m][m]; r = x - z; s = y - z; p = (r * s - w) / H[m + 1][m] + H[m][m + 1]; q = H[m + 1][m + 1] - z - r - s; r = H[m + 2][m + 1]; s = Math.abs(p) + Math.abs(q) + Math.abs(r); p /= s; q /= s; r /= s; if (m == l) break; if (Math.abs(H[m][m - 1]) * (Math.abs(q) + Math.abs(r)) < eps * (Math.abs(p) * (Math.abs(H[m - 1][m - 1]) + Math.abs(z) + Math.abs(H[m + 1][m + 1])))) break; m--; }
                for (int i = m + 2; i <= n1; i++) { H[i][i - 2] = 0; if (i > m + 2) H[i][i - 3] = 0; }
                for (int k = m; k <= n1 - 1; k++) {
                    boolean notlast = k != n1 - 1; if (k != m) { p = H[k][k - 1]; q = H[k + 1][k - 1]; r = notlast ? H[k + 2][k - 1] : 0; x = Math.abs(p) + Math.abs(q) + Math.abs(r); if (x == 0) continue; p /= x; q /= x; r /= x; }
                    s = Math.sqrt(p * p + q * q + r * r); if (p < 0) s = -s;
                    if (s != 0) {
                        if (k != m) H[k][k - 1] = -s * x; else if (l != m) H[k][k - 1] = -H[k][k - 1]; p += s; x = p / s; y = q / s; z = r / s; q /= p; r /= p;
                        for (int j = k; j < nn; j++) { p = H[k][j] + q * H[k + 1][j]; if (notlast) { p += r * H[k + 2][j]; H[k + 2][j] -= p * z; } H[k][j] -= p * x; H[k + 1][j] -= p * y; }
                        for (int i = 0; i <= Math.min(n1, k + 3); i++) { p = x * H[i][k] + y * H[i][k + 1]; if (notlast) { p += z * H[i][k + 2]; H[i][k + 2] -= p * r; } H[i][k] -= p; H[i][k + 1] -= p * q; }
                        for (int i = low; i <= high; i++) { p = x * v[i][k] + y * v[i][k + 1]; if (notlast) { p += z * v[i][k + 2]; v[i][k + 2] -= p * r; } v[i][k] -= p; v[i][k + 1] -= p * q; }
                    }
                }
            }
        }
        if (norm == 0) return;
        for (n1 = nn - 1; n1 >= 0; n1--) {
            p = d[n1]; q = e[n1];
            if (q == 0) {
                int l = n1; H[n1][n1] = 1;
                for (int i = n1 - 1; i >= 0; i--) {
                    w = H[i][i] - p; r = 0; for (int j = l; j <= n1; j++) r += H[i][j] * H[j][n1];
                    if (e[i] < 0) { z = w; s = r; } else { l = i; if (e[i] == 0) H[i][n1] = w != 0 ? -r / w : -r / (eps * norm); else { x = H[i][i + 1]; y = H[i + 1][i]; q = (d[i] - p) * (d[i] - p) + e[i] * e[i]; t = (x * s - z * r) / q; H[i][n1] = t; H[i + 1][n1] = Math.abs(x) > Math.abs(z) ? (-r - w * t) / x : (-s - y * t) / z; }
                        t = Math.abs(H[i][n1]); if ((eps * t) * t > 1) for (int j = i; j <= n1; j++) H[j][n1] /= t; }
                }
            } else if (q < 0) {
                int l = n1 - 1; if (Math.abs(H[n1][n1 - 1]) > Math.abs(H[n1 - 1][n1])) { H[n1 - 1][n1 - 1] = q / H[n1][n1 - 1]; H[n1 - 1][n1] = -(H[n1][n1] - p) / H[n1][n1 - 1]; } else { cdiv(0, -H[n1 - 1][n1], H[n1 - 1][n1 - 1] - p, q); H[n1 - 1][n1 - 1] = cr; H[n1 - 1][n1] = ci; }
                H[n1][n1 - 1] = 0; H[n1][n1] = 1;
                for (int i = n1 - 2; i >= 0; i--) {
                    double ra = 0, sa = 0, vr, vi; for (int j = l; j <= n1; j++) { ra += H[i][j] * H[j][n1 - 1]; sa += H[i][j] * H[j][n1]; } w = H[i][i] - p;
                    if (e[i] < 0) { z = w; r = ra; s = sa; }
                    else {
                        l = i; if (e[i] == 0) { cdiv(-ra, -sa, w, q); H[i][n1 - 1] = cr; H[i][n1] = ci; }
                        else {
                            x = H[i][i + 1]; y = H[i + 1][i]; vr = (d[i] - p) * (d[i] - p) + e[i] * e[i] - q * q; vi = (d[i] - p) * 2 * q; if (vr == 0 && vi == 0) vr = eps * norm * (Math.abs(w) + Math.abs(q) + Math.abs(x) + Math.abs(y) + Math.abs(z));
                            cdiv(x * r - z * ra + q * sa, x * s - z * sa - q * ra, vr, vi); H[i][n1 - 1] = cr; H[i][n1] = ci;
                            if (Math.abs(x) > Math.abs(z) + Math.abs(q)) { H[i + 1][n1 - 1] = (-ra - w * H[i][n1 - 1] + q * H[i][n1]) / x; H[i + 1][n1] = (-sa - w * H[i][n1] - q * H[i][n1 - 1]) / x; } else { cdiv(-r - y * H[i][n1 - 1], -s - y * H[i][n1], z, q); H[i + 1][n1 - 1] = cr; H[i + 1][n1] = ci; }
                        }
                        t = Math.max(Math.abs(H[i][n1 - 1]), Math.abs(H[i][n1])); if ((eps * t) * t > 1) for (int j = i; j <= n1; j++) { H[j][n1 - 1] /= t; H[j][n1] /= t; }
                    }
                }
            }
        }
        for (int j = nn - 1; j >= low; j--) for (int i = low; i <= high; i++) { z = 0; for (int k = low; k <= Math.min(j, high); k++) z += v[i][k] * H[k][j]; v[i][j] = z; }
    }
}
