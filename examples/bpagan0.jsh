// bpagan0: Breusch and Pagan heteroscedasticity test low level command: assumes that the x variables, including the constant, have already been stacked in matrix x2
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("[y,namey,x]=explouniv('delts(lm1-lp)',list('delts(lp)','rnet','lagts(1,lm1-lp-ly)','cte'))");
var rols = EricDub.ols1(EricDub.get("y"), EricDub.get("x"));
rols.show();
EricDub.let("rols", rols);
EricDub.run("u2=rols('resid').^2; x2=x; nvar=size(x,2);");
// Breusch and Pagan heteroskedasticity test. Useful mainly for programming purpose (since bpagan does much more).
EricDub.run("[f,f_pvalue,nvar2,r2]=bpagan0(u2,x2,nvar)");
