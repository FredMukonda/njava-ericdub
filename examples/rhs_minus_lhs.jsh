// rhs_minus_lhs: for a model and an associated database calculate the rhs minus the lhs of each equation and displays the absolute maximum value if it is above a threshold
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_cale
EricDub.load("small_cale");
EricDub.run("small_cale_db=small_cale('simulation results');");
EricDub.rhs_minus_lhs(EricDub.get("small"), EricDub.get("small_cale_db"), new String[]{"1981q1", "2006q4"},
    1.0E-10);
