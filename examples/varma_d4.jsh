// varma_d4: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varma_d");

EricDub.run("seriesd = log(seriesd)/log(10);");
var y = EricDub.transdif(EricDub.get("seriesd"), 1, 1, 1, 12);

EricDub.bounds();
EricDub.let("y", y);
var result = EricDub.varma("y", 0.8, EricDub.EMPTY, EricDub.EMPTY, 0.6, 0.1, 12);
result.show();
