// olst_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using olst(),
// ols with t-distributed errors estimation

EricDub.run("""
b = ones(5,1);
xmat = rand(100,4,'n');
exo = [ones(100,1),xmat];
""");
// generate t-distributed errors
EricDub.run("""
evec = tdis_rnd(100,2)*.5;
endo = exo*b+evec;
""");
// do ols regression
var result = EricDub.ols("endo", "exo");

// do robust t-distributed errors regression
var lresult = EricDub.olst("endo", "exo", "maxit=1000", "crit=.0001");
