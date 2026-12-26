// boosted_HP_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// this demo reproduces the upper panel of figure 7 in Phillips
// and Shi (2019): Boosting the Hodrick-Prescott Filter,
// Cowles Foundation Discussion Paper NCowles Foundation Discussion Paper N. 2192

EricDub.load("ire_gdp");

// the standard hp filter
var hpy1 = EricDub.hpfilter(EricDub.get("IRE_GDP"), 100);
hpy1.show();

// the boosted hp filter with adf option
var hpy2 = EricDub.boosted_HP(EricDub.get("IRE_GDP"), 100, "adf", 1000, 0.05);
hpy2.show();

// the boosted hp filter with bic option
var hpy3 = EricDub.boosted_HP(EricDub.get("IRE_GDP"), 100, "bic", 1000);
hpy3.show();

EricDub.let("hpy1", hpy1);
EricDub.let("hpy2", hpy2);
EricDub.let("hpy3", hpy3);
EricDub.pltseries("IRE_GDP-hpy1", "IRE_GDP-hpy2", "IRE_GDP-hpy3", "leg=HP;ADF;BIC", "thickn=[3;4;4]");
