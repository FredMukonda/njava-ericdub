// ppooled1: performs Pooled Least Squares for Panel Data (for balanced or unbalanced data)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
var res = EricDub.ppooled1(EricDub.eval("judgepanel('x')(:,1)"),
    EricDub.eval("[judgepanel('x')(:,2),(0*judgepanel('x')(:,1))+1]"));
res.show();
// provides the pooled estimation on Judge panel data, taking directly the matrices in the panel tlist
