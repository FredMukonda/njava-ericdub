// tvp_d1c: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
var r = EricDub.tvp("delts(log(rfa_cons))", "cte", "delts(log(rfa_inc))", "delts(log(lagts(rfa_inc)))",
    "delts(log(lagts(rfa_cons)))", "delts(log(lagts(2,rfa_inc)))", "delts(log(lagts(2,rfa_cons)))",
    "optfunc=optim");
r.show();
