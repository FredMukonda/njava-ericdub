// longrun_variance: Estimate the long run variance of a stationary series (see SalaniA (1999), "Guide Pratique des SAries Stationnaires", Economie et PrAvision, 137, 119-140
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var l = EricDub.longrun_variance(EricDub.eval("series(delts(lm1))"), "qs", "n");
l.show();
var h = l.get("h");
h.show();
// provides the Standard Newey-West estimate of the long-run variance with a floor (4*(T/100)^(2/25)) window width (equivalent to newey_west(x,(4*(T/100)^(2/25))))

EricDub.run("residual=grand(100,2,'nor',0,1); i=1; kern='qs'; bandwitch='a';");
var LRV_func = EricDub.longrun_variance(EricDub.eval("residual(:,i)"), EricDub.get("kern"), EricDub.get("bandwitch"));
LRV_func.show();
// example taken from function Moon_Perron
