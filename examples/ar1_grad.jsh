// ar1_grad: evaluate minus the gradient of the log-likelihood for ols model with AR1 errors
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
// gradient of the likelihood of a regression with AR(1) residuals: parm = rho, coefficients, variance
var g = EricDub.ar1_grad(EricDub.get("parm"), EricDub.get("y"), EricDub.get("x"));
g.show();
