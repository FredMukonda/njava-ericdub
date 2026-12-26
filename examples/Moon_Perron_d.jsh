// Moon_Perron_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database
EricDub.load("gdpan_oecd");
// retrieve the names of all variables in database
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();
EricDub.bounds();
EricDub.let("listvar", listvar);
var res = EricDub.Moon_Perron(EricDub.eval("('log('+listvar)+')'"), "kmax=5", "t_order=0", "kernel=qs", "bandwidth=n",
    "criteria=BIC3");
res.show();
