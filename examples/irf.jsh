// irf: Calculates Impulse Response Function for VAR
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
var resirf = EricDub.irf(results, 10, "mres=chol1", "meth=asym");
resirf = EricDub.irf(results, 10, "mres=original", "meth=bootstrap", "ndraws=1000");

// Example taken from function var_d(). In the first one, impulse response is calculated for 10 periods, with shocks calculated from a
// Choleski decomposition, with the asymptotic formula. In the second one, impulse response is calulated for 10 periods, with original
// unorthogonalized shocks, using 1000 draws from the coefficients estimated law.
