// iv_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using iv(),
// Two-stage Least-squares
// USAGE: tsls_d

EricDub.let("nobs", 200);
EricDub.run("""
x1 = rand(nobs,1,'n');
x2 = rand(nobs,1,'n');
""");
EricDub.let("b1", 1);
EricDub.let("b2", 1);
EricDub.run("iota = ones(nobs,1);");
EricDub.run("""
y1 = zeros(nobs,1);
y2 = zeros(nobs,1);
evec = rand(nobs,1,'n');
""");
// create simultaneously determined variables y1,y2
EricDub.run("""
y1 = iota+x1+evec;
y2 = iota+y1+x2+evec;
""");
// do ols regression

var result1 = EricDub.ols(EricDub.get("y2"), EricDub.eval("[y1,iota,x2]"));

// do iv regression
var result2 = EricDub.iv("y2", "endo=y1", "exo=iota;x2", "ivar=iota;x1;x2");
result1.show();
