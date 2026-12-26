// The commands of chapter 16 of the manual of Grocer (kalman)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("cousa");
var rols = EricDub.ols("con", "inc", "cte", "noprint");
var b = rols.get("beta");
b.show();
EricDub.let("rols", rols);
EricDub.run("sigu=sqrt(rols('sigu'))");
rols.get("llike").show();   // for the sake of comparison, provides the log-likehood of
// estimate the tvp model by
EricDub.let("b", b);
var r1 = EricDub.tvp("con", "inc", "cte", "R=sigu", "Q=0.1*eye(2,2)", "priorb0=b", "priorv0=100000*eye(2,2)",
    "tvpmeth=1");
r1.get("betat").show();
