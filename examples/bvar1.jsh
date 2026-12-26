// bvar1: Performs a Bayesian vector autoregression of order nlag
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("datajpl");   // load Le Sage matlab data
var y = EricDub.explone(List.of("illinos", "indiana", "kentucky", "michigan", "ohio", "pennsyvlania", "tennesse", "westvirginia"));
y.show();
// stores the data into matrix y
var rbvar = EricDub.bvar1(2, 0.1, 1, 0.5, y);
rbvar.show();
// This function should be mainly be used in other functions.
