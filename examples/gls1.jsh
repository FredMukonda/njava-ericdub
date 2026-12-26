// gls1: generalized least-squares regression when variables looks like in the textbook
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("strongx");
var r = EricDub.gls1(EricDub.eval("diag(sd .^ 2)"), EricDub.get("crossx"), EricDub.eval("[energy,ones(10,1)]"));
r.show();
