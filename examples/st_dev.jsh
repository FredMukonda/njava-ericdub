// st_dev: calculate the standard deviation of a vector, a timeseries or a tlist in tsmat format<<
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");   // load Hendry and Ericsson database
var y = EricDub.st_dev(EricDub.get("lm1"));
y.show();
