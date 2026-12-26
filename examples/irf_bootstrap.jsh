// irf_bootstrap: 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))", "noprint");
var res = EricDub.irf(results, 10, "mres=chol1", "meth=bootstrap", "ndraws=200", "size=0.05");
// This is the page of an older function; the bootstrap bands are now asked for in function irf()
res.get("IRF").show();
