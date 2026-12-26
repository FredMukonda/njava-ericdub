// reliability: estimate the reliability of the variables in a regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
EricDub.reliability(rols, new double[][]{{0.3, 0.6, 0.4, 0.7}}, 0.05);
// From Hendry and Ericsson estimation, calculates the reliability of the coefficients at a 5% level,
// using Hendry and Krolzig proposed parametrisation (w=[0.3 0.6 0.4 0.7]).
