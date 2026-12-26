// predfailin: Chow "predictive failure" test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

EricDub.bounds("1964q3", "1989q2");
// column HE in table 9 of Hendry and Krozlig paper
var r = EricDub.ols("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp-ly))", "cte");

EricDub.predfailin(r, 50);
// Example taken from predfailin_d. The example provides the predictive failure test with a break at observation # 50
// for Hendry and Ericsson equation # 6, whose results have been stored in tlist r.
