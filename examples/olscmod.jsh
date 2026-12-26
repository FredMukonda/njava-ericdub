// olscmod: compute Cochrane-Orcutt ols Regression for AR1 errors for equations of a model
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
// Estimated coefficients are stored in the small model tlist:
EricDub.run("[small,rp3m_d1]=olscmod(small,small_db,'td_p3m_d1','save=%t');");
