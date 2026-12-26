// chowtest_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// provided an example for the function chowtest()

EricDub.load("bdhenderic");

EricDub.bounds("1964q3", "1989q2");

// column HE in table 9 of Hendry and Krozlig paper
var r = EricDub.ols("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp-ly))", "cte");

EricDub.chowtest(r, 50);
r.show();
