// oprobit_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gunther");

var res = EricDub.oprobit("rrating", new String[][]{{"asset", "equ", "growth", "loa", "metro", "prl"}});
res.show();
