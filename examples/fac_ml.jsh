// fac_ml: Static factor analysis estimated by the maximum likelihood method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the Spanish yields data used by Enrique M. Quilis for his Faclib matlab toolbox.
EricDub.load("esp_yields");
// performs  the factor estimation on these data with 3 factors, a maximum number of iterations equal to 100 and a convergence criterion equal to 1e-4
var res = EricDub.fac_ml(EricDub.get("esp_yields"), "snum=3", "maxiter=100", "convcrit=1e-4");
