// The commands of chapter 19 of the manual of Grocer (contributions)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("m1=exp(lm1);");
EricDub.bounds("1964q3", "1989q2");
// results not shown here (see chapter 8 for the results of this estimation)
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
var coef = rols.get("beta");
EricDub.let("coef", coef);
EricDub.run("""
resid=delts(lm1-lp)-coef(1)*delts(lp)-coef(2)*delts(lagts(1,lm1-lp-ly))- ...
coef(3)*rnet -coef(4)*lagts(1,lm1-lp-ly)-coef(5);
""");
var mainf_lp = EricDub.mainf(EricDub.eval("[(1+coef(2))+coef(4);-coef(2)]"),
    EricDub.eval("[1+coef(1);(((-1)-coef(1))-coef(2))-coef(4);coef(2)]"), 200);
var mainf_ly = EricDub.mainf(EricDub.eval("[(1+coef(2))+coef(4);-coef(2)]"), EricDub.eval("[0;(-coef(2))-coef(4);coef(2)]"),
    200);
var mainf_resid = EricDub.mainf(EricDub.eval("[(1+coef(2))+coef(4);-coef(2)]"), 1, 200);
EricDub.let("mainf_resid", mainf_resid);
EricDub.run("mainf_rnet=coef(3)*mainf_resid;");
var contrib_lp = EricDub.contrib(EricDub.eval("delts(lp)"), mainf_lp);
var contrib_ly = EricDub.contrib(EricDub.eval("delts(ly)"), mainf_ly);
var contrib_resid = EricDub.contrib(EricDub.eval("delts(resid)"), mainf_resid);
var contrib_rnet = EricDub.contrib(EricDub.eval("delts(rnet)"), EricDub.get("mainf_rnet"));
EricDub.run("""
he_lp_list=list('lp',[1+coef(2)+coef(4) ; -coef(2)],[1+coef(1) ; -1- ...
coef(1)- coef(2)-coef(4) ; coef(2) ]);
he_ly_list=list('ly',[1+coef(2)+coef(4) ; -coef(2)],[0 ; -coef(2)-coef(4)...
; coef(2) ]);
he_rnet_list=list('rnet',[1+coef(2)+coef(4) ; -coef(2)],coef(3));
he_resid_list=list('resid',[1+coef(2)+coef(4) ; -coef(2)],1);
""");
EricDub.bounds();
EricDub.run("""
[listcont_unbal,listcont_bal]=contrib_logq2gra('m1',he_lp_list,he_ly_list,...
he_rnet_list,he_resid_list,'prt=all');
""");
var txm1 = EricDub.growthr(EricDub.eval("q2a(m1,0)"));
EricDub.run("""
contrib_p=listcont_unbal(1);
contrib_y=listcont_unbal(2);
""");
EricDub.let("contrib_rnet", contrib_rnet);
EricDub.run("contrib_rnet=listcont_unbal(3);");
EricDub.let("contrib_resid", contrib_resid);
EricDub.run("contrib_resid=listcont_unbal(4);");
EricDub.let("txm1", txm1);
EricDub.pltseries("txm1", "contrib_p", "contrib_y", "contrib_rnet", "contrib_resid",
    "title=uk m1: growth rate and contributions to", "bars=[0 1 1 1 1]", "styleg=4");
