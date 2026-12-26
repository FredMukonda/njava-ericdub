// hpofilter: one-sided HP filter one-sided detrended versions of a series using a white-noise + I(2) model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("Fra_GDP");
var Xf = EricDub.hpofilter(EricDub.get("Fra_GDP"), EricDub.eval("1/1600"));
Xf.show();

// Provides the one-sided equivalent of the traditional Hodrick -Prescott filtering of a quarterly data x
// with parameter lambda=1600, whether x is a ts, a vector, or the name of such a variable between quotes.
