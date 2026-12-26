// pfixed: Performs HAC or standard fixed effects estimation for panel data (for balanced or unbalanced data)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
var r2 = EricDub.pfixed("y", EricDub.get("judgepanel"));
// Example is taken from function panel_d. Provides fixed panel estimation on Judge et alii example.
