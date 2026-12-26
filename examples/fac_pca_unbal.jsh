// fac_pca_unbal: Principal component Factor estimation on an unbalanced panel
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields_unb");
EricDub.bounds();
// estimates the factor after ahvaing standardized data
var res = EricDub.fac_pca_unbal(EricDub.get("esp_yields_unb"), "stan");
