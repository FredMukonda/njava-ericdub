// fernandez1: Temporal disaggregation using the Fernandez method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("[y,res] = fernandez1(Y,x,-1,4);");
// If Y and X are taken from the database GROCERDIR+'/data/xesp.dat',
// provides quarterly disaggregation of the (22x1) matrix Y
// (representing annual Spanih exportations) with the (88x1) matrix x.
// Annual series are built by summing quarterly series (3rd arg set to -1);
// the order of aggregation is 4.
