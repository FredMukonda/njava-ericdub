// adf_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.bounds();
EricDub.load("cousa");
var r1 = EricDub.adf("log(inc)", 1, 4);
var r2 = EricDub.adf("log(inc)", 0, 4);
r1.show();
