// ivmod: estimate with instrumental variables an equation of a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
EricDub.load("small_db");
// set the bounds:
EricDub.bounds("1981q1", "2005q4");
// estimate the equation '
EricDub.run("[small,riv]=ivmod(small,small_db,'td_p523_d1','delts(1,td_dint_dhs1)',['delts(demmon)','const'],'save=%t')");
