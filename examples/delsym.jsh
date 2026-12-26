// delsym: remove some variables from a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// in model small, change to exoegnous the statute of variable tc_d5_s14e3:
var small2 = EricDub.changesym(EricDub.get("small"), "exogenous", "tc_d5_s14e3");
small2.show();
