// olsar1_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

// show the results of cochrane-Orcutt estimation
var rolsc = EricDub.olsc("delts(lm1-lp)", "delts(lp)", "rnet", "lagts(1,lm1-lp-ly)", "cte");

// then show the result of olsar1
var rolsar1 = EricDub.olsar1("delts(lm1-lp)", "delts(lp)", "rnet", "lagts(1,lm1-lp-ly)", "cte");
rolsc.show();
