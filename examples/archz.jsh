// archz: computes a test for ARCH(p)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
// performs ols for Hendry and Ericsson (1991) equation 6
var rarch = EricDub.archz(rols, 4);
// Example taken from function hendryericsson.
// Provides the ARCH test of order 4 for Hendry and Ericsson equation 6,
// whose estimation result has been saved in tlist rols.
