// ridgemod: computes Hoerl-Kennard Ridge Regression for equations of a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
EricDub.load("small_db");
// set the bounds:
EricDub.bounds("1980q1", "2005q4");
// estimate by the Ridge method the equation td_p3m_d1, save the estimated coefficients in the model
// tlist small and store into tlist rp3m_d1 the whole estimation results:
EricDub.run("[small,rp3m_d1]=ridgemod(small,small_db,'td_p3m_d1','save=%t')");
