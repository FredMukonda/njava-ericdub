// deming_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// provides the deming regression presented at:
// http://www.real-statistics.com/regression/deming-regression/deming-regression-basic-concepts/
EricDub.load("deming_d");
var res = EricDub.deming("y", "x", "lambda=0.4");
