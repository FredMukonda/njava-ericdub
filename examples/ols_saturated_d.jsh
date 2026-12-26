// ols_saturated_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var r = EricDub.ols("lm1-lp", "ly", "delts(lp)", "rnet", "lagts(lm1-lp)", "lagts(2,lm1-lp)", "lagts(rnet)",
    "saturate(0.01)");
