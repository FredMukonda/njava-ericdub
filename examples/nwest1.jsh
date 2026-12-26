// nwest1: computes Newey-West's adjusted heteroskedastic and autocorrelation consistent (HAC) Least-squares Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
// performs ols for Hendry and Ericsson (1991) equation 6
EricDub.let("rols", rols);
var r = EricDub.nwest1(EricDub.eval("rols('y')"), EricDub.eval("rols('x')"), 8);
r.show();

// Applies the Newet-west correction to Hendry and Ericsson regression with a Barlett Window with a length of 8.
