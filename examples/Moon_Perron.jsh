// Moon_Perron: Moon and Perron (2003) test of unit root "Testing for a Unit Root in Panels with Dynamic Factors", Journal of Econometrics, Elsevier, vol. 122(1), p. 81-126, September
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database containing the GDP for 25 countries in the OECD over the period 1963-2003
EricDub.load("gdpan_oecd");
// retrieve the names of all variables in database
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();

EricDub.let("listvar", listvar);
var res = EricDub.Moon_Perron(EricDub.eval("('log('+listvar)+')'"), "kmax=5", "t_order=0", "kernel=qs", "bandwidth=n",
    "criteria=BIC3");
// This example (taken from Moon_Perron_d()) provides the Moon and Perron test for the log of gdp of 25 OECD countries,
// with individual constants but no trends ('t_order=0'), the maximum # of factors allowed set to 5 ('kmax=5'),
// the number of factors determined by the criteria 'IC1' proposed by Bai an Ng ('criteria=IC1'),
// the Newey-West bandwidth ('bandwidth=n') and the Quadratic Spectral kernel ('kernel=b').

res = EricDub.Moon_Perron(EricDub.eval("('log('+listvar)+')'"), "kmax=5", "t_order=0", "kernel=b", "bandwidth=n",
    "criteria=IC1");
// This Example does the same but with the criteria 'IC1' proposed by Bai an Ng ('criteria=IC1') and the Barlett kernel ('kernel=b').
