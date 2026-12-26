// pltuniv_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: an example using pltuniv()
// with the estimation of the money equation # (6)
// in D.F Hednry et N.R Ericsson (1991): "Modeling the demand
// for narrow money in the United Kingdom and the United
// States", European Economic Review, p833-886.

EricDub.load("bdhenderic");

// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

// estimate the model by ols and save the results in the tlist
// rols; names are entered between quotes, in order that their
// names appears on the printed results

var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte",
    "noprint");

EricDub.pltuniv(rols, "all");
// N.B is equivalent to pltuniv(rols,)
rols.show();
