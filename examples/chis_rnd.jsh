// chis_rnd: generates random chi-squared deviates
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.chis_rnd(18, 2);
x.show();
// Creates a (18x1) vector of draws from the chi-square with 2 degrees of freedom distribution.
x = EricDub.chis_rnd(new double[][]{{4, 2}}, 3);
x.show();
// Creates a (4x2) matrix of draws from the chi-square with 3 degrees of freedom distribution.
