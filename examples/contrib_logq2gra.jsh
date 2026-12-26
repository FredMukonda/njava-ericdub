// contrib_logq2gra: Calculates contributions of exogenous variables to the annual growth rate of an endogenous variable when the econometric equation is estimated on the logarithm of the quarterly observations of the var
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("m1=exp(lm1)");
// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

// estimate the model by ols and save the results in the tlist
// rols; names are entered between quotes, in order that their
// names appears on the printed results

var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");

// retrieve the coeficients of the regression
var coef = rols.get("beta");
coef.show();

// calculate the residual over the whole period
EricDub.let("coef", coef);
EricDub.run("""
resid=delts(lm1-lp)-coef(1)*delts(lp)-coef(2)*delts(lagts(1,lm1-lp-ly))-coef(3)*rnet...
-coef(4)*lagts(1,lm1-lp-ly)-coef(5)
""");
EricDub.bounds();

// calculate the ma infinite approximations
var mainf_lp = EricDub.mainf(EricDub.eval("[(1+coef(2))+coef(4);-coef(2)]"),
    EricDub.eval("[1+coef(1);(((-1)-coef(1))-coef(2))-coef(4);coef(2)]"), 200);
mainf_lp.show();
var mainf_ly = EricDub.mainf(EricDub.eval("[(1+coef(2))+coef(4);-coef(2)]"), EricDub.eval("[0;(-coef(2))-coef(4);coef(2)]"),
    200);
mainf_ly.show();
var mainf_resid = EricDub.mainf(EricDub.eval("[(1+coef(2))+coef(4);-coef(2)]"), 1, 200);
mainf_resid.show();
EricDub.let("mainf_resid", mainf_resid);
EricDub.run("mainf_rnet=coef(3)*mainf_resid");
// calculate the contributions
var contrib_lp = EricDub.contrib(EricDub.eval("delts(lp)"), mainf_lp);
contrib_lp.show();
var contrib_ly = EricDub.contrib(EricDub.eval("delts(ly)"), mainf_ly);
contrib_ly.show();
var contrib_resid = EricDub.contrib(EricDub.eval("delts(resid)"), mainf_resid);
contrib_resid.show();
var contrib_rnet = EricDub.contrib(EricDub.eval("delts(rnet)"), EricDub.get("mainf_rnet"));
contrib_rnet.show();

// now calculates annual growthr contributions

EricDub.run("""
he_lp_list=list('lp',[1+coef(2)+coef(4) ; -coef(2)],[1+coef(1) ; -1-coef(1)-coef(2)-coef(4) ; coef(2) ])
he_ly_list=list('ly',[1+coef(2)+coef(4) ; -coef(2)],[0 ; -coef(2)-coef(4) ; coef(2) ])
he_rnet_list=list('rnet',[1+coef(2)+coef(4) ; -coef(2)],coef(3))
he_resid_list=list('resid',[1+coef(2)+coef(4) ; -coef(2)],1)

[listcont_unbal,listcont_bal]=contrib_logq2gra('m1',he_lp_list,he_ly_list,he_rnet_list,he_resid_list,'prt=all')
""");
