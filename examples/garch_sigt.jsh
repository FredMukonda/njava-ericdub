// garch_sigt: generate garch model sigmas over time given maximum likelihood estimates
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("garchd");

EricDub.bounds("1949q1", "1983q4");
var r1 = EricDub.ols("gnpdef", "cte", "lagts(gnpdef)", "lagts(2,gnpdef)", "lagts(3,gnpdef)", "lagts(4,gnpdef)");
var bet = r1.get("beta");
var s = r1.get("sige");
EricDub.run("[y,namey,x]=explouniv('gnpdef',list('cte','lagts(gnpdef)','lagts(2,gnpdef)','lagts(3,gnpdef)','lagts(4,gnpdef)'));");
EricDub.let("bet", bet);
EricDub.let("s", s);
EricDub.run("parm=[bet ; s ; 0 ; 0 ]");
var sigt = EricDub.garch_sigt(EricDub.get("y"), EricDub.get("x"), EricDub.get("parm"), 1, 1);
