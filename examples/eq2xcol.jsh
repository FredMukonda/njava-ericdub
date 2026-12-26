// eq2xcol: transforms a list of strings into the column vector equal to the evaluation of the list of equations contained in grocer_listeq at point grocer_a
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var rols = EricDub.ols("lm1", "ly", "lp", "rnet", "const");
var grocer_a = rols.get("beta");
grocer_a.show();
EricDub.let("grocer_a", grocer_a);
EricDub.let("rols", rols);
EricDub.run("[grocer_x,grocer_boundsvarb,grocer_prests]=eq2xcol(-rols('beta'),'lm1-grocer_a(1)*ly-grocer_a(2)*lp-grocer_a(3)*rnet-grocer_a(4)',%f,%f)");
// this example stores in a vector the residuals of the first stage cointegration relationship between lm1, ly, lp and rnet,
// as well as the corresponding time bounds and the presence of a ts
