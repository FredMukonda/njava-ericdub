// added_toda_yamamoto: causality between variables in levels
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

// 2 lags are tested; 1 is added because the series have one unit root
var r = EricDub.toda_yamamoto(2, 1, "lm1", "lp", "ly", "rnet");
r.matrix("pvalue");      // row: the cause, column: the effect
