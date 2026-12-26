// autovar2var: transform a tlist result from the automatic VAR estimation into a proper VAR tlist, for axample for the sake of IRF calculations. Rsqr, Rbar and derived statistics are absent even in the presence of c
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.automatic(2, "estim=var", "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
// recover the final model in a VAR results tlist
var rvar = EricDub.autovar2var(results, "final model");
rvar.show();
EricDub.varf(rvar, 10);   // make a 10 quarters forecast
// recover the second model from the 2nd stage regression
var rvar2 = EricDub.autovar2var(results, "stage 2 models", 2);
rvar2.show();
EricDub.varf(rvar2, 10);   // make a 10 quarters forecast with this alternative model
