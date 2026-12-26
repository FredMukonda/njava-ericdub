// ppooled: Performs HAC or standard pooled effect estimation for panel data (for balanced or unbalanced data)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
var r = EricDub.ppooled("y", EricDub.get("judgepanel"));
// Example is taken from function panel_d. Provides fixed panel estimation on Judge et alii example.
