// qreg: perform quantile regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("qreg_d");

var france_clim_t = EricDub.m2q(EricDub.eval("((france_clim_c+lagts(france_clim_c))+lagts(2,france_clim_c))/3"), 2);
france_clim_t.show();
EricDub.let("france_clim_t", france_clim_t);
EricDub.run("france_clim_nl=delts(france_clim_t)*abs(delts(france_clim_t))");
var rqreg = EricDub.qreg("growthr(FRA_GDP)", new double[]{0.05, 0.95}, "const", "france_clim_t", "france_clim_nl",
    "algo=linpro");
// Performs quantile regression on a "bridge" model relating French GDP growth to the French business climate taken from business surveys.
