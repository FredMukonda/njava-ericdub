// tvp: time-varying parameter maximum likelihood estimation of the linear regression model y(t) = X(t)*B(t) + e(t), e(t) = N(0,R) B(t) = B(t-1) + v(t), v(t) = N(0,Q)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("cousa");
EricDub.bounds();
var rols = EricDub.ols("con", "inc", "cte", "noprint");
var b = rols.get("beta");
b.show();
EricDub.let("rols", rols);
EricDub.run("sigu=sqrt(rols('sigu'))");
EricDub.let("b", b);
var r1 = EricDub.tvp("con", "inc", "cte", "R=sigu", "Q=0.1*eye(2,2)", "priorb0=b", "priorv0=100000*eye(2,2)",
    "tvpmeth=1");
// Example taken from function tvp_d1.
// Here the variance of the innovations of the time varying coefficients is assumed to be diagonal
// and there is a diffuse prior for starting values (tvpmeth=1);
// endogenous variable is 'con', the exogenous ones are'inc' and 'cte';
// starting values are given for R, Q and priorb0; priorv0 is imposed.
