// predfailin_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// provide an example for the function predfail()

EricDub.load("bdhenderic");

EricDub.bounds("1964q3", "1989q2");
var cte = EricDub.reshape(EricDub.eval("ones(104,1)'"), "1964q1");
cte.show();
// column HE in table 9 of Hendry and Krozlig paper
EricDub.let("cte", cte);
var r = EricDub.ols("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp-ly))", "cte");

EricDub.predfailin(r, 50);
r.show();
