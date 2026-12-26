// arlm0_multi: LM multivariate test of autocorrelation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
EricDub.let("results", results);
EricDub.run("""
[lmf,pvalue]=arlm0_multi(results,1:2) // test the autocorrelation at lags 1 and 2
[lmf,pvalue]=arlm0_multi(results,2) // test the autocorrelation at lag 2 only
""");
