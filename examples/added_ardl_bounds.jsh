// added_ardl_bounds: ARDL bounds test for a long-run relation
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

// ===== Step 1: up to 4 lags of money and 3 of the others, free constant (case 3) =====
// do not type "const": the case sets the constant and the trend
var r = EricDub.ardl_bounds(4, 3, 3, "lm1", "lp", "ly", "rnet");

// ===== Step 2: the long-run coefficients =====
r.words("longrun_names");
r.vec("longrun");

// ===== Step 3: the error correction as a chart =====
EricDub.run("ecm_term=lm1-lp-ly;");
EricDub.pltseries("ecm_term", "title=velocity, the long-run relation with unit coefficients");
