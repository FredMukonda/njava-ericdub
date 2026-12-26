// IPS: Im, Pesaran and Shin (2003) test of unit root "Testing for Unit Root in Heterogeneous Panels", Journal of Econometrics, 115, p. 53-74
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database containing the GDP for 25 countries in the OECD over the period 1963-2003
EricDub.load("gdpan_oecd");
// retrieve the names of all variables in database
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();
EricDub.let("listvar", listvar);
var res = EricDub.IPS(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
// Example provides the IPS test all variables in the database, taken in logarithm,
// with a constant but not trend ('t_order=0'), the maximum number of lags set to 4 (arg 'pmax=4').
