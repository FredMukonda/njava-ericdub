// newey_west: perform the Newey_West variance estimator if no truncation lag (l) is provided by the user, then it is fixed at floor(5*nobs^0.25)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var r = EricDub.ols("lm1", "const", "trend(1,length(series(lm1)))");
EricDub.let("r", r);
var sigma1 = EricDub.newey_west(EricDub.eval("r('resid')"), 10);
sigma1.show();
var sigma2 = EricDub.newey_west(EricDub.eval("r('resid')"));
sigma2.show();
// default length used (here it amounts to 16)
