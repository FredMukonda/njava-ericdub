// bpagan: Breusch and Pagan heteroskedasticity test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
// performs ols for Hendry and Ericsson (1991) equation 6
EricDub.bpagan(rols, "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte",
    "(delts(lp))^2", "(delts(lagts(1,lm1-lp-ly)))^2", "(rnet)^2", "(lagts(1,lm1-lp-ly))^2");
// Example taken from bpagan_d. The first stage result comes from the estimation of Hendry and Ericsson equation # 6.
// The second stage exogenous variables are the squares of all exogenous variables of the first stage regression.
