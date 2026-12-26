// prthaussman: prints the results of a Haussman test on panel results
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
var r1 = EricDub.pfixed("y", EricDub.get("judgepanel"));
var r2 = EricDub.prandom("y", EricDub.get("judgepanel"));
var rh = EricDub.phaussman(r1, r2, "noprint");
EricDub.prthaussman(rh, EricDub.eval("%io(2)"));
