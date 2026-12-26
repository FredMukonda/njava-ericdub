// surmod: estimate by ols equations of a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
EricDub.load("small_db");
EricDub.bounds("1990q1", "2005q4");
// estimate by SUR method the equations of consumption and investment of the small model
EricDub.run("[small,rsur]=surmod(small,small_db,['td_p3m_d1';'td_p51m_d1'],'save=%t')");
