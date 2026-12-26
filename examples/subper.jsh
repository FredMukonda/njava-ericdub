// subper: take a timeseries over a subperiod
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");   // load Hendry and Ericsson database
// take lm1 over the 70's
var y = EricDub.subper(EricDub.get("lm1"), "1970q1", "1979q4");
y.show();
