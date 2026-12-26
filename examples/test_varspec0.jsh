// test_varspec0: provide the vectors of 3 statistics of specification tests (the Doornik and Hansen normality test, the Breusch-Pagan autocorrelation test, the heteroscedasticity test) and their p-values
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
EricDub.let("results", results);
EricDub.run("[v,p]=test_varspec0(results)");
// provides the 3 specification tests on Luktepohl's VAR model.
// NB: the results show that the normality hypothesis is rejected even at a 1% level (the other tests are accepted even at a 10% level).
