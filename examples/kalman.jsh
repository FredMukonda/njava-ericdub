// kalman: maximum likelihood estimation of a kalman model: y(t) = X(t)*B(t) + Z(t)*A + e(t), e(t) = N(0,R) B(t) = Z(t) * B(t-1) + v(t), v(t) = N(0,Q)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("cousa");
EricDub.bounds();
var rols = EricDub.ols("con/10000", "inc/10000", "cte", "noprint");
var b = rols.get("beta");
b.show();
EricDub.let("rols", rols);
EricDub.run("sigu=sqrt(rols('sigu'))");
var y = EricDub.explone("con/10000");
var x = EricDub.explone(new String[]{"inc/10000", "cte"});
// the variance of the measurement equation is known here only up to a parameter,
// the coefficients follow random walks with independent innovations
EricDub.let("grocer_func", "[Q,R]=tvp_param1(grocer_param)");
EricDub.run("grocer_param=[sigu ; 0.01 ; 0.01]");
EricDub.let("b", b);
var rtvp = EricDub.kalman(EricDub.get("grocer_func"), y, x, EricDub.EMPTY, EricDub.eval("eye(2,2)"),
    EricDub.get("grocer_param"), "optim", "priorb0=b", "priorv0=1000*eye(2,2)");
rtvp.get("like").show();
rtvp.get("betat").show();
