// addsym_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
var small2 = EricDub.addsym(EricDub.get("small"), "endogenous", "cb");
small2.show();
small2.show();
