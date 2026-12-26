// hypg_rnd: hypergeometric random draws prob(X=x) = (N)^-1 (K)(N-K) (n) (x)(n-x)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var p = EricDub.hypg_pdf(100, 15, 20, 30);
p.show();
