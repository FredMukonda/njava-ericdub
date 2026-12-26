// plt_dff: plots the dffits, studentized residuals and hat-matrix diagonal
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
// run dfbeta without printing and plotting the results
var res = EricDub.dfbeta("endo", "exo", "noprint");

// now plot the result
EricDub.plt_dff(res);
