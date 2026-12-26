// deleq: delete equations in a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
var small2 = EricDub.deleq(EricDub.get("small"), "tc_d5_s14e3", "notransf");
small2.show();
