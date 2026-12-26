// cffilter: computes Christiano-Fitzgrald filter
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("load(GROCERDIR+'/data/cffilter.dat'); [gdp_f,A]=cffilter(gdp,2,8,'root=1','drift=1','asym')");
// Provides the assymmetric Christiano-Fitzgerald filter for series gdp, with cycles lasting from 2 to 8 quarters, a unit root and a trend.
