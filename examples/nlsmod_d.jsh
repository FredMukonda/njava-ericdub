// nlsmod_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");
EricDub.load("small_db");
EricDub.bounds("1981q1", "2005q4");
// In the small model, estimate by non-linear least squares the equation td_p6_d1
// Estimated coefficients are stored into the small model tlist and
// the whole estimation results are stored into tlist rp6_d1:
EricDub.nlsmod(EricDub.get("small"), EricDub.get("small_db"), "td_p6_d1", "save=%t");
