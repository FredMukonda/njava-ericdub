// rhs_minus_lhs_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_cale
EricDub.load("small_cale");
EricDub.run("small_cale_db=small_cale('simulation results');");
EricDub.rhs_minus_lhs(EricDub.get("small"), EricDub.get("small_cale_db"), new String[]{"1981q1", "2006q4"},
    1.0E-10);
