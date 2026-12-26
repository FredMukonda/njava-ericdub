// changesym: changes the status of some variables in a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
var small2 = EricDub.changesym(EricDub.get("small"), "exogenous", "tc_d5_s14e3");
small2.show();
