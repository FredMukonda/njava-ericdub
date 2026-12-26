// ers: carry out Elliott-Rothenberg-Stock (ERS) test on a time-series vector
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q1", "1989q2");
EricDub.ers("ly", 1, 4);
EricDub.bounds("1964q2", "1989q2");
EricDub.ers("delts(ly)", 0, 4);
// Example taken from function ers_d. The nature of series ly is asserted, first by testing if it is trend-stationary
// (the result is negative), then if its first difference is level-stationary (the result is positive).
// 4 lags of the first difference of the tested variable are introduced.
