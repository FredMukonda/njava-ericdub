// bma_g1: Bayes model averaging estimates of Fernadez, Levy and Steel
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("crime");

// take log of data
EricDub.let("listn", new String[]{"crime", "m", "ed", "po1", "po2", "lf", "mf", "pop", "nw", "u1", "u2", "gdp",
    "ineq", "prob", "time"});
EricDub.run("""
for i =1:size(listn,1)
	execstr('l'+listn(i)+' = log('+listn(i)+')')
end
[y,namey,x]=explouniv('lcrime',['lm','so','led','lpo1','lpo2','llf','lmf','lpop','lnw','lu1','lu2',...
'lgdp','lineq','lprob','ltime'])
""");
var rbma_g = EricDub.bma_g1(EricDub.get("y"), EricDub.get("x"), 30000, 10000, EricDub.eval("mc3_g"));
// bma_g1 on y (log of crime) and x (explanatory variables), with 30000 draws, 10000 draws discarded,
// mc3 algorithm, default g-prior and maximum # of variables authorized in the models

rbma_g = EricDub.bma_g1(EricDub.get("y"), EricDub.get("x"), 30000, 10000, EricDub.eval("mc3_g"), 0.1, 10);
// the same but with a greater g_priori (0.1 instead of 1/15) and a maximum # of variables limited to 10
