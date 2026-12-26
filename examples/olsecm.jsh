// olsecm: Error correction test for cointegration
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var r = EricDub.olsecm(2, "delts(lm1-lp)", "delts(lp)", "delts(lagts(lm1-lp-ly))", "rnet",
    "coint=[lagts(lm1-lp-ly);lagts(ly)]", "ncoint=4");
// Example taken from function olsecm_d. It reproduces equation (30) and part of table 6 from
// N. R. Ericsson and J. G. MacKinnon (2002), "Distribution of error correction test for cointegration",
// Econometrics Journal, 5, 285-318.
