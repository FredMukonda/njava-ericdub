// Maddala_Wu1: Maddala and Wu(1999) Test of Unit Root "A Comparative Study of Unit Root Tests with Panel Data and a New simple test", Oxford Bulletin of Economics and Statistics, Special Issue, p. 631-652
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var Y = EricDub.explone(EricDub.eval("dblist(GROCERDIR+'/data/gdpan_oecd.dat')"));
// extract matrix of data present in database
EricDub.let("Y", Y);
var res = EricDub.Maddala_Wu1(EricDub.eval("log(Y)"), 0, EricDub.NA, 5, 0.05);
res.show();
// Example provides the Maddala and Wu test for all Y columns, with a constant but not trend (arg # 2 = 0),
// the Lag order to be determined by the program (arg # 3 = %nan),
// the maximum number of lags set to 5 (arg # 4 = 5) and a 5% significnace level.
