// added_threshold: regression with two regimes
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

// does money demand change when the interest rate is high?
var r = EricDub.threshold("rnet", 0.15, 999, "delts(lm1)", "delts(lp)", "const");
String.format("the regime changes when rnet is above %.4f", r.num("threshold"));
