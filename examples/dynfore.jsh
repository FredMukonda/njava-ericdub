// dynfore: provides a dynamic forecast from an equation estimated by ols(), hwhite(), olst(), lad(),
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("rhe=hendryericsson();p=dynfore(rhe,'lm1',['1985q1';'1988q4'])");
// provides the dynamic simulation of Hendry and Ericsson money demand equation over the period 1985q1 to 1988q4.
// The endogenous variable is here lm1. Note that the rhs has the form foo(endogenous[...]) where foo is here delts.

EricDub.run("m1=exp(lm1); p=exp(lp); y=exp(ly);");
var rhe2 = EricDub.ols("delts(log(m1)-log(p))", "delts(log(p))", "delts(lagts(1,log(m1)-log(p)-log(y)))", "rnet",
    "lagts(1,log(m1)-log(p)-log(y))", "cte");
var p = EricDub.dynfore(rhe2, "m1", new String[]{"1985q1", "1988q4"});
p.show();
// provides the same simualtion except that the endogenous variable is now m1 and not lm1=log(m1) (and p is therefore m1 simulated).
// The rhs is now of the form foo1(foo2(endogenous[...])) where foo1 is now delts and foo2 log.
