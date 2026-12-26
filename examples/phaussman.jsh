// phaussman: performs Haussman test, used for testing the specification of the fixed or random effects model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
var r1 = EricDub.pfixed("y", EricDub.get("judgepanel"));
var r2 = EricDub.prandom("y", EricDub.get("judgepanel"));
var rh = EricDub.phaussman(r1, r2);
// Estimate of a fixed effects model and a random panel model on Judge et alii example.
// Then performs a Haussman test from the results tlist of these estimation. Results are printed on the working space.
