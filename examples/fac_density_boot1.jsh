// fac_density_boot1: Factor density estimation using cross-section bootstrap
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields");
EricDub.run("X=esp_yields('series')");
// provides the result of the resampling of a factors estimation by bootstrapping on Spanish yields data, standardized, with 1000 draws:
var res = EricDub.fac_density_boot1(EricDub.get("X"), "stan", 1000);
res.show();
