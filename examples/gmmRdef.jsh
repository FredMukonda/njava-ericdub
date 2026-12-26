// gmmRdef: Compute the value of the restrictions for a nonlinear Wald test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("bet", new double[]{0.5, 1, -1});
EricDub.let("R", "p1-0.5");
// value of the restriction written in R at the parameters bet
var fr = EricDub.gmmRdef(EricDub.get("bet"), EricDub.get("R"));
// Example taken from gmmNlWald :
