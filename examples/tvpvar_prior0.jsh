// tvpvar_prior0: from broad parameters entered by the user, provide the prior tlist needed by fucntion Hetero_TVP_VAR function
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("stacksize('max')");
EricDub.load("primiceri");
EricDub.run("mkdir(GROCERDIR+'\\temp')");
EricDub.let("nlag", 2);
EricDub.bounds("1953q3", "1963q2");
var prior = EricDub.tvpvar_prior0(EricDub.get("nlag"), 4, 4, 0.01, 0.01, 0.1,
    new String[]{"Inflation", "Unemployment", "rate_3m"});
prior.show();
// returns the prior as defined by Primiceri (2005): dilatation factors applied to the ols estimates
// of A0 and B0 over the training sample '1953q3' to '1963q2' set to 4, the the dilatation factors
// applied, squared, to (n+1) for the inverse Wishart prior of W, Q and S set 0.01, 0.01 and 0.1
// respectively
