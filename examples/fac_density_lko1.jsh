// fac_density_lko1: Factor density resampling using the leave k-out method (rejection prob.=tau)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields");
EricDub.run("X=esp_yields('series')");
// provides the result of the resampling by the leave k-out method on factors estimation on Spanish yields data, standardized, with 1000 draws and a 0.05 rejection probability:
var res = EricDub.fac_density_lko1(EricDub.get("X"), "stan", 1000, 0.05);
res.show();
