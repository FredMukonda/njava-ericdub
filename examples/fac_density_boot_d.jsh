// fac_density_boot_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields");
var res = EricDub.fac_density_boot(EricDub.get("esp_yields"), "stan");
res.show();
