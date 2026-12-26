// studentize: If x is a vector, substract its mean and divide by its standard deviation. If x is a matrix, do the above for each column
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var y = EricDub.studentize(EricDub.get("lm1"));
y.show();
