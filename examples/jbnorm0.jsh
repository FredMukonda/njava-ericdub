// jbnorm0: Jarque and Bera normality test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
// performs ols for Hendry and Ericsson (1991) equation 6
EricDub.let("rols", rols);
EricDub.run("[jb,pn]=jbnorm0(rols)");
// Example taken from jbnorm. Useful mainly for programming purpose (since jbnorm does much more).
