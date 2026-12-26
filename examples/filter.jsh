// filter: Kalman filter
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
// the page of filter now corresponds to function filter_like
// the opposite of the likelihood (without its constant) of a model with moving coefficients;
// function kalman minimises it over grocer_param
EricDub.run("grocer_param=[sigu ; 0.01 ; 0.01]");
EricDub.let("b", b);
EricDub.let("y", y);
EricDub.run("grocer_priorb0=b; grocer_priorv0=1000*eye(2,2); grocer_z=ones(size(y,1),1); A=0;");
EricDub.filter_like(EricDub.get("grocer_param"), "[Q,R]=tvp_param1(grocer_param)", y, x,
    EricDub.eval("eye(2,2)"), EricDub.get("grocer_z")).show();
