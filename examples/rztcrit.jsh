// rztcrit: return critical values for the Zt statistic used in cadf()
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var rescadf = EricDub.cadf(0, 2, "lm1", "ly", "lp", "rnet", "noprint");
var rols = EricDub.ols("lm1", "ly", "lp", "rnet", "const", "noprint");
EricDub.let("grocer_p", 0);
EricDub.let("rescadf", rescadf);
EricDub.let("rols", rols);
var crit = EricDub.rztcrit(EricDub.eval("rescadf('nobs')"), EricDub.eval("(size(rols('x'),2)-grocer_p)-1"),
    EricDub.get("grocer_p"));
crit.show();
// A somehow complex example taken from cadf.
crit = EricDub.rztcrit(100, 4, 1);
crit.show();
// Provides the critical values for a cointegrating relation with 100 observations, 4 variables and a simple time trend.
