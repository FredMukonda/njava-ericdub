// fac_density_boot: Factor density estimation using the bootstrap resampling
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields");
// provides the result of the resampling by the bootstrapping method on factors estimation on Spanish yields data, standardized, with 1000 draws:
var res = EricDub.fac_density_boot(EricDub.get("esp_yields"), "stan");
// the same with 5000 draws:
res = EricDub.fac_density_boot(EricDub.get("esp_yields"), "stan", "nb_draws=5000");
