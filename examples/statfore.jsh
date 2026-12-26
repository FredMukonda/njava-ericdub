// statfore: provides a static forecast from an equation estimated by ols(), hwhite(), olst(), lad(),
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("r = hendryericsson();statfore(r, '1985q1', '1989q3 ')");
// Example shows the static forecast made on period 1985q1 to 1989q3 with Hendry and Ericsson preferred specification.
var r2 = EricDub.ols(EricDub.eval("r('y')"), EricDub.eval("r('x')"));
EricDub.statfore(r2, new double[][]{{0.02, 0.01, 0.03, 0.015, 1}}).show();
// Example shows a static forecast made with the same model, but estimated now with the corresponding vectors (r('y') and r('x')), and with exogenous values equal to [0.02 0.01 0.03 0.015 1].
