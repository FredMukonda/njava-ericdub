// predfailin0: Chow "predictive failure" test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
// column HE in table 9 of Hendry and Krozlig paper
var rols = EricDub.ols("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp-ly))", "cte");
EricDub.let("rols", rols);
EricDub.run("[fstat,f_pvalue,dfnum,dfden]=predfailin0(rols,50)");
// Useful mainly for programming purpose (since jbnorm does much more).
