// cusumb: compute backward cusum and cusum-squares test and plots the tests values along with their 5% confidence bands
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1985q2");
var r = EricDub.cusumb("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");

// Example taken from function cusum_d. The example provides the cusum backward stability test for the estimation of Hendry and Ericsson equation # 6.
