// ms_estimate: estimate a MSVAR model by the maximum likelihood method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("us_revu");
EricDub.bounds("1967m4", "2004m2");
EricDub.run("""
[x,namex,z]=explouniv(['100*(lagts(1,log(us_revu))-lagts(3,log(us_revu)))';...
'100*(lagts(2,log(us_revu))-lagts(4,log(us_revu)))';'100*(lagts(3,log(us_revu))-lagts(5,log(us_revu)))'],'const')

y=explone('100*(log(us_revu)-lagts(2,log(us_revu)))'); grocer_MS_K=1; grocer_MS_T=size(y,1);
""");
var r = EricDub.ms_estimate(EricDub.get("y"), EricDub.get("x"), EricDub.get("z"), 3, 1, 4, EricDub.eval("size(y,1)"),
    2, 2, 3, EricDub.NA, false, false, false, false, false, false, "optim",
    EricDub.eval("tlist(['optim options';'optim';'optim ineq';'nelmead';'convg'],',''ar'',1e4,1e4','',',2*%eps,1000',1.0e-5)"));

// This example provides the estimation of a MS model on US (inverse) unemployment rate, with the constant (variable z) switching, type of moodel set to 4 (arg # 6: 4), 2 states (arg # 7: 2),
// variances switching (arg # 8: 2), variances unconstarined (arg # 9: 3, irrelevant in that case), no a priori datation (arg 10: 4), no starting values (arg # 11 to 14: %f),
// numerical increment used to calculate the gradient and hessain set to sqrt(%eps) (arg # 15) et %ep^0.25 (arg # 16).
// Except for simulations, you should better use function ms_reg (in this case) or ms_mean or ms_var
