// added_ols_robust: OLS with robust standard errors
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

// ===== Step 1: HC3, the safest choice in small samples =====
var r = EricDub.ols_robust("HC3", "delts(lm1)", "delts(lp)", "rnet", "const");

// ===== Step 2: the other kinds =====
for (String k : List.of("HC0", "HC1", "HC2", "HC4")) EricDub.ols_robust(k, "delts(lm1)", "delts(lp)", "rnet", "const");

// ===== Step 3: clusters, here blocks of five years =====
double[] block = new double[100];
for (int i = 0; i < 100; i++) block[i] = i / 20;
EricDub.let("block", block);
var c = EricDub.ols_robust("cluster=block", "delts(lm1)", "delts(lp)", "rnet", "const");
