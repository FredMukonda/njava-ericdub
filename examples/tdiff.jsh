// tdiff: produce matrix differences
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x1=ones(7,1);x2=[1:7]';y = tdiff([x1 x2],2)");
// returns
// !   0.    0. !
// !   0.    0. !
// !   0.    2. !
// !   0.    2. !
// !   0.    2. !
// !   0.    2. !
// !   0.    2. !

EricDub.run("r=cumsum(grand(20,1,'nor',0,1));");
var dep = EricDub.tdiff(EricDub.get("r"), 1);
// Example taken from function cadf: vector r is differenciated once.
