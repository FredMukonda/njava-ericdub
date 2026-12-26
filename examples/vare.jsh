// vare: performs vector autogressive estimation and returns only residuals
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds();
var y = EricDub.explone(new String[]{"log(rfa_inv)", "log(rfa_inc)", "log(rfa_cons)"});
y.show();
EricDub.let("y", y);
EricDub.run("trend=[1:size(y,1)]'");
var resid = EricDub.vare(y, 2, EricDub.get("trend"));
resid.show();

// In this example, residuals from a VAR estimated with 2 lags, a trend and a constant as exogenous variables are calculated.
