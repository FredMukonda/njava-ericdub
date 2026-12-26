// pltirf1: plots the results of the impulse functions from a var regression with one graph window per shock
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
// a calculation with orthogonized residuals and asymptotic confidence band
var resirf = EricDub.irf(results, 10, "mres=chol1", "meth=asym");
// now plot impulse response functions
EricDub.pltirf1(resirf);
