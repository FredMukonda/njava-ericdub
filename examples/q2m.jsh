// q2m: expand a quarterly series into a monthly one
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// ceate a quarterly ts
var x = EricDub.reshape(EricDub.eval("[1:35]"), "1978q1");
x.show();
var y = EricDub.q2m(x);
y.show();
// gives a montly ts, from 1978m1 to 2012m12 with values 1 for all months of the first quarter of year 1978,
// 2 for all months of the second quarter of year 1979...
