// varma_d1: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// *** Series A. First read and transform the data
EricDub.load("varma_d");

var elec_cons = EricDub.transdif(EricDub.get("seriesa"), 0, 1, 1, 12);

var results = EricDub.varma(elec_cons, EricDub.EMPTY, EricDub.EMPTY, 1, 1, 1, 12);
results.show();
