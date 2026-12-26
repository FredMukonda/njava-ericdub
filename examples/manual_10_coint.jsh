// The commands of chapter 10 of the manual of Grocer (coint)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load Hendry and Ericsson data base
EricDub.load("bdhenderic");
// set bounds
EricDub.bounds("1964q3", "1989q2");
// compute ADF test with a trend
EricDub.adf("lm1", 1, 4);
// computes Phillips-Perron test with a trend
EricDub.phil_perr("lm1", 1);
// Computes Schmidt-Phillips unit root test
EricDub.schmiphi("lm1", 1);
// Computes Kwiatkowski, Phillips, Schmidt, Shin stationarity test
EricDub.kpss("lm1", 1);
// Computes Elliott-Rothenberg-Stock test with 4 lags of the differentiated series
EricDub.ers("lm1", 1, 4);
// Augmented Dickey-Fuller cointegration test on residuals
EricDub.bounds();
EricDub.cadf(1, 4, "lm1", "ly", "lp", "rnet");
EricDub.bounds();
var r = EricDub.olsecm(0, "delts(lm1-lp)", "delts(lagts(lm1-lp-ly))",
    "coint=[lagts(lm1-lp-ly);lagts(ly);delts(lp);rnet]");
