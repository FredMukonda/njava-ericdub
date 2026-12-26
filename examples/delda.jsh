// delda: Compute x(t)-x(t-n) for a timeseries or a tsmat x while ignoring na values
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("Daily_P");
var y = EricDub.delda(EricDub.get("P"));
y.show();
// simple differentiation of the daily ts P
y = EricDub.delda(1, EricDub.get("P"));
y.show();
// simple differentiation of the daily ts P
y = EricDub.delda(4, EricDub.get("P"));
y.show();
// y= P-P(-4)
y = EricDub.delda(-3, EricDub.get("P"));
y.show();
// y= P-P(+3)
