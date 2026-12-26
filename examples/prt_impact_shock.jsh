// prt_impact_shock: displays results of the a simulation of a shock on a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the simulation results small_cale
EricDub.load("small_cale");
// recover the simulated database
EricDub.run("small_cale_db=small_cale('simulation results');");
// make a 1% shock on the world demand
var sh_demmon = EricDub.simul_shock(EricDub.get("small"), EricDub.get("small_cale_db"), "1981q1", "2006q4",
    List.of("demmon", "pcer", 1), "from=1980q1");
sh_demmon.show();
// recover the corresponding simulated database
var sh_demmon_db = sh_demmon.get("simulation results");
// print the results of the shock simulation on variables td_pib1 (in percentage),
// td_pib3 (in percentage), td_p6_d1 (in percentage) and tcho (in difference) for
// quarters 1 and 2, years 2,5 and 10 and the last year
EricDub.prt_impact_shock(EricDub.get("small_cale_db"), sh_demmon_db, new String[]{"1981q1", "2006q4"},
    new String[]{"td_pib1", "td_pib3", "td_p6_d1", "tcho"}, new String[]{"pcer", "pcer", "pcer", "er"},
    new String[]{"q1", "q4", "a2", "a5", "a10", "a$"});
