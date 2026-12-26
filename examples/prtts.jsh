// prtts: prints time series
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");   // load Hendry and Ericsson database
EricDub.prtts("lm1", "ly", "lp");   // prints ts lm1 (log of UK monetary aggreagte M1), ly (log of UK GDP) and lp (log of UK price level) with their names
// prints the variation of lm1, lm1 lagged once, log of M1 velocity and the interest rate (without its name)
EricDub.prtts("delts(lm1)", "lagts(lm1)", "ly+lp-lm1", EricDub.get("rnet"));
