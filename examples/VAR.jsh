// VAR: performs vector autogressive estimation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");

EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
// Example taken from function var_d1() estimate a var model, taken from Lutkepohl's book "Introduction to multiple time series analysis",
// with three endogenous variables (the differentiated logarithm of investment, GDP and consumption) with 2 lags and no exogenous variables.
