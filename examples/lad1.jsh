// lad1: performs least absolute deviations regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
b = ones(5,1);
xmat = grand(100,4,'nor',0,1);
exo = [ones(100,1),xmat];
""");
// create leptokurtic errors:
EricDub.run("""
evec = rand(100,1,'n').^4;
endo = exo*b+evec;
""");
var result = EricDub.lad1(EricDub.get("endo"), EricDub.get("exo"), EricDub.eval("sqrt(%eps)"), 100);
