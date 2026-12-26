// Levin_Lin: Levin an Lin (1992) Unit Root Tests on Panel Data Levin, Lin and Chu (2002), Journal of Econometrics
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database containing the GDP for 25 countries in the OECD over the period 1963-2003
EricDub.load("gdpan_oecd");
// retrieve the names of all variables in database
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();

EricDub.let("listvar", listvar);
var res = EricDub.Levin_Lin(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
// Provides the Levin and Lin test for all variables in the database, taken in logarithm,
// with a constant but not trend ('t_order=0'),
// the Lag order to be determined by the program,
// the maximum number of lags set to 4 (arg 'pmax=4'), default bandwidth and kernel.

res = EricDub.Levin_Lin(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0", "bandwidth=N", "kernel=B",
    "noprint");
// does the same but with Newey-West bandwidth ('bandwidth=n') and Barlett kernel ('kernel=b')
// and the results are not printed (but could be printed later with the instruction prt_panelur(res)).
