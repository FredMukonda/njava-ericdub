// logit: compute Logit Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
grade = zeros(32,1);
grade([5 10 14 20 22 25:27 29 30 32],1)  = 1;
""");
var grade = EricDub.reshape(EricDub.get("grade"), "1a");
grade.show();

// psi variable
var psi = EricDub.reshape(EricDub.eval("[zeros(18,1);ones(14,1)]"), "1a");
psi.show();
var tuce = EricDub.reshape(EricDub.eval("[20,22,24,12,21,17,17,21,25,29,20,23,23,25,26,19,25,19,23,25,22,28,14,26,24,27,17,24,21,23,21,19]'"),
    "1a");
tuce.show();

var gpa = EricDub.reshape(EricDub.eval("[2.66,2.89,3.28,2.92,4,2.86,2.76,2.87,3.03,3.92,2.63,3.32,3.57,3.26,3.53,2.74,2.75,2.83,3.12,3.16,2.06,3.62,2.89,3.51,3.54,2.83,3.39,2.67,3.65,4,3.1,2.39]'"),
    "1a");
gpa.show();

EricDub.bounds();
EricDub.let("grade", grade);
EricDub.let("psi", psi);
EricDub.let("tuce", tuce);
EricDub.let("gpa", gpa);
EricDub.logit("grade", "cte", "psi", "tuce", "gpa");
// Example, taken from logit_d, provides the logit regression of vector grade on a constant and the vectors psi, tuce, gpa.

EricDub.logit("grade", "cte", "psi", "tuce", "gpa", "maxit=200", "tol=sqrt(%eps)", "noprint");
// Does the same, except that the maximum number of iterations is set to 200 (instead of 100),
// the convergence criterion to sqrt(%eps) (instead of 0.000001)
// and the results are not displayed on screen.
