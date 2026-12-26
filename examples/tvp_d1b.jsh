// tvp_d1b: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("cousa");

var rols = EricDub.ols("con", "inc", "cte");
var b = rols.get("beta");
b.show();
EricDub.let("Q1", new double[][]{{298.145, -0.208469}, {-0.208469, 1.72402E-4}});
EricDub.run("disp(Q1(1,2)^2/Q1(1,1)/Q1(2,2))");
EricDub.let("R", 72.8722);
EricDub.let("grocer_z", EricDub.EMPTY);
EricDub.run("grocer_param=[sqrt(R) ; vech(Q1)]");
EricDub.let("grocer_func", "[Q,R]=tvp_param1a(grocer_param)");
EricDub.let("b", b);
EricDub.run("""
grocer_priorb0=b
grocer_priorv0=100000*eye(2,2)

disp(-0.5*(filter_like(grocer_param,grocer_func,ts2vec(con),[ts2vec(inc) ones(39,1)],eye(2,2))+39*log(2*%pi)))
""");
// r2=tvp('con','inc','cte','R=72.8722','Q=Q1','priorb0=b','priorv0=100000*eye(2,2)','tvpmeth=1a')
EricDub.run("t2=timer();");
