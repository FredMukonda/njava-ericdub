// pltuniv: plots the results of least-squares regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rhe = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const",
    "noprint");

EricDub.pltuniv(rhe);
EricDub.pltuniv(rhe, "all");
// now only the graph of residuals

// These 2 examples do the same thing: graph residuals on a graph and observed and fitted values on another graph.
