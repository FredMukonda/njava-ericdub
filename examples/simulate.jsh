// simulate: simulate macroeconometric models with lagged or simultaneous variables
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small
EricDub.load("small");
// load the database small_db
EricDub.load("small_db");

// simulate the small model with database small_db from 1981q1 to 2006q4, keeping
// the data from 1978q1 and using the lagged endogenous variables as starting values
var sim_histo = EricDub.simulate(EricDub.get("small"), EricDub.get("small_db"), "1981q1", "2006q4", 1, "1978q1", "2006q4");
// display the comparison of simulation results with the original database small_db
EricDub.let("sim_histo", sim_histo);
EricDub.prt_tsmat("pcer", new String[]{"1990q1", "2006q4"},
    List.of("small_db", "sim_histo('simulation results')"), new String[][]{{"td_pib1", "td_pib3"}});
