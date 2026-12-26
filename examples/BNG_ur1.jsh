// BNG_ur1: Bai and Ng (2004) test of unit root "A PANIC attack on unit root and cointegration", Econometrica, vol; 72, nA.4, p.1127-1177
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var Y = EricDub.explone(EricDub.eval("dblist(GROCERDIR+'/data/gdpan_oecd.dat')"));
// extract matrix of data present in database
EricDub.let("Y", Y);
var res = EricDub.BNG_ur1(EricDub.eval("log(Y)"), 0, "common", 4, 5, "BIC3", 0.05);
res.show();

// Example provides the BNG_ur test for all (logarithm of) Y columns,
// with a constant but not trend (arg # 2 = 0),
// the Lag order common to all variables (arg # 3 = 'common'),
// the maximum number of lags in the ADF test set to 4 (arg # 4 = 4),
// the maximum number of factors set to 5 (arg # 5 = 5),
// the criteria to determine the number of factors set to the BIC criteria proposed by Bai and Ng (2002) (arg # 6 set to 'BIC3')
// and the signficance level for the ADF tests set to 0.05 (arg # 7 = 0.05).
