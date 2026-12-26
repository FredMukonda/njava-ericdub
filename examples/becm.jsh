// becm: performs bayesian error correction model estimation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("datajpl");   // load Le Sage matlab data
var results = EricDub.becm(2, 0.1, 1, 0.5, "endo=[illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia",
    "exo_st=const");

// Example taken from function becm_d(); endogenous variables are 'illinos','indiana','kentucky','michigan',
// 'ohio','pennsyvlania','tennesse','westvirginia'; # of lags set to 2; tight, weight and decay are set to 0.1,1 and 0.5
// and there is a constant in the regressions.
