// bkw_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("n", 200);
EricDub.let("k", 5);
EricDub.run("""
x = grand(n,k,'nor',0,1);
x(:,1) = ones(n,1);
x(:,3) = x(:,2) + grand(n,1,'nor',0,1)*0.05;
""");
// demonstrate BKW collinearity diagnostics
EricDub.bkw("x");
