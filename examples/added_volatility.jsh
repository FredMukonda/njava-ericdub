// added_volatility: GARCH, GJR and EGARCH models
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

// ===== Step 1: simulated returns; bad news raises the variance more than good news =====
Random g = new Random(3);
double[] ret = new double[2000];
double h = 0.1, e = 0;
for (int t = 0; t < 2000; t++) {
    h = 0.05 + (e < 0 ? 0.17 : 0.05) * e * e + 0.85 * h;
    e = Math.sqrt(h) * g.nextGaussian();
    ret[t] = 0.1 + e;
}
EricDub.bounds();                 // no period: the data have no dates

// ===== Step 2: three models =====
EricDub.let("ret", ret);
var a = EricDub.volatility("garch", "normal", "ret", "const");
var b = EricDub.volatility("gjr", "normal", "ret", "const");
var c = EricDub.volatility("egarch", "t", "ret", "const");

// ===== Step 3: which one? the smallest BIC =====
String.format("BIC: GARCH %.1f, GJR %.1f, EGARCH with Student errors %.1f", a.num("bic"), b.num("bic"), c.num("bic"));
