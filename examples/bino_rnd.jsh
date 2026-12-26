// bino_rnd: random sampling from a binomial distribution
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.bino_rnd(15, 0.25, 4, 3);
x.show();
// Provides a (4x3) matrix of random draws from the binomial(5,15) law.
x = EricDub.bino_rnd(15, 0.25);
x.show();
// Provides a scalar drawn for the same law.
