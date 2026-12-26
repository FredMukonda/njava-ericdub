// tsmat2ts: transform a tsmat into n ts
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var tsmat = EricDub.db2tsmat(EricDub.eval("GROCERDIR+'/data/bdhenderic.dat'"));   // transforms Hendry and Ericsson database into a tsmat
EricDub.tsmat2ts(tsmat);   // recovers the variables rnet, lm1, lp, ly from the tsmat
