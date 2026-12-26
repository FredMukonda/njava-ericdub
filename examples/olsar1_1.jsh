// olsar1_1: computes maximum likelihood ols regression for AR1 errors
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x=grand(15,3,'nor',0,1)
y=x*ones(3,1)+autocum(grand(15,1,'nor',0,1),0.8)
opt_optim=tlist(['optim options';'optim';'optim ineq';'nelmead';'convg'],',''ar'',1e4,1e4','',',2*%eps,1000',1e-5)
""");
var rolsar1 = EricDub.olsar1_1(EricDub.get("y"), EricDub.get("x"), "optim", EricDub.get("opt_optim"));
rolsar1.show();
