// ridge1: computes Hoerl-Kennard Ridge Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("[y,namey,x]=explouniv('delts(lm1-lp)',['delts(lp)','delts(lagts(1,lm1-lp-ly))','rnet','lagts(1,lm1-lp-ly)','cte'],['1964q3';'1989q2']);");
// perform the ridge regression on the corresponding variables with theta=0.001
var result = EricDub.ridge1(EricDub.get("y"), EricDub.get("x"), 0.001);
result.show();
// display the estimated coefficients:
result.get("beta").show();
