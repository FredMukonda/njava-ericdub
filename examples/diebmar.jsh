// diebmar: Compute Diebold and Mariano test for predictive accuracy while allowing for small sample correction as proposed by Harvey et al
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("industrial");
EricDub.bounds("1979q1", "2003q4");
var ri = EricDub.rolreg("delts(log(y))", "ypast", "delts(yfut)", "cte", "dates=['1992q1' '2003q4']", "hstep=1");
var rb = EricDub.rolreg("delts(log(y))", "delts(lagts(log(y)))", "delts(lagts(2,log(y)))", "cte",
    "dates=['1992q1' '2003q4']", "hstep=1");
EricDub.bounds();

var y_indic = ri.get("yfor");
var y_bench = rb.get("yfor");

EricDub.bounds("1992q2", "2003q4");   // select an appropriate sample period

EricDub.let("y_bench", y_bench);
EricDub.let("y_indic", y_indic);
var rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic", "smallc=1", "trunc=4");
// Examples taken from function diebmar_d(). The forecasted series is delts(log(y)), the benchmark series is y_bench, the alternative
// one is y_indic. Here, a small sample correction is performed and the Barlett window is truncated at 4 lags.
rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic", "smallc=1");
// Now, a small sample correction is performed and the Barlett window is automatically determined
rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic");
// Now, no small sample correction is performed and the Barlett window is the same as in example 2.
