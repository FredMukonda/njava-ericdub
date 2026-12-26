// prtunitr: prints the results of unit root tests on the file out
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q1", "1989q2");
var r = EricDub.schmiphi("lm1", 1, "noprint");
EricDub.prtunitr(r, EricDub.eval("%io(2)"));
