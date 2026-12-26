// res2ts: transform into a ts an object in a results tlist according to the bounds saved in the tlist
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");
var he_yhat = EricDub.res2ts(rols, "yhat");
// yhat from Hendry and Ericsson's estimate is transformed into the corresponding ts

var rols_resid = EricDub.res2ts(rols, "resid");
rols_resid.show();
// Example taken from function cadf
