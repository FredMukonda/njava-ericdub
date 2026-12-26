// nwest: computes Newey-West's adjusted heteroskedastic and autocorrelation consistent (HAC) Least-squares Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rnwest = EricDub.nwest("delts(lm1-lp)", "delts(lp)", "rnet", "lagts(1,lm1-lp-ly)", "cte");

// Example taken from nwest1_d, applies the Newet-west correction to the Hendry and Ericsson (1991) preferred specification with a default Barlett window.
