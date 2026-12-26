// fac_pca: Static factor analysis
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessSurvey");

var res = EricDub.fac_pca("pp", "fp", "gpp", "gob", "fob", "in", "pnum=6", "snum=1");
// Example taken from fac_pca_d():
