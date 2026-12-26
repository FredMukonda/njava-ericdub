// pbetween: performs Between Estimation for Panel Data (for balanced or unbalanced data)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
var r2 = EricDub.pbetween("y", EricDub.get("judgepanel"));
// Provides between panel estimation on Judge et alii example.
