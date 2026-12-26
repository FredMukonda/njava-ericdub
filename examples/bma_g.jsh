// bma_g: Compute bayesian model averaging under g-prior with selection of g-prior as proposed by Fernadez et alii (2001)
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
""");
// BMA estimation
var rbma = EricDub.bma_g("lcrime", 30000, "lm", "so", "led", "lpo1", "lpo2", "llf", "lmf", "lpop", "lnw", "lu1", "lu2",
    "lgdp", "lineq", "lprob", "ltime", "burnin=10000", "mcmc='mc3'");

// Example taken from bma_d()
