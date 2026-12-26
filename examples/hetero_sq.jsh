// hetero_sq: provides the value of the Xi2 hetero test and its significance level
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
// performs ols for Hendry and Ericsson (1991) equation 6

EricDub.hetero_sq(rols);
// Example taken from function hendryericsson. The example provides the Xi2 heteroskedasticity test
// for Hendry and Ericsson equation # 6, whose results have been stored in tlist rols.
