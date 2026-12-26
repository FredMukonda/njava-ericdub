// predfail: performs out-of-sample predictive failure test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1985q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
// performs ols for Hendry and Ericsson (1991) equation 6

var rpredf = EricDub.predfail(rols, 16);
// Example taken from predfail_d. The example provides the predictive failure test with 16 periods ahead
// for Hendry and Ericsson equation # 6, whose results have been stored in tlist rols.
