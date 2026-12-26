// irf0: Calculates Impulse Response Function for VAR (low level function)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))", "noprint");
var res = EricDub.irf(results, 10, "mres=chol1", "meth=asym");
EricDub.let("results", results);
EricDub.run("bet=results('beta'); N=3; p=2; S=10; P=chol(results('sigma'))';");
// Example taken from the functions that simulate impulse responses: responses and their moving average form
EricDub.run("[IRF,PHI]=irf0(bet,S,N,p,P)");
