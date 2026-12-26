// prtfac_pca: prints the results of a dynamic factor analyis
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessSurvey");

// performs DFA and keep the first factor
var res = EricDub.fac_pca("pp", "fp", "gpp", "gob", "fob", "in", "pnum=6", "snum=1");

EricDub.prtfac_pca(res, EricDub.eval("%io(2)"));

// Prints on screen the tlist result coming from a static factor analysis.
