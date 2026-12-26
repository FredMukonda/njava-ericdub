// pltms_quali: plots the states probabilities from a Markov Swiching (ms) regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("enq5");
EricDub.bounds();

EricDub.let("nbquantiles", new double[][]{{3, 0}});   // 3 quantiles
EricDub.let("nblatent", 1);   // 1 latent state

// first estimate a model with 3 states
// with the option testna=%f because of lacking data
var res = EricDub.ms_quali("KERN", EricDub.get("nbquantiles"), EricDub.get("nblatent"), "delts(3,B_ACTPA)",
    "delts(3,C_VENPA)", "delts(3,I_PROPA)", "delts(3,I_GOULOT)", "delts(3,S_CAPA)", "nbstates=3", "testna=%f",
    "noprint");
// now plot the filtered residuals
EricDub.pltms_quali(res, "filtered");
