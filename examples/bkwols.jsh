// bkwols: computes BKW COND index of a x matrix (with variables studentized to achieve invariance with respect to their scale)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x = grand(200,5,'nor',0,1);
x(:,1) = ones(200,1);
x(:,3) = x(:,2) + grand(200,1,'nor',0,1)*0.05;
""");
// create multioncolinearity between columns 2 and 3
var condindex = EricDub.bkwols(EricDub.get("x"));
// Useful mainly for programming purpose (since bkw does much more).
