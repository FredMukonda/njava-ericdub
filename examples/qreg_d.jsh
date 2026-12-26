// qreg_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("qreg_d");

var france_clim_t = EricDub.m2q(EricDub.eval("((france_clim_c+lagts(france_clim_c))+lagts(2,france_clim_c))/3"), 2);
france_clim_t.show();
EricDub.let("france_clim_t", france_clim_t);
EricDub.run("france_clim_nl=delts(france_clim_t)*abs(delts(france_clim_t))");
var rols = EricDub.ols("growthr(FRA_GDP)", "const", "france_clim_t", "france_clim_nl");

var GDP_f = EricDub.res2ts(rols, "yhat");
GDP_f.show();
var rqreg = EricDub.qreg("growthr(FRA_GDP)", new double[]{0.05, 0.95}, "const", "france_clim_t", "france_clim_nl");

var GDP = EricDub.res2ts(rqreg, "y");
var x = rqreg.get("x");
var bet = rqreg.get("beta");
var bound = rqreg.get("bounds");
EricDub.let("bet", bet);
EricDub.let("x", x);
EricDub.let("bound", bound);
var lower = EricDub.reshape(EricDub.eval("x*bet(:,1)"), EricDub.eval("bound(1)"));
lower.show();
var upper = EricDub.reshape(EricDub.eval("x*bet(:,2)"), EricDub.eval("bound(1)"));
upper.show();
EricDub.let("GDP", GDP);
EricDub.let("GDP_f", GDP_f);
EricDub.let("lower", lower);
EricDub.let("upper", upper);
EricDub.pltseries("GDP", "GDP_f", "lower", "upper", "color=[1;6;2;2]",
    "title=growth rate of GDP: observed, forecasted and 5% confidence band",
    "legend=GDP;forecasted;5% lower band;95% upper band");
rqreg.show();
