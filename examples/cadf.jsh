// cadf: compute augmented Dickey-Fuller statistic for residuals from a cointegrating regression, allowing for deterministic polynomial trends
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("datajpl");
var r = EricDub.cadf(0, 6, "illinos", "indiana");
// Example taken from function cadf_d. Illinos and indiania are the names of two variables taken from data base jpl.dat
// and these names will be used for printings. First entry is set to 0, which means that no trend is imposed in the
// cointegrating regression. second entry is set to 6, which means that there are 6 lags to the residuals in the second
// stage regression.
r = EricDub.cadf(1, 4, EricDub.get("illinos"), EricDub.get("indiana"));
// Now, a trend is included in the cointegrating regression, 4 lags on residuals in the second stage
// regression and the variables are named 'endogenous' and 'exogenous' respectively when the results are printed.
