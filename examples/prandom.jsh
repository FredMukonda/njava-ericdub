// prandom: performs Random Effects Estimation for Panel Data (for balanced or unbalanced data)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
var r2 = EricDub.prandom("y", EricDub.get("judgepanel"));
// Example taken from function panel_d. Provides random panel estimation on Judge et alii example. GLS estimation method is the default one, that is 'swamy'.

EricDub.load("judgepanel");
r2 = EricDub.prandom("y", EricDub.get("judgepanel"), "glsmeth=wallace");
// provides random panel estimation on Judge et alii example, but with GLS estimation method set to 'wallace'.
