// panelfit: Compute the fitted values of a panel regression (work with pooled, fixed effect & random effect estimation)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");   // Judge Example with Balanced Panel

// Fixed Effects Estimation
var r1 = EricDub.pfixed("y", EricDub.get("judgepanel"));

// Compute adjustement
var rfit = EricDub.panelfit(r1, EricDub.get("judgepanel"));

// Example taken from function panelfit_d(): compute panel fitted value on Judge et alii data.
