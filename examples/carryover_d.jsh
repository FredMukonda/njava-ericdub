// carryover_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load French cpi collected in February 2022, that ends in January
EricDub.run("global GROCERDIR;load(GROCERDIR+'/data/fra_cpi.dat')");
// calculate the annual carryover
var cpi_a = EricDub.carryover(EricDub.eval("fra_cpi"), "a");
cpi_a.show();
EricDub.let("cpi_a", cpi_a);
EricDub.run("disp(cpi_a)");
// calculate the quarterly carryover
var cpi_q = EricDub.carryover(EricDub.eval("fra_cpi"), "q");
cpi_q.show();
EricDub.let("cpi_q", cpi_q);
EricDub.run("disp(cpi_q)");
