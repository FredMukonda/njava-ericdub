// ADF_individual: ADF (1981) Unit Root Tests on Individual Times Series Augmented Dickey Fuller Tests for a collection of series entered as matrix. Lag Selection is perfromed with the k-max Criterion proposed by Dickey
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var Y = EricDub.explone(EricDub.eval("dblist(GROCERDIR+'/data/gdpan_oecd.dat')"));
// extract matrix of data present in database
EricDub.ADF_Individual(Y, 0, EricDub.NA, 5, 0.05).show();
// provides the ADF test for all Y columns, with a constant but not trend (arg # 2 = 0),
// the Lag order to be determined by the programm (arg # 3 = %nan),
// the maximum number of lags set to 5(arg # 4 = 5), a 5% significance level (arg # 5 = 0.05).
