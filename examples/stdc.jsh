// stdc: function that mimics gauss function stdc: takes the standard deviations of each column of a matrix and stores them in a column
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("load(GROCERDIR+'/data/bdhenderic.dat') ; mat=explox(['delts(lm1)','delts(lp)','delts(ly)','rnet'],'',[]);v=stdc(mat)");
// returns:
// v  =
// !    .0205913 !
// !    .0141534 !
// !    .0142649 !
// !    .0376221 !
