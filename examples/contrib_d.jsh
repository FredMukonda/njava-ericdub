// contrib_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: contributions from the money equation # (6)
// in D.F Hendry et N.R Ericsson (1991): "Modeling the demand
// for narrow money in the United Kingdom and the United
// States", European Economic Review, p833-886.
// INPUT:
// nothing
// OUPTUT:
// * rols = the results tlist of the ordianry least squares
// NOTES:
// Copyright: Eric Dubois
// http://grocer.toolbox.free.fr/grocer.html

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

EricDub.let("contrib_lp", contrib_lp);
EricDub.let("contrib_ly", contrib_ly);
EricDub.let("contrib_resid", contrib_resid);
EricDub.let("contrib_rnet", contrib_rnet);
EricDub.prtts("contrib_lp", "contrib_ly", "contrib_resid", "contrib_rnet",
    "delts(lm1)-contrib_lp-contrib_ly-contrib_resid-contrib_rnet");

// now calculates annual growthr contributions

EricDub.run("""
he_lp_list=list('lp',[1+coef(2)+coef(4) ; -coef(2)],[1+coef(1) ; -1-coef(1)-coef(2)-coef(4) ; coef(2) ])
he_ly_list=list('ly',[1+coef(2)+coef(4) ; -coef(2)],[0 ; -coef(2)-coef(4) ; coef(2) ])
he_rnet_list=list('rnet',[1+coef(2)+coef(4) ; -coef(2)],coef(3))
he_resid_list=list('resid',[1+coef(2)+coef(4) ; -coef(2)],1)

[listcont_unbal,listcont_bal]=contrib_logq2gra('m1',he_lp_list,he_ly_list,he_rnet_list,he_resid_list,'prt=all')
""");
var txm1 = EricDub.growthr(EricDub.eval("q2a(m1,0)"));
txm1.show();
EricDub.run("""
contrib_p=listcont_unbal(1)
contrib_y=listcont_unbal(2)
contrib_rnet=listcont_unbal(3)
contrib_resid=listcont_unbal(4)
""");
EricDub.let("txm1", txm1);
EricDub.pltseries("txm1", "contrib_p", "contrib_y", "contrib_rnet", "contrib_resid",
    "title=uk m1: growth rate and contributions to", "bars=[0 1 1 1 1]", "styleg=4");
rols.show();
