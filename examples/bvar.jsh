// bvar: Performs a Bayesian vector autoregression of order grocer_nlag
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("datajpl");   // load Le Sage matlab data
var results = EricDub.bvar(2, 0.1, 1, 0.5, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia");

// Example taken from function bvar_d(); endogenous variables are 'illinos','indiana','kentucky','michigan',
// 'ohio','pennsyvlania','tennesse','westvirginia'; # of lags set to 2; tight, weight and decay are set to 0.1,1 and 0.5.
