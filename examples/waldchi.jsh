// waldchi: computes Wald Chi-squared test for linear constraints on parameters
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1))", "delts(lagts(1,lp))", "delts(lagts(1,ly))",
    "rnet", "lagts(1,lm1-lp-ly)", "cte");

// calling b the vector of coefficents, the constraints are:
// b2=-b3 and b2=-b4
// hence:
// * R= [0 1 1 0 0 0 0 ]
// [ 0 1 0 1 0 0 0]
// and r = [0]
// [0]
EricDub.let("R", new double[][]{{0, 1, 1, 0, 0, 0, 0}, {0, 1, 0, 1, 0, 0, 0}});
EricDub.let("r", new double[]{0, 0});
EricDub.waldchi(EricDub.get("R"), EricDub.get("r"), rols);
