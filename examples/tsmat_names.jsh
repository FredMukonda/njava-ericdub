// tsmat_names: 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var m = EricDub.ts2tsmat("lm1", "ly", "lp", "rnet");
m.show();
// the names of the series of a tsmat
m.get("names").show();
