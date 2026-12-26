// lagda: Compute x(t-n) for a timeseries or a tsmat x, while ignoring na values
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("Daily_P");
var y = EricDub.lagda(EricDub.get("P"));
y.show();
// y is P lagged once.
y = EricDub.lagda(4, EricDub.get("P"));
y.show();
// y is x lagged four times.
y = EricDub.lagda(-1, EricDub.get("P"));
y.show();
// y is P forwarded once.
