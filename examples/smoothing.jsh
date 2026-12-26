// smoothing: provide smoothed values from a Kalman filtering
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
EricDub.let("b", b);
var rtvp = EricDub.kalman("[Q,R]=tvp_param1(grocer_param)", y, x, EricDub.EMPTY, EricDub.eval("eye(2,2)"),
    EricDub.eval("[sigu;0.01;0.01]"), "optim", "priorb0=b", "priorv0=1000*eye(2,2)");
// smoothing of the filtered coefficients, as function kalman does it
EricDub.let("rtvp", rtvp);
EricDub.run("[betas,sigmats]=smoothing(eye(2,2),rtvp('betat'),rtvp('betaf'),rtvp('sigmatt'),rtvp('sigmatf'),1)");
