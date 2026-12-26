// garch_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using garch(),
// prt(),
// plt(),
// regression model with garch(1,1) errors
// USAGE: garch_d
// Example taken from Green (2000, page 809.) sort-of.
// The model is implicit price deflator
// regressed on 4 lags with constant term
// Green (2000) reports results based on
// data from 48Q2 to 83Q4,
// with y = 100*log(p(t)/p(t-1))
// whereas here we use y = 100*log(p(t)/p(t-4))
// i.e., annualized rates of change rather than quarterly.
// The results are similar (as we would expect)

EricDub.load("garchd");

EricDub.bounds("1949q1", "1983q4");
var r1 = EricDub.ols("gnpdef", "cte", "lagts(gnpdef)", "lagts(2,gnpdef)", "lagts(3,gnpdef)", "lagts(4,gnpdef)");
// do ols for comparison with Green

EricDub.printsep(EricDub.eval("%io(2)"));

// test the presence of conditional heteroskedasticty
EricDub.archz(r1, 4);

var bet = r1.get("beta");
var s = r1.get("ser");

EricDub.let("s", s);
EricDub.let("bet", bet);
var r2 = EricDub.garch("gnpdef", "cte", "lagts(gnpdef)", "lagts(2,gnpdef)", "lagts(3,gnpdef)", "lagts(4,gnpdef)",
    "a0=s^2", "ar=0", "ma=0", "b=bet");
r1.show();
