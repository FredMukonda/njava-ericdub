// is_scalar: determines if argument x is scalar
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.is_scalar(5).show();
// returns 1

EricDub.is_scalar(EricDub.eval("ones(4,1)")).show();
// returns 0.
