// spencer: Filter a series using a 15-term two-sided Spencer filter
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var lm1_sp = EricDub.spencer(EricDub.eval("series(lm1)"));
lm1_sp.show();
