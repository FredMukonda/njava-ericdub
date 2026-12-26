// irf_asy: Calculates standard error of Impulse Response Function for VAR by means of the asymptotic formula
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))", "noprint");
var res = EricDub.irf(results, 10, "mres=chol1", "meth=asym");
EricDub.let("results", results);
EricDub.run("""
bet=results('beta'); P=chol(results('sigma'))'; [IRF,PHI]=irf0(bet,10,3,2,P);
[irf_low,irf_upp]=irf_asy(results,'chol1',P,IRF,bet,10,0.05)
""");
// Example taken from function irf(). This is equivalent to the simpler call: irf(results,S,'meth=asym','mres=name of mres','size=siz').
