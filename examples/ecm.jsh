// ecm: performs error correction model estimation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 1 minute.
EricDub.clear();   // an empty workspace

EricDub.load("datajpl");   // load Le Sage matlab data
var result = EricDub.ecm(2, "endo=[illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia]",
    "exo_st=const");
result = EricDub.ecm(2, "endo=[illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia]",
    "exo_st=const", "plevel=0.05");
result = EricDub.ecm(2, "endo=[illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia]",
    "exo_st=const", "nbr=1");

// First example is taken from function ecm_d(); endogenous variables are 'illinos','indiana','kentucky','michigan',
// 'ohio','pennsyvlania','tennesse','westvirginia'; example 1 let the function set the number of cointegration
// relations to the one chosen by a Johansen estimation at a 5% level; since there are 2 cointegration relations at a 5% level, all 3 examples give the same result.
