// delts: Compute x(t)-x(t-n) for a timeseries x
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var y = EricDub.delts(EricDub.get("lm1"));
y.show();
// simple differentiation of the ts lm1
y = EricDub.delts(1, EricDub.get("lm1"));
y.show();
// simple differentiation of the ts lm1
y = EricDub.delts(4, EricDub.get("lm1"));
y.show();
// y=lm1-lm1(-4) (i.e: year on year difference)
y = EricDub.delts(-3, EricDub.get("lm1"));
y.show();
// y=lm1-lm1(+3)
