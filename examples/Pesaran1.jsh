// Pesaran1: Pesaran (2007) unit root test "A simple panel unit root test in the presence of cross-section dependence", Journal of Applied Econometrics, John Wiley & Sons, Ltd., vol. 22(2), pages 265-312
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var Y = EricDub.explone(EricDub.eval("dblist(GROCERDIR+'/data/gdpan_oecd.dat')"));
// extract matrix of data present in database

EricDub.let("Y", Y);
var res = EricDub.Pesaran1(EricDub.eval("log(Y)"), 0, EricDub.NA, 5, 0.05);
res.show();
// Provides the Pesaran test for all Y columns, with a constant but not trend (arg # 2 = 0),
// the Lag order to be determined by the program (arg # 3 = %nan),
// the maximum number of lags set to 5 (arg # 4 = 5) at a 5% significance level (arg # 5 = 0.05).
