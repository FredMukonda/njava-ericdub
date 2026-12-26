// li_mcleod: computes the Li-Mac Leod Q test of squared autocorrelations for a vector or the residuals of a tlist
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds();
var res1 = EricDub.li_mcleod("delts(lm1)", 6);
// Example taken from function li_mcleod_d. Provides the Li Mcleod test for the variation of the logrithm of M1
// in the UK and 1 to 6 autocorrelations.
EricDub.run("r=varma_d4();");
var res2 = EricDub.li_mcleod(EricDub.get("r"), 10);
// Also taken from function li_mcleod_d. Provides the Li Mcleod test for the residuals of the arma estimation
// provided in demo varma_d4() and 1 to 10 autocorrelations.
