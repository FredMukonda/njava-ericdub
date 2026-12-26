// scstd: determines bvar() function scaling factor using a univariate AR model (called by bvar1() only)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("ytmp=explone('ly'); nobs=size(ytmp,1); nlag=2;");
// scale of a series in the Minnesota prior: standard error of its autoregression
EricDub.scstd(EricDub.get("ytmp"), EricDub.get("nobs"), EricDub.get("nlag")).show();
