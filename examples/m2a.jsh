// m2a: transforms monthly data into quarterly ones
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// ceate a monthly ts
var x = EricDub.reshape(EricDub.eval("[1:35]"), "1978m4");
x.show();
// gives an annual ts, from 1979a to 1980a with values 186 and 330
var y = EricDub.m2a(x);
y.show();
// gives an annual ts, from 1979a to 1980a with values 186 and 330
y = EricDub.m2a(x, -1);
y.show();
// gives an annual ts, from 1979a to 1981a with values 11, 23, 35
y = EricDub.m2a(x, 3);
y.show();
