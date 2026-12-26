// olsar1: computes maximum likelihood ols regression for AR1 errors
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rolsar1 = EricDub.olsar1("delts(lm1-lp)", "delts(lp)", "rnet", "lagts(1,lm1-lp-ly)", "cte");
// example, taken from olsar1_d, shows the estimation of first order autocorrelated model on Hendry and Ericsson (1991) preferred specification
// from which the variable 'delts(lagts(1,lm1-lp-ly))' has been withdrawn.
