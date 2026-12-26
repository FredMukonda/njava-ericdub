// rolreg: computes rolling/recursive regression and performs h-step ahead forecasts
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// Examples taken from rolreg_d() :
EricDub.load("industrial");
EricDub.bounds();
var ri = EricDub.rolreg("delts(log(y))", "ypast", "delts(yfut)", "cte", "dates=['1992q1' '2003q4']", "hstep=4", "mul=1",
    "recu");
// Out-of-sample forecasts 4 quarters ahead, forecasts from 1 to 4 quater are stored, with recursive estimation

ri = EricDub.rolreg("delts(log(y))", "ypast", "delts(yfut)", "cte", "dates=['1992q1' '2003q4']", "hstep=1", "roll");
// Out-of-sample forecasts 1 quarter ahead with rolling estimation
