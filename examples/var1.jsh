// var1: performs vector autogressive estimation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");
EricDub.bounds();
var dy = EricDub.explone(new String[]{"delts(log(rfa_inv))", "delts(log(rfa_inc))", "delts(log(rfa_cons))"});
dy.show();
var rvar = EricDub.var1(dy, 2, EricDub.EMPTY);
rvar.show();
// a var with constant and 2 lags
var y = EricDub.explone(new String[]{"log(rfa_inv)", "log(rfa_inc)", "log(rfa_cons)"});
y.show();
EricDub.let("y", y);
EricDub.run("trend=[1:size(y,1)-2]'");
rvar = EricDub.var1(y, 2, EricDub.get("trend"));
rvar.show();
// a var with trend and constant and 2 lags
