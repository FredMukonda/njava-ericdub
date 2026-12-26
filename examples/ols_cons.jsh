// ols_cons: perform constrained least-squares regression when the constraints take the form: Rb = r
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols_cons("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1))", "delts(lagts(1,lp))",
    "delts(lagts(1,ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte", "R=[0 1 1 0 0 0 0 ; 0 1 0 1 0 0 0]", "r=[0;0]");
// The example shows the estimation of Hendry and Ericsson (1991) model by imposing the constraints on delts(lagts(1,lm1)), 'delts(lagts(1,lp))' and 'delts(lagts(1,ly))' in order to obtain delts(lagts(1,lm1-ly-lp)). Calling b the vector of coefficents, the constraints are:
// b2=-b3 and b2=-b4
// hence:
// R= [0 1 1 0 0 0 0 ]
// [ 0 1 0 1 0 0 0]
// and:
// r = [0]
// [0]
// As expected, results are the same as those provided by function hendryericsson!
