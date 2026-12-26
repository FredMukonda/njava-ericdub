// Maddala_Wu_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database
EricDub.load("gdpan_oecd");
// retrieve the names of all variables in database
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();
EricDub.bounds();
EricDub.let("listvar", listvar);
var res = EricDub.Maddala_Wu(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
res.show();
