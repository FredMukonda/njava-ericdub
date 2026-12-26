// db2tsmat: transform a database made of ts in a tsmat
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var tsmat = EricDub.db2tsmat(EricDub.eval("GROCERDIR+'/data/bdhenderic.dat'"));
tsmat.show();
// Converts the existing data base bdhenderic into a tsmat
