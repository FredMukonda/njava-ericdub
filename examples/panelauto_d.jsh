// panelauto_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("Munnell_testauto");

// pooled data(i.e ols)
EricDub.automatic("gsp", EricDub.get("Munnell_testauto"), "estim=ppooled",
    EricDub.eval("'x=lpcap;private;emp;unemp;const;'+joinstr('rand',string(1:10),';')"));

// with "clustered" covariance matrix
EricDub.automatic("gsp", EricDub.get("Munnell_testauto"), "estim=ppooled",
    EricDub.eval("'x=lpcap;private;emp;unemp;const;'+joinstr('rand',string(1:10),';')"), "hac=ccm");

// fixed effects
EricDub.automatic("gsp", EricDub.get("Munnell_testauto"), "estim=pfixed",
    EricDub.eval("'x=lpcap;private;emp;unemp;'+joinstr('rand',string(1:10),';')"));

// fixed effects at a looser size, which leads rand3 to be selected
EricDub.automatic("gsp", EricDub.get("Munnell_testauto"), "estim=pfixed",
    EricDub.eval("'x=lpcap;private;emp;unemp;'+joinstr('rand',string(1:10),';')"), "alpha=0.1");

// fixed effects with heteroskedasticty and autocorrelation correction
EricDub.automatic("gsp", EricDub.get("Munnell_testauto"), "estim=pfixed",
    EricDub.eval("'x=lpcap;private;emp;unemp;'+joinstr('rand',string(1:10),';')"), "hac=ccm");

// random effects
EricDub.automatic("gsp", EricDub.get("Munnell_testauto"), "estim=prandom",
    EricDub.eval("'x=lpcap;private;emp;unemp;'+joinstr('rand',string(1:10),';')"));
