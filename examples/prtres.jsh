// prtres: prints the results of a regression on the file out
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

// estimate the model by ols, then olts and save the results in the tlist
// rols, without printing the results

var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const",
    "noprint");
var rolst = EricDub.olst("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const",
    "noprint");
var rvar = EricDub.VAR(2, "endo=delts(lm1-lp);delts(lp);delts(ly);delts(rnet)", "noprint");

// now display the results of these estimation
EricDub.prtres(rols, EricDub.eval("%io(2)"));
EricDub.prtres(rolst, EricDub.eval("%io(2)"));
EricDub.prtres(rvar, EricDub.eval("%io(2)"));
