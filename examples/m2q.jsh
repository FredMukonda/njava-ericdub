// m2q: transform monthly data into quarterly ones
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// ceate a monthly ts
var x = EricDub.reshape(EricDub.eval("[1:24]"), "1978m2");
x.show();
// provides a quarterly ts, from 1978q2 to 1979q4 with values 12, 21, 30, 39, 48, 57, 66
var y = EricDub.m2q(x);
y.show();
// provides a quarterly ts, from 1978q2 to 1979q4 with values 12, 21, 30, 39, 48, 57, 66
y = EricDub.m2q(x, -1);
y.show();
// provides a quarterly ts, from 1978q1 to 1979q4 with values 2, 5, 8, 11, 14, 17, 20, 23
y = EricDub.m2q(x, 3);
y.show();
