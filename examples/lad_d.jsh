// lad_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using lad(),
// least-absolute deviations estimation

EricDub.run("b = ones(5,1);");
EricDub.run("xmat = grand(100,4,'nor',0,1);");
EricDub.run("""
exo = [ones(100,1),xmat];
evec = rand(100,1,'n').^4;
""");
// create leptokurtic errors
EricDub.run("endo = exo*b+evec;");
// do ols regression

var rols = EricDub.ols("endo", "exo");
// do the doornik-hansen normality test to check the
// non-nomrality of residuals
EricDub.doornhans(rols);

// do lad regression

var lresult = EricDub.lad("endo", "exo");
lresult.show();
