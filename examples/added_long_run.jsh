// added_long_run: long-run relation by DOLS, FMOLS and CCR
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

var d = EricDub.dols(2, 2, "lm1", "lp", "ly", "rnet", "const");      // 2 leads, 2 lags
var f = EricDub.fmols(-1, "lm1", "lp", "ly", "rnet", "const");       // -1: bandwidth from the sample size
var c = EricDub.ccr(-1, "lm1", "lp", "ly", "rnet", "const");
String.format("price elasticity of money: DOLS %.3f, FMOLS %.3f, CCR %.3f", d.vec("beta")[0], f.vec("beta")[0], c.vec("beta")[0]);
