// olsarma1: perform the estimation of ols model with arma errores
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("""
[y,namey,x]=explouniv('delts(lm1-lp)',list('delts(lp)','rnet','lagts(1,lm1-lp-ly)','cte'))
opt_optim=tlist(['optim options';'optim';'optim ineq';'nelmead';'convg'],',''ar'',1e4,1e4','',',2*%eps,1000',1e-5)
""");
// ordinary least squares with AR(1) errors; the starting values are determined by the function
var res = EricDub.olsarma1(EricDub.get("y"), EricDub.get("x"), 0.1, 0, false, EricDub.EMPTY, "optimg",
    EricDub.get("opt_optim"));
res.show();
