// hwhite: computes White's adjusted heteroscedastic consistent Least-squares Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.hwhite("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");

// example taken from hwhite_d: provides White's adjusted heteroscedastic consistent Least-squares Regression
// for Hendry and Ericsson (1991) equation 6 (results not presented by the authors).
