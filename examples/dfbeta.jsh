// dfbeta: computes BKW (influential observation diagnostics) dfbetas, dffits, hat-matrix, studentized residuals
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
exo = grand(100,6,'nor',0,1);
exo(:,1) = ones(100,1);
exo(:,3) = exo(:,2) + grand(100,1,'nor',0,1)*0.05;

bet = ones(6,1);

endo = exo*bet + grand(100,1,'nor',0,1);
""");
// now add a few outliers
EricDub.run("""
endo(50,1) = 10.0;
endo(70,1) = -10.0;
""");
var result = EricDub.dfbeta("endo", "exo");
// This example is taken from function dfbeta_d. The example provides dfbetas, dffits,
// hat-matrix, studentized residuals for a regression whose endogenous variable is y
// and exogenous variables is a matrix (as in dfbeta_d), a vector or a ts x.
