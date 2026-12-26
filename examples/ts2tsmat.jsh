// ts2tsmat: transform n ts in a tsmat
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var ts1 = EricDub.reshape(EricDub.eval("[1:10]"), "1a");
var ts2 = EricDub.reshape(EricDub.eval("2*[1:10]"), "1a");
EricDub.let("ts1", ts1);
EricDub.let("ts2", ts2);
var tsmat1 = EricDub.ts2tsmat("ts1", "ts2");
