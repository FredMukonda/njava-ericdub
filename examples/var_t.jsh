// var_t: at each date, variance of the values of n time series
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");   // load Hendry and Ericsson database
var y = EricDub.var_t(EricDub.eval("delts(lm1)"), EricDub.eval("delts(lp)"), EricDub.eval("delts(ly)"));
y.show();
