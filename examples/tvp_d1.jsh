// tvp_d1: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("cousa");

EricDub.bounds();
var rols = EricDub.ols("con/10000", "inc/10000", "cte");
var b = rols.get("beta");
b.show();
EricDub.let("rols", rols);
EricDub.run("sigu=sqrt(rols('sigu'))");
System.out.println("like ols:");
EricDub.run("""
disp(rols('llike'))
timer();
""");
EricDub.let("b", b);
var r1 = EricDub.tvp("con/10000", "inc/10000", "cte", "R=sigu", "Q=0.0001*eye(2,2)", "priorb0=b",
    "priorv0=1000*eye(2,2)", "tvpmeth=1");

var Q1 = r1.get("Q");
Q1.show();
var R1 = r1.get("R");
R1.show();
var nobs = r1.get("nobs");
nobs.show();
var betat = r1.get("betat");
betat.show();
EricDub.let("betat", betat);
EricDub.let("nobs", nobs);
EricDub.run("""
betat1=betat(2:nobs,1)-betat(1:nobs-1,1)
betat2=betat(2:nobs,2)-betat(1:nobs-1,2)
""");
EricDub.let("r1", r1);
EricDub.run("c=betat1'*betat2/r1('nobs')");
EricDub.let("R1", R1);
EricDub.let("Q1", Q1);
var r2 = EricDub.tvp("con/10000", "inc/10000", "cte", "R=R1", "Q=Q1", "priorb0=b", "priorv0=10000*eye(2,2)",
    "tvpmeth=1a");
r1.show();
