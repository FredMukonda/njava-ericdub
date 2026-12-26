// a2q: expand an annual series into a quarterly one
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// create an annual ts
var x = EricDub.reshape(EricDub.eval("[1:35]"), "1978a");
x.show();
var y = EricDub.a2q(x);
y.show();
// gives an montly ts, from 1978q1 to 2012q4 with values 1 for all quarters of year 1978,
// 2 for all quarters of year 1979...
y = EricDub.a2q(x, 4);
y.show();
// gives a quarterly ts from 1978q1 to 2012q4 with %nan values for all quarters except the last one of the year
// and 1 for the 4-th quarter of 1978, 2 for December 1976...
