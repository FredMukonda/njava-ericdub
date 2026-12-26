// numz0: calculate a numerical derivative of function namefunc at point param
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("""
[y,namey,x]=explouniv('delts(lm1-lp)',list('delts(lp)','rnet','lagts(1,lm1-lp-ly)','cte'))
deff('f=ssr(b,y,x)','e=y-x*b; f=e''*e')
""");
// the value of the normal equations evaluated at the ols estimator:
// the results should be approximately (since numz0 calculates a numerical derivative) 0.
var eqn = EricDub.numz0(EricDub.get("ssr"), EricDub.eval("ols0(y,x)"), EricDub.eval("size(x,2)"),
    EricDub.eval("ones(size(x,2),1)"), 1.0E-5, EricDub.get("y"), EricDub.get("x"));
eqn.show();
