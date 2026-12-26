// theil: computes Theil-Goldberger mixed estimator y = X B + E, E = N(0,sige*IN) c = R B + U, U = N(0,v)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
xmat = rand(100,4,'n');
exo = [ones(100,1),xmat];
evec = rand(100,1,'n');

endo = exo*ones(5,1)+evec;
""");
var r = EricDub.theil(EricDub.eval("ones(5,1)"), EricDub.eval("eye(5,5)"), EricDub.eval("0.1*eye(5,5)"), "endo", "exo");
// This example shows the estimation of endogenous variables 'endo' on exogenous variables 'exo'
// (which should be a (nobsx5) constant matrix), with the relatively tight prior (v=0.1*eye(5,5))
// that each coefficient should be equal to 1 (since c=ones(5,1) and R=eye(5,5)).
