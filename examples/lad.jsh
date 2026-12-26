// lad: performs least absolute deviations regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
b = ones(5,1);
xmat = grand(100,4,'nor',0,1);
exo = [ones(100,1),xmat];
evec = rand(100,1,'n').^4;
""");
// create leptokurtic errors
EricDub.run("endo = exo*b+evec;");
var result = EricDub.lad("endo", "exo");
