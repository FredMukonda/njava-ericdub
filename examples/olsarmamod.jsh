// olsarmamod: perform the estimation of an ols model with arma errors for an equation in a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
EricDub.load("small_db");
// set the bounds:
EricDub.bounds("1990q1", "2005q4");
// In the small model, estimate by ols with ARMA(2,1) residuals the equation td_p3m_d1,
// save the estimated coefficients into the small model tlist
// and store into tlist rp3m_d1 the whole estimation results:
EricDub.run("[small,rp3m_d1]=olsarmamod(small,small_db,'td_p3m_d1',[0 0 ],0,'save=%t');");
