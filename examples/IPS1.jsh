// IPS1: Im, Pesaran and Shin (2003) test of unit root "Testing for Unit Root in Heterogeneous Panels", Journal of Econometrics, 115, p. 53-74
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var Y = EricDub.explone(EricDub.eval("dblist(GROCERDIR+'/data/gdpan_oecd.dat')"));
// extract matrix of data present in database

EricDub.let("Y", Y);
var res = EricDub.IPS1(EricDub.eval("log(Y)"), 0, 5, 0.05);

// Example provides the IPS test for all Y columns, with a constant but not trend (arg # 2 = 0), the maximum number of lags set to 5 (arg # 3 = 5).
