// histo_ts: plots series with bars as in Excel
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.histo_ts("delts(lm1)", 2, "M1 growth rate", 1);

// Example graphs the growth rate of UK M1, with a dilatation factor 2 for the axis
