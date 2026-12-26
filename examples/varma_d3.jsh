// varma_d3: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varma_d");

var y = EricDub.transdif(EricDub.get("seriesc"), 0, 1, 1, 12);

var results = EricDub.varma(y, EricDub.EMPTY, EricDub.EMPTY, 0, 0, 0, 12);
results.show();
