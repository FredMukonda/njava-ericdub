// test_spec0: provide the vectors of 5 statistics of specification tests (2 Chow tests, the Doornik and Hansen normality test, the Breusch-Pagan autocorrelation test, the heteroscedasticity test) and their p-values
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var he = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");
EricDub.let("he", he);
EricDub.run("[v,p]=test_spec0(he)");
// Calculates the 5 specification tests and their p-values for Hendry and Ericsson's preferred model.
