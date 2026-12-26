// kpss: performs the KPSS test
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.kpss("lm1", 0);
EricDub.kpss("lm1", 1);
// Examples taken from function kpss_d. Provide KPSS test for variable lm1 taken from data base hendryericsson,
// with no time trend and a simple time trend respectively.
