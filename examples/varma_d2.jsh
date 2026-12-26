// varma_d2: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varma_d");

var y = EricDub.transdif(EricDub.get("seriesb"), 0, 1, 1, 12);

// impose that the MA parameter is greater than -0.98
EricDub.let("y", y);
var results = EricDub.varma("y", EricDub.EMPTY, EricDub.EMPTY, 0, 0, 0, 12);
results = EricDub.varma("y", EricDub.EMPTY, EricDub.EMPTY, new String[]{"-1<1"}, new String[]{"-0.98<"}, 0, 12);
results.show();
