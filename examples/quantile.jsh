// quantile: calculate the quantiles of variables X
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x = grand(15,4,'nor',0,1);");
var y = EricDub.quantile(EricDub.get("x"), new double[][]{{0.025, 0.25, 0.5, 0.75, 0.975}});
y.show();
