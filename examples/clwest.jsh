// clwest: Compute Clark and West test of forecast accuracy between nested models with the test of of martingal difference hypothesis as a special case
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("industrial");
EricDub.bounds("1979q1", "2003q4");
// out-of-sample foreacasts
var rs = EricDub.rolreg("delts(log(y))", "lagts(ypast)", "delts(lagts(yfut))", "cte", "dates=['1991q4' '2003q4']",
    "hstep=1");

var y_short = rs.get("yfor");

EricDub.bounds("1992q1", "2003q4");   // select an appropriate sample period
EricDub.let("y_short", y_short);
var rscl = EricDub.clwest("delts(log(y))", "y_short", "bench='mdh'");
