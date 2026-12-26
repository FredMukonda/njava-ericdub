// var_d1: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example of using var to estimate a
// vector autoregressive model,taken from
// "Introduction to multiple time series analysis"
// by Helmut Lutkepohl (chapter 3)

EricDub.load("lutk1");

EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
results.show();
