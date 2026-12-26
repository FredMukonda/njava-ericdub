// deming1: performs a linear Deming regression to find the linear coefficients: y = b(1) + b(2)*x under the assumptions that x and y *both* contain measurement error with measurement error variance related as la
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// provides the deming regression presented at:
// http://www.real-statistics.com/regression/deming-regression/deming-regression-basic-concepts/

EricDub.load("deming_d");
var res = EricDub.deming1(EricDub.get("y"), EricDub.get("x"), 0.4, 0.95);
res.show();
