// gls_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("strongx");
var r = EricDub.gls(EricDub.eval("diag(sd .^ 2)"), "crossx", "energy", "const");
r.show();
