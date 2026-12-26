// schmiphi: computes Schmidt-Phillips test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var r = EricDub.schmiphi("lm1", 1);
// Example taken from function schmiphi_d. Tests if variable lm1 from data base hendryericsson() is trend stationary or has a unit root.
