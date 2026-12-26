// des_stat_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// demo of function des_stat

EricDub.load("bdhenderic");
var r = EricDub.des_stat("delts(lm1)");
// open a new window: its number is the greatest number of all open window plus one
EricDub.run("""
nw=max(winsid())+1
scf(nw)
""");
// add a grey color
EricDub.run("grey=addcolor([0.8 0.8 0.8]) ;");
EricDub.bounds("1964q1", "1988q4");
var r1 = EricDub.des_stat("delts(lm1)", "nbars=10", "color=grey", "wind=nw");
r1.show();
