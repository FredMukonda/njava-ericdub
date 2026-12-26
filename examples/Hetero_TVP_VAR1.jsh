// Hetero_TVP_VAR1: TVP-VAR Time varying structural VAR with heteroskedastic covariance matrix. ************************************************************ The model is:
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("primiceri");
EricDub.let("nlag", 2);
EricDub.bounds("1953q3", "1963q2");
var prior = EricDub.tvpvar_prior0(EricDub.get("nlag"), 4, 4, 0.01, 0.01, 0.1,
    new String[]{"Inflation", "Unemployment", "rate_3m"});
prior.show();
EricDub.bounds("1963q1", "2001q3");   // caution: bounds are lagged by 2 periods wr the estimation period because of the lags in the VAR
var y = EricDub.explone(new String[]{"Inflation", "Unemployment", "rate_3m"});
y.show();
EricDub.run("z=ones(153,1) .*. eye(3,3)");
var res = EricDub.Hetero_TVP_VAR1(EricDub.get("nlag"), y, EricDub.get("z"), 200, 100, prior,
    EricDub.eval("TMPDIR+'/tvpvar_'"), 100);

// This example reproduces the results of the paper by Primeceri (2005), slightly modified
// by the corridendum by Del Negro and Primiceri (2014): the varaibles are United states inflation
// inflation, unemployment and 3 months interest rates, collected in GROCERDIR+'\data\primiceri.dat')
// database. The number of lags is set to 2, number of useful draws to 200, number of discarded
// draws to 100 and number of draws per database to 100 (the paper uses 10000, 2000 and 2000: raise them for real work). Databases are stored into folder
// the temporary folder. Priors have been set in function tvpvar_prior0, with dilatation factors
// applied to the ols estimates of A0 and B0 over the training sample '1953q3' to '1963q2' set to
// 4, the the dilatation factors applied, squared, to (n+1) for the inverse Wishart prior of W, Q and
// S set 0.01, 0.01 and 0.1 respectively
