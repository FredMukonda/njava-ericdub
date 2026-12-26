// nlsmod: estimate by non-linear least squares an equation of a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
EricDub.load("small_db");
// set the bounds:
EricDub.bounds("1981q1", "2005q4");
// In the small model, estimate by non-linear least squares the equation td_p6_d1
// Estimated coefficients are stored into the small model tlist and
// the whole estimation results are stored into tlist rp6_d1:
EricDub.run("[small,rp6_d1]=nlsmod(small,small_db,'td_p6_d1','save=%t')");
