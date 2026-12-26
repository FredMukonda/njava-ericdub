// lagts: Computes x(t-n) for a timeseries x(t)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// create a ts
var x = EricDub.reshape(EricDub.eval("1:20"), "1985m1");
x.show();
// y is x lagged once.
var y = EricDub.lagts(x);
y.show();
// y is x lagged four times
y = EricDub.lagts(4, x);
y.show();
// y is x forwarded once
y = EricDub.lagts(-1, x);
y.show();
