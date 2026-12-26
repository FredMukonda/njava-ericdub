// simulate_eq: simulate an equation of a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
EricDub.load("small_db");
// simulate the 'td_p3m_d1' equation of model small on the period '1981q1' to
// '2006q4', with variable td_p3m_d1 as an endogenous variable
var s = EricDub.simulate_eq(EricDub.get("small"), EricDub.get("small_db"), "td_p3m_d1", "td_p3m_d1", "1981q1",
    "2006q4");
s.show();
var s_db = s.get("simulation results");
// display the percentage error of the simulated and original database for variable
// td_p3m_d1
EricDub.let("s_db", s_db);
EricDub.prt_tsmat("pcer", new String[]{"1981q1", "2006q4"}, List.of("small_db", "s_db"), "td_p3m_d1");
