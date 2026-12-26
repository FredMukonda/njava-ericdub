// garch_trans: function to transform the a0,ar(p),ma(q) parameters parameters of a garch(p,q)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("garchd");

EricDub.bounds("1949q1", "1983q4");
var r1 = EricDub.ols("gnpdef", "cte", "lagts(gnpdef)", "lagts(2,gnpdef)", "lagts(3,gnpdef)", "lagts(4,gnpdef)");
var bet = r1.get("beta");
var s = r1.get("ser");
EricDub.run("[y,namey,x]=explouniv('gnpdef',list('cte','lagts(gnpdef)','lagts(2,gnpdef)','lagts(3,gnpdef)','lagts(4,gnpdef)'));");
EricDub.let("bet", bet);
EricDub.let("s", s);
EricDub.run("p=[bet ; s ; 0 ; 0 ]");
var parmd = EricDub.garch_trans(EricDub.get("p"), 5);

// parmd is the values of the parameters at ols solution
