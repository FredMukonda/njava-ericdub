// b2m: expand a b-monthly series into a monthly one
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// create a ts avalaible every two months
var x = EricDub.reshape(EricDub.eval("[1:35]"), "1978b1");
x.show();
var y = EricDub.b2m(x);
y.show();
// gives a monthly ts, from 1978m1 to 1983m10 with values 1 for the first 2 months of 1978,
// 2 for the 2 following months of 1978...
y = EricDub.b2m(x, 2);
y.show();
// gives a monthly ts, from 1978m1 to 1983m10 with values %nan,1,%nan,2,...
