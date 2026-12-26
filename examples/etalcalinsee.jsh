// etalcalinsee: provide Insee's method for desaggegating time series with a high frequency indicator. The regression allows for: (a) AR(1) or RW rAsiduals (b) inclusion or exclusion of a constant
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.bounds();
EricDub.load("EtalCalInsee");

EricDub.run("[yhf,retal] = etalcalinsee('consameu','cammeu','bench=''consmmeu''','s=12','alpha=0.15') ;");
