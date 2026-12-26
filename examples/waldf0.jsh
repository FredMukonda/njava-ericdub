// waldf0: computes Wald F-test for two regressions
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var r1 = EricDub.ols("delts(lm1-lp)", "delts(lagts(1,lm1-lp-ly))", "lagts(1,lm1-lp-ly)", "const");
var r2 = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
EricDub.let("r2", r2);
EricDub.let("r1", r1);
EricDub.run("[fstat,f_pvalue,dfnum,dfden]=waldf0(r1,r2)");
// Useful mainly for programming purpose (since jbnorm does much more).
