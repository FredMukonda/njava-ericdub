// Hetero_TVP_VAR_stdresid: plots the time-varying standard deviations of residuals from a TVP VAR estimation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("primiceri");
EricDub.let("nlag", 2);
EricDub.bounds("1953q3", "1963q2");
var prior = EricDub.tvpvar_prior0(EricDub.get("nlag"), 4, 4, 0.01, 0.01, 0.1,
    new String[]{"Inflation", "Unemployment", "rate_3m"});
prior.show();

EricDub.bounds("1963q3", "2001q3");
var res = EricDub.Hetero_TVP_VAR(EricDub.get("nlag"), new String[]{"Inflation", "Unemployment", "rate_3m"}, 200, 100,
    prior, EricDub.eval("TMPDIR+'/tvpvar_'"), 100);
res.show();

EricDub.Hetero_TVP_VAR_stdresid(res, EricDub.eval("1:3"), 0.32);
// After having estimated Primiceri (2005) tvp-VAR, the standard deviations of the residuals
// are calculated and graphed for the residuals numbered 1 to 3 (that is here all) and a 68%
// confidence band
