// phil_perr: compute Phillips-Perron test of a unit root hypothesis based on a Dickey-Fuller/Augmented Dickey-Fuller regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var r = EricDub.phil_perr("lm1", 0, 15);
r = EricDub.phil_perr("lm1", 1);

// Examples taken from fucntion phil_perr_d.
// Example 1 provides the Phillips-Peron test for variable lm1, whitout trend and with a 15 length for the Newey-West window.
// Example 2 provides the Phillips-Peron test for variable lm1, whit trend and with a default length for the Newey-West window.
