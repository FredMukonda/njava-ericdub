// contrib: Calculates contribution of variable vari to the evolution of an endogenous variable, with response function mainf_proxy
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var rnet_mainf = EricDub.mainf(EricDub.eval("[(1-0.1746071)-0.0928556;0.1746071]"), -0.6296264);
var rnet_contrib = EricDub.contrib(EricDub.eval("delts(rnet)"), rnet_mainf);
rnet_contrib.show();

EricDub.load("bdhenderic");
rnet_mainf = EricDub.mainf(EricDub.eval("[(1-0.1746071)-0.0928556;0.1746071]"), -0.6296264, 107);
rnet_contrib = EricDub.contrib(EricDub.eval("delts(rnet)"), rnet_mainf);
rnet_contrib.show();

// The two examples calculate the contribution of the interest rate to the delta of logarithm of m1 according to Hendry and Ericsson
// model (estimated by grocer function hendryericsson(). In the first one, the moving average approximation has been calculated
// only for the 100 first terms (default of mainf); Therefore contrib has given the message "WARNING:# of terms in the response
// function are lower than the # of observations". In the second example, this number of terms has been adjusted to the length
// of the ts and the warning message no longer occurs.
