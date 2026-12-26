// prt_tsmat: prints the data from 1 or more tsmat; this is in paticular suited to results from model simulations
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database associated to the "small" model:
EricDub.load("small_db");
// print the values of the variables demon, time, trim and trim2 in this database for the
// period 1990q1 to 2006q4
EricDub.prt_tsmat("level", new String[]{"1990q1", "2006q4"}, List.of("small_db"),
    new String[]{"demmon", "time", "trim1", "trim2"});
// print the growth rate of the variables demon, td_pib1, td_pib3 and td_pib5 in this database for the
// period 2006q1 to 2007q4
EricDub.prt_tsmat("growth rate", new String[]{"1990q1", "2006q4"}, List.of("small_db"),
    new String[]{"demmon", "td_pib1", "td_pib3", "td_pib5"});

EricDub.load("small");
// load the database small_db
// simulate the small model with database small_db from 1981q1 to 2006q4, keeping
// the data from 1978q1 and using the lagged endogenous variables as starting values
var sim_histo = EricDub.simulate(EricDub.get("small"), EricDub.get("small_db"), "1981q1", "2006q4", 1, "1978q1", "2006q4");
// display the comparison of simulation results with the original database small_db
// for variables td_pib1 and td_pib3
EricDub.let("sim_histo", sim_histo);
EricDub.prt_tsmat("pcer", new String[]{"1990q1", "2006q4"},
    List.of("small_db", "sim_histo('simulation results')"), new String[][]{{"td_pib1", "td_pib3"}});
