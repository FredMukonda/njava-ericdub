// vargranger: perform Granger (non-)causality tests for a VAR
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
var r = EricDub.vargranger(results, new double[][]{{1, 2}}, 3);
// provides Ganger (non-)causality test from variables delts(log(rfa_inv)) and delts(log(rfa_inc)) to variable delts(log(rfa_cons))
r = EricDub.vargranger(results, "delts(log(rfa_inv))",
    new String[][]{{"delts(log(rfa_inc))", "delts(log(rfa_cons))"}});
// same test but with the name of the variables instead of their order in the VAR
