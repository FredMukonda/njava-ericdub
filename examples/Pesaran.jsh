// Pesaran: Pesaran (2007) unit root test "A simple panel unit root test in the presence of cross-section dependence", Journal of Applied Econometrics, John Wiley & Sons, Ltd., vol. 22(2), pages 265-312
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database containing the GDP for 25 countries in the OECD over the period 1963-2003
EricDub.load("gdpan_oecd");
// retrieve the names of all variables in database
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();

EricDub.let("listvar", listvar);
var res = EricDub.Pesaran(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
// Provides the Pesaran test for all variables in the database, taken in logarithm,
// with a constant but not trend ('t_order=0'), the Lag order to be determined by the programm,
// the maximum number of lags set to 4 (arg 'pmax=4').
