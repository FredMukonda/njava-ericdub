// bkfilter: computes Baxter-King filter
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("cffilter");
EricDub.run("[gdp_f,A]=bkfilter('gdp',2,8,3)");
