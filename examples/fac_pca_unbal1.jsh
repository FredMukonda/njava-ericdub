// fac_pca_unbal1: Principal component Factor estimation on an unbalanced panel
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields_unb");
// retieve the data values
EricDub.run("X=esp_yields_unb('series')");
// estimates the factor
var res = EricDub.fac_pca_unbal1(EricDub.get("X"), "stan");
