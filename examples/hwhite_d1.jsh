// hwhite_d1: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: provides the estimation of the money equation #
// in
// INPUT:
// nothing
// OUPTUT:
// * rols = the results tlist of the ordinary least squares
// NOTES:
// Copyright: Eric Dubois
// http://grocer.toolbox.free.fr/grocer.html

EricDub.load("bdhenderic");

// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

// estimate the model by ols

EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");

// estimate the model by ols
var rwhite = EricDub.hwhite("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");
rwhite.show();
