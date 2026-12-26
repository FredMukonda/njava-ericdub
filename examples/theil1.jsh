// theil1: computes Theil-Goldberger mixed estimator y = X B + E, E = N(0,sige*IN) c = R B + U, U = N(0,v)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
xmat = rand(100,4,'n');
exo = [ones(100,1),xmat];
evec = rand(100,1,'n');

endo = exo*ones(5,1)+evec;
""");
var r = EricDub.theil1(EricDub.get("endo"), EricDub.get("exo"), EricDub.eval("ones(5,1)"), EricDub.eval("eye(5,5)"),
    EricDub.eval("0.1*eye(5,5)"));
r.show();
// display the estimated parameters
r.get("beta").show();
