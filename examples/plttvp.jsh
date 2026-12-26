// plttvp: plots the coefficients of a time-varying regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("cousa");

EricDub.bounds();
var rols = EricDub.ols("con", "inc", "cte");
var b = rols.get("beta");
b.show();
EricDub.let("rols", rols);
EricDub.run("""
sigu=sqrt(rols('sigu'))
disp('like ols:')
disp(rols('llike'))
timer();
""");
EricDub.let("b", b);
var res = EricDub.tvp("con", "inc", "cte", "R=sigu", "Q=0.1*eye(2,2)", "priorb0=b", "priorv0=100000*eye(2,2)",
    "tvpmeth=1", "optfunc=optim", "noprint");
EricDub.plttvp(res);
