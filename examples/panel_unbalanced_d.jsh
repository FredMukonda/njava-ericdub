// panel_unbalanced_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("Munnell_testauto");

// pooled data(i.e ols)
var rmun_ppooled = EricDub.ppooled("gsp", EricDub.get("Munnell_testauto"), "x=lpcap;private;emp;unemp", "const");

// fixed effects
var rmun_pfixed = EricDub.pfixed("gsp", EricDub.get("Munnell_testauto"), "x=lpcap;private;emp;unemp");

// fixed effects with heteroskedasticty and autocorrelation correction
var rmun_pfixhac = EricDub.pfixed("gsp", EricDub.get("Munnell_testauto"), "x=lpcap;private;emp;unemp", "hac=ccm");

// random effects
var rmun_prand = EricDub.prandom("gsp", EricDub.get("Munnell_testauto"), "x=lpcap;private;emp;unemp");

// Haussman test
EricDub.phaussman(rmun_pfixed, rmun_prand);
