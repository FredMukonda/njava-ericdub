// bpagan_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: an example using goldquandt

EricDub.load("bdhenderic");

// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

// estimate the model by ols and save the results in the tlist
// rols; names are entered between quotes, in order that their
// names appears on the printed results

var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");

// use golquandt to provides the heteroskedasticity test from
// the regression of the square of ols residuals on the
// exogenous variable and their square

EricDub.bpagan(rols, "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte",
    "(delts(lp))^2", "(delts(lagts(1,lm1-lp-ly)))^2", "(rnet)^2", "(lagts(1,lm1-lp-ly))^2");

// checks with hetero_sq0: should be the same !
EricDub.let("rols", rols);
EricDub.run("[f,f_pvalue]=hetero_sq0(rols)");
