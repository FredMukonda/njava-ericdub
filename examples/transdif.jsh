// transdif: differenciation and Box-Cox transformation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varma_d");
var elec_cons = EricDub.transdif(EricDub.get("seriesa"), 0, 1, 1, 12);
// Example taken from varma function varma_d1(). Elec_cons is equal to (1-L)(1-L^12)log(seriesa).
var s = EricDub.transdif(EricDub.get("seriesa"), -1, 0, 0, 12);
// returns the box-cox transformation of seriesa with lambda = -1 (that is 1-1/seriesa)
