// fac_density_lko: Factor density estimation using leave k-out (rejection prob.=tau)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields");
// provides the result of the resampling by the leave k-out method on factors estimation on Spanisk yields data, standardized, with 1000 draws and a 0.1 rejection probability:
var res = EricDub.fac_density_lko(EricDub.get("esp_yields"), "stan");
// provides the result of the resampling by the leave k-out method on factors estimation on Spanisk yields data, standardized, with 10000 draws and a 0.05 rejection probability:
res = EricDub.fac_density_lko(EricDub.get("esp_yields"), "stan", "tau=0.05", "nb_draws=10000");
