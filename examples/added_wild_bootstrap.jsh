// added_wild_bootstrap: wild bootstrap test of a coefficient
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

var r = EricDub.wild_bootstrap("delts(lp)", 1999, "delts(lm1)", "delts(lp)", "rnet", "const");
String.format("bootstrap p-value %.4f, Student p-value %.4f", r.num("pboot"), r.num("pvalue"));
