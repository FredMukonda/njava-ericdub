// adf: carry out augmented Dickey-Fuller tests on a time-series vector
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.bounds();
EricDub.load("cousa");
EricDub.adf("log(inc)", 1, 4);
// test if the log of income is I(1) with trend
EricDub.adf("log(inc)", 0, 4);
// test if the log of income is I(1) with constant
// Examples taken from function adf_d.
