// Chang_IV1: Chang (2002) unit root test "Nonlinear IV unit root test in panels with cross- sectional dependency", Journal of Econometrics, 110, 261-292
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var Y = EricDub.explone(EricDub.eval("dblist(GROCERDIR+'/data/gdpan_oecd.dat')"));
// extract matrix of data present in database
EricDub.let("Y", Y);
var res = EricDub.Chang_IV1(EricDub.eval("log(Y)"), 0, EricDub.NA, 5, 1, 0.05);
res.show();
// Provides the Chang test for all (logartithm of) Y columns,
// with a constant but not trend (arg # 2 = 0),
// the Lag order to be determined by the program (arg # 3 = %nan),
// the maximum number of lags set to 5  (arg # 4 = 5),
// the function F(x)=x*exp(-ci*|x|) used as an instrument generating function (arg # 5 set to 1)
// and a 5% significance level (arg # 5 set to 0.05).

res = EricDub.Chang_IV1(Y, 1, EricDub.eval("2*ones(size(Y,2),1)"), EricDub.NA, 2, 0.1);
res.show();
// Provides the Chang test for all (logartithm of) Y columns,
// with a constant and a trend (arg # 2 = 1),
// the Lag order set to 2 for all variables,
// the maximum number of lags set to %nan because it is irrelevant (arg # 4 = %nan),
// the function F(x)=I(|x|<K) used as an instrument generating function (arg # 5 set to 2)
// and a 10% significance level (arg # 6 set to 0.1).
