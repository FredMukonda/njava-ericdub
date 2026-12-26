// ljungbox: computes the Ljung-Box Q test of autocorrelation for a vector or the residuals of a results tlist
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds();
var res1 = EricDub.ljungbox("delts(lm1)", 6);
// Example taken from function ljungbox_d. Provides the Ljung-Box test for the variation of the logrithm of M1
// in the UK and 1 to 6 autocorrelations.
EricDub.run("r=varma_d4();res2=ljungbox(r,10)");
// Also taken from function ljungbox_d. Example 2 provides the Ljung-Box test for the residuals of the arma estimation
// provided in demo varma_d4() and 1 to 10 autocorrelations.
