// mcov: computes x'*u*u'*x References: H. White 1980, Econometrica Vol. 48 pp. 818-838
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("[y,namey,x]=explouniv('delts(lm1-lp)',list('delts(lp)','rnet','lagts(1,lm1-lp-ly)','cte'))");
var rols = EricDub.ols1(EricDub.get("y"), EricDub.get("x"));
rols.show();
var resid = rols.get("resid");
resid.show();
var xuux = EricDub.mcov(EricDub.get("x"), resid);
// Example taken from hwhite. Should not have many other uses.
