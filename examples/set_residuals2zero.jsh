// set_residuals2zero: in a tsmat associated to a model, set all residuals to 0 (useful for estimation purposes)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the simulation results small_cale
EricDub.load("small_cale");
EricDub.run("small_cale_db=small_cale('simulation results')");
// display the value of the residual p3m_d5_cale:
EricDub.prt_tsmat("level", new String[]{"1990q1", "2006q4"}, List.of("small_cale_db"), "p3m_d5_cale");
// set residuals of database small_cale_db to 0 and store the result in tsmat small_dbnew:
var small_dbnew = EricDub.set_residuals2zero(EricDub.get("small_cale_db"), EricDub.get("small"));
// check that the residual p3m_d5_cale is now equal to 0:
EricDub.let("small_dbnew", small_dbnew);
EricDub.prt_tsmat("level", new String[]{"1990q1", "2006q4"}, List.of("small_dbnew"), "p3m_d5_cale");
