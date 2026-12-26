// Hetero_TVP_VAR_irf: Impulse response function for a Time varying structural VAR with with heteroskedastic covariance matrix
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

EricDub.let("res", res);
EricDub.run("[irf_med,irf_mean,irf_low,irf_up]=Hetero_TVP_VAR_irf(res,['1975q1';'1981q3';'1996q1'],20,0.32)");
// After having estimated Primiceri (2005) tvp-VAR, the irfs are calculated at dates
// '1975q1', '1981q3' and '1996q1', with a 20 periods horizon and a 68% confidence band
