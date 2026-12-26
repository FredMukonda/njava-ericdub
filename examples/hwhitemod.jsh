// hwhitemod: computes White's adjusted heteroscedastic consistent Least-squares Regression for equations of a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
EricDub.load("small_db");
// set the bounds:
EricDub.bounds("1980q1", "2005q4");
// In the small model, estimate by ols the equation td_p3m_d1, with T-statistics corrected for heteroskedasticity by White's method.
// Save the estimated coefficients in the model tlist small
// and store into tlist rp3m_d1 the whole estimation results:
EricDub.run("[small,rp3m_d1]=hwhitemod(small,small_db,'td_p3m_d1','save=%t');");
// In the small model, estimate by ols the equation td_p3m_d1, with T-statistics corrected for heteroskedasticity by White's method.
