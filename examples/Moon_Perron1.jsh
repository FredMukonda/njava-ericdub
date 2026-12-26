// Moon_Perron1: Moon and Perron (2003) test of unit root "Testing for a Unit Root in Panels with Dynamic Factors", Journal of Econometrics, Elsevier, vol. 122(1), p. 81-126, September
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var Y = EricDub.explone(EricDub.eval("dblist(GROCERDIR+'/data/gdpan_oecd.dat')"));
// extract matrix of data present in database
EricDub.let("Y", Y);
var res = EricDub.Moon_Perron1(EricDub.eval("log(Y)"), 0, 5, "BIC3", "n", "qs");
res.show();
// Provides the Moon and Perron test for all (logarithm of) Y columns, with a constant but not trend (arg # 2 = 0),
// the maximum # of factors allowed set to 5 (arg # 3 = 5),
// the number of factors determined by the criteria 'BIC3' proposed by Bai an Ng (arg # 4 = 'BIC3'),
// the Newey-West bandwidth (arg # 5 = 'n'), and the Quadratic Spectral kernel (arg # 6 = qs').

res = EricDub.Moon_Perron1(EricDub.eval("log(Y)"), 1, 5, "IC1", "n", "b");
res.show();
// provides the Moon and Perron test for all (logarithm of) Y columns, with individual constants and trend (arg # 2 = 1),
// the maximum # of factors allowed set to 5 (arg # 3 = 5),
// the number of factors determined by the criteria 'IC1' proposed by Bai an Ng (arg # 4 = 'IC1'),
// the Newey-West bandwidth (arg # 5 = 'n'), and the Barlett kernel (arg # 6 = b').
