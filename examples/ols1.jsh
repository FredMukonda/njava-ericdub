// ols1: one of the numerous functions performing ordinary least squares: this one assumes that x et y are already a matrix and a vector and does not provide DW, RA2 statistics
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x=grand(15,3,'nor',0,1)
y=x*ones(3,1)+grand(15,1,'nor',0,1)
""");
var r = EricDub.ols1(EricDub.get("y"), EricDub.get("x"));
r.show();

EricDub.let("t", 1);
EricDub.let("nobs", 15);
r = EricDub.ols1(EricDub.get("y"), EricDub.eval("ptrend(t,nobs)"));
r.show();
// example taken from kpss.
