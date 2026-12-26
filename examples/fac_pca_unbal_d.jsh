// fac_pca_unbal_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields_unb");
EricDub.bounds();
var res = EricDub.fac_pca_unbal(EricDub.get("esp_yields_unb"), "stan");
res.show();
