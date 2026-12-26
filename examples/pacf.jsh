// pacf: find sample partial autocorrelation coefficients
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varma_d");
var elec_cons = EricDub.transdif(EricDub.get("seriesa"), 0, 1, 1, 12);
var respacf = EricDub.pacf(elec_cons, "m=30");

// Calculates the 30 first partial autocorrelations for the index of electricty consumption provided in database varma_d.dat.
