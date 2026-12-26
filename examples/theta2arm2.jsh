// theta2arm2: recovers the matrices of an ARMA process from the values of the estimated parameters
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varma_d");
var elec_cons = EricDub.transdif(EricDub.get("seriesa"), 0, 1, 1, 12);
var results = EricDub.varma(elec_cons, EricDub.EMPTY, EricDub.EMPTY, 0, 0, 0, 12);
EricDub.let("grocer_AR", EricDub.EMPTY);
EricDub.let("grocer_ARS", EricDub.EMPTY);
EricDub.let("grocer_MA", EricDub.EMPTY);
EricDub.let("grocer_MAS", EricDub.EMPTY);
EricDub.let("grocer_V", EricDub.EMPTY);
EricDub.let("grocer_G", EricDub.EMPTY);
var grocer_e4param = results.get("e4param");
EricDub.let("grocer_e4param", grocer_e4param);
EricDub.let("results", results);
EricDub.run("[AR,ARS,MA,MAS,V,G]=theta2arm2(results('coeff'),results('theta2mat'),1)");
// Although theta2arm2 is mainly useful for the estimation of a VARMA model, this example shows how it can be used to recover
// the estimated matrices from the tlist results produced by the function VARMA. Note however that it imposes to
// define the matrices grocer_AR,..., grocer_G; so this capability should be used with care...
