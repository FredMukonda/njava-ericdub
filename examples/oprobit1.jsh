// oprobit1: evaluate probit log-likelihood
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gunther");
EricDub.run("""
[y,namey,x]=explouniv('rrating',['asset' 'equ' 'growth' 'loa' 'metro' 'prl'])
opt_optim=tlist(['optim options';'optim';'optim ineq';'nelmead';'convg'],',''ar'',1e4,1e4','',',2*%eps,1000',1e-5)
""");
var res = EricDub.oprobit1(EricDub.get("y"), EricDub.get("x"), EricDub.eval("[zeros(6,1);-1;0;1]"), "optim",
    EricDub.get("opt_optim"));
res.show();
