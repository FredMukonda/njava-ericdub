// varmaf_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// provide an example for the use of the varmaf function

EricDub.load("bdhenderic");

EricDub.bounds("1964q3", "1988q4");
// estimates the arma model
var rarma = EricDub.varma("rnet", new double[][]{{0, 0}}, EricDub.EMPTY, new double[]{0}, EricDub.EMPTY, 0, 1,
    "exo='const'", "Gexo=1");
// performs a forecats starting from after the estimation period
var rarmf = EricDub.varmaf(rarma, new String[]{"1989q3", "1990q4"});
rarma.show();
