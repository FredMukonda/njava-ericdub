// ridge_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using ridge(), bkw()
// prt_reg(),
// rtrace(),
// ridge regression, collinearity diagnostics
// and ridge trace
// USAGE: ridge_d

EricDub.bounds();
// generate collinear data set
EricDub.let("n", 100);
EricDub.let("k", 3);
EricDub.run("""
exo = rand(n,k,'n');
exo(:,1) = ones(n,1);
exo(:,3) = exo(:,2)+rand(n,1,'n')*.05;

bet = ones(k,1);

endo = exo*bet+rand(n,1,'n');
""");
EricDub.bkw(EricDub.get("exo"));

var res = EricDub.ols("endo", "exo");

var rres = EricDub.ridge("endo", "exo");

var nvar = rres.get("nvar");
var theta0 = rres.get("theta");
// rtrace(y,x,2*theta0,50,vnames);
rres.show();
