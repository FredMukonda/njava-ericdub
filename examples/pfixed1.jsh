// pfixed1: performs Fixed Effects Estimation for Panel Data (for balanced or unbalanced data) using the within-groups estimation procedure
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
var res = EricDub.pfixed1(EricDub.eval("judgepanel('x')(:,1)"), EricDub.eval("judgepanel('id')"),
    EricDub.eval("judgepanel('x')(:,2)"));
res.show();
// provides the fixed estimation on Judge panel data, taking directly the matrices in the panel tlist
// In this example, y and index should be (nobs x 1) vectors, x a (nobs x k) matrix.
