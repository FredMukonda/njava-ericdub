// BNG_ur: Bai and Ng (2004) test of unit root "A PANIC attack on unit root and cointegration", Econometrica, vol; 72, n.4, p.1127-1177
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database containing the GDP for 25 countries in the OECD over the period 1963-2003
EricDub.load("gdpan_oecd");
// retrieve the names of all variables in database
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();
EricDub.let("listvar", listvar);
var res = EricDub.BNG_ur(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "kmax=5", "t_order=0", "criteria=BIC3");
// Example (taken from BNG_ur_d()) provides the BNG_ur test provides the Moon and Perron test
// for the log of gdp of 25 OECD countries, with individual constants but no trends ('t_order=0'),
// the maximum # of factors allowed set to 5 ('kmax=5'),
// the number of factors determined by the criteria 'BIC' proposed by Bai an Ng ('criteria=BIC3'),
// the maximum number of lags to the ADF regressions set to 4 ('pmax=4').
