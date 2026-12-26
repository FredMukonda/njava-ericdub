// values: give the value of a timeseries for a given date
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");   // load Hendry and Ericsson database
var y = EricDub.values(EricDub.get("lm1"), "1985q4");
y.show();
