// fac_ml_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields");
var res = EricDub.fac_ml(EricDub.get("esp_yields"), "snum=3", "maxiter=100", "convcrit=1e-4");
res.show();
