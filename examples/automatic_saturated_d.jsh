// automatic_saturated_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

var r = EricDub.automatic("lm1-lp", "lagts(lm1-lp)", "lagts(2,lm1-lp)", "ly", "lagts(ly)", "lagts(2,ly)", "rnet",
    "lagts(rnet)", "lagts(2,rnet)", "delts(lp)", "delts(lagts(lp))", "delts(lagts(2,lp))", "const", "trend^1",
    "saturate");
