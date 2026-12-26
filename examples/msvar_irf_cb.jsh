// msvar_irf_cb: calculate confidence bands for impulse response functions for a Markov-switching VAR
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 3 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("msirf_d");
var rms = EricDub.ms_var("all", 2, new String[][]{{"100*delts(log(us_gdp))", "us_un"}}, 2, 2, 3);
var rirf_cb = EricDub.msvar_irf_cb(rms, 20, 99, 0.1);
// example taken from function msvar_irf_d: provides irf confidence bands for the msvar
// estimate stored in tlist rms, at a 20 periods (quarters ) horizon, with 99 draws
