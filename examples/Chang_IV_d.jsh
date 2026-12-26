// Chang_IV_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();
EricDub.let("listvar", listvar);
EricDub.run("data=log(explone(listvar))");
EricDub.bounds();
var res = EricDub.Chang_IV(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
res.show();
