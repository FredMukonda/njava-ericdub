// olspecmod: perform ordinary least-squares and standard specification test (Chow in-sample stability tests computed at 50% and 90% of the sample; Doornik and Hansen normality test; heteroskedasticity test called 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db
EricDub.load("small_db");
// set the bounds:
EricDub.bounds("1990q1", "2005q4");
// estimate the equation td_p3m_d1, performs the standard specification tests, save the estimated coefficients in the small model tlist
// and store into tlist rp3m_d1 the whole estimation results:
EricDub.run("[small,rp3m_d1]=olspecmod(small,small_db,'td_p3m_d1','save=%t')");
// change the tests performed:
EricDub.run("[small,rp3m_d1]=olspecmod(small,small_db,'td_p3m_d1','save=%t' ,'test=doornhans,arlm(2),reset')");
