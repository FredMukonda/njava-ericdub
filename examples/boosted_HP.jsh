// boosted_HP: perform the boosted Hodrick Prescott filter proposed by Peter C.B. Phillips and Zhentao Shi
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// reproduces the upper panel of figure 7 in Phillips and Shi

EricDub.load("ire_gdp");

// perform the boosted hp filter with adf option
var hpy2 = EricDub.boosted_HP(EricDub.get("IRE_GDP"), 100, "adf", 1000, 0.05);
hpy2.show();

// perform the boosted hp filter with bic option
var hpy3 = EricDub.boosted_HP(EricDub.get("IRE_GDP"), 100, "bic", 1000);
hpy3.show();
