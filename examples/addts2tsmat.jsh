// addts2tsmat: add timeseries to a tsmat
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");   // trasnforms Hendry and Ericsson database
var tsmat = EricDub.db2tsmat(EricDub.eval("GROCERDIR+'/data/bdhenderic.dat'"));   // trasnforms Hendry and Ericsson database into a tsmat
EricDub.run("m1=exp(lm1) // calculate m1 from lm1");
// add m1 to the tsmat
var tsmat2 = EricDub.addts2tsmat(tsmat, "m1");
tsmat2.show();
