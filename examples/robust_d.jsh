// robust_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using robust(),
// prt_reg(),
// plt_reg(),
// Iteratively re-weighted least-squares robust regression
// USAGE: robust_d

// generate data with 2 outliers

EricDub.run("""
exo = rand(100,3,'n');

exo(:,1) = ones(100,1);
bet = ones(3,1);
evec = rand(100,1,'n');

endo = exo*bet + evec;
""");
// put in 2 outliers
EricDub.run("""
endo(75,1) = 10.0;
endo(90,1) = -10.0;
""");
// get weighting parameter from OLS
// (of course you're free to do differently)
var reso = EricDub.ols("endo", "exo");
var sige = reso.get("sige");

// set up storage for bhat results
EricDub.run("""
bsave = zeros(3,6);
bsave(:,1) = ones(3,1);
""");
// loop over all methods producing estimates

EricDub.let("sige", sige);
EricDub.run("wparm = 2*sqrt(sige); // set weight to 2 sigma");
EricDub.let("wfunc", "huber");
var res = EricDub.robust(EricDub.get("wfunc"), EricDub.get("wparm"), "endo", "exo");
EricDub.let("res", res);
EricDub.run("bsave(:,2) = res('beta');");
EricDub.let("wfunc", "ramsay");
res = EricDub.robust(EricDub.get("wfunc"), EricDub.get("wparm"), "endo", "exo");
EricDub.let("res", res);
EricDub.run("bsave(:,3) = res('beta');");
EricDub.let("wfunc", "andrew");
res = EricDub.robust(EricDub.get("wfunc"), EricDub.get("wparm"), "endo", "exo");
EricDub.let("res", res);
EricDub.run("bsave(:,4) = res('beta');");
EricDub.let("wfunc", "tukey");
res = EricDub.robust(EricDub.get("wfunc"), EricDub.get("wparm"), "endo", "exo");
EricDub.let("res", res);
EricDub.run("bsave(:,5) = res('beta');");
EricDub.let("reso", reso);
EricDub.run("""
bsave(:,6) = reso('beta')

mat2print=['true beta' 'Huber  t' 'Ramsay' 'Andrews' 'Tukey' 'OLS';...
             string(bsave)]
""");
EricDub.printmat(EricDub.get("mat2print"), EricDub.eval("%io(2)"));
EricDub.get("bsave").show();
