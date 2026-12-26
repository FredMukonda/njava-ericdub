// automatic: automatic selection of a model by least-squares regressions or maximum likelihodd along the lines suggested by Hendry and Krolzig and Doornik: starting from the list of exogenous variables provided by
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

var r1 = EricDub.automatic("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp))",
    "delts(lagts(2,lm1-lp))", "delts(lagts(3,lm1-lp))", "delts(lagts(4,lm1-lp))", "delts(ly)",
    "delts(lagts(1,ly))", "delts(lagts(2,ly))", "delts(lagts(3,ly))", "delts(lagts(4,ly))", "delts(delts(lp))",
    "delts(delts(lagts(1,lp)))", "delts(delts(lagts(2,lp)))", "delts(delts(lagts(3,lp)))",
    "delts(delts(lagts(4,lp)))", "delts(rnet)", "delts(lagts(1,rnet))", "delts(lagts(2,rnet))",
    "delts(lagts(3,rnet))", "delts(lagts(4,rnet))", "const", "prt=initial,final",
    "test=predfailin(0.5),predfailin(0.9),doornhans,arlm(5),hetero_sq", "groups_pval=[]");
// Starts from a rather extensive set of exogenous variables: from 'lagts(lm1-lp-ly)' to 'cte'
// in examples 1 and 2 and from 'lagts(lm1)' in example 3.
// Here, the initial model is printed along with the final one; tests are given by the user and
// models of coefficients with p-value greater than some threshold are not examined.

var r2 = EricDub.automatic("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp))",
    "delts(lagts(2,lm1-lp))", "delts(lagts(3,lm1-lp))", "delts(lagts(4,lm1-lp))", "delts(ly)",
    "delts(lagts(1,ly))", "delts(lagts(2,ly))", "delts(lagts(3,ly))", "delts(lagts(4,ly))", "delts(delts(lp))",
    "delts(delts(lagts(1,lp)))", "delts(delts(lagts(2,lp)))", "delts(delts(lagts(3,lp)))",
    "delts(delts(lagts(4,lp)))", "delts(rnet)", "delts(lagts(1,rnet))", "delts(lagts(2,rnet))",
    "delts(lagts(3,rnet))", "delts(lagts(4,rnet))", "const", "prt=final",
    "test=predfailin(0.5),predfailin(0.9),doornhans,arlm(5),hetero_sq", "strategy=conservative", "depth=2");

// Same set of variables, but only the final model is printed, tests are given by the user,
// the strategy is turned from default (liberal) to conservative and the depth is set to 2 (nstead of 1).

var r3 = EricDub.automatic("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp))",
    "delts(lagts(2,lm1-lp))", "delts(lagts(3,lm1-lp))", "delts(lagts(4,lm1-lp))", "delts(ly)",
    "delts(lagts(1,ly))", "delts(lagts(2,ly))", "delts(lagts(3,ly))", "delts(lagts(4,ly))", "delts(delts(lp))",
    "delts(delts(lagts(1,lp)))", "delts(delts(lagts(2,lp)))", "delts(delts(lagts(3,lp)))",
    "delts(delts(lagts(4,lp)))", "delts(rnet)", "delts(lagts(1,rnet))", "delts(lagts(2,rnet))",
    "delts(lagts(3,rnet))", "delts(lagts(4,rnet))", "const", "prt=initial,final,st2_mod",
    "test=predfailin(0.51),predfailin(0.862),doornhans,arlm(5),hetero_sq", "alpha=0.01");

// Same set of variables, but  the initial model and all the stage 2 model
// (among which the final model is selected by the BIC information criterion) are printed along with the final one,
// tests are again given by the user and the significance level of individual coefficients is set to 0.01.

EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var results = EricDub.automatic(2, "estim=var", "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))",
    "depth=3");
// This is an example with another method (here a VAR model which is restricted to significant coefficients),
// and with depth augmented to 3, in order to test a greater number of models

// examples with panel estimation methods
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

// fixed effects with heteroskedasticty and autocrrelation correction
EricDub.automatic("gsp", EricDub.get("Munnell_testauto"), "estim=pfixed",
    EricDub.eval("'x=lpcap;private;emp;unemp;'+joinstr('rand',string(1:10),';')"), "hac=ccm");

// random effects
EricDub.automatic("gsp", EricDub.get("Munnell_testauto"), "estim=prandom",
    EricDub.eval("'x=lpcap;private;emp;unemp;'+joinstr('rand',string(1:10),';')"));
