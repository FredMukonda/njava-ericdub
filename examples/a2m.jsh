// a2m: expand an annual series into a monthly one
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// create an annual ts
var x = EricDub.reshape(EricDub.eval("[1:35]"), "1978a");
x.show();
var y = EricDub.a2m(x);
y.show();
// gives an montly ts, from 1978m1 to 2012m12 with values 1 for all months of year 1978,
// 2 for all months of year 1979...
y = EricDub.a2m(x, 12);
y.show();
// gives a monthly ts from 1978m1 to 2012m12 with %nan values for all non December months
// and 1 for December 1978, 2 for December 1976...
