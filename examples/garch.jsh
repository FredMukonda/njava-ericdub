// garch: regression estimation with garch(p,q) errors y(t) = X(t)*b + e(t), e(t) = N(0,h(t)) h(t) = a0 + ar(1)*h(t-1) + ... + ar(p)*h(t-p) + ma(1)*e(t-1)^2 + ... + ma(q)*e(t-q)^2
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("garchd");

EricDub.bounds("1949q1", "1983q4");
var r1 = EricDub.ols("gnpdef", "cte", "lagts(gnpdef)", "lagts(2,gnpdef)", "lagts(3,gnpdef)", "lagts(4,gnpdef)");
var bet = r1.get("beta");
var s = r1.get("ser");

EricDub.let("s", s);
EricDub.let("bet", bet);
var r2 = EricDub.garch("gnpdef", "cte", "lagts(gnpdef)", "lagts(2,gnpdef)", "lagts(3,gnpdef)", "lagts(4,gnpdef)",
    "a0=s", "ar=0", "ma=0", "b=bet");

// Example taken from function garch_d(). Estimates a garch(1,1) model, taken from Greene's book. Starting values for a0, ar and ma are
// s (in garch_d, s is the estimated variance of the corresponding ols model), 0 and 0. Starting value for b is also taken from
// ols estimation. Optimisation method is maxlik.
