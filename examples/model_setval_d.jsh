// model_setval_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");   // load the mesange model
// display all equations with the variable td_p3m_d1
// set to 0.6 the value of the parameter p1d5s14 in model small:
var small = EricDub.model_setval(EricDub.get("small"), "p1d5s14", 0.6);
small.show();
small.show();
