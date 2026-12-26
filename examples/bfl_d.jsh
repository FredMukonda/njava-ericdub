// bfl_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");

EricDub.run("[y,res] = bfl(Y,0,1,12);");
EricDub.get("y").show();
