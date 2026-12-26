// The commands of chapter 23 of the manual of Grocer (markov)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 4 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("us_revu");
EricDub.bounds("1967m4", "2004m2");
EricDub.let("nb_states", 2);
EricDub.let("switch_var", 2);
EricDub.let("var_opt", 3);
var r1 = EricDub.ms_reg("100*(log(us_revu)-lagts(2,log(us_revu)))",
    new String[]{"100*(lagts(1,log(us_revu))-lagts(3,log(us_revu)))", "100*(lagts(2,log(us_revu))-lagts(4,log(us_revu)))", "100*(lagts(3,log(us_revu))-lagts(5,log(us_revu)))"},
    "const", EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "prt=initial;final");
EricDub.pltms_prob(r1, "filtered");
EricDub.load("anas");
EricDub.bounds("1984m2", "2003m1");
var r2 = EricDub.ms_reg(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    List.of("diff", EricDub.EMPTY, EricDub.EMPTY, EricDub.EMPTY, EricDub.EMPTY),
    List.of("diff", new String[]{"const", "lagts(delts(log(construc)))"}, new String[]{"const", "lagts(delts(log(ipi)))"}, new String[]{"const", "lagts(delts(log(helpwanted)))"}, new String[]{"const", "lagts(delts(log(revu)))"}),
    2, 2, 3);
EricDub.load("msirf_d");
EricDub.bounds();
var rms = EricDub.ms_var("all", 2, new String[][]{{"100*delts(log(us_gdp))", "us_un"}}, 2, 2, 3);
var resirf1 = EricDub.msvar_irf(rms, 20);
resirf1.show();
EricDub.let("resirf1", resirf1);
EricDub.run("pltmsirf1(resirf1)");
var rirf_cb = EricDub.msvar_irf_cb(rms, 20, 99, 0.1);
EricDub.let("T", 1000);
EricDub.let("nb_endo", 2);
EricDub.let("nb_states", 2);
EricDub.let("p", 2);
EricDub.run("""
C=matrix([0.5 0.3 0.4 0.2 ; 0.7 -0.5 0.2 -0.1 ; 0.1 0.6 0.8 -0.6 ; 0.1 0.2 0.5 -0.6
],2,4,2);
""");
EricDub.let("cte", new double[][]{{0, 1}, {0.4, -0.4}});
EricDub.run("y0=grand(p,nb_endo,'nor',0,1);");
var y = EricDub.msvar_draw(EricDub.get("T"), EricDub.get("nb_endo"), EricDub.get("p"), EricDub.get("nb_states"), 1,
    "all", EricDub.get("y0"), new double[][]{{0.8, 0.15}, {0.2, 0.85}}, EricDub.get("cte"), EricDub.get("C"),
    new double[][]{{0.2, 0.1}, {0.1, 0.3}});
EricDub.load("anas");
var r = EricDub.ms_mean(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    3, 1, 1, "opt_func=optim");
var rf = EricDub.ms_forecast(r, "2003m11");
rf = EricDub.ms_forecast(r, 10);
rf = EricDub.ms_forecast(r, new double[]{4, 10});
rf = EricDub.ms_forecast(r, new String[]{"2002m7", "2003m11"});
EricDub.load("enq5");
var res1 = EricDub.ms_quali("KERN", new double[][]{{3, 0}}, 1, "delts(3,B_ACTPA)", "delts(3,C_VENPA)", "delts(3,I_PROPA)",
    "delts(3,I_GOULOT)", "delts(3,S_CAPA)", "nbstates=3", "testna=%f");
var res2 = EricDub.ms_quali("KERN", new double[][]{{3, 0}}, 1, "delts(3,B_ACTPA)", "delts(3,C_VENPA)", "delts(3,I_PROPA)",
    "delts(3,I_GOULOT)", "delts(3,S_CAPA)", "nbstates=3", "testna=%f", "nojump");
var res3 = EricDub.ms_quali("KERN", new double[][]{{2, 0}}, 2, "delts(3,B_ACTPA)", "delts(3,C_VENPA)", "delts(3,I_PROPA)",
    "delts(3,I_GOULOT)", "delts(3,S_CAPA)", "testna=%f");
