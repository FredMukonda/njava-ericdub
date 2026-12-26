// The commands of chapter 30 of the manual of Grocer (model)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var small = EricDub.create_model(EricDub.eval("GROCERDIR+'/data/smallmod.txt'"));
small.show();
EricDub.load("small");
EricDub.run("mkdir(TMPDIR+'/tmp') // create a temporary folder");
EricDub.readxls2bd(EricDub.eval("GROCERDIR+'/data/small_db.xls'"), EricDub.eval("TMPDIR+'/tmp/tmp.dat'"));
EricDub.run("load(TMPDIR+'/tmp/tmp.dat') // load the data");
EricDub.load("small");   // load the model tlist for model "small"
EricDub.let("small", small);
EricDub.run("small_db=db4model(small);");
EricDub.load("small_db");
var small_ext = EricDub.tsmat_extrap(EricDub.get("small_db"), "demmon", new String[]{"2007q1", "2007q4"}, "growth rate", 0.01,
    "time", new String[]{"2007q1", "2007q4"}, "delta rate", 1, "trim1", new String[]{"2007q1", "2007q4"},
    "level", new double[]{1, 0, 0, 0});
EricDub.let("small_ext", small_ext);
EricDub.prt_tsmat("level", new String[]{"2006q1", "2007q4"}, List.of("small_ext"),
    new String[]{"demmon", "time", "trim1", "trim2"});
EricDub.load("small");   // if not already loaded
EricDub.load("small_db");   // if not already loaded
EricDub.bounds("1981q1", "2005q4");
EricDub.run("[small,rd11_d5]=olsmod(small,small_db,'tc_d11_d5','save=%t')");
EricDub.bounds("1980q1", "2005q4");
EricDub.run("""
[small,riv]=ivmod(small,small_db,'td_p523_d1','delts(1,td_dint_dhs1)',...
['delts(demmon)','const'],'save=%t')
""");
EricDub.bounds("1981q1", "2005q4");
small = EricDub.nlsmod(EricDub.get("small"), EricDub.get("small_db"), "td_p6_d1", "save=%t");
EricDub.bounds("1981q1", "2005q4");
small = EricDub.olsmod(small, EricDub.get("small_db"), "td_p6_d1", "save=%t");
small.show();
EricDub.bounds("1990q1", "2005q4");
EricDub.let("small", small);
EricDub.run("[small,rsur]=surmod(small,small_db,['td_p3m_d1';'td_p51m_d1'],'save=%t')");
EricDub.bounds("1980q1", "2005q4");
var rd11_d5 = EricDub.ols("delts(log(tc_d11_d5))", "const", "delts(log(lagts(1,tc_d11_d5)))", "delts(log(td_p3m_d5))",
    "dum_1982q3-dum_1983q1", "log(tcho)");
EricDub.let("rd11_d5", rd11_d5);
small = EricDub.model_setval(EricDub.get("small"),
    new String[]{"c0d11d5", "ar1d11d5", "pc0d11d5", "dum1d11d5", "c3d11dim5"}, EricDub.eval("rd11_d5('beta')"));
small.show();
var sim_histo = EricDub.simulate(small, EricDub.get("small_db"), "1990q1", "2006q4", 1, "1978q1", "2006q4");
EricDub.let("sim_histo", sim_histo);
EricDub.prt_tsmat("pcer", new String[]{"1990q1", "2006q4"},
    List.of("small_db", "sim_histo('simulation results')"), new String[][]{{"td_pib1", "td_pib3"}}, 4);
EricDub.prt_tsmat("pcer rmse", new String[]{"1990q1", "2006q4"},
    List.of("small_db", "sim_histo('simulation results')"), new String[][]{{"td_pib1", "td_pib3"}}, 4);
EricDub.bounds_db4model(small, EricDub.get("small_db"));
var small2 = EricDub.deleq(small, "tc_d5_s14e3", "notransf");
small2.show();
small2 = EricDub.deleq(small, "tc_d5_s14e3");
small2.show();
var small3 = EricDub.delsym(small2, "endogenous", "tc_d5_s14e3");
small3.show();
small3 = EricDub.changesym(small2, "exogenous", "tc_d5_s14e3");
small3.show();
small3 = EricDub.delsym(small2, "endogenous", "tc_d5_s14e3", "notransf");
small3.show();
EricDub.let("small3", small3);
EricDub.run("small3=model_transf(small3)");
small3 = EricDub.changesym(small2, "exogenous", "tc_d5_s14e3");
small3.show();
EricDub.let("small", small);
EricDub.run("""
ind_mat_eqresid=spget(small('eq resids'));
ind_eqresid=ind_mat_eqresid(:,2) ;
""");
var small_inv = EricDub.changesym(small, "endogenous", EricDub.eval("small('name resid')"), "exogenous",
    EricDub.eval("small('name eq')(ind_eqresid)"));
EricDub.let("small_inv", small_inv);
EricDub.run("""
[histo_sim,histo_db]=simulate(small_inv,small_db,'1980q3','2006q4',0,'1978q1',...
'2006q4');
[small_cale,small_cale_db]=simulate(small,histo_db,'1980q3','2006q4',0,...
'1978q1','2006q4');
""");
EricDub.prt_tsmat("pcer", new String[]{"1980q1", "2006q4"}, List.of("small_db", "small_cale_db"),
    new String[][]{{"td_pib1", "td_pib3"}}, 4);
small2 = EricDub.changeq(small, "td_p3m_d1",
    EricDub.eval("(((((('delts(log(td_p3m_d1))='+'+c1p3md1''c*delts(log(td_b6_s143/td_p3m_d5))')+'+c2p3md1''c*delts(log(lagts(1,td_b6_s143)/lagts(1,td_p3m_d5)))')+'+c3p3md1''c*delts(log(lagts(2,td_b6_s143)/lagts(2,td_p3m_d5)))')+'+c4p3md1''c*delts(log(lagts(3,td_b6_s143)/lagts(3,td_p3m_d5)))')+'+c5p3md1''c*delts(lagts(2,r3m)-(lagts(2,td_p3m_d5)/lagts(6,td_p3m_d5)-1)*100)')+'+c6p3md1''c*delts(tcho)')+'+c0p3md1''c+p3m_d1_cale'"));
small2.show();
small2 = EricDub.addsym(small, "endogenous", "cb");
small2.show();
small3 = EricDub.addeq(small2, "bottom", "cb", "cb=td_p6_d3-td_p7_d3", "notransf");
small3.show();
small3 = EricDub.addeq(small2, "bottom", "cb", "cb=td_p6_d3-td_p7_d3");
small3.show();
EricDub.tsmat2ts(EricDub.get("small_db"), new String[]{"td_p7_d3", "td_p6_d3"});
EricDub.run("cb= td_p6_d3- td_p7_d3;");
var small_db2 = EricDub.addts2tsmat(EricDub.get("small_db"), "cb");
var sh_demmon = EricDub.simul_shock(small, EricDub.get("small_cale_db"), "1981q1", "2006q4", List.of("demmon", "pcer", 1),
    "from=1980q1");
sh_demmon.show();
var sh_demmon_db = sh_demmon.get("simulation results");
EricDub.let("sh_demmon_db", sh_demmon_db);
EricDub.prt_tsmat("pcer", new String[]{"1981q1", "2006q4"}, List.of("small_cale_db", "sh_demmon_db"),
    new String[]{"td_pib1", "td_pib3", "td_p6_d1"});
EricDub.prt_impact_shock(EricDub.get("small_cale_db"), sh_demmon_db, new String[]{"1981q1", "2006q4"},
    new String[]{"td_pib1", "td_pib3", "td_p6_d1", "tcho"}, new String[]{"pcer", "pcer", "pcer", "er"},
    new String[]{"q1", "q4", "a2", "a5", "a10", "a$"});
EricDub.plt_impact_shock(EricDub.get("small_cale_db"), sh_demmon_db, new String[]{"1981q1", "2006q4"},
    new String[]{"td_p6_d1", "td_pib1"}, new String[]{"pcer", "pcer"}, "impact of a 1% shock on world demand");
var sh_ls = EricDub.simul_shock(small, EricDub.get("small_cale_db"), "1981q1", "2006q4", List.of("tc_ls_d1", "er", 50),
    "from=1980q1");
sh_ls.show();
// extract from database small_cale_db variables td_p51g_d1, td_pib3 and
// td_p51g_d5:
EricDub.tsmat2ts(EricDub.get("small_cale_db"), new String[]{"td_p51g_d3", "td_pib3", "td_p51g_d5"});
// create a dummy with 1 values over the simulation period, 0 before:
var post80q1 = EricDub.dummy(new String[]{"1978q1", "2006q4"}, new String[]{"1980q1", "2006q4"});
// create the new variable:
EricDub.let("post80q1", post80q1);
EricDub.run("sh_td_p51g_d1= td_p51g_d1+0.01*td_pib3/td_p51g_d5*post80q1;");
var sh_p51g = EricDub.simul_shock(small, EricDub.get("small_cale_db"), "1981q1", "2006q4",
    List.of("td_p51g_d1", "ts", EricDub.get("sh_td_p51g_d1")), "from=1980q1");
sh_p51g.show();
var sh3 = EricDub.simul_shock(small, EricDub.get("small_cale_db"), "1981q1", "2006q4", List.of("demmon", "pcer", 1),
    List.of("td_p51g_d1", "ts", EricDub.get("sh_td_p51g_d1")), List.of("tc_ls_d1", "er", 50), "from=1980q1");
sh3.show();
EricDub.find_in_equations(small, "td_p3m_d1");
EricDub.rhs_minus_lhs(small, EricDub.get("small_cale_db"), new String[]{"1981q1", "2006q4"}, 1.0E-10);
var s = EricDub.simulate_eq(small, EricDub.get("small_db"), "td_p3m_d1", "td_p3m_d1", "1981q1", "2006q4");
s.show();
var s_db = s.get("simulation results");
EricDub.let("s_db", s_db);
EricDub.prt_tsmat("pcer", new String[]{"1981q1", "2006q4"}, List.of("small_db", "s_db"), "td_p3m_d1");
EricDub.load("small_cale");
EricDub.prt_tsmat("level", new String[]{"1990q1", "2006q4"}, List.of("small_cale_db"), "p3m_d5_cale");
// check that the residual p3m_d5_cale is now equal to 0:
var small_dbnew = EricDub.set_residuals2zero(EricDub.get("small_cale_db"), small);
EricDub.let("small_dbnew", small_dbnew);
EricDub.prt_tsmat("level", new String[]{"1990q1", "2006q4"}, List.of("small_dbnew"), "p3m_d5_cale");
EricDub.load("small");
var cons_model = EricDub.create_model_eq(small, "td_p3m_d1", "td_p3m_d1");
cons_model.show();
