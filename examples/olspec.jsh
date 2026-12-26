// olspec: perform ordinary least-squares and standard specification test (Chow in-sample stability tests computed at 50% and 90% of the sample; Doornik and Hansen normality test; heteroskedasticity test called 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.olspec("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");
// provides the estimation of Hendry and Ericsson prefered equation along with the 5 default specification tests.
rols = EricDub.olspec("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte",
    "arlm(2)");
// The same as above, except for the autocorrelation test, which is performed with 2 lags.
rols = EricDub.olspec("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte",
    "test=doornhans,arlm(2),reset");
// Provides the estimation of Hendry and Ericsson prefered equation along with the Doornik and Hansen normality test,
// the autocorrelation test performed with 2 lag and Ramsey's reset test.
