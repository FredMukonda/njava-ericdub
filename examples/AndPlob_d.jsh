// AndPlob_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// This file illustrates the procedures for
// """"Testing for Structural Change in Conditional Models""""

EricDub.load("Fra_GDP");
EricDub.bounds();
var rpib = EricDub.ols("delts(log(Fra_GDP))", "const", "delts(lagts(log(Fra_GDP)))", "delts(lagts(3,log(Fra_GDP)))");
var rap = EricDub.AndPlob(rpib, 0.15, 0.85);
