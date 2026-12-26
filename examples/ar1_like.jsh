// ar1_like: evaluate ols model with AR1 errors log-likelihood
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("[y,namey,x]=explouniv('delts(lm1-lp)',list('delts(lp)','rnet','lagts(1,lm1-lp-ly)','cte'))");
var rols = EricDub.ols1(EricDub.get("y"), EricDub.get("x"));
rols.show();
EricDub.let("rols", rols);
EricDub.run("parm=[0.2 ; rols('beta') ; rols('sigu')]");
// minus the likelihood of a regression with AR(1) residuals: parm = rho, coefficients, variance
var f = EricDub.ar1_like(EricDub.get("parm"), EricDub.get("y"), EricDub.get("x"));
f.show();
