// carryover: perform the carryover of a time series
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load French cpi collected in February 2022, that ends in January
EricDub.load("fra_cpi");
// calculate the annual carryover
EricDub.carryover(EricDub.get("fra_cpi"), "a").show();
// calculate the quarterly carryover
EricDub.carryover(EricDub.get("fra_cpi"), "q").show();
