// garch_grad2: gradient for garch model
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
var g = EricDub.garch_grad2(EricDub.get("p"), 1, 1, EricDub.get("y"), EricDub.get("x"));
g.show();

// the gradient, derivate of sigt and scores have been caluclated at ols solution. Note that the ser is entered since it is squared in garch_gard2 (contrary to garch_grad)
