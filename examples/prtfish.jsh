// prtfish: prints the results of a Fisher test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");

// provides the heteroskedasticity test from the regression of
// the square of ols residuals on the exogenous variable and
// their square
var rarlm = EricDub.arlm(rols, 4, "noprint");

EricDub.prtfish(rarlm);
