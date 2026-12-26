// Levin_Lin1: Levin an Lin (1992) Unit Root Tests on Panel Data Levin, Lin and Chu (2002), Journal of Econometrics
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var Y = EricDub.explone(EricDub.eval("dblist(GROCERDIR+'/data/gdpan_oecd.dat')"));
// extract matrix of data present in database
EricDub.let("Y", Y);
var res = EricDub.Levin_Lin1(EricDub.eval("log(Y)"), 0, EricDub.NA, 5, "C", "B", 0.05);
res.show();
// Provides the Levin and Lin test for all Y columns, with a constant but not trend (arg # 2 = 0),
// the Lag order to be determined by the program (arg # 3 = %nan),
// the maximum number of lags set to 5 (arg # 4 = 5).

res = EricDub.Levin_Lin1(Y, 1, EricDub.eval("2*ones(size(Y,2),1)"), EricDub.NA, "N", "B", 0.05);
res.show();
// xample 2 is provides the Levin and Lin test for all Y columns, with a constant and a trend (arg # 2 = 1),
// the Lag order set to 2 for all variables, the maximum number of lags set to %nan because it is irrelevant (arg # 4 = %nan),
// with Newey-West bandwidth (arg 5 set to 'N') and Barlett kernel.
