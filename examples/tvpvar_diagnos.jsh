// tvpvar_diagnos: computes MCMC convergence diagnostics for some type of results (At, Bt, S, Q, W or Htstd) from a tvp-var results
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
EricDub.tvpvar_diagnos(res, "At");
// Provides MCMC convergence diagnoses on Primeceri (2005) TVP VAR for the coefficients of the
// contemporaneous endogenous variables of the structural transformation of the VAR
