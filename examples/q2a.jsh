// q2a: transforms quarterly data into annual ones
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// create a quarterly ts
var x = EricDub.reshape(EricDub.eval("[1:13]"), "1978q2");
x.show();
// returns an annual ts, from 1979a to 1980a with values 22 and 38
var y = EricDub.q2a(x);
y.show();
// returns the same annual ts
y = EricDub.q2a(x, -1);
y.show();
// returns an annual ts, from 1978a to 1981a with values 1, 5, 9, 13
y = EricDub.q2a(x, 2);
y.show();
