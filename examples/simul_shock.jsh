// simul_shock: simulate the impact of shocks to exogenous variables
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small
EricDub.load("small");
// load the database small_db
EricDub.load("small_cale");
EricDub.run("small_cale_db=small_cale('simulation results')");
// make a 1% shock on the world demand variable (variable demmon) with model small, database small_cale_db
// over the period 1981q1 to 2006q4, keeping historical values from 1980q1 to 1980q4
var sh_demmon = EricDub.simul_shock(EricDub.get("small"), EricDub.get("small_cale_db"), "1981q1", "2006q4",
    List.of("demmon", "pcer", 1), "from=1980q1");
sh_demmon.show();
// make a 50K shock on the labour supply (variable tc_ls_d1) with model small, database small_cale_db
// over the period 1981q1 to 2006q4, keepping historical values from 1980q1 to 1980q4
// extract from database small_cale_db variables  td_p51g_d1, td_pib3 and td_p51g_d5:
EricDub.tsmat2ts(EricDub.get("small_cale_db"),
    new String[]{"td_p51g_d1", "td_p51g_d3", "td_pib3", "td_p51g_d5"});
// create a dummy with 1 values over the simulation period, 0 before:
var post80q1 = EricDub.dummy(new String[]{"1978q1", "2006q4"}, new String[]{"1980q1", "2006q4"});
// create the new variable:
EricDub.let("post80q1", post80q1);
EricDub.run("sh_td_p51g_d1= td_p51g_d1+0.01*td_pib3/td_p51g_d5*post80q1;");
// make a 1% of GDP shock on public investment (variable td_p51g_d1)
var sh_p51g = EricDub.simul_shock(EricDub.get("small"), EricDub.get("small_cale_db"), "1981q1", "2006q4",
    List.of("td_p51g_d1", "ts", EricDub.get("sh_td_p51g_d1")), "from=1980q1");
sh_p51g.show();

var sh_ls = EricDub.simul_shock(EricDub.get("small"), EricDub.get("small_cale_db"), "1981q1", "2006q4",
    List.of("tc_ls_d1", "er", 50), "from=1980q1");
sh_ls.show();
