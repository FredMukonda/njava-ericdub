// phil_perr_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

EricDub.bounds("1964q1", "1989q2");
var r = EricDub.phil_perr("lm1", 0, 15);
r = EricDub.phil_perr("lm1", 1);
r.show();
