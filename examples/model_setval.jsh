// model_setval: enter the values of a coefficient or a parameter into a model tlist
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// set to 0.6 the value of the parameter p1d5s14 in model small:
var small = EricDub.model_setval(EricDub.get("small"), "p1d5s14", 0.6);
small.show();
