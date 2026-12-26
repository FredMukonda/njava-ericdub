// prttvp: prints the results of a time-varying regression on the file out
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("cousa");

EricDub.bounds();
var rols = EricDub.ols("con", "inc", "cte");
var b = rols.get("beta");
b.show();
EricDub.let("rols", rols);
EricDub.run("sigu=sqrt(rols('sigu'))");
EricDub.let("b", b);
var r1 = EricDub.tvp("con", "inc", "const", "R=sigu", "Q=0.1*eye(2,2)", "priorb0=b", "priorv0=100000*eye(2,2)",
    "tvpmeth=1", "optfunc=optim", "noprint");

EricDub.prttvp(r1, EricDub.eval("%io(2)"));
