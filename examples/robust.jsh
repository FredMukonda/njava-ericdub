// robust: robust regression using iteratively reweighted least-squares
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var r = EricDub.robust("huber", EricDub.eval("3.38e-4'"), "delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))",
    "rnet", "lagts(1,lm1-lp-ly)", "cte");
r = EricDub.robust("andrew", EricDub.eval("3.38e-4'"), "delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))",
    "rnet", "lagts(1,lm1-lp-ly)", "cte", "noprint");
// These examples shows the results of a robust regression on Hendry and Ericsson's preferred regression, using huber's weighting scheme in example 1 and andrew's one in example 2. Results are not displayed in example 2.
