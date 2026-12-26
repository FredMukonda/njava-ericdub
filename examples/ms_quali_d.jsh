// ms_quali_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("enq5");
EricDub.bounds();

EricDub.let("nbquantiles", new double[][]{{3, 0}});   // 3 quantiles
EricDub.let("nblatent", 1);   // 1 latent state

// first estimate a model with 3 states
// with the option testna=%f because of lacking data
var res1 = EricDub.ms_quali("KERN", EricDub.get("nbquantiles"), EricDub.get("nblatent"), "delts(3,B_ACTPA)",
    "delts(3,C_VENPA)", "delts(3,I_PROPA)", "delts(3,I_GOULOT)", "delts(3,S_CAPA)", "nbstates=3", "testna=%f");

// as indicated by the estimation, impose that a high state cannot
// jump to a low one with the option 'nojump'
var res2 = EricDub.ms_quali("KERN", new double[][]{{3, 0}}, 1, "delts(3,B_ACTPA)", "delts(3,C_VENPA)", "delts(3,I_PROPA)",
    "delts(3,I_GOULOT)", "delts(3,S_CAPA)", "nbstates=3", "testna=%f", "nojump");

// now estimate with Gregoir and Lenglart 2 states formulation
EricDub.let("nbquantiles", new double[][]{{2, 0}});   // 2 quantiles
EricDub.let("nblatent", 2);   // 2 latent states
var res3 = EricDub.ms_quali("KERN", EricDub.get("nbquantiles"), EricDub.get("nblatent"), "delts(3,B_ACTPA)",
    "delts(3,C_VENPA)", "delts(3,I_PROPA)", "delts(3,I_GOULOT)", "delts(3,S_CAPA)", "testna=%f");

// compare the indicators
var ind2 = EricDub.res2ts(res2, "filtered indicator");
ind2.show();
var ind3 = EricDub.res2ts(res3, "filtered indicator");
ind3.show();
EricDub.let("ind2", ind2);
EricDub.let("ind3", ind3);
EricDub.pltseries("ind2", "ind3", "title=standard and Gregoir Lenglart turning point indicator",
    "leg=standard;Gregoir-Lenglart");
res1.show();
