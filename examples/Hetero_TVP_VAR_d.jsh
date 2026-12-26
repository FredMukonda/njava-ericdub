// Hetero_TVP_VAR_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 5 minutes.
EricDub.clear();   // an empty workspace

EricDub.run("""
if ~isdir(GROCERDIR+'\\temp') then
   mkdir(GROCERDIR+'\\temp')
end
""");
EricDub.load("primiceri");

EricDub.let("nlag", 2);
EricDub.bounds("1953q3", "1963q2");
var prior = EricDub.tvpvar_prior0(EricDub.get("nlag"), 4, 4, 0.01, 0.01, 0.1,
    new String[]{"Inflation", "Unemployment", "rate_3m"});
prior.show();

EricDub.bounds("1963q3", "2001q3");
var res = EricDub.Hetero_TVP_VAR(EricDub.get("nlag"), new String[]{"Inflation", "Unemployment", "rate_3m"}, 10000, 2000,
    prior, EricDub.eval("GROCERDIR+'\\temp'"), 1000);
res.show();
EricDub.let("res", res);
EricDub.run("save(GROCERDIR+'\\temp\\res_tvpvar.dat','res')");
EricDub.Hetero_TVP_VAR_stdresid(res, EricDub.eval("1:3"), 0.32);
EricDub.run("[irf_med,irf_mean,irf_low,irf_up]=Hetero_TVP_VAR_irf(res,['1975q1';'1981q3';'1996q1'],20,0.32)");
res.show();
