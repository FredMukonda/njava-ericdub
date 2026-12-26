// fac_pca_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// with INSEE actual business climate
// labels :
// . pp   = level of past personnal production
// . pf   = level of futur personnal production
// . gob  = level of global order books
// . fob  = level of foreign order books
// . in   = leverl of inventories
// . gpp  = general perspectives of production
// . clim = actual business climate provides by INSEE (french institut of statistics)
EricDub.run("lines(0);");
EricDub.load("BusinessSurvey");

EricDub.bounds();
// performs DFA and keep the first factor
var res = EricDub.fac_pca("pp", "fp", "gpp", "gob", "fob", "in", "pnum=6", "snum=1");
EricDub.let("res", res);
EricDub.run("f1 = 100+10*(res('f1')-mean(series(res('f1'))))/varcov0(series(res('f1')));");
EricDub.pltseries("clim", "f1", "yaxis=[1,2]", "title=Actual and estimated french business climate",
    "legend=[INSEE;DFA]", "styleg=7");
res.show();
