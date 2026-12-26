// logit_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example of logit(),
// prt_reg().
// maximum likelihood estimation
// (data from Spector and Mazzeo, 1980)
// USAGE: logit_d

// grade variable

EricDub.load("probit_d");

EricDub.bounds();
var reso = EricDub.ols("grade", "const", "psi", "tuce", "gpa");
EricDub.run("timer();");
// results reported in Green (1997, chapter 19)
// b = [ -1.498, 0.379, 0.010, 0.464 ]

var r = EricDub.logit("grade", "const", "psi", "tuce", "gpa");
// results reported in James LeSage book "Applied Econometrics using MATLAB" (p.223):
// b = [  - 13.021347  2.3786877  .0951577  2.8261126 ]
r.show();
